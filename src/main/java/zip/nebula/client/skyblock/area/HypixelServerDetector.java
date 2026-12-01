package zip.nebula.client.skyblock.area;

import kotlin.jvm.functions.Function0;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.ServerPackStatus;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class HypixelServerDetector {
   public static final HypixelServerDetector INSTANCE = new HypixelServerDetector();

   public final ServerData getHypixel() {
      ServerData serverData = new ServerData("Hypixel", "mc.hypixel.net", ServerData.Type.OTHER);
      serverData.setResourcePackStatus(ServerPackStatus.ENABLED);
      return serverData;
   }

   public static final boolean isState() {
      return SkyBlockProfileTracker.INSTANCE.isActive() && SkyBlockProfileTracker.INSTANCE.isAltActive();
   }

   public final String getText() {
      ServerData currentServer = MinecraftAccessor.getInstance().getCurrentServer();
      return currentServer != null ? currentServer.ip : null;
   }

   public final void processTarget(TickScheduler tickScheduler, ServerData serverData, long longVal, Function0 action, Function0 action2) {
      NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> HypixelServerDetector.processServerData(serverData, tickScheduler, longVal, action, action2)));
   }

   public static void invokeWithDefaults(HypixelServerDetector hypixelServerDetector, TickScheduler tickScheduler, ServerData serverData, long longVal, Function0 action, Function0 action2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         longVal = DurationKt.toDuration(10, DurationUnit.SECONDS);
      }

      hypixelServerDetector.processTarget(tickScheduler, serverData, longVal, action, action2);
   }

   public static final void processServerData(ServerData serverData, TickScheduler tickScheduler, long longVal, Function0 action, Function0 action2) {
      if (MinecraftAccessor.getLevel() == null) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen == null) {
            screen = new TitleScreen();
         }

         ConnectScreen.startConnecting(screen, MinecraftAccessor.getInstance(), ServerAddress.parseString(serverData.ip), serverData, false, null);
      }

      TickSchedulerUtils.waitUntil(tickScheduler, ((kotlin.jvm.functions.Function0) HypixelServerDetector::isState), longVal, action, action2);
   }
}
