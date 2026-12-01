package zip.nebula.client.feature.dungeonutils.leap;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.ContainerClickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.dungeonutils.m7.M7RelicHelperFeature;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class SpiritLeapFeature implements FeatureBase {
   public static final SpiritLeapFeature INSTANCE = new SpiritLeapFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory spiritLeapCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Spirit Leap", null, 2, null);
   public static final SliderSetting timeoutSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1000, "Leap Timeout", null, 250, 5000, 0, null, null, null, 484, null
   );
   public static final ToggleSetting announceLeapSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Announce Leap", "Send a party message after a leap.", null, null, 24, null
   );
   public static final TextSetting leapMessageSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "Leaped to {name}!", "Leap Message", "Use {name} for the player you leaped to.", 0, ((kotlin.jvm.functions.Function0) SpiritLeapFeature::shouldLeapReady), null, 40, null
   );
   public static final List items;
   public static final Regex TELEPORTED_PATTERN = new Regex("^You have teleported to (\\w{1,16})!$");
   public static SpiritLeapFeature.Request entry;
   public static SpiritLeapFeature.MenuSnapshot secondaryEntry;
   public static Pair pair;
   public static boolean active;
   public static boolean secondaryActive;

   public final ChestMenu getSecondaryActive() {
      if (secondaryActive && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (!(screen instanceof AbstractContainerScreen)) {
            return null;
         } else {
            AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen : null);
            if (!this.shouldSpiritLeap(NebulaRuntime.parseTextSecondary(abstractContainerScreen.getTitle().getString()))) {
               return null;
            } else {
               AbstractContainerMenu menu = abstractContainerScreen.getMenu();
               ChestMenu chestMenu = menu instanceof ChestMenu ? (ChestMenu)menu : null;
               ChestMenu chestMenu2;
               if (menu instanceof ChestMenu) {
                  ChestMenu chestMenu3 = chestMenu;
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  chestMenu2 = (player != null ? player.containerMenu : null) == chestMenu3 ? chestMenu3 : null;
               } else {
                  chestMenu2 = null;
               }

               return chestMenu2;
            }
         }
      } else {
         return null;
      }
   }

   public final Integer resolveCount(String str) {
      ChestMenu secondaryActive2 = this.getSecondaryActive();
      if (secondaryActive2 == null) {
         return null;
      } else {
         ChestMenu chestMenu = secondaryActive2;
         if (secondaryEntry != null) {
            SpiritLeapFeature.MenuSnapshot menuSnapshot = secondaryEntry;
            SpiritLeapFeature.MenuSnapshot menuSnapshot2 = menuSnapshot.getMenu() == chestMenu ? menuSnapshot : null;
            if (menuSnapshot2 != null) {
               Map slots = menuSnapshot2.getSlots();
               if (slots != null) {
                  return (Integer)slots.get(str.toLowerCase(Locale.ROOT));
               }
            }
         }

         return null;
      }
   }

   public final boolean matchesText(String str, String str2, boolean flag, Function0 action) {
      Object obj = null;
      boolean matched = false;
      Integer intVal = null;
      Integer intVal2 = null;
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         ClientLevel level = MinecraftAccessor.getInstance().level;
         if (level == null) {
            return false;
         } else {
            ClientLevel level2;
            ChestMenu chestMenu;
            label235: {
               level2 = level;
               chestMenu = this.getSecondaryActive();
               if (chestMenu != null) {
                  label232: {
                     Screen screen = MinecraftAccessor.getInstance().gui.screen();
                     if (screen != null) {
                        Component title = screen.getTitle();
                        if (title != null) {
                           String text = title.getString();
                           if (text != null) {
                              obj = NebulaRuntime.parseTextSecondary(text);
                              break label232;
                           }
                        }
                     }

                     obj = null;
                  }

                  if (Objects.equals(obj, "Teleport to Player")) {
                     matched = true;
                     break label235;
                  }
               }

               matched = false;
            }

            boolean matched2 = matched;
            List list = SpiritLeapTargetSelector.INSTANCE.resolveItems(this.getItemsAlt(), str, flag);
            String text2;
            if (!secondaryActive || !DungeonBossPhaseTracker.INSTANCE.isActive()) {
               text2 = "you must be in a dungeon";
            } else if (this.isEntry()) {
               text2 = "another leap is in progress";
            } else if (!(Boolean)action.invoke()) {
               text2 = "the trigger conditions changed";
            } else if (StringsKt.isBlank(str)) {
               text2 = "no target configured";
            } else if (list.size() != 1) {
               text2 = "target '" + str + "' matched " + list.size() + " living teammates";
            } else {
               label216: {
                  label241: {
                     if (!matched2) {
                        if (player2.isDeadOrDying() || player2.isSpectator()) {
                           break label241;
                        }

                        Iterable itemsAlt = this.getItemsAlt();
                        boolean matched3;
                        if (itemsAlt instanceof Collection && ((Collection)itemsAlt).isEmpty()) {
                           matched3 = false;
                        } else {
                           Iterator it = itemsAlt.iterator();

                           matched3 = false;
                           while (it.hasNext()) {

                              Object item = it.next();
                              LeapPlayer leapPlayer = (LeapPlayer)item;
                              if (leapPlayer.isSelf() && leapPlayer.isDead()) {
                                 matched3 = true;
                                 break;
                              }
                           }
                        }

                        if (matched3) {
                           break label241;
                        }
                     }

                     if (chestMenu == null && MinecraftAccessor.getInstance().gui.screen() != null) {
                        text2 = "another screen is open";
                        break label216;
                     }

                     if (chestMenu == null && player2.containerMenu != player2.inventoryMenu) {
                        text2 = "another container is open";
                        break label216;
                     }

                     if (chestMenu == null && player2.isUsingItem()) {
                        text2 = "you are using an item";
                        break label216;
                     }

                     text2 = null;
                     break label216;
                  }

                  text2 = "you are dead";
               }
            }

            String text3 = text2;
            if (text3 != null) {
               return this.shouldSpiritLeap(str2, text3);
            } else {
               Integer selectedSlot = player2.getInventory().getSelectedSlot();
               int idx = selectedSlot.intValue();
               Integer intVal3 = chestMenu == null ? selectedSlot : null;
               Integer intVal4;
               if (chestMenu == null) {
                  label245: {
                     if (intVal3 != null) {
                        int index = intVal3.intValue();
                        Integer intVal5 = items.contains(SkyBlockItemUtils.resolveText(player2.getInventory().getItem(index))) ? intVal3 : null;
                        if (intVal5 != null) {
                           intVal = intVal5;
                           break label245;
                        }
                     }

                     Iterator it2 = items.iterator();

                     intVal2 = null;
                     while (it2.hasNext()) {

                        String text4 = (String)it2.next();
                        Iterable intRange = new IntRange(0, 8);
                        Iterator it3 = intRange.iterator();

                        player = null;
                        while (it3.hasNext()) {
                              Object item2 = it3.next();
                              int index2 = ((Number)item2).intValue();
                              if (!Objects.equals(SkyBlockItemUtils.resolveText(player2.getInventory().getItem(index2)), text4)) {
                                 continue;
                              }

                              player = item2;
                              break;
                           }

                        Object intVal6 = (player);
                        if (intVal6 != null) {
                           intVal2 = ((Integer) intVal6);
                           break;
                        }
                     }

                     if (intVal2 == null) {
                        return this.shouldSpiritLeap(str2, "no Spirit Leap in your hotbar");
                     }

                     intVal = intVal2;
                  }

                  intVal4 = intVal;
               } else {
                  intVal4 = null;
               }

               selectedSlot = intVal4;
               if (selectedSlot != null && !DungeonSwapQueue.INSTANCE.shouldPendingQueue(selectedSlot)) {
                  return this.shouldSpiritLeap(str2, "the item swapper is busy");
               } else {
                  M7RelicHelperFeature.INSTANCE.setEntry("leap started");
                  entry = new SpiritLeapFeature.Request(((LeapPlayer)CollectionsKt.single(list)).getName(), str2, level2, this.computeTimestamp(), intVal3, selectedSlot, action, matched2, chestMenu);
                  String name = ((LeapPlayer)CollectionsKt.single(list)).getName();
                  Integer intVal7 = chestMenu != null ? chestMenu.containerId : null;
                  String text5 = name;
                  NebulaChatLogger.logText("SpiritLeap", "Request reason=" + str2 + " target=" + text5 + " menu=" + intVal7 + " slot=" + selectedSlot);
                  if (chestMenu == null && Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
                     this.updateEntry("couldn't use the leap");
                     return false;
                  } else {
                     this.updateEntry();
                     return true;
                  }
               }
            }
         }
      }
   }

   public final boolean shouldSpiritLeap(String str, String str2) {
      NebulaChatLogger.logText("SpiritLeap", "Skipped " + str + ": " + str2 + "; no retry");
      char[] chs = new char[]{'.', '!'};
      NebulaChatLogger.processText("Leap skipped (" + str + "): " + StringsKt.trimEnd(str2, chs) + ".");
      return false;
   }

   public final long computeTimestamp() {
      return System.nanoTime() / (long)1000000;
   }

   @Subscribe
   private void onEnd(ClientTickEvent.End end) {
      this.updateEntry();
   }

   public final boolean isEntry() {
      return entry != null;
   }

   public static boolean applyWithDefaults(SpiritLeapFeature spiritLeapFeature, String str, String str2, boolean flag, Function0 action, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         action = ((kotlin.jvm.functions.Function0) SpiritLeapFeature::isSupported);
      }

      return spiritLeapFeature.matchesText(str, str2, flag, action);
   }





   @Subscribe
   private void onContainerClickEvent(ContainerClickEvent containerClickEvent) {
      if (!active && this.isEntry()) {
         ChestMenu secondaryActive2 = this.getSecondaryActive();
         if ((secondaryActive2 != null) && (secondaryActive2.containerId == containerClickEvent.getContainerId())) {
            containerClickEvent.cancel();
         }
      }
   }

   @Subscribe
   private void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      boolean flag;
      label38: {
         if (secondaryEntry != null) {
            ChestMenu menu = secondaryEntry.getMenu();
            if (menu != null) {
               flag = menu.containerId == inventoryClosed.getOldInventory().getCount();
               break label38;
            }
         }

         flag = false;
      }

      if (flag) {
         secondaryEntry = null;
      }

      if ((pair != null) && (((Number)pair.getFirst()).intValue() == inventoryClosed.getOldInventory().getCount())) {
         pair = null;
      }
   }

   public static final boolean shouldLeapReady() {
      return !INSTANCE.getAnnounceLeap();
   }

   public final void updateSecondaryActive() {
      secondaryActive = true;
   }


   private void updateEntry(String str) {
      if (entry != null) {
         SpiritLeapFeature.Request request = entry;
         entry = null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null && MinecraftAccessor.getInstance().level == request.getWorld() && request.isOwnsSlot() && request.getPreviousSlot() != null) {
            int selectedSlot = player.getInventory().getSelectedSlot();
            Integer leapSlot = request.getLeapSlot();
            if (leapSlot != null && selectedSlot == leapSlot) {
               player.getInventory().setSelectedSlot(request.getPreviousSlot());
            }
         }

         if (str == null) {
            NebulaChatLogger.processTextSecondary("Leaped to " + request.getName() + " (" + request.getReason() + ").");
         } else {
            this.shouldSpiritLeap(request.getReason(), str);
         }
      }
   }

   public static final boolean isSupported() {
      return true;
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      secondaryEntry = null;
      pair = null;
   }

   public final List getItems() {
      return items;
   }

   public final List getItemsAlt() {
      Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

      for (Object item : values) {
         DungeonPlayer dungeonPlayer = (DungeonPlayer)item;
         list.add(
            new LeapPlayer(
               dungeonPlayer.getText(),
               dungeonPlayer.getEntry().name(),
               dungeonPlayer.isFallbackEnabled(),
               dungeonPlayer.isExtraEnabled(),
               dungeonPlayer.getEntry().getSecondaryCount(),
               dungeonPlayer.getEntry().getCount()
            )
         );
      }

      return (List)list;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return spiritLeapCategory;
   }











   private String getLeapMessage() {
      return (String)leapMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final String getEntry() {
      return entry != null ? entry.getName() : null;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SpiritLeapFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SpiritLeapFeature.class, "announceLeap", "getAnnounceLeap()Z", 0),
         new PropertyReference1Impl(SpiritLeapFeature.class, "leapMessage", "getLeapMessage()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"INFINITE_SPIRIT_LEAP", "SPIRIT_LEAP"};
      items = CollectionsKt.listOf(strs);
   }

   @Subscribe
   private void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
      if (this.shouldSpiritLeap(inventoryUpdated.getInventory().getText())) {
         Iterable entries = inventoryUpdated.getInventory().getLookupMap().entrySet();
         Collection list = new ArrayList();

         for (Object item : entries) {
            Entry entry2 = (Entry)item;
            int idx = ((Number)entry2.getKey()).intValue();
            ItemStack value = (ItemStack)entry2.getValue();
            if (((0 <= idx) && (idx < inventoryUpdated.getInventory().getPrimaryCount())) && value.is(Items.PLAYER_HEAD)) {
               list.add(item);
            }
         }

         entries = (List)list;
         list = new ArrayList();

         for (Object item2 : entries) {
            Pair pair2;
            label92: {
               Entry entry3 = (Entry)item2;
               int index = ((Number)entry3.getKey()).intValue();
               ItemStack value2 = (ItemStack)entry3.getValue();
               String str = SpiritLeapTargetSelector.INSTANCE.resolveZaPattern(NebulaRuntime.parseTextSecondary(value2.getHoverName().getString()));
               if (str != null) {
                  String text = str.toLowerCase(Locale.ROOT);
                  if (text != null) {
                     String text2 = text;
                     pair2 = TuplesKt.to(text2, index);
                     break label92;
                  }
               }

               pair2 = null;
            }

            if (pair2 != null) {
               Pair pair3 = pair2;
               list.add(pair3);
            }
         }

         List list2 = (List)list;
         Object count = inventoryUpdated.getInventory().getCount();
         entries = list2;
         Integer intVal = ((Integer) count);
         Map map = new LinkedHashMap();

         for (Object item3 : entries) {
            Pair pair4 = (Pair)item3;
            String first = (String)pair4.getFirst();
            Object obj = map.get(first);
            if (obj == null) {
               Object list3 = new ArrayList();
               map.put(first, ((List) list3));
               count = ((list3));
            } else {
               count = obj;
            }

            Object list4 = (count);
            ((List) list4).add(item3);
         }

         LinkedHashMap map2 = new LinkedHashMap();

         for (Entry entry4 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            List value3 = (List)entry4.getValue();
            if (value3.size() == 1) {
               map2.put(entry4.getKey(), entry4.getValue());
            }
         }

         Map map3 = map2;
         Map map4 = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
         Iterable entries2 = map3.entrySet();
         Map map5 = map4;

         for (Object item4 : entries2) {
            Entry entry5 = (Entry)item4;
            Object key = entry5.getKey();
            Entry entry6 = (Entry)item4;
            Object item5 = key;
            Integer intVal2 = ((Number)((Pair)CollectionsKt.single((List)entry6.getValue())).getSecond()).intValue();
            map5.put(item5, intVal2);
         }

         pair = TuplesKt.to(intVal, map5);
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str;
      String text;
      label66: {
         str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         MatchResult match = TELEPORTED_PATTERN.matchEntire(str);
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               text = (String)groups.get(1);
               break label66;
            }
         }

         text = null;
      }

      String text2 = text;
      if (text2 != null && secondaryActive && DungeonBossPhaseTracker.INSTANCE.isActive() && this.getAnnounceLeap()) {
         String text3 = StringsKt.take(
            StringsKt.trim(this.getLeapMessage().replace("{name}", text2)).toString(), 180
         );
         if (!StringsKt.isBlank(text3)) {
            NebulaChatLogger.valueWithDefaults("/pc " + text3, false, 2, null);
         }
      }

      if (entry != null) {
         SpiritLeapFeature.Request request = entry;
         if (MinecraftAccessor.getInstance().level == request.getWorld()) {
            if (Objects.equals(str, "You cannot use this in a solo dungeon!") || Objects.equals(str, "There are no other players to teleport to!")) {
               this.updateEntry(str);
            } else if (request.getClickedAt() != null && StringsKt.equals(text2, request.getName(), true)) {
               this.updateEntry(null);
            }
         }
      }
   }

   private boolean getAnnounceLeap() {
      return (Boolean)announceLeapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final boolean shouldSpiritLeap(String str) {
      return Objects.equals(str, "Spirit Leap") || Objects.equals(str, "Teleport to Player");
   }

   private void updateEntry() {
      if (entry != null) {
         SpiritLeapFeature.Request request = entry;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.updateEntry("player unavailable");
         } else {
            LocalPlayer player2 = player;
            if (request.getLeapSlot() != null) {
               int selectedSlot = player2.getInventory().getSelectedSlot();
               Integer leapSlot = request.getLeapSlot();
               if (leapSlot == null || selectedSlot != leapSlot) {
                  request.setOwnsSlot(false);
               }
            }

            if (MinecraftAccessor.getInstance().level != request.getWorld() || !DungeonBossPhaseTracker.INSTANCE.isActive() || !secondaryActive) {
               this.updateEntry("world or module changed");
            } else if (request.getClickedAt() != null) {
               if (this.computeTimestamp() - request.getClickedAt() >= this.getTimeout().longValue()) {
                  this.updateEntry("teleport request was not confirmed by the server");
               }
            } else if (!(Boolean)request.getValid().invoke()) {
               this.updateEntry("the trigger conditions changed");
            } else {
               label277: {
                  if (!request.isGhost()) {
                     if (player2.isDeadOrDying() || player2.isSpectator()) {
                        break label277;
                     }

                     Iterable itemsAlt = this.getItemsAlt();
                     boolean flag;
                     if (itemsAlt instanceof Collection && ((Collection)itemsAlt).isEmpty()) {
                        flag = false;
                     } else {
                        Iterator it = itemsAlt.iterator();

                        flag = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           LeapPlayer leapPlayer = (LeapPlayer)obj;
                           if (leapPlayer.isSelf() && leapPlayer.isDead()) {
                              flag = true;
                              break;
                           }
                        }
                     }

                     if (flag) {
                        break label277;
                     }
                  }

                  if (SpiritLeapTargetSelector.INSTANCE.resolveItems(this.getItemsAlt(), request.getName(), true).size() != 1) {
                     this.updateEntry("target is missing or dead");
                     return;
                  }

                  if (this.computeTimestamp() - request.getStarted() >= this.getTimeout().longValue()) {
                     this.updateEntry("leap menu or target did not appear in time");
                     return;
                  }

                  if (!request.isOwnsSlot()) {
                     this.updateEntry("held slot changed");
                     return;
                  }

                  ChestMenu secondaryActive2 = this.getSecondaryActive();
                  if (secondaryActive2 != null) {
                     if (request.getMenu() != null && request.getMenu() != secondaryActive2) {
                        this.updateEntry("leap menu changed");
                        return;
                     }

                     request.setMenu(secondaryActive2);
                     Integer intVal = this.resolveCount(request.getName());
                     if (intVal != null) {
                        int idx = intVal;
                        ItemStack itemStack = secondaryActive2.getContainer().getItem(idx);
                        if (itemStack.is(Items.PLAYER_HEAD)
                           && StringsKt.equals(
                              SpiritLeapTargetSelector.INSTANCE.resolveZaPattern(NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString())), request.getName(), true
                           )) {
                           request.setClickedAt(this.computeTimestamp());
                           active = true;

                           try {
                              SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, secondaryActive2, idx, 0, null, 4, null);
                              String name = request.getName();
                              int containerId = secondaryActive2.containerId;
                              String str = name;
                              NebulaChatLogger.logText(
                                 "SpiritLeap", "Selected " + str + " slot=" + idx + " container=" + containerId + "; awaiting confirmation"
                              );
                           } finally {
                              active = false;
                           }

                           return;
                        }

                        return;
                     }

                     return;
                  }

                  if (MinecraftAccessor.getInstance().gui.screen() != null || request.getMenu() != null || player2.containerMenu != player2.inventoryMenu) {
                     this.updateEntry("leap menu closed or another screen opened");
                  }

                  return;
               }

               this.updateEntry("you are dead");
            }
         }
      }
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      if (pair != null) {
         Pair pair2 = pair;
         int idx = ((Number)pair2.component1()).intValue();
         Map map = (Map)pair2.component2();
         pair = null;
         ChestMenu secondaryActive2 = this.getSecondaryActive();
         if (secondaryActive2 != null) {
            ChestMenu chestMenu = secondaryActive2;
            secondaryActive2 = chestMenu.containerId == idx ? chestMenu : null;
            if ((chestMenu.containerId == idx ? chestMenu : null) != null) {
               ChestMenu chestMenu2 = secondaryActive2;
               secondaryEntry = new SpiritLeapFeature.MenuSnapshot(chestMenu2, map);
               this.updateEntry();
               return;
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entry = null;
      secondaryEntry = null;
      pair = null;
   }


   private Number getTimeout() {
      return (Number)timeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final class MenuSnapshot {
      public final ChestMenu menu;
      public final Map slots;

      public MenuSnapshot(ChestMenu menu2, Map slots2) {
         this.menu = menu2;
         this.slots = slots2;
      }

      public final ChestMenu getMenu() {
         return this.menu;
      }

      public final Map getSlots() {
         return this.slots;
      }

      @Override
      public String toString() {
         return "MenuSnapshot(menu=" + this.menu + ", slots=" + this.slots + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.menu.hashCode();
         return idx * 31 + this.slots.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpiritLeapFeature.MenuSnapshot)) {
            return false;
         } else {
            SpiritLeapFeature.MenuSnapshot menuSnapshot = (SpiritLeapFeature.MenuSnapshot)other;
            return (Objects.equals(this.menu, menuSnapshot.menu)) && (Objects.equals(this.slots, menuSnapshot.slots));
         }
      }
   }

   public static final class Request {
      public final String name;
      public final String reason;
      public final Object world;
      public final long started;
      public final Integer previousSlot;
      public final Integer leapSlot;
      public final Function0 valid;
      public final boolean ghost;
      public ChestMenu menu;
      public Long clickedAt;
      public boolean ownsSlot;

      public Request(
         String name2, String reason2, Object world2, long started2, Integer previousSlot2, Integer leapSlot2, Function0 valid2, boolean ghost2, ChestMenu menu2, Long clickedAt2, boolean ownsSlot2
      ) {
         this.name = name2;
         this.reason = reason2;
         this.world = world2;
         this.started = started2;
         this.previousSlot = previousSlot2;
         this.leapSlot = leapSlot2;
         this.valid = valid2;
         this.ghost = ghost2;
         this.menu = menu2;
         this.clickedAt = clickedAt2;
         this.ownsSlot = ownsSlot2;
      }

      public Request(
         String str,
         String str2,
         Object obj,
         long longVal,
         Integer intVal,
         Integer intVal2,
         Function0 action,
         boolean flag,
         ChestMenu chestMenu,
         Long longVal2,
         boolean flag2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 256) != 0) {
            chestMenu = null;
         }

         if ((idx & 512) != 0) {
            longVal2 = null;
         }

         if ((idx & 1024) != 0) {
            flag2 = true;
         }

         this(str, str2, obj, longVal, intVal, intVal2, action, flag, chestMenu, longVal2, flag2);
      }

      public final String getName() {
         return this.name;
      }

      public final String getReason() {
         return this.reason;
      }

      public final Object getWorld() {
         return this.world;
      }

      public final long getStarted() {
         return this.started;
      }

      public final Integer getPreviousSlot() {
         return this.previousSlot;
      }

      public final Integer getLeapSlot() {
         return this.leapSlot;
      }

      public final Function0 getValid() {
         return this.valid;
      }

      public final boolean isGhost() {
         return this.ghost;
      }

      public final ChestMenu getMenu() {
         return this.menu;
      }

      public final void setMenu(ChestMenu menu2) {
         this.menu = menu2;
      }

      public final Long getClickedAt() {
         return this.clickedAt;
      }

      public final void setClickedAt(Long clickedAt2) {
         this.clickedAt = clickedAt2;
      }

      public final boolean isOwnsSlot() {
         return this.ownsSlot;
      }

      public final void setOwnsSlot(boolean ownsSlot2) {
         this.ownsSlot = ownsSlot2;
      }

      @Override
      public String toString() {
         boolean ownsSlot2 = this.ownsSlot;
         Long clickedAt2 = this.clickedAt;
         ChestMenu menu2 = this.menu;
         boolean ghost2 = this.ghost;
         Function0 valid2 = this.valid;
         Integer leapSlot2 = this.leapSlot;
         Integer previousSlot2 = this.previousSlot;
         long started2 = this.started;
         Object world2 = this.world;
         String reason2 = this.reason;
         String name2 = this.name;
         return "Request(name="
            + name2
            + ", reason="
            + reason2
            + ", world="
            + world2
            + ", started="
            + started2
            + ", previousSlot="
            + previousSlot2
            + ", leapSlot="
            + leapSlot2
            + ", valid="
            + valid2
            + ", ghost="
            + ghost2
            + ", menu="
            + menu2
            + ", clickedAt="
            + clickedAt2
            + ", ownsSlot="
            + ownsSlot2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         idx = idx * 31 + this.reason.hashCode();
         idx = idx * 31 + this.world.hashCode();
         idx = idx * 31 + Long.hashCode(this.started);
         idx = idx * 31 + (this.previousSlot == null ? 0 : this.previousSlot.hashCode());
         idx = idx * 31 + (this.leapSlot == null ? 0 : this.leapSlot.hashCode());
         idx = idx * 31 + this.valid.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.ghost);
         idx = idx * 31 + (this.menu == null ? 0 : this.menu.hashCode());
         idx = idx * 31 + (this.clickedAt == null ? 0 : this.clickedAt.hashCode());
         return idx * 31 + Boolean.hashCode(this.ownsSlot);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpiritLeapFeature.Request)) {
            return false;
         } else {
            SpiritLeapFeature.Request request = (SpiritLeapFeature.Request)other;
            if (!Objects.equals(this.name, request.name)) {
               return false;
            } else if (!Objects.equals(this.reason, request.reason)) {
               return false;
            } else if (!Objects.equals(this.world, request.world)) {
               return false;
            } else if (this.started != request.started) {
               return false;
            } else if (!Objects.equals(this.previousSlot, request.previousSlot)) {
               return false;
            } else if (!Objects.equals(this.leapSlot, request.leapSlot)) {
               return false;
            } else if (!Objects.equals(this.valid, request.valid)) {
               return false;
            } else if (this.ghost != request.ghost) {
               return false;
            } else if (!Objects.equals(this.menu, request.menu)) {
               return false;
            } else {
               return (Objects.equals(this.clickedAt, request.clickedAt)) && (this.ownsSlot == request.ownsSlot);
            }
         }
      }
   
      public Request(String str, String str2, Object obj, long longVal, Integer intVal, Integer intVal2, kotlin.jvm.functions.Function0 action, boolean flag, ChestMenu chestMenu) {
         this(str, str2, obj, longVal, intVal, intVal2, action, flag, chestMenu, (Long) null, false, 1536, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
