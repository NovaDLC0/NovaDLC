package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.night.event.EventManager;
import ru.night.event.input.CursorLockEvent;
import ru.night.event.input.MouseButtonEvent;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public class MouseClickMixin {
   @Inject(
      method = {"onMouseButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void handleMenuMouseClick(long window, int button, int action, int mods, CallbackInfo ci) {
      double[] xPos = new double[1];
      double[] yPos = new double[1];
      GLFW.glfwGetCursorPos(window, xPos, yPos);
      MouseButtonEvent event = new MouseButtonEvent(window, button, action, mods, xPos[0], yPos[0]);
      EventManager.call(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"lockCursor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void preventCursorLock(CallbackInfo ci) {
      MinecraftClient client = MinecraftClient.getInstance();
      long handle = 0L;
      if (client != null && client.getWindow() != null) {
         handle = client.getWindow().getHandle();
      }

      CursorLockEvent event = new CursorLockEvent(client, handle);
      EventManager.call(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }
}
