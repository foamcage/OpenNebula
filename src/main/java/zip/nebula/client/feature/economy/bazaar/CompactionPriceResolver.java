package zip.nebula.client.feature.economy.bazaar;

import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import java.util.ArrayList;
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
import zip.nebula.client.feature.economy.tracker.ProfitTrackerFeature;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerLogger;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class CompactionPriceResolver {
    private static final long RECIPE_FETCH_RETRY_INTERVAL_MS = 60_000L;
    private static final String RECIPES_ENDPOINT = "https://api.nebulaclient.net/hypixel/recipes";

    public static final CompactionPriceResolver INSTANCE = new CompactionPriceResolver();
    public static RecipeCompressionGraph recipeGraph = new RecipeCompressionGraph(CollectionsKt.emptyList());
    public static boolean recipesLoaded;
    public static long lastFetchAttemptMs;

    public final void ensurePricesLoaded(Function0 action) {
        if (!recipesLoaded && System.currentTimeMillis() - lastFetchAttemptMs >= RECIPE_FETCH_RETRY_INTERVAL_MS) {
            this.fetchRecipesAsync();
        }
        if (BazaarPriceService.INSTANCE.isEntry()) {
            action.invoke();
        } else {
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CompactionPriceResolver.LoadPricesTask(action, null));
        }
    }

    public static final CharSequence formatCompactionStep(String itemId) {
        long factor = recipeGraph.resolveFamily(itemId).getFactor();
        Double bazaarPrice = INSTANCE.lookupBazaarPrice(itemId);
        Long binRaw = BazaarPriceService.INSTANCE.resolveSecondaryEntry(itemId);
        Double binPrice = binRaw != null ? (double) binRaw.longValue() : null;
        String priceDescription = formatStepPriceDescription(bazaarPrice, binPrice, factor);
        return itemId + " x" + factor + " " + priceDescription;
    }

    private static String formatStepPriceDescription(Double bazaarPrice, Double binPrice, long factor) {
        if (bazaarPrice != null) {
            String unitStr = ProfitTrackerLogger.INSTANCE.formatTextPrimary(bazaarPrice);
            String rootStr = ProfitTrackerLogger.INSTANCE.formatTextPrimary(bazaarPrice / (double) factor);
            return "bazaar " + unitStr + " (" + rootStr + "/root)";
        }
        if (binPrice != null) {
            String unitStr = ProfitTrackerLogger.INSTANCE.formatTextPrimary(binPrice);
            String rootStr = ProfitTrackerLogger.INSTANCE.formatTextPrimary(binPrice / (double) factor);
            return "BIN " + unitStr + " (" + rootStr + "/root)";
        }
        return "unpriced";
    }

    public final RecipeCompressionGraph getRecipeGraph() {
        return recipeGraph;
    }

    public final String describePricingChain(String itemId) {
        RecipeCompressionGraph.Family family = recipeGraph.resolveFamily(itemId);
        return KotlinStdlib.joinToString(
            recipeGraph.collectFamilyMembers(family.getRoot()),
            null,
            null,
            null,
            0,
            null,
            (Function1) str -> CompactionPriceResolver.formatCompactionStep((String) str),
            31
        );
    }

    private Double lookupBazaarPrice(String itemId) {
        BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(itemId);
        if (helper == null) {
            return null;
        }
        double rawPrice = ProfitTrackerFeature.INSTANCE.isBasisIndex() ? helper.getBuyPrice() : helper.getSellPrice();
        return rawPrice > 0.0 ? rawPrice : null;
    }

    public static final void setRecipesLoaded(boolean flag) {
        recipesLoaded = flag;
    }

    public static final Double lookupDirectPriceBridge(CompactionPriceResolver resolver, String itemId) {
        return resolver.lookupDirectPrice(itemId);
    }

    public final void fetchRecipesAsync() {
        lastFetchAttemptMs = System.currentTimeMillis();
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CompactionPriceResolver.FetchRecipesTask(null));
    }

    public static final void setRecipeGraph(RecipeCompressionGraph graph) {
        recipeGraph = graph;
    }

    public final double resolveEffectivePrice(String itemId) {
        return recipeGraph.evaluateUnitPrice(
            itemId,
            ProfitTrackerFeature.INSTANCE.getPriceBasisMode(),
            (Function1) id -> CompactionPriceResolver.lookupDirectPriceBridge(this, (String) id)
        );
    }

    private Double lookupDirectPrice(String itemId) {
        Double bazaarPrice = this.lookupBazaarPrice(itemId);
        if (bazaarPrice != null) {
            return bazaarPrice;
        }
        Long binPrice = BazaarPriceService.INSTANCE.resolveSecondaryEntry(itemId);
        return binPrice != null ? (double) binPrice.longValue() : null;
    }

    @Serializable
    public static final class ItemRecipe {
        public static final CompactionPriceResolver.ItemRecipe.Companion COMPANION = new CompactionPriceResolver.ItemRecipe.Companion(null);
        public final String itemId;
        public final String itemName;
        public final Pair recipe;
        public static final Lazy[] CHILD_SERIALIZERS;

        static {
            CHILD_SERIALIZERS = new Lazy[]{
                null,
                null,
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) CompactionPriceResolver.ItemRecipe::createRecipePairSerializer)
            };
        }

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

        public ItemRecipe(int seenMask, String itemId, String itemName, Pair recipe, SerializationConstructorMarker serializationMarker) {
            if (7 != (7 & seenMask)) {
                PluginExceptionsKt.throwMissingFieldException(seenMask, 7, CompactionPriceResolver.ItemRecipe.Serializer.INSTANCE.getDescriptor());
            }
            this.itemId = itemId;
            this.itemName = itemName;
            this.recipe = recipe;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CompactionPriceResolver.ItemRecipe that)) {
                return false;
            }
            return Objects.equals(this.itemId, that.itemId)
                && Objects.equals(this.itemName, that.itemName)
                && Objects.equals(this.recipe, that.recipe);
        }

        @Override
        public String toString() {
            return "ItemRecipe(itemId=" + this.itemId + ", itemName=" + this.itemName + ", recipe=" + this.recipe + ")";
        }

        @Override
        public int hashCode() {
            int result = this.itemId.hashCode();
            result = result * 31 + this.itemName.hashCode();
            return result * 31 + this.recipe.hashCode();
        }

        @JvmStatic
        public static final void writeSelf(CompactionPriceResolver.ItemRecipe self, CompositeEncoder output, SerialDescriptor serialDesc) {
            Lazy[] childSerializers = CHILD_SERIALIZERS;
            output.encodeStringElement(serialDesc, 0, self.itemId);
            output.encodeStringElement(serialDesc, 1, self.itemName);
            output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy) childSerializers[2].getValue(), self.recipe);
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final KSerializer serializer() {
                return CompactionPriceResolver.ItemRecipe.Serializer.INSTANCE;
            }
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final CompactionPriceResolver.ItemRecipe.Serializer INSTANCE = new CompactionPriceResolver.ItemRecipe.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor descriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.minecraft.skyblock.profit.ItemPricer.ItemRecipe",
                    INSTANCE,
                    3
                );
                descriptor.addElement("itemId", false);
                descriptor.addElement("itemName", false);
                descriptor.addElement("recipe", false);
                DESCRIPTOR = descriptor;
            }

            public final CompactionPriceResolver.ItemRecipe deserializeTyped(Decoder decoder) {
                SerialDescriptor descriptor = DESCRIPTOR;
                CompositeDecoder composite = decoder.beginStructure(descriptor);
                Lazy[] childSerializers = CompactionPriceResolver.ItemRecipe.getCHILD_SERIALIZERS();
                int seenMask = 0;
                String itemId = null;
                String itemName = null;
                Pair recipe = null;

                if (composite.decodeSequentially()) {
                    itemId = composite.decodeStringElement(descriptor, 0);
                    seenMask |= 1;
                    itemName = composite.decodeStringElement(descriptor, 1);
                    seenMask |= 2;
                    recipe = (Pair) composite.decodeSerializableElement(descriptor, 2, (DeserializationStrategy) childSerializers[2].getValue(), recipe);
                    seenMask |= 4;
                } else {
                    boolean reading = true;
                    while (reading) {
                        int index = composite.decodeElementIndex(descriptor);
                        switch (index) {
                            case -1 -> reading = false;
                            case 0 -> {
                                itemId = composite.decodeStringElement(descriptor, 0);
                                seenMask |= 1;
                            }
                            case 1 -> {
                                itemName = composite.decodeStringElement(descriptor, 1);
                                seenMask |= 2;
                            }
                            case 2 -> {
                                recipe = (Pair) composite.decodeSerializableElement(descriptor, 2, (DeserializationStrategy) childSerializers[2].getValue(), recipe);
                                seenMask |= 4;
                            }
                            default -> throw new UnknownFieldException(index);
                        }
                    }
                }

                composite.endStructure(descriptor);
                return new CompactionPriceResolver.ItemRecipe(seenMask, itemId, itemName, recipe, null);
            }

            public final void serializeTyped(Encoder encoder, CompactionPriceResolver.ItemRecipe value) {
                SerialDescriptor descriptor = DESCRIPTOR;
                CompositeEncoder composite = encoder.beginStructure(descriptor);
                CompactionPriceResolver.ItemRecipe.writeSelf(value, composite, descriptor);
                composite.endStructure(descriptor);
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
            public void serialize(Encoder encoder, Object value) {
                this.serializeTyped(encoder, (CompactionPriceResolver.ItemRecipe) value);
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] childSerializers = CompactionPriceResolver.ItemRecipe.getCHILD_SERIALIZERS();
                return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, (KSerializer) childSerializers[2].getValue()};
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

        public FetchRecipesTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope currentReceiver = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            if (this.label < 0 || this.label > 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Object decodeOutcome;
            try {
                Object activeScope;
                Object stepValue;
                if (this.label == 0) {
                    ResultKt.throwOnFailure(obj);
                    activeScope = currentReceiver;
                    stepValue = this.startHttpExecute(currentReceiver, currentReceiver);
                    if (stepValue == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                } else if (this.label == 1) {
                    activeScope = this.spilledScope;
                    ResultKt.throwOnFailure(obj);
                    stepValue = obj;
                } else {
                    activeScope = this.spilledScope;
                    ResultKt.throwOnFailure(obj);
                    stepValue = obj;
                }

                if (this.label < 2) {
                    stepValue = this.startBodyRead(currentReceiver, activeScope, (HttpResponse) stepValue);
                    if (stepValue == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }

                List decoded = (List) NebulaRuntime.getJSON().decodeFromString(
                    BuiltinSerializersKt.ListSerializer(CompactionPriceResolver.ItemRecipe.COMPANION.serializer()),
                    (String) stepValue
                );
                decodeOutcome = KotlinResultUtils.of(decoded);
            } catch (Throwable throwable) {
                decodeOutcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            return finishRecipeFetch(decodeOutcome);
        }

        private Object startHttpExecute(CoroutineScope receiverScope, CoroutineScope scope) {
            HttpClient httpClient = NebulaRuntime.getHTTP_CLIENT();
            HttpRequestBuilder builder = new HttpRequestBuilder();
            HttpRequestKt.url(builder, RECIPES_ENDPOINT);
            UtilsKt.header(builder, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
            builder.setMethod(HttpMethod.Get);
            HttpStatement statement = new HttpStatement(builder, httpClient);
            this.receiver = SpillingKt.nullOutSpilledVariable(receiverScope);
            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
            this.spilledClient = SpillingKt.nullOutSpilledVariable(httpClient);
            this.spilledUrl = SpillingKt.nullOutSpilledVariable(RECIPES_ENDPOINT);
            this.spilledContinuation = SpillingKt.nullOutSpilledVariable(this);
            this.spilledRequestClient = SpillingKt.nullOutSpilledVariable(httpClient);
            this.spilledStatementClient = SpillingKt.nullOutSpilledVariable(httpClient);
            this.spilledBuilder = SpillingKt.nullOutSpilledVariable(builder);
            this.spilledExecClient = SpillingKt.nullOutSpilledVariable(httpClient);
            this.spilledExecBuilder = SpillingKt.nullOutSpilledVariable(builder);
            this.label = 1;
            return statement.execute(this);
        }

        private Object startBodyRead(CoroutineScope receiverScope, Object activeScope, HttpResponse response) {
            this.receiver = SpillingKt.nullOutSpilledVariable(receiverScope);
            this.spilledScope = SpillingKt.nullOutSpilledVariable(activeScope);
            this.spilledClient = null;
            this.spilledUrl = null;
            this.spilledContinuation = null;
            this.spilledRequestClient = null;
            this.spilledStatementClient = null;
            this.spilledBuilder = null;
            this.spilledExecClient = null;
            this.spilledExecBuilder = null;
            this.label = 2;
            return KotlinReflectBridge.HttpResponseKt_bodyAsText$default(response, null, this, 1, null);
        }

        private static Object finishRecipeFetch(Object decodeOutcome) {
            Throwable failure = KotlinResultUtils.exceptionOrNull(decodeOutcome);
            if (failure != null) {
                ProfitTrackerLogger.INSTANCE.logProfit(
                    "Recipe fetch failed, every item is priced on its own until a retry works: " + failure.getMessage()
                );
                return Unit.INSTANCE;
            }

            List rawRecipes = (List) decodeOutcome;
            List<CompressionRecipe> parsed = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawRecipes, 10));
            for (Object elem : rawRecipes) {
                CompactionPriceResolver.ItemRecipe itemRecipe = (CompactionPriceResolver.ItemRecipe) elem;
                parsed.add(new CompressionRecipe(
                    itemRecipe.getItemId(),
                    (String) itemRecipe.getRecipe().getFirst(),
                    ((Number) itemRecipe.getRecipe().getSecond()).intValue()
                ));
            }
            RecipeCompressionGraph graph = new RecipeCompressionGraph(parsed);
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> CompactionPriceResolver.FetchRecipesTask.applyFetchedRecipes(graph, rawRecipes)
            );
            return Unit.INSTANCE;
        }

        public static final void applyFetchedRecipes(RecipeCompressionGraph recipeCompressionGraph, List list) {
            CompactionPriceResolver.setRecipeGraph(recipeCompressionGraph);
            CompactionPriceResolver.setRecipesLoaded(true);
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Loaded " + list.size() + " compaction recipes");
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            CompactionPriceResolver.FetchRecipesTask task = new CompactionPriceResolver.FetchRecipesTask(continuation);
            task.receiver = obj;
            return task;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((CompactionPriceResolver.FetchRecipesTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class LoadPricesTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Function0 onReadyCallback;

        public LoadPricesTask(Function0 onReadyCallback, Continuation continuation) {
            super(2, continuation);
            this.onReadyCallback = onReadyCallback;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object loadedResult;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    loadedResult = BazaarPriceService.INSTANCE.executeAsyncAlt(this);
                    if (loadedResult == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    ResultKt.throwOnFailure(obj);
                    loadedResult = obj;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            boolean succeeded = (Boolean) loadedResult;
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> CompactionPriceResolver.LoadPricesTask.notifyPricesLoaded(succeeded, this.onReadyCallback)
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CompactionPriceResolver.LoadPricesTask(this.onReadyCallback, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((CompactionPriceResolver.LoadPricesTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void notifyPricesLoaded(boolean succeeded, Function0 action) {
            if (!succeeded) {
                ProfitTrackerLogger.INSTANCE.logProfit("Prices failed to load, items without a price count 0");
            }
            action.invoke();
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
