package ru.night.mixin;

import com.mojang.authlib.GameProfile;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.night.module.impl.visuals.SkinManager;

@Environment(EnvType.CLIENT)
@Mixin({ PlayerListEntry.class })
public abstract class PlayerListEntryMixin {
   @Unique
   private static final Identifier CAPE_TEXTURE = Identifier.of("night", "textures/cape.png");

   @Inject(method = { "texturesSupplier" }, at = { @At("RETURN") }, cancellable = true)
   private static void injectCapeTexture(GameProfile profile, CallbackInfoReturnable<Supplier<SkinTextures>> cir) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null) {
         Session session = client.getSession();
         if (session != null) {
            UUID sessionUuid = session.getUuidOrNull();
            if (sessionUuid != null && Objects.equals(sessionUuid, profile.getId())) {
               Supplier<SkinTextures> originalSupplier = (Supplier<SkinTextures>) cir.getReturnValue();
               if (originalSupplier != null) {
                  SkinTextures originalTextures = originalSupplier.get();
                  if (originalTextures != null) {
                     SkinTextures processedTextures = originalTextures;
                     if (client.player != null && Objects.equals(sessionUuid, client.player.getUuid())) {
                        SkinTextures newTextures = SkinManager.updatedPlayerSkin(originalTextures, client.player);
                        if (newTextures != originalTextures
                              && !Objects.equals(newTextures.texture(), originalTextures.texture())) {
                           processedTextures = newTextures;
                        }
                     }

                     SkinTextures updatedTextures = new SkinTextures(
                           processedTextures.texture(),
                           processedTextures.textureUrl(),
                           CAPE_TEXTURE,
                           processedTextures.elytraTexture(),
                           processedTextures.model(),
                           processedTextures.secure());
                     cir.setReturnValue((Supplier<SkinTextures>) () -> updatedTextures);
                  }
               }
            }
         }
      }
   }

   @Inject(method = { "getSkinTextures" }, at = { @At("RETURN") }, cancellable = true)
   private void injectSkinManager(CallbackInfoReturnable<SkinTextures> cir) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.player != null) {
         PlayerListEntry self = (PlayerListEntry) (Object) this;
         SkinTextures originalTextures = (SkinTextures) cir.getReturnValue();
         if (originalTextures != null) {
            if (client.getNetworkHandler() != null) {
               PlayerListEntry playerEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
               if (playerEntry == self) {
                  SkinTextures updatedTextures = SkinManager.updatedPlayerSkin(originalTextures, client.player);
                  if (updatedTextures != originalTextures) {
                     cir.setReturnValue(updatedTextures);
                  }
               }
            }
         }
      }
   }
}
