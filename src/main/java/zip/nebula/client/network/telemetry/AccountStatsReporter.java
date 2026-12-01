package zip.nebula.client.network.telemetry;

import java.util.Map;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.network.dto.telemetry.AccountStatistics;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AccountStatsReporter {
   public static final AccountStatsReporter INSTANCE = new AccountStatsReporter();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.MINUTES);
   public static final String SESSION_UUID = java.util.UUID.randomUUID().toString();
   public static Instant lastUpdateInstant = System.INSTANCE.now();
   public static AccountStatistics accountStatistics;
   public static Map lookupMap;

   public static final void processClientPacketListener(ClientPacketListener clientPacketListener, Minecraft mc) {
      INSTANCE.flushAccountStatistics();
   }

   @Subscribe
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant), TIMEOUT_DURATION) >= 0) {
         this.flushAccountStatistics();
      }
   }

   static {
      ClientPlayConnectionEvents.DISCONNECT.register(((net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect) AccountStatsReporter::processClientPacketListener));
   }


   private final void flushAccountStatistics() {
   }
}
