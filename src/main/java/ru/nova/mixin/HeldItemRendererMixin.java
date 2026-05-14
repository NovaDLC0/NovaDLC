package ru.night.mixin;

import com.google.common.base.MoreObjects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.night.event.EventManager;
import ru.night.event.render.HandAnimationEvent;
import ru.night.event.render.RenderItemEvent;
import ru.night.module.impl.combat.auraProcess.rotationProcess.impl.FreeLookUtil;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin {
   @Shadow
   private ItemStack mainHand;
   @Shadow
   private ItemStack offHand;
   @Shadow
   private float equipProgressMainHand;
   @Shadow
   private float lastEquipProgressMainHand;
   @Shadow
   private float equipProgressOffHand;
   @Shadow
   private float lastEquipProgressOffHand;

   @Shadow
   protected abstract void renderFirstPersonItem(
      AbstractClientPlayerEntity var1, float var2, float var3, Hand var4, float var5, ItemStack var6, float var7, MatrixStack var8, VertexConsumerProvider var9, int var10
   );

   @Inject(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fullRenderItemOverride(float tickProgress, MatrixStack matrices, Immediate vertexConsumers, ClientPlayerEntity player, int light, CallbackInfo ci) {
      ci.cancel();
      float f = player.getHandSwingProgress(tickProgress);
      Hand hand = (Hand)MoreObjects.firstNonNull(player.preferredHand, Hand.MAIN_HAND);
      float pitch = player.getLerpedPitch(tickProgress);
      float renderPitch = MathHelper.lerp(tickProgress, player.lastRenderPitch, player.renderPitch);
      float renderYaw = MathHelper.lerp(tickProgress, player.lastRenderYaw, player.renderYaw);
      MinecraftClient mc = MinecraftClient.getInstance();
      if (FreeLookUtil.active) {
         float cameraPitch = mc.gameRenderer.getCamera().getPitch();
         float cameraYaw = mc.gameRenderer.getCamera().getYaw();
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((cameraPitch - renderPitch) * 0.1F));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((cameraYaw - renderYaw) * 0.1F));
      } else {
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((player.getPitch(tickProgress) - renderPitch) * 0.1F));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((player.getYaw(tickProgress) - renderYaw) * 0.1F));
      }

      boolean renderMainHand = true;
      boolean renderOffHand = true;
      ItemStack mainStack = player.getMainHandStack();
      ItemStack offStack = player.getOffHandStack();
      boolean hasBow = mainStack.isOf(Items.BOW) || offStack.isOf(Items.BOW);
      boolean hasCrossbow = mainStack.isOf(Items.CROSSBOW) || offStack.isOf(Items.CROSSBOW);
      if (hasBow || hasCrossbow) {
         if (player.isUsingItem()) {
            ItemStack activeStack = player.getActiveItem();
            Hand activeHand = player.getActiveHand();
            if (activeStack.isOf(Items.BOW) || activeStack.isOf(Items.CROSSBOW)) {
               renderMainHand = activeHand == Hand.MAIN_HAND;
               renderOffHand = activeHand == Hand.OFF_HAND;
            }
         } else if (this.night$isChargedCrossbow(mainStack)) {
            renderOffHand = false;
         }
      }

      if (renderMainHand) {
         float swing = hand == Hand.MAIN_HAND ? f : 0.0F;
         float equip = 1.0F - MathHelper.lerp(tickProgress, this.lastEquipProgressMainHand, this.equipProgressMainHand);
         matrices.push();
         RenderItemEvent renderItemEvent = new RenderItemEvent(matrices, Hand.MAIN_HAND);
         EventManager.call(renderItemEvent);
         this.renderFirstPersonItem(player, tickProgress, pitch, Hand.MAIN_HAND, swing, this.mainHand, equip, matrices, vertexConsumers, light);
         matrices.pop();
      }

      if (renderOffHand) {
         float swing = hand == Hand.OFF_HAND ? f : 0.0F;
         float equip = 1.0F - MathHelper.lerp(tickProgress, this.lastEquipProgressOffHand, this.equipProgressOffHand);
         matrices.push();
         RenderItemEvent renderItemEvent = new RenderItemEvent(matrices, Hand.OFF_HAND);
         EventManager.call(renderItemEvent);
         this.renderFirstPersonItem(player, tickProgress, pitch, Hand.OFF_HAND, swing, this.offHand, equip, matrices, vertexConsumers, light);
         matrices.pop();
      }

      vertexConsumers.draw();
   }

   @WrapOperation(
      method = {"renderFirstPersonItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FFLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V",
         ordinal = 2
      )}
   )
   private void handAnimationHook(
      HeldItemRenderer instance,
      float swingProgress,
      float equipProgress,
      MatrixStack matrices,
      int armX,
      Arm arm,
      Operation<Void> original,
      @Local(ordinal = 0,argsOnly = true) AbstractClientPlayerEntity player,
      @Local(ordinal = 0,argsOnly = true) Hand hand
   ) {
      HandAnimationEvent event = new HandAnimationEvent(matrices, hand, swingProgress);
      EventManager.call(event);
      if (!event.isCancelled()) {
         original.call(new Object[]{instance, swingProgress, equipProgress, matrices, armX, arm});
      }
   }

   @Unique
   private boolean night$isChargedCrossbow(ItemStack stack) {
      return stack.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(stack);
   }
}
