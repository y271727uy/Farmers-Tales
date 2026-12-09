package com.y271727uy.farmerstales.gameplay.curated_crop.client

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexFormat
import com.y271727uy.farmerstales.FTMod
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import org.joml.Matrix4f
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Self-drawn curated-crop auras. Used directly when Photon is absent, and as the
 * mesh source for [CuratedCropPhotonPlayback] when it is present.
 */
@Mod.EventBusSubscriber(value = [Dist.CLIENT], modid = FTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
object CuratedCropAuraPlayback {
    internal const val DURATION_TICKS = 240
    internal const val MAX_PREVIEWS = 128
    private const val TAU = (PI * 2).toFloat()

    private val rainbowColors = intArrayOf(0xB2FBD5, 0xD1FBAA, 0xA3E6ED)
    private val rainbowDelays = floatArrayOf(0.0f, 0.2f, 0.5f)
    private val crescentEdges = floatArrayOf(-0.054f, 0.065f)
    private val ribbonEdges = floatArrayOf(-0.047f, 0.08f)

    private val previews = LinkedHashMap<Preview, Long>()
    private val buffer = BufferBuilder(16384)
    private var currentLevel: ClientLevel? = null

    fun play(pos: BlockPos, kind: String) {
        val level = Minecraft.getInstance().level ?: return
        setLevel(level)
        for (aura in auras(kind)) {
            val preview = Preview(pos.immutable(), aura)
            previews.remove(preview)
            if (previews.size >= MAX_PREVIEWS) previews.remove(previews.keys.first())
            previews[preview] = level.gameTime
        }
    }

    internal fun auras(kind: String): List<Aura> = when (kind) {
        "rainbow" -> listOf(Aura.RAINBOW)
        "moon" -> listOf(Aura.MOON)
        "stars", "popular" -> listOf(Aura.STARS)
        "aurora" -> listOf(Aura.AURORA)
        "all" -> Aura.entries
        else -> emptyList()
    }

    private fun setLevel(level: ClientLevel?) {
        if (level === currentLevel) return
        previews.clear()
        currentLevel = level
    }

    @JvmStatic
    @SubscribeEvent
    fun onLogout(event: ClientPlayerNetworkEvent.LoggingOut) {
        setLevel(null)
    }

    @JvmStatic
    @SubscribeEvent
    fun render(event: RenderLevelStageEvent) {
        if (event.stage != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return
        val level = Minecraft.getInstance().level
        setLevel(level)
        if (level == null || previews.isEmpty()) return
        previews.entries.removeIf { level.gameTime - it.value >= DURATION_TICKS }
        if (previews.isEmpty()) return

        val camera = event.camera.position
        val pose = event.poseStack
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
        for ((preview, start) in previews) {
            val pos = preview.pos
            if (!level.isLoaded(pos) || pos.distToCenterSqr(camera.x, camera.y, camera.z) > 4096.0) continue
            val age = (level.gameTime - start).toFloat() + event.partialTick
            pose.pushPose()
            pose.translate(pos.x + 0.5 - camera.x, pos.y - camera.y, pos.z + 0.5 - camera.z)
            val facing = Mth.atan2(camera.z - pos.z - 0.5, camera.x - pos.x - 0.5).toFloat() - PI.toFloat() / 2f
            draw(buffer, pose.last().pose(), preview.aura, age, facing)
            pose.popPose()
        }
        flushMesh(buffer)
    }

    internal fun flushMesh(buffer: BufferBuilder) {
        val mesh = buffer.endOrDiscardIfEmpty() ?: return
        RenderSystem.setShader(GameRenderer::getPositionColorShader)
        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        RenderSystem.disableCull()
        RenderSystem.depthMask(false)
        try {
            BufferUploader.drawWithShader(mesh)
        } finally {
            RenderSystem.depthMask(true)
            RenderSystem.enableCull()
            RenderSystem.disableBlend()
        }
    }

    internal fun draw(vertices: VertexConsumer, matrix: Matrix4f, aura: Aura, age: Float, facing: Float) {
        val fade = min(age / 10f, (DURATION_TICKS - age) / 16f).coerceIn(0f, 1f)
        val painter = Painter(vertices, matrix, fade)
        val time = age / 20f
        when (aura) {
            Aura.RAINBOW -> painter.rainbow(time, facing)
            Aura.MOON -> painter.moon(time, facing)
            Aura.STARS -> painter.stars(time, facing)
            Aura.AURORA -> painter.aurora(time, facing)
        }
    }

    enum class Aura { RAINBOW, MOON, STARS, AURORA }

    private data class Preview(val pos: BlockPos, val aura: Aura)

    private class Painter(
        private val buffer: VertexConsumer,
        private val matrix: Matrix4f,
        private val fade: Float,
    ) {
        fun rainbow(time: Float, facing: Float) {
            for ((layer, delay) in rainbowDelays.withIndex()) {
                val age = time - delay
                if (age < 0f) continue
                val phase = age % 2.5f / 2.5f
                val pulse = sin(phase * PI).toFloat()
                val side = (layer - 1) * 0.28f
                val x = side * cos(facing)
                val z = side * sin(facing)
                val y = 0.43f + (if (layer == 1) 0.23f else 0f) + phase * 0.09f
                val color = rainbowColors[layer]
                val radius = 0.14f + 0.19f * phase
                val rotation = phase * 1.4f + layer * 1.6f
                for (segment in 0 until 32) {
                    val a = segment * TAU / 32
                    val b = (segment + 1) * TAU / 32
                    val head = 0.5f + 0.5f * cos(a * 2f - rotation)
                    val tail = 0.5f + 0.5f * cos(b * 2f - rotation)
                    val alphaA = pulse * (0.08f + 0.75f * head * head * head)
                    val alphaB = pulse * (0.08f + 0.75f * tail * tail * tail)
                    for (edge in crescentEdges) {
                        arcVertex(x, y, z, facing, a, radius, color, alphaA)
                        arcVertex(x, y, z, facing, a, radius + edge, color, 0f)
                        arcVertex(x, y, z, facing, b, radius + edge, color, 0f)
                        arcVertex(x, y, z, facing, b, radius, color, alphaB)
                    }
                }
                sparkle(x, y + radius * 1.15f, z, 0.03f, facing, color, pulse * 0.55f)
            }
        }

        private fun arcVertex(x: Float, y: Float, z: Float, facing: Float, angle: Float, radius: Float, color: Int, alpha: Float) {
            val horizontal = cos(angle) * radius
            vertex(x + horizontal * cos(facing), y + sin(angle) * radius, z + horizontal * sin(facing), color, alpha)
        }

        fun moon(time: Float, facing: Float) {
            ring(0.43f, 0.19f, 0.14f, 0x4277C7, 0.2f)
            for (i in 0 until 3) {
                val angle = TAU * (time / 5f + i / 3f)
                val x = cos(angle) * 0.36f
                val z = sin(angle) * 0.36f
                val y = 0.48f + sin(angle + i) * 0.12f
                glow(x, y, z, 0.26f, facing, 0x367FEC, 0.31f)
                glow(x, y + 0.04f, z, 0.15f, facing, 0xFFC87C, 0.18f)
                for (star in 0 until 4) {
                    val orbit = angle + star * 2.4f
                    val pulse = 0.55f + 0.35f * sin(time * 3.5f + star * 1.9f + i)
                    sparkle(
                        x + cos(orbit) * 0.12f,
                        y + 0.06f + sin(orbit) * 0.1f,
                        z + sin(orbit) * 0.08f,
                        0.025f + 0.009f * (star % 2),
                        facing,
                        0xFFDFA5,
                        pulse,
                    )
                }
            }
        }

        fun stars(time: Float, facing: Float) {
            val phase = time % 1.8f / 1.8f
            ring(0.33f + 0.26f * phase, 0.16f + 0.07f * phase, 0.047f, 0xFFDB77, 0.29f * (1f - phase))
            glow(-0.25f, 0.32f, 0.12f, 0.24f, facing, 0xFFCD64, 0.27f * (1f - phase))
            for (i in 0 until 7) {
                val age = (time * 0.58f + i / 7f) % 1f
                val angle = i * 2.39996f + time * 0.3f
                val radius = 0.32f + (i % 4) * 0.065f
                val light = sin(age * PI).toFloat()
                val color = if (i % 3 == 0) 0xFFED6B else 0xFFC65B
                sparkle(
                    cos(angle) * radius,
                    0.16f + age * 0.95f,
                    sin(angle) * radius,
                    (0.024f + 0.028f * light) * (if (i % 3 == 0) 1.4f else 1f),
                    facing,
                    color,
                    light * 0.85f,
                )
            }
        }

        fun aurora(time: Float, facing: Float) {
            for (layer in 0 until 4) {
                val color = if (layer % 2 == 0) 0x38B5FF else 0x4D70FF
                val spin = time * 1.45f + layer * TAU / 4
                for (segment in 0 until 32) {
                    val u = segment / 32f
                    val v = (segment + 1) / 32f
                    val a = spin + u * TAU * 0.86f
                    val b = spin + v * TAU * 0.86f
                    val radiusA = 0.33f + 0.27f * u + layer * 0.016f
                    val radiusB = 0.33f + 0.27f * v + layer * 0.016f
                    val yA = 0.4f + 0.21f * sin(a + spin * 0.5f)
                    val yB = 0.4f + 0.21f * sin(b + spin * 0.5f)
                    val alphaA = 0.48f * sin(u * PI).toFloat()
                    val alphaB = 0.48f * sin(v * PI).toFloat()
                    for (edge in ribbonEdges) {
                        orbitVertex(a, radiusA, yA, 0f, color, alphaA)
                        orbitVertex(a, radiusA + edge, yA + edge * 0.9f, 0f, color, 0f)
                        orbitVertex(b, radiusB + edge, yB + edge * 0.9f, 0f, color, 0f)
                        orbitVertex(b, radiusB, yB, 0f, color, alphaB)
                    }
                }
            }
            for (i in 0 until 3) {
                val angle = i * TAU / 3 + time * 0.62f
                val pulse = 0.5f + 0.5f * sin(time * 2.7f + i)
                val x = cos(angle) * 0.31f
                val z = sin(angle) * 0.31f
                val y = 0.39f + sin(angle) * 0.11f
                glow(x, y, z, 0.17f, facing, 0x39BAFF, 0.42f + 0.2f * pulse)
                sparkle(x, y, z, 0.035f, facing, 0xBCF2FF, 0.8f)
            }
        }

        private fun glow(x: Float, y: Float, z: Float, radius: Float, facing: Float, color: Int, alpha: Float) {
            for (segment in 0 until 16) {
                val a = segment * TAU / 16
                val b = (segment + 1) * TAU / 16
                vertex(x, y, z, color, alpha)
                arcVertex(x, y, z, facing, a, radius, color, 0f)
                arcVertex(x, y, z, facing, b, radius, color, 0f)
                arcVertex(x, y, z, facing, b, radius, color, 0f)
            }
        }

        private fun ring(radius: Float, y: Float, width: Float, color: Int, alpha: Float) {
            for (segment in 0 until 32) {
                val a = TAU * segment / 32
                val b = TAU * (segment + 1) / 32
                orbitVertex(a, radius - width, y, 0f, color, 0f)
                orbitVertex(a, radius, y, 0f, color, alpha)
                orbitVertex(b, radius, y, 0f, color, alpha)
                orbitVertex(b, radius - width, y, 0f, color, 0f)
                orbitVertex(a, radius, y, 0f, color, alpha)
                orbitVertex(a, radius + width, y, 0f, color, 0f)
                orbitVertex(b, radius + width, y, 0f, color, 0f)
                orbitVertex(b, radius, y, 0f, color, alpha)
            }
        }

        private fun orbitVertex(angle: Float, radius: Float, y: Float, wave: Float, color: Int, alpha: Float) {
            vertex(cos(angle) * radius, y + wave * sin(angle), sin(angle) * radius, color, alpha)
        }

        private fun sparkle(x: Float, y: Float, z: Float, size: Float, facing: Float, color: Int, alpha: Float) {
            val dx = cos(facing) * size
            val dz = sin(facing) * size
            val diagonal = (PI / 4).toFloat()
            for (side in 0 until 4) {
                val a = side * TAU / 4
                val b = (side + 1) * TAU / 4
                vertex(x, y, z, color, alpha)
                vertex(x + dx * cos(a), y + size * sin(a), z + dz * cos(a), color, 0f)
                vertex(
                    x + dx * 0.28f * cos(a + diagonal),
                    y + size * 0.28f * sin(a + diagonal),
                    z + dz * 0.28f * cos(a + diagonal),
                    color,
                    0f,
                )
                vertex(x + dx * cos(b), y + size * sin(b), z + dz * cos(b), color, 0f)
            }
        }

        private fun vertex(x: Float, y: Float, z: Float, color: Int, alpha: Float) {
            buffer.vertex(matrix, x, y, z)
                .color(color shr 16 and 0xFF, color shr 8 and 0xFF, color and 0xFF, (alpha * fade * 255).toInt())
                .endVertex()
        }
    }
}
