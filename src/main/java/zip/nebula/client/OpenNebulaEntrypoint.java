package zip.nebula.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * Standard Fabric client entrypoint for OpenNebula.
 */
public final class OpenNebulaEntrypoint implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      NebulaClient.INSTANCE.earlyLoad();
   }
}
