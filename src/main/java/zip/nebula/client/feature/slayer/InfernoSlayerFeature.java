package zip.nebula.client.feature.slayer;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.AutoHealPolicy;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.core.Direction;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.core.SlayerHazardDistanceMap;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.feature.slayer.inferno.InfernoRagnarockHandler;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.feature.slayer.inferno.InfernoWaitController;
public final class InfernoSlayerFeature extends AbstractSlayerMacro implements FeatureBase {
   public static final InfernoSlayerFeature INSTANCE = new InfernoSlayerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory settingGroup = SlayerModule.INSTANCE.getConfigManager().getOrCreateCategory("Inferno Slayer Macro", ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyCached));
   public static final boolean enabled = true;
   public static final SlayerFootworkController footworkTookThe = new SlayerFootworkController(INSTANCE.getMacroName());
   public static final MoodyGrappleshotController moodygrappleshot = new MoodyGrappleshotController("slayer-inferno-grappleshot", 6.0, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::resolveAmount), ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerKillingmobsweapon), ((kotlin.jvm.functions.Function1) (_a0) -> ((BlazeDemonTracker)(BlazeDemonTracker.INSTANCE)).isBossEntity(((LivingEntity) _a0))));
   public static final List ITEMS = CollectionsKt.plus(INSTANCE.getEventSubscribers(), CollectionsKt.listOf(footworkTookThe));
   public static final ToggleSetting tombWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), false, "Smoldering Tomb Warp Unlocked", null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyAuxiliary), null, 20, null
   );
   public static final List items;
   public static final OrderableMultiSelectSetting spawnAreasDelegate;
   public static final ToggleSetting useRagnarockDelegate;
   public static final ToggleSetting demonSkipDelegate;
   public static final ToggleSetting skipFirstSplitOnlyDelegate;
   public static final ToggleSetting grappleWhileSpawningDelegate;
   public static final ToggleSetting grappleMiniBossesDelegate;
   public static final ToggleSetting dodgeBeamDelegate;
   public static final ToggleSetting breakPillarsDelegate;
   public static final ToggleSetting autoGummyBearDelegate;
   public static final SliderSetting gummyMaxPriceDelegate;
   public static final SlayerHazardDistanceMap slayerHazardDistance;
   public static final MutableBlockPos mutablePos;
   public static boolean active;
   public static final List secondaryItems;
   public static final CombatPreset entry = null;
   public static final boolean secondaryEnabled = false;

   private Vec3 resolvePosition(LivingEntity livingEntity) {
      ClientLevel level = MinecraftAccessor.getLevel();
      int idx = (int)Math.floor(livingEntity.getY());
      int index = idx;
      int index2 = idx - 4;
      for (; index >= index2; index--) {
            mutablePos.set(livingEntity.getBlockX(), index, livingEntity.getBlockZ());
            VoxelShape collisionShape = level.getBlockState(mutablePos).getCollisionShape(level, mutablePos);
            if (!collisionShape.isEmpty()) {
               return new Vec3(livingEntity.getX(), (double)index + collisionShape.max(Axis.Y), livingEntity.getZ());
            }

                  }

      return null;
   }

   private boolean shouldSlayerReady() {
      return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.InfernoDemonlord;
   }

   public static final boolean shouldSlayerKillingmobsweapon() {
      return HotbarSlotStack.INSTANCE.isTextPrimary("slayer-killingmobsweapon");
   }

   public final MoodyGrappleshotController getMoodygrappleshot() {
      return moodygrappleshot;
   }

   @Override
   public boolean allowsEarlyAbilityUse() {
      return false;
   }

   public final InfernoPillarTracker.EntitySnapshot getEntry() {
      InfernoPillarTracker.EntitySnapshot entriesMap = InfernoPillarTracker.INSTANCE.getEntriesMap();
      if (entriesMap != null) {
         InfernoPillarTracker.EntitySnapshot entitySnapshot = entriesMap;
         entriesMap = INSTANCE.getBreakPillars() ? entitySnapshot : null;
      } else {
         entriesMap = null;
      }

      return entriesMap;
   }

   @Override
   public boolean canEngageSlayerCombat() {
      return !(InfernoBossController.INSTANCE.getLivingEntity() != null) && (super.canEngageSlayerCombat());
   }

   public final boolean getDemonSkip() {
      return (Boolean)demonSkipDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final Unit resolveInfernoSlayer() {
      INSTANCE.unpause(MacroInterruptType.GUMMY_BEAR);
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      slayerHazardDistance.clearState();
   }

   @Override
   public List getEventSubscribers() {
      return ITEMS;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfafb30} ({@code Java_zip_nebula_client_IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI}
    * @jniSymbol {@code IlIIllIllIIIllllIlllIlIIIIIIIIIllllIIlIlIllIIIIllIlIlIIIllIIIIII}
    */
   @Override
   public native void onFullPause();

   @Override
   public boolean isBossInAttackRange() {
      return secondaryEnabled;
   }

   public static final void updateInfernoSlayer() {
      TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::resolveInfernoSlayer));
   }

   @Override
   public boolean prefersMeleeCombat() {
      return enabled;
   }

   public static final boolean shouldSlayerReadySecondary() {
      return INSTANCE.shouldSlayerReady() || !INSTANCE.getAutoGummyBear();
   }

   @Override
   public CombatPreset getConfiguredReturnRoute() {
      return entry;
   }

   @Override
   public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
      boolean flag = this.isTargetBossEntity(livingEntity) || InfernoVanquisherWatcher.INSTANCE.shouldVanquisher(livingEntity);
      Blaze blaze = moodygrappleshot.getBlaze();
      if (blaze != null) {
         return blaze != livingEntity && !flag ? 1000.0 : 0.0;
      } else {
         Vec3 vec2 = this.resolvePosition(livingEntity);
         double value = (this.canHandleLivingEntity(livingEntity) ? 200.0 : 0.0) + (vec2 == null && !flag ? 1000.0 : 0.0);
         if (SlayerQuestTracker.INSTANCE.getCountSecondary() < 80) {
            return value;
         } else {
            Vec3 vec3 = vec2;
            if (vec2 == null) {
               vec3 = livingEntity.position();
            }

            return value + slayerHazardDistance.resolveAmount(vec3);
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfafb30} ({@code Java_zip_nebula_client_IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();

   public static final boolean shouldSlayerReadyAlt() {
      return INSTANCE.shouldSlayerReady();
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      InfernoRagnarockHandler.INSTANCE.extractSecondaryTimestamp(StringsKt.trim(receive.getMessage().getString()).toString());
      InfernoHazardTracker.INSTANCE.applyDamageQuazii(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
   }

   public final boolean getSkipFirstSplitOnly() {
      return (Boolean)skipFirstSplitOnlyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      InfernoHazardTracker.INSTANCE.processBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState());
      slayerHazardDistance.updateBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState());
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfafb30} ({@code Java_zip_nebula_client_IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI}
    * @jniSymbol {@code IlllllIllllIllIllIllIIIIlIlIIIlIIIIlIlIIIIlIIlllIlllIlIllIIIlIll}
    */
   @Override
   public native boolean shouldTriggerSlayerFailsafe();

   public final boolean getUseRagnarock() {
      return (Boolean)useRagnarockDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Override
   public List getHazardAvoidanceZones() {
      List list;
      if (!this.shouldSlayerReadyNext()) {
         list = CollectionsKt.emptyList();
      } else if (this.getSpawnAreas().length == 0) {
         list = secondaryItems;
      } else {
         Iterable iterable = items;
         Collection list2 = new ArrayList();
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            if (ArraysKt.contains(INSTANCE.getSpawnAreas(), index)) {
               list2.add(item);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item2 : iterable) {
            InfernoSlayerFeature.SecondaryStateSnapshot secondaryStateSnapshot = (InfernoSlayerFeature.SecondaryStateSnapshot)item2;
            Iterable items2 = secondaryStateSnapshot.getItems();
            CollectionsKt.addAll(list2, items2);
         }

         list = (List)list2;
      }

      return list;
   }

   public static final boolean shouldSlayerReadyFallback() {
      return INSTANCE.shouldSlayerReady();
   }

   @Subscribe
   private void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      InfernoRagnarockHandler.INSTANCE.setSecondaryTimestamp(StringsKt.trim(NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString())).toString());
   }

   public final boolean getDodgeBeam() {
      return (Boolean)dodgeBeamDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getMacro() == this && pauseChanged.getPreviousReason() == MacroInterruptType.GRAPPLESHOT) {
         InventoryTaskManager.INSTANCE.stopIfRunning();
      }
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getTombWarpUnlocked()
         ? new WarpRoute(
            "Blaze_SmolderingTomb",
            "smold",
            SkyBlockProfileTracker.Stage.CRIMSON_ISLE,
            CollectionsKt.listOf(
               new WaitForPositionWaypoint(new BlockPos(-291, 122, -997), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS))
            )
         )
         : super.getTargetLocation();
   }

   public static final Unit resolveInfernoSlayerSecondary() {
      TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::resolveInfernoSlayerAlt));
      return Unit.INSTANCE;
   }

   public static final boolean shouldSlayerReadyExtra() {
      return INSTANCE.shouldSlayerReady();
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity) {
      String str = BlazeDemonTracker.INSTANCE.resolveTextAlt(livingEntity);
      return (str != null) && (str.contains("Millennia-Aged Blaze"));
   }

   public static final double resolveAmount() {
      return SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
   }

   private boolean getAutoGummyBear() {
      return (Boolean)autoGummyBearDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Number getGummyMaxPrice() {
      return (Number)gummyMaxPriceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return settingGroup;
   }

   public static final boolean shouldSlayerReadyAuxiliary() {
      return INSTANCE.shouldSlayerReady();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      InfernoHazardTracker.INSTANCE.applyWorldRenderer(render3DEvent);
      InfernoWaitController.INSTANCE.setItems(render3DEvent);
   }

   private boolean canHandleLivingEntitySecondary(LivingEntity livingEntity) {
      int[] spawnAreas = this.getSpawnAreas();
      if (spawnAreas.length != 0 && this.shouldSlayerReadyNext()) {
         Vec3 vec2 = this.resolvePosition(livingEntity);
         double value = vec2 != null ? vec2.y : livingEntity.getY();
         double value2 = vec2 == null ? 6.0 : 0.0;
         int[] idxs = spawnAreas;
         int idx = 0;
         int length = spawnAreas.length;

         boolean flag = true;
         for (; idx < length; idx++) {
            int index = idxs[idx];
            InfernoSlayerFeature.StateSnapshot[] innerArray = ((InfernoSlayerFeature.SecondaryStateSnapshot)items.get(index)).getInnerArray();
            boolean matchedArea = false;
            for (int index2 = 0; index2 < innerArray.length; index2++) {
               InfernoSlayerFeature.StateSnapshot stateSnapshot = innerArray[index2];
               IntRange intRange = stateSnapshot.getIntRange();
               int first = intRange.getFirst();
               int last = intRange.getLast();
               int blockX = livingEntity.getBlockX();
               if ((first <= blockX) && (blockX <= last)) {
                  intRange = stateSnapshot.getSecondaryIntRange();
                  first = intRange.getFirst();
                  last = intRange.getLast();
                  blockX = livingEntity.getBlockZ();
                  if (((first <= blockX) && (blockX <= last))
                     && value >= ((Number)stateSnapshot.getClosedFloatingPoint().getStart()).doubleValue()
                     && value <= ((Number)stateSnapshot.getClosedFloatingPoint().getEndInclusive()).doubleValue() + value2) {
                     matchedArea = true;
                     break;
                  }
               }
            }

            if (matchedArea) {
               flag = false;
               break;
            }
         }

         return flag;
      } else {
         return false;
      }
   }

   private boolean getGrappleMiniBosses() {
      return (Boolean)grappleMiniBossesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   @Override
   public void resetSlayerBossState() {
      InfernoDodgeController.INSTANCE.resetState();
   }

   public final SlayerFootworkController getFootworkTookThe() {
      return footworkTookThe;
   }

   @Override
   public boolean isBossDirectlyAttackable() {
      if (InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.NONE
         || InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS) {
         HellionShieldManager.Tag secondaryEntry = InfernoBossController.INSTANCE.getSecondaryEntry();
         if ((!(secondaryEntry != null) || (!secondaryEntry.isImmune())) && this.getEntry() == null && !InfernoMover.INSTANCE.hasUrgentHazard()) {
            return true;
         }
      }

      return false;
   }

   private boolean getTombWarpUnlocked() {
      return (Boolean)tombWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldSlayerReadyExtended() {
      return INSTANCE.shouldSlayerReady();
   }

   @Override
   public void tickSlayerBossCombat() {
      if (!active) {
         active = true;
         if (!this.shouldUseInfernoGrappleshot()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
            return;
         }
      }

      InfernoDodgeController.INSTANCE.updateInfernoDodge();
   }

   public static final boolean shouldSlayerReadyDeferred() {
      return INSTANCE.shouldSlayerReady();
   }

   public InfernoSlayerFeature() {
      super(LivingEntity.class);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(InfernoSlayerFeature.class, "tombWarpUnlocked", "getTombWarpUnlocked()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "spawnAreas", "getSpawnAreas()[I", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "useRagnarock", "getUseRagnarock()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "demonSkip", "getDemonSkip()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "skipFirstSplitOnly", "getSkipFirstSplitOnly()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "grappleWhileSpawning", "getGrappleWhileSpawning()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "grappleMiniBosses", "getGrappleMiniBosses()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "dodgeBeam", "getDodgeBeam()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "breakPillars", "getBreakPillars()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "autoGummyBear", "getAutoGummyBear()Z", 0),
         new PropertyReference1Impl(InfernoSlayerFeature.class, "gummyMaxPrice", "getGummyMaxPrice()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      InfernoSlayerFeature.SecondaryStateSnapshot[] secondaryStateSnapshots = new InfernoSlayerFeature.SecondaryStateSnapshot[4];
      List list = CollectionsKt.listOf(new BlockPos(-289, 97, -1001));
      InfernoSlayerFeature.StateSnapshot[] stateSnapshots = new InfernoSlayerFeature.StateSnapshot[]{
         new InfernoSlayerFeature.StateSnapshot(new IntRange(-306, -255), new IntRange(-1020, -982), RangesKt.rangeTo(96.0, 98.1))
      };
      secondaryStateSnapshots[0] = new InfernoSlayerFeature.SecondaryStateSnapshot("Upper Hall", list, stateSnapshots);
      list = CollectionsKt.listOf(new BlockPos(-255, 77, -965));
      stateSnapshots = new InfernoSlayerFeature.StateSnapshot[]{
         new InfernoSlayerFeature.StateSnapshot(new IntRange(-284, -225), new IntRange(-986, -927), RangesKt.rangeTo(72.0, 83.6))
      };
      secondaryStateSnapshots[1] = new InfernoSlayerFeature.SecondaryStateSnapshot("Lower East Room", list, stateSnapshots);
      BlockPos[] posArr = new BlockPos[]{new BlockPos(-305, 73, -965), new BlockPos(-298, 76, -980)};
      list = CollectionsKt.listOf(posArr);
      stateSnapshots = new InfernoSlayerFeature.StateSnapshot[]{
         new InfernoSlayerFeature.StateSnapshot(new IntRange(-320, -285), new IntRange(-986, -940), RangesKt.rangeTo(72.0, 83.6)),
         new InfernoSlayerFeature.StateSnapshot(new IntRange(-320, -275), new IntRange(-1028, -987), RangesKt.rangeTo(72.0, 83.6))
      };
      secondaryStateSnapshots[2] = new InfernoSlayerFeature.SecondaryStateSnapshot("Lower West Rooms", list, stateSnapshots);
      list = CollectionsKt.listOf(new BlockPos(-375, 84, -1012));
      stateSnapshots = new InfernoSlayerFeature.StateSnapshot[]{
         new InfernoSlayerFeature.StateSnapshot(new IntRange(-390, -330), new IntRange(-1048, -992), RangesKt.rangeTo(83.0, 90.1))
      };
      secondaryStateSnapshots[3] = new InfernoSlayerFeature.SecondaryStateSnapshot("North-West Cave", list, stateSnapshots);
      items = CollectionsKt.listOf(secondaryStateSnapshots);
      SettingCategory settingCategory = INSTANCE.getSettingCategory();
      int[] idxs = new int[]{0};
      Iterable iterable = items;
      String str = "Fights only in these parts of the tomb. Select none to fight anywhere.";
      String str2 = "Spawn Areas";
      SettingCategory settingCategory2 = settingCategory;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         InfernoSlayerFeature.SecondaryStateSnapshot secondaryStateSnapshot = (InfernoSlayerFeature.SecondaryStateSnapshot)item;
         list2.add(secondaryStateSnapshot.getText());
      }

      List list3 = (List)list2;
      Collection collection = list3;
      spawnAreasDelegate = SettingCategory.invokeWithDefaultsAlt(
         settingCategory2, idxs, str2, str, (String[])collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyPrevious), null, 80, null
      );
      useRagnarockDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(), false, "Use Ragnarock", "Casts it when the demons spawn.", ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyFallback), null, 16, null
      );
      demonSkipDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(),
         false,
         "Demon Skip",
         "Kills the demons with a frozen Blaze's splash. Needs the Moody Grappleshot and the Ice Spray Wand.",
         ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyExtended),
         null,
         16,
         null
      );
      skipFirstSplitOnlyDelegate = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "First Split Only", null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyLatest), null, 20, null);
      grappleWhileSpawningDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(),
         true,
         "Grapple While Spawning",
         "Pulls far-off Blazes in with the Moody Grappleshot.",
         ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyPending),
         null,
         16,
         null
      );
      grappleMiniBossesDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(), false, "Grapple Mini-Bosses", null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyPrimary), null, 20, null
      );
      dodgeBeamDelegate = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Dodge Quazii's Beam", null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyAlt), null, 20, null);
      breakPillarsDelegate = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Break Fire Pillars", null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyExtra), null, 20, null);
      autoGummyBearDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(),
         true,
         "Auto Gummy Bear",
         "Buys and eats Re-heated Gummy Polar Bears to keep the buff up. Needs a Booster Cookie.",
         ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadyDeferred),
         null,
         16,
         null
      );
      gummyMaxPriceDelegate = SettingCategory.invokeWithDefaults(
         INSTANCE.getSettingCategory(), 1000000, "Gummy Bear Max Price", null, 100000, 10000000, -5, null, ((kotlin.jvm.functions.Function0) InfernoSlayerFeature::shouldSlayerReadySecondary), null, 324, null
      );
      slayerHazardDistance = new SlayerHazardDistanceMap(6);
      mutablePos = new MutableBlockPos();
      BlockPos[] posArr2 = new BlockPos[]{
         new BlockPos(-301, 118, -1015),
         new BlockPos(-291, 113, -1036),
         new BlockPos(-277, 102, -1022),
         new BlockPos(-270, 97, -1002),
         new BlockPos(-255, 77, -965),
         new BlockPos(-305, 73, -965),
         new BlockPos(-291, 97, -993)
      };
      secondaryItems = CollectionsKt.listOf(posArr2);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfafb30}
    * JNI Export: {@code Java_zip_nebula_client_IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI}
    */
   private static native void $obliqa();

   private boolean getBreakPillars() {
      return (Boolean)breakPillarsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   @Override
   public HealingPolicy getActiveRoute() {
      HealingPolicy activeRoute2 = super.getActiveRoute();
      if (activeRoute2 != null) {
         HealingPolicy healingPolicy = activeRoute2;
         HealingPolicy healingPolicy2 = InfernoBossController.INSTANCE.getLivingEntity() != null
            ? HealingPolicy.copyWithDefaults(healingPolicy, healingPolicy.getEmergencyBelow(), 0.0, 0, null, 14, null)
            : healingPolicy;
         activeRoute2 = BlazeSlayerInfernoSkipper.INSTANCE.isReady() ? HealingPolicy.copyWithDefaults(healingPolicy2, 0.0, 0.0, 0, AutoHealPolicy.OFF, 7, null) : healingPolicy2;
      } else {
         activeRoute2 = null;
      }

      return activeRoute2;
   }

   public static final boolean shouldSlayerReadyPending() {
      return INSTANCE.shouldSlayerReady();
   }

   @Override
   public CombatPreset getDefaultSlayerRoute() {
      return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Blaze (Smoldering Tomb)");
   }

   public static final boolean shouldSlayerReadyCached() {
      return INSTANCE.hasRequiredRole();
   }

   @Override
   public boolean isValidSlayerMob(LivingEntity livingEntity) {
      if (livingEntity instanceof Blaze) {
         boolean flag;
         label35: {
            CombatPreset combatPreset = this.resolveActiveSlayerRoute();
            if (combatPreset != null) {
               Predicate additionalFilter = combatPreset.getAdditionalFilter();
               if (additionalFilter != null) {
                  flag = additionalFilter.test(livingEntity);
                  break label35;
               }
            }

            flag = false;
         }

         if ((flag || this.canHandleLivingEntity(livingEntity)) && !this.canHandleLivingEntitySecondary(livingEntity)) {
            return true;
         }
      }

      return false;
   }

   public static final boolean shouldSlayerReadyLatest() {
      return INSTANCE.shouldSlayerReady() || !INSTANCE.getDemonSkip();
   }

   public static final boolean shouldSlayerReadyPrevious() {
      return INSTANCE.shouldSlayerReady();
   }

   @Override
   public void performSlayerAttack() {
      LivingEntity currentBossEntity = this.getCurrentBossEntity();
      Blaze blaze = currentBossEntity instanceof Blaze ? (Blaze)currentBossEntity : null;
      if (currentBossEntity instanceof Blaze) {
         Blaze blaze2 = blaze;
         blaze = INSTANCE.getGrappleWhileSpawning() || INSTANCE.getGrappleMiniBosses() && INSTANCE.isTargetBossEntity(blaze2) ? blaze2 : null;
      } else {
         blaze = null;
      }

      Blaze blaze3 = blaze;
      if (!moodygrappleshot.hasBlaze(blaze3)) {
         super.performSlayerAttack();
      }
   }

   @Override
   public boolean isBossHazardActive() {
      if ((this.getGrappleWhileSpawning() || this.getGrappleMiniBosses() || this.getDemonSkip()) && moodygrappleshot.isActionCallback(((kotlin.jvm.functions.Function0) InfernoSlayerFeature::resolveInfernoSlayerSecondary))) {
         this.pause(MacroInterruptType.GRAPPLESHOT);
         return true;
      } else if (this.getAutoGummyBear() && InfernoGummyBearTask.INSTANCE.isItemStack()) {
         this.pause(MacroInterruptType.GUMMY_BEAR);
         InfernoGummyBearTask.INSTANCE
            .executeGummyBearStep(
               Unit.INSTANCE,
               new InfernoGummyBearTask.StateSnapshot(this.getGummyMaxPrice().doubleValue(), ((Runnable) InfernoSlayerFeature::updateInfernoSlayer), ((kotlin.jvm.functions.Function1) str -> InfernoSlayerFeature.resolveText((java.lang.String) str)))
            );
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean canTargetSlayerEntity(LivingEntity livingEntity) {
      return livingEntity instanceof Blaze && !this.canHandleLivingEntitySecondary(livingEntity);
   }

   public static final Unit resolveInfernoSlayerAlt() {
      INSTANCE.unpause(MacroInterruptType.GRAPPLESHOT);
      return Unit.INSTANCE;
   }

   public static final Unit resolveText(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
      return Unit.INSTANCE;
   }

   @Override
   public boolean shouldUseSupportItem(LivingEntity livingEntity) {
      return super.shouldUseSupportItem(livingEntity) && !this.canHandleLivingEntity(livingEntity);
   }

   public final boolean getGrappleWhileSpawning() {
      return (Boolean)grappleWhileSpawningDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private int[] getSpawnAreas() {
      return (int[])spawnAreasDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean shouldSlayerReadyNext() {
      CombatPreset defaultSlayerRoute = this.getDefaultSlayerRoute();
      boolean flag;
      if (defaultSlayerRoute != null) {
         CombatPreset combatPreset = defaultSlayerRoute;
         flag = SkyBlockProfileTracker.INSTANCE.getEntry() == combatPreset.getLocation() && (Boolean)combatPreset.getIsAtLocation().invoke();
      } else {
         flag = false;
      }

      return flag;
   }

   public static final boolean shouldSlayerReadyPrimary() {
      return INSTANCE.shouldSlayerReady();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfafb30} ({@code Java_zip_nebula_client_IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllllIlIIlIlIIlIllIllIIIlIlIIIlIllIlllIlllIlIlIIllIIllllllIlIlI}
    * @jniSymbol {@code IIlllIlIIlIlIIlllIIIllIIlIlIIlIlllllIlIlIllIIllIlIlIlIIIIllIlllI}
    */
   private final native boolean shouldUseInfernoGrappleshot();


   public static final class StateSnapshot {
      public final IntRange intRange;
      public final IntRange secondaryIntRange;
      public final ClosedFloatingPointRange closedFloatingPoint;

      public final IntRange getSecondaryIntRange() {
         return this.secondaryIntRange;
      }

      public final IntRange getIntRange() {
         return this.intRange;
      }

      public StateSnapshot(IntRange intRange2, IntRange secondaryIntRange2, ClosedFloatingPointRange closedFloatingPoint2) {
         this.intRange = intRange2;
         this.secondaryIntRange = secondaryIntRange2;
         this.closedFloatingPoint = closedFloatingPoint2;
      }

      public final ClosedFloatingPointRange getClosedFloatingPoint() {
         return this.closedFloatingPoint;
      }
   }

   public static final class SecondaryStateSnapshot {
      public final String text;
      public final List items;
      public final InfernoSlayerFeature.StateSnapshot[] innerArray;

      public final InfernoSlayerFeature.StateSnapshot[] getInnerArray() {
         return this.innerArray;
      }

      public final List getItems() {
         return this.items;
      }

      public final String getText() {
         return this.text;
      }

      public SecondaryStateSnapshot(String text2, List items2, InfernoSlayerFeature.StateSnapshot... innerArray2) {
         this.text = text2;
         this.items = items2;
         this.innerArray = innerArray2;
      }
   }
}
