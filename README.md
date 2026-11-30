# Minecraft.2D

The Maven project contains a basic grid-world model with `Player`, `World`, and `Block` classes based on the UML diagram. The `Main` class demonstrates world generation, player movement, breaking a block, and placing a block. It requires JDK 25 (LTS), and the JavaFX dependencies are configured at version 23. From the `demo` directory, run `mvn javafx:run`.

From the `demo` directory, run `mvn verify` to run the JUnit tests and enforce at least 60% line coverage. The JaCoCo report is generated at `target/site/jacoco/index.html`.
