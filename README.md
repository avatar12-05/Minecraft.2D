# Minecraft.2D

The Maven project contains a basic grid-world model with `Player`, `World`, and `Block` classes based on the UML diagram. The `Main` class demonstrates world generation, player movement, breaking a block, and placing a block. It requires JDK 25 (LTS), and the JavaFX dependencies are configured at version 23. From the `demo` directory, run `mvn javafx:run`.

From the `demo` directory, run `mvn verify site` to run the JUnit tests, enforce at least 60% line coverage, and generate the JaCoCo and Javadoc reports at `target/site/jacoco/index.html` and `target/site/reports/apidocs/index.html`. Surefire test failures stop the build before the site reports are generated.
