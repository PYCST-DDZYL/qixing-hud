package com.qixing.hud.phone;

import java.util.List;

/** Plain-JDK checks for OSRM polyline decoding, including damaged responses. */
public final class PolylineTest {
    private static void invalid(String encoded) {
        try {
            Router.decode(encoded);
            throw new AssertionError("Accepted malformed polyline: " + encoded);
        } catch (IllegalArgumentException expected) {
            // A bad server response should be rejected cleanly so another router can be tried.
        }
    }

    public static void main(String[] args) {
        List<double[]> points = Router.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@");
        if (points.size() != 3 || Math.abs(points.get(0)[0] - 38.5) > 0.00001
                || Math.abs(points.get(2)[1] + 126.453) > 0.00001) {
            throw new AssertionError("valid polyline");
        }
        invalid("_p~iF"); // missing longitude
        invalid("_p~iF~ps|U_"); // unfinished next coordinate
        invalid("_______"); // overlong value
        invalid("!"); // invalid character
        System.out.println("PolylineTest OK");
    }
}
