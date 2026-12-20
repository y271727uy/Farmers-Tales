package com.y271727uy.farmerstales.gameplay.season_fishing;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** Standalone checks using the shipped data, Kotlin stdlib and Gson. */
public final class FishingHabitatTest {
    private static HabitatRule parse(String json) {
        return HabitatRule.parse(JsonParser.parseString(json).getAsJsonObject());
    }

    private static FishingGround<String> resolve(FishingSpot spot, Set<String> tags, List<HabitatRule> rules) {
        return FishingGround.Companion.resolve(spot, tags, rules,
                id -> List.of(id.equals("#test:hot") ? "test:eel" : id));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var dir = Path.of("src/main/resources/data/farmerstales/season_fishing/habitats");
        var ocean = parse(Files.readString(dir.resolve("ocean.json")));
        var fresh = parse(Files.readString(dir.resolve("freshwater.json")));
        var defaults = List.of(ocean, fresh, ocean);
        var river = new FishingSpot("minecraft:overworld", "minecraft:river", "river");
        var lava = new FishingSpot("minecraft:overworld", "minecraft:river", "lava");
        var sea = new FishingSpot("minecraft:overworld", "minecraft:ocean", "ocean");
        var pond = new FishingSpot("minecraft:overworld", "minecraft:plains", "inland");
        var other = new FishingSpot("test:world", "minecraft:river", "river");
        var pool = resolve(river, Set.of(), defaults);
        check(pool.getAllowed().equals(Set.of("minecraft:salmon")), "river");
        check(resolve(pond, Set.of(), defaults).getAllowed().equals(pool.getAllowed()), "pond");
        check(resolve(sea, Set.of(), defaults).getAllowed().equals(Set.of("minecraft:cod", "minecraft:pufferfish", "minecraft:tropical_fish")), "ocean and duplicate rules");
        check(resolve(other, Set.of(), defaults).getAllowed().isEmpty(), "dimension");
        check(!pool.getConfigured().contains("test:missing"), "missing configuration");
        check(!pool.canRepeat(lava, "minecraft:salmon") && !pool.canRepeat(other, "minecraft:salmon"), "cross habitat repeat");
        check(!pool.canRepeat(river, "minecraft:cod") && pool.canRepeat(river, "minecraft:salmon"), "repeat eligibility");
        var json = """
                {"items":["#test:hot"],"habitats":["lava"],"dimensions":["minecraft:overworld"],
                 "biomes":["#test:hot_biomes","test:caldera"]}
                """;
        var hot = List.of(parse(json));
        var tags = Set.of("#test:hot_biomes");
        check(resolve(lava, tags, hot).getAllowed().equals(Set.of("test:eel")), "tag match");
        check(resolve(new FishingSpot("minecraft:overworld", "test:caldera", "lava"), Set.of(), hot).getAllowed().contains("test:eel"), "biome ID");
        check(resolve(lava, Set.of(), hot).getAllowed().isEmpty(), "biome mismatch");
        check(resolve(river, tags, hot).getAllowed().isEmpty(), "water vs lava");
        check(resolve(lava, tags, defaults).getAllowed().isEmpty(), "replacement rules");
        try {
            parse(json.replace("lava", "steam"));
            throw new AssertionError("invalid habitat accepted");
        } catch (IllegalArgumentException expected) { /* invalid data rejected */ }
        var active = new FishingSeasonRule<>(List.of("spring"), false, null);
        var limited = new FishingSeasonRule<>(List.of("spring"), true, null);
        var single = active.adjust("fish", 1, "winter", !pool.getConfigured().contains("test:missing"));
        check(single.getWeight() == 0.5, "tag-only weight without habitat");
        check("fish".equals(FishingWeights.pick(List.of(single), 0.49)), "single low-weight entry");
        check(FishingWeights.pick(List.of(single), 0.50) == null, "single low-weight junk");
        check(limited.adjust("fish", 1, "winter", true) == null, "hard seasonal exclusion");
        check(active.adjust("fish", 1, "spring", false) == null, "habitat exclusion");
        var mixed = List.of(active.adjust("fish", 2, "spring", true), new WeightedFish<>("other", 1, 1));
        check("other".equals(FishingWeights.pick(mixed, 0.75)), "mixed pool original weight");
        check(new FishingSeasonRule<>(List.of("spring"), true, 8.0).adjust("fish", 1, "spring", true).getWeight() == 12, "special weight");
        var legal = List.of("spring", "summer");
        var peak = new FishingSeasonRule<>(legal, false, null);
        var window = new FishingSeasonRule<>(legal, true, null);
        for (var season : List.of("spring", "summer", "autumn", "winter")) {
            var permitted = legal.contains(season);
            check(peak.adjust("resident", 1, season, true).getWeight() == (permitted ? 1.5 : 0.5), "resident " + season);
            check((window.adjust("migrant", 1, season, true) != null) == permitted, "migrant " + season);
        }
        var year = new FishingSeasonRule<>(List.of("spring", "summer", "autumn", "winter"), true, null, true);
        for (String season : new String[]{null, "spring", "summer", "autumn", "winter"}) {
            check(year.inSeason(season) && year.adjust("lava", 7, season, true).getWeight() == 7, "year-round " + season);
        }
        check(window.adjust("migrant", 1, null, true) == null, "limited season still required");
        var low = new WeightedFish<>("low", 10, 5);
        var high = new WeightedFish<>("high", 10, 15);
        check(FishingWeights.pick(List.of(), 0) == null, "empty pool");
        check(FishingWeights.pick(List.of(low), 0.5) == null, "junk deficit");
        check("high".equals(FishingWeights.pick(List.of(low, high), 0.25)), "seasonal boundary");
        check("high".equals(FishingWeights.pick(List.of(high), 0.99)), "in-season weight");
        System.out.println("Fishing habitat checks passed");
    }
}
