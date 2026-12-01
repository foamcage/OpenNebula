package zip.nebula.client.mixins.accessor;

import java.util.Set;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({AbstractContainerScreen.class})
public interface AbstractContainerScreenAccessor {
   @Accessor("leftPos")
   int nebulaClient$getLeftPos();

   @Accessor("leftPos")
   void nebulaClient$setLeftPos(int idx);

   @Accessor("topPos")
   int nebulaClient$getTopPos();

   @Accessor("topPos")
   void nebulaClient$setTopPos(int idx);

   @Accessor("imageWidth")
   int nebulaClient$getImageWidth();

   @Accessor("imageHeight")
   int nebulaClient$getImageHeight();

   @Accessor("hoveredSlot")
   @Nullable
   Slot nebulaClient$getHoveredSlot();

   @Accessor("titleLabelX")
   int nebulaClient$getTitleLabelX();

   @Accessor("titleLabelY")
   int nebulaClient$getTitleLabelY();

   @Accessor("inventoryLabelX")
   int nebulaClient$getInventoryLabelX();

   @Accessor("inventoryLabelY")
   int nebulaClient$getInventoryLabelY();

   @Accessor("playerInventoryTitle")
   Component nebulaClient$getPlayerInventoryTitle();

   @Accessor("quickCraftSlots")
   Set nebulaClient$getQuickCraftSlots();

   @Accessor("isQuickCrafting")
   boolean nebulaClient$isQuickCrafting();
}
