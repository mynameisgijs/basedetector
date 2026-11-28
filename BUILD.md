# Base Detector — Build Instructions

## Requirements
- Java 21 (JDK, not JRE) — https://adoptium.net/
- Internet connection (Gradle downloads deps on first build)

## Build
```
cd basedetector/
# Linux/Mac:
chmod +x gradlew
./gradlew build

# Windows:
gradlew.bat build
```

## Output
`build/libs/basedetector-1.0.0.jar`

## Install
1. Install Fabric Loader for Minecraft 1.21.1 — https://fabricmc.net/use/installer/
2. Install Fabric API — https://modrinth.com/mod/fabric-api
3. Drop `basedetector-1.0.0.jar` into `.minecraft/mods/`
4. Launch Minecraft 1.21.1 with Fabric profile

## In-Game
- Press B to open the GUI
- Chunk Detection: look at any chunk within 4-chunk radius — % label appears
  - Green = low confidence, Orange = medium, Red = high
- Block ESP: type a block ID (e.g. minecraft:chest), hit Add Block
  - Purple outlines appear on matching blocks within 128 blocks
- Scoring: chests/furnaces/crafting tables = 8pts, torches/planks = 1pt
