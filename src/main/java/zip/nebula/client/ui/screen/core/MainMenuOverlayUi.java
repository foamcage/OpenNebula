package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.SemanticsPropertiesKt;
import androidx.compose.ui.semantics.SemanticsPropertyReceiver;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.mainmenu.MainMenuButtonsUi;
import zip.nebula.client.ui.screen.mainmenu.MainMenuHeroLayoutUi;
import zip.nebula.client.ui.screen.mainmenu.MainMenuIncompatibleDialogUi;
import zip.nebula.client.ui.screen.settings.CustomBackgroundSettingsUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class MainMenuOverlayUi {
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(false);
    public static final float FACTOR = ComposeUnits.dp(24.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(6.0F);

    private MainMenuOverlayUi() {
    }

    public static final List resolveItemsPrimary() {
        State state = uiState;
        return (List) state.getValue();
    }

    public static final void processItems(List list) {
        uiState.setValue(list);
    }

    public static final Unit resolveTarget() {
        primaryUiState.setValue(true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        return Unit.INSTANCE;
    }

    private static boolean isIncompatibleDialogDismissed() {
        State state = primaryUiState;
        return Boolean.TRUE.equals(state.getValue());
    }

    public static final void renderSection(
            String text,
            Function0 onClick,
            Modifier modifier,
            String contentDescription,
            boolean enabled,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(2141244762);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(text) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onClick) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((changed & 384) == 0) {
            dirty |= composer.changed(modifier) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= (defaultFlags & 8) == 0 && composer.changed(contentDescription) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(enabled) ? 16384 : 8192;
        }
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            composer.startDefaults();
            if ((changed & 1) != 0 && !composer.getDefaultsInvalid()) {
                composer.skipToGroupEnd();
                if ((defaultFlags & 8) != 0) {
                    dirty &= -7169;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 8) != 0) {
                    contentDescription = text;
                    dirty &= -7169;
                }
                if ((defaultFlags & 16) != 0) {
                    enabled = true;
                }
            }
            composer.endDefaults();
            MainMenuButtonsUi.renderBlurredButtonSurface(
                    onClick,
                    contentDescription,
                    enabled,
                    ComposeLayout.height(modifier, TitleScreenMetrics.INSTANCE.getBUTTON_HEIGHT()),
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -1238645307,
                            true,
                            new PrimaryNamedEntry(text),
                            composer,
                            54
                    ),
                    composer,
                    196608 | 14 & dirty >> 3 | 112 & dirty >> 6 | 896 & dirty >> 6,
                    16
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            String capturedDesc = contentDescription;
            boolean capturedEnabled = enabled;
            scope.updateScope((Function2) (c, n) -> {
                renderSection(
                        text,
                        onClick,
                        capturedMod,
                        capturedDesc,
                        capturedEnabled,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final void renderSection(
            String iconName,
            String contentDescription,
            Function0 onClick,
            Modifier modifier,
            String tooltipText,
            Alignment tooltipAlignment,
            boolean enabled,
            float iconSizeDp,
            float buttonSizeDp,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        MainMenuButtonsUi.renderIconButtonWithTooltip(
                iconName,
                contentDescription,
                onClick,
                modifier,
                tooltipText,
                tooltipAlignment,
                enabled,
                iconSizeDp,
                buttonSizeDp,
                composer,
                changed,
                defaultFlags
        );
    }

    public static final void renderSection(Modifier modifier, Composer composer, int changed, int defaultFlags) {
        composer = composer.startRestartGroup(505827433);
        int dirty = changed;
        if ((defaultFlags & 1) != 0) {
            dirty = changed | 6;
        } else if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(modifier) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            TextStyle displayLarge = MaterialTheme.INSTANCE.getTypography(composer, 6).getDisplayLarge();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "NEBULA",
                    modifier,
                    ThemeColors.INSTANCE.overlay(composer, 6),
                    null,
                    TextUnitKt.getSp(60),
                    null,
                    FontWeight.Companion.getBold(),
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    displayLarge,
                    composer,
                    1597446 | 112 & dirty << 3,
                    0,
                    130984
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderSection(
                        capturedMod,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final void renderSection(
            Function0 onSingleplayer,
            Function0 onMultiplayer,
            Function0 onRealms,
            Function0 onSettings,
            Function0 onAccessibility,
            Function0 onLanguage,
            Function0 onMods,
            Function0 onQuit,
            Function0 onProxies,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        MainMenuHeroLayoutUi.renderHeroColumn(
                onSingleplayer,
                onMultiplayer,
                onRealms,
                onSettings,
                onAccessibility,
                onLanguage,
                onMods,
                onQuit,
                onProxies,
                modifier,
                composer,
                changed,
                defaultFlags
        );
    }

    public static final void renderSectionPrimary(
            Function0 onSingleplayer,
            Function0 onMultiplayer,
            Function0 onSettings,
            Function0 onQuit,
            Function0 onRealms,
            Function0 onAccessibility,
            Function0 onLanguage,
            Function0 onMods,
            Function0 onProxies,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1581632669);
        int dirty = MainMenuHeroLayoutUi.computeNineActionsDirty(
                composer,
                onSingleplayer,
                onMultiplayer,
                onSettings,
                onQuit,
                onRealms,
                onAccessibility,
                onLanguage,
                onMods,
                onProxies,
                changed,
                (defaultFlags & 256) != 0
        );
        if ((defaultFlags & 512) != 0) {
            dirty |= 805306368;
        } else if ((changed & 805306368) == 0) {
            dirty |= composer.changed(modifier) ? 536870912 : 268435456;
        }
        if (composer.shouldExecute((dirty & 306783379) != 306783378, dirty & 1)) {
            if ((defaultFlags & 256) != 0) {
                onProxies = (Function0) ComposeStateUtils.remember(
                        composer,
                        () -> (Function0) MainMenuOverlayUi::resolveTargetPrimary
                );
            }
            if ((defaultFlags & 512) != 0) {
                modifier = Modifier.Companion;
            }
            Object fetchTask = ComposeStateUtils.remember(composer, () -> new AsyncTask(null));
            EffectsKt.LaunchedEffect(Unit.INSTANCE, (Function2) fetchTask, composer, 6);
            List incompatibleMods = resolveItemsPrimary();
            boolean showIncompatibleWarning = incompatibleMods != null
                    && !incompatibleMods.isEmpty()
                    && !isIncompatibleDialogDismissed();
            Modifier fullMod = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            Object menuSemantics = composer.rememberedValue();
            if (menuSemantics == Composer.Companion.getEmpty()) {
                Function1 cb = receiver -> {
                    SemanticsPropertiesKt.setContentDescription(
                            (SemanticsPropertyReceiver) receiver,
                            "Main menu screen"
                    );
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                menuSemantics = cb;
            }
            Modifier rootMod = ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(
                    fullMod,
                    false,
                    (Function1) menuSemantics,
                    1,
                    null
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, rootMod);
            int reorderedDirty = 805306368
                    | 14 & dirty
                    | 112 & dirty
                    | 896 & dirty >> 6
                    | 7168 & dirty << 3
                    | 57344 & dirty >> 3
                    | 458752 & dirty >> 3
                    | 3670016 & dirty >> 3
                    | 29360128 & dirty << 12
                    | 234881024 & dirty;
            renderSection(
                    onSingleplayer,
                    onMultiplayer,
                    onRealms,
                    onSettings,
                    onAccessibility,
                    onLanguage,
                    onMods,
                    onQuit,
                    onProxies,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    composer,
                    reorderedDirty,
                    0
            );
            CustomBackgroundSettingsUi.renderSection(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), composer, 6, 0);
            AnimatedVisibilityKt.AnimatedVisibility(
                    showIncompatibleWarning,
                    null,
                    EnterTransition.Companion.getNone(),
                    ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2),
                    null,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            598390341,
                            true,
                            (Function3) (scope, innerComposer, innerChanged) -> MainMenuIncompatibleDialogUi.renderAnimatedOverlay(
                                    onQuit,
                                    (AnimatedVisibilityScope) scope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    199680,
                    18
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Function0 capturedProxies = onProxies;
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderSectionPrimary(
                        onSingleplayer,
                        onMultiplayer,
                        onSettings,
                        onQuit,
                        onRealms,
                        onAccessibility,
                        onLanguage,
                        onMods,
                        capturedProxies,
                        capturedMod,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class NamedEntry implements Function3 {
        public final String text;
        public final float factor;

        public NamedEntry(String text, float factor) {
            this.text = text;
            this.factor = factor;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public final void renderSection(long tintColor, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty = changed | (composer.changed(tintColor) ? 4 : 2);
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                Painter painter = ComposeImageResources.rememberIconPainter(this.text, composer, 0);
                ColorFilter colorFilter = ComposeGraphicsReflectBridge.ColorFilter$Companion_tint_xETnrds$default(
                        ColorFilter.Companion,
                        tintColor,
                        0,
                        2,
                        null
                );
                ImageKt.Image(
                        painter,
                        null,
                        ComposeLayout.size(Modifier.Companion, this.factor),
                        null,
                        null,
                        0.0F,
                        colorFilter,
                        composer,
                        48 | Painter.$stable,
                        56
                );
            } else {
                composer.skipToGroupEnd();
            }
        }

        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public Object invoke(Object colorBox, Object composer, Object changed) {
            this.renderSection(
                    ComposeGraphics.colorUnbox((Color) colorBox),
                    (Composer) composer,
                    ((Number) changed).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryNamedEntry implements Function3 {
        public final String text;

        public PrimaryNamedEntry(String text) {
            this.text = text;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public final void renderSection(long textColor, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty = changed | (composer.changed(textColor) ? 4 : 2);
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        this.text,
                        ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(16.0F), 0.0F, 2),
                        textColor,
                        null,
                        TextUnitKt.getSp(16),
                        null,
                        null,
                        null,
                        0L,
                        null,
                        null,
                        TextUnitKt.getSp(20),
                        0,
                        false,
                        0,
                        0,
                        null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        composer,
                        24624 | 896 & dirty << 6,
                        48,
                        129000
                );
            } else {
                composer.skipToGroupEnd();
            }
        }

        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public Object invoke(Object colorBox, Object composer, Object changed) {
            this.renderSection(
                    ComposeGraphics.colorUnbox((Color) colorBox),
                    (Composer) composer,
                    ((Number) changed).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object payload;
        public Object primaryPayload;
        public Object secondaryPayload;
        public Object alternatePayload;
        public Object fallbackPayload;
        public Object extendedPayload;
        public Object internalPayload;
        public Object directPayload;
        public Object cachedPayload;
        public int label;
        public Object receiver;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                Object stepResult;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        if (MainMenuOverlayUi.resolveItemsPrimary() != null) {
                            return Unit.INSTANCE;
                        }
                        HttpClient client = NebulaRuntime.getHTTP_CLIENT();
                        String endpoint = "https://api.nebulaclient.net/client/unsupported";
                        HttpRequestBuilder reqBuilder = new HttpRequestBuilder();
                        HttpRequestKt.url(reqBuilder, endpoint);
                        reqBuilder.setMethod(HttpMethod.Get);
                        HttpStatement statement = new HttpStatement(reqBuilder, client);
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.payload = SpillingKt.nullOutSpilledVariable(scope);
                        this.primaryPayload = SpillingKt.nullOutSpilledVariable(client);
                        this.secondaryPayload = SpillingKt.nullOutSpilledVariable(endpoint);
                        this.alternatePayload = SpillingKt.nullOutSpilledVariable(this);
                        this.fallbackPayload = SpillingKt.nullOutSpilledVariable(client);
                        this.extendedPayload = SpillingKt.nullOutSpilledVariable(client);
                        this.internalPayload = SpillingKt.nullOutSpilledVariable(reqBuilder);
                        this.directPayload = SpillingKt.nullOutSpilledVariable(client);
                        this.cachedPayload = SpillingKt.nullOutSpilledVariable(reqBuilder);
                        this.label = 1;
                        Object responseObj = statement.execute(this);
                        if (responseObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        stepResult = decodeUnsupportedModsBody((HttpResponse) responseObj, scope, coroutineSuspended);
                        if (stepResult == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> {
                        ResultKt.throwOnFailure(obj);
                        stepResult = decodeUnsupportedModsBody((HttpResponse) obj, scope, coroutineSuspended);
                        if (stepResult == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 2 -> {
                        ResultKt.throwOnFailure(obj);
                        stepResult = obj;
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (stepResult == null) {
                    throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.List<kotlin.String>");
                }
                MainMenuOverlayUi.processItems(MainMenuIncompatibleDialogUi.resolveMatchingModNames((List<?>) stepResult));
            } catch (Exception ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to fetch unsupported mods list", ex);
                MainMenuOverlayUi.processItems(CollectionsKt.emptyList());
            }
            return Unit.INSTANCE;
        }

        private Object decodeUnsupportedModsBody(
                HttpResponse response,
                CoroutineScope scope,
                Object coroutineSuspended
        ) {
            HttpClientCall call = response.getCall();
            TypeInfo typeInfo = MainMenuIncompatibleDialogUi.createStringListTypeInfo();
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.payload = SpillingKt.nullOutSpilledVariable(this.payload);
            this.primaryPayload = SpillingKt.nullOutSpilledVariable(response);
            this.secondaryPayload = SpillingKt.nullOutSpilledVariable(this);
            this.alternatePayload = null;
            this.fallbackPayload = null;
            this.extendedPayload = null;
            this.internalPayload = null;
            this.directPayload = null;
            this.cachedPayload = null;
            this.label = 2;
            Object bodyObj = call.bodyNullable(typeInfo, this);
            return bodyObj == coroutineSuspended ? coroutineSuspended : bodyObj;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            AsyncTask task = new AsyncTask(continuation);
            task.receiver = value;
            return task;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
        }
    }

    public static final class TitleScreenMetrics {
        public static final TitleScreenMetrics INSTANCE = new TitleScreenMetrics();
        public static final float BUTTON_HEIGHT = ComposeUnits.dp(40.0F);
        public static final float COLUMN_WIDTH = ComposeUnits.dp(400.0F);
        public static final float ICON_BUTTON_SIZE = ComposeUnits.dp(40.0F);
        public static final float ICON_SIZE = ComposeUnits.dp(24.0F);
        public static final float BUTTON_SPACING = ComposeUnits.dp(4.0F);
        public static final float SECTION_SPACING = ComposeUnits.dp(40.0F);
        public static final float ACTION_ROW_SPACING = ComposeUnits.dp(12.0F);
        public static final float GROUP_GAP_HEIGHT = ComposeUnits.dp(12.0F);

        public final float getBUTTON_HEIGHT() {
            return BUTTON_HEIGHT;
        }

        public final float getCOLUMN_WIDTH() {
            return COLUMN_WIDTH;
        }

        public final float getICON_BUTTON_SIZE() {
            return ICON_BUTTON_SIZE;
        }

        public final float getICON_SIZE() {
            return ICON_SIZE;
        }

        public final float getBUTTON_SPACING() {
            return BUTTON_SPACING;
        }

        public final float getSECTION_SPACING() {
            return SECTION_SPACING;
        }

        public final float getACTION_ROW_SPACING() {
            return ACTION_ROW_SPACING;
        }

        public final float getGROUP_GAP_HEIGHT() {
            return GROUP_GAP_HEIGHT;
        }
    }
}
