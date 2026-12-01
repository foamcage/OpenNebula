package zip.nebula.client.feature.rift.navigation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SimpleNpcTarget;
import zip.nebula.client.skyblock.npc.SkyblockNpcTarget;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.crux.RiftCruxMobType;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerFeature;
public final class RiftDropSellerTask extends SubTaskBase {
   public static final RiftDropSellerTask INSTANCE = new RiftDropSellerTask();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final List ITEMS;
   public static final Set TRACKED_SET;
   public static final Set ACTIVE_TRACKED_SET;
   public static final Set CURRENT_TRACKED_SET;
   public static final CooldownTimer cooldownTimer;
   public static final CooldownTimer activeCooldownTimer;
   public static final SimpleNpcTarget motesGrubber;
   public static RotationHandle rotationHandle;
   public static boolean active;
   public static RiftDropSellerTask.Settings settings;
   public static RiftDropSellerTask.SellerState sellerState;
   public static TimeMark lastMarkedAt;

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      active = false;
   }

   public final String getText() {
      return switch (sellerState) {
         case None -> "Idle";
         case Crafting -> "Crafting Rift Drops";
         case Selling -> "Selling to Grubber";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
         settings = null;
         sellerState = RiftDropSellerTask.SellerState.None;
         active = false;
         this.updateDropSellerNow();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (Objects.equals(textAlt, "Craft Item") || Objects.equals(textAlt, "Motes Grubber")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleResult((Unit)obj, (RiftDropSellerTask.Settings)obj2);
   }

   private void updateDropSeller() {
      if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         CharSequence text = textAlt;
         if (text == null || text.length() == 0) {
            if (CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
               LivingEntity livingEntity = SkyblockNpcTarget.findEntityWithDefaults(motesGrubber, 0.0, 1, null);
               if (livingEntity != null && !((double)MinecraftAccessor.getPlayer().distanceTo(livingEntity) > 3.5)) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  rotationHandle = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new EntityAim(livingEntity, 0.85, 3.5),
                     new AimSettings(((Runnable) RiftDropSellerTask::updateDropSellerDirect)),
                     false,
                     4,
                     null
                  );
                  if (Objects.equals(MinecraftAccessor.getInstance().crosshairPickEntity, livingEntity)) {
                     NebulaChatLogger.logText("Vampire Sell", "Clicked Motes Grubber");
                     InputController.INSTANCE.rightClick();
                     activeCooldownTimer.reset();
                  }
               } else {
                  PathfindingEngine pathfindingEngine;
                  SpatialTarget spatialTarget;
                  label91: {
                     this.updateDropSellerNow();
                     pathfindingEngine = PathfindingEngine.INSTANCE;
                     if (livingEntity != null) {
                        EntityFollowGoal entityFollowGoal = SpatialTargetFactory.fromEntity(livingEntity);
                        if (entityFollowGoal != null) {
                           spatialTarget = entityFollowGoal;
                           break label91;
                        }
                     }

                     spatialTarget = SpatialTargetFactory.fromBlockPos(motesGrubber.getNpcPos());
                  }

                  PathfindingEngine.handlePathfindingEngineAlt(
                     pathfindingEngine,
                     spatialTarget,
                     null,
                     new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> RiftDropSellerTask.handleText((java.lang.String) str)), 3.0),
                     null,
                     10,
                     null
                  );
               }
            }
         } else {
            this.updateDropSellerNow();
            if (!Objects.equals(textAlt, "Motes Grubber")) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            } else if (active) {
               Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
               Iterator it = itemsAlt.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {

                  Object item2 = it.next();
                  IndexedValue indexed2 = (IndexedValue)item2;
                  if (TRACKED_SET.contains(SkyBlockItemUtils.resolveText((ItemStack)indexed2.getValue()))
                     || ACTIVE_TRACKED_SET.contains(
                        StringsKt.trim(NebulaRuntime.parseTextSecondary(((ItemStack)indexed2.getValue()).getHoverName().getString())).toString()
                     )) {
                     obj = item2;
                     break;
                  }
               }

               obj = (IndexedValue)obj;
               if ((IndexedValue)obj == null) {
                  if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                     String text2 = "Vampire Sell";
                     Collection list = new ArrayList();

                     for (Object item : itemsAlt) {
                        IndexedValue indexed3 = (IndexedValue)item;
                        if (!((ItemStack)indexed3.getValue()).isEmpty()) {
                           list.add(item);
                        }
                     }

                     NebulaChatLogger.logText(
                        text2,
                        "Nothing to sell among "
                           + KotlinStdlib.joinToString((List)list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) indexed -> RiftDropSellerTask.formatCharSequence((kotlin.collections.IndexedValue) indexed)), 31)
                     );
                     this.handleTextNow("Inventory is still full after selling Rift drops. Clear space before restarting.");
                  } else {
                     this.stopTask();
                     NebulaChatLogger.processText("Vampire Sell", "Finished selling Rift drops.");
                  }
               } else {
                  IndexedValue indexed4 = (IndexedValue)obj;
                  SkyBlockMenuHelper.INSTANCE.updateCount(indexed4.getIndex(), 1, ContainerInput.PICKUP);
                  cooldownTimer.reset();
               }
            }
         }
      }
   }

   public static final Unit handleText(String str) {
      INSTANCE.handleTextNow("Cannot reach Motes Grubber.");
      return Unit.INSTANCE;
   }

   public static final CharSequence formatCharSequence(IndexedValue indexed) {
      return indexed.getIndex()
         + "="
         + SkyBlockItemUtils.resolveText((ItemStack)indexed.getValue())
         + "/"
         + StringsKt.trim(NebulaRuntime.parseTextSecondary(((ItemStack)indexed.getValue()).getHoverName().getString())).toString();
   }

   private void updateDropSellerNow() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && MinecraftAccessor.getInstance().gui.overlay() == null) {
         if (!VampireSlayerFeature.INSTANCE.isCurrentActive() && !VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive()) {
            switch (sellerState) {
               case None:
                  break;
               case Crafting:
                  this.updateDropSellerFast();
                  break;
               case Selling:
                  this.updateDropSeller();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void handleTextNow(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private void updateDropSellerSafe() {
      sellerState = RiftDropSellerTask.SellerState.Selling;
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      cooldownTimer.reset();
   }

   public static final void updateDropSellerDirect() {
      cooldownTimer.reset();
   }

   public void handleResult(Unit unit, RiftDropSellerTask.Settings settings2) {
      this.stopIfRunning();
      settings = settings2;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      InputController.INSTANCE.releaseAllInputs();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      sellerState = RiftDropSellerTask.SellerState.Crafting;
      cooldownTimer.reset();
      this.setRunning(true);
   }

   @Subscribe
   public final void onAutoItemUseEvent(AutoItemUseEvent autoItemUseEvent) {
      if (autoItemUseEvent.getSource() == AutoItemUseEvent.Source.AUTO_TUBA) {
         if (!this.isRunning()) {
            boolean flag;
            if (lastMarkedAt != null) {
               TimeMark timeMark = lastMarkedAt;
               flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) < 0;
            } else {
               flag = false;
            }

            if (!flag) {
               return;
            }
         }

         autoItemUseEvent.cancel();
      }
   }

   private void updateDropSellerFast() {
      if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (textAlt == null) {
            NebulaChatLogger.valueWithDefaults("/craft", false, 2, null);
            cooldownTimer.reset();
         } else {
            String str = textAlt;
            if (!Objects.equals(str, "Craft Item")) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               cooldownTimer.reset();
            } else if (active) {
               if (!MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
                  if (!SkyBlockMenuHelper.INSTANCE.isMenuReady()) {
                     this.handleTextNow("No inventory space for crafted Rift drops.");
                  } else {
                     cooldownTimer.reset();
                  }
               } else {
                  Integer intVal = this.resolveDropSeller();
                  if (intVal != null) {
                     int idx = intVal;
                     SkyBlockMenuHelper.INSTANCE.updateCount(idx, 0, ContainerInput.PICKUP);
                     cooldownTimer.reset();
                  } else {
                     this.updateDropSellerSafe();
                  }
               }
            }
         }
      }
   }

   static {
      String[] strs = new String[]{"Enchanted Vampiric Melon", "Hemoglass"};
      ITEMS = CollectionsKt.listOf(strs);
      strs = new String[]{"COVEN_SEAL", "HEMOGLASS", "VAMPIRIC_MELON", "ENCHANTED_VAMPIRIC_MELON"};
      Set set = SetsKt.setOf(strs);
      Iterable entries = RiftCruxMobType.getEntries();
      Set set2 = set;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
         list.add(riftCruxMobType.getLabelPrimary());
      }

      TRACKED_SET = SetsKt.plus(set2, (List)list);
      strs = new String[]{"Coven Seal", "Hemoglass", "Vampiric Melon", "Enchanted Vampiric Melon"};
      ACTIVE_TRACKED_SET = SetsKt.setOf(strs);
      Integer[] intVals = new Integer[]{10, 11, 12, 19, 20, 21, 23, 28, 29, 30};
      CURRENT_TRACKED_SET = SetsKt.setOf(intVals);
      cooldownTimer = new CooldownTimer(
         DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
         null
      );
      activeCooldownTimer = new CooldownTimer(
         DurationKt.toDuration(5000, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
         null
      );
      motesGrubber = new SimpleNpcTarget("Motes Grubber", new BlockPos(165, 76, 127));
      sellerState = RiftDropSellerTask.SellerState.None;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (sellerState == RiftDropSellerTask.SellerState.Crafting
            && str.contains("You Supercrafted")) {
            cooldownTimer.reset();
         }

         if (sellerState == RiftDropSellerTask.SellerState.Selling
            && str.startsWith("[NPC] Motes Grubber:")) {
            activeCooldownTimer.reset();
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning()) {
         NebulaChatLogger.logText("Vampire Sell", inventoryOpened.getInventory().getText() + " menu loaded");
         active = true;
         cooldownTimer.reset();
      }
   }

   private Integer resolveDropSeller() {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (!(containerMenu instanceof ChestMenu)) {
         return null;
      } else {
         ChestMenu chestMenu = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null);
         int idx = 0;

         for (int i = chestMenu.getContainer().getContainerSize(); idx < i; idx++) {
            if (!CURRENT_TRACKED_SET.contains(idx)) {
               String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(chestMenu.getContainer().getItem(idx).getHoverName().getString())).toString();
               Iterable iterable = ITEMS;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = iterable.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     String text = (String)obj;
                     if (StringsKt.equals(text, str, true)) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (flag) {
                  return idx;
               }
            }
         }

         return null;
      }
   }

   public static final class Settings {
      public final Function1 failCallback;

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public Settings(Function1 failCallback2) {
         this.failCallback = failCallback2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RiftDropSellerTask.Settings)) {
            return false;
         } else {
            RiftDropSellerTask.Settings settings2 = (RiftDropSellerTask.Settings)other;
            return Objects.equals(this.failCallback, settings2.failCallback);
         }
      }

      @Override
      public String toString() {
         return "Settings(failCallback=" + this.failCallback + ")";
      }

      @Override
      public int hashCode() {
         return this.failCallback.hashCode();
      }
   }

   public static enum SellerState {
      None,
      Crafting,
      Selling;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
