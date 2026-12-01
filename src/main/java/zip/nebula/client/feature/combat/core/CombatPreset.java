package zip.nebula.client.feature.combat.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.SpatialRegion;
public final class CombatPreset {
   public final String name;
   public final NamedSettingOption route;
   public final SkyBlockProfileTracker.Stage location;
   public final Set areas;
   public final Function0 isAtLocation;
   public final Predicate additionalFilter;
   public final List blacklistedAreas;
   public final Function1 additionalCost;

   public static final boolean defaultAdditionalFilter(LivingEntity livingEntity) {
      return true;
   }

   public final Set getAreas() {
      return this.areas;
   }

   public final String getName() {
      return this.name;
   }

   public final SkyBlockProfileTracker.Stage getLocation() {
      return this.location;
   }

   public final Function1 getAdditionalCost() {
      return this.additionalCost;
   }

   public static final boolean defaultIsAtLocation(Set set) {
      return set.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
   }

   public final Function0 getIsAtLocation() {
      return this.isAtLocation;
   }

   public final NamedSettingOption getRoute() {
      return this.route;
   }

   public final Predicate getAdditionalFilter() {
      return this.additionalFilter;
   }

   public CombatPreset(String name2, NamedSettingOption route2, SkyBlockProfileTracker.Stage location2, Set areas2, Function0 isAtLocation2, Predicate additionalFilter2, List blacklistedAreas2, Function1 additionalCost2) {
      this.name = name2;
      this.route = route2;
      this.location = location2;
      this.areas = areas2;
      this.isAtLocation = isAtLocation2;
      this.additionalFilter = additionalFilter2;
      this.blacklistedAreas = blacklistedAreas2;
      this.additionalCost = additionalCost2;
   }

   public CombatPreset(
      String str,
      NamedSettingOption namedSettingOption,
      SkyBlockProfileTracker.Stage stage,
      Set set,
      Function0 action,
      Predicate predicate,
      List list,
      Function1 callback,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) () -> CombatPreset.defaultIsAtLocation(set));
      }

      if ((idx & 32) != 0) {
         predicate = ((java.util.function.Predicate) livingEntity -> CombatPreset.defaultAdditionalFilter((LivingEntity) livingEntity));
      }

      if ((idx & 64) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 128) != 0) {
         callback = ((kotlin.jvm.functions.Function1) livingEntity -> CombatPreset.defaultAdditionalCost((LivingEntity) livingEntity));
      }

      this(str, namedSettingOption, stage, set, action, predicate, list, callback);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CombatPreset)) {
         return false;
      } else {
         CombatPreset combatPreset = (CombatPreset)other;
         if (!Objects.equals(this.name, combatPreset.name)) {
            return false;
         } else if (!Objects.equals(this.route, combatPreset.route)) {
            return false;
         } else if (this.location != combatPreset.location) {
            return false;
         } else if (!Objects.equals(this.areas, combatPreset.areas)) {
            return false;
         } else if (!Objects.equals(this.isAtLocation, combatPreset.isAtLocation)) {
            return false;
         } else if (!Objects.equals(this.additionalFilter, combatPreset.additionalFilter)) {
            return false;
         } else {
            return (Objects.equals(this.blacklistedAreas, combatPreset.blacklistedAreas)) && (Objects.equals(this.additionalCost, combatPreset.additionalCost));
         }
      }
   }

   @Override
   public String toString() {
      Function1 additionalCost2 = this.additionalCost;
      List blacklistedAreas2 = this.blacklistedAreas;
      Predicate additionalFilter2 = this.additionalFilter;
      Function0 isAtLocation2 = this.isAtLocation;
      Set areas2 = this.areas;
      SkyBlockProfileTracker.Stage location2 = this.location;
      NamedSettingOption route2 = this.route;
      String name2 = this.name;
      return "CombatPreset(name="
         + name2
         + ", route="
         + route2
         + ", location="
         + location2
         + ", areas="
         + areas2
         + ", isAtLocation="
         + isAtLocation2
         + ", additionalFilter="
         + additionalFilter2
         + ", blacklistedAreas="
         + blacklistedAreas2
         + ", additionalCost="
         + additionalCost2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.route.hashCode();
      idx = idx * 31 + this.location.hashCode();
      idx = idx * 31 + this.areas.hashCode();
      idx = idx * 31 + this.isAtLocation.hashCode();
      idx = idx * 31 + this.additionalFilter.hashCode();
      idx = idx * 31 + this.blacklistedAreas.hashCode();
      return idx * 31 + this.additionalCost.hashCode();
   }

   public static final boolean testEntityAllowed(CombatPreset combatPreset, LivingEntity livingEntity) {
      Iterable blacklistedAreas2 = combatPreset.blacklistedAreas;
      boolean flag;
      if (blacklistedAreas2 instanceof Collection && ((Collection)blacklistedAreas2).isEmpty()) {
         flag = true;
      } else {
         Iterator it = blacklistedAreas2.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            SpatialRegion spatialRegion = (SpatialRegion)obj;
            if (spatialRegion.containsPoint(livingEntity.position())) {
               flag = false;
               break;
            }
         }
      }

      return flag && combatPreset.additionalFilter.test(livingEntity);
   }

   public final List getBlacklistedAreas() {
      return this.blacklistedAreas;
   }

   public static final double defaultAdditionalCost(LivingEntity livingEntity) {
      return 0.0;
   }

   public final Predicate getEntityFilter() {
      return ((java.util.function.Predicate) livingEntity -> CombatPreset.testEntityAllowed(this, (LivingEntity) livingEntity));
   }

   public CombatPreset(String str, NamedSettingOption namedSettingOption, SkyBlockProfileTracker.Stage stage, java.util.Set set, java.util.function.Predicate predicate, java.util.List list) {
      this(str, namedSettingOption, stage, set, (kotlin.jvm.functions.Function0) null, predicate, list, (kotlin.jvm.functions.Function1) null, 144, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CombatPreset(String str, NamedSettingOption namedSettingOption, SkyBlockProfileTracker.Stage stage, java.util.Set set, kotlin.jvm.functions.Function0 action, java.util.function.Predicate predicate, java.util.List list) {
      this(str, namedSettingOption, stage, set, action, predicate, list, (kotlin.jvm.functions.Function1) null, 128, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CombatPreset(String str, NamedSettingOption namedSettingOption, SkyBlockProfileTracker.Stage stage, java.util.Set set, kotlin.jvm.functions.Function0 action, java.util.function.Predicate predicate) {
      this(str, namedSettingOption, stage, set, action, predicate, (java.util.List) null, (kotlin.jvm.functions.Function1) null, 192, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
