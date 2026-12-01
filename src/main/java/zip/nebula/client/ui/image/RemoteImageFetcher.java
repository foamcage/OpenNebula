package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class RemoteImageFetcher {
   public static final RemoteImageFetcher INSTANCE = new RemoteImageFetcher();

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   public final Object executeAsync(String str, File file, Continuation continuation) {
      RemoteImageFetcher.AsyncTask asyncTask;
      label73: {
         if (continuation instanceof RemoteImageFetcher.AsyncTask) {
            asyncTask = (RemoteImageFetcher.AsyncTask)continuation;
            if ((asyncTask.coroutineLabel & -2147483648) != 0) {
               asyncTask.coroutineLabel -= Integer.MIN_VALUE;
               break label73;
            }
         }

         asyncTask = new RemoteImageFetcher.AsyncTask(this, continuation);
      }

      Object cancellationException;
      label85: {
         label65: {
            label76: {
               Object result = asyncTask.result;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               ImageSource imageSource;
               switch (asyncTask.coroutineLabel) {
                  case 0:
                     ResultKt.throwOnFailure(result);

                     try {
                        imageSource = ImageSourceValidator.INSTANCE.resolveContextForLabel(str, file);
                        asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(str);
                        asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(file);
                        asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(imageSource);
                        asyncTask.coroutineLabel = 1;
                        cancellationException = ImageSourceValidator.INSTANCE.executeAsync(imageSource, asyncTask);
                     } catch (CancellationException ex) {
                        cancellationException = ex;
                        break label85;
                     } catch (Exception ex2) {
                        cancellationException = ((ex2));
                        break label65;
                     }

                     if (cancellationException == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     imageSource = (ImageSource)asyncTask.coroutineSlotSecondary;
                     file = (File)asyncTask.coroutineSlotPrimary;
                     str = (String)asyncTask.coroutineSlot;

                     try {
                        ResultKt.throwOnFailure(result);
                        cancellationException = result;
                        break;
                     } catch (CancellationException ex3) {
                        cancellationException = ex3;
                        break label85;
                     } catch (Exception ex4) {
                        cancellationException = ((ex4));
                        break label65;
                     }
                  case 2:
                     byte[] coroutineSlotFallback = (byte[])asyncTask.coroutineSlotFallback;
                     imageSource = (ImageSource)asyncTask.coroutineSlotSecondary;
                     file = (File)asyncTask.coroutineSlotPrimary;
                     str = (String)asyncTask.coroutineSlot;

                     try {
                        ResultKt.throwOnFailure(result);
                        cancellationException = result;
                        break label76;
                     } catch (CancellationException ex5) {
                        cancellationException = ex5;
                        break label85;
                     } catch (Exception ex6) {
                        cancellationException = ((ex6));
                        break label65;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  Object byteVals = (cancellationException);
                  CoroutineContext dispatcher = ImageDecodeDispatchers.INSTANCE.getDispatcher();
                  Function2 codeArrayTask = new RemoteImageFetcher.CodeArrayTask(((byte[]) byteVals), null);
                  asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(str);
                  asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(file);
                  asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(imageSource);
                  asyncTask.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(byteVals);
                  asyncTask.coroutineLabel = 2;
                  cancellationException = BuildersKt.withContext(dispatcher, codeArrayTask, asyncTask);
               } catch (CancellationException ex7) {
                  cancellationException = ex7;
                  break label85;
               } catch (Exception ex8) {
                  cancellationException = ((ex8));
                  break label65;
               }

               if (cancellationException == coroutineSuspended) {
                  return coroutineSuspended;
               }
            }

            try {
               return KotlinResultUtils.of(cancellationException);
            } catch (CancellationException ex9) {
               cancellationException = ex9;
               break label85;
            } catch (Exception ex10) {
               cancellationException = ((ex10));
            }
         }

         Exception ex11 = ((CancellationException) cancellationException);
         return KotlinResultUtils.of(ResultKt.createFailure(ex11));
      }

      CancellationException cancellationException2 = ((CancellationException) cancellationException);
      throw cancellationException2;
   }

   public static final class CodeArrayTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final byte[] codeArray;

      public CodeArrayTask(byte[] codeArray2, Continuation continuation) {
         super(2, continuation);
         this.codeArray = codeArray2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return AnimatedImageAsset.COMPANION.decode(this.codeArray);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new RemoteImageFetcher.CodeArrayTask(this.codeArray, continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((RemoteImageFetcher.CodeArrayTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class AsyncTask extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public Object result;
      public final RemoteImageFetcher this$0;
      public int coroutineLabel;

      public AsyncTask(RemoteImageFetcher this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         Object obj = this.this$0.executeAsync(null, null, this);
         return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : KotlinStdlib.resultBox(obj);
      }
   }
}
