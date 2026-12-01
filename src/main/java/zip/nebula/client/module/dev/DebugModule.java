package zip.nebula.client.module.dev;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.debug.ChatClickDumperFeature;
import zip.nebula.client.feature.debug.DebugBoundsOverlay;
import zip.nebula.client.feature.debug.DebugCommandHandler;
import zip.nebula.client.feature.debug.InventoryDumperFeature;
import zip.nebula.client.feature.debug.ItemMetadataCopierFeature;
import zip.nebula.client.feature.debug.MineshaftCaptureFeature;
import zip.nebula.client.feature.debug.MiningStopsFeature;
import zip.nebula.client.feature.debug.PacketDumpFormatter;
import zip.nebula.client.feature.debug.PacketLoggerFeature;
import zip.nebula.client.feature.debug.PlaytimeFarmerFeature;
import zip.nebula.client.feature.debug.RescueCaptureFeature;
import zip.nebula.client.feature.debug.RotationCsvRecorder;
import zip.nebula.client.feature.debug.TickLoggerFeature;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Movement;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationMetricsFormatter;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DebugModule extends FeatureModule {
   public static final DebugModule INSTANCE = new DebugModule();
   public static final String TERMINAL = "terminal";
   public static List items;
   public static List itemsPrimary;
   @Override
   public String getIconName() {
      return TERMINAL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(PlaytimeFarmerFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return itemsPrimary;
   }

   public DebugModule() {
      super("Dev", "Debug Module", "Packet logging and capture, item and inventory dumps, dev commands.");
   }


   @Command(
      name = "nebula rotations"
   )
   public final static class RotationCommandHandler {
      public static final DebugModule.RotationCommandHandler INSTANCE = new DebugModule.RotationCommandHandler();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "block"
      )
      @Permission({"nebula.dev"})
      public final void executeBlock() {
         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
         if (blockHitResult != null && blockHitResult.getType() == HitResult.Type.BLOCK) {
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE, new BlockAim(blockHitResult.getBlockPos(), 6.0), null, false, 6, null
            );
         } else {
            NebulaChatLogger.processTextSecondary("Rotations", "Look at a block");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "record"
      )
      @Permission({"nebula.dev"})
      public final void executeRecord() {
         if (!RotationCsvRecorder.INSTANCE.isEnabled()) {
            RotationCsvRecorder.INSTANCE.resetState();
            NebulaChatLogger.processText("Rotations", "Recording your mouse. Aim at things for a while, then run this again.");
         } else {
            List items2 = RotationCsvRecorder.INSTANCE.getItems();
            Iterable iterable = RotationMetricsFormatter.INSTANCE.resolveItems(items2);
            Collection list = new ArrayList();

            for (Object item : iterable) {
               Movement movement = (Movement)item;
               if (!movement.isDriven()) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            NebulaChatLogger.processText("Rotations", "Your mouse:");
            iterable = RotationMetricsFormatter.INSTANCE.resolveNoMovements(list2);

            for (Object item2 : iterable) {
               String str = (String)item2;
               NebulaChatLogger.processText("Rotations", str);
            }

            NebulaChatLogger.processText("Rotations", "Saved to " + RotationCsvRecorder.INSTANCE.resolveFileForItems(items2, "player").getName());
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "test loose"
      )
      @Permission({"nebula.dev"})
      public final void executeTestLoose(@OptionalArg("count") Integer intVal, @OptionalArg("range") Double doubleVal, @OptionalArg("modifier") Double doubleVal2) {
         DebugModule.RotationCommandHandler.RotationBenchRunner.INSTANCE.applyCount(intVal != null ? intVal : 20, doubleVal != null ? doubleVal : 60.0, false, doubleVal2 != null ? doubleVal2 : 1.0);
         NebulaChatLogger.processText("Rotations", "Turning to " + (intVal != null ? intVal : 20) + " random targets...");
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "track"
      )
      @Permission({"nebula.dev"})
      public final void executeTrack() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               Iterable iterable = level.entitiesForRendering();
               if (iterable != null) {
                  Collection list = new ArrayList();

                  for (Object item : iterable) {
                     if (item instanceof LivingEntity) {
                        list.add(item);
                     }
                  }

                  Iterable iterable2 = (List)list;
                  Collection list2 = new ArrayList();

                  for (Object item2 : iterable2) {
                     LivingEntity livingEntity = (LivingEntity)item2;
                     if (livingEntity != player2 && livingEntity.isAlive() && livingEntity.distanceTo(player2) < 20.0F) {
                        list2.add(item2);
                     }
                  }

                  Iterable iterable3 = (List)list2;
                  Iterator it = iterable3.iterator();
                  if (!it.hasNext()) {
                     player = null;
                  } else {
                     Object obj = it.next();
                     if (!it.hasNext()) {
                        player = (LocalPlayer)obj;
                     } else {
                        LivingEntity livingEntity2 = (LivingEntity)obj;
                        float distance2 = livingEntity2.distanceTo(player2);

                        do {
                           Object item3 = it.next();
                           LivingEntity livingEntity3 = (LivingEntity)item3;
                           float distance3 = livingEntity3.distanceTo(player2);
                           if (Float.compare(distance2, distance3) > 0) {
                              obj = item3;
                              distance2 = distance3;
                           }
                        } while (it.hasNext());

                        player = (LocalPlayer)obj;
                     }
                  }

                  LivingEntity livingEntity4 = player;
                  if (livingEntity4 != null) {
                     RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(livingEntity4, 20.0), null, false, 6, null);
                     NebulaChatLogger.processText("Rotations", "Tracking " + livingEntity4.getName().getString());
                     return;
                  }
               }
            }

            NebulaChatLogger.processTextSecondary("Rotations", "No mob within 20 blocks");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "stop"
      )
      @Permission({"nebula.dev"})
      public final void executeStop() {
         DebugModule.RotationCommandHandler.RotationBenchRunner.INSTANCE.updateStatePrimary();
         RotationController.INSTANCE.stopTask();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "test"
      )
      @Permission({"nebula.dev"})
      public final void executeTest(@OptionalArg("count") Integer intVal, @OptionalArg("range") Double doubleVal, @OptionalArg("modifier") Double doubleVal2) {
         DebugModule.RotationCommandHandler.RotationBenchRunner.INSTANCE.applyCount(intVal != null ? intVal : 20, doubleVal != null ? doubleVal : 60.0, true, doubleVal2 != null ? doubleVal2 : 1.0);
         NebulaChatLogger.processText("Rotations", "Turning to " + (intVal != null ? intVal : 20) + " random targets...");
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "idle"
      )
      @Permission({"nebula.dev"})
      public final void executeIdle(@OptionalArg("activity") Double doubleVal) {
         RotationController.invokeWithDefaults(RotationController.INSTANCE, 0.0F, doubleVal != null ? doubleVal : 1.0, 0.0, null, 0.0, 29, null);
      }

      public final static class RotationBenchRunner {
         public static final DebugModule.RotationCommandHandler.RotationBenchRunner INSTANCE = new DebugModule.RotationCommandHandler.RotationBenchRunner();
         public static int count;
         public static double distance = 60.0;
         public static boolean enabled = true;
         public static double distancePrimary = 1.0;
         public static Rotation rotation = Rotation.COMPANION.getRotation();
         public static RotationHandle context;
         public static double distanceSecondary;
         public static double distanceFallback;
         public static final ArrayList entries = new ArrayList();

         public final void applyCount(int idx, double doubleVal, boolean flag, double doubleVal2) {
            this.updateStatePrimary();
            distance = doubleVal;
            enabled = flag;
            distancePrimary = doubleVal2;
            rotation = Rotation.COMPANION.getRotationSecondary();
            count = idx;
            entries.clear();
            distanceFallback = this.getDistance() + 0.5;
            RotationCsvRecorder.INSTANCE.resetState();
         }

         private double getDistance() {
            return (double)System.nanoTime() * 1.0E-9;
         }

         private void updateState() {
            List items2 = RotationCsvRecorder.INSTANCE.getItems();
            List list = RotationMetricsFormatter.INSTANCE.resolveItems(items2);
            String str = enabled ? "exact" : "loose";
            int idx = (int)distance;
            double value = distancePrimary;
            int index = idx;
            String text = str;
            NebulaChatLogger.processText("Rotations", "Hand test (" + text + " targets, \u00b1" + index + "\u00b0, modifier " + value + "):");
            Iterable iterable = RotationMetricsFormatter.INSTANCE.resolveNoMovements(list);

            for (Object item : iterable) {
               String text2 = (String)item;
               NebulaChatLogger.processText("Rotations", text2);
            }

            if (!entries.isEmpty()) {
               String text3 = "Time to settle: avg %.0f ms";
               Object[] objs = new Object[]{CollectionsKt.averageOfDouble(entries) * 1000.0};
               NebulaChatLogger.processText("Rotations", String.format(text3, objs));
            }

            File file = RotationCsvRecorder.INSTANCE.resolveFileForItems(items2, "hand");
            NebulaChatLogger.processText("Rotations", "Saved to " + file.getName());
         }

         @Subscribe
         public final void onStart(ClientTickEvent.Start start) {
            if (this.isReady()) {
               double distance2 = this.getDistance();
               RotationHandle rotationHandle = context;
               if (rotationHandle == null) {
                  if (!(distance2 < distanceFallback)) {
                     if (count == 0) {
                        this.updateState();
                     } else {
                        int idx = count;
                        count = idx + -1;
                        Rotation rotation2 = new Rotation(
                           rotation.getYaw() + (float)Random.Default.nextDouble(-distance, distance),
                           RangesKt.coerceIn(
                              rotation.getPitch() + (float)Random.Default.nextDouble(-distance / (double)3, distance / (double)3), -60.0F, 60.0F
                           )
                        );
                        RotationTarget rotationTarget = enabled
                           ? new ExactAim(rotation2.getRotationAlt())
                           : new ViewAim(rotation2, 1.5F);
                        context = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE, rotationTarget, new AimSettings(distancePrimary, false), false, 4, null
                        );
                        distanceSecondary = distance2;
                     }
                  }
               } else {
                  boolean flag = rotationHandle.isState() || !rotationHandle.isStateSecondary();
                  if (flag || !(distance2 - distanceSecondary < 5.0)) {
                     entries.add(distance2 - distanceSecondary);
                     context = null;
                     distanceFallback = distance2 + Random.Default.nextDouble(0.35, 0.9);
                  }
               }
            }
         }

         public final void updateStatePrimary() {
            if (this.isReady()) {
               count = 0;
               if (context != null) {
                  context.processTarget();
               }

               context = null;
               RotationCsvRecorder.INSTANCE.getItems();
            }
         }

         public final boolean isReady() {
            return count > 0 || context != null;
         }
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            PacketDumpFormatter.INSTANCE,
            PacketLoggerFeature.INSTANCE,
            InventoryDumperFeature.INSTANCE,
            ItemMetadataCopierFeature.INSTANCE,
            ChatClickDumperFeature.INSTANCE,
            TickLoggerFeature.INSTANCE,
            DebugBoundsOverlay.INSTANCE,
            MineshaftCaptureFeature.INSTANCE,
            RescueCaptureFeature.INSTANCE,
            MiningStopsFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
         objs = new Object[]{DebugCommandHandler.INSTANCE, DebugModule.RotationCommandHandler.INSTANCE};
         itemsPrimary = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
