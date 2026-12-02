package zip.nebula.client.module.dev;

import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.ModuleBase;

public final class ExampleModule extends ModuleBase {
    public static final ExampleModule INSTANCE = new ExampleModule();
    public static final String BOX_LABEL = "box";
    public static final Role REQUIRED_ROLE = Role.NoPermDev;
    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getConfigManager(),
        "General",
        null,
        2,
        null
    );

    public ExampleModule() {
        super("Dev", "Example Module", "Template module and macro for developers.");
    }

    @Override
    public Role getRequiredRole() {
        return REQUIRED_ROLE;
    }

    @Override
    public void registerFeatures() {
        if (this.isAccessible()) {
            this.getConfigManager().loadConfig();
            ClientEventBus.processPayloadPrimary(this);
        }
    }

    @Override
    public String getIconName() {
        return BOX_LABEL;
    }

    @Override
    public void unregisterFeatures() {
        if (this.isAccessible()) {
            this.getConfigManager().saveConfig();
        }
    }
}
