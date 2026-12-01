package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Map;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class PresetDiffPlan {
   public final Map slotTargets;
   public final boolean complete;
   public final int estimatedMoves;
   public static final int COMPOSE_STABILITY = 8;

   public final boolean needsItemAtSlot(StorageOverlayEntry storageOverlayEntry, ItemStack stack, ItemStackKey itemStackKey) {
      PresetSlotTarget presetSlotTarget = (PresetSlotTarget)this.slotTargets.get(storageOverlayEntry);
      if (presetSlotTarget == null) {
         return false;
      } else {
         PresetSlotTarget presetSlotTarget2 = presetSlotTarget;
         if (!Objects.equals(presetSlotTarget2.getItemKey(), itemStackKey)) {
            return false;
         } else {
            return (stack.isEmpty()) || (!Objects.equals(ItemStackKey.COMPANION.of(stack), itemStackKey) || stack.getCount() < presetSlotTarget2.getDesiredCount());
         }
      }
   }

   public final Map getSlotTargets() {
      return this.slotTargets;
   }

   public final boolean shouldClearSlot(StorageOverlayEntry storageOverlayEntry, ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else {
         PresetSlotTarget presetSlotTarget = (PresetSlotTarget)this.slotTargets.get(storageOverlayEntry);
         if (presetSlotTarget == null) {
            return false;
         } else {
            PresetSlotTarget presetSlotTarget2 = presetSlotTarget;
            return presetSlotTarget2.getItemKey() == null || !Objects.equals(presetSlotTarget2.getItemKey(), ItemStackKey.COMPANION.of(stack));
         }
      }
   }

   public final int getEstimatedMoves() {
      return this.estimatedMoves;
   }

   public PresetDiffPlan(Map slotTargets2, boolean complete2, int estimatedMoves2) {
      this.slotTargets = slotTargets2;
      this.complete = complete2;
      this.estimatedMoves = estimatedMoves2;
   }

   public final boolean isComplete() {
      return this.complete;
   }
}
