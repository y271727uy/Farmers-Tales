package com.y271727uy.farmerstales.gameplay.season_fishing

import com.y271727uy.farmerstales.gameplay.fish_group.pool.FishPoolLootManager
import com.y271727uy.farmerstales.integration.IntegrationManager
import com.y271727uy.farmerstales.integration.sereneseasons.SeasonSupport
import com.y271727uy.farmerstales.integration.sereneseasons.SeasonSupport.SeasonWindow
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.ItemTags
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import java.util.WeakHashMap

object FocusedFishing {
    private data class PreviousCatch(val item: Item, val spot: FishingSpot)
    private val pending = WeakHashMap<ServerPlayer, PreviousCatch>()
    private val casts = WeakHashMap<FishingHook, PreviousCatch>()

    @JvmStatic
    fun begin(player: ServerPlayer, hook: FishingHook, focused: Boolean) {
        val previous = pending.remove(player) ?: return
        if (focused) casts[hook] = previous
    }

    @JvmStatic
    fun remember(player: ServerPlayer, hook: FishingHook, drops: Collection<ItemStack>) {
        casts.remove(hook)
        val season = if (IntegrationManager.isSereneSeasonsLoaded()) SeasonSupport.currentSeasonWindow(hook.level()) else null
        val fish = drops.firstOrNull { !it.isEmpty && eligible(it.item, season) } ?: return
        val ground = FishingHabitats.at(hook) ?: return
        pending[player] = PreviousCatch(fish.item, ground.spot)
    }

    fun previous(hook: FishingHook): Item? = casts[hook]?.item

    fun canRepeat(hook: FishingHook, ground: FishingGround<Item>, chosen: Item, season: SeasonWindow?): Boolean {
        val previous = casts[hook] ?: return false
        return previous.item != chosen && ground.canRepeat(previous.spot, previous.item) &&
            eligible(chosen, season) && eligible(previous.item, season)
    }

    private fun eligible(item: Item, season: SeasonWindow?): Boolean {
        val rule = SeasonalFishingTags.rule(item)
        if (rule == null && !item.builtInRegistryHolder().`is`(ItemTags.FISHES)) return false
        if (rule != null && !rule.inSeason(season) && IntegrationManager.isSereneSeasonsLoaded()) return false
        return !FishPoolLootManager.isFishKing(item)
    }
}
