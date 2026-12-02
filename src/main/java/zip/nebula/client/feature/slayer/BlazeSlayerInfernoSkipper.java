package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapGuard;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
import zip.nebula.client.feature.slayer.inferno.InfernoRagnarockHandler;
public final class BlazeSlayerInfernoSkipper {
   public static final BlazeSlayerInfernoSkipper INSTANCE = new BlazeSlayerInfernoSkipper();
   public static final List items;
   public static final List itemsPrimary;
   public static final Regex MATCH_PATTERN = new Regex("Smoldering Blaze ([\\d,.]+[kMB]?)/([\\d,.]+[kMB]?)\u2764");
   public static final MoodyGrappleshotController mOODYGRAPPLESHOT = new MoodyGrappleshotController("slayer-inferno-skip-grapple", 4.0, ((kotlin.jvm.functions.Function0) BlazeSlayerInfernoSkipper::getDistance), 15.0, true);
   public static final HotbarSwapGuard slayerinfernoskip = new HotbarSwapGuard("slayer-inferno-skip-wand");
   public static final Function1 function = entity -> BlazeSlayerInfernoSkipper.matchesEntity((Entity) entity);
   public static long timestamp = -1L;
   public static boolean enabled;
   public static BlazeSlayerInfernoSkipper.VecHolder vecHolder;
   public static RotationHandle context;
   public static long timestampPrimary = -1L;
   public static LivingEntity entity;
   public static LivingEntity entityPrimary;
   public static LivingEntity entitySecondary;
   public static boolean enabledPrimary;

   public final LivingEntity getEntitySecondary() {
      return entitySecondary;
   }

   public final boolean isEnabledPrimary() {
      return enabledPrimary;
   }

   public final boolean canHandleEntity(LivingEntity livingEntity) {
      return livingEntity == entitySecondary && !enabledPrimary;
   }

   public final boolean hasVecHolder() {
      return vecHolder != null;
   }

   public final Vec3 getVec() {
      if (vecHolder == null) {
         return null;
      } else {
         BlazeSlayerInfernoSkipper.VecHolder vecHolder2 = vecHolder;
         Blaze blazePrimary = vecHolder2.getBlazePrimary();
         if (blazePrimary != null) {
            Blaze blaze = blazePrimary;
            blazePrimary = !MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze) ? blaze : null;
         } else {
            blazePrimary = null;
         }

         Blaze blaze2 = blazePrimary;
         if (blaze2 != null) {
            AABB boundingBox = blaze2.getBoundingBox();
            if (boundingBox != null) {
               Vec3 center = boundingBox.getCenter();
               if (center != null) {
                  return center;
               }
            }
         }

         return vecHolder2.getVecPrimary().add(0.0, 1.62, 0.0);
      }
   }

   public final EntityAim getEntityAim() {
      return vecHolder != null ? vecHolder.getEntityAim() : null;
   }

   public final Vec3 getVecPrimary() {
      if (vecHolder != null) {
         BlazeSlayerInfernoSkipper.VecHolder vecHolder2 = vecHolder;
         BlazeSlayerInfernoSkipper.VecHolder vecHolder3 = vecHolder2.getTimestampFallback() < 0L ? vecHolder2 : null;
         if (vecHolder3 != null) {
            return vecHolder3.getVecSecondary();
         }
      }

      return null;
   }

   public final boolean isReady() {
      return (vecHolder != null ? vecHolder.getBlazePrimary() : null) != null;
   }

   public final LivingEntity getEntity() {
      if (vecHolder != null) {
         BlazeSlayerInfernoSkipper.VecHolder vecHolder2 = vecHolder;
         BlazeSlayerInfernoSkipper.VecHolder vecHolder3 = vecHolder2.getTimestampFallback() >= 0L ? vecHolder2 : null;
         if (vecHolder3 != null) {
            return vecHolder3.getBlazePrimary();
         }
      }

      return (LivingEntity)null;
   }

   public final boolean isReadyPrimary() {
      if (slayerinfernoskip.getActiveSlot() == null) {
         boolean flag;
         if (vecHolder == null) {
            flag = false;
         } else {
            BlazeSlayerInfernoSkipper.VecHolder vecHolder2 = vecHolder;
            flag = vecHolder2.getItemSet().isEmpty() && mOODYGRAPPLESHOT.getMOODYGRAPPLESHOT() != null && !INSTANCE.resolveItemsForVecHolder(vecHolder2).isEmpty();
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   public final LivingEntity transformEntity(LivingEntity livingEntity) {
      LivingEntity livingEntity2;
      if (livingEntity == entitySecondary) {
         livingEntity2 = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.INSTANCE.getSecondaryCount());
         if (livingEntity2 == null) {
            livingEntity2 = livingEntity;
         }
      } else {
         livingEntity2 = livingEntity;
      }

      return livingEntity2;
   }

   public final boolean isReadySecondary() {
      if (InfernoBossController.INSTANCE.getSECONDARY_TIMESTAMP() != timestamp) {
         this.updateState();
         timestamp = InfernoBossController.INSTANCE.getSECONDARY_TIMESTAMP();
         enabled = false;
      }

      if (!enabled && vecHolder == null && InfernoSlayerFeature.INSTANCE.getDemonSkip() && InfernoBossController.INSTANCE.isEntry()) {
         vecHolder = this.evaluateNativeState();
      }

      if (timestampPrimary >= 0L && InfernoBossController.INSTANCE.getTimestamp() - timestampPrimary >= 4L) {
         this.updateStatePrimary();
      }

      if (vecHolder == null) {
         return false;
      } else {
         BlazeSlayerInfernoSkipper.VecHolder vecHolder2 = vecHolder;
         if (!InfernoBossController.INSTANCE.isEntry()) {
            return this.isGaveUp("the boss reformed");
         } else if (vecHolder2.getTimestampFallback() < 0L
            && vecHolder2.getTimestampSecondary() < 0L
            && InfernoBossController.INSTANCE.getTimestampAlt() > 105L
            && !InfernoRagnarockHandler.INSTANCE.isSlayerInferno()) {
            return this.isGaveUp("the blaze wasn't frozen by S+105, fighting the demons normally");
         } else {
            if (vecHolder2.getTimestampFallback() < 0L) {
               this.applyVecHolder(vecHolder2);
               if ((!this.canHandleVec(vecHolder2.getVecPrimary()) || !this.canHandleVec(vecHolder2.getVecSecondary())) && !this.canHandleVecHolder(vecHolder2)) {
                  return false;
               }
            }

            Blaze blazePrimary = vecHolder2.getBlazePrimary();
            EntityAim entityAim = vecHolder2.getEntityAim();
            return blazePrimary != null && entityAim != null
               ? (vecHolder2.getTimestampFallback() < 0L ? this.canHandleVecHolder(vecHolder2, blazePrimary, entityAim) : this.canHandleVecHolderPrimary(vecHolder2, blazePrimary))
               : this.canHandleVecHolderPrimary(vecHolder2);
         }
      }
   }

   public final void updateState() {
      mOODYGRAPPLESHOT.resetStatePrimary();
      this.updateStateSecondary();
      slayerinfernoskip.forceClear();
      vecHolder = null;
      entitySecondary = null;
      enabledPrimary = false;
      timestampPrimary = -1L;
      entity = null;
      entityPrimary = null;
   }

   private final BlazeSlayerInfernoSkipper.VecHolder evaluateNativeState() {
      if (!this.isReadyFallback() && InfernoSlayerFeature.INSTANCE.getSkipFirstSplitOnly()) {
         return this.resolveVecHolderForLabel("First Split Only is on");
      } else if (InfernoBossController.INSTANCE.getTimestampAlt() > 50L) {
         return this.resolveVecHolderForLabel("no split spot by S+50");
      } else {
         Vec3 splitPos = InfernoBossController.INSTANCE.getSecondaryPosition();
         if (splitPos == null) {
            return null;
         } else if (SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ICE_SPRAY_WAND"}) == null) {
            return this.resolveVecHolderForLabel("no Ice Spray Wand in the hotbar");
         } else if (mOODYGRAPPLESHOT.getMOODYGRAPPLESHOT() == null) {
            return this.resolveVecHolderForLabel("no Moody Grappleshot in the hotbar");
         } else {
            Vec3 killPoint = this.resolveVecForFunction(((Function1) qk -> BlazeSlayerInfernoSkipper.resolveVecForConsumerCallback((InfernoBossController.QuaziiKind) qk)));
            if (killPoint == null) {
               return null;
            } else {
               Pair pair = this.computeNativeVec(killPoint, splitPos.y);
               if (pair == null) {
                  return this.resolveVecHolderForLabel("no safe ground around the kill point " + this.resolveLabelForVecPrimary(killPoint));
               } else {
                  Vec3 safeKill = (Vec3) pair.component1();
                  Vec3 standSpot = (Vec3) pair.component2();
                  this.applyLabel(
                     "plan at "
                        + this.getLabel()
                        + ": kill point "
                        + this.resolveLabelForVecPrimary(safeKill)
                        + this.resolveLabelForVec(killPoint, safeKill)
                        + ", stand spot "
                        + this.resolveLabelForVecPrimary(standSpot)
                        + ", "
                        + NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(standSpot, safeKill), 2)
                        + " from it"
                  );
                  enabled = true;
                  return new BlazeSlayerInfernoSkipper.VecHolder(killPoint, splitPos.y, safeKill, standSpot);
               }
            }
         }
      }
   }

   private boolean canHandleVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2) {
      Pair pair = this.computeNativeVec(vecHolder2.getVec(), vecHolder2.getDistance());
      if (pair == null) {
         return this.isGaveUp("the ground around the kill point burns");
      } else {
         Pair pair2 = pair;
         Vec3 vec = (Vec3)pair2.component1();
         Vec3 vec2 = (Vec3)pair2.component2();
         vecHolder2.setVecPrimary(vec);
         vecHolder2.setVecSecondary(vec2);
         String label = this.getLabel();
         String str = this.resolveLabelForVecPrimary(vec);
         String text = this.resolveLabelForVec(vecHolder2.getVec(), vec);
         String text2 = this.resolveLabelForVecPrimary(vec2);
         String text3 = text;
         String text4 = str;
         String text5 = label;
         this.applyLabel("moved off burning ground at " + text5 + ": kill point " + text4 + text3 + ", stand spot " + text2);
         return true;
      }
   }

   private final Pair computeNativeVec(Vec3 vec, double doubleVal) {
      double searchY = (Math.abs(doubleVal) <= Double.MAX_VALUE ? doubleVal : MinecraftAccessor.getPlayer().getY()) + 1.0;
      List ringPoints = new ArrayList();
      for (Object item : itemsPrimary) {
         double radius = ((Number) item).doubleValue();
         for (int i = 0; i < 16; i++) {
            double rad = Math.toRadians((double) i * 360.0 / 16.0);
            ringPoints.add(vec.add(Math.cos(rad) * radius, 0.0, Math.sin(rad) * radius));
         }
      }
      Sequence candidates = SequencesKt.filter(
         SequencesKt.mapNotNull(
            CollectionsKt.asSequence(CollectionsKt.plus(CollectionsKt.listOf(vec), ringPoints)),
            ((Function1) v -> BlazeSlayerInfernoSkipper.resolveVecForDistance(searchY, (Vec3) v))
         ),
         ((Function1) v -> BlazeSlayerInfernoSkipper.matchesBlazeSlayerInfernoSkipper(this, (Vec3) v))
      );
      Iterator it = candidates.iterator();
      while (it.hasNext()) {
         Vec3 safeKill = (Vec3) it.next();
         Vec3 standSpot = this.transformVec(safeKill, doubleVal);
         if (standSpot != null) {
            return TuplesKt.to(safeKill, standSpot);
         }
      }
      return null;
   }

   private void applyVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2) {
      if (!vecHolder2.isEnabledPrimary()) {
         Vec3 vec = this.resolveVecForFunction(((kotlin.jvm.functions.Function1) quaziiKind -> BlazeSlayerInfernoSkipper.resolveVecForConsumerCallbackPrimary((InfernoBossController.QuaziiKind) quaziiKind)));
         if (vec != null) {
            Vec3 vec2 = vec;
            vecHolder2.setEnabledPrimary(this.isReadyExtra());
            if (vecHolder2.isEnabledPrimary() || !(WorldUtils.horizontalDistance(vec2, vecHolder2.getVec()) < 0.5)) {
               vecHolder2.setVec(vec2);
               Pair pair = this.computeNativeVec(vec2, vecHolder2.getDistance());
               if (pair != null) {
                  Pair pair2 = pair;
                  Vec3 vec3 = (Vec3)pair2.component1();
                  Vec3 vec4 = (Vec3)pair2.component2();
                  vecHolder2.setVecPrimary(vec3);
                  vecHolder2.setVecSecondary(vec4);
                  String str = vecHolder2.isEnabledPrimary() ? "locked the kill point at the dismount" : "following the demons";
                  String label = this.getLabel();
                  String text = this.resolveLabelForVecPrimary(vec3);
                  String text2 = this.resolveLabelForVec(vec2, vec3);
                  String text3 = this.resolveLabelForVecPrimary(vec4);
                  String text4 = this.resolveLabelForVec(vec3);
                  String text5 = text3;
                  String text6 = text2;
                  String text7 = text;
                  String text8 = label;
                  this.applyLabel(str + " at " + text8 + ": kill point " + text7 + text6 + ", stand spot " + text5 + ", " + text4);
               }
            }
         }
      }
   }

   private boolean isReadyFallback() {
      return InfernoBossController.INSTANCE.getSecondaryCount() == InfernoBossController.QuaziiKind.QUAZII;
   }

   private Vec3 resolveVecForFunction(Function1 callback) {
      Vec3 vec = (Vec3)callback.invoke(InfernoBossController.INSTANCE.getSecondaryCount());
      if (vec == null) {
         return null;
      } else {
         Vec3 vec2 = vec;
         if (!this.isReadyFallback()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec3 = new Vec3(player.getX() - vec2.x, 0.0, player.getZ() - vec2.z).normalize();
            return new Vec3(vec2.x, 0.0, vec2.z).add(vec3.scale(1.0));
         } else {
            vec = (Vec3)callback.invoke(this.transformConsumerCallback(InfernoBossController.INSTANCE.getSecondaryCount()));
            if (vec == null) {
               return null;
            } else {
               Vec3 vec4 = vec;
               return new Vec3((vec2.x + vec4.x) / (double)2, 0.0, (vec2.z + vec4.z) / (double)2);
            }
         }
      }
   }

   private boolean isReadyExtra() {
      List list = this.isReadyFallback() ? InfernoBossController.QuaziiKind.getEntries() : CollectionsKt.listOf(InfernoBossController.INSTANCE.getSecondaryCount());
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         for (Object item : iterable) {
            InfernoBossController.QuaziiKind quaziiKind = (InfernoBossController.QuaziiKind)item;
            LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(quaziiKind);
            if (livingEntity != null) {
               LivingEntity livingEntity2 = livingEntity;
               flag = livingEntity2.getVehicle() == null;
            } else {
               flag = false;
            }

            if (!flag) {
               return false;
            }
         }

         flag = true;
      }

      return flag;
   }

   private InfernoBossController.QuaziiKind transformConsumerCallback(InfernoBossController.QuaziiKind quaziiKind) {
      return quaziiKind == InfernoBossController.QuaziiKind.QUAZII ? InfernoBossController.QuaziiKind.TYPHOEUS : InfernoBossController.QuaziiKind.QUAZII;
   }

   private String resolveLabelForVec(Vec3 vec, Vec3 vec2) {
      Double horizDist = WorldUtils.horizontalDistance(vec2, vec);
      double value = horizDist.doubleValue();
      if ((value > 0.0 ? horizDist : null) != null) {
         double value2 = (value > 0.0 ? horizDist : null).doubleValue();
         String str = ", moved " + NebulaRuntime.computeDistance(value2, 1) + " off burning ground";
         if (str != null) {
            return str;
         }
      }

      return "";
   }

   private boolean canHandleVec(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
      double timestamp2 = (double)InfernoBossController.INSTANCE.getTimestamp();
      return !InfernoMovementSimulator.INSTANCE.isOverFluidEdge(bounds) && !InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp2, timestamp2 + (double)100, null, 16, null);
   }

   private Vec3 transformVec(Vec3 vec2, double doubleVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec3 = new Vec3(player.getX() - vec2.x, 0.0, player.getZ() - vec2.z).normalize();
      Vec3 vec4 = vec3.lengthSqr() > 0.0 ? vec3 : null;
      if (vec4 == null) {
         vec4 = new Vec3(1.0, 0.0, 0.0);
      }

      Vec3 vec5 = vec4;
      Vec3 vec6 = vec2.add(vec5.scale(1.0));
      Double value = doubleVal;
      double value2 = value.doubleValue();
      Double value3 = Math.abs(value2) <= Double.MAX_VALUE ? value : null;
      double value4 = (value3 != null ? value3 : player.getY()) + 1.0;
      Iterable iterable = items;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         double value5 = ((Number)item).doubleValue();
         Iterable iterable2 = RangesKt.until(0, 16);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
         Iterator it = iterable2.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list2.add(Math.toRadians((double)idx * 360.0 / (double)16));
         }

         iterable2 = (List)list2;
         list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            double value6 = ((Number)item2).doubleValue();
            list2.add(vec2.add(Math.cos(value6) * value5, 0.0, Math.sin(value6) * value5));
         }

         Iterable iterable3 = (List)list2;
         CollectionsKt.addAll(list, iterable3);
      }

      List list3 = (List)list;
      Collection collection = CollectionsKt.listOf(vec6);
      Iterable iterable4 = list3;
      Sequence sequence = SequencesKt.mapNotNull(
         CollectionsKt.asSequence(CollectionsKt.plus(collection, CollectionsKt.sortedWith(iterable4, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec2 = (Vec3)_cmpA1;
         Comparable cmpComparable = WorldUtils.horizontalDistance(cmpVec2, (vec6));
         cmpVec2 = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalDistance(cmpVec2, (vec6)));
      })))),
         ((kotlin.jvm.functions.Function1) vec -> BlazeSlayerInfernoSkipper.resolveVecForDistancePrimary(value4, (Vec3) vec))
      );
      Iterator it2 = sequence.iterator();

      vec4 = null;
      while (it2.hasNext()) {
            Object obj = it2.next();
            Vec3 vec7 = (Vec3)obj;
            if (!this.canHandleVec(vec7)) {
               continue;
            }

            vec4 = (Vec3)obj;
            break;
         }

      return vec4;
   }

   private boolean canHandleVecHolderPrimary(BlazeSlayerInfernoSkipper.VecHolder vecHolder2) {
      Blaze blazePrimary = vecHolder2.getBlazePrimary();
      if (blazePrimary != null) {
         Blaze blaze = blazePrimary;
         mOODYGRAPPLESHOT.hasBlaze(null);
         boolean flag = MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze);
         if (!flag && InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestamp() >= 30L && INSTANCE.resolveDistanceForBlazePrimary(blaze) <= 4.0) {
            vecHolder2.setEntityAim(new EntityAim(blaze, function));
            mOODYGRAPPLESHOT.resetStatePrimary();
            int id = blaze.getId();
            String label = INSTANCE.getLabel();
            double value = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(blaze.position(), vecHolder2.getVecPrimary()), 2);
            String str = label;
            int idx = id;
            INSTANCE.applyLabel("the blaze #" + idx + " came in at " + str + ", " + value + " from the kill point");
            return false;
         }

         if (!flag && mOODYGRAPPLESHOT.getBlazePrimary() == blaze) {
            return false;
         }

         String label2 = INSTANCE.getLabel();
         String text = flag ? "dead" : NebulaRuntime.computeDistance(INSTANCE.resolveDistanceForBlazePrimary(blaze), 1) + " away";
         long val = InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestamp();
         String text2 = text;
         String text3 = label2;
         INSTANCE.applyLabel("missed at " + text3 + ", the blaze is " + text2 + " " + val + "t after the throw");
         vecHolder2.setBlazePrimary(null);
         mOODYGRAPPLESHOT.resetStatePrimary();
      }

      if (InfernoBossController.INSTANCE.getTimestampAlt() > 50L) {
         return this.isGaveUp(
            vecHolder2.getItemSet().isEmpty()
               ? "no throw by S+50, " + this.resolveItemsForVecHolder(vecHolder2).size() + " Smoldering Blazes above " + NebulaRuntime.computeText(1000000.0) + " HP in reach"
               : "no blaze came in by S+50"
         );
      } else {
         label104: {
            blazePrimary = vecHolder2.getBlaze();
            if (blazePrimary != null) {
               Blaze blaze2 = blazePrimary;
               blazePrimary = INSTANCE.canHandleVecHolderSecondary(vecHolder2, blaze2) ? blaze2 : null;
               if (blazePrimary != null) {
                  break label104;
               }
            }

            Iterable iterable = this.resolveItemsForVecHolder(vecHolder2);
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
               blazePrimary = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  blazePrimary = (Blaze)obj;
               } else {
                  Blaze blaze3 = (Blaze)obj;
                  double value2 = this.resolveDistanceForBlaze(blaze3);

                  do {
                     Object item = it.next();
                     Blaze blaze4 = (Blaze)item;
                     double value3 = this.resolveDistanceForBlaze(blaze4);
                     if (Double.compare(value2, value3) > 0) {
                        obj = item;
                        value2 = value3;
                     }
                  } while (it.hasNext());

                  blazePrimary = (Blaze)obj;
               }
            }

         }

         Blaze blaze5 = blazePrimary;
         vecHolder2.setBlaze(blaze5);
         boolean hasBlaze = mOODYGRAPPLESHOT.hasBlaze(blaze5);
         blazePrimary = mOODYGRAPPLESHOT.getBlaze();
         if (blazePrimary == null) {
            return hasBlaze;
         } else {
            Blaze blaze6 = blazePrimary;
            vecHolder2.getItemSet().add(blaze6);
            vecHolder2.setBlaze(null);
            vecHolder2.setBlazePrimary(blaze6);
            vecHolder2.setTimestamp(InfernoBossController.INSTANCE.getTimestamp());
            String label3 = this.getLabel();
            int id2 = blaze6.getId();
            double value4 = NebulaRuntime.computeDistance(this.resolveDistanceForBlazePrimary(blaze6), 1);
            Double value5 = this.resolveScoreForBlaze(blaze6);
            String text4 = value5 != null ? NebulaRuntime.computeText(value5) : null;
            double value6 = value4;
            int index = id2;
            String text5 = label3;
            this.applyLabel("threw at " + text5 + " at Smoldering Blaze #" + index + " " + value6 + " away with " + text4 + " HP");
            return false;
         }
      }
   }

   private boolean canHandleVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze, EntityAim entityAim) {
      if (vecHolder2.getTimestampSecondary() >= 0L) {
         return this.canHandleVecHolder(vecHolder2, blaze);
      } else if (MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
         return this.isGaveUp("the grabbed blaze died before the spray");
      } else {
         if (slayerinfernoskip.getActiveSlot() == null) {
            double count = new Vec3(blaze.getX() - blaze.xo, 0.0, blaze.getZ() - blaze.zo).length();
            vecHolder2.setCount(count < 0.03 ? vecHolder2.getCount() + 1 : 0);
            if (this.resolveDistanceForBlazePrimary(blaze) > 4.0 || !this.canHandleBlazePrimary(blaze) || InfernoRagnarockHandler.INSTANCE.isSlayerInferno() || !slayerinfernoskip.canAcquireSlot()) {
               return false;
            }

            boolean flag = WorldUtils.horizontalDistance(blaze.position(), vecHolder2.getVecPrimary()) <= 0.6 || vecHolder2.getCount() >= 5;
            if (!flag && InfernoBossController.INSTANCE.getTimestampAlt() < 90L) {
               return false;
            }

            Double value = this.resolveScoreForBlaze(blaze);
            if (value == null) {
               return false;
            }

            double value2 = value;
            if (value2 < 600000.0) {
               return this.isGaveUp(
                  "the grabbed blaze dropped under " + NebulaRuntime.computeText(600000.0) + " HP before the spray, the spray would kill it"
               );
            }

            String[] strs = new String[]{"ICE_SPRAY_WAND"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal == null) {
               return this.isGaveUp("the Ice Spray Wand left the hotbar");
            }

            int idx = intVal;
            FireVeilController.INSTANCE.stopIfRunning();
            slayerinfernoskip.pushSlot(idx);
            vecHolder2.setTimestampPrimary(InfernoBossController.INSTANCE.getTimestamp());
         }

         if (InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestampPrimary() > 20L) {
            return this.isGaveUp("no spray within 20t of taking the wand");
         } else {
            context = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               entityAim,
               new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
               false,
               4,
               null
            );
            if (!slayerinfernoskip.isSlotSelected()
               || !HotbarSlotStack.INSTANCE.isState()
               || (!(context != null) || (!context.isStatePrimary()))
               || blaze.getBoundingBox().contains(MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()))) {
               return true;
            } else if (Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
               return true;
            } else {
               vecHolder2.setTimestampSecondary(InfernoBossController.INSTANCE.getTimestamp());
               slayerinfernoskip.releaseSlot();
               String label = this.getLabel();
               int id = blaze.getId();
               double value3 = NebulaRuntime.computeDistance(this.resolveDistanceForBlazePrimary(blaze), 1);
               int index = MathKt.roundToInt(this.resolveRatioForBlaze(blaze));
               double value4 = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(blaze.position(), vecHolder2.getVecPrimary()), 2);
               int index2 = index;
               double value5 = value3;
               int index3 = id;
               String str = label;
               this.applyLabel(
                  "sprayed at "
                     + str
                     + ", the blaze #"
                     + index3
                     + " "
                     + value5
                     + " away, "
                     + index2
                     + " degrees off the view and "
                     + value4
                     + " from the kill point"
               );
               return true;
            }
         }
      }
   }

   private boolean canHandleVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      List list = this.resolveItemsForVecHolder(vecHolder2, blaze);
      if (list.isEmpty()) {
         return (double)(InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestampSecondary()) > ServerPingTracker.INSTANCE.getDistancePrimary() / (double)50 + (double)6
            ? this.isGaveUp("the spray froze nothing")
            : slayerinfernoskip.isAwaitingRelease();
      } else {
         Collection itemSetPrimary = vecHolder2.getItemSetPrimary();
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            ArmorStand armorStand = (ArmorStand)item;
            list2.add(armorStand.getId());
         }

         iterable = (List)list2;
         CollectionsKt.addAll(itemSetPrimary, iterable);
         vecHolder2.setTimestampFallback(InfernoBossController.INSTANCE.getTimestamp());
         int id = blaze.getId();
         String label = this.getLabel();
         double value = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(blaze.position(), vecHolder2.getVecPrimary()), 2);
         String str = label;
         int idx = id;
         this.applyLabel("froze the blaze #" + idx + " at " + str + ", " + value + " from the kill point");
         return slayerinfernoskip.isAwaitingRelease();
      }
   }

   private boolean canHandleVecHolderPrimary(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      InfernoBossController.QuaziiKind secondaryCount = InfernoBossController.INSTANCE.getSecondaryCount();
      if (MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
         entitySecondary = null;
         enabledPrimary = false;
         if (!vecHolder2.isEnabled()) {
            return this.isGaveUp("the frozen blaze died before " + this.computeLabel(secondaryCount) + " was next to it");
         } else {
            timestampPrimary = InfernoBossController.INSTANCE.getTimestamp();
            this.applyLabel("killed the frozen blaze at " + this.getLabel() + ", " + this.resolveLabelForVec(blaze.position()));
            vecHolder = null;
            return false;
         }
      } else {
         Iterable itemSetPrimary = vecHolder2.getItemSetPrimary();
         boolean flag = false;
         boolean matched;
         if (itemSetPrimary instanceof Collection && ((Collection)itemSetPrimary).isEmpty()) {
            matched = true;
         } else {
            label165: {
               for (Object item : itemSetPrimary) {
                  int idx = ((Number)item).intValue();
                  if (MinecraftAccessor.getLevel().getEntity(idx) != null) {
                     matched = false;
                     break label165;
                  }
               }

               matched = true;
            }
         }

         if (matched) {
            return this.isGaveUp("the freeze ended before " + this.computeLabel(secondaryCount) + " was next to it");
         } else if (slayerinfernoskip.isAwaitingRelease()) {
            return true;
         } else {
            label132: {
               LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(secondaryCount);
               flag = livingEntity != null && livingEntity.getVehicle() == null;
               if (flag) {
                  HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntityPrimary(livingEntity);
                  if (((tag != null) && (!tag.isImmune())) && this.resolveDistanceForEntity(livingEntity, blaze) <= 3.7) {
                     matched = true;
                     break label132;
                  }
               }

               matched = false;
            }

            boolean matched2 = matched;
            vecHolder2.setTimestampExtra(!matched2 ? -1L : (vecHolder2.getTimestampExtra() < 0L ? InfernoBossController.INSTANCE.getTimestamp() : vecHolder2.getTimestampExtra()));
            vecHolder2.setTimestampAux(flag && !matched2 ? (vecHolder2.getTimestampAux() < 0L ? InfernoBossController.INSTANCE.getTimestamp() : vecHolder2.getTimestampAux()) : -1L);
            if (vecHolder2.getTimestampAux() >= 0L && InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestampAux() > 10L) {
               return this.isGaveUp(this.computeLabel(secondaryCount) + " is off its mount but out of the splash for 10t, fighting the demons normally");
            } else if (vecHolder2.getTimestampNext() >= 0L && InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestampNext() > 20L) {
               return this.isGaveUp("the strike didn't land in 20t, fighting the demons normally");
            } else {
               if (matched2 && !vecHolder2.isEnabled()) {
                  String str = this.computeNativeVecHolder(vecHolder2, blaze);
                  if (str != null) {
                     String text = str;
                     vecHolder2.setEnabled(true);
                     vecHolder2.setTimestampNext(InfernoBossController.INSTANCE.getTimestamp());
                     entity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII);
                     entityPrimary = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.TYPHOEUS);
                     String label = INSTANCE.getLabel();
                     String text2 = INSTANCE.resolveLabelForVec(blaze.position());
                     String text3 = label;
                     INSTANCE.applyLabel("hitting the frozen blaze at " + text3 + " (" + text + "), " + text2);
                  }
               }

               entitySecondary = blaze;
               enabledPrimary = matched2 && vecHolder2.isEnabled();
               return false;
            }
         }
      }
   }

   private final String computeNativeVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      InfernoBossController.QuaziiKind primaryKind = InfernoBossController.INSTANCE.getSecondaryCount();
      String primaryName = this.computeLabel(primaryKind);
      InfernoBossController.QuaziiKind otherKind = this.transformConsumerCallback(primaryKind);
      if (!this.isReadyFallback()) {
         return "only " + primaryName + " can take the splash on this split";
      } else {
         LivingEntity otherDemon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(otherKind);
         if (otherDemon != null && otherDemon.getVehicle() == null && this.resolveDistanceForEntity(otherDemon, blaze) <= 3.7) {
            return "both demons in range";
         } else {
            long now = InfernoBossController.INSTANCE.getTimestamp();
            if (now - vecHolder2.getTimestampFallback() >= 85L) {
               return "the freeze is ending, only " + primaryName + " in range";
            } else if (now - vecHolder2.getTimestampExtra() >= 6L) {
               return primaryName + " in range for 6t without " + this.computeLabel(otherKind);
            } else {
               return null;
            }
         }
      }
   }

   private void updateStatePrimary() {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(InfernoBossController.QuaziiKind.QUAZII, entity), TuplesKt.to(InfernoBossController.QuaziiKind.TYPHOEUS, entityPrimary)
      };
      String str = KotlinStdlib.joinToString(CollectionsKt.listOf(pairs), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> BlazeSlayerInfernoSkipper.resolveTextForPair((kotlin.Pair) pair)), 31);
      this.applyLabel("4 ticks after the kill: " + str);
      this.updateState();
   }

   private String resolveLabelForVec(Vec3 vec) {
      InfernoBossController.QuaziiKind[] quaziiKinds = new InfernoBossController.QuaziiKind[]{InfernoBossController.QuaziiKind.QUAZII, InfernoBossController.QuaziiKind.TYPHOEUS};
      return KotlinStdlib.joinToString(CollectionsKt.listOf(quaziiKinds), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) quaziiKind -> BlazeSlayerInfernoSkipper.resolveTextForVec(vec, (InfernoBossController.QuaziiKind) quaziiKind)), 31);
   }

   private String computeLabel(InfernoBossController.QuaziiKind quaziiKind) {
      String str = quaziiKind.name().toLowerCase(Locale.ROOT);
      String text;
      if (str.length() > 0) {
         StringBuilder sb = new StringBuilder();
         char ch = str.charAt(0);
         StringBuilder stringBuilder = sb;
         byte sizeDp = 0;
         StringBuilder stringBuilder2 = stringBuilder.append(CharsKt.titlecase(ch));
         sizeDp = 1;
         text = stringBuilder2.append(str.substring(sizeDp)).toString();
      } else {
         text = str;
      }

      return text;
   }

   private boolean canHandleEntityPrimary(LivingEntity livingEntity) {
      return livingEntity != null && MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
   }

   private List resolveItemsForVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2) {
      AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(15.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.toList(
         SequencesKt.filter(SequencesKt.filter(sequence, BlazeSlayerInfernoSkipper.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) blaze -> BlazeSlayerInfernoSkipper.matchesVecHolder(vecHolder2, (Blaze) blaze)))
      );
   }

   private boolean canHandleVecHolderSecondary(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      if (!vecHolder2.getItemSet().contains(blaze) && !blaze.isInvisible() && !MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
         double value = this.resolveDistanceForBlazePrimary(blaze);
         if (((4.0 <= value) && (value <= 15.0)) && matchesBlazeSlayerInfernoSkipper(this, blaze, 0.0, 2, null)) {
            return true;
         }
      }

      return false;
   }

   private double resolveDistanceForBlaze(Blaze blaze) {
      return this.resolveDistanceForBlazePrimary(blaze)
         + 10.0 * blaze.position().distanceTo(new Vec3(blaze.xo, blaze.yo, blaze.zo))
         + (double)this.resolveRatioForBlaze(blaze) / 30.0
         + (this.canHandleBlaze(blaze) ? 20.0 : 0.0);
   }

   private boolean canHandleBlaze(Blaze blaze) {
      Vec3 vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
      Vec3 center = blaze.getBoundingBox().getCenter();
      AABB bounds = blaze.getBoundingBox().minmax(new AABB(vec, vec)).inflate(1.5);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(sequence, BlazeSlayerInfernoSkipper.ConsumerCallbackPrimary.INSTANCE);
      Iterator it = sequence2.iterator();

      boolean matched;
      matched = false;
      while (it.hasNext()) {

         Object obj = it.next();
         Mob mob = (Mob)obj;
         AABB bounds2 = mob.getBoundingBox().inflate(1.5);
         if (mob != blaze
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(mob)
            && (bounds2.intersects(blaze.getBoundingBox()) || bounds2.contains(vec) || bounds2.clip(vec, center).isPresent())) {
            matched = true;
            break;
         }
      }

      return matched;
   }

   private float resolveRatioForBlaze(Blaze blaze) {
      return Rotation.COMPANION
         .resolveRotationAlt(MinecraftAccessor.getPlayer())
         .computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, blaze.getBoundingBox().getCenter(), null, 2, null));
   }

   private boolean canHandleBlaze(Blaze blaze, double doubleVal) {
      Double value = this.resolveScoreForBlaze(blaze);
      boolean flag;
      if (value != null) {
         double value2 = value.doubleValue();
         flag = value2 >= doubleVal;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean matchesBlazeSlayerInfernoSkipper(BlazeSlayerInfernoSkipper blazeSlayerInfernoSkipper, Blaze blaze, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 1000000.0;
      }

      return blazeSlayerInfernoSkipper.canHandleBlaze(blaze, doubleVal);
   }

   private Double resolveScoreForBlaze(Blaze blaze) {
      String str = BlazeDemonTracker.INSTANCE.resolveTextAlt(blaze);
      if (str != null) {
         String text = str;
         Regex regex = MATCH_PATTERN;
         CharSequence text2 = text;
         MatchResult match = KotlinStringUtils.regexFind(regex, text2);
         if (match != null) {
            MatchResult match2 = match;
            return INSTANCE.resolveScoreForLabel((String)match2.getGroupValues().get(1));
         }
      }

      return null;
   }

   private Double resolveScoreForLabel(String str) {
      double value = switch (StringsKt.last(str)) {
         case 'B' -> 1.0E9;
         case 'M' -> 1000000.0;
         case 'k' -> 1000.0;
         default -> 1.0;
      };
      char[] chs = new char[]{'k', 'M', 'B'};
      Double parsedDouble = StringsKt.toDoubleOrNull((StringsKt.trimEnd(str, chs)).replace(",", ""));
      return parsedDouble != null ? parsedDouble * value : null;
   }

   private List resolveItemsForVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      AABB bounds = blaze.getBoundingBox().inflate(1.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.toList(
         SequencesKt.filter(SequencesKt.filter(sequence, BlazeSlayerInfernoSkipper.ConsumerCallbackSecondary.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> BlazeSlayerInfernoSkipper.matchesVecHolderAlt(vecHolder2, (ArmorStand) armorStand)))
      );
   }

   private double resolveDistanceForBlazePrimary(Blaze blaze) {
      return Math.sqrt(blaze.getBoundingBox().distanceToSqr(MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer())));
   }

   private boolean canHandleBlazePrimary(Blaze blaze) {
      Vec3 vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
      AABB boundingBox = blaze.getBoundingBox();
      return AimPointSampler.findBestVisiblePointDefault(boundingBox, vec, 15.0, boundingBox.getCenter().subtract(vec).normalize(), null, null, 48, null) != null;
   }

   private double resolveDistanceForEntity(Entity entity2, Entity entity3) {
      return WorldUtils.horizontalDistance(entity2.position(), entity3.position());
   }

   private String resolveLabelForVecPrimary(Vec3 vec) {
      return NebulaRuntime.computeDistance(vec.x, 1) + ", " + NebulaRuntime.computeDistance(vec.z, 1);
   }

   private String getLabel() {
      return "S+" + InfernoBossController.INSTANCE.getTimestampAlt();
   }

   private BlazeSlayerInfernoSkipper.VecHolder resolveVecHolderForLabel(String str) {
      enabled = true;
      this.applyLabel("skipping this split at " + this.getLabel() + ", " + str);
      return null;
   }

   private boolean isGaveUp(String str) {
      this.applyLabel("gave up at " + this.getLabel() + ", " + str);
      this.updateState();
      return false;
   }

   private void updateStateSecondary() {
      slayerinfernoskip.releaseSlot();
      if (context != null) {
         context.processTarget();
      }

      context = null;
   }

   private void applyLabel(String str) {
      NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Skip: " + str);
   }

   public static final double getDistance() {
      return SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
   }

   public static final boolean matchesEntity(Entity entity2) {
      return false;
   }

   private static final Vec3 resolveVecForConsumerCallback(InfernoBossController.QuaziiKind quaziiKind) {
      return (Vec3)InfernoBossController.INSTANCE.getSecondaryEntries().get(quaziiKind);
   }

   private static final Vec3 resolveVecForDistance(double doubleVal, Vec3 vec) {
      Double value = InfernoMovementSimulator.INSTANCE.findStandableFloorY(vec.x, vec.z, doubleVal, 2.5);
      Vec3 vec2;
      if (value != null) {
         double value2 = value.doubleValue();
         vec2 = new Vec3(vec.x, value2, vec.z);
      } else {
         vec2 = null;
      }

      return vec2;
   }

   public static final Vec3 resolveVecForConsumerCallbackPrimary(InfernoBossController.QuaziiKind quaziiKind) {
      LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(quaziiKind);
      return livingEntity != null ? livingEntity.position() : null;
   }

   public static final Vec3 resolveVecForDistancePrimary(double doubleVal, Vec3 vec) {
      Double value = InfernoMovementSimulator.INSTANCE.findStandableFloorY(vec.x, vec.z, doubleVal, 2.5);
      Vec3 vec2;
      if (value != null) {
         double value2 = value.doubleValue();
         vec2 = new Vec3(vec.x, value2, vec.z);
      } else {
         vec2 = null;
      }

      return vec2;
   }

   public static final CharSequence resolveTextForPair(Pair pair) {
      InfernoBossController.QuaziiKind quaziiKind = (InfernoBossController.QuaziiKind)pair.component1();
      LivingEntity livingEntity = (LivingEntity)pair.component2();
      String str = INSTANCE.computeLabel(quaziiKind);
      String text;
      if (INSTANCE.canHandleEntityPrimary(livingEntity)) {
         text = "died";
      } else {
         label16: {
            if (livingEntity != null) {
               String text2 = str;
               text = " at " + NebulaRuntime.computeText((double)livingEntity.getHealth()) + " HP";
               str = text2;
               if (text != null) {
                  break label16;
               }
            }

            text = "";
         }

         text = "alive" + text;
      }

      return str + " " + text;
   }

   public static final CharSequence resolveTextForVec(Vec3 vec, InfernoBossController.QuaziiKind quaziiKind) {
      String str = INSTANCE.computeLabel(quaziiKind);
      LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(quaziiKind);
      if (livingEntity != null) {
         Vec3 vec2 = livingEntity.position();
         if (vec2 != null) {
            return str + " " + NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(vec2, vec), 2) + " from it";
         }
      }

      return str + " " + "unknown" + " from it";
   }

   public static final boolean matchesVecHolder(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, Blaze blaze) {
      return INSTANCE.canHandleVecHolderSecondary(vecHolder2, blaze);
   }

   public static final boolean matchesVecHolderAlt(BlazeSlayerInfernoSkipper.VecHolder vecHolder2, ArmorStand armorStand) {
      return (long)armorStand.tickCount <= InfernoBossController.INSTANCE.getTimestamp() - vecHolder2.getTimestampSecondary()
         && Objects.equals(armorStand.getItemBySlot(EquipmentSlot.MAINHAND).getItem(), Items.PACKED_ICE);
   }

   public static final boolean matchesBlazeSlayerInfernoSkipper(BlazeSlayerInfernoSkipper blazeSlayerInfernoSkipper, Vec3 vec) {
      return blazeSlayerInfernoSkipper.canHandleVec(vec);
   }

   static {
      Double[] doubleVals = new Double[]{0.6, 1.0, 1.3, 1.6};
      items = CollectionsKt.listOf(doubleVals);
      doubleVals = new Double[]{0.5, 1.0, 1.5, 2.0};
      itemsPrimary = CollectionsKt.listOf(doubleVals);
   }

public static final class ConsumerCallback implements Function1 {
      public static final BlazeSlayerInfernoSkipper.ConsumerCallback INSTANCE = new BlazeSlayerInfernoSkipper.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Blaze;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final BlazeSlayerInfernoSkipper.ConsumerCallbackPrimary INSTANCE = new BlazeSlayerInfernoSkipper.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Mob;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }


   public static final class VecHolder {
      public Vec3 vec;
      public final double distance;
      public Vec3 vecPrimary;
      public Vec3 vecSecondary;
      public final Set itemSet;
      public Blaze blaze;
      public Blaze blazePrimary;
      public long timestamp;
      public EntityAim entityAim;
      public final Set itemSetPrimary;
      public long timestampPrimary;
      public long timestampSecondary;
      public long timestampFallback;
      public long timestampExtra;
      public long timestampAux;
      public boolean enabled;
      public long timestampNext;
      public int count;
      public boolean enabledPrimary;

      public VecHolder(Vec3 vec2, double distance2, Vec3 vecPrimary2, Vec3 vecSecondary2) {
         this.vec = vec2;
         this.distance = distance2;
         this.vecPrimary = vecPrimary2;
         this.vecSecondary = vecSecondary2;
         this.itemSet = new LinkedHashSet();
         this.timestamp = -1L;
         this.itemSetPrimary = new LinkedHashSet();
         this.timestampPrimary = -1L;
         this.timestampSecondary = -1L;
         this.timestampFallback = -1L;
         this.timestampExtra = -1L;
         this.timestampAux = -1L;
         this.timestampNext = -1L;
      }

      public final Vec3 getVec() {
         return this.vec;
      }

      public final void setVec(Vec3 vec2) {
         this.vec = vec2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Vec3 getVecPrimary() {
         return this.vecPrimary;
      }

      public final void setVecPrimary(Vec3 vecPrimary2) {
         this.vecPrimary = vecPrimary2;
      }

      public final Vec3 getVecSecondary() {
         return this.vecSecondary;
      }

      public final void setVecSecondary(Vec3 vecSecondary2) {
         this.vecSecondary = vecSecondary2;
      }

      public final Set getItemSet() {
         return this.itemSet;
      }

      public final Blaze getBlaze() {
         return this.blaze;
      }

      public final void setBlaze(Blaze blaze2) {
         this.blaze = blaze2;
      }

      public final Blaze getBlazePrimary() {
         return this.blazePrimary;
      }

      public final void setBlazePrimary(Blaze blazePrimary2) {
         this.blazePrimary = blazePrimary2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final EntityAim getEntityAim() {
         return this.entityAim;
      }

      public final void setEntityAim(EntityAim entityAim2) {
         this.entityAim = entityAim2;
      }

      public final Set getItemSetPrimary() {
         return this.itemSetPrimary;
      }

      public final long getTimestampPrimary() {
         return this.timestampPrimary;
      }

      public final void setTimestampPrimary(long timestampPrimary2) {
         this.timestampPrimary = timestampPrimary2;
      }

      public final long getTimestampSecondary() {
         return this.timestampSecondary;
      }

      public final void setTimestampSecondary(long timestampSecondary2) {
         this.timestampSecondary = timestampSecondary2;
      }

      public final long getTimestampFallback() {
         return this.timestampFallback;
      }

      public final void setTimestampFallback(long timestampFallback2) {
         this.timestampFallback = timestampFallback2;
      }

      public final long getTimestampExtra() {
         return this.timestampExtra;
      }

      public final void setTimestampExtra(long timestampExtra2) {
         this.timestampExtra = timestampExtra2;
      }

      public final long getTimestampAux() {
         return this.timestampAux;
      }

      public final void setTimestampAux(long timestampAux2) {
         this.timestampAux = timestampAux2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final long getTimestampNext() {
         return this.timestampNext;
      }

      public final void setTimestampNext(long timestampNext2) {
         this.timestampNext = timestampNext2;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final void setEnabledPrimary(boolean enabledPrimary2) {
         this.enabledPrimary = enabledPrimary2;
      }
   }

   public static final class ConsumerCallbackSecondary implements Function1 {
      public static final BlazeSlayerInfernoSkipper.ConsumerCallbackSecondary INSTANCE = new BlazeSlayerInfernoSkipper.ConsumerCallbackSecondary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

}
