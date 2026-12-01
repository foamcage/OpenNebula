package zip.nebula.client.feature.carnival;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.ShinyOrbBuyer;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class BeachBallMacroFeature extends MacroBase implements FeatureBase {
   public static final BeachBallMacroFeature INSTANCE = new BeachBallMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final MacroTravelSettings TRAVEL_CONFIG = new MacroTravelSettings(INSTANCE);
   public static final KeybindSetting toggleBeachBallMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Beach Ball Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> BeachBallMacroFeature.onToggleKeyPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting reuseSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Reuse Ball", "Walk back to starting position and re-place the ball when it disappears", null, null, 24, null
   );
   public static final List EVENT_LISTENERS;
   public static final Regex BOUNCES_REGEX = new Regex("Bounces:\\s*(\\d+)", RegexOption.IGNORE_CASE);
   public static ArmorStand activeBallStand;
   public static Vec3 startPosition = Vec3.ZERO;
   public static boolean needsThrowBall = true;
   public static boolean awaitingFirstBounce = true;
   public static Double lastBallY;
   public static boolean isDescending;
   public static Vec3 lastBallPos;
   public static final CooldownTimer THROW_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static final CooldownTimer PLACE_RETRY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   public static final CooldownTimer BALL_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (InventoryTaskManager.INSTANCE.isRunning()) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         THROW_COOLDOWN.reset();
      } else if (CooldownTimer.hasElapsedWithDefaults(THROW_COOLDOWN, false, 1, null)) {
         if (needsThrowBall) {
            this.placeBeachBall();
         } else {
            ArmorStand armorStand = this.findActiveBeachBall();
            activeBallStand = armorStand;
            if (awaitingFirstBounce && armorStand == null) {
               if (PLACE_RETRY_COOLDOWN.hasElapsed(true) && this.isHoldingBeachBall()) {
                  this.aimAtThrowSpot();
               }
            } else {
               awaitingFirstBounce = false;
               if (armorStand == null) {
                  this.placeBeachBall();
               } else {
                  this.trackBallPosition(armorStand);
               }
            }
         }
      }
   }

   private void trackBallPosition(ArmorStand armorStand) {
      Vec3 vec = armorStand.position();
      if (!this.isLandingAreaClear(BlockPos.containing(vec.x, (double)MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()).getY(), vec.z))) {
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      } else {
         Vec3 vec2;
         label35: {
            this.updateBallVerticalMotion(vec.y);
            if (lastBallPos != null) {
               Vec3 vec3 = lastBallPos;
               vec2 = vec.add(Rotation.COMPANION.resolveRotationSecondary(vec, vec3).getPosition().scale(0.3));
               if (vec2 != null) {
                  break label35;
               }
            }

            vec2 = vec;
         }

         Vec3 vec4 = vec2;
         if (WorldUtils.horizontalDistance(MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()), vec4) <= 0.2) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         } else {
            float amount = (float)Math.toDegrees(
               Math.atan2(-(vec4.x - MinecraftAccessor.getPlayer().getX()), vec4.z - MinecraftAccessor.getPlayer().getZ())
            );
            float yRot = MinecraftAccessor.getPlayer().getYRot();
            boolean flag = (double)MinecraftAccessor.getPlayer().getSpeed() >= 0.2
               && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, amount, 0.0, false, 0, 0.0, 0, null, 126, null);
            MovementController.moveAlongYawDefault(MovementController.INSTANCE, amount, yRot, false, flag, false, 4, null);
         }
      }
   }

   public static final Unit onReturnPathFailed(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to find path to starting position!");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   @Override
   public void onFullPause() {
      this.resetTransientState();
      RotationController.INSTANCE.stopIfRunning();
   }

   @Override
   public void resetTransientState() {
      activeBallStand = null;
      needsThrowBall = true;
      awaitingFirstBounce = true;
      lastBallY = null;
      isDescending = false;
      lastBallPos = null;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }



   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd51b0} ({@code Java_zip_nebula_client_lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (!needsThrowBall) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (!str.contains(":")) {
            if (str.contains("You kept the")
                  && str.contains("Beach Ball in the air for")
               || str.contains("Beach Ball hit the wall after")) {
               this.resetTransientState();
            }
         }
      }
   }

   private boolean isHoldingBeachBall() {
      if (NebulaRuntime.valueWithDefaultsAlt(
         SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()), EVENT_LISTENERS, false, 2, null
      )) {
         return true;
      } else {
         Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(EVENT_LISTENERS);
         if (intVal != null) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
            THROW_COOLDOWN.reset();
            return false;
         } else {
            Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
            boolean flag;
            if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
               flag = true;
            } else {
               Iterator it = itemsFallback.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  ItemStack stack = (ItemStack)obj;
                  if (NebulaRuntime.valueWithDefaultsAlt(SkyBlockItemUtils.resolveText(stack), EVENT_LISTENERS, false, 2, null)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               NebulaChatLogger.processTextSecondary(this.getMacroName(), "You ran out of Bouncy Beach Balls!");
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
               return false;
            } else {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
               InventoryTaskManager.Contract byId = new InventoryTaskManager.Contract.ById(EVENT_LISTENERS);
               Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
               int idx = selectedSlot.intValue();
               InventoryTaskManager.Contract contract = byId;
               boolean matched = SkyBlockMenuHelper.INSTANCE.canHandleCount(idx);
               InventoryTaskManager.invokeWithDefaults(
                  InventoryTaskManager.INSTANCE, contract, (!matched ? selectedSlot : null) != null ? !matched ? selectedSlot : null : 7, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> BeachBallMacroFeature.onWalkToStartComplete(((java.lang.Boolean) boolVal).booleanValue())), 12, null
               );
               THROW_COOLDOWN.reset();
               return false;
            }
         }
      }
   }

   @Override
   public boolean shouldReturnBack() {
      return activeBallStand == null;
   }

   private void placeBeachBall() {
      if (this.isHoldingBeachBall()) {
         if (!this.getReuse()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Bouncy Ball disappeared!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         } else if (!needsThrowBall) {
            needsThrowBall = true;
         } else if (WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), startPosition) <= 1.0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            if (this.findActiveBeachBall() == null) {
               awaitingFirstBounce = true;
               activeBallStand = null;
               needsThrowBall = false;
               this.aimAtThrowSpot();
               THROW_COOLDOWN.reset();
            }
         } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.handlePathfindingEngineExtra(
               PathfindingEngine.INSTANCE,
               SpatialTargetFactory.fromVec3(startPosition),
               this.getTravelConfig(),
               new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> BeachBallMacroFeature.onReturnPathFailed((java.lang.String) str))),
               null,
               8,
               null
            );
         }
      }
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleBeachBallMacroSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd51b0} ({@code Java_zip_nebula_client_lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private void updateBallVerticalMotion(double doubleVal) {
      Double value = lastBallY;
      lastBallY = doubleVal;
      if (value != null) {
         double value2 = doubleVal - value;
         if (isDescending && value2 > 0.05) {
            lastBallPos = MinecraftAccessor.getPlayer().position();
            isDescending = false;
         } else if (value2 < -0.05) {
            isDescending = true;
         }
      }
   }


   @Subscribe
   private void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      if (!needsThrowBall && CooldownTimer.hasElapsedWithDefaults(BALL_TIMEOUT_COOLDOWN, false, 1, null)) {
         MatchResult match = KotlinStringUtils.regexFind(BOUNCES_REGEX, NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString()));
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String str = (String)groups.get(1);
               if (str != null) {
                  Integer parsedInt = StringsKt.toIntOrNull(str);
                  if (parsedInt != null) {
                     int idx = parsedInt;
                     if (idx < 40) {
                        return;
                     }

                     BALL_TIMEOUT_COOLDOWN.reset();
                     this.resetTransientState();
                     return;
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   public BeachBallMacroFeature() {
      super("Beach Ball Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(BeachBallMacroFeature.class, "reuse", "getReuse()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"BOUNCY_BEACH_BALL", "GIANT_BOUNCY_BEACH_BALL"};
      EVENT_LISTENERS = CollectionsKt.listOf(strs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd51b0}
    * JNI Export: {@code Java_zip_nebula_client_lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIIllllIIIIIIIIIlIlllIllIIIllIIIIIllllllIIlIllIllIIIIlIlIlIIll}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return TRAVEL_CONFIG;
   }

   public static final Unit onToggleKeyPressed(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private boolean isLandingAreaClear(BlockPos pos) {
      Iterable intRange = new IntRange(-1, 1);
      boolean flag;
      if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
         flag = true;
      } else {
         Iterator it = intRange.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = true;
               break;
            }

            int idx = ((IntIterator)it).nextInt();
            int index = idx;
            Iterable intRange2 = new IntRange(-1, 1);
            if (intRange2 instanceof Collection && ((Collection)intRange2).isEmpty()) {
               flag = true;
            } else {
               Iterator it2 = intRange2.iterator();

               flag = true;
               while (it2.hasNext()) {

                  int index2 = ((IntIterator)it2).nextInt();
                  if (!PlayerSpatialUtil.isStandableBlock(pos.offset(index, 0, index2))) {
                     flag = false;
                     break;
                  }
               }
            }

            if (!flag) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   private void aimAtThrowSpot() {
      RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new ViewAim(new Rotation(Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()), 89.0F), 3.0F),
         new AimSettings(0.75, false),
         false,
         4,
         null
      );
      InputController.INSTANCE.rightClick();
   }

   private boolean getReuse() {
      return (Boolean)reuseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit onWalkToStartComplete(boolean flag) {
      if (flag) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to move a Bouncy Beach Ball into the hotbar!");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
         return Unit.INSTANCE;
      }
   }

   public static final boolean matchesBeachBallTexture(ArmorStand armorStand) {
      String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
      return (str != null) && (str.contains("ewogICJ0aW1lc3RhbXAiIDogMTczNjQyNzQ4ODAwNCwKICAicHJvZmlsZUlkIiA6ICIzN2JhNjRkYzkxOTg0OGI4YjZhNDdiYTg0ZDgwNDM3MCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTb3lLb3NhIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJhZGY5ZDcxMzY3Y2Q2ZTUwNWZiNDhjYWFhNWFjZGNkZmYyYTA5ZjY2YzQ4OGRhZjA0ZDA0NWVlMGJmNTI4ZTEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ=="));
   }


   private static final Unit invokeAimAtThrowSpot() {
      INSTANCE.aimAtThrowSpot();
      return Unit.INSTANCE;
   }

   private ArmorStand findActiveBeachBall() {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, BeachBallMacroFeature.ArmorStandEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> BeachBallMacroFeature.matchesBeachBallTexture((ArmorStand) armorStand)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            ArmorStand armorStand2 = (ArmorStand)item;
            double horizDist = WorldUtils.horizontalDistance(armorStand2.position(), MinecraftAccessor.getPlayer().position());

            do {
               Object item2 = it.next();
               ArmorStand armorStand3 = (ArmorStand)item2;
               double horizDist2 = WorldUtils.horizontalDistance(armorStand3.position(), MinecraftAccessor.getPlayer().position());
               if (Double.compare(horizDist, horizDist2) > 0) {
                  item = item2;
                  horizDist = horizDist2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (ArmorStand)obj;
   }

   public static final class ArmorStandEntityPredicate implements Function1 {
      public static final BeachBallMacroFeature.ArmorStandEntityPredicate INSTANCE = new BeachBallMacroFeature.ArmorStandEntityPredicate();

      public final Boolean isArmorStand(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isArmorStand(obj);
      }
   }
}
