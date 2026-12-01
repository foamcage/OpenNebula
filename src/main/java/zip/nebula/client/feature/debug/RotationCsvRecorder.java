package zip.nebula.client.feature.debug;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.text.Charsets;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationSample;
public final class RotationCsvRecorder {
   public static final RotationCsvRecorder INSTANCE = new RotationCsvRecorder();
   public static final ArrayList entries = new ArrayList();
   public static boolean enabled;

   public final List getItems() {
      enabled = false;
      return CollectionsKt.toList(entries);
   }



   @Subscribe
   private void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      if (enabled && entries.size() < 400000) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            entries.add(
               new RotationSample(
                  (double)System.nanoTime() * 1.0E-9,
                  (double)player2.getYRot(),
                  (double)player2.getXRot(),
                  RotationController.INSTANCE.isRunning() || RotationController.INSTANCE.isStateAlternate()
               )
            );
         }
      }
   }

   static {
   }

   public final boolean isEnabled() {
      return enabled;
   }

   public final void resetState() {
      entries.clear();
      enabled = true;
   }

   public final File resolveFileForItems(List list, String str) {
      try {
      File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "rotation_recordings");
      file.mkdirs();
      File file2 = FilesKt.resolve(file, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + "-" + str + ".csv");
      Charset UTF_8 = Charsets.UTF_8;
      short mask = 8192;
      Writer outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file2), UTF_8);
      Closeable closeable = outputStreamWriter instanceof BufferedWriter ? (BufferedWriter)outputStreamWriter : new BufferedWriter(outputStreamWriter, mask);
      Throwable ex = null;

      try {
         BufferedWriter bufferedWriter = (BufferedWriter)closeable;
         bufferedWriter.write("t_ms,yaw,pitch,driven\n");
         RotationSample rotationSample = (RotationSample)CollectionsKt.firstOrNull(list);
         double value = rotationSample != null ? rotationSample.getTimestamp() : 0.0;

         for (RotationSample rotationSample2 : ((Iterable<RotationSample>)(list))) {
            String text = "%.3f,%.5f,%.5f,%d\n";
            Locale ROOT = Locale.ROOT;
            Object[] objs = new Object[]{(rotationSample2.getTimestamp() - value) * 1000.0, rotationSample2.getYaw(), rotationSample2.getPitch(), rotationSample2.isSynthetic() ? 1 : 0};
            bufferedWriter.write(String.format(ROOT, text, objs));
         }

      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         CloseableKt.closeFinally(closeable, ex);
      }

      return file2;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }
}
