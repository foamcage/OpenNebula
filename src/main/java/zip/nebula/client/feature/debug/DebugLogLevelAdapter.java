package zip.nebula.client.feature.debug;

import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.NativeLogCallback;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;

public final class DebugLogLevelAdapter implements NativeLogCallback {
   @Override
   public void log(String str, String str2) {
      if (!NebulaClient.INSTANCE.isDevMode()) {
         switch (str.hashCode()) {
            case 2251950:
               if (str.equals("INFO")) {
                  NebulaClient.INSTANCE.getLOGGER().info(str2);
                  return;
               }
               break;
            case 2656902:
               if (str.equals("WARN")) {
                  NebulaClient.INSTANCE.getLOGGER().warn(str2);
                  return;
               }
               break;
            case 64921139:
               if (str.equals("DEBUG")) {
                  NebulaClient.INSTANCE.getLOGGER().debug(str2);
                  return;
               }
               break;
            case 66247144:
               if (str.equals("ERROR")) {
                  NebulaClient.INSTANCE.getLOGGER().error(str2);
                  return;
               }
         }

         NebulaClient.INSTANCE.getLOGGER().error("Unknown log level found " + str + " - " + str2);
      } else {
         switch (str.hashCode()) {
            case 2251950:
               if (str.equals("INFO")) {
                  NebulaClient.INSTANCE.getLOGGER().info(str2);
                  return;
               }
               break;
            case 2656902:
               if (str.equals("WARN")) {
                  NebulaClient.INSTANCE.getLOGGER().warn(str2);
                  return;
               }
               break;
            case 64921139:
               if (str.equals("DEBUG")) {
                  PathfinderSessionLogger.INSTANCE.applyText(str2);
                  return;
               }
               break;
            case 66247144:
               if (str.equals("ERROR")) {
                  NebulaRuntime.valueWithDefaults(str2, null, 2, null);
                  return;
               }
         }

         NebulaRuntime.valueWithDefaults("Unknown log level found " + str + " - " + str2, null, 2, null);
      }
   }
}
