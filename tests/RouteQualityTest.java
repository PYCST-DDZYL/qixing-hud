package com.qixing.hud.phone;

/** Plain-JDK checks for route endpoint and duration sanity checks. */
public final class RouteQualityTest {
    public static void main(String[] args) {
        Route r = new Route();
        r.lat = new double[]{37.7700, 37.7749};
        r.lon = new double[]{-122.4200, -122.4194};
        r.buildCum();
        if (!r.endsNear(37.7749, -122.4194, 500)) throw new AssertionError("matching endpoint");
        if (r.endsNear(37.80, -122.47, 500)) throw new AssertionError("wrong endpoint");
        if (Route.durationOrEstimate(120, 900) != 120) throw new AssertionError("server duration");
        if (Route.durationOrEstimate(0, 900) != 200) throw new AssertionError("missing duration");
        if (Route.durationOrEstimate(Double.NaN, 900) != 200) throw new AssertionError("invalid duration");
        System.out.println("RouteQualityTest OK");
    }
}
