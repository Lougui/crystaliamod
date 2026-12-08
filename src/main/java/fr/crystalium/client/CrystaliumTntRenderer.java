package fr.crystalium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.crystalium.entity.PrimedCrystaliumTnt;
import fr.crystalium.registry.ModBlocks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CrystaliumTntRenderer extends EntityRenderer<PrimedCrystaliumTnt> {
    private final BlockRenderDispatcher blockRenderer;

    public CrystaliumTntRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.5F;
        this.blockRenderer = ctx.getBlockRenderDispatcher();
    }

    @Override
    public void render(PrimedCrystaliumTnt entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0.0F, 0.5F, 0.0F);
        int fuse = entity.getFuse();
        if ((float) fuse - partialTicks + 1.0F < 10.0F) {
            float f = 1.0F - ((float) fuse - partialTicks + 1.0F) / 10.0F;
            f = Mth.clamp(f, 0.0F, 1.0F);
            f *= f;
            f *= f;
            float scale = 1.0F + f * 0.3F;
            pose.scale(scale, scale, scale);
        }
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.translate(-0.5F, -0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        TntMinecartRenderer.renderWhiteSolidBlock(blockRenderer, ModBlocks.CRYSTALIUM_TNT.get().defaultBlockState(),
                pose, buffers, light, fuse / 5 % 2 == 0);
        pose.popPose();
        super.render(entity, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(PrimedCrystaliumTnt entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
