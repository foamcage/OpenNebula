package zip.nebula.client.module.misc;

import dev.rollczi.litecommands.annotations.command.Command;
import java.awt.Color;
import java.io.File;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.io.FilesKt;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.FailsafeReactionEngine;
import zip.nebula.client.feature.failsafes.FailsafeReactionPlayer;
import zip.nebula.client.feature.failsafes.detector.FailsafeRotationGuard;
import zip.nebula.client.feature.failsafes.FailsafeTeleportDetector;
import zip.nebula.client.feature.failsafes.detector.FailsafeTriggerState;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.failsafes.detector.PickobulusDetector;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.feature.failsafes.detector.TestFailsafeCommand;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
public final class FailsafesModule extends FeatureModule {
   public static final FailsafesModule INSTANCE = new FailsafesModule();
   public static final String SHIELD_CHECK_LABEL = "shield-check";
   public static final Role requiredRole = Role.Premium;
   public static List items;
   public static List secondaryItems;
   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   @Override
   public void registerFeatures() {
      super.registerFeatures();
      if (RecordingFeature.INSTANCE.getEnabled()) {
         RecordingFeature.INSTANCE.captureReplayFrame();
      }
   }

   @Override
   public String getIconName() {
      return SHIELD_CHECK_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return secondaryItems;
   }

   public FailsafesModule() {
      super("Misc", "Failsafes", "Staff check detection with alerts and human-like reactions.");
   }


   @Command(
      name = "nebula clip"
   )
   public final static class ClipReplayCommand {
      public static final FailsafesModule.ClipReplayCommand INSTANCE = new FailsafesModule.ClipReplayCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void updateReplayCommand() {
         File file = RecordingFeature.INSTANCE.exportReplayFile();
         if (file == null) {
            NebulaChatLogger.processTextPrimary("Recording is not running!");
         } else {
            File file2 = file;
            File parentFile = file2.getParentFile();
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            chatComponentBuilder.setText("Saved Replay in ");
            chatComponentBuilder.setColor(Color.GREEN);
            ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText(FilesKt.toRelativeString(parentFile, MinecraftAccessor.getInstance().gameDirectory.getParentFile()));
            chatComponentBuilder2.setBold(true);
            chatComponentBuilder2.setItalic(true);
            chatComponentBuilder2.setClickEvent(new OpenFile(parentFile));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open folder")));
            chatComponentBuilder.append(chatComponentBuilder2);
            NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
            if (NebulaClient.INSTANCE.isAlphaUser() && PathfinderSessionLogger.INSTANCE.getPrimaryTargetFile().exists()) {
               chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
               chatComponentBuilder.setText("Pathfinder Debug in ");
               chatComponentBuilder.setColor(Color.GREEN);
               chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
               chatComponentBuilder2.setText(FilesKt.toRelativeString(PathfinderSessionLogger.INSTANCE.getPrimaryTargetFile(), MinecraftAccessor.getInstance().gameDirectory.getParentFile()));
               chatComponentBuilder2.setBold(false);
               chatComponentBuilder2.setItalic(false);
               chatComponentBuilder2.setClickEvent(new OpenFile(PathfinderSessionLogger.INSTANCE.getPrimaryTargetFile()));
               chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open folder")));
               chatComponentBuilder.append(chatComponentBuilder2);
               NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
            }
         }
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            RecordingFeature.INSTANCE,
            FailsafeGeneralFeature.INSTANCE,
            FailsafeAlertsFeature.INSTANCE,
            FailsafeTriggerState.INSTANCE,
            FailsafeTeleportDetector.INSTANCE,
            PickobulusDetector.INSTANCE,
            FailsafeWarpDetector.INSTANCE,
            FailsafeRotationGuard.INSTANCE,
            FailsafeReactionPlayer.INSTANCE,
            FailsafeReactionEngine.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
         objs = new Object[]{FailsafesModule.ClipReplayCommand.INSTANCE, TestFailsafeCommand.INSTANCE};
         secondaryItems = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
