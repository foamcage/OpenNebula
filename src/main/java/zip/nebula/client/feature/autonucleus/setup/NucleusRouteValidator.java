package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
public final class NucleusRouteValidator {
   public final String label;
   public final SnapshotStateList stateList;
   public final MutableState uiState;
   public final MutableState uiStatePrimary;
   @JvmField
   public static final int COMPOSE_STABILITY = 0;

   public NucleusRouteValidator(String label2) {
      super();
      this.label = label2;
      SnapshotStateList snapshotStateList = SnapshotStateKt.mutableStateListOf();
      SnapshotStateList snapshotStateList2 = snapshotStateList;
      Iterable entries = NucleusCrystalStage.getEntries();

      for (Object item : entries) {
         NucleusCrystalStage nucleusCrystalStage = (NucleusCrystalStage)item;
         snapshotStateList2.add(new CrystalZoneState(nucleusCrystalStage));
      }

      this.stateList = snapshotStateList;
      this.uiState = ComposeStateUtils.mutableStateOf(new NucleusLeg(null, null, 3, null));
      this.uiStatePrimary = ComposeStateUtils.mutableStateOf(MapsKt.emptyMap());
   }

   public final String getLabel() {
      return this.label;
   }

   public final SnapshotStateList getStateList() {
      return this.stateList;
   }

   public final NucleusLeg getUiState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (NucleusLeg)uiState2.getValue();
   }

   private void setUiState(NucleusLeg nucleusLeg) {
      MutableState uiState2 = this.uiState;
      uiState2.setValue(nucleusLeg);
   }

   public final Map getUiStatePrimary() {
      androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
      return (Map)uiStatePrimary2.getValue();
   }

   public final void setUiStatePrimary(Map map) {
      MutableState uiStatePrimary2 = this.uiStatePrimary;
      uiStatePrimary2.setValue(map);
   }

   public final boolean isReady() {
      return this.computeCount(NucleusCrystalStage.KING_YOLKAR) > this.computeCount(NucleusCrystalStage.GOBLIN_QUEENS_DEN);
   }

   public final String getLabelAlt() {
      return this.isReady() ? "King Yolkar must come before the Goblin Queen's Den (the stench wears off)." : null;
   }

   public final boolean isReadyPrimary() {
      Iterable stateList2 = this.stateList;
      boolean flag;
      if (stateList2 instanceof Collection && ((Collection)stateList2).isEmpty()) {
         flag = true;
      } else {
         Iterator it = stateList2.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            CrystalZoneState crystalZoneState = (CrystalZoneState)obj;
            if (Objects.equals(crystalZoneState.getReadinessStatus(), NucleusCrystalStatus.NotFound.INSTANCE)) {
               flag = false;
               break;
            }
         }
      }

      return flag && this.getLabelAlt() == null;
   }

   public final CrystalZoneState computeAutoNucleus(NucleusCrystalStage nucleusCrystalStage) {
      Iterable stateList2 = this.stateList;

      for (Object item : stateList2) {
         CrystalZoneState crystalZoneState = (CrystalZoneState)item;
         if (crystalZoneState.getZone() == nucleusCrystalStage) {
            return (CrystalZoneState)item;
         }
      }

      throw new NoSuchElementException("Collection contains no element matching the predicate.");
   }

   public final int computeCount(NucleusCrystalStage nucleusCrystalStage) {
      List stateList2 = this.stateList;
      int idx = 0;
      Iterator it = stateList2.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         CrystalZoneState crystalZoneState = (CrystalZoneState)obj;
         if (crystalZoneState.getZone() == nucleusCrystalStage) {
            index = idx;
            break;
         }

         idx++;
      }

      return index;
   }

   public final NucleusLeg resolveLegForCount(int idx) {
      return idx == this.stateList.size() ? this.getUiState() : ((CrystalZoneState)this.stateList.get(idx)).getProgress();
   }

   public final String resolveLabelForCount(int idx) {
      return idx == this.stateList.size() ? "the trip back to the Nucleus" : ((CrystalZoneState)this.stateList.get(idx)).getZone().getLabel();
   }

   public final void applyCount(int idx, NucleusLeg nucleusLeg) {
      NucleusLeg nucleusLeg2 = this.resolveLegForCount(idx);
      NucleusLeg nucleusLeg3 = idx == 0 ? NucleusLeg.copyWithDefaults(nucleusLeg, NucleusTravelMode.NUCLEUS, null, 2, null) : nucleusLeg;
      if (nucleusLeg3.getStart() != nucleusLeg2.getStart()
         && nucleusLeg2.getTravel() instanceof NucleusRouteSource.Recorded
         && Objects.equals(nucleusLeg3.getTravel(), nucleusLeg2.getTravel())) {
         nucleusLeg3 = NucleusLeg.copyWithDefaults(nucleusLeg3, null, NucleusRouteSource.Auto.INSTANCE, 1, null);
         NebulaChatLogger.processText(
            "Auto Nucleus", "The recorded route for " + this.resolveLabelForCount(idx) + " started from the old point, so the leg is back to Auto."
         );
      }

      if (idx == this.stateList.size()) {
         this.setUiState(nucleusLeg3);
      } else {
         ((CrystalZoneState)this.stateList.get(idx)).setProgress(nucleusLeg3);
      }
   }

   public final void applyCountAlt(int idx, int index) {
      this.stateList.add(index, this.stateList.remove(idx));
   }

   public final void applyLookupMap(Map map) {
      Map lookupMap = this.getLookupMap();
      int idx = 0;
      int count = this.stateList.size();
      for (; idx <= count; idx++) {
            NucleusLeg nucleusLeg = this.resolveLegForCount(idx);
            CrystalZoneState orNull = (CrystalZoneState)CollectionsKt.getOrNull(this.stateList, idx);
            NucleusCrystalStage nucleusCrystalStage = orNull != null ? orNull.getZone() : null;
            if (idx == 0) {
               this.applyCount(0, nucleusLeg);
            } else if (nucleusLeg.getStart() == NucleusTravelMode.DIRECT
               && nucleusLeg.getTravel() instanceof NucleusRouteSource.Recorded
               && map.get(nucleusCrystalStage) != lookupMap.get(nucleusCrystalStage)) {
               NebulaChatLogger.processText(
                  "Auto Nucleus", "The recorded route for " + this.resolveLabelForCount(idx) + " started at a structure that moved, so the leg is back to Auto."
               );
               this.applyCount(idx, NucleusLeg.copyWithDefaults(nucleusLeg, null, NucleusRouteSource.Auto.INSTANCE, 1, null));
            }

      }
   }

   public final Map getLookupMap() {
      HashMap map = new HashMap();
      Iterable stateList2 = this.stateList;
      int idx = 0;

      for (Object item : stateList2) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         CrystalZoneState crystalZoneState = (CrystalZoneState)item;
         Map map2 = map;
         NucleusCrystalStage zone = crystalZoneState.getZone();
         CrystalZoneState orNull = (CrystalZoneState)CollectionsKt.getOrNull(this.stateList, index - 1);
         NucleusCrystalStage nucleusCrystalStage = orNull != null ? orNull.getZone() : null;
         map2.put(zone, nucleusCrystalStage);
      }

      Map map3 = map;
      Object obj = null;
      CrystalZoneState crystalZoneState2 = (CrystalZoneState)CollectionsKt.lastOrNull(this.stateList);
      NucleusCrystalStage nucleusCrystalStage2 = crystalZoneState2 != null ? crystalZoneState2.getZone() : null;
      map3.put(obj, nucleusCrystalStage2);
      return map;
   }
}
