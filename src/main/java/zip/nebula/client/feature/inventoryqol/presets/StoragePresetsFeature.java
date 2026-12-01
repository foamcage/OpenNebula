package zip.nebula.client.feature.inventoryqol.presets;


import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.util.MathHelpersKt;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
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
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.custom.PanelFrame;
import zip.nebula.client.feature.inventoryqol.custom.PanelLayout;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.PresetOverlayWindow;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class StoragePresetsFeature extends ContainerComposeOverlay implements FeatureBase {
   public static final StoragePresetsFeature INSTANCE = new StoragePresetsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(StoragePresetsFeature.class, "presetsInfo", "getPresetsInfo()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(StoragePresetsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            StoragePresetsFeature.class, "vanillaKey", "getVanillaKey()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(StoragePresetsFeature.class, "clickDelay", "getClickDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(StoragePresetsFeature.class, "maxClicksPerTick", "getMaxClicksPerTick()Ljava/lang/Number;", 0)
      };
   public static final SettingCategory storageCategory = ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Storage", null, 2, null);
   public static final BannerSetting context = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE, "Inventory Swapper / Presets", "Presets require Storage Overlay to be enabled. Turn it on below to use them.", null, null, null, null, 60, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Storage Overlay",
      "Shows every Ender Chest page and backpack on one screen in place of Hypixel's storage menus. Also required for Presets (Inventory Swapper).",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> StoragePresetsFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final KeybindSetting vanillaKeySetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      Type.KEYSYM.getOrCreate(342),
      "Vanilla Storage Key",
      "Switches the open storage menu between the overlay and Hypixel's menu, which still has its own buttons (backpack slots, page icons).",
      null,
      ((kotlin.jvm.functions.Function0) StoragePresetsFeature::isInactiveFallback),
      null,
      40,
      null
   );
   public static final SliderSetting clickDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      50,
      "Click Delay",
      "Milliseconds between the sorter's clicks. At 0 several go out each tick, up to Max Clicks per Tick: faster, but riskier.",
      0,
      200,
      -1,
      null,
      ((kotlin.jvm.functions.Function0) StoragePresetsFeature::isInactiveSecondary),
      null,
      320,
      null
   );
   public static final SliderSetting maxClicksPerTickSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      5,
      "Max Clicks per Tick",
      "How many clicks the sorter sends in one tick at a Click Delay of 0.",
      1,
      20,
      0,
      null,
      ((kotlin.jvm.functions.Function0) StoragePresetsFeature::isInactiveExtra),
      null,
      352,
      null
   );
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(new StorageSnapshotState());
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(new StoragePresetStore());
   public static String label = "";
   public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf("");
   public static final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateExtra = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateAux = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateNext = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateAlt = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateActive = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateCached = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStatePending = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateCurrent = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateInitial = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateFinal = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateLocal = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateShared = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateScoped = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateDeferred = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateDerived = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateResolved = ComposeStateUtils.mutableStateOf(null);
   public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState countStatePrimary = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState countStateSecondary = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final SnapshotStateList stateList = SnapshotStateKt.mutableStateListOf();
   public static final MutableState uiStateTracked = ComposeStateUtils.mutableStateOf(false);
   public static PageKeyHolder pageKeyHolder;
   public static final MutableState uiStateMapped = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateIndexed = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateFiltered = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateSorted = ComposeStateUtils.mutableStateOf(false);
   public static final ArrayDeque queue = new ArrayDeque();
   public static StoragePageSpot pageSpot;
   public static long lastTimestampMs;
   public static long timestamp;
   public static final MutableIntState countStateFallback = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableState uiStateGrouped = ComposeStateUtils.mutableStateOf(false);
   public static long lastTimestampMsPrimary;
   public static int count = -1;
   public static int tickCounter;
   public static final MutableState uiStateBound = ComposeStateUtils.mutableStateOf(false);
   public static boolean enabled;
   public static int tickCounterPrimary;
   public static int countPrimary;
   public static StoragePresetsFeature.TimestampHolderPrimary timestampHolderPrimary;
   public static AbstractContainerMenu abstractContainerMenu;
   public static long timestampPrimary;
   public static int countSecondary = -1;
   public static long timestampSecondary;
   public static long timestampFallback;
   public static long timestampExtra;
   public static StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder;
   public static String labelPrimary;
   public static long timestampAux;
   public static final ArrayDeque queuePrimary = new ArrayDeque();
   public static boolean enabledPrimary;
   public static String labelSecondary;
   public static long lastTimestampMsSecondary;
   public static Pair pair;
   public static long timestampNext;
   public static Screen screen;
   public static NamedStorageEntry contextPrimary;
   public static final MutableState uiStateMerged = ComposeStateUtils.mutableStateOf(PanelLayout.COMPANION.getPanelLayout());
   public static final MutableState uiStateParsed = ComposeStateUtils.mutableStateOf(PanelFrame.COMPANION.getPanelFrame());
   public static final StoragePresetsFeature.PanelFrameCache panelFrameCache = new StoragePresetsFeature.PanelFrameCache();
   public static long timestampAlt = ComposeUnits.intSizeZero();
   public static final MutableState uiStateFormatted = ComposeStateUtils.mutableStateOf(null);

   void applyPageKeyHolder(PageKeyHolder pageKeyHolder2, StoragePresetsFeature.PageSpotHolder pageSpotHolder, String str) { StoragePresetsHelpers.applyPageKeyHolder(this, pageKeyHolder2, pageSpotHolder, str); }
   void setUiStateTracked(boolean flag) {
      MutableState state = uiStateTracked;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   void applyContainerScreenHolder(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int index, ContainerInput containerInput) { StoragePresetsSolver.applyContainerScreenHolder(this, containerScreenHolder, idx, index, containerInput); }
   public final boolean isReady() {
      return this.getUiStateActive() != null || this.getUiStateInitial() != null;
   }

   void setUiStateSorted(boolean flag) {
      MutableState state = uiStateSorted;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   long transformTimestamp(long longVal, long longVal2) {
      return longVal2 - timestampFallback > 500L ? 0L : longVal2 - Math.max(longVal, timestampExtra);
   }

   void setUiStateAlt(NamedStorageEntry namedStorageEntry) {
      MutableState state = uiStateAlt;
      state.setValue(namedStorageEntry);
   }

   public final StoragePageKey getUiStateActive() {
      State state = uiStateActive;
      return (StoragePageKey)state.getValue();
   }

   public final StoragePresetsFeature.PageKeyHolderFallback getUiStateCurrent() {
      State state = uiStateCurrent;
      return (StoragePresetsFeature.PageKeyHolderFallback)state.getValue();
   }

   public final StoragePresetsFeature.TimestampHolder getUiStateFinal() {
      State state = uiStateFinal;
      return (StoragePresetsFeature.TimestampHolder)state.getValue();
   }

   void setUiStateFinal(StoragePresetsFeature.TimestampHolder timestampHolder) {
      MutableState state = uiStateFinal;
      state.setValue(timestampHolder);
   }

   void setUiState(StorageSnapshotState storageSnapshotState) {
      MutableState state = uiState;
      state.setValue(storageSnapshotState);
   }

   public final String getUiStateScoped() {
      State state = uiStateScoped;
      return (String)state.getValue();
   }

   public final StoragePageKey getUiStateResolved() {
      State state = uiStateResolved;
      return (StoragePageKey)state.getValue();
   }

   public final StoragePageKey getUiStateExtra() {
      State state = uiStateExtra;
      return (StoragePageKey)state.getValue();
   }

   public final boolean isUiStateLocal() {
      State state = uiStateLocal;
      return (Boolean)state.getValue();
   }

   void setUiStatePrimary(StoragePresetStore storagePresetStore) {
      MutableState state = uiStatePrimary;
      state.setValue(storagePresetStore);
   }

   public final StoragePageKey getUiStateDerived() {
      State state = uiStateDerived;
      return (StoragePageKey)state.getValue();
   }

   boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final boolean isUiStateFallback() {
      State state = uiStateFallback;
      return (Boolean)state.getValue();
   }

   public final int getCountStateSecondary() {
      IntState intState = countStateSecondary;
      return intState.getIntValue();
   }

   boolean isUiStateTracked() {
      State state = uiStateTracked;
      return (Boolean)state.getValue();
   }

   void setUiStateMapped(boolean flag) {
      MutableState state = uiStateMapped;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   void setCountStatePrimary(int idx) {
      MutableIntState intState = countStatePrimary;
      intState.setIntValue(idx);
   }

   void setUiStateIndexed(String str) {
      MutableState state = uiStateIndexed;
      state.setValue(str);
   }

   public final boolean isUiStateSorted() {
      State state = uiStateSorted;
      return (Boolean)state.getValue();
   }

   public final StorageSnapshotState getUiState() {
      State state = uiState;
      return (StorageSnapshotState)state.getValue();
   }

   void setUiStateGrouped(boolean flag) {
      MutableState state = uiStateGrouped;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   boolean isReadyPrimary() { return this.getEnabled() && !this.hasRequiredRole(); }
   void setUiStateAux(Pair pair2) {
      MutableState state = uiStateAux;
      state.setValue(pair2);
   }

   public final void applyPageKey(StoragePageKey storagePageKey, int idx, ItemIdentifierType itemIdentifierType) { StoragePresetsSolver.applyPageKey(this, storagePageKey, idx, itemIdentifierType); }
   public final void applyPageKey(StoragePageKey storagePageKey, String str) { this.getUiStatePrimary().registerStoragePageAlt(storagePageKey, str); }
   void applyAbstractContainerMenu(AbstractContainerMenu abstractContainerMenu2, long longVal) { StoragePresetsSolver.applyAbstractContainerMenu(this, abstractContainerMenu2, longVal); }
   NamedStorageEntry resolveContextForScreen(Screen screen2) { return StoragePresetsSolver.resolveContextForScreen(this, screen2); }
   void setUiStateFiltered(boolean flag) {
      MutableState state = uiStateFiltered;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public final void applyPageKey(StoragePageKey storagePageKey) {
      this.setUiStateResolved(Objects.equals(this.getUiStateResolved(), storagePageKey) ? null : storagePageKey);
      this.requestFocusRefresh();
   }

   public final Integer getUiStatePending() {
      State state = uiStatePending;
      return (Integer)state.getValue();
   }

   void setUiStateScoped(String str) {
      MutableState state = uiStateScoped;
      state.setValue(str);
   }

   void applyPageKeyHolder(PageKeyHolder pageKeyHolder2, String str) { StoragePresetsTasks.applyPageKeyHolder(this, pageKeyHolder2, str); }
   Integer resolveIndexForChestMenu(ChestMenu chestMenu, int idx) { return StoragePresetsSolver.resolveIndexForChestMenu(this, chestMenu, idx); }
   public final void applyLabel(String str) {
      if (Objects.equals(this.getUiStateInitial(), str)) { this.updateStateScoped(); }

      this.getUiStatePrimary().applyTextAlternate(str);
   }

   StoragePresetsFeature.Phase computePhase(AbstractContainerMenu abstractContainerMenu2, PageKeyHolder pageKeyHolder2, StorageOverlayEntry storageOverlayEntry, int idx) { return StoragePresetsHelpers.computePhase(this, abstractContainerMenu2, pageKeyHolder2, storageOverlayEntry, idx); }
   public final void applyCount(int idx, boolean flag) { StoragePresetsSolver.applyCount(this, idx, flag); }
   public final String getUiStateSecondary() {
      State state = uiStateSecondary;
      return (String)state.getValue();
   }

   void setUiStateMerged(PanelLayout panelLayout) {
      MutableState state = uiStateMerged;
      state.setValue(panelLayout);
   }

   public final void applyPageSpot(StoragePageSpot storagePageSpot) { StoragePresetsTasks.applyPageSpot(this, storagePageSpot); }
   public static final String resolvePreset(int idx) {
      return "Preset " + idx;
   }

   void resetState(String str) {
      if (str == null) { this.updateStateFinal(); } else {
         queue.clear();
         if (!Objects.equals(str, "stopped") && !Objects.equals(str, "storage closed")) { NebulaChatLogger.processTextPrimary("Storage", "Couldn't move the item to the hotbar: " + str + "."); }
      }
   }

   void setUiStateDerived(StoragePageKey storagePageKey) {
      MutableState state = uiStateDerived;
      state.setValue(storagePageKey);
   }

   @Subscribe
   public final void onScreenMouseClickedEvent(ScreenMouseClickedEvent screenMouseClickedEvent) { StoragePresetsSolver.onScreenMouseClickedEvent(this, screenMouseClickedEvent); }
   void applyPageKeyHolderAlt(PageKeyHolder pageKeyHolder2, StoragePageKey storagePageKey) { StoragePresetsTasks.applyPageKeyHolderAlt(this, pageKeyHolder2, storagePageKey); }
   public static final InventoryPreset resolvePresetForCount(int idx, PresetItemMatcher presetItemMatcher, InventoryPreset inventoryPreset) { return inventoryPreset.withSlot(idx, new PresetSlot(PresetSlotMatchMode.ITEM, presetItemMatcher)); }
   public final boolean isInactive() {
      return !this.getVanillaKey().isState();
   }

   public final PanelLayout getUiStateMerged() {
      State state = uiStateMerged;
      return (PanelLayout)state.getValue();
   }

   public static final InventoryPreset resolvePresetForCountAlt(int idx, PresetSlotMatchMode presetSlotMatchMode, InventoryPreset inventoryPreset) { return inventoryPreset.withSlot(idx, presetSlotMatchMode == PresetSlotMatchMode.EMPTY ? PresetSlot.COMPANION.getPresetSlotPrimary() : PresetSlot.COMPANION.getPresetSlot()); }
   boolean canHandlePageKeyHolder(PageKeyHolder pageKeyHolder2, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, boolean flag, long longVal) { return StoragePresetsSolver.canHandlePageKeyHolder(this, pageKeyHolder2, abstractContainerMenu2, storagePageKey, flag, longVal); }
   public final PresetItemMatcher getUiStateCached() {
      State state = uiStateCached;
      return (PresetItemMatcher)state.getValue();
   }

   public final void applyLabelPrimary(String str) {
      this.setUiStateLocal(false);
      this.setUiStateScoped(str);
      this.setUiStateDeferred(false);
   }

   public final NamedStorageEntry getUiStateAlt() {
      State state = uiStateAlt;
      return (NamedStorageEntry)state.getValue();
   }

   public final String getUiStateIndexed() {
      State state = uiStateIndexed;
      return (String)state.getValue();
   }

   public final void applyPageKeyPrimary(StoragePageKey storagePageKey) {
      if (Objects.equals(this.getUiStateResolved(), storagePageKey)) { this.setUiStateResolved(null); }

      this.getUiStatePrimary().registerStoragePage(storagePageKey, null);
   }

   public static final InventoryPreset transformPreset(InventoryPreset inventoryPreset) { return InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, null, null, !inventoryPreset.isPinned(), null, 95, null); }
   public final void updateState() {
      this.setUiStateCached(null);
      this.setUiStatePending(null);
   }

   void setCountState(int idx) {
      MutableIntState intState = countState;
      intState.setIntValue(idx);
   }

   public final void applyPageKeyAlt(StoragePageKey storagePageKey, int idx) {
      if (idx >= 0) {
         pageSpot = new StoragePageSpot(storagePageKey, idx);
      } else if (Objects.equals(pageSpot != null ? pageSpot.getKey() : null, storagePageKey)) {
         pageSpot = null;
      }
   }

   public final boolean isReadySecondary() { return this.isUiStateTracked() || !this.getUiState().isState() && !this.isUiStateBound(); }
   public final boolean isUiStateDeferred() {
      State state = uiStateDeferred;
      return (Boolean)state.getValue();
   }

   public final void applyLabelSecondary(String str) {
      this.updateStateAlt();
      this.getUiStatePrimary().applyText(str);
   }

   @Subscribe
   public final void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
      if (rawKeyEvent.getAction() == 1 && MinecraftAccessor.getInstance().gui.screen() == null && this.isReadyPrimary() && !this.isUiStateMapped()) {
         InventoryPreset inventoryPreset = this.resolvePresetForKey(rawKeyEvent.getKey(), KeybindDisplayFormatter.INSTANCE.getCount());
         if (inventoryPreset != null) {
            InventoryPreset inventoryPreset2 = inventoryPreset;
            this.applyLabelAlt(inventoryPreset2.getId());
         }
      }
   }

   @Subscribe
   public final void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) { StoragePresetsSolver.onContainerKeyEvent(this, containerKeyEvent); }
   public final void applyContext(NamedStorageEntry namedStorageEntry) {
      if (!this.isUiStateMapped()) {
         this.updateStateShared();
         this.setUiStateResolved(null);
         if (timestampHolderPrimary == null
            && !Objects.equals(this.getUiStateExtra(), namedStorageEntry)
            && (!Objects.equals(namedStorageEntry, StorageIndexProvider.INSTANCE) || !this.isUiStateNext())) {
            this.setUiStateAlt(namedStorageEntry);
            timestampHolderPrimary = new StoragePresetsFeature.DataHolder(namedStorageEntry, System.currentTimeMillis());
            this.updateStateDeferred();
         }
      }
   }

   void setUiStateNext(boolean flag) {
      MutableState state = uiStateNext;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   void setUiStateShared(Offset offset) {
      MutableState state = uiStateShared;
      state.setValue(offset);
   }

   public final void applyCount(int idx) { StoragePresetsHelpers.applyCount(this, idx); }
   public final void applyLabelFallback(String str) { StoragePresetsSolver.applyLabelFallback(this, str); }

   @Override
   public boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen) {
      return this.isReadyPrimary() && !this.isUiStateFallback() && this.resolveContextForScreen(abstractContainerScreen) != null;
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1623437255);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) { StorageOverlayView.renderSection(composer2, 0); } else { composer2.skipToGroupEnd(); }
      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) { scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StoragePresetsFeature.composeContentPrimary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))); }
   }

   @Override
   public boolean onKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
      if (keyEvent.key() == 70 && keyEvent.hasControlDown()) {
         int countState2 = this.getCountState();
         this.setCountState(countState2 + 1);
         return true;
      } else { return this.canHandleKeyEventPrimary(keyEvent); }
   }

   @Override
   public void renderTopBar(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2129287810);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) { StorageOverlayView.renderSectionSecondary(composer2, 0); } else { composer2.skipToGroupEnd(); }
      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) { scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StoragePresetsFeature.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))); }
   }

   @Override
   public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
      return this.isReadyPrimary() && this.resolveContextForScreen(abstractContainerScreen) != null;
   }

   void applyLabel(String str, Keybind keybind) {
      Keybind keybind2 = keybind != null ? keybind.getKeybind() : null;
      if (keybind2 != null) { INSTANCE.getUiStatePrimary().processKeybind(keybind2, ((kotlin.jvm.functions.Function1) arg -> StoragePresetsFeature.matchesLabel(str, arg))); }

      this.getUiStatePrimary().processTextPrimary(str, ((kotlin.jvm.functions.Function1) presetCategory -> StoragePresetsFeature.computePresetCategory(keybind2, (PresetCategory) presetCategory)));
   }

   public static final Integer resolveIndexForFunctionPrimary(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   @Override
   public void renderSidePanel(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-193488222);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) { InventoryPresetsView.renderSection(composer2, 0); } else { composer2.skipToGroupEnd(); }
      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) { scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StoragePresetsFeature.composeContentSecondary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))); }
   }

   public final void applyLabelExtra(String str) { this.getUiStatePrimary().processTextPrimary(str, ((kotlin.jvm.functions.Function1) presetCategory -> StoragePresetsFeature.transformPresetCategory((PresetCategory) presetCategory))); }
   public final StoragePresetsFeature.PageKeyHolderPrimary getUiStateFormatted() {
      State state = uiStateFormatted;
      return (StoragePresetsFeature.PageKeyHolderPrimary)state.getValue();
   }

   public final int getCountStatePrimary() {
      IntState intState = countStatePrimary;
      return intState.getIntValue();
   }

   public final void applyPageKeyPrimary(StoragePageKey storagePageKey, int idx) { StoragePresetsSolver.applyPageKeyPrimary(this, storagePageKey, idx); }
   boolean canHandleKeyEvent(KeyEvent keyEvent) {
      if (this.isReadyPrimary() && !this.isUiStateMapped() && !this.hasActiveFocus() && !this.isUiStateLocal() && !this.isUiStateDeferred()) {
         InventoryPreset inventoryPreset = this.resolvePresetForKey(InputConstants.getKey(keyEvent), keyEvent.modifiers());
         if (inventoryPreset == null) {
            return false;
         } else {
            InventoryPreset inventoryPreset2 = inventoryPreset;
            this.applyLabelAlt(inventoryPreset2.getId());
            return true;
         }
      } else {
         return false;
      }
   }

   public static final CharSequence resolveTextForContext(PresetItemMatcher presetItemMatcher) {
      return PresetItemMatcher.COMPANION.extractCleanName(presetItemMatcher.getPreviewStack());
   }

   static final List resolveItemsForEntries(ArrayList list, PresetDiffPlan presetDiffPlan, AbstractContainerMenu abstractContainerMenu2, ItemStackKey itemStackKey) { return StoragePresetsSolver.resolveItemsForEntries(list, presetDiffPlan, abstractContainerMenu2, itemStackKey); }
   public static final InventoryPreset resolvePresetForCountPrimary(int idx, PresetItemMatcher presetItemMatcher, InventoryPreset inventoryPreset) { return inventoryPreset.withSlot(idx, new PresetSlot(PresetSlotMatchMode.ITEM, presetItemMatcher)); }


   void setUiStatePending(Integer intVal) {
      MutableState state = uiStatePending;
      state.setValue(intVal);
   }

   void setUiStateExtra(StoragePageKey storagePageKey) {
      MutableState state = uiStateExtra;
      state.setValue(storagePageKey);
   }

   public final void updateStatePrimary() {
      this.setUiStateActive(null);
      this.updateState();
      this.setUiStateCurrent(null);
   }

   boolean isUiStateBound() {
      State state = uiStateBound;
      return (Boolean)state.getValue();
   }

   public static final InventoryPreset resolvePresetForLabel(String str, InventoryPreset inventoryPreset) { return InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, null, null, false, str, 63, null); }
   public static final Unit composeContent(StoragePresetsFeature presetsInfoFeature, int idx, Composer composer, int changed) {
      presetsInfoFeature.renderTopBar(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   void setUiStateResolved(StoragePageKey storagePageKey) {
      MutableState state = uiStateResolved;
      state.setValue(storagePageKey);
   }

   public final void applyItems(List list) { this.getUiStatePrimary().applyItemsPrimary(list); }
   public final void applyItemsPrimary(List list) { this.getUiStatePrimary().applyItems(list); }
   void setCountStateSecondary(int idx) {
      MutableIntState intState = countStateSecondary;
      intState.setIntValue(idx);
   }

   public static final InventoryPreset resolvePresetForIndex(Integer intVal, PresetSlot presetSlot, int idx, InventoryPreset inventoryPreset) { return inventoryPreset.withSlot(intVal, presetSlot).withSlot(idx, inventoryPreset.getSlotOrAny(intVal)); }
   void applyPageKeyHolderAlt(PageKeyHolder pageKeyHolder2, StoragePresetsFeature.PresetHolder presetHolder, String str) { StoragePresetsTasks.applyPageKeyHolderAlt(this, pageKeyHolder2, presetHolder, str); }
   public final void applyCountAlt(int idx, PresetSlotMatchMode presetSlotMatchMode) {
      String uiStateInitial2 = this.getUiStateInitial();
      if (uiStateInitial2 != null) {
         String str = uiStateInitial2;
         this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForCountAlt(idx, presetSlotMatchMode, (InventoryPreset) inventoryPreset)));
         this.setUiStateFinal(null);
      }
   }

   public final void applyPageKeyAlt(StoragePageKey storagePageKey, int idx, boolean flag) { StoragePresetsTasks.applyPageKeyAlt(this, storagePageKey, idx, flag); }
   public static final InventoryPreset resolvePresetForKeybind(Keybind keybind, InventoryPreset inventoryPreset) { return InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, keybind, null, false, null, 119, null); }
   public final SnapshotStateList getStateList() {
      return stateList;
   }

   public final boolean isUiStateMapped() {
      State state = uiStateMapped;
      return (Boolean)state.getValue();
   }

   void setUiStateCurrent(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback) {
      MutableState state = uiStateCurrent;
      state.setValue(pageKeyHolderFallback);
   }

   public final void applyTimestamp(long longVal) {
      if (this.getUiStateInitial() != null) {
         this.requestFocusRefresh();
         this.setUiStateShared(ComposeUnits.offsetBox(longVal));
      }
   }

   public final void updateStateSecondary() { this.setUiStateCurrent(null); }
   void setUiStateDeferred(boolean flag) {
      MutableState state = uiStateDeferred;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void applyLabelAlt(String str, String str2) { this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForLabelPrimary(str2, (InventoryPreset) inventoryPreset))); }


   public final void updateStateFallback() {
      this.setUiStateScoped(null);
      this.setUiStateDeferred(false);
      this.requestFocusRefresh();
   }



   public final void applyPageKeySecondary(StoragePageKey storagePageKey) { this.getUiStatePrimary().registerStoragePage(storagePageKey); }
   public final List getItems() {
      this.updateStateAlt();
      return this.getUiStatePrimary().getPrimaryObservableList();
   }

   // $VF: Extended synchronized range to monitorexit
   long transformTimestamp(long longVal) {
      ArrayDeque arrayDeque = queuePrimary;
      synchronized (arrayDeque) {

         while (!queuePrimary.isEmpty() && longVal - ((Number)queuePrimary.first()).longValue() >= 10000L) { queuePrimary.removeFirst(); }

         return queuePrimary.size() < 8 ? 0L : ((Number)queuePrimary.get(queuePrimary.size() - 8)).longValue() + 10000L - longVal;
      }
   }

   public final void updateStateExtra() {
      this.setUiStateLocal(!this.isUiStateLocal());
      this.requestFocusRefresh();
   }

   public final void updateStateAux() {
      this.setUiStateDerived(null);
      this.requestFocusRefresh();
   }

   public final void updateStateNext() {
      if (this.isReadyPrimary() && timestampHolderPrimary == null && !this.isReadySecondary() && !this.isUiStateMapped()) {
         this.getUiState().resetState();
         this.setUiStateTracked(true);
         this.setUiStateBound(false);
         this.updateStateDeferred();
      }
   }

   public final boolean isUiStateNext() {
      State state = uiStateNext;
      return (Boolean)state.getValue();
   }

   void setUiStateBound(boolean flag) {
      MutableState state = uiStateBound;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   void updateStateAlt() {
      String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      if (extended_text.length() != 0 && !Objects.equals(extended_text, label) && MinecraftAccessor.getPlayer() != null) {
         this.updateStateLocal();
         label = extended_text;
         this.setUiState(StorageCacheStore.INSTANCE.resolveStorageCache(extended_text));
         this.setUiStatePrimary(StorageCacheStore.INSTANCE.resolveStoragePrefs(extended_text));
      }
   }

   public static final PresetCategory resolvePresetCategoryForLabel(String str, PresetCategory presetCategory) { return PresetCategory.copyWithDefaults(presetCategory, null, str, null, false, 13, null); }
   public final boolean isUiStateFiltered() {
      State state = uiStateFiltered;
      return (Boolean)state.getValue();
   }

   public final void applyLabelAux(String str) { this.getUiStatePrimary().applyTextFallback(str); }
   public final Pair getUiStateAux() {
      State state = uiStateAux;
      return (Pair)state.getValue();
   }

   Keybind getVanillaKey() {
      return (Keybind)vanillaKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   void setCountStateFallback(int idx) {
      MutableIntState intState = countStateFallback;
      intState.setIntValue(idx);
   }

   public final void updateStateActive() { StoragePresetsHelpers.updateStateActive(this); }
   public static void processPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, StoragePageSpot storagePageSpot, int idx, Object obj) {
      if ((idx & 1) != 0) {
         storagePageSpot = null;
      }

      presetsInfoFeature.applyPageSpot(storagePageSpot);
   }

   Number getMaxClicksPerTick() {
      return (Number)maxClicksPerTickSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final int getCountState() {
      IntState intState = countState;
      return intState.getIntValue();
   }

   void applyContainerScreenHolder(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, StoragePresetsFeature.PageKeyHolderSecondary pageKeyHolderSecondary, long longVal) { StoragePresetsHelpers.applyContainerScreenHolder(this, containerScreenHolder, pageKeyHolderSecondary, longVal); }
   void applyPageKeyHolder(PageKeyHolder pageKeyHolder2) {
      int countExtra = pageKeyHolder2.getCountExtra();
      pageKeyHolder2.setCountExtra(countExtra + 1);
      countExtra = pageKeyHolder2.getCountFallback();
      pageKeyHolder2.setCountFallback(countExtra + 1);
      lastTimestampMsPrimary = System.currentTimeMillis();
      if (count != tickCounterPrimary) {
         count = tickCounterPrimary;
         tickCounter = 0;
      }

      countExtra = tickCounter++;
   }

   void applyContainerScreenHolder(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, long longVal) { StoragePresetsTasks.applyContainerScreenHolder(this, containerScreenHolder, longVal); }
   public final String getUiStateInitial() {
      State state = uiStateInitial;
      return (String)state.getValue();
   }

   public final boolean isInactivePrimary() {
      return !this.isReadySecondary() && (!this.getUiState().isStatePrimary() || !this.getUiState().getItems().isEmpty());
   }

   public static final Integer resolveIndexForCount(int idx) {
      return idx + 1;
   }

   boolean isReadyFallback() {
      SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[3];
      stages[0] = SkyBlockProfileTracker.Stage.DUNGEON;
      stages[1] = SkyBlockProfileTracker.Stage.THE_RIFT;
      stages[2] = SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW;
      return !SetsKt.setOf(stages).contains(SkyBlockProfileTracker.INSTANCE.getEntry());
   }

   void setUiStateFormatted(StoragePresetsFeature.PageKeyHolderPrimary pageKeyHolderPrimary) {
      MutableState state = uiStateFormatted;
      state.setValue(pageKeyHolderPrimary);
   }

   StorageOverlayEntry getContext() { return StoragePresetsHelpers.getContext(this); }
   public final PanelFrame getUiStateParsed() {
      State state = uiStateParsed;
      return (PanelFrame)state.getValue();
   }

   public final void updateStateCached() { this.setUiStateFinal(null); }
   void applyLabelPrimary(String str, Keybind keybind) {
      Keybind keybind2 = keybind != null ? keybind.getKeybind() : null;
      if (keybind2 != null) { INSTANCE.getUiStatePrimary().processKeybind(keybind2, ((kotlin.jvm.functions.Function1) arg -> StoragePresetsFeature.matchesLabelPrimary(str, arg))); }

      this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForKeybind(keybind2, (InventoryPreset) inventoryPreset)));
   }

   public final void setUiStateSecondary(String str) {
      MutableState state = uiStateSecondary;
      state.setValue(str);
   }

   boolean canHandleKeyEventPrimary(KeyEvent keyEvent) { return StoragePresetsTasks.canHandleKeyEventPrimary(this, keyEvent); }
   StoragePageKey computePageKey(PageKeyHolder pageKeyHolder2, StoragePageKey storagePageKey) { return StoragePresetsTasks.computePageKey(this, pageKeyHolder2, storagePageKey); }
   StoragePresetsFeature.Phase computePhase(AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, PageKeyHolder pageKeyHolder2) { return StoragePresetsHelpers.computePhase(this, abstractContainerMenu2, storagePageKey, pageKeyHolder2); }
   void applyLabelNext(String str) { StoragePresetsSolver.applyLabelNext(this, str); }
   void setUiStateCached(PresetItemMatcher presetItemMatcher) {
      MutableState state = uiStateCached;
      state.setValue(presetItemMatcher);
   }

   public static final Unit composeContentPrimary(StoragePresetsFeature presetsInfoFeature, int idx, Composer composer, int changed) {
      presetsInfoFeature.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final void applyLabelPrimaryAlt(String str, String str2) {
      this.setUiStateShared(null);
      this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForLabel(str2, (InventoryPreset) inventoryPreset)));
   }

   boolean canHandlePageKey(StoragePageKey storagePageKey, int idx) { return StoragePresetsSolver.canHandlePageKey(this, storagePageKey, idx); }
   public final void applyCountExtra(int idx, long longVal) {
      if (this.getUiStateInitial() != null && idx != 8) {
         this.updateState();
         this.setUiStateFinal(new StoragePresetsFeature.TimestampHolder(idx, longVal, null));
      }
   }

   public static final Integer resolveIndexForItemStack(ItemStack stack, ItemStackKey itemStackKey, Integer intVal) {
      Integer intVal2 = intVal - stack.getCount();
      int idx = intVal2.intValue();
      return idx > 0 ? intVal2 : null;
   }

   void setUiStateFallback(boolean flag) {
      MutableState state = uiStateFallback;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   boolean canHandleTimestamp(long longVal) {
      int idx = this.getClickDelay().intValue();
      if (idx > 0) {
         return longVal - lastTimestampMsPrimary >= (long)idx;
      } else {
         return (count != tickCounterPrimary) || (tickCounter < this.getMaxClicksPerTick().intValue());
      }
   }

   List getItemsPrimary() { return StoragePresetsSolver.getItemsPrimary(this); }
   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean matchesTimestamp(long longVal, StoragePresetsFeature.PageKeyHolderExtra pageKeyHolderExtra) {
      return longVal - pageKeyHolderExtra.getTimestamp() > 300000000L;
   }

   public final int getCountStateFallback() {
      IntState intState = countStateFallback;
      return intState.getIntValue();
   }

   void setUiStateParsed(PanelFrame panelFrame) {
      MutableState state = uiStateParsed;
      state.setValue(panelFrame);
   }

   void setUiStateInitial(String str) {
      MutableState state = uiStateInitial;
      state.setValue(str);
   }


   void setUiStateActive(StoragePageKey storagePageKey) {
      MutableState state = uiStateActive;
      state.setValue(storagePageKey);
   }

   public final String resolveLabelForContext(PresetItemMatcher presetItemMatcher) { return StoragePresetsHelpers.resolveLabelForContext(this, presetItemMatcher); }
   public static final boolean matchesLabel(String str, Object obj) {
      return obj instanceof PresetCategory && Objects.equals(((PresetCategory)obj).getId(), str);
   }

   void setUiStateLocal(boolean flag) {
      MutableState state = uiStateLocal;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void applyPageKeyExtra(StoragePageKey storagePageKey, StorageSortAction storageSortAction) {
      if (!this.isUiStateMapped()) { this.getUiStatePrimary().registerStoragePage(storagePageKey, storageSortAction, (List)this.getUiState().getObservableMap().get(storagePageKey)); }
   }

   public final void updateStatePending() {
      this.setUiStateDeferred(!this.isUiStateDeferred());
      this.requestFocusRefresh();
   }

   public static final Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, int idx, Composer composer, int changed) {
      presetsInfoFeature.renderSidePanel(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final StoragePresetStore getUiStatePrimary() {
      State state = uiStatePrimary;
      return (StoragePresetStore)state.getValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return storageCategory;
   }


   @Subscribe
   public final void onPost(MinecraftTickEvent.Post post) { StoragePresetsHelpers.onPost(this, post); }








   public static final InventoryPreset resolvePresetForEnabled(boolean flag, List list, InventoryPreset inventoryPreset) { return StoragePresetsHelpers.resolvePresetForEnabled(flag, list, inventoryPreset); }


   public static final Integer resolveIndexForItemStackPrimary(ItemStack stack, ItemStackKey itemStackKey, Integer intVal) {
      Integer intVal2 = intVal - stack.getCount();
      int idx = intVal2.intValue();
      return idx > 0 ? intVal2 : null;
   }


   public static final boolean matchesLabelPrimary(String str, Object obj) {
      return obj instanceof InventoryPreset && Objects.equals(((InventoryPreset)obj).getId(), str);
   }

   public final void applyPageKeySecondary(StoragePageKey storagePageKey, int idx) { StoragePresetsHelpers.applyPageKeySecondary(this, storagePageKey, idx); }
   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled() || INSTANCE.getClickDelay().intValue() != 0;
   }

   public final boolean canHandlePageKey(StoragePageKey storagePageKey, int idx, boolean flag) { return StoragePresetsSolver.canHandlePageKey(this, storagePageKey, idx, flag); }
   boolean canHandlePageKeyHolder(PageKeyHolder pageKeyHolder2) { return StoragePresetsHelpers.canHandlePageKeyHolder(this, pageKeyHolder2); }
   boolean canHandlePageKeyHolder(PageKeyHolder pageKeyHolder2, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, long longVal) { return StoragePresetsHelpers.canHandlePageKeyHolder(this, pageKeyHolder2, abstractContainerMenu2, storagePageKey, longVal); }
   public static final Integer resolveIndexForCountPrimary(int idx) {
      return idx + 1;
   }

   // $VF: Extended synchronized range to monitorexit
   @Subscribe
   public final void onSend(PacketEvent.Send send) { StoragePresetsSolver.onSend(this, send); }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (pre.getPacket() instanceof ClientboundContainerClosePacket && System.currentTimeMillis() <= timestamp) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen && player2.containerMenu == player2.inventoryMenu) { pre.cancel(); }
         }
      }
   }

   public final Offset getUiStateShared() {
      State state = uiStateShared;
      return (Offset)state.getValue();
   }

   public static final void processPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature) { presetsInfoFeature.updateStateLocal(); }
   StoragePresetsFeature.ContainerScreenHolder getContainerScreenHolder() { return StoragePresetsSolver.getContainerScreenHolder(this); }

   @Override
   public Integer getSlotHighlightColor(AbstractContainerScreen abstractContainerScreen, long longVal) {
      boolean flag = Objects.equals(this.getUiStateMerged(), PanelLayout.COMPANION.getPanelLayout())
         || !ComposeTextUnitReflectBridge.IntSize_equals_impl0(longVal, timestampAlt);
      timestampAlt = longVal;
      this.setUiStateMerged(StorageOverlayView.computePanelLayout(longVal, this.getUiStateMerged()));
      this.setUiStateParsed(panelFrameCache.computePanelFrame(this.getUiStateMerged(), System.nanoTime(), flag));
      return this.getUiStateParsed().getHeight();
   }

   public final void applyPageKeyFallback(StoragePageKey storagePageKey) {
      this.setUiStateDerived(null);
      this.applyPageKey(storagePageKey);
   }

   public final void applyEnabled(boolean flag) { StoragePresetsHelpers.applyEnabled(this, flag); }
   public static final String resolveCategory(int idx) {
      return "Category " + idx;
   }

   static {
ContainerOverlayRegistry.INSTANCE.getOverlays().add(INSTANCE);
      ContainerOverlayRegistry.INSTANCE.getOverlays().add(PresetOverlayWindow.INSTANCE);
      ShutdownHookManager.INSTANCE.registerCloseHook(new StoragePresetsFeature.AsyncTask(null));
   }

   public final void applyPageKeyExtra(StoragePageKey storagePageKey) {
      if (!this.isUiStateMapped()) {
         this.setUiStateResolved(null);
         this.setUiStateDerived(storagePageKey);
      }
   }

   Number getClickDelay() {
      return (Number)clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   void updateStateCurrent() {
      timestampHolderPrimary = null;
      this.setUiStateAux(null);
      this.setUiStateAlt(null);
   }

   public static final Unit onEnabled(boolean flag) {
      if (!flag) { INSTANCE.resetState(); }

      return Unit.INSTANCE;
   }

   public final void applyLabelAlt(String str) { StoragePresetsTasks.applyLabelAlt(this, str); }
   void applyAbstractContainerMenu(AbstractContainerMenu abstractContainerMenu2, int idx, int index, ContainerInput containerInput) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
         if (gameMode != null) { gameMode.handleContainerInput(abstractContainerMenu2.containerId, idx, index, containerInput, player2); }

         countSecondary = tickCounterPrimary;
      }
   }

   public final void applyLabelSecondary(String str, String str2) { this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForLabelSecondary(str2, (InventoryPreset) inventoryPreset))); }
   void applyPageKeyHolderExtra(PageKeyHolder pageKeyHolder2, long longVal) { StoragePresetsTasks.applyPageKeyHolderExtra(this, pageKeyHolder2, longVal); }
   public final void applyLabelActive(String str) {
      InventoryPreset inventoryPreset = this.getUiStatePrimary().resolveTextPrimary(str);
      if (inventoryPreset != null) {
         InventoryPreset inventoryPreset2 = inventoryPreset;
         this.getUiStatePrimary()
            .processTarget(
               InventoryPreset.copyWithDefaults(inventoryPreset2, UUID.randomUUID().toString(), inventoryPreset2.getName() + " copy", null, null, null, false, null, 116, null),
               str
            );
      }
   }

   void applyPageKeyHolder(
      PageKeyHolder pageKeyHolder2,
      StoragePresetsFeature.PresetHolder presetHolder,
      AbstractContainerMenu abstractContainerMenu2,
      NamedStorageEntry namedStorageEntry,
      StoragePageKey storagePageKey,
      long longVal
   ) { StoragePresetsHelpers.applyPageKeyHolder(this, pageKeyHolder2, presetHolder, abstractContainerMenu2, namedStorageEntry, storagePageKey, longVal); }
   StoragePresetsFeature.Phase computePhase(
      AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, PageKeyHolder pageKeyHolder2, boolean flag, boolean flag2
   ) { return StoragePresetsTasks.computePhase(this, abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, flag2); }
   void applyPageKeyHolderPrimary(PageKeyHolder pageKeyHolder2) { StoragePresetsHelpers.applyPageKeyHolderPrimary(this, pageKeyHolder2); }
   void applyItemStack(ItemStack stack) { StoragePresetsTasks.applyItemStack(this, stack); }
   public final boolean isReadyExtra() { return this.isReadyPrimary(); }
   public final boolean isUiStateGrouped() {
      State state = uiStateGrouped;
      return (Boolean)state.getValue();
   }


   void applyContainerScreenHolder(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder) { StoragePresetsSolver.applyContainerScreenHolder(this, containerScreenHolder); }
   public static final PresetCategory transformPresetCategory(PresetCategory presetCategory) { return PresetCategory.copyWithDefaults(presetCategory, null, null, null, !presetCategory.isPinned(), 7, null); }
   Pair computePair(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, NamedStorageEntry namedStorageEntry) { return StoragePresetsHelpers.computePair(this, containerScreenHolder, namedStorageEntry); }
   public final void updateStateInitial() { StoragePresetsHelpers.updateStateInitial(this); }
   public final void applyPageKeyAux(StoragePageKey storagePageKey) {
      if (!this.isUiStateMapped()) {
         List list = (List)this.getUiState().getObservableMap().get(storagePageKey);
         if (list != null) {
            List list2 = list;
            INSTANCE.getUiStatePrimary().processStoragePageAlt(storagePageKey, list2);
         }
      }
   }

   Integer resolveIndexForChestMenu(ChestMenu chestMenu) { return StoragePresetsHelpers.resolveIndexForChestMenu(this, chestMenu); }
   void updateStateFinal() {
      while (!this.isUiStateMapped() && timestampHolderPrimary == null) {
         StoragePresetsFeature.DataHolderPrimary dataHolderPrimary = (StoragePresetsFeature.DataHolderPrimary)queue.removeFirstOrNull();
         if (dataHolderPrimary == null) {
            return;
         }

         StoragePresetsFeature.DataHolderPrimary dataHolderPrimary2 = dataHolderPrimary;
         this.applyDataHolderPrimary(dataHolderPrimary2);
      }
   }

   public final void applyPageKeyFallback(StoragePageKey storagePageKey, int idx) {
      this.getUiStatePrimary().processStoragePageAlt(storagePageKey, idx, null);
      this.setUiStateCurrent(null);
   }

   void applyPageKeyHolderSecondary(PageKeyHolder pageKeyHolder2) { StoragePresetsHelpers.applyPageKeyHolderSecondary(this, pageKeyHolder2); }
   public final void applyPageKeyExtra(StoragePageKey storagePageKey, int idx, long longVal) {
      if (Objects.equals(this.getUiStateActive(), storagePageKey)) {
         this.updateState();
         this.setUiStateCurrent(new StoragePresetsFeature.PageKeyHolderFallback(storagePageKey, idx, longVal, null));
      }
   }

   void updateStateLocal() {
      StorageCacheStore.INSTANCE.applyLabel(label, this.getUiState());
      StorageCacheStore.INSTANCE.applyLabelAlt(label, this.getUiStatePrimary());
   }

   void updateStateShared() {
      if (this.isReadySecondary()) {
         this.setUiStateTracked(false);
         this.setUiStateBound(true);
      }
   }

   void resetState() { StoragePresetsHelpers.resetState(this); }

   @Subscribe
   public final void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) { StoragePresetsSolver.onRenderScreenEvent(this, renderScreenEvent); }
   void applyPageKey(StoragePageKey storagePageKey, int idx, AbstractContainerMenu abstractContainerMenu2, int index, int offset, ContainerInput containerInput) {
      if (CustomInventoryFeature.INSTANCE.isReady()
         && CustomInventoryFeature.INSTANCE.canHandleContainerInput(containerInput, offset, ((Slot)abstractContainerMenu2.slots.get(index)).hasItem(), !abstractContainerMenu2.getCarried().isEmpty())) {
         long nowNanos = System.nanoTime();
         CollectionsKt.removeAll(stateList, ((kotlin.jvm.functions.Function1) pageKeyHolderExtra -> StoragePresetsFeature.matchesTimestampPrimary(nowNanos, (StoragePresetsFeature.PageKeyHolderExtra) pageKeyHolderExtra)));
         stateList.add(new StoragePresetsFeature.PageKeyHolderExtra(storagePageKey, idx, nowNanos));
      }
   }

   public final void updateStateScoped() {
      if (this.getUiStateInitial() != null) {
         this.setUiStateInitial(null);
         this.setUiStateFinal(null);
         this.setUiStateShared(null);
         this.setUiStateLocal(false);
         this.updateState();
      }
   }

   void updateStateDeferred() { StoragePresetsHelpers.updateStateDeferred(this); }
   public final String getLabel() { return this.getVanillaKey().getText(); }
   public final void applyPageKeyNext(StoragePageKey storagePageKey) { StoragePresetsSolver.applyPageKeyNext(this, storagePageKey); }

   @Subscribe
   public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) { StoragePresetsHelpers.onScreenOpenEvent(this, screenOpenEvent); }
   public final void updateStateDerived() {
      if (pageKeyHolder != null) { pageKeyHolder.setEnabledFallback(true); }

      if (this.getContainerScreenHolder() != null) { this.updateStateDeferred(); } else if (pageKeyHolder != null) {
         PageKeyHolder pageKeyHolder2 = pageKeyHolder;
         INSTANCE.applyPageKeyHolderExtra(pageKeyHolder2, System.currentTimeMillis());
      }
   }

   void updateStateResolved() {
      enabled = true;
      int countStatePrimary2 = this.getCountStatePrimary();
      this.setCountStatePrimary(countStatePrimary2 + 1);
      this.setUiStateFallback(false);
      this.setUiStateMerged(PanelLayout.COMPANION.getPanelLayout());
      this.setUiStateSecondary("");
      this.setUiStateResolved(null);
      this.setUiStateBound(false);
      pair = null;
      this.updateStateAlt();
   }

   void applyContainerScreenHolderPrimary(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int index, ContainerInput containerInput) { this.applyAbstractContainerMenu(containerScreenHolder.getChestMenu(), idx, index, containerInput); }
   void applyAbstractContainerMenuPrimary(AbstractContainerMenu abstractContainerMenu2, int idx, int index, ContainerInput containerInput) { StoragePresetsHelpers.applyAbstractContainerMenuPrimary(this, abstractContainerMenu2, idx, index, containerInput); }
   void applyContainerScreenHolderSecondary(StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int index, ContainerInput containerInput) { this.applyAbstractContainerMenuPrimary(containerScreenHolder.getChestMenu(), idx, index, containerInput); }

   @Subscribe
   public final void onPostAlt(PacketProcessEvent.Post post) { StoragePresetsHelpers.onPostAlt(this, post); }
   public final void applyCountPrimary(int idx) { StoragePresetsSolver.applyCountPrimary(this, idx); }
   public static final boolean matchesTimestampPrimary(long longVal, StoragePresetsFeature.PageKeyHolderExtra pageKeyHolderExtra) {
      return longVal - pageKeyHolderExtra.getTimestamp() > 300000000L;
   }

   void applyContext(NamedStorageEntry namedStorageEntry, long longVal) { StoragePresetsHelpers.applyContext(this, namedStorageEntry, longVal); }
   public final StoragePageKey resolvePageKeyForFunction(Function1 callback) { return StoragePresetsHelpers.resolvePageKeyForFunction(this, callback); }
   public final void updateStateTracked() { StoragePresetsHelpers.updateStateTracked(this); }
   public final void applyCountSecondary(int idx, ItemIdentifierType itemIdentifierType) { StoragePresetsSolver.applyCountSecondary(this, idx, itemIdentifierType); }
   public final void applyLabelFallback(String str, String str2) { this.getUiStatePrimary().processTextPrimary(str, ((kotlin.jvm.functions.Function1) presetCategory -> StoragePresetsFeature.resolvePresetCategoryForLabel(str2, (PresetCategory) presetCategory))); }
   public final void applyEnabledPrimary(boolean flag) {
      String uiStateInitial2 = this.getUiStateInitial();
      if (uiStateInitial2 != null) {
         String str = uiStateInitial2;
         List itemsPrimary = this.getItemsPrimary();
         if (itemsPrimary != null) {
            List list = itemsPrimary;
            this.updateState();
            this.setUiStateFinal(null);
            this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForEnabled(flag, list, (InventoryPreset) inventoryPreset)));
         }
      }
   }

   StoragePresetsFeature.Phase computePhaseAlt(AbstractContainerMenu abstractContainerMenu2, PageKeyHolder pageKeyHolder2, int idx, int index) {
      this.setCountStateFallback(RangesKt.coerceAtLeast(this.getCountStateFallback() - 1, 0));
      this.applyAbstractContainerMenuPrimary(abstractContainerMenu2, idx, index, ContainerInput.SWAP);
      this.applyPageKeyHolder(pageKeyHolder2);
      return StoragePresetsFeature.Phase.CLICKED;
   }

   public final void applyLabelCached(String str) {
      if (Objects.equals(this.getUiStateScoped(), str)) { this.updateStateFallback(); }

      this.getUiStatePrimary().applyTextSecondary(str);
   }

   public static final PresetCategory computePresetCategory(Keybind keybind, PresetCategory presetCategory) { return PresetCategory.copyWithDefaults(presetCategory, null, null, keybind, false, 11, null); }

   static final ItemStack computeItemStack(AbstractContainerMenu abstractContainerMenu2, int idx) {
      return ((Slot)abstractContainerMenu2.slots.get(idx)).getItem();
   }

   void applyDataHolderPrimary(StoragePresetsFeature.DataHolderPrimary dataHolderPrimary) { StoragePresetsHelpers.applyDataHolderPrimary(this, dataHolderPrimary); }
   public static StoragePresetsFeature.Phase computePhase(
      StoragePresetsFeature presetsInfoFeature,
      AbstractContainerMenu abstractContainerMenu2,
      StoragePageKey storagePageKey,
      PageKeyHolder pageKeyHolder2,
      boolean flag,
      boolean flag2,
      int idx,
      Object obj
   ) { return StoragePresetsSolver.computePhase(presetsInfoFeature, abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, flag2, idx, obj); }
   public final void updateStateMapped() { this.setUiStateShared(null); }
   public static final InventoryPreset resolvePresetForLabelPrimary(String str, InventoryPreset inventoryPreset) { return InventoryPreset.copyWithDefaults(inventoryPreset, null, str, null, null, null, false, null, 125, null); }
   boolean canHandleKeyEventSecondary(KeyEvent keyEvent) { return StoragePresetsHelpers.canHandleKeyEventSecondary(this, keyEvent); }
   public static final InventoryPreset resolvePresetForLabelSecondary(String str, InventoryPreset inventoryPreset) { return InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, null, str, false, null, 111, null); }
   public final void applyLabelPending(String str) { this.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.transformPreset((InventoryPreset) inventoryPreset))); }
   public static final Integer resolveIndexForFunctionSecondary(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   static final boolean matchesEntries(ArrayList list, PresetDiffPlan presetDiffPlan, AbstractContainerMenu abstractContainerMenu2, ItemStack stack) { return StoragePresetsHelpers.matchesEntries(list, presetDiffPlan, abstractContainerMenu2, stack); }
   public static final CharSequence resolveTextForContextPrimary(PresetItemMatcher presetItemMatcher) {
      return PresetItemMatcher.COMPANION.extractCleanName(presetItemMatcher.getPreviewStack());
   }

   InventoryPreset resolvePresetForKey(Key key, int idx) { return StoragePresetsHelpers.resolvePresetForKey(this, key, idx); }
   public static final class PlusRef extends FunctionReferenceImpl implements Function2 {
      public static final StoragePresetsFeature.PlusRef INSTANCE = new StoragePresetsFeature.PlusRef();

      public PlusRef() {
         super(2, int.class, "plus", "plus(I)I", 0);
      }

      public final Integer resolveIndexForCount(int idx, int index) {
         return idx + index;
      }

      @Override
      public Object invoke(Object obj, Object obj2) { return this.resolveIndexForCount(((Number)obj).intValue(), ((Number)obj2).intValue()); }
   }


   public static final class DataHolder extends StoragePresetsFeature.TimestampHolderPrimary {
      public final NamedStorageEntry context;

      public DataHolder(NamedStorageEntry context2, long longVal) {
         super(longVal, null);
         this.context = context2;
      }

      public final NamedStorageEntry getContext() {
         return this.context;
      }
   }

   public static final class TimestampHolder {
      public final int count;
      public final long timestamp;
      public static final int COUNT = 0;

      public final int getCount() {
         return this.count;
      }

      public TimestampHolder(int count2, long timestamp2) {
         this.count = count2;
         this.timestamp = timestamp2;
      }

      public TimestampHolder(int idx, long longVal, DefaultConstructorMarker defaultMarker) {
         this(idx, longVal);
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }


   public static final class PageKeyHolderPrimary {
      public final StoragePageKey pageKey;
      public final int count;
      public final boolean enabled;
      public final SnapshotStateList stateList;
      public static final int COUNT = StoragePageKey.COMPOSE_STABILITY;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public PageKeyHolderPrimary(StoragePageKey pageKey2, int count2, boolean enabled2) {
         this.pageKey = pageKey2;
         this.count = count2;
         this.enabled = enabled2;
         this.stateList = SnapshotStateKt.mutableStateListOf();
      }

      public final int getCount() {
         return this.count;
      }

      public final SnapshotStateList getStateList() {
         return this.stateList;
      }

      public final StoragePageKey getPageKey() {
         return this.pageKey;
      }
   }

   public static final class PageKeyHolderSecondary extends StoragePresetsFeature.TimestampHolderPrimary {
      public final StoragePageKey pageKey;
      public final int count;
      public final int countPrimary;
      public final ContainerInput containerInput;
      public int countSecondary;
      public boolean enabled;

      public final int getCountSecondary() {
         return this.countSecondary;
      }

      public final ContainerInput getContainerInput() {
         return this.containerInput;
      }

      public final StoragePageKey getPageKey() {
         return this.pageKey;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setCountSecondary(int countSecondary2) {
         this.countSecondary = countSecondary2;
      }

      public PageKeyHolderSecondary(StoragePageKey pageKey2, int count2, int countPrimary2, ContainerInput containerInput2, long longVal) {
         super(longVal, null);
         this.pageKey = pageKey2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.containerInput = containerInput2;
         this.countSecondary = -1;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }
   }

   public static final class PresetHolder {
      public final InventoryPreset preset;
      public final StoragePresetsFeature.NothingOption nothingOption;
      public List items;
      public int count;
      public boolean enabled;

      public final int getCount() {
         return this.count;
      }

      public final StoragePresetsFeature.NothingOption getNothingOption() {
         return this.nothingOption;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final List getItems() {
         return this.items;
      }

      public final void setItems(List items2) {
         this.items = items2;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public PresetHolder(InventoryPreset preset2, StoragePresetsFeature.NothingOption nothingOption2) {
         this.preset = preset2;
         this.nothingOption = nothingOption2;
         this.items = CollectionsKt.emptyList();
      }

      public final InventoryPreset getPreset() {
         return this.preset;
      }
   }

   public static final class PageSpotHolder {
      public final StoragePageSpot pageSpot;
      public int count;
      public boolean enabled;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public PageSpotHolder(StoragePageSpot pageSpot2) {
         this.pageSpot = pageSpot2;
      }

      public final int getCount() {
         return this.count;
      }

      public final StoragePageSpot getPageSpot() {
         return this.pageSpot;
      }
   }

   public static final class PageKeyHolderFallback {
      public final StoragePageKey pageKey;
      public final int count;
      public final long timestamp;
      public static final int COUNT = StoragePageKey.COMPOSE_STABILITY;

      public final int getCount() {
         return this.count;
      }

      public final StoragePageKey getPageKey() {
         return this.pageKey;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public PageKeyHolderFallback(StoragePageKey storagePageKey, int idx, long longVal, DefaultConstructorMarker defaultMarker) {
         this(storagePageKey, idx, longVal);
      }

      public PageKeyHolderFallback(StoragePageKey pageKey2, int count2, long timestamp2) {
         this.pageKey = pageKey2;
         this.count = count2;
         this.timestamp = timestamp2;
      }
   }

   public static enum Phase {
      CLICKED,
      DONE,
      STUCK;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class DataHolderPrimary {
      public final StorageOverlayEntry context;
      public final int count;
      public final HashMap cacheMap;

      public final HashMap getCacheMap() {
         return this.cacheMap;
      }

      public final int getCount() {
         return this.count;
      }

      public DataHolderPrimary(StorageOverlayEntry context2, int count2) {
         this.context = context2;
         this.count = count2;
         this.cacheMap = new HashMap();
      }

      public final StorageOverlayEntry getContext() {
         return this.context;
      }
   }

   public abstract static class TimestampHolderPrimary {
      public final long timestamp;

      public TimestampHolderPrimary(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public TimestampHolderPrimary(long longVal, DefaultConstructorMarker defaultMarker) {
         this(longVal);
      }

      public final long getPresetTimestamp() {
         return this.timestamp;
      }
   }

   public static final class AbstractContainerMenuHolder {
      public final AbstractContainerMenu abstractContainerMenu;
      public final HashMap cacheMap;
      public ItemStack itemStack;
      public long timestamp;

      public AbstractContainerMenuHolder(AbstractContainerMenu abstractContainerMenu2) {
         this.abstractContainerMenu = abstractContainerMenu2;
         this.cacheMap = new HashMap();
         this.itemStack = ItemStack.EMPTY;
      }

      public final AbstractContainerMenu getAbstractContainerMenu() {
         return this.abstractContainerMenu;
      }

      public final HashMap getCacheMap() {
         return this.cacheMap;
      }

      public final ItemStack getItemStack() {
         return this.itemStack;
      }

      public final void setItemStack(ItemStack itemStack2) {
         this.itemStack = itemStack2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }
   }

   public static final class ContainerScreenHolder {
      public final ContainerScreen containerScreen;
      public final ChestMenu chestMenu;
      public final NamedStorageEntry context;

      public final NamedStorageEntry getContext() {
         return this.context;
      }

      public final ChestMenu getChestMenu() {
         return this.chestMenu;
      }

      public ContainerScreenHolder(ContainerScreen containerScreen2, ChestMenu chestMenu2, NamedStorageEntry context2) {
         this.containerScreen = containerScreen2;
         this.chestMenu = chestMenu2;
         this.context = context2;
      }

      public final ContainerScreen getContainerScreen() {
         return this.containerScreen;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               StoragePresetsFeature.processPresetsInfoFeature(StoragePresetsFeature.INSTANCE);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object executeAsync(Continuation continuation) {
         return ((StoragePresetsFeature.AsyncTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) { return this.executeAsync((Continuation)obj); }
      public AsyncTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new StoragePresetsFeature.AsyncTask(continuation);
      }
   }

   public static enum NothingOption {
      NOTHING,
      INVENTORY,
      STORAGE,
      OTHER;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class PageKeyHolderExtra {
      public final StoragePageKey pageKey;
      public final int count;
      public final long timestamp;
      public static final int COUNT = StoragePageKey.COMPOSE_STABILITY;

      public final int getCount() {
         return this.count;
      }

      public PageKeyHolderExtra(StoragePageKey pageKey2, int count2, long timestamp2) {
         this.pageKey = pageKey2;
         this.count = count2;
         this.timestamp = timestamp2;
      }

      public final StoragePageKey getPageKey() {
         return this.pageKey;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }

   public final static class PanelFrameCache {
      public PanelFrame panelFrame = PanelFrame.COMPANION.getPanelFrame();
      public PanelFrame panelFramePrimary = PanelFrame.COMPANION.getPanelFrame();
      public long timestamp;
      public static final int COUNT = 8;

      private PanelFrame resolvePanelFrameForTimestamp(long longVal) {
         float amount = EasingKt.getFastOutSlowInEasing().transform(RangesKt.coerceIn((float)(longVal - this.timestamp) / 2.2E8F, 0.0F, 1.0F));
         return new PanelFrame(
            MathHelpersKt.lerp(this.panelFrame.getWidth(), this.panelFramePrimary.getWidth(), amount),
            MathHelpersKt.lerp(this.panelFrame.getHeight(), this.panelFramePrimary.getHeight(), amount),
            MathHelpersKt.lerp(this.panelFrame.getEditor(), this.panelFramePrimary.getEditor(), amount)
         );
      }

      public final PanelFrame computePanelFrame(PanelLayout panelLayout, long longVal, boolean flag) {
         PanelFrame panelFrame2 = new PanelFrame((float)panelLayout.getWidth(), panelLayout.getHeight(), panelLayout.isEditor() ? 1.0F : 0.0F);
         if (flag) {
            this.panelFrame = panelFrame2;
            this.panelFramePrimary = panelFrame2;
         } else if (!Objects.equals(panelFrame2, this.panelFramePrimary)) {
            this.panelFrame = this.resolvePanelFrameForTimestamp(longVal);
            this.panelFramePrimary = panelFrame2;
            this.timestamp = longVal;
         }

         return this.resolvePanelFrameForTimestamp(longVal);
      }
   }
}
