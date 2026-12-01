package zip.nebula.client.feature.rift.snake;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class LivingCaveFloorNavigator {
   public static final LivingCaveFloorNavigator.Companion COMPANION;
   public final String text;
   public LivingMetalZone cAVE;
   public LivingCaveFloorNavigator.PrimaryMode nestedState;
   public boolean enabled;
   public boolean primaryEnabled;
   public int count;
   public int primaryCount;
   public double distance;
   public final KeyMovementController clientClass;
   @JvmField
   public static final int COUNT;
   public static final BlockPos blockPos;
   public static final BlockPos primaryBlockPos;
   public static final BlockPos secondaryBlockPos;
   public static final Vec3 position;
   public static final long TIMESTAMP;
   public static final Map lookupMap;
   public static boolean secondaryEnabled;

   public LivingCaveFloorNavigator(String text2) {
      this.text = text2;
      this.nestedState = LivingCaveFloorNavigator.PrimaryMode.Walk;
      this.clientClass = new KeyMovementController();
   }

   public final boolean hasState() {
      return this.cAVE != null;
   }

   public final String getText() {
      return switch (this.cAVE == null ? -1 : LivingCaveFloorNavigator.StateData.COUNT_ARRAY[this.cAVE.ordinal()]) {
         case -1 -> null;
         default -> throw new NoWhenBranchMatchedException();
         case 1 -> "Going down to the Living Stillness";
         case 2 -> "Going up to the Living Cave";
      };
   }

   public final LivingCaveFloorNavigator.Mode resolveCAVEEnum(LivingMetalZone livingMetalZone) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (LivingCaveZoneCache.INSTANCE.getCurrentZoneByY() != livingMetalZone || this.cAVE != null && !player.onGround()) {
         if (this.cAVE != livingMetalZone) {
            this.processTarget();
            this.cAVE = livingMetalZone;
            NebulaChatLogger.logText(this.text, this.getText() + ", from " + NebulaRuntime.resolveTextEntry(player.position()));
         }

         return livingMetalZone == LivingMetalZone.STILLNESS ? this.resolveWalkHole() : this.resolveTarget();
      } else {
         if (this.cAVE != null) {
            String str;
            if (this.nestedState == LivingCaveFloorNavigator.PrimaryMode.Launch) {
               int count2 = this.count;
               String text2 = "%.2f";
               Object[] objs = new Object[]{this.distance};
               str = ", " + count2 + " ticks after the launch, peak feet y " + String.format(text2, objs);
            } else {
               str = "";
            }

            String text3 = str;
            str = this.text;
            String label = livingMetalZone.getLabel();
            String text4 = NebulaRuntime.resolveTextEntry(player.position());
            String text5 = label;
            NebulaChatLogger.logText(str, "On the " + text5 + " floor at " + text4 + text3);
         }

         this.processTargetPrimary();
         return LivingCaveFloorNavigator.Mode.THERE;
      }
   }

   private LivingCaveFloorNavigator.Mode resolveWalkHole() {
      if (this.primaryEnabled && !this.isText("the walk into the hole failed")) {
         return this.resolveTargetPrimary();
      } else {
         if (!this.enabled) {
            this.processBlockPos(primaryBlockPos, LivingCaveZoneCache.INSTANCE.getCOMBINED_BOUNDARY_WALLS(), 0.5, true);
         }

         return LivingCaveFloorNavigator.Mode.GOING;
      }
   }

   private LivingCaveFloorNavigator.Mode resolveTarget() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      switch (LivingCaveFloorNavigator.StateData.PRIMARY_COUNT_ARRAY[this.nestedState.ordinal()]) {
         case 1:
            if (this.primaryEnabled && !this.isText("the walk to the launch pad failed")) {
               return this.resolveTargetPrimary();
            }

            if (player.onGround() && this.isState()) {
               NebulaChatLogger.logText(this.text, "On the launch pad at " + NebulaRuntime.resolveTextEntry(player.position()) + ", sneaking");
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
               this.enabled = false;
               this.count = 0;
               this.nestedState = LivingCaveFloorNavigator.PrimaryMode.Sneak;
            } else if (!this.enabled) {
               NebulaChatLogger.logText(
                  this.text, "Walking to the launch pad at " + blockPos.toShortString() + " from " + NebulaRuntime.resolveTextEntry(player.position())
               );
               this.processBlockPos(blockPos, LivingCaveZoneCache.INSTANCE.getZoneBoundaryWalls(LivingMetalZone.STILLNESS), 0.25, false);
            }
            break;
         case 2:
            KeyMovementController.applyKeyStatesDefault(this.clientClass, null, null, null, null, null, true, null, 95, null);
            if (!(player.getDeltaMovement().y > 0.6) && !(player.getY() > (double)blockPos.getY() + 2.0)) {
               this.count++;
               if (this.count >= 40) {
                  this.clientClass.releaseMovementKeys(true);
                  if (!this.isText("the pad didn't launch after 2 s of sneaking on it at " + NebulaRuntime.resolveTextEntry(player.position()))) {
                     return this.resolveTargetPrimary();
                  }
               }
            } else {
               this.clientClass.releaseMovementKeys(true);
               String text2 = this.text;
               String str = "%.2f";
               Object[] objs = new Object[]{player.getDeltaMovement().y};
               String formatted = String.format(str, objs);
               int count2 = this.count;
               String text4 = NebulaRuntime.resolveTextEntry(player.position());
               int idx = count2;
               String text5 = formatted;
               NebulaChatLogger.logText(text2, "Launched up the shaft at " + text5 + " blocks a tick after " + idx + " ticks of sneaking, feet " + text4);
               this.count = 0;
               this.distance = player.getY();
               this.nestedState = LivingCaveFloorNavigator.PrimaryMode.Launch;
            }
            break;
         case 3:
            boolean flag = player.getY() >= 59.0;
            if (flag) {
               KeyMovementController.moveAlongYawDefault(
                  this.clientClass,
                  Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, position, null, 2, null).getYaw(),
                  player.getYRot(),
                  false,
                  false,
                  false,
                  28,
                  null
               );
            } else {
               KeyMovementController.releaseMovementKeysDefault(this.clientClass, false, 1, null);
            }

            this.distance = Math.max(this.distance, player.getY());
            int index = this.count++;
            String text6 = player.horizontalCollision ? ", against a wall" : (player.verticalCollision && !player.onGround() ? ", against the ceiling" : "");
            String text3 = this.text;
            int count3 = this.count;
            String text7 = NebulaRuntime.resolveTextEntry(player.position());
            String text8 = "%.2f";
            Object[] objs2 = new Object[]{player.getDeltaMovement().y};
            String formatted2 = String.format(text8, objs2);
            String text9 = flag ? "steering to the ledge" : "keys off under the shaft";
            String text10 = formatted2;
            String text11 = text7;
            int index2 = count3;
            NebulaChatLogger.logText(text3, "Launch tick " + index2 + ": feet " + text11 + ", " + text10 + " up a tick, " + text9 + text6);
            if (this.count > 5 && player.onGround()) {
               this.clientClass.releaseMovementKeys(true);
               String text12 = NebulaRuntime.resolveTextEntry(player.position());
               text8 = "%.2f";
               objs2 = new Object[]{this.distance};
               if (!this.isText(
                  "fell back into the Living Stillness at " + text12 + ", peak feet y " + String.format(text8, objs2)
               )) {
                  return this.resolveTargetPrimary();
               }
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return LivingCaveFloorNavigator.Mode.GOING;
   }

   private void processBlockPos(BlockPos pos, List list, double doubleVal, boolean flag) {
      this.enabled = true;
      SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
      WalkSettings walkSettings = new WalkSettings(null, false, PathfindingEngine.SneakPolicy.NEVER, false, flag, false, null, null, false, 0.0, null, 2027, null);
      Runnable task = () -> LivingCaveFloorNavigator.processLivingCaveFloorNavigator(this);
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         null,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> LivingCaveFloorNavigator.resolveWalkTo(this, pos, (java.lang.String) str)), doubleVal, walkSettings, list, false),
         null,
         10,
         null
      );
   }

   private boolean isState() {
      BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
      if (pos.getX() == blockPos.getX() && pos.getZ() == blockPos.getZ()) {
         int y = blockPos.getY();
         int idx = blockPos.getY() + 1;
         int y2 = pos.getY();
         if ((y <= y2) && (y2 <= idx)) {
            return true;
         }
      }

      return false;
   }

   private boolean isText(String str) {
      NebulaChatLogger.logText(this.text, this.getText() + ": " + str);
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.enabled = false;
      this.primaryEnabled = false;
      this.count = 0;
      this.nestedState = LivingCaveFloorNavigator.PrimaryMode.Walk;
      this.primaryCount++;
      return this.primaryCount < 3;
   }

   private LivingCaveFloorNavigator.Mode resolveTargetPrimary() {
      LivingMetalZone cAVE2 = this.cAVE;
      String text2 = this.text;
      String str = cAVE2 != null ? cAVE2.getLabel() : null;
      long val = KotlinStdlib.durationInWholeSeconds(TIMESTAMP);
      String text3 = str;
      NebulaChatLogger.logText(text2, "Can't get to the " + text3 + " floor, leaving it alone for " + val + " s");
      if (cAVE2 != null) {
         lookupMap.put(
            cAVE2, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow())
         );
      }

      this.processTargetPrimary();
      return LivingCaveFloorNavigator.Mode.FAILED;
   }

   public final void processTarget() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (this.cAVE != null && player != null) {
         String text2 = this.text;
         String text3 = this.getText();
         String str;
         if (text3.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = text3.charAt(0);
            StringBuilder stringBuilder = sb;
            String text4 = text2;
            byte sizeDp = 0;
            CharSequence text5 = String.valueOf(ch).toLowerCase(Locale.ROOT);
            text2 = text4;
            StringBuilder stringBuilder2 = stringBuilder.append((Object)text5);
            sizeDp = 1;
            str = stringBuilder2.append(text3.substring(sizeDp)).toString();
         } else {
            str = text3;
         }

         LivingCaveFloorNavigator.PrimaryMode nestedState2 = this.nestedState;
         String text6 = NebulaRuntime.resolveTextEntry(player.position());
         LivingCaveFloorNavigator.PrimaryMode primaryMode = nestedState2;
         String text7 = str;
         NebulaChatLogger.logText(text2, "Stopped " + text7 + " at the " + primaryMode + " step, feet " + text6);
      }

      this.processTargetPrimary();
   }

   private void processTargetPrimary() {
      if (this.enabled) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (this.cAVE != null) {
         this.clientClass.releaseMovementKeys(true);
      }

      this.cAVE = null;
      this.nestedState = LivingCaveFloorNavigator.PrimaryMode.Walk;
      this.enabled = false;
      this.primaryEnabled = false;
      this.count = 0;
      this.primaryCount = 0;
   }

   public static final void processLivingCaveFloorNavigator(LivingCaveFloorNavigator livingCaveFloorNavigator) {
      livingCaveFloorNavigator.enabled = false;
   }

   public static final Unit resolveWalkTo(LivingCaveFloorNavigator livingCaveFloorNavigator, BlockPos pos, String str) {
      NebulaChatLogger.logText(livingCaveFloorNavigator.text, "Walk to " + pos.toShortString() + " failed: " + str);
      livingCaveFloorNavigator.primaryEnabled = true;
      return Unit.INSTANCE;
   }

   public static final Map getLookupMap() {
      return lookupMap;
   }

   public static final long getTIMESTAMP() {
      return TIMESTAMP;
   }

   public static final BlockPos getSecondaryBlockPos() {
      return secondaryBlockPos;
   }

   public static final BlockPos getBlockPos() {
      return blockPos;
   }

   public static final BlockPos getPrimaryBlockPos() {
      return primaryBlockPos;
   }

   static {
      if (isSecondaryEnabled()) {
         setSecondaryEnabled(true);
      }

      COMPANION = new LivingCaveFloorNavigator.Companion(null);
      COUNT = 8;
      blockPos = new BlockPos(14, 46, -198);
      primaryBlockPos = new BlockPos(14, 46, -195);
      secondaryBlockPos = new BlockPos(17, 66, -198);
      position = WorldUtils.topCenterOf(secondaryBlockPos).add(0.0, 1.62, 0.0);
      TIMESTAMP = DurationKt.toDuration(60, DurationUnit.SECONDS);
      lookupMap = new LinkedHashMap();
   }

   public static void setSecondaryEnabled(boolean flag) {
      secondaryEnabled = flag;
   }

   public static boolean isSecondaryEnabled() {
      return secondaryEnabled;
   }


   public static enum Mode {
      THERE,
      GOING,
      FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Companion {
      public Companion() {
      }

      public final boolean isCAVEEnum(LivingMetalZone livingMetalZone) {
         TimeMark timeMark = (TimeMark)LivingCaveFloorNavigator.getLookupMap().get(livingMetalZone);
         boolean flag;
         if (timeMark != null) {
            TimeMark timeMark2 = timeMark;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), LivingCaveFloorNavigator.getTIMESTAMP())
               > 0;
         } else {
            flag = true;
         }

         return flag;
      }

      public final Vec3 resolvePosition(LivingMetalZone livingMetalZone) {
         return livingMetalZone == LivingMetalZone.STILLNESS
            ? WorldUtils.topCenterOf(LivingCaveFloorNavigator.getSecondaryBlockPos())
            : WorldUtils.topCenterOf(LivingCaveFloorNavigator.getBlockPos());
      }

      public final Vec3 resolvePositionPrimary(LivingMetalZone livingMetalZone) {
         return livingMetalZone == LivingMetalZone.STILLNESS
            ? WorldUtils.topCenterOf(LivingCaveFloorNavigator.getPrimaryBlockPos())
            : WorldUtils.topCenterOf(LivingCaveFloorNavigator.getSecondaryBlockPos());
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static enum PrimaryMode {
      Walk,
      Sneak,
      Launch;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StateData {
      public static final int[] COUNT_ARRAY;
      public static final int[] PRIMARY_COUNT_ARRAY;

      static {
         int[] idxs = new int[LivingMetalZone.values().length];

         try {
            idxs[LivingMetalZone.STILLNESS.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[LivingMetalZone.CAVE.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         COUNT_ARRAY = idxs;
         idxs = new int[LivingCaveFloorNavigator.PrimaryMode.values().length];

         try {
            idxs[LivingCaveFloorNavigator.PrimaryMode.Walk.ordinal()] = 1;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[LivingCaveFloorNavigator.PrimaryMode.Sneak.ordinal()] = 2;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[LivingCaveFloorNavigator.PrimaryMode.Launch.ordinal()] = 3;
         } catch (NoSuchFieldError ex5) {
         }

         PRIMARY_COUNT_ARRAY = idxs;
      }
   }
}
