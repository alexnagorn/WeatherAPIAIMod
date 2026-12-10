package api.config;

public class ApiConfig {

    private static final String BASE_URL = getOptional("API_BASE_URL", "https://api.openweathermap.org");
    private static final String API_KEY = getApiKeyValue();
    private static final String WEATHER_ENDPOINT = getOptional("WEATHER_ENDPOINT", "/data/2.5/weather");

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static String getApiKey() {
        return API_KEY;
    }

    public static String getWeatherEndpoint() {
        return WEATHER_ENDPOINT;
    }

    private static String getOptional(String name, String defaultValue) {
        String value = System.getProperty(name.toLowerCase().replace('_', '.'));
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static String getApiKeyValue() {
        String value = getOptional("OPENWEATHER_API_KEY", "");
        if (value.isBlank()) {
            throw new IllegalStateException(
                    "Set the OPENWEATHER_API_KEY environment variable or the -Dopenweather.api.key Maven property.");
        }
        return value;
    }
}
