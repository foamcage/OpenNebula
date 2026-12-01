package zip.nebula.client.event;

import java.util.Objects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.GetServerStructuresPacket;

/** Consolidated WorldEvents family. */
public final class WorldEvents {
    private WorldEvents() {}

    public static abstract class ClientWorldEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }

       public static final class Join extends ClientWorldEvent {
       }

       public static final class Leave extends ClientWorldEvent {
       }
    }

    public static final class WorldChangeEvent extends ClientEvent implements DispatchableEvent {
       public final ClientLevel world;

       public final ClientLevel getWorld() {
          return this.world;
       }

       public WorldChangeEvent(ClientLevel world2) {
          this.world = world2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof WorldChangeEvent)) {
             return false;
          } else {
             WorldChangeEvent worldChangeEvent = (WorldChangeEvent)other;
             return Objects.equals(this.world, worldChangeEvent.world);
          }
       }

       @Override
       public String toString() {
          return "WorldChangeEvent(world=" + this.world + ")";
       }

       @Override
       public int hashCode() {
          return this.world == null ? 0 : this.world.hashCode();
       }
    }

    public static abstract class ChunkEvent extends ClientEvent implements DispatchableEvent {
       public final ClientLevel clientLevel;
       public final LevelChunk worldChunk;

       public final LevelChunk getChunk() {
          return this.worldChunk;
       }

       public final ClientLevel getLevel() {
          return this.clientLevel;
       }

       public ChunkEvent(ClientLevel clientLevel2, LevelChunk worldChunk2) {
          this.clientLevel = clientLevel2;
          this.worldChunk = worldChunk2;
       }

       public static final class Load extends ChunkEvent {

          public Load(ClientLevel level, LevelChunk levelChunk) {
             super(level, levelChunk);
          }
       }

       public static final class Unload extends ChunkEvent {

          public Unload(ClientLevel level, LevelChunk levelChunk) {
             super(level, levelChunk);
          }
       }
    }

    public static final class BlockBreakEvent extends ClientEvent {
       public final BlockPos blockPos;
       public final BlockState blockState;

       public BlockBreakEvent(BlockPos blockPos2, BlockState blockState2) {
          this.blockPos = blockPos2;
          this.blockState = blockState2;
       }

       public final BlockState getBlockState() {
          return this.blockState;
       }

       public final BlockPos getBlockPos() {
          return this.blockPos;
       }
    }

    public static abstract class BlockUpdateEvent extends ClientEvent {
       public final ClientLevel level;
       public final BlockPos pos;
       public final BlockState oldState;
       public final BlockState newState;




       public final BlockPos getPos() {
          return this.pos;
       }

       public final BlockState getNewState() {
          return this.newState;
       }

       public BlockUpdateEvent(
          ClientLevel level2,
          BlockPos pos2,
          BlockState oldState2,
          BlockState newState2
       ) {
          this.level = level2;
          this.pos = pos2;
          this.oldState = oldState2;
          this.newState = newState2;
       }



       public final ClientLevel getLevel() {
          return this.level;
       }

       public final BlockState getOldState() {
          return this.oldState;
       }


       public static final class Changed extends BlockUpdateEvent {

          public Changed(
             ClientLevel level2,
             BlockPos pos2,
             BlockState blockState,
             BlockState blockState2
          ) {
             super(level2, pos2, blockState, blockState2);
          }
       }
    }

    public static final class SoundPlayEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final SoundInstance sound;
       public final float volume;
       public final float pitch;
       public static final int STABILITY = 8;

       public final float getPitch() {
          return this.pitch;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public final SoundInstance getSound() {
          return this.sound;
       }

       public final float getVolume() {
          return this.volume;
       }

       public SoundPlayEvent(SoundInstance sound2, float volume2, float pitch2) {
          this.sound = sound2;
          this.volume = volume2;
          this.pitch = pitch2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof SoundPlayEvent)) {
             return false;
          } else {
             SoundPlayEvent soundPlayEvent = (SoundPlayEvent)other;
             if (!Objects.equals(this.sound, soundPlayEvent.sound)) {
                return false;
             } else {
                return !(Float.compare(this.volume, soundPlayEvent.volume) != 0) && (Float.compare(this.pitch, soundPlayEvent.pitch) == 0);
             }
          }
       }

       @Override
       public String toString() {
          float pitch2 = this.pitch;
          float volume2 = this.volume;
          SoundInstance sound2 = this.sound;
          return "SoundPlayEvent(sound=" + sound2 + ", volume=" + volume2 + ", pitch=" + pitch2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.sound.hashCode();
          idx = idx * 31 + Float.hashCode(this.volume);
          return idx * 31 + Float.hashCode(this.pitch);
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }
    }

    public static final class GetStructuresEvent extends ClientEvent implements DispatchableEvent {
       public final GetServerStructuresPacket packet;

       public final GetServerStructuresPacket getPacket() {
          return this.packet;
       }

       public GetStructuresEvent(GetServerStructuresPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof GetStructuresEvent)) {
             return false;
          } else {
             GetStructuresEvent getStructuresEvent = (GetStructuresEvent)other;
             return Objects.equals(this.packet, getStructuresEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "GetStructuresEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static final class EntityDeathEvent extends ClientEvent implements DispatchableEvent {
       public final LivingEntity entity;

       public final LivingEntity getEntity() {
          return this.entity;
       }

       public EntityDeathEvent(LivingEntity entity2) {
          this.entity = entity2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof EntityDeathEvent)) {
             return false;
          } else {
             EntityDeathEvent entityDeathEvent = (EntityDeathEvent)other;
             return Objects.equals(this.entity, entityDeathEvent.entity);
          }
       }

       @Override
       public String toString() {
          return "EntityDeathEvent(entity=" + this.entity + ")";
       }

       @Override
       public int hashCode() {
          return this.entity.hashCode();
       }
    }

    public static final class EntityTrackEvent extends ClientEvent {
       public final Entity entity;

       public final Entity getEntity() {
          return this.entity;
       }

       public EntityTrackEvent(Entity entity2) {
          this.entity = entity2;
       }
    }

    public static abstract class MobEffectUpdateEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate context = new CancellableDelegate();
       public static final int COUNT = ClientEvent.COUNT | CancellableDelegate.COUNT;

       @Override
       public boolean isCancelled() {
          return this.context.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.context.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.context.cancel();
       }

       public static final class Added extends MobEffectUpdateEvent {
          public final MobEffectInstance effect;
          public final Entity sourceEntity;
          public static final int COUNT = 8;

          public final MobEffectInstance getEffect() {
             return this.effect;
          }

          public Added(MobEffectInstance effect2, Entity sourceEntity2) {
             this.effect = effect2;
             this.sourceEntity = sourceEntity2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof MobEffectUpdateEvent.Added)) {
                return false;
             } else {
                MobEffectUpdateEvent.Added added = (MobEffectUpdateEvent.Added)other;
                return (Objects.equals(this.effect, added.effect)) && (Objects.equals(this.sourceEntity, added.sourceEntity));
             }
          }

          @Override
          public String toString() {
             return "Added(effect=" + this.effect + ", sourceEntity=" + this.sourceEntity + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.effect.hashCode();
             return idx * 31 + (this.sourceEntity == null ? 0 : this.sourceEntity.hashCode());
          }
       }
    }

    public static final class PlayerVelocityDirectionEvent extends ClientEvent implements DispatchableEvent {
       public float yaw;

       public final float getYaw() {
          return this.yaw;
       }

       public PlayerVelocityDirectionEvent(float yaw2) {
          this.yaw = yaw2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof PlayerVelocityDirectionEvent)) {
             return false;
          } else {
             PlayerVelocityDirectionEvent playerVelocityDirectionEvent = (PlayerVelocityDirectionEvent)other;
             return Float.compare(this.yaw, playerVelocityDirectionEvent.yaw) == 0;
          }
       }

       @Override
       public String toString() {
          return "PlayerVelocityDirectionEvent(yaw=" + this.yaw + ")";
       }

       @Override
       public int hashCode() {
          return Float.hashCode(this.yaw);
       }
    }
}
