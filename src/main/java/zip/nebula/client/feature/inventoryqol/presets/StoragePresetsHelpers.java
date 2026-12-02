package zip.nebula.client.feature.inventoryqol.presets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;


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
final class StoragePresetsHelpers {
    private StoragePresetsHelpers() {}

    static StoragePresetsFeature.Phase computePhase(StoragePresetsFeature self, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, PageKeyHolder pageKeyHolder2) {
      ArrayList list = new ArrayList();
      Object contextPrimary2 = pageKeyHolder2.getContextPrimary();
      if (contextPrimary2 != null) {
         StorageOverlayEntry storageOverlayEntry = ((StorageOverlayEntry) contextPrimary2);

         Integer intVal = switch ((Object) (storageOverlayEntry)) {
         case zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot _ -> Objects.equals(((StoragePageSpot)storageOverlayEntry).getKey(), storagePageKey) ? 9 + ((StoragePageSpot)storageOverlayEntry).getIndex() : null;
         case zip.nebula.client.feature.inventoryqol.custom.InvSpot _ -> {
               Iterable slots = abstractContainerMenu2.slots;
               Iterator it = slots.iterator();

               contextPrimary2 = null;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Slot slot = (Slot)obj;
                  if (slot.container instanceof Inventory && slot.getContainerSlot() == ((InvSpot)storageOverlayEntry).getSlot()) {
                     contextPrimary2 = obj;
                     break;
                  }
               }

               yield (Slot)(contextPrimary2) != null ? ((Slot)(contextPrimary2)).index : null;
            }
         case null, default -> throw new NoWhenBranchMatchedException();
      };
         if (intVal != null) {
            list.add(TuplesKt.to(storageOverlayEntry, intVal));
         }
      }

      for (Slot slot2 : abstractContainerMenu2.slots) {
         if (slot2.container instanceof Inventory) {
            int containerSlot = slot2.getContainerSlot();
            if ((9 <= containerSlot) && (containerSlot < 36)) {
               list.add(TuplesKt.to(new InvSpot(slot2.getContainerSlot()), slot2.index));
            }
         }
      }

      if (storagePageKey != null && abstractContainerMenu2 instanceof ChestMenu) {
         int idx = 0;

         for (int i = ((ChestMenu)abstractContainerMenu2).getRowCount() * 9 - 9; idx < i; idx++) {
            list.add(TuplesKt.to(new StoragePageSpot(storagePageKey, idx), 9 + idx));
         }
      }

      Iterable iterable = list;
      Iterator it2 = iterable.iterator();

      contextPrimary2 = null;
      while (it2.hasNext()) {

         Object item = it2.next();
         Pair pair2 = (Pair)item;
         int index = ((Number)pair2.component2()).intValue();
         if (index < abstractContainerMenu2.slots.size() && ((Slot)abstractContainerMenu2.slots.get(index)).getItem().isEmpty()) {
            contextPrimary2 = item;
            break;
         }
      }

      Object pair3 = (contextPrimary2);
      if ((kotlin.Pair)(contextPrimary2) == null) {
         return StoragePresetsFeature.Phase.STUCK;
      } else {
         Pair pair4 = ((Pair) pair3);
         return self.computePhase(abstractContainerMenu2, pageKeyHolder2, (StorageOverlayEntry)pair4.getFirst(), ((Number)pair4.getSecond()).intValue());
      }
   }

    static InventoryPreset resolvePresetForKey(StoragePresetsFeature self, Key key, int idx) {
      int index = 0;
      self.updateStateAlt();
      Iterable secondaryObservableList = self.getUiStatePrimary().getSecondaryObservableList();
      Iterator it = secondaryObservableList.iterator();

      Object obj;
      while (true) {
         if (it.hasNext()) {
            Object item = it.next();
            PresetCategory presetCategory = (PresetCategory)item;
            obj = presetCategory.getKey();
            if (!(obj != null) || (!((Keybind)obj).isKey(key, idx))) {
               continue;
            }

            obj = item;
            break;
         }

         obj = null;
         break;
      }

      PresetCategory presetCategory2 = (PresetCategory)obj;
      if (presetCategory2 != null) {
         List list = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveItems(presetCategory2.getId());
         if (list.isEmpty()) {
            return null;
         } else {
            int index2 = 0;
            Iterator it2 = list.iterator();

            index = -1;
            while (it2.hasNext()) {

               Object item2 = it2.next();
               InventoryPreset inventoryPreset = (InventoryPreset)item2;
               if (Objects.equals(inventoryPreset.getId(), StoragePresetsFeature.INSTANCE.getUiStatePrimary().getText())) {
                  index = index2;
                  break;
               }

               index2++;
            }

            int index3 = index;
            return index3 < 0 ? (InventoryPreset)CollectionsKt.first(list) : (InventoryPreset)list.get((index3 + 1) % list.size());
         }
      } else {
         Iterable primaryObservableList = self.getUiStatePrimary().getPrimaryObservableList();
         Iterator it3 = primaryObservableList.iterator();

         while (true) {
            if (it3.hasNext()) {
               Object item3 = it3.next();
               InventoryPreset inventoryPreset2 = (InventoryPreset)item3;
               obj = inventoryPreset2.getKey();
               if (!(obj != null) || (!((Keybind)obj).isKey(key, idx))) {
                  continue;
               }

               obj = item3;
               break;
            }

            obj = null;
            break;
         }

         return (InventoryPreset)obj;
      }
   }

    static String resolveLabelForContext(StoragePresetsFeature self, PresetItemMatcher presetItemMatcher) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            Iterable iterable = RangesKt.until(0, 36);
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  int idx = ((IntIterator)it).nextInt();
                  if (presetItemMatcher.matches(inventory2.getItem(idx))) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               return "your inventory";
            }
         }
      }

      for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(self.getUiState().getObservableList()))) {
         List list = (List)self.getUiState().getObservableMap().get(storagePageKey);
         boolean matched;
         if (list == null) {
            matched = false;
         } else {
            Iterable iterable2 = list;
            boolean matched2;
            if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
               matched2 = false;
            } else {
               Iterator it2 = iterable2.iterator();

               matched2 = false;
               while (it2.hasNext()) {

                  Object obj = it2.next();
                  ItemStack stack = (ItemStack)obj;
                  if (presetItemMatcher.matches(stack)) {
                     matched2 = true;
                     break;
                  }
               }
            }

            matched = matched2;
         }

         if (matched) {
            return self.getUiStatePrimary().getText(storagePageKey);
         }
      }

      return null;
   }

    static void updateStateTracked(StoragePresetsFeature self) {
      if (!self.isUiStateMapped()) {
         self.updateStateAlt();
         Iterable primaryObservableList = self.getUiStatePrimary().getPrimaryObservableList();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(primaryObservableList, 10));

         for (Object item : primaryObservableList) {
            InventoryPreset inventoryPreset = (InventoryPreset)item;
            list.add(inventoryPreset.getName());
         }

         Set set = CollectionsKt.toSet((List)list);
         Sequence sequence = SequencesKt.map(
            SequencesKt.generateSequence(Integer.valueOf(1), ((kotlin.jvm.functions.Function1) number -> StoragePresetsFeature.resolveIndexForCountPrimary(KotlinReflectBridge.unboxInt(number)))), ((kotlin.jvm.functions.Function1) number -> StoragePresetsFeature.resolvePreset(KotlinReflectBridge.unboxInt(number)))
         );

         for (Object item2 : KotlinResultUtils.iterable(sequence)) {
            String str = (String)item2;
            if (!set.contains(str)) {
               String text = (String)item2;
               InventoryPreset.Companion COMPANION2 = InventoryPreset.COMPANION;
               Object itemsPrimary = self.getItemsPrimary();
               if (itemsPrimary == null) {
                  return;
               }

               InventoryPreset inventoryPreset2 = COMPANION2.captureFromInventory(((List) itemsPrimary), false, text);
               itemsPrimary = null;
               Object obj = null;
               Object item3 = null;
               Object item4 = null;
               Object item5 = null;
               boolean flag = false;
               String textPrimary = self.getUiStatePrimary().getTextPrimary();
               if (textPrimary != null) {
                  String text2 = textPrimary;
                  boolean matched = false;
                  Object item6 = null;
                  Object item7 = null;
                  Object item8 = null;
                  Object item9 = null;
                  Object item10 = null;
                  InventoryPreset inventoryPreset3 = inventoryPreset2;
                  boolean matched2 = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveText(text2) != null;
                  inventoryPreset2 = inventoryPreset3;
                  itemsPrimary = item10;
                  obj = item9;
                  item3 = item8;
                  item4 = item7;
                  item5 = item6;
                  flag = matched;
                  textPrimary = matched2 ? text2 : null;
               } else {
                  textPrimary = null;
               }

               InventoryPreset inventoryPreset4 = InventoryPreset.copyWithDefaults(
                  inventoryPreset2, ((java.lang.String)(itemsPrimary)), (String)obj, (List)item3, (Keybind)item4, (String)item5, flag, textPrimary, 63, null
               );
               StoragePresetStore.invokeWithDefaults(self.getUiStatePrimary(), inventoryPreset4, null, 2, null);
               self.applyLabelFallback(inventoryPreset4.getId());
               return;
            }
         }

         throw new NoSuchElementException("Sequence contains no element matching the predicate.");
      }
   }

    static StoragePresetsFeature.Phase computePhase(StoragePresetsFeature self, AbstractContainerMenu abstractContainerMenu2, PageKeyHolder pageKeyHolder2, StorageOverlayEntry storageOverlayEntry, int idx) {
      boolean isEmpty = abstractContainerMenu2.getCarried().isEmpty();
      ItemStack itemStack = ((Slot)abstractContainerMenu2.slots.get(idx)).getItem();
      PresetDiffPlan context2 = pageKeyHolder2.getContext();
      if (isEmpty) {
         pageKeyHolder2.setContextPrimary(storageOverlayEntry);
         if ((context2 != null) && (context2.shouldClearSlot(storageOverlayEntry, itemStack))) {
            self.setCountStateFallback(RangesKt.coerceAtLeast(self.getCountStateFallback() - 1, 0));
         }

         if (pageKeyHolder2.getPresetHolder() != null && storageOverlayEntry instanceof StoragePageSpot) {
            self.getUiStatePrimary().registerText(SkyBlockItemUtils.resolveTextSecondary(itemStack), (StoragePageSpot)storageOverlayEntry);
         }
      }

      StorageOverlayEntry storageOverlayEntry2 = !itemStack.isEmpty() ? storageOverlayEntry : null;
      boolean flag = storageOverlayEntry instanceof StoragePageSpot
         || storageOverlayEntry instanceof InvSpot && pageKeyHolder2.getSeenSet().contains(((InvSpot)storageOverlayEntry).getSlot());
      if (storageOverlayEntry instanceof InvSpot) {
         if (isEmpty) {
            pageKeyHolder2.getSeenSet().remove(((InvSpot)storageOverlayEntry).getSlot());
         } else if (itemStack.isEmpty()) {
            PresetSlotTarget presetSlotTarget;
            label128: {
               if (context2 != null) {
                  Map slotTargets = context2.getSlotTargets();
                  if (slotTargets != null) {
                     presetSlotTarget = (PresetSlotTarget)slotTargets.get(storageOverlayEntry);
                     break label128;
                  }
               }

               presetSlotTarget = null;
            }

            boolean matched = presetSlotTarget == null
               || pageKeyHolder2.isEnabledSecondary()
                  && (!(context2 != null) || (!context2.needsItemAtSlot(storageOverlayEntry, itemStack, ItemStackKey.COMPANION.of(abstractContainerMenu2.getCarried()))));
            if (matched) {
               pageKeyHolder2.getSeenSet().add(((InvSpot)storageOverlayEntry).getSlot());
            }
         }
      }

      if (storageOverlayEntry2 != null) {
         pageKeyHolder2.setContextSecondary(storageOverlayEntry2);
         pageKeyHolder2.setEnabledSecondary(flag);
      }

      if (storageOverlayEntry instanceof StoragePageSpot
         && CustomInventoryFeature.INSTANCE.isReady()
         && CustomInventoryFeature.INSTANCE.canHandleContainerInput(ContainerInput.PICKUP, 0, !itemStack.isEmpty(), !isEmpty)) {
         long nowNanos = System.nanoTime();
         CollectionsKt.removeAll(StoragePresetsFeature.stateList, ((kotlin.jvm.functions.Function1) pageKeyHolderExtra -> StoragePresetsFeature.matchesTimestamp(nowNanos, (StoragePresetsFeature.PageKeyHolderExtra) pageKeyHolderExtra)));
         StoragePresetsFeature.stateList.add(new StoragePresetsFeature.PageKeyHolderExtra(((StoragePageSpot)storageOverlayEntry).getKey(), ((StoragePageSpot)storageOverlayEntry).getIndex(), nowNanos));
      }

      self.applyAbstractContainerMenuPrimary(abstractContainerMenu2, idx, 0, ContainerInput.PICKUP);
      self.applyPageKeyHolder(pageKeyHolder2);
      return StoragePresetsFeature.Phase.CLICKED;
   }

    static void onPost(StoragePresetsFeature self, MinecraftTickEvent.Post post) {
      int idx = StoragePresetsFeature.tickCounterPrimary++;
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      if (self.isReadyPrimary() && screen2 != null && self.resolveContextForScreen(screen2) != null) {
         StoragePresetsFeature.countPrimary = StoragePresetsFeature.tickCounterPrimary;
         if (!StoragePresetsFeature.enabled) {
            self.updateStateResolved();
         }

         self.updateStateDeferred();
      } else if (StoragePresetsFeature.enabled && StoragePresetsFeature.tickCounterPrimary - StoragePresetsFeature.countPrimary > 3) {
         self.resetState();
      }

      if (StoragePresetsFeature.timestampHolderPrimary != null) {
         StoragePresetsFeature.TimestampHolderPrimary timestampHolderPrimary2 = StoragePresetsFeature.timestampHolderPrimary;
         if (StoragePresetsFeature.INSTANCE.transformTimestamp(timestampHolderPrimary2.getPresetTimestamp(), System.currentTimeMillis()) > 6000L) {
            StoragePresetsFeature.INSTANCE.applyLabelNext("the page didn't open");
         }
      }

      if (StoragePresetsFeature.enabled) {
         self.updateStateFinal();
      }

      if ((StoragePresetsFeature.pageKeyHolder != null ? StoragePresetsFeature.pageKeyHolder.getPresetHolder() : null) != null && self.getContainerScreenHolder() == null) {
         if (StoragePresetsFeature.pageKeyHolder != null) {
            PageKeyHolder pageKeyHolder2 = StoragePresetsFeature.pageKeyHolder;
            StoragePresetsFeature.INSTANCE.applyPageKeyHolderExtra(pageKeyHolder2, System.currentTimeMillis());
         }
      }

      long nowMs = System.currentTimeMillis();
      if (StoragePresetsFeature.lastTimestampMs > 0L && !PetsFeature.INSTANCE.isReadySecondary()) {
         Screen screen3 = MinecraftAccessor.getInstance().gui.screen();
         if (screen3 == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player2));
            }

            StoragePresetsFeature.timestamp = nowMs + 1500L;
         }

         if (screen3 == null || screen3 instanceof InventoryScreen || nowMs > StoragePresetsFeature.lastTimestampMs) {
            StoragePresetsFeature.lastTimestampMs = 0L;
         }
      }

      if (StoragePresetsFeature.timestamp > nowMs && MinecraftAccessor.getInstance().gui.screen() == null) {
         LocalPlayer player3 = MinecraftAccessor.getPlayer();
         if (player3 != null) {
            LocalPlayer player4 = player3;
            MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player4));
         }

         StoragePresetsFeature.timestamp = 0L;
      }
   }

    static void applyEnabled(StoragePresetsFeature self, boolean flag) {
      if (self.isReadyPrimary() && !self.isUiStateMapped() && StoragePresetsFeature.timestampHolderPrimary == null) {
         StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
         if (containerScreenHolder != null) {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
            if (!containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
               NebulaChatLogger.processTextPrimary("Storage", "Put the item on your cursor down first.");
            } else {
               StoragePageKey storagePageKey;
               if (flag) {
                  NamedStorageEntry context2 = containerScreenHolder2.getContext();
                  StoragePageKey storagePageKey2 = context2 instanceof StoragePageKey ? (StoragePageKey)context2 : null;
                  if (storagePageKey2 == null || self.getUiStatePrimary().getNONEEnum(storagePageKey2) == StorageSortAction.NONE) {
                     NebulaChatLogger.processTextPrimary("Storage", "Open an Auto Sort or Stash page to sort it alone.");
                     return;
                  }

                  storagePageKey = storagePageKey2;
               } else {
                  storagePageKey = null;
               }

               StoragePageKey storagePageKey3 = storagePageKey;
               if (storagePageKey3 == null) {
                  Iterable observableList = self.getUiState().getObservableList();
                  boolean matched;
                  if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
                     matched = true;
                  } else {
                     label103: {
                        for (Object item : observableList) {
                           StoragePageKey storagePageKey4 = (StoragePageKey)item;
                           if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey4) != StorageSortAction.NONE) {
                              matched = false;
                              break label103;
                           }
                        }

                        matched = true;
                     }
                  }

                  if (matched) {
                     NebulaChatLogger.processTextPrimary("Storage", "Mark pages as Auto Sort or Stash in their settings first.");
                     return;
                  }
               }

               PageKeyHolder pageKeyHolder2 = new PageKeyHolder(storagePageKey3);
               if (storagePageKey3 == null) {
                  self.applyPageKeyHolderPrimary(pageKeyHolder2);
               }

               self.applyPageKeyHolderSecondary(pageKeyHolder2);
               NebulaChatLogger.logText("Storage", storagePageKey3 == null ? "Sorting storage" : "Sorting " + storagePageKey3.getDisplayName());
               self.updateStateDeferred();
            }
         }
      }
   }

    static void applyPageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, StoragePresetsFeature.PageSpotHolder pageSpotHolder, String str) {
      List listBuilder = CollectionsKt.createListBuilder();
      if (pageSpotHolder.getCount() > 0) {
         listBuilder.add(pageSpotHolder.getCount() + " items had no room in their reserved slots");
      }

      if (pageKeyHolder2.isEnabledExtra()) {
         listBuilder.add("some items stayed because no main inventory slot was free to carry them");
      }

      List list = CollectionsKt.build(listBuilder);
      String text;
      if (Objects.equals(str, "stopped")) {
         text = "Stopped putting items away after " + pageKeyHolder2.getCountExtra() + " clicks";
      } else if (str != null) {
         text = "Stopped putting items away: " + str;
      } else if (pageSpotHolder.getPageSpot() != null) {
         if (list.isEmpty()) {
            return;
         }

         text = "Couldn't bring the item";
      } else {
         text = pageKeyHolder2.getCountExtra() == 0 ? "Nothing to put away" : "Put items away, " + pageKeyHolder2.getCountExtra() + " clicks";
      }

      String text2 = text;
      if (list.isEmpty()) {
         text = text2 + ".";
      } else {
         text = text2;
         String formatted = KotlinStringUtils.joinToString(list, ", ");
         String text3;
         if (formatted.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = formatted.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            CharSequence text4 = String.valueOf(ch).toUpperCase(Locale.ROOT);
            text = text2;
            StringBuilder stringBuilder2 = stringBuilder.append((Object)text4);
            sizeDp = 1;
            text3 = stringBuilder2.append(formatted.substring(sizeDp)).toString();
         } else {
            text3 = formatted;
         }

         text = text + ". " + text3 + ".";
      }

      String text5 = text;
      if (str == null && list.isEmpty()) {
         NebulaChatLogger.processText("Storage", text5);
      } else {
         NebulaChatLogger.processTextPrimary("Storage", text5);
      }

      NebulaChatLogger.logText("Storage", "Put Away ended after " + pageKeyHolder2.getCount() + " page visits");
   }

    static void applyPageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, StoragePresetsFeature.PresetHolder presetHolder, AbstractContainerMenu abstractContainerMenu2, NamedStorageEntry namedStorageEntry, StoragePageKey storagePageKey, long longVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         self.applyPageKeyHolder(pageKeyHolder2, "no player");
      } else {
         LocalPlayer player2 = player;
         if (abstractContainerMenu2 == null) {
            if (pageKeyHolder2.getContext() == null) {
               self.applyPageKeyHolderAlt(pageKeyHolder2, null);
            }

            StoragePageKey storagePageKey2 = presetHolder.isEnabled() ? self.computePageKey(pageKeyHolder2, null) : null;
            if (storagePageKey2 != null) {
               self.applyContext(storagePageKey2, longVal);
            } else {
               MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player2));
            }
         } else if (storagePageKey == null && !(abstractContainerMenu2 instanceof InventoryMenu)) {
            if (namedStorageEntry == null) {
               self.applyPageKeyHolder(pageKeyHolder2, "a menu opened");
            } else {
               if (pageKeyHolder2.getContext() == null) {
                  self.applyPageKeyHolderAlt(pageKeyHolder2, null);
               }

               if (abstractContainerMenu2.getCarried().isEmpty()) {
                  StoragePageKey storagePageKey3 = self.computePageKey(pageKeyHolder2, null);
                  if (storagePageKey3 == null) {
                     storagePageKey3 = (StoragePageKey)CollectionsKt.firstOrNull(self.getUiState().getObservableList());
                     if (storagePageKey3 == null) {
                        storagePageKey3 = new StoragePageKey(StorageContainerKind.ENDER_CHEST, 1);
                     }
                  }

                  StoragePageKey storagePageKey4 = storagePageKey3;
                  self.applyContext(storagePageKey4, longVal);
               }
            }
         } else if (self.canHandlePageKeyHolder(pageKeyHolder2, abstractContainerMenu2, storagePageKey, longVal)) {
            if (self.canHandlePageKeyHolder(pageKeyHolder2, abstractContainerMenu2, storagePageKey, namedStorageEntry == null, longVal)) {
               StoragePageKey storagePageKey5 = presetHolder.isEnabled() ? self.computePageKey(pageKeyHolder2, storagePageKey) : null;
               if (storagePageKey5 != null) {
                  self.applyContext(storagePageKey5, longVal);
               } else {
                  self.applyPageKeyHolder(pageKeyHolder2, null);
               }
            }
         }
      }
   }

    static void applyDataHolderPrimary(StoragePresetsFeature self, StoragePresetsFeature.DataHolderPrimary dataHolderPrimary) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
         if (containerScreenHolder != null) {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
            if (containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
               StorageOverlayEntry context2 = dataHolderPrimary.getContext();
               ItemStack stack;
               switch ((Object) (context2)) {
                  case zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot _ -> {
      List list = (List)self.getUiState().getObservableMap().get(((StoragePageSpot)context2).getKey());
      if (list == null) {
                        return;
                     }
      stack = (ItemStack)CollectionsKt.getOrNull(list, ((StoragePageSpot)context2).getIndex());
      if (stack == null) {
                        return;
                     }
                  }
                  case zip.nebula.client.feature.inventoryqol.custom.InvSpot _ -> {
      stack = player2.getInventory().getItem(((InvSpot)context2).getSlot());
                  }
                  case null, default -> {
      throw new NoWhenBranchMatchedException();
                  }
               }

               ItemStack stack2 = stack;
               ItemStack itemStack = player2.getInventory().getItem(dataHolderPrimary.getCount());
               if (!stack2.isEmpty() || !itemStack.isEmpty()) {
                  if (stack2.isEmpty()
                     || itemStack.isEmpty()
                     || !Objects.equals(ItemStackKey.COMPANION.of(stack2), ItemStackKey.COMPANION.of(itemStack))) {
                     dataHolderPrimary.getCacheMap()
                        .put(
                           new InvSpot(dataHolderPrimary.getCount()),
                           stack2.isEmpty()
                              ? new PresetSlotTarget(null, 0)
                              : new PresetSlotTarget(ItemStackKey.COMPANION.of(stack2), stack2.getCount())
                        );
                     dataHolderPrimary.getCacheMap()
                        .put(
                           dataHolderPrimary.getContext(),
                           itemStack.isEmpty()
                              ? new PresetSlotTarget(null, 0)
                              : new PresetSlotTarget(ItemStackKey.COMPANION.of(itemStack), itemStack.getCount())
                        );
                     self.applyPageKeyHolderSecondary(new PageKeyHolder(null, dataHolderPrimary));
                     self.updateStateDeferred();
                  }
               }
            }
         }
      }
   }

    static StoragePageKey resolvePageKeyForFunction(StoragePresetsFeature self, Function1 callback) {
      if (self.hasRequiredRole()) {
         return null;
      } else {
         self.updateStateAlt();
         Iterable observableList = self.getUiState().getObservableList();
         Iterator it = observableList.iterator();

         Object obj;
         while (true) {
            if (!it.hasNext()) {
               obj = null;
               break;
            }

            Object item = it.next();
            StoragePageKey storagePageKey = (StoragePageKey)item;
            obj = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
            boolean flag;
            if (obj != null) {
               Iterable iterable = (Iterable)obj;
               boolean matched;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it2 = iterable.iterator();

                  matched = false;
                  while (it2.hasNext()) {

                     Object item2 = it2.next();
                     ItemStack stack = (ItemStack)item2;
                     if (!stack.isEmpty() && (Boolean)callback.invoke(stack)) {
                        matched = true;
                        break;
                     }
                  }
               }

               flag = matched;
            } else {
               flag = false;
            }

            if (flag) {
               obj = item;
               break;
            }
         }

         return (StoragePageKey)obj;
      }
   }

    static boolean canHandlePageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, long longVal) {
      if (pageKeyHolder2.getAbstractContainerMenu() == abstractContainerMenu2) {
         return true;
      } else if (storagePageKey != null && longVal - StoragePresetsFeature.timestampSecondary < 100L) {
         return false;
      } else {
         pageKeyHolder2.setAbstractContainerMenu(abstractContainerMenu2);
         int count2 = pageKeyHolder2.getCount();
         pageKeyHolder2.setCount(count2 + 1);
         pageKeyHolder2.setCountFallback(0);
         self.applyPageKeyHolderAlt(pageKeyHolder2, storagePageKey);
         if (self.getCountStateFallback() < pageKeyHolder2.getCountPrimary()) {
            pageKeyHolder2.setCountPrimary(self.getCountStateFallback());
            pageKeyHolder2.setCountSecondary(0);
            return true;
         } else {
            int idx;
            if (pageKeyHolder2.getPageKey() != null) {
               idx = 1;
            } else {
               byte sizeDp = 1;
               Iterable observableList = self.getUiState().getObservableList();
               if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
                  idx = 0;
               } else {
                  int index = 0;

                  for (Object item : observableList) {
                     StoragePageKey storagePageKey2 = (StoragePageKey)item;
                     if (pageKeyHolder2.isEnabled() || StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey2) != StorageSortAction.NONE) {
                        if (++index < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  idx = index;
               }

               int index2 = idx;
               idx = Math.max(sizeDp, index2);
            }

            count2 = idx;
            pageKeyHolder2.setCountSecondary(pageKeyHolder2.getCountSecondary() + 1);
            if (pageKeyHolder2.getCountSecondary() > count2 * 2 + 2) {
               self.applyPageKeyHolder(pageKeyHolder2, "it kept going back and forth between pages");
               return false;
            } else {
               return true;
            }
         }
      }
   }

    static void applyPageKeyHolderPrimary(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2) {
      Object player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = ((LocalPlayer) player);

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(self.getUiStatePrimary().getEntryMap().entrySet()))) {
            int idx = ((Number)entry.getKey()).intValue();
            ItemStack value = (ItemStack)entry.getValue();
            Object intVal;
            if (ItemStack.matches(player2.getInventory().getItem(idx), value)) {
               intVal = idx;
            } else {
               String str = SkyBlockItemUtils.resolveTextSecondary(value);
               if (str.length() == 0) {
                  intVal = null;
               } else {
                  Iterable iterable = RangesKt.until(0, 36);
                  Iterator it = iterable.iterator();

                  player = null;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     int index = ((Number)obj).intValue();
                     if (index != 8
                        && !pageKeyHolder2.getSeenSet().contains(index)
                        && Objects.equals(SkyBlockItemUtils.resolveTextSecondary(player2.getInventory().getItem(index)), str)) {
                        player = obj;
                        break;
                     }
                  }

                  intVal = (player);
               }
            }

            Integer intVal2 = ((Integer) intVal);
            if (intVal2 != null) {
               pageKeyHolder2.getSeenSet().add(intVal2);
            }
         }

         if (!pageKeyHolder2.getSeenSet().isEmpty()) {
            NebulaChatLogger.logText("Storage", "Putting back " + pageKeyHolder2.getSeenSet().size() + " stacks an earlier run left in the inventory");
         }

         self.getUiStatePrimary().resetState();
      }
   }

    static Integer resolveIndexForChestMenu(StoragePresetsFeature self, ChestMenu chestMenu) {
      Iterable slots = chestMenu.slots;
      Collection list = new ArrayList();

      for (Object item : slots) {
         boolean flag;
         label69: {
            Slot slot = (Slot)item;
            if (slot.container instanceof Inventory) {
               int containerSlot = slot.getContainerSlot();
               if (((0 <= containerSlot) && (containerSlot < 36)) && slot.getContainerSlot() != 8 && !slot.hasItem()) {
                  flag = true;
                  break label69;
               }
            }

            flag = false;
         }

         if (flag) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable = list2;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            Slot slot2 = (Slot)item2;
            if (slot2.getContainerSlot() < 9) {
               continue;
            }

            obj = item2;
            break;
         }

      obj = (Slot)obj;
      if ((Slot)obj == null) {
         obj = (Slot)CollectionsKt.firstOrNull(list2);
      }

      return obj != null ? ((Slot)obj).index : null;
   }

    static boolean canHandleKeyEventSecondary(StoragePresetsFeature self, KeyEvent keyEvent) {
      Object[] keyHotbarSlots = MinecraftAccessor.getInstance().options.keyHotbarSlots;
      int idx = 0;
      int length = keyHotbarSlots.length;

      int index;
      index = -1;
      for (; idx < length; idx++) {

         KeyMapping keyMapping = (KeyMapping)keyHotbarSlots[idx];
         if (keyMapping.matches(keyEvent)) {
            index = idx;
            break;
         }

         }

      int index2 = index;
      if (index2 >= 0 && !self.hasActiveFocus()) {
         StorageOverlayEntry context2 = self.getContext();
         if (context2 == null) {
            return false;
         } else {
            StorageOverlayEntry storageOverlayEntry = context2;
            if (index2 != 8 && !Objects.equals(storageOverlayEntry, new InvSpot(8)) && !Objects.equals(storageOverlayEntry, new InvSpot(index2))) {
               StoragePresetsFeature.DataHolderPrimary dataHolderPrimary = new StoragePresetsFeature.DataHolderPrimary(storageOverlayEntry, index2);
               if (!self.isUiStateMapped() && StoragePresetsFeature.timestampHolderPrimary == null) {
                  self.applyDataHolderPrimary(dataHolderPrimary);
                  return true;
               } else {
                  if (self.isUiStateSorted() || StoragePresetsFeature.timestampHolderPrimary != null) {
                     StoragePresetsFeature.queue.add(dataHolderPrimary);
                  }

                  return true;
               }
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

    static boolean canHandlePageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2) {
      PresetDiffPlan context2 = pageKeyHolder2.getContext();
      if (context2 == null) {
         return false;
      } else {
         PresetDiffPlan presetDiffPlan = context2;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(presetDiffPlan.getSlotTargets().entrySet()))) {
               StorageOverlayEntry key = (StorageOverlayEntry)entry.getKey();
               PresetSlotTarget value = (PresetSlotTarget)entry.getValue();
               ItemStack stack;

               stack = switch ((Object) (key)) {
         case zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot _ -> {
                     List list = (List)self.getUiState().getObservableMap().get(((StoragePageSpot)key).getKey());
                     ItemStack _it0 = list != null ? (ItemStack)CollectionsKt.getOrNull(list, ((StoragePageSpot)key).getIndex()) : null;
                     yield _it0 != null ? _it0 : ItemStack.EMPTY;
                  }
         case zip.nebula.client.feature.inventoryqol.custom.InvSpot _ -> player2.getInventory().getItem(((InvSpot)key).getSlot());
         case null, default -> throw new NoWhenBranchMatchedException();
      };

               ItemStack stack2 = stack;
               if (presetDiffPlan.shouldClearSlot(key, stack2)) {
                  return true;
               }

               ItemStackKey itemKey = value.getItemKey();
               if (itemKey != null) {
                  ItemStackKey itemStackKey = itemKey;
                  if (presetDiffPlan.needsItemAtSlot(key, stack2, itemStackKey)) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

    static void onScreenOpenEvent(StoragePresetsFeature self, ScreenOpenEvent screenOpenEvent) {
      Screen screen2 = screenOpenEvent.getScreen();
      StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
      if (containerScreenHolder != null) {
         StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
         NamedStorageEntry context2 = containerScreenHolder2.getContext();
         StoragePageKey storagePageKey = context2 instanceof StoragePageKey ? (StoragePageKey)context2 : null;
         if (storagePageKey != null && containerScreenHolder2.getContainerScreen() != screen2 && containerScreenHolder2.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
            StoragePresetsFeature.INSTANCE.getUiState().processStoragePage(storagePageKey, StorageIndexSerializer.INSTANCE.resolveItemsForChestMenu(containerScreenHolder2.getChestMenu()));
         }
      }

      String str = StoragePresetsFeature.labelSecondary;
      if (screen2 != null && str != null) {
         StoragePresetsFeature.labelSecondary = null;
         if (System.currentTimeMillis() < StoragePresetsFeature.lastTimestampMsSecondary) {
            NamedStorageEntry namedStorageEntry = self.resolveContextForScreen(screen2);
            if (Objects.equals(namedStorageEntry != null ? namedStorageEntry.getDisplayTitle() : null, str)) {
               ChestMenu menu = (ChestMenu)((ContainerScreen)screen2).getMenu();
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player == null) {
                  return;
               }

               LocalPlayer player2 = player;
               screenOpenEvent.cancel();
               player2.connection.send(new ServerboundContainerClosePacket(menu.containerId));
               player2.containerMenu = player2.inventoryMenu;
               NebulaChatLogger.logText("Storage", "Kept " + str + " from opening after the close");
               return;
            }
         }
      }

      if (screen2 != null) {
         if (self.resolveContextForScreen(screen2) == null) {
            self.resetState();
         } else if (self.isReadyPrimary() && !StoragePresetsFeature.enabled) {
            self.updateStateResolved();
         }
      }

      self.clearFocusState();
   }

    static void updateStateDeferred(StoragePresetsFeature self) {
      StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
      if (containerScreenHolder != null) {
         StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
         NamedStorageEntry context2 = containerScreenHolder2.getContext();
         self.setUiStateExtra(context2 instanceof StoragePageKey ? (StoragePageKey)context2 : null);
         self.setUiStateNext(Objects.equals(containerScreenHolder2.getContext(), StorageIndexProvider.INSTANCE));
         self.setCountStateSecondary(((AbstractContainerScreenAccessor)containerScreenHolder2.getContainerScreen()).nebulaClient$getTopPos());
         if (containerScreenHolder2.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
            self.updateStateAlt();
            if (Objects.equals(StoragePresetsFeature.labelPrimary, containerScreenHolder2.getContext().getDisplayTitle())) {
               StoragePresetsFeature.labelPrimary = null;
            }

            context2 = containerScreenHolder2.getContext();
            if (Objects.equals(context2, StorageIndexProvider.INSTANCE)) {
               Map map = StorageIndexSerializer.INSTANCE.resolveLookupMapForChestMenu(containerScreenHolder2.getChestMenu());
               if (map != null) {
                  Map map2 = map;
                  StoragePresetsFeature.INSTANCE.getUiState().applyLookupMap(map2);
                  Container container = containerScreenHolder2.getChestMenu().getContainer();
                  StorageSnapshotState uiState2 = StoragePresetsFeature.INSTANCE.getUiState();
                  int containerSize = container.getContainerSize();
                  StorageSnapshotState storageSnapshotState = uiState2;
                  ArrayList list = new ArrayList(containerSize);

                  for (int i = 0; i < containerSize; i++) {
                     list.add(container.getItem(i));
                  }

                  storageSnapshotState.applyItems(list);
               }
            } else {
               if (!(context2 instanceof StoragePageKey)) {
                  throw new NoWhenBranchMatchedException();
               }

               self.getUiState().processStoragePage((StoragePageKey)context2, StorageIndexSerializer.INSTANCE.resolveItemsForChestMenu(containerScreenHolder2.getChestMenu()));
            }

            self.applyContainerScreenHolder(containerScreenHolder2);
         }
      }
   }

    static void applyContext(StoragePresetsFeature self, NamedStorageEntry namedStorageEntry, long longVal) {
      if (!Objects.equals(StoragePresetsFeature.labelPrimary, namedStorageEntry.getDisplayTitle()) || self.transformTimestamp(StoragePresetsFeature.timestampAux, longVal) >= 2000L) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            String str = StoragePresetsFeature.timestampHolderPrimary == null ? " (reading pages)" : "";
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
            Pair pair2;
            if (containerScreenHolder != null) {
               StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
               pair2 = StoragePresetsFeature.INSTANCE.computePair(containerScreenHolder2, namedStorageEntry);
            } else {
               pair2 = null;
            }

            Pair pair3 = pair2;
            if (pair3 != null) {
               self.applyContainerScreenHolder((StoragePresetsFeature.ContainerScreenHolder)pair3.getFirst(), ((Number)pair3.getSecond()).intValue(), 0, ContainerInput.PICKUP);
               String displayName = ((StoragePageKey)namedStorageEntry).getDisplayName();
               NebulaChatLogger.logText("Storage", "Arrow to " + displayName + str);
            } else {
               if (StoragePresetsFeature.pageKeyHolder != null) {
                  long val = self.transformTimestamp(longVal);
                  if (val > 0L) {
                     if (!StoragePresetsFeature.enabledPrimary) {
                        String displayTitle = namedStorageEntry.getDisplayTitle();
                        NebulaChatLogger.logText("Storage", "/" + displayTitle + " waits " + val + "ms, 8 commands went out in 10s");
                     }

                     StoragePresetsFeature.enabledPrimary = true;
                     return;
                  }
               }

               StoragePresetsFeature.enabledPrimary = false;
               player2.connection.sendCommand(namedStorageEntry.getDisplayTitle());
               NebulaChatLogger.logText("Storage", "/" + namedStorageEntry.getDisplayTitle() + str);
            }

            StoragePresetsFeature.labelPrimary = namedStorageEntry.getDisplayTitle();
            StoragePresetsFeature.timestampAux = longVal;
         }
      }
   }

    static void onPostAlt(StoragePresetsFeature self, PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      long nowMs = System.currentTimeMillis();
      if (nowMs - StoragePresetsFeature.timestampFallback > 500L) {
         StoragePresetsFeature.timestampExtra = nowMs;
      }

      StoragePresetsFeature.timestampFallback = nowMs;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null && player.containerMenu != null) {
         AbstractContainerMenu containerMenu = player.containerMenu;
         switch ((Object) (packet)) {
            case ClientboundContainerSetContentPacket _ -> {
      if (containerMenu.containerId != ((ClientboundContainerSetContentPacket)packet).containerId()) {
                  return;
               }
      StoragePresetsFeature.abstractContainerMenu = containerMenu;
      StoragePresetsFeature.timestampPrimary = nowMs;
            }
            case ClientboundContainerSetSlotPacket _ -> {
      if (containerMenu.containerId != ((ClientboundContainerSetSlotPacket)packet).getContainerId()) {
                  return;
               }
            }
            case ClientboundSetCursorItemPacket _ -> {

            }
            case null, default -> {
      return;
            }
         }

         StoragePresetsFeature.timestampSecondary = nowMs;
         self.applyAbstractContainerMenu(containerMenu, nowMs);
         if (StoragePresetsFeature.enabled) {
            self.updateStateDeferred();
         } else if (StoragePresetsFeature.pageKeyHolder != null) {
            PageKeyHolder pageKeyHolder2 = StoragePresetsFeature.pageKeyHolder;
            StoragePresetsFeature.INSTANCE.applyPageKeyHolderExtra(pageKeyHolder2, nowMs);
         }
      }
   }

    static StorageOverlayEntry getContext(StoragePresetsFeature self) {
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      if (!(screen2 instanceof ContainerScreen)) {
         return null;
      } else {
         ContainerScreen containerScreen = (screen2 instanceof ContainerScreen ? (ContainerScreen)screen2 : null);
         Slot slot = ((AbstractContainerScreenAccessor)containerScreen).nebulaClient$getHoveredSlot();
         if (slot != null && slot.container instanceof Inventory) {
            if (self.getUiStateExtra() == null) {
               return null;
            } else {
               Integer containerSlot = slot.getContainerSlot();
               int idx = containerSlot.intValue();
               Integer intVal = ((0 <= idx) && (idx < 36)) ? containerSlot : null;
               InvSpot invSpot;
               if ((((0 <= idx) && (idx < 36)) ? containerSlot : null) != null) {
                  idx = intVal.intValue();
                  invSpot = new InvSpot(idx);
               } else {
                  invSpot = null;
               }

               return invSpot;
            }
         } else if (!self.isUiStateFallback()) {
            return StoragePresetsFeature.pageSpot;
         } else {
            StoragePageKey uiStateExtra2 = self.getUiStateExtra();
            if (uiStateExtra2 == null) {
               return null;
            } else {
               StoragePageKey storagePageKey = uiStateExtra2;
               if (slot == null) {
                  return null;
               } else {
                  int index = slot.index - 9;
                  return index >= 0 && slot.index < ((ChestMenu)containerScreen.getMenu()).getRowCount() * 9 ? new StoragePageSpot(storagePageKey, index) : null;
               }
            }
         }
      }
   }

    static void applyAbstractContainerMenuPrimary(StoragePresetsFeature self, AbstractContainerMenu abstractContainerMenu2, int idx, int offset, ContainerInput containerInput) {
      Iterable slots = abstractContainerMenu2.slots;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(slots, 10));

      for (Object item : slots) {
         Slot slot = (Slot)item;
         list.add(slot.getItem().copy());
      }

      List list2;
      StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder2;
      label37: {
         list2 = (List)list;
         self.applyAbstractContainerMenu(abstractContainerMenu2, idx, offset, containerInput);
         if (StoragePresetsFeature.abstractContainerMenuHolder != null) {
            StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder3 = StoragePresetsFeature.abstractContainerMenuHolder;
            abstractContainerMenuHolder2 = abstractContainerMenuHolder3.getAbstractContainerMenu() == abstractContainerMenu2 ? abstractContainerMenuHolder3 : null;
            if (abstractContainerMenuHolder2 != null) {
               break label37;
            }
         }

         StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder4 = new StoragePresetsFeature.AbstractContainerMenuHolder(abstractContainerMenu2);
         StoragePresetsFeature.abstractContainerMenuHolder = abstractContainerMenuHolder4;
         abstractContainerMenuHolder2 = abstractContainerMenuHolder4;
      }

      StoragePresetsFeature.AbstractContainerMenuHolder abstractContainerMenuHolder5 = abstractContainerMenuHolder2;
      Iterator it = list2.iterator();
      int index = 0;

      while (it.hasNext()) {
         int index2 = index++;
         ItemStack stack = (ItemStack)it.next();
         if (!ItemStack.matches(((Slot)abstractContainerMenu2.slots.get(index2)).getItem(), stack)) {
            abstractContainerMenuHolder5.getCacheMap().put(index2, ((Slot)abstractContainerMenu2.slots.get(index2)).getItem().copy());
         }
      }

      abstractContainerMenuHolder5.setItemStack(abstractContainerMenu2.getCarried().copy());
      abstractContainerMenuHolder5.setTimestamp(System.currentTimeMillis() + 1500L);
   }

    static void applyContainerScreenHolder(StoragePresetsFeature self, StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, StoragePresetsFeature.PageKeyHolderSecondary pageKeyHolderSecondary, long longVal) {
      if (StoragePresetsFeature.countSecondary != StoragePresetsFeature.tickCounterPrimary) {
         ChestMenu chestMenu = containerScreenHolder.getChestMenu();
         if (!Objects.equals(containerScreenHolder.getContext(), pageKeyHolderSecondary.getPageKey())) {
            if (!chestMenu.getCarried().isEmpty()) {
               if (pageKeyHolderSecondary.getCountSecondary() < 0) {
                  Integer intVal = self.resolveIndexForChestMenu(chestMenu);
                  if (intVal != null) {
                     int idx = intVal;
                     pageKeyHolderSecondary.setCountSecondary(((Slot)chestMenu.slots.get(idx)).getContainerSlot());
                     self.applyContainerScreenHolderSecondary(containerScreenHolder, idx, 0, ContainerInput.PICKUP);
                  } else {
                     self.applyLabelNext("no free inventory slot holds the item while the page opens");
                  }
               }
            } else {
               self.applyContext(pageKeyHolderSecondary.getPageKey(), longVal);
            }
         } else if (longVal - StoragePresetsFeature.timestampSecondary >= 100L) {
            if (pageKeyHolderSecondary.getCountSecondary() >= 0 && !pageKeyHolderSecondary.isEnabled()) {
               Integer intVal2 = self.resolveIndexForChestMenu(chestMenu, pageKeyHolderSecondary.getCountSecondary());
               if (intVal2 != null) {
                  int index = intVal2;
                  self.applyContainerScreenHolderSecondary(containerScreenHolder, index, 0, ContainerInput.PICKUP);
                  pageKeyHolderSecondary.setEnabled(true);
               } else {
                  self.applyLabelNext("the held item's inventory slot is gone");
               }
            } else {
               int index2 = 9 + pageKeyHolderSecondary.getCount();
               if (index2 >= chestMenu.getRowCount() * 9) {
                  self.applyLabelNext(pageKeyHolderSecondary.getPageKey().getDisplayName() + " has no such slot anymore");
               } else {
                  self.applyPageKey(pageKeyHolderSecondary.getPageKey(), pageKeyHolderSecondary.getCount(), chestMenu, index2, pageKeyHolderSecondary.getCountPrimary(), pageKeyHolderSecondary.getContainerInput());
                  self.applyContainerScreenHolderSecondary(containerScreenHolder, index2, pageKeyHolderSecondary.getCountPrimary(), pageKeyHolderSecondary.getContainerInput());
                  self.updateStateCurrent();
               }
            }
         }
      }
   }

    static Pair computePair(StoragePresetsFeature self, StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, NamedStorageEntry namedStorageEntry) {
      NamedStorageEntry context2 = containerScreenHolder.getContext();
      StoragePageKey storagePageKey = context2 instanceof StoragePageKey ? (StoragePageKey)context2 : null;
      if (!(context2 instanceof StoragePageKey)) {
         return null;
      } else {
         StoragePageKey storagePageKey2 = storagePageKey;
         storagePageKey = namedStorageEntry instanceof StoragePageKey ? (StoragePageKey)namedStorageEntry : null;
         if (!(namedStorageEntry instanceof StoragePageKey)) {
            return null;
         } else {
            StoragePageKey storagePageKey3 = storagePageKey;
            if (storagePageKey2.getType() == storagePageKey3.getType() && containerScreenHolder.getChestMenu() == StoragePresetsFeature.abstractContainerMenu && containerScreenHolder.getChestMenu().getCarried().isEmpty()) {
               int number = storagePageKey3.getNumber();
               boolean flag;
               if (number == storagePageKey2.getNumber() + 1) {
                  flag = true;
               } else {
                  if (number != storagePageKey2.getNumber() - 1) {
                     return null;
                  }

                  flag = false;
               }

               boolean matched = flag;
               Integer intVal = StorageIndexSerializer.INSTANCE.resolveNextPage(containerScreenHolder.getChestMenu(), matched);
               if (intVal != null) {
                  number = intVal;
                  return TuplesKt.to(containerScreenHolder, number);
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      }
   }

    static void applyCount(StoragePresetsFeature self, int idx) {
      String uiStateInitial2 = self.getUiStateInitial();
      if (uiStateInitial2 != null) {
         String str = uiStateInitial2;
         InventoryPreset inventoryPreset2 = self.getUiStatePrimary().resolveTextPrimary(str);
         if (inventoryPreset2 != null) {
            InventoryPreset inventoryPreset3 = inventoryPreset2;
            if (idx != 8) {
               self.setUiStateFinal(null);
               PresetItemMatcher uiStateCached2 = self.getUiStateCached();
               if (uiStateCached2 == null) {
                  PresetSlot slotOrAny = inventoryPreset3.getSlotOrAny(idx);
                  if (slotOrAny.getRule() == PresetSlotMatchMode.ITEM) {
                     self.setUiStateCached(slotOrAny.getItem());
                     self.setUiStatePending(idx);
                  }
               } else {
                  Integer uiStatePending2 = self.getUiStatePending();
                  if (uiStatePending2 != null && uiStatePending2 == idx) {
                     self.updateState();
                  } else {
                     PresetSlot slotOrAny2 = inventoryPreset3.getSlotOrAny(idx);
                     if (uiStatePending2 != null) {
                        self.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForIndex(uiStatePending2, slotOrAny2, idx, (InventoryPreset) inventoryPreset)));
                        self.updateState();
                     } else {
                        self.getUiStatePrimary().processText(str, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetsFeature.resolvePresetForCount(idx, uiStateCached2, (InventoryPreset) inventoryPreset)));
                        PresetItemMatcher itemStack = slotOrAny2.getItem();
                        boolean flag = slotOrAny2.getRule() == PresetSlotMatchMode.ITEM;
                        self.setUiStateCached(flag ? itemStack : null);
                     }
                  }
               }
            }
         }
      }
   }

    static void applyPageKeySecondary(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx) {
      if (Objects.equals(self.getUiStateActive(), storagePageKey)) {
         self.setUiStateCurrent(null);
         List list = (List)self.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey);
         if (list != null) {
            List list2 = list;
            PresetItemMatcher uiStateCached2 = self.getUiStateCached();
            if (uiStateCached2 == null) {
               PresetItemMatcher orNull = (PresetItemMatcher)CollectionsKt.getOrNull(list2, idx);
               if (orNull != null) {
                  PresetItemMatcher presetItemMatcher = orNull;
                  self.setUiStateCached(presetItemMatcher);
                  self.setUiStatePending(idx);
               }
            } else {
               Integer uiStatePending2 = self.getUiStatePending();
               if (uiStatePending2 != null && uiStatePending2 == idx) {
                  self.updateState();
               } else {
                  PresetItemMatcher orNull2 = (PresetItemMatcher)CollectionsKt.getOrNull(list2, idx);
                  if (uiStatePending2 != null) {
                     self.getUiStatePrimary().processStoragePage(storagePageKey, uiStatePending2, idx);
                     self.updateState();
                  } else {
                     self.getUiStatePrimary().processStoragePageAlt(storagePageKey, idx, uiStateCached2);
                     self.setUiStateCached(orNull2);
                  }
               }
            }
         }
      }
   }

    static void updateStateInitial(StoragePresetsFeature self) {
      StoragePresetsFeature.PageKeyHolderPrimary uiStateFormatted2 = self.getUiStateFormatted();
      if (uiStateFormatted2 != null) {
         StoragePresetsFeature.PageKeyHolderPrimary pageKeyHolderPrimary = uiStateFormatted2;
         self.setUiStateFormatted(null);
         if (pageKeyHolderPrimary.getStateList().isEmpty()) {
            self.applyPageKeyAlt(pageKeyHolderPrimary.getPageKey(), pageKeyHolderPrimary.getCount(), pageKeyHolderPrimary.isEnabled());
         } else {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
            if (containerScreenHolder != null) {
               StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
               if (Objects.equals(containerScreenHolder2.getContext(), pageKeyHolderPrimary.getPageKey())) {
                  ChestMenu chestMenu = containerScreenHolder2.getChestMenu();
                  int idx = pageKeyHolderPrimary.isEnabled() ? 1 : 0;
                  StoragePresetsFeature.abstractContainerMenuHolder = null;
                  self.applyAbstractContainerMenu(chestMenu, -999, AbstractContainerMenu.getQuickcraftMask(0, idx), ContainerInput.QUICK_CRAFT);
                  Iterator it = pageKeyHolderPrimary.getStateList().iterator();

                  while (it.hasNext()) {
                     int index = ((Number)it.next()).intValue();
                     int index2 = 9 + index;
                     self.applyPageKey(pageKeyHolderPrimary.getPageKey(), index, chestMenu, index2, idx, ContainerInput.QUICK_CRAFT);
                     self.applyAbstractContainerMenu(chestMenu, index2, AbstractContainerMenu.getQuickcraftMask(1, idx), ContainerInput.QUICK_CRAFT);
                  }

                  self.applyAbstractContainerMenu(chestMenu, -999, AbstractContainerMenu.getQuickcraftMask(2, idx), ContainerInput.QUICK_CRAFT);
                  self.updateStateDeferred();
               }
            }
         }
      }
   }

    static boolean matchesEntries(ArrayList list, PresetDiffPlan presetDiffPlan, AbstractContainerMenu abstractContainerMenu2, ItemStack stack) {
      if (stack.isEmpty()) {
         return true;
      } else {
         ItemStackKey itemStackKey = ItemStackKey.COMPANION.of(stack);
         Iterable iterable = StoragePresetsFeature.resolveItemsForEntries(list, presetDiffPlan, abstractContainerMenu2, itemStackKey);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               Pair pair2 = (Pair)obj;
               int idx = ((Number)pair2.component2()).intValue();
               if (StoragePresetsFeature.computeItemStack(abstractContainerMenu2, idx).isEmpty()
                  || Objects.equals(ItemStackKey.COMPANION.of(StoragePresetsFeature.computeItemStack(abstractContainerMenu2, idx)), itemStackKey)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

    static void updateStateActive(StoragePresetsFeature self) {
      if (!self.isUiStateMapped()) {
         self.updateStateAlt();
         Iterable secondaryObservableList = self.getUiStatePrimary().getSecondaryObservableList();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryObservableList, 10));

         for (Object item : secondaryObservableList) {
            PresetCategory presetCategory = (PresetCategory)item;
            list.add(presetCategory.getName());
         }

         Set set = CollectionsKt.toSet((List)list);
         Sequence sequence = SequencesKt.map(
            SequencesKt.generateSequence(Integer.valueOf(1), ((kotlin.jvm.functions.Function1) number -> StoragePresetsFeature.resolveIndexForCount(KotlinReflectBridge.unboxInt(number)))), ((kotlin.jvm.functions.Function1) number -> StoragePresetsFeature.resolveCategory(KotlinReflectBridge.unboxInt(number)))
         );

         for (Object item2 : KotlinResultUtils.iterable(sequence)) {
            String str = (String)item2;
            if (!set.contains(str)) {
               String text = (String)item2;
               PresetCategory presetCategory2 = PresetCategory.COMPANION.create(text);
               self.getUiStatePrimary().registerTarget(presetCategory2);
               self.applyLabelPrimary(presetCategory2.getId());
               return;
            }
         }

         throw new NoSuchElementException("Sequence contains no element matching the predicate.");
      }
   }

    static InventoryPreset resolvePresetForEnabled(boolean flag, List list, InventoryPreset inventoryPreset) {
      InventoryPreset inventoryPreset2 = flag ? null : InventoryPreset.COMPANION.captureFromInventory(list, false, inventoryPreset.getName());
      byte sizeDp = 36;
      Object obj = null;
      Object item = null;
      ArrayList list2 = new ArrayList(sizeDp);

      for (int i = 0; i < sizeDp; i++) {
         PresetSlot presetSlot;
         if (i < 9) {
            presetSlot = inventoryPreset.getSlotOrAny(i);
         } else {
            label25: {
               if (inventoryPreset2 != null) {
                  presetSlot = inventoryPreset2.getSlotOrAny(i);
                  if (presetSlot != null) {
                     break label25;
                  }
               }

               presetSlot = PresetSlot.COMPANION.getPresetSlot();
            }
         }

         list2.add(presetSlot);
      }

      List list3 = list2;
      return InventoryPreset.copyWithDefaults(inventoryPreset, (String)item, (String)obj, list3, null, null, false, null, 123, null);
   }

    static void applyPageKeyHolderSecondary(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2) {
      String str;
      label25: {
         self.updateStateShared();
         self.setUiStateResolved(null);
         self.setUiStateDerived(null);
         self.updateStatePrimary();
         self.updateStateScoped();
         self.requestFocusRefresh();
         StoragePresetsFeature.pageKeyHolder = pageKeyHolder2;
         self.setUiStateMapped(true);
         StoragePresetsFeature.PresetHolder presetHolder = pageKeyHolder2.getPresetHolder();
         if (presetHolder != null) {
            InventoryPreset preset = presetHolder.getPreset();
            if (preset != null) {
               str = preset.getId();
               break label25;
            }
         }

         str = null;
      }

      self.setUiStateIndexed(str);
      self.setUiStateFiltered(pageKeyHolder2.getPageSpotHolder() != null);
      self.setUiStateSorted(pageKeyHolder2.getDataHolderPrimary() != null);
      self.setCountStateFallback(0);
      self.setUiStateGrouped(false);
   }

    static void resetState(StoragePresetsFeature self) {
      if (StoragePresetsFeature.enabled) {
         StoragePresetsFeature.enabled = false;
         StoragePresetsFeature.queue.clear();
         StoragePresetsFeature.pageSpot = null;
         if (StoragePresetsFeature.pageKeyHolder != null) {
            PageKeyHolder pageKeyHolder2 = StoragePresetsFeature.pageKeyHolder;
            StoragePresetsFeature.INSTANCE.applyPageKeyHolder(pageKeyHolder2, "storage closed");
         }

         self.setUiStateFallback(false);
         StoragePresetsFeature.timestampHolderPrimary = null;
         self.setUiStateAux(null);
         self.setUiStateAlt(null);
         self.setUiStateTracked(false);
         self.setUiStateResolved(null);
         self.setUiStateDerived(null);
         self.updateStatePrimary();
         self.updateStateScoped();
         self.updateStateFallback();
         self.setUiStateFormatted(null);
         self.setUiStateExtra(null);
         self.setUiStateNext(false);
         StoragePresetsFeature.abstractContainerMenuHolder = null;
         StoragePresetsFeature.stateList.clear();
         self.clearFocusState();
         self.updateStateLocal();
      }
   }
}
