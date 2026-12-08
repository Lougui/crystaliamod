package fr.crystalium.entity;

import fr.crystalium.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** TNT de raid : souffle un peu plus fort et inflige 2 points de dégâts à l'obsidienne renforcée. */
public class PrimedCrystaliumTnt extends PrimedTnt {
    public static final float POWER = 5.0F;

    public PrimedCrystaliumTnt(EntityType<? extends PrimedTnt> type, Level level) {
        super(type, level);
    }

    public static PrimedCrystaliumTnt create(Level level, double x, double y, double z, @Nullable LivingEntity igniter) {
        PrimedCrystaliumTnt tnt = new PrimedCrystaliumTnt(ModEntities.CRYSTALIUM_TNT.get(), level);
        tnt.setPos(x, y, z);
        double angle = level.random.nextDouble() * (Math.PI * 2D);
        tnt.setDeltaMovement(-Math.sin(angle) * 0.02D, 0.2D, -Math.cos(angle) * 0.02D);
        tnt.setFuse(80);
        tnt.xo = x;
        tnt.yo = y;
        tnt.zo = z;
        return tnt;
    }

    @Override
    protected void explode() {
        level().explode(this, getX(), getY(0.0625D), getZ(), POWER, Level.ExplosionInteraction.TNT);
    }
}
