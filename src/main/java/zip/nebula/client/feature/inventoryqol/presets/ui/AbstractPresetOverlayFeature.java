package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.config.setting.SerializedKeybind;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.inventoryqol.custom.SetPrefs;
import zip.nebula.client.feature.inventoryqol.custom.SetProfilePrefs;
import zip.nebula.client.feature.inventoryqol.presets.PresetCacheStorage;
import zip.nebula.client.feature.inventoryqol.presets.WardrobePageSnapshot;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotParser;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;
public abstract class AbstractPresetOverlayFeature extends ContainerComposeOverlay implements FeatureBase {


    public static final KProperty[] DELEGATED_PROPERTIES;

    public final SettingCategory execute;

    public final String label;

    public final String labelPrimary;

    public final String labelSecondary;

    public final ToggleSetting enabledDelegate;

    public final ToggleSetting closeAfterEquipDelegate;

    public final ToggleSetting equipNotification;

    public final KeybindSetting vanillaKeyDelegate;

    public final Regex pattern;

    public final PresetCacheStorage presetCacheStorage;

    public final MutableState uiState;

    public String labelFallback;

    public final MutableState uiStatePrimary;

    public final MutableState uiStateSecondary;

    public final MutableIntState countState;

    public final MutableState uiStateFallback;

    public final MutableState uiStateExtra;

    public final MutableState uiStateAux;

    public final MutableState uiStateNext;

    public final MutableState uiStateAlt;

    public final MutableState uiStateActive;

    public final MutableState uiStateCached;

    public final MutableState uiStatePending;

    public final MutableState uiStateCurrent;

    public final MutableIntState countStatePrimary;

    public final MutableIntState countStateSecondary;

    public final MutableIntState countStateFallback;

    public final MutableState uiStateInitial;

    public final MutableState uiStateFinal;

    public long timestamp;

    public boolean enabled;

    public int tickCounter;

    public int count;

    public Integer index;

    public AbstractPresetOverlayFeature.TimestampHolder timestampHolder;

    public AbstractPresetOverlayFeature.ItemsHolder itemsHolder;

    public boolean enabledPrimary;

    public int countPrimary;

    public long lastTimestampMs;

    public Screen screen;

    public long timestampPrimary;

    public final HashSet seenSet;

    public Screen screenPrimary;

    public boolean enabledSecondary;

    public boolean enabledFallback;

    public static final int COUNT = 8;

    @Override
    public boolean shouldHideSlotItem(ItemStack stack) {
        return !stack.isEmpty() && SkyBlockItemUtils.resolveText(stack).length() == 0;
    }

    private Keybind getVanillaKey() {
        return (Keybind) this.vanillaKeyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final String getCustomSlotName(int idx) {
        SetProfilePrefs setProfilePrefs = (SetProfilePrefs) this.getPresetPreferences().getProfiles().get(this.labelFallback);
        if (setProfilePrefs != null) {
            Map names = setProfilePrefs.getNames();
            if (names != null) {
                return (String) names.get(idx);
            }
        }
        return null;
    }

    public String formatPresetSlotTitle(WardrobeSlot wardrobeSlot) {
        return "Slot " + wardrobeSlot.getSlotNumber();
    }

    public final String resolveSlotDisplayName(WardrobeSlot wardrobeSlot) {
        String customSlotName = this.getCustomSlotName(wardrobeSlot.getSlotNumber());
        if (customSlotName == null) {
            customSlotName = this.formatPresetSlotTitle(wardrobeSlot);
        }
        return customSlotName;
    }

    private List resolveItemsForSetPrefs(SetPrefs setPrefs) {
        Map keys = setPrefs.getKeys();
        Collection list = new ArrayList(keys.size());
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(keys.entrySet()))) {
            int idx = ((Number) entry.getKey()).intValue();
            SerializedKeybind value = (SerializedKeybind) entry.getValue();
            list.add(TuplesKt.to(idx, value.getEntry()));
        }
        Iterable iterable = (List) list;
        list = new ArrayList();
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            if (!((Keybind) pair.getSecond()).isState()) {
                list.add(item);
            }
        }
        Iterable iterable2 = (List) list;
        return CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = Integer.bitCount(((Keybind)cmpPair.getSecond()).getModifiers());
         cmpPair = (Pair)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, Integer.bitCount(((Keybind)cmpPair.getSecond()).getModifiers()));
      }));
    }

    public static void processAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder, int idx, ContainerInput containerInput, int offset, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: click");
        } else {
            if ((offset & 4) != 0) {
                containerInput = ContainerInput.PICKUP;
            }
            abstractPresetOverlayFeature.applyContainerScreenHolder(containerScreenHolder, idx, containerInput);
        }
    }

    private void applySetPrefs(SetPrefs setPrefs) {
        this.setUiStatePrimary(setPrefs);
        this.setUiStateSecondary(this.resolveItemsForSetPrefs(setPrefs));
        this.presetCacheStorage.applySetPrefs(setPrefs);
    }

    private void updateState() {
        this.enabledPrimary = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            player.closeContainer();
        }
    }

    private Integer computeIndex(AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder) {
        AbstractPresetOverlayFeature.TimestampHolder timestampHolder2 = this.timestampHolder;
        if (timestampHolder2 != null) {
            return WardrobeSlot.COMPANION.pageForSlot(timestampHolder2.getCount());
        } else if (this.isEditModeActive()) {
            return this.index;
        } else if (!this.enabledPrimary && this.isReady() && !this.isRecachingPages() && this.isScanningPages()) {
            Iterable intRange = new IntRange(1, containerScreenHolder.getCountPrimary());
            Iterator it = intRange.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    int idx = ((Number) item).intValue();
                    if (this.getCachedPages().getStateList().contains(idx)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            return (Integer) obj;
        } else {
            return null;
        }
    }

    private void setUiStateInitial(boolean flag) {
        MutableState uiStateInitial2 = this.uiStateInitial;
        Boolean boolVal = flag;
        uiStateInitial2.setValue(boolVal);
    }

    public final boolean isEditModeActive() {
        androidx.compose.runtime.State uiStateFallback2 = this.uiStateFallback;
        return (Boolean) uiStateFallback2.getValue();
    }

    private boolean canHandleScreen(Screen screen2) {
        if (screen2 != this.screenPrimary) {
            this.screenPrimary = screen2;
            this.enabledSecondary = screen2 instanceof ContainerScreen && this.parseText(((ContainerScreen) screen2).getTitle().getString()) != null;
            this.enabledFallback = false;
        }
        if (this.enabledSecondary && !this.enabledFallback) {
            ChestMenu menu = (ChestMenu) ((ContainerScreen) screen2).getMenu();
            if (WardrobeSlotParser.INSTANCE.canHandleChestMenu(menu)) {
                this.enabledFallback = true;
                this.enabledSecondary = !WardrobeSlotParser.INSTANCE.canHandleChestMenuPrimary(menu);
            }
        }
        return this.enabledSecondary;
    }

    public static final Unit onAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, boolean flag) {
        if (!flag) {
            abstractPresetOverlayFeature.updateStateAlt();
        }
        return Unit.INSTANCE;
    }

    @Override
    public boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen) {
        return this.isReady() && !this.isRecachingPages() && this.canHandleScreen(abstractContainerScreen);
    }

    @Override
    public void renderContent(Composer composer, int idx) {
        composer.startReplaceGroup(543350529);
        PresetPagesOverlayView.renderSectionAlt(this, composer, 14 & idx);
        composer.endReplaceGroup();
    }

    private void updateStatePrimary() {
        Object containerScreenHolder = this.getContainerScreenHolder();
        if (containerScreenHolder != null) {
            AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder2 = ((AbstractPresetOverlayFeature.ContainerScreenHolder) containerScreenHolder);
            this.setCountState(containerScreenHolder2.getCount());
            this.setUiStateCached(!containerScreenHolder2.getChestMenu().getCarried().isEmpty());
            this.setCountStateFallback(((AbstractContainerScreenAccessor) containerScreenHolder2.getContainerScreen()).nebulaClient$getTopPos());
            this.setUiStateCurrent(WardrobeSlotParser.INSTANCE.resolveLabelForChestMenu(containerScreenHolder2.getChestMenu()));
            WardrobePageSnapshot wardrobePageSnapshot = WardrobeSlotParser.INSTANCE.computeWardrobePageSnapshot(containerScreenHolder2.getChestMenu(), containerScreenHolder2.getCount(), containerScreenHolder2.getCountPrimary());
            if (wardrobePageSnapshot != null) {
                WardrobePageSnapshot wardrobePageSnapshot2 = wardrobePageSnapshot;
                this.getCachedPages().canHandleWardrobePageSnapshot(wardrobePageSnapshot2);
                if (this.getCachedPages().isReady()) {
                    this.setUiStateInitial(false);
                }
                if (this.itemsHolder != null) {
                    AbstractPresetOverlayFeature.ItemsHolder itemsHolder2 = this.itemsHolder;
                    Iterable items = wardrobePageSnapshot2.getItems();
                    label60: {
                        for (Object item : items) {
                            WardrobeSlot wardrobeSlot = (WardrobeSlot) item;
                            if (wardrobeSlot.getSlotNumber() == itemsHolder2.getCount()) {
                                containerScreenHolder = item;
                                break label60;
                            }
                        }
                        containerScreenHolder = null;
                    }
                    Object wardrobeSlot2 = (containerScreenHolder);
                    if ((WardrobeSlot)(containerScreenHolder) != null) {
                        WardrobeSlot wardrobeSlot3 = ((WardrobeSlot) wardrobeSlot2);
                        boolean flag = itemsHolder2.isEnabled() ? wardrobeSlot3.getStatus() != WardrobeSlotStatus.EQUIPPED : wardrobeSlot3.getStatus() == WardrobeSlotStatus.EQUIPPED;
                        if (flag) {
                            this.applyItemsHolder(itemsHolder2);
                        }
                    }
                }
                this.updateStateFallback();
                this.applyContainerScreenHolder(containerScreenHolder2);
            }
        }
    }

    private boolean isReady() {
        return this.getEnabled() && !this.hasRequiredRole() && !this.isPresetSwapRunning();
    }

    public final boolean isBindingKeyActive() {
        androidx.compose.runtime.State uiStateCached2 = this.uiStateCached;
        return (Boolean) uiStateCached2.getValue();
    }

    private void setUiStateFallback(boolean flag) {
        MutableState uiStateFallback2 = this.uiStateFallback;
        Boolean boolVal = flag;
        uiStateFallback2.setValue(boolVal);
    }

    public final Integer getRenamingSlotIndex() {
        androidx.compose.runtime.State uiStateActive2 = this.uiStateActive;
        return (Integer) uiStateActive2.getValue();
    }

    @Override
    public boolean onKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
        if (keyEvent.key() == 70 && keyEvent.hasControlDown() && !this.isEditModeActive()) {
            int totalSlotCount = this.getTotalSlotCount();
            this.setCountStatePrimary(totalSlotCount + 1);
            return true;
        } else {
            return this.canHandleKeyEvent(keyEvent);
        }
    }

    public final void openSlotActionMenu(WardrobeSlot wardrobeSlot, int idx) {
        AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder = this.getContainerScreenHolder();
        if (containerScreenHolder != null) {
            AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
            if (wardrobeSlot.getPage() == containerScreenHolder2.getCount()) {
                boolean flag = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0;
                this.applyContainerScreenHolder(containerScreenHolder2, idx * 9 + (wardrobeSlot.getSlotNumber() - 1) % 9, flag ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
            }
        }
    }

    private void setUiStateFinal(boolean flag) {
        MutableState uiStateFinal2 = this.uiStateFinal;
        Boolean boolVal = flag;
        uiStateFinal2.setValue(boolVal);
    }

    public final String findSlotDisplayLabel(int idx) {
        Iterable uiStateSecondary2 = this.getUiStateSecondary();
        Iterator it = uiStateSecondary2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                Pair pair = (Pair) item;
                if (((Number) pair.getFirst()).intValue() != idx) {
                    continue;
                }
                obj = (Pair) item;
                break;
            }
        if (obj != null) {
            Keybind second = (Keybind) ((kotlin.Pair) obj).getSecond();
            if (second != null) {
                Keybind keybind = second;
                String str = keybind.getKey().getDisplayName().getString().toUpperCase(Locale.ROOT);
                return keybind.getModifiers() != 0 ? "+" + str : str;
            }
        }
        return null;
    }

    public final boolean isScanningPages() {
        return !this.getCachedPages().isReady() && (this.isUiStateInitial() || !this.getCachedPages().isUiState());
    }

    private void setCountState(int idx) {
        MutableIntState countState2 = this.countState;
        countState2.setIntValue(idx);
    }

    public final int getVisiblePageCount() {
        IntState countStateSecondary2 = this.countStateSecondary;
        return countStateSecondary2.getIntValue();
    }

    private void setCountStatePrimary(int idx) {
        MutableIntState countStatePrimary2 = this.countStatePrimary;
        countStatePrimary2.setIntValue(idx);
    }

    @Override
    public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.isReady() && this.canHandleScreen(abstractContainerScreen);
    }

    private boolean getEnabled() {
        return (Boolean) this.enabledDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean isUiStateFinal() {
        androidx.compose.runtime.State uiStateFinal2 = this.uiStateFinal;
        return (Boolean) uiStateFinal2.getValue();
    }

    private boolean isUiStateInitial() {
        androidx.compose.runtime.State uiStateInitial2 = this.uiStateInitial;
        return (Boolean) uiStateInitial2.getValue();
    }

    private void applyItemsHolder(AbstractPresetOverlayFeature.ItemsHolder itemsHolder2) {
        String str = null;
        this.itemsHolder = null;
        this.setUiStateActive(this.timestampHolder != null ? this.timestampHolder.getCount() : null);
        this.getCachedPages().applyIndex(itemsHolder2.isEnabled() ? null : itemsHolder2.getCount());
        WardrobeSlot wardrobeSlot = (WardrobeSlot) this.getCachedPages().getSnapshotStateMap().get(itemsHolder2.getCount());
        if (wardrobeSlot != null) {
            WardrobeSlot wardrobeSlot2 = wardrobeSlot;
            this.equipPresetSlot(wardrobeSlot2, itemsHolder2.isEnabled());
        }
        if (this.equipNotification != null ? (Boolean) this.equipNotification.getValue() : false) {
            label50: {
                wardrobeSlot = (WardrobeSlot) this.getCachedPages().getSnapshotStateMap().get(itemsHolder2.getCount());
                if (wardrobeSlot != null) {
                    WardrobeSlot wardrobeSlot3 = wardrobeSlot;
                    str = this.resolveSlotDisplayName(wardrobeSlot3);
                    if (str != null) {
                        break label50;
                    }
                }
                str = "Slot " + itemsHolder2.getCount();
            }
            String text = str;
            ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, this.label, (itemsHolder2.isEnabled() ? "Unequipped" : "Equipped") + " " + text + " (slot " + itemsHolder2.getCount() + ")", NotificationSeverity.SUCCESS, 2000L, null, 16, null);
        }
    }

    private void setUiStatePending(boolean flag) {
        MutableState uiStatePending2 = this.uiStatePending;
        Boolean boolVal = flag;
        uiStatePending2.setValue(boolVal);
    }

    public final boolean isSlotPinned(int idx) {
        SetProfilePrefs setProfilePrefs = (SetProfilePrefs) this.getPresetPreferences().getProfiles().get(this.labelFallback);
        if (setProfilePrefs != null) {
            Set pinned = setProfilePrefs.getPinned();
            if (pinned != null) {
                return pinned.contains(idx);
            }
        }
        return SetsKt.emptySet().contains(idx);
    }

    private void setUiStateSecondary(List list) {
        MutableState uiStateSecondary2 = this.uiStateSecondary;
        uiStateSecondary2.setValue(list);
    }

    public final String findSlotSubtitle(int idx) {
        Iterable uiStateSecondary2 = this.getUiStateSecondary();
        Iterator it = uiStateSecondary2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                Pair pair = (Pair) item;
                if (((Number) pair.getFirst()).intValue() != idx) {
                    continue;
                }
                obj = (Pair) item;
                break;
            }
        if (obj != null) {
            Keybind second = (Keybind) ((kotlin.Pair) obj).getSecond();
            if (second != null) {
                return second.getText();
            }
        }
        return null;
    }

    private void updateStateSecondary() {
        if (this.itemsHolder != null) {
            AbstractPresetOverlayFeature.ItemsHolder itemsHolder2 = this.itemsHolder;
            if (System.currentTimeMillis() - itemsHolder2.getTimestamp() > 5000L) {
                NebulaChatLogger.logText(this.label, "No confirmation for slot " + itemsHolder2.getCount());
                this.itemsHolder = null;
                this.setUiStateActive(this.timestampHolder != null ? this.timestampHolder.getCount() : null);
            } else if (!this.enabled) {
                if (Objects.equals(this.canEquipPresetEntry(itemsHolder2), true)) {
                    this.applyItemsHolder(itemsHolder2);
                }
            }
        }
    }

    public final String getActivePresetName() {
        return this.getVanillaKey().getText();
    }

    @Subscribe
    private void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) {
        if (this.isRecachingPages() && this.isVisibleForScreen(containerKeyEvent.getScreen()) && this.canHandleKeyEvent(containerKeyEvent.getInput())) {
            containerKeyEvent.cancel();
        }
    }

    public final int getSelectedPageIndex() {
        IntState countStateFallback2 = this.countStateFallback;
        return countStateFallback2.getIntValue();
    }

    public final SetPrefs getPresetPreferences() {
        androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
        return (SetPrefs) uiStatePrimary2.getValue();
    }

    private void setUiStatePrimary(SetPrefs setPrefs) {
        MutableState uiStatePrimary2 = this.uiStatePrimary;
        uiStatePrimary2.setValue(setPrefs);
    }

    public final void setSelectedSlotIndex(Integer intVal) {
        MutableState uiStateNext2 = this.uiStateNext;
        uiStateNext2.setValue(intVal);
    }

    private void setCountStateSecondary(int idx) {
        MutableIntState countStateSecondary2 = this.countStateSecondary;
        countStateSecondary2.setIntValue(idx);
    }

    private void applyContainerScreenHolder(AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder, int idx, ContainerInput containerInput) {
        MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
        if (gameMode != null) {
            int containerId = containerScreenHolder.getChestMenu().containerId;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return;
            }
            gameMode.handleContainerInput(containerId, idx, 0, containerInput, player);
        }
    }

    @Subscribe
    private void onPost(MinecraftTickEvent.Post post) {
        int idx = this.tickCounter++;
        Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
        if (screen2 != null && this.canHandleScreen(screen2)) {
            this.count = this.tickCounter;
            if (!this.enabled) {
                this.updateStateAux();
            }
            this.updateStatePrimary();
        } else if (this.enabled && this.tickCounter - this.count > 3) {
            this.updateStateAlt();
        }
        if (this.timestampHolder != null) {
            AbstractPresetOverlayFeature.TimestampHolder timestampHolder2 = this.timestampHolder;
            if (System.currentTimeMillis() - timestampHolder2.getTimestamp() > 3000L) {
                NebulaChatLogger.logText(this.label, "Gave up on slot " + timestampHolder2.getCount() + ", the menu didn't get there");
                this.updateStateNext();
            }
        }
        this.updateStateSecondary();
    }


    public final void triggerSlotSwap(int idx) {
        if (this.isReady() && (!(this.timestampHolder != null) || (this.timestampHolder.getCount() != idx))) {
            int countState2 = this.getCachedPages().getCountState();
            if (countState2 <= 0 || WardrobeSlot.COMPANION.pageForSlot(idx) <= countState2) {
                WardrobeSlot wardrobeSlot = (WardrobeSlot) this.getCachedPages().getSnapshotStateMap().get(idx);
                WardrobeSlotStatus wardrobeSlotStatus = wardrobeSlot != null ? wardrobeSlot.getStatus() : null;
                if (wardrobeSlotStatus != WardrobeSlotStatus.LOCKED && wardrobeSlotStatus != WardrobeSlotStatus.EMPTY) {
                    this.setUiStateInitial(false);
                    this.timestampHolder = new AbstractPresetOverlayFeature.TimestampHolder(idx, System.currentTimeMillis());
                    this.setUiStateActive(idx);
                    this.updateStatePrimary();
                }
            }
        }
    }

    public final String getSearchQuery() {
        androidx.compose.runtime.State uiStateCurrent2 = this.uiStateCurrent;
        return (String) uiStateCurrent2.getValue();
    }

    public final String getOverlayTitle() {
        return this.label;
    }

    public static final boolean matchesAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature) {
        return !abstractPresetOverlayFeature.getEnabled();
    }

    private void setUiStateAux(Integer intVal) {
        MutableState uiStateAux2 = this.uiStateAux;
        uiStateAux2.setValue(intVal);
    }

    public final void setSlotNameDraft(String str) {
        MutableState uiStateExtra2 = this.uiStateExtra;
        uiStateExtra2.setValue(str);
    }

    public final WardrobeCacheModel getCachedPages() {
        androidx.compose.runtime.State uiState2 = this.uiState;
        return (WardrobeCacheModel) uiState2.getValue();
    }


    public boolean isPresetSwapRunning() {
        return false;
    }


    public static final boolean matchesAbstractPresetOverlayFeaturePrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature) {
        return !abstractPresetOverlayFeature.getEnabled();
    }


    private void applyContainerScreenHolderAlt(AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder, int idx, long longVal) {
        if (containerScreenHolder.getChestMenu().getCarried().isEmpty()) {
            if (this.screen != containerScreenHolder.getContainerScreen() || longVal - this.timestampPrimary >= 1000L) {
                int index2 = idx > containerScreenHolder.getCount() ? 53 : 45;
                if (!WardrobeSlotParser.INSTANCE.canHandleItemStack(containerScreenHolder.getChestMenu().getContainer().getItem(index2))) {
                    NebulaChatLogger.logText(this.label, "No page arrow in slot " + index2 + " on page " + containerScreenHolder.getCount());
                } else {
                    String label2 = this.label;
                    int count2 = containerScreenHolder.getCount();
                    String str = this.timestampHolder == null && !this.isEditModeActive() ? " (reading pages)" : "";
                    int index3 = count2;
                    NebulaChatLogger.logText(label2, "Page " + index3 + " -> " + idx + str);
                    this.applyContainerScreenHolder(containerScreenHolder, index2);
                    this.screen = containerScreenHolder.getContainerScreen();
                    this.timestampPrimary = longVal;
                }
            }
        }
    }

    private boolean getCloseAfterEquip() {
        return (Boolean) this.closeAfterEquipDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public void equipPresetSlot(WardrobeSlot wardrobeSlot, boolean flag) {
    }

    public final boolean isPresetCacheReady() {
        return !this.getVanillaKey().isState();
    }

    public final boolean isRecachingPages() {
        androidx.compose.runtime.State uiStatePending2 = this.uiStatePending;
        return (Boolean) uiStatePending2.getValue();
    }

    public static final SetProfilePrefs computeSetProfilePrefs(int idx, SetProfilePrefs setProfilePrefs) {
        return SetProfilePrefs.copyWithDefaults(setProfilePrefs, null, setProfilePrefs.getPinned().contains(idx) ? SetsKt.minus(setProfilePrefs.getPinned(), Integer.valueOf(idx)) : SetsKt.plus(setProfilePrefs.getPinned(), Integer.valueOf(idx)), 1, null);
    }

    public static final String computeLabel(AbstractPresetOverlayFeature abstractPresetOverlayFeature) {
        return abstractPresetOverlayFeature.labelFallback;
    }

    private void setUiStateActive(Integer intVal) {
        MutableState uiStateActive2 = this.uiStateActive;
        uiStateActive2.setValue(intVal);
    }

    @Subscribe
    private void onPostAlt(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        if (this.enabled && (packet instanceof ClientboundContainerSetContentPacket || packet instanceof ClientboundContainerSetSlotPacket)) {
            this.updateStatePrimary();
        }
    }

    @Subscribe
    private void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
        if (rawKeyEvent.getAction() == 2) {
            this.seenSet.add(rawKeyEvent.getKey());
        } else {
            this.seenSet.remove(rawKeyEvent.getKey());
        }
    }

    public final int getTotalSlotCount() {
        IntState countStatePrimary2 = this.countStatePrimary;
        return countStatePrimary2.getIntValue();
    }

    private void applyContainerScreenHolder(AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder) {
        long nowMs = System.currentTimeMillis();
        Integer intVal = this.computeIndex(containerScreenHolder);
        if (intVal != null) {
            int idx = RangesKt.coerceIn((int)(intVal), (int)(1), (int)(containerScreenHolder.getCountPrimary()));
            if (containerScreenHolder.getCount() != idx) {
                this.applyContainerScreenHolderAlt(containerScreenHolder, idx, nowMs);
            } else if (this.timestampHolder != null) {
                AbstractPresetOverlayFeature.TimestampHolder timestampHolder2 = this.timestampHolder;
                if (containerScreenHolder.getChestMenu().getCarried().isEmpty()) {
                    WardrobeSlot wardrobeSlot = (WardrobeSlot) this.getCachedPages().getSnapshotStateMap().get(timestampHolder2.getCount());
                    if (wardrobeSlot != null) {
                        WardrobeSlot wardrobeSlot2 = wardrobeSlot;
                        if (wardrobeSlot2.getStatus() != WardrobeSlotStatus.LOCKED && wardrobeSlot2.getStatus() != WardrobeSlotStatus.EMPTY) {
                            this.applyContainerScreenHolder(containerScreenHolder, 36 + (timestampHolder2.getCount() - 1) % 9);
                            boolean flag = wardrobeSlot2.getStatus() == WardrobeSlotStatus.EQUIPPED;
                            int count2 = timestampHolder2.getCount();
                            int containerId = containerScreenHolder.getChestMenu().containerId;
                            Iterable armorItems = wardrobeSlot2.getArmorItems();
                            int index2 = containerId;
                            int index3 = count2;
                            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(armorItems, 10));
                            for (Object item : armorItems) {
                                ItemStack stack = (ItemStack) item;
                                list.add(new AbstractPresetOverlayFeature.LabelHolder(stack));
                            }
                            List list2 = (List) list;
                            this.itemsHolder = new AbstractPresetOverlayFeature.ItemsHolder(index3, index2, flag, list2, nowMs);
                            this.timestampHolder = null;
                            NebulaChatLogger.logText(this.label, (flag ? "Unequip" : "Equip") + " click sent for slot " + timestampHolder2.getCount());
                            if (this.enabledPrimary || this.getCloseAfterEquip()) {
                                this.updateState();
                            }
                        } else {
                            NebulaChatLogger.logText(this.label, "Slot " + timestampHolder2.getCount() + " is " + wardrobeSlot2.getStatus().name().toLowerCase(Locale.ROOT) + ", nothing to equip");
                            this.updateStateNext();
                        }
                    }
                }
            }
        }
    }

    private void updateStateFallback() {
        if (this.itemsHolder == null && this.timestampHolder == null && this.canOpenPresetOverlay()) {
            long nowMs = System.currentTimeMillis();
            if (this.timestamp == 0L) {
                this.timestamp = nowMs;
            }
            this.setUiStateFinal(nowMs - this.timestamp > 1000L);
        } else {
            this.timestamp = 0L;
            this.setUiStateFinal(false);
        }
    }

    private boolean canHandleKeyEvent(KeyEvent keyEvent) {
        Key key = InputConstants.getKey(keyEvent);
        Integer expandedSlotIndex = this.getExpandedSlotIndex();
        if (expandedSlotIndex != null) {
            int idx = expandedSlotIndex.intValue();
            if (KeybindDisplayFormatter.INSTANCE.resolveCount(key) != 0) {
                return true;
            } else {
                this.applyCount(idx, keyEvent.isEscape() ? null : new Keybind(key, keyEvent.modifiers()));
                this.setUiStateAlt(null);
                return true;
            }
        } else if (this.getVanillaKey().isKey(key, keyEvent.modifiers())) {
            this.setUiStatePending(!this.isRecachingPages());
            this.clearFocusState();
            return true;
        } else if (!keyEvent.isEscape() && !MinecraftAccessor.getInstance().options.keyInventory.matches(keyEvent)) {
            if (this.seenSet.contains(key)) {
                Iterable uiStateSecondary2 = this.getUiStateSecondary();
                boolean flag;
                if (uiStateSecondary2 instanceof Collection && ((Collection) uiStateSecondary2).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = uiStateSecondary2.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        Pair pair = (Pair) obj;
                        if (Objects.equals(((Keybind) pair.getSecond()).getKey(), key)) {
                            flag = true;
                            break;
                        }
                    }
                }
                return flag;
            } else {
                Iterable uiStateSecondary3 = this.getUiStateSecondary();
                Iterator it2 = uiStateSecondary3.iterator();
                Object item;
                item = null;
                while (it2.hasNext()) {
                        Object item2 = it2.next();
                        Pair pair2 = (Pair) item2;
                        if (!((Keybind) pair2.getSecond()).isKey(key, keyEvent.modifiers())) {
                            continue;
                        }
                        item = item2;
                        break;
                    }
                item = (Pair) item;
                if ((Pair) item != null) {
                    int index2 = ((Number) ((kotlin.Pair) item).getFirst()).intValue();
                    this.triggerSlotSwap(index2);
                    return true;
                } else {
                    return false;
                }
            }
        } else if (this.timestampHolder == null) {
            return false;
        } else {
            this.enabledPrimary = true;
            return true;
        }
    }

    public final boolean canRefreshPages() {
        return this.getCachedPages().isUiState() && !this.isScanningPages() && (!this.getCachedPages().isReady() || this.isUiStateFinal());
    }

    public final String getOverlayStorageKey() {
        return this.labelPrimary;
    }

    private void setUiStateCached(boolean flag) {
        MutableState uiStateCached2 = this.uiStateCached;
        Boolean boolVal = flag;
        uiStateCached2.setValue(boolVal);
    }

    public static final PresetCacheStorage computePresetCacheStorage(AbstractPresetOverlayFeature abstractPresetOverlayFeature) {
        return abstractPresetOverlayFeature.presetCacheStorage;
    }

    private void updateStateExtra() {
        String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        if (extended_text.length() != 0 && !Objects.equals(extended_text, this.labelFallback)) {
            this.presetCacheStorage.applyLabel(this.labelFallback, this.getCachedPages());
            this.labelFallback = extended_text;
            this.setUiState(this.presetCacheStorage.computeWardrobeCacheModel(extended_text));
        }
    }

    private void updateStateAux() {
        this.enabled = true;
        int visiblePageCount = this.getVisiblePageCount();
        this.setCountStateSecondary(visiblePageCount + 1);
        this.setUiStatePending(false);
        this.setUiStateFallback(false);
        this.index = null;
        this.setSlotNameDraft("");
        this.setUiStateAux(null);
        this.setUiStateAlt(null);
        this.enabledPrimary = false;
        this.setUiStateCurrent(null);
        this.updateStateExtra();
    }

    public boolean canOpenPresetOverlay() {
        return false;
    }

    private void setCountStateFallback(int idx) {
        MutableIntState countStateFallback2 = this.countStateFallback;
        countStateFallback2.setIntValue(idx);
    }

    private void setUiStateAlt(Integer intVal) {
        MutableState uiStateAlt2 = this.uiStateAlt;
        uiStateAlt2.setValue(intVal);
    }

    private Pair parseText(String str) {
        MatchResult match = KotlinStringUtils.regexFind(this.pattern, NebulaRuntime.parseTextSecondary(str));
        if (match == null) {
            return null;
        } else {
            MatchResult match2 = match;
            return TuplesKt.to(Integer.parseInt((String) match2.getGroupValues().get(1)), Integer.parseInt((String) match2.getGroupValues().get(2)));
        }
    }

    public final void beginKeybindCapture(int idx) {
        if (this.isEditModeActive() && !this.isBindingKeyActive()) {
            this.index = idx;
            this.updateStatePrimary();
        }
    }

    private void updateStateNext() {
        this.timestampHolder = null;
        this.setUiStateActive(this.itemsHolder != null ? this.itemsHolder.getCount() : null);
        if (this.enabledPrimary) {
            this.updateState();
        }
    }

    @Subscribe
    private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        Screen screen2;
        Integer intVal;
        label48: {
            screen2 = screenOpenEvent.getScreen();
            Screen screen3 = MinecraftAccessor.getInstance().gui.screen();
            if (screen3 instanceof ContainerScreen) {
                ChestMenu menu = (ChestMenu) (screen3 instanceof ContainerScreen ? (ContainerScreen) screen3 : null).getMenu();
                if (menu != null) {
                    intVal = menu.containerId;
                    break label48;
                }
            }
            intVal = null;
        }
        Integer intVal2 = intVal;
        if (screen2 == null && intVal2 != null && ((this.itemsHolder != null) && (this.itemsHolder.getCountPrimary() == intVal2))) {
            this.countPrimary = intVal2;
            this.lastTimestampMs = System.currentTimeMillis();
        }
        if (screen2 != null && !this.canHandleScreen(screen2)) {
            this.updateStateAlt();
        }
        this.clearFocusState();
    }

    public final Integer getSelectedSlotIndex() {
        androidx.compose.runtime.State uiStateNext2 = this.uiStateNext;
        return (Integer) uiStateNext2.getValue();
    }


    public final void toggleEditMode() {
        this.setUiStateInitial(false);
        this.setUiStateFallback(!this.isEditModeActive());
        AbstractPresetOverlayFeature abstractPresetOverlayFeature = this;
        Integer intVal;
        if (this.isEditModeActive()) {
            Integer activeSlotIndex = this.getActiveSlotIndex();
            int idx = activeSlotIndex.intValue();
            boolean flag = idx > 0;
            abstractPresetOverlayFeature = this;
            intVal = flag ? activeSlotIndex : null;
        } else {
            intVal = null;
        }
        abstractPresetOverlayFeature.index = intVal;
        this.setUiStateAux(null);
        this.setUiStateAlt(null);
        this.requestFocusRefresh();
    }

    private AbstractPresetOverlayFeature.ContainerScreenHolder getContainerScreenHolder() {
        Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen2 instanceof ContainerScreen)) {
            return null;
        } else {
            ContainerScreen containerScreen = (screen2 instanceof ContainerScreen ? (ContainerScreen) screen2 : null);
            if (!this.canHandleScreen(containerScreen)) {
                return null;
            } else {
                Pair pair = this.parseText(containerScreen.getTitle().getString());
                if (pair == null) {
                    return null;
                } else {
                    Pair pair2 = pair;
                    int idx = ((Number) pair2.component1()).intValue();
                    int index2 = ((Number) pair2.component2()).intValue();
                    return new AbstractPresetOverlayFeature.ContainerScreenHolder(containerScreen, (ChestMenu) containerScreen.getMenu(), idx, index2);
                }
            }
        }
    }

    public static final boolean matchesAbstractPresetOverlayFeatureSecondary(AbstractPresetOverlayFeature abstractPresetOverlayFeature) {
        return !abstractPresetOverlayFeature.getEnabled();
    }

    public final Integer getExpandedSlotIndex() {
        androidx.compose.runtime.State uiStateAlt2 = this.uiStateAlt;
        return (Integer) uiStateAlt2.getValue();
    }

    @Override
    public final SettingCategory getSettingCategory() {
        return this.execute;
    }


    private void setUiStateCurrent(String str) {
        MutableState uiStateCurrent2 = this.uiStateCurrent;
        uiStateCurrent2.setValue(str);
    }

    public Identifier getSlotPlaceholderIcon(int idx) {
        return null;
    }

    public final void toggleSlotPin(int idx) {
        this.applyFunction(((kotlin.jvm.functions.Function1) setProfilePrefs -> AbstractPresetOverlayFeature.computeSetProfilePrefs(idx, (SetProfilePrefs) setProfilePrefs)));
    }



    public static final SetProfilePrefs computeSetProfilePrefs(String str, int idx, SetProfilePrefs setProfilePrefs) {
        return SetProfilePrefs.copyWithDefaults(setProfilePrefs, StringsKt.isBlank(str) ? MapsKt.minus(setProfilePrefs.getNames(), Integer.valueOf(idx)) : MapsKt.plus(setProfilePrefs.getNames(), TuplesKt.to(idx, StringsKt.take(str, 32))), null, 2, null);
    }






    public final String getSlotNameDraft() {
        androidx.compose.runtime.State uiStateExtra2 = this.uiStateExtra;
        return (String) uiStateExtra2.getValue();
    }



    public final int getActiveSlotIndex() {
        IntState countState2 = this.countState;
        return countState2.getIntValue();
    }

    private List getUiStateSecondary() {
        androidx.compose.runtime.State uiStateSecondary2 = this.uiStateSecondary;
        return (List) uiStateSecondary2.getValue();
    }

    private void applyFunction(Function1 callback) {
        SetProfilePrefs setProfilePrefs = (SetProfilePrefs) this.getPresetPreferences().getProfiles().get(this.labelFallback);
        if (setProfilePrefs == null) {
            setProfilePrefs = new SetProfilePrefs(null, null, 3, null);
        }
        SetProfilePrefs setProfilePrefs2 = setProfilePrefs;
        this.applySetPrefs(SetPrefs.copyWithDefaults(this.getPresetPreferences(), null, MapsKt.plus(this.getPresetPreferences().getProfiles(), TuplesKt.to(this.labelFallback, callback.invoke(setProfilePrefs2))), 1, null));
    }

    public AbstractPresetOverlayFeature(SettingCategory execute2, String str, String label2, String labelPrimary2, String labelSecondary2, String str2, boolean flag) {
        this.execute = execute2;
        this.label = label2;
        this.labelPrimary = labelPrimary2;
        this.labelSecondary = labelSecondary2;
        this.enabledDelegate = FeatureBase.booleanSettingWithDefaults(this, false, "Custom " + this.label, "Shows all your " + this.labelSecondary + " sets in place of the " + this.labelPrimary + ".", null, ((kotlin.jvm.functions.Function1) boolVal -> AbstractPresetOverlayFeature.onAbstractPresetOverlayFeature(this, ((java.lang.Boolean) boolVal).booleanValue())), 8, null);
        this.closeAfterEquipDelegate = FeatureBase.booleanSettingWithDefaults(this, false, "Close After Equip", "Closes the " + this.labelPrimary + " as soon as the equip click is sent.", ((kotlin.jvm.functions.Function0) () -> AbstractPresetOverlayFeature.matchesAbstractPresetOverlayFeature(this)), null, 16, null);
        this.equipNotification = flag ? FeatureBase.booleanSettingWithDefaults(this, true, "Equip Notification", "Shows a notification once the server has changed your set.", ((kotlin.jvm.functions.Function0) () -> AbstractPresetOverlayFeature.matchesAbstractPresetOverlayFeaturePrimary(this)), null, 16, null) : null;
        this.vanillaKeyDelegate = FeatureBase.keybindSettingWithDefaults(this, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(342), "Vanilla " + this.label + " Key", "Switches the open " + this.labelPrimary + " between the panel and Hypixel's menu.", null, ((kotlin.jvm.functions.Function0) () -> AbstractPresetOverlayFeature.matchesAbstractPresetOverlayFeatureSecondary(this)), null, 40, null);
        this.pattern = new Regex("^\\((\\d+)/(\\d+)\\) " + Regex.Companion.escape(str) + "$");
        this.presetCacheStorage = new PresetCacheStorage(str2);
        this.uiState = ComposeStateUtils.mutableStateOf(new WardrobeCacheModel());
        this.labelFallback = "";
        this.uiStatePrimary = ComposeStateUtils.mutableStateOf(this.presetCacheStorage.getSetPrefs());
        this.uiStateSecondary = ComposeStateUtils.mutableStateOf(this.resolveItemsForSetPrefs(this.getPresetPreferences()));
        this.countState = SnapshotIntStateKt.mutableIntStateOf(0);
        this.uiStateFallback = ComposeStateUtils.mutableStateOf(false);
        this.uiStateExtra = ComposeStateUtils.mutableStateOf("");
        this.uiStateAux = ComposeStateUtils.mutableStateOf(null);
        this.uiStateNext = ComposeStateUtils.mutableStateOf(null);
        this.uiStateAlt = ComposeStateUtils.mutableStateOf(null);
        this.uiStateActive = ComposeStateUtils.mutableStateOf(null);
        this.uiStateCached = ComposeStateUtils.mutableStateOf(false);
        this.uiStatePending = ComposeStateUtils.mutableStateOf(false);
        this.uiStateCurrent = ComposeStateUtils.mutableStateOf(null);
        this.countStatePrimary = SnapshotIntStateKt.mutableIntStateOf(0);
        this.countStateSecondary = SnapshotIntStateKt.mutableIntStateOf(0);
        this.countStateFallback = SnapshotIntStateKt.mutableIntStateOf(0);
        this.uiStateInitial = ComposeStateUtils.mutableStateOf(false);
        this.uiStateFinal = ComposeStateUtils.mutableStateOf(false);
        this.countPrimary = -1;
        this.seenSet = new HashSet();
        ContainerOverlayRegistry.INSTANCE.getOverlays().add(this);
        ShutdownHookManager.INSTANCE.registerCloseHook(new AbstractPresetOverlayFeature.AsyncTask(this, null));
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AbstractPresetOverlayFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(AbstractPresetOverlayFeature.class, "closeAfterEquip", "getCloseAfterEquip()Z", 0), new PropertyReference1Impl(AbstractPresetOverlayFeature.class, "vanillaKey", "getVanillaKey()Lzip/nebula/client/config/setting/Keybind;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public abstract Boolean canEquipPresetEntry(AbstractPresetOverlayFeature.ItemsHolder itemsHolder2);

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        int countPrimary2 = this.countPrimary;
        if (countPrimary2 >= 0) {
            if (System.currentTimeMillis() - this.lastTimestampMs > 2000L) {
                this.countPrimary = -1;
            } else {
                Packet packet = pre.getPacket();
                switch ((Object) (packet)) {
                   case ClientboundOpenScreenPacket _ -> {
      if (this.parseText(((ClientboundOpenScreenPacket) packet).getTitle().getString()) == null) {
                            return;
                        }
      pre.cancel();
      pre.getConnection().send(new ServerboundContainerClosePacket(((ClientboundOpenScreenPacket) packet).getContainerId()));
      NebulaChatLogger.logText(this.label, "Closed the " + this.labelPrimary + " Hypixel reopened after the equip click");
                   }
                   case ClientboundContainerClosePacket _ -> {
      if (((ClientboundContainerClosePacket) packet).getContainerId() != countPrimary2) {
                            return;
                        }
      this.countPrimary = -1;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (!(player != null && player.containerMenu != null) || (player.containerMenu.containerId != countPrimary2)) {
                            pre.cancel();
                        }
                   }
                   case null, default -> {}
                }
            }
        }
    }

    public final void toggleSlotExpanded(int idx) {
        Integer expandedSlotIndex = this.getExpandedSlotIndex();
        this.setUiStateAlt(expandedSlotIndex != null && expandedSlotIndex == idx ? null : idx);
        this.requestFocusRefresh();
    }

    public final void renameCustomSlot(int idx, String str) {
        this.applyFunction(((kotlin.jvm.functions.Function1) setProfilePrefs -> AbstractPresetOverlayFeature.computeSetProfilePrefs(str, idx, (SetProfilePrefs) setProfilePrefs)));
    }

    private void applyContainerScreenHolder(AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder, int idx) {
        ChestMenu chestMenu = containerScreenHolder.getChestMenu();
        ItemStack stack = ((Slot) chestMenu.slots.get(idx)).getItem().copy();
        ItemStack stack2 = chestMenu.getCarried().copy();
        processAbstractPresetOverlayFeature(this, containerScreenHolder, idx, null, 4, null);
        ((Slot) chestMenu.slots.get(idx)).set(stack);
        chestMenu.setCarried(stack2);
    }

    private void updateStateAlt() {
        if (this.enabled) {
            this.enabled = false;
            this.timestampHolder = null;
            this.setUiStateActive(this.itemsHolder != null ? this.itemsHolder.getCount() : null);
            this.enabledPrimary = false;
            this.setUiStateFallback(false);
            this.index = null;
            this.setUiStateAlt(null);
            this.setSelectedSlotIndex(null);
            this.setCountState(0);
            this.setUiStateInitial(false);
            this.setUiStateFinal(false);
            this.timestamp = 0L;
            this.clearFocusState();
            this.presetCacheStorage.applyLabel(this.labelFallback, this.getCachedPages());
        }
    }

    private void setUiState(WardrobeCacheModel wardrobeCacheModel) {
        MutableState uiState2 = this.uiState;
        uiState2.setValue(wardrobeCacheModel);
    }

    public final Integer getContextMenuSlotIndex() {
        androidx.compose.runtime.State uiStateAux2 = this.uiStateAux;
        return (Integer) uiStateAux2.getValue();
    }

    public final void refreshOverlayPages() {
        AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder = this.getContainerScreenHolder();
        if (containerScreenHolder != null) {
            AbstractPresetOverlayFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
            if (WardrobeSlotParser.INSTANCE.resolveLabelForChestMenu(containerScreenHolder2.getChestMenu()) != null && containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
                this.timestampHolder = null;
                this.applyContainerScreenHolder(containerScreenHolder2, 48);
            }
        }
    }

    private void applyCount(int idx, Keybind keybind) {
        Map keys = this.getPresetPreferences().getKeys();
        Map map = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(keys.entrySet()))) {
            int index2 = ((Number) entry.getKey()).intValue();
            SerializedKeybind value = (SerializedKeybind) entry.getValue();
            if (index2 != idx && (keybind == null || !value.getEntry().isKeybind(keybind))) {
                map.put(entry.getKey(), entry.getValue());
            }
        }
        this.applySetPrefs(SetPrefs.copyWithDefaults(this.getPresetPreferences(), keybind == null ? map : MapsKt.plus(map, TuplesKt.to(idx, new SerializedKeybind(keybind.getKeybind()))), null, 2, null));
    }

    public final String getEmptyOverlayMessage() {
        return "No " + this.labelSecondary + " sets yet. Use Edit to put " + this.labelSecondary + " into a slot.";
    }

    public final void toggleSlotContextMenu(int idx) {
        Integer contextMenuSlotIndex = this.getContextMenuSlotIndex();
        this.setUiStateAux(contextMenuSlotIndex != null && contextMenuSlotIndex == idx ? null : idx);
        this.setUiStateAlt(null);
    }


    public final void requestBackgroundScan() {
        if (this.isReady() && !this.isEditModeActive() && this.timestampHolder == null && !this.isScanningPages()) {
            this.getCachedPages().getStateList().clear();
            this.setUiStateInitial(true);
            this.updateStatePrimary();
        }
    }


    public static final class ItemsHolder {

        public final int count;

        public final int countPrimary;

        public final boolean enabled;

        public final List items;

        public final long timestamp;

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final List getItems() {
            return this.items;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final int getCount() {
            return this.count;
        }

        public ItemsHolder(int count2, int countPrimary2, boolean enabled2, List items2, long timestamp2) {
            this.count = count2;
            this.countPrimary = countPrimary2;
            this.enabled = enabled2;
            this.items = items2;
            this.timestamp = timestamp2;
        }
    }

    public static final class TimestampHolder {

        public final int count;

        public final long timestamp;

        public TimestampHolder(int count2, long timestamp2) {
            this.count = count2;
            this.timestamp = timestamp2;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        public final AbstractPresetOverlayFeature this$0;

        public final Object executeAsync(Continuation continuation) {
            return ((AbstractPresetOverlayFeature.AsyncTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    AbstractPresetOverlayFeature.computePresetCacheStorage(this.this$0).applyLabel(AbstractPresetOverlayFeature.computeLabel(this.this$0), this.this$0.getCachedPages());
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Object invoke(Object obj) {
            return this.executeAsync((Continuation) obj);
        }

        public AsyncTask(AbstractPresetOverlayFeature this0, Continuation continuation) {
            super(1, continuation);
            this.this$0 = this0;
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new AbstractPresetOverlayFeature.AsyncTask(this.this$0, continuation);
        }
    }

    public static final class ContainerScreenHolder {

        public final ContainerScreen containerScreen;

        public final ChestMenu chestMenu;

        public final int count;

        public final int countPrimary;

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final ContainerScreen getContainerScreen() {
            return this.containerScreen;
        }

        public final int getCount() {
            return this.count;
        }

        public final ChestMenu getChestMenu() {
            return this.chestMenu;
        }

        public ContainerScreenHolder(ContainerScreen containerScreen2, ChestMenu chestMenu2, int count2, int countPrimary2) {
            this.containerScreen = containerScreen2;
            this.chestMenu = chestMenu2;
            this.count = count2;
            this.countPrimary = countPrimary2;
        }
    }

    public static final class LabelHolder {

        public final String label;

        public final String labelPrimary;

        public LabelHolder(String label2, String labelPrimary2) {
            this.label = label2;
            this.labelPrimary = labelPrimary2;
        }

        public LabelHolder(ItemStack stack) {
            this(SkyBlockItemUtils.resolveTextSecondary(stack), SkyBlockItemUtils.resolveText(stack));
        }

        public final boolean isReady() {
            return this.labelPrimary.length() == 0;
        }

        public final boolean canHandleLabelHolder(AbstractPresetOverlayFeature.LabelHolder labelHolder) {
            return !this.isReady() && !labelHolder.isReady() ? (this.label.length() > 0 && labelHolder.label.length() > 0 ? Objects.equals(this.label, labelHolder.label) : Objects.equals(this.labelPrimary, labelHolder.labelPrimary)) : this.isReady() && labelHolder.isReady();
        }
    }

}
