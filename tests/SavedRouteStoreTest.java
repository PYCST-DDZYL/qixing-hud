package com.qixing.hud.phone;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Plain-JDK check that replacing and clearing the offline route leaves no partial file. */
public final class SavedRouteStoreTest {
    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("qixing-route-test").toFile();
        File route = new File(dir, "last-route.txt");
        try {
            SavedRouteStore.write(route, "bike\nfirst route");
            SavedRouteStore.write(route, "foot\nreplacement route");
            String saved = new String(Files.readAllBytes(route.toPath()), StandardCharsets.UTF_8);
            if (!"foot\nreplacement route".equals(saved)) throw new AssertionError("route replacement");
            SavedRouteStore.clear(route);
            if (route.exists() || new File(dir, "last-route.txt.tmp").exists())
                throw new AssertionError("route cleanup");
            System.out.println("SavedRouteStoreTest OK");
        } finally {
            Files.deleteIfExists(route.toPath());
            Files.deleteIfExists(new File(dir, "last-route.txt.tmp").toPath());
            Files.deleteIfExists(dir.toPath());
        }
    }
}
