# Intelligent Asteroid Shooter

Classic ATARI-like asteroid shooter game with an AI twist -- in additional to Single Player mode, you can train your very own neural network that will take control of the ship. 

## Installation

This is a Java desktop application written with JavaFX. You need JDK 21 or newer; Maven and JavaFX are downloaded automatically by the included Maven wrapper. From the repository root, run the app with
```
./mvnw javafx:run          # Windows: mvnw.cmd javafx:run
```
or build the jar (this also runs the tests) and launch it, still from the repository root (the game's databases are stored in `src/main/resources/.../DBs`):
```
./mvnw package
java --add-modules javafx.controls,javafx.fxml --module-path target/dependency-jars -jar target/Intelligent-Asteroids-Shooter-1.0-SNAPSHOT.jar
```

### Project layout
All packages live under `root.intelligentasteroidsshooter`:
- `game` – the game rules and physics, independent of JavaFX (used for play, training and tests)
- `ai` – neural network, observations, the evolutionary trainer and the network pilot
- `persistence` – the H2 databases: saved networks and the single-player record table
- `ui` – the JavaFX windows; `Navigator` opens them
  - `ui.common` – rendering of a game, the fixed-rate game loop, images and shared styles
  - `ui.menu` – the start screen
  - `ui.singleplayer` – ship and difficulty selection, the game, the game-over screen with the record table
  - `ui.training` – the training window: training runs on a background thread while the best network so far plays in the game pane

## Descriptiion
### Single Player

The single player mode was inspired by the exercise that comes from [MOOC Java Programming II course](https://java-programming.mooc.fi/part-14/3-larger-application-asteroids). After selecting your ship and game difficulty level, try shooting as much asteroids as you can and immortalize your name in the table of records. The later was implemented with use of H2 Database. 

![](https://github.com/RusFortunat/Intelligent-Asteroids-Shooter/blob/main/docs/Single-Player-mode-480.gif)

### Train Neural Networks with the Evolutionary Algorithm

In our implementation, the neural network receives information about the ship surroundings and whether the ship is close to the screen edges where asteroids spawn. The neural network processes the input using regular forward-propagation with ReLU activation and produces probabilities of the ship to choose a certain orientation. 

![](https://github.com/RusFortunat/Intelligent-Asteroids-Shooter/blob/main/docs/schematics.png)

We train the neural networks by using the following implementation of **Evolutionary Algorithm**:
1. Create a collection of different networks with random parameters 
2. Let the networks stir the ship and estimate their individual performances
3. Select top 25% networks that perform better and discard the rest
4. Generate new "child" networks via crossover: pick two successful "parents" and create a new set of parameters by randomly picking the same parameters from parent1 or parent2.
5. Mutate the neural network parameters of all networks by some small amount
6. Repeat 2-5

If all works well, you should see the average performance of the network population steadily growing, as in this sample video:

![](https://github.com/RusFortunat/Intelligent-Asteroids-Shooter/blob/main/docs/trainAI-mode.gif)

## Author
Ruslan Mukhamadiarov

## License
This project is licensed under the MIT License - see the LICENSE.md file for details
