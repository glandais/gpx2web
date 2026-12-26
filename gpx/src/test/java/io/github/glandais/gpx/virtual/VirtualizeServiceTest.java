package io.github.glandais.gpx.virtual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eu.lestard.easydi.EasyDI;
import io.github.glandais.gpx.data.GPXPath;
import io.github.glandais.gpx.data.GPXPathType;
import io.github.glandais.gpx.data.Point;
import io.github.glandais.gpx.virtual.maxspeed.MaxSpeedComputer;
import io.github.glandais.gpx.virtual.power.PowerComputer;
import io.github.glandais.gpx.virtual.power.aero.aero.AeroProviderConstant;
import io.github.glandais.gpx.virtual.power.aero.wind.WindProviderNone;
import io.github.glandais.gpx.virtual.power.cyclist.PowerProviderConstant;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class VirtualizeServiceTest {

    private static final int POINTS = 6;

    private final EasyDI easyDI = new EasyDI();

    /**
     * Two consecutive points at the same place share the same cumulated distance. The index lookup
     * used to miss such a distance and send the rider back to the start, forever.
     */
    @Test
    void consecutiveDuplicatePointsDoNotSendTheRiderBackToTheStart() {
        for (int duplicated = 0; duplicated < POINTS; duplicated++) {
            GPXPath path = pathWithDuplicateAt(duplicated);
            double expectedDist = path.getDist();

            assertTimeoutPreemptively(Duration.ofSeconds(10), () -> virtualize(path), "duplicated point " + duplicated);

            assertEquals(expectedDist, path.getDist(), 1.0);
            double[] dists = path.getDists();
            for (int i = 1; i < dists.length; i++) {
                assertTrue(dists[i] >= dists[i - 1]);
            }
        }
    }

    @Test
    void getDtRejectsADistanceThatDoesNotMoveForward() {
        PowerComputer powerComputer = easyDI.getInstance(PowerComputer.class);
        for (double dx : new double[] {-8050.0, 0.0, Double.NaN}) {
            assertTimeoutPreemptively(
                    Duration.ofSeconds(10),
                    () -> assertThrows(IllegalArgumentException.class, () -> powerComputer.getDt(-7.7, 81.0, 1.6, dx)));
        }
    }

    private void virtualize(GPXPath path) {
        Course course = new Course(
                path,
                Instant.parse("2026-01-01T10:00:00Z"),
                Cyclist.getDefault(),
                Bike.getDefault(),
                new PowerProviderConstant(),
                new WindProviderNone(),
                new AeroProviderConstant());
        easyDI.getInstance(MaxSpeedComputer.class).computeMaxSpeeds(course);
        easyDI.getInstance(VirtualizeService.class).virtualizeTrack(course);
        path.computeArrays();
    }

    private GPXPath pathWithDuplicateAt(int duplicated) {
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < POINTS; i++) {
            points.add(point(i));
            if (i == duplicated) {
                points.add(point(i));
            }
        }
        GPXPath path = new GPXPath("duplicate", GPXPathType.TRACK);
        path.setPoints(points);
        return path;
    }

    private Point point(int i) {
        // about 10 m between points
        Point point = new Point();
        point.setLat(Math.toRadians(45.0 + i * 0.00009));
        point.setLon(Math.toRadians(5.0));
        point.setEle(100.0);
        point.setInstant(Instant.EPOCH, Instant.EPOCH.plusSeconds(i));
        return point;
    }
}
