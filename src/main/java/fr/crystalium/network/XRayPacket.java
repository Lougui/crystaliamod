package fr.crystalium.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Liste des minerais à surligner (envoyée UNIQUEMENT au joueur qui a posé le X-block). */
public record XRayPacket(List<BlockPos> positions, int[] colors, int durationTicks) {
    public static final int MAX = 1024;

    public void encode(FriendlyByteBuf buf) {
        int n = Math.min(positions.size(), MAX);
        buf.writeVarInt(n);
        for (int i = 0; i < n; i++) {
            buf.writeBlockPos(positions.get(i));
            buf.writeInt(colors[i]);
        }
        buf.writeVarInt(durationTicks);
    }

    public static XRayPacket decode(FriendlyByteBuf buf) {
        int n = Math.min(buf.readVarInt(), MAX);
        List<BlockPos> list = new ArrayList<>(n);
        int[] colors = new int[n];
        for (int i = 0; i < n; i++) {
            list.add(buf.readBlockPos());
            colors[i] = buf.readInt();
        }
        return new XRayPacket(list, colors, buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> fr.crystalium.client.XRayRenderer.show(positions, colors, durationTicks)));
        ctx.get().setPacketHandled(true);
    }
}
