package zip.nebula.client.feature.inventoryqol.pets;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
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
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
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
import zip.nebula.client.config.setting.SerializedKeybind;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.inventoryqol.presets.PetCacheStorage;

/** Extracted helper routines for {@link PetsFeature}. */
final class PetsTasks {
    private PetsTasks() {}

    static void applyContainerScreenHolder(PetsFeature self, PetsFeature.ContainerScreenHolder containerScreenHolder, PetsFeature.LabelHolderPrimary labelHolderPrimary, long longVal) {
      int idx = 0;
      switch (containerScreenHolder.getPetsOption()) {
         case PETS:
            self.canHandleContainerScreenHolder(containerScreenHolder, 7, longVal);
            break;
         case CHOOSER:
            if (labelHolderPrimary.isEnabled()) {
               return;
            }

            Object skyBlockPet = self.getUiState().resolveContextForLabel(labelHolderPrimary.getLabel());
            if (skyBlockPet == null) {
               self.updateStateExtra();
               return;
            }

            SkyBlockPet skyBlockPet2 = ((SkyBlockPet) skyBlockPet);
            List items2 = self.getUiState().getItems();
            int index = 0;
            int index2 = 0;
            Iterator it = items2.iterator();

            idx = -1;
            while (it.hasNext()) {

               Object obj = it.next();
               SkyBlockPet skyBlockPet3 = (SkyBlockPet)obj;
               if (Objects.equals(skyBlockPet3.getUniqueId(), labelHolderPrimary.getLabel())) {
                  idx = index2;
                  break;
               }

               index2++;
            }

            int index3 = RangesKt.coerceAtLeast(idx, 0);
            int index4 = index3 / 28 + 1;
            index = PetMenuParser.INSTANCE.gridIndexToSlot(index3 % 28);
            Object intVal;
            if (containerScreenHolder.getCount() == index4 && skyBlockPet2.matchesItemHeader(containerScreenHolder.getChestMenu().getContainer().getItem(index))) {
               intVal = index;
            } else {
               Iterable iterable = RangesKt.until(0, 28);
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
               Iterator it2 = iterable.iterator();

               while (it2.hasNext()) {
                  int index5 = ((IntIterator)it2).nextInt();
                  list.add(PetMenuParser.INSTANCE.gridIndexToSlot(index5));
               }

               Iterable iterable2 = (List)list;
               Iterator it3 = iterable2.iterator();

               skyBlockPet = null;
               while (it3.hasNext()) {
                     Object item2 = it3.next();
                     int index6 = ((Number)item2).intValue();
                     if (!skyBlockPet2.matchesItemHeader(containerScreenHolder.getChestMenu().getContainer().getItem(index6))) {
                        continue;
                     }

                     skyBlockPet = item2;
                     break;
                  }

               intVal = (skyBlockPet);
            }

            Integer intVal2 = ((Integer) intVal);
            if (intVal2 == null) {
               labelHolderPrimary.getSeenSet().add(containerScreenHolder.getCount());
               Integer intVal3 = index4;
               int index7 = intVal3.intValue();
               Object intVal4 = !labelHolderPrimary.getSeenSet().contains(index7) ? intVal3 : null;
               if (intVal4 == null) {
                  Iterable intRange = new IntRange(1, containerScreenHolder.getCountPrimary());

                  label86: {
                     for (Object item : intRange) {
                        int index8 = ((Number)item).intValue();
                        if (!labelHolderPrimary.getSeenSet().contains(index8)) {
                           skyBlockPet = item;
                           break label86;
                        }
                     }

                     skyBlockPet = null;
                  }

                  intVal4 = (skyBlockPet);
               }

               Integer intVal5 = ((Integer) intVal4);
               if (intVal5 == null) {
                  NebulaChatLogger.logText("Pets", skyBlockPet2.getName() + " is not in the chooser");
                  self.updateStateExtra();
                  return;
               }

               self.applyContainerScreenHolderExtra(containerScreenHolder, intVal5, longVal);
               return;
            }

            PetsFeature.processPetsFeature(self, containerScreenHolder, intVal2, 0, null, 8, null);
            labelHolderPrimary.setEnabled(true);
            NebulaChatLogger.logText("Pets", "Chose " + skyBlockPet2.getName() + " for share slot " + (labelHolderPrimary.getCount() + 1));
            break;
         case SHARE:
            if (!labelHolderPrimary.isEnabled()) {
               self.canHandleContainerScreenHolder(containerScreenHolder, 30 + labelHolderPrimary.getCount(), longVal);
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

    static void applyContainerScreenHolderAlt(PetsFeature self, PetsFeature.ContainerScreenHolder containerScreenHolder, PetsFeature.LabelHolder labelHolder, long longVal) {
      if (containerScreenHolder.getPetsOption() != PetsFeature.PetsOption.PETS) {
         self.applyContainerScreenHolderPrimary(containerScreenHolder, longVal);
      } else {
         Iterable iterable = RangesKt.until(0, 28);
         boolean flag = false;
         Iterator it = iterable.iterator();

         Object obj;
         while (true) {
            if (it.hasNext()) {
               Object item2 = it.next();
               int idx = ((Number)item2).intValue();
               obj = PetMenuParser.INSTANCE.parsePetItem(containerScreenHolder.getChestMenu().getContainer().getItem(PetMenuParser.INSTANCE.gridIndexToSlot(idx)));
               if (!Objects.equals(obj != null ? ((SkyBlockPet)obj).getUniqueId() : null, labelHolder.getLabel())) {
                  continue;
               }

               obj = item2;
               break;
            }

            obj = null;
            break;
         }

         Integer intVal = (Integer)obj;
         if (intVal == null) {
            label127: {
               labelHolder.getSeenSet().add(containerScreenHolder.getCount());
               obj = self.getUiState().resolveIndexForLabel(labelHolder.getLabel());
               if (obj != null) {
                  Integer intVal2 = (Integer)obj;
                  int index = intVal2.intValue();
                  obj = !labelHolder.getSeenSet().contains(index) ? intVal2 : null;
                  if (obj != null) {
                     break label127;
                  }
               }

               Iterable intRange = new IntRange(1, containerScreenHolder.getCountPrimary());

               label91: {
                  for (Object item : intRange) {
                     int index2 = ((Number)item).intValue();
                     if (!labelHolder.getSeenSet().contains(index2)) {
                        obj = item;
                        break label91;
                     }
                  }

                  obj = null;
               }

               obj = (Integer)obj;
            }

            Integer intVal3 = (Integer)obj;
            if (intVal3 == null) {
               NebulaChatLogger.logText("Pets", "Pet " + labelHolder.getLabel() + " is on no page");
               self.updateStateExtra();
            } else {
               self.applyContainerScreenHolderExtra(containerScreenHolder, intVal3, longVal);
            }
         } else {
            SkyBlockPet skyBlockPet = self.getUiState().resolveContextForLabel(labelHolder.getLabel());
            if (labelHolder.isEnabledPrimary()
               && PetMenuParser.INSTANCE.isPetActive(containerScreenHolder.getChestMenu().getContainer().getItem(PetMenuParser.INSTANCE.gridIndexToSlot(intVal)))) {
               String str;
               label104: {
                  PetsFeature.timestampHolder = null;
                  self.setUiStateAlt(null);
                  self.getUiState().applyLabel(labelHolder.getLabel());
                  if (skyBlockPet != null) {
                     str = skyBlockPet.getName();
                     if (str != null) {
                        break label104;
                     }
                  }

                  str = labelHolder.getLabel();
               }

               NebulaChatLogger.logText("Pets", str + " is out already");
               self.applyContainerScreenHolderSecondary(null);
            } else {
               self.applyContainerScreenHolder(containerScreenHolder, PetMenuParser.INSTANCE.gridIndexToSlot(intVal), labelHolder.getCount(), labelHolder.getContainerInput());
               PetsFeature.timestampHolder = null;
               if (labelHolder.isEnabled() && skyBlockPet != null) {
                  flag = Objects.equals(self.getUiState().getUiStateSecondary(), labelHolder.getLabel());
                  PetsFeature.dataHolder = new PetsFeature.DataHolder(skyBlockPet, flag, longVal);
                  NebulaChatLogger.logText("Pets", (flag ? "Despawn" : "Summon") + " click sent for " + skyBlockPet.getName());
                  self.applyContainerScreenHolderSecondary(containerScreenHolder);
               } else {
                  self.setUiStateAlt(null);
                  if (PetsFeature.enabledPrimary) {
                     self.applyContainerScreenHolderSecondary(containerScreenHolder);
                  }
               }
            }
         }
      }
   }

    static boolean canHandleKeyEvent(PetsFeature self, KeyEvent keyEvent) {
      Key key = InputConstants.getKey(keyEvent);
      String uiStateNext2 = self.getUiStateNext();
      if (uiStateNext2 != null) {
         if (KeybindDisplayFormatter.INSTANCE.resolveCount(key) != 0) {
            return true;
         } else {
            PetsFeature.INSTANCE.applyLabel(uiStateNext2, keyEvent.isEscape() ? null : new Keybind(key, keyEvent.modifiers()));
            PetsFeature.INSTANCE.setUiStateNext(null);
            return true;
         }
      } else if (self.getVanillaKey().isKey(key, keyEvent.modifiers())) {
         self.setUiStatePending(!self.isUiStatePending());
         self.setUiStateActive(null);
         self.clearFocusState();
         return true;
      } else if (keyEvent.isEscape() && self.getUiStateActive() != null) {
         self.setUiStateActive(null);
         return true;
      } else if (!keyEvent.isEscape() && !MinecraftAccessor.getInstance().options.keyInventory.matches(keyEvent)) {
         if (PetsFeature.seenSet.contains(key)) {
            Iterable uiStateSecondary2 = self.getUiStateSecondary();
            boolean flag;
            if (uiStateSecondary2 instanceof Collection && ((Collection)uiStateSecondary2).isEmpty()) {
               flag = false;
            } else {
               Iterator it = uiStateSecondary2.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Pair pair = (Pair)obj;
                  if (Objects.equals(((Keybind)pair.getSecond()).getKey(), key)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         } else {
            Iterable uiStateSecondary3 = self.getUiStateSecondary();
            Iterator it2 = uiStateSecondary3.iterator();

            Object item;
            item = null;
            while (it2.hasNext()) {
                  Object item2 = it2.next();
                  Pair pair2 = (Pair)item2;
                  if (!((Keybind)pair2.getSecond()).isKey(key, keyEvent.modifiers())) {
                     continue;
                  }

                  item = (Pair)item2;
                  break;
               }

            if (item != null) {
               String first = (String)((Pair)item).getFirst();
               if (first != null) {
                  uiStateNext2 = first;
                  self.applyLabelPrimary(uiStateNext2);
                  return true;
               }
            }

            return false;
         }
      } else if (!(PetsFeature.timestampHolder instanceof PetsFeature.LabelHolder)) {
         return false;
      } else {
         PetsFeature.enabledPrimary = true;
         return true;
      }
   }

    static void applyContainerScreenHolderPrimary(PetsFeature self, PetsFeature.ContainerScreenHolder containerScreenHolder) {
      if (containerScreenHolder.getChestMenu().getCarried().isEmpty()) {
         long nowMs = System.currentTimeMillis();
         PetsFeature.TimestampHolder timestampHolder2 = PetsFeature.timestampHolder;
         switch ((Object) (timestampHolder2)) {
            case null -> {
      self.applyContainerScreenHolder(containerScreenHolder, nowMs);
            }
            case zip.nebula.client.feature.inventoryqol.pets.PetsFeature.LabelHolder _ -> {
      self.applyContainerScreenHolderAlt(containerScreenHolder, (PetsFeature.LabelHolder)timestampHolder2, nowMs);
            }
            case zip.nebula.client.feature.inventoryqol.pets.PetsFeature.CountHolder _ -> {
      if (containerScreenHolder.getPetsOption() != PetsFeature.PetsOption.PETS) {
                  self.applyContainerScreenHolderPrimary(containerScreenHolder, nowMs);
                  return;
               }
      PetsFeature.processPetsFeature(self, containerScreenHolder, ((PetsFeature.CountHolder)timestampHolder2).getCount(), ((PetsFeature.CountHolder)timestampHolder2).getCountPrimary(), null, 8, null);
      self.updateStateSecondary();
            }
            case zip.nebula.client.feature.inventoryqol.pets.PetsFeature.LabelHolderPrimary _ -> {
      self.applyContainerScreenHolder(containerScreenHolder, (PetsFeature.LabelHolderPrimary)timestampHolder2, nowMs);
            }
            case zip.nebula.client.feature.inventoryqol.pets.PetsFeature.CountHolderPrimary _ -> {
      switch (containerScreenHolder.getPetsOption()) {
                  case PETS:
                     self.canHandleContainerScreenHolder(containerScreenHolder, 7, nowMs);
                     return;
                  case CHOOSER:
                     self.applyContainerScreenHolderPrimary(containerScreenHolder, nowMs);
                     return;
                  case SHARE:
                     PetsFeature.processPetsFeature(self, containerScreenHolder, 30 + ((PetsFeature.CountHolderPrimary)timestampHolder2).getCount(), 1, null, 8, null);
                     List uiStateFallback2 = self.getUiState().getUiStateFallback();
                     if (uiStateFallback2 != null) {
                        List list = uiStateFallback2;
                        PetCacheModel uiState2 = PetsFeature.INSTANCE.getUiState();
                        Iterable iterable = list;
                        PetCacheModel petCacheModel = uiState2;
                        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                        int idx = 0;

                        for (Object item : iterable) {
                           int index = idx++;
                           if (index < 0) {
                              CollectionsKt.throwIndexOverflow();
                           }

                           PetCacheStatus petCacheStatus = (PetCacheStatus)item;
                           list2.add(
                              index == ((PetsFeature.CountHolderPrimary)timestampHolder2).getCount()
                                 ? new PetCacheStatus(petCacheStatus.isEnabled(), petCacheStatus.getLabel(), null)
                                 : petCacheStatus
                           );
                        }

                        petCacheModel.applyItems((List)list2);
                     }

                     NebulaChatLogger.logText("Pets", "Share slot " + (((PetsFeature.CountHolderPrimary)timestampHolder2).getCount() + 1) + " cleared");
                     self.updateStateSecondary();
                     return;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }
            default -> {
      throw new NoWhenBranchMatchedException();
            }
         }
      }
   }
}
