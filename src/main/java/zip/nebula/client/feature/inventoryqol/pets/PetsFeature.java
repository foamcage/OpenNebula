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
public final class PetsFeature extends ContainerComposeOverlay implements FeatureBase {
   public static final PetsFeature INSTANCE = new PetsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(PetsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(PetsFeature.class, "notify", "getNotify()Z", 0),
         new PropertyReference1Impl(
            PetsFeature.class, "vanillaKey", "getVanillaKey()Lzip/nebula/client/config/setting/Keybind;", 0
         )
      };
   public static final SettingCategory petsCategory = ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Pets", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Custom Pets",
      "Shows all your pets in place of the Pets menu, with Exp Sharing next to them.",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> PetsFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final ToggleSetting notifySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Summon Notification",
      "Shows a notification once Hypixel has summoned or despawned the pet you clicked.",
      ((kotlin.jvm.functions.Function0) PetsFeature::isInactive),
      null,
      16,
      null
   );
   public static final KeybindSetting vanillaKeySetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      Type.KEYSYM.getOrCreate(342),
      "Vanilla Pets Key",
      "Switches the open pet menu between the panel and Hypixel's menu.",
      null,
      ((kotlin.jvm.functions.Function0) PetsFeature::isInactiveSecondary),
      null,
      40,
      null
   );
   public static final Regex MATCH_PATTERN = new Regex("^Autopet equipped your \\[Lvl (\\d+)] (.+?)(?: \u2726)?! VIEW RULE");
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^You summoned your (?:\\[Lvl (\\d+)] )?(.+?)(?: \u2726)?!$");
   public static final Regex MATCH_PATTERN_SECONDARY = new Regex("^You despawned your (?:\\[Lvl \\d+] )?(.+?)(?: \u2726)?!$");
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(new PetCacheModel());
   public static String LABEL = "";
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(PetCacheStorage.INSTANCE.getPetPrefs());
   public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(INSTANCE.resolveItemsForPetPrefs(INSTANCE.getUiStatePrimary()));
   public static final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf("");
   public static final MutableState uiStateExtra = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateAux = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateNext = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateAlt = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateActive = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStateCached = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStatePending = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateCurrent = ComposeStateUtils.mutableStateOf(null);
   public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
   public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState countStatePrimary = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState countStateSecondary = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableState uiStateInitial = ComposeStateUtils.mutableStateOf(false);
   public static boolean enabled;
   public static int count;
   public static int countPrimary;
   public static PetsFeature.TimestampHolder timestampHolder;
   public static PetsFeature.DataHolder dataHolder;
   public static boolean enabledPrimary;
   public static final MutableState uiStateFinal = ComposeStateUtils.mutableStateOf(false);
   public static int countSecondary = -1;
   public static long lastTimestampMs;
   public static Screen screen;
   public static long timestamp;
   public static Screen screenPrimary;
   public static List items = CollectionsKt.emptyList();
   public static final HashSet seenSet = new HashSet();
   public static final MutableState uiStateLocal = ComposeStateUtils.mutableStateOf(false);
   public static boolean enabledSecondary;
   public static Screen screenSecondary;
   public static PetsFeature.PetsOption petsOption;
   public static boolean enabledFallback;
   public static final List itemsPrimary;

   void setUiStateCached(Integer intVal) {
      MutableState state = uiStateCached;
      state.setValue(intVal);
   }

   @Override
   public boolean shouldHideSlotItem(ItemStack stack) {
      return !stack.isEmpty() && SkyBlockItemUtils.resolveText(stack).length() == 0;
   }

   void updateState() {
      enabled = true;
      int countStatePrimary2 = this.getCountStatePrimary();
      this.setCountStatePrimary(countStatePrimary2 + 1);
      this.setUiStatePending(false);
      this.setUiStateExtra(false);
      this.setUiStateAux(null);
      this.setUiStateNext(null);
      this.setUiStateActive(null);
      this.setUiStateFallback("");
      enabledPrimary = false;
      this.setUiStateFinal(false);
      screenPrimary = null;
      this.updateStateFallback();
   }

   void applyContainerScreenHolder(PetsFeature.ContainerScreenHolder containerScreenHolder) {
      switch (containerScreenHolder.getPetsOption()) {
         case PETS:
            this.setUiStateCurrent(PetMenuParser.INSTANCE.readGoBackTarget(containerScreenHolder.getChestMenu()));
            Iterator it = itemsPrimary.iterator();

            while (it.hasNext()) {
               int idx = ((Number)it.next()).intValue();
               ItemStack itemStack = containerScreenHolder.getChestMenu().getContainer().getItem(idx);
               if (!itemStack.isEmpty() && !StringsKt.isBlank(itemStack.getHoverName().getString())) {
                  ItemStack stack = (ItemStack)snapshotStateMap.get(idx);
                  if (stack == null) {
                     stack = ItemStack.EMPTY;
                  }

                  if (!ItemStack.matches(itemStack, stack)) {
                     snapshotStateMap.put(idx, itemStack.copy());
                  }
               } else {
                  snapshotStateMap.remove(idx);
               }
            }

            this.getUiState().applyCount(containerScreenHolder.getCount(), containerScreenHolder.getCountPrimary(), PetMenuParser.INSTANCE.parsePetGrid(containerScreenHolder.getChestMenu()));
         case CHOOSER:
            break;
         case SHARE:
            this.setUiStateFinal(true);
            this.getUiState().applyItems(PetMenuParser.INSTANCE.parseExpShareSlots(containerScreenHolder.getChestMenu()));
            this.getUiState().setUiStatePrimary(true);
            PetsFeature.TimestampHolder timestampHolder2 = timestampHolder;
            PetsFeature.LabelHolderPrimary labelHolderPrimary = timestampHolder2 instanceof PetsFeature.LabelHolderPrimary ? (PetsFeature.LabelHolderPrimary)timestampHolder2 : null;
            if (labelHolderPrimary != null && labelHolderPrimary.isEnabled()) {
               NebulaChatLogger.logText("Pets", "Share slot " + (labelHolderPrimary.getCount() + 1) + " set");
               this.updateStateSecondary();
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   List resolveItemsForPetPrefs(PetPrefs petPrefs) {
      Map keys = petPrefs.getKeys();
      Collection list = new ArrayList(keys.size());

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(keys.entrySet()))) {
         String key = (String)entry.getKey();
         SerializedKeybind value = (SerializedKeybind)entry.getValue();
         list.add(TuplesKt.to(key, value.getEntry()));
      }

      Iterable iterable = (List)list;
      list = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         if (!((Keybind)pair.getSecond()).isState()) {
            list.add(item);
         }
      }

      Iterable iterable2 = (List)list;
      return CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = Integer.bitCount(((Keybind)cmpPair.getSecond()).getModifiers());
         cmpPair = (Pair)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, Integer.bitCount(((Keybind)cmpPair.getSecond()).getModifiers()));
      }));
   }

   public final void applyLabel(String str) {
      Integer uiStateActive2 = this.getUiStateActive();
      if (uiStateActive2 != null) {
         int idx = uiStateActive2;
         this.setUiStateActive(null);
         if (timestampHolder == null) {
            this.setUiStateCached(idx);
            this.applyTimestampHolder(new PetsFeature.LabelHolderPrimary(idx, str, System.currentTimeMillis()));
         }
      }
   }

   public final boolean isReady() {
      return this.getUiState().isUiState() && !this.isUiStateLocal() && (!this.getUiState().isReady() || !this.getUiState().isUiStatePrimary());
   }

   public final boolean isReadyPrimary() {
      return this.isUiStateLocal()
         || !this.getUiState().isUiState() && (!this.getUiState().isReady() || this.getUiState().getUiStateFallback() == null && !this.isUiStateFinal());
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (enabled && (packet instanceof ClientboundContainerSetContentPacket || packet instanceof ClientboundContainerSetSlotPacket)) {
         this.updateStateAux();
      }
   }

   public final SnapshotStateMap getSnapshotStateMap() {
      return snapshotStateMap;
   }

   void setUiStateInitial(boolean flag) {
      MutableState state = uiStateInitial;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   void applyContainerScreenHolderPrimary(PetsFeature.ContainerScreenHolder containerScreenHolder) {
        PetsTasks.applyContainerScreenHolderPrimary(this, containerScreenHolder);
    }

   public final String getUiStateNext() {
      State state = uiStateNext;
      return (String)state.getValue();
   }

   void applyContainerScreenHolder(PetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int offset, ContainerInput containerInput) {
      ChestMenu chestMenu = containerScreenHolder.getChestMenu();
      Iterable slots = chestMenu.slots;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(slots, 10));

      for (Object item : slots) {
         Slot slot = (Slot)item;
         list.add(slot.getItem().copy());
      }

      List list2 = (List)list;
      ItemStack stack = chestMenu.getCarried().copy();
      MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
      if (gameMode != null) {
         int containerId = chestMenu.containerId;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return;
         }

         gameMode.handleContainerInput(containerId, idx, offset, containerInput, player);
      }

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

   void setUiStateActive(Integer intVal) {
      MutableState state = uiStateActive;
      state.setValue(intVal);
   }

   public static void processPetsFeature(PetsFeature petsFeature, PetsFeature.ContainerScreenHolder containerScreenHolder, int idx, int index, ContainerInput containerInput, int offset, Object obj) {
      if ((offset & 8) != 0) {
         containerInput = ContainerInput.PICKUP;
      }

      petsFeature.applyContainerScreenHolder(containerScreenHolder, idx, index, containerInput);
   }

   public final void updateStatePrimary() {
      processPetsFeature(this, 48, false, 2, null);
   }

   void updateStateSecondary() {
      timestampHolder = null;
      this.setUiStateCached(null);
      if (dataHolder == null) {
         this.setUiStateAlt(null);
      }

      if (enabledPrimary) {
         this.applyContainerScreenHolderSecondary(null);
      }
   }

   void setCountState(int idx) {
      MutableIntState intState = countState;
      intState.setIntValue(idx);
   }

   public static final Unit onEnabled(boolean flag) {
      if (!flag) {
         INSTANCE.updateStateNext();
      }

      return Unit.INSTANCE;
   }

   void setUiStateAux(String str) {
      MutableState state = uiStateAux;
      state.setValue(str);
   }

   public final int getCountStatePrimary() {
      IntState intState = countStatePrimary;
      return intState.getIntValue();
   }

   public final void applyLabelPrimary(String str) {
      PetsFeature.TimestampHolder timestampHolder2 = timestampHolder;
      if (!Objects.equals(
            timestampHolder2 instanceof PetsFeature.LabelHolder
               ? (timestampHolder2 instanceof PetsFeature.LabelHolder ? (PetsFeature.LabelHolder)timestampHolder2 : null).getLabel()
               : null,
            str
         )
         && !(timestampHolder instanceof PetsFeature.LabelHolderPrimary)
         && !(timestampHolder instanceof PetsFeature.CountHolderPrimary)) {
         this.setUiStateAlt(str);
         this.applyTimestampHolder(new PetsFeature.LabelHolder(str, 0, ContainerInput.PICKUP, true, System.currentTimeMillis()));
      }
   }

   @Subscribe
   public final void onPostAlt(MinecraftTickEvent.Post post) {
      int idx = count;
      count = idx + 1;
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      if (this.isReadyFallback() && screen2 != null && this.canHandleScreen(screen2)) {
         countPrimary = count;
         if (!enabled) {
            this.updateState();
         }

         this.updateStateAux();
      } else if (enabled && count - countPrimary > 3) {
         this.updateStateNext();
      }

      long nowMs = System.currentTimeMillis();
      if (timestampHolder != null) {
         PetsFeature.TimestampHolder timestampHolder2 = timestampHolder;
         if (nowMs - timestampHolder2.getEntryTimestamp() > 6000L) {
            NebulaChatLogger.logText(
               "Pets", "Gave up on " + Reflection.getOrCreateKotlinClass(timestampHolder2.getClass()).getSimpleName() + ", the menus didn't get there"
            );
            INSTANCE.updateStateExtra();
         }
      }

      if (dataHolder != null) {
         PetsFeature.DataHolder dataHolder2 = dataHolder;
         if (nowMs - dataHolder2.getTimestamp() > 5000L) {
            dataHolder = null;
            if (Objects.equals(INSTANCE.getUiStateAlt(), dataHolder2.getContext().getUniqueId()) && timestampHolder == null) {
               INSTANCE.setUiStateAlt(null);
            }
         }
      }
   }

   void setUiStateSecondary(List list) {
      MutableState state = uiStateSecondary;
      state.setValue(list);
   }

   void applyContainerScreenHolder(PetsFeature.ContainerScreenHolder containerScreenHolder, PetsFeature.LabelHolderPrimary labelHolderPrimary, long longVal) {
        PetsTasks.applyContainerScreenHolder(this, containerScreenHolder, labelHolderPrimary, longVal);
    }

   void applyLabel(String str, Integer intVal, Integer intVal2) {
      this.updateStateFallback();
      Iterable items2 = this.getUiState().getItems();
      Collection list = new ArrayList();

      for (Object item : items2) {
         boolean flag;
         label67: {
            label77: {
               SkyBlockPet skyBlockPet = (SkyBlockPet)item;
               if (Objects.equals(skyBlockPet.getName(), str) && (intVal == null || skyBlockPet.getLevel() == intVal)) {
                  if (intVal2 == null) {
                     break label77;
                  }

                  Integer nameColor = skyBlockPet.getNameColor();
                  int idx = intVal2;
                  if (nameColor != null && nameColor == idx) {
                     break label77;
                  }
               }

               flag = false;
               break label67;
            }

            flag = true;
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
            SkyBlockPet skyBlockPet2 = (SkyBlockPet)item2;
            if (!Objects.equals(skyBlockPet2.getUniqueId(), INSTANCE.getUiState().getUiStateSecondary())) {
               continue;
            }

            obj = item2;
            break;
         }

      obj = (SkyBlockPet)obj;
      if ((SkyBlockPet)obj == null) {
         obj = (SkyBlockPet)CollectionsKt.firstOrNull(list2);
      }

      SkyBlockPet skyBlockPet3 = (SkyBlockPet)obj;
      this.getUiState().applyLabel(skyBlockPet3 != null ? skyBlockPet3.getUniqueId() : null);
   }

   void setUiStateExtra(boolean flag) {
      MutableState state = uiStateExtra;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final boolean canHandleLabel(String str) {
      if (!this.isReadyFallback()) {
         return false;
      } else {
         this.updateStateFallback();
         if (Objects.equals(this.getUiState().getUiStateSecondary(), str)) {
            return true;
         } else if (timestampHolder != null) {
            return true;
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
               return false;
            } else {
               LocalPlayer player2 = player;
               this.setUiStateAlt(str);
               timestampHolder = new PetsFeature.LabelHolder(str, 0, ContainerInput.PICKUP, true, System.currentTimeMillis(), true);
               player2.connection.sendCommand("pets");
               return true;
            }
         }
      }
   }

   public final List getItems() {
      this.updateStateFallback();
      return this.getUiState().getItems();
   }

   public final PetPrefs getUiStatePrimary() {
      State state = uiStatePrimary;
      return (PetPrefs)state.getValue();
   }

   public final int getCountStateSecondary() {
      IntState intState = countStateSecondary;
      return intState.getIntValue();
   }

   public final boolean isReadySecondary() {
      return timestampHolder instanceof PetsFeature.LabelHolder;
   }

   public final boolean isUiStateExtra() {
      State state = uiStateExtra;
      return (Boolean)state.getValue();
   }

   void applyTimestampHolder(PetsFeature.TimestampHolder timestampHolder2) {
      if (this.isReadyFallback()) {
         this.setUiStateLocal(false);
         timestampHolder = timestampHolder2;
         this.updateStateAux();
      }
   }

   boolean canHandleScreen(Screen screen2) {
      PetsFeature.PetsOption petsOption2 = this.resolvePetsOptionForScreen(screen2);
      if (petsOption2 == null) {
         return false;
      } else {
         PetsFeature.PetsOption petsOption3 = petsOption2;
         return petsOption3 == PetsFeature.PetsOption.PETS || enabled;
      }
   }

   void setCountStateSecondary(int idx) {
      MutableIntState intState = countStateSecondary;
      intState.setIntValue(idx);
   }

   public final void applyLabelSecondary(String str) {
      this.setUiStateNext(Objects.equals(this.getUiStateNext(), str) ? null : str);
      this.requestFocusRefresh();
   }

   void setUiStateLocal(boolean flag) {
      MutableState state = uiStateLocal;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void applyCount(int idx) {
      if (timestampHolder == null) {
         SkyBlockPet skyBlockPet;
         label19: {
            List uiStateFallback2 = this.getUiState().getUiStateFallback();
            if (uiStateFallback2 != null) {
               PetCacheStatus orNull = (PetCacheStatus)CollectionsKt.getOrNull(uiStateFallback2, idx);
               if (orNull != null) {
                  skyBlockPet = orNull.getContext();
                  break label19;
               }
            }

            skyBlockPet = null;
         }

         if (skyBlockPet != null) {
            this.setUiStateActive(null);
            this.setUiStateCached(idx);
            this.applyTimestampHolder(new PetsFeature.CountHolderPrimary(idx, System.currentTimeMillis()));
            return;
         }
      }
   }

   public final String getUiStateAux() {
      State state = uiStateAux;
      return (String)state.getValue();
   }

   void setUiStateAlt(String str) {
      MutableState state = uiStateAlt;
      state.setValue(str);
   }

   @Override
   public boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen) {
      return this.isReadyFallback() && !this.isUiStatePending() && this.canHandleScreen(abstractContainerScreen);
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1708105862);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         PetsOverlayView.renderSection(composer2, 0);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsFeature.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public final String getUiStateFallback() {
      State state = uiStateFallback;
      return (String)state.getValue();
   }

   @Override
   public boolean onKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
      if (keyEvent.key() == 70 && keyEvent.hasControlDown() && !this.isUiStateExtra()) {
         int countState2 = this.getCountState();
         this.setCountState(countState2 + 1);
         return true;
      } else {
         return this.canHandleKeyEvent(keyEvent);
      }
   }

   void applyContainerScreenHolder(PetsFeature.ContainerScreenHolder containerScreenHolder, long longVal) {
      if (!this.isUiStatePending() && !enabledPrimary && this.isReadyFallback()) {
         switch (containerScreenHolder.getPetsOption()) {
            case PETS:
               if (!this.isReadyPrimary()) {
                  return;
               }

               Iterable intRange = new IntRange(1, containerScreenHolder.getCountPrimary());
               boolean flag = false;
               Iterator it = intRange.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {
                     Object item = it.next();
                     int idx = ((Number)item).intValue();
                     if (INSTANCE.getUiState().getStateList().contains(idx)) {
                        continue;
                     }

                     obj = item;
                     break;
                  }

               Integer intVal = (Integer)obj;
               if (intVal != null) {
                  this.applyContainerScreenHolderExtra(containerScreenHolder, intVal, longVal);
                  return;
               }

               if (!this.isUiStateFinal() && (this.isUiStateLocal() || this.getUiState().getUiStateFallback() == null)) {
                  if (this.canHandleContainerScreenHolder(containerScreenHolder, 7, longVal)) {
                     this.setUiStateFinal(true);
                     NebulaChatLogger.logText("Pets", "Reading Exp Sharing");
                  }

                  return;
               }

               this.setUiStateLocal(false);
               break;
            case CHOOSER:
            case SHARE:
               this.applyContainerScreenHolderPrimary(containerScreenHolder, longVal);
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public final String transformLabel(String str) {
      Iterable uiStateSecondary2 = this.getUiStateSecondary();
      Iterator it = uiStateSecondary2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Pair pair = (Pair)item;
            if (!Objects.equals(pair.getFirst(), str)) {
               continue;
            }

            obj = (Pair)item;
            break;
         }

      if (obj != null) {
         Keybind second = (Keybind)((Pair)obj).getSecond();
         if (second != null) {
            return second.getText();
         }
      }

      return null;
   }

   @Override
   public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
      return this.isReadyFallback() && this.canHandleScreen(abstractContainerScreen);
   }

   List getUiStateSecondary() {
      State state = uiStateSecondary;
      return (List)state.getValue();
   }

   boolean getNotify() {
      return (Boolean)notifySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   void setUiState(PetCacheModel petCacheModel) {
      MutableState state = uiState;
      state.setValue(petCacheModel);
   }

   void setUiStatePrimary(PetPrefs petPrefs) {
      MutableState state = uiStatePrimary;
      state.setValue(petPrefs);
   }

   void updateStateFallback() {
      String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      if (extended_text.length() != 0 && !Objects.equals(extended_text, LABEL) && MinecraftAccessor.getPlayer() != null) {
         PetCacheStorage.INSTANCE.applyLabel(LABEL, this.getUiState());
         LABEL = extended_text;
         this.setUiState(PetCacheStorage.INSTANCE.resolvePetCacheModelForLabel(extended_text));
         enabledSecondary = !this.getUiState().isUiState();
         screenPrimary = null;
      }
   }


   public static void processPetsFeature(PetsFeature petsFeature, int idx, boolean flag, int index, Object obj) {
      if ((index & 2) != 0) {
         flag = false;
      }

      petsFeature.applyCount(idx, flag);
   }

   void setUiStateCurrent(String str) {
      MutableState state = uiStateCurrent;
      state.setValue(str);
   }

   @Subscribe
   public final void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) {
      if (this.isUiStatePending() && this.isVisibleForScreen(containerKeyEvent.getScreen()) && this.canHandleKeyEvent(containerKeyEvent.getInput())) {
         containerKeyEvent.cancel();
      }
   }

   @Subscribe
   public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      Screen screen2 = screenOpenEvent.getScreen();
      if (screen2 != null && !this.canHandleScreen(screen2)) {
         this.updateStateNext();
      }

      this.clearFocusState();
   }

   public final String getUiStateAlt() {
      State state = uiStateAlt;
      return (String)state.getValue();
   }

   public final SkyBlockPet resolveContextForLabel(String str) {
      this.updateStateFallback();
      return this.getUiState().resolveContextForLabel(str);
   }

   PetsFeature.PetsOption resolvePetsOptionForScreen(Screen screen2) {
      if (screen2 != screenSecondary) {
         String str;
         label55: {
            screenSecondary = screen2;
            if (screen2 instanceof ContainerScreen) {
               Component title = (screen2 instanceof ContainerScreen ? (ContainerScreen)screen2 : null).getTitle();
               if (title != null) {
                  str = title.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     break label55;
                  }
               }
            }

            str = null;
         }

         String text = str;
         petsOption = text == null
            ? null
            : (
               PetMenuParser.INSTANCE.parsePetsMenuPage(text) != null
                  ? PetsFeature.PetsOption.PETS
                  : (
                     Objects.equals(text, "Exp Sharing")
                        ? PetsFeature.PetsOption.SHARE
                        : (PetMenuParser.INSTANCE.parseChoosePetMenuPage(text) != null ? PetsFeature.PetsOption.CHOOSER : null)
                  )
            );
         enabledFallback = false;
      }

      if (petsOption == PetsFeature.PetsOption.PETS && !enabledFallback) {
         ChestMenu menu = (ChestMenu)((ContainerScreen)screen2).getMenu();
         if (PetMenuParser.INSTANCE.isPetFilterMenu(menu)) {
            petsOption = null;
         } else {
            enabledFallback = PetMenuParser.INSTANCE.isLastSlotPopulated(menu);
         }
      }

      return petsOption;
   }

   boolean isUiStateLocal() {
      State state = uiStateLocal;
      return (Boolean)state.getValue();
   }

   boolean canHandleKeyEvent(KeyEvent keyEvent) {
        return PetsTasks.canHandleKeyEvent(this, keyEvent);
    }


   void applyContainerScreenHolderPrimary(PetsFeature.ContainerScreenHolder containerScreenHolder, long longVal) {
      if (PetMenuParser.INSTANCE.readGoBackTarget(containerScreenHolder.getChestMenu()) == null) {
         NebulaChatLogger.logText("Pets", "No Go Back in " + containerScreenHolder.getPetsOption());
      } else {
         this.canHandleContainerScreenHolder(containerScreenHolder, 48, longVal);
      }
   }



   public static final String getLABEL() {
      return LABEL;
   }

   public final int getCountState() {
      IntState intState = countState;
      return intState.getIntValue();
   }

   boolean canHandleContainerScreenHolder(PetsFeature.ContainerScreenHolder containerScreenHolder, int idx, long longVal) {
      if (screen == containerScreenHolder.getContainerScreen() && longVal - timestamp < 1000L) {
         return false;
      } else {
         processPetsFeature(this, containerScreenHolder, idx, 0, null, 8, null);
         screen = containerScreenHolder.getContainerScreen();
         timestamp = longVal;
         return true;
      }
   }

   public static final Unit composeContent(PetsFeature petsFeature, int idx, Composer composer, int changed) {
      petsFeature.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   public final void setUiStateFallback(String str) {
      MutableState state = uiStateFallback;
      state.setValue(str);
   }

   public final String getUiStateCurrent() {
      State state = uiStateCurrent;
      return (String)state.getValue();
   }

   PetsFeature.ContainerScreenHolder getContainerScreenHolder() {
      Screen screen2 = MinecraftAccessor.getInstance().gui.screen();
      if (!(screen2 instanceof ContainerScreen)) {
         return null;
      } else {
         ContainerScreen containerScreen = (screen2 instanceof ContainerScreen ? (ContainerScreen)screen2 : null);
         if (!this.canHandleScreen(containerScreen)) {
            return null;
         } else {
            String str = NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString());
            PetsFeature.PetsOption petsOption2 = this.resolvePetsOptionForScreen(containerScreen);
            if (petsOption2 == null) {
               return null;
            } else {
               PetsFeature.PetsOption petsOption3 = petsOption2;

               Pair pair = switch (petsOption3) {
                  case PETS -> PetMenuParser.INSTANCE.parsePetsMenuPage(str);
                  case CHOOSER -> PetMenuParser.INSTANCE.parseChoosePetMenuPage(str);
                  case SHARE -> TuplesKt.to(1, 1);
                  default -> throw new NoWhenBranchMatchedException();
               };
               if (pair == null) {
                  return null;
               } else {
                  Pair pair2 = pair;
                  int idx = ((Number)pair2.component1()).intValue();
                  int index = ((Number)pair2.component2()).intValue();
                  return new PetsFeature.ContainerScreenHolder(containerScreen, (ChestMenu)containerScreen.getMenu(), petsOption3, idx, index);
               }
            }
         }
      }
   }

   public final String getLabel() {
      return this.getVanillaKey().getText();
   }

   public final Integer getUiStateCached() {
      State state = uiStateCached;
      return (Integer)state.getValue();
   }

   boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   void applyLabel(String str, Keybind keybind) {
      Map keys = this.getUiStatePrimary().getKeys();
      Map map = new LinkedHashMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(keys.entrySet()))) {
         String key = (String)entry.getKey();
         SerializedKeybind value = (SerializedKeybind)entry.getValue();
         if (!Objects.equals(key, str) && (keybind == null || !value.getEntry().isKeybind(keybind))) {
            map.put(entry.getKey(), entry.getValue());
         }
      }

      this.applyPetPrefs(
         PetPrefs.copyWithDefaults(
            this.getUiStatePrimary(), keybind == null ? map : MapsKt.plus(map, TuplesKt.to(str, new SerializedKeybind(keybind.getKeybind()))), null, 2, null
         )
      );
   }

   Keybind getVanillaKey() {
      return (Keybind)vanillaKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   void applyContainerScreenHolderSecondary(PetsFeature.ContainerScreenHolder containerScreenHolder) {
      enabledPrimary = false;
      if (containerScreenHolder != null && dataHolder != null) {
         countSecondary = containerScreenHolder.getChestMenu().containerId;
         lastTimestampMs = System.currentTimeMillis();
      }

      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         player.closeContainer();
      }
   }

   boolean isReadyFallback() {
      return this.getEnabled() && !this.hasRequiredRole() && !PetSwapperTask.INSTANCE.isRunning();
   }

   public final Integer getUiStateActive() {
      State state = uiStateActive;
      return (Integer)state.getValue();
   }

   public final PetCacheModel getUiState() {
      State state = uiState;
      return (PetCacheModel)state.getValue();
   }

   void applyPetPrefs(PetPrefs petPrefs) {
      this.setUiStatePrimary(petPrefs);
      this.setUiStateSecondary(this.resolveItemsForPetPrefs(petPrefs));
      PetCacheStorage.INSTANCE.applyPetPrefs(petPrefs);
   }

   void setCountStatePrimary(int idx) {
      MutableIntState intState = countStatePrimary;
      intState.setIntValue(idx);
   }

   void applyContainerScreenHolderAlt(PetsFeature.ContainerScreenHolder containerScreenHolder, PetsFeature.LabelHolder labelHolder, long longVal) {
        PetsTasks.applyContainerScreenHolderAlt(this, containerScreenHolder, labelHolder, longVal);
    }

   void updateStateExtra() {
      String str;
      label19: {
         timestampHolder = null;
         this.setUiStateCached(null);
         if (dataHolder != null) {
            SkyBlockPet context = dataHolder.getContext();
            if (context != null) {
               str = context.getUniqueId();
               break label19;
            }
         }

         str = null;
      }

      this.setUiStateAlt(str);
      if (enabledPrimary) {
         this.applyContainerScreenHolderSecondary(null);
      }
   }


   public final void applyLabelAlt(String str, boolean flag) {
      if (timestampHolder == null) {
         boolean matched = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0;
         if (!flag && !matched) {
            this.applyLabelPrimary(str);
         } else {
            this.setUiStateAlt(str);
            this.applyTimestampHolder(
               new PetsFeature.LabelHolder(str, flag ? 1 : 0, matched ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP, false, System.currentTimeMillis())
            );
         }
      }
   }

   public final boolean isUiStatePending() {
      State state = uiStatePending;
      return (Boolean)state.getValue();
   }

   public final void applyEnabled(boolean flag) {
      EnumEntries entries = PetSortMode.getEntries();
      int idx = flag ? entries.size() - 1 : 1;
      this.applyPetPrefs(
         PetPrefs.copyWithDefaults(
            this.getUiStatePrimary(), null, (PetSortMode)entries.get((this.getUiStatePrimary().getSort().ordinal() + idx) % entries.size()), 1, null
         )
      );
   }

   void setUiStateNext(String str) {
      MutableState state = uiStateNext;
      state.setValue(str);
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
      if (match != null) {
         Integer intVal = PetMenuParser.INSTANCE.extractPetNameColor(receive.getMessage());
         INSTANCE.applyLabel((String)match.getGroupValues().get(2), Integer.parseInt((String)match.getGroupValues().get(1)), intVal);
      } else {
         match = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, str);
         if (match != null) {
            String text = (String)match.getGroupValues().get(2);
            PetsFeature.DataHolder dataHolder2;
            if (dataHolder != null) {
               PetsFeature.DataHolder dataHolder3 = dataHolder;
               dataHolder2 = Objects.equals(dataHolder3.getContext().getName(), text) && !dataHolder3.isEnabled() ? dataHolder3 : null;
            } else {
               dataHolder2 = null;
            }

            PetsFeature.DataHolder dataHolder4 = dataHolder2;
            if (dataHolder4 != null) {
               INSTANCE.updateStateFallback();
               INSTANCE.getUiState().applyLabel(dataHolder4.getContext().getUniqueId());
               INSTANCE.applyDataHolder(dataHolder4);
            } else {
               INSTANCE.applyLabel(text, StringsKt.toIntOrNull((String)match.getGroupValues().get(1)), null);
            }
         } else {
            MatchResult match2 = KotlinStringUtils.regexFind(MATCH_PATTERN_SECONDARY, str);
            if (match2 != null) {
               MatchResult match3 = match2;
               INSTANCE.updateStateFallback();
               INSTANCE.getUiState().applyLabel(null);
               if (dataHolder != null) {
                  PetsFeature.DataHolder dataHolder5 = dataHolder;
                  PetsFeature.DataHolder dataHolder6 = Objects.equals(dataHolder5.getContext().getName(), match3.getGroupValues().get(1)) && dataHolder5.isEnabled()
                     ? dataHolder5
                     : null;
                  if (dataHolder6 != null) {
                     dataHolder5 = dataHolder6;
                     INSTANCE.applyDataHolder(dataHolder5);
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return petsCategory;
   }

   public final void applyCount(int idx, boolean flag) {
      if (timestampHolder == null) {
         this.applyTimestampHolder(new PetsFeature.CountHolder(idx, flag ? 1 : 0, System.currentTimeMillis()));
      }
   }

   @Subscribe
   public final void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
      if (rawKeyEvent.getAction() == 2) {
         seenSet.add(rawKeyEvent.getKey());
      } else {
         seenSet.remove(rawKeyEvent.getKey());
      }
   }


   void updateStateAux() {
      PetsFeature.ContainerScreenHolder containerScreenHolder = this.getContainerScreenHolder();
      if (containerScreenHolder != null) {
         PetsFeature.ContainerScreenHolder containerScreenHolder2 = containerScreenHolder;
         if (PetMenuParser.INSTANCE.hasFooterCloseButton(containerScreenHolder2.getChestMenu())) {
            label69: {
               this.setUiStateInitial(!containerScreenHolder2.getChestMenu().getCarried().isEmpty());
               this.setCountStateSecondary(((AbstractContainerScreenAccessor)containerScreenHolder2.getContainerScreen()).nebulaClient$getTopPos());
               Container container = containerScreenHolder2.getChestMenu().getContainer();
               if (screenPrimary == containerScreenHolder2.getContainerScreen()) {
                  Iterable iterable = RangesKt.until(0, container.getContainerSize());
                  boolean flag;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     label76: {
                        Iterator it = iterable.iterator();

                        while (it.hasNext()) {
                           int idx = ((IntIterator)it).nextInt();
                           if (container.getItem(idx) != CollectionsKt.getOrNull(items, idx)) {
                              flag = true;
                              break label76;
                           }
                        }

                        flag = false;
                     }
                  }

                  if (!flag) {
                     break label69;
                  }
               }

               screenPrimary = containerScreenHolder2.getContainerScreen();
               int containerSize = container.getContainerSize();
               ArrayList list = new ArrayList(containerSize);

               for (int i = 0; i < containerSize; i++) {
                  list.add(container.getItem(i));
               }

               items = list;
               this.applyContainerScreenHolder(containerScreenHolder2);
            }

            this.applyContainerScreenHolderPrimary(containerScreenHolder2);
         }
      }
   }

   public final void applyCountPrimary(int idx) {
      Integer uiStateActive2 = this.getUiStateActive();
      this.setUiStateActive(uiStateActive2 != null && uiStateActive2 == idx ? null : idx);
      this.requestFocusRefresh();
   }






   void setUiStatePending(boolean flag) {
      MutableState state = uiStatePending;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }




   void applyDataHolder(PetsFeature.DataHolder dataHolder2) {
      dataHolder = null;
      if (Objects.equals(this.getUiStateAlt(), dataHolder2.getContext().getUniqueId()) && timestampHolder == null) {
         this.setUiStateAlt(null);
      }

      if (this.getNotify()) {
         ToastNotificationManager.showToastWithDefaults(
            ToastNotificationManager.INSTANCE,
            "Pets",
            (dataHolder2.isEnabled() ? "Despawned" : "Summoned") + " " + dataHolder2.getContext().getName(),
            NotificationSeverity.SUCCESS,
            2000L,
            null,
            16,
            null
         );
      }
   }

   void updateStateNext() {
      if (enabled) {
         String str;
         label19: {
            enabled = false;
            timestampHolder = null;
            if (dataHolder != null) {
               SkyBlockPet context = dataHolder.getContext();
               if (context != null) {
                  str = context.getUniqueId();
                  break label19;
               }
            }

            str = null;
         }

         this.setUiStateAlt(str);
         this.setUiStateCached(null);
         this.setUiStateActive(null);
         enabledPrimary = false;
         this.setUiStateExtra(false);
         this.setUiStateNext(null);
         this.setUiStateLocal(false);
         this.clearFocusState();
         PetCacheStorage.INSTANCE.applyLabel(LABEL, this.getUiState());
      }
   }


   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      int idx = countSecondary;
      if (idx >= 0) {
         if (System.currentTimeMillis() - lastTimestampMs > 2000L) {
            countSecondary = -1;
         } else {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundContainerClosePacket) {
               ClientboundContainerClosePacket clientboundContainerClosePacket = (packet instanceof ClientboundContainerClosePacket ? (ClientboundContainerClosePacket)packet : null);
               if (clientboundContainerClosePacket.getContainerId() == idx) {
                  countSecondary = -1;
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (!(player != null && player.containerMenu != null) || (player.containerMenu.containerId != idx)) {
                     pre.cancel();
                  }
               }
            }
         }
      }
   }

   public final void updateStateAlt() {
      this.setUiStateLocal(false);
      this.setUiStateExtra(!this.isUiStateExtra());
      this.setUiStateAux(null);
      this.setUiStateNext(null);
      this.setUiStateActive(null);
      this.requestFocusRefresh();
   }

   public final void updateStateActive() {
      if (this.isReadyFallback() && timestampHolder == null && !this.isUiStateExtra() && !this.isReadyPrimary()) {
         if (!enabledSecondary || !this.getUiState().isReady() || this.getUiState().isUiStatePrimary()) {
            enabledSecondary = true;
            this.getUiState().getStateList().clear();
            this.getUiState().setEnabled(true);
            screenPrimary = null;
         }

         this.setUiStateFinal(false);
         this.setUiStateLocal(true);
         this.updateStateAux();
      }
   }

   boolean isUiStateFinal() {
      State state = uiStateFinal;
      return (Boolean)state.getValue();
   }

   public final boolean isInactivePrimary() {
      return !this.getVanillaKey().isState();
   }

   static {
ContainerOverlayRegistry.INSTANCE.getOverlays().add(INSTANCE);
      ShutdownHookManager.INSTANCE.registerCloseHook(new PetsFeature.AsyncTask(null));
      Integer[] intVals = new Integer[]{8, 46, 51};
      itemsPrimary = CollectionsKt.listOf(intVals);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   public final void applyLabelFallback(String str) {
      this.setUiStateAux(Objects.equals(this.getUiStateAux(), str) ? null : str);
      this.setUiStateNext(null);
   }

   void applyContainerScreenHolderExtra(PetsFeature.ContainerScreenHolder containerScreenHolder, int idx, long longVal) {
      if (containerScreenHolder.getCount() != idx) {
         int index = idx > containerScreenHolder.getCount() ? 53 : 45;
         if (!PetMenuParser.INSTANCE.isArrowItem(containerScreenHolder.getChestMenu().getContainer().getItem(index))) {
            NebulaChatLogger.logText("Pets", "No page arrow in slot " + index + " on page " + containerScreenHolder.getCount());
         } else {
            if (this.canHandleContainerScreenHolder(containerScreenHolder, index, longVal)) {
               int count2 = containerScreenHolder.getCount();
               String str = timestampHolder == null ? " (reading pages)" : "";
               int index2 = count2;
               NebulaChatLogger.logText("Pets", "Page " + index2 + " -> " + idx + str);
            }
         }
      }
   }

   void setUiStateFinal(boolean flag) {
      MutableState state = uiStateFinal;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   public static final class LabelHolder extends PetsFeature.TimestampHolder {
      public final String label;
      public final int count;
      public final ContainerInput containerInput;
      public final boolean enabled;
      public final boolean enabledPrimary;
      public final HashSet seenSet;

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final int getCount() {
         return this.count;
      }

      public final String getLabel() {
         return this.label;
      }

      public final ContainerInput getContainerInput() {
         return this.containerInput;
      }

      public final HashSet getSeenSet() {
         return this.seenSet;
      }

      public LabelHolder(String label2, int count2, ContainerInput containerInput2, boolean enabled2, long longVal, boolean enabledPrimary2) {
         super(longVal, null);
         this.label = label2;
         this.count = count2;
         this.containerInput = containerInput2;
         this.enabled = enabled2;
         this.enabledPrimary = enabledPrimary2;
         this.seenSet = new HashSet();
      }

      public LabelHolder(String str, int idx, ContainerInput containerInput2, boolean flag, long longVal, boolean flag2, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 32) != 0) {
            flag2 = false;
         }

         this(str, idx, containerInput2, flag, longVal, flag2);
      }
   
      public LabelHolder(String str, int idx, ContainerInput containerInput2, boolean flag, long longVal) {
         this(str, idx, containerInput2, flag, longVal, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public abstract static class TimestampHolder {
      public final long timestamp;

      public final long getEntryTimestamp() {
         return this.timestamp;
      }

      public TimestampHolder(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public TimestampHolder(long longVal, DefaultConstructorMarker defaultMarker) {
         this(longVal);
      }
   }

   

   public static final class LabelHolderPrimary extends PetsFeature.TimestampHolder {
      public final int count;
      public final String label;
      public boolean enabled;
      public final HashSet seenSet;

      public final String getLabel() {
         return this.label;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final int getCount() {
         return this.count;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final HashSet getSeenSet() {
         return this.seenSet;
      }

      public LabelHolderPrimary(int count2, String label2, long longVal) {
         super(longVal, null);
         this.count = count2;
         this.label = label2;
         this.seenSet = new HashSet();
      }
   }

   public static final class CountHolder extends PetsFeature.TimestampHolder {
      public final int count;
      public final int countPrimary;

      public CountHolder(int count2, int countPrimary2, long longVal) {
         super(longVal, null);
         this.count = count2;
         this.countPrimary = countPrimary2;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }
   }

   public static final class CountHolderPrimary extends PetsFeature.TimestampHolder {
      public final int count;

      public CountHolderPrimary(int count2, long longVal) {
         super(longVal, null);
         this.count = count2;
      }

      public final int getCount() {
         return this.count;
      }
   }

   public static final class DataHolder {
      public final SkyBlockPet context;
      public final boolean enabled;
      public final long timestamp;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final SkyBlockPet getContext() {
         return this.context;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public DataHolder(SkyBlockPet context2, boolean enabled2, long timestamp2) {
         this.context = context2;
         this.enabled = enabled2;
         this.timestamp = timestamp2;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               PetCacheStorage.INSTANCE.applyLabel(PetsFeature.getLABEL(), PetsFeature.INSTANCE.getUiState());
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object executeAsync(Continuation continuation) {
         return ((PetsFeature.AsyncTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.executeAsync((Continuation)obj);
      }

      public AsyncTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new PetsFeature.AsyncTask(continuation);
      }
   }

   public static enum PetsOption {
      PETS,
      SHARE,
      CHOOSER;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ContainerScreenHolder {
      public final ContainerScreen containerScreen;
      public final ChestMenu chestMenu;
      public final PetsFeature.PetsOption petsOption;
      public final int count;
      public final int countPrimary;

      public final ChestMenu getChestMenu() {
         return this.chestMenu;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final PetsFeature.PetsOption getPetsOption() {
         return this.petsOption;
      }

      public ContainerScreenHolder(ContainerScreen containerScreen2, ChestMenu chestMenu2, PetsFeature.PetsOption petsOption2, int count2, int countPrimary2) {
         this.containerScreen = containerScreen2;
         this.chestMenu = chestMenu2;
         this.petsOption = petsOption2;
         this.count = count2;
         this.countPrimary = countPrimary2;
      }

      public final ContainerScreen getContainerScreen() {
         return this.containerScreen;
      }
   }

}
