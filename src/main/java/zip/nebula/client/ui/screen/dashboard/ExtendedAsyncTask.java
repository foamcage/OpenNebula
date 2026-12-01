package zip.nebula.client.ui.screen.dashboard;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.datetime.LocalDate;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.network.http.NebulaDashboardApiClient;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.image.NebulaComposeImage;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.MarkdownRenderer;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class ExtendedAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;

        public Object secondaryState;

        public int label;

        public Object receiver;

        public final String text;

        public final MutableState uiState;

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ExtendedAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            MutableState state2;
            Object item;
            label46: {
                Object ex;
                label45: {
                    CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            if (this.text == null) {
                                return Unit.INSTANCE;
                            }
                            CoroutineScope scope = receiver2;
                            String text2 = this.text;
                            state2 = this.uiState;
                            try {
                                CoroutineContext io = Dispatchers.getIO();
                                Function2 cannotCastTask = new ExtendedAsyncTask.CannotCastTask(text2, null);
                                this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                                this.state = SpillingKt.nullOutSpilledVariable(scope);
                                this.secondaryState = state2;
                                this.label = 1;
                                ex = BuildersKt.withContext(io, cannotCastTask, this);
                            } catch (Throwable throwable) {
                                ex = throwable;
                                break label45;
                            }
                            if (ex == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            boolean flag = false;
                            state2 = (MutableState) this.secondaryState;
                            item = (CoroutineScope) this.state;
                            try {
                                ResultKt.throwOnFailure(obj);
                                ex = obj;
                                break;
                            } catch (Throwable throwable2) {
                                ex = throwable2;
                                break label45;
                            }
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    try {
                        Object byteVals = (ex);
                        item = KotlinResultUtils.of(ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(((byte[]) byteVals)), 0L, 0L, ComposeGraphicsReflectBridge.FilterQuality$Companion_getLow_f_v9h1I(FilterQuality.Companion), 6, null));
                        break label46;
                    } catch (Throwable throwable3) {
                        ex = throwable3;
                    }
                }
                Throwable ex2 = ((Throwable) ex);
                item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            }
            DashboardCalendarPanel.updateUiStateAlt(state2, (Painter) (KotlinResultUtils.isFailure(item) ? null : item));
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public ExtendedAsyncTask(String text2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            ExtendedAsyncTask extendedAsyncTask = new ExtendedAsyncTask(this.text, this.uiState, continuation);
            extendedAsyncTask.receiver = obj;
            return extendedAsyncTask;
        }

        public static final class CannotCastTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public Object state;

            public Object secondaryState;

            public Object altState;

            public Object fallbackState;

            public Object extraState;

            public Object auxState;

            public Object extendedState;

            public int label;

            public final String text;

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((ExtendedAsyncTask.CannotCastTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object httpStatement;
                label36: {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                            String text2 = this.text;
                            boolean flag = false;
                            boolean matched = false;
                            HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                            boolean matched2 = false;
                            HttpRequestKt.url(httpRequestBuilder, text2);
                            boolean matched3 = false;
                            boolean matched4 = false;
                            httpRequestBuilder.setMethod(HttpMethod.Get);
                            boolean matched5 = false;
                            httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                            Continuation continuation = this;
                            this.state = SpillingKt.nullOutSpilledVariable(http_client);
                            this.secondaryState = SpillingKt.nullOutSpilledVariable(text2);
                            this.altState = SpillingKt.nullOutSpilledVariable(http_client);
                            this.fallbackState = SpillingKt.nullOutSpilledVariable(http_client);
                            this.extraState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                            this.auxState = SpillingKt.nullOutSpilledVariable(http_client);
                            this.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                            this.label = 1;
                            httpStatement = ((((HttpStatement) httpStatement).execute(continuation)));
                            if (httpStatement == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            boolean matched6 = false;
                            boolean matched7 = false;
                            boolean matched8 = false;
                            boolean matched9 = false;
                            HttpRequestBuilder extendedState2 = (HttpRequestBuilder) this.extendedState;
                            HttpClient auxState2 = (HttpClient) this.auxState;
                            HttpRequestBuilder extraState2 = (HttpRequestBuilder) this.extraState;
                            HttpClient fallbackState2 = (HttpClient) this.fallbackState;
                            HttpClient altState2 = (HttpClient) this.altState;
                            String secondaryState2 = (String) this.secondaryState;
                            HttpClient state2 = (HttpClient) this.state;
                            ResultKt.throwOnFailure(obj);
                            httpStatement = ((obj));
                            break;
                        case 2:
                            boolean matched10 = false;
                            HttpResponse state3 = (HttpResponse) this.state;
                            ResultKt.throwOnFailure(obj);
                            httpStatement = obj;
                            break label36;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    Object httpResponse = (httpStatement);
                    HttpClientCall call = ((HttpResponse) httpResponse).getCall();
                    KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(byte[].class);
                    KClass kClass = orCreateKotlinClass;
                    KType kType;
                    try {
                        kType = Reflection.typeOf(byte[].class);
                    } catch (Throwable throwable) {
                        kType = null;
                    }
                    TypeInfo typeInfo = new TypeInfo(kClass, false, kType);
                    Continuation continuation2 = this;
                    this.state = SpillingKt.nullOutSpilledVariable(httpResponse);
                    this.secondaryState = null;
                    this.altState = null;
                    this.fallbackState = null;
                    this.extraState = null;
                    this.auxState = null;
                    this.extendedState = null;
                    this.label = 2;
                    httpStatement = call.bodyNullable(typeInfo, continuation2);
                    if (httpStatement == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                if (httpStatement == null) {
                    throw new NullPointerException("null cannot be cast to non-null type kotlin.ByteArray");
                } else {
                    return (byte[])(httpStatement);
                }
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public CannotCastTask(String text2, Continuation continuation) {
                super(2, continuation);
                this.text = text2;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new ExtendedAsyncTask.CannotCastTask(this.text, continuation);
            }
        }
    }
