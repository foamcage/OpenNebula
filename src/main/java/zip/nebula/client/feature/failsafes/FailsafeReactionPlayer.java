package zip.nebula.client.feature.failsafes;

import java.io.DataInputStream;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.ExceptionsKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeRotationGuard;
public final class FailsafeReactionPlayer {
   public static final FailsafeReactionPlayer INSTANCE = new FailsafeReactionPlayer();
   public static FailsafeReactionPlayer.Metadata entry = new FailsafeReactionPlayer.Metadata(0, 0, "");
   public static List entriesList = CollectionsKt.emptyList();
   public static boolean active;
   public static int count;
   public static int secondaryCount;
   public static boolean enabled = true;
   public static Object state;
   public static double amount;
   public static boolean secondaryActive;
   public static float factor;
   public static float secondaryFactor;
   public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static final CooldownTimer secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static Function0 callback;

   private boolean canHandleBounds(AABB bounds, boolean flag) {
      Double[] doubleVals = new Double[]{bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, null};
      doubleVals[5] = bounds.maxZ;
      Iterable iterable = CollectionsKt.listOf(doubleVals);
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = true;
      } else {
         label71: {
            for (Object item : iterable) {
               double value = ((Number)item).doubleValue();
               if (!(Math.abs(value) <= Double.MAX_VALUE)) {
                  matched = false;
                  break label71;
               }
            }

            matched = true;
         }
      }

      if (matched && !(Math.ceil(bounds.getXsize() + (double)1) * Math.ceil(bounds.getYsize() + (double)1) * Math.ceil(bounds.getZsize() + (double)1) > 4096.0)) {
         for (BlockPos pos : BlockPos.betweenClosed(
            BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ), BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ)
         )) {
            if (!MinecraftAccessor.getLevel().hasChunkAt(pos)) {
               return false;
            }

            if (flag) {
               FluidState fluidState = MinecraftAccessor.getLevel().getFluidState(pos);
               if ((fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA))
                  && (double)((float)pos.getY() + fluidState.getHeight(MinecraftAccessor.getLevel(), pos)) > bounds.minY) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public final float getSecondaryFactor() {
      return secondaryFactor;
   }

   private void updateSecondaryCooldown(FailsafeReactionPlayer.Movement movement) {
      if (CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null) && !MinecraftAccessor.getPlayer().getAbilities().flying) {
         MovementController.OverrideClientInput.INSTANCE
            .setOverrides(
               movement.isForward(), movement.isBackwards(), movement.isLeft(), movement.isRight(), movement.isJump(), movement.isSneak(), movement.isSprint()
            );
      } else {
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
      }

      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
         FailsafeReactionPlayer.Movement orNull = (FailsafeReactionPlayer.Movement)CollectionsKt.getOrNull(entriesList, secondaryCount - 1);
         if (count == 0 && MinecraftAccessor.getInstance().gui.screen() == null) {
            if (movement.isAttack() && (!(orNull != null) || (!orNull.isAttack()))) {
               InputController.INSTANCE.leftClick();
            } else if (movement.isUseItem() && (!(orNull != null) || (!orNull.isUseItem()))) {
               InputController.INSTANCE.rightClick();
            }
         }

         if (movement.isAttack()) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
         } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
         }

         if (movement.isUseItem()) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
         } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         }
      }
   }

   public final float getFactor() {
      return factor;
   }

   public final void setState(boolean flag) {
      state = null;
      FailsafeRotationGuard.INSTANCE.updateSecondaryRotation();
      secondaryCount = 0;
      count = 0;
      secondaryFactor = 0.0F;
      if (active) {
         active = false;
         entriesList = CollectionsKt.emptyList();
         this.updateReactionPlayer();
         NebulaChatLogger.processTextInternal("Playing has been stopped.");
         if (flag) {
            if (callback != null) {
               callback.invoke();
            }
         }

         callback = null;
      } else {
         NebulaChatLogger.processTextPrimary("No recording has been started.");
      }
   }

   private boolean canHandleInput(Input input) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      byte sizeDp = 0;
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      PlayerPhysicsSimulator playerPhysicsSimulator2 = playerPhysicsSimulator;
      double value = 0.0;
      value = amount;
      boolean flag = false;
      flag = playerPhysicsSimulator.isEnabled();
      sizeDp = 60;

      for (int i = 0; i < sizeDp; i++) {
         playerPhysicsSimulator2.setSecondaryFactor(i == 0 ? (input.forward() ? 1.0F : 0.0F) - (input.backward() ? 1.0F : 0.0F) : 0.0F);
         playerPhysicsSimulator2.setAlternateFactor(i == 0 ? (input.left() ? 1.0F : 0.0F) - (input.right() ? 1.0F : 0.0F) : 0.0F);
         playerPhysicsSimulator2.setExtendedEnabled(i == 0 && input.jump());
         playerPhysicsSimulator2.setDirectEnabled(input.shift());
         playerPhysicsSimulator2.setInternalEnabled(playerPhysicsSimulator2.getSecondaryFactor() > 0.0F && !playerPhysicsSimulator2.isDirectEnabled() && (input.sprint() || playerPhysicsSimulator2.isInternalEnabled()));
         AABB boundingBox = playerPhysicsSimulator2.getBoundingBox();
         if (!invokeWithDefaults(INSTANCE, boundingBox.expandTowards(playerPhysicsSimulator2.getSecondaryPosition()).inflate(1.0), false, 2, null)) {
            return false;
         }

         playerPhysicsSimulator2.processTargetExtended();
         if (playerPhysicsSimulator2.getDistanceAlternate() < value - 3.0) {
            return false;
         }

         if (flag && playerPhysicsSimulator2.isEnabled()) {
            value = Math.max(value, playerPhysicsSimulator2.getDistanceAlternate());
         }

         if (!flag && playerPhysicsSimulator2.isEnabled()) {
            value = playerPhysicsSimulator2.getDistanceAlternate();
         }

         flag = playerPhysicsSimulator2.isEnabled();
         if (!INSTANCE.canHandleBounds(boundingBox.minmax(playerPhysicsSimulator2.getBoundingBox()).deflate(0.001), true)) {
            return false;
         }

         if (i > 0 && playerPhysicsSimulator2.isEnabled() && playerPhysicsSimulator2.getSecondaryPosition().horizontalDistance() < 0.02) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (active) {
         if (!MinecraftAccessor.getPlayer().isAlive()
            || MinecraftAccessor.getLevel() != state
            || RouteExecutor.INSTANCE.isRunning()
            || MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
            applyWithDefaults(this, false, 1, null);
         } else if (entriesList.isEmpty()) {
            NebulaChatLogger.logText("Reactions", "Playback stopped because the movement list is empty.");
            NebulaChatLogger.processTextPrimary("Could not play the reaction.");
            applyWithDefaults(this, false, 1, null);
         } else if (MinecraftAccessor.getInstance().gui.screen() == null && (!enabled || !RotationController.INSTANCE.isRunning())) {
            FailsafeReactionPlayer.Movement movement = (FailsafeReactionPlayer.Movement)entriesList.get(secondaryCount);
            this.updateSecondaryCooldown(movement);

            float amount2 = switch (entry.getRotationType()) {
               case 0 -> movement.getYaw() - factor;
               case 1 -> movement.getYaw();
               case 2 -> movement.getYaw() + factor;
               default -> 0.0F;
            };
            FailsafeRotationGuard.INSTANCE.setRotation(new Rotation(amount2, RangesKt.coerceIn(movement.getPitch() - secondaryFactor, -90.0F, 90.0F)));
            if (count == 0 && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
               secondaryFactor *= 0.9F;
            }

            if (count < movement.getDelay()) {
               int idx = count++;
            } else {
               count = 0;
               int index = secondaryCount++;
               if (secondaryCount >= entriesList.size()) {
                  active = false;
                  this.updateReactionPlayer();
                  NebulaChatLogger.processTextSecondary("Playing has been finished.");
                  if (callback != null) {
                     callback.invoke();
                  }

                  callback = null;
               }
            }
         } else {
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            InputController.INSTANCE.releaseAllInputs();
         }
      }
   }

   private static final void updateEnabled() {
      enabled = false;
   }

   public final boolean playReactionFrames(FailsafeReactionDecoder.Recording recording, Function0 action) {
      if (active) {
         NebulaChatLogger.processTextPrimary("The recording is playing already.");
         return true;
      }

      secondaryCount = 0;
      count = 0;
      enabled = true;
      entry = recording.getMetadata();
      entriesList = recording.getMovements();
      FailsafeReactionPlayer.Movement first = (FailsafeReactionPlayer.Movement)CollectionsKt.firstOrNull(entriesList);
      if (first == null) {
         throw new IllegalStateException("No movements found in the recording.".toString());
      }

      MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
      callback = action;
      active = true;
      state = MinecraftAccessor.getLevel();
      amount = MinecraftAccessor.getPlayer().getY() - (double)MinecraftAccessor.getPlayer().fallDistance;
      secondaryActive = false;

      float firstYaw = first.getYaw();
      float playerYaw = MinecraftAccessor.getPlayer().getYRot();
      int rotType = entry.getRotationType();
      if (rotType == 0) {
         factor = Rotation.COMPANION.resolveFactorAlt(Rotation.COMPANION.resolveFactor(firstYaw - playerYaw));
      } else if (rotType == 2) {
         factor = Rotation.COMPANION.resolveFactorSecondary(playerYaw);
      } else {
         factor = 0.0F;
      }

      float initialYaw = switch (rotType) {
         case 0 -> Rotation.COMPANION.getRotationSecondary().getYaw();
         case 1 -> firstYaw;
         case 2 -> firstYaw + factor;
         default -> Rotation.COMPANION.getRotationSecondary().getYaw();
      };
      Rotation targetRotation = new Rotation(initialYaw, first.getPitch());
      RotationSettings settings = new RotationSettings(
         0.0,
         false,
         false,
         null,
         null,
         FailsafeReactionPlayer::updateEnabledSecondary,
         FailsafeReactionPlayer::updateEnabled,
         31,
         null
      );
      RotationController.INSTANCE.processTargetPrimary(targetRotation, settings);
      return true;
   }

   public static boolean invokeWithDefaults(FailsafeReactionPlayer failsafeReactionPlayer, AABB bounds, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return failsafeReactionPlayer.canHandleBounds(bounds, flag);
   }

   public static final String resolveText(FailsafeReactionPlayer failsafeReactionPlayer, DataInputStream dataInputStream) {
      return failsafeReactionPlayer.resolveText(dataInputStream);
   }

   public final void setSecondaryFactor(float floatVal) {
      secondaryFactor = floatVal;
   }

   public final boolean isActive() {
      return active;
   }

   public final Input resolveActive(Input input) {
      if (!active && !FailsafeReactionEngine.INSTANCE.isActive()) {
         return input;
      } else {
         Input input2 = new Input(false, false, false, false, false, input.shift(), false);
         if (!FailsafeReactionEngine.INSTANCE.isActive()
            && MinecraftAccessor.getPlayer() != null
            && MinecraftAccessor.getLevel() == state
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getPlayer().isAlive()
            && !MinecraftAccessor.getPlayer().getAbilities().flying
            && !secondaryActive) {
            if (MinecraftAccessor.getPlayer().onGround()) {
               amount = MinecraftAccessor.getPlayer().getY();
            }

            Input input3;
            try {
               input3 = this.canHandleInput(input) ? input : input2;
            } catch (Exception ex) {
               secondaryActive = true;
               NebulaChatLogger.logText("Reactions", "Movement prediction failed: " + ExceptionsKt.stackTraceToString(ex));
               input3 = input2;
            }

            return input3;
         } else {
            return input2;
         }
      }
   }

   public final void setFactor(float floatVal) {
      factor = floatVal;
   }

private static final void updateEnabledSecondary() {
      enabled = false;
   }

   public static void applyWithDefaults(FailsafeReactionPlayer failsafeReactionPlayer, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      failsafeReactionPlayer.setState(flag);
   }

   public final FailsafeReactionPlayer.Metadata readReactionStream(DataInputStream dataInputStream) {
      try {
         int priority = dataInputStream.readUnsignedByte();
         int rotationType = dataInputStream.readUnsignedByte();
         String reactionType = this.resolveText(dataInputStream);
         BlockPos skyBlockPos = null;
         String skyBlockIsland = null;

         for (int i = 0; i < 16; i++) {
            dataInputStream.mark(2);
            int tag = dataInputStream.read();
            if (tag < 0 || tag == 255) {
               break;
            }
            if (tag == 0) {
               dataInputStream.readBoolean();
            } else if (tag == 1) {
               if (dataInputStream.readBoolean()) {
                  skyBlockPos = new BlockPos(dataInputStream.readInt(), dataInputStream.readInt(), dataInputStream.readInt());
               }
            } else if (tag == 2) {
               if (dataInputStream.readBoolean()) {
                  skyBlockIsland = this.resolveText(dataInputStream);
               }
            } else {
               dataInputStream.reset();
               break;
            }
         }

         return new FailsafeReactionPlayer.Metadata(priority, rotationType, reactionType, skyBlockPos, skyBlockIsland);
      } catch (Throwable throwable) {
         throw KotlinResultUtils.sneakyThrow(throwable);
      }
   }

   private void updateReactionPlayer() {
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      FailsafeRotationGuard.INSTANCE.updateSecondaryRotation();
   }

   public final CooldownTimer getCooldownTimer() {
      return cooldownTimer;
   }

   private String resolveText(DataInputStream dataInputStream) {
      try {
      byte[] byteVals = new byte[dataInputStream.readUnsignedByte()];
      dataInputStream.readFully(byteVals);
      return StringsKt.decodeToString(byteVals);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final class Metadata {
      public final int priority;
      public final int rotationType;
      public final String reactionType;
      public final BlockPos skyBlockPosition;
      public final String skyBlockIsland;
      public static final int COMPOSE_STABILITY = 8;

      public Metadata(int priority2, int rotationType2, String reactionType2, BlockPos skyBlockPosition2, String skyBlockIsland2) {
         this.priority = priority2;
         this.rotationType = rotationType2;
         this.reactionType = reactionType2;
         this.skyBlockPosition = skyBlockPosition2;
         this.skyBlockIsland = skyBlockIsland2;
      }

      public Metadata(int idx, int index, String str, BlockPos pos, String str2, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 8) != 0) {
            pos = null;
         }

         if ((offset & 16) != 0) {
            str2 = null;
         }

         this(idx, index, str, pos, str2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FailsafeReactionPlayer.Metadata)) {
            return false;
         } else {
            FailsafeReactionPlayer.Metadata metadata = (FailsafeReactionPlayer.Metadata)other;
            if (this.priority != metadata.priority) {
               return false;
            } else if (this.rotationType != metadata.rotationType) {
               return false;
            } else if (!Objects.equals(this.reactionType, metadata.reactionType)) {
               return false;
            } else {
               return (Objects.equals(this.skyBlockPosition, metadata.skyBlockPosition)) && (Objects.equals(this.skyBlockIsland, metadata.skyBlockIsland));
            }
         }
      }

      @Override
      public String toString() {
         String skyBlockIsland2 = this.skyBlockIsland;
         BlockPos skyBlockPosition2 = this.skyBlockPosition;
         String reactionType2 = this.reactionType;
         int rotationType2 = this.rotationType;
         int priority2 = this.priority;
         return "Metadata(priority="
            + priority2
            + ", rotationType="
            + rotationType2
            + ", reactionType="
            + reactionType2
            + ", skyBlockPosition="
            + skyBlockPosition2
            + ", skyBlockIsland="
            + skyBlockIsland2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.priority);
         idx = idx * 31 + Integer.hashCode(this.rotationType);
         idx = idx * 31 + this.reactionType.hashCode();
         idx = idx * 31 + (this.skyBlockPosition == null ? 0 : this.skyBlockPosition.hashCode());
         return idx * 31 + (this.skyBlockIsland == null ? 0 : this.skyBlockIsland.hashCode());
      }

      public final int getRotationType() {
         return this.rotationType;
      }
   
      public Metadata(int idx, int index, String str) {
         this(idx, index, str, (BlockPos) null, (String) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Movement {
      public static final FailsafeReactionPlayer.Movement.Companion COMPANION = new FailsafeReactionPlayer.Movement.Companion(null);
      public final int delay;
      public final boolean forward;
      public final boolean left;
      public final boolean backwards;
      public final boolean right;
      public final boolean sneak;
      public final boolean sprint;
      public final boolean fly;
      public final boolean jump;
      public final boolean attack;
      public final boolean useItem;
      public final float yaw;
      public final float pitch;
      public final boolean onGround;
      public final int hotBarSlot;
      public final String chatMessage;

      public final float getPitch() {
         return this.pitch;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      public final boolean isAttack() {
         return this.attack;
      }

      public final boolean isRight() {
         return this.right;
      }

      public final boolean isLeft() {
         return this.left;
      }

      public final boolean isForward() {
         return this.forward;
      }

      public final int getDelay() {
         return this.delay;
      }

      public Movement(
         int delay2,
         boolean forward2,
         boolean left2,
         boolean backwards2,
         boolean right2,
         boolean sneak2,
         boolean sprint2,
         boolean fly2,
         boolean jump2,
         boolean attack2,
         boolean useItem2,
         float yaw2,
         float pitch2,
         boolean onGround2,
         int hotBarSlot2,
         String chatMessage2
      ) {
         this.delay = delay2;
         this.forward = forward2;
         this.left = left2;
         this.backwards = backwards2;
         this.right = right2;
         this.sneak = sneak2;
         this.sprint = sprint2;
         this.fly = fly2;
         this.jump = jump2;
         this.attack = attack2;
         this.useItem = useItem2;
         this.yaw = yaw2;
         this.pitch = pitch2;
         this.onGround = onGround2;
         this.hotBarSlot = hotBarSlot2;
         this.chatMessage = chatMessage2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FailsafeReactionPlayer.Movement)) {
            return false;
         } else {
            FailsafeReactionPlayer.Movement movement = (FailsafeReactionPlayer.Movement)other;
            if (this.delay != movement.delay) {
               return false;
            } else if (this.forward != movement.forward) {
               return false;
            } else if (this.left != movement.left) {
               return false;
            } else if (this.backwards != movement.backwards) {
               return false;
            } else if (this.right != movement.right) {
               return false;
            } else if (this.sneak != movement.sneak) {
               return false;
            } else if (this.sprint != movement.sprint) {
               return false;
            } else if (this.fly != movement.fly) {
               return false;
            } else if (this.jump != movement.jump) {
               return false;
            } else if (this.attack != movement.attack) {
               return false;
            } else if (this.useItem != movement.useItem) {
               return false;
            } else if (Float.compare(this.yaw, movement.yaw) != 0) {
               return false;
            } else if (Float.compare(this.pitch, movement.pitch) != 0) {
               return false;
            } else if (this.onGround != movement.onGround) {
               return false;
            } else {
               return !(this.hotBarSlot != movement.hotBarSlot) && (Objects.equals(this.chatMessage, movement.chatMessage));
            }
         }
      }

      @Override
      public String toString() {
         String chatMessage2 = this.chatMessage;
         int hotBarSlot2 = this.hotBarSlot;
         boolean onGround2 = this.onGround;
         float pitch2 = this.pitch;
         float yaw2 = this.yaw;
         boolean useItem2 = this.useItem;
         boolean attack2 = this.attack;
         boolean jump2 = this.jump;
         boolean fly2 = this.fly;
         boolean sprint2 = this.sprint;
         boolean sneak2 = this.sneak;
         boolean right2 = this.right;
         boolean backwards2 = this.backwards;
         boolean left2 = this.left;
         boolean forward2 = this.forward;
         int delay2 = this.delay;
         return "Movement(delay="
            + delay2
            + ", forward="
            + forward2
            + ", left="
            + left2
            + ", backwards="
            + backwards2
            + ", right="
            + right2
            + ", sneak="
            + sneak2
            + ", sprint="
            + sprint2
            + ", fly="
            + fly2
            + ", jump="
            + jump2
            + ", attack="
            + attack2
            + ", useItem="
            + useItem2
            + ", yaw="
            + yaw2
            + ", pitch="
            + pitch2
            + ", onGround="
            + onGround2
            + ", hotBarSlot="
            + hotBarSlot2
            + ", chatMessage="
            + chatMessage2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.delay);
         idx = idx * 31 + Boolean.hashCode(this.forward);
         idx = idx * 31 + Boolean.hashCode(this.left);
         idx = idx * 31 + Boolean.hashCode(this.backwards);
         idx = idx * 31 + Boolean.hashCode(this.right);
         idx = idx * 31 + Boolean.hashCode(this.sneak);
         idx = idx * 31 + Boolean.hashCode(this.sprint);
         idx = idx * 31 + Boolean.hashCode(this.fly);
         idx = idx * 31 + Boolean.hashCode(this.jump);
         idx = idx * 31 + Boolean.hashCode(this.attack);
         idx = idx * 31 + Boolean.hashCode(this.useItem);
         idx = idx * 31 + Float.hashCode(this.yaw);
         idx = idx * 31 + Float.hashCode(this.pitch);
         idx = idx * 31 + Boolean.hashCode(this.onGround);
         idx = idx * 31 + Integer.hashCode(this.hotBarSlot);
         return idx * 31 + (this.chatMessage == null ? 0 : this.chatMessage.hashCode());
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final boolean isUseItem() {
         return this.useItem;
      }

      public final boolean isJump() {
         return this.jump;
      }

      public final boolean isBackwards() {
         return this.backwards;
      }

      public static final class Companion {
         public Companion() {
         }

         public final FailsafeReactionPlayer.Movement resolveEntry(DataInputStream dataInputStream) {
      try {
            return new FailsafeReactionPlayer.Movement(
               dataInputStream.readUnsignedByte(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readBoolean(),
               dataInputStream.readFloat(),
               dataInputStream.readFloat(),
               dataInputStream.readBoolean(),
               dataInputStream.readUnsignedByte(),
               FailsafeReactionPlayer.resolveText(FailsafeReactionPlayer.INSTANCE, dataInputStream)
            );
         
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
