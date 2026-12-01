package zip.nebula.client.module;

import androidx.compose.ui.graphics.Color;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.model.Role;
import zip.nebula.restoration.OfflineModuleAvailability;

public abstract class ModuleBase {
   public final String categoryName;
   public final String moduleName;
   public final String description;
   public final ConfigManager configManager;
   public final Role requiredRole;
   public final String iconName;
   public final Color accentColor;
   public static final int STABILITY_FLAGS = ConfigManager.STABILITY_FLAGS;

   public final String getCategoryName() {
      return this.categoryName;
   }

   public Role getRequiredRole() {
      return this.requiredRole;
   }

   public final String getModuleName() {
      return this.moduleName;
   }

   public abstract void registerFeatures();

   private final boolean checkRoleAccessLocal() {
      return NebulaClient.INSTANCE.hasRole(this.getRequiredRole());
   }

   public String getIconName() {
      return this.iconName;
   }

   public final ConfigManager getConfigManager() {
      return this.configManager;
   }

   public final String getDescription() {
      return this.description;
   }

   public Color getAccentColor() {
      return this.accentColor;
   }

   public abstract void unregisterFeatures();

   public ModuleBase(String categoryName2, String moduleName2, String description2) {
      this.categoryName = categoryName2;
      this.moduleName = moduleName2;
      this.description = description2;
      this.configManager = new ConfigManager(this.moduleName);
      this.requiredRole = Role.User;
      this.iconName = null;
      this.accentColor = null;
   }

   public final boolean isAccessible() {
      boolean flag = this.checkRoleAccessLocal();
      return (OfflineModuleAvailability.isInstalledModule(this)) || (flag);
   }
}
