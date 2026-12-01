package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.autonucleus.setup.NucleusLeg;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.setup.WaypointDiscoverySource;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
public final class CrystalZoneState {
   public final NucleusCrystalStage zone;
   public final MutableState spotsState;
   public final MutableState progressState;
   public boolean isVisited;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public CrystalZoneState(NucleusCrystalStage zone2) {
      this.zone = zone2;
      this.spotsState = ComposeStateUtils.mutableStateOf(MapsKt.emptyMap());
      this.progressState = ComposeStateUtils.mutableStateOf(new NucleusLeg(null, null, 3, null));
   }

   public final NucleusCrystalStage getZone() {
      return this.zone;
   }

   public final Map getSpots() {
      androidx.compose.runtime.State spotsState2 = this.spotsState;
      return (Map)spotsState2.getValue();
   }

   private void setSpots(Map map) {
      MutableState spotsState2 = this.spotsState;
      spotsState2.setValue(map);
   }

   public final NucleusLeg getProgress() {
      androidx.compose.runtime.State progressState2 = this.progressState;
      return (NucleusLeg)progressState2.getValue();
   }

   public final void setProgress(NucleusLeg nucleusLeg) {
      MutableState progressState2 = this.progressState;
      progressState2.setValue(nucleusLeg);
   }

   public final boolean isVisited() {
      return this.isVisited;
   }

   public final void setIsVisited(boolean isVisited2) {
      this.isVisited = isVisited2;
   }

   public final BlockPos getSpotPosition(NucleusWaypointRole nucleusWaypointRole) {
      ZoneSpot zoneSpot = (ZoneSpot)this.getSpots().get(nucleusWaypointRole);
      return zoneSpot != null ? zoneSpot.getPos() : null;
   }

   public final void recordSpot(NucleusWaypointRole nucleusWaypointRole, ZoneSpot zoneSpot) {
      ZoneSpot zoneSpot2 = (ZoneSpot)this.getSpots().get(nucleusWaypointRole);
      if (!Objects.equals(zoneSpot2, zoneSpot) && ((zoneSpot2 != null ? zoneSpot2.getSource() : null) != WaypointDiscoverySource.MANUAL || zoneSpot.getSource() == WaypointDiscoverySource.MANUAL)) {
         String str;
         String text;
         String text2;
         String text3;
         WaypointDiscoverySource waypointDiscoverySource;
         String text4;
         label26: {
            str = "Auto Nucleus";
            text = this.zone.getLabel();
            text2 = nucleusWaypointRole.getLabel();
            text3 = zoneSpot.getPos().toShortString();
            waypointDiscoverySource = zoneSpot.getSource();
            if (zoneSpot2 != null) {
               WaypointDiscoverySource waypointDiscoverySource2 = waypointDiscoverySource;
               String text5 = text3;
               String text6 = text2;
               String text7 = text;
               String text8 = "Auto Nucleus";
               String text9 = ", was " + zoneSpot2.getPos().toShortString() + " " + zoneSpot2.getSource();
               str = text8;
               text = text7;
               text2 = text6;
               text3 = text5;
               waypointDiscoverySource = waypointDiscoverySource2;
               text4 = text9;
               if (text9 != null) {
                  break label26;
               }
            }

            text4 = "";
         }

         String text10 = text4;
         WaypointDiscoverySource waypointDiscoverySource3 = waypointDiscoverySource;
         String text11 = text3;
         String text12 = text2;
         NebulaChatLogger.logText(str, text + " " + text12 + ": " + text11 + " " + waypointDiscoverySource3 + text10);
         this.setSpots(MapsKt.plus(this.getSpots(), TuplesKt.to(nucleusWaypointRole, zoneSpot)));
      }
   }

   public final NucleusCrystalStatus getReadinessStatus() {
      Iterable items = this.zone.getItems();
      int idx;
      if (items instanceof Collection && ((Collection)items).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : items) {
            NucleusWaypointRole nucleusWaypointRole = (NucleusWaypointRole)item;
            ZoneSpot zoneSpot = (ZoneSpot)this.getSpots().get(nucleusWaypointRole);
            if ((zoneSpot != null) && (zoneSpot.isVerified())) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      int index2 = idx;
      return index2 == this.zone.getItems().size()
         ? NucleusCrystalStatus.Ready.INSTANCE
         : (
            this.zone == NucleusCrystalStage.MINES_OF_DIVAN && index2 > 0
               ? new NucleusCrystalStatus.Approximate(index2 + "/4 keepers")
               : (!this.getSpots().isEmpty() ? new NucleusCrystalStatus.Approximate("scanner") : NucleusCrystalStatus.NotFound.INSTANCE)
         );
   }
}
