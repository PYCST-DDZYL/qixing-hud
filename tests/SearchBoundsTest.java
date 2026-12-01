package com.qixing.hud.phone;

/** Plain-JDK checks for Nominatim's near-me search bounds. */
public final class SearchBoundsTest {
    public static void main(String[] args) {
        String bay = Search.viewbox(37.77, -122.42);
        if (!bay.contains("-123.0200,38.3700,-121.8200,37.1700"))
            throw new AssertionError("Bay Area bounds: " + bay);
        String pole = Search.viewbox(89.8, 0);
        if (!pole.contains("-0.6000,90.0000,0.6000,89.2000"))
            throw new AssertionError("polar bounds: " + pole);
        if (!Search.viewbox(0, 179.8).isEmpty())
            throw new AssertionError("crossing the date line needs an unbiased search");
        System.out.println("SearchBoundsTest OK");
    }
}
