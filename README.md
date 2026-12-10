# Weather API tests

API test suite for the OpenWeather current-weather endpoint. The project uses Java 21, Maven, Cucumber, Serenity and Allure.

## API key

The key is read from the `OPENWEATHER_API_KEY` environment variable or the `-Dopenweather.api.key` JVM property.

**Option 1 — set the env variable once:**

```powershell
# template
[Environment]::SetEnvironmentVariable("OPENWEATHER_API_KEY", "your_key", "User")

# example
[Environment]::SetEnvironmentVariable("OPENWEATHER_API_KEY", "fcc32f473943db98c975b7c08ed5c318", "User")

#restart IDE

#check variable in powershell
$env:OPENWEATHER_API_KEY
```

**Option 2 — run tests in one command:**

```powershell
# template
mvn test "-Dopenweather.api.key=your_key"

# example
mvn test "-Dopenweather.api.key=fcc32f473943db98c975b7c08ed5c318"
```

## Local run

1. Install JDK 21 and Maven 3.9+.
2. Configure the API key using one of the options above.
3. Run `mvn test` (or `mvn verify` for the full suite).

PowerShell example:

```powershell
$env:OPENWEATHER_API_KEY = 'your_key'
mvn verify
```

## Docker

```powershell
$env:OPENWEATHER_API_KEY = 'your_key'
docker compose -f docker/docker-compose.yml up --build --abort-on-container-exit
```

The test reports are written to `target/surefire-reports` and `allure-results`.

## CI

The GitHub Actions workflow requires the repository secret `OPENWEATHER_API_KEY`.
