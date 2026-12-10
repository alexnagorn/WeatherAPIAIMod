package utils;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Utilities")
@Feature("Temperature conversion")
@Story("Kelvin ↔ Celsius")
@DisplayName("Temperature conversion tests")
class TemperatureConverterTest {

    static Stream<Arguments> kelvinToCelsiusCases() {
        return Stream.of(
                Arguments.of(273.15f, 0f, "water freezing point"),
                Arguments.of(298.15f, 25f, "room temperature"),
                Arguments.of(373.15f, 100f, "water boiling point"),
                Arguments.of(0.15f, -273f, "absolute zero")
        );
    }

    @ParameterizedTest(name = "K → °C: {0} K = {1} °C ({2})")
    @MethodSource("kelvinToCelsiusCases")
    @DisplayName("Kelvin to Celsius conversion")
    @Description("Verifies temperature conversion from Kelvin to Celsius for characteristic points")
    @Severity(SeverityLevel.NORMAL)
    void testKelvinToCelsius(float kelvin, float expectedCelsius, String description) {
        float actual = convertKelvinToCelsius(kelvin);
        Allure.attachment("Conversion result",
                kelvin + " K -> " + actual + " °C (expected " + expectedCelsius + " °C)");
        assertEquals(expectedCelsius, actual, 0.001f);
    }

    static Stream<Arguments> celsiusToKelvinCases() {
        return Stream.of(
                Arguments.of(0f, 273.15f),
                Arguments.of(25f, 298.15f),
                Arguments.of(100f, 373.15f),
                Arguments.of(-40f, 233.15f)
        );
    }

    @ParameterizedTest(name = "°C → K: {0} °C = {1} K")
    @MethodSource("celsiusToKelvinCases")
    @DisplayName("Celsius to Kelvin conversion")
    @Description("Verifies temperature conversion from Celsius to Kelvin")
    @Severity(SeverityLevel.NORMAL)
    void testCelsiusToKelvin(float celsius, float expectedKelvin) {
        float actual = convertCelsiusToKelvin(celsius);
        Allure.attachment("Conversion result",
                celsius + " °C -> " + actual + " K (expected " + expectedKelvin + " K)");
        assertEquals(expectedKelvin, actual, 0.01f);
    }

    static Stream<Arguments> roundTripCases() {
        return Stream.of(
                Arguments.of(-40f),
                Arguments.of(-10f),
                Arguments.of(0f),
                Arguments.of(20f),
                Arguments.of(37f),
                Arguments.of(100f)
        );
    }

    @ParameterizedTest(name = "Round-trip: {0} °C → K → °C")
    @MethodSource("roundTripCases")
    @DisplayName("Round-trip conversion °C → K → °C")
    @Description("Verifies that double conversion returns original value (with rounding precision)")
    @Severity(SeverityLevel.NORMAL)
    void testRoundTripConversion(float celsius) {
        float kelvin = convertCelsiusToKelvin(celsius);
        float backToCelsius = convertKelvinToCelsius(kelvin);
        Allure.attachment("Round-trip",
                celsius + " °C -> " + kelvin + " K -> " + backToCelsius + " °C");
        assertEquals(celsius, backToCelsius, 0.001f);
    }

    @Step("Convert {kelvin} K → °C")
    private float convertKelvinToCelsius(float kelvin) {
        return TemperatureConverter.kelvinToCelsius(kelvin);
    }

    @Step("Convert {celsius} °C → K")
    private float convertCelsiusToKelvin(float celsius) {
        return TemperatureConverter.celsiusToKelvin(celsius);
    }
}
