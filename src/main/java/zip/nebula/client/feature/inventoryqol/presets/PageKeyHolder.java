package zip.nebula.client.feature.inventoryqol.presets;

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

public final class PageKeyHolder {
      public final StoragePageKey pageKey;
      public final StoragePresetsFeature.PresetHolder presetHolder;
      public final StoragePresetsFeature.PageSpotHolder pageSpotHolder;
      public final StoragePresetsFeature.DataHolderPrimary dataHolderPrimary;
      public final boolean enabled;
      public final boolean enabledPrimary;
      public PresetDiffPlan context;
      public final HashSet seenSet;
      public HashMap cacheMap;
      public AbstractContainerMenu abstractContainerMenu;
      public int count;
      public int countPrimary;
      public int countSecondary;
      public int countFallback;
      public int countExtra;
      public StorageOverlayEntry contextPrimary;
      public StorageOverlayEntry contextSecondary;
      public boolean enabledSecondary;
      public boolean enabledFallback;
      public boolean enabledExtra;

      public final int getCount() {
         return this.count;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final boolean isEnabledExtra() {
         return this.enabledExtra;
      }

      public final void setAbstractContainerMenu(AbstractContainerMenu abstractContainerMenu2) {
         this.abstractContainerMenu = abstractContainerMenu2;
      }

      public final boolean isEnabledSecondary() {
         return this.enabledSecondary;
      }

      public final int getCountExtra() {
         return this.countExtra;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final void setEnabledSecondary(boolean enabledSecondary2) {
         this.enabledSecondary = enabledSecondary2;
      }

      public final void setCountSecondary(int countSecondary2) {
         this.countSecondary = countSecondary2;
      }

      public final void setContextSecondary(StorageOverlayEntry contextSecondary2) {
         this.contextSecondary = contextSecondary2;
      }

      public final HashSet getSeenSet() {
         return this.seenSet;
      }

      public final int getCountFallback() {
         return this.countFallback;
      }

      public final void setCountFallback(int countFallback2) {
         this.countFallback = countFallback2;
      }

      public final HashMap getCacheMap() {
         return this.cacheMap;
      }

      public final void setCacheMap(HashMap cacheMap2) {
         this.cacheMap = cacheMap2;
      }

      public final StorageOverlayEntry getContextSecondary() {
         return this.contextSecondary;
      }

      public final StoragePresetsFeature.PresetHolder getPresetHolder() {
         return this.presetHolder;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final void setEnabledFallback(boolean enabledFallback2) {
         this.enabledFallback = enabledFallback2;
      }

      public final void setContext(PresetDiffPlan context2) {
         this.context = context2;
      }

      public final void setCountPrimary(int countPrimary2) {
         this.countPrimary = countPrimary2;
      }

      public final StoragePresetsFeature.DataHolderPrimary getDataHolderPrimary() {
         return this.dataHolderPrimary;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public PageKeyHolder(
         StoragePageKey storagePageKey,
         StoragePresetsFeature.PresetHolder presetHolder2,
         StoragePresetsFeature.PageSpotHolder pageSpotHolder2,
         StoragePresetsFeature.DataHolderPrimary dataHolderPrimary2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 2) != 0) {
            presetHolder2 = null;
         }

         if ((idx & 4) != 0) {
            pageSpotHolder2 = null;
         }

         if ((idx & 8) != 0) {
            dataHolderPrimary2 = null;
         }

         this(storagePageKey, presetHolder2, pageSpotHolder2, dataHolderPrimary2);
      }

      public PageKeyHolder(StoragePageKey pageKey2, StoragePresetsFeature.PresetHolder presetHolder2, StoragePresetsFeature.PageSpotHolder pageSpotHolder2, StoragePresetsFeature.DataHolderPrimary dataHolderPrimary2) {
         super();
         this.pageKey = pageKey2;
         this.presetHolder = presetHolder2;
         this.pageSpotHolder = pageSpotHolder2;
         this.dataHolderPrimary = dataHolderPrimary2;
         this.enabled = this.presetHolder != null || this.pageSpotHolder != null || this.dataHolderPrimary != null;
         this.enabledPrimary = this.pageKey == null
            && this.presetHolder == null
            && this.dataHolderPrimary == null
            && (this.pageSpotHolder != null ? this.pageSpotHolder.getPageSpot() : null) == null;
         this.seenSet = new HashSet();
         this.cacheMap = new HashMap();
         this.countPrimary = Integer.MAX_VALUE;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }

      public final StoragePresetsFeature.PageSpotHolder getPageSpotHolder() {
         return this.pageSpotHolder;
      }

      public final AbstractContainerMenu getAbstractContainerMenu() {
         return this.abstractContainerMenu;
      }

      public final void setEnabledExtra(boolean enabledExtra2) {
         this.enabledExtra = enabledExtra2;
      }

      public final StoragePageKey getPageKey() {
         return this.pageKey;
      }

      public final void setContextPrimary(StorageOverlayEntry contextPrimary2) {
         this.contextPrimary = contextPrimary2;
      }

      public final PresetDiffPlan getContext() {
         return this.context;
      }

      public final boolean isEnabledFallback() {
         return this.enabledFallback;
      }

      public final void setCountExtra(int countExtra2) {
         this.countExtra = countExtra2;
      }

      public final StorageOverlayEntry getContextPrimary() {
         return this.contextPrimary;
      }
   
      public PageKeyHolder(StoragePageKey storagePageKey, StoragePresetsFeature.PageSpotHolder pageSpotHolder2) {
         this(storagePageKey, (StoragePresetsFeature.PresetHolder) null, pageSpotHolder2, (StoragePresetsFeature.DataHolderPrimary) null, 10, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PageKeyHolder(StoragePageKey storagePageKey) {
         this(storagePageKey, (StoragePresetsFeature.PresetHolder) null, (StoragePresetsFeature.PageSpotHolder) null, (StoragePresetsFeature.DataHolderPrimary) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PageKeyHolder(StoragePageKey storagePageKey, StoragePresetsFeature.PresetHolder presetHolder2) {
         this(storagePageKey, presetHolder2, (StoragePresetsFeature.PageSpotHolder) null, (StoragePresetsFeature.DataHolderPrimary) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PageKeyHolder(StoragePageKey storagePageKey, StoragePresetsFeature.DataHolderPrimary dataHolderPrimary2) {
         this(storagePageKey, (StoragePresetsFeature.PresetHolder) null, (StoragePresetsFeature.PageSpotHolder) null, dataHolderPrimary2, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
