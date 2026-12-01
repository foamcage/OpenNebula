package zip.nebula.client.feature.economy.bazaar;

import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PairSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerFeature;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerLogger;
public final class CompactionPriceResolver {
   public static final CompactionPriceResolver INSTANCE = new CompactionPriceResolver();
   public static RecipeCompressionGraph recipeGraph = new RecipeCompressionGraph(CollectionsKt.emptyList());
   public static boolean recipesLoaded;
   public static long lastFetchAttemptMs;

   public final void ensurePricesLoaded(Function0 action) {
      if (!recipesLoaded && System.currentTimeMillis() - lastFetchAttemptMs >= 60000L) {
         this.fetchRecipesAsync();
      }

      if (BazaarPriceService.INSTANCE.isEntry()) {
         action.invoke();
      } else {
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CompactionPriceResolver.LoadPricesTask(action, null));
      }
   }

   public static final CharSequence formatCompactionStep(String str) {
      long factor = recipeGraph.resolveFamily(str).getFactor();
      Double value = INSTANCE.lookupBazaarPrice(str);
      Long val = BazaarPriceService.INSTANCE.resolveSecondaryEntry(str);
      Double value2 = val != null ? (double)val.longValue() : null;
      String text = value != null
         ? "bazaar " + ProfitTrackerLogger.INSTANCE.formatTextPrimary(value) + " (" + ProfitTrackerLogger.INSTANCE.formatTextPrimary(value / (double)factor) + "/root)"
         : (value2 != null ? "BIN " + ProfitTrackerLogger.INSTANCE.formatTextPrimary(value2) + " (" + ProfitTrackerLogger.INSTANCE.formatTextPrimary(value2 / (double)factor) + "/root)" : "unpriced");
      return str + " x" + factor + " " + text;
   }

   public final RecipeCompressionGraph getRecipeGraph() {
      return recipeGraph;
   }

   public final String describePricingChain(String str2) {
      RecipeCompressionGraph.Family family = recipeGraph.resolveFamily(str2);
      return KotlinStdlib.joinToString(recipeGraph.collectFamilyMembers(family.getRoot()), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) str -> CompactionPriceResolver.formatCompactionStep((java.lang.String) str)), 31);
   }

   private Double lookupBazaarPrice(String str) {
      BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(str);
      if (helper == null) {
         return null;
      } else {
         BazaarPriceService.Helper helper2 = helper;
         double value = ProfitTrackerFeature.INSTANCE.isBasisIndex() ? helper2.getBuyPrice() : helper2.getSellPrice();
         Double value2 = value;
         double value3 = value2.doubleValue();
         return value3 > 0.0 ? value2 : null;
      }
   }

   public static final void setRecipesLoaded(boolean flag) {
      recipesLoaded = flag;
   }

   public static final Double lookupDirectPriceBridge(CompactionPriceResolver compactionPriceResolver, String str) {
      return compactionPriceResolver.lookupDirectPrice(str);
   }

   public final void fetchRecipesAsync() {
      lastFetchAttemptMs = System.currentTimeMillis();
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CompactionPriceResolver.FetchRecipesTask(null));
   }

   public static final void setRecipeGraph(RecipeCompressionGraph recipeCompressionGraph) {
      recipeGraph = recipeCompressionGraph;
   }

   public final double resolveEffectivePrice(String str) {
      return recipeGraph.evaluateUnitPrice(str, ProfitTrackerFeature.INSTANCE.getPriceBasisMode(), ((kotlin.jvm.functions.Function1) (_a0) -> CompactionPriceResolver.lookupDirectPriceBridge((CompactionPriceResolver)(this), ((java.lang.String) _a0))));
   }

   private Double lookupDirectPrice(String str) {
      Double value = this.lookupBazaarPrice(str);
      if (value == null) {
         Long val = BazaarPriceService.INSTANCE.resolveSecondaryEntry(str);
         value = val != null ? (double)val.longValue() : null;
      }

      return value;
   }

   @Serializable
   public static final class ItemRecipe {
      public static final CompactionPriceResolver.ItemRecipe.Companion COMPANION = new CompactionPriceResolver.ItemRecipe.Companion(null);
      public final String itemId;
      public final String itemName;
      public final Pair recipe;
      public static final Lazy[] CHILD_SERIALIZERS;

      public static final KSerializer createRecipePairSerializer() {
         return new PairSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
      }

      public static final Lazy[] getCHILD_SERIALIZERS() {
         return CHILD_SERIALIZERS;
      }

      public final String getItemId() {
         return this.itemId;
      }

      public final Pair getRecipe() {
         return this.recipe;
      }

      public ItemRecipe(int idx, String itemId2, String itemName2, Pair recipe2, SerializationConstructorMarker serializationMarker) {
         if (7 != (7 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 7, CompactionPriceResolver.ItemRecipe.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.itemId = itemId2;
         this.itemName = itemName2;
         this.recipe = recipe2;
      }

      static {
         Lazy[] lazys = new Lazy[]{null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CompactionPriceResolver.ItemRecipe::createRecipePairSerializer))};
         CHILD_SERIALIZERS = lazys;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CompactionPriceResolver.ItemRecipe)) {
            return false;
         } else {
            CompactionPriceResolver.ItemRecipe itemRecipe = (CompactionPriceResolver.ItemRecipe)other;
            if (!Objects.equals(this.itemId, itemRecipe.itemId)) {
               return false;
            } else {
               return (Objects.equals(this.itemName, itemRecipe.itemName)) && (Objects.equals(this.recipe, itemRecipe.recipe));
            }
         }
      }

      @Override
      public String toString() {
         Pair recipe2 = this.recipe;
         String itemName2 = this.itemName;
         String itemId2 = this.itemId;
         return "ItemRecipe(itemId=" + itemId2 + ", itemName=" + itemName2 + ", recipe=" + recipe2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.itemId.hashCode();
         idx = idx * 31 + this.itemName.hashCode();
         return idx * 31 + this.recipe.hashCode();
      }

      @JvmStatic
      public static final void writeSelf(CompactionPriceResolver.ItemRecipe itemRecipe, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = CHILD_SERIALIZERS;
         compositeEncoder.encodeStringElement(serialDescriptor, 0, itemRecipe.itemId);
         compositeEncoder.encodeStringElement(serialDescriptor, 1, itemRecipe.itemName);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), itemRecipe.recipe);
      }

      public static final class Companion {
         public final KSerializer serializer() {
            return CompactionPriceResolver.ItemRecipe.Serializer.INSTANCE;
         }

         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final CompactionPriceResolver.ItemRecipe.Serializer INSTANCE = new CompactionPriceResolver.ItemRecipe.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final CompactionPriceResolver.ItemRecipe deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text = null;
            Pair pair = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] child_serializers = CompactionPriceResolver.ItemRecipe.getCHILD_SERIALIZERS();
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
               pair = (Pair)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)child_serializers[2].getValue(), pair);
               idx |= 4;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        pair = (Pair)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)child_serializers[2].getValue(), pair);
                        idx |= 4;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new CompactionPriceResolver.ItemRecipe(idx, str, text, pair, null);
         }

         public final void serializeTyped(Encoder encoder, CompactionPriceResolver.ItemRecipe itemRecipe) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            CompactionPriceResolver.ItemRecipe.writeSelf(itemRecipe, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.profit.ItemPricer.ItemRecipe", INSTANCE, 3
            );
            pluginGeneratedSerialDescriptor.addElement("itemId", false);
            pluginGeneratedSerialDescriptor.addElement("itemName", false);
            pluginGeneratedSerialDescriptor.addElement("recipe", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (CompactionPriceResolver.ItemRecipe)obj);
         }


         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] child_serializers = CompactionPriceResolver.ItemRecipe.getCHILD_SERIALIZERS();
            return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, (KSerializer)child_serializers[2].getValue()};
         }
      }
   }

   public static final class FetchRecipesTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object spilledScope;
      public Object spilledClient;
      public Object spilledUrl;
      public Object spilledContinuation;
      public Object spilledRequestClient;
      public Object spilledStatementClient;
      public Object spilledBuilder;
      public Object spilledExecClient;
      public Object spilledExecBuilder;
      public int label;
      public Object receiver;

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item2;
         label68: {
            Object ex;
            label67: {
               label72: {
                  CoroutineScope receiver2 = (CoroutineScope)this.receiver;
                  Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  switch (this.label) {
                     case 0:
                        ResultKt.throwOnFailure(obj);
                        CoroutineScope scope = receiver2;

                        try {
                           item2 = scope;
                           HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                           String str = "https://api.nebulaclient.net/hypixel/recipes";
                           HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                           HttpRequestKt.url(httpRequestBuilder, str);
                           UtilsKt.header(httpRequestBuilder, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
                           httpRequestBuilder.setMethod(HttpMethod.Get);
                           HttpStatement httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                           this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                           this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
                           this.spilledClient = SpillingKt.nullOutSpilledVariable(http_client);
                           this.spilledUrl = SpillingKt.nullOutSpilledVariable(str);
                           this.spilledContinuation = SpillingKt.nullOutSpilledVariable(this);
                           this.spilledRequestClient = SpillingKt.nullOutSpilledVariable(http_client);
                           this.spilledStatementClient = SpillingKt.nullOutSpilledVariable(http_client);
                           this.spilledBuilder = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                           this.spilledExecClient = SpillingKt.nullOutSpilledVariable(http_client);
                           this.spilledExecBuilder = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                           this.label = 1;
                           ex = httpStatement.execute(this);
                        } catch (Throwable throwable) {
                           ex = throwable;
                           break label67;
                        }

                        if (ex == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                        break;
                     case 1:
                        boolean flag = false;
                        boolean matched = false;
                        boolean matched2 = false;
                        boolean matched3 = false;
                        boolean matched4 = false;
                        HttpRequestBuilder spilledExecBuilder2 = (HttpRequestBuilder)this.spilledExecBuilder;
                        HttpClient spilledExecClient2 = (HttpClient)this.spilledExecClient;
                        HttpRequestBuilder spilledBuilder2 = (HttpRequestBuilder)this.spilledBuilder;
                        HttpClient spilledStatementClient2 = (HttpClient)this.spilledStatementClient;
                        HttpClient spilledRequestClient2 = (HttpClient)this.spilledRequestClient;
                        CompactionPriceResolver.FetchRecipesTask spilledContinuation2 = (CompactionPriceResolver.FetchRecipesTask)this.spilledContinuation;
                        String spilledUrl2 = (String)this.spilledUrl;
                        HttpClient spilledClient2 = (HttpClient)this.spilledClient;
                        item2 = (CoroutineScope)this.spilledScope;

                        try {
                           ResultKt.throwOnFailure(obj);
                           ex = obj;
                           break;
                        } catch (Throwable throwable2) {
                           ex = throwable2;
                           break label67;
                        }
                     case 2:
                        boolean matched5 = false;
                        item2 = (CoroutineScope)this.spilledScope;

                        try {
                           ResultKt.throwOnFailure(obj);
                           ex = obj;
                           break label72;
                        } catch (Throwable throwable3) {
                           ex = throwable3;
                           break label67;
                        }
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  try {
                     Object httpResponse = (ex);
                     this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                     this.spilledScope = SpillingKt.nullOutSpilledVariable(item2);
                     this.spilledClient = null;
                     this.spilledUrl = null;
                     this.spilledContinuation = null;
                     this.spilledRequestClient = null;
                     this.spilledStatementClient = null;
                     this.spilledBuilder = null;
                     this.spilledExecClient = null;
                     this.spilledExecBuilder = null;
                     this.label = 2;
                     ex = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, this, 1, null);
                  } catch (Throwable throwable4) {
                     ex = throwable4;
                     break label67;
                  }

                  if (ex == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }

               try {
                  Object text = (ex);
                  item2 = KotlinResultUtils.of((List)NebulaRuntime.getJSON()
                        .decodeFromString(BuiltinSerializersKt.ListSerializer(CompactionPriceResolver.ItemRecipe.COMPANION.serializer()), ((String) text)));
                  break label68;
               } catch (Throwable throwable5) {
                  ex = throwable5;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item2);
         if (ex3 != null) {
            item2 = ex3;
            ProfitTrackerLogger.INSTANCE.logProfit("Recipe fetch failed, every item is priced on its own until a retry works: " + ((Throwable)item2).getMessage());
            return Unit.INSTANCE;
         } else {
            List list = (List)item2;
            item2 = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault((Iterable)item2, 10));

            for (Object item : ((Iterable)(item2))) {
               CompactionPriceResolver.ItemRecipe itemRecipe = (CompactionPriceResolver.ItemRecipe)item;
               list2.add(
                  new CompressionRecipe(itemRecipe.getItemId(), (String)itemRecipe.getRecipe().getFirst(), ((Number)itemRecipe.getRecipe().getSecond()).intValue())
               );
            }

            List list3 = (List)list2;
            RecipeCompressionGraph recipeCompressionGraph = new RecipeCompressionGraph(list3);
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CompactionPriceResolver.FetchRecipesTask.applyFetchedRecipes(recipeCompressionGraph, list)));
            return Unit.INSTANCE;
         }
      }

      public static final void applyFetchedRecipes(RecipeCompressionGraph recipeCompressionGraph, List list) {
         CompactionPriceResolver.setRecipeGraph(recipeCompressionGraph);
         CompactionPriceResolver.setRecipesLoaded(true);
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Loaded " + list.size() + " compaction recipes");
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public FetchRecipesTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         CompactionPriceResolver.FetchRecipesTask fetchRecipesTask = new CompactionPriceResolver.FetchRecipesTask(continuation);
         fetchRecipesTask.receiver = obj;
         return fetchRecipesTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((CompactionPriceResolver.FetchRecipesTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }


   public static final class LoadPricesTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final Function0 onReadyCallback;

      public LoadPricesTask(Function0 onReadyCallback2, Continuation continuation) {
         super(2, continuation);
         this.onReadyCallback = onReadyCallback2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = BazaarPriceService.INSTANCE;
               Continuation continuation = this;
               this.label = 1;
               item = (BazaarPriceService)((BazaarPriceService)(item)).executeAsyncAlt(continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = (BazaarPriceService)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         boolean flag = (Boolean)item;
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CompactionPriceResolver.LoadPricesTask.notifyPricesLoaded(flag, this.onReadyCallback)));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new CompactionPriceResolver.LoadPricesTask(this.onReadyCallback, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((CompactionPriceResolver.LoadPricesTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void notifyPricesLoaded(boolean flag, Function0 action) {
         if (!flag) {
            ProfitTrackerLogger.INSTANCE.logProfit("Prices failed to load, items without a price count 0");
         }

         action.invoke();
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
