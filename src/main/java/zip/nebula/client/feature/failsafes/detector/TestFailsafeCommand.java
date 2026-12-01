package zip.nebula.client.feature.failsafes.detector;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.Map;
import kotlin.collections.MapsKt;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
@Command(
   name = "nebula testfailsafe"
)
public final class TestFailsafeCommand {
   public static final TestFailsafeCommand INSTANCE = new TestFailsafeCommand();


   static {
   }


   @dev.rollczi.litecommands.annotations.execute.Execute
   @Permission({"nebula.dev"})
   public final void updateFailsafeCommand() {
      NebulaChatLogger.processTextSecondary("Triggering test teleport failsafe...");
      Map mapBuilder = MapsKt.createMapBuilder();
      mapBuilder.put("initialRotation", "Rotation(yaw=45.0, pitch=10.0)");
      mapBuilder.put("initialPosition", "Vec3d(100.5, 70.0, -200.5)");
      mapBuilder.put("change", "(100.50, 70.00, -200.50) -> (115.50, 72.00, -185.50)");
      mapBuilder.put("distance", "21.36");
      mapBuilder.put("maxRecentMotion", "0.08");
      mapBuilder.put("flags", "[X, Y]");
      mapBuilder.put("source", "test_command");
      Map map = MapsKt.build(mapBuilder);
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(TeleportFailsafeFeature.INSTANCE, 50, map);
   }

}
