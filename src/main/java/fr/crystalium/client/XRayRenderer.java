package fr.crystalium.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import fr.crystalium.CrystaliumMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/** Contours des minerais révélés par un X-block, dessinés sans test de profondeur (visibles à travers les murs). */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class XRayRenderer {
    private static List<BlockPos> positions = List.of();
    private static int[] colors = new int[0];
    private static int ticksLeft;

    public static void show(List<BlockPos> list, int[] cols, int duration) {
        positions = new ArrayList<>(list);
        colors = cols.clone();
        ticksLeft = duration;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticksLeft > 0 && --ticksLeft == 0) {
            positions = List.of();
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || positions.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(Types.XRAY_LINES);
        float fade = Math.min(1.0F, ticksLeft / 40.0F);
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        for (int i = 0; i < positions.size(); i++) {
            int c = colors[i];
            AABB box = new AABB(positions.get(i)).deflate(0.02);
            LevelRenderer.renderLineBox(pose, vc, box, ((c >> 16) & 255) / 255F, ((c >> 8) & 255) / 255F,
                    (c & 255) / 255F, 0.9F * fade);
        }
        pose.popPose();
        buffers.endBatch(Types.XRAY_LINES);
    }

    /** Sous-classe uniquement pour accéder aux états de rendu "protected" de RenderStateShard. */
    private static final class Types extends RenderType {
        static final RenderType XRAY_LINES = RenderType.create("crystalium_xray_lines",
                DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 4096, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_LINES_SHADER)
                        .setLineState(new LineStateShard(OptionalDouble.of(2.5D)))
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setOutputState(MAIN_TARGET)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .createCompositeState(false));

        private Types(String n, VertexFormat f, VertexFormat.Mode m, int s, boolean a, boolean b, Runnable x, Runnable y) {
            super(n, f, m, s, a, b, x, y);
        }
    }

    private XRayRenderer() {}
}
