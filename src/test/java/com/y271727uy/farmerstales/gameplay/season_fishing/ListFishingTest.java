package com.y271727uy.farmerstales.gameplay.season_fishing;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Standalone Gson checks for FT resources. Run from the FT project root. */
public final class ListFishingTest {
    private static final Path ROOT = Path.of("src/main/resources/data");

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static JsonObject read(String path) throws IOException {
        return JsonParser.parseString(Files.readString(ROOT.resolve(path))).getAsJsonObject();
    }

    private static Set<String> listItems(String tag, boolean exclusive) throws IOException {
        var data = read(tag + ".json");
        check(!data.get("replace").getAsBoolean(), tag + " must merge");
        var ids = new HashSet<String>();
        for (var value : data.getAsJsonArray("values")) {
            var ref = value.isJsonObject() ? value.getAsJsonObject() : null;
            var id = ref == null ? value.getAsString() : ref.get("id").getAsString();
            if (!exclusive && !id.startsWith("list:")) continue;
            check(id.matches("list:[a-z0-9_./-]+") && !id.endsWith("_egg"), tag + " invalid catch " + id);
            check(ref != null && ref.has("required") && ref.getAsJsonPrimitive("required").isBoolean()
                    && !ref.get("required").getAsBoolean(), tag + " must be optional: " + id);
            check(ids.add(id), tag + " duplicate " + id);
        }
        return ids;
    }

    private static void expect(JsonObject rule, String field, Set<String> expected) {
        var actual = new HashSet<String>();
        for (var value : rule.getAsJsonArray(field)) {
            check(actual.add(value.getAsString()), "duplicate " + field + " value " + value);
        }
        check(expected.equals(actual), "unexpected " + field + " " + actual);
    }

    public static void main(String[] args) throws IOException {
        var catches = listItems("farmerstales/tags/items/season_fishing/list_fish", true);
        check(catches.size() == 83, "List catch count " + catches.size());
        var active = new HashMap<String, Set<String>>();
        var limited = new HashMap<String, Set<String>>();
        for (String season : Set.of("spring", "summer", "autumn", "winter")) {
            var ids = listItems("farmerstales/tags/items/active_seasons/" + season, false);
            var only = listItems("sereneseasons/tags/items/" + season + "_fish", false);
            for (var id : ids) active.computeIfAbsent(id, k -> new HashSet<>()).add(season);
            for (var id : only) limited.computeIfAbsent(id, k -> new HashSet<>()).add(season);
            System.out.println(season + " active=" + ids.size() + " limited=" + only.size());
        }
        var covered = new HashSet<>(active.keySet());
        check(java.util.Collections.disjoint(covered, limited.keySet()), "mixed catch and active tags");
        covered.addAll(limited.keySet());
        check(covered.equals(catches), "season and habitat item sets differ");
        check(limited.keySet().equals(Set.of("list:chinese_shad", "list:longjaw_coilia")), "migratory fish");
        limited.forEach((id, windows) -> check(windows.equals(Set.of("spring", "summer")), id));
        check(active.get("list:grass_carp").equals(Set.of("spring", "summer", "autumn")), "grass carp");
        check(active.get("list:pacific_saury").equals(Set.of("autumn")), "saury peak");

        var rule = read("farmerstales/season_fishing/habitats/list_fish.json");
        expect(rule, "items", Set.of("#farmerstales:season_fishing/list_fish"));
        expect(rule, "dimensions", Set.of("minecraft:overworld"));
        expect(rule, "habitats", Set.of("ocean", "river", "inland"));
        check(!rule.has("biomes"), "source loot tables control individual biome restrictions");
        System.out.println("List fishing data passed: 81 active, 2 catch-limited, three overworld waters");
    }
}
