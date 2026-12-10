package fr.crystalium.guide;

import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Livre d'introduction + livre de recettes donnés UNE seule fois par joueur (drapeau dans les données
 * persistantes du joueur, conservées à la mort). Se déconnecter / mourir / changer de dimension ne redonne rien.
 */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StarterBooks {
    public static final String FLAG = "crystalium_starter_books";

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!event.getEntity().level().isClientSide && Config.STARTER_BOOKS.get()) giveIfNeeded(event.getEntity());
    }

    /** @return true si les livres viennent d'être donnés. */
    public static boolean giveIfNeeded(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(FLAG)) return false;
        persisted.putBoolean(FLAG, true);                       // drapeau AVANT de donner
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        give(player, introBook());
        give(player, new ItemStack(ModItems.RECIPE_BOOK.get()));
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    public static ItemStack introBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", "Guide Crystalium");
        tag.putString("author", "Crystalium Faction");
        tag.putBoolean("resolved", true);
        ListTag pages = new ListTag();
        for (String page : PAGES) {
            pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(page))));
        }
        tag.put("pages", pages);
        return book;
    }

    static final String[] PAGES = {
            "§3§lCrystalium Faction§r\n\nBienvenue !\n\nCe livre résume tout le contenu du serveur : minerais, outils, machines, blocs de faction et utilitaires.\n\nToutes les recettes sont dans le §bLivre de recettes§r.",
            "§3§lLes minerais§r\n\n§bCrystalium§r : dans les abîmes (Y -64 à 0), 2x plus rare de Y 1 à 10. Pioche en diamant minimum.\n\n§9Azurite§r, §6Ignium§r, §5Nébulite§r : sous la couche 10 (pierre et deepslate).",
            "§3§lAilleurs§r\n\n§6Ignium§r : aussi dans le Nether.\n§5Nébulite§r : aussi dans l'End.\n\nAstuce : le §bBroyeur§r donne 2 poudres par minerai de Crystalium, et le §bTamiseur§r trouve des pépites dans le gravier.",
            "§3§lPaliers§r\n\nfer\n< §9Azurite§r\n< diamant\n< §6Ignium§r\n< netherite\n< §5Nébulite§r\n< §bCrystalium§r\n< Crystalium infusé\n\nOutils, marteaux et armures existent pour chaque minerai.",
            "§3§lBonus d'armure§r\n\n§bCrystalium§r (set) : Célérité I + Vitesse I.\n§6Ignium§r (set) : Résistance au feu.\n§5Casque en Nébulite§r : Vision nocturne.\n\nLa Nébulite a la même protection que le Crystalium.",
            "§3§lMarteaux§r\n\nMinent en §l3x3§r. Accroupi : un seul bloc.\n\nFortune et Toucher de soie s'appliquent sur §lles 9 blocs§r, pas seulement au centre.\n\nIls ne cassent ni coffres, ni machines, ni obsidienne.",
            "§3§lMachines§r\n\n§bBroyeur§r : minerai -> 2 poudres.\n§bFonderie§r : alliages (Ignacier, Lingot de Nébulite, Crystalium infusé...).\n§bTamiseur§r : gravier, sable, sable des âmes.\n§bCollecteur§r : ramasse les items de son chunk.",
            "§3§lFaction§r\n\n§5Obsidienne renforcée§r : encaisse 4 dégâts d'explosion (TNT : 1, TNT en Crystalium : 2).\n\n§cTNT en Crystalium§r : pour raider.\n\n§bAscenseur§r : saute pour monter, accroupis-toi pour descendre.",
            "§3§lBush d'XP§r\n\nTrouvé dans les grottes des abîmes et les fermes des villages.\n\nPousse sur n'importe quel bloc, même dans le noir, en 3 étapes.\nClic droit quand il est mûr : de l'XP !",
            "§3§lX-block§r\n\nPose-le : pendant 30 s, tu vois les minerais à travers les murs autour de toi (12 blocs).\n\nUsage unique : il se désintègre et ne se récupère pas.",
            "§3§lDétecteur de base§r\n\nTiens-le en main : il affiche un pourcentage d'activité (coffres, machines...) dans les chunks autour.\n\nAucune direction : déplace-toi pour trouver la base !",
            "§3§lDeltaplane§r\n\nTiens-le pendant une chute pour planer. Accroupi : tu replies les ailes.\n\n§3§lBâtons§r\nSoin, vitesse, saut : clic droit, avec un temps de recharge.",
            "§3§lDivers§r\n\n§bSacoche§r : 27 cases portables.\n§bPomme en Crystalium§r : gros bonus de combat (cooldown 30 s).\n\nBon jeu, et bonne chance pour les raids !",
    };

    private StarterBooks() {}
}
