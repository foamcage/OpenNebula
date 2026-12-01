package zip.nebula.client.feature.rift.vampire;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.CameraType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class VampireSlayerAutoImpelFeature implements FeatureBase {
   public static final VampireSlayerAutoImpelFeature INSTANCE = new VampireSlayerAutoImpelFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "autoImpel", "getAutoImpel()Z", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "impelTypes", "getImpelTypes()[I", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "impelClickButton", "getImpelClickButton()I", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "thirdPersonDuringMania", "getThirdPersonDuringMania()Z", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "autoBreakKillerSpring", "getAutoBreakKillerSpring()Z", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "killerSpringReach", "getKillerSpringReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "autoEscapeMania", "getAutoEscapeMania()Z", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "encounterEsp", "getEncounterEsp()Z", 0),
         new PropertyReference1Impl(VampireSlayerAutoImpelFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0)
      };
   public static final SettingCategory vampireSlayerCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Vampire Slayer", null, 2, null);
   public static final ToggleSetting autoImpelSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Impel", null, null, null, 28, null);
   public static final OrderableMultiSelectSetting impelTypesDelegate;
   public static final DropdownSetting impelClickButtonDelegate;
   public static final ToggleSetting thirdPersonDuringManiaSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Third Person During Mania", null, null, null, 28, null
   );
   public static final ToggleSetting autoBreakKillerSpringSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Break Killer Spring", null, null, null, 28, null);
   public static final SliderSetting killerSpringReachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.8, "Killer Spring Reach", null, 1.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) VampireSlayerAutoImpelFeature::shouldAutoImpelDirect), null, 324, null
   );
   public static final ToggleSetting autoEscapeManiaSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Escape Mania", null, null, null, 28, null);
   public static final ToggleSetting encounterEspSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Vampire Encounter ESP", null, null, null, 28, null);
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.3, 2.0, 1, null, ((kotlin.jvm.functions.Function0) VampireSlayerAutoImpelFeature::shouldAutoImpelFast), null, 324, null
   );
   public static LivingEntity livingEntity;
   public static String label;
   public static ArmorStand armorStand;
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static int counter;
   public static boolean mania;
   public static boolean active;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   public static boolean currentActive;
   public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));
   public static final CooldownTimer primaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   public static Vec3 targetPosition;
   public static final ArrayDeque queue = new ArrayDeque();
   public static final Set ACTIVE_TRACKED_SET = new LinkedHashSet();
   public static final int[] ORDINAL_MAP = new int[4];
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static int activeCounter;
   public static Instant lastTriggeredAt;
   public static Instant activeLastTriggeredAt;
   public static BlockPos targetPos;
   public static VampireSlayerAutoImpelFeature.ImpelAction impelAction;
   public static VampireSlayerAutoImpelFeature.ImpelAction activeImpelAction;
   public static final CooldownTimer secondaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));
   public static final CooldownTimer cooldownTimer;
   public static int currentCounter;
   public static MacroBase statusTracker;
   public static Boolean flag;
   public static boolean primaryActive;
   public static CameraType cameraType;
   public static boolean secondaryActive;
   public static int primaryCounter;
   public static final InputController.CpsClicker currentImpelAction = new InputController.CpsClicker(10, 16);
   public static boolean enabled = true;
   public static boolean cachedActive;
   public static final Color GREEN_COLOR = ColorUtil.withAlpha(Color.GREEN, 40);
   public static final Color ACTIVE_GREEN_COLOR = ColorUtil.withAlpha(Color.GREEN, 150);

   void updateAutoImpel() {
      this.updateAutoImpelNext();
      if (this.isAutoImpel()) {
         RotationController.INSTANCE.stopIfRunning();
      }

      this.updateAutoImpelSafe();
      this.updateAutoImpelStep();
      impelAction = null;
      primaryActive = false;
      currentCounter = 0;
      targetPos = null;
   }

   public final boolean isCachedActive() {
      return cachedActive;
   }

   public static final boolean canManiaCandidate(boolean flag2, double doubleVal, VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate) {
      return !flag2 || maniaCandidate.getPlayerDistance() <= (Math.abs(maniaCandidate.getMacroScore()) <= Double.MAX_VALUE ? doubleVal : 3.0);
   }

   public static final VampireSlayerAutoImpelFeature.ManiaCandidate resolveManiaCandidate(Vec3 vec, Vec3 vec2, Function1 callback, BlockPos pos) {
      return INSTANCE.resolveManiaCandidateAlt(pos, vec, vec2, callback);
   }

   public static final boolean canEntry(Entry entry) {
      return CooldownTimer.hasElapsedWithDefaults((CooldownTimer)entry.getValue(), false, 1, null);
   }

   public final VampireSlayerAutoImpelFeature.Snapshot getSnapshot() {
      LivingEntity livingEntity2;
      if (livingEntity != null) {
         LivingEntity livingEntity3 = livingEntity;
         livingEntity2 = MobHeadTextureUtil.matchesEntityAlt(livingEntity3) && livingEntity3.getHealth() > 0.0F ? livingEntity3 : null;
      } else {
         livingEntity2 = null;
      }

      LivingEntity livingEntity4 = livingEntity2;
      livingEntity2 = livingEntity4;
      boolean matched = mania;
      boolean matched2 = active;
      boolean matched3 = currentActive;
      ArmorStand armorStand2;
      if (armorStand != null) {
         ArmorStand armorStand3 = armorStand;
         boolean matched4 = currentActive;
         boolean matched5 = active;
         boolean matched6 = mania;
         boolean matched7 = MobHeadTextureUtil.matchesEntityAlt(armorStand3);
         livingEntity2 = livingEntity4;
         matched = matched6;
         matched2 = matched5;
         matched3 = matched4;
         armorStand2 = matched7 ? armorStand3 : null;
      } else {
         armorStand2 = null;
      }

      Iterable iterable = TRACKED_SET;
      ArmorStand armorStand4 = armorStand2;
      boolean matched8 = matched3;
      boolean matched9 = matched2;
      boolean matched10 = matched;
      LivingEntity livingEntity5 = livingEntity2;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         RemotePlayer remotePlayer = (RemotePlayer)item;
         if (MobHeadTextureUtil.matchesEntityAlt(remotePlayer) && remotePlayer.getHealth() > 0.0F) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Vec3 vec = targetPosition;
      return new VampireSlayerAutoImpelFeature.Snapshot(livingEntity5, matched10, matched9, matched8, armorStand4, list2, vec);
   }

   boolean hasAutoImpel() {
      return livingEntity != null
         || label != null
         || cameraType != null
         || impelAction != null
         || activeImpelAction != null
         || secondaryActive
         || mania
         || active
         || currentActive;
   }

   void handleLivingEntity(LivingEntity livingEntity2, boolean flag2) {
      if (!flag2) {
         this.handleArmorStand(null);
      } else if (!(armorStand != null) || (!MobHeadTextureUtil.matchesEntityAlt(armorStand))) {
         AABB bounds = livingEntity2.getBoundingBox().inflate(10.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, VampireSlayerAutoImpelFeature.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> VampireSlayerAutoImpelFeature.canArmorStand((ArmorStand) armorStand))),
            ((kotlin.jvm.functions.Function1) armorStand -> VampireSlayerAutoImpelFeature.canLivingEntity(livingEntity2, (ArmorStand) armorStand))
         );
         Iterator it = sequence2.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               ArmorStand armorStand2 = (ArmorStand)item;
               float distance = armorStand2.distanceTo(MinecraftAccessor.getPlayer());

               do {
                  Object item2 = it.next();
                  ArmorStand armorStand3 = (ArmorStand)item2;
                  float distance2 = armorStand3.distanceTo(MinecraftAccessor.getPlayer());
                  if (Float.compare(distance, distance2) > 0) {
                     item = item2;
                     distance = distance2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         this.handleArmorStand((ArmorStand)obj);
      }
   }

   public static final boolean shouldAutoImpel() {
      return !INSTANCE.getAutoImpel();
   }

   boolean shouldAutoImpelNow() {
      return BloodfiendSlayerFeature.INSTANCE.isSlayerReadySecondary() && this.isAutoImpelNow();
   }

   BlockPos resolveBlockPos(Function1 callback) {
        return VampireSlayerAutoImpelTasks.resolveBlockPos(this, callback);
    }

   boolean getAutoImpel() {
      return (Boolean)autoImpelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   boolean matchesAutoImpel() {
      return !primaryActive
         || !mania
         || ACTIVE_TRACKED_SET.isEmpty()
         || ACTIVE_TRACKED_SET.contains(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()))
            && (!secondaryActive || !PathfindingEngine.INSTANCE.hasPathfindingEngine());
   }

   float resolveAutoImpel() {
      return impelAction == VampireSlayerAutoImpelFeature.ImpelAction.CLICK_UP ? -90.0F : 90.0F;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateAutoImpelDirect();
   }

   boolean getEncounterEsp() {
      return (Boolean)encounterEspSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   void handleCameraType(CameraType cameraType2) {
      if (MinecraftAccessor.getInstance().options.getCameraType() != cameraType2) {
         MinecraftAccessor.getInstance().options.setCameraType(cameraType2);
         MinecraftAccessor.getInstance()
            .gameRenderer
            .checkEntityPostEffect(cameraType2.isFirstPerson() ? MinecraftAccessor.getInstance().getCameraEntity() : null);
         MinecraftAccessor.getInstance().levelRenderer.sectionOcclusionGraph().invalidate();
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (StringsKt.contains(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString(), "You failed to complete an impel!", true)
         )
       {
         activeImpelAction = null;
         this.handleAutoImpel(true);
      }
   }


   void handleArmorStand(ArmorStand armorStand2) {
      if (!Objects.equals(armorStand != null ? armorStand.getId() : null, armorStand2 != null ? armorStand2.getId() : null)) {
         currentImpelAction.reset();
         enabled = true;
      }

      armorStand = armorStand2;
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if ((this.getEncounterEsp() || BloodfiendSlayerFeature.INSTANCE.isSlayerReady()) && this.isAutoImpelNow()) {
         for (BlockPos pos : ((Iterable<BlockPos>)(ACTIVE_TRACKED_SET))) {
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), GREEN_COLOR, ACTIVE_GREEN_COLOR, 0.0, false, false, 8, null);
         }

         if (targetPos != null) {
            BlockPos pos2 = targetPos;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(pos2),
               ColorUtil.withAlpha(Color.BLUE, 50),
               ColorUtil.withAlpha(Color.BLUE, 180),
               0.0,
               false,
               false,
               8,
               null
            );
         }

         if (this.getEncounterEsp()) {
            if (armorStand != null) {
               ArmorStand armorStand2 = armorStand;
               ArmorStand armorStand3 = MobHeadTextureUtil.matchesEntityAlt(armorStand2) ? armorStand2 : null;
               if (armorStand3 != null) {
                  ArmorStand armorStand4 = armorStand3;
                  Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(armorStand4, render3DEvent.getTickDelta());
                  AABB bounds = new AABB(vec.x - 0.5, vec.y + 1.75, vec.z - 0.5, vec.x + 0.5, vec.y + 2.75, vec.z + 0.5);
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     bounds,
                     ColorUtil.withAlpha(Color.GREEN, 90),
                     ColorUtil.withAlpha(Color.GREEN, 180),
                     0.0,
                     false,
                     false,
                     8,
                     null
                  );
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec.add(0.0, 2.0, 0.0), Color.GREEN, 0.0, false, 12, null);
               }
            }
         }
      }
   }

   void handleLivingEntity(LivingEntity livingEntity2) {
        VampireSlayerAutoImpelTasks.handleLivingEntity(this, livingEntity2);
    }

   public final boolean canHandlerCallback(Function1 callback) {
      if (!mania) {
         return false;
      } else {
         if (this.shouldAutoImpelNow()) {
            this.handlerCallback(true, callback);
         }

         return true;
      }
   }


   void updateAutoImpelNow() {
      if (cameraType != null) {
         CameraType cameraType2 = cameraType;
         this.handleCameraType(cameraType2);
         cameraType = null;
      }
   }



   LivingEntity resolveLivingEntity() {
      this.updateAutoImpelActive();
      if (!this.hasAutoImpelNow()) {
         if (this.hasAutoImpel()) {
            this.updateAutoImpelDirect();
         }

         return null;
      } else {
         LivingEntity livingEntity2 = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
         LivingEntity livingEntity3;
         if (livingEntity2 != null) {
            livingEntity3 = SlayerQuestTracker.INSTANCE.getRevenantHorror() == SlayerBossType.RiftstalkerBloodfiend
                  && MobHeadTextureUtil.matchesEntityAlt(livingEntity2)
                  && livingEntity2.getHealth() > 0.0F
               ? livingEntity2
               : null;
         } else {
            livingEntity3 = null;
         }

         LivingEntity livingEntity4 = livingEntity3;
         if (livingEntity4 == null) {
            if (this.hasAutoImpel()) {
               this.updateAutoImpelDirect();
            }

            return null;
         } else {
            if (livingEntity != livingEntity4) {
               this.updateAutoImpelDirect();
               livingEntity = livingEntity4;
            }

            this.handleLivingEntity(livingEntity4);
            this.updateAutoImpelInternal();
            this.updateAutoImpelFallback();
            return livingEntity4;
         }
      }
   }

   boolean matchesText(String str, String str2) {
      return (str != null) && (StringsKt.contains(str, str2, true));
   }

   void updateAutoImpelSafe() {
      switch (impelAction) {
         case JUMP:
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, flag, null, null, 111, null);
            break;
         case SNEAK:
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, flag, null, 95, null);
         case null, default:
            break;
      }

      flag = null;
   }

   public static boolean canAutoImpelFeature(VampireSlayerAutoImpelFeature autoImpelFeature, boolean flag2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag2 = false;
      }

      return autoImpelFeature.isAutoImpel(flag2);
   }

   boolean matchesImpelAction(VampireSlayerAutoImpelFeature.ImpelAction impelAction2) {
      return this.getAutoImpel() && impelAction2 != null && ArraysKt.contains(this.getImpelTypes(), impelAction2.ordinal());
   }

   public static final boolean canBlockPos(BlockPos pos) {
      return !ENTRIES_BY_KEY.containsKey(pos);
   }

   boolean hasAutoImpel(boolean flag2) {
      if (armorStand != null) {
         ArmorStand armorStand2 = armorStand;
         ArmorStand armorStand3 = MobHeadTextureUtil.matchesEntityAlt(armorStand2) ? armorStand2 : null;
         if (armorStand3 != null) {
            ArmorStand armorStand4 = armorStand3;
            if (this.getAutoBreakKillerSpring()
               && !flag2
               && MinecraftAccessor.getInstance().gui.screen() == null
               && MinecraftAccessor.getInstance().gui.overlay() == null) {
               Vec3 vec = this.collectPosition(armorStand4);
               if (!(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) > this.getKillerSpringReach().doubleValue())
                  && !(
                     Rotation.COMPANION
                           .getRotationSecondary()
                           .computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null))
                        >= 80.0F
                  )) {
                  this.updateAutoImpelFast();
                  return true;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   void updateAutoImpelDirect() {
      this.updateAutoImpelLocal();
      livingEntity = null;
      label = null;
      armorStand = null;
      TRACKED_SET.clear();
      counter = 0;
      mania = false;
      active = false;
      currentActive = false;
      targetPosition = null;
      queue.clear();
      ACTIVE_TRACKED_SET.clear();
      ENTRIES_BY_KEY.clear();
      activeCounter = 0;
      lastTriggeredAt = null;
      activeLastTriggeredAt = null;
      cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
   }

   @Subscribe
   public final void onSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
      this.updateAutoImpelDirect();
   }

   void updateAutoImpelFast() {
      zip.nebula.client.mixins.accessor.MinecraftAccessor instance = (zip.nebula.client.mixins.accessor.MinecraftAccessor)MinecraftAccessor.getInstance();
      boolean matched = instance.getMissTime() == 0;
      boolean matched2 = instance.nebulaClient$getRightClickDelay() <= 1;
      if (matched || matched2) {
         if (currentImpelAction.pollClickCount() != 0) {
            boolean matched3 = matched && matched2 ? enabled : matched;
            if (matched3) {
               InputController.INSTANCE.leftClick();
            } else {
               InputController.INSTANCE.rightClick();
            }

            enabled = !matched3;
         }
      }
   }

   void handlerCallback(boolean flag2, Function1 callback) {
        VampireSlayerAutoImpelTasks.handlerCallback(this, flag2, callback);
    }

   void updateAutoImpelCached() {
      this.updateAutoImpelNext();
      targetPos = null;
   }

   public final boolean computePosition(Vec3 vec, ArmorStand armorStand2, double doubleVal) {
      Vec3 vec2 = this.collectPosition(armorStand2);
      return vec.distanceToSqr(vec2) <= doubleVal * doubleVal
         && RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, null, 124, null).getType() == Type.MISS;
   }

   public static final boolean shouldAutoImpelSafe() {
      return !INSTANCE.getAutoImpel();
   }

   void updateAutoImpelActive() {
      Instant instant = System.INSTANCE.now();
      if (lastTriggeredAt == null) {
         final kotlin.jvm.functions.Function1 captured2 = greenBurst -> VampireSlayerAutoImpelFeature.canInstant(instant, (VampireSlayerAutoImpelFeature.GreenBurst) greenBurst);
         queue.removeIf(((java.util.function.Predicate) arg -> VampireSlayerAutoImpelFeature.dispatchHandlerCallback(captured2, arg)));
      }

      final kotlin.jvm.functions.Function1 captured3 = entry -> VampireSlayerAutoImpelFeature.canEntry((java.util.Map.Entry) entry);
      ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> VampireSlayerAutoImpelFeature.dispatchHandlerCallbackNow(captured3, arg)));
      if (activeImpelAction != null && CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutTimer, false, 1, null)) {
         activeImpelAction = null;
         cooldownTimer.reset();
      }
   }

   void updateAutoImpelNext() {
      if (secondaryActive) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      secondaryActive = false;
   }

   void handleAutoImpel(boolean flag2) {
      if (flag2 && this.isAutoImpel()) {
         RotationController.INSTANCE.stopIfRunning();
      }

      this.updateAutoImpelSafe();
      impelAction = null;
      primaryActive = false;
      currentCounter = 0;
      cooldownTimer.reset();
      this.updateAutoImpelStep();
   }


   @Subscribe(
      priority = -30
   )
   public final void onStart(ClientTickEvent.Start start) {
      switch (impelAction) {
         case JUMP:
            if (currentCounter > 0) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (!(player != null) || (!player.onGround())) {
                  currentCounter = 5;
               }
            }

            boolean matched = currentCounter == 0;
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, matched, null, null, 111, null);
            if (matched && mania && secondaryActive && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, false, 63, null);
               LocalPlayer player2 = MinecraftAccessor.getPlayer();
               if (player2 != null) {
                  player2.setSprinting(false);
               }
            }
            break;
         case SNEAK:
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
         case null, default:
            break;
      }
   }

   public static final boolean shouldAutoImpelDirect() {
      return !INSTANCE.getAutoBreakKillerSpring();
   }

   void updateAutoImpelFallback() {
        VampireSlayerAutoImpelTasks.updateAutoImpelFallback(this);
    }

   public static final boolean shouldAutoImpelFast() {
      return !INSTANCE.getAutoImpel();
   }

   @Subscribe
   public final void onEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
      this.updateAutoImpelDirect();
   }

   @Subscribe(
      priority = -25
   )
   public final void onStartAlt(ClientTickEvent.Start start) {
        VampireSlayerAutoImpelTasks.onStartAlt(this, start);
    }

   Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   Number getKillerSpringReach() {
      return (Number)killerSpringReachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   void updateAutoImpelInternal() {
      if ((!BloodfiendSlayerFeature.INSTANCE.isSlayerReady() || this.shouldAutoImpelNow()) && this.getThirdPersonDuringMania() && mania) {
         if (cameraType == null) {
            cameraType = MinecraftAccessor.getInstance().options.getCameraType();
         }

         this.handleCameraType(CameraType.THIRD_PERSON_BACK);
      } else {
         this.updateAutoImpelNow();
      }
   }

   @Subscribe
   public final void onInternalVariant(PlayerInteractionEvent.InternalVariant internalVariant) {
      this.updateAutoImpelDirect();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return vampireSlayerCategory;
   }

   public final void updateAutoImpelLocal() {
      int idx = primaryCounter++;
      this.updateAutoImpel();
      activeImpelAction = null;
      this.updateAutoImpelNow();
      currentImpelAction.reset();
      enabled = true;
      cachedActive = false;
   }


   public static final boolean canLivingEntity(LivingEntity livingEntity2, ArmorStand armorStand2) {
      return WorldUtils.horizontalDistance(armorStand2.position(), livingEntity2.position()) < 10.0;
   }








   public static final void updateAutoImpelHelper() {
      INSTANCE.handleAutoImpel(true);
   }

   boolean isAutoImpel(boolean flag2) {
        return VampireSlayerAutoImpelTasks.isAutoImpel(this, flag2);
    }



   @Subscribe
   public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.VAMPIRE_IMPEL && pauseChanged.getMacro() == statusTracker) {
         statusTracker = null;
         this.handleAutoImpel(true);
      }
   }

   VampireSlayerAutoImpelFeature.ImpelAction matchesClickUp(String str) {
      return StringsKt.contains(str, "Click Up", true)
         ? VampireSlayerAutoImpelFeature.ImpelAction.CLICK_UP
         : (
            StringsKt.contains(str, "Click Down", true)
               ? VampireSlayerAutoImpelFeature.ImpelAction.CLICK_DOWN
               : (
                  StringsKt.contains(str, "Sneak", true)
                     ? VampireSlayerAutoImpelFeature.ImpelAction.SNEAK
                     : (StringsKt.contains(str, "Jump", true) ? VampireSlayerAutoImpelFeature.ImpelAction.JUMP : null)
               )
         );
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      if (packet instanceof ClientboundSoundPacket) {
         ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket)packet : null);
         if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            Vec3 vec = new Vec3(clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ());
            String registeredName = clientboundSoundPacket.getSound().getRegisteredName();
            if (mania && vec.distanceTo(livingEntity2.position()) <= 2.0) {
               if (Objects.equals(registeredName, "minecraft:entity.elder_guardian.curse")) {
                  int idx = activeCounter++;
                  if (activeCounter == 1) {
                     Instant instant = System.INSTANCE.now();
                     lastTriggeredAt = instant;
                     activeLastTriggeredAt = KotlinStdlib.instantPlus(instant, DurationKt.toDuration(3250, DurationUnit.MILLISECONDS));
                     this.updateAutoImpelCached();
                  }
               } else if (Objects.equals(registeredName, "minecraft:entity.blaze.hurt")) {
                  activeCounter = 0;
               }
            }

            if (currentActive && targetPosition == null && Objects.equals(registeredName, "minecraft:block.lever.click")) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               targetPosition = player != null ? player.position() : null;
            }
         }
      }
   }

   boolean getAutoEscapeMania() {
      return (Boolean)autoEscapeManiaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   int getImpelClickButton() {
      return ((Number)impelClickButtonDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   static {
FeatureBase featureBase = INSTANCE;
      int[] idxs = new int[]{0, 1, 2, 3};
      String[] strs = new String[]{"Click Up", "Click Down", "Sneak", "Jump"};
      impelTypesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase, idxs, "Auto Impel Types", null, strs, null, ((kotlin.jvm.functions.Function0) VampireSlayerAutoImpelFeature::shouldAutoImpel), null, 84, null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Right Click", "Left Click"};
      impelClickButtonDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Impel Click Button", null, strs2, ((kotlin.jvm.functions.Function0) VampireSlayerAutoImpelFeature::shouldAutoImpelSafe), null, 36, null);
      CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
      cooldownTimer = cooldownTimer2;
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final Unit handleBlockPos(int idx, BlockPos pos, Function1 callback, String str) {
      if (idx == primaryCounter && Objects.equals(targetPos, pos)) {
         secondaryActive = false;
         if (callback == null) {
            Map map = ENTRIES_BY_KEY;
            CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
            map.put(pos, cooldownTimer2);
         }

         targetPos = null;
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   void updateAutoImpelStep() {
      if (statusTracker != null) {
         MacroBase macroBase = statusTracker;
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase) {
            macroBase.unpause(MacroInterruptType.VAMPIRE_IMPEL);
         }

         statusTracker = null;
      }
   }

   @Subscribe
   public final void onChanged(BlockUpdateEvent.Changed changed) {
      if (mania) {
         if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            if (Objects.equals(changed.getNewState().getBlock(), Blocks.DYED_TERRACOTTA.green())) {
               if (!(WorldUtils.horizontalDistance(WorldUtils.topCenterOf(changed.getPos()), livingEntity2.position()) > 14.0)) {
                  Instant instant;
                  VampireSlayerAutoImpelFeature.GreenBurst greenBurst;
                  label35: {
                     instant = System.INSTANCE.now();
                     greenBurst = (VampireSlayerAutoImpelFeature.GreenBurst)queue.lastOrNull();
                     if (greenBurst != null) {
                        VampireSlayerAutoImpelFeature.GreenBurst greenBurst2 = greenBurst;
                        greenBurst = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, greenBurst2.getLastChangeAt()), DurationKt.toDuration(50, DurationUnit.MILLISECONDS))
                              <= 0
                           ? greenBurst2
                           : null;
                        if (greenBurst != null) {
                           break label35;
                        }
                     }

                     VampireSlayerAutoImpelFeature.GreenBurst greenBurst3 = new VampireSlayerAutoImpelFeature.GreenBurst(instant);
                     ArrayDeque arrayDeque = queue;
                     arrayDeque.addLast(greenBurst3);
                     greenBurst = greenBurst3;
                  }

                  VampireSlayerAutoImpelFeature.GreenBurst greenBurst4 = greenBurst;
                  greenBurst4.getBlocks().add(changed.getPos().immutable());
                  greenBurst4.setLastChangeAt(instant);
               }
            }
         }
      }
   }

   public static final boolean canArmorStand(ArmorStand armorStand2, Entity entity) {
      return entity != armorStand2 && EntitySelector.CAN_BE_PICKED.test(entity);
   }

   public static boolean canAutoImpelFeature(VampireSlayerAutoImpelFeature autoImpelFeature, Vec3 vec, ArmorStand armorStand2, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 2.8;
      }

      return autoImpelFeature.computePosition(vec, armorStand2, doubleVal);
   }

   @Subscribe
   public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      if (this.isAutoImpelNow() && impelAction == null && activeImpelAction == null && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         VampireSlayerAutoImpelFeature.ImpelAction impelAction2 = this.matchesClickUp(NebulaRuntime.parseTextSecondary(subTitle.getText().getString()));
         if (impelAction2 != null) {
            VampireSlayerAutoImpelFeature.ImpelAction impelAction3 = impelAction2;
            activeImpelAction = impelAction3;
            secondaryTimeoutTimer.reset();
         }
      }
   }

   public final boolean shouldIchor() {
      return this.matchesText(label, "ICHOR");
   }

   boolean hasAutoImpelNow(boolean flag2) {
      if (VampireSlayerFeature.INSTANCE.isCurrentActive()) {
         return !flag2;
      } else if (impelAction != null) {
         if (primaryActive) {
            if (!this.shouldAutoImpelNow()) {
               this.handleAutoImpel(true);
               return true;
            }
         } else if (!this.matchesImpelAction(impelAction)) {
            this.handleAutoImpel(true);
            return true;
         }

         this.updateAutoImpelPass();
         return true;
      } else if (flag2) {
         if (!this.shouldAutoImpelNow()) {
            this.updateAutoImpelCached();
            return false;
         } else {
            return (activeImpelAction != null) && (this.isAutoImpel(true));
         }
      } else if (this.matchesImpelAction(activeImpelAction)) {
         return (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) && (canAutoImpelFeature(this, false, 1, null));
      } else {
         boolean hasState = MacroLifecycleManager.INSTANCE.hasState();
         if (this.getAutoEscapeMania()
            && mania
            && !hasState
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getInstance().gui.overlay() == null) {
            handleAutoImpelFeature(this, false, null, 3, null);
            return false;
         } else {
            this.updateAutoImpelCached();
            return this.hasAutoImpel(hasState);
         }
      }
   }

   @Subscribe(
      priority = 1
   )
   public final void onStartExtra(ClientTickEvent.Start start) {
      cachedActive = false;
      if (this.resolveLivingEntity() != null) {
         cachedActive = this.hasAutoImpelNow(BloodfiendSlayerFeature.INSTANCE.isSlayerReady());
      }
   }

   int[] getImpelTypes() {
      return (int[])impelTypesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   void updateAutoImpelPass() {
        VampireSlayerAutoImpelTasks.updateAutoImpelPass(this);
    }

   VampireSlayerAutoImpelFeature.ManiaCandidate resolveManiaCandidateAlt(BlockPos pos, Vec3 vec, Vec3 vec2, Function1 callback) {
      Vec3 vec3 = WorldUtils.topCenterOf(pos);
      int idx = 0;

      for (int i = -2; i < 3; i++) {
         for (int j = -2; j < 3; j++) {
            if ((i != 0 || j != 0) && ACTIVE_TRACKED_SET.contains(pos.offset(i, 0, j))) {
               idx++;
            }
         }
      }

      return new VampireSlayerAutoImpelFeature.ManiaCandidate(
         pos,
         PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos).size(),
         idx,
         Math.abs(vec3.y - vec.y),
         vec.distanceTo(vec3),
         WorldUtils.horizontalDistance(vec3, vec2),
         callback != null ? ((Number)callback.invoke(vec3)).doubleValue() : Double.POSITIVE_INFINITY
      );
   }

   public static void handleAutoImpelFeature(VampireSlayerAutoImpelFeature autoImpelFeature, boolean flag2, Function1 callback, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag2 = false;
      }

      if ((idx & 2) != 0) {
         callback = null;
      }

      autoImpelFeature.handlerCallback(flag2, callback);
   }

   public static final void handleBlockPos(int idx, BlockPos pos) {
      if (idx == primaryCounter && Objects.equals(targetPos, pos)) {
         secondaryActive = false;
      }
   }

   boolean isAutoImpel() {
      return impelAction == VampireSlayerAutoImpelFeature.ImpelAction.CLICK_UP || impelAction == VampireSlayerAutoImpelFeature.ImpelAction.CLICK_DOWN;
   }

   public static final boolean canInstant(Instant instant, VampireSlayerAutoImpelFeature.GreenBurst greenBurst) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, greenBurst.getLastChangeAt()), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
         > 0;
   }

   public final void updateAutoImpelDetail() {
      if (armorStand != null) {
         ArmorStand armorStand2 = armorStand;
         ArmorStand armorStand3 = MobHeadTextureUtil.matchesEntityAlt(armorStand2) ? armorStand2 : null;
         if (armorStand3 != null) {
            ArmorStand armorStand4 = armorStand3;
            Vec3 vec = this.collectPosition(armorStand4);
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            Vec3 vec2 = eyePosition.add(Rotation.COMPANION.getRotationSecondary().getPosition().scale(2.8));
            AABB bounds = new AABB(vec.x - 0.5, vec.y - 0.5, vec.z - 0.5, vec.x + 0.5, vec.y + 0.5, vec.z + 0.5);
            Vec3 vec3 = (Vec3)bounds.clip(eyePosition, vec2).orElse(null);
            if (vec3 == null) {
               return;
            }

            Vec3 vec4 = vec3;
            if (RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec4, false, false, false, false, null, 124, null).getType() != Type.MISS) {
               return;
            }

            if (RaycastUtil.INSTANCE.raycastEntity(eyePosition, vec4, ((java.util.function.Predicate) entity -> VampireSlayerAutoImpelFeature.canArmorStand(armorStand4, (Entity) entity))) != null) {
               return;
            }

            this.updateAutoImpelFast();
            return;
         }
      }
   }

   public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static void handleAutoImpelFeature(VampireSlayerAutoImpelFeature autoImpelFeature, boolean flag2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag2 = false;
      }

      autoImpelFeature.handleAutoImpel(flag2);
   }

   public final Vec3 collectPosition(ArmorStand armorStand2) {
      return armorStand2.position().add(0.0, 2.0, 0.0);
   }

   boolean getThirdPersonDuringMania() {
      return (Boolean)thirdPersonDuringManiaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   long resolveAutoImpelNow() {
      long val;
      if (activeLastTriggeredAt != null) {
         Instant instant = activeLastTriggeredAt;
         val = KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.durationMinus(KotlinStdlib.instantMinus(instant, System.INSTANCE.now()), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            ));
      } else {
         val = KotlinStdlib.durationZero();
      }

      return val;
   }

   void updateAutoImpelCore() {
      if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
         if (!primaryActive && this.getImpelClickButton() != 0) {
            InputController.INSTANCE.leftClick();
         } else {
            InputController.INSTANCE.rightClick();
         }

         currentCounter = 1;
      }
   }

   boolean getAutoBreakKillerSpring() {
      return (Boolean)autoBreakKillerSpringSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean canArmorStand(ArmorStand armorStand2) {
      return Objects.equals(
         MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null),
         "ewogICJ0aW1lc3RhbXAiIDogMTcxOTU5NDQxNjY5NywKICAicHJvZmlsZUlkIiA6ICJjY2MxNGM2ZDUwMDE0MjBmYmMxYjkyMTM2Y2JmOWU4MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJXaGlybGluZ0F0b2w5NDQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzdmN2E3YmM4YWM4NmYyM2NhN2JmOThhZmViNzY5NjAyMjdlMTgzMmZlMjA5YTMwMjZmNmNlYjhiZGU3NGY1NCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
      );
   }

   public static final boolean canRemotePlayer(RemotePlayer remotePlayer) {
      return !MobHeadTextureUtil.matchesEntityAlt(remotePlayer) || remotePlayer.getHealth() <= 0.0F;
   }


   public static final boolean matchesVisitedSet(boolean flag2, HashSet set, LocalPlayer player, Vec3 vec) {
      return !flag2 && !set.contains(BlockPos.asLong((int)Math.floor(player.getX()), 0, (int)Math.floor(player.getZ())))
         || set.contains(BlockPos.asLong((int)Math.floor(vec.x), 0, (int)Math.floor(vec.z)));
   }

   int resolveAutoImpel(int idx) {
      return (!(4 <= idx) || (idx >= 158)) ? -1 : (idx <= 20 ? 0 : (idx <= 53 ? 1 : (idx <= 98 ? 2 : 3)));
   }

   public static final boolean dispatchHandlerCallbackSafe(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final boolean hasAutoImpelNow() {
      return MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
   }

   boolean isAutoImpelNow() {
      if (this.hasAutoImpelNow()) {
         boolean matched;
         if (livingEntity == null) {
            matched = false;
         } else {
            LivingEntity livingEntity2 = livingEntity;
            matched = MobHeadTextureUtil.matchesEntityAlt(livingEntity2) && livingEntity2.getHealth() > 0.0F;
         }

         if (matched) {
            return true;
         }
      }

      return false;
   }

   public static enum ImpelAction {
      CLICK_UP,
      CLICK_DOWN,
      SNEAK,
      JUMP;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class ManiaRoute {
      public final VampireSlayerAutoImpelFeature.ManiaCandidate candidate;
      public final double length;
      public final double ascent;
      public final boolean climbable;
      public final double unsafeLength;

      public ManiaRoute(VampireSlayerAutoImpelFeature.ManiaCandidate candidate2, double length2, double ascent2, boolean climbable2, double unsafeLength2) {
         this.candidate = candidate2;
         this.length = length2;
         this.ascent = ascent2;
         this.climbable = climbable2;
         this.unsafeLength = unsafeLength2;
      }

      public final VampireSlayerAutoImpelFeature.ManiaCandidate getCandidate() {
         return this.candidate;
      }

      public final double getLength() {
         return this.length;
      }

      public final double getAscent() {
         return this.ascent;
      }

      public final boolean isClimbable() {
         return this.climbable;
      }

      public final double getUnsafeLength() {
         return this.unsafeLength;
      }

      public final boolean isManiaRoute() {
         return !this.climbable && this.ascent == 0.0;
      }

      @Override
      public String toString() {
         double unsafeLength2 = this.unsafeLength;
         boolean climbable2 = this.climbable;
         double ascent2 = this.ascent;
         double length2 = this.length;
         VampireSlayerAutoImpelFeature.ManiaCandidate candidate2 = this.candidate;
         return "ManiaRoute(candidate=" + candidate2 + ", length=" + length2 + ", ascent=" + ascent2 + ", climbable=" + climbable2 + ", unsafeLength=" + unsafeLength2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.candidate.hashCode();
         idx = idx * 31 + Double.hashCode(this.length);
         idx = idx * 31 + Double.hashCode(this.ascent);
         idx = idx * 31 + Boolean.hashCode(this.climbable);
         return idx * 31 + Double.hashCode(this.unsafeLength);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VampireSlayerAutoImpelFeature.ManiaRoute)) {
            return false;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute = (VampireSlayerAutoImpelFeature.ManiaRoute)other;
            if (!Objects.equals(this.candidate, maniaRoute.candidate)) {
               return false;
            } else if (Double.compare(this.length, maniaRoute.length) != 0) {
               return false;
            } else if (Double.compare(this.ascent, maniaRoute.ascent) != 0) {
               return false;
            } else {
               return !(this.climbable != maniaRoute.climbable) && (Double.compare(this.unsafeLength, maniaRoute.unsafeLength) == 0);
            }
         }
      }
   }

   public static final class EntryComparator implements Comparator {
      public final boolean active;
      public final boolean currentActive;

      public EntryComparator(boolean active2, boolean currentActive2) {
         this.active = active2;
         this.currentActive = currentActive2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate = (VampireSlayerAutoImpelFeature.ManiaCandidate)obj;
         Comparable comparable = this.active && this.currentActive ? maniaCandidate.getMacroScore() : 0.0;
         maniaCandidate = (VampireSlayerAutoImpelFeature.ManiaCandidate)obj2;
         Comparable comparable2 = comparable;
         return ComparisonsKt.compareValues(comparable2, this.active && this.currentActive ? maniaCandidate.getMacroScore() : 0.0);
      }
   }


   public static final class ManiaCandidate {
      public final BlockPos pos;
      public final int voidExposure;
      public final int safeCoverage;
      public final double heightDifference;
      public final double playerDistance;
      public final double bossDistance;
      public final double macroScore;

      public final double getHeightDifference() {
         return this.heightDifference;
      }

      public final double getBossDistance() {
         return this.bossDistance;
      }

      public final BlockPos getPos() {
         return this.pos;
      }

      public final int getVoidExposure() {
         return this.voidExposure;
      }

      public ManiaCandidate(BlockPos pos2, int voidExposure2, int safeCoverage2, double heightDifference2, double playerDistance2, double bossDistance2, double macroScore2) {
         this.pos = pos2;
         this.voidExposure = voidExposure2;
         this.safeCoverage = safeCoverage2;
         this.heightDifference = heightDifference2;
         this.playerDistance = playerDistance2;
         this.bossDistance = bossDistance2;
         this.macroScore = macroScore2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VampireSlayerAutoImpelFeature.ManiaCandidate)) {
            return false;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate = (VampireSlayerAutoImpelFeature.ManiaCandidate)other;
            if (!Objects.equals(this.pos, maniaCandidate.pos)) {
               return false;
            } else if (this.voidExposure != maniaCandidate.voidExposure) {
               return false;
            } else if (this.safeCoverage != maniaCandidate.safeCoverage) {
               return false;
            } else if (Double.compare(this.heightDifference, maniaCandidate.heightDifference) != 0) {
               return false;
            } else if (Double.compare(this.playerDistance, maniaCandidate.playerDistance) != 0) {
               return false;
            } else {
               return !(Double.compare(this.bossDistance, maniaCandidate.bossDistance) != 0) && (Double.compare(this.macroScore, maniaCandidate.macroScore) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double macroScore2 = this.macroScore;
         double bossDistance2 = this.bossDistance;
         double playerDistance2 = this.playerDistance;
         double heightDifference2 = this.heightDifference;
         int safeCoverage2 = this.safeCoverage;
         int voidExposure2 = this.voidExposure;
         BlockPos pos2 = this.pos;
         return "ManiaCandidate(pos="
            + pos2
            + ", voidExposure="
            + voidExposure2
            + ", safeCoverage="
            + safeCoverage2
            + ", heightDifference="
            + heightDifference2
            + ", playerDistance="
            + playerDistance2
            + ", bossDistance="
            + bossDistance2
            + ", macroScore="
            + macroScore2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pos.hashCode();
         idx = idx * 31 + Integer.hashCode(this.voidExposure);
         idx = idx * 31 + Integer.hashCode(this.safeCoverage);
         idx = idx * 31 + Double.hashCode(this.heightDifference);
         idx = idx * 31 + Double.hashCode(this.playerDistance);
         idx = idx * 31 + Double.hashCode(this.bossDistance);
         return idx * 31 + Double.hashCode(this.macroScore);
      }

      public final double getMacroScore() {
         return this.macroScore;
      }

      public final int getSafeCoverage() {
         return this.safeCoverage;
      }

      public final double getPlayerDistance() {
         return this.playerDistance;
      }
   }


   public static final class Snapshot {
      public final LivingEntity boss;
      public final boolean inMania;
      public final boolean inSpectral;
      public final boolean inStonewrath;
      public final ArmorStand killerSpring;
      public final List clotgoyles;
      public final Vec3 stonewrathLandingArea;

      public final List getClotgoyles() {
         return this.clotgoyles;
      }

      public final boolean isInStonewrath() {
         return this.inStonewrath;
      }

      public final boolean isInSpectral() {
         return this.inSpectral;
      }

      public final Vec3 getStonewrathLandingArea() {
         return this.stonewrathLandingArea;
      }

      public final LivingEntity getBoss() {
         return this.boss;
      }

      public Snapshot(LivingEntity boss2, boolean inMania2, boolean inSpectral2, boolean inStonewrath2, ArmorStand killerSpring2, List clotgoyles2, Vec3 stonewrathLandingArea2) {
         this.boss = boss2;
         this.inMania = inMania2;
         this.inSpectral = inSpectral2;
         this.inStonewrath = inStonewrath2;
         this.killerSpring = killerSpring2;
         this.clotgoyles = clotgoyles2;
         this.stonewrathLandingArea = stonewrathLandingArea2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VampireSlayerAutoImpelFeature.Snapshot)) {
            return false;
         } else {
            VampireSlayerAutoImpelFeature.Snapshot snapshot = (VampireSlayerAutoImpelFeature.Snapshot)other;
            if (!Objects.equals(this.boss, snapshot.boss)) {
               return false;
            } else if (this.inMania != snapshot.inMania) {
               return false;
            } else if (this.inSpectral != snapshot.inSpectral) {
               return false;
            } else if (this.inStonewrath != snapshot.inStonewrath) {
               return false;
            } else if (!Objects.equals(this.killerSpring, snapshot.killerSpring)) {
               return false;
            } else {
               return (Objects.equals(this.clotgoyles, snapshot.clotgoyles)) && (Objects.equals(this.stonewrathLandingArea, snapshot.stonewrathLandingArea));
            }
         }
      }

      @Override
      public String toString() {
         Vec3 stonewrathLandingArea2 = this.stonewrathLandingArea;
         List clotgoyles2 = this.clotgoyles;
         ArmorStand killerSpring2 = this.killerSpring;
         boolean inStonewrath2 = this.inStonewrath;
         boolean inSpectral2 = this.inSpectral;
         boolean inMania2 = this.inMania;
         LivingEntity boss2 = this.boss;
         return "Snapshot(boss="
            + boss2
            + ", inMania="
            + inMania2
            + ", inSpectral="
            + inSpectral2
            + ", inStonewrath="
            + inStonewrath2
            + ", killerSpring="
            + killerSpring2
            + ", clotgoyles="
            + clotgoyles2
            + ", stonewrathLandingArea="
            + stonewrathLandingArea2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.boss == null ? 0 : this.boss.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.inMania);
         idx = idx * 31 + Boolean.hashCode(this.inSpectral);
         idx = idx * 31 + Boolean.hashCode(this.inStonewrath);
         idx = idx * 31 + (this.killerSpring == null ? 0 : this.killerSpring.hashCode());
         idx = idx * 31 + this.clotgoyles.hashCode();
         return idx * 31 + (this.stonewrathLandingArea == null ? 0 : this.stonewrathLandingArea.hashCode());
      }

      public final ArmorStand getKillerSpring() {
         return this.killerSpring;
      }

      public final boolean isInMania() {
         return this.inMania;
      }
   }








   public static final class CanWalkOnRef extends FunctionReferenceImpl implements Function1 {
      public static final VampireSlayerAutoImpelFeature.CanWalkOnRef INSTANCE = new VampireSlayerAutoImpelFeature.CanWalkOnRef();

      public CanWalkOnRef() {
         super(1, PlayerSpatialUtil.class, "canWalkOn", "canWalkOn(Lnet/minecraft/core/BlockPos;)Z", 1);
      }

      public final Boolean canBlockPos(BlockPos pos) {
         return PlayerSpatialUtil.isStandableBlock(pos);
      }

      @Override
      public Object invoke(Object obj) {
         return this.canBlockPos((BlockPos)obj);
      }
   }

   public static final class GreenBurst {
      public final Instant startedAt;
      public Instant lastChangeAt;
      public final Set blocks;

      public final Instant getLastChangeAt() {
         return this.lastChangeAt;
      }

      public final Set getBlocks() {
         return this.blocks;
      }

      public final void setLastChangeAt(Instant lastChangeAt2) {
         this.lastChangeAt = lastChangeAt2;
      }

      public GreenBurst(Instant startedAt2, Instant lastChangeAt2, Set blocks2) {
         this.startedAt = startedAt2;
         this.lastChangeAt = lastChangeAt2;
         this.blocks = blocks2;
      }

      public GreenBurst(Instant instant, Instant instant2, Set set, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            instant2 = instant;
         }

         if ((idx & 4) != 0) {
            set = new LinkedHashSet();
         }

         this(instant, instant2, set);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VampireSlayerAutoImpelFeature.GreenBurst)) {
            return false;
         } else {
            VampireSlayerAutoImpelFeature.GreenBurst greenBurst = (VampireSlayerAutoImpelFeature.GreenBurst)other;
            if (!Objects.equals(this.startedAt, greenBurst.startedAt)) {
               return false;
            } else {
               return (Objects.equals(this.lastChangeAt, greenBurst.lastChangeAt)) && (Objects.equals(this.blocks, greenBurst.blocks));
            }
         }
      }

      @Override
      public String toString() {
         Set blocks2 = this.blocks;
         Instant lastChangeAt2 = this.lastChangeAt;
         Instant startedAt2 = this.startedAt;
         return "GreenBurst(startedAt=" + startedAt2 + ", lastChangeAt=" + lastChangeAt2 + ", blocks=" + blocks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.startedAt.hashCode();
         idx = idx * 31 + this.lastChangeAt.hashCode();
         return idx * 31 + this.blocks.hashCode();
      }

      public final Instant getStartedAt() {
         return this.startedAt;
      }
   
      public GreenBurst(kotlin.time.Instant instant) {
         this(instant, (kotlin.time.Instant) null, (java.util.Set) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public static final class ArmorStandFilter implements Function1 {
      public static final VampireSlayerAutoImpelFeature.ArmorStandFilter INSTANCE = new VampireSlayerAutoImpelFeature.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }



   public static final class RemotePlayerFilter implements Function1 {
      public static final VampireSlayerAutoImpelFeature.RemotePlayerFilter INSTANCE = new VampireSlayerAutoImpelFeature.RemotePlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   

}
