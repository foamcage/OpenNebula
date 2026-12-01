package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7RelicHelperFeature implements FeatureBase {
   public static final M7RelicHelperFeature INSTANCE = new M7RelicHelperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory m7RelicHelperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Relic Helper", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Relic Helper", null, null, null, 28, null);
   public static final ToggleSetting destinationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Cauldron Box", null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyAuxiliary), null, 20, null
   );
   public static final ToggleSetting tracerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Cauldron Tracer", null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyDeferred), null, 20, null
   );
   public static final ToggleSetting timerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Relic Spawn Countdown HUD", null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyExtra), null, 20, null
   );
   public static final ToggleSetting spawnBoxesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Relic Spawn Boxes", null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadySecondary), null, 20, null
   );
   public static final ToggleSetting blockWrongSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Block Wrong Cauldron Click", null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyExtended), null, 20, null
   );
   public static final ToggleSetting autoLookSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Relic Auto Look", "Turns toward the cauldron once after pickup.", ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReady), null, 16, null
   );
   public static final OrderableMultiSelectSetting lookColorsDelegate;
   public static final SliderSetting lookSpeedDelegate;
   public static M7DragonType red;
   public static final Set entries;
   public static RotationHandle entry;

   public final void setEntry(String str) {
      if (entry != null) {
         RotationHandle rotationHandle = entry;
         entry = null;
         rotationHandle.processTarget();
         NebulaChatLogger.logText("M7/Relic", "Auto look cancelled: " + str);
      }
   }

   private boolean getAutoLook() {
      return (Boolean)autoLookSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private boolean getBlockWrong() {
      return (Boolean)blockWrongSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldRelicReady() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void updateEntry(ClickInteractionEvent clickInteractionEvent) {
      if (this.getEnabled() && this.getBlockWrong() && DungeonListener.INSTANCE.isHealth()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            M7DragonType m7DragonType = this.resolveRed(player2.getMainHandItem());
            if (m7DragonType != null) {
               M7DragonType m7DragonType2 = m7DragonType;
               HitResult hitResult = clickInteractionEvent.getHitResult();
               BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
               if (hitResult instanceof BlockHitResult) {
                  BlockHitResult blockHitResult2 = blockHitResult;
                  if (blockHitResult2.getType() == Type.BLOCK) {
                     boolean flag = blockHitResult2.getBlockPos().getX() == M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType2).getX()
                        && blockHitResult2.getBlockPos().getZ() == M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType2).getZ();
                     BlockPos blockPos = blockHitResult2.getBlockPos();
                     DungeonListener.INSTANCE.recordEntriesMap("Relic/placement", "color=" + m7DragonType2 + " block=" + blockPos + " correct=" + flag);
                     if (!flag) {
                        clickInteractionEvent.setCancelled(true);
                        NebulaChatLogger.processText(m7DragonType2.getLabel() + " relic: blocked a click on the wrong cauldron.");
                     }
                  }
               }
            }
         }
      }
   }

   private boolean getDestination() {
      return (Boolean)destinationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private int[] getLookColors() {
      return (int[])lookColorsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final M7DragonType resolveRed(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      } else {
         String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
         return CorruptedRelicTracker.INSTANCE.resolveRed(str);
      }
   }


   public static final boolean shouldRelicReadySecondary() {
      return !INSTANCE.getEnabled();
   }




   public static final boolean shouldRelicReadyAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAutoLook();
   }

   public final void clearState() {
      this.setEntry("reset");
      red = null;
      entries.clear();
   }

   public static final boolean shouldRelicReadyFallback() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAutoLook();
   }

   @Subscribe
   private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      this.updateEntry(startAttack);
   }

   public static final boolean shouldRelicReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
         if (this.getSpawnBoxes() && DungeonListener.INSTANCE.getHealth().getOrderedMap().isEmpty()) {
            Iterable entries2 = M7DragonType.getEntries();

            for (Object item : entries2) {
               M7DragonType m7DragonType = (M7DragonType)item;
               if (!DungeonListener.INSTANCE.getHealth().getPrimaryOrderedMap().values().contains(m7DragonType)) {
                  WorldRender3D.INSTANCE
                     .handleRenderDEventEntry(render3DEvent, new AABB(M7DragonCoordinates.resolveBlockPosSecondary(m7DragonType)), M7DragonCoordinates.createAccentColor(m7DragonType), 2.0, false);
               }
            }
         }

         if (red != null) {
            M7DragonType m7DragonType2 = red;
            if (this.getDestination()) {
               WorldRender3D.INSTANCE
                  .handleRenderDEventEntry(render3DEvent, new AABB(M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType2)), M7DragonCoordinates.createAccentColor(m7DragonType2), 2.0, false);
            }

            if (this.getTracer()) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  WorldUtils.centerOf(M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType2)),
                  M7DragonCoordinates.createAccentColor(m7DragonType2),
                  2.0,
                  false,
                  8,
                  null
               );
            }
         }
      }
   }

   public static final boolean shouldRelicReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getTimer() {
      return (Boolean)timerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return m7RelicHelperCategory;
   }


   private boolean getTracer() {
      return (Boolean)tracerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }










   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(M7RelicHelperFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "destination", "getDestination()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "tracer", "getTracer()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "timer", "getTimer()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "spawnBoxes", "getSpawnBoxes()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "blockWrong", "getBlockWrong()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "autoLook", "getAutoLook()Z", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "lookColors", "getLookColors()[I", 0),
         new PropertyReference1Impl(M7RelicHelperFeature.class, "lookSpeed", "getLookSpeed()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      int[] idxs = new int[]{0, 1};
      Iterable entries2 = M7DragonType.getEntries();
      Object obj = null;
      String str = "Auto Look Colors";
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));

      for (Object item : entries2) {
         M7DragonType m7DragonType = (M7DragonType)item;
         list.add(m7DragonType.getLabel());
      }

      List list2 = (List)list;
      Collection collection = list2;
      lookColorsDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase2, idxs, str, (String)obj, (String[])collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyFallback), null, 84, null
      );
      lookSpeedDelegate = FeatureBase.numberSettingWithDefaults(
         INSTANCE, 1.0, "Look Duration Modifier (* 0.1)", null, 0.0, 2.0, 1, null, ((kotlin.jvm.functions.Function0) M7RelicHelperFeature::shouldRelicReadyAlt), null, 324, null
      );
      entries = new LinkedHashSet();
   }

   public static final boolean shouldRelicReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   private boolean getSpawnBoxes() {
      return (Boolean)spawnBoxesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!(entry != null) || (!entry.isStateSecondary())) {
         entry = null;
      }

      if (!this.getEnabled()
         || !this.getAutoLook()
         || !DungeonListener.INSTANCE.isHealth()
         || MinecraftAccessor.getInstance().gui.screen() != null
         || DungeonListener.INSTANCE.isListenerReady()
         || SpiritLeapFeature.INSTANCE.isEntry()) {
         this.setEntry("context changed");
      }

      if (!DungeonListener.INSTANCE.isHealth()) {
         red = null;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            M7DragonType m7DragonType = this.resolveRed(player2.getInventory().getItem(8));
            if (m7DragonType != red) {
               this.setEntry("relic changed");
               M7DragonType m7DragonType2 = red;
               String str = SkyBlockItemUtils.resolveText(player2.getInventory().getItem(8));
               M7DragonType m7DragonType3 = m7DragonType2;
               NebulaChatLogger.logText("M7/Relic", "Slot 9 changed: " + m7DragonType3 + " -> " + m7DragonType + " id=" + str);
               red = m7DragonType;
            }

            if (this.getEnabled()
               && this.getAutoLook()
               && m7DragonType != null
               && ArraysKt.contains(this.getLookColors(), m7DragonType.ordinal())
               && !entries.contains(m7DragonType)) {
               entries.add(m7DragonType);
               if (MinecraftAccessor.getInstance().gui.screen() == null
                  && !RotationController.INSTANCE.isRunning()
                  && !SpiritLeapFeature.INSTANCE.isEntry()
                  && !DungeonListener.INSTANCE.isListenerReady()) {
                  RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new PositionAim(WorldUtils.centerOf(M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType)), 0.5),
                     new AimSettings(this.getLookSpeed().doubleValue() * 0.1, false),
                     false,
                     4,
                     null
                  );
                  entry = rotationHandle.isStateSecondary() ? rotationHandle : null;
                  NebulaChatLogger.logText("M7/Relic", "Auto look color=" + m7DragonType + " target=" + M7DragonCoordinates.resolveBlockPosPrimary(m7DragonType));
                  NebulaChatLogger.processTextSecondary(m7DragonType.getLabelSecondary() + m7DragonType.getLabel() + " relic\u00a77: looking toward its cauldron.");
               } else {
                  boolean flag = MinecraftAccessor.getInstance().gui.screen() != null;
                  boolean isRunning = RotationController.INSTANCE.isRunning();
                  boolean isEntry = SpiritLeapFeature.INSTANCE.isEntry();
                  boolean isListenerReady = DungeonListener.INSTANCE.isListenerReady();
                  boolean matched = isEntry;
                  boolean matched2 = isRunning;
                  boolean matched3 = flag;
                  NebulaChatLogger.logText("M7/Relic", "Auto look skipped: screen=" + matched3 + " rotation=" + matched2 + " leap=" + matched + " dead=" + isListenerReady);
               }
            }
         }
      }
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      this.updateEntry(startUseItem);
   }

   private Number getLookSpeed() {
      return (Number)lookSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean shouldRelicReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.clearState();
   }

}
