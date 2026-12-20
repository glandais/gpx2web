# Migrating from gpx2web to vcyclist

gpx2web is deprecated. Its replacement is [vcyclist](https://github.com/glandais/vcyclist), a Kotlin
Multiplatform library that covers the same ground (GPX and FIT, elevation, climbs, maps, virtual
cyclist) and is usable from Java.

| gpx2web | vcyclist |
|---|---|
| `io.github.glandais.gpx2web:gpx` | `vcyclist-engine-jvm`, `vcyclist-fit-jvm`, `vcyclist-map` on Maven Central: [Java library](#java-library) |
| `gpxtools-cli` | `vcyclist-cli-<version>-all.jar` from the [releases](https://github.com/glandais/vcyclist/releases): [command line](#command-line) |
| `gpx-web` | the [browser app](https://glandais.github.io/vcyclist) or the HTTP API: [web application](#web-application) |

Some features have no equivalent: see [What is missing](#what-is-missing).

Everything here was checked against gpx2web 1.5.2 and vcyclist 6.15.0: the Java blocks were compiled
against the artifacts on Maven Central and run on real GPX files, as were the vcyclist command and
the HTTP request.

## Java library

vcyclist needs **Java 21** (gpx2web: 17).

### Dependencies

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.glandais</groupId>
      <artifactId>vcyclist-bom</artifactId>
      <version>6.15.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency>
    <groupId>io.github.glandais</groupId>
    <artifactId>vcyclist-engine-jvm</artifactId>
  </dependency>
  <!-- only for FIT export -->
  <dependency>
    <groupId>io.github.glandais</groupId>
    <artifactId>vcyclist-fit-jvm</artifactId>
  </dependency>
  <!-- only for map images -->
  <dependency>
    <groupId>io.github.glandais</groupId>
    <artifactId>vcyclist-map</artifactId>
  </dependency>
</dependencies>
```

**Migrating step by step?** Both libraries can share a classpath, except for FIT: gpx2web brings
`com.garmin:fit` and vcyclist brings `fit-kotlin-sdk`, which define the same `com.garmin.fit` classes.
With both, vcyclist's FIT export fails with a `NoSuchFieldError`. When you move FIT export to
vcyclist, exclude `com.garmin:fit` from the gpx2web dependency (gpx2web's `FitFileWriter` then stops
working):

```xml
<dependency>
  <groupId>io.github.glandais.gpx2web</groupId>
  <artifactId>gpx</artifactId>
  <version>1.5.2</version>
  <exclusions>
    <exclusion>
      <groupId>com.garmin</groupId>
      <artifactId>fit</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

### What changes in the code

- **Nothing to inject.** The Spring / CDI beans become static functions in `…Jvm` classes. Keep one
  `ElevationProvider` for the whole application: it holds the tile cache.
- **Paths are not modified in place.** Every step returns a new `Path`; use the return value.
- **No `Point` object.** A `Path` is a set of arrays, read with `path.speed(i)`.
- **Time starts at 0.** The start instant is given when you export, not when you simulate.

<details>
<summary>Imports used by the vcyclist examples below</summary>

```java
import io.github.glandais.elevation.ElevationProvider;
import io.github.glandais.elevation.ElevationProviderJvm;
import io.github.glandais.elevation.ElevationSource;
import io.github.glandais.engine.Bike;
import io.github.glandais.engine.Course;
import io.github.glandais.engine.CoursePhysics;
import io.github.glandais.engine.Cyclist;
import io.github.glandais.engine.EngineModelJvm;
import io.github.glandais.engine.EnhanceOptions;
import io.github.glandais.engine.EnhancerJvm;
import io.github.glandais.engine.climb.Climb;
import io.github.glandais.engine.climb.ClimbDetectorJvm;
import io.github.glandais.engine.gpx.GpxDocument;
import io.github.glandais.engine.gpx.GpxFromPathJvm;
import io.github.glandais.engine.gpx.GpxParserJvm;
import io.github.glandais.engine.gpx.GpxPowerSource;
import io.github.glandais.engine.gpx.GpxToPathJvm;
import io.github.glandais.engine.gpx.GpxTrack;
import io.github.glandais.engine.gpx.GpxWriterJvm;
import io.github.glandais.engine.io.TabularWritersJvm;
import io.github.glandais.engine.path.Path;
import io.github.glandais.engine.path.PathSimplifierJvm;
import io.github.glandais.engine.path.PointPerDistance;
import io.github.glandais.engine.path.PointPerSecond;
import io.github.glandais.engine.physics.CyclistPowerProvider;
import io.github.glandais.engine.physics.PowerModel;
import io.github.glandais.engine.physics.Wind;
import io.github.glandais.engine.physics.WindProviderConstant;
import io.github.glandais.fit.PathToFitJvm;
import io.github.glandais.map.MapFactoriesJvm;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
```

</details>

### Read, simulate, write

Before:

```java
void virtualize(File in, File out) throws Exception {
    GPX gpx = gpxFileReader.parseGPX(in);
    gpxEnhancer.virtualize(gpx, true); // mutates gpx
    System.out.println(gpx.getDist() + " m, D+ " + gpx.getReportedTotalElevation() + " m");
    gpxFileWriter.writeGPX(gpx, out, true);
}
```

After:

```java
// One provider for the application: it holds the tile cache.
private final ElevationProvider elevation =
        ElevationProviderJvm.newElevationProvider(ElevationSource.MAPTERHORN);

void virtualize(File in, File out, Instant start) throws IOException {
    GpxDocument gpx = GpxParserJvm.parse(Files.readString(in.toPath())); // UTF-8 only
    List<Path> paths = GpxToPathJvm.tracksAsPaths(gpx);
    EnhanceOptions options = EngineModelJvm.enhanceOptions(
            true, true, true, true, EngineModelJvm.simplifyPathOptions(true, 3.0)); // 3 m, as gpx2web
    List<Path> enhanced = EnhancerJvm.enhanceCoursesBlocking(paths, elevation, options); // new paths

    double dist = enhanced.stream().mapToDouble(Path::getTotalDistance).sum();
    double gain = enhanced.stream().mapToDouble(Path::getReportedElevationGain).sum();
    System.out.println(dist + " m, D+ " + gain + " m");

    GpxDocument result = GpxFromPathJvm.toGpxDocument(
            enhanced,
            gpx.getName(),
            gpx.getTracks().stream().filter(t -> !t.getPoints().isEmpty()).map(GpxTrack::getName).toList(),
            gpx.getWaypoints(),
            kotlin.time.Instant.Companion.fromEpochMilliseconds(start.toEpochMilli()),
            GpxPowerSource.COMPUTED); // the simulated power, as gpx2web wrote
    Files.writeString(out.toPath(), GpxWriterJvm.write(result));
}
```

- **Always pass the start instant.** Without it, GPX timestamps are in 1970. gpx2web chose the next
  morning at 8:00 in the time zone of the first point; compute that yourself if you need it.
- **Choose the power to write.** `<power>` holds the power of the source file by default.
  `GpxPowerSource.COMPUTED` gives the simulated power, as gpx2web did. The shorter
  `GpxWriterJvm.write(path)` does not have this option.
- `tracksAsPaths` returns one path per `<trk>`. gpx2web made one per `<trkseg>`: use
  `segmentsAsPaths` to keep that, but the names then no longer match the tracks.
- `Files.readString` fails on a file that is not UTF-8, while gpx2web followed the encoding declared in
  the XML. Decode such files with their own charset before parsing.

### Configure the rider, bike, wind and power

Before:

```java
void ride(GPXPath path, Instant start) {
    Course course = new Course(
            path,
            start,
            new Cyclist(75, 250, false, 0.4, 0.7, 0.5, 35, 90),
            new Bike(0.004, 0.05, 0.07, 0.35, 0.976),
            new PowerProviderConstant(),
            new WindProviderConstant(new Wind(5, Math.toRadians(90))),
            new AeroProviderConstant());
    gpxEnhancer.virtualize(course, false);
}
```

After:

```java
Path ride(Path path) {
    Cyclist cyclist = EngineModelJvm.cyclist(75, 0.4, 0.7, 0.5, 35, 90); // no power, no harmonics
    Bike bike = EngineModelJvm.bike(0.004, 0.05, 0.07, 0.35, 0.976);
    Course course = EngineModelJvm.course(path, cyclist, bike);
    CoursePhysics physics = EngineModelJvm.coursePhysics(
            course,
            EngineModelJvm.cyclistPowerSpec(PowerModel.CONSTANT, 250).toProvider(),
            new WindProviderConstant(new Wind(5, Math.toRadians(90))));
    EnhanceOptions options = EngineModelJvm.enhanceOptions(
            true, true, true, true, EngineModelJvm.simplifyPathOptions(false));
    return EnhancerJvm.enhanceCourseBlocking(physics, options, elevation);
}
```

- Power is no longer a property of `Cyclist`. The order of the other arguments is unchanged: mass,
  braking, Cd, A, lean angle, maximum speed. Harmonics are an argument of `cyclistPowerSpec`.
- Wind is unchanged: m/s and radians.
- Call `EnhancerJvm.enhanceCourseDefaultBlocking(path)` for the default rider without elevation
  correction. `enhanceCourseBlocking` throws if `fixElevation` is on and no provider is given.
- `coursePhysics` uses a constant air density of 1.225 kg/m³ like gpx2web, while the
  `enhanceCourseDefault…` and `enhanceCourses…` functions estimate it from the altitude. Pass
  `RhoProviderEstimate.INSTANCE` as the fourth argument of `coursePhysics` to get the same in both.

### Read the points

Before:

```java
void print(GPXPath path) {
    for (Point p : path.getPoints()) {
        System.out.println(p.getLatDeg() + " " + p.getLonDeg() + " " + p.getEle()
                + " " + p.getSpeed() * 3.6 + " km/h " + p.getPower() + " W " + p.getInstant());
    }
}
```

After:

```java
void print(Path path, Instant start) {
    for (int i = 0; i < path.getSize(); i++) {
        System.out.println(path.latitudeDeg(i) + " " + path.longitudeDeg(i) + " " + path.elevation(i)
                + " " + path.speed(i) * 3.6 + " km/h " + path.pComputedPower(i) + " W "
                + start.plusMillis((long) path.time(i)));
    }
}
```

`path.latitude(i)` and `path.longitude(i)` are in **radians**; use `latitudeDeg` and `longitudeDeg`.
A missing value is `NaN` rather than `null`.

### CSV, JSON, FIT and climbs

Before:

```java
void export(GPX gpx, GPXPath path, File dir) throws IOException {
    csvFileWriter.writeGPXPath(path, new File(dir, "ride.csv"));
    jsonFileWriter.writeGPXPath(path, new File(dir, "ride.json"));
    fitFileWriter.writeGPX(gpx, new File(dir, "ride.fit"));
    for (Climb climb : climbDetector.getClimbs(path)) {
        System.out.println(climb.startDist() + " m, " + climb.grade() + " %");
    }
}
```

After:

```java
void export(Path path, Instant start, File dir) throws IOException {
    Files.writeString(new File(dir, "ride.csv").toPath(), TabularWritersJvm.writeCsv(path));
    Files.writeString(new File(dir, "ride.json").toPath(), TabularWritersJvm.writeJson(path));
    Files.write(new File(dir, "ride.fit").toPath(),
            PathToFitJvm.toFitBytes(path, "My ride", start.toEpochMilli()));
    for (Climb climb : ClimbDetectorJvm.detect(path)) {
        System.out.println(climb.getStartDistanceM() + " m, " + climb.getAverageGrade() * 100 + " %");
    }
}
```

Check whatever reads these files:

| | gpx2web | vcyclist |
|---|---|---|
| Latitude and longitude in CSV and JSON | degrees | **radians** |
| CSV separator | `;` | `,` (see `TabularWritersJvm.csvOptions`) |
| CSV and JSON names | `lat`, `ele`, `dist`, `speed_max`… | `latitude`, `elevation`, `distance`, `speedMax`… |
| JSON layout | one object per point, under `points` | one array per field |
| Climb grades | percent (`8.3`) | **ratio** (`0.083`) |

### Maps

Before:

```java
void maps(GPX gpx, File dir, String tileUrl) throws IOException {
    tileMapProducer.createTileMap(new File(dir, "map.png"), gpx, tileUrl, 0.2, 1024, 768);
    srtmMapProducer.createSRTMMap(new File(dir, "relief.png"), gpx, 1024, 0.2);
}
```

After:

```java
void maps(List<Path> paths, File cache, File dir, String tileUrl) throws IOException {
    MapFactoriesJvm.tileMapProducer(cache)
            .createTileMap(new File(dir, "map.png"), paths, tileUrl, 0.2, null, 1024, 768, null,
                    List.of(java.awt.Color.RED));
    MapFactoriesJvm.srtmMapProducer(elevation)
            .createSrtmMap(new File(dir, "relief.png"), paths, 1024, 0.2);
}
```

### Single steps

`GPXPerDistance`, `GPXPerSecond` and `GPXFilter` become:

```java
Path resample(Path path) {
    Path dense = PointPerDistance.INSTANCE.compute(path, -1.0, 10.0);
    Path oneHz = PointPerSecond.INSTANCE.computeOnePointPerSecond(dense);
    return PathSimplifierJvm.simplify(oneHz, 3.0);
}
```

The default simplification tolerance is 3 m in gpx2web and 10 m in the vcyclist pipeline.

### Custom power

A `CyclistPowerProvider` can be a lambda. This one replaces `PowerCurvePowerProvider` from `gpx-web`;
pass the result to `EngineModelJvm.coursePhysics`:

```java
/** gpx-web's PowerCurvePowerProvider: watts by distance (m), linearly interpolated. */
static CyclistPowerProvider powerCurve(NavigableMap<Double, Double> wattsByDistance) {
    return (course, path, i) -> {
        double d = path.distance(i);
        Map.Entry<Double, Double> a = wattsByDistance.floorEntry(d);
        Map.Entry<Double, Double> b = wattsByDistance.ceilingEntry(d);
        if (a == null) return b.getValue();
        if (b == null || a.getKey().equals(b.getKey())) return a.getValue();
        double ratio = (d - a.getKey()) / (b.getKey() - a.getKey());
        return a.getValue() + ratio * (b.getValue() - a.getValue());
    };
}
```

### Where each class went

| gpx2web | vcyclist |
|---|---|
| `GPXFileReader` | `GpxParserJvm`, then `GpxToPathJvm` |
| `GPXFileWriter` | `GpxFromPathJvm`, then `GpxWriterJvm` |
| `FitFileWriter` | `PathToFitJvm` |
| `CSVFileWriter`, `JsonFileWriter` | `TabularWritersJvm` |
| `GPXEnhancer` | `EnhancerJvm` |
| `GPXElevationFixer` | `ElevationCorrectionJvm`, `ElevationStepJvm` |
| `GpxElevationProvider` | `ElevationProviderJvm` |
| `ElevationGain` | `ElevationGainJvm` (already run by the pipeline) |
| `MaxSpeedComputer`, `VirtualizeService` | same names, in `io.github.glandais.engine.physics` |
| `ClimbDetector` | `ClimbDetectorJvm` |
| `TileMapProducer`, `SRTMMapProducer` | `MapFactoriesJvm` |
| `PowerProviderConstant`, `PowerProviderFromData` | `cyclistPowerSpec(PowerModel.CONSTANT, w)`, `cyclistPowerSpec(PowerModel.FROM_DATA)` |
| `PowerProviderConstantWithTiring` | `PowerModel.DURABILITY` or `CRITICAL_POWER`: different models, based on the work done above critical power instead of elapsed time |
| `GPXDataComputer.getWind` | `PathWindJvm.dominantHeadwindDirection` (its `y` axis points the other way), or `dominantHeadwindAzimuthDeg` |

The [Java guide](https://github.com/glandais/vcyclist/blob/develop/docs/guides/using-from-java.md)
describes the rest of the API.

### Results will change

Same rider (75 kg, 250 W, 5 m/s of wind), same elevation source, with the two `ride` methods above:

| File | gpx2web 1.5.2 | vcyclist 6.15.0 |
|---|---|---|
| Stelvio, 3.6 km | 634 s, D+ 131 m | 649 s, D+ 132 m |
| Pyrenees, 21 km | 3425 s, D+ 727 m | 3182 s, D+ 714 m |

The main reason is the power model. gpx2web's rider aims at an equilibrium speed: it pushes up to
three times the configured power when slower and eases off when faster. vcyclist's rider holds the
configured power. vcyclist also stops pedalling when the bike leans more than 20° and estimates turn
radii differently. Compare your own routes before you replace stored results.

## Command line

Download `vcyclist-cli-<version>-all.jar` from the
[releases](https://github.com/glandais/vcyclist/releases). `process` and `virtualize` are now a single
command, `enhance`.

`gpxtools-cli` 1.5.2 no longer starts: `--cyclist-power` is declared twice, which picocli rejects. The
comparisons below come from a local build with that and a missing bike initialisation fixed.

```bash
# before
gpxtools-cli virtualize --cyclist-power 250 --wind-speed 18 --wind-direction 90 \
    --start 2026-08-01T07:00:00Z --csv -o output ride.gpx

# after
java -jar vcyclist-cli-6.15.0-all.jar enhance ride.gpx --gpx out.gpx --csv out.csv \
    --cyclist-power 250 --wind-speed 5 --wind-direction 90 \
    --start-time 2026-08-01T07:00:00Z \
    --fix-elevation --dem-source mapterhorn --simplify-tolerance 3 \
    --cyclist-max-angle 45 --cyclist-max-speed 90 --gpx-power-source computed
```

Four things change the result without any error message:

- **`--wind-speed` is in m/s.** gpx2web divided its value by 3.6, so it was in km/h, even though its
  help says "km/s". Divide your values by 3.6.
- **Elevation correction is off by default.** Add `--fix-elevation`.
- **The default rider is different**: 35° and 100 km/h instead of 45° and 90 km/h.
- **The GPX keeps the source power by default.** Add `--gpx-power-source computed`.

| gpxtools-cli | vcyclist |
|---|---|
| `process`, `virtualize` | `enhance` |
| GPX always written under `-o` | `--gpx <file>` |
| `--csv` (flag) | `--csv <file>` |
| `--start` | `--start-time` |
| `process` without `--gpx-elevation` | `--fix-elevation` |
| `process --gpx-elevation` | nothing, this is the default |
| `--gpx-power` | `--gpx-power`, without the smoothing gpx2web applied first |
| `--elevation-gain-smooth-window` | none; `--elevation-gain-preset` and `--elevation-gain-threshold` remain |
| `export --map --map-tile-url <url>` | `export --map <file> --tile-url <url>`; the URL is now required |
| `export --map-srtm` | `export --elevation-map <file>` |
| `export --map-width`, `--map-height` | `export --width`, `--height` |
| `export --fit`, `--gpx` (flags) | `--fit <file>`, `--gpx <file>`; FIT requires `--start-time` |

The `--cyclist-*` and `--bike-*` options keep their names. `export` no longer resamples or simplifies
the track. See the [CLI reference](https://github.com/glandais/vcyclist/blob/develop/cli/README.md).

## Web application

For interactive use, open <https://glandais.github.io/vcyclist>: it runs entirely in the browser.

For programs that call the REST endpoints, vcyclist has an HTTP API. It is not published, so build it
from source with `./gradlew :api:executableJar`.

| gpx-web | vcyclist API |
|---|---|
| `POST /api/analyze` | `POST /api/v1/gpx/parse` |
| `POST /api/virtualize` | `POST /api/v1/enhance` |
| part `gpxFile` | part `gpx` |
| part `parameters` | part `request` |
| `gpxContent`, `jsonData` and `summary` in one response | one format per request: `?format=summary`, `gpx`, `json`, `csv` or `fit` |

```json
{
  "cyclist": { "massKg": 80, "maxBrakeG": 0.4, "cd": 0.7, "frontalAreaM2": 0.5, "maxLeanAngleDeg": 35, "maxSpeedKmH": 100 },
  "bike": { "crr": 0.004, "inertiaFront": 0.05, "inertiaRear": 0.07, "wheelRadiusM": 0.35, "efficiency": 0.976 },
  "wind": { "windSpeed": 5, "windDirection": 90 },
  "power": { "type": "constant", "power": 280 },
  "options": { "fixElevation": true, "demSource": "mapterhorn" }
}
```

```bash
curl -F 'gpx=@ride.gpx' -F 'request=@request.json;type=application/json' \
    'http://localhost:8080/api/v1/enhance?format=summary'
```

| `parameters` | `request` |
|---|---|
| `cyclist.weightKg`, `maxBrakeG`, `dragCoefficient`, `frontalAreaM2`, `maxAngleDeg`, `maxSpeedKmH` | `cyclist.massKg`, `maxBrakeG`, `cd`, `frontalAreaM2`, `maxLeanAngleDeg`, `maxSpeedKmH` |
| `cyclist.powerWatts`, `cyclist.harmonics` | `power.power`, `power.useHarmonics` |
| `bike.rollingResistance`, `frontWheelInertia`, `rearWheelInertia`, `wheelRadiusM`, `efficiency` | `bike.crr`, `inertiaFront`, `inertiaRear`, `wheelRadiusM`, `efficiency` |
| `wind.speedMs`, `wind.directionDeg` | `wind.windSpeed`, `wind.windDirection` |
| `startTime` (ISO 8601) | `output.gpx.startTimeEpochMs` or `output.fit.startTimeEpochMs` |
| `powerCurve` | none: use the Java library |

See the [API documentation](https://github.com/glandais/vcyclist/blob/develop/api/README.md).

## What is missing

Not available in vcyclist 6.15.0:

- a power curve by distance in the CLI and the HTTP API (in Java, see [Custom power](#custom-power));
- start time deduced from the time zone of the first point (`StartTimeProvider`);
- smoothing of power, speed and aerodynamic coefficient (`SmoothService`); elevation smoothing exists;
- `GPXDataComputer.isCrossing`, which detects a track that crosses itself;
- `OptimalSpeedService`, the equilibrium speed for a given power and grade;
- `GPXPath.getAverage`, the time-weighted average of a property.

If one of these blocks you, [open an issue](https://github.com/glandais/vcyclist/issues) on vcyclist.
