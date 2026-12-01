package zip.nebula.client.util.pathfinding.physics;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;

public final class PlayerSimulatorParityChecker {
   public static final PlayerSimulatorParityChecker INSTANCE = new PlayerSimulatorParityChecker();
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;
   public static PlayerPhysicsSimulator simPlayerState;
   public static double threshold;
   public static double activeThreshold;
   public static double currentThreshold;
   public static String firstMismatchAtHorizon;
   public static final ArrayDeque queue = new ArrayDeque();
   public static final ArrayDeque activeQueue = new ArrayDeque();
   public static final Color CYAN_COLOR = new Color(0, 255, 255, 235);
   public static final Color ACTIVE_CYAN_COLOR = new Color(0, 255, 255, 35);
   public static final Color HIGHLIGHT_COLOR = new Color(255, 70, 170, 150);
   public static final Color CRIMSON_COLOR = new Color(255, 90, 40, 240);

   private double resolvePosition(Vec3 vec, Vec3 vec2) {
      return Math.max(Math.abs(vec.x - vec2.x), Math.max(Math.abs(vec.y - vec2.y), Math.abs(vec.z - vec2.z)));
   }

   public final boolean shouldParityChecker() {
      return counter > 0;
   }

   private String formatText(Vec3 vec) {
      String str = this.formatTextAlt(vec.x);
      String text = this.formatTextAlt(vec.y);
      String text2 = this.formatTextAlt(vec.z);
      String text3 = text;
      String text4 = str;
      return "(" + text4 + ", " + text3 + ", " + text2 + ")";
   }

   private String formatTextAlt(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%.17g";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }

   public final List getItems() {
      counter = 0;
      simPlayerState = null;
      return this.getItemsNow();
   }

   private String formatTextExtra(Input input) {
      return "" + (input.forward() ? 87 : 45) + (input.left() ? 65 : 45) + (input.backward() ? 83 : 45) + (input.right() ? 68 : 45);
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      if (this.shouldParityChecker()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               ClientLevel level2 = level;
               if (activeCounter > 0) {
                  int idx = activeCounter;
                  activeCounter = idx + -1;
                  if (activeCounter <= 0) {
                     PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(level2, player2);
                     playerPhysicsSimulator.applyPlayer(player2);
                     simPlayerState = playerPhysicsSimulator;
                     queue.addLast(player2.position());
                     activeQueue.addLast(player2.position());
                  }
               } else if (simPlayerState != null) {
                  PlayerPhysicsSimulator playerPhysicsSimulator2 = simPlayerState;
                  Input keyPresses = player2.input.keyPresses;
                  playerPhysicsSimulator2.setSecondaryFactor(player2.input.getMoveVector().y);
                  playerPhysicsSimulator2.setAlternateFactor(player2.input.getMoveVector().x);
                  playerPhysicsSimulator2.setExtendedEnabled(keyPresses.jump());
                  playerPhysicsSimulator2.setDirectEnabled(keyPresses.shift());
                  playerPhysicsSimulator2.setInternalEnabled(player2.isSprinting());
                  playerPhysicsSimulator2.setFactor(player2.getYRot());
                  playerPhysicsSimulator2.setPrimaryFactor(player2.getXRot());
                  playerPhysicsSimulator2.processTargetExtended();
                  int index = currentCounter++;
                  queue.addLast(playerPhysicsSimulator2.getPosition());
                  activeQueue.addLast(player2.position());
                  if (queue.size() > 80) {
                     queue.removeFirst();
                  }

                  if (activeQueue.size() > 80) {
                     activeQueue.removeFirst();
                  }

                  this.handlePlayerPhysicsSimulator(
                     playerPhysicsSimulator2,
                     player2.position(),
                     player2.getDeltaMovement(),
                     player2.onGround(),
                     player2.horizontalCollision,
                     player2.verticalCollision,
                     player2.fallDistance,
                     player2.isSprinting(),
                     player2.isCrouching(),
                     player2.isSwimming(),
                     player2.getPose(),
                     player2.input.getMoveVector(),
                     keyPresses,
                     player2.isShiftKeyDown(),
                     player2.getYRot(),
                     player2.getAttributeValue(Attributes.MOVEMENT_SPEED)
                  );
                  if (currentCounter >= counter) {
                     counter = 0;
                     simPlayerState = null;
                  }
               }
            }
         }
      }
   }

   public final List getItemsNow() {
      List listBuilder = CollectionsKt.createListBuilder();
      listBuilder.add("PlayerSimulator parity: " + currentCounter + " tick horizon(s) compared");
      listBuilder.add("max |position axis error| = " + INSTANCE.formatTextAlt(threshold));
      listBuilder.add("max |velocity axis error| = " + INSTANCE.formatTextAlt(activeThreshold));
      listBuilder.add("max |fall-distance error| = " + INSTANCE.formatTextAlt(currentThreshold));
      String str = firstMismatchAtHorizon;
      if (firstMismatchAtHorizon == null) {
         str = "No state mismatch observed.";
      }

      listBuilder.add(str);
      return CollectionsKt.build(listBuilder);
   }

   private String formatTextSecondary(Vec2 vec2) {
      return "(" + this.formatTextEntry(vec2.x) + ", " + this.formatTextEntry(vec2.y) + ")";
   }

   private void handlePlayerPhysicsSimulator(
      PlayerPhysicsSimulator playerPhysicsSimulator,
      Vec3 vec,
      Vec3 vec2,
      boolean flag,
      boolean flag2,
      boolean flag3,
      double doubleVal,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      Pose pose,
      Vec2 vec22,
      Input input,
      boolean flag7,
      float floatVal,
      double doubleVal2
   ) {
      double value = this.resolvePosition(playerPhysicsSimulator.getPosition(), vec);
      double value2 = this.resolvePosition(playerPhysicsSimulator.getSecondaryPosition(), vec2);
      Vec3 vec3 = vec.subtract(playerPhysicsSimulator.getPosition());
      Vec3 vec4 = vec2.subtract(playerPhysicsSimulator.getSecondaryPosition());
      double value3 = Math.abs(playerPhysicsSimulator.getDistanceAlt() - doubleVal);
      threshold = Math.max(threshold, value);
      activeThreshold = Math.max(activeThreshold, value2);
      currentThreshold = Math.max(currentThreshold, value3);
      boolean matched = playerPhysicsSimulator.isEnabled() == flag
         && playerPhysicsSimulator.isPrimaryEnabled() == flag2
         && playerPhysicsSimulator.isSecondaryEnabled() == flag3
         && playerPhysicsSimulator.isInternalEnabled() == flag4
         && playerPhysicsSimulator.isFinalEnabled() == flag5
         && playerPhysicsSimulator.isPendingEnabled() == flag6
         && playerPhysicsSimulator.getPose() == pose;
      if (firstMismatchAtHorizon == null && (value != 0.0 || value2 != 0.0 || value3 != 0.0 || !matched)) {
         int idx = currentCounter;
         int index = this.resolveInput(input);
         String str = this.formatTextExtra(input);
         String text = this.formatTextSecondary(vec22);
         String text2 = this.formatTextEntry(floatVal);
         String text3 = this.formatTextEntry(playerPhysicsSimulator.getFallbackFactor());
         String text4 = this.formatTextAlt(doubleVal2);
         String text5 = this.formatText(playerPhysicsSimulator.getPosition());
         String text6 = this.formatText(playerPhysicsSimulator.getSecondaryPosition());
         boolean isEnabled = playerPhysicsSimulator.isEnabled();
         boolean isPrimaryEnabled = playerPhysicsSimulator.isPrimaryEnabled();
         boolean isSecondaryEnabled = playerPhysicsSimulator.isSecondaryEnabled();
         boolean isInternalEnabled = playerPhysicsSimulator.isInternalEnabled();
         boolean isFinalEnabled = playerPhysicsSimulator.isFinalEnabled();
         boolean isPendingEnabled = playerPhysicsSimulator.isPendingEnabled();
         Pose pose2 = playerPhysicsSimulator.getPose();
         String text7 = this.formatTextAlt(playerPhysicsSimulator.getDistanceAlt());
         String text8 = this.formatText(vec);
         String text9 = this.formatText(vec2);
         String text10 = this.formatTextAlt(doubleVal);
         String text11 = this.formatText(vec3);
         String text12 = this.formatText(vec4);
         String text13 = text11;
         String text14 = text10;
         String text15 = text9;
         String text16 = text8;
         String text17 = text7;
         Pose pose3 = pose2;
         boolean matched2 = isPendingEnabled;
         boolean matched3 = isFinalEnabled;
         boolean matched4 = isInternalEnabled;
         boolean matched5 = isSecondaryEnabled;
         boolean matched6 = isPrimaryEnabled;
         boolean matched7 = isEnabled;
         String text18 = text6;
         String text19 = text5;
         String text20 = text4;
         String text21 = text3;
         String text22 = text2;
         String text23 = text;
         String text24 = str;
         int index2 = index;
         int index3 = idx;
         firstMismatchAtHorizon = "First mismatch at horizon "
            + index3
            + ": bits="
            + index2
            + ", wasd="
            + text24
            + ", input="
            + text23
            + ", shift="
            + flag7
            + ", yaw="
            + text22
            + ", movementSpeed(expected/actual)=("
            + text21
            + ", "
            + text20
            + "), expected pos="
            + text19
            + ", velocity="
            + text18
            + ", ground="
            + matched7
            + ", hCollision="
            + matched6
            + ", vCollision="
            + matched5
            + ", sprint="
            + matched4
            + ", crouching="
            + matched3
            + ", swimming="
            + matched2
            + ", pose="
            + pose3
            + ", fall="
            + text17
            + "; actual pos="
            + text16
            + ", velocity="
            + text15
            + ", ground="
            + flag
            + ", hCollision="
            + flag2
            + ", vCollision="
            + flag3
            + ", sprint="
            + flag4
            + ", crouching="
            + flag5
            + ", swimming="
            + flag6
            + ", pose="
            + pose
            + ", fall="
            + text14
            + "; actual-expected pos="
            + text13
            + ", velocity="
            + text12;
      }
   }

   private String formatTextEntry(float floatVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%.9g";
      Object[] objs = new Object[]{floatVal};
      return String.format(ROOT, str, objs);
   }

   public final void setParityChecker(int idx) {
      counter = RangesKt.coerceAtLeast(idx, 1);
      activeCounter = 2;
      currentCounter = 0;
      simPlayerState = null;
      threshold = 0.0;
      activeThreshold = 0.0;
      currentThreshold = 0.0;
      firstMismatchAtHorizon = null;
      queue.clear();
      activeQueue.clear();
   }

   private int resolveInput(Input input) {
      return (input.forward() ? 1 : 0)
         | (input.backward() ? 2 : 0)
         | (input.left() ? 4 : 0)
         | (input.right() ? 8 : 0)
         | (input.jump() ? 16 : 0)
         | (input.shift() ? 32 : 0)
         | (input.sprint() ? 64 : 0);
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (simPlayerState != null) {
         PlayerPhysicsSimulator playerPhysicsSimulator = simPlayerState;
         Vec3 vec = playerPhysicsSimulator.resolvePositionExtra(render3DEvent.getTickDelta());
         AABB bounds = playerPhysicsSimulator.getBoundingBox().move(vec.subtract(playerPhysicsSimulator.getPosition())).inflate(0.01);
         WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, CollectionsKt.toList(activeQueue), HIGHLIGHT_COLOR, 4.0, false);
         WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, CollectionsKt.toList(queue), CYAN_COLOR, 2.0, false);
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds, ACTIVE_CYAN_COLOR, CYAN_COLOR, 2.0, true, false);
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec2 = player.position();
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               if (playerPhysicsSimulator.getPosition().distanceToSqr(vec3) > 1.0E-12) {
                  WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, playerPhysicsSimulator.getPosition().add(0.0, 0.9, 0.0), vec3.add(0.0, 0.9, 0.0), CRIMSON_COLOR, 2.0, false);
               }

               return;
            }
         }
      }
   }
}
