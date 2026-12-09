package com.y271727uy.farmerstales.network

import com.y271727uy.farmerstales.gameplay.curated_crop.client.CuratedCropPhotonPlayback
import com.y271727uy.farmerstales.gameplay.curated_crop.client.CuratedCropAuraPlayback
import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.fml.ModList
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

/** Asks nearby clients to play one curated-crop effect on a block. */
class CuratedCropEffectPacket(val pos: BlockPos, val kind: String) {
    fun encode(buf: FriendlyByteBuf) {
        buf.writeBlockPos(pos)
        buf.writeUtf(kind)
    }

    companion object {
        @JvmStatic
        fun decode(buf: FriendlyByteBuf) = CuratedCropEffectPacket(buf.readBlockPos(), buf.readUtf())

        @JvmStatic
        fun handle(packet: CuratedCropEffectPacket, ctx: Supplier<NetworkEvent.Context>) {
            val context = ctx.get()
            if (context.direction.receptionSide.isClient) {
                context.enqueueWork {
                    val mods = ModList.get()
                    if (mods.isLoaded("photon") && mods.isLoaded("ldlib")) {
                        CuratedCropPhotonPlayback.play(packet.pos, packet.kind)
                    } else {
                        CuratedCropAuraPlayback.play(packet.pos, packet.kind)
                    }
                }
            }
            context.packetHandled = true
        }
    }
}
