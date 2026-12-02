package zip.nebula.client.core;

import zip.nebula.client.module.ModuleBase;

public abstract class EventModuleBase extends ModuleBase {

    public EventModuleBase(String id, String displayName, String description) {
        super(id, displayName, description);
    }

    @Override
    public void registerFeatures() {
        if (this.isAccessible()) {
            this.getConfigManager().loadConfig();
        }
    }

    @Override
    public void unregisterFeatures() {
        if (this.isAccessible()) {
            this.getConfigManager().saveConfig();
        }
    }
}
