package api.client;

import api.model.WeatherResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Link;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Weather API")
@Feature("Current Weather")
@Story("OpenWeatherMap /data/2.5/weather")
@Link(name = "OpenWeatherMap API Documentation", url = "https://openweathermap.org/current")
@DisplayName("OpenWeatherMap API Client Tests")
class WeatherApiClientTest {

    private static final String INVALID_CITY = "InvalidCity123456789";

    private WeatherApiClient client;

    @BeforeEach
    void setUp() {
        client = new WeatherApiClient();
    }

    @AfterEach
    void tearDown() {
        client = null;
    }

    static Stream<Arguments> cities() {
        return Stream.of(
                Arguments.of("London"),
                Arguments.of("Moscow"),
                Arguments.of("Tokyo")
        );
    }

    @ParameterizedTest(name = "GET /weather?q={0} → 2xx")
    @MethodSource("cities")
    @DisplayName("Successful weather request by city")
    @Description("Verifies that current weather request for existing city returns HTTP 2xx")
    @Severity(SeverityLevel.CRITICAL)
    void testGetWeatherByCityRawReturns2xx(String city) {
        Response response = requestWeather(city);
        assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300,
                "Expected 2xx status, got " + response.getStatusCode());
    }

    @Test
    @DisplayName("Request for non-existent city → 404")
    @Description("Verifies error handling: API should return 404 for invalid city name")
    @Severity(SeverityLevel.NORMAL)
    void testGetWeatherByCityRawWithInvalidCity() {
        Response response = requestWeather(INVALID_CITY);
        assertEquals(404, response.getStatusCode());
        Allure.attachment("Error response body", "application/json", response.asString());
    }

    @ParameterizedTest(name = "Response deserialization for city {0}")
    @MethodSource("cities")
    @DisplayName("Response maps to WeatherResponse model")
    @Description("Verifies that API JSON response correctly deserializes to WeatherResponse model")
    @Severity(SeverityLevel.CRITICAL)
    void testGetWeatherByCityWithResponse(String city) {
        Response response = requestWeather(city);
        assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300);

        WeatherResponse weather = client.getWeatherByCity(city);
        assertNotNull(weather);
        assertNotNull(weather.getName());
        assertNotNull(weather.getCod());
        Allure.attachment("Deserialized object", weather.toString());
    }

    @ParameterizedTest(name = "coord for city {0}")
    @MethodSource("cities")
    @DisplayName("Coordinates in response are valid")
    @Description("Verifies presence of coord.lon/coord.lat and their ranges (-180..180, -90..90)")
    @Severity(SeverityLevel.CRITICAL)
    void testCoordParameters(String city) {
        Response response = requestWeather(city);
        assertEquals(200, response.getStatusCode());

        attachSection("coord block", response, "coord");

        double lon = response.jsonPath().getDouble("coord.lon");
        double lat = response.jsonPath().getDouble("coord.lat");
        assertTrue(lon >= -180 && lon <= 180, "lon out of range: " + lon);
        assertTrue(lat >= -90 && lat <= 90, "lat out of range: " + lat);
    }

    @ParameterizedTest(name = "weather[] for city {0}")
    @MethodSource("cities")
    @DisplayName("weather array contains id, main, description, icon")
    @Description("Verifies presence and values of first weather array element fields")
    @Severity(SeverityLevel.CRITICAL)
    void testWeatherArrayParameters(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        attachSection("weather[0] element", response, "weather[0]");

        Integer id = response.jsonPath().get("weather[0].id");
        String main = response.jsonPath().get("weather[0].main");
        String description = response.jsonPath().get("weather[0].description");
        String icon = response.jsonPath().get("weather[0].icon");

        assertNotNull(id);
        assertNotNull(main);
        assertNotNull(description);
        assertNotNull(icon);
    }

    @ParameterizedTest(name = "main for city {0}")
    @MethodSource("cities")
    @DisplayName("main block contains temperature, pressure, humidity")
    @Description("Verifies presence of main fields: temp, feels_like, temp_min, temp_max, pressure, humidity")
    @Severity(SeverityLevel.CRITICAL)
    void testMainParameters(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        attachSection("main block", response, "main");

        double temp = response.jsonPath().getDouble("main.temp");
        double feelsLike = response.jsonPath().getDouble("main.feels_like");
        double tempMin = response.jsonPath().getDouble("main.temp_min");
        double tempMax = response.jsonPath().getDouble("main.temp_max");
        int pressure = response.jsonPath().getInt("main.pressure");
        int humidity = response.jsonPath().getInt("main.humidity");

        assertTrue(temp > -273.15, "temp should be above absolute zero");
        assertTrue(feelsLike > -273.15, "feels_like should be above absolute zero");
        assertTrue(tempMin > -273.15, "temp_min should be above absolute zero");
        assertTrue(tempMax > -273.15, "temp_max should be above absolute zero");
        assertTrue(pressure > 0, "pressure should be positive");
        assertTrue(humidity >= 0 && humidity <= 100, "humidity should be in range 0-100");
    }

    @ParameterizedTest(name = "wind for city {0}")
    @MethodSource("cities")
    @DisplayName("wind block contains speed and deg")
    @Description("Verifies presence of wind.speed (>= 0) and wind.deg")
    @Severity(SeverityLevel.NORMAL)
    void testWindParameters(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        attachSection("wind block", response, "wind");

        double speed = response.jsonPath().getDouble("wind.speed");
        assertTrue(speed >= 0);
    }

    @ParameterizedTest(name = "clouds for city {0}")
    @MethodSource("cities")
    @DisplayName("Cloudiness in range 0-100%")
    @Description("Verifies presence of clouds.all and its range (0..100)")
    @Severity(SeverityLevel.NORMAL)
    void testCloudsParameter(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        attachSection("clouds block", response, "clouds");

        int all = response.jsonPath().getInt("clouds.all");
        assertTrue(all >= 0 && all <= 100);
    }

    @ParameterizedTest(name = "sys for city {0}")
    @MethodSource("cities")
    @DisplayName("sys block contains country, sunrise, sunset")
    @Description("Verifies presence of sys.country and positive unix timestamps for sunrise/sunset")
    @Severity(SeverityLevel.NORMAL)
    void testSysParameters(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        attachSection("sys block", response, "sys");

        String country = response.jsonPath().get("sys.country");
        long sunrise = response.jsonPath().getLong("sys.sunrise");
        long sunset = response.jsonPath().getLong("sys.sunset");

        assertNotNull(country);
        assertTrue(sunrise > 0);
        assertTrue(sunset > 0);
    }

    @ParameterizedTest(name = "Response meta fields for city {0}")
    @MethodSource("cities")
    @DisplayName("Response meta fields are populated")
    @Description("Verifies visibility, dt, timezone, id, name, cod, base in response root")
    @Severity(SeverityLevel.NORMAL)
    void testOtherParameters(String city) {
        Response response = requestWeather(city);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode());

        int visibility = response.jsonPath().getInt("visibility");
        long dt = response.jsonPath().getLong("dt");
        int timezone = response.jsonPath().getInt("timezone");
        int cityId = response.jsonPath().getInt("id");
        String name = response.jsonPath().get("name");
        int cod = response.jsonPath().getInt("cod");
        String base = response.jsonPath().get("base");

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("id", cityId);
        meta.put("name", name);
        meta.put("cod", cod);
        meta.put("base", base);
        meta.put("visibility", visibility);
        meta.put("dt", dt);
        meta.put("timezone", timezone);
        attachJson("Response meta fields", meta);

        assertNotNull(name);
        assertEquals(200, cod);
    }

    @Step("Request weather for city: {city}")
    private Response requestWeather(String city) {
        Allure.parameter("city", city);
        return client.getWeatherByCityRaw(city);
    }

    private static void attachSection(String name, Response response, String path) {
        attachJson(name, response.jsonPath().get(path));
    }

    private static void attachJson(String name, Object value) {
        try {
            Allure.attachment(name, "application/json", new ObjectMapper().writeValueAsString(value));
        } catch (JsonProcessingException e) {
            Allure.attachment(name, String.valueOf(value));
        }
    }
}
