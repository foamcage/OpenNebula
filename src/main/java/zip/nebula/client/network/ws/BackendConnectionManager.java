package zip.nebula.client.network.ws;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.failsafes.detector.DisconnectFailsafeFeature;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.feature.visuals.overlay.CosmeticArmorTrimManager;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.packet.BinaryPacket;
import zip.nebula.client.network.packet.SessionPackets.InformationPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RemoteToggleMacroPacket;
import zip.nebula.client.network.packet.CosmeticPackets.RequestCosmeticsPacket;
import zip.nebula.client.network.packet.TelemetryPackets.ScreenshotPacket;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.render.world.CapeRuntimeManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BackendConnectionManager {
   public static final BackendConnectionManager INSTANCE = new BackendConnectionManager();
   public static final ExecutorService workerExecutor = Executors.newFixedThreadPool(2, ((java.util.concurrent.ThreadFactory) BackendConnectionManager::resolveThread));
   public static boolean enabled;
   public static boolean primaryEnabled;
   public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static int count;

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code llIllllIllllllIIIlIIllIIllIIIIIlIIIllIlIIlIlllIIlIIllIlIIlllIIIl}
    */
   public final native void handleBackendReconnect();

   private static final void processTarget() {
      DisconnectFailsafeFeature.INSTANCE.setActive(true);
      ClientLevel level = MinecraftAccessor.getInstance().level;
      if (level != null) {
         level.disconnect(NebulaChatLogger.resolveLabelComponent("Disconnected by remote control"));
      }
   }

   private static final void processServerData(ServerData serverData) {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen == null) {
         screen = new TitleScreen();
      }

      ConnectScreen.startConnecting(screen, MinecraftAccessor.getInstance(), ServerAddress.parseString(serverData.ip), serverData, false, null);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code IlIlIlIlIIIlllIlIIIIlIlIIlIlllllIlIIIlIIIlIIlIllIlIlllIlllIIIlIl}
    */
   private final native void sendBackendPacket(BinaryPacket binaryPacket);

   private void processItems(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)item;
         if (cosmeticDTO.getData() instanceof CosmeticDataDTO.NickData) {
            list2.add(item);
         }
      }

      NickProtectFormatter.INSTANCE.applyItems((List)list2);
      iterable = list;
      list2 = new ArrayList();

      for (Object item2 : iterable) {
         CosmeticDTO cosmeticDTO2 = (CosmeticDTO)item2;
         if (cosmeticDTO2.getData() instanceof CosmeticDataDTO.CapeData) {
            list2.add(item2);
         }
      }

      CapeRuntimeManager.INSTANCE.applyItems((List)list2);
      iterable = list;
      list2 = new ArrayList();

      for (Object item3 : iterable) {
         CosmeticDTO cosmeticDTO3 = (CosmeticDTO)item3;
         if (cosmeticDTO3.getData() instanceof CosmeticDataDTO.TrimData) {
            list2.add(item3);
         }
      }

      CosmeticArmorTrimManager.INSTANCE.syncPlayerCosmetics((List)list2);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code IlIlIIIlIIlIllIlIlIlllIIllIllllIllllIIIllllIllIlllllIlIIIIllIlIl}
    */
   public final native void dispatchIncomingPacket(BinaryPacket binaryPacket);

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf9b950}
    * JNI Export: {@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code llIllIIIIlllIllIIIIIIlllIlIIlIIlIlIIllIlllIlllIIIlIlIllIlIlllIll}
    */
   public final native void handleIncomingBinaryFrame(byte[] byteVals);

   public final void processTargetPrimary() {
      DuelSessionManager.INSTANCE.registerEnabled(true);
      if (MinecraftAccessor.getMinecraft() != null) {
         NebulaChatLogger.processTextInternal("Reconnected to backend!");
      }

      primaryEnabled = false;
      lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      if (MinecraftAccessor.getMinecraft() != null) {
         this.dispatchIncomingPacket(new RequestCosmeticsPacket((short)0, 1, null));
      }
   }

   public final void processTargetSecondary() {
      DuelSessionManager.INSTANCE.registerEnabled(false);
      if (MinecraftAccessor.getMinecraft() != null) {
         NebulaChatLogger.processTextPrimary("Disconnected from backend!");
      }

      lastUpdateInstant = System.INSTANCE.now();
   }

   public final void setEnabled(boolean flag) {
      enabled = flag;
   }

   @JvmStatic
   public static final void processCompletionCallback(Runnable task) {
      workerExecutor.execute(task);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code IlIlIIIIlIlIlIIllIIIlIlIllIllllllIIlIllIlIIIlllllIIlIIllIlIlllll}
    */
   public final native boolean isBackendAuthenticated();

   private static final Unit resolveTarget(BinaryPacket binaryPacket) {
      Unit unit;
      if (((RemoteToggleMacroPacket)binaryPacket).getMacro() == null) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, null, null, 3, null);
         unit = Unit.INSTANCE;
      } else {
         MacroBase macroBase = NebulaTelemetryClient.INSTANCE
            .resolveMacroByName(((RemoteToggleMacroPacket)binaryPacket).getMacro());
         if (macroBase != null) {
            KeybindSetting toggleKeybind = macroBase.getToggleKeybind();
            if (toggleKeybind != null) {
               Function1 onTriggerCallback = toggleKeybind.getOnTriggerCallback();
               if (onTriggerCallback != null) {
                  Function1 callback = onTriggerCallback;
                  callback.invoke(true);
                  return Unit.INSTANCE;
               }
            }
         }

         if (macroBase != null) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, macroBase, null, 2, null);
            unit = Unit.INSTANCE;
         } else {
            unit = null;
         }
      }

      return unit;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code IlIIIllIIIlIlIllIIIIllIIlIlIIIIIllIlllllIIlIIlIIIIIlIIllllllIlll}
    */
   public final native boolean isBackendConnected();

   private void processCosmeticDTO(CosmeticDTO cosmeticDTO, boolean flag) {
      switch ((Object) (cosmeticDTO.getData())) {
         case zip.nebula.client.network.dto.feature.CosmeticDataDTO.NickData _ -> {
      if (flag) {
               NickProtectFormatter.INSTANCE.applyCosmeticDTO(cosmeticDTO);
            } else {
               NickProtectFormatter.INSTANCE.applyCosmeticDTOPrimary(cosmeticDTO);
            }
         }
         case zip.nebula.client.network.dto.feature.CosmeticDataDTO.CapeData _ -> {
      if (flag) {
               CapeRuntimeManager.INSTANCE.applyUniqueId(cosmeticDTO.getUuid());
            } else {
               CapeRuntimeManager.INSTANCE.applyCosmeticDTO(cosmeticDTO);
            }
         }
         case zip.nebula.client.network.dto.feature.CosmeticDataDTO.TrimData _ -> {
      if (flag) {
               CosmeticArmorTrimManager.INSTANCE.removePlayerCosmetic(cosmeticDTO.getUuid());
            } else {
               CosmeticArmorTrimManager.INSTANCE.updatePlayerCosmetic(cosmeticDTO);
            }
         }
         case null, default -> {
      return;
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9b950} ({@code Java_zip_nebula_client_IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIIllIllllllIllIlllIllIIlllllIlIlIlllIIlIIIllIIIlllIlIIIIl}
    * @jniSymbol {@code lIlIlIllIIIIllIIlIllIIlIIlIIlllIlIlllIlIllIlIIlIllIlIlllIIlIlIll}
    */
   public final native void startBackendSession();

   @Subscribe(
      priority = 100
   )
   private void onStart(ClientTickEvent.Start start) {
      if (!Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_PAST()) && !primaryEnabled) {
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant), DurationKt.toDuration(5, DurationUnit.MINUTES))
            > 0) {
            primaryEnabled = true;
            NebulaChatLogger.processTextPrimary("Lost connection to the backend, you will be unable to use Nebula features until you connect again.");
         }

         if (enabled) {
            int idx = count++;
         }

         if (count >= 600) {
            java.lang.System.exit(0);
            throw new RuntimeException("System.exit returned normally, while it was supposed to halt JVM.");
         }
      }
   }

   public static final Thread resolveThread(Runnable task) {
      Thread thread = new Thread(task);
      thread.setDaemon(true);
      return thread;
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final BinaryPacket clientInterface;

      public AsyncTask(BinaryPacket clientInterface2, Continuation continuation) {
         super(2, continuation);
         this.clientInterface = clientInterface2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);

               Object item;
               try {
                  item = KotlinResultUtils.of(MinecraftAccessor.getInstance());
               } catch (Throwable throwable) {
                  item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               Minecraft mc = (Minecraft)(KotlinResultUtils.isFailure(item) ? null : item);
               if (mc == null) {
                  return Unit.INSTANCE;
               }

               Minecraft mc2 = mc;
               BackendConnectionManager backendConnectionManager = BackendConnectionManager.INSTANCE;
               String requestId = ((InformationPacket)this.clientInterface).getRequestId();
               boolean flag = mc2.getCurrentServer() != null;
               boolean isActive = SkyBlockProfileTracker.INSTANCE.isActive();
               boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
               String secondaryText = SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText();
               String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
               boolean hasState = MacroLifecycleManager.INSTANCE.hasState();
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               String str = activeMacro != null ? activeMacro.getMacroName() : null;
               Map map = NebulaTelemetryClient.INSTANCE.collectMacroStatusMap();
               backendConnectionManager.dispatchIncomingPacket(
                  new InformationPacket(requestId, Boolean.valueOf(false), Boolean.valueOf(flag), Boolean.valueOf(isActive), Boolean.valueOf(isSecondaryActive), secondaryText, deferred_text, Boolean.valueOf(hasState), str, null, map)
               );
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         BackendConnectionManager.AsyncTask asyncTask = new BackendConnectionManager.AsyncTask(this.clientInterface, continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((BackendConnectionManager.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public Object primaryPayload;
      public Object secondaryPayload;
      public int label;
      public final BinaryPacket clientInterface;

      public PrimaryAsyncTask(BinaryPacket clientInterface2, Continuation continuation) {
         super(2, continuation);
         this.clientInterface = clientInterface2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         BackendConnectionManager backendConnectionManager;
         String str;
         Boolean boolVal;
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (!Objects.equals(((ScreenshotPacket)this.clientInterface).isTakeShot(), Boolean.valueOf(true))) {
                  return Unit.INSTANCE;
               }

               item = BackendConnectionManager.INSTANCE;
               String requestId = ((ScreenshotPacket)this.clientInterface).getRequestId();
               boolVal = Boolean.valueOf(false);
               str = requestId;
               backendConnectionManager = (BackendConnectionManager)item;
               item = NebulaTelemetryClient.INSTANCE;
               Continuation continuation = this;
               this.payload = backendConnectionManager;
               this.primaryPayload = str;
               this.secondaryPayload = boolVal;
               this.label = 1;
               item = (NebulaTelemetryClient)((NebulaTelemetryClient)(item)).sendHeartbeatAsync(continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolVal = (Boolean)this.secondaryPayload;
               str = (String)this.primaryPayload;
               backendConnectionManager = (BackendConnectionManager)this.payload;
               ResultKt.throwOnFailure(obj);
               item = (NebulaTelemetryClient)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object item2 = item;
         String text = (String)item2;
         backendConnectionManager.dispatchIncomingPacket(new ScreenshotPacket(str, boolVal, text));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BackendConnectionManager.PrimaryAsyncTask(this.clientInterface, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((BackendConnectionManager.PrimaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
