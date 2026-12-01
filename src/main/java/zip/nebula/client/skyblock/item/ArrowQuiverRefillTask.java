package zip.nebula.client.skyblock.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
public final class ArrowQuiverRefillTask extends SubTaskBase {
   public static final ArrowQuiverRefillTask INSTANCE = new ArrowQuiverRefillTask();
   public static final List items = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static final String[] labelArray;
   public static final Regex PATTERN;
   public static final Regex PATTERN_PRIMARY;
   public static final Set itemSet;
   public static ArrowQuiverRefillTask.Settings settings;
   public static ArrowQuiverRefillTask.Phase phase;
   public static ArrowQuiverRefillTask.FullQuiverOption fullQuiverOption;
   public static boolean enabled;
   public static final CooldownTimer context;
   public static final CooldownTimer contextPrimary;
   public static final CooldownTimer contextSecondary;
   public static int tickCounter;
   public static Integer index;
   public static String label;
   public static Integer indexPrimary;

   public final String[] getLabelArray() {
      return labelArray;
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         if (phase == ArrowQuiverRefillTask.Phase.WAITING_FOR_AUTO_SELL) {
            AutoSellFeature.INSTANCE.updateAutoSellNow();
         }

         this.updateStateSecondary();
         index = null;
         this.setRunning(false);
         settings = null;
         phase = ArrowQuiverRefillTask.Phase.IDLE;
         fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER;
         enabled = false;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyUnit((Unit)obj, (ArrowQuiverRefillTask.Settings)obj2);
   }

   private void updateState() {
      Runnable task = settings != null ? settings.getCallback() : null;
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processText("Arrow Refill", "Arrow refill complete.");
      if (task != null) {
         task.run();
      }
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   private ArrowQuiverRefillTask.JaxFillQuiverCost computeJaxFillQuiverCost(ItemStack stack) {
      Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
      }

      List list2 = (List)list;
      int idx = 0;
      int index2 = 0;
      Iterator it = list2.iterator();

      int index3;
      index3 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         String text = (String)obj;
         if (StringsKt.equals(text, "Fill Quiver Cost", true)) {
            index3 = index2;
            break;
         }

         index2++;
      }

      int index4 = index3;
      if (index4 != -1 && index4 + 1 < list2.size()) {
         MatchResult match = PATTERN.matchEntire((CharSequence)list2.get(index4 + 1));
         if (match == null) {
            return null;
         } else {
            MatchResult match2 = match;
            Integer parsedInt = StringsKt.toIntOrNull(((String)match2.getGroupValues().get(2)).replace(",", ""));
            if (parsedInt != null) {
               idx = parsedInt;
               return new ArrowQuiverRefillTask.JaxFillQuiverCost(StringsKt.trim((String)match2.getGroupValues().get(1)).toString(), idx);
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private void applyLabel(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processTextSecondary("Arrow Refill", str);
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private void handleArrowRefill() {
      NebulaChatLogger.processText("Arrow Refill", "Starting arrow refill...");
      if ((!(settings != null) || (!settings.isMaterialsFromSacks()))
         && AutoSellFeature.INSTANCE.getEnabled()
         && AutoSellFeature.INSTANCE.canAutoSell(false)) {
         phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_AUTO_SELL;
      } else {
         this.handleAbiphone();
      }
   }

   public static final Unit runCallback() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   private void applyCount(int idx) {
      fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.STACKS;
      SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
      phase = ArrowQuiverRefillTask.Phase.READY;
      context.reset();
   }

   public void applyUnit(Unit unit, ArrowQuiverRefillTask.Settings settings2) {
      settings = settings2;
      this.setRunning(true);
      this.handleArrowRefill();
   }

   @Subscribe
   public final void onJoin(ClientWorldEvent.Join join) {
      if (this.isRunning() && phase == ArrowQuiverRefillTask.Phase.WAITING_FOR_AUTO_SELL) {
         this.handleAbiphone();
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (!str.contains(":")) {
            if (str.contains("Jax forged")) {
               if (fullQuiverOption != ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER && this.isReady()) {
                  boolean flag;
                  label58: {
                     String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                     if (textAlt != null) {
                        String text = NebulaRuntime.parseTextSecondary(textAlt);
                        if (text != null) {
                           flag = text.contains("Forge Arrows");
                           break label58;
                        }
                     }

                     flag = false;
                  }

                  if (flag) {
                     phase = ArrowQuiverRefillTask.Phase.READY;
                     context.reset();
                  } else {
                     phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI;
                     contextPrimary.reset();
                  }
               } else {
                  this.updateState();
               }
            } else if (str.contains("You don't have enough space in your quiver!")) {
               if (fullQuiverOption == ArrowQuiverRefillTask.FullQuiverOption.STACKS) {
                  this.updateState();
               } else {
                  this.applyLabel("Quiver is full!");
               }
            } else if (str.contains("You have not added this Contact to your Abiphone!")) {
               this.applyLabel("Jax not in Abiphone contacts!");
            } else if (str.startsWith("You don't have enough")) {
               this.applyLabelPrimary(str);
            }
         }
      }
   }

   @Subscribe(
      priority = 100
   )
   public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
         this.stopIfRunning();
      }
   }

   private void applyFlintOption(ArrowQuiverRefillTask.FlintOption flintOption, ArrowQuiverRefillTask.Ingredient ingredient, int idx, int offset) {
      phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_BAZAAR;
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      BazaarAutomationManager.INSTANCE
         .start(
            new BazaarTarget(ingredient.getTargetItemName(), BazaarOrderSide.BUY, RangesKt.coerceAtLeast(idx - offset, 0)),
            new BazaarSettings(((Runnable) ArrowQuiverRefillTask::updateStateExtra), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> ArrowQuiverRefillTask.onIngredient(ingredient, flintOption, (BazaarFailureReason) bazaarFailureReason)))
         );
   }

   public static final Unit onIngredient(ArrowQuiverRefillTask.Ingredient ingredient, ArrowQuiverRefillTask.FlintOption flintOption, BazaarFailureReason bazaarFailureReason) {
      String targetItemName = ingredient.getTargetItemName();
      String label2 = flintOption.getLabel();
      String str = targetItemName;
      INSTANCE.applyLabel("Could not buy " + str + " for " + label2 + ": " + bazaarFailureReason);
      return Unit.INSTANCE;
   }

   private boolean isReady() {
      if (settings != null) {
         ArrowQuiverRefillTask.FlintOption arrowType = settings.getArrowType();
         if (arrowType != null) {
            ArrowQuiverRefillTask.Ingredient ingredient = arrowType.getIngredient();
            if (ingredient != null) {
               ArrowQuiverRefillTask.Ingredient ingredient2 = ingredient;
               return enabled && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, ingredient2.getTargetItemId(), false, 2, null) >= ingredient2.getTargetItemsPerArrowStack();
            }
         }
      }

      return false;
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (this.isRunning() && phase == ArrowQuiverRefillTask.Phase.READY) {
         if (!inventoryClosed.isReopenSameInv()) {
            this.applyLabel("GUI closed unexpectedly.");
         }
      }
   }

   public final ArrowQuiverRefillTask.FlintOption resolveFlintOptionForCount(int idx) {
      return (ArrowQuiverRefillTask.FlintOption)ArrowQuiverRefillTask.FlintOption.getEntries()
         .get(RangesKt.coerceIn(idx, 0, CollectionsKt.getLastIndex(ArrowQuiverRefillTask.FlintOption.getEntries())));
   }

   private void applyLabelPrimary(String str) {
      boolean flag = false;
      if (fullQuiverOption != ArrowQuiverRefillTask.FullQuiverOption.STACKS) {
         this.applyLabel(str);
      } else if (enabled) {
         this.updateState();
      } else {
         if (settings != null) {
            ArrowQuiverRefillTask.FlintOption arrowType = settings.getArrowType();
            if (arrowType != null) {
               ArrowQuiverRefillTask.Ingredient ingredient = arrowType.getIngredient();
               if (ingredient != null) {
                  ArrowQuiverRefillTask.Ingredient ingredient2 = ingredient;
                  int idx = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, ingredient2.getTargetItemId(), false, 2, null);
                  int index2 = SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, ingredient2.getTargetItemId(), ingredient2.getTargetItemName(), 0, 4, null);
                  if (index2 == 0 && idx < ingredient2.getTargetItemsPerArrowStack()) {
                     String text;
                     label53: {
                        if (settings != null) {
                           ArrowQuiverRefillTask.FlintOption arrowType2 = settings.getArrowType();
                           if (arrowType2 != null) {
                              text = arrowType2.getLabel();
                              if (text != null) {
                                 break label53;
                              }
                           }
                        }

                        text = "arrow";
                     }

                     this.applyLabel("Not enough inventory space to buy materials for one " + text + " stack.");
                     return;
                  }

                  label60: {
                     String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                     if (textAlt != null) {
                        String text2 = NebulaRuntime.parseTextSecondary(textAlt);
                        if (text2 != null) {
                           flag = text2.contains("Forge Arrows");
                           break label60;
                        }
                     }

                     flag = false;
                  }

                  if (flag) {
                     phase = ArrowQuiverRefillTask.Phase.READY;
                     context.reset();
                  } else {
                     this.handleAbiphone();
                  }

                  return;
               }
            }
         }

         this.applyLabel(str);
      }
   }

   public final String getLabel() {
      String str;
      label39: {
         if (settings != null) {
            ArrowQuiverRefillTask.FlintOption arrowType = settings.getArrowType();
            if (arrowType != null) {
               str = arrowType.getLabel();
               if (str != null) {
                  break label39;
               }
            }
         }

         str = "none";
      }

      String text;
      label33: {
         text = str;
         if (index != null) {
            str = String.valueOf(index.intValue());
            if (str != null) {
               break label33;
            }
         }

         str = "unknown";
      }

      String text2;
      label28: {
         text2 = str;
         if (indexPrimary != null) {
            str = String.valueOf(indexPrimary.intValue());
            if (str != null) {
               break label28;
            }
         }

         str = "none";
      }

      String text3 = str;
      boolean isRunning = this.isRunning();
      boolean flag = enabled;
      ArrowQuiverRefillTask.FullQuiverOption fullQuiverOption2 = fullQuiverOption;
      ArrowQuiverRefillTask.Phase phase2 = phase;
      boolean matched = isRunning;
      return "running="
         + matched
         + " state="
         + phase2
         + " mode="
         + fullQuiverOption2
         + " arrowType="
         + text
         + " arrowCount="
         + text2
         + " checkSlot="
         + text3
         + " drainMaterials="
         + flag;
   }

   private void applySettings(ArrowQuiverRefillTask.Settings settings2, int idx) {
      settings = settings2;
      this.setRunning(true);
      phase = ArrowQuiverRefillTask.Phase.CHECKING_ARROW_COUNT;
      indexPrimary = idx;
      contextSecondary.reset();
      tickCounter = 0;
      if (!HotbarSlotStack.INSTANCE.isCount(idx)) {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "arrowrefill-arrowcountcheck", null, 4, null);
      }
   }

   private void updateStatePrimary() {
      Runnable task = settings != null ? settings.getCallback() : null;
      this.updateStateSecondary();
      this.setRunning(false);
      settings = null;
      phase = ArrowQuiverRefillTask.Phase.IDLE;
      fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER;
      enabled = false;
      super.stopTask();
      if (task != null) {
         task.run();
      }
   }

   private void updateStateSecondary() {
      if (indexPrimary != null) {
         int idx = indexPrimary.intValue();
         HotbarSlotStack.INSTANCE.processCount(idx, "arrowrefill-arrowcountcheck");
      }

      indexPrimary = null;
   }

   private boolean canHandleCount(int idx, ArrowQuiverRefillTask.Settings settings2) {
      return idx < 150
         && (!(label != null) || (label.contains(settings2.getArrowType().getLabel())));
   }

   private boolean canHandleItemStack(ItemStack stack) {
      if (!itemSet.contains(SkyBlockItemUtils.resolveText(stack))) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (NebulaRuntime.parseTextSecondary(str).contains("Shortbow")) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning() && phase == ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI) {
         phase = ArrowQuiverRefillTask.Phase.READY;
         context.reset();
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      this.updateStateAux();
      if (this.isRunning()) {
         if (phase == ArrowQuiverRefillTask.Phase.CHECKING_ARROW_COUNT) {
            this.updateStateNext();
         } else if (phase != ArrowQuiverRefillTask.Phase.WAITING_FOR_AUTO_SELL && phase != ArrowQuiverRefillTask.Phase.WAITING_FOR_BAZAAR) {
            if (phase == ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI) {
               if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                  this.applyLabel("GUI did not open in time.");
               }
            } else if (phase == ArrowQuiverRefillTask.Phase.READY && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
               String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
               if (textAlt != null) {
                  textAlt = NebulaRuntime.parseTextSecondary(textAlt);
                  if (textAlt != null) {
                     String str = textAlt;
                     if (str.contains("Abiphone")) {
                        this.updateStateAlt();
                     } else if (str.contains("Forge Arrows")) {
                        this.updateStateFallback();
                     } else if (Objects.equals(str, "Confirm")) {
                        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 11, ClickAction.PRIMARY, null, 4, null);
                        context.reset();
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   static {
      Iterable entries = ArrowQuiverRefillTask.FlintOption.getEntries();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         ArrowQuiverRefillTask.FlintOption flintOption = (ArrowQuiverRefillTask.FlintOption)item;
         list.add(flintOption.getLabel());
      }

      Collection collection = (List)list;
      labelArray = (String[])collection.toArray(new String[0]);
      PATTERN = new Regex("^(.+?) x([\\d,]+)$");
      PATTERN_PRIMARY = new Regex("^Arrows Remaining: ([\\d,]+)$");
      String[] strs = new String[]{"TERMINATOR", "JUJU_SHORTBOW"};
      itemSet = SetsKt.setOf(strs);
      phase = ArrowQuiverRefillTask.Phase.IDLE;
      fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER;
      context = new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS));
      contextPrimary = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
      contextSecondary = new CooldownTimer(DurationKt.toDuration(600, DurationUnit.MILLISECONDS));
   }

   private Integer resolveIndexForItemStack(ItemStack stack) {

      for (String str : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
         MatchResult match = PATTERN_PRIMARY.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
         if (match != null) {
            MatchResult match2 = match;
            return StringsKt.toIntOrNull(((String)match2.getGroupValues().get(1)).replace(",", ""));
         }
      }

      return null;
   }

   public final boolean canHandleSettings(ArrowQuiverRefillTask.Settings settings2) {
      if (this.isRunning()) {
         return true;
      } else {
         Integer intVal = index;
         if (intVal == null) {
            Integer unknownArrowCountShortbowSlot = settings2.getUnknownArrowCountShortbowSlot();
            if (unknownArrowCountShortbowSlot != null) {
               int idx = unknownArrowCountShortbowSlot;
               if (!(0 <= idx) || (idx >= 9)) {
                  return false;
               } else {
                  this.applySettings(settings2, idx);
                  return this.isRunning();
               }
            } else {
               return false;
            }
         } else if (!this.canHandleCount(intVal, settings2)) {
            return false;
         } else {
            this.applyUnit(Unit.INSTANCE, settings2);
            return this.isRunning();
         }
      }
   }

   private void updateStateFallback() {
      boolean flag = false;
      int idx = 0;
      if (settings != null) {
         ArrowQuiverRefillTask.FlintOption arrowType = settings.getArrowType();
         if (arrowType != null) {
            ArrowQuiverRefillTask.FlintOption flintOption;
            label135: {
               flintOption = arrowType;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null && player.containerMenu != null) {
                  ItemStack carried = player.containerMenu.getCarried();
                  if (carried != null) {
                     flag = !carried.isEmpty();
                     break label135;
                  }
               }

               flag = false;
            }

            if (flag) {
               return;
            }

            List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
            if (items2 == null) {
               return;
            }

            List list = items2;
            int index2 = 0;
            Iterator it = list.iterator();

            idx = -1;
            while (it.hasNext()) {

               Object obj = it.next();
               ItemStack stack = (ItemStack)obj;
               if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains(flintOption.getLabel())) {
                  idx = index2;
                  break;
               }

               index2++;
            }

            int index3 = idx;
            if (index3 == -1) {
               this.applyLabel("Could not find " + flintOption.getLabel() + " in Jax's GUI!");
               return;
            }

            ArrowQuiverRefillTask.Ingredient ingredient = flintOption.getIngredient();
            if (ingredient != null && (!(settings != null) || (!settings.isMaterialsFromSacks()))) {
               ArrowQuiverRefillTask.JaxFillQuiverCost jaxFillQuiverCost = this.computeJaxFillQuiverCost((ItemStack)list.get(index3));
               if (jaxFillQuiverCost == null) {
                  this.applyLabel("Could not read Fill Quiver Cost for " + flintOption.getLabel() + ".");
                  return;
               }

               ArrowQuiverRefillTask.JaxFillQuiverCost jaxFillQuiverCost2 = jaxFillQuiverCost;
               if (!StringsKt.equals(jaxFillQuiverCost2.getItemName(), ingredient.getTargetItemName(), true)) {
                  this.applyLabel("Unexpected Fill Quiver Cost for " + flintOption.getLabel() + ": " + jaxFillQuiverCost2.getItemName() + ".");
                  return;
               }

               index2 = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, ingredient.getTargetItemId(), false, 2, null);
               int index4 = SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, ingredient.getTargetItemId(), ingredient.getTargetItemName(), 0, 4, null);
               if (enabled) {
                  if (index2 >= ingredient.getTargetItemsPerArrowStack()) {
                     this.applyCount(index3);
                  } else {
                     this.updateState();
                  }

                  return;
               }

               if (index4 == 0) {
                  if (index2 >= ingredient.getTargetItemsPerArrowStack()) {
                     enabled = true;
                     this.applyCount(index3);
                  } else {
                     this.applyLabel("Inventory is full and there are not enough " + ingredient.getTargetItemName() + " for one " + flintOption.getLabel() + " stack.");
                  }

                  return;
               }

               int index5 = index2 + index4;
               if (index2 >= jaxFillQuiverCost2.getAmount()) {
                  fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER;
                  SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, ClickAction.SECONDARY, null, 4, null);
                  phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI;
                  context.reset();
                  return;
               }

               if (index5 >= jaxFillQuiverCost2.getAmount()) {
                  this.applyFlintOption(flintOption, ingredient, jaxFillQuiverCost2.getAmount(), index2);
                  return;
               }

               if (index5 < ingredient.getTargetItemsPerArrowStack() && index2 < ingredient.getTargetItemsPerArrowStack()) {
                  this.applyLabel("Not enough inventory space to buy materials for one " + flintOption.getLabel() + " stack.");
                  return;
               }

               if (index2 < index5) {
                  this.applyFlintOption(flintOption, ingredient, index5, index2);
                  return;
               }

               this.applyCount(index3);
               return;
            }

            fullQuiverOption = ArrowQuiverRefillTask.FullQuiverOption.FULL_QUIVER;
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, ClickAction.SECONDARY, null, 4, null);
            phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI;
            context.reset();
            return;
         }
      }

      this.applyLabel("No arrow type set!");
   }

   private void handleAbiphone() {
      if (SkyBlockProfileTracker.INSTANCE.isExtendedActive() && SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) != 0) {
         NebulaChatLogger.valueWithDefaults("/call jax", false, 2, null);
      } else {
         String[] strs = new String[]{"Abiphone"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal == null) {
            this.applyLabel("Abiphone not in hotbar and no booster cookie!");
            return;
         }

         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, ((kotlin.jvm.functions.Function0) ArrowQuiverRefillTask::runCallback), 2, null);
      }

      phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI;
      contextPrimary.reset();
   }

   public static final void updateStateExtra() {
      if (INSTANCE.isRunning()) {
         INSTANCE.handleAbiphone();
      }
   }

   private void updateStateAux() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (this.canHandleItemStack(player2.getInventory().getSelectedItem())) {
            ItemStack itemStack = player2.getInventory().getItem(8);
            index = this.resolveIndexForItemStack(itemStack);
            label = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
         }
      }
   }

   private void updateStateNext() {
      if (indexPrimary != null) {
         int idx = indexPrimary;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.updateStatePrimary();
         } else {
            LocalPlayer player2 = player;
            if (!this.canHandleItemStack(player2.getInventory().getItem(idx))) {
               this.updateStatePrimary();
            } else if (player2.getInventory().getSelectedSlot() != idx) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "arrowrefill-arrowcountcheck", null, 4, null);
               contextSecondary.reset();
            } else if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)
               && Objects.equals(player2.getInventory().getItem(8).getItem(), Items.NETHER_STAR)) {
               tickCounter++;
               if (tickCounter > 3) {
                  index = 0;
                  this.updateStateSecondary();
                  this.handleArrowRefill();
               } else {
                  contextSecondary.reset();
               }
            } else if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
               this.updateStateSecondary();
               if (index != null) {
                  int index2 = index;
                  if (settings == null) {
                     this.updateStatePrimary();
                  } else {
                     ArrowQuiverRefillTask.Settings settings2 = settings;
                     if (this.canHandleCount(index2, settings2)) {
                        this.handleArrowRefill();
                     } else {
                        this.updateStatePrimary();
                     }
                  }
               } else {
                  this.updateStatePrimary();
               }
            }
         }
      } else {
         this.updateStatePrimary();
      }
   }

   private void updateStateAlt() {
      int idx = 0;
      List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items2 != null) {
         List list = items2;
         int index2 = 0;
         Iterator it = list.iterator();

         idx = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains("Jax")) {
               idx = index2;
               break;
            }

            index2++;
         }

         int index3 = idx;
         if (index3 == -1) {
            this.applyLabel("Jax not in Abiphone contacts!");
         } else {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, ClickAction.PRIMARY, null, 4, null);
            context.reset();
            phase = ArrowQuiverRefillTask.Phase.WAITING_FOR_GUI;
            contextPrimary.reset();
         }
      }
   }

   public static final class JaxFillQuiverCost {
      public final String itemName;
      public final int amount;

      public final int getAmount() {
         return this.amount;
      }

      public final String getItemName() {
         return this.itemName;
      }

      public JaxFillQuiverCost(String itemName2, int amount2) {
         this.itemName = itemName2;
         this.amount = amount2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ArrowQuiverRefillTask.JaxFillQuiverCost)) {
            return false;
         } else {
            ArrowQuiverRefillTask.JaxFillQuiverCost jaxFillQuiverCost = (ArrowQuiverRefillTask.JaxFillQuiverCost)other;
            return (Objects.equals(this.itemName, jaxFillQuiverCost.itemName)) && (this.amount == jaxFillQuiverCost.amount);
         }
      }

      @Override
      public String toString() {
         return "JaxFillQuiverCost(itemName=" + this.itemName + ", amount=" + this.amount + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.itemName.hashCode();
         return idx * 31 + Integer.hashCode(this.amount);
      }
   }

   public static enum FlintOption {
      FLINT("Flint Arrow", null, 2, null),
      EXPLOSIVE("Explosive Arrow", new ArrowQuiverRefillTask.Ingredient("Enchanted Gunpowder", "ENCHANTED_GUNPOWDER", 2));

      public final String label;
      public final ArrowQuiverRefillTask.Ingredient ingredient;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final ArrowQuiverRefillTask.Ingredient getIngredient() {
         return this.ingredient;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public final String getLabel() {
         return this.label;
      }


      private FlintOption(String label2, ArrowQuiverRefillTask.Ingredient ingredient2) {
         this.label = label2;
         this.ingredient = ingredient2;
      }

      FlintOption(String str, ArrowQuiverRefillTask.Ingredient ingredient2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            ingredient2 = null;
         }

         this(str, ingredient2);
      }
   }

   public static final class Ingredient {
      public final String targetItemName;
      public final String targetItemId;
      public final int targetItemsPerArrowStack;

      public final int getTargetItemsPerArrowStack() {
         return this.targetItemsPerArrowStack;
      }

      public final String getTargetItemId() {
         return this.targetItemId;
      }

      public final String getTargetItemName() {
         return this.targetItemName;
      }

      public Ingredient(String targetItemName2, String targetItemId2, int targetItemsPerArrowStack2) {
         this.targetItemName = targetItemName2;
         this.targetItemId = targetItemId2;
         this.targetItemsPerArrowStack = targetItemsPerArrowStack2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ArrowQuiverRefillTask.Ingredient)) {
            return false;
         } else {
            ArrowQuiverRefillTask.Ingredient ingredient = (ArrowQuiverRefillTask.Ingredient)other;
            if (!Objects.equals(this.targetItemName, ingredient.targetItemName)) {
               return false;
            } else {
               return (Objects.equals(this.targetItemId, ingredient.targetItemId)) && (this.targetItemsPerArrowStack == ingredient.targetItemsPerArrowStack);
            }
         }
      }

      @Override
      public String toString() {
         int targetItemsPerArrowStack2 = this.targetItemsPerArrowStack;
         String targetItemId2 = this.targetItemId;
         String targetItemName2 = this.targetItemName;
         return "Ingredient(targetItemName=" + targetItemName2 + ", targetItemId=" + targetItemId2 + ", targetItemsPerArrowStack=" + targetItemsPerArrowStack2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.targetItemName.hashCode();
         idx = idx * 31 + this.targetItemId.hashCode();
         return idx * 31 + Integer.hashCode(this.targetItemsPerArrowStack);
      }
   }

   public static final class Settings {
      public final ArrowQuiverRefillTask.FlintOption arrowType;
      public final Runnable callback;
      public final Function1 failCallback;
      public final Integer unknownArrowCountShortbowSlot;
      public final boolean materialsFromSacks;
      public static final int COUNT = 8;

      public final ArrowQuiverRefillTask.Settings resolveSettingsForFlintOption(ArrowQuiverRefillTask.FlintOption flintOption, Runnable task, Function1 callback2, Integer intVal, boolean flag) {
         return new ArrowQuiverRefillTask.Settings(flintOption, task, callback2, intVal, flag);
      }

      public static ArrowQuiverRefillTask.Settings copyWithDefaults(
         ArrowQuiverRefillTask.Settings settings2, ArrowQuiverRefillTask.FlintOption flintOption, Runnable task, Function1 callback2, Integer intVal, boolean flag, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            flintOption = settings2.arrowType;
         }

         if ((idx & 2) != 0) {
            task = settings2.callback;
         }

         if ((idx & 4) != 0) {
            callback2 = settings2.failCallback;
         }

         if ((idx & 8) != 0) {
            intVal = settings2.unknownArrowCountShortbowSlot;
         }

         if ((idx & 16) != 0) {
            flag = settings2.materialsFromSacks;
         }

         return settings2.resolveSettingsForFlintOption(flintOption, task, callback2, intVal, flag);
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public Settings(ArrowQuiverRefillTask.FlintOption arrowType2, Runnable callback2, Function1 failCallback2, Integer unknownArrowCountShortbowSlot2, boolean materialsFromSacks2) {
         this.arrowType = arrowType2;
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.unknownArrowCountShortbowSlot = unknownArrowCountShortbowSlot2;
         this.materialsFromSacks = materialsFromSacks2;
      }

      public Settings() {
         this(null, null, null, null, false, 31, null);
      }

      public Settings(ArrowQuiverRefillTask.FlintOption flintOption, Runnable task, Function1 callback2, Integer intVal, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flintOption = ArrowQuiverRefillTask.FlintOption.FLINT;
         }

         if ((idx & 2) != 0) {
            task = null;
         }

         if ((idx & 4) != 0) {
            callback2 = null;
         }

         if ((idx & 8) != 0) {
            intVal = null;
         }

         if ((idx & 16) != 0) {
            flag = false;
         }

         this(flintOption, task, callback2, intVal, flag);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ArrowQuiverRefillTask.Settings)) {
            return false;
         } else {
            ArrowQuiverRefillTask.Settings settings2 = (ArrowQuiverRefillTask.Settings)other;
            if (this.arrowType != settings2.arrowType) {
               return false;
            } else if (!Objects.equals(this.callback, settings2.callback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, settings2.failCallback)) {
               return false;
            } else {
               return (Objects.equals(this.unknownArrowCountShortbowSlot, settings2.unknownArrowCountShortbowSlot)) && (this.materialsFromSacks == settings2.materialsFromSacks);
            }
         }
      }

      @Override
      public String toString() {
         boolean materialsFromSacks2 = this.materialsFromSacks;
         Integer unknownArrowCountShortbowSlot2 = this.unknownArrowCountShortbowSlot;
         Function1 failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         ArrowQuiverRefillTask.FlintOption arrowType2 = this.arrowType;
         return "Settings(arrowType="
            + arrowType2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ", unknownArrowCountShortbowSlot="
            + unknownArrowCountShortbowSlot2
            + ", materialsFromSacks="
            + materialsFromSacks2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.arrowType.hashCode();
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + (this.unknownArrowCountShortbowSlot == null ? 0 : this.unknownArrowCountShortbowSlot.hashCode());
         return idx * 31 + Boolean.hashCode(this.materialsFromSacks);
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public final ArrowQuiverRefillTask.FlintOption getArrowType() {
         return this.arrowType;
      }

      public final boolean isMaterialsFromSacks() {
         return this.materialsFromSacks;
      }

      public final Integer getUnknownArrowCountShortbowSlot() {
         return this.unknownArrowCountShortbowSlot;
      }
   
      public Settings(ArrowQuiverRefillTask.FlintOption flintOption, boolean flag) {
         this(flintOption, (Runnable) null, (kotlin.jvm.functions.Function1) null, (Integer) null, flag, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(ArrowQuiverRefillTask.FlintOption flintOption, Runnable task, kotlin.jvm.functions.Function1 callback2) {
         this(flintOption, task, callback2, (Integer) null, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum Phase {
      IDLE,
      CHECKING_ARROW_COUNT,
      WAITING_FOR_AUTO_SELL,
      WAITING_FOR_GUI,
      READY,
      WAITING_FOR_BAZAAR;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum FullQuiverOption {
      FULL_QUIVER,
      STACKS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
