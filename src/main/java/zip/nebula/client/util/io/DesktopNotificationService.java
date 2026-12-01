package zip.nebula.client.util.io;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DesktopNotificationService {
   public static final DesktopNotificationService INSTANCE = new DesktopNotificationService();
   public static TrayIcon systemTrayIcon;
   public static final ExecutorService workerExecutor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) DesktopNotificationService::resolveNebulaNotifications));
   public static boolean enabled;

   public final void processText(String str, String str2) {
      workerExecutor.execute(((Runnable) () -> DesktopNotificationService.processTextAlternate(str, str2)));
   }

   private void processTextPrimary(String str, String str2) {
      try {
      if (!enabled) {
         if (!SystemTray.isSupported()) {
            NebulaClient.INSTANCE.getLOGGER().error("SystemTray is not supported on this system.");
         } else {
            SystemTray systemTray = SystemTray.getSystemTray();
            if (systemTrayIcon == null) {
               BufferedImage bufferedImage = ImageIO.read(
                  new ByteArrayInputStream(NebulaRuntime.resolveFlagByte(NebulaRuntime.resolveNebula("images/icons/branding/nebula-blue.png")))
               );
               TrayIcon trayIcon = new TrayIcon(bufferedImage, "Nebula Client");
               trayIcon.setImageAutoSize(true);
               systemTray.add(trayIcon);
               systemTrayIcon = trayIcon;
            }

            if (systemTrayIcon != null) {
               systemTrayIcon.displayMessage(str, str2, MessageType.INFO);
            }
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private void processTarget() {
      enabled = true;
      if (systemTrayIcon != null) {
         TrayIcon trayIcon = systemTrayIcon;
         SystemTray.getSystemTray().remove(trayIcon);
      }

      systemTrayIcon = null;
   }

   private void processOsascript(String str, String str2) {
      try {
      String[] strs = new String[]{"osascript", "-e", "display notification \"" + str2 + "\" with title \"" + str + "\""};
      new ProcessBuilder(strs).start();
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private void processTextSecondary(String str, String str2) {
      try {
      String notificationLinuxCommand = ClientGeneralSettings.INSTANCE.getNotificationLinuxCommand();
      if (notificationLinuxCommand.length() != 0) {
         Runtime runtime = Runtime.getRuntime();
         String[] strs = new String[]{
            (KotlinStdlib.replaceString(notificationLinuxCommand, "{title}", str, false, 4)).replace("{message}", str2)
         };
         runtime.exec(strs);
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final Thread resolveNebulaNotifications(Runnable task) {
      Thread thread = new Thread(task, "Nebula-Notifications");
      thread.setDaemon(true);
      return thread;
   }

   public static final void processTextAlternate(String str, String str2) {
      try {
         Integer index = NebulaRuntime.getIndex();
         byte sizeDp = 1;
         if (index != null && index == sizeDp) {
            INSTANCE.processTextPrimary(str, str2);
         } else {
            sizeDp = 2;
            if (index != null && index == sizeDp) {
               INSTANCE.processOsascript(str, str2);
            } else {
               sizeDp = 3;
               if (index != null && index == sizeDp) {
                  INSTANCE.processTextSecondary(str, str2);
               } else {
                  NebulaClient.INSTANCE.getLOGGER().warn("Received notification for unsupported system: " + str + " - " + str2);
               }
            }
         }
      } catch (Exception ex) {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to send notification: " + str + " - " + str2, ex);
      }
   }

   public static final ExecutorService getWorkerExecutor() {
      return workerExecutor;
   }

   public static final void processDesktopNotificationService(DesktopNotificationService desktopNotificationService) {
      desktopNotificationService.processTarget();
   }

   static {
      ShutdownHookManager.INSTANCE.registerCloseHook(new DesktopNotificationService.CoroutineTask(null));
   }

   public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      public CoroutineTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               DesktopNotificationService.getWorkerExecutor().execute(((Runnable) () -> DesktopNotificationService.CoroutineTask.processDesktopNotificationService(DesktopNotificationService.INSTANCE)));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new DesktopNotificationService.CoroutineTask(continuation);
      }

      public final Object invokeSuspendBody(Continuation continuation) {
         return ((DesktopNotificationService.CoroutineTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processDesktopNotificationService(DesktopNotificationService desktopNotificationService) {
         DesktopNotificationService.processDesktopNotificationService(desktopNotificationService);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeSuspendBody((Continuation)obj);
      }
   }
}
