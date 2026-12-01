# Minecraft.2D

The Maven project contains a basic grid-world model with `Player`, `World`, and `Block` classes based on the UML diagram. Its JavaFX app opens with a home screen to create a new world, load the most recently saved world, or quit. Worlds autosave locally when returning to the menu or closing the app. In the game screen, use WASD to move, click blocks to mine them, and click empty cells to place the selected block. The nine-slot inventory uses number keys 1-9 to select blocks; matching blocks stack up to 64 per slot. The project requires JDK 25 (LTS), and JavaFX dependencies are configured at version 23. From the `demo` directory, run `mvn javafx:run`.

From the `demo` directory, run `mvn verify site` to run the JUnit tests, enforce at least 60% line coverage, and generate the JaCoCo and Javadoc reports at `target/site/jacoco/index.html` and `target/site/reports/apidocs/index.html`. Surefire test failures stop the build before the site reports are generated.
