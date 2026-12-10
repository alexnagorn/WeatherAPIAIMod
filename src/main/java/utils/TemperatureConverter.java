package utils;

public class TemperatureConverter {

    public static float kelvinToCelsius(float kelvin) {
        return Math.round(kelvin - 273.15f);
    }

    public static float celsiusToKelvin(float celsius) {
        return celsius + 273.15f;
    }
}
