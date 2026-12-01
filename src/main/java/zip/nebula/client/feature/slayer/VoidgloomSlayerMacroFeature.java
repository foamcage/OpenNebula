package zip.nebula.client.feature.slayer;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.voidgloom.SlayerVoidgloomLaserTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomBoss;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomGlyphCloakPlanner;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomGlyphController;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomNukekubiTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomSightTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomSoulcryPlanner;
public final class VoidgloomSlayerMacroFeature extends AbstractSlayerMacro implements FeatureBase {
   public static final VoidgloomSlayerMacroFeature INSTANCE = new VoidgloomSlayerMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory voidgloomSlayerMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Voidgloom Slayer Macro", null, 2, null);
   public static final boolean enabled = true;
   public static final List items;
   public static final List secondaryItems;
   public static final String[] stateTokens;
   public static final DropdownSetting returnRouteSelectorDelegate;
   public static final ToggleSetting voidSepultureWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), false, "Void Sepulture Warp Unlocked", null, ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldStateTokens), null, 20, null
   );
   public static final ToggleSetting useSummonsSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), true, "Use Summons", "Whether to use summons in the boss fight.", ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyAlt), null, 16, null
   );
   public static final DropdownSetting hitPhaseModeDelegate;
   public static final DropdownSetting terminatorClicksDelegate;
   public static final ToggleSetting keepCloserDistanceSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Keep Closer Distance",
      "Stays near the boss: no walking back to 9 blocks in shields, and the lasers are dodged nearer the boss. For players who can take its damage.",
      ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyExtra),
      null,
      16,
      null
   );
   public static final DropdownSetting beaconModeDelegate;
   public static final SliderSetting lowHealthBeaconSkipPercentSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      10.0,
      "Low Health Beacon Skip",
      "Below this boss HP%, keep attacking and only go for a beacon when its fuse is about to run out.",
      0.0,
      100.0,
      0,
      null,
      ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadySecondary),
      null,
      320,
      null
   );
   public static final ToggleSetting prioritizeBeaconOverPhaseSkipSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Prioritize Beacon over Phase Skip",
      "Go for beacons during the phase skip window (boss mounted, before its lasers) instead of waiting for it to end.",
      ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyFallback),
      null,
      16,
      null
   );
   public static final ToggleSetting lookAtNukekubiHeadsSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Look at Nukekubi Heads",
      "Clears your boss's Nukekubi heads by looking at them: early in each laser phase, and in other phases once 2 are alive or one has lived for 5 seconds.",
      ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReady),
      null,
      16,
      null
   );
   public static final ToggleSetting useRagnarockSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Use Ragnarock",
      "Casts the Ragnarock Axe at the start of a laser phase, so its Strength buff lasts through the damage phase after it.",
      ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyPending),
      null,
      16,
      null
   );
   public static String TEXT = "";
   public static boolean active;

   public static final boolean shouldMacroReady() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   @Override
   public double getBossEngagementDistance() {
      Double value = this.resolveAmount();
      return value != null ? value : super.getBossEngagementDistance();
   }

   @Override
   public boolean allowsEarlyAbilityUse() {
      return false;
   }

   @Override
   public boolean canEngageSlayerCombat() {
      return !(!WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning() && !VoidgloomGlyphController.INSTANCE.isGlyphReady()) && (super.canEngageSlayerCombat());
   }

   public final boolean getLookAtNukekubiHeads() {
      return (Boolean)lookAtNukekubiHeadsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final int getTerminatorClicks() {
      return ((Number)terminatorClicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean shouldMacroReadySecondary() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   public boolean canHandleEnderMan(EnderMan enderMan) {
      boolean flag;
      label49: {
         CombatPreset combatPreset = this.resolveActiveSlayerRoute();
         if (combatPreset != null) {
            Predicate additionalFilter = combatPreset.getAdditionalFilter();
            if (additionalFilter != null) {
               flag = additionalFilter.test(enderMan);
               break label49;
            }
         }

         flag = false;
      }

      if (flag) {
         Iterable iterable = secondaryItems;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(enderMan.position())) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean shouldMacroReadyAlt() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   public static final boolean shouldMacroReadyFallback() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   public static final boolean shouldMacroReadyExtra() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   @Override
   public List getEventSubscribers() {
      return items;
   }

   @Override
   public void onFullPause() {
      super.onFullPause();
      VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa1bf0} ({@code Java_zip_nebula_client_IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI}
    * @jniSymbol {@code llllllllIllIIIIIIIlIIllIIIIIIllIlllIlllIlIllllIllIllIIlIIIIllIlI}
    */
   @Override
   public native boolean isBusy();

   @Override
   public boolean isBossInAttackRange() {
      EnderMan currentBossEntity = (EnderMan)this.getCurrentBossEntity();
      if (currentBossEntity == null) {
         return false;
      } else {
         EnderMan enderMan = currentBossEntity;
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, enderMan.position(), null, 2, null).getYaw();
         return (VoidgloomBoss.INSTANCE.isMinibossEntity(enderMan) || MobHeadTextureUtil.resolveDistanceForEntityPrimary(enderMan) == 8000000.0)
            && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), enderMan.position()) <= 4.0
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
      }
   }

   public static final boolean shouldMacroReadyAuxiliary() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   public final boolean getKeepCloserDistance() {
      return (Boolean)keepCloserDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         Packet packet = post.getPacket();

         Entity entity2 = switch ((Object) (packet)) {
         case ClientboundMoveEntityPacket _ -> ((ClientboundMoveEntityPacket)packet).hasPosition() ? ((ClientboundMoveEntityPacket)packet).getEntity(level2) : null;
         case ClientboundTeleportEntityPacket _ -> level2.getEntity(((ClientboundTeleportEntityPacket)packet).id());
         case ClientboundEntityPositionSyncPacket _ -> level2.getEntity(((ClientboundEntityPositionSyncPacket)packet).id());
         case null, default -> null;
      };
         if (entity2 != null) {
            Entity entity3 = entity2;
            VoidgloomBossTracker.INSTANCE.applyEntity(entity3);
         }
      }
   }

   public static final boolean shouldMacroReadyExtended() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   private boolean shouldMacroReadyDeferred() {
      return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.VoidgloomSeraph;
   }

   @Override
   public boolean prefersMeleeCombat() {
      return enabled;
   }

   @Override
   public void onSlayerPhaseCleanup() {
      VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphSecondary();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      VoidgloomGlyphCloakPlanner.INSTANCE.processEntry(render3DEvent);
      VoidgloomNukekubiTracker.INSTANCE.processEntry(render3DEvent);
      VoidgloomLaserTracker.INSTANCE.applyWorldRenderer(render3DEvent);
      SlayerVoidgloomLaserTracker.INSTANCE.setExtraEntry(render3DEvent);
   }

   private boolean getVoidSepultureWarpUnlocked() {
      return (Boolean)voidSepultureWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public double getBossRetreatDistance() {
      Double value = this.resolveAmount();
      return value != null ? value + 4.0 : super.getBossRetreatDistance();
   }

   @Override
   public Integer getActiveWeaponSlot() {
      return VoidgloomSummonController.INSTANCE.getCount();
   }

   public static final boolean shouldStateTokens() {
      return INSTANCE.shouldMacroReadyDeferred() || INSTANCE.getReturnRouteSelector() != ArraysKt.getLastIndex(stateTokens);
   }

   @Override
   public CombatPreset getConfiguredReturnRoute() {
      return this.getReturnRouteSelector() == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[this.getReturnRouteSelector()]);
   }

   public final boolean isFinalDestination() {
      String[] strs = new String[]{"FINAL_DESTINATION"};
      return SkyBlockMenuHelper.INSTANCE.resolveCountAltAlt(strs) == 4;
   }

   @Override
   public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
      return this.resolveAmount((EnderMan)livingEntity, list);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
   }

   public final Number getLowHealthBeaconSkipPercent() {
      return (Number)lowHealthBeaconSkipPercentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final boolean isMacroReady() {
      int hitPhaseMode = this.getHitPhaseMode();
      return (1 <= hitPhaseMode) && (hitPhaseMode < 3);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa1bf0} ({@code Java_zip_nebula_client_IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI}
    * @jniSymbol {@code IlllllIllllIllIllIllIIIIlIlIIIlIIIIlIlIIIIlIIlllIlllIlIllIIIlIll}
    */
   @Override
   public native boolean shouldTriggerSlayerFailsafe();

   public final boolean getUseRagnarock() {
      return (Boolean)useRagnarockSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldMacroReadyPending() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   @Override
   public int getSoulflowSlotIndex() {
      return VoidgloomGlyphController.INSTANCE.getCount();
   }

   @Override
   public void onSlayerBossTickEnd() {
      VoidgloomSummonController.INSTANCE.updateSlayerKillingmobsweapon();
      if (!this.isPreKillItemStep() && !WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
         VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyph();
      }
   }

   public final boolean getUseSummons() {
      return (Boolean)useSummonsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final int getHitPhaseMode() {
      return ((Number)hitPhaseModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getVoidSepultureWarpUnlocked() && this.getReturnRouteSelector() == ArraysKt.getLastIndex(stateTokens)
         ? new WarpRoute(
            "Zealot_VoidSepulture",
            "sepulture",
            SkyBlockProfileTracker.Stage.THE_END,
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-570, 6, -318), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         )
         : super.getTargetLocation();
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      VoidgloomSummonController.INSTANCE.setEntry(startUseItem);
   }

   public static final boolean shouldMacroReadyCached() {
      return INSTANCE.shouldMacroReadyDeferred();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return voidgloomSlayerMacroCategory;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(receive.getMessage().getString()).toString();
      VoidgloomBossTracker.INSTANCE.applyLabel(str);
      VoidgloomSummonController.INSTANCE.extractAltMatch(str);
   }

   @Subscribe
   private void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      VoidgloomSummonController.INSTANCE.setAltTimestamp(StringsKt.trim(NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString())).toString());
   }

   @Override
   public void resetSlayerBossState() {
      VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
   }

   @Override
   public boolean isBossDirectlyAttackable() {
      EnderMan currentBossEntity = (EnderMan)this.getCurrentBossEntity();
      return (currentBossEntity != null ? currentBossEntity.getVehicle() : null) == null
         && VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() != VoidgloomBossTracker.UnknownOption.WINDOW
         && VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() != VoidgloomBossTracker.UnknownOption.BEAMS
         && !VoidgloomSummonController.INSTANCE.isSummonReady()
         && VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty();
   }

   @Override
   public void tickSlayerBossCombat() {
      if (!active) {
         active = true;
         if (!this.shouldMacroReadyPrevious()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
            return;
         }
      }

      VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphAlt();
   }

   public VoidgloomSlayerMacroFeature() {
      super(EnderMan.class);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "voidSepultureWarpUnlocked", "getVoidSepultureWarpUnlocked()Z", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "useSummons", "getUseSummons()Z", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "hitPhaseMode", "getHitPhaseMode()I", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "terminatorClicks", "getTerminatorClicks()I", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "keepCloserDistance", "getKeepCloserDistance()Z", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "beaconMode", "getBeaconMode()I", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "lowHealthBeaconSkipPercent", "getLowHealthBeaconSkipPercent()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "prioritizeBeaconOverPhaseSkip", "getPrioritizeBeaconOverPhaseSkip()Z", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "lookAtNukekubiHeads", "getLookAtNukekubiHeads()Z", 0),
         new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "useRagnarock", "getUseRagnarock()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Collection eventSubscribers2 = INSTANCE.getEventSubscribers();
      Object[] objs = new Object[]{ServerTickClock.INSTANCE, VoidgloomSightTracker.INSTANCE};
      items = CollectionsKt.plus(eventSubscribers2, CollectionsKt.listOf(objs));
      SpatialRegion[] spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-565, 6, -324), new BlockPos(-581, 18, -289)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-581, 6, -289), new BlockPos(-598, 18, -313))
      };
      secondaryItems = CollectionsKt.listOf(spatialRegions);
      String[] strs = new String[]{"Automatic", "Zealot (Main Area)", "Zealot (Dragon's Nest)", "Zealot (Hideout)", "Zealot (Void Sepulture)"};
      stateTokens = strs;
      returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
         INSTANCE.getSettingCategory(),
         0,
         "Return Route",
         "Select the return route for the macro",
         stateTokens,
         ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyExtended),
         null,
         32,
         null
      );
      SettingCategory settingCategory = INSTANCE.getSettingCategory();
      String[] strs2 = new String[]{"Melee Katana", "Terminator", "Terminator (Explosives)", "Keep distance (Requires Summons)"};
      hitPhaseModeDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory, 0, "Hit Phase Mode", "Options for Hit Phase mode to choose from.", strs2, ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyCached), null, 32, null
      );
      SettingCategory settingCategory2 = INSTANCE.getSettingCategory();
      String[] strs3 = new String[]{"Left", "Right", "Both"};
      terminatorClicksDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory2,
         2,
         "Terminator Clicks",
         "Which mouse buttons shoot the Terminator during the shield.",
         strs3,
         ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyLatest),
         null,
         32,
         null
      );
      SettingCategory settingCategory3 = INSTANCE.getSettingCategory();
      String[] strs4 = new String[]{"Pathfind/AOTV", "Wither Cloak Ability"};
      beaconModeDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory3, 0, "Beacon Mode", "Options for Beacon mode to choose from.", strs4, ((kotlin.jvm.functions.Function0) VoidgloomSlayerMacroFeature::shouldMacroReadyAuxiliary), null, 32, null
      );
   }

   private Double resolveAmount() {
      return switch (this.getHitPhaseMode()) {
         case 1 -> 3.5;
         case 2 -> 4.5;
         default -> null;
      };
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa1bf0}
    * JNI Export: {@code Java_zip_nebula_client_IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIIIIllIIIIlllIIIllIlIllIIIIIIIllIIIIlllllIlIIlIlIIllllllIIllI}
    */
   private static native void $obliqa();

   @Override
   public HealingPolicy getActiveRoute() {
      HealingPolicy activeRoute2 = super.getActiveRoute();
      if (activeRoute2 != null) {
         HealingPolicy healingPolicy = activeRoute2;
         activeRoute2 = VoidgloomSoulcryPlanner.INSTANCE.transformHealingPolicy(healingPolicy);
      } else {
         activeRoute2 = null;
      }

      return activeRoute2;
   }

   public static final boolean shouldMacroReadyLatest() {
      return INSTANCE.shouldMacroReadyDeferred() || !INSTANCE.isMacroReady();
   }

   @Override
   public CombatPreset getDefaultSlayerRoute() {
      String str = TEXT;
      switch (str.hashCode()) {
         case -1717679444:
            if (str.equals("Hideout")) {
               return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zealot (Hideout)");
            }
            break;
         case 641884637:
            if (str.equals("Void Sepulture")) {
               return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zealot (Void Sepulture)");
            }
            break;
         case 1036208985:
            if (str.equals("Dragon's Nest")) {
               return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zealot (Dragon's Nest)");
            }
      }

      return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zealot (Main Area)");
   }

   @Override
   public boolean isValidSlayerMob(LivingEntity livingEntity) {
      return this.canHandleEnderMan((EnderMan)livingEntity);
   }

   private int getReturnRouteSelector() {
      return ((Number)returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   @Override
   public void performSlayerAttack() {
      if (VoidgloomSoulcryPlanner.INSTANCE.isReadyFallback()) {
         VoidgloomSummonController.INSTANCE.isSummonReadyExtra();
      }

      super.performSlayerAttack();
   }

   public final boolean getPrioritizeBeaconOverPhaseSkip() {
      return (Boolean)prioritizeBeaconOverPhaseSkipSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean shouldMacroReadyPrevious() {
      if (this.isMacroReady() && VoidgloomSummonController.INSTANCE.getItems() == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "The Terminator hit phase mode needs a Terminator or Juju Shortbow in your hotbar.");
         return false;
      } else if (this.getHitPhaseMode() == 3 && VoidgloomSummonController.INSTANCE.getSecondaryItems() == null) {
         NebulaChatLogger.processTextSecondary(
            this.getMacroName(), "The Keep distance hit phase mode needs a Summoning Ring, Necromancer Sword or Reaper Scythe in your hotbar."
         );
         return false;
      } else {
         if (this.getUseSummons() && VoidgloomSummonController.INSTANCE.getSecondaryItems() == null) {
            NebulaChatLogger.processTextPrimary(
               this.getMacroName(),
               "Use Summons is on, but there's no Summoning Ring, Necromancer Sword or Reaper Scythe in your hotbar. Fighting without summons."
            );
         }

         if (this.getBeaconMode() == 1 && VoidgloomSummonController.INSTANCE.getWitherCloak() == null) {
            NebulaChatLogger.processTextPrimary(
               this.getMacroName(),
               "Beacon Mode is Wither Cloak Ability, but there's no Wither Cloak Sword in your hotbar. Glyphs will be broken like in Pathfind/AOTV mode."
            );
         }

         if (this.getUseRagnarock() && VoidgloomSummonController.INSTANCE.getRagnarockAxe() == null) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Use Ragnarock is on, but there's no Ragnarock Axe in your hotbar. Fighting without it.");
         }

         if (SlayerQuestTracker.INSTANCE.getCount() != 1 && !PathfindingEngine.INSTANCE.hasPathfindingEngineDirect() && !PathfindingEngine.INSTANCE.shouldPathfindingEngineNow()) {
            NebulaChatLogger.processTextPrimary(
               this.getMacroName(), "There's no Aspect of the Void or Aspect of the End in your hotbar. Glyphs will only be walked to."
            );
         }

         return true;
      }
   }

   @Override
   public boolean shouldHoldSlayerPosition() {
      return !this.isMacroReady();
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      VoidgloomBossTracker.INSTANCE.executeNativeBlockPos(changed.getPos(), changed.getNewState());
      TerrainClearanceAnalyzer.INSTANCE.invalidateNear(changed.getPos());
   }

   @Override
   public boolean shouldUseSupportItem(LivingEntity livingEntity) {
      return this.canHandleEnderManSecondary((EnderMan)livingEntity);
   }

   public double resolveAmount(EnderMan enderMan, List list) {
      CombatPreset combatPreset = this.resolveActiveSlayerRoute();
      if (combatPreset != null) {
         Function1 additionalCost = combatPreset.getAdditionalCost();
         if (additionalCost != null) {
            return ((Number)additionalCost.invoke(enderMan)).doubleValue();
         }
      }

      return 0.0;
   }

   @Override
   public boolean isReadyForBossSwap() {
      return this.isFinalDestination() && this.isBossInAttackRange();
   }

   public final int getBeaconMode() {
      return ((Number)beaconModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   public boolean canHandleEnderManSecondary(EnderMan enderMan) {
      return super.shouldUseSupportItem(enderMan) && MobHeadTextureUtil.resolveDistanceForEntity(enderMan) != 8000000.0;
   }
}
