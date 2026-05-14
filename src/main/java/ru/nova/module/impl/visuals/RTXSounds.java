package ru.night.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import ru.night.Night;
import ru.night.event.EventInit;
import ru.night.event.impl.EventUpdate;
import ru.night.module.api.Category;
import ru.night.module.api.IModule;
import ru.night.module.api.Module;
import ru.night.module.api.setting.Setting;
import ru.night.module.api.setting.impl.BooleanSetting;
import ru.night.module.api.setting.impl.ModeSetting;

@IModule(
   name = "RTX Sounds",
   description = " ",
   category = Category.Visuals,
   bind = -1
)
@Environment(EnvType.CLIENT)
public class RTXSounds extends Module {
   public static ModeSetting performancePriority = new ModeSetting("Качество звука", "Производительность", "Производительность", "Качество");
   public static BooleanSetting stereo = new BooleanSetting("3д стерео", true);
   public static BooleanSetting tone = new BooleanSetting("Тон", true);

   public RTXSounds() {
      this.addSettings(new Setting[]{performancePriority, stereo, tone});
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.player != null) {
         Night.rtx.updateMixer();
      }
   }

   @EventInit
   public void onUpdate(EventUpdate e) {
      if (Night.rtx != null) {
         Night.rtx.updateMixer();
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      Night.rtx.setState(false);
   }
}
