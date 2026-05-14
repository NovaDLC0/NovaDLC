package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({EntityRenderDispatcher.class})
public interface EntityRenderDispatcherAccessor {
   @Accessor("renderShadows")
   boolean night$getRenderShadows();

   @Accessor("renderShadows")
   void night$setRenderShadows(boolean var1);
}
