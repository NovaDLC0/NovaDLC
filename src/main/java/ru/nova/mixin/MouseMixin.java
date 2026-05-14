package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import ru.night.event.EventManager;
import ru.night.event.input.MouseUpdateEvent;
import ru.night.event.player.EventLook;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public abstract class MouseMixin {
   @Inject(
      method = {"updateMouse"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cancelCameraMovement(CallbackInfo ci) {
      MouseUpdateEvent event = new MouseUpdateEvent(MinecraftClient.getInstance());
      EventManager.call(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"updateMouse"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
      )},
      locals = LocalCapture.CAPTURE_FAILHARD,
      cancellable = true
   )
   private void onLook(double timeDelta, CallbackInfo ci, double d, double e, double f, double i, double j, int k) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.player != null) {
         EventLook event = new EventLook(d, e * k);
         EventManager.call(event);
         if (!event.isCancelled()) {
            client.player.changeLookDirection(event.yaw, event.pitch);
         }

         ci.cancel();
      }
   }
}
