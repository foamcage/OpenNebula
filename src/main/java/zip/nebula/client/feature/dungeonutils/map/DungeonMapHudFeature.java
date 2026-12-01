package zip.nebula.client.feature.dungeonutils.map;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.ChatScreen;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class DungeonMapHudFeature implements FeatureBase, SettingsOwner {
   public static final DungeonMapHudFeature INSTANCE = new DungeonMapHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory dungeonMapHudCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Dungeon Map HUD", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Dungeon Map", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyLambda), ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyInner), true, DungeonMapHudFeature.HudContentHolder.INSTANCE.getComposableContent())
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Dungeon Map HUD", "Display a live, draggable map of the current dungeon floor.", null, null, 24, null
   );
   public static final ToggleSetting hideInBossSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Hide in Boss", "Hide the map after the boss encounter begins.", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyDerived), null, 16, null
   );
   public static final ToggleSetting darkenRoomsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Darken Undiscovered Rooms", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyFallback), null, 20, null
   );
   public static final SliderSetting darkenPercentageSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      52,
      "Darken Percentage",
      "How much undiscovered and unopened rooms are darkened.",
      0,
      90,
      0,
      null,
      ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyTracked),
      null,
      352,
      null
   );
   public static final ToggleSetting showCheckmarksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Room Checkmarks",
      "Show a checkmark in rooms that aren't showing a name or secret count.",
      ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyKappa),
      null,
      16,
      null
   );
   public static final DropdownSetting checkmarkStyleDelegate;
   public static final DropdownSetting roomNamesModeDelegate;
   public static final ToggleSetting showSecretCountSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Secret Counts", "Show each room's secret count in its center.", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyMapped), null, 16, null
   );
   public static final SliderSetting roomTextScaleSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Room Text Scale", null, 0.5, 1.5, 1, null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyPrimary), null, 324, null
   );
   public static final ToggleSetting autoScaleRoomTextSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Scale Room Text", "Fit room text toward the room size.", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyCombined), null, 16, null
   );
   public static final ToggleSetting showPlayersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Players", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyDetailed), null, 20, null
   );
   public static final DropdownSetting playerNamesModeDelegate;
   public static final SliderSetting playerSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 6.5, "Player Size", null, 4.0, 10.0, 1, null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyGamma), null, 324, null
   );
   public static final SliderSetting movementSmoothingSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      120,
      "Teammate Smoothing",
      "How long, in milliseconds, to smooth teammate movement between map updates.",
      0,
      400,
      0,
      null,
      ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyBackup),
      null,
      352,
      null
   );
   public static final ToggleSetting showHeaderSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Header", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyExtra), null, 20, null
   );
   public static final ToggleSetting showRunInfoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Run Info", "Show the score and run stats below the map.", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyDeferred), null, 16, null
   );
   public static final ToggleSetting hudBackgroundBorderSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "HUD Background & Border",
      "Draw the outer HUD blur, background, border, header badge, and footer divider.",
      ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyPrevious),
      null,
      16,
      null
   );
   public static final ToggleSetting mapBackgroundBorderSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Map Background & Border",
      "Draw the inner background and border around the map itself.",
      ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyDirect),
      null,
      16,
      null
   );
   public static final DropdownSetting rotationModeDelegate;
   public static final ToggleSetting centerOnPlayerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Center on Player", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyLatest), null, 20, null
   );
   public static final ToggleSetting roundedMapTilesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Rounded Map Tiles", "Round the corners of rooms and connectors.", ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyMu), null, 16, null
   );
   public static final ToggleSetting showMapOutlineSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Map Outline", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReady), null, 20, null
   );
   public static final ColorSetting mapOutlineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(8, 10, 14, 210), "Map Outline Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyBeta), null, 20, null
   );
   public static final ToggleSetting showMapShadowSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Map Drop Shadow", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyIndexed), null, 20, null
   );
   public static final ColorSetting mapShadowColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 0, 0, 115), "Map Shadow Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyIota), null, 20, null
   );
   public static final ColorSetting normalRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(107, 58, 17), "Normal Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyPending), null, 20, null
   );
   public static final ColorSetting rareRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 203, 89), "Rare Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyDelta), null, 20, null
   );
   public static final ColorSetting championRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(254, 223, 0), "Champion Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadySecondary), null, 20, null
   );
   public static final ColorSetting entranceRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(20, 133, 0), "Entrance Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyZeta), null, 20, null
   );
   public static final ColorSetting fairyRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(224, 0, 255), "Fairy Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyFiltered), null, 20, null
   );
   public static final ColorSetting puzzleRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(117, 0, 133), "Puzzle Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyOuter), null, 20, null
   );
   public static final ColorSetting trapRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(216, 127, 51), "Trap Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyAlpha), null, 20, null
   );
   public static final ColorSetting bloodRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 32, 32), "Blood Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyCustom), null, 20, null
   );
   public static final ColorSetting mimicRoomColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(186, 66, 52), "Mimic Room Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyComputed), null, 20, null
   );
   public static final ColorSetting normalDoorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(92, 52, 14), "Normal Door Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyEta), null, 20, null
   );
   public static final ColorSetting witherDoorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(12, 12, 16), "Wither Door Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyEpsilon), null, 20, null
   );
   public static final ColorSetting roomTextColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(174, 214, 255), "Uncleared Identifier Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyResolved), null, 20, null
   );
   public static final ColorSetting roomTextOutlineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(8, 10, 14, 220), "Identifier Outline Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyRemote), null, 20, null
   );
   public static final ColorSetting clearedColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.WHITE, "Cleared Identifier Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyAuxiliary), null, 20, null
   );
   public static final ColorSetting completedColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(85, 255, 85), "Completed Identifier Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyUpdated), null, 20, null
   );
   public static final ColorSetting failedColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 85, 85), "Failed Identifier Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyCompact), null, 20, null
   );
   public static final ColorSetting archerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 170, 0), "Archer Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyExtended), null, 20, null
   );
   public static final ColorSetting berserkColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(220, 64, 64), "Berserk Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyAlt), null, 20, null
   );
   public static final ColorSetting healerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 85, 255), "Healer Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyCached), null, 20, null
   );
   public static final ColorSetting mageColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(85, 255, 255), "Mage Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyLocal), null, 20, null
   );
   public static final ColorSetting tankColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(70, 190, 95), "Tank Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyBound), null, 20, null
   );
   public static final ColorSetting unknownPlayerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(210, 210, 220), "Unknown Class Marker Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyAdjusted), null, 20, null
   );
   public static final ColorSetting localPlayerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.WHITE, "Local Player Highlight Color", null, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyTheta), null, 20, null
   );

   public static final boolean shouldMapReady() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getCenterOnPlayer() {
      return (Boolean)centerOnPlayerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   public final Color getBloodRoomColor() {
      return (Color)bloodRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
   }

   public static final boolean shouldMapReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   public final ToggleSetting getMapBackgroundBorder() {
      return mapBackgroundBorderSetting;
   }

   public static final boolean shouldMapReadyAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public final Color getMimicRoomColor() {
      return (Color)mimicRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
   }

   public final boolean getShowPlayers() {
      return (Boolean)showPlayersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldMapReadyFallback() {
      return !INSTANCE.getEnabled();
   }

   public final Color getRoomTextColor() {
      return (Color)roomTextColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[36]);
   }

   public static final boolean shouldMapReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   public final Color getFairyRoomColor() {
      return (Color)fairyRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
   }

   public final Color getUnknownPlayerColor() {
      return (Color)unknownPlayerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[46]);
   }

   public static final boolean shouldMapReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public final Color getNormalRoomColor() {
      return (Color)normalRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
   }

   public static final boolean shouldMapReadyExtended() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public final Color getCompletedColor() {
      return (Color)completedColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[39]);
   }

   public static final boolean shouldMapReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   public final Color getClearedColor() {
      return (Color)clearedColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[38]);
   }

   public final ToggleSetting getShowRunInfo() {
      return showRunInfoSetting;
   }

   public final Color getWitherDoorColor() {
      return (Color)witherDoorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[35]);
   }


   public static final boolean shouldMapReadyPending() {
      return !INSTANCE.getEnabled();
   }

   public final Number getMovementSmoothing() {
      return (Number)movementSmoothingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public final Color getEntranceRoomColor() {
      return (Color)entranceRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
   }

   public static final boolean shouldMapReadyCached() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public static final boolean shouldMapReadyLatest() {
      return !INSTANCE.getEnabled() || INSTANCE.getRotationMode() != 2;
   }

   public final Color getNormalDoorColor() {
      return (Color)normalDoorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
   }

   public final Color getRareRoomColor() {
      return (Color)rareRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
   }

   public final int getRoomNamesMode() {
      return ((Number)roomNamesModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   public static final boolean shouldMapReadyPrevious() {
      return !INSTANCE.getEnabled();
   }


   public static final void updateMapClick(String str) {
      SpiritLeapFeature.applyWithDefaults(SpiritLeapFeature.INSTANCE, str, "map click", true, null, 8, null);
   }



   public static final boolean shouldMapReadyNext() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public final Color getHealerColor() {
      return (Color)healerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[43]);
   }

   public static final boolean shouldMapReadyPrimary() {
      return !INSTANCE.getEnabled() || INSTANCE.getRoomNamesMode() == 0 && !INSTANCE.getShowSecretCount();
   }

   public static final boolean shouldMapReadyBackup() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public static final boolean shouldMapReadyCustom() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getDarkenRooms() {
      return (Boolean)darkenRoomsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldMapReadyLocal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public static final boolean shouldMapReadyRemote() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyInner() {
      return DungeonBossPhaseTracker.INSTANCE.isActive() && (!INSTANCE.getHideInBoss() || !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive());
   }

   public static final boolean shouldMapReadyOuter() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyDetailed() {
      return !INSTANCE.getEnabled();
   }

   public final Color getPuzzleRoomColor() {
      return (Color)puzzleRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
   }

   public static final boolean shouldMapReadyCompact() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyFiltered() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyResolved() {
      return !INSTANCE.getEnabled();
   }

   public final Number getDarkenPercentage() {
      return (Number)darkenPercentageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldMapReadyActive() {
      return !INSTANCE.getEnabled();
   }

   public final Color getTrapRoomColor() {
      return (Color)trapRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
   }

   public final Number getRoomTextScale() {
      return (Number)roomTextScaleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean shouldMapReadyUpdated() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getShowSecretCount() {
      return (Boolean)showSecretCountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean shouldMapReadyAdjusted() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }


   public static final boolean shouldMapReadyCombined() {
      return !INSTANCE.getEnabled() || INSTANCE.getRoomNamesMode() == 0 && !INSTANCE.getShowSecretCount();
   }

   public final Color getMapOutlineColor() {
      return (Color)mapOutlineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   public final boolean isMapReady() {
      return MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen && this.getShowPlayers() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive();
   }

   public static final boolean shouldMapReadyDerived() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getRoundedMapTiles() {
      return (Boolean)roundedMapTilesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   public final int getCheckmarkStyle() {
      return ((Number)checkmarkStyleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return dungeonMapHudCategory;
   }


   public final Color getChampionRoomColor() {
      return (Color)championRoomColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
   }




   public final int getPlayerNamesMode() {
      return ((Number)playerNamesModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
   }







   public final Color getLocalPlayerColor() {
      return (Color)localPlayerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[47]);
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static final boolean shouldMapReadyComputed() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyDirect() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyWrapped() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyMapped() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getAutoScaleRoomText() {
      return (Boolean)autoScaleRoomTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final ToggleSetting getShowHeader() {
      return showHeaderSetting;
   }

   public final ToggleSetting getHudBackgroundBorder() {
      return hudBackgroundBorderSetting;
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final Color getMapShadowColor() {
      return (Color)mapShadowColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
   }

   public final int getRotationMode() {
      return ((Number)rotationModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18])).intValue();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(DungeonMapHudFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "hideInBoss", "getHideInBoss()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "darkenRooms", "getDarkenRooms()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "darkenPercentage", "getDarkenPercentage()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showCheckmarks", "getShowCheckmarks()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "checkmarkStyle", "getCheckmarkStyle()I", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "roomNamesMode", "getRoomNamesMode()I", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showSecretCount", "getShowSecretCount()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "roomTextScale", "getRoomTextScale()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "autoScaleRoomText", "getAutoScaleRoomText()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showPlayers", "getShowPlayers()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "playerNamesMode", "getPlayerNamesMode()I", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "playerSize", "getPlayerSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "movementSmoothing", "getMovementSmoothing()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showHeader", "getShowHeader()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showRunInfo", "getShowRunInfo()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showHudChrome", "getShowHudChrome()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showMapChrome", "getShowMapChrome()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "rotationMode", "getRotationMode()I", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "centerOnPlayer", "getCenterOnPlayer()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "roundedMapTiles", "getRoundedMapTiles()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showMapOutline", "getShowMapOutline()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "mapOutlineColor", "getMapOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "showMapShadow", "getShowMapShadow()Z", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "mapShadowColor", "getMapShadowColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "normalRoomColor", "getNormalRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "rareRoomColor", "getRareRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "championRoomColor", "getChampionRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "entranceRoomColor", "getEntranceRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "fairyRoomColor", "getFairyRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "puzzleRoomColor", "getPuzzleRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "trapRoomColor", "getTrapRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "bloodRoomColor", "getBloodRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "mimicRoomColor", "getMimicRoomColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "normalDoorColor", "getNormalDoorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "witherDoorColor", "getWitherDoorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "roomTextColor", "getRoomTextColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "roomTextOutlineColor", "getRoomTextOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "clearedColor", "getClearedColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "completedColor", "getCompletedColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "failedColor", "getFailedColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "archerColor", "getArcherColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "berserkColor", "getBerserkColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "healerColor", "getHealerColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "mageColor", "getMageColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "tankColor", "getTankColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "unknownPlayerColor", "getUnknownPlayerColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(DungeonMapHudFeature.class, "localPlayerColor", "getLocalPlayerColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Fancy", "Clean"};
      checkmarkStyleDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Checkmark Style", null, strs, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyScoped), null, 36, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Off", "Puzzle & Trap", "All"};
      roomNamesModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Room Names", null, strs2, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyActive), null, 36, null);
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Off", "Holding Leap", "Always"};
      playerNamesModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Player Names", null, strs3, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyNext), null, 36, null);
      featureBase = INSTANCE;
      String[] strs4 = new String[]{"North Up", "Entrance Down", "Player Up"};
      rotationModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Rotation", null, strs4, ((kotlin.jvm.functions.Function0) DungeonMapHudFeature::shouldMapReadyWrapped), null, 36, null);
   }

   public static final boolean shouldMapReadyIndexed() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyTracked() {
      return !INSTANCE.getEnabled() || !INSTANCE.getDarkenRooms();
   }

   public final boolean getShowMapOutline() {
      return (Boolean)showMapOutlineSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
   }

   public final boolean getShowMapShadow() {
      return (Boolean)showMapShadowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }

   public static final boolean shouldMapReadyBound() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public final Number getPlayerSize() {
      return (Number)playerSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final boolean shouldMapReadyScoped() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowCheckmarks();
   }

   public static final boolean shouldMapReadyAlpha() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyBeta() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowMapOutline();
   }

   public final Color getRoomTextOutlineColor() {
      return (Color)roomTextOutlineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[37]);
   }

   public static final boolean shouldMapReadyGamma() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public static final boolean shouldMapReadyDelta() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyEpsilon() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyZeta() {
      return !INSTANCE.getEnabled();
   }

   public final Color getTankColor() {
      return (Color)tankColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[45]);
   }

   public static final boolean shouldMapReadyEta() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyTheta() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowPlayers();
   }

   public static final boolean shouldMapReadyIota() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShowMapShadow();
   }

   public final Color getMageColor() {
      return (Color)mageColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[44]);
   }

   public final Color getArcherColor() {
      return (Color)archerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[41]);
   }

   public final Color getFailedColor() {
      return (Color)failedColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[40]);
   }

   public static final boolean shouldMapReadyKappa() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldMapReadyLambda() {
      return INSTANCE.getEnabled();
   }

   public final boolean getShowCheckmarks() {
      return (Boolean)showCheckmarksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final boolean getHideInBoss() {
      return (Boolean)hideInBossSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final Color getBerserkColor() {
      return (Color)berserkColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[42]);
   }

   public static final boolean shouldMapReadyMu() {
      return !INSTANCE.getEnabled();
   }

   public final void setText(String str) {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      NebulaRuntime.processCompletionCallback(((Runnable) () -> DungeonMapHudFeature.updateMapClick(str)));
   }

   public final static class HudContentHolder {
      public static final DungeonMapHudFeature.HudContentHolder INSTANCE = new DungeonMapHudFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(849670564, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DungeonMapHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
