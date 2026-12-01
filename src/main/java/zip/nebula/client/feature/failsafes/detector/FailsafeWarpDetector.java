package zip.nebula.client.feature.failsafes.detector;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.WorldEvents.BlockBreakEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeReactionEngine;
import zip.nebula.client.feature.failsafes.FailsafeTeleportDetector;
import zip.nebula.client.feature.failsafes.FakeVoidFailsafeFeature;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.failsafes.UpcomingStaffCheckFailsafeFeature;
public final class FailsafeWarpDetector {
   public static final FailsafeWarpDetector INSTANCE = new FailsafeWarpDetector();
   public static CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));
   public static CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
   public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static final Set entries;
   public static final CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(333, DurationUnit.MILLISECONDS));
   public static final List items;

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      if (send.getPacket() instanceof ServerboundChatCommandPacket) {
         Iterable iterable = entries;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (StringsKt.startsWith(((ServerboundChatCommandPacket)send.getPacket()).command(), str, true)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            applyWithDefaults(this, 0L, 1, null);
         }
      }
   }

   public final List getItems() {
      return items;
   }

   public static void applyWithDefaults(FailsafeWarpDetector failsafeWarpDetector, long longVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         longVal = 3000L;
      }

      failsafeWarpDetector.setCooldownTimer(longVal);
   }

   @Subscribe
   private void onBlockBreakEvent(BlockBreakEvent blockBreakEvent) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && blockBreakEvent.getBlockState().getBlock() instanceof NetherWartBlock) {
         TIMEOUT_DURATION.reset();
      }

      if (MinecraftAccessor.getPlayer() != null
         && blockBreakEvent.getBlockPos().closerToCenterThan(MinecraftAccessor.getPlayer().position(), 2.0)
         && blockBreakEvent.getBlockPos().getY() < MinecraftAccessor.getPlayer().blockPosition().getY()) {
         ALT_TIMEOUT_DURATION.reset();
      }
   }

   public final void setCooldownTimer(long longVal) {
      cooldownTimer.setBaseDuration(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS));
      cooldownTimer.reset();
   }

   @Subscribe(
      priority = 200
   )
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.setCooldownTimer(10000L);
   }

   public final CooldownTimer getSECONDARY_TIMEOUT_DURATION() {
      return SECONDARY_TIMEOUT_DURATION;
   }

   static {
      String[] strs = new String[]{"warp", "spawn", "is", "play", "hub", "lobby", "tptoplot", "plottp", "plotteleport", "tptodonexpresso"};
      entries = SetsKt.setOf(strs);
      FailsafeWarpDetector.IgnoredTeleport[] ignoredTeleports = new FailsafeWarpDetector.IgnoredTeleport[]{
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.UNKNOWN, -23.5, 31.0, 21.5, -90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, 0.5, 77.0, -0.5, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -3.5, 79.0, 16.5, 45.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, 29.5, 73.0, -41.5, -90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, 44.5, 119.0, 93.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -86.5, 71.0, -1.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -100.5, 71.0, 44.5, 45.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -96.5, 70.0, 37.5, 45.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -106.5, 73.0, 24.5, 135.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -105.5, 73.0, 30.5, 135.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -78.0, 72.0, 39.0, 15.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -78.5, 72.0, 28.5, 60.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -36.5, 70.0, -81.5, -45.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -250.0, 130.5, 45.0, 270.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -160.5, 62.0, -106.5, -60.0F, 20.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, 91.5, 75.0, 173.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, 29.5, 72.0, 1.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.HUB, -21.5, 71.0, -12.5, 90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DUNGEON_HUB, -30.5, 121.0, 0.5, 90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, 113.5, 71.0, -207.5, -135.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, 160.5, 77.0, -370.0, -147.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, 160.5, 77.0, -370.0, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, 154.0, 77.0, -363.0, -149.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, 281.5, 104.0, -547.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.GOLD_MINE, -4.5, 74.0, -278.5, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DEEP_CAVERNS, 4.0, 157.0, 80.0, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DEEP_CAVERNS, 4.0, 157.0, 85.0, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DWARVEN_MINES, -48.5, 200.0, -121.5, -90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DWARVEN_MINES, 0.5, 149.0, -68.5, 90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.DWARVEN_MINES, 0.5, 128.0, 200.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.SPIDERS_DEN, -202.5, 83.0, -232.5, 140.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_END, -503.0, 101.0, -275.0, 90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_END, -568.5, 7.0, -318.75, 61.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_END, -562.0, 7.0, -312.5, -30.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_END, -720.5, 56.0, -229.5, -135.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.CRIMSON_ISLE, -360.5, 80.0, -430.5, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.CRIMSON_ISLE, -360.5, 80.0, -430.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_RIFT, 8.0, 84.0, -89.0, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_RIFT, 7.0, 110.0, -80.0, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_RIFT, 38.5, 88.0, 8.5, 0.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_PARK, -265.5, 79.0, -17.5, 90.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_PARK, -466.5, 121.0, -33.5, 150.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.THE_PARK, -395.5, 96.0, -62.5, -180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.GALATEA, -547.5, 109.0, -22.5, 70.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.GALATEA, -617.5, 88.0, -6.5, 90.0F, 20.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.GALATEA, -626.5, 117.0, 53.5, 180.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.TORRHUS_CANYON, -720.0, 94.0, 141.0, -45.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.TORRHUS_CANYON, -647.5, 161.0, 196.5, -135.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.BACKWATER_BAYOU, -12.5, 74.0, -10.5, -55.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.LOTUS_ATOLL, -15.5, 71.0, 1.5, -105.0F, 0.0F),
         new FailsafeWarpDetector.IgnoredTeleport(SkyBlockProfileTracker.Stage.CRIMSON_ISLE, 464.0, 112.0, 781.0, 180.0F, 0.0F)
      };
      items = CollectionsKt.listOf(ignoredTeleports);
   }

   public final boolean isCooldownTimer() {
      return !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe(
      priority = 15
   )
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN) {
            return;
         }

         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return;
         }

         LocalPlayer player2 = player;
         if (MinecraftAccessor.getLevel() == null) {
            return;
         }

         Packet packet = receive.getPacket();
         if (packet instanceof ClientboundSoundPacket
            && Objects.equals(((SoundEvent)((ClientboundSoundPacket)packet).getSound().value()).location().toString(), "minecraft:entity.bat.takeoff")) {
            INSTANCE.setCooldownTimer(1000L);
            TeleportFailsafeFeature.INSTANCE.resetDetector();
            return;
         }

         if (!(packet instanceof ClientboundPlayerPositionPacket)
            && !(packet instanceof ClientboundTeleportEntityPacket)
            && !(packet instanceof ClientboundPlayerRotationPacket)) {
            return;
         }

         if (packet instanceof ClientboundTeleportEntityPacket && ((ClientboundTeleportEntityPacket)packet).id() != player2.getId()) {
            return;
         }

         Vec3 vec;
         switch ((Object) (packet)) {
            case ClientboundPlayerPositionPacket _ -> {
      Set set = ((ClientboundPlayerPositionPacket)packet).relatives();
      double value = set.contains(Relative.X)
                  ? player2.getX() + ((ClientboundPlayerPositionPacket)packet).change().position().x
                  : ((ClientboundPlayerPositionPacket)packet).change().position().x;
      double value2 = set.contains(Relative.Y)
                  ? player2.getY() + ((ClientboundPlayerPositionPacket)packet).change().position().y
                  : ((ClientboundPlayerPositionPacket)packet).change().position().y;
      double value3 = set.contains(Relative.Z)
                  ? player2.getZ() + ((ClientboundPlayerPositionPacket)packet).change().position().z
                  : ((ClientboundPlayerPositionPacket)packet).change().position().z;
      vec = new Vec3(value, value2, value3);
            }
            case ClientboundTeleportEntityPacket _ -> {
      vec = ((ClientboundTeleportEntityPacket)packet).change().position();
            }
            case ClientboundPlayerRotationPacket _ -> {
      vec = player2.position();
            }
            case null, default -> {
      return;
            }
         }

         Vec3 vec2 = vec;
         Rotation rotation;
         switch ((Object) (packet)) {
            case ClientboundPlayerPositionPacket _ -> {
      Set set2 = ((ClientboundPlayerPositionPacket)packet).relatives();
      float amount = set2.contains(Relative.Y_ROT)
                  ? player2.getYRot() + ((ClientboundPlayerPositionPacket)packet).change().yRot()
                  : ((ClientboundPlayerPositionPacket)packet).change().yRot();
      float amount2 = set2.contains(Relative.X_ROT)
                  ? player2.getXRot() + ((ClientboundPlayerPositionPacket)packet).change().xRot()
                  : ((ClientboundPlayerPositionPacket)packet).change().xRot();
      rotation = new Rotation(amount, amount2);
            }
            case ClientboundTeleportEntityPacket _ -> {
      rotation = new Rotation(((ClientboundTeleportEntityPacket)packet).change().yRot(), ((ClientboundTeleportEntityPacket)packet).change().xRot());
            }
            case ClientboundPlayerRotationPacket _ -> {
      float amount3 = ((ClientboundPlayerRotationPacket)packet).relativeY()
                  ? player2.getYRot() + ((ClientboundPlayerRotationPacket)packet).yRot()
                  : ((ClientboundPlayerRotationPacket)packet).yRot();
      float amount4 = ((ClientboundPlayerRotationPacket)packet).relativeX()
                  ? player2.getXRot() + ((ClientboundPlayerRotationPacket)packet).xRot()
                  : ((ClientboundPlayerRotationPacket)packet).xRot();
      rotation = new Rotation(amount3, amount4);
            }
            case null, default -> {
      return;
            }
         }

         Rotation rotation2 = rotation;
         double distance = player2.position().distanceTo(vec2);
         Set set3 = packet instanceof ClientboundPlayerPositionPacket ? ((ClientboundPlayerPositionPacket)packet).relatives() : SetsKt.emptySet();
         if (packet instanceof ClientboundPlayerPositionPacket) {
            String simpleName = packet.getClass().getSimpleName();
            Vec3 vec3 = ((ClientboundPlayerPositionPacket)packet).change().position();
            float amount5 = ((ClientboundPlayerPositionPacket)packet).change().xRot();
            float amount6 = ((ClientboundPlayerPositionPacket)packet).change().yRot();
            Vec3 vec4 = vec3;
            NebulaTelemetryClient.INSTANCE.updateText(simpleName, "raw packet: pos=" + vec4 + ", yaw=" + amount6 + ", pitch=" + amount5 + ", flags=" + set3);
            FailedEtherwarpFailsafeFeature.INSTANCE.clearState(distance, rotation2);
         }
         boolean flag = switch ((Object) (packet)) {
         case ClientboundPlayerPositionPacket _ -> {
               if (!set3.contains(Relative.X_ROT) && !set3.contains(Relative.Y_ROT)) {
                  yield true;
               }

               yield false;
            }
         case ClientboundPlayerRotationPacket _ -> {
               if (!((ClientboundPlayerRotationPacket)packet).relativeX() && !((ClientboundPlayerRotationPacket)packet).relativeY()) {
                  yield true;
               }

               yield false;
            }
         case null, default -> true;
      };
         if (flag) {
            RotationFailsafeFeature.INSTANCE.markExpectedRotation(rotation2);
         }

         if (packet instanceof ClientboundPlayerPositionPacket
            && (
               FailsafeTeleportDetector.INSTANCE.isSuppressedEtherwarpPacket((ClientboundPlayerPositionPacket)packet)
                  || FailsafeTeleportDetector.INSTANCE.isUnexpectedTeleportPacket((ClientboundPlayerPositionPacket)packet)
            )) {
            TeleportFailsafeFeature.markExpectedTeleportWithDefaults(TeleportFailsafeFeature.INSTANCE, null, 1, null);
            return;
         }

         if (INSTANCE.isCooldownTimer()) {
            return;
         }

         if (SqueakyMousematController.INSTANCE.isStateAlt(rotation2, vec2)) {
            return;
         }

         if (packet instanceof ClientboundPlayerPositionPacket
            && UpcomingStaffCheckFailsafeFeature.INSTANCE.isStaffCheckTeleportPacket((ClientboundPlayerPositionPacket)packet)) {
            return;
         }

         if (packet instanceof ClientboundPlayerPositionPacket && distance < 11.0 && set3.contains(Relative.X_ROT) && set3.contains(Relative.Y_ROT)) {
            SECONDARY_TIMEOUT_DURATION.reset();
         }

         boolean matched = packet instanceof ClientboundPlayerPositionPacket
            && set3.contains(Relative.X_ROT)
            && set3.contains(Relative.Y_ROT)
            && ((ClientboundPlayerPositionPacket)packet).change().yRot() == 0.0F
            && ((ClientboundPlayerPositionPacket)packet).change().xRot() == 0.0F;
         if (distance < 0.01 && (rotation2.getYaw() == 0.0F && rotation2.getPitch() == 0.0F || matched)) {
            TeleportFailsafeFeature.INSTANCE.markExpectedTeleport(vec2);
            return;
         }

         if (ZeroPingEtherwarpExecutor.INSTANCE.isRunning()) {
            return;
         }

         if (FailsafeReactionEngine.INSTANCE.isReactionPathSafe(rotation2, vec2)) {
            return;
         }

         if (MobHeadTextureUtil.matchesEntitySecondary(player2) || !CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
            return;
         }

         boolean matched2 = matched
            || Rotation.COMPANION.getRotationSecondary().computeDistance(rotation2) < 7.0F
            || FailsafeTeleportDetector.invokeWithDefaults(FailsafeTeleportDetector.INSTANCE, rotation2, 0.0F, 2, null);
         if (matched2
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), VelocityFailsafeFeature.INSTANCE.getLastExplosionTime()), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
               < 0
            && distance < 3.0) {
            return;
         }

         if (matched2
            && !CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)
            && WorldUtils.horizontalDistance(vec2, player2.position()) < 0.5
            && Math.abs(vec2.y - player2.getY()) < 3.0) {
            return;
         }

         if (distance > 20.0 && FakeVoidFailsafeFeature.INSTANCE.isFakeVoidPosition(vec2)) {
            return;
         }

         Iterable iterable = items;
         boolean matched3;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched3 = false;
         } else {
            Iterator it = iterable.iterator();

            matched3 = false;
            while (it.hasNext()) {

               Object obj = it.next();
               FailsafeWarpDetector.IgnoredTeleport ignoredTeleport = (FailsafeWarpDetector.IgnoredTeleport)obj;
               if ((ignoredTeleport.getIsland() == SkyBlockProfileTracker.INSTANCE.getEntry() || ignoredTeleport.getIsland() == SkyBlockProfileTracker.Stage.UNKNOWN)
                  && WorldUtils.horizontalDistance(new Vec3(ignoredTeleport.getX(), ignoredTeleport.getY(), ignoredTeleport.getZ()), vec2) <= 0.5
                  && Math.abs(ignoredTeleport.getY() - vec2.y) <= 2.0
                  && (
                     new Rotation(ignoredTeleport.getYaw(), ignoredTeleport.getPitch()).computeDistance(rotation2) < 2.0F
                        || packet instanceof ClientboundPlayerPositionPacket
                           && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FailsafeTeleportDetector.INSTANCE.getInstant()), DurationKt.toDuration(3, DurationUnit.SECONDS))
                              <= 0
                           && set3.contains(Relative.Y_ROT)
                           && set3.contains(Relative.X_ROT)
                           && ((ClientboundPlayerPositionPacket)packet).change().yRot() == 0.0F
                           && ((ClientboundPlayerPositionPacket)packet).change().xRot() == 0.0F
                  )) {
                  matched3 = true;
                  break;
               }
            }
         }

         if (matched3) {
            return;
         }

         if (packet instanceof ClientboundPlayerPositionPacket
            && TeleportFailsafeFeature.INSTANCE.checkTeleportAnomaly(vec2, rotation2, set3)) {
            NebulaChatLogger.processTextSecondary("Ignoring due to movement correction by the server.");
            return;
         }

         if (!TeleportFailsafeFeature.INSTANCE.getEnabled()) {
            NebulaChatLogger.processTextSecondary("Teleport failsafe is disabled in the config, ignoring.");
         }

         if (!RotationFailsafeFeature.INSTANCE.getEnabled()) {
            NebulaChatLogger.processTextSecondary("Rotation failsafe is disabled in the config, ignoring.");
         }

         if (TeleportFailsafeFeature.INSTANCE.evaluateTeleportPacket(rotation2, vec2, packet.getClass().getSimpleName(), set3)
            )
          {
            return;
         }

         if (!(packet instanceof ClientboundPlayerPositionPacket)
            || ((ClientboundPlayerPositionPacket)packet).change().yRot() != 0.0F
            || ((ClientboundPlayerPositionPacket)packet).change().xRot() != 0.0F
            || !set3.contains(Relative.X_ROT)
            || !set3.contains(Relative.Y_ROT)) {
            RotationFailsafeFeature.INSTANCE.evaluateRotationPacket(rotation2, packet.getClass().getSimpleName(), set3);
            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   public static final class IgnoredTeleport {
      public final SkyBlockProfileTracker.Stage island;
      public final double x;
      public final double y;
      public final double z;
      public final float yaw;
      public final float pitch;

      public final float getPitch() {
         return this.pitch;
      }

      public final double getY() {
         return this.y;
      }

      public final double getZ() {
         return this.z;
      }

      public final float getYaw() {
         return this.yaw;
      }


      public final double getX() {
         return this.x;
      }

      public final SkyBlockProfileTracker.Stage getIsland() {
         return this.island;
      }

      public IgnoredTeleport(SkyBlockProfileTracker.Stage island2, double x2, double y2, double z2, float yaw2, float pitch2) {
         this.island = island2;
         this.x = x2;
         this.y = y2;
         this.z = z2;
         this.yaw = yaw2;
         this.pitch = pitch2;
      }

      static {
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FailsafeWarpDetector.IgnoredTeleport)) {
            return false;
         } else {
            FailsafeWarpDetector.IgnoredTeleport ignoredTeleport = (FailsafeWarpDetector.IgnoredTeleport)other;
            if (this.island != ignoredTeleport.island) {
               return false;
            } else if (Double.compare(this.x, ignoredTeleport.x) != 0) {
               return false;
            } else if (Double.compare(this.y, ignoredTeleport.y) != 0) {
               return false;
            } else if (Double.compare(this.z, ignoredTeleport.z) != 0) {
               return false;
            } else {
               return !(Float.compare(this.yaw, ignoredTeleport.yaw) != 0) && (Float.compare(this.pitch, ignoredTeleport.pitch) == 0);
            }
         }
      }

      @Override
      public String toString() {
         float pitch2 = this.pitch;
         float yaw2 = this.yaw;
         double z2 = this.z;
         double y2 = this.y;
         double x2 = this.x;
         SkyBlockProfileTracker.Stage island2 = this.island;
         return "IgnoredTeleport(island=" + island2 + ", x=" + x2 + ", y=" + y2 + ", z=" + z2 + ", yaw=" + yaw2 + ", pitch=" + pitch2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.island.hashCode();
         idx = idx * 31 + Double.hashCode(this.x);
         idx = idx * 31 + Double.hashCode(this.y);
         idx = idx * 31 + Double.hashCode(this.z);
         idx = idx * 31 + Float.hashCode(this.yaw);
         return idx * 31 + Float.hashCode(this.pitch);
      }

   }
}
