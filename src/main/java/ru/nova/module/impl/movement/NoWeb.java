package ru.night.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import ru.night.event.EventInit;
import ru.night.event.impl.EventUpdate;
import ru.night.module.api.Category;
import ru.night.module.api.IModule;
import ru.night.module.api.Module;
import ru.night.util.other.Mathf;
import ru.night.util.player.MoveUtil;
import ru.night.util.player.PlayerUtil;

@IModule(
   name = "No Web",
   description = "",
   category = Category.Movement,
   bind = -1
)
@Environment(EnvType.CLIENT)
public class NoWeb extends Module {
   @EventInit
   public void onEvent(EventUpdate e) {
      if (!PlayerUtil.nullCheck() && PlayerUtil.isPlayerInWeb()) {
         double[] speed = MoveUtil.calculateDirection(Mathf.random(0.62F, 0.64F));
         mc.player.setVelocity(speed[0], mc.options.jumpKey.isPressed() ? 1.2 : (mc.options.sneakKey.isPressed() ? -2.0 : 0.0), speed[1]);
      }
   }
}
