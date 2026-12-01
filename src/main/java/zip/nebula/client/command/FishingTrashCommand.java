package zip.nebula.client.command;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.feature.fishing.tasks.FishingTrashManager;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.core.BlockPos;
@Command(
   name = "nebula fishing"
)
public final class FishingTrashCommand {
   public static final FishingTrashCommand INSTANCE = new FishingTrashCommand();

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "cleartrash"
   )
   public final void executeCleartrash() {
      FishingTrashManager.INSTANCE.resetFishingTrash();
      FishingTrashManager.INSTANCE.updateFishingTrashNow();
      NebulaChatLogger.processTextInternal("All trash locations cleared!");
   }


   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "listtrash"
   )
   public final void executeListtrash() {
      Map entriesByKey = FishingTrashManager.INSTANCE.getEntriesByKey();
      if (entriesByKey.isEmpty()) {
         NebulaChatLogger.processTextPrimary("No trash locations saved!");
      } else {
         NebulaChatLogger.processTextInternal("Trash locations:");
         int idx = 1;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(entriesByKey.entrySet()))) {
            String key = (String)entry.getKey();
            List value = (List)entry.getValue();
            NebulaChatLogger.processTextSecondary("  &e" + key + ":");

            for (Pair pair : ((Iterable<kotlin.Pair>)(value))) {
               BlockPos pos = (BlockPos)pair.component1();
               Rotation rotation = (Rotation)pair.component2();
               int x = pos.getX();
               int y = pos.getY();
               int z = pos.getZ();
               String str = "%.1f";
               Object[] objs = new Object[]{rotation.getYaw()};
               String formatted = String.format(str, objs);
               str = "%.1f";
               objs = new Object[]{rotation.getPitch()};
               String formatted2 = String.format(str, objs);
               String text = formatted;
               int index = z;
               int index2 = y;
               int index3 = x;
               NebulaChatLogger.processTextSecondary("    &7" + idx + ". " + index3 + ", " + index2 + ", " + index + " (yaw: " + text + ", pitch: " + formatted2 + ")");
               idx++;
            }
         }
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "removetrash"
   )
   public final void executeRemovetrash(@Arg int idx) {
      if (!(1 <= idx) || (idx > FishingTrashManager.INSTANCE.getFishingTrash())) {
         NebulaChatLogger.processTextPrimary("Invalid index! Use /nebula fishing listtrash to see locations.");
      } else {
         FishingTrashManager.INSTANCE.setFishingTrash(idx - 1);
         FishingTrashManager.INSTANCE.updateFishingTrashNow();
         NebulaChatLogger.processTextInternal("Removed trash location #" + idx);
      }
   }


   static {
   }

   public static boolean shouldTrashCommand() {
      return true;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "addtrash"
   )
   public final void executeAddtrash() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         NebulaChatLogger.processTextPrimary("Player not found!");
      } else {
         LocalPlayer player2 = player;
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
         Rotation rotation = new Rotation(player2.getYRot(), player2.getXRot());
         String str = SkyBlockProfileTracker.INSTANCE.getEntry().name();
         FishingTrashManager.INSTANCE.handleBlockPos(pos, rotation, str);
         FishingTrashManager.INSTANCE.updateFishingTrashNow();
         int x = pos.getX();
         int z = pos.getZ();
         int y = pos.getY();
         int idx = x;
         NebulaChatLogger.processTextInternal("Added trash location at " + idx + ", " + y + ", " + z + " (" + str + ")");
      }
   }
}
