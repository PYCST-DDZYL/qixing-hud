package com.qixing.hud.phone;

import com.qixing.hud.common.Geo;
import com.qixing.hud.common.L;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Free place search: Photon (komoot) first, OSM Nominatim as fallback. No keys. */
final class Search {
    static final class Place {
        String name, addr;
        double lat, lon;
        boolean resume; // "continue last ride" entry; not saved
        boolean fav;    // in the saved places list; worked out when shown, not saved

        JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("name", name);
                o.put("addr", addr);
                o.put("lat", lat);
                o.put("lon", lon);
            } catch (Exception ignored) {
            }
            return o;
        }

        static Place fromJson(JSONObject o) {
            if (!o.has("lat") || !o.has("lon")) throw new IllegalArgumentException("Missing place coordinates");
            Place p = new Place();
            p.name = o.optString("name");
            p.addr = o.optString("addr");
            p.lat = o.optDouble("lat");
            p.lon = o.optDouble("lon");
            if (!Coordinates.valid(p.lat, p.lon) || p.name.trim().isEmpty())
                throw new IllegalArgumentException("Invalid saved place");
            return p;
        }
    }

    private Search() {}

    static List<Place> search(String q, double nearLat, double nearLon, boolean haveNear) throws Exception {
        List<Place> out = new ArrayList<>();
        double[] coord = Coordinates.parse(q);
        if (coord != null) {
            Place p = new Place();
            p.lat = coord[0];
            p.lon = coord[1];
            p.name = L.t("坐标 ", "Point ") + q.trim();
            p.addr = "";
            out.add(p);
            return out;
        }
        Exception err = null;
        try {
            String url = "https://photon.komoot.io/api/?limit=10&q=" + Http.enc(q)
                    + (haveNear ? String.format(Locale.US, "&lat=%.5f&lon=%.5f", nearLat, nearLon) : "");
            JSONArray f = new JSONObject(Http.get(url)).getJSONArray("features");
            for (int i = 0; i < f.length(); i++) {
                try {
                    JSONObject o = f.getJSONObject(i);
                    JSONArray c = o.getJSONObject("geometry").getJSONArray("coordinates");
                    JSONObject pr = o.getJSONObject("properties");
                    Place p = new Place();
                    p.lon = c.getDouble(0);
                    p.lat = c.getDouble(1);
                    String street = join(" ", pr.optString("housenumber"), pr.optString("street"));
                    p.name = pr.optString("name", "");
                    if (p.name.isEmpty()) p.name = street.isEmpty() ? pr.optString("city", L.t("未命名地点", "Unnamed place")) : street;
                    p.addr = join(", ", p.name.equals(street) ? "" : street, pr.optString("city"),
                            pr.optString("state"), pr.optString("country"));
                    add(out, p);
                } catch (Exception ignored) {
                    // One incomplete result must not hide later valid places.
                }
            }
        } catch (Exception e) {
            err = e;
        }
        if (out.size() < 3) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException("Search superseded");
            try {
                String url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=10&q=" + Http.enc(q)
                        + (haveNear ? viewbox(nearLat, nearLon) : "");
                JSONArray a = new JSONArray(Http.get(url));
                for (int i = 0; i < a.length(); i++) {
                    try {
                        JSONObject o = a.getJSONObject(i);
                        Place p = new Place();
                        p.lat = o.getDouble("lat");
                        p.lon = o.getDouble("lon");
                        String disp = o.optString("display_name", "");
                        p.name = o.optString("name", "");
                        if (p.name.isEmpty()) {
                            int k = disp.indexOf(',');
                            p.name = k > 0 ? disp.substring(0, k) : disp;
                        }
                        p.addr = disp;
                        add(out, p);
                    } catch (Exception ignored) {
                        // Ignore a broken entry and keep the remaining fallback results.
                    }
                }
            } catch (Exception e) {
                if (err == null) err = e;
            }
        }
        if (out.isEmpty() && err != null) throw err;
        // Photon and Nominatim already rank by text relevance with the nearby bias above.
        // Sorting everything by distance can put a vaguely named local place ahead of an exact
        // match in the city the rider searched for.
        return out;
    }

    private static void add(List<Place> out, Place p) {
        if (!Coordinates.valid(p.lat, p.lon)) return;
        if (p.name == null || p.name.trim().isEmpty()) p.name = L.t("未命名地点", "Unnamed place");
        for (Place o : out) {
            if (Geo.dist(o.lat, o.lon, p.lat, p.lon) < 40 && o.name.equalsIgnoreCase(p.name)) return;
        }
        out.add(p);
    }

    static String viewbox(double lat, double lon) {
        if (!Coordinates.valid(lat, lon) || lon - 0.6 < -180 || lon + 0.6 > 180) return "";
        return String.format(Locale.US, "&viewbox=%.4f,%.4f,%.4f,%.4f&bounded=0",
                lon - 0.6, Math.min(90, lat + 0.6), lon + 0.6, Math.max(-90, lat - 0.6));
    }

    private static String join(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String s : parts) {
            if (s == null || s.isEmpty()) continue;
            if (sb.length() > 0) sb.append(sep);
            sb.append(s);
        }
        return sb.toString();
    }
}
