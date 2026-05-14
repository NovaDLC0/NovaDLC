package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.night.Night;
import ru.night.event.EventManager;
import ru.night.event.input.KeyInputEvent;
import ru.night.module.impl.client.MenuSettingsModule;
import ru.night.ui.gui.GuiClient;

@Environment(EnvType.CLIENT)
@Mixin({Keyboard.class})
public class KeyboardMixin {
   @Inject(
      method = {"onKey"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void handleMenuKeyEvent(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
      if (Night.isModInitialized() && Night.get != null) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client != null && client.getWindow() != null && client.currentScreen == null) {
            KeyInputEvent event = new KeyInputEvent(window, key, scancode, action, mods);
            EventManager.call(event);
            if (event.action() == 1 && client.currentScreen == null) {
               MenuSettingsModule module = MenuSettingsModule.getInstanceIfAvailable();
               int menuKey = module != null && module.bind != -1 ? module.bind : 344;
               if (menuKey != -1 && event.key() == menuKey) {
                  GuiClient gui = Night.get.getGuiClient();
                  if (gui != null) {
                     client.setScreen(gui);
                     if (client.mouse != null) {
                        client.mouse.unlockCursor();
                     }

                     event.cancel();
                  }
               }
            }

            if (event.isCancelled()) {
               ci.cancel();
            }
         }
      }
   }
}
