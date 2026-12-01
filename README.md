# Minecraft.2D

The Maven project contains a basic grid-world model with `Player`, `World`, and `Block` classes based on the UML diagram. Its JavaFX inventory demo has nine selectable slots; matching blocks stack up to 64 per stack, and number keys 1-9 select a slot. Use the "Place selected block" button to place the selected block. The project requires JDK 25 (LTS), and JavaFX dependencies are configured at version 23. From the `demo` directory, run `mvn javafx:run`.

From the `demo` directory, run `mvn verify site` to run the JUnit tests, enforce at least 60% line coverage, and generate the JaCoCo and Javadoc reports at `target/site/jacoco/index.html` and `target/site/reports/apidocs/index.html`. Surefire test failures stop the build before the site reports are generated.
