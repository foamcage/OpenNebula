package zip.nebula.client.feature.failsafes;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.Supplier;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.nativebridge.CinewireRecorderBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;


public final class RecordingFeature implements FeatureBase {

    public static final RecordingFeature INSTANCE = new RecordingFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new MutablePropertyReference1Impl(RecordingFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(RecordingFeature.class, "clipOnBan", "getClipOnBan()Z", 0),
        new PropertyReference1Impl(RecordingFeature.class, "clipOnFailsafe", "getClipOnFailsafe()Z", 0)
    };
    public static final SettingCategory recordingCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            FailsafesModule.INSTANCE.getConfigManager(), "Recording", null, 2, null);
    public static final ToggleSetting enabledSetting = SettingCategory.invokeWithDefaults(
            INSTANCE.getSettingCategory(),
            true,
            "Enabled",
            null,
            null,
            (Function1) boolVal -> RecordingFeature.resolveEnabled(((Boolean) boolVal).booleanValue()),
            12,
            null);
    public static final ToggleSetting clipOnBanSetting = SettingCategory.invokeWithDefaults(
            INSTANCE.getSettingCategory(),
            true,
            "Clip on Ban",
            "Automatically save a clip when banned.",
            (Function0) RecordingFeature::shouldRecordingReady,
            null,
            16,
            null);
    public static final ToggleSetting clipOnFailsafeSetting = SettingCategory.invokeWithDefaults(
            INSTANCE.getSettingCategory(),
            true,
            "Clip on Failsafe",
            "Automatically save a clip when a failsafe is triggered.",
            (Function0) RecordingFeature::shouldRecordingReady,
            null,
            16,
            null);

    private static final int CLIP_WIDTH = 1280;
    private static final int CLIP_HEIGHT = 720;
    private static final long TARGET_FRAME_INTERVAL_NS = 33_333_333L;
    private static final int READBACK_RING_SIZE = 3;
    private static final int RGBA_BYTES_PER_PIXEL = 4;
    private static final int GPU_READBACK_BUFFER_USAGE = 13;

    public static volatile boolean active;
    public static long timestamp;
    public static FailsafeVideoRecorder failsafeVideoRecorder;
    public static long TIMESTAMP = -1L;
    public static volatile long secondaryTimestamp;

    static {
        ShutdownHookManager.INSTANCE.registerCloseHook(new AsyncTask(null));
    }

    private RecordingFeature() {
    }

    public static Unit resolveActive(long expectedGeneration, ByteBuffer byteBuffer) {
        synchronized (INSTANCE) {
            if (active && secondaryTimestamp == expectedGeneration) {
                CinewireRecorderBridge.INSTANCE.applyTimestamp(MemoryUtil.memAddress(byteBuffer));
            }
        }
        return Unit.INSTANCE;
    }

    public byte[] encodeReplayBuffer() {
        File file = this.exportReplayFile();
        return file != null ? FilesKt.readBytes(file) : null;
    }

    public static Unit resolveEnabled(boolean enabled) {
        if (enabled) {
            INSTANCE.captureReplayFrame();
        } else {
            INSTANCE.flushReplayRingBuffer();
        }
        return Unit.INSTANCE;
    }

    public boolean getClipOnFailsafe() {
        return (Boolean) clipOnFailsafeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public synchronized void captureReplayFrame() {
        if (active || !CinewireRecorderBridge.INSTANCE.isEnabled()) {
            return;
        }
        timestamp = 0L;
        if (CinewireRecorderBridge.INSTANCE.checkNativeCount(CLIP_WIDTH, CLIP_HEIGHT)) {
            secondaryTimestamp++;
            active = true;
            NebulaClient.INSTANCE.getLOGGER().info("Started Nebula Clipping");
        }
    }

    public boolean getClipOnBan() {
        return (Boolean) clipOnBanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public void renderFailsafeVideo() {
        RenderSystem.assertOnRenderThread();
        if (failsafeVideoRecorder != null) {
            failsafeVideoRecorder.close();
        }
        failsafeVideoRecorder = null;
        TIMESTAMP = -1L;
    }

    public synchronized void flushReplayRingBuffer() {
        if (!active) {
            return;
        }
        active = false;
        secondaryTimestamp++;
        CinewireRecorderBridge.INSTANCE.runNativeAction();
        NebulaClient.INSTANCE.getLOGGER().info("Stopped Nebula Clipping");
    }

    public synchronized File exportReplayFile() {
        if (!active) {
            return null;
        }
        File recordingsDir = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "recordings");
        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs();
        }
        String exportedPath = CinewireRecorderBridge.INSTANCE.computeNativeLabel(recordingsDir.getAbsolutePath());
        if (exportedPath == null) {
            return null;
        }
        File exportedFile = new File(exportedPath);
        return exportedFile.exists() ? exportedFile : null;
    }

    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public void renderSecondaryTimestamp() {
        RenderSystem.assertOnRenderThread();
        long generation = secondaryTimestamp;
        if (!active || TIMESTAMP != generation) {
            this.renderFailsafeVideo();
        }
        Minecraft mc = MinecraftAccessor.getInstance();
        if (!active || !mc.isGameLoadFinished() || mc.getWindow().isMinimized()) {
            return;
        }
        GpuTextureView colorTextureView = mc.gameRenderer.mainRenderTarget().getColorTextureView();
        if (colorTextureView == null || !advanceFrameClock()) {
            return;
        }
        FailsafeVideoRecorder recorder = ensureRecorderForGeneration(generation);
        recorder.shouldCheckFailed(
                colorTextureView,
                (Function1) byteBuffer -> {
                    try {
                        return resolveActive(generation, (ByteBuffer) byteBuffer);
                    } catch (Throwable ex) {
                        throw KotlinResultUtils.sneakyThrow(ex);
                    }
                });
    }

    private static boolean advanceFrameClock() {
        long nowNanos = System.nanoTime();
        if (timestamp == 0L) {
            timestamp = nowNanos;
        }
        if (nowNanos - timestamp < TARGET_FRAME_INTERVAL_NS) {
            return false;
        }
        timestamp += TARGET_FRAME_INTERVAL_NS;
        if (nowNanos - timestamp > TARGET_FRAME_INTERVAL_NS) {
            timestamp = nowNanos - TARGET_FRAME_INTERVAL_NS;
        }
        return true;
    }

    private static FailsafeVideoRecorder ensureRecorderForGeneration(long generation) {
        if (failsafeVideoRecorder == null) {
            failsafeVideoRecorder = new FailsafeVideoRecorder(CLIP_WIDTH, CLIP_HEIGHT);
            TIMESTAMP = generation;
        }
        return failsafeVideoRecorder;
    }

    public static boolean shouldRecordingReady() {
        return !INSTANCE.getEnabled();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return recordingCategory;
    }

    public boolean isActive() {
        return active;
    }

    public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(1, continuation);
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            RecordingFeature.INSTANCE.flushReplayRingBuffer();
            return Unit.INSTANCE;
        }

        public Object invokeCoroutine(Continuation continuation) {
            return ((AsyncTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj) {
            return this.invokeCoroutine((Continuation) obj);
        }

        @Override
        public Continuation create(Continuation continuation) {
            return new AsyncTask(continuation);
        }
    }

    public static final class FailsafeVideoRecorder implements AutoCloseable {

        public static final RenderPipeline renderPipeline = RenderPipelines.register(
                RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/recording_resize"))
                        .withVertexShader(Identifier.fromNamespaceAndPath("nebula", "recording/resize"))
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "recording/resize"))
                        .withBindGroupLayout(BindGroupLayout.builder().withSampler("SourceSampler").build())
                        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                        .withCull(false)
                        .build());

        public final TextureTarget textureTarget;
        public final Entry[] innerArray;
        public boolean enabled;

        public FailsafeVideoRecorder(int width, int height) {
            this.textureTarget = new TextureTarget("Nebula recording", width, height, false, GpuFormat.RGBA8_UNORM);
            Entry[] entries = new Entry[READBACK_RING_SIZE];
            long byteSize = (long) width * (long) height * RGBA_BYTES_PER_PIXEL;
            for (int i = 0; i < READBACK_RING_SIZE; i++) {
                final int slot = i;
                entries[i] = new Entry(RenderSystem.getDevice().createBuffer(
                        (Supplier<String>) () -> resolveNebulaRecording(slot),
                        GPU_READBACK_BUFFER_USAGE,
                        byteSize));
            }
            this.innerArray = entries;
        }

        public static String resolveResizeRecorded() {
            return "Resize recorded frame";
        }

        public static String resolveNebulaRecording(int idx) {
            return "Nebula recording readback " + idx;
        }

        @Override
        public void close() {
            if (this.enabled) {
                return;
            }
            this.enabled = true;
            this.textureTarget.destroyBuffers();
            for (Entry entry : this.innerArray) {
                if (!entry.isEnabled()) {
                    entry.getGpuBuffer().close();
                }
            }
        }

        public static void updateEnabled(FailsafeVideoRecorder recorder, Entry entry, Function1 callback) {
            try {
                if (!recorder.enabled) {
                    try (MappedView mappedView = entry.getGpuBuffer().map(true, false)) {
                        callback.invoke(mappedView.data());
                    }
                }
            } finally {
                entry.setEnabled(false);
                if (recorder.enabled) {
                    entry.getGpuBuffer().close();
                }
            }
        }

        public boolean shouldCheckFailed(GpuTextureView sourceTexture, Function1 callback) {
            if (this.enabled) {
                throw new IllegalStateException("Check failed.");
            }
            Entry freeEntry = this.findAvailableEntry();
            if (freeEntry == null) {
                return false;
            }

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            renderResizedFrame(encoder, sourceTexture, this.textureTarget.getColorTextureView());
            freeEntry.setEnabled(true);
            try {
                encoder.copyTextureToBuffer(
                        this.textureTarget.getColorTexture(),
                        freeEntry.getGpuBuffer(),
                        0L,
                        () -> updateEnabled(this, freeEntry, callback),
                        0);
                return true;
            } catch (Throwable throwable) {
                freeEntry.setEnabled(false);
                throw throwable;
            }
        }

        private Entry findAvailableEntry() {
            for (Entry entry : this.innerArray) {
                if (!entry.isEnabled()) {
                    return entry;
                }
            }
            return null;
        }

        private static void renderResizedFrame(
                CommandEncoder encoder,
                GpuTextureView sourceTexture,
                GpuTextureView targetTexture) {
            try (RenderPass pass = encoder.createRenderPass(
                    FailsafeVideoRecorder::resolveResizeRecorded, targetTexture, Optional.empty())) {
                pass.setPipeline(renderPipeline);
                pass.bindTexture(
                        "SourceSampler",
                        sourceTexture,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(3, 1, 0, 0);
            }
        }

        public static final class Entry {

            public final GpuBuffer gpuBuffer;
            public boolean enabled;

            public Entry(GpuBuffer gpuBuffer) {
                this.gpuBuffer = gpuBuffer;
            }

            public boolean isEnabled() {
                return this.enabled;
            }

            public GpuBuffer getGpuBuffer() {
                return this.gpuBuffer;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }
        }
    }
}
