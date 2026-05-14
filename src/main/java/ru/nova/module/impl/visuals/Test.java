package ru.night.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import ru.night.event.EventInit;
import ru.night.event.render.RenderEvent;
import ru.night.module.api.Category;
import ru.night.module.api.IModule;
import ru.night.module.api.Module;
import ru.night.module.api.setting.Setting;
import ru.night.module.api.setting.impl.SliderSetting;

@IModule(name = "Test", description = "", category = Category.Visuals, bind = -1)
@Environment(EnvType.CLIENT)
public class Test extends Module {
   public static SliderSetting a6 = new SliderSetting("Громкость", 5.0F, 1.0F, 100.0F, 1.0F, false);
   // public MP3Player player = new MP3Player();

   public Test() {
      this.addSettings(new Setting[] { a6 });
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @EventInit
   public void onRender(RenderEvent e) {
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }
}
