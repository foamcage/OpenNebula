package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.NonCancellable;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.ui.image.AnimationFrameClock;
import zip.nebula.client.ui.image.DecodedCapeFrame;
import zip.nebula.client.ui.image.GifCapeAnimation;
import zip.nebula.client.ui.image.ImageDecodeDispatchers;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AnimatedGifCapeTexture extends AbstractTexture {
   public final GifCapeAnimation gIFCapeAnimationIsClosed;
   public final Function0 actionCallback;
   public final Function1 transformCallback;
   public final AtomicBoolean activeFlag;
   public boolean enabled;
   public boolean primaryEnabled;
   public Job activeJob;
   public DecodedCapeFrame clientClass;
   public final AnimationFrameClock primaryClientClass;

   public AnimatedGifCapeTexture(Identifier identifier, NativeImage nativeImage, GifCapeAnimation gIFCapeAnimationIsClosed2, Function0 actionCallback2, Function1 transformCallback2) {
      super();
      this.gIFCapeAnimationIsClosed = gIFCapeAnimationIsClosed2;
      this.actionCallback = actionCallback2;
      this.transformCallback = transformCallback2;
      this.activeFlag = new AtomicBoolean(false);
      this.primaryClientClass = new AnimationFrameClock(this.gIFCapeAnimationIsClosed.getCount(), System.nanoTime());

      try {
         GpuDevice device = RenderSystem.getDevice();
         this.texture = device.createTexture(((java.util.function.Supplier) () -> AnimatedGifCapeTexture.resolveNebulaGIF(identifier)), 5, GpuFormat.RGBA8_UNORM, nativeImage.getWidth(), nativeImage.getHeight(), 1, 1);
         this.sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
         if (this.texture == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         }

         this.textureView = device.createTextureView(this.texture);
         CommandEncoder commandEncoder = device.createCommandEncoder();
         if (this.texture == null) {
            String text = "Required value was null.";
            throw new IllegalStateException(text.toString());
         }

         commandEncoder.writeToTexture(this.texture, nativeImage);
      } catch (Throwable throwable) {
         super.close();
         throw throwable;
      } finally {
         nativeImage.close();
      }
   }

   public final void processTimestamp(long longVal, boolean flag) {
      if (!this.activeFlag.get() && !this.enabled) {
         boolean matched = flag && (Boolean)this.actionCallback.invoke();
         this.primaryClientClass.applyEnabled(matched, longVal);
         if (matched) {
            try {
               DecodedCapeFrame clientClass2 = this.clientClass;
               if (clientClass2 != null && this.primaryClientClass.canHandleTimestamp(longVal)) {
                  CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                  if (this.texture == null) {
                     String str = "Required value was null.";
                     throw new IllegalStateException(str.toString());
                  }

                  commandEncoder.writeToTexture(this.texture, clientClass2.getImage());
                  this.clientClass = null;
                  this.primaryClientClass.applyCount(clientClass2.getDurationMillis(), longVal);
               }
            } catch (Exception ex) {
               this.enabled = true;
               this.clientClass = null;
               NebulaClient.INSTANCE.getLOGGER().error("Failed to upload animated cape; retaining last frame", ex);
               CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), NonCancellable.INSTANCE.plus(ImageDecodeDispatchers.INSTANCE.getDispatcherPrimary()), new AnimatedGifCapeTexture.AsyncTask(this, null));
               return;
            }

            if (!this.primaryEnabled && this.clientClass == null) {
               this.primaryEnabled = true;
               this.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), ImageDecodeDispatchers.INSTANCE.getDispatcherPrimary(), new AnimatedGifCapeTexture.SecondaryAsyncTask(this, null));
            }
         }
      }
   }

   @Override
   public void close() {
      if (this.activeFlag.compareAndSet(false, true)) {
         this.transformCallback.invoke(this);
         if (this.activeJob != null) {
            KotlinStdlib.cancelJob(this.activeJob, null, 1);
         }

         this.clientClass = null;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), NonCancellable.INSTANCE.plus(ImageDecodeDispatchers.INSTANCE.getDispatcherPrimary()), new AnimatedGifCapeTexture.PrimaryAsyncTask(this, null));
         super.close();
      }
   }

   public static final String resolveNebulaGIF(Identifier identifier) {
      return "Nebula GIF cape " + identifier;
   }

   public static final GifCapeAnimation accessGIFCapeAnimationIsClosed(AnimatedGifCapeTexture animatedGifCapeTexture) {
      return animatedGifCapeTexture.gIFCapeAnimationIsClosed;
   }

   public static final AtomicBoolean accessActiveFlag(AnimatedGifCapeTexture animatedGifCapeTexture) {
      return animatedGifCapeTexture.activeFlag;
   }

   public static final Function0 accessActionCallback(AnimatedGifCapeTexture animatedGifCapeTexture) {
      return animatedGifCapeTexture.actionCallback;
   }

   public static final void assignPrimaryEnabled(AnimatedGifCapeTexture animatedGifCapeTexture, boolean flag) {
      animatedGifCapeTexture.primaryEnabled = flag;
   }

   public static final void assignActiveJob(AnimatedGifCapeTexture animatedGifCapeTexture, Job job) {
      animatedGifCapeTexture.activeJob = job;
   }

   public static final void assignEnabled(AnimatedGifCapeTexture animatedGifCapeTexture, boolean flag) {
      animatedGifCapeTexture.enabled = flag;
   }

   public static final void assignClientClass(AnimatedGifCapeTexture animatedGifCapeTexture, DecodedCapeFrame decodedCapeFrame) {
      animatedGifCapeTexture.clientClass = decodedCapeFrame;
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final AnimatedGifCapeTexture this$0;

      public AsyncTask(AnimatedGifCapeTexture this0, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               AnimatedGifCapeTexture.accessGIFCapeAnimationIsClosed(this.this$0).close();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AnimatedGifCapeTexture.AsyncTask(this.this$0, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((AnimatedGifCapeTexture.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final AnimatedGifCapeTexture this$0;

      public PrimaryAsyncTask(AnimatedGifCapeTexture this0, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               AnimatedGifCapeTexture.accessGIFCapeAnimationIsClosed(this.this$0).close();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AnimatedGifCapeTexture.PrimaryAsyncTask(this.this$0, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((AnimatedGifCapeTexture.PrimaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public Object primaryPayload;
      public Object secondaryPayload;
      public int label;
      public final AnimatedGifCapeTexture this$0;

      public SecondaryAsyncTask(AnimatedGifCapeTexture this0, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
      }

      // $VF: Could not inline inconsistent finally blocks
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               ObjectRef objectRef = new ObjectRef();
               ObjectRef objectRef2 = new ObjectRef();

               label112: {
                  label148: {
                     Unit unit;
                     try {
                        try {
                           if (!AnimatedGifCapeTexture.accessActiveFlag(this.this$0).get() && (Boolean)AnimatedGifCapeTexture.accessActionCallback(this.this$0).invoke()) {
                              objectRef.element = AnimatedGifCapeTexture.accessGIFCapeAnimationIsClosed(this.this$0).getGIFCape();
                              break label148;
                           }

                           unit = Unit.INSTANCE;
                        } catch (CancellationException ex) {
                           throw ex;
                        } catch (Exception ex2) {
                           objectRef2.element = ex2;
                           AnimatedGifCapeTexture.accessGIFCapeAnimationIsClosed(this.this$0).close();
                           break label112;
                        }
                     } catch (Throwable throwable) {
                        CoroutineContext context = NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState());
                        Function2 failedToTask = new AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask(this.this$0, objectRef2, objectRef, null);
                        Continuation continuation = this;
                        this.payload = SpillingKt.nullOutSpilledVariable(objectRef);
                        this.primaryPayload = SpillingKt.nullOutSpilledVariable(objectRef2);
                        this.secondaryPayload = throwable;
                        this.label = 4;
                        if (BuildersKt.withContext(context, failedToTask, continuation) == coroutineSuspended) {
                           return coroutineSuspended;
                        }

                        throw throwable;
                     }

                     CoroutineContext context2 = NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState());
                     Function2 failedToTask2 = new AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask(this.this$0, objectRef2, objectRef, null);
                     Continuation continuation2 = this;
                     this.payload = SpillingKt.nullOutSpilledVariable(objectRef);
                     this.primaryPayload = SpillingKt.nullOutSpilledVariable(objectRef2);
                     this.secondaryPayload = unit;
                     this.label = 1;
                     if (BuildersKt.withContext(context2, failedToTask2, continuation2) == coroutineSuspended) {
                        return coroutineSuspended;
                     }

                     return unit;
                  }

                  CoroutineContext context3 = NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState());
                  Function2 failedToTask3 = new AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask(this.this$0, objectRef2, objectRef, null);
                  Continuation continuation3 = this;
                  this.payload = SpillingKt.nullOutSpilledVariable(objectRef);
                  this.primaryPayload = SpillingKt.nullOutSpilledVariable(objectRef2);
                  this.label = 2;
                  if (BuildersKt.withContext(context3, failedToTask3, continuation3) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               }

               CoroutineContext context4 = NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState());
               Function2 failedToTask4 = new AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask(this.this$0, objectRef2, objectRef, null);
               Continuation continuation4 = this;
               this.payload = SpillingKt.nullOutSpilledVariable(objectRef);
               this.primaryPayload = SpillingKt.nullOutSpilledVariable(objectRef2);
               this.label = 3;
               if (BuildersKt.withContext(context4, failedToTask4, continuation4) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               Unit secondaryPayload2 = (Unit)this.secondaryPayload;
               ObjectRef primaryPayload2 = (ObjectRef)this.primaryPayload;
               ObjectRef payload2 = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(obj);
               return secondaryPayload2;
            case 2:
               ObjectRef primaryPayload3 = (ObjectRef)this.primaryPayload;
               ObjectRef payload3 = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(obj);
               break;
            case 3:
               ObjectRef primaryPayload4 = (ObjectRef)this.primaryPayload;
               ObjectRef payload4 = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(obj);
               break;
            case 4:
               Throwable secondaryPayload3 = (Throwable)this.secondaryPayload;
               ObjectRef primaryPayload5 = (ObjectRef)this.primaryPayload;
               ObjectRef payload5 = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(obj);
               throw KotlinResultUtils.sneakyThrow(secondaryPayload3);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AnimatedGifCapeTexture.SecondaryAsyncTask(this.this$0, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((AnimatedGifCapeTexture.SecondaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class FailedToTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final AnimatedGifCapeTexture this$0;
         public final ObjectRef objectRef;
         public final ObjectRef primaryObjectRef;

         public FailedToTask(AnimatedGifCapeTexture this0, ObjectRef objectRef2, ObjectRef primaryObjectRef2, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
            this.objectRef = objectRef2;
            this.primaryObjectRef = primaryObjectRef2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  AnimatedGifCapeTexture.assignPrimaryEnabled(this.this$0, false);
                  AnimatedGifCapeTexture.assignActiveJob(this.this$0, null);
                  if (!AnimatedGifCapeTexture.accessActiveFlag(this.this$0).get()) {
                     if (this.objectRef.element != null) {
                        AnimatedGifCapeTexture.assignEnabled(this.this$0, true);
                        NebulaClient.INSTANCE
                           .getLOGGER()
                           .error("Failed to advance animated cape; retaining last frame", (Throwable)this.objectRef.element);
                     } else {
                        AnimatedGifCapeTexture.assignClientClass(this.this$0, (DecodedCapeFrame)this.primaryObjectRef.element);
                     }
                  }

                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask(this.this$0, this.objectRef, this.primaryObjectRef, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AnimatedGifCapeTexture.SecondaryAsyncTask.FailedToTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public final static class MinecraftMainDispatcher {
      public static final AnimatedGifCapeTexture.MinecraftMainDispatcher.MainThreadDispatcher nestedState = new AnimatedGifCapeTexture.MinecraftMainDispatcher.MainThreadDispatcher();

      public static final AnimatedGifCapeTexture.MinecraftMainDispatcher.MainThreadDispatcher getNestedState() {
         return nestedState;
      }

      public static final class MainThreadDispatcher extends CoroutineDispatcher {
         @Override
         public boolean isDispatchNeeded(CoroutineContext context) {
            return !MinecraftAccessor.getInstance().isSameThread();
         }

         @Override
         public void dispatch(CoroutineContext context, Runnable task) {
            MinecraftAccessor.getInstance().execute(task);
         }
      }
   }
}
