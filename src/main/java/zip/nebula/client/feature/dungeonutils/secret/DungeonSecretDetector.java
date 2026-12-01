package zip.nebula.client.feature.dungeonutils.secret;

import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonBatDetectedEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretCollectedEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
public final class DungeonSecretDetector {
   public static final DungeonSecretDetector INSTANCE = new DungeonSecretDetector();
   public static final List items;
   public static final Set trackedSet = new LinkedHashSet();
   public static final Set secondaryTrackedSet = new LinkedHashSet();

   private void updateBlockPos(BlockPos pos, BlockState blockState) {
      LevelChunk levelChunk = DungeonRoomCatalog.INSTANCE.resolveLevelChunk(pos.getX(), pos.getZ());
      if (levelChunk != null) {
         LevelChunk levelChunk2 = levelChunk;
         Block block = levelChunk2.getBlockState(pos).getBlock();
         if (Objects.equals(block, Blocks.TRAPPED_CHEST) && blockState.isAir()) {
            this.updateSecondaryTracked(pos, DungeonSecretKind.CHEST);
         } else if (Objects.equals(block, Blocks.PLAYER_HEAD) && !Objects.equals(blockState.getBlock(), Blocks.PLAYER_HEAD)) {
            DungeonSecretKind dungeonSecretKind = this.resolveChest(pos);
            if (dungeonSecretKind != null) {
               DungeonSecretKind dungeonSecretKind2 = dungeonSecretKind;
               INSTANCE.updateSecondaryTracked(pos, dungeonSecretKind2);
            }
         }
      }
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && !pre.isCancelled()) {
         Packet packet = pre.getPacket();
         switch ((Object) (packet)) {
            case ClientboundSoundPacket _ -> {
      String trimmed = KotlinStringUtils.substringAfter(((ClientboundSoundPacket)packet).getSound().getRegisteredName(), ':');
      Vec3 vec = new Vec3(((ClientboundSoundPacket)packet).getX(), ((ClientboundSoundPacket)packet).getY(), ((ClientboundSoundPacket)packet).getZ());
      if (trimmed.startsWith("entity.bat")) {
                  new DungeonBatDetectedEvent(vec).postEvent();
                  if (Objects.equals(trimmed, "entity.bat.death")) {
                     new SecretCollectedEvent(DungeonSecretKind.BAT, vec).postEvent();
                  }
               } else if (Objects.equals(trimmed, "block.chest.open")) {
                  this.updateSecondaryTracked(BlockPos.containing(vec), DungeonSecretKind.CHEST);
               }
            }
            case ClientboundAddEntityPacket _ -> {
      if (!Objects.equals(((ClientboundAddEntityPacket)packet).getType(), EntityTypes.BAT)) {
                  return;
               }
      Vec3 vec2 = new Vec3(
                  ((ClientboundAddEntityPacket)packet).getX(), ((ClientboundAddEntityPacket)packet).getY(), ((ClientboundAddEntityPacket)packet).getZ()
               );
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
                  return;
               }
      LocalPlayer player2 = player;
      if (player2.position().distanceTo(vec2) <= 16.0) {
                  new DungeonBatDetectedEvent(vec2).postEvent();
               }
            }
            case ClientboundTakeItemEntityPacket _ -> {
      ClientLevel level = MinecraftAccessor.getLevel();
      Entity entity = level != null ? level.getEntity(((ClientboundTakeItemEntityPacket)packet).getItemId()) : null;
      ItemEntity itemEntity = entity instanceof ItemEntity ? (ItemEntity)entity : null;
      if (!(entity instanceof ItemEntity)) {
                  return;
               }
      ItemEntity itemEntity2 = itemEntity;
      if (!this.shouldItems(itemEntity2.getItem()) || !trackedSet.add(((ClientboundTakeItemEntityPacket)packet).getItemId())) {
                  return;
               }
      new SecretCollectedEvent(DungeonSecretKind.ITEM, itemEntity2.position(), ((ClientboundTakeItemEntityPacket)packet).getPlayerId()).postEvent();
            }
            case ClientboundBlockUpdatePacket _ -> {
      this.updateBlockPos(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> DungeonSecretDetector.updateBlockPosSecondary((BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }
      }
   }

   public static final void updateBlockPosSecondary(BlockPos pos, BlockState blockState) {
      INSTANCE.updateBlockPos(pos, blockState);
   }

   public final DungeonSecretKind resolveChest(BlockPos pos) {
      String str;
      label61: {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level != null) {
            Optional blockEntity = level.getBlockEntity(pos, BlockEntityTypes.SKULL);
            if (blockEntity != null) {
               SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity.orElse(null);
               if (skullBlockEntity != null) {
                  ResolvableProfile ownerProfile = skullBlockEntity.getOwnerProfile();
                  if (ownerProfile != null) {
                     GameProfile gameProfile = ownerProfile.partialProfile();
                     if (gameProfile != null) {
                        java.util.UUID uuid = gameProfile.id();
                        if (uuid != null) {
                           str = uuid.toString();
                           break label61;
                        }
                     }
                  }
               }
            }
         }

         str = null;
      }

      String text = str;
      if (Objects.equals(text, "2865274b-3097-394e-8149-ec629c72d850")) {
         return DungeonSecretKind.WITHER_ESSENCE;
      } else if (Objects.equals(text, "fed95410-aba1-39df-9b95-1d4f361eb66e")) {
         return DungeonSecretKind.REDSTONE_KEY;
      } else {
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
         if (dungeonRoom != null) {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (unknown != null) {
               DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
               RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
               if (roomTransform != null) {
                  BlockPos pos2 = roomTransform.worldToLocalPos(pos);
                  if (pos2 != null) {
                     BlockPos pos3 = pos2;
                     RoomData.SecretCoords secretCoords = dungeonRoomNameUtil.getRoom().getData().getSecretCoords();
                     return secretCoords.getWither().contains(pos3)
                        ? DungeonSecretKind.WITHER_ESSENCE
                        : (secretCoords.getRedstoneKey().contains(pos3) ? DungeonSecretKind.REDSTONE_KEY : null);
                  }
               }

               return null;
            }
         }

         return null;
      }
   }

   private void updateSecondaryTracked(BlockPos pos, DungeonSecretKind dungeonSecretKind) {
      BlockPos pos2 = pos.immutable();
      if (secondaryTrackedSet.add(TuplesKt.to(pos2, dungeonSecretKind))) {
         new SecretCollectedEvent(dungeonSecretKind, WorldUtils.centerOf(pos2)).postEvent();
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Object player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            Vec3 vec = player2.position();
            double value = 8.0;
            AABB bounds = new AABB(
               vec.x - value - (double)1,
               vec.y - value - (double)1,
               vec.z - value - (double)1,
               vec.x + value + (double)1,
               vec.y + value + (double)1,
               vec.z + value + (double)1
            );
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(
               SequencesKt.filter(sequence, DungeonSecretDetector.SecondaryActionCallback.INSTANCE), new DungeonSecretDetector.ActionCallback(vec, value)
            );
            Iterator it = sequence2.iterator();

            player = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  Bat bat = (Bat)obj;
                  if (!bat.isAlive()) {
                     continue;
                  }

                  player = obj;
                  break;
               }

            Object bat2 = (player);
            if ((Bat)(player) != null) {
               Bat bat3 = ((Bat) bat2);
               new DungeonBatDetectedEvent(bat3.position()).postEvent();
            }
         }
      }
   }

   static {
      String[] strs = new String[]{
         "Health Potion VIII Splash Potion",
         "Health Potion 8 Splash Potion",
         "Healing Potion VIII Splash Potion",
         "Healing Potion 8 Splash Potion",
         "Healing VIII Splash Potion",
         "Healing 8 Splash Potion",
         "Decoy",
         "Inflatable Jerry",
         "Spirit Leap",
         "Trap",
         "Training Weights",
         "Defuse Kit",
         "Dungeon Chest Key",
         "Treasure Talisman",
         "Revive Stone",
         "Architect's First Draft",
         "Karylle's Dairy",
         "Candycomb"
      };
      items = CollectionsKt.listOf(strs);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      trackedSet.clear();
      secondaryTrackedSet.clear();
   }

   public final boolean shouldItems(ItemStack stack) {
      return NebulaRuntime.valueWithDefaultsAlt(stack.getHoverName().getString(), items, false, 2, null);
   }

   public static final class ActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public ActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public static final DungeonSecretDetector.SecondaryActionCallback INSTANCE = new DungeonSecretDetector.SecondaryActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof Bat;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
