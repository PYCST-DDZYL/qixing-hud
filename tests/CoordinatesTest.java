package com.qixing.hud.phone;

/** Run with a plain JDK; coordinate parsing does not depend on Android or network access. */
public final class CoordinatesTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void point(String input, double lat, double lon) {
        double[] result = Coordinates.parse(input);
        check(result != null && result[0] == lat && result[1] == lon, input);
    }

    private static void invalid(String input) {
        try {
            Coordinates.parse(input);
            throw new AssertionError("Accepted out-of-range coordinates: " + input);
        } catch (IllegalArgumentException expected) {
            // The UI shows a localized range error instead of querying a route server.
        }
    }

    public static void main(String[] args) {
        point("37.33,-121.89", 37.33, -121.89); // San Jose
        point("48.8566, 2.3522", 48.8566, 2.3522); // Paris
        point("-33.8688，151.2093", -33.8688, 151.2093); // Sydney
        point("+90 -180", 90, -180); // valid boundary
        check(Coordinates.parse("Golden Gate Park") == null, "Place names must use online search");
        invalid("91,0");
        invalid("-91,0");
        invalid("0,181");
        invalid("0,-181");
        invalid("100,200");
        invalid("1000,2000");
        check(!Coordinates.valid(Double.NaN, 0), "NaN latitude must be rejected");
        check(!Coordinates.valid(0, Double.POSITIVE_INFINITY), "infinite longitude must be rejected");
        check(Coordinates.valid(-90, 180), "boundary coordinates should be valid");
        System.out.println("CoordinatesTest OK");
    }
}
