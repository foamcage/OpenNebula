package zip.nebula.client.feature.dungeonutils.room;

import zip.nebula.client.NebulaClient;

import zip.nebula.client.feature.dungeonutils.brush.BrushFeature;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerFeature;
public final class DungeonCoordSyncHelper {
   public static final DungeonCoordSyncHelper INSTANCE = new DungeonCoordSyncHelper();
   public static long timestamp;
   public static long TIMESTAMP = -1L;

   public final void updateTimestamp() {
      TIMESTAMP = -1L;
      BrushFeature.INSTANCE.clearState();
      RoutesFeature.INSTANCE.getEntriesMap().clear();
      DungeonBreakerFeature.INSTANCE.clearState();
   }

   public final void updateCoordSync() {
      long printTeamInfo = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintTeamInfo();
      if (TIMESTAMP != printTeamInfo) {
         try {
            BrushFeature.INSTANCE.updateBrush();
            RoutesFeature.INSTANCE.clearState();
            DungeonBreakerFeature.INSTANCE.clearStateSecondary();
            TIMESTAMP = printTeamInfo;
         } catch (Exception ex) {
            this.updateTimestamp();
            if (System.currentTimeMillis() - timestamp >= 10000L) {
               NebulaClient.INSTANCE.getLOGGER().error("Unable to update dungeon coordinates, will retry", ex);
               timestamp = System.currentTimeMillis();
            }
         }
      }
   }
}
