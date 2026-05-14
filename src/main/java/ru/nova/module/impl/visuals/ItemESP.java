package ru.night.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.OptionalDouble;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderPhase.LineWidth;
import net.minecraft.client.render.RenderPhase.Texture;
import org.joml.Matrix4f;
import ru.night.event.EventInit;
import ru.night.event.render.EventRender3D;
import ru.night.module.api.Category;
import ru.night.module.api.IModule;
import ru.night.module.api.Module;
import ru.night.util.color.ColorUtil;
import ru.night.util.render.world.WorldRenderUtil;

@IModule(name = "Item ESP", description = " ", category = Category.Visuals, bind = -1)
@Environment(EnvType.CLIENT)
public class ItemESP extends Module {
      private static final int QUAD_BUFFER_SIZE_BYTES = 1024;
      private static final Identifier GLOW_TEXTURE_C = Identifier.of("night", "textures/world/dashbloom.png");
      private static final Identifier GLOW_TEXTURE_G = Identifier.of("night", "textures/world/dashbloomsample.png");
      private static final String PIPELINE_NAMESPACE = "night";
      private static final RenderPipeline BOX_FILL_PIPELINE = RenderPipelines.register(
                  RenderPipeline.builder(new Snippet[] { RenderPipelines.POSITION_COLOR_SNIPPET })
                              .withLocation(Identifier.of("minecraft", "rendertype_lequal_depth_test"))
                              .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                              .withCull(false)
                              .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                              .withDepthWrite(false)
                              .withBlend(BlendFunction.LIGHTNING)
                              .build());
      private static final RenderPipeline BOX_LINE_PIPELINE = RenderPipelines.register(
                  RenderPipeline.builder(new Snippet[] { RenderPipelines.POSITION_COLOR_SNIPPET })
                              .withLocation(Identifier.of("minecraft", "rendertype_lines"))
                              .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                              .withCull(false)
                              .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                              .withDepthWrite(false)
                              .withBlend(BlendFunction.LIGHTNING)
                              .build());
      private static final RenderLayer BOX_FILL_LAYER = RenderLayer.of(
                  "night_itemesp_box_fill", 1024, false, true, BOX_FILL_PIPELINE,
                  MultiPhaseParameters.builder().build(false));
      private static final RenderLayer BOX_LINE_LAYER = RenderLayer.of(
                  "night_itemesp_box_line",
                  1024,
                  false,
                  true,
                  BOX_LINE_PIPELINE,
                  MultiPhaseParameters.builder().lineWidth(new LineWidth(OptionalDouble.of(2.0))).build(false));
      private static final RenderPipeline GLOW_PIPELINE = RenderPipelines.register(
                  RenderPipeline.builder(new Snippet[] { RenderPipelines.POSITION_TEX_COLOR_SNIPPET })
                              .withLocation(Identifier.of("night", "itemesp_glow"))
                              .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                              .withCull(false)
                              .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                              .withDepthWrite(false)
                              .withBlend(BlendFunction.LIGHTNING)
                              .build());
      private static final RenderLayer GLOW_LAYER = RenderLayer.of(
                  "night_itemesp_glow", 1024, false, true, GLOW_PIPELINE,
                  MultiPhaseParameters.builder().texture(new Texture(GLOW_TEXTURE_C, false)).build(false));
      private static final RenderLayer GLOW_LAYER_G = RenderLayer.of(
                  "night_itemesp_glow_g",
                  1024,
                  false,
                  true,
                  GLOW_PIPELINE,
                  MultiPhaseParameters.builder().texture(new Texture(GLOW_TEXTURE_G, false)).build(false));

      @EventInit
      public void render(EventRender3D event) {
            if (mc.world != null && mc.player != null) {
                  BufferAllocator allocator = new BufferAllocator(262144);
                  Immediate immediate = VertexConsumerProvider.immediate(allocator);

                  try {
                        for (Entity ent : mc.world.getEntities()) {
                              if (ent instanceof ItemEntity) {
                                    this.renderBox(event.getMatrixStack(), immediate, ent, event.getTickDelta());
                              }
                        }

                        immediate.draw();
                  } finally {
                        allocator.close();
                  }
            }
      }

      private void renderBox(MatrixStack matrices, Immediate immediate, Entity target, float partialTicks) {
            if (target != null) {
                  Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
                  double x = target.lastRenderX + (target.getX() - target.lastRenderX) * partialTicks;
                  double y = target.lastRenderY + (target.getY() - target.lastRenderY) * partialTicks;
                  double z = target.lastRenderZ + (target.getZ() - target.lastRenderZ) * partialTicks;
                  double size = 0.4;
                  double halfSize = size / 2.0;
                  double offsetY = 0.25;
                  double minX = x - halfSize - cameraPos.x;
                  double minY = y - halfSize + offsetY - cameraPos.y;
                  double minZ = z - halfSize - cameraPos.z;
                  double maxX = x + halfSize - cameraPos.x;
                  double maxY = y + halfSize + offsetY - cameraPos.y;
                  double maxZ = z + halfSize - cameraPos.z;
                  float alphaPC = 1.0F;
                  int fadeColor = ColorUtil.fade();
                  int baseColor = ColorUtil.multAlpha(fadeColor, alphaPC);
                  int color1 = ColorUtil.multDark(baseColor, 0.1F);
                  int color2 = ColorUtil.multDark(baseColor, 1.0F);
                  int color3 = ColorUtil.multDark(baseColor, 0.1F);
                  int color4 = ColorUtil.multDark(baseColor, 1.0F);
                  int[] gradientColors = new int[] {
                              ColorUtil.gradient(color1, color2, 0, 7),
                              ColorUtil.gradient(color2, color3, 90, 7),
                              ColorUtil.gradient(color3, color4, 180, 7),
                              ColorUtil.gradient(color4, color1, 270, 7)
                  };
                  float rotation = (float) (System.currentTimeMillis() % 5400L / 15.0);
                  matrices.push();
                  matrices.translate((minX + maxX) / 2.0, (minY + maxY) / 2.0, (minZ + maxZ) / 2.0);
                  matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotation));
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
                  matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
                  matrices.translate(-(minX + maxX) / 2.0, -(minY + maxY) / 2.0, -(minZ + maxZ) / 2.0);
                  Matrix4f matrix1 = matrices.peek().getPositionMatrix();
                  VertexConsumer fillBuffer1 = immediate.getBuffer(BOX_FILL_LAYER);
                  WorldRenderUtil.drawBoxFill(fillBuffer1, matrix1, minX, minY, minZ, maxX, maxY, maxZ, gradientColors,
                              60);
                  VertexConsumer lineBuffer1 = immediate.getBuffer(BOX_LINE_LAYER);
                  WorldRenderUtil.drawBoxOutline(lineBuffer1, matrix1, minX, minY, minZ, maxX, maxY, maxZ,
                              gradientColors, 200,
                              0.25, 0.08);
                  matrices.pop();
                  matrices.push();
                  matrices.translate((minX + maxX) / 2.0, (minY + maxY) / 2.0, (minZ + maxZ) / 2.0);
                  matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-rotation));
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-rotation));
                  matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-rotation));
                  matrices.translate(-(minX + maxX) / 2.0, -(minY + maxY) / 2.0, -(minZ + maxZ) / 2.0);
                  Matrix4f matrix2 = matrices.peek().getPositionMatrix();
                  VertexConsumer fillBuffer2 = immediate.getBuffer(BOX_FILL_LAYER);
                  WorldRenderUtil.drawBoxFill(fillBuffer2, matrix2, minX, minY, minZ, maxX, maxY, maxZ, gradientColors,
                              60);
                  VertexConsumer lineBuffer2 = immediate.getBuffer(BOX_LINE_LAYER);
                  WorldRenderUtil.drawBoxOutline(lineBuffer2, matrix2, minX, minY, minZ, maxX, maxY, maxZ,
                              gradientColors, 200,
                              0.25, 0.08);
                  matrices.pop();
                  double centerX = (minX + maxX) / 2.0;
                  double centerY = (minY + maxY) / 2.0;
                  double centerZ = (minZ + maxZ) / 2.0;
                  matrices.push();
                  matrices.translate(centerX, centerY, centerZ);
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
                  matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
                  Matrix4f glowMatrix = matrices.peek().getPositionMatrix();
                  int glowColor = ColorUtil.multAlpha(fadeColor, alphaPC);
                  float glowSize = (float) Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)) * 0.8F;
                  WorldRenderUtil.drawGlow(immediate.getBuffer(GLOW_LAYER), glowMatrix, glowColor, 160,
                              glowSize * 3.0F);
                  WorldRenderUtil.drawGlow(immediate.getBuffer(GLOW_LAYER_G), glowMatrix, glowColor, 140, glowSize);
                  matrices.pop();
            }
      }
}
