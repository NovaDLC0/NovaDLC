package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.night.util.render.capture.EntityFramebufferCaptureManager;

@Environment(EnvType.CLIENT)
@Mixin({WorldRenderer.class})
public abstract class WorldRendererEntityCaptureMixin {
   @Inject(
      method = {"renderEntity"},
      at = {@At("HEAD")}
   )
   private void captureEntity(
      Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci
   ) {
      EntityFramebufferCaptureManager manager = EntityFramebufferCaptureManager.getInstance();
      if (manager.isCaptureFrameActive()) {
         manager.captureEntity(entity, cameraX, cameraY, cameraZ, tickDelta, matrices);
      }
   }
}
