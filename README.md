# Real-Time Currency Converter (JavaFX + Maven)

A lightweight desktop currency converter built with JavaFX and Maven. Fetches live exchange rates from ExchangeRate-API, supports 200+ currencies with flags, and includes an offline cache mode for resilience.

Badges: [build] [license] [java 21]

## Table of Contents

- Features
- Requirements
- Quickstart
- Configuration
- Build & Run
- Packaging
- Development
- Troubleshooting
- Contributing
- License

## Features

- Live rates from ExchangeRate-API
- 200+ currencies with flag icons
- Offline mode using a local cache when the network is unavailable
- Instant conversion and currency swap
- Clean MVC architecture (Model, View, Controller)

## Requirements

- JDK 21 (latest LTS)
- Apache Maven (3.6+ recommended)
- Internet connection for live rates (offline cache supported)

Tip: Use a distribution-provided OpenJDK 21 package or a tool such as SDKMAN to install/manage JDKs.

## Quickstart

1. Install JDK 21 and Maven, then ensure your IDE/project SDK is set to Java 21.
2. Get a free API key from ExchangeRate-API: https://app.exchangerate-api.com
3. Open `src/main/java/com/currencyconverter/service/ExchangeRateService.java` and replace the placeholder `YOUR_API_KEY_HERE` with your API key.
4. Build and run the app with Maven (the project uses the JavaFX Maven plugin).

Notes:

- Avoid committing your API key to version control. Consider storing it outside the repo and injecting it at runtime if you need a more secure setup.

## Configuration

- API key: Replace `YOUR_API_KEY_HERE` in `ExchangeRateService.java`.

Alternative (recommended for production):

- Modify `ExchangeRateService` to read the API key from an environment variable or a configuration file so you do not hardcode secrets in source.

## Build & Run

- Build: Use Maven to compile and package the app. The project is configured with the Maven Shade plugin to create an executable JAR.
- Run during development using the JavaFX Maven plugin integrated in the POM.

Example commands (run in a shell):

- Build the project: `mvn -U clean package`
- Run the app: `mvn javafx:run`

If you encounter JavaFX runtime errors, make sure the build is running with JDK 21 and the JavaFX version in the POM matches the JDK (this project targets JavaFX 21).

## Packaging

- The POM includes the Maven Shade plugin to produce a fat JAR. After `mvn package` the runnable JAR will be available in `target/`.
- You can distribute the JAR together with the `flags/` resources and `currencies.json` bundled in `target/classes/`.

## Development

- Open the project in your IDE (IntelliJ IDEA, Eclipse, VS Code). Set the project SDK to JDK 21.
- Use Maven lifecycle commands from the IDE or the command line to compile, run tests, and package.
- The project follows an MVC layout under `src/main/java/com/currencyconverter/`:
  - controller/ — UI controllers
  - model/ — Currency, ExchangeRate, cache classes
  - service/ — ExchangeRate fetch & caching logic
  - view/ — FXML UI files

## Troubleshooting

- "UnsupportedClassVersionError" or wrong Java version: ensure `java -version` shows Java 21 and your IDE/maven use that JDK.
- JavaFX errors (Missing JavaFX classes): check that the JavaFX version in `pom.xml` is compatible with JDK 21 (this project uses JavaFX 21) and that the JavaFX Maven plugin is used to run the app.
- No rates / API errors: verify your API key and network connectivity. Check ExchangeRate-API usage limits.
- Resource not found (flags or FXML): confirm `flags/` and `ConverterView.fxml` are available under `src/main/resources/` and packaged into `target/classes/`.

## Contributing

Contributions are welcome. Suggested workflow:

1. Fork the repository.
2. Create a feature branch.
3. Make your changes and add tests where applicable.
4. Open a pull request describing your changes.

Please avoid committing API keys or other secrets.

## License

This project is provided under the MIT License. See the `LICENSE` file for details.

---

Need any additions (screenshots, CI badges, or packaged installers)? I can add them.
# real-time-currency-converter-
