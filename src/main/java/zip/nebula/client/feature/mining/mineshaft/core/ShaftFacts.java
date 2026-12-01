package zip.nebula.client.feature.mining.mineshaft.core;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.miningqol.core.CorpseShareState;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
public final class ShaftFacts {
   public final boolean inShaft;
   public final long tick;
   public final MineshaftCode code;
   public final long ageTicks;
   public final int cold;
   public final int coldResistance;
   public final int vulnerabilitySteps;
   public final double speed;
   public final double healthFraction;
   public final boolean tabCorpsesKnown;
   public final List tabCorpses;
   public final List corpses;
   public final List candidateSpots;
   public final Boolean crystalFound;
   public final Map keys;
   public final Map storedKeys;
   public final Map keySaves;
   public final int ropesHotbar;
   public final int ropesInventory;
   public final List mobs;
   public final int hurts;
   public final int mobHits;
   public final Long lastHitTick;
   public final Integer lastHitMob;
   public final boolean bonusSeen;
   public final int bonusPowder;
   public final boolean diedSeen;
   public final CorpseShareState transfer;
   public final long transferTick;
   public final ShaftPoint player;
   public final boolean hasActiveThreat;
   public final int corpseTotalCount;
   public static final int STABILITY_FLAGS = 0;


   public final long getTransferTick() {
      return this.transferTick;
   }

   public final int getVulnerabilitySteps() {
      return this.vulnerabilitySteps;
   }

   public final ShaftPoint getPlayer() {
      return this.player;
   }

   public final List getCandidateSpots() {
      return this.candidateSpots;
   }

   public final boolean hasActiveThreat() {
      return this.hasActiveThreat;
   }

   public final int getCorpseTotalCount() {
      return this.corpseTotalCount;
   }

   public final int getMobHits() {
      return this.mobHits;
   }

   public final int getRopesInventory() {
      return this.ropesInventory;
   }

   public final CorpseShareState getTransfer() {
      return this.transfer;
   }

   public final int getBonusPowder() {
      return this.bonusPowder;
   }

   public final int getHurts() {
      return this.hurts;
   }

   public final double getSpeed() {
      return this.speed;
   }

   public final long getAgeTicks() {
      return this.ageTicks;
   }

   public final boolean isBonusSeen() {
      return this.bonusSeen;
   }

   public final List getMobs() {
      return this.mobs;
   }

   public final MineshaftCode getCode() {
      return this.code;
   }

   public final List getCorpses() {
      return this.corpses;
   }

   public final int getColdResistance() {
      return this.coldResistance;
   }

   public final Integer getLastHitMob() {
      return this.lastHitMob;
   }

   public ShaftFacts(
      boolean inShaft2,
      long tick2,
      MineshaftCode code2,
      long ageTicks2,
      int cold2,
      int coldResistance2,
      int vulnerabilitySteps2,
      double speed2,
      double healthFraction2,
      boolean tabCorpsesKnown2,
      List tabCorpses2,
      List corpses2,
      List candidateSpots2,
      Boolean crystalFound2,
      Map keys2,
      Map storedKeys2,
      Map keySaves2,
      int ropesHotbar2,
      int ropesInventory2,
      List mobs2,
      int hurts2,
      int mobHits2,
      Long lastHitTick2,
      Integer lastHitMob2,
      boolean bonusSeen2,
      int bonusPowder2,
      boolean diedSeen2,
      CorpseShareState transfer2,
      long transferTick2,
      ShaftPoint player2
   ) {
      this.inShaft = inShaft2;
      this.tick = tick2;
      this.code = code2;
      this.ageTicks = ageTicks2;
      this.cold = cold2;
      this.coldResistance = coldResistance2;
      this.vulnerabilitySteps = vulnerabilitySteps2;
      this.speed = speed2;
      this.healthFraction = healthFraction2;
      this.tabCorpsesKnown = tabCorpsesKnown2;
      this.tabCorpses = tabCorpses2;
      this.corpses = corpses2;
      this.candidateSpots = candidateSpots2;
      this.crystalFound = crystalFound2;
      this.keys = keys2;
      this.storedKeys = storedKeys2;
      this.keySaves = keySaves2;
      this.ropesHotbar = ropesHotbar2;
      this.ropesInventory = ropesInventory2;
      this.mobs = mobs2;
      this.hurts = hurts2;
      this.mobHits = mobHits2;
      this.lastHitTick = lastHitTick2;
      this.lastHitMob = lastHitMob2;
      this.bonusSeen = bonusSeen2;
      this.bonusPowder = bonusPowder2;
      this.diedSeen = diedSeen2;
      this.transfer = transfer2;
      this.transferTick = transferTick2;
      this.player = player2;
      this.hasActiveThreat = this.code != null && this.tabCorpsesKnown;
      Iterable tabCorpses3 = this.tabCorpses;
      int idx;
      if (tabCorpses3 instanceof Collection && ((Collection)tabCorpses3).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : tabCorpses3) {
            TabCorpse tabCorpse = (TabCorpse)item;
            if (tabCorpse.getType() == FrozenCorpseTier.LAPIS) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      int index2 = idx;
      this.corpseTotalCount = index2;
   }

   public ShaftFacts(
      boolean flag,
      long longVal,
      MineshaftCode mineshaftCode,
      long longVal2,
      int idx,
      int index,
      int offset,
      double doubleVal,
      double doubleVal2,
      boolean flag2,
      List list,
      List list2,
      List list3,
      Boolean boolVal,
      Map map,
      Map map2,
      Map map3,
      int step,
      int cursor,
      List list4,
      int count,
      int limit,
      Long longVal3,
      Integer intVal,
      boolean flag3,
      int bound,
      boolean flag4,
      CorpseShareState corpseShareState,
      long longVal4,
      ShaftPoint shaftPoint,
      int slot,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((slot & 1) != 0) {
         flag = false;
      }

      if ((slot & 2) != 0) {
         longVal = 0L;
      }

      if ((slot & 4) != 0) {
         mineshaftCode = null;
      }

      if ((slot & 8) != 0) {
         longVal2 = 0L;
      }

      if ((slot & 16) != 0) {
         idx = 0;
      }

      if ((slot & 32) != 0) {
         index = 0;
      }

      if ((slot & 64) != 0) {
         offset = 0;
      }

      if ((slot & 128) != 0) {
         doubleVal = 0.0;
      }

      if ((slot & 256) != 0) {
         doubleVal2 = 1.0;
      }

      if ((slot & 512) != 0) {
         flag2 = false;
      }

      if ((slot & 1024) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((slot & 2048) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((slot & 4096) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      if ((slot & 8192) != 0) {
         boolVal = null;
      }

      if ((slot & 16384) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((slot & 32768) != 0) {
         map2 = MapsKt.emptyMap();
      }

      if ((slot & 65536) != 0) {
         map3 = MapsKt.emptyMap();
      }

      if ((slot & 131072) != 0) {
         step = 0;
      }

      if ((slot & 262144) != 0) {
         cursor = 0;
      }

      if ((slot & 524288) != 0) {
         list4 = CollectionsKt.emptyList();
      }

      if ((slot & 1048576) != 0) {
         count = 0;
      }

      if ((slot & 2097152) != 0) {
         limit = 0;
      }

      if ((slot & 4194304) != 0) {
         longVal3 = null;
      }

      if ((slot & 8388608) != 0) {
         intVal = null;
      }

      if ((slot & 16777216) != 0) {
         flag3 = false;
      }

      if ((slot & 33554432) != 0) {
         bound = 0;
      }

      if ((slot & 67108864) != 0) {
         flag4 = false;
      }

      if ((slot & 134217728) != 0) {
         corpseShareState = CorpseShareState.NONE;
      }

      if ((slot & 268435456) != 0) {
         longVal4 = 0L;
      }

      if ((slot & 536870912) != 0) {
         shaftPoint = new ShaftPoint(0.0, 0.0, 0.0);
      }

      this(
         flag,
         longVal,
         mineshaftCode,
         longVal2,
         idx,
         index,
         offset,
         doubleVal,
         doubleVal2,
         flag2,
         list,
         list2,
         list3,
         boolVal,
         map,
         map2,
         map3,
         step,
         cursor,
         list4,
         count,
         limit,
         longVal3,
         intVal,
         flag3,
         bound,
         flag4,
         corpseShareState,
         longVal4,
         shaftPoint
      );
   }

   public ShaftFacts() {
      this(
         false,
         0L,
         null,
         0L,
         0,
         0,
         0,
         0.0,
         0.0,
         false,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         0,
         0,
         null,
         0,
         0,
         null,
         null,
         false,
         0,
         false,
         null,
         0L,
         null,
         1073741823,
         null
      );
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShaftFacts)) {
         return false;
      } else {
         ShaftFacts shaftFacts = (ShaftFacts)other;
         if (this.inShaft != shaftFacts.inShaft) {
            return false;
         } else if (this.tick != shaftFacts.tick) {
            return false;
         } else if (!Objects.equals(this.code, shaftFacts.code)) {
            return false;
         } else if (this.ageTicks != shaftFacts.ageTicks) {
            return false;
         } else if (this.cold != shaftFacts.cold) {
            return false;
         } else if (this.coldResistance != shaftFacts.coldResistance) {
            return false;
         } else if (this.vulnerabilitySteps != shaftFacts.vulnerabilitySteps) {
            return false;
         } else if (Double.compare(this.speed, shaftFacts.speed) != 0) {
            return false;
         } else if (Double.compare(this.healthFraction, shaftFacts.healthFraction) != 0) {
            return false;
         } else if (this.tabCorpsesKnown != shaftFacts.tabCorpsesKnown) {
            return false;
         } else if (!Objects.equals(this.tabCorpses, shaftFacts.tabCorpses)) {
            return false;
         } else if (!Objects.equals(this.corpses, shaftFacts.corpses)) {
            return false;
         } else if (!Objects.equals(this.candidateSpots, shaftFacts.candidateSpots)) {
            return false;
         } else if (!Objects.equals(this.crystalFound, shaftFacts.crystalFound)) {
            return false;
         } else if (!Objects.equals(this.keys, shaftFacts.keys)) {
            return false;
         } else if (!Objects.equals(this.storedKeys, shaftFacts.storedKeys)) {
            return false;
         } else if (!Objects.equals(this.keySaves, shaftFacts.keySaves)) {
            return false;
         } else if (this.ropesHotbar != shaftFacts.ropesHotbar) {
            return false;
         } else if (this.ropesInventory != shaftFacts.ropesInventory) {
            return false;
         } else if (!Objects.equals(this.mobs, shaftFacts.mobs)) {
            return false;
         } else if (this.hurts != shaftFacts.hurts) {
            return false;
         } else if (this.mobHits != shaftFacts.mobHits) {
            return false;
         } else if (!Objects.equals(this.lastHitTick, shaftFacts.lastHitTick)) {
            return false;
         } else if (!Objects.equals(this.lastHitMob, shaftFacts.lastHitMob)) {
            return false;
         } else if (this.bonusSeen != shaftFacts.bonusSeen) {
            return false;
         } else if (this.bonusPowder != shaftFacts.bonusPowder) {
            return false;
         } else if (this.diedSeen != shaftFacts.diedSeen) {
            return false;
         } else if (this.transfer != shaftFacts.transfer) {
            return false;
         } else {
            return !(this.transferTick != shaftFacts.transferTick) && (Objects.equals(this.player, shaftFacts.player));
         }
      }
   }

   @Override
   public String toString() {
      ShaftPoint player2 = this.player;
      long transferTick2 = this.transferTick;
      CorpseShareState transfer2 = this.transfer;
      boolean diedSeen2 = this.diedSeen;
      int bonusPowder2 = this.bonusPowder;
      boolean bonusSeen2 = this.bonusSeen;
      Integer lastHitMob2 = this.lastHitMob;
      Long lastHitTick2 = this.lastHitTick;
      int mobHits2 = this.mobHits;
      int hurts2 = this.hurts;
      List mobs2 = this.mobs;
      int ropesInventory2 = this.ropesInventory;
      int ropesHotbar2 = this.ropesHotbar;
      Map keySaves2 = this.keySaves;
      Map storedKeys2 = this.storedKeys;
      Map keys2 = this.keys;
      Boolean crystalFound2 = this.crystalFound;
      List candidateSpots2 = this.candidateSpots;
      List corpses2 = this.corpses;
      List tabCorpses2 = this.tabCorpses;
      boolean tabCorpsesKnown2 = this.tabCorpsesKnown;
      double healthFraction2 = this.healthFraction;
      double speed2 = this.speed;
      int vulnerabilitySteps2 = this.vulnerabilitySteps;
      int coldResistance2 = this.coldResistance;
      int cold2 = this.cold;
      long ageTicks2 = this.ageTicks;
      MineshaftCode code2 = this.code;
      long tick2 = this.tick;
      boolean inShaft2 = this.inShaft;
      return "ShaftFacts(inShaft="
         + inShaft2
         + ", tick="
         + tick2
         + ", code="
         + code2
         + ", ageTicks="
         + ageTicks2
         + ", cold="
         + cold2
         + ", coldResistance="
         + coldResistance2
         + ", vulnerabilitySteps="
         + vulnerabilitySteps2
         + ", speed="
         + speed2
         + ", healthFraction="
         + healthFraction2
         + ", tabCorpsesKnown="
         + tabCorpsesKnown2
         + ", tabCorpses="
         + tabCorpses2
         + ", corpses="
         + corpses2
         + ", candidateSpots="
         + candidateSpots2
         + ", crystalFound="
         + crystalFound2
         + ", keys="
         + keys2
         + ", storedKeys="
         + storedKeys2
         + ", keySaves="
         + keySaves2
         + ", ropesHotbar="
         + ropesHotbar2
         + ", ropesInventory="
         + ropesInventory2
         + ", mobs="
         + mobs2
         + ", hurts="
         + hurts2
         + ", mobHits="
         + mobHits2
         + ", lastHitTick="
         + lastHitTick2
         + ", lastHitMob="
         + lastHitMob2
         + ", bonusSeen="
         + bonusSeen2
         + ", bonusPowder="
         + bonusPowder2
         + ", diedSeen="
         + diedSeen2
         + ", transfer="
         + transfer2
         + ", transferTick="
         + transferTick2
         + ", player="
         + player2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.inShaft);
      idx = idx * 31 + Long.hashCode(this.tick);
      idx = idx * 31 + (this.code == null ? 0 : this.code.hashCode());
      idx = idx * 31 + Long.hashCode(this.ageTicks);
      idx = idx * 31 + Integer.hashCode(this.cold);
      idx = idx * 31 + Integer.hashCode(this.coldResistance);
      idx = idx * 31 + Integer.hashCode(this.vulnerabilitySteps);
      idx = idx * 31 + Double.hashCode(this.speed);
      idx = idx * 31 + Double.hashCode(this.healthFraction);
      idx = idx * 31 + Boolean.hashCode(this.tabCorpsesKnown);
      idx = idx * 31 + this.tabCorpses.hashCode();
      idx = idx * 31 + this.corpses.hashCode();
      idx = idx * 31 + this.candidateSpots.hashCode();
      idx = idx * 31 + (this.crystalFound == null ? 0 : this.crystalFound.hashCode());
      idx = idx * 31 + this.keys.hashCode();
      idx = idx * 31 + this.storedKeys.hashCode();
      idx = idx * 31 + this.keySaves.hashCode();
      idx = idx * 31 + Integer.hashCode(this.ropesHotbar);
      idx = idx * 31 + Integer.hashCode(this.ropesInventory);
      idx = idx * 31 + this.mobs.hashCode();
      idx = idx * 31 + Integer.hashCode(this.hurts);
      idx = idx * 31 + Integer.hashCode(this.mobHits);
      idx = idx * 31 + (this.lastHitTick == null ? 0 : this.lastHitTick.hashCode());
      idx = idx * 31 + (this.lastHitMob == null ? 0 : this.lastHitMob.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.bonusSeen);
      idx = idx * 31 + Integer.hashCode(this.bonusPowder);
      idx = idx * 31 + Boolean.hashCode(this.diedSeen);
      idx = idx * 31 + this.transfer.hashCode();
      idx = idx * 31 + Long.hashCode(this.transferTick);
      return idx * 31 + this.player.hashCode();
   }

   public final int countCorpsesOfType(FrozenCorpseTier frozenCorpseTier) {
      Iterable tabCorpses2 = this.tabCorpses;
      int idx;
      if (tabCorpses2 instanceof Collection && ((Collection)tabCorpses2).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : tabCorpses2) {
            TabCorpse tabCorpse = (TabCorpse)item;
            if (tabCorpse.getType() == frozenCorpseTier && !tabCorpse.isLooted()) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      return idx;
   }

   public final Map getKeys() {
      return this.keys;
   }

   public final boolean isDiedSeen() {
      return this.diedSeen;
   }

   public final double getHealthFraction() {
      return this.healthFraction;
   }

   public final Long getLastHitTick() {
      return this.lastHitTick;
   }

   public final Map getStoredKeys() {
      return this.storedKeys;
   }

   public final List getTabCorpses() {
      return this.tabCorpses;
   }

   public final Boolean isCrystalFound() {
      return this.crystalFound;
   }

   public final Map getKeySaves() {
      return this.keySaves;
   }

   public final int getCold() {
      return this.cold;
   }

   public final long getTick() {
      return this.tick;
   }

   public final int getRopesHotbar() {
      return this.ropesHotbar;
   }


   public final boolean isInShaft() {
      return this.inShaft;
   }
}
