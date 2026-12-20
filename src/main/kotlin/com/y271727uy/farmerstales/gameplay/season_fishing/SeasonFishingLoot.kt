package com.y271727uy.farmerstales.gameplay.season_fishing

import com.y271727uy.farmerstales.config.Config
import com.y271727uy.farmerstales.integration.IntegrationManager
import com.y271727uy.farmerstales.integration.sereneseasons.SeasonSupport
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.loot.BuiltInLootTables
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import java.util.function.Consumer

object SeasonFishingLoot {
    /** True only when this roll was handled. Leave every other pool to vanilla. */
    @JvmStatic
    fun choose(context: LootContext, entries: List<LootPoolEntry>, output: Consumer<ItemStack>): Boolean {
        val hook = context.getParamOrNull(LootContextParams.THIS_ENTITY) as? FishingHook ?: return false
        if (entries.none { it is FishingEntry }) return false
        val previous = FocusedFishing.previous(hook)
        val loaded = IntegrationManager.isSereneSeasonsLoaded()
        val seasonal = Config.restrictFishingLoot && loaded
        if (!seasonal && previous == null) return false
        val resolver = context.resolver
        val junk = resolver.getLootTable(BuiltInLootTables.FISHING_JUNK)
        if (context.hasVisitedElement(LootContext.createVisitedEntry(junk)) ||
            context.hasVisitedElement(LootContext.createVisitedEntry(resolver.getLootTable(BuiltInLootTables.FISHING_TREASURE)))) {
            return false
        }

        val rules = entries.map { if (seasonal && it is FishingEntry) SeasonalFishingTags.rule(it.item()) else null }
        val repeatable = previous != null && entries.any { it is FishingEntry && it.item() == previous }
        if (!repeatable && rules.all { it == null }) return false
        val ground = FishingHabitats.at(hook) ?: return false
        val season = if (loaded) SeasonSupport.currentSeasonWindow(hook.level()) else null
        val pool = entries.mapIndexedNotNull { index, entry ->
            val base = entry.getWeight(context.luck).toDouble()
            val rule = rules[index] ?: return@mapIndexedNotNull WeightedFish(entry, base, base)
            val item = (entry as FishingEntry).item()
            rule.adjust<LootPoolEntry>(entry, base, season, item !in ground.configured || item in ground.allowed)
        }
        val selected = FishingWeights.pick(pool, context.random.nextDouble())
        if (selected == null) {
            junk.getRandomItemsRaw(context, output)
            return true
        }
        var result = selected
        if (repeatable && selected is FishingEntry && FocusedFishing.canRepeat(hook, ground, selected.item(), season)) {
            val matches = pool.filter { it.item is FishingEntry && it.item.item() == previous }
            if (matches.isNotEmpty() && context.random.nextBoolean()) {
                // Preserve relative weights when several entries produce the same fish with different functions.
                result = FishingWeights.pick(matches.map { it.copy(baseWeight = it.weight) }, context.random.nextDouble()) ?: selected
            }
        }
        result.createItemStack(output, context)
        return true
    }
}
