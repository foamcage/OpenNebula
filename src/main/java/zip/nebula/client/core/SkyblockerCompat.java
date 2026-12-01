package zip.nebula.client.core;

import java.lang.reflect.Method;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class SkyblockerCompat {
   public static final SkyblockerCompat INSTANCE = new SkyblockerCompat();

   public final void handleSkyblocker() {
      if (FabricLoader.getInstance().isModLoaded("skyblocker")) {
         try {
            Class classVal = Class.forName("de.hysky.skyblocker.config.SkyblockerConfigManager");
            Class[] classVals = new Class[]{Consumer.class};
            Method method = classVal.getMethod("updateOnly", classVals);
            Object[] objs = new Object[]{((java.util.function.Consumer) SkyblockerCompat::handleUiAndVisuals)};
            method.invoke(null, objs);
         } catch (Exception ex) {
            NebulaClient.INSTANCE
               .getLOGGER()
               .error("Failed to disable Skyblocker input calculator and fancy bars. Please do this manually in the Skyblocker config.");
         }
      }
   }

   public static final void handleUiAndVisuals(Object obj) {
      try {
      Object item = obj.getClass().getField("uiAndVisuals").get(obj);
      Object item2 = item.getClass().getField("inputCalculator").get(item);
      item2.getClass().getField("enabled").setBoolean(item2, false);
      item2 = item.getClass().getField("bars").get(item);
      item2.getClass().getField("enableBars").setBoolean(item2, false);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }
}
