package zip.nebula.client.feature.dungeonutils.route;

import java.awt.Color;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.routes.engine.MovementRecordingCodec;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class DungeonRouteRecorder {
   public static final DungeonRouteRecorder INSTANCE = new DungeonRouteRecorder();
   public static DungeonNodeValidator dungeonNodeValidator;
   public static BlockPos blockPos;
   public static MovementRecordingCodec.RecordingSession entry;
   public static boolean active;
   public static long timestamp;
   public static int count;
   public static int secondaryCount;
   public static MovementRecordingCodec.RecordedFrame secondaryEntry;
   public static boolean secondaryActive;

   @Subscribe
   public final void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
      if (rawKeyEvent.getKey().getValue() == 258) {
         if (this.isEntry() && rawKeyEvent.getAction() == 1) {
            secondaryActive = true;
            this.updateEntry();
         } else if (secondaryActive) {
            if (rawKeyEvent.getAction() == 0) {
               secondaryActive = false;
            }
         }
      }
   }

   private void updateActive(boolean flag) {
      DungeonRouteExecutor.INSTANCE.updateLatestActive();
      RotationController.INSTANCE.stopTask();
      active = flag;
      entry = new MovementRecordingCodec.RecordingSession(active ? Rotation.COMPANION.getRotationSecondary() : null);
      timestamp = System.nanoTime();
      count = 0;
      secondaryCount = 0;
      secondaryEntry = null;
      ScreenTitleManager.showTitleDefault(
         ScreenTitleManager.INSTANCE,
         this,
         "",
         ScreenTitleManager.TitlePosition.BELOW,
         null,
         0.0F,
         Color.CYAN.getRGB(),
         false,
         ((kotlin.jvm.functions.Function0) DungeonRouteRecorder::computeRecording),
         88,
         null
      );
   }

   @Subscribe
   public final void onKeyPressedEvent(KeyPressedEvent keyPressedEvent) {
      if (this.isEntry() && !keyPressedEvent.isCancelled()) {
         if (Objects.equals(keyPressedEvent.getKey(), InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyAttack))) {
            count = RangesKt.coerceAtMost(count + 1, 255);
         }

         if (Objects.equals(keyPressedEvent.getKey(), InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyUse))) {
            secondaryCount = RangesKt.coerceAtMost(secondaryCount + 1, 255);
         }
      }
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (this.isEntry()) {
         if (MinecraftAccessor.getPlayer() != null && (!(dungeonNodeValidator != null) || (dungeonNodeValidator.isSecondaryEnabled()))) {
            short mask = 0;
            if (MinecraftAccessor.getInstance().options.keyAttack.isDown()) {
               mask |= 128;
            }

            if (MinecraftAccessor.getInstance().options.keyUse.isDown()) {
               mask |= 256;
            }

            secondaryEntry = new MovementRecordingCodec.RecordedFrame(
               mask, count, secondaryCount, active ? Rotation.COMPANION.getRotationSecondary() : null
            );
            count = 0;
            secondaryCount = 0;
         } else {
            this.updateDungeonNode();
         }
      }
   }

   public final void updateBlockPos(BlockPos pos, boolean flag) {
      this.updateActive(flag);
      blockPos = pos;
   }

   public final void updateDungeonNode() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      dungeonNodeValidator = null;
      blockPos = null;
      entry = null;
      secondaryEntry = null;
      count = 0;
      secondaryCount = 0;
   }

   private void updateBlockPosAlt(BlockPos pos, MovementRecordingCodec.RecordingSession recordingSession) {
      RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
      if (routesContext != null) {
         RoutesFeature.RoutesContext routesContext2 = routesContext;

         String str;
         try {
            str = recordingSession.finishAndEncode();
         } catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if (message == null) {
               message = "Invalid movement recording";
            }

            NebulaChatLogger.processTextSecondary("Dungeon Routes", message);
            return;
         }

         boolean flag = active;
         Rotation activeStartRotation = recordingSession.getActiveStartRotation();
         if (activeStartRotation != null) {
            Rotation rotation = activeStartRotation;
            boolean matched = flag;
            Rotation rotation2 = routesContext2.resolveTransformAlt(rotation);
            flag = matched;
            activeStartRotation = rotation2;
         } else {
            activeStartRotation = null;
         }

         BlockPos pos2 = routesContext2.resolveTransform(pos);
         int count2 = DungeonRouteEditorManager.INSTANCE.getCount();
         boolean isAuxActive = DungeonRouteEditorManager.INSTANCE.isAuxActive();
         int secondaryCount2 = DungeonRouteEditorManager.INSTANCE.getSecondaryCount();
         boolean isExtendedActive = DungeonRouteEditorManager.INSTANCE.isExtendedActive();
         boolean isDeferredActive = DungeonRouteEditorManager.INSTANCE.isDeferredActive();
         Object obj = null;
         short mask = 1536;
         boolean matched2 = false;
         boolean matched3 = false;
         boolean matched4 = isDeferredActive;
         boolean matched5 = isExtendedActive;
         int idx = secondaryCount2;
         boolean matched6 = isAuxActive;
         int index = count2;
         BlockPos pos3 = pos2;
         Rotation rotation3 = activeStartRotation;
         boolean matched7 = flag;
         MovementRecorderDungeonNode movementRecorderDungeonNode = new MovementRecorderDungeonNode(
            matched7, rotation3, str, pos3, index, matched6, idx, matched5, matched4, matched3, matched2, mask, (DefaultConstructorMarker)obj
         );
         routesContext2.getNodesList().add(movementRecorderDungeonNode);
         if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            RoutesFeature.INSTANCE.clearState();
         }

         NebulaChatLogger.processTextAlternate("Dungeon Routes", "Recorded new Movement Recorder node (" + recordingSession.getActiveFrameCount() + " ticks)");
      }
   }

   public final boolean isActive() {
      return this.isEntry() && !active;
   }

   public final void setDungeonNode(DungeonNodeValidator dungeonNodeValidator2) {
      this.updateActive((Boolean)dungeonNodeValidator2.getEnabledSecondary().getPendingToggle().getValue());
      dungeonNodeValidator = dungeonNodeValidator2;
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onPost(MinecraftTickEvent.Post post) {
      if (secondaryEntry != null) {
         MovementRecordingCodec.RecordedFrame recordedFrame = secondaryEntry;
         secondaryEntry = null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.updateDungeonNode();
         } else {
            LocalPlayer player2 = player;
            if (entry != null) {
               MovementRecordingCodec.RecordingSession recordingSession = entry;
               recordingSession.appendFrame(
                  MovementRecordingCodec.RecordedFrame.copyWithDefaults(recordedFrame, recordedFrame.getHeld() | MovementRecordingCodec.INSTANCE.captureHeldKeysMask(player2), 0, 0, null, 14, null)
               );
               if (recordingSession.getTotalFrameCount() >= 1000 || System.nanoTime() - timestamp >= 10000000000L) {
                  this.updateEntry();
               }
            }
         }
      }
   }

   public static final String computeRecording() {
      return "Recording: " + (entry != null ? entry.getActiveFrameCount() : 0) + " ticks. Press [TAB] to save.";
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateDungeonNode();
   }

   public final boolean isEntry() {
      return entry != null;
   }

   public final void updateEntry() {
      if (entry != null) {
         MovementRecordingCodec.RecordingSession recordingSession = entry;
         DungeonNodeValidator dungeonNodeValidator2 = dungeonNodeValidator;
         if (dungeonNodeValidator2 == null) {
            if (blockPos != null) {
               BlockPos pos = blockPos;
               INSTANCE.updateBlockPosAlt(pos, recordingSession);
            }
         } else if (dungeonNodeValidator2.isSecondaryEnabled()) {
            try {
               String str = recordingSession.finishAndEncode();
               DungeonNodeDraft enabledSecondary = dungeonNodeValidator2.getEnabledSecondary();
               if (enabledSecondary != null) {
                  DungeonNodeDraft dungeonNodeDraft = enabledSecondary;
                  dungeonNodeDraft.setText(str);
                  dungeonNodeDraft.setRotation(recordingSession.getActiveStartRotation());
               }

               dungeonNodeValidator2.setFallbackUi(null);
            } catch (IllegalArgumentException ex) {
               dungeonNodeValidator2.setFallbackUi(ex.getMessage());
            }

            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(dungeonNodeValidator2));
         }

         DungeonRouteEditorManager.INSTANCE.updateSecondaryActiveSecondary();
      }
   }
}
