# Cathedral of the Dead

A Metroid-style 2D platformer in Java Swing. Explore a mansion and fight the undead with an assortment of tools.

## Requirements

- JDK 17 or newer
- For the tests only: the JUnit Platform Console Standalone jar (`junit-platform-console-standalone-1.14.3.jar`), download into `lib/`

## Compile and run

```bash
javac -cp junit-platform-console-standalone-1.14.3.jar *.java
java Main.java
```

## Run the tests

```bash
javac -cp junit-platform-console-standalone-1.14.3.jar *.java
java -jar junit-platform-console-standalone-1.14.3.jar execute -cp . --scan-class-path
```

## Controls

| Action | Key |
| :----: | :-: |
| Move   | A / D |
| Aim    | W / A / S / D |
| Jump   | Space |
| Shoot Crossbow | J |
| Throw Flask | k |
| Save at Save Stone | E |