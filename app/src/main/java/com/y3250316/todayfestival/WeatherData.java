package com.y3250316.todayfestival;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;

public final class WeatherData {
    private static final String PREFS = "today_weather_settings";
    private static final String DEFAULT_NAME = "San Francisco";
    private static final String DEFAULT_REGION = "California";
    private static final String DEFAULT_COUNTRY = "United States";
    private static final double DEFAULT_LAT = 37.7749;
    private static final double DEFAULT_LON = -122.4194;
    private static final long REFRESH_AFTER_MS = 30L * 60L * 1000L;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final ConcurrentHashMap<String, List<WeatherCallback>> PENDING_CALLBACKS = new ConcurrentHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private WeatherData() {}

    public static final class City {
        public final String name;
        public final String region;
        public final String country;
        public final double latitude;
        public final double longitude;

        public City(String name, String region, String country, double latitude, double longitude) {
            this.name = name == null ? "" : name;
            this.region = region == null ? "" : region;
            this.country = country == null ? "" : country;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public String label() {
            StringBuilder value = new StringBuilder(name);
            if (!region.isEmpty()) value.append(" · ").append(region);
            if (!country.isEmpty()) value.append(" · ").append(country);
            return value.toString();
        }

        public String key() {
            return String.format(Locale.US, "%.4f,%.4f", latitude, longitude);
        }
    }

    public static final class Weather {
        public final City city;
        public final double temperature;
        public final double high;
        public final double low;
        public final int code;
        public final boolean isDay;
        public final long updatedAt;

        public Weather(City city, double temperature, double high, double low,
                       int code, boolean isDay, long updatedAt) {
            this.city = city;
            this.temperature = temperature;
            this.high = high;
            this.low = low;
            this.code = code;
            this.isDay = isDay;
            this.updatedAt = updatedAt;
        }
    }

    public interface WeatherCallback {
        void onComplete(Weather weather, Exception error);
    }

    public interface CitySearchCallback {
        void onComplete(List<City> cities, Exception error);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static City getCity(Context context) {
        SharedPreferences p = prefs(context);
        if (!p.contains("city_lat")) {
            return new City(DEFAULT_NAME, DEFAULT_REGION, DEFAULT_COUNTRY, DEFAULT_LAT, DEFAULT_LON);
        }
        return new City(
                p.getString("city_name", DEFAULT_NAME),
                p.getString("city_region", DEFAULT_REGION),
                p.getString("city_country", DEFAULT_COUNTRY),
                Double.longBitsToDouble(p.getLong("city_lat", Double.doubleToLongBits(DEFAULT_LAT))),
                Double.longBitsToDouble(p.getLong("city_lon", Double.doubleToLongBits(DEFAULT_LON)))
        );
    }

    public static void setCity(Context context, City city) {
        if (city == null) return;
        prefs(context).edit()
                .putString("city_name", city.name)
                .putString("city_region", city.region)
                .putString("city_country", city.country)
                .putLong("city_lat", Double.doubleToLongBits(city.latitude))
                .putLong("city_lon", Double.doubleToLongBits(city.longitude))
                .apply();
        addFavorite(context, city);
    }

    public static List<City> getFavorites(Context context) {
        List<City> cities = new ArrayList<>();
        String raw = prefs(context).getString("favorite_cities", "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                cities.add(new City(
                        item.optString("name"),
                        item.optString("region"),
                        item.optString("country"),
                        item.optDouble("lat"),
                        item.optDouble("lon")
                ));
            }
        } catch (Exception ignored) {}
        if (cities.isEmpty()) cities.add(new City(DEFAULT_NAME, DEFAULT_REGION, DEFAULT_COUNTRY,
                DEFAULT_LAT, DEFAULT_LON));
        return cities;
    }

    public static void addFavorite(Context context, City city) {
        List<City> cities = getFavorites(context);
        for (City existing : cities) if (existing.key().equals(city.key())) return;
        cities.add(0, city);
        while (cities.size() > 8) cities.remove(cities.size() - 1);
        saveFavorites(context, cities);
    }

    public static void removeFavorite(Context context, City city) {
        List<City> cities = getFavorites(context);
        for (int i = cities.size() - 1; i >= 0; i--) {
            if (cities.get(i).key().equals(city.key())) cities.remove(i);
        }
        if (cities.isEmpty()) {
            cities.add(new City(DEFAULT_NAME, DEFAULT_REGION, DEFAULT_COUNTRY, DEFAULT_LAT, DEFAULT_LON));
        }
        saveFavorites(context, cities);
    }

    private static void saveFavorites(Context context, List<City> cities) {
        JSONArray array = new JSONArray();
        for (City city : cities) {
            JSONObject item = new JSONObject();
            try {
                item.put("name", city.name);
                item.put("region", city.region);
                item.put("country", city.country);
                item.put("lat", city.latitude);
                item.put("lon", city.longitude);
                array.put(item);
            } catch (Exception ignored) {}
        }
        prefs(context).edit().putString("favorite_cities", array.toString()).apply();
    }

    public static Weather getCachedWeather(Context context) {
        SharedPreferences p = prefs(context);
        City city = getCity(context);
        if (!city.key().equals(p.getString("weather_city_key", ""))) return null;
        if (!p.contains("weather_code")) return null;
        return new Weather(
                city,
                Double.longBitsToDouble(p.getLong("weather_temp", Double.doubleToLongBits(0))),
                Double.longBitsToDouble(p.getLong("weather_high", Double.doubleToLongBits(0))),
                Double.longBitsToDouble(p.getLong("weather_low", Double.doubleToLongBits(0))),
                p.getInt("weather_code", 0),
                p.getBoolean("weather_is_day", true),
                p.getLong("weather_updated", 0L)
        );
    }

    public static void refreshIfNeeded(Context context) {
        SharedPreferences p = prefs(context);
        long updated = p.getLong("weather_updated", 0L);
        City city = getCity(context);
        boolean sameCity = city.key().equals(p.getString("weather_city_key", ""));
        if (!sameCity || System.currentTimeMillis() - updated > REFRESH_AFTER_MS) {
            fetchWeather(context, null);
        }
    }

    public static void fetchWeather(Context context, WeatherCallback callback) {
        final Context app = context.getApplicationContext();
        final City city = getCity(app);
        final String cityKey = city.key();
        final List<WeatherCallback> callbacks;
        while (true) {
            List<WeatherCallback> pending = PENDING_CALLBACKS.get(cityKey);
            if (pending != null) {
                synchronized (pending) {
                    if (PENDING_CALLBACKS.get(cityKey) == pending) {
                        if (callback != null) pending.add(callback);
                        return;
                    }
                }
                continue;
            }
            List<WeatherCallback> created = new ArrayList<>();
            if (callback != null) created.add(callback);
            if (PENDING_CALLBACKS.putIfAbsent(cityKey, created) == null) {
                callbacks = created;
                break;
            }
        }
        EXECUTOR.execute(() -> {
            Weather result = null;
            Exception failure = null;
            List<WeatherCallback> completedCallbacks;
            try {
                String url = "https://api.open-meteo.com/v1/forecast?latitude="
                        + city.latitude + "&longitude=" + city.longitude
                        + "&current=temperature_2m,is_day,weather_code"
                        + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                        + "&timezone=auto&forecast_days=1";
                JSONObject json = new JSONObject(readUrl(url));
                JSONObject current = json.getJSONObject("current");
                JSONObject daily = json.getJSONObject("daily");
                result = new Weather(city, current.getDouble("temperature_2m"),
                        daily.getJSONArray("temperature_2m_max").getDouble(0),
                        daily.getJSONArray("temperature_2m_min").getDouble(0),
                        current.optInt("weather_code", daily.getJSONArray("weather_code").optInt(0, 0)),
                        current.optInt("is_day", 1) == 1, System.currentTimeMillis());
                if (cityKey.equals(getCity(app).key())) {
                    saveWeather(app, result);
                    FestivalWidgetProvider.updateAll(app);
                }
            } catch (Exception e) {
                failure = e;
            } finally {
                synchronized (callbacks) {
                    PENDING_CALLBACKS.remove(cityKey, callbacks);
                    completedCallbacks = new ArrayList<>(callbacks);
                    callbacks.clear();
                }
            }
            final Exception error = failure;
            final Weather delivered = cityKey.equals(getCity(app).key()) && result != null
                    ? result : getCachedWeather(app);
            for (WeatherCallback waiting : completedCallbacks) {
                MAIN.post(() -> waiting.onComplete(delivered, error));
            }
        });
    }

    private static void saveWeather(Context context, Weather weather) {
        prefs(context).edit()
                .putString("weather_city_key", weather.city.key())
                .putLong("weather_temp", Double.doubleToLongBits(weather.temperature))
                .putLong("weather_high", Double.doubleToLongBits(weather.high))
                .putLong("weather_low", Double.doubleToLongBits(weather.low))
                .putInt("weather_code", weather.code)
                .putBoolean("weather_is_day", weather.isDay)
                .putLong("weather_updated", weather.updatedAt)
                .apply();
    }

    public static void searchCities(Context context, String query, CitySearchCallback callback) {
        final Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            List<City> cities = new ArrayList<>();
            Exception failure = null;
            try {
                String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
                        + "&count=10&language=zh&format=json";
                JSONObject json = new JSONObject(readUrl(url));
                JSONArray results = json.optJSONArray("results");
                if (results != null) {
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject item = results.optJSONObject(i);
                        if (item == null) continue;
                        cities.add(new City(
                                item.optString("name"),
                                item.optString("admin1"),
                                item.optString("country"),
                                item.optDouble("latitude"),
                                item.optDouble("longitude")
                        ));
                    }
                }
            } catch (Exception e) {
                failure = e;
            }
            final List<City> found = cities;
            final Exception error = failure;
            if (callback != null) MAIN.post(() -> callback.onComplete(found, error));
        });
    }

    private static String readUrl(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(15000);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "TodayFestivalAndroid/1.5.1");
        try (InputStream stream = connection.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) output.append(line);
            return output.toString();
        } finally {
            connection.disconnect();
        }
    }

    public static String condition(int code) {
        if (code == 0) return "晴朗";
        if (code == 1) return "大致晴朗";
        if (code == 2) return "局部多云";
        if (code == 3) return "阴天";
        if (code == 45 || code == 48) return "有雾";
        if (code >= 51 && code <= 57) return "毛毛雨";
        if (code >= 61 && code <= 67) return "降雨";
        if (code >= 71 && code <= 77) return "降雪";
        if (code >= 80 && code <= 82) return "阵雨";
        if (code == 85 || code == 86) return "阵雪";
        if (code >= 95) return "雷雨";
        return "天气状况";
    }

    public static String icon(int code, boolean day) {
        if (code == 0) return day ? "☀" : "☾";
        if (code == 1 || code == 2) return day ? "⛅" : "☁";
        if (code == 3 || code == 45 || code == 48) return "☁";
        if (code >= 51 && code <= 67) return "☂";
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return "❄";
        if (code >= 80 && code <= 82) return "☂";
        if (code >= 95) return "ϟ";
        return "☁";
    }

    private static int category(int code) {
        if (code == 0) return 0;
        if (code == 1 || code == 2) return 1;
        if (code == 3 || code == 45 || code == 48) return 2;
        if (code >= 51 && code <= 67) return 3;
        if (code >= 80 && code <= 82) return 3;
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return 4;
        if (code >= 95) return 5;
        return 2;
    }

    public static int backgroundResource(Weather weather) {
        int type = weather == null ? 0 : category(weather.code);
        boolean day = weather == null || weather.isDay;
        int[][] resources = {
                { R.drawable.weather_bg_clear_day, R.drawable.weather_bg_clear_night },
                { R.drawable.weather_bg_cloud_day, R.drawable.weather_bg_cloud_night },
                { R.drawable.weather_bg_overcast_day, R.drawable.weather_bg_overcast_night },
                { R.drawable.weather_bg_rain_day, R.drawable.weather_bg_rain_night },
                { R.drawable.weather_bg_snow_day, R.drawable.weather_bg_snow_night },
                { R.drawable.weather_bg_storm_day, R.drawable.weather_bg_storm_night }
        };
        return resources[type][day ? 0 : 1];
    }

    public static int[] backgroundColors(Weather weather) {
        int type = weather == null ? 0 : category(weather.code);
        boolean day = weather == null || weather.isDay;
        int[][] values = {
                { Color.rgb(56, 151, 221), Color.rgb(20, 48, 91) },
                { Color.rgb(94, 155, 198), Color.rgb(42, 67, 104) },
                { Color.rgb(113, 145, 169), Color.rgb(41, 57, 78) },
                { Color.rgb(63, 119, 164), Color.rgb(24, 48, 80) },
                { Color.rgb(148, 190, 219), Color.rgb(42, 67, 104) },
                { Color.rgb(53, 78, 122), Color.rgb(20, 31, 59) }
        };
        int start = values[type][day ? 0 : 1];
        int end;
        if (day) {
            end = type == 0 ? Color.rgb(125, 195, 239)
                    : type == 1 ? Color.rgb(159, 196, 219)
                    : type == 2 ? Color.rgb(166, 190, 207)
                    : type == 3 ? Color.rgb(117, 165, 198)
                    : type == 4 ? Color.rgb(207, 228, 241) : Color.rgb(92, 119, 168);
        } else {
            end = type == 0 ? Color.rgb(48, 72, 117)
                    : type == 1 ? Color.rgb(61, 83, 121)
                    : type == 2 ? Color.rgb(56, 69, 91)
                    : type == 3 ? Color.rgb(40, 65, 99)
                    : type == 4 ? Color.rgb(67, 91, 130) : Color.rgb(37, 46, 78);
        }
        return new int[] { start, end };
    }

    public static int themeColor(Context context) {
        return prefs(context).getInt("theme_color", Color.rgb(45, 126, 194));
    }

    public static int themeAlpha(Context context) {
        return Math.max(0, Math.min(100, prefs(context).getInt("theme_alpha", 12)));
    }

    public static int backgroundMode(Context context) {
        return prefs(context).getInt("background_mode", 0);
    }

    public static void saveTheme(Context context, int color, int alpha, int mode) {
        prefs(context).edit().putInt("theme_color", color)
                .putInt("theme_alpha", Math.max(0, Math.min(100, alpha)))
                .putInt("background_mode", mode == 1 ? 1 : 0).apply();
        FestivalWidgetProvider.updateAll(context);
    }

    public static String temperature(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "--°";
        return Math.round(value) + "°";
    }

    public static String highLow(Weather weather) {
        if (weather == null) return "最高 --° · 最低 --°";
        return "最高 " + temperature(weather.high) + " · 最低 " + temperature(weather.low);
    }
}
