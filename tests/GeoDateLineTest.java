package com.qixing.hud.phone;

import com.qixing.hud.common.Geo;

/** Plain-JDK regression checks for routes near the international date line. */
public final class GeoDateLineTest {
    public static void main(String[] args) {
        double[] xy = new double[2];
        Geo.toXY(0, 179.999, 0, -179.999, xy);
        if (Math.abs(xy[0] - 222.39) > 2 || Math.abs(xy[1]) > 1)
            throw new AssertionError("eastward date-line crossing: " + xy[0]);
        Geo.toXY(0, -179.999, 0, 179.999, xy);
        if (Math.abs(xy[0] + 222.39) > 2)
            throw new AssertionError("westward date-line crossing: " + xy[0]);
        Geo.toXY(37.77, -122.42, 37.77, -122.41, xy);
        if (!(xy[0] > 800 && xy[0] < 1000))
            throw new AssertionError("ordinary Bay Area distance: " + xy[0]);
        Route route = new Route();
        route.lat = new double[]{0, 0};
        route.lon = new double[]{179.999, -179.999};
        route.buildCum();
        double[] midpoint = new double[3];
        route.pointAt(route.totalDist / 2, midpoint);
        if (Math.abs(Math.abs(midpoint[1]) - 180) > 0.001)
            throw new AssertionError("route midpoint jumped away from the date line: " + midpoint[1]);
        System.out.println("GeoDateLineTest OK");
    }
}
