package zip.nebula.client.feature.inventoryqol.presets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;


import zip.nebula.client.feature.inventoryqol.presets.sort.StorageAutoSorter;
import zip.nebula.client.feature.inventoryqol.presets.sort.StoragePlanStep;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortContext;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortPlanner;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortSnapshot;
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
final class StoragePresetsTasks {
    private StoragePresetsTasks() {}

    static StoragePresetsFeature.Phase computePhase(StoragePresetsFeature self, AbstractContainerMenu abstractContainerMenu2, StoragePageKey storagePageKey, PageKeyHolder pageKeyHolder2, boolean flag, boolean flag2) {
      Object context2 = pageKeyHolder2.getContext();
      if (context2 == null) {
         return StoragePresetsFeature.Phase.DONE;
      } else {
         PresetDiffPlan presetDiffPlan = ((PresetDiffPlan) context2);
         ArrayList list = new ArrayList();
         if (storagePageKey != null && abstractContainerMenu2 instanceof ChestMenu) {
            int idx = 0;

            for (int i = ((ChestMenu)abstractContainerMenu2).getRowCount() * 9 - 9; idx < i; idx++) {
               list.add(TuplesKt.to(new StoragePageSpot(storagePageKey, idx), 9 + idx));
            }
         }

         for (Slot slot : abstractContainerMenu2.slots) {
            if (slot.container instanceof Inventory) {
               int containerSlot = slot.getContainerSlot();
               if (((0 <= containerSlot) && (containerSlot < 36)) && slot.getContainerSlot() != 8) {
                  list.add(TuplesKt.to(new InvSpot(slot.getContainerSlot()), slot.index));
               }
            }
         }

         Object pair2;
         if (pageKeyHolder2.getPageKey() != null) {
            pair2 = null;
         } else {
            Iterable iterable = list;
            Iterator it = iterable.iterator();

            context2 = null;
            while (it.hasNext()) {

               Object obj = it.next();
               Pair pair3 = (Pair)obj;
               StorageOverlayEntry storageOverlayEntry = (StorageOverlayEntry)pair3.component1();
               int index = ((Number)pair3.component2()).intValue();
               if (storageOverlayEntry instanceof InvSpot
                  && ((InvSpot)storageOverlayEntry).getSlot() >= 9
                  && StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index).isEmpty()
                  && presetDiffPlan.getSlotTargets().get(storageOverlayEntry) == null) {
                  context2 = obj;
                  break;
               }
            }

            pair2 = (context2);
         }

         Pair pair4 = ((Pair) pair2);
         ItemStack carried = abstractContainerMenu2.getCarried();
         if (!carried.isEmpty()) {
            if (flag2) {
               return StoragePresetsFeature.Phase.CLICKED;
            } else {
               ItemStackKey itemStackKey2 = ItemStackKey.COMPANION.of(carried);
               List list2 = StoragePresetsFeature.resolveItemsForEntries(list, presetDiffPlan, abstractContainerMenu2, itemStackKey2);
               StorageOverlayEntry contextPrimary2 = pageKeyHolder2.getContextPrimary();
               InvSpot invSpot = contextPrimary2 instanceof InvSpot ? (InvSpot)contextPrimary2 : null;
               Object pair5;
               if (contextPrimary2 instanceof InvSpot) {
                  InvSpot invSpot2 = invSpot;
                  Iterable iterable2 = list;
                  Iterator it2 = iterable2.iterator();

                  context2 = null;
                  while (it2.hasNext()) {

                     Object item3 = it2.next();
                     Pair pair6 = (Pair)item3;
                     StorageOverlayEntry storageOverlayEntry2 = (StorageOverlayEntry)pair6.component1();
                     int index2 = ((Number)pair6.component2()).intValue();
                     if (Objects.equals(storageOverlayEntry2, invSpot2) && StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index2).isEmpty()) {
                        context2 = item3;
                        break;
                     }
                  }

                  pair5 = (context2);
               } else {
                  pair5 = null;
               }

               Pair pair7 = ((Pair) pair5);
               Pair pair8 = pair4;
               if (pair4 == null) {
                  pair8 = pair7;
               }

               Pair pair9 = pair8;
               Iterable iterable3 = list2;
               Iterator it3 = iterable3.iterator();

               context2 = null;
               while (it3.hasNext()) {

                  Object item4 = it3.next();
                  Pair pair10 = (Pair)item4;
                  int index3 = ((Number)pair10.component2()).intValue();
                  if (!StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index3).isEmpty()
                     && Objects.equals(ItemStackKey.COMPANION.of(StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index3)), itemStackKey2)) {
                     context2 = item4;
                     break;
                  }
               }

               Object pair11 = (context2);
               if ((kotlin.Pair)(context2) == null) {
                  Iterable iterable4 = list2;
                  Iterator it4 = iterable4.iterator();

                  context2 = null;
                  while (it4.hasNext()) {

                     Object item5 = it4.next();
                     Pair pair12 = (Pair)item5;
                     int index4 = ((Number)pair12.component2()).intValue();
                     if (StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index4).isEmpty()) {
                        context2 = item5;
                        break;
                     }
                  }

                  pair11 = (context2);
                  if ((kotlin.Pair)(context2) == null) {
                     Iterable iterable5 = list2;
                     it4 = iterable5.iterator();

                     context2 = null;
                     while (it4.hasNext()) {

                        Object item6 = it4.next();
                        Pair pair13 = (Pair)item6;
                        int index5 = ((Number)pair13.component2()).intValue();
                        if (pair9 != null || StoragePresetsFeature.matchesEntries(list, presetDiffPlan, abstractContainerMenu2, StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index5))) {
                           context2 = item6;
                           break;
                        }
                     }

                     pair11 = (context2);
                  }
               }

               Pair pair14 = ((Pair) pair11);
               if (pair14 != null) {
                  return self.computePhase(abstractContainerMenu2, pageKeyHolder2, (StorageOverlayEntry)pair14.getFirst(), ((Number)pair14.getSecond()).intValue());
               } else if (pair9 != null) {
                  if (pageKeyHolder2.getContextSecondary() instanceof StoragePageSpot) {
                     final kotlin.jvm.functions.Function2 captured2 = (itemStackKey, intVal) -> StoragePresetsFeature.resolveIndexForItemStack(carried, (ItemStackKey) itemStackKey, (java.lang.Integer) intVal);
                     pageKeyHolder2.getCacheMap().computeIfPresent(itemStackKey2, ((java.util.function.BiFunction) (arg, obj6) -> StoragePresetsFeature.resolveIndexForFunctionPrimary(captured2, arg, obj6)));
                  }

                  return self.computePhase(abstractContainerMenu2, pageKeyHolder2, (StorageOverlayEntry)pair9.getFirst(), ((Number)pair9.getSecond()).intValue());
               } else {
                  return self.computePhase(abstractContainerMenu2, storagePageKey, pageKeyHolder2);
               }
            }
         } else {
            if (flag) {
               for (Pair pair15 : ((Iterable<kotlin.Pair>)(list))) {
                  StorageOverlayEntry storageOverlayEntry3 = (StorageOverlayEntry)pair15.component1();
                  int index6 = ((Number)pair15.component2()).intValue();
                  if (storageOverlayEntry3 instanceof InvSpot && ((InvSpot)storageOverlayEntry3).getSlot() < 9) {
                     PresetSlotTarget presetSlotTarget = (PresetSlotTarget)presetDiffPlan.getSlotTargets().get(storageOverlayEntry3);
                     if (presetSlotTarget != null) {
                        ItemStackKey itemKey = presetSlotTarget.getItemKey();
                        if (itemKey != null) {
                           ItemStackKey itemStackKey3 = itemKey;
                           if (presetDiffPlan.needsItemAtSlot(storageOverlayEntry3, StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index6), itemStackKey3)) {
                              Iterable iterable6 = list;
                              Iterator it5 = iterable6.iterator();

                              context2 = null;
                              while (it5.hasNext()) {

                                 Object item7 = it5.next();
                                 Pair pair16 = (Pair)item7;
                                 StorageOverlayEntry storageOverlayEntry4 = (StorageOverlayEntry)pair16.component1();
                                 int index7 = ((Number)pair16.component2()).intValue();
                                 if (storageOverlayEntry4 instanceof InvSpot
                                    && !Objects.equals(storageOverlayEntry4, storageOverlayEntry3)
                                    && !StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index7).isEmpty()
                                    && Objects.equals(ItemStackKey.COMPANION.of(StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index7)), itemStackKey3)
                                    && presetDiffPlan.shouldClearSlot(storageOverlayEntry4, StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index7))) {
                                    context2 = item7;
                                    break;
                                 }
                              }

                              Object pair17 = (context2);
                              if ((kotlin.Pair)(context2) != null) {
                                 Pair pair18 = ((Pair) pair17);
                                 if (flag2) {
                                    return StoragePresetsFeature.Phase.CLICKED;
                                 }

                                 return self.computePhaseAlt(abstractContainerMenu2, pageKeyHolder2, ((Number)pair18.getSecond()).intValue(), ((InvSpot)storageOverlayEntry3).getSlot());
                              }
                           }
                        }
                     }
                  }
               }
            }

            for (Pair pair19 : ((Iterable<kotlin.Pair>)(list))) {
               StorageOverlayEntry storageOverlayEntry5 = (StorageOverlayEntry)pair19.component1();
               int index8 = ((Number)pair19.component2()).intValue();
               if (storageOverlayEntry5 instanceof InvSpot) {
                  ItemStack stack = StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index8);
                  if (presetDiffPlan.shouldClearSlot(storageOverlayEntry5, stack)) {
                     ItemStackKey itemStackKey4 = ItemStackKey.COMPANION.of(stack);
                     Iterable iterable7 = StoragePresetsFeature.resolveItemsForEntries(list, presetDiffPlan, abstractContainerMenu2, itemStackKey4);
                     boolean matched;
                     if (iterable7 instanceof Collection && ((Collection)iterable7).isEmpty()) {
                        matched = true;
                     } else {
                        label477: {
                           for (Object item : iterable7) {
                              Pair pair20 = (Pair)item;
                              if (!Objects.equals(pair20.getFirst(), storageOverlayEntry5)) {
                                 matched = false;
                                 break label477;
                              }
                           }

                           matched = true;
                        }
                     }

                     if (!matched) {
                        if (flag2) {
                           return StoragePresetsFeature.Phase.CLICKED;
                        }

                        return self.computePhase(abstractContainerMenu2, pageKeyHolder2, storageOverlayEntry5, index8);
                     }
                  }
               }
            }

            for (Pair pair21 : ((Iterable<kotlin.Pair>)(list))) {
               StorageOverlayEntry storageOverlayEntry6 = (StorageOverlayEntry)pair21.component1();
               int index9 = ((Number)pair21.component2()).intValue();
               if (storageOverlayEntry6 instanceof StoragePageSpot) {
                  ItemStack stack2 = StoragePresetsFeature.computeItemStack(abstractContainerMenu2, index9);
                  if (presetDiffPlan.shouldClearSlot(storageOverlayEntry6, stack2)) {
                     ItemStackKey itemStackKey5 = ItemStackKey.COMPANION.of(stack2);
                     Iterable iterable8 = StoragePresetsFeature.resolveItemsForEntries(list, presetDiffPlan, abstractContainerMenu2, itemStackKey5);

                     label334: {
                        for (Object item2 : iterable8) {
                           Pair pair22 = (Pair)item2;
                           if (!Objects.equals(pair22.getFirst(), storageOverlayEntry6)) {
                              context2 = item2;
                              break label334;
                           }
                        }

                        context2 = null;
                     }

                     Object pair23 = (context2);
                     boolean matched2;
                     if (pair23 != null) {
                        matched2 = StoragePresetsFeature.computeItemStack(abstractContainerMenu2, ((Number)((Pair) pair23).getSecond()).intValue()).isEmpty()
                           || Objects.equals(
                              ItemStackKey.COMPANION.of(StoragePresetsFeature.computeItemStack(abstractContainerMenu2, ((Number)((Pair) pair23).getSecond()).intValue())), itemStackKey5
                           )
                           || pair4 != null
                           || StoragePresetsFeature.matchesEntries(list, presetDiffPlan, abstractContainerMenu2, StoragePresetsFeature.computeItemStack(abstractContainerMenu2, ((Number)((Pair) pair23).getSecond()).intValue()));
                     } else {
                        Integer intVal2 = (Integer)pageKeyHolder2.getCacheMap().get(itemStackKey5);
                        if ((intVal2 != null ? intVal2 : 0) > 0) {
                           if (pair4 == null && !flag2) {
                              pageKeyHolder2.setEnabledExtra(true);
                           }

                           matched2 = pair4 != null;
                        } else {
                           matched2 = false;
                        }
                     }

                     boolean matched3 = matched2;
                     if (matched3) {
                        if (flag2) {
                           return StoragePresetsFeature.Phase.CLICKED;
                        }

                        return self.computePhase(abstractContainerMenu2, pageKeyHolder2, storageOverlayEntry6, index9);
                     }
                  }
               }
            }

            return StoragePresetsFeature.Phase.DONE;
         }
      }
   }

    static void applyPageKeyHolderAlt(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, StoragePageKey storagePageKey) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         byte sizeDp = 36;
         ArrayList list = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            list.add(player2.getInventory().getItem(i));
         }

         List list2 = list;
         StoragePresetsFeature.PresetHolder presetHolder = pageKeyHolder2.getPresetHolder();
         StoragePresetsFeature.PageSpotHolder pageSpotHolder = pageKeyHolder2.getPageSpotHolder();
         StoragePresetsFeature.DataHolderPrimary dataHolderPrimary = pageKeyHolder2.getDataHolderPrimary();
         PresetDiffPlan presetDiffPlan;
         if (dataHolderPrimary != null) {
            presetDiffPlan = new PresetDiffPlan(dataHolderPrimary.getCacheMap(), false, 0);
         } else if (pageSpotHolder != null) {
            Iterable observableList = self.getUiState().getObservableList();
            Collection list3 = new ArrayList();

            for (Object item : observableList) {
               StoragePageKey storagePageKey2 = (StoragePageKey)item;
               List list4 = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey2);
               Pair pair2;
               if (list4 != null) {
                  List list5 = list4;
                  pair2 = TuplesKt.to(storagePageKey2, list5);
               } else {
                  pair2 = null;
               }

               if (pair2 != null) {
                  Pair pair3 = pair2;
                  list3.add(pair3);
               }
            }

            List list6 = (List)list3;
            StoragePlanStep storagePlanStep = StorageSortPlanner.INSTANCE
               .computeStoragePlanStep(
                  new StorageSortSnapshot(
                     list6,
                     self.getUiStatePrimary().getSecondaryObservableMap().toMap(),
                     self.getUiStatePrimary().getAlternateObservableMap().toMap(),
                     list2,
                     CollectionsKt.toSet(pageKeyHolder2.getSeenSet())
                  ),
                  pageSpotHolder.getPageSpot()
               );
            pageSpotHolder.setCount(storagePlanStep.getCount());
            pageSpotHolder.setEnabled(storagePlanStep.isEnabled());
            presetDiffPlan = storagePlanStep.getContext();
         } else if (presetHolder != null) {
            List list7;
            if (!self.isReadyFallback()) {
               list7 = CollectionsKt.emptyList();
            } else {
               Iterable observableList2 = self.getUiState().getObservableList();
               Collection list8 = new ArrayList();

               for (Object item2 : observableList2) {
                  StoragePageKey storagePageKey3 = (StoragePageKey)item2;
                  List list9 = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey3);
                  Pair pair4;
                  if (list9 != null) {
                     List list10 = list9;
                     pair4 = TuplesKt.to(storagePageKey3, list10);
                  } else {
                     pair4 = null;
                  }

                  if (pair4 != null) {
                     Pair pair5 = pair4;
                     list8.add(pair5);
                  }
               }

               list7 = (List)list8;
            }

            List list11 = list7;
            PresetApplyPlan presetApplyPlan = PresetApplyPlanner.INSTANCE
               .computePresetApplyPlan(
                  presetHolder.getPreset(),
                  new PresetApplySnapshot(
                     list11,
                     self.getUiStatePrimary().getSecondaryObservableMap().toMap(),
                     self.getUiStatePrimary().getAlternateObservableMap().toMap(),
                     self.getUiStatePrimary().getFallbackObservableMap().toMap(),
                     list2,
                     CollectionsKt.toSet(pageKeyHolder2.getSeenSet())
                  )
               );
            presetHolder.setItems(presetApplyPlan.getItems());
            presetHolder.setCount(presetApplyPlan.getCount());
            presetHolder.setEnabled(presetApplyPlan.isEnabled());
            presetDiffPlan = presetApplyPlan.getContext();
         } else if (pageKeyHolder2.getPageKey() != null) {
            List list12 = (List)self.getUiState().getObservableMap().get(pageKeyHolder2.getPageKey());
            if (list12 == null) {
               return;
            }

            List list13 = list12;
            presetDiffPlan = StorageAutoSorter.INSTANCE
               .resolveContextForPageKey(
                  pageKeyHolder2.getPageKey(),
                  list13,
                  self.getUiStatePrimary().getNONEEnum(pageKeyHolder2.getPageKey()) == StorageSortAction.AUTO_SORT,
                  (List)self.getUiStatePrimary().getAlternateObservableMap().get(pageKeyHolder2.getPageKey())
               );
         } else {
            Iterable observableList3 = self.getUiState().getObservableList();
            Collection list14 = new ArrayList();

            for (Object item3 : observableList3) {
               StoragePageKey storagePageKey4 = (StoragePageKey)item3;
               if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey4) != StorageSortAction.NONE) {
                  list14.add(item3);
               }
            }

            observableList3 = (List)list14;
            list14 = new ArrayList();

            for (Object item4 : observableList3) {
               StoragePageKey storagePageKey5 = (StoragePageKey)item4;
               List list15 = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey5);
               Pair pair6;
               if (list15 != null) {
                  List list16 = list15;
                  pair6 = TuplesKt.to(storagePageKey5, list16);
               } else {
                  pair6 = null;
               }

               if (pair6 != null) {
                  Pair pair7 = pair6;
                  list14.add(pair7);
               }
            }

            List list17 = (List)list14;
            Iterable iterable = list17;
            Collection list18 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item5 : iterable) {
               Pair pair8 = (Pair)item5;
               list18.add((StoragePageKey)pair8.getFirst());
            }

            Iterable iterable2 = (List)list18;
            Collection list19 = new ArrayList();

            for (Object item6 : iterable2) {
               StoragePageKey storagePageKey6 = (StoragePageKey)item6;
               if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey6) == StorageSortAction.AUTO_SORT) {
                  list19.add(item6);
               }
            }

            Set set = CollectionsKt.toSet((List)list19);
            presetDiffPlan = StorageAutoSorter.INSTANCE
               .computeContext(new StorageSortContext(list17, self.getUiStatePrimary().getAlternateObservableMap().toMap(), set, list2, CollectionsKt.toSet(pageKeyHolder2.getSeenSet()), true));
         }

         PresetDiffPlan presetDiffPlan2 = presetDiffPlan;
         pageKeyHolder2.setContext(presetDiffPlan2);
         HashMap map = new HashMap();
         int idx = 0;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(presetDiffPlan2.getSlotTargets().entrySet()))) {
            StorageOverlayEntry key = (StorageOverlayEntry)entry.getKey();
            PresetSlotTarget value = (PresetSlotTarget)entry.getValue();
            ItemStack stack;

            stack = switch ((Object) (key)) {
         case zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot _ -> {
                  List list20 = (List)self.getUiState().getObservableMap().get(((StoragePageSpot)key).getKey());
                  ItemStack _it0 = list20 != null ? (ItemStack)CollectionsKt.getOrNull(list20, ((StoragePageSpot)key).getIndex()) : null;
                  yield _it0 != null ? _it0 : ItemStack.EMPTY;
               }
         case zip.nebula.client.feature.inventoryqol.custom.InvSpot _ -> {
                  ItemStack _it1 = (ItemStack)CollectionsKt.getOrNull(list2, ((InvSpot)key).getSlot());
                  yield _it1 != null ? _it1 : ItemStack.EMPTY;
               }
         case null, default -> throw new NoWhenBranchMatchedException();
      };

            ItemStack stack2 = stack;
            if (presetDiffPlan2.shouldClearSlot(key, stack2)) {
               idx++;
            }

            ItemStackKey itemKey = value.getItemKey();
            if (itemKey != null) {
               ItemStackKey itemStackKey2 = itemKey;
               if (key instanceof StoragePageSpot
                  && !Objects.equals(((StoragePageSpot)key).getKey(), storagePageKey)
                  && presetDiffPlan2.needsItemAtSlot(key, stack2, itemStackKey2)) {
                  int index = !stack2.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(stack2), itemStackKey2)
                     ? value.getDesiredCount() - stack2.getCount()
                     : value.getDesiredCount();
                  map.merge(itemStackKey2, index, ((java.util.function.BiFunction) (arg, obj) -> StoragePresetsFeature.resolveIndexForFunctionSecondary(StoragePresetsFeature.PlusRef.INSTANCE, arg, obj)));
               }
            }
         }

         Iterator it = pageKeyHolder2.getSeenSet().iterator();

         while (it.hasNext()) {
            int index2 = ((Number)it.next()).intValue();
            ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list2, index2);
            if (orNull != null) {
               ItemStack stack3 = orNull;
               if (!stack3.isEmpty()) {
                  final kotlin.jvm.functions.Function2 captured1 = (itemStackKey, intVal) -> StoragePresetsFeature.resolveIndexForItemStackPrimary(stack3, (ItemStackKey) itemStackKey, (java.lang.Integer) intVal);
                  map.computeIfPresent(
                     ItemStackKey.COMPANION.of(stack3), ((java.util.function.BiFunction) (arg, obj2) -> StoragePresetsFeature.resolveIndexForFunction(captured1, arg, obj2))
                  );
               }
            }
         }

         pageKeyHolder2.setCacheMap(map);
         self.setCountStateFallback(idx);
      }
   }

    static void applyPageKeyHolder(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, String str) {
      Object obj = null;
      String text = null;
      if (StoragePresetsFeature.pageKeyHolder == pageKeyHolder2) {
         StoragePresetsFeature.pageKeyHolder = null;
         self.setUiStateMapped(false);
         self.setUiStateIndexed(null);
         self.setUiStateFiltered(false);
         self.setUiStateSorted(false);
         self.setUiStateGrouped(false);
         self.setCountStateFallback(0);
         LocalPlayer player = MinecraftAccessor.getPlayer();
         StoragePresetsFeature.PresetHolder presetHolder = pageKeyHolder2.getPresetHolder();
         Iterable seenSet = pageKeyHolder2.getSeenSet();
         Collection list = new ArrayList();
         char ch = '\u0000';

         for (Object item : seenSet) {
            Pair pair2;
            label182: {
               int idx = ((Number)item).intValue();
               if (player != null) {
                  Inventory inventory = player.getInventory();
                  if (inventory != null) {
                     ItemStack itemStack = inventory.getItem(idx);
                     if (itemStack != null) {
                        ItemStack stack = itemStack;
                        ItemStack stack2 = !stack.isEmpty() ? stack : null;
                        if (stack2 != null) {
                           ItemStack stack3 = stack2;
                           pair2 = TuplesKt.to(idx, stack3);
                           break label182;
                        }
                     }
                  }
               }

               pair2 = null;
            }

            if (pair2 != null) {
               Pair pair3 = pair2;
               list.add(pair3);
            }
         }

         Map map = MapsKt.toMap((List)list);
         if (!map.isEmpty()) {
            self.getUiStatePrimary().applyLookupMap(map);
         }

         if (presetHolder != null) {
            self.applyPageKeyHolderAlt(pageKeyHolder2, presetHolder, str);
         } else {
            StoragePresetsFeature.PageSpotHolder pageSpotHolder = pageKeyHolder2.getPageSpotHolder();
            if (pageSpotHolder != null) {
               StoragePresetsFeature.INSTANCE.applyPageKeyHolder(pageKeyHolder2, pageSpotHolder, str);
            } else if (pageKeyHolder2.getDataHolderPrimary() != null) {
               self.resetState(str);
            } else {
               Iterable seenSet2 = pageKeyHolder2.getSeenSet();
               int index = 0;

               for (Object item2 : seenSet2) {
                  int index2;
                  label169: {
                     int index3 = ((Number)item2).intValue();
                     ch = '\u0000';
                     if (player != null) {
                        Inventory inventory2 = player.getInventory();
                        if (inventory2 != null) {
                           ItemStack itemStack2 = inventory2.getItem(index3);
                           if (itemStack2 != null) {
                              ItemStack stack4 = itemStack2;
                              ItemStack stack5 = !stack4.isEmpty() ? stack4 : null;
                              if (stack5 != null) {
                                 index2 = stack5.getCount();
                                 break label169;
                              }
                           }
                        }
                     }

                     index2 = 0;
                  }

                  int index4 = index2;
                  index += index4;
               }

               List listBuilder = CollectionsKt.createListBuilder();
               PresetDiffPlan context2 = pageKeyHolder2.getContext();
               if (context2 != null) {
                  PresetDiffPlan presetDiffPlan = context2;
                  ch = '\u0000';
                  if (presetDiffPlan.getEstimatedMoves() > 0) {
                     listBuilder.add(
                        presetDiffPlan.isComplete()
                           ? "the stash is full, " + presetDiffPlan.getEstimatedMoves() + " items stayed where they were"
                           : presetDiffPlan.getEstimatedMoves() + " items had no free slot"
                     );
                  }
               }

               if (pageKeyHolder2.isEnabledExtra()) {
                  listBuilder.add("some items stayed because no main inventory slot was free to carry them");
               }

               if (index > 0) {
                  listBuilder.add(index + " items are still in your inventory, the next sort puts them back");
               }

               label155: {
                  obj = CollectionsKt.build(listBuilder);
                  StoragePageKey pageKey = pageKeyHolder2.getPageKey();
                  if (pageKey != null) {
                     StoragePageKey storagePageKey = pageKey;
                     text = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getText(storagePageKey);
                     if (text != null) {
                        break label155;
                     }
                  }

                  text = "storage";
               }

               String text2 = text;
               String text3 = str == null
                  ? "Sorted " + text2 + ", " + pageKeyHolder2.getCountExtra() + " clicks"
                  : (
                     Objects.equals(str, "stopped")
                        ? "Stopped sorting " + text2 + " after " + pageKeyHolder2.getCountExtra() + " clicks"
                        : "Stopped sorting " + text2 + ": " + str
                  );
               String text4;
               if (((java.util.Collection)(obj)).isEmpty()) {
                  text4 = text3 + ".";
               } else {
                  String text5 = text3;
                  String formatted = KotlinStringUtils.joinToString(((java.lang.Iterable)(obj)), ", ");
                  String text6;
                  if (formatted.length() > 0) {
                     StringBuilder sb = new StringBuilder();
                     ch = formatted.charAt(0);
                     StringBuilder stringBuilder = sb;
                     byte sizeDp = 0;
                     CharSequence text7 = String.valueOf(ch).toUpperCase(Locale.ROOT);
                     text5 = text3;
                     StringBuilder stringBuilder2 = stringBuilder.append((Object)text7);
                     sizeDp = 1;
                     text6 = stringBuilder2.append(formatted.substring(sizeDp)).toString();
                  } else {
                     text6 = formatted;
                  }

                  text4 = text5 + ". " + text6 + ".";
               }

               String text8 = text4;
               if (str == null && ((java.util.Collection)(obj)).isEmpty()) {
                  NebulaChatLogger.processText("Storage", text8);
               } else {
                  NebulaChatLogger.processTextPrimary("Storage", text8);
               }

               NebulaChatLogger.logText("Storage", "Sort ended after " + pageKeyHolder2.getCount() + " page visits");
            }
         }
      }
   }

    static StoragePageKey computePageKey(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, StoragePageKey storagePageKey) {
      boolean flag = false;
      boolean matched = false;
      PresetDiffPlan context2 = pageKeyHolder2.getContext();
      if (context2 == null) {
         return null;
      } else {
         PresetDiffPlan presetDiffPlan = context2;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return null;
         } else {
            LocalPlayer player2 = player;
            byte sizeDp = 36;
            ArrayList list = new ArrayList(sizeDp);

            for (int i = 0; i < sizeDp; i++) {
               list.add(player2.getInventory().getItem(i));
            }

            List list2 = list;
            HashSet set = new HashSet();
            Iterator it = list2.iterator();
            int idx = 0;

            while (it.hasNext()) {
               int index = idx++;
               ItemStack stack = (ItemStack)it.next();
               if (!stack.isEmpty() && (pageKeyHolder2.getSeenSet().contains(index) || presetDiffPlan.shouldClearSlot(new InvSpot(index), stack))) {
                  set.add(ItemStackKey.COMPANION.of(stack));
               }
            }

            Iterable iterable = RangesKt.until(9, 36);
            int index2;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               index2 = 0;
            } else {
               int index3 = 0;
               Iterator it2 = iterable.iterator();

               while (it2.hasNext()) {
                  int index4 = ((IntIterator)it2).nextInt();
                  if (((ItemStack)list2.get(index4)).isEmpty() && presetDiffPlan.getSlotTargets().get(new InvSpot(index4)) == null) {
                     if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index3;
            }

            int index5 = index2;
            boolean matched2 = pageKeyHolder2.getPresetHolder() != null || pageKeyHolder2.getDataHolderPrimary() != null || index5 > 0;
            StoragePageKey storagePageKey2 = null;
            int index6 = 0;

            for (StoragePageKey storagePageKey3 : ((Iterable<StoragePageKey>)(self.getUiState().getObservableList()))) {
               if (!Objects.equals(storagePageKey3, storagePageKey) && (pageKeyHolder2.isEnabled() || self.getUiStatePrimary().getNONEEnum(storagePageKey3) != StorageSortAction.NONE)) {
                  List list3 = (List)self.getUiState().getObservableMap().get(storagePageKey3);
                  if (list3 != null) {
                     List list4 = list3;
                     int index7 = 0;
                     Iterator it3 = list4.iterator();
                     int index8 = 0;

                     while (it3.hasNext()) {
                        int index9 = index8++;
                        ItemStack stack2 = (ItemStack)it3.next();
                        StoragePageSpot storagePageSpot = new StoragePageSpot(storagePageKey3, index9);
                        PresetSlotTarget presetSlotTarget = (PresetSlotTarget)presetDiffPlan.getSlotTargets().get(storagePageSpot);
                        ItemStackKey itemStackKey = presetSlotTarget != null ? presetSlotTarget.getItemKey() : null;
                        if (itemStackKey != null && set.contains(itemStackKey) && presetDiffPlan.needsItemAtSlot(storagePageSpot, stack2, itemStackKey)) {
                           index7 += 3;
                        } else if (matched2 && presetDiffPlan.shouldClearSlot(storagePageSpot, stack2)) {
                           index7++;
                        }
                     }

                     if (index7 > index6) {
                        storagePageKey2 = storagePageKey3;
                        index6 = index7;
                     }
                  }
               }
            }

            if (storagePageKey2 == null && pageKeyHolder2.getPresetHolder() == null && index5 == 0 && pageKeyHolder2.getSeenSet().isEmpty()) {
               Iterable observableList = self.getUiState().getObservableList();
               boolean matched3;
               if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
                  matched3 = false;
               } else {
                  Iterator it4 = observableList.iterator();

                  matched3 = false;
                  while (it4.hasNext()) {

                     label283: {
                        Object obj = it4.next();
                        StoragePageKey storagePageKey4 = (StoragePageKey)obj;
                        if (pageKeyHolder2.isEnabled() || StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey4) != StorageSortAction.NONE) {
                           label175: {
                              List list5 = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey4);
                              if (list5 != null) {
                                 Iterable iterable2 = CollectionsKt.withIndex(list5);
                                 if (iterable2 != null) {
                                    Iterable iterable3 = iterable2;
                                    boolean matched4;
                                    if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                                       matched4 = false;
                                    } else {
                                       Iterator it5 = iterable3.iterator();

                                       matched4 = false;
                                       while (it5.hasNext()) {

                                          Object item = it5.next();
                                          IndexedValue indexed = (IndexedValue)item;
                                          int index10 = indexed.component1();
                                          ItemStack stack3 = (ItemStack)indexed.component2();
                                          if (presetDiffPlan.shouldClearSlot(new StoragePageSpot(storagePageKey4, index10), stack3)) {
                                             matched4 = true;
                                             break;
                                          }
                                       }
                                    }

                                    flag = matched4;
                                    break label175;
                                 }
                              }

                              flag = false;
                           }

                           if (flag) {
                              matched = true;
                              break label283;
                           }
                        }

                        matched = false;
                     }

                     if (matched) {
                        matched3 = true;
                        break;
                     }
                  }
               }

               if (matched3) {
                  pageKeyHolder2.setEnabledExtra(true);
               }
            }

            return storagePageKey2;
         }
      }
   }

    static boolean canHandleKeyEventPrimary(StoragePresetsFeature self, KeyEvent keyEvent) {
      if (self.isUiStateMapped()) {
         if (keyEvent.isEscape()) {
            self.updateStateDerived();
         } else if (self.isUiStateSorted()) {
            self.canHandleKeyEventSecondary(keyEvent);
         }

         return true;
      } else {
         Key key = InputConstants.getKey(keyEvent);
         if (!self.isUiStateLocal() && !self.isUiStateDeferred()) {
            if (self.canHandleKeyEvent(keyEvent)) {
               return true;
            } else if (!self.isReady()
               && self.getUiStateResolved() == null
               && self.getUiStateDerived() == null
               && self.getUiStateScoped() == null
               && self.canHandleKeyEventSecondary(keyEvent)) {
               return true;
            } else if (self.getVanillaKey().isKey(key, keyEvent.modifiers())) {
               self.setUiStateFallback(!self.isUiStateFallback());
               self.setUiStateResolved(null);
               self.clearFocusState();
               if (self.isUiStateFallback()) {
                  Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
                  AbstractContainerScreen abstractContainerScreen = screen2 instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen2 : null;
                  if (screen2 instanceof AbstractContainerScreen) {
                     AbstractContainerScreen abstractContainerScreen2 = abstractContainerScreen;
                     ContainerComposeOverlay.COMPANION.centerContainerVertically(abstractContainerScreen2);
                  }
               }

               return true;
            } else if (keyEvent.isEscape() && self.getUiStateResolved() != null) {
               self.setUiStateResolved(null);
               return true;
            } else if (keyEvent.isEscape() && self.getUiStateDerived() != null) {
               self.updateStateAux();
               return true;
            } else if (keyEvent.isEscape() && self.getUiStateScoped() != null) {
               self.updateStateFallback();
               return true;
            } else if (keyEvent.isEscape() && self.getUiStateInitial() != null) {
               if (self.getUiStateFinal() != null) {
                  self.setUiStateFinal(null);
               } else if (self.getUiStateShared() != null) {
                  self.setUiStateShared(null);
               } else if (self.getUiStateCached() != null) {
                  self.updateState();
               } else {
                  self.updateStateScoped();
               }

               return true;
            } else if (keyEvent.isEscape() && self.getUiStateActive() != null) {
               if (self.getUiStateCurrent() != null) {
                  self.setUiStateCurrent(null);
               } else if (self.getUiStateCached() != null) {
                  self.updateState();
               } else {
                  self.updateStatePrimary();
               }

               return true;
            } else {
               if (keyEvent.isEscape() || MinecraftAccessor.getInstance().options.keyInventory.matches(keyEvent)) {
                  String str = StoragePresetsFeature.labelPrimary;
                  if (str != null && System.currentTimeMillis() - StoragePresetsFeature.timestampAux < 2000L) {
                     StoragePresetsFeature.labelSecondary = str;
                     StoragePresetsFeature.lastTimestampMsSecondary = System.currentTimeMillis() + 2500L;
                  }
               }

               return false;
            }
         } else if (KeybindDisplayFormatter.INSTANCE.resolveCount(key) != 0) {
            return true;
         } else {
            Keybind keybind = keyEvent.isEscape() ? null : new Keybind(key, keyEvent.modifiers());
            if (self.isUiStateLocal()) {
               String uiStateInitial2 = self.getUiStateInitial();
               if (uiStateInitial2 != null) {
                  String text = uiStateInitial2;
                  StoragePresetsFeature.INSTANCE.applyLabelPrimary(text, keybind);
               }
            } else {
               String uiStateScoped2 = self.getUiStateScoped();
               if (uiStateScoped2 != null) {
                  String text2 = uiStateScoped2;
                  StoragePresetsFeature.INSTANCE.applyLabel(text2, keybind);
               }
            }

            self.setUiStateLocal(false);
            self.setUiStateDeferred(false);
            return true;
         }
      }
   }

    static void applyLabelAlt(StoragePresetsFeature self, String str) {
      boolean flag = false;
      if (self.isReadyPrimary() && !self.isUiStateMapped() && StoragePresetsFeature.timestampHolderPrimary == null) {
         if (MinecraftAccessor.getPlayer() != null) {
            self.updateStateAlt();
            InventoryPreset inventoryPreset = self.getUiStatePrimary().resolveTextPrimary(str);
            if (inventoryPreset != null) {
               InventoryPreset inventoryPreset2 = inventoryPreset;
               Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
               StoragePresetsFeature.NothingOption nothingOption;
               if (screen2 == null) {
                  nothingOption = StoragePresetsFeature.NothingOption.NOTHING;
               } else if (screen2 instanceof InventoryScreen) {
                  nothingOption = StoragePresetsFeature.NothingOption.INVENTORY;
               } else if (screen2 instanceof ContainerScreen && self.resolveContextForScreen(screen2) != null) {
                  nothingOption = StoragePresetsFeature.NothingOption.STORAGE;
               } else {
                  if (!(screen2 instanceof AbstractContainerScreen)) {
                     return;
                  }

                  nothingOption = StoragePresetsFeature.NothingOption.OTHER;
               }

               StoragePresetsFeature.NothingOption nothingOption2 = nothingOption;
               if (nothingOption2 == StoragePresetsFeature.NothingOption.OTHER) {
                  NebulaChatLogger.processTextPrimary("Storage", "Presets can't move items in this menu, close it first.");
               } else {
                  AbstractContainerMenu abstractContainerMenu2 = (AbstractContainerScreen)screen2 != null ? ((AbstractContainerScreen)screen2).getMenu() : null;
                  if (abstractContainerMenu2 != null && !abstractContainerMenu2.getCarried().isEmpty()) {
                     NebulaChatLogger.processTextPrimary("Storage", "Put the item on your cursor down first.");
                  } else {
                     self.getUiStatePrimary().applyTextPrimary(inventoryPreset2.getId());
                     PageKeyHolder pageKeyHolder2 = new PageKeyHolder(null, new StoragePresetsFeature.PresetHolder(inventoryPreset2, nothingOption2));
                     self.applyPageKeyHolderAlt(pageKeyHolder2, null);
                     if (self.canHandlePageKeyHolder(pageKeyHolder2)) {
                        self.applyPageKeyHolderSecondary(pageKeyHolder2);
                        NebulaChatLogger.logText("Storage", "Applying " + inventoryPreset2.getName());
                        self.applyPageKeyHolderExtra(pageKeyHolder2, System.currentTimeMillis());
                     } else {
                        StoragePresetsFeature.PresetHolder presetHolder;
                        String text;
                        String text2;
                        label114: {
                           presetHolder = pageKeyHolder2.getPresetHolder();
                           text = KotlinStringUtils.joinToString(CollectionsKt.take(presetHolder.getItems(), 3), ", ", ((kotlin.jvm.functions.Function1) presetItemMatcher -> StoragePresetsFeature.resolveTextForContextPrimary((PresetItemMatcher) presetItemMatcher)));
                           text2 = inventoryPreset2.getPet();
                           if (text2 != null) {
                              SkyBlockPet skyBlockPet = PetsFeature.INSTANCE.resolveContextForLabel(text2);
                              boolean matched;
                              if (skyBlockPet != null) {
                                 SkyBlockPet skyBlockPet2 = skyBlockPet;
                                 matched = Objects.equals(skyBlockPet2.getUniqueId(), PetsFeature.INSTANCE.getUiState().getUiStateSecondary());
                              } else {
                                 matched = false;
                              }

                              if (!matched) {
                                 flag = true;
                                 break label114;
                              }
                           }

                           flag = false;
                        }

                        boolean matched2 = flag;
                        if (matched2) {
                           if (!PetsFeature.INSTANCE.canHandleLabel(text2)) {
                              SkyBlockPet skyBlockPet3 = PetsFeature.INSTANCE.resolveContextForLabel(text2);
                              if (skyBlockPet3 != null) {
                                 SkyBlockPet skyBlockPet4 = skyBlockPet3;
                                 PetSwapperTask.INSTANCE.processText(skyBlockPet4.getName(), new PetSwapperTask.PetSettings(null, null, 3, null));
                              }
                           }

                           if (nothingOption2 == StoragePresetsFeature.NothingOption.INVENTORY) {
                              StoragePresetsFeature.lastTimestampMs = System.currentTimeMillis() + 5000L;
                           }
                        }

                        if (!presetHolder.getItems().isEmpty()) {
                           String name = inventoryPreset2.getName();
                           String text3 = presetHolder.getItems().size() > 3 ? " and more" : "";
                           String text4 = name;
                           NebulaChatLogger.processTextPrimary("Storage", "Nothing to swap for " + text4 + ", missing " + text + text3 + ".");
                        } else if (matched2) {
                           NebulaChatLogger.processText("Storage", "Applied " + inventoryPreset2.getName() + ".");
                        } else {
                           NebulaChatLogger.processText("Storage", "Nothing to swap, " + inventoryPreset2.getName() + " is already on.");
                        }
                     }
                  }
               }
            }
         }
      }
   }

    static void applyPageKeyHolderExtra(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, long longVal) {
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      AbstractContainerMenu abstractContainerMenu2 = screen2 instanceof AbstractContainerScreen
         ? (screen2 instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen2 : null).getMenu()
         : null;
      Object containerScreen = screen2 instanceof ContainerScreen ? screen2 : null;
      NamedStorageEntry namedStorageEntry;
      if (screen2 instanceof ContainerScreen) {
         Screen screen3 = ((ContainerScreen) containerScreen);
         namedStorageEntry = self.resolveContextForScreen(screen3);
      } else {
         namedStorageEntry = null;
      }

      NamedStorageEntry namedStorageEntry2 = namedStorageEntry;
      StoragePageKey storagePageKey = namedStorageEntry2 instanceof StoragePageKey ? (StoragePageKey)namedStorageEntry2 : null;
      if (pageKeyHolder2.isEnabledFallback()) {
         if (abstractContainerMenu2 != null && !abstractContainerMenu2.getCarried().isEmpty()) {
            if (self.canHandleTimestamp(longVal) && self.computePhase(abstractContainerMenu2, storagePageKey, pageKeyHolder2) == StoragePresetsFeature.Phase.STUCK) {
               self.applyPageKeyHolder(pageKeyHolder2, "nowhere to put the held item");
            }
         } else {
            self.applyPageKeyHolder(pageKeyHolder2, "stopped");
         }
      } else {
         StoragePresetsFeature.PresetHolder presetHolder = pageKeyHolder2.getPresetHolder();
         if (presetHolder != null) {
            StoragePresetsFeature.INSTANCE.applyPageKeyHolder(pageKeyHolder2, presetHolder, abstractContainerMenu2, namedStorageEntry2, storagePageKey, longVal);
         } else if (abstractContainerMenu2 != null && namedStorageEntry2 != null) {
            if (pageKeyHolder2.isEnabledPrimary() && abstractContainerMenu2.getCarried().isEmpty()) {
               Iterable observableList = self.getUiState().getObservableList();
               Iterator it = observableList.iterator();

               containerScreen = null;
               while (it.hasNext()) {

                  Object obj = it.next();
                  StoragePageKey storagePageKey2 = (StoragePageKey)obj;
                  if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey2) != StorageSortAction.NONE
                     && (!StoragePresetsFeature.INSTANCE.getUiState().getPrimaryObservableList().contains(storagePageKey2) || StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey2) == null)) {
                     containerScreen = obj;
                     break;
                  }
               }

               Object storagePageKey3 = (containerScreen);
               if (storagePageKey3 != null) {
                  self.setUiStateGrouped(true);
                  if (!Objects.equals(storagePageKey3, storagePageKey)) {
                     self.applyContext(((StoragePageKey) storagePageKey3), longVal);
                  }

                  return;
               }

               self.setUiStateGrouped(false);
            }

            if (storagePageKey == null
               || !pageKeyHolder2.isEnabled() && self.getUiStatePrimary().getNONEEnum(storagePageKey) == StorageSortAction.NONE
               || pageKeyHolder2.getPageKey() != null && !Objects.equals(pageKeyHolder2.getPageKey(), storagePageKey)) {
               if (pageKeyHolder2.getPageKey() != null) {
                  self.applyPageKeyHolder(pageKeyHolder2, "the page closed");
               } else if (abstractContainerMenu2.getCarried().isEmpty()) {
                  if (pageKeyHolder2.getContext() == null) {
                     self.applyPageKeyHolderAlt(pageKeyHolder2, null);
                  }

                  StoragePageKey storagePageKey4 = self.computePageKey(pageKeyHolder2, null);
                  if (storagePageKey4 == null) {
                     self.applyPageKeyHolder(pageKeyHolder2, null);
                  } else {
                     StoragePageKey storagePageKey5 = storagePageKey4;
                     self.applyContext(storagePageKey5, longVal);
                  }
               }
            } else if (self.canHandlePageKeyHolder(pageKeyHolder2, abstractContainerMenu2, storagePageKey, longVal)) {
               if (self.canHandlePageKeyHolder(pageKeyHolder2, abstractContainerMenu2, storagePageKey, false, longVal)) {
                  if (pageKeyHolder2.getPageKey() != null) {
                     self.applyPageKeyHolder(pageKeyHolder2, null);
                  } else {
                     StoragePageKey storagePageKey6 = self.computePageKey(pageKeyHolder2, storagePageKey);
                     if (storagePageKey6 == null) {
                        self.applyPageKeyHolder(pageKeyHolder2, null);
                     } else {
                        StoragePageKey storagePageKey7 = storagePageKey6;
                        self.applyContext(storagePageKey7, longVal);
                     }
                  }
               }
            }
         }
      }
   }

    static void applyItemStack(StoragePresetsFeature self, ItemStack stack) {
      Object pair2;
      label99: {
         self.setUiStateCurrent(null);
         self.setUiStateFinal(null);
         String uiStateInitial2 = self.getUiStateInitial();
         if (uiStateInitial2 != null) {
            String str = uiStateInitial2;
            StoragePresetStore uiStatePrimary2 = self.getUiStatePrimary();
            InventoryPreset inventoryPreset = uiStatePrimary2.resolveTextPrimary(str);
            if (inventoryPreset != null) {
               InventoryPreset inventoryPreset2 = inventoryPreset;
               Iterable iterable = RangesKt.until(0, 36);
               int idx = 0;

               label94: {
                  for (Object item : iterable) {
                     int index = ((Number)item).intValue();
                     PresetItemMatcher itemStack = inventoryPreset2.getSlotOrAny(index).getItem();
                     if ((itemStack != null) && (itemStack.matches(stack))) {
                        pair2 = item;
                        break label94;
                     }
                  }

                  pair2 = null;
               }

               Object intVal = (pair2);
               if ((java.lang.Integer)(pair2) != null) {
                  idx = KotlinReflectBridge.unboxInt(intVal);
                  pair2 = TuplesKt.to(idx, inventoryPreset2.getSlotOrAny(idx).getItem());
               } else {
                  pair2 = null;
               }

               if (pair2 != null) {
                  break label99;
               }
            }
         }

         StoragePageKey uiStateActive2 = self.getUiStateActive();
         label83:
         if (uiStateActive2 != null) {
            StoragePageKey storagePageKey = uiStateActive2;
            List list = (List)StoragePresetsFeature.INSTANCE.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey);
            if (list != null) {
               Iterable iterable2 = CollectionsKt.withIndex(list);
               if (iterable2 != null) {
                  Iterable iterable3 = iterable2;

                  label77: {
                     for (Object item2 : iterable3) {
                        IndexedValue indexed = (IndexedValue)item2;
                        PresetItemMatcher value = (PresetItemMatcher)indexed.getValue();
                        if ((value != null) && (value.matches(stack))) {
                           pair2 = item2;
                           break label77;
                        }
                     }

                     pair2 = null;
                  }

                  Object indexed2 = (pair2);
                  if ((kotlin.collections.IndexedValue)(pair2) != null) {
                     IndexedValue indexed3 = ((IndexedValue) indexed2);
                     pair2 = TuplesKt.to(indexed3.getIndex(), indexed3.getValue());
                     break label83;
                  }
               }
            }

            pair2 = null;
         } else {
            pair2 = null;
         }
      }

      Pair pair3 = ((Pair) pair2);
      if (pair3 != null) {
         self.setUiStateCached((PresetItemMatcher)pair3.getSecond());
         self.setUiStatePending((Integer)pair3.getFirst());
      } else {
         PresetItemMatcher presetItemMatcher = PresetItemMatcher.COMPANION.fromBestKey(stack);
         if (presetItemMatcher != null) {
            PresetItemMatcher presetItemMatcher2 = presetItemMatcher;
            StoragePresetsFeature.INSTANCE.setUiStateCached(presetItemMatcher2);
            StoragePresetsFeature.INSTANCE.setUiStatePending(null);
         }
      }
   }

    static void applyPageKeyHolderAlt(StoragePresetsFeature self, PageKeyHolder pageKeyHolder2, StoragePresetsFeature.PresetHolder presetHolder, String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         String pet = presetHolder.getPreset().getPet();
         String text;
         if (pet != null) {
            String text2 = pet;
            text = str == null ? text2 : null;
         } else {
            text = null;
         }

         String text3 = text;
         Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
         switch (presetHolder.getNothingOption()) {
            case NOTHING:
               if (screen2 != null) {
                  player2.closeContainer();
               }
               break;
            case INVENTORY:
               if (!(screen2 instanceof InventoryScreen)) {
                  if (screen2 != null) {
                     player2.closeContainer();
                  }

                  if (text3 == null) {
                     MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player2));
                  }
               }
            case STORAGE:
            case OTHER:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         if (text3 != null) {
            boolean flag = PetsFeature.INSTANCE.canHandleLabel(text3);
            if (!flag) {
               SkyBlockPet skyBlockPet = PetsFeature.INSTANCE.resolveContextForLabel(text3);
               if (skyBlockPet != null) {
                  SkyBlockPet skyBlockPet2 = skyBlockPet;
                  PetSwapperTask.INSTANCE.processText(skyBlockPet2.getName(), new PetSwapperTask.PetSettings(null, null, 3, null));
               }
            }

            if (presetHolder.getNothingOption() == StoragePresetsFeature.NothingOption.INVENTORY) {
               StoragePresetsFeature.lastTimestampMs = System.currentTimeMillis() + 5000L;
            }
         }

         List listBuilder = CollectionsKt.createListBuilder();
         if (!presetHolder.getItems().isEmpty()) {
            String formatted = KotlinStringUtils.joinToString(CollectionsKt.take(presetHolder.getItems(), 3), ", ", ((kotlin.jvm.functions.Function1) presetItemMatcher -> StoragePresetsFeature.resolveTextForContext((PresetItemMatcher) presetItemMatcher)));
            String text4 = presetHolder.getItems().size() > 3 ? " and " + (presetHolder.getItems().size() - 3) + " more" : "";
            listBuilder.add("missing " + formatted + text4);
         }

         if (presetHolder.getCount() > 0) {
            listBuilder.add(presetHolder.getCount() + " items had nowhere to go");
         }

         if (!StoragePresetsFeature.INSTANCE.isReadyFallback() && !presetHolder.getItems().isEmpty()) {
            listBuilder.add("storage can't be opened here");
         }

         List list = CollectionsKt.build(listBuilder);
         String name = presetHolder.getPreset().getName();
         String text5 = str == null
            ? "Applied " + name
            : (Objects.equals(str, "stopped") ? "Stopped applying " + name : "Stopped applying " + name + ": " + str);
         String text6 = list.isEmpty()
            ? text5 + "."
            : text5 + ", " + KotlinStringUtils.joinToString(list, ", ") + ".";
         if (str == null && list.isEmpty()) {
            NebulaChatLogger.processText("Storage", text6);
         } else {
            NebulaChatLogger.processTextPrimary("Storage", text6);
         }

         NebulaChatLogger.logText("Storage", "Preset took " + pageKeyHolder2.getCountExtra() + " clicks over " + pageKeyHolder2.getCount() + " menus");
      }
   }

    static void applyPageKeyAlt(StoragePresetsFeature self, StoragePageKey storagePageKey, int idx, boolean flag) {
      if (!self.isUiStateMapped()) {
         if (self.isReady()) {
            if (!flag && !Objects.equals(storagePageKey, self.getUiStateActive())) {
               List list = (List)self.getUiState().getObservableMap().get(storagePageKey);
               if (list != null) {
                  ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, idx);
                  if (orNull != null) {
                     ItemStack stack = orNull;
                     ItemStack stack2 = !stack.isEmpty() ? stack : null;
                     if (stack2 != null) {
                        ItemStack stack3 = stack2;
                        self.applyItemStack(stack3);
                     }
                  }
               }
            }
         } else {
            self.updateStateShared();
            StoragePageKey uiStateResolved2 = self.getUiStateResolved();
            if (uiStateResolved2 == null) {
               if (StoragePresetsFeature.timestampHolderPrimary == null) {
                  StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
                  if (containerScreenHolder != null) {
                     StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
                     if (!flag && containerScreenHolder2.getChestMenu().getCarried().isEmpty() && self.canHandlePageKey(storagePageKey, idx)) {
                        self.applyPageSpot(new StoragePageSpot(storagePageKey, idx));
                     } else {
                        long nowMs = System.currentTimeMillis();
                        boolean matched = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0;
                        Pair pair2 = TuplesKt.to(storagePageKey, idx);
                        ContainerInput containerInput = matched ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
                        if (!matched
                           && !flag
                           && Objects.equals(StoragePresetsFeature.pair, pair2)
                           && nowMs - StoragePresetsFeature.timestampNext < 250L
                           && !containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
                           containerInput = ContainerInput.PICKUP_ALL;
                        }

                        StoragePresetsFeature.pair = pair2;
                        StoragePresetsFeature.timestampNext = nowMs;
                        int index = flag ? 1 : 0;
                        if (Objects.equals(containerScreenHolder2.getContext(), storagePageKey) && containerScreenHolder2.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
                           int index2 = 9 + idx;
                           if (index2 < containerScreenHolder2.getChestMenu().getRowCount() * 9) {
                              StoragePresetsFeature.abstractContainerMenuHolder = null;
                              self.applyPageKey(storagePageKey, idx, containerScreenHolder2.getChestMenu(), index2, index, containerInput);
                              self.applyContainerScreenHolderPrimary(containerScreenHolder2, index2, index, containerInput);
                              self.updateStateDeferred();
                           }
                        } else {
                           if (containerInput == ContainerInput.PICKUP_ALL) {
                              containerInput = ContainerInput.PICKUP;
                           }

                           self.setUiStateAux(pair2);
                           StoragePresetsFeature.timestampHolderPrimary = new StoragePresetsFeature.PageKeyHolderSecondary(storagePageKey, idx, index, containerInput, nowMs);
                           self.updateStateDeferred();
                        }
                     }
                  }
               }
            } else {
               if (!flag) {
                  List list2 = (List)StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
                  if (list2 != null) {
                     ItemStack orNull2 = (ItemStack)CollectionsKt.getOrNull(list2, idx);
                     if (orNull2 != null) {
                        ItemStack stack4 = orNull2;
                        ItemStack stack5 = !stack4.isEmpty() ? stack4 : null;
                        if (stack5 != null) {
                           ItemStack stack6 = stack5;
                           StoragePresetsFeature.INSTANCE.getUiStatePrimary().registerStoragePage(uiStateResolved2, stack6);
                        }
                     }
                  }
               }

               StoragePresetsFeature.INSTANCE.setUiStateResolved(null);
            }
         }
      }
   }

    static void applyPageSpot(StoragePresetsFeature self, StoragePageSpot storagePageSpot) {
      String str = null;
      if (self.isReadyPrimary() && !self.isUiStateMapped() && StoragePresetsFeature.timestampHolderPrimary == null) {
         StoragePresetsFeature.ContainerScreenHolder containerScreenHolder = self.getContainerScreenHolder();
         if (containerScreenHolder != null) {
            StoragePresetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
            if (!containerScreenHolder2.getChestMenu().getCarried().isEmpty()) {
               NebulaChatLogger.processTextPrimary("Storage", "Put the item on your cursor down first.");
            } else {
               if (storagePageSpot == null) {
                  Iterable observableList = self.getUiState().getObservableList();
                  boolean flag;
                  if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
                     flag = true;
                  } else {
                     label103: {
                        for (Object item : observableList) {
                           StoragePageKey storagePageKey = (StoragePageKey)item;
                           if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey) == StorageSortAction.AUTO_SORT) {
                              flag = false;
                              break label103;
                           }
                        }

                        flag = true;
                     }
                  }

                  if (flag) {
                     NebulaChatLogger.processTextPrimary("Storage", "Mark pages as Auto Sort and save their layouts first.");
                     return;
                  }
               }

               PageKeyHolder pageKeyHolder2 = new PageKeyHolder(null, new StoragePresetsFeature.PageSpotHolder(storagePageSpot));
               if (storagePageSpot != null) {
                  label72: {
                     self.applyPageKeyHolderAlt(pageKeyHolder2, null);
                     List list = (List)self.getUiStatePrimary().getAlternateObservableMap().get(storagePageSpot.getKey());
                     if (list != null) {
                        PresetItemMatcher orNull = (PresetItemMatcher)CollectionsKt.getOrNull(list, storagePageSpot.getIndex());
                        if (orNull != null) {
                           ItemStack previewStack = orNull.getPreviewStack();
                           if (previewStack != null) {
                              ItemStack stack = previewStack;
                              str = PresetItemMatcher.COMPANION.extractCleanName(stack);
                              if (str != null) {
                                 break label72;
                              }
                           }
                        }
                     }

                     str = "its item";
                  }

                  String text = str;
                  if (pageKeyHolder2.getPageSpotHolder().isEnabled()) {
                     NebulaChatLogger.processTextPrimary("Storage", "No " + text + " in your inventory or storage.");
                     return;
                  }

                  if (!self.canHandlePageKeyHolder(pageKeyHolder2)) {
                     NebulaChatLogger.processTextPrimary("Storage", text + " can't be moved here.");
                     return;
                  }
               }

               self.applyPageKeyHolderSecondary(pageKeyHolder2);
               NebulaChatLogger.logText(
                  "Storage",
                  storagePageSpot == null ? "Putting items away" : "Bringing " + storagePageSpot.getKey().getDisplayName() + " slot " + storagePageSpot.getIndex() + " its item"
               );
               self.updateStateDeferred();
            }
         }
      }
   }

    static void applyContainerScreenHolder(StoragePresetsFeature self, StoragePresetsFeature.ContainerScreenHolder containerScreenHolder, long longVal) {
      if (self.isReadySecondary() && !self.isUiStateFallback() && containerScreenHolder.getChestMenu().getCarried().isEmpty() && longVal - StoragePresetsFeature.timestampSecondary >= 150L) {
         NamedStorageEntry namedStorageEntry;
         if (!self.getUiState().isStatePrimary()) {
            namedStorageEntry = StorageIndexProvider.INSTANCE;
         } else {
            StoragePageKey storagePageKey = (StoragePageKey)CollectionsKt.firstOrNull(self.getUiState().getItems());
            if (storagePageKey == null) {
               if (self.isUiStateTracked()) {
                  NebulaChatLogger.logText("Storage", "Read every page");
               }

               self.setUiStateTracked(false);
               return;
            }

            namedStorageEntry = storagePageKey;
         }

         NamedStorageEntry namedStorageEntry2 = namedStorageEntry;
         if (!Objects.equals(namedStorageEntry2, containerScreenHolder.getContext())) {
            self.applyContext(namedStorageEntry2, longVal);
         }
      }
   }
}
