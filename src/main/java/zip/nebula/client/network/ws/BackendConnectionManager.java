package zip.nebula.client.network.ws;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.time.Clock;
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
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.failsafes.detector.DisconnectFailsafeFeature;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.feature.visuals.overlay.CosmeticArmorTrimManager;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.packet.BinaryPacket;
import zip.nebula.client.network.packet.CosmeticPackets.RequestCosmeticsPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RemoteToggleMacroPacket;
import zip.nebula.client.network.packet.SessionPackets.InformationPacket;
import zip.nebula.client.network.packet.TelemetryPackets.ScreenshotPacket;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.render.world.CapeRuntimeManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BackendConnectionManager {
    public static final BackendConnectionManager INSTANCE = new BackendConnectionManager();
    public static final ExecutorService workerExecutor = Executors.newFixedThreadPool(
        2,
        (ThreadFactory) BackendConnectionManager::resolveThread
    );
    public static boolean enabled;
    public static boolean primaryEnabled;
    public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static int count;

    public final void handleBackendReconnect() {
    }

    private static void processTarget() {
        DisconnectFailsafeFeature.INSTANCE.setActive(true);
        ClientLevel level = MinecraftAccessor.getInstance().level;
        if (level != null) {
            level.disconnect(NebulaChatLogger.resolveLabelComponent("Disconnected by remote control"));
        }
    }

    private static void processServerData(ServerData serverData) {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (screen == null) {
            screen = new TitleScreen();
        }
        ConnectScreen.startConnecting(
            screen,
            MinecraftAccessor.getInstance(),
            ServerAddress.parseString(serverData.ip),
            serverData,
            false,
            null
        );
    }

    private void sendBackendPacket(BinaryPacket binaryPacket) {
    }

    private void processItems(List list) {
        NickProtectFormatter.INSTANCE.applyItems(filterCosmeticsByData(list, CosmeticDataDTO.NickData.class));
        CapeRuntimeManager.INSTANCE.applyItems(filterCosmeticsByData(list, CosmeticDataDTO.CapeData.class));
        CosmeticArmorTrimManager.INSTANCE.syncPlayerCosmetics(
            filterCosmeticsByData(list, CosmeticDataDTO.TrimData.class)
        );
    }

    private static <T> List<CosmeticDTO> filterCosmeticsByData(List items, Class<T> dataType) {
        List<CosmeticDTO> filtered = new ArrayList<>();
        for (Object item : items) {
            CosmeticDTO dto = (CosmeticDTO) item;
            if (dataType.isInstance(dto.getData())) {
                filtered.add(dto);
            }
        }
        return filtered;
    }

    public final void dispatchIncomingPacket(BinaryPacket binaryPacket) {
    }

    public final void handleIncomingBinaryFrame(byte[] byteVals) {
    }

    public final void processTargetPrimary() {
        DuelSessionManager.INSTANCE.registerEnabled(true);
        if (MinecraftAccessor.getMinecraft() != null) {
            NebulaChatLogger.processTextInternal("Reconnected to backend!");
        }
        primaryEnabled = false;
        lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        if (MinecraftAccessor.getMinecraft() != null) {
            this.dispatchIncomingPacket(new RequestCosmeticsPacket((short) 0, 1, null));
        }
    }

    public final void processTargetSecondary() {
        DuelSessionManager.INSTANCE.registerEnabled(false);
        if (MinecraftAccessor.getMinecraft() != null) {
            NebulaChatLogger.processTextPrimary("Disconnected from backend!");
        }
        lastUpdateInstant = Clock.System.INSTANCE.now();
    }

    public final void setEnabled(boolean flag) {
        enabled = flag;
    }

    @JvmStatic
    public static final void processCompletionCallback(Runnable task) {
        workerExecutor.execute(task);
    }

    public final boolean isBackendAuthenticated() {
        return false;
    }

    @SuppressWarnings("unchecked")
    private static Unit resolveTarget(BinaryPacket binaryPacket) {
        String macroName = ((RemoteToggleMacroPacket) binaryPacket).getMacro();
        if (macroName == null) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, null, null, 3, null);
            return Unit.INSTANCE;
        }

        MacroBase macroBase = NebulaTelemetryClient.INSTANCE.resolveMacroByName(macroName);
        if (macroBase == null) {
            return null;
        }
        KeybindSetting toggleKeybind = macroBase.getToggleKeybind();
        if (toggleKeybind != null) {
            Function1 onTriggerCallback = toggleKeybind.getOnTriggerCallback();
            if (onTriggerCallback != null) {
                onTriggerCallback.invoke(Boolean.TRUE);
                return Unit.INSTANCE;
            }
        }
        MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, macroBase, null, 2, null);
        return Unit.INSTANCE;
    }

    public final boolean isBackendConnected() {
        return false;
    }

    private void processCosmeticDTO(CosmeticDTO cosmeticDTO, boolean remove) {
        switch ((Object) cosmeticDTO.getData()) {
            case CosmeticDataDTO.NickData ignored -> {
                if (remove) {
                    NickProtectFormatter.INSTANCE.applyCosmeticDTO(cosmeticDTO);
                } else {
                    NickProtectFormatter.INSTANCE.applyCosmeticDTOPrimary(cosmeticDTO);
                }
            }
            case CosmeticDataDTO.CapeData ignored -> {
                if (remove) {
                    CapeRuntimeManager.INSTANCE.applyUniqueId(cosmeticDTO.getUuid());
                } else {
                    CapeRuntimeManager.INSTANCE.applyCosmeticDTO(cosmeticDTO);
                }
            }
            case CosmeticDataDTO.TrimData ignored -> {
                if (remove) {
                    CosmeticArmorTrimManager.INSTANCE.removePlayerCosmetic(cosmeticDTO.getUuid());
                } else {
                    CosmeticArmorTrimManager.INSTANCE.updatePlayerCosmetic(cosmeticDTO);
                }
            }
            case null, default -> {
            }
        }
    }

    public final void startBackendSession() {
    }

    @Subscribe(priority = 100)
    public final void onStart(ClientTickEvent.Start start) {
        if (Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_PAST()) || primaryEnabled) {
            return;
        }
        long elapsed = KotlinStdlib.instantMinus(Clock.System.INSTANCE.now(), lastUpdateInstant);
        if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(5, DurationUnit.MINUTES)) > 0) {
            primaryEnabled = true;
            NebulaChatLogger.processTextPrimary(
                "Lost connection to the backend, you will be unable to use Nebula features until you connect again."
            );
        }

        if (enabled) {
            count++;
        }
        if (count >= 600) {
            System.exit(0);
            throw new RuntimeException("System.exit returned normally, while it was supposed to halt JVM.");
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
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            Minecraft mc = resolveMinecraftSafely();
            if (mc == null) {
                return Unit.INSTANCE;
            }

            String requestId = ((InformationPacket) this.clientInterface).getRequestId();
            boolean inServer = mc.getCurrentServer() != null;
            boolean isActive = SkyBlockProfileTracker.INSTANCE.isActive();
            boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
            String secondaryText = SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText();
            String deferredText = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
            boolean hasState = MacroLifecycleManager.INSTANCE.hasState();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            String macroName = activeMacro != null ? activeMacro.getMacroName() : null;
            Map statusMap = NebulaTelemetryClient.INSTANCE.collectMacroStatusMap();

            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(
                new InformationPacket(
                    requestId,
                    Boolean.FALSE,
                    Boolean.valueOf(inServer),
                    Boolean.valueOf(isActive),
                    Boolean.valueOf(isSecondaryActive),
                    secondaryText,
                    deferredText,
                    Boolean.valueOf(hasState),
                    macroName,
                    null,
                    statusMap
                )
            );
            return Unit.INSTANCE;
        }

        private static Minecraft resolveMinecraftSafely() {
            Object item;
            try {
                item = KotlinResultUtils.of(MinecraftAccessor.getInstance());
            } catch (Throwable ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to access Minecraft instance", ex);
                item = KotlinResultUtils.of(ResultKt.createFailure(ex));
            }
            return KotlinResultUtils.isFailure(item) ? null : (Minecraft) item;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AsyncTask asyncTask = new AsyncTask(this.clientInterface, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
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
            BackendConnectionManager manager;
            String requestId;
            Boolean takeShot;
            Object item;

            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ScreenshotPacket packet = (ScreenshotPacket) this.clientInterface;
                    if (!Objects.equals(packet.isTakeShot(), Boolean.TRUE)) {
                        return Unit.INSTANCE;
                    }
                    manager = BackendConnectionManager.INSTANCE;
                    requestId = packet.getRequestId();
                    takeShot = Boolean.FALSE;
                    this.payload = manager;
                    this.primaryPayload = requestId;
                    this.secondaryPayload = takeShot;
                    this.label = 1;
                    item = NebulaTelemetryClient.INSTANCE.sendHeartbeatAsync(this);
                    if (item == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    takeShot = (Boolean) this.secondaryPayload;
                    requestId = (String) this.primaryPayload;
                    manager = (BackendConnectionManager) this.payload;
                    ResultKt.throwOnFailure(obj);
                    item = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            manager.dispatchIncomingPacket(new ScreenshotPacket(requestId, takeShot, (String) item));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PrimaryAsyncTask(this.clientInterface, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
