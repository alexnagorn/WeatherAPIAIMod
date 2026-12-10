package api.client;

import api.config.ApiConfig;
import api.model.WeatherResponse;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import io.restassured.config.HttpClientConfig;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.config;

public class WeatherApiClient {

    private String lastCity;
    private Response lastResponse;

    public Response getWeatherByCityRaw(String city) {
        lastCity = city;
        lastResponse = given()
                .baseUri(ApiConfig.getBaseUrl())
                .config(config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10_000)
                        .setParam("http.socket.timeout", 10_000)))
                .filter(new AllureRestAssured())
                .queryParam("q", city)
                .queryParam("appid", ApiConfig.getApiKey())
                .get(ApiConfig.getWeatherEndpoint());
        return lastResponse;
    }

    public WeatherResponse getWeatherByCity(String city) {
        Response response = city.equals(lastCity) && lastResponse != null
                ? lastResponse
                : getWeatherByCityRaw(city);
        return response
                .then()
                .extract()
                .as(WeatherResponse.class);
    }
}
