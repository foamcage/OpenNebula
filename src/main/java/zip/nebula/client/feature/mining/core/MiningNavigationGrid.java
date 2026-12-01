package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import java.util.Set;

public final class MiningNavigationGrid {
   public final long originCellKey;
   public final Map standPositions;
   public final Map supportBlocks;
   public final Map clearanceScores;
   public final Set blockedCellKeys;

   public MiningNavigationGrid(long originCellKey2, Map standPositions2, Map supportBlocks2, Map clearanceScores2, Set blockedCellKeys2) {
      this.originCellKey = originCellKey2;
      this.standPositions = standPositions2;
      this.supportBlocks = supportBlocks2;
      this.clearanceScores = clearanceScores2;
      this.blockedCellKeys = blockedCellKeys2;
   }

   public final long getOriginCellKey() {
      return this.originCellKey;
   }

   public final Map getStandPositions() {
      return this.standPositions;
   }

   public final Map getSupportBlocks() {
      return this.supportBlocks;
   }

   public final Map getClearanceScores() {
      return this.clearanceScores;
   }

   public final Set getBlockedCellKeys() {
      return this.blockedCellKeys;
   }
}
