package zip.nebula.client.core;

import zip.nebula.client.module.ModuleBase;

public abstract class EventModuleBase extends ModuleBase {

   @Override
   public void registerFeatures() {
      if (this.isAccessible()) {
         this.getConfigManager().saveConfig();
      }
   }




   @Override
   public void unregisterFeatures() {
      if (this.isAccessible()) {
         this.getConfigManager().loadConfig();
      }
   }

   public EventModuleBase(String str, String str2, String str3) {
      super(str, str2, str3);
   }

   static {
   }
}
