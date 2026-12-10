package fr.crystalium.network;

import fr.crystalium.CrystaliumMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CrystaliumMod.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        // Serveur -> client uniquement : le client ne peut RIEN demander au serveur par ce canal.
        CHANNEL.registerMessage(0, XRayPacket.class, XRayPacket::encode, XRayPacket::decode, XRayPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private ModNetwork() {}
}
