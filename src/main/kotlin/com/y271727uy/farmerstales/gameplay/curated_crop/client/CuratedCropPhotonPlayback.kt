package com.y271727uy.farmerstales.gameplay.curated_crop.client

import com.lowdragmc.photon.client.fx.FX
import com.lowdragmc.photon.client.fx.IEffect
import com.lowdragmc.photon.client.gameobject.FXObject
import com.lowdragmc.photon.client.gameobject.emitter.PhotonParticleRenderType
import com.lowdragmc.photon.client.gameobject.emitter.data.RendererSetting
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.eventbus.api.EventPriority
import org.joml.Matrix4f
import kotlin.math.PI

/**
 * Hands the curated-crop aura meshes to Photon's FX runtime, so they render in
 * Photon's particle pass. Only touched when both Photon and LDLib are loaded.
 */
object CuratedCropPhotonPlayback {
    private val active = LinkedHashMap<Key, AuraObject>()

    init {
        MinecraftForge.EVENT_BUS.addListener(
            EventPriority.NORMAL,
            false,
            ClientPlayerNetworkEvent.LoggingOut::class.java,
        ) {
            active.values.forEach { it.remove() }
            active.clear()
        }
    }

    fun play(pos: BlockPos, kind: String) {
        val level = Minecraft.getInstance().level ?: return
        val auras = CuratedCropAuraPlayback.auras(kind)
        if (auras.isEmpty()) return

        active.values.removeIf { it.getRealLevel() !== level || !it.isAlive }
        val runtime = FX().createInternalRuntime()
        val anchor = pos.immutable()
        for (aura in auras) {
            val key = Key(anchor, aura)
            active.remove(key)?.remove()
            if (active.size >= CuratedCropAuraPlayback.MAX_PREVIEWS) {
                active.remove(active.keys.first())?.remove()
            }
            val mesh = AuraObject(anchor, aura)
            runtime.addSceneObjectInternal(mesh)
            active[key] = mesh
        }
        runtime.emmit(object : IEffect {
            override fun getLevel(): Level = level
        })
    }

    private data class Key(val pos: BlockPos, val aura: CuratedCropAuraPlayback.Aura)

    private class AuraObject(
        private val anchor: BlockPos,
        private val aura: CuratedCropAuraPlayback.Aura,
    ) : FXObject() {
        private val bounds = AABB(anchor).inflate(0.5)
        private val localToCamera = Matrix4f()

        override fun name(): String = "farmerstales_curated_crop_aura"

        override fun getRenderType(): PhotonParticleRenderType = AuraRenderType

        override fun isAlive(): Boolean = !removed

        override fun updateTick() {
            val world = getRealLevel() as? ClientLevel
            age++
            if (age >= CuratedCropAuraPlayback.DURATION_TICKS ||
                world == null ||
                world !== Minecraft.getInstance().level ||
                !world.isLoaded(anchor)
            ) {
                remove()
                active.remove(Key(anchor, aura), this)
            }
        }

        override fun render(vertices: VertexConsumer, camera: Camera, partialTick: Float) {
            if (!isAlive ||
                !PhotonParticleRenderType.checkLayer(RendererSetting.Layer.Translucent) ||
                !PhotonParticleRenderType.checkFrustum(bounds)
            ) {
                return
            }
            val eye = camera.position
            if (anchor.distToCenterSqr(eye.x, eye.y, eye.z) > 4096.0) return
            val dx = anchor.x + 0.5 - eye.x
            val dz = anchor.z + 0.5 - eye.z
            localToCamera.translation(dx.toFloat(), (anchor.y - eye.y).toFloat(), dz.toFloat())
            val facing = Mth.atan2(-dz, -dx).toFloat() - PI.toFloat() / 2f
            CuratedCropAuraPlayback.draw(vertices, localToCamera, aura, age + partialTick, facing)
        }
    }

    private object AuraRenderType : PhotonParticleRenderType() {
        override fun begin(buffer: BufferBuilder) {
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
        }

        override fun end(buffer: BufferBuilder) {
            CuratedCropAuraPlayback.flushMesh(buffer)
        }
    }
}
