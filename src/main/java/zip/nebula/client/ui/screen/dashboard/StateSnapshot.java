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

public final class StateSnapshot implements PointerInputEventHandler {

        public final float factor;

        public final float secondaryFactor;

        public final List items;

        public final List secondaryItems;

        public final androidx.compose.runtime.State snakeMessage;

        public StateSnapshot(float factor2, float secondaryFactor2, List items2, List secondaryItems2, androidx.compose.runtime.State snakeMessage2) {
            this.factor = factor2;
            this.secondaryFactor = secondaryFactor2;
            this.items = items2;
            this.secondaryItems = secondaryItems2;
            this.snakeMessage = snakeMessage2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new StateSnapshot.ActionCallback(this.factor, this.secondaryFactor, this.items, this.secondaryItems, this.snakeMessage, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class ActionCallback extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final float factor;

            public final float secondaryFactor;

            public final List items;

            public final List secondaryItems;

            public final androidx.compose.runtime.State snakeMessage;

            public ActionCallback(float factor2, float secondaryFactor2, List items2, List secondaryItems2, androidx.compose.runtime.State snakeMessage2, Continuation continuation) {
                super(2, continuation);
                this.factor = factor2;
                this.secondaryFactor = secondaryFactor2;
                this.items = items2;
                this.secondaryItems = secondaryItems2;
                this.snakeMessage = snakeMessage2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object pointerEvent;
                Object offset;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        offset = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation, 1, null);
                        if (offset == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        pointerEvent = (offset);
                        PointerInputChange pointerInputChange = (PointerInputChange) CollectionsKt.firstOrNull(((PointerEvent) pointerEvent).getChanges());
                        offset = pointerInputChange != null ? ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(pointerInputChange)) : null;
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        pointerEvent = obj;
                        PointerInputChange pointerInputChange2 = (PointerInputChange) CollectionsKt.firstOrNull(((PointerEvent) pointerEvent).getChanges());
                        offset = pointerInputChange2 != null ? ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(pointerInputChange2)) : null;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                while (true) {
                    Offset offset2 = ((Offset) offset);
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(((PointerEvent) pointerEvent)), ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion))) {
                        DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage).invoke(null);
                    } else if (offset2 == null) {
                        DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage).invoke(null);
                    } else {
                        long val = ComposeUiReflectBridge.AwaitPointerEventScope_getSize_YbymL2g(receiver2);
                        byte sizeDp = 0;
                        int idx = (int) (val >> 32);
                        long val2 = ComposeUiReflectBridge.AwaitPointerEventScope_getSize_YbymL2g(receiver2);
                        int index = (int) (val2 & 4294967295L);
                        float amount = ((float) Math.min(idx, index) - this.factor - this.secondaryFactor) / 2.0F;
                        val2 = ComposeUnits.offsetUnbox(offset2);
                        int index2 = (int) (val2 >> 32);
                        int index3 = 0;
                        float amount2 = Float.intBitsToFloat(index2);
                        val2 = ComposeUiReflectBridge.AwaitPointerEventScope_getSize_YbymL2g(receiver2);
                        float amount3 = amount2 - (float) ((int) (val2 >> 32)) / 2.0F;
                        long val3 = ComposeUnits.offsetUnbox(offset2);
                        index3 = (int) (val3 & 4294967295L);
                        float amount4 = Float.intBitsToFloat(index3);
                        long val4 = ComposeUiReflectBridge.AwaitPointerEventScope_getSize_YbymL2g(receiver2);
                        float amount5 = amount4 - (float) ((int) (val4 & 4294967295L)) / 2.0F;
                        float amount6 = (float) Math.sqrt((double) (amount3 * amount3 + amount5 * amount5));
                        if (amount6 < amount - this.factor / 2.0F) {
                            DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage).invoke(null);
                        } else if (amount6 > amount + this.factor / 2.0F + this.secondaryFactor) {
                            DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage).invoke(null);
                        } else {
                            label95: {
                                float amount7 = ((float) Math.toDegrees((double) ((float) Math.atan2((double) amount5, (double) amount3))) + 90.0F + 360.0F) % 360.0F;
                                float amount8 = 0.0F;
                                List items2 = this.items;
                                index3 = 0;
                                for (Object item : items2) {
                                    float amount9 = KotlinReflectBridge.unboxFloat(item);
                                    amount8 += amount9;
                                    if (amount7 < amount8) {
                                        Function1 callback = DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage);
                                        DashboardCalendarPanel.MacroSlice orNull = (DashboardCalendarPanel.MacroSlice) CollectionsKt.getOrNull(this.secondaryItems, index3);
                                        callback.invoke(orNull != null ? orNull.getText() : null);
                                        break label95;
                                    }
                                    index3++;
                                }
                                sizeDp = -1;
                                Function1 callback2 = DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage);
                                DashboardCalendarPanel.MacroSlice orNull2 = (DashboardCalendarPanel.MacroSlice) CollectionsKt.getOrNull(this.secondaryItems, sizeDp);
                                callback2.invoke(orNull2 != null ? orNull2.getText() : null);
                            }
                        }
                    }
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    offset = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation2, 1, null);
                    if (offset == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    pointerEvent = (offset);
                    PointerInputChange pointerInputChange3 = (PointerInputChange) CollectionsKt.firstOrNull(((PointerEvent) pointerEvent).getChanges());
                    offset = pointerInputChange3 != null ? ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(pointerInputChange3)) : null;
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                StateSnapshot.ActionCallback actionCallback = new StateSnapshot.ActionCallback(this.factor, this.secondaryFactor, this.items, this.secondaryItems, this.snakeMessage, continuation);
                actionCallback.receiver = obj;
                return actionCallback;
            }

            public final Object invokeCoroutine(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((StateSnapshot.ActionCallback) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }
