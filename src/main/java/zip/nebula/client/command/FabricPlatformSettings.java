package zip.nebula.client.command;

import dev.rollczi.litecommands.platform.PlatformSettings;

public class FabricPlatformSettings implements PlatformSettings {
   public boolean nativePermissions = true;
   public String inputInspectionDisplay = "...";



   public String getMessage() {
      return this.inputInspectionDisplay;
   }

   public static boolean isGuardInitialized() {
      return true;
   }

   static {
      if (!isGuardInitialized()) {
      }
   }

   public boolean isSuccess() {
      return this.nativePermissions;
   }
}
