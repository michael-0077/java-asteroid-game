# Asteroid Game - JavaFX

A classic asteroid-style arcade game built with Java and JavaFX.

## Files

- `AsteroidGame.java` - Main application class with game loop and rendering
- `GameObject.java` - Abstract base class for all game entities
- `Ship.java` - Player's spaceship with thrust and rotation
- `Asteroid.java` - Procedurally generated asteroids that split when hit
- `Bullet.java` - Projectiles fired by the ship
- `Particle.java` - Visual effects for explosions and thrust

## Requirements

- Java 11 or higher
- JavaFX SDK (if not bundled with your JDK)

## How to Compile and Run

### If using JDK with JavaFX bundled (e.g., Liberica Full JDK, Azul Zulu FX):

```bash
# Compile all files
javac *.java

# Run the game
java AsteroidGame
```

### If using standard JDK (JavaFX separate):

```bash
# Set path to your JavaFX SDK
export PATH_TO_FX=/path/to/javafx-sdk/lib

# Compile
javac --module-path $PATH_TO_FX --add-modules javafx.controls *.java

# Run
java --module-path $PATH_TO_FX --add-modules javafx.controls AsteroidGame
```

### Using Maven (alternative)

Create a `pom.xml` with JavaFX dependencies and run:

```bash
mvn javafx:run
```

## Controls

| Key | Action |
|-----|--------|
| W / ↑ | Thrust forward |
| S / ↓ | Thrust backward |
| A / ← | Rotate left |
| D / → | Rotate right |
| SPACE | Shoot |
| ENTER | Restart (when game over) |

## Gameplay

- Destroy all asteroids to advance to the next level
- Large asteroids split into 2 medium asteroids when hit
- Medium asteroids split into 2 small asteroids when hit
- Small asteroids are destroyed completely
- You have 3 lives - colliding with an asteroid costs a life
- After respawning, you have brief invincibility (ship flickers)
- Score increases based on asteroid size destroyed

## Features

- Procedurally generated asteroid shapes
- Screen wrapping for all objects
- Particle effects for thrust and explosions
- Progressive difficulty (more asteroids each level)
- Smooth 60 FPS gameplay using AnimationTimer
