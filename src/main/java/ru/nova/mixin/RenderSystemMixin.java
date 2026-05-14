package ru.night.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.night.Night;

@Environment(EnvType.CLIENT)
@Mixin({RenderSystem.class})
public class RenderSystemMixin {
   @Inject(
      method = {"flipFrame(JLnet/minecraft/client/util/tracy/TracyFrameCapturer;)V"},
      at = {@At("HEAD")}
   )
   private static void flipFrame(long window, TracyFrameCapturer capturer, CallbackInfo ci) {
      Night.onRender();
   }
}
