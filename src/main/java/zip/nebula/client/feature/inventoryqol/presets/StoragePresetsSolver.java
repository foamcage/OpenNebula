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

/** Extracted helper routines for {@link StoragePresetsFeature}. */
final class StoragePresetsSolver {
    private StoragePresetsSolver() {}

    static void applyAbstractContainerMenu(StoragePresetsFeature self, AbstractContainerMenu abstractContainerMenu2, long longVal) {
      if (StoragePresetsFeature.abstractContainerMenuHolder != null) {
         StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder2 = StoragePresetsFeature.abstractContainerMenuHolder;
         if (abstractContainerMenuHolder2.getAbstractContainerMenu() == abstractContainerMenu2 && longVal <= abstractContainerMenuHolder2.getTimestamp()) {
            boolean flag = false;

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(abstractContainerMenuHolder2.getCacheMap().entrySet()))) {
               int idx = ((Number)entry.getKey()).intValue();
               ItemStack value = (ItemStack)entry.getValue();
               if (idx < abstractContainerMenu2.slots.size() && !ItemStack.matches(((Slot)abstractContainerMenu2.slots.get(idx)).getItem(), value)) {
                  ((Slot)abstractContainerMenu2.slots.get(idx)).set(value.copy());
                  flag = true;
               }
            }

            if (!ItemStack.matches(abstractContainerMenu2.getCarried(), abstractContainerMenuHolder2.getItemStack())) {
               abstractContainerMenu2.setCarried(abstractContainerMenuHolder2.getItemStack().copy());
               flag = true;
            }

            if (flag) {
               NebulaChatLogger.logText("Storage", "Kept our click through Hypixel's resync");
            }
         } else {
            StoragePresetsFeature.abstractContainerMenuHolder = null;
         }
      }
   }

    static void applyContainerScreenHolder(StoragePresetsFeature self, StoragePresetsFeature.ContainerScreenHolder containerScreenHolder) {
      long nowMs = System.currentTimeMillis();
      PageKeyHolder pageKeyHolder2 = StoragePresetsFeature.pageKeyHolder;
      if (pageKeyHolder2 != null) {
         StoragePresetsFeature.INSTANCE.applyPageKeyHolderExtra(pageKeyHolder2, nowMs);
      } else {
         StoragePresetsFeature.TimestampHolderPrimary timestampHolderPrimary2 = StoragePresetsFeature.timestampHolderPrimary;
         switch ((Object) (timestampHolderPrimary2)) {
            case null -> {
      self.applyContainerScreenHolder(containerScreenHolder, nowMs);
            }
            case zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature.PageKeyHolderSecondary _ -> {
      self.applyContainerScreenHolder(containerScreenHolder, (StoragePresetsFeature.PageKeyHolderSecondary)timestampHolderPrimary2, nowMs);
            }
            case zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature.DataHolder _ -> {
      if (Objects.equals(containerScreenHolder.getContext(), ((StoragePresetsFeature.DataHolder)timestampHolderPrimary2).getContext())) {
                  self.updateStateCurrent();
               } else {
                  self.applyContext(((StoragePresetsFeature.DataHolder)timestampHolderPrimary2).getContext(), nowMs);
               }
            }
            default -> {
      throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

    static void applyContainerScreenHolder(StoragePresetsFeature self, StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int offset, ContainerInput containerInput) {
      ChestMenu chestMenu = containerScreenHolder.getChestMenu();
      Iterable slots = chestMenu.slots;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(slots, 10));

      for (Object item : slots) {
         Slot slot = (Slot)item;
         list.add(slot.getItem().copy());
      }

      List list2 = (List)list;
      ItemStack stack = chestMenu.getCarried().copy();
      self.applyAbstractContainerMenu(chestMenu, idx, offset, containerInput);
      Iterator it = list2.iterator();
      int index = 0;

      while (it.hasNext()) {
         int index2 = index++;
         ItemStack stack2 = (ItemStack)it.next();
         if (!ItemStack.matches(((Slot)chestMenu.slots.get(index2)).getItem(), stack2)) {
            ((Slot)chestMenu.slots.get(index2)).set(stack2);
         }
      }

      chestMenu.setCarried(stack);
   }

    static boolean canHandlePageKey(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx) {
      boolean flag = false;
      if (self.getUiStatePrimary().getNONEEnum(storagePageKey) == StorageSortAction.AUTO_SORT) {
         List list = (List)self.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey);
         if ((list != null ? (PresetItemMatcher)CollectionsKt.getOrNull(list, idx) : null) != null) {
            label35: {
               list = (List)self.getUiState().getObservableMap().get(storagePageKey);
               if (list != null) {
                  ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, idx);
                  if (orNull != null) {
                     flag = orNull.isEmpty();
                     break label35;
                  }
               }

               flag = false;
            }

            if (flag) {
               return true;
            }
         }
      }

      return false;
   }

    static void onRenderScreenEvent(StoragePresetsFeature self, RenderScreenEvent renderScreenEvent) {
      if (self.isUiStateMapped()) {
         if (self.getContainerScreenHolder() != null) {
            self.updateStateDeferred();
         } else if (StoragePresetsFeature.pageKeyHolder != null) {
            PageKeyHolder pageKeyHolder2 = StoragePresetsFeature.pageKeyHolder;
            StoragePresetsFeature.INSTANCE.applyPageKeyHolderExtra(pageKeyHolder2, System.currentTimeMillis());
         }
      }

      PresetItemMatcher uiStateCached2 = self.getUiStateCached();
      if (uiStateCached2 != null) {
         PresetItemMatcher presetItemMatcher = uiStateCached2;
         Screen screen2 = renderScreenEvent.getScreen();
         AbstractContainerScreen abstractContainerScreen = screen2 instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen2 : null;
         if (screen2 instanceof AbstractContainerScreen) {
            AbstractContainerScreen abstractContainerScreen2 = abstractContainerScreen;
            if (self.shouldInterceptSlotClicks(abstractContainerScreen2)) {
               renderScreenEvent.getDrawContext().nextStratum();
               renderScreenEvent.getDrawContext().item(presetItemMatcher.getPreviewStack(), renderScreenEvent.getMouseX() - 8, renderScreenEvent.getMouseY() - 8);
            }
         }
      }
   }

    static void onScreenMouseClickedEvent(StoragePresetsFeature self, ScreenMouseClickedEvent screenMouseClickedEvent) {
      if (self.isUiStateMapped()) {
         screenMouseClickedEvent.cancel();
      } else if (self.isReady() && StoragePresetsFeature.enabled) {
         screenMouseClickedEvent.cancel();
         Screen screen2 = screenMouseClickedEvent.getScreen();
         AbstractContainerScreen abstractContainerScreen = screen2 instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen2 : null;
         Slot slot;
         if (screen2 instanceof AbstractContainerScreen) {
            AbstractContainerScreen abstractContainerScreen2 = abstractContainerScreen;
            slot = ((AbstractContainerScreenAccessor)abstractContainerScreen2).nebulaClient$getHoveredSlot();
         } else {
            slot = null;
         }

         Slot slot2 = slot;
         if (screenMouseClickedEvent.getClick().button() == 0 && slot2 != null && slot2.container instanceof Inventory && slot2.hasItem()) {
            self.applyItemStack(slot2.getItem());
         }
      } else {
         StoragePresetsFeature.abstractContainerMenuHolder = null;
      }
   }

    static void applyCountSecondary(StoragePresetsFeature self, int idx, ItemIdentifierType itemIdentifierType) {
      String uiStateInitial2 = self.getUiStateInitial();
      if (uiStateInitial2 != null) {
         String str = uiStateInitial2;
         InventoryPreset inventoryPreset2 = self.getUiStatePrimary().resolveTextPrimary(str);
         if (inventoryPreset2 != null) {
            PresetSlot slotOrAny = inventoryPreset2.getSlotOrAny(idx);
            if (slotOrAny != null) {
               PresetItemMatcher itemStack = slotOrAny.getItem();
               if (itemStack != null) {
                  PresetItemMatcher presetItemMatcher = itemStack;
                  PresetItemMatcher presetItemMatcher2 = PresetItemMatcher.COMPANION.fromMode(presetItemMatcher.getPreviewStack(), itemIdentifierType);
                  if (presetItemMatcher2 != null) {
                     PresetItemMatcher presetItemMatcher3 = presetItemMatcher2;
                     StoragePresetsFeature.INSTANCE.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForCountPrimary(idx, presetItemMatcher3, (InventoryPreset) inventoryPreset)));
                  }

                  self.setUiStateFinal(null);
                  return;
               }
            }
         }
      }
   }

    static void applyCountPrimary(StoragePresetsFeature self, int idx) {
      StoragePresetsFeature.PageKeyHolderPrimary uiStateFormatted2 = self.getUiStateFormatted();
      if (uiStateFormatted2 != null) {
         StoragePresetsFeature.PageKeyHolderPrimary pageKeyHolderPrimary = uiStateFormatted2;
         if (!pageKeyHolderPrimary.getStateList().contains(idx)) {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
            if (containerScreenHolder != null) {
               StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
               ChestMenu chestMenu = containerScreenHolder2.getChestMenu();
               int index = 9 + idx;
               if (Objects.equals(containerScreenHolder2.getContext(), pageKeyHolderPrimary.getPageKey()) && index < chestMenu.getRowCount() * 9) {
                  Slot slot = (Slot)chestMenu.slots.get(index);
                  ItemStack carried = chestMenu.getCarried();
                  if (carried.getCount() > pageKeyHolderPrimary.getStateList().size()) {
                     if (AbstractContainerMenu.canItemQuickReplace(slot, carried, true) && slot.mayPlace(carried) && chestMenu.canDragTo(slot)) {
                        pageKeyHolderPrimary.getStateList().add(idx);
                     }
                  }
               }
            }
         }
      }
   }

    static boolean canHandlePageKey(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx, boolean flag) {
      if (!self.isUiStateMapped() && !self.isReady() && self.getUiStateResolved() == null && StoragePresetsFeature.timestampHolderPrimary == null) {
         if ((KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0) {
            return false;
         } else {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
            if (containerScreenHolder == null) {
               return false;
            } else {
               StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
               if (Objects.equals(containerScreenHolder2.getContext(), storagePageKey) && containerScreenHolder2.getChestMenu() == StoragePresetsFeature.abstractContainerMenu && !containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
                  self.setUiStateFormatted(new StoragePresetsFeature.PageKeyHolderPrimary(storagePageKey, idx, flag));
                  return true;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

    static Integer resolveIndexForChestMenu(StoragePresetsFeature self, ChestMenu chestMenu, int idx) {
      Iterable slots = chestMenu.slots;
      Iterator it = slots.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         Slot slot = (Slot)item;
         if (slot.container instanceof Inventory && slot.getContainerSlot() == idx) {
            obj = item;
            break;
         }
      }

      return (Slot)obj != null ? ((Slot)obj).index : null;
   }

    static void onContainerKeyEvent(StoragePresetsFeature self, ContainerKeyEvent containerKeyEvent) {
      if (containerKeyEvent.getInput().isEscape() || MinecraftAccessor.getInstance().options.keyInventory.matches(containerKeyEvent.getInput())) {
         StoragePresetsFeature.timestamp = 0L;
      }

      if (self.isUiStateMapped() && !self.isVisibleForScreen(containerKeyEvent.getScreen())) {
         if (containerKeyEvent.getInput().isEscape() || MinecraftAccessor.getInstance().options.keyInventory.matches(containerKeyEvent.getInput())) {
            self.updateStateDerived();
         }

         containerKeyEvent.cancel();
      } else if (!self.isVisibleForScreen(containerKeyEvent.getScreen()) && self.canHandleKeyEvent(containerKeyEvent.getInput())) {
         containerKeyEvent.cancel();
      } else {
         if (self.isUiStateFallback() && self.isVisibleForScreen(containerKeyEvent.getScreen()) && self.canHandleKeyEventPrimary(containerKeyEvent.getInput())) {
            containerKeyEvent.cancel();
         }
      }
   }

    static void applyPageKeyNext(StoragePresetsFeature self, StoragePageKey storagePageKey) {
      if (!self.isUiStateMapped()) {
         List list = (List)self.getUiState().getObservableMap().get(storagePageKey);
         if (list != null) {
            List list2 = list;
            self.getUiStatePrimary().processStoragePage(storagePageKey, list2.size());
            self.setUiStateDerived(null);
            self.setUiStateResolved(null);
            if (self.getUiStatePrimary().getObservableList().contains(storagePageKey)) {
               self.getUiStatePrimary().registerStoragePage(storagePageKey);
            }

            self.updateStateScoped();
            self.updateState();
            self.setUiStateCurrent(null);
            self.setUiStateActive(storagePageKey);
            self.requestFocusRefresh();
         }
      }
   }

    static void applyLabelNext(StoragePresetsFeature self, String str) {
      StoragePresetsFeature.TimestampHolderPrimary timestampHolderPrimary2 = StoragePresetsFeature.timestampHolderPrimary;
      StoragePresetsFeature.PageKeyHolderSecondary pageKeyHolderSecondary = timestampHolderPrimary2 instanceof StoragePresetsFeature.PageKeyHolderSecondary ? (StoragePresetsFeature.PageKeyHolderSecondary)timestampHolderPrimary2 : null;
      boolean flag;
      if (timestampHolderPrimary2 instanceof StoragePresetsFeature.PageKeyHolderSecondary) {
         StoragePresetsFeature.PageKeyHolderSecondary pageKeyHolderSecondary2 = pageKeyHolderSecondary;
         flag = pageKeyHolderSecondary2.getCountSecondary() >= 0 && !pageKeyHolderSecondary2.isEnabled();
      } else {
         flag = false;
      }

      boolean matched = flag;
      NebulaChatLogger.logText("Storage", "Click dropped: " + str);
      if (matched) {
         NebulaChatLogger.processTextPrimary("Storage", "The item you held is in your inventory, " + str + ".");
      }

      self.updateStateCurrent();
   }

    static List getItemsPrimary(StoragePresetsFeature self) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            byte sizeDp = 36;
            ArrayList list = new ArrayList(sizeDp);

            for (int i = 0; i < sizeDp; i++) {
               list.add(inventory2.getItem(i));
            }

            return list;
         }
      }

      return null;
   }

    static void applyCount(StoragePresetsFeature self, int idx, boolean flag) {
      if (!self.isUiStateMapped() && !self.isReady()) {
         self.updateStateShared();
         self.setUiStateResolved(null);
         if (StoragePresetsFeature.timestampHolderPrimary == null) {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
            if (containerScreenHolder != null) {
               StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
               if (Objects.equals(containerScreenHolder2.getContext(), StorageIndexProvider.INSTANCE) && containerScreenHolder2.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
                  boolean matched = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0;
                  self.applyContainerScreenHolder(containerScreenHolder2, idx, flag ? 1 : 0, matched ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
               } else {
                  self.applyContext(StorageIndexProvider.INSTANCE);
               }
            }
         }
      }
   }

    static void applyPageKey(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx, ItemIdentifierType itemIdentifierType) {
      List list = (List)self.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey);
      if (list != null) {
         PresetItemMatcher orNull = (PresetItemMatcher)CollectionsKt.getOrNull(list, idx);
         if (orNull != null) {
            PresetItemMatcher presetItemMatcher = orNull;
            PresetItemMatcher presetItemMatcher2 = PresetItemMatcher.COMPANION.fromMode(presetItemMatcher.getPreviewStack(), itemIdentifierType);
            if (presetItemMatcher2 != null) {
               PresetItemMatcher presetItemMatcher3 = presetItemMatcher2;
               StoragePresetsFeature.INSTANCE.getUiStatePrimary().processStoragePageAlt(storagePageKey, idx, presetItemMatcher3);
            }

            self.setUiStateCurrent(null);
            return;
         }
      }
   }

    static NamedStorageEntry resolveContextForScreen(StoragePresetsFeature self, Screen screen2) {
      if (screen2 != StoragePresetsFeature.screen) {
         StoragePresetsFeature.screen = screen2;
         ContainerScreen containerScreen = screen2 instanceof ContainerScreen ? (ContainerScreen)screen2 : null;
         NamedStorageEntry namedStorageEntry;
         if (screen2 instanceof ContainerScreen) {
            ContainerScreen containerScreen2 = containerScreen;
            namedStorageEntry = StorageIndexSerializer.INSTANCE.resolveContextForLabel(containerScreen2.getTitle().getString());
         } else {
            namedStorageEntry = null;
         }

         StoragePresetsFeature.contextPrimary = namedStorageEntry;
      }

      return StoragePresetsFeature.contextPrimary;
   }

    static boolean canHandlePageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, boolean flag, long longVal) {
      while (self.canHandleTimestamp(longVal) && (pageKeyHolder2.getCountFallback() < 400 || !abstractContainerMenu2.getCarried().isEmpty())) {
         switch (StoragePresetsFeature.computePhase(self, abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, false, 16, null)) {
            case CLICKED:
               break;
            case STUCK:
               self.applyPageKeyHolder(pageKeyHolder2, "nowhere to put the held item");
               return false;
            case DONE:
               return (abstractContainerMenu2.getCarried().isEmpty()) && (pageKeyHolder2.getCountFallback() >= 400 || self.computePhase(abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, true) == StoragePresetsFeature.Phase.DONE);
            default:
               throw new NoWhenBranchMatchedException();
         }
      }

      return (abstractContainerMenu2.getCarried().isEmpty()) && (pageKeyHolder2.getCountFallback() >= 400 || self.computePhase(abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, true) == StoragePresetsFeature.Phase.DONE);
   }

    static void applyPageKeyPrimary(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx) {
      List list = (List)self.getUiState().getObservableMap().get(storagePageKey);
      if (list != null) {
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, idx);
         if (orNull != null) {
            ItemStack stack = orNull;
            ItemStack stack2 = !stack.isEmpty() ? stack : null;
            if (stack2 != null) {
               ItemStack stack3 = stack2;
               self.getUiStatePrimary().processStoragePageAlt(storagePageKey, idx, PresetItemMatcher.COMPANION.fromBestKey(stack3));
               self.setUiStateCurrent(null);
               return;
            }
         }
      }
   }

    static StoragePresetsFeature.Phase computePhase(StoragePresetsFeature presetsInfoFeature, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, PageKeyHolder pageKeyHolder2, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 16) != 0) {
         flag2 = false;
      }

      return presetsInfoFeature.computePhase(abstractContainerMenu2, storagePageKey, pageKeyHolder2, flag, flag2);
   }

    static void applyLabelFallback(StoragePresetsFeature self, String str) {
      if (!self.isUiStateMapped() && self.getUiStatePrimary().resolveTextPrimary(str) != null) {
         self.updateStatePrimary();
         self.setUiStateDerived(null);
         self.setUiStateResolved(null);
         self.updateStateFallback();
         self.updateState();
         self.setUiStateFinal(null);
         self.setUiStateShared(null);
         self.setUiStateLocal(false);
         self.setUiStateSecondary("");
         self.setUiStateInitial(str);
         self.requestFocusRefresh();
      }
   }

    static List resolveItemsForEntries(ArrayList list, PresetDiffPlan presetDiffPlan, AbstractContainerMenu abstractContainerMenu2, ItemStackKey itemStackKey) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Pair pair2 = (Pair)item;
         StorageOverlayEntry storageOverlayEntry = (StorageOverlayEntry)pair2.component1();
         int idx = ((Number)pair2.component2()).intValue();
         if (presetDiffPlan.needsItemAtSlot(storageOverlayEntry, StoragePresetsFeature.computeItemStack(abstractContainerMenu2, idx), itemStackKey)) {
            list2.add(item);
         }
      }

      return (List)list2;
   }

    static void onSend(StoragePresetsFeature self, PacketEvent.Send send) {
      if (send.getPacket() instanceof ServerboundChatCommandPacket) {
         long nowMs = System.currentTimeMillis();
         ArrayDeque arrayDeque = StoragePresetsFeature.queuePrimary;
         synchronized (arrayDeque) {
            StoragePresetsFeature.queuePrimary.addLast(nowMs);

            while (nowMs - ((Number)StoragePresetsFeature.queuePrimary.first()).longValue() >= 10000L) {
               StoragePresetsFeature.queuePrimary.removeFirst();
            }

         }
      }
   }

    static StoragePresetsFeature.ContainerScreenHolder getContainerScreenHolder(StoragePresetsFeature self) {
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      if (!(screen2 instanceof ContainerScreen)) {
         return null;
      } else {
         ContainerScreen containerScreen = (screen2 instanceof ContainerScreen ? (ContainerScreen)screen2 : null);
         NamedStorageEntry namedStorageEntry = self.resolveContextForScreen(containerScreen);
         if (namedStorageEntry == null) {
            return null;
         } else {
            NamedStorageEntry namedStorageEntry2 = namedStorageEntry;
            return new StoragePresetsFeature.ContainerScreenHolder(containerScreen, (ChestMenu)containerScreen.getMenu(), namedStorageEntry2);
         }
      }
   }
}
