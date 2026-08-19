# Real Estate Manager Pro

Desktop real-estate management application written in Java Swing.

## Features
- Add, edit and delete houses, apartments, commercial properties, farms and villas
- Search and filter by name, price, type and rent/sale status
- Sort table data and view property statistics
- Undo the latest deletion
- Persistent local storage: changes are automatically saved between launches

## Requirements
- Java 17 or newer recommended

## Run from source
On macOS/Linux:

```sh
./build.sh
./run.sh
```

On Windows, compile the `src/project` Java sources in Eclipse/IntelliJ, or use the included Eclipse project.

## Build a distributable JAR

```sh
./build.sh
```

The runnable application is created at `dist/RealEstateManager.jar` and can be started with:

```sh
java -jar dist/RealEstateManager.jar
```

## Data
User property data is saved automatically to:

`~/.real-estate-manager/properties.dat`

The first launch starts with sample properties. Later launches restore the user's saved data.

## Next packaging step
Use JDK `jpackage` to create a native Windows installer (`.exe`/`.msi`) or macOS/Linux package. A Windows build should normally be produced on Windows.
