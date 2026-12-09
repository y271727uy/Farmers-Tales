package com.y271727uy.farmerstales.gameplay.gene_crop.client

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.all.items.CropPollenItem
import com.y271727uy.farmerstales.all.items.GeneCropItems
import com.y271727uy.farmerstales.gameplay.gene_crop.pollen.CropPollenDefinitions
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.FastColor.ABGR32
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.util.RandomSource
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.client.event.RegisterColorHandlersEvent
import net.minecraftforge.client.model.data.ModelData
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import java.io.IOException

@Mod.EventBusSubscriber(modid = FTMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = [Dist.CLIENT])
object CropPollenColors : SimplePreparableReloadListener<Map<ResourceLocation, Int>>() {
    private val palette = ResourceLocation.fromNamespaceAndPath(FTMod.MODID, "pollen_colors.json")
    private val hexColor = Regex("#[0-9a-fA-F]{6}")
    private const val DEFAULT_COLOR = 0xF2D47A
    private const val UNTINTED = -1
    private const val SAMPLES_PER_AXIS = 8

    private var colors: Map<ResourceLocation, Int> = emptyMap()
    private val sampledColors = mutableMapOf<ResourceLocation, Int>()

    @JvmStatic
    @SubscribeEvent
    fun registerReloadListener(event: RegisterClientReloadListenersEvent) {
        event.registerReloadListener(this)
    }

    @JvmStatic
    @SubscribeEvent
    fun registerItemColor(event: RegisterColorHandlersEvent.Item) {
        event.register(::color, GeneCropItems.CROP_POLLEN.get())
    }

    private fun color(stack: ItemStack, tintIndex: Int): Int {
        if (tintIndex != 0) return UNTINTED
        val seedId = CropPollenItem.seedId(stack) ?: return UNTINTED
        val seed = BuiltInRegistries.ITEM.getOptional(seedId).orElse(null) ?: return UNTINTED
        if (!CropPollenDefinitions.supports(seed)) return UNTINTED
        return colors[seedId] ?: sampledColors.getOrPut(seedId) { sampleSeedColor(seed) }
    }

    private fun sampleSeedColor(seed: Item): Int {
        val stack = ItemStack(seed)
        val model = Minecraft.getInstance().itemRenderer.getModel(stack, null, null, 0)
        if (model.isCustomRenderer) return DEFAULT_COLOR

        val missing = MissingTextureAtlasSprite.getLocation()
        val random = RandomSource.create(42L)
        val sprite = model.getRenderPasses(stack, true).firstNotNullOfOrNull { pass ->
            random.setSeed(42L)
            pass.getQuads(null, null, random, ModelData.EMPTY, null)
                .firstOrNull { it.sprite.contents().name() != missing }?.sprite
        } ?: model.getParticleIcon(ModelData.EMPTY)
        if (sprite.contents().name() == missing) return DEFAULT_COLOR
        return sampleSpriteColor(sprite)
    }

    private fun sampleSpriteColor(sprite: TextureAtlasSprite): Int {
        val width = sprite.contents().width()
        val height = sprite.contents().height()
        val columns = minOf(width, SAMPLES_PER_AXIS)
        val rows = minOf(height, SAMPLES_PER_AXIS)
        val pixels = IntArray(columns * rows)
        var count = 0
        var totalAlpha = 0
        var red = 0
        var green = 0
        var blue = 0
        for (row in 0 until rows) {
            val y = (2 * row + 1) * height / (2 * rows)
            for (column in 0 until columns) {
                val x = (2 * column + 1) * width / (2 * columns)
                val pixel = sprite.getPixelRGBA(0, x, y)
                val alpha = ABGR32.alpha(pixel)
                if (alpha == 0) continue
                pixels[count++] = pixel
                totalAlpha += alpha
                red += ABGR32.red(pixel) * alpha
                green += ABGR32.green(pixel) * alpha
                blue += ABGR32.blue(pixel) * alpha
            }
        }
        if (count == 0) return DEFAULT_COLOR

        red /= totalAlpha
        green /= totalAlpha
        blue /= totalAlpha
        // Return a color that actually occurs in the texture, nearest to the visible pixels' average.
        var closestPixel = pixels[0]
        var closestDistance = Int.MAX_VALUE
        for (index in 0 until count) {
            val pixel = pixels[index]
            val dr = ABGR32.red(pixel) - red
            val dg = ABGR32.green(pixel) - green
            val db = ABGR32.blue(pixel) - blue
            val distance = dr * dr + dg * dg + db * db
            if (distance < closestDistance) {
                closestPixel = pixel
                closestDistance = distance
            }
        }
        return ARGB32.color(0, ABGR32.red(closestPixel), ABGR32.green(closestPixel), ABGR32.blue(closestPixel))
    }

    override fun prepare(manager: ResourceManager, profiler: ProfilerFiller): Map<ResourceLocation, Int> = buildMap {
        for (resource in manager.getResourceStack(palette)) {
            val json = try {
                resource.openAsReader().use { JsonParser.parseReader(it) }
            } catch (exception: IOException) {
                FTMod.LOGGER.warn("Could not read {} from {}", palette, resource.sourcePackId(), exception)
                continue
            } catch (exception: JsonParseException) {
                FTMod.LOGGER.warn("Could not parse {} from {}", palette, resource.sourcePackId(), exception)
                continue
            }
            if (!json.isJsonObject) {
                FTMod.LOGGER.warn("Expected an object in {} from {}", palette, resource.sourcePackId())
                continue
            }
            for ((key, value) in json.asJsonObject.entrySet()) {
                val seedId = ResourceLocation.tryParse(key)
                val hex = value.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
                if (seedId == null || hex == null || !hexColor.matches(hex)) {
                    FTMod.LOGGER.warn("Invalid pollen color for '{}' in {} from {}", key, palette, resource.sourcePackId())
                    continue
                }
                put(seedId, hex.substring(1).toInt(16))
            }
        }
    }

    override fun apply(data: Map<ResourceLocation, Int>, manager: ResourceManager, profiler: ProfilerFiller) {
        colors = data
        sampledColors.clear()
    }
}
