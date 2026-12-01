package zip.nebula.client.util.inventory;

import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.util.player.MinecraftAccessor;


public final class HotbarSwapGuard {
   public final String ownerTag;
   public Integer activeSlot;
   public Integer releasingSlot;

   public final boolean isHoldingOrReleasing() {
      return this.activeSlot != null || this.releasingSlot != null;
   }

   public final boolean isAwaitingRelease() {
      if (this.releasingSlot != null) {
         int releasingSlot2 = this.releasingSlot;
         boolean flag = !HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty() || !HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty();
         if (!HotbarSwapManager.INSTANCE.isState()
            && (!flag || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != releasingSlot2 || HotbarSlotStack.INSTANCE.isCount(releasingSlot2))) {
            this.releasingSlot = null;
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public final boolean canAcquireSlot() {
      return !ActionLockRegistry.INSTANCE.isAnyLockActive() && HotbarSlotStack.INSTANCE.getTaskQueue().size() + HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().size() <= 1;
   }

   public final void pushSlot(int activeSlot2) {
      this.activeSlot = activeSlot2;
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, activeSlot2, this.ownerTag, null, 4, null);
   }

   public final Integer getActiveSlot() {
      return this.activeSlot;
   }

   public HotbarSwapGuard(String ownerTag2) {
      this.ownerTag = ownerTag2;
   }

   public final void forceClear() {
      this.releaseSlot();
      this.releasingSlot = null;
   }

   public final boolean isSlotSelected() {
      Integer activeSlot2 = this.activeSlot;
      return activeSlot2 != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == activeSlot2 && !HotbarSwapManager.INSTANCE.isState();
   }

   public final void releaseSlot() {
      if (this.activeSlot != null) {
         int idx = this.activeSlot.intValue();
         HotbarSlotStack.INSTANCE.processCount(idx, this.ownerTag);
         this.releasingSlot = idx;
      }

      this.activeSlot = null;
   }
}
