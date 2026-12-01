package zip.nebula.client.feature.failsafes.detector;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Objects;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.nativebridge.WindowFocusBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
public final class FailsafeSoundManager {
   public static final FailsafeSoundManager INSTANCE = new FailsafeSoundManager();
   public static Clip clip;
   public static boolean active;
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) FailsafeSoundManager::resolveNebulaFailsafes));

   private File resolveLazyValue() {
      Lazy lazy = lazyValue;
      return (File)lazy.getValue();
   }

   public final void updateActive() {
      if (!this.isActive()) {
         active = true;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new FailsafeSoundManager.VineflowerDecompilationTask(null));
      }
   }

   private void updateClip(Clip clip2) {
      FloatControl control = (FloatControl)clip2.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
      float amount = FailsafeAlertsFeature.INSTANCE.getSoundVolume().floatValue() / 100.0F;
      float amount2 = amount <= 0.0F ? control.getMinimum() : (amount >= 1.0F ? control.getMaximum() : 20.0F * (float)Math.log10((double)amount));
      control.setValue(RangesKt.coerceIn(amount2, control.getMinimum(), control.getMaximum()));
      clip = clip2;
      active = false;
      clip2.addLineListener(((javax.sound.sampled.LineListener) FailsafeSoundManager::onLineEvent));
      clip2.start();
   }

   public final boolean isActive() {
      return active || ((clip != null) && (clip.isRunning()));
   }

   private void updateText(String str, int idx, boolean flag) {
      this.updateActiveSecondary();
      NebulaChatLogger.processTextPrimary(str);
      if (flag || MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
         FailsafeAlertsFeature.INSTANCE.setSoundAlert(idx);
         switch (idx) {
            case 1:
               FailsafeAudioChannel.INSTANCE.updateActive();
               break;
            case 2:
               this.updateActive();
         }
      }
   }

   public static void invokeWithDefaults(FailsafeSoundManager failsafeSoundManager, String str, int idx, boolean flag, int index, Object obj) {
      if ((index & 4) != 0) {
         flag = false;
      }

      failsafeSoundManager.updateText(str, idx, flag);
   }

   public final void updateActiveSecondary() {
      active = false;
      if (clip != null) {
         Clip clip2 = clip;
         if (clip2.isRunning()) {
            clip2.stop();
         }

         clip2.close();
         clip = null;
      }
   }

   public static final File resolveNebulaFailsafes() {
      return new File("Nebula/Failsafes/sounds");
   }

   public static final void onLineEvent(LineEvent lineEvent) {
      if (Objects.equals(lineEvent.getType(), javax.sound.sampled.LineEvent.Type.STOP)) {
         lineEvent.getLine().close();
         clip = null;
      }
   }

   public static final File resolveFile(FailsafeSoundManager failsafeSoundManager) {
      return failsafeSoundManager.resolveLazyValue();
   }

   public static final void updateFailsafeSound(FailsafeSoundManager failsafeSoundManager, String str, int idx, boolean flag) {
      failsafeSoundManager.updateText(str, idx, flag);
   }

   public static final void updateFailsafeSound(FailsafeSoundManager failsafeSoundManager, Clip clip2) {
      failsafeSoundManager.updateClip(clip2);
   }

   static {
      try {
         if (!INSTANCE.resolveLazyValue().exists() && !INSTANCE.resolveLazyValue().mkdirs()) {
            INSTANCE.updateText("Failed to create custom sound directory, please create it manually in " + INSTANCE.resolveLazyValue().getAbsolutePath(), 2, true);
         }
      } catch (Exception ex) {
         INSTANCE.updateText("Error creating sound directory: " + ex.getMessage(), 2, true);
      }
   }

   public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int count;

      public VineflowerDecompilationTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         try {
            Object assetObj = null;
            boolean resumingAsset = false;
            switch (this.count) {
               case 0:
                  ResultKt.throwOnFailure(param1);
                  break;
               case 1:
                  ResultKt.throwOnFailure(param1);
                  assetObj = param1;
                  resumingAsset = true;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (!resumingAsset) {
               File soundDir = FailsafeSoundManager.resolveFile(FailsafeSoundManager.INSTANCE);
               if (!soundDir.exists() && !soundDir.mkdirs()) {
                  FailsafeSoundManager.updateFailsafeSound(
                     FailsafeSoundManager.INSTANCE,
                     "&cFailed to create custom sound directory, please create it manually in " + soundDir.getAbsolutePath(),
                     2,
                     true
                  );
                  return Unit.INSTANCE;
               }
            }

            int mode = resumingAsset ? 2 : FailsafeAlertsFeature.INSTANCE.getSoundAlert();
            if (mode == 2) {
               if (!resumingAsset) {
                  String assetName;
                  switch (FailsafeAlertsFeature.INSTANCE.getBuiltInSound()) {
                     case 0:
                        assetName = "scream.wav";
                        break;
                     case 1:
                        assetName = "metal-pipe.wav";
                        break;
                     default:
                        return Unit.INSTANCE;
                  }
                  this.state = null;
                  this.count = 1;
                  assetObj = AssetRepository.INSTANCE.executeAsync(assetName, this);
                  if (assetObj == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }

               try (ByteArrayInputStream bais = (ByteArrayInputStream)assetObj;
                    AudioInputStream audioIn = AudioSystem.getAudioInputStream(bais)) {
                  Clip clip = AudioSystem.getClip();
                  try {
                     clip.open(audioIn);
                     FailsafeSoundManager.updateFailsafeSound(FailsafeSoundManager.INSTANCE, clip);
                  } catch (Throwable t) {
                     clip.close();
                     throw t;
                  }
               }
            } else if (mode == 3) {
               String customName = FailsafeAlertsFeature.INSTANCE.getCustomSoundFileName();
               File soundFile = new File(FailsafeSoundManager.resolveFile(FailsafeSoundManager.INSTANCE), customName);
               if (customName.isEmpty() || !soundFile.exists()) {
                  FailsafeSoundManager.invokeWithDefaults(FailsafeSoundManager.INSTANCE, "&cCustom sound file not found", 2, false, 4, null);
                  return Unit.INSTANCE;
               }
               try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile)) {
                  Clip clip = AudioSystem.getClip();
                  try {
                     clip.open(audioIn);
                     FailsafeSoundManager.updateFailsafeSound(FailsafeSoundManager.INSTANCE, clip);
                  } catch (Throwable t) {
                     clip.close();
                     throw t;
                  }
               }
            }
         } catch (Exception ex) {
            FailsafeSoundManager.invokeWithDefaults(FailsafeSoundManager.INSTANCE, "&cError playing sound: " + ex.getMessage(), 1, false, 4, null);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new FailsafeSoundManager.VineflowerDecompilationTask(continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeSoundManager.VineflowerDecompilationTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
