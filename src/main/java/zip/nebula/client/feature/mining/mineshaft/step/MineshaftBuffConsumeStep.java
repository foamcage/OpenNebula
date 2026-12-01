package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MiningConsumablesFeature;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftBuffItemType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHotbarHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftStasherClient;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftBuffConsumeStep extends AbstractMineshaftStep {
   public static final MineshaftBuffConsumeStep.Companion COMPANION = new MineshaftBuffConsumeStep.Companion(null);
   public final MineshaftBuffItemType mineshaftBuffItem;
   public final InventoryTaskManager.Contract.ActionEntry entry;
   public MineshaftStasherClient mineshaftStasherClient;
   public StoragePageKey secondaryEntry;
   public boolean enabled;
   public Boolean flag;
   public MineshaftBuffConsumeStep.MineshaftBuffState altEntry;
   public boolean secondaryEnabled;
   public boolean altEnabled;
   public Long timestamp;
   public boolean fallbackEnabled;
   public int count;
   public boolean extraEnabled;
   public boolean auxEnabled;
   public static long secondaryTimestamp;

   public MineshaftBuffConsumeStep(MineshaftRunState mineshaftRunState, MineshaftBuffItemType mineshaftBuffItem2) {
      super(mineshaftRunState);
      this.mineshaftBuffItem = mineshaftBuffItem2;
      this.entry = new InventoryTaskManager.Contract.ActionEntry(
         (Function1)(this.mineshaftBuffItem == MineshaftBuffItemType.POTATO ? ((kotlin.jvm.functions.Function1) (_a0) -> ((MineshaftBuffConsumeStep.Companion)(COMPANION)).matchesItemStack(((ItemStack) _a0))) : ((kotlin.jvm.functions.Function1) (_a0) -> ((MineshaftBuffConsumeStep.Companion)(COMPANION)).matchesItemStackSecondary(((ItemStack) _a0))))
      );
   }

   @Override
   public boolean isInteractionActive() {
      return this.enabled || ((this.mineshaftStasherClient != null) && (this.mineshaftStasherClient.isEnabled())) || this.auxEnabled;
   }

   @Override
   public void resetTask() {
      this.mineshaftStasherClient = null;
      this.secondaryEntry = null;
      this.enabled = false;
      this.flag = null;
      this.altEntry = null;
      this.secondaryEnabled = false;
      this.altEnabled = false;
      this.timestamp = null;
      this.fallbackEnabled = false;
      this.count = 0;
      this.extraEnabled = false;
      this.auxEnabled = false;
   }

   @Override
   public void stopTask() {
      if (this.mineshaftStasherClient != null) {
         this.mineshaftStasherClient.setText("stopped");
      }

      if (this.altEntry != null) {
         this.altEntry.cancelAction();
      }

      if (this.mineshaftBuffItem == MineshaftBuffItemType.POTION) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      }

      if (this.enabled && this.flag == null) {
         InventoryTaskManager.INSTANCE.stopTask();
      }

      if (COMPANION.isCompanionReady()) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      if (this.auxEnabled && AutoSellFeature.INSTANCE.isActive()) {
         AutoSellFeature.INSTANCE.updateAutoSellNow();
      }

      this.resetTask();
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      if (this.extraEnabled) {
         return this.resolveAuxEnabled();
      } else {
         MineshaftBuffConsumeStep.MineshaftBuffState altEntry2 = this.altEntry;
         if (altEntry2 != null) {
            return this.resolveRunningExtra(altEntry2);
         } else {
            MineshaftStasherClient mineshaftStasherClient2 = this.mineshaftStasherClient;
            if (mineshaftStasherClient2 != null) {
               return this.resolveRunningAlt(mineshaftStasherClient2);
            } else if (!this.enabled) {
               if (!this.shouldConsumeReady()) {
                  return this.skipWithReason("its effect is still active");
               } else if (this.resolveCount() > 0) {
                  if (COMPANION.isCompanionReady()) {
                     SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  }

                  return this.resolveRunningSecondary();
               } else {
                  return this.mineshaftBuffItem == MineshaftBuffItemType.POTATO ? this.resolveRunning() : this.resolveAltEnabled();
               }
            } else {
               if (this.flag != null) {
                  boolean matched = this.flag;
                  MineshaftStepOutcome mineshaftStepOutcome = matched ? this.resolveRunningSecondary() : this.skipWithReason("couldn't move it to the hotbar");
                  if (mineshaftStepOutcome != null) {
                     return mineshaftStepOutcome;
                  }
               }

               return MineshaftStepOutcome.RUNNING;
            }
         }
      }
   }

   private boolean shouldConsumeReady() {
      return switch (this.mineshaftBuffItem) {
         case POTATO -> CooldownTimer.hasElapsedWithDefaults(MiningConsumablesFeature.ConsumableBuff.CHILLED_PRISTINE_POTATO.getCooldownTimer(), false, 1, null);
         case POTION -> System.currentTimeMillis() >= secondaryTimestamp;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private MineshaftStepOutcome resolveRunning() {
      if (!StoragePresetsFeature.INSTANCE.isReadyExtra()) {
         return this.skipWithReason("none in the inventory, and the Storage overlay is off");
      } else {
         Object storageSnapshot = CorpseKeyStorageScanner.INSTANCE.getStorageSnapshot();
         if (storageSnapshot == null) {
            return this.skipWithReason("none in the inventory, and storage is unread");
         } else {
            StorageSnapshotState storageSnapshotState = ((StorageSnapshotState) storageSnapshot);
            if (!storageSnapshotState.isState()) {
               return this.skipWithReason("storage isn't fully read, open your Storage once");
            } else {
               Iterable observableList = storageSnapshotState.getObservableList();
               Iterator it = observableList.iterator();

               storageSnapshot = null;
               while (it.hasNext()) {

                  Object obj = it.next();
                  StoragePageKey storagePageKey = (StoragePageKey)obj;
                  List list = (List)storageSnapshotState.getObservableMap().get(storagePageKey);
                  boolean matched;
                  if (list != null) {
                     Iterable iterable = list;
                     InventoryTaskManager.Contract.ActionEntry entry2 = this.entry;
                     boolean matched2;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        matched2 = false;
                     } else {
                        Iterator it2 = iterable.iterator();

                        matched2 = false;
                        while (it2.hasNext()) {

                           Object item = it2.next();
                           ItemStack stack = (ItemStack)item;
                           if (entry2.matchesStack(stack)) {
                              matched2 = true;
                              break;
                           }
                        }
                     }

                     matched = matched2;
                  } else {
                     matched = false;
                  }

                  if (matched) {
                     storageSnapshot = obj;
                     break;
                  }
               }

               Object storagePageKey2 = (storageSnapshot);
               if ((StoragePageKey)(storageSnapshot) == null) {
                  return this.skipWithReason("none in the inventory or storage");
               } else {
                  StoragePageKey storagePageKey3 = ((StoragePageKey) storagePageKey2);
                  String str = this.resolveText();
                  if (str != null) {
                     return this.resolveCount(str);
                  } else {
                     boolean matched3 = storagePageKey3.getType() == StorageContainerKind.BACKPACK;
                     this.secondaryEntry = matched3 ? storagePageKey3 : null;
                     this.mineshaftStasherClient = new MineshaftStasherClient(CollectionsKt.listOf(new BackpackStorageTask.ActionEntry("Chilled Pristine Potato", storagePageKey3, ((kotlin.jvm.functions.Function1) (_a0) -> ((InventoryTaskManager.Contract.ActionEntry)(this.entry)).matchesStack(((ItemStack) _a0))))));
                     return MineshaftStepOutcome.RUNNING;
                  }
               }
            }
         }
      }
   }

   private MineshaftStepOutcome resolveAltEnabled() {
      int idx = 0;
      if (!this.altEnabled) {
         String str = this.resolveText();
         if (str != null) {
            return this.resolveCount(str);
         } else {
            this.altEnabled = true;
            this.count = 0;
            NebulaChatLogger.valueWithDefaults("/potionbag", false, 2, null);
            return MineshaftStepOutcome.RUNNING;
         }
      } else if (!COMPANION.isCompanionReady()) {
         if (MinecraftAccessor.getInstance().gui.screen() != null) {
            return this.resolveRunning(SkyBlockMenuHelper.INSTANCE.getTextAlt() + " opened instead of the Potion Bag");
         } else {
            this.count++;
            return this.count >= 60 ? this.skipWithReason("the Potion Bag didn't open") : MineshaftStepOutcome.RUNNING;
         }
      } else {
         long tick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         long val;
         if (this.timestamp != null) {
            val = this.timestamp;
         } else {
            long val2 = tick + this.jitterDelay(8L);
            this.timestamp = val2;
            val = val2;
         }

         long val3 = val;
         if (this.fallbackEnabled) {
            this.count++;
            return this.count >= 60 ? this.resolveRunning("the potion didn't come out of the Potion Bag") : MineshaftStepOutcome.RUNNING;
         } else if (tick < val3) {
            return MineshaftStepOutcome.RUNNING;
         } else {
            label76: {
               List items = SkyBlockMenuHelper.INSTANCE.getItems();
               if (items != null) {
                  List list = CollectionsKt.take(items, 45);
                  if (list != null) {
                     List list2 = list;
                     InventoryTaskManager.Contract.ActionEntry entry2 = this.entry;
                     int index = 0;

                     for (Object item : list2) {
                        ItemStack stack = (ItemStack)item;
                        if (entry2.matchesStack(stack)) {
                           idx = index;
                           break label76;
                        }

                        index++;
                     }

                     idx = -1;
                     break label76;
                  }
               }

               idx = -1;
            }

            int index2 = idx;
            if (index2 < 0) {
               return this.resolveRunning("no Cold Resistance Potion in the Potion Bag");
            } else {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(index2, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
               this.fallbackEnabled = true;
               this.count = 0;
               return MineshaftStepOutcome.RUNNING;
            }
         }
      }
   }

   private MineshaftStepOutcome resolveRunning(String str) {
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      return this.skipWithReason(str);
   }

   private MineshaftStepOutcome resolveRunningAlt(MineshaftStasherClient mineshaftStasherClient2) {
      String took = mineshaftStasherClient2.getTook();
      if (took == null) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         String str = took;
         this.mineshaftStasherClient = null;
         if (this.secondaryEnabled) {
            MineshaftBuffConsumeStep mineshaftBuffConsumeStep = this;
            Object text;
            if (this.resolveCount() == 0) {
               text = "used, the rest put back";
            } else {
               Object text2 = str;
               if (((CharSequence) text2).length() == 0) {
                  text = "not put back";
                  mineshaftBuffConsumeStep = this;
               } else {
                  text = ((text2));
               }

               text = "used, the rest stays in the inventory (" + text + ")";
            }

            return mineshaftBuffConsumeStep.completeWithReason(((String) text));
         } else if (this.resolveCount() == 0) {
            MineshaftBuffConsumeStep mineshaftBuffConsumeStep2 = this;
            CharSequence text3 = str;
            Object obj;
            if (text3.length() == 0) {
               obj = "none came out of storage";
               mineshaftBuffConsumeStep2 = this;
            } else {
               obj = text3;
            }

            return mineshaftBuffConsumeStep2.skipWithReason((String)obj);
         } else {
            return this.resolveRunningSecondary();
         }
      }
   }

   private MineshaftStepOutcome resolveRunningSecondary() {
      Iterable intRange = new IntRange(0, 8);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!this.entry.matchesStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
               continue;
            }

            obj = item;
            break;
         }

      Integer intVal = (Integer)obj;
      if (intVal != null) {
         this.altEntry = new MineshaftBuffConsumeStep.MineshaftBuffState(this, intVal, this.resolveCount());
         return MineshaftStepOutcome.RUNNING;
      } else if (this.enabled) {
         return this.skipWithReason("it didn't reach the hotbar");
      } else if (!InteractionChecks.isNoScreenOpen()) {
         return this.resolveCount("a screen is open");
      } else {
         this.enabled = true;
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE, this.entry, MineshaftHotbarHelper.resolveCount(), 0, false, ((kotlin.jvm.functions.Function1) boolVal -> MineshaftBuffConsumeStep.resolveFlag(this, ((java.lang.Boolean) boolVal).booleanValue())), 12, null
         );
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveRunningExtra(MineshaftBuffConsumeStep.MineshaftBuffState mineshaftBuffState) {
      AbstractHeldItemAction.ActionResult actionResult = mineshaftBuffState.stepAction();
      if (Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
         return MineshaftStepOutcome.RUNNING;
      } else if (actionResult instanceof AbstractHeldItemAction.ActionResult.Failed) {
         return this.skipWithReason(((AbstractHeldItemAction.ActionResult.Failed)actionResult).getWhy());
      } else if (Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Done.INSTANCE)) {
         this.altEntry = null;
         this.secondaryEnabled = true;
         if (this.mineshaftBuffItem == MineshaftBuffItemType.POTION) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            secondaryTimestamp = System.currentTimeMillis() + (long)mineshaftBuffState.getSecondaryCount() * 50L;
            this.extraEnabled = SkyBlockMenuHelper.INSTANCE.findCountAlt("Glass Bottle") > 0;
            this.count = 0;
            return this.extraEnabled ? MineshaftStepOutcome.RUNNING : this.completeWithReason("used");
         } else {
            MiningConsumablesFeature.ConsumableBuff.CHILLED_PRISTINE_POTATO.setCooldownTimer(new CooldownTimer(DurationKt.toDuration(1, DurationUnit.HOURS)));
            if (this.secondaryEntry != null) {
               StoragePageKey secondaryEntry2 = this.secondaryEntry;
               StoragePageKey storagePageKey = this.resolveCount() > 0 ? secondaryEntry2 : null;
               if (storagePageKey != null) {
                  StoragePageKey storagePageKey2 = storagePageKey;
                  this.mineshaftStasherClient = new MineshaftStasherClient(
                     CollectionsKt.emptyList(),
                     CollectionsKt.listOf(
                        new BackpackStorageTask.SecondaryActionEntry(
                           "Chilled Pristine Potato", CollectionsKt.listOf(Integer.valueOf(storagePageKey2.getNumber())), ((kotlin.jvm.functions.Function1) (_a0) -> ((InventoryTaskManager.Contract.ActionEntry)(this.entry)).matchesStack(((ItemStack) _a0)))
                        )
                     )
                  );
                  return MineshaftStepOutcome.RUNNING;
               }
            }

            return this.completeWithReason("used");
         }
      } else {
         throw new NoWhenBranchMatchedException();
      }
   }

   private MineshaftStepOutcome resolveAuxEnabled() {
      if (!this.auxEnabled) {
         String str = this.resolveText();
         if (str != null) {
            this.count++;
            return this.count >= 60 ? this.completeWithReason("used, the bottle stays (" + str + ")") : MineshaftStepOutcome.RUNNING;
         } else if (!AutoSellFeature.INSTANCE.hasItems(CollectionsKt.listOf("Glass Bottle"))) {
            return this.completeWithReason("used, Auto Sell doesn't sell the bottle");
         } else {
            this.auxEnabled = true;
            this.count = 0;
            return MineshaftStepOutcome.RUNNING;
         }
      } else if (!AutoSellFeature.INSTANCE.isActive()) {
         return this.completeWithReason(SkyBlockMenuHelper.INSTANCE.findCountAlt("Glass Bottle") == 0 ? "used, the bottle sold" : "used, the bottle stays");
      } else {
         this.count++;
         if (this.count < 200) {
            return MineshaftStepOutcome.RUNNING;
         } else {
            AutoSellFeature.INSTANCE.updateAutoSellNow();
            return this.completeWithReason("used, the bottle sale took over 10 s");
         }
      }
   }

   private String resolveText() {
      String str = MineshaftCorpseKeySelector.INSTANCE.resolveLabelForShaftFacts(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(), this.getMineshaftContext());
      if (str == null) {
         str = !InteractionChecks.isNoScreenOpen()
            ? "a screen is open"
            : (
               !MineshaftCorpseDetector.INSTANCE.isReadyPrimary()
                  ? "commands aren't ready"
                  : (BackpackStorageTask.INSTANCE.isRunning() ? "the backpack stash is busy with another feature" : null)
            );
      }

      return str;
   }

   private MineshaftStepOutcome resolveCount(String str) {
      this.count++;
      return this.count >= 60 ? this.skipWithReason("no quiet moment in 3 s (" + str + ")") : MineshaftStepOutcome.RUNNING;
   }

   private int resolveCount() {
      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      InventoryTaskManager.Contract.ActionEntry entry2 = this.entry;
      Collection list = new ArrayList();

      for (Object item : itemsFallback) {
         ItemStack stack = (ItemStack)item;
         if (entry2.matchesStack(stack)) {
            list.add(item);
         }
      }

      itemsFallback = (List)list;
      int idx = 0;

      for (Object item2 : itemsFallback) {
         ItemStack stack2 = (ItemStack)item2;
         int count2 = stack2.getCount();
         idx += count2;
      }

      return idx;
   }

   public static final Unit resolveFlag(MineshaftBuffConsumeStep mineshaftBuffConsumeStep, boolean flag2) {
      mineshaftBuffConsumeStep.flag = flag2;
      return Unit.INSTANCE;
   }

   public static final int resolveCountAlt(MineshaftBuffConsumeStep mineshaftBuffConsumeStep) {
      return mineshaftBuffConsumeStep.resolveCount();
   }

   public static final MineshaftBuffItemType resolveMineshaftBuff(MineshaftBuffConsumeStep mineshaftBuffConsumeStep) {
      return mineshaftBuffConsumeStep.mineshaftBuffItem;
   }



   


   public final class MineshaftBuffState extends AbstractHeldItemAction {
      public final int count;
      public final int secondaryCount;
      public final Rotation rotation;
      public boolean enabled;
      public final MineshaftBuffConsumeStep this$0;

      public MineshaftBuffState(MineshaftBuffConsumeStep this0, int idx, int count2) {
         super("mineshaft-buff", idx, 100);
         this.this$0 = this0;
         this.count = count2;
         int index;
         label26: {
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
            if (compoundTag != null) {
               ListTag listOrEmpty = compoundTag.getListOrEmpty("effects");
               if (listOrEmpty != null) {
                  CompoundTag compoundOrEmpty = listOrEmpty.getCompoundOrEmpty(0);
                  if (compoundOrEmpty != null) {
                     index = compoundOrEmpty.getIntOr("duration_ticks", 0);
                     break label26;
                  }
               }
            }

            index = 0;
         }

         this.secondaryCount = index;
         Rotation rotation2 = new Rotation(MinecraftAccessor.getPlayer().getYRot(), MinecraftAccessor.getPlayer().getXRot());
         boolean matched = this.canHandleRotation(rotation2);
         Rotation rotation3 = matched ? rotation2 : null;
         if ((matched ? rotation2 : null) == null) {
            rotation3 = new Rotation(MinecraftAccessor.getPlayer().getYRot(), -90.0F);
         }

         this.rotation = rotation3;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      @Override
      public AbstractHeldItemAction.ActionResult tickExecution() {
         if (MineshaftBuffConsumeStep.resolveCountAlt(this.this$0) < this.count) {
            return AbstractHeldItemAction.ActionResult.Done.INSTANCE;
         } else {
            if (!this.enabled) {
               this.enabled = this.rotateTowardTarget(
                  new ViewAim(this.rotation, ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftBuffConsumeStep.MineshaftBuffState.canHandleEntry((MineshaftBuffConsumeStep.MineshaftBuffState)(this), ((zip.nebula.client.util.rotation.core.Rotation) _a0)))), false, ((kotlin.jvm.functions.Function1) obj -> InteractionChecks.plainRightClick(((HitResult)obj)))
               );
            }

            if (this.enabled && MineshaftBuffConsumeStep.resolveMineshaftBuff(this.this$0) == MineshaftBuffItemType.POTION) {
               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
            }

            return AbstractHeldItemAction.ActionResult.Working.INSTANCE;
         }
      }

      @Override
      public String getFailureReason() {
         return this.enabled ? "it wasn't used up" : "the aim didn't settle on a free view";
      }

      private boolean canHandleRotation(Rotation rotation2) {
         return InteractionChecks.plainRightClick(
            RaycastUtil.raycastCombinedByRotationDefault(
               RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation2, 0.0, 0.0, null, false, false, null, 252, null
            )
         );
      }

      public static final boolean canHandleEntry(MineshaftBuffConsumeStep.MineshaftBuffState mineshaftBuffState, Rotation rotation2) {
         return mineshaftBuffState.canHandleRotation(rotation2);
      }


   }

   public static final class Companion {
      public Companion() {
      }

      public final boolean matchesItemStack(ItemStack stack) {
         return Objects.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "Chilled Pristine Potato");
      }

      public final boolean matchesItemStackSecondary(ItemStack stack) {
         CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
         return Objects.equals(compoundTag != null ? compoundTag.getStringOr("potion", "") : null, "cold_resistance");
      }

      public final boolean isCompanionReady() {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (textAlt != null) {
            textAlt = NebulaRuntime.parseTextSecondary(textAlt);
            if (textAlt != null) {
               return Objects.equals(StringsKt.trim(textAlt).toString(), "Potion Bag");
            }
         }

         return Objects.equals(null, "Potion Bag");
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

}
