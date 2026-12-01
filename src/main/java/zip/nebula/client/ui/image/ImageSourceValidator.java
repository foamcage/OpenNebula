package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpResponseKt;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.utils.io.ByteReadChannel;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URI;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class ImageSourceValidator {
   public static final ImageSourceValidator INSTANCE = new ImageSourceValidator();

   public final ImageSource resolveContextForLabel(String str, File file) {
      String text = StringsKt.trim(str).toString();
      if (text.length() <= 0) {
         String text2 = "Image source is empty";
         throw new IllegalArgumentException(text2.toString());
      } else {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(new URI(text));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         URI uri = (URI)(KotlinResultUtils.isFailure(obj) ? null : obj);
         if (!StringsKt.equals(uri != null ? uri.getScheme() : null, "http", true)
            && !StringsKt.equals(uri != null ? uri.getScheme() : null, "https", true)) {
            File file2 = new File(text);
            return new ImageSource.Local(file2.isAbsolute() ? file2 : FilesKt.resolve(file, text));
         } else {
            return new ImageSource.Remote(uri);
         }
      }
   }

   public final Object executeAsync(ImageSource imageSource, Continuation continuation) {
      try {
      ImageSourceValidator.AsyncTask asyncTask;
      label114: {
         if (continuation instanceof ImageSourceValidator.AsyncTask) {
            asyncTask = (ImageSourceValidator.AsyncTask)continuation;
            if ((asyncTask.coroutineLabel & -2147483648) != 0) {
               asyncTask.coroutineLabel -= Integer.MIN_VALUE;
               break label114;
            }
         }

         asyncTask = new ImageSourceValidator.AsyncTask(this, continuation);
      }

      Object obj;
      Object httpStatement;
      Object result = asyncTask.result;
      obj = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      label108:
      switch (asyncTask.coroutineLabel) {
         case 0:
            ResultKt.throwOnFailure(result);
            switch ((Object) (imageSource)) {
               case zip.nebula.client.ui.image.ImageSource.Local _ -> {
      if (!((ImageSource.Local)imageSource).getFile().isFile()) {
                     String str = "Image file does not exist: " + ((ImageSource.Local)imageSource).getFile().getAbsolutePath();
                     throw new IllegalArgumentException(str.toString());
                  }
      if (((ImageSource.Local)imageSource).getFile().length() > 104857600L) {
                     String text = "Image file is larger than 100 MB";
                     throw new IllegalArgumentException(text.toString());
                  }
      File file = ((ImageSource.Local)imageSource).getFile();
      InputStream fileInputStream = new FileInputStream(file);
      short mask = 8192;
      Closeable closeable = fileInputStream instanceof BufferedInputStream ? (BufferedInputStream)fileInputStream : new BufferedInputStream(fileInputStream, mask);
      Throwable ex = null;
      byte[] byteVals;
      try {
                     BufferedInputStream bufferedInputStream = (BufferedInputStream)closeable;
                     byteVals = bufferedInputStream.readNBytes(104857601);
                  } catch (Throwable throwable) {
                     ex = throwable;
                     throw throwable;
                  } finally {
                     CloseableKt.closeFinally(closeable, ex);
                  }
      if (byteVals.length > 104857600) {
                     String text2 = "Image file is larger than 100 MB";
                     throw new IllegalArgumentException(text2.toString());
                  }
      return byteVals;
               }
               case zip.nebula.client.ui.image.ImageSource.Remote _ -> {
      HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
      String text3 = ((ImageSource.Remote)imageSource).getUri().toString();
      boolean flag = false;
      boolean matched = false;
      HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
      boolean matched2 = false;
      HttpRequestKt.url(httpRequestBuilder, text3);
      boolean matched3 = false;
      boolean matched4 = false;
      httpRequestBuilder.setMethod(HttpMethod.Get);
      boolean matched5 = false;
      httpStatement = new HttpStatement(httpRequestBuilder, http_client);
      asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(imageSource);
      asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(http_client);
      asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(text3);
      asyncTask.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(http_client);
      asyncTask.coroutineSlotExtra = SpillingKt.nullOutSpilledVariable(http_client);
      asyncTask.coroutineSlotAux = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
      asyncTask.coroutineSlotNext = SpillingKt.nullOutSpilledVariable(http_client);
      asyncTask.coroutineSlotAlt = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
      asyncTask.coroutineLabel = 1;
      httpStatement = ((HttpStatement) httpStatement).execute(asyncTask);
      if (httpStatement == obj) {
                     return obj;
                  }
      break label108;
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
         case 1:
            boolean matched6 = false;
            boolean matched7 = false;
            boolean matched8 = false;
            boolean matched9 = false;
            HttpRequestBuilder coroutineSlotAlt = (HttpRequestBuilder)asyncTask.coroutineSlotAlt;
            HttpClient coroutineSlotNext = (HttpClient)asyncTask.coroutineSlotNext;
            HttpRequestBuilder coroutineSlotAux = (HttpRequestBuilder)asyncTask.coroutineSlotAux;
            HttpClient coroutineSlotExtra = (HttpClient)asyncTask.coroutineSlotExtra;
            HttpClient coroutineSlotFallback = (HttpClient)asyncTask.coroutineSlotFallback;
            String coroutineSlotSecondary = (String)asyncTask.coroutineSlotSecondary;
            HttpClient coroutineSlotPrimary = (HttpClient)asyncTask.coroutineSlotPrimary;
            imageSource = (ImageSource)asyncTask.coroutineSlot;
            ResultKt.throwOnFailure(result);
            httpStatement = result;
            break;
         case 2:
            HttpResponse coroutineSlotPrimary2 = (HttpResponse)asyncTask.coroutineSlotPrimary;
            imageSource = (ImageSource)asyncTask.coroutineSlot;
            ResultKt.throwOnFailure(result);
            return result;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      Object httpResponse = (httpStatement);
      if (!HttpStatusCodeKt.isSuccess(((HttpResponse) httpResponse).getStatus())) {
         String text4 = "Image URL returned HTTP " + ((HttpResponse) httpResponse).getStatus().getValue();
         throw new IllegalArgumentException(text4.toString());
      } else {
         asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(imageSource);
         asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(httpResponse);
         asyncTask.coroutineSlotSecondary = null;
         asyncTask.coroutineSlotFallback = null;
         asyncTask.coroutineSlotExtra = null;
         asyncTask.coroutineSlotAux = null;
         asyncTask.coroutineSlotNext = null;
         asyncTask.coroutineSlotAlt = null;
         asyncTask.coroutineLabel = 2;
         httpStatement = this.executeAsyncAlt(((HttpResponse) httpResponse), asyncTask);
         return httpStatement == obj ? obj : httpStatement;
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   // $VF: Irreducible bytecode was duplicated to produce valid code
   private Object executeAsyncAlt(HttpResponse httpResponse, Continuation continuation) {
      ImageSourceValidator.AsyncTaskPrimary asyncTaskPrimary;
      label62: {
         if (continuation instanceof ImageSourceValidator.AsyncTaskPrimary) {
            asyncTaskPrimary = (ImageSourceValidator.AsyncTaskPrimary)continuation;
            if ((asyncTaskPrimary.coroutineLabelPrimary & -2147483648) != 0) {
               asyncTaskPrimary.coroutineLabelPrimary -= Integer.MIN_VALUE;
               break label62;
            }
         }

         asyncTaskPrimary = new ImageSourceValidator.AsyncTaskPrimary(this, continuation);
      }

      Object result = asyncTaskPrimary.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      ByteReadChannel byteReadChannel;
      ByteArrayOutputStream byteArrayOutputStream;
      byte[] byteVals;
      int idx;
      switch (asyncTaskPrimary.coroutineLabelPrimary) {
         case 0:
            ResultKt.throwOnFailure(result);
            asyncTaskPrimary.coroutineSlot = SpillingKt.nullOutSpilledVariable(httpResponse);
            asyncTaskPrimary.coroutineLabelPrimary = 1;
            Object obj = HttpResponseKt.bodyAsChannel(httpResponse, asyncTaskPrimary);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }

            byteReadChannel = (ByteReadChannel)obj;
            byteArrayOutputStream = new ByteArrayOutputStream();
            byteVals = new byte[8192];
            idx = 0;
            break;
         case 1:
            httpResponse = (HttpResponse)asyncTaskPrimary.coroutineSlot;
            ResultKt.throwOnFailure(result);
            byteReadChannel = (ByteReadChannel)result;
            byteArrayOutputStream = new ByteArrayOutputStream();
            byteVals = new byte[8192];
            idx = 0;
            break;
         case 2:
            idx = asyncTaskPrimary.coroutineLabel;
            byteVals = (byte[])asyncTaskPrimary.coroutineSlotFallback;
            byteArrayOutputStream = (ByteArrayOutputStream)asyncTaskPrimary.coroutineSlotSecondary;
            byteReadChannel = (ByteReadChannel)asyncTaskPrimary.coroutineSlotPrimary;
            httpResponse = (HttpResponse)asyncTaskPrimary.coroutineSlot;
            ResultKt.throwOnFailure(result);
            int index = ((Number)result).intValue();
            if (index == -1) {
               return byteArrayOutputStream.toByteArray();
            }

            idx += index;
            if (idx > 104857600) {
               String str = "Image download is larger than 100 MB";
               throw new IllegalArgumentException(str.toString());
            }

            byteArrayOutputStream.write(byteVals, 0, index);
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      while (true) {
         asyncTaskPrimary.coroutineSlot = SpillingKt.nullOutSpilledVariable(httpResponse);
         asyncTaskPrimary.coroutineSlotPrimary = byteReadChannel;
         asyncTaskPrimary.coroutineSlotSecondary = byteArrayOutputStream;
         asyncTaskPrimary.coroutineSlotFallback = byteVals;
         asyncTaskPrimary.coroutineLabel = idx;
         asyncTaskPrimary.coroutineLabelPrimary = 2;
         Object item = KotlinReflectBridge.ByteReadChannelOperationsKt_readAvailable$default(byteReadChannel, byteVals, 0, 0, asyncTaskPrimary, 6, null);
         if (item == coroutineSuspended) {
            return coroutineSuspended;
         }

         int index2 = ((Number)item).intValue();
         if (index2 == -1) {
            return byteArrayOutputStream.toByteArray();
         }

         idx += index2;
         if (idx > 104857600) {
            String text = "Image download is larger than 100 MB";
            throw new IllegalArgumentException(text.toString());
         }

         byteArrayOutputStream.write(byteVals, 0, index2);
      }
   }

   public static final Object executeAsync(ImageSourceValidator imageSourceValidator, HttpResponse httpResponse, Continuation continuation) {
      return imageSourceValidator.executeAsyncAlt(httpResponse, continuation);
   }

   public static final class AsyncTask extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public Object coroutineSlotExtra;
      public Object coroutineSlotAux;
      public Object coroutineSlotNext;
      public Object coroutineSlotAlt;
      public Object result;
      public final ImageSourceValidator this$0;
      public int coroutineLabel;

      public AsyncTask(ImageSourceValidator this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return this.this$0.executeAsync(null, this);
      }
   }

   public static final class AsyncTaskPrimary extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public int coroutineLabel;
      public Object result;
      public final ImageSourceValidator this$0;
      public int coroutineLabelPrimary;

      public AsyncTaskPrimary(ImageSourceValidator this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabelPrimary |= Integer.MIN_VALUE;
         return ImageSourceValidator.executeAsync(this.this$0, null, this);
      }
   }
}
