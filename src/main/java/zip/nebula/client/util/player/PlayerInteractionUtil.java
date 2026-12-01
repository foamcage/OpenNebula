package zip.nebula.client.util.player;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;

public final class PlayerInteractionUtil {
   public static final InteractionResult useItem(InteractionHand interactionHand) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return InteractionResult.FAIL;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return InteractionResult.FAIL;
         } else {
            ClientLevel level2 = level;
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            if (gameMode == null) {
               return InteractionResult.FAIL;
            } else {
               MultiPlayerGameMode multiPlayerGameMode = gameMode;
               if (!multiPlayerGameMode.isDestroying()
                  && !player2.isHandsBusy()
                  && MinecraftAccessor.getInstance().gui.screen() == null
                  && MinecraftAccessor.getInstance().gui.overlay() == null) {
                  ItemStack itemInHand = player2.getItemInHand(interactionHand);
                  if (!itemInHand.isItemEnabled(level2.enabledFeatures())) {
                     return InteractionResult.FAIL;
                  } else {
                     InteractionResult interactionResult = multiPlayerGameMode.useItem(player2, interactionHand);
                     if (interactionResult instanceof Success && ((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
                        player2.swing(interactionHand);
                        MinecraftAccessor.getInstance().gameRenderer.itemInHandRenderer.itemUsed(interactionHand);
                     }

                     return interactionResult;
                  }
               } else {
                  return InteractionResult.FAIL;
               }
            }
         }
      }
   }

   public static InteractionResult useItemDefault(InteractionHand interactionHand, int idx, Object obj) {
      if ((idx & 1) != 0) {
         interactionHand = InteractionHand.MAIN_HAND;
      }

      return useItem(interactionHand);
   }

   public static final InteractionResult interactBlock(BlockHitResult blockHitResult, InteractionHand interactionHand) {
      if (!MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy()) {
         ItemStack itemInHand = MinecraftAccessor.getPlayer().getItemInHand(interactionHand);
         if (!itemInHand.isItemEnabled(MinecraftAccessor.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
         } else {
            int count = itemInHand.getCount();
            InteractionResult interactionResult = MinecraftAccessor.getInstance().gameMode.useItemOn(MinecraftAccessor.getPlayer(), interactionHand, blockHitResult);
            if (interactionResult instanceof Success && ((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
               MinecraftAccessor.getPlayer().swing(interactionHand);
               if (!itemInHand.isEmpty() && (itemInHand.getCount() != count || MinecraftAccessor.getPlayer().hasInfiniteMaterials())) {
                  MinecraftAccessor.getInstance().gameRenderer.itemInHandRenderer.itemUsed(interactionHand);
               }
            }

            return interactionResult;
         }
      } else {
         return InteractionResult.FAIL;
      }
   }

   public static InteractionResult interactBlockDefault(BlockHitResult blockHitResult, InteractionHand interactionHand, int idx, Object obj) {
      if ((idx & 2) != 0) {
         interactionHand = InteractionHand.MAIN_HAND;
      }

      return interactBlock(blockHitResult, interactionHand);
   }

   public static final boolean startDestroyBlock(BlockHitResult blockHitResult) {
      if (!MinecraftAccessor.getPlayer().isUsingItem()
         && !MinecraftAccessor.getPlayer().isHandsBusy()
         && ((zip.nebula.client.mixins.accessor.MinecraftAccessor)MinecraftAccessor.getInstance()).getMissTime() <= 0) {
         if (MinecraftAccessor.getLevel().getBlockState(blockHitResult.getBlockPos()).isAir()) {
            return false;
         } else if (new ClickInteractionEvent.StartAttack(blockHitResult).postEvent()) {
            return false;
         } else if (MinecraftAccessor.getInstance().gameMode.isSpectator()) {
            return false;
         } else {
            ItemStack itemInHand = MinecraftAccessor.getPlayer().getItemInHand(InteractionHand.MAIN_HAND);
            if (itemInHand.isItemEnabled(MinecraftAccessor.getLevel().enabledFeatures())
               && !MinecraftAccessor.getPlayer().cannotAttackWithItem(itemInHand, 0)
               && !itemInHand.has(DataComponents.PIERCING_WEAPON)) {
               MinecraftAccessor.getInstance().gameMode.startDestroyBlock(blockHitResult.getBlockPos(), blockHitResult.getDirection());
               MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static final InteractionResult interactEntity(EntityHitResult entityHitResult, InteractionHand interactionHand) {
      if (!MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy()) {
         if (!MinecraftAccessor.getPlayer().getItemInHand(interactionHand).isItemEnabled(MinecraftAccessor.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
         } else if (!MinecraftAccessor.getLevel().getWorldBorder().isWithinBounds(entityHitResult.getEntity().blockPosition())) {
            return InteractionResult.FAIL;
         } else {
            InteractionResult interactionResult = MinecraftAccessor.getInstance().gameMode.interact(MinecraftAccessor.getPlayer(), entityHitResult.getEntity(), entityHitResult, interactionHand);
            if (interactionResult instanceof Success && ((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
               MinecraftAccessor.getPlayer().swing(interactionHand);
            }

            return interactionResult;
         }
      } else {
         return InteractionResult.FAIL;
      }
   }

   public static InteractionResult interactEntityDefault(EntityHitResult entityHitResult, InteractionHand interactionHand, int idx, Object obj) {
      if ((idx & 2) != 0) {
         interactionHand = InteractionHand.MAIN_HAND;
      }

      return interactEntity(entityHitResult, interactionHand);
   }

   public static final boolean attackEntity(Entity entity) {
      if (MinecraftAccessor.getPlayer().isHandsBusy()) {
         return false;
      } else if (MinecraftAccessor.getInstance().gameMode.isSpectator()) {
         MinecraftAccessor.getInstance().gameMode.spectate(entity);
         return true;
      } else {
         ItemStack itemInHand = MinecraftAccessor.getPlayer().getItemInHand(InteractionHand.MAIN_HAND);
         if (itemInHand.isItemEnabled(MinecraftAccessor.getLevel().enabledFeatures()) && !MinecraftAccessor.getPlayer().cannotAttackWithItem(itemInHand, 0)) {
            PiercingWeapon piercingWeapon = (PiercingWeapon)itemInHand.get(DataComponents.PIERCING_WEAPON);
            if (piercingWeapon != null) {
               MinecraftAccessor.getInstance().gameMode.piercingAttack(piercingWeapon);
            } else {
               MinecraftAccessor.getInstance().gameMode.attack(MinecraftAccessor.getPlayer(), entity);
            }

            MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
            return true;
         } else {
            return false;
         }
      }
   }
}
