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
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.nativebridge.CinewireRecorderBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class RecordingFeature implements FeatureBase {
   public static final RecordingFeature INSTANCE = new RecordingFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory recordingCategory = ConfigManager.getOrCreateCategoryWithDefaults(FailsafesModule.INSTANCE.getConfigManager(), "Recording", null, 2, null);
   public static final ToggleSetting enabledSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), true, "Enabled", null, null, ((kotlin.jvm.functions.Function1) boolVal -> RecordingFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting clipOnBanSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), true, "Clip on Ban", "Automatically save a clip when banned.", ((kotlin.jvm.functions.Function0) RecordingFeature::shouldRecordingReady), null, 16, null
   );
   public static final ToggleSetting clipOnFailsafeSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      true,
      "Clip on Failsafe",
      "Automatically save a clip when a failsafe is triggered.",
      ((kotlin.jvm.functions.Function0) RecordingFeature::shouldRecordingReadySecondary),
      null,
      16,
      null
   );
   public static volatile boolean active;
   public static long timestamp;
   public static FailsafeVideoRecorder failsafeVideoRecorder;
   public static long TIMESTAMP = -1L;
   public static volatile long secondaryTimestamp;

   // $VF: Extended synchronized range to monitorexit
   public static final Unit resolveActive(long longVal, ByteBuffer byteBuffer) {
      synchronized (INSTANCE) {
         if (active && secondaryTimestamp == longVal) {
            CinewireRecorderBridge.INSTANCE.applyTimestamp(MemoryUtil.memAddress(byteBuffer));
         }

      }

      return Unit.INSTANCE;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9d7a0} ({@code Java_zip_nebula_client_IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl}
    * @jniSymbol {@code llIIlIlIIIllIlIllIllIlIlllIllllIllIIllIlIIIlIIIIllIlIlllIIIlIlIl}
    */
   public final native byte[] encodeReplayBuffer();

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         INSTANCE.captureReplayFrame();
      } else {
         INSTANCE.flushReplayRingBuffer();
      }

      return Unit.INSTANCE;
   }

   public final boolean getClipOnFailsafe() {
      return (Boolean)clipOnFailsafeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9d7a0} ({@code Java_zip_nebula_client_IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl}
    * @jniSymbol {@code IlIlllIlIIllIIlllllIlllllIllIllIlIIIlIIlllIllIIIIIIIlIIllIIIIIll}
    */
   public final synchronized native void captureReplayFrame();

   public final boolean getClipOnBan() {
      return (Boolean)clipOnBanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }



   public final void renderFailsafeVideo() {
      RenderSystem.assertOnRenderThread();
      if (failsafeVideoRecorder != null) {
         failsafeVideoRecorder.close();
      }

      failsafeVideoRecorder = null;
      TIMESTAMP = -1L;
   }



   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9d7a0} ({@code Java_zip_nebula_client_IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl}
    * @jniSymbol {@code IIlIIIlllIIIllllIlIlIIIIIIlllllIIlIlIIIIllllllIlIlllIllIllllllll}
    */
   public final synchronized native void flushReplayRingBuffer();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9d7a0} ({@code Java_zip_nebula_client_IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl}
    * @jniSymbol {@code IIlIIIllIlIIllllIIlIlIlllIlllIlllllIIIIlIlllIIIllIIlIIIIlIIlIIlI}
    */
   public final synchronized native File exportReplayFile();

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final void renderSecondaryTimestamp() {
      RenderSystem.assertOnRenderThread();
      long val = secondaryTimestamp;
      if (!active || TIMESTAMP != val) {
         this.renderFailsafeVideo();
      }

      if (active && MinecraftAccessor.getInstance().isGameLoadFinished() && !MinecraftAccessor.getInstance().getWindow().isMinimized()) {
         GpuTextureView colorTextureView = MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget().getColorTextureView();
         if (colorTextureView != null) {
            GpuTextureView gpuTextureView = colorTextureView;
            long nowNanos = System.nanoTime();
            if (timestamp == 0L) {
               timestamp = nowNanos;
            }

            if (nowNanos - timestamp >= 33333333L) {
               timestamp += 33333333L;
               if (nowNanos - timestamp > 33333333L) {
                  timestamp = nowNanos - 33333333L;
               }

               FailsafeVideoRecorder failsafeVideoRecorder2 = failsafeVideoRecorder;
               if (failsafeVideoRecorder == null) {
                  FailsafeVideoRecorder failsafeVideoRecorder3 = new FailsafeVideoRecorder(1280, 720);
                  failsafeVideoRecorder = failsafeVideoRecorder3;
                  TIMESTAMP = val;
                  failsafeVideoRecorder2 = failsafeVideoRecorder3;
               }

               FailsafeVideoRecorder failsafeVideoRecorder4 = failsafeVideoRecorder2;
               failsafeVideoRecorder4.shouldCheckFailed(gpuTextureView, ((kotlin.jvm.functions.Function1) byteBuffer -> { try { return RecordingFeature.resolveActive(val, (java.nio.ByteBuffer) byteBuffer); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } }));
            }
         }
      }
   }


   public static final boolean shouldRecordingReady() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return recordingCategory;
   }









   public static final boolean shouldRecordingReadySecondary() {
      return !INSTANCE.getEnabled();
   }



   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new MutablePropertyReference1Impl(RecordingFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(RecordingFeature.class, "clipOnBan", "getClipOnBan()Z", 0),
         new PropertyReference1Impl(RecordingFeature.class, "clipOnFailsafe", "getClipOnFailsafe()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      ShutdownHookManager.INSTANCE.registerCloseHook(new RecordingFeature.AsyncTask(null));
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf9d7a0}
    * JNI Export: {@code Java_zip_nebula_client_IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIllIllIIIIllllIIIlIlllIIllIlIIllIIlIIlIlIIllllllIlIlIIIIIIIlIl}
    */
   private static native void $obliqa();

   public final boolean isActive() {
      return active;
   }


   public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               RecordingFeature.INSTANCE.flushReplayRingBuffer();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(Continuation continuation) {
         return ((RecordingFeature.AsyncTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeCoroutine((Continuation)obj);
      }

      public AsyncTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new RecordingFeature.AsyncTask(continuation);
      }
   }

    public static final class FailsafeVideoRecorder implements AutoCloseable {
       public final TextureTarget textureTarget;
       public final FailsafeVideoRecorder.Entry[] innerArray;
       public boolean enabled;
       public static final RenderPipeline renderPipeline = RenderPipelines.register(
          RenderPipeline.builder()
             .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/recording_resize"))
             .withVertexShader(Identifier.fromNamespaceAndPath("nebula", "recording/resize"))
             .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "recording/resize"))
             .withBindGroupLayout(BindGroupLayout.builder().withSampler("SourceSampler").build())
             .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
             .withCull(false)
             .build()
       );

       public static final String resolveResizeRecorded() {
          return "Resize recorded frame";
       }

       public static final String resolveNebulaRecording(int idx) {
          return "Nebula recording readback " + idx;
       }

       public FailsafeVideoRecorder(int idx, int offset) {
          super();
          this.textureTarget = new TextureTarget("Nebula recording", idx, offset, false, GpuFormat.RGBA8_UNORM);
          int index = 0;

          FailsafeVideoRecorder.Entry[] entrys;
          for (entrys = new FailsafeVideoRecorder.Entry[3]; index < 3; index++) {
             final int captured1 = index;
             entrys[index] = new FailsafeVideoRecorder.Entry(
                RenderSystem.getDevice().createBuffer(((java.util.function.Supplier) () -> FailsafeVideoRecorder.resolveNebulaRecording(captured1)), 13, (long)idx * (long)offset * (long)4)
             );
          }

          this.innerArray = entrys;
       }

       @Override
       public void close() {
          if (!this.enabled) {
             this.enabled = true;
             this.textureTarget.destroyBuffers();
             FailsafeVideoRecorder.Entry[] innerArray2 = this.innerArray;
             FailsafeVideoRecorder.Entry[] entrys = innerArray2;
             Collection list = new ArrayList();
             int idx = 0;

             for (int i = innerArray2.length; idx < i; idx++) {
                FailsafeVideoRecorder.Entry entry = entrys[idx];
                if (!entry.isEnabled()) {
                   list.add(entry);
                }
             }

             Iterable iterable = (List)list;

             for (Object item : iterable) {
                FailsafeVideoRecorder.Entry entry2 = (FailsafeVideoRecorder.Entry)item;
                entry2.getGpuBuffer().close();
             }
          }
       }

       public static final void updateEnabled(FailsafeVideoRecorder failsafeVideoRecorder, FailsafeVideoRecorder.Entry entry, Function1 callback) {
          try {
             if (!failsafeVideoRecorder.enabled) {
                AutoCloseable autoCloseable = entry.getGpuBuffer().map(true, false);
                Throwable ex = null;

                try {
                   MappedView mappedView = (MappedView)autoCloseable;
                   callback.invoke(mappedView.data());
                } catch (Throwable throwable) {
                   ex = throwable;
                   throw throwable;
                } finally {
                   AutoCloseableKt.closeFinally(autoCloseable, ex);
                }
             }
          } finally {
             entry.setEnabled(false);
             if (failsafeVideoRecorder.enabled) {
                entry.getGpuBuffer().close();
             }
          }
       }

       public final boolean shouldCheckFailed(GpuTextureView gpuTextureView, Function1 callback) {
          if (this.enabled) {
             throw new IllegalStateException("Check failed.");
          } else {
             FailsafeVideoRecorder.Entry[] innerArray2 = this.innerArray;
             int idx = 0;
             int length = innerArray2.length;

             FailsafeVideoRecorder.Entry entry;
             entry = null;
             for (; idx < length; idx++) {

                FailsafeVideoRecorder.Entry entry2 = innerArray2[idx];
                if (!entry2.isEnabled()) {
                   entry = entry2;
                   break;
                }

                }

             if (entry == null) {
                return false;
             } else {
                FailsafeVideoRecorder.Entry entry3 = entry;
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                AutoCloseable autoCloseable = commandEncoder.createRenderPass(((java.util.function.Supplier) FailsafeVideoRecorder::resolveResizeRecorded), this.textureTarget.getColorTextureView(), Optional.empty());
                Throwable ex = null;

                try {
                   RenderPass renderPass = (RenderPass)autoCloseable;
                   renderPass.setPipeline(renderPipeline);
                   renderPass.bindTexture("SourceSampler", gpuTextureView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                   renderPass.draw(3, 1, 0, 0);
                } catch (Throwable throwable) {
                   ex = throwable;
                   throw throwable;
                } finally {
                   AutoCloseableKt.closeFinally(autoCloseable, ex);
                }

                entry3.setEnabled(true);

                try {
                   commandEncoder.copyTextureToBuffer(this.textureTarget.getColorTexture(), entry3.getGpuBuffer(), 0L, ((Runnable) () -> FailsafeVideoRecorder.updateEnabled(this, entry3, callback)), 0);
                   return true;
                } catch (Throwable throwable2) {
                   entry3.setEnabled(false);
                   throw throwable2;
                }
             }
          }
       }

       public static final class Entry {
          public final GpuBuffer gpuBuffer;
          public boolean enabled;

          public final boolean isEnabled() {
             return this.enabled;
          }

          public final GpuBuffer getGpuBuffer() {
             return this.gpuBuffer;
          }

          public Entry(GpuBuffer gpuBuffer2) {
             this.gpuBuffer = gpuBuffer2;
          }

          public final void setEnabled(boolean enabled2) {
             this.enabled = enabled2;
          }
       }

    }
}
