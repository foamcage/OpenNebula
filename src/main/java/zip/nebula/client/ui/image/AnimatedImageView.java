package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.semantics.SemanticsPropertiesKt;
import androidx.compose.ui.semantics.SemanticsPropertyReceiver;
import androidx.compose.ui.unit.IntRect;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.CancellationException;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.YieldKt;
import kotlinx.coroutines.channels.Channel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AnimatedImageView {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(AnimatedImageAsset animatedImageAsset, String str, Modifier modifier, Alignment alignment, ContentScale contentScale, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1756004449);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(animatedImageAsset) : composer2.changedInstance(animatedImageAsset)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(alignment) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(contentScale) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                str = null;
            }
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                alignment = Alignment.Companion.getCenter();
            }
            if ((defaultFlags & 16) != 0) {
                contentScale = ContentScale.Companion.getFit();
            }
            if ((defaultFlags & 32) != 0) {
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (ex -> AnimatedImageView.onException((java.lang.Exception) ex)));
                callback = (Function1) remembered;
            }
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(animatedImageAsset);
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            boolean matched2 = false;
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                if (animatedImageAsset.isAnimated()) {
                    NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(animatedImageAsset.getWidth(), animatedImageAsset.getHeight(), true);
                    nebulaComposeImage.setCountArray(animatedImageAsset.getInitialPixels());
                    item = nebulaComposeImage;
                } else {
                    item = animatedImageAsset.getImage();
                }
                NebulaComposeImage nebulaComposeImage2 = (NebulaComposeImage) item;
                composer2.updateRememberedValue(nebulaComposeImage2);
                item = nebulaComposeImage2;
            }
            NebulaComposeImage nebulaComposeImage3 = (NebulaComposeImage) item;
            matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(animatedImageAsset);
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched3 = false;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState);
                item = intState;
            }
            MutableIntState intState2 = (MutableIntState) item;
            boolean matched4 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(animatedImageAsset);
            matched2 = false;
            Object cachedValue3 = composer2.rememberedValue();
            boolean matched5 = false;
            if (!matched4 && cachedValue3 != Composer.Companion.getEmpty()) {
                item = cachedValue3;
            } else {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            }
            MutableState state2 = (MutableState) item;
            androidx.compose.runtime.State state3 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 15);
            item = animatedImageAsset;
            matched2 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(animatedImageAsset)) | composer2.changedInstance(nebulaComposeImage3) | composer2.changed(intState2) | composer2.changed(state2) | composer2.changed(state3);
            matched3 = false;
            Object cachedValue4 = composer2.rememberedValue();
            Object item2;
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                item2 = new AnimatedImageView.AsyncTask(animatedImageAsset, nebulaComposeImage3, intState2, state2, state3, null);
                item = animatedImageAsset;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, AnimatedImageAsset.STABILITY_FLAGS | 14 & index);
            if (str == null) {
                composer2.startReplaceGroup(402021351);
                composer2.endReplaceGroup();
                item = modifier;
            } else {
                composer2.startReplaceGroup(402022137);
                item = modifier;
                boolean matched6 = false;
                matched5 = (index & 112) == 32;
                Object cachedValue5 = composer2.rememberedValue();
                Object item3;
                if (!matched5 && cachedValue5 != Composer.Companion.getEmpty()) {
                    item3 = cachedValue5;
                } else {
                    boolean matched7 = false;
                    final java.lang.String captured1 = str;
                    Function1 callback3 = semanticsPropertyReceiver -> AnimatedImageView.onLabel(captured1, (androidx.compose.ui.semantics.SemanticsPropertyReceiver) semanticsPropertyReceiver);
                    item = modifier;
                    matched6 = matched7;
                    composer2.updateRememberedValue(callback3);
                    item3 = callback3;
                }
                Modifier modifier2 = ComposeUiReflectBridge.SemanticsModifierKt_semantics$default((Modifier) item, matched6, (Function1) item3, 1, null);
                composer2.endReplaceGroup();
                item = modifier2;
            }
            cachedValue = item;
            item = cachedValue;
            matched3 = composer2.changed(intState2) | composer2.changed(state2) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(animatedImageAsset)) | (index & 57344) == 16384 | (index & 7168) == 2048 | composer2.changedInstance(nebulaComposeImage3);
            matched5 = false;
            Object cachedValue6 = composer2.rememberedValue();
            if (!matched3 && cachedValue6 != Composer.Companion.getEmpty()) {
                item2 = cachedValue6;
            } else {
                final androidx.compose.ui.layout.ContentScale captured2 = contentScale;
                final androidx.compose.ui.Alignment captured3 = alignment;
                item2 = ((kotlin.jvm.functions.Function1) drawScope -> AnimatedImageView.onContext(animatedImageAsset, captured2, captured3, intState2, state2, nebulaComposeImage3, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = cachedValue;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            }
            CanvasKt.Canvas((Modifier) item, (Function1) item2, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured4 = str;
            final androidx.compose.ui.Modifier captured5 = modifier;
            final androidx.compose.ui.Alignment captured6 = alignment;
            final androidx.compose.ui.layout.ContentScale captured7 = contentScale;
            final kotlin.jvm.functions.Function1 captured8 = callback;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AnimatedImageView.composeContent(animatedImageAsset, captured4, captured5, captured6, captured7, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final int resolveCountForCountState(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    private static final void processCountState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    private static final boolean matchesUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void processUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final Function1 computeFunction(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    public static final Unit onException(Exception ex) {
        return Unit.INSTANCE;
    }

    public static final Unit onLabel(String str, SemanticsPropertyReceiver semanticsPropertyReceiver) {
        SemanticsPropertiesKt.setContentDescription(semanticsPropertyReceiver, str);
        return Unit.INSTANCE;
    }

    public static final Unit onContext(AnimatedImageAsset animatedImageAsset, ContentScale contentScale, Alignment alignment, MutableIntState intState, MutableState state, NebulaComposeImage nebulaComposeImage, DrawScope drawScope) {
        resolveCountForCountState(intState);
        if (matchesUiState(state)) {
            return Unit.INSTANCE;
        } else {
            float width = (float) animatedImageAsset.getWidth();
            float height = (float) animatedImageAsset.getHeight();
            int idx = 0;
            long val = (long) Float.floatToRawIntBits(width);
            long val2 = (long) Float.floatToRawIntBits(height);
            long val3 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
            long val4 = ComposeUiReflectBridge.ContentScale_computeScaleFactor_H7hwNQA(contentScale, val3, ComposeGraphics.drawScopeSize(drawScope));
            int index = (int) (val3 >> 32);
            int index2 = 0;
            float amount = Float.intBitsToFloat(index);
            index = (int) (val4 >> 32);
            index2 = 0;
            int index3 = MathKt.roundToInt(amount * Float.intBitsToFloat(index));
            int index4 = 0;
            index2 = (int) (val3 & 4294967295L);
            int index5 = 0;
            amount = Float.intBitsToFloat(index2);
            index4 = 0;
            index2 = (int) (val4 & 4294967295L);
            index5 = 0;
            idx = MathKt.roundToInt(amount * Float.intBitsToFloat(index2));
            long val5 = ComposeUnits.intSize((long) index3 << 32 | (long) idx & 4294967295L);
            val = ComposeGraphics.drawScopeSize(drawScope);
            int index6 = 0;
            index5 = (int) (val >> 32);
            int index7 = 0;
            int index8 = MathKt.roundToInt(Float.intBitsToFloat(index5));
            long val6 = ComposeGraphics.drawScopeSize(drawScope);
            index7 = (int) (val6 & 4294967295L);
            index4 = MathKt.roundToInt(Float.intBitsToFloat(index7));
            index6 = 0;
            long val7 = ComposeUiReflectBridge.Alignment_align_KFBX0sM(alignment, val5, ComposeUnits.intSize((long) index8 << 32 | (long) index4 & 4294967295L), drawScope.getLayoutDirection());
            float amount2 = 0.0F;
            float amount3 = 0.0F;
            long val8 = ComposeGraphics.drawScopeSize(drawScope);
            int index9 = (int) (val8 >> 32);
            float amount4 = Float.intBitsToFloat(index9);
            long val9 = ComposeGraphics.drawScopeSize(drawScope);
            index9 = (int) (val9 & 4294967295L);
            float amount5 = Float.intBitsToFloat(index9);
            index6 = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
            DrawScope drawScope2 = drawScope;
            DrawContext drawContext = drawScope.getDrawContext();
            long val10 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
            drawContext.getCanvas().save();
            try {
                DrawTransform transform = drawContext.getTransform();
                ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, amount2, amount3, amount4, amount5, index6);
                ImageBitmap imageBitmap = nebulaComposeImage;
                int width2 = animatedImageAsset.getWidth();
                int height2 = animatedImageAsset.getHeight();
                ComposeGraphicsReflectBridge.DrawScope_drawImage_AZ2fEMs$default(drawScope2, imageBitmap, 0L, ComposeUnits.intSize((long) width2 << 32 | (long) height2 & 4294967295L), val7, val5, 0.0F, null, null, 0, 0, 994, null);
            } finally {
                drawContext.getCanvas().restore();
                ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val10);
            }
            return Unit.INSTANCE;
        }
    }

    public static final Unit composeContent(AnimatedImageAsset animatedImageAsset, String str, Modifier modifier, Alignment alignment, ContentScale contentScale, Function1 callback, int idx, int index, Composer composer, int changed) {
        renderSection(animatedImageAsset, str, modifier, alignment, contentScale, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void processUiStatePrimary(MutableState state, boolean flag) {
        processUiState(state, flag);
    }

    public static final Function1 computeFunctionPrimary(androidx.compose.runtime.State state) {
        return computeFunction(state);
    }

    public static final int resolveCountForCountStatePrimary(MutableIntState intState) {
        return resolveCountForCountState(intState);
    }

    public static final void processCountStatePrimary(MutableIntState intState, int idx) {
        processCountState(intState, idx);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public Object coroutineSlotPrimary;

        public Object coroutineSlotSecondary;

        public Object coroutineSlotFallback;

        public Object coroutineSlotExtra;

        public int coroutineLabel;

        public Object receiver;

        public final AnimatedImageAsset context;

        public final NebulaComposeImage nebulaComposeImage;

        public final MutableIntState countState;

        public final MutableState uiState;

        public final androidx.compose.runtime.State snakeMessage;

        public AsyncTask(AnimatedImageAsset context2, NebulaComposeImage nebulaComposeImage2, MutableIntState countState2, MutableState uiState2, androidx.compose.runtime.State snakeMessage2, Continuation continuation) {
            super(2, continuation);
            this.context = context2;
            this.nebulaComposeImage = nebulaComposeImage2;
            this.countState = countState2;
            this.uiState = uiState2;
            this.snakeMessage = snakeMessage2;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Channel channel;
            AnimatedImageView.PixelBufferPool pool;
            Job producerJob;
            AnimationFrameClock clock;
            BooleanRef finished;
            boolean resuming = false;

            switch (this.coroutineLabel) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    if (!this.context.isAnimated()) {
                        return Unit.INSTANCE;
                    }
                    channel = KotlinReflectBridge.ChannelKt_Channel$default(
                        this.context.getPrefetchWindow(),
                        null,
                        (Function1) h -> AnimatedImageView.AsyncTask.onDecodedFrameHandle((AnimatedImageView.DecodedFrameHandle) h),
                        2,
                        null
                    );
                    pool = new AnimatedImageView.PixelBufferPool(this.context.getPrefetchWindow() + 2);
                    producerJob = KotlinReflectBridge.BuildersKt_launch$default(
                        scope,
                        ImageDecodeDispatchers.INSTANCE.getDispatcherPrimary(),
                        null,
                        new AnimatedImageView.AsyncTask.AsyncTaskPrimary(this.context, pool, channel, null),
                        2,
                        null
                    );
                    clock = new AnimationFrameClock(this.context.getFirstFrameDelayMs(), System.nanoTime());
                    finished = new BooleanRef();
                    break;
                case 1:
                    finished = (BooleanRef) this.coroutineSlotExtra;
                    clock = (AnimationFrameClock) this.coroutineSlotFallback;
                    producerJob = (Job) this.coroutineSlotSecondary;
                    pool = (AnimatedImageView.PixelBufferPool) this.coroutineSlotPrimary;
                    channel = (Channel) this.coroutineSlot;
                    resuming = true;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            boolean suspended = false;
            try {
                if (resuming) {
                    ResultKt.throwOnFailure(param1);
                }
                while (!finished.element) {
                    final AnimationFrameClock c = clock;
                    final Channel ch = channel;
                    final BooleanRef fin = finished;
                    this.receiver = null;
                    this.coroutineSlot = channel;
                    this.coroutineSlotPrimary = null;
                    this.coroutineSlotSecondary = producerJob;
                    this.coroutineSlotFallback = clock;
                    this.coroutineSlotExtra = finished;
                    this.coroutineLabel = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(
                            frameTimeNanos -> AnimatedImageView.AsyncTask.onAnimationFrameClock(
                                c, this.nebulaComposeImage, ch, fin, this.countState, (Long) frameTimeNanos
                            ),
                            this
                        ) == coroutineSuspended) {
                        suspended = true;
                        return coroutineSuspended;
                    }
                }
            } catch (CancellationException ex) {
                throw ex;
            } catch (Exception ex) {
                AnimatedImageView.processUiStatePrimary(this.uiState, true);
                AnimatedImageView.computeFunctionPrimary(this.snakeMessage).invoke(ex);
            } finally {
                if (!suspended) {
                    KotlinStdlib.cancelJob(producerJob, null, 1);
                    KotlinReflectBridge.ReceiveChannel_cancel$default(channel, null, 1, null);
                }
            }

            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AnimatedImageView.AsyncTask asyncTask = new AnimatedImageView.AsyncTask(this.context, this.nebulaComposeImage, this.countState, this.uiState, this.snakeMessage, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AnimatedImageView.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onDecodedFrameHandle(AnimatedImageView.DecodedFrameHandle decodedFrameHandle) {
            decodedFrameHandle.updateState();
            return Unit.INSTANCE;
        }

        public static final Unit onAnimationFrameClock(AnimationFrameClock animationFrameClock, NebulaComposeImage nebulaComposeImage2, Channel channel, BooleanRef booleanRef, MutableIntState intState, long longVal) {
            animationFrameClock.applyEnabled(nebulaComposeImage2.isComposeImage(), longVal);
            if (!animationFrameClock.canHandleTimestamp(longVal)) {
                return Unit.INSTANCE;
            } else {
                Object obj = KotlinReflectBridge.Channel_tryReceive_PtdJZtk(channel);
                AnimatedImageView.DecodedFrameHandle decodedFrameHandle = (AnimatedImageView.DecodedFrameHandle) KotlinReflectBridge.ChannelResult_getOrNull_impl(obj);
                if (decodedFrameHandle != null) {
                    nebulaComposeImage2.setDirtyRegionUpload(decodedFrameHandle.getContext());
                    int idx = AnimatedImageView.resolveCountForCountStatePrimary(intState);
                    AnimatedImageView.processCountStatePrimary(intState, idx + 1);
                    animationFrameClock.applyCount(decodedFrameHandle.getCount(), longVal);
                } else if (KotlinReflectBridge.ChannelResult_isClosed_impl(obj)) {
                    Throwable ex = KotlinReflectBridge.ChannelResult_exceptionOrNull_impl(obj);
                    if (ex != null) {
                        throw KotlinResultUtils.sneakyThrow(ex);
                    }
                    booleanRef.element = true;
                }
                return Unit.INSTANCE;
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class AsyncTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

            public Object coroutineSlot;

            public Object coroutineSlotPrimary;

            public Object coroutineSlotSecondary;

            public Object coroutineSlotFallback;

            public Object coroutineSlotExtra;

            public int coroutineLabel;

            public int coroutineLabelPrimary;

            public long timestamp;

            public long timestampPrimary;

            public int coroutineLabelSecondary;

            public Object receiver;

            public final AnimatedImageAsset context;

            public final AnimatedImageView.PixelBufferPool pixelBufferPool;

            public final Channel channel;

            public AsyncTaskPrimary(AnimatedImageAsset context2, AnimatedImageView.PixelBufferPool pixelBufferPool2, Channel channel2, Continuation continuation) {
                super(2, continuation);
                this.context = context2;
                this.pixelBufferPool = pixelBufferPool2;
                this.channel = channel2;
            }

            @Override
            public final Object invokeSuspend(Object param1) {
                CoroutineScope scope = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                ObjectRef decoderRef;
                int lastDecodedIdx;
                Lazy pixelBufLazy;
                long maxFrames;
                long framesSent;
                int frameIdx;
                IntRect dirtyRect = null;
                int resumeLabel = this.coroutineLabelSecondary;

                switch (resumeLabel) {
                    case 0:
                        ResultKt.throwOnFailure(param1);
                        decoderRef = new ObjectRef();
                        lastDecodedIdx = -1;
                        pixelBufLazy = LazyKt.lazy(() -> AnimatedImageView.AsyncTask.AsyncTaskPrimary.resolveCountArrayForContext(this.context));
                        maxFrames = (long) this.context.getLoopCount() * (long) this.context.getFrameCount();
                        framesSent = 1L;
                        frameIdx = 0;
                        break;
                    case 1:
                        frameIdx = this.coroutineLabelPrimary;
                        framesSent = this.timestampPrimary;
                        maxFrames = this.timestamp;
                        lastDecodedIdx = this.coroutineLabel;
                        dirtyRect = (IntRect) this.coroutineSlotSecondary;
                        pixelBufLazy = (Lazy) this.coroutineSlotPrimary;
                        decoderRef = (ObjectRef) this.coroutineSlot;
                        break;
                    case 2:
                    case 3:
                        frameIdx = this.coroutineLabelPrimary;
                        framesSent = this.timestampPrimary;
                        maxFrames = this.timestamp;
                        lastDecodedIdx = this.coroutineLabel;
                        pixelBufLazy = (Lazy) this.coroutineSlotPrimary;
                        decoderRef = (ObjectRef) this.coroutineSlot;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                boolean suspended = false;
                try {
                    while (resumeLabel != 0 || (CoroutineScopeKt.isActive(scope) && (maxFrames == 0L || framesSent < maxFrames))) {
                        AnimatedImageView.DecodedFrameHandle handle = null;
                        if (resumeLabel == 0 || resumeLabel == 1) {
                            AnimatedImageAsset.CachedFrame cached = null;
                            if (resumeLabel == 0) {
                                frameIdx = (frameIdx + 1) % this.context.getFrameCount();
                                dirtyRect = this.context.getDirtyRect(frameIdx);
                                cached = this.context.getCachedFrame(frameIdx);
                            }

                            if (cached != null) {
                                handle = new AnimatedImageView.DecodedFrameHandle(
                                    new NebulaComposeImage.DirtyRegionUpload(cached.getPixels(), dirtyRect, null),
                                    cached.getDelayMs()
                                );
                            } else {
                                AnimatedImageDecoder decoder = (AnimatedImageDecoder) decoderRef.element;
                                if (resumeLabel == 1) {
                                    resumeLabel = 0;
                                    ResultKt.throwOnFailure(param1);
                                    decoder = (AnimatedImageDecoder) param1;
                                    decoderRef.element = decoder;
                                } else if (decoder == null) {
                                    this.receiver = scope;
                                    this.coroutineSlot = decoderRef;
                                    this.coroutineSlotPrimary = pixelBufLazy;
                                    this.coroutineSlotSecondary = dirtyRect;
                                    this.coroutineSlotFallback = null;
                                    this.coroutineSlotExtra = null;
                                    this.coroutineLabel = lastDecodedIdx;
                                    this.timestamp = maxFrames;
                                    this.timestampPrimary = framesSent;
                                    this.coroutineLabelPrimary = frameIdx;
                                    this.coroutineLabelSecondary = 1;
                                    Object decObj = BuildersKt.withContext(
                                        ImageDecodeDispatchers.INSTANCE.getDispatcher(),
                                        new AnimatedImageView.AsyncTask.AsyncTaskPrimary.AsyncTaskAlt(this.context, null),
                                        this
                                    );
                                    if (decObj == coroutineSuspended) {
                                        suspended = true;
                                        return coroutineSuspended;
                                    }
                                    decoder = (AnimatedImageDecoder) decObj;
                                    decoderRef.element = decoder;
                                }

                                int delayMs = 0;
                                while (lastDecodedIdx != frameIdx) {
                                    int[] pixels = resolveCountArrayForLazyValue(pixelBufLazy);
                                    delayMs = decoder.decodeNextFrame(pixels);
                                    lastDecodedIdx = (lastDecodedIdx + 1) % this.context.getFrameCount();
                                    this.context.cacheFramePixels(lastDecodedIdx, pixels, delayMs);
                                }
                                int[] pixels = resolveCountArrayForLazyValue(pixelBufLazy);
                                ByteBuffer cachedBuf = this.context.cacheFramePixels(frameIdx, pixels, delayMs);
                                NebulaComposeImage.DirtyRegionUpload upload;
                                if (cachedBuf != null) {
                                    upload = new NebulaComposeImage.DirtyRegionUpload(cachedBuf, dirtyRect, null);
                                } else {
                                    ByteBuffer pooledBuf = this.pixelBufferPool.resolvePixelBufferForCount(dirtyRect.getWidth() * dirtyRect.getHeight() * 4);
                                    ByteBuffer filledBuf = NebulaComposeImage.COMPANION.resolveBuffer(pixels, this.context.getWidth(), dirtyRect, pooledBuf);
                                    upload = new NebulaComposeImage.DirtyRegionUpload(
                                        filledBuf, dirtyRect, ((kotlin.jvm.functions.Function1) (_a0) -> { ((AnimatedImageView.PixelBufferPool) (this.pixelBufferPool)).applyPixelBuffer(((java.nio.ByteBuffer) _a0)); return kotlin.Unit.INSTANCE; })
                                    );
                                }
                                handle = new AnimatedImageView.DecodedFrameHandle(upload, delayMs);
                            }

                            this.receiver = scope;
                            this.coroutineSlot = decoderRef;
                            this.coroutineSlotPrimary = pixelBufLazy;
                            this.coroutineSlotSecondary = null;
                            this.coroutineSlotFallback = null;
                            this.coroutineSlotExtra = null;
                            this.coroutineLabel = lastDecodedIdx;
                            this.timestamp = maxFrames;
                            this.timestampPrimary = framesSent;
                            this.coroutineLabelPrimary = frameIdx;
                            this.coroutineLabelSecondary = 2;
                            if (this.channel.send(handle, this) == coroutineSuspended) {
                                suspended = true;
                                return coroutineSuspended;
                            }
                        } else if (resumeLabel == 2) {
                            resumeLabel = 0;
                            ResultKt.throwOnFailure(param1);
                        }

                        if (resumeLabel == 3) {
                            resumeLabel = 0;
                            ResultKt.throwOnFailure(param1);
                        } else {
                            framesSent++;
                            this.receiver = scope;
                            this.coroutineSlot = decoderRef;
                            this.coroutineSlotPrimary = pixelBufLazy;
                            this.coroutineSlotSecondary = null;
                            this.coroutineSlotFallback = null;
                            this.coroutineSlotExtra = null;
                            this.coroutineLabel = lastDecodedIdx;
                            this.timestamp = maxFrames;
                            this.timestampPrimary = framesSent;
                            this.coroutineLabelPrimary = frameIdx;
                            this.coroutineLabelSecondary = 3;
                            if (YieldKt.yield(this) == coroutineSuspended) {
                                suspended = true;
                                return coroutineSuspended;
                            }
                        }
                    }

                    KotlinReflectBridge.SendChannel_close$default(this.channel, null, 1, null);
                } catch (CancellationException ex) {
                    this.channel.cancel(ex);
                    throw ex;
                } catch (Exception ex) {
                    this.channel.close(ex);
                } finally {
                    if (!suspended) {
                        AnimatedImageDecoder dec = (AnimatedImageDecoder) decoderRef.element;
                        if (dec != null) {
                            dec.close();
                        }
                    }
                }

                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                AnimatedImageView.AsyncTask.AsyncTaskPrimary asyncTaskPrimary = new AnimatedImageView.AsyncTask.AsyncTaskPrimary(this.context, this.pixelBufferPool, this.channel, continuation);
                asyncTaskPrimary.receiver = obj;
                return asyncTaskPrimary;
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((AnimatedImageView.AsyncTask.AsyncTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            private static final int[] resolveCountArrayForLazyValue(Lazy lazy) {
                return (int[]) lazy.getValue();
            }

            public static final int[] resolveCountArrayForContext(AnimatedImageAsset animatedImageAsset) {
                return new int[animatedImageAsset.getWidth() * animatedImageAsset.getHeight()];
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public static final class AsyncTaskAlt extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final AnimatedImageAsset context;

                public AsyncTaskAlt(AnimatedImageAsset context2, Continuation continuation) {
                    super(2, continuation);
                    this.context = context2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            return this.context.openDecoder();
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new AnimatedImageView.AsyncTask.AsyncTaskPrimary.AsyncTaskAlt(this.context, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((AnimatedImageView.AsyncTask.AsyncTaskPrimary.AsyncTaskAlt) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }

        }
    }

   public final static class DecodedFrameHandle {
      public final NebulaComposeImage.DirtyRegionUpload context;
      public final int count;

      public DecodedFrameHandle(NebulaComposeImage.DirtyRegionUpload context2, int count2) {
         this.context = context2;
         this.count = count2;
      }

      public final NebulaComposeImage.DirtyRegionUpload getContext() {
         return this.context;
      }

      public final int getCount() {
         return this.count;
      }

      public final void updateState() {
         this.context.dispatchRegionUpload();
      }
   }

   public final static class PixelBufferPool {
      public final int count;
      public final ArrayList entries;

      public PixelBufferPool(int count2) {
         this.count = count2;
         this.entries = new ArrayList(this.count);
      }

      public final synchronized ByteBuffer resolvePixelBufferForCount(int idx) {
         int index = -1;
         int index2 = 0;

         for (int i = this.entries.size(); index2 < i; index2++) {
            int index3 = ((ByteBuffer)this.entries.get(index2)).capacity();
            if (index3 >= idx && (index < 0 || index3 < ((ByteBuffer)this.entries.get(index)).capacity())) {
               index = index2;
            }
         }

         return index >= 0 ? (ByteBuffer)this.entries.remove(index) : ByteBuffer.allocateDirect(idx);
      }

      public final synchronized void applyPixelBuffer(ByteBuffer byteBuffer) {
         if (this.entries.size() < this.count) {
            this.entries.add(byteBuffer);
         } else {
            Iterable indices = CollectionsKt.getIndices(this.entries);
            Iterator it = indices.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               int idx = ((IntIterator)it).nextInt();
               int index;
               if (!it.hasNext()) {
                  index = idx;
               } else {
                  int index2 = 0;
                  int index3 = ((ByteBuffer)this.entries.get(idx)).capacity();

                  do {
                     index2 = ((IntIterator)it).nextInt();
                     int index4 = ((ByteBuffer)this.entries.get(index2)).capacity();
                     if (index3 > index4) {
                        idx = index2;
                        index3 = index4;
                     }
                  } while (it.hasNext());

                  index = idx;
               }

               int index5 = index;
               if (((ByteBuffer)this.entries.get(index5)).capacity() < byteBuffer.capacity()) {
                  this.entries.set(index5, byteBuffer);
               }
            }
         }
      }
   }
}
