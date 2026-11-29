package com.qixing.hud.phone;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses a latitude,longitude search without sending invalid coordinates to routing. */
final class Coordinates {
    private static final Pattern PAIR = Pattern.compile(
            "^\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*[,，\\s]\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*$");

    private Coordinates() {}

    /** Returns null for place names; rejects numeric pairs outside WGS84 bounds. */
    static double[] parse(String input) {
        Matcher m = PAIR.matcher(input);
        if (!m.matches()) return null;
        double lat = Double.parseDouble(m.group(1));
        double lon = Double.parseDouble(m.group(2));
        if (!valid(lat, lon)) {
            throw new IllegalArgumentException("Latitude must be -90 to 90; longitude must be -180 to 180.");
        }
        return new double[]{lat, lon};
    }

    static boolean valid(double lat, double lon) {
        return Double.isFinite(lat) && Double.isFinite(lon)
                && Math.abs(lat) <= 90 && Math.abs(lon) <= 180;
    }
}
