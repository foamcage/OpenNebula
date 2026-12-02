package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.settings.module.ConfigShareDialogSections;
import zip.nebula.client.ui.screen.settings.module.ConfigShareEntryComponents;
import zip.nebula.client.ui.screen.settings.module.ConfigShareModalBody;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ConfigShareDialog {

    public static final long timestamp = ColorKt.Color(0xFFF59E0BL);
    public static final RoundedCornerShape roundedCornerShape =
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final RoundedCornerShape secondaryRoundedCornerShape =
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));

    private ConfigShareDialog() {
    }

    public static final long getTimestamp() {
        return timestamp;
    }

    @Composable
    @ComposableInferredTarget(
            scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable]]"
    )
    public static final void renderPanel(
            String str2, String str3, List list, Map map, String str4, String str5, boolean flag, String str6,
            Function0 action, Function0 action2, boolean flag2, Function2 block, boolean flag3, String str7,
            String str8, String str9, String str10, String str11, Function1 callback, Function3 content,
            Function2 block2, Function5 function5, Composer composer2, int idx, int offset, int changed,
            int defaultFlags
    ) {
        ConfigShareModalBody.renderPanel(
                str2, str3, list, map, str4, str5, flag, str6, action, action2, flag2, block, flag3, str7, str8,
                str9, str10, str11, callback, content, block2, function5, composer2, idx, offset, changed, defaultFlags
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(
            String str, String str2, boolean flag, Function1 callback, Composer composer2, int idx
    ) {
        ConfigShareDialogSections.renderToggleRow(str, str2, flag, callback, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelExtra(
            boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx
    ) {
        ConfigShareDialogSections.renderSelectAllChip(flag, flag2, flag3, action, composer2, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderPanelEntry(
            SharingEntry sharingEntry, boolean flag, Function0 action, Function5 function5, Composer composer2, int idx
    ) {
        ConfigShareEntryComponents.renderEntryRow(sharingEntry, flag, action, function5, composer2, idx);
    }

    public static final byte[] saveData(byte[] byteVals) {
        return ConfigShareEntryComponents.compressGzip(byteVals);
    }

    public static final byte[] resolveFailedRequirement(byte[] byteVals, int idx) {
        return ConfigShareEntryComponents.decompressGzipBounded(byteVals, idx);
    }

    public static byte[] applyWithDefaults(byte[] byteVals, int idx, int index, Object obj) {
        int maxBytes = (index & 2) != 0 ? Integer.MAX_VALUE : idx;
        return resolveFailedRequirement(byteVals, maxBytes);
    }

    private static List resolveItems(State state) {
        return (List) state.getValue();
    }

    public static final List resolveItems(boolean flag, List list, MutableState state) {
        String query = StringsKt.trim((String) state.getValue()).toString();
        if (!flag || query.isEmpty()) {
            return list;
        }
        List filtered = new ArrayList();
        for (Object item : list) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (StringsKt.contains(sharingEntry.getKey(), query, true)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public static final Unit resolveAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAnimatable(
            Animatable animatable, boolean flag, GraphicsLayerScope graphicsLayerScope
    ) {
        float progress = KotlinReflectBridge.unboxFloat(animatable.getValue());
        float scale = 0.97F + 0.03F * progress;
        graphicsLayerScope.setScaleX(scale);
        graphicsLayerScope.setScaleY(scale);
        if (!flag) {
            graphicsLayerScope.setAlpha(progress);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveShareDialog() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        state.setValue(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntries(Map map, State state) {
        ConfigShareEntryComponents.toggleEntriesSelection(map, resolveItems(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(Function2 block, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            block.invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntries(Map map, State state, Function1 callback, String str, boolean flag) {
        List matchingGroup = new ArrayList();
        for (Object item : resolveItems(state)) {
            SharingEntry sharingEntry = (SharingEntry) item;
            String itemGroup = callback != null ? (String) callback.invoke(sharingEntry) : null;
            if (Objects.equals(itemGroup, str)) {
                matchingGroup.add(item);
            }
        }
        ConfigShareEntryComponents.toggleEntriesSelection(map, matchingGroup);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
            List list, Map map, State state, Function1 callback, String str,
            RowScope rowScope, Composer composer, int idx
    ) {
        return ConfigShareEntryComponents.renderGroupHeaderActions(
                list, map, state, callback, str, rowScope, composer, idx
        );
    }

    public static final Unit registerEntries(Map map, SharingEntry sharingEntry) {
        map.put(sharingEntry.getKey(), !Objects.equals(map.get(sharingEntry.getKey()), true));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
            List list, Map map, Function5 function5, ColumnScope columnScope, Composer composer, int idx
    ) {
        return ConfigShareEntryComponents.renderGroupEntriesColumn(list, map, function5, columnScope, composer, idx);
    }

    public static final Unit resolveCallback(Function0 action, Function0 action2) {
        action.invoke();
        action2.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(
            String str, String str2, List list, Map map, String str3, String str4, boolean flag, String str5,
            Function0 action, Function0 action2, boolean flag2, Function2 block, boolean flag3, String str6,
            String str7, String str8, String str9, String str10, Function1 callback, Function3 content,
            Function2 block2, Function5 function5, int idx, int index, int offset, int step, Composer composer,
            int changed
    ) {
        renderPanel(
                str, str2, list, map, str3, str4, flag, str5, action, action2, flag2, block, flag3, str6, str7,
                str8, str9, str10, callback, content, block2, function5, composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index),
                RecomposeScopeImplKt.updateChangedFlags(offset), step
        );
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(boolean flag, Function1 callback, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaUiPrimitives.renderSection(flag, callback, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(
            String str, String str2, boolean flag, Function1 callback, int idx, Composer composer, int changed
    ) {
        renderPanel(str, str2, flag, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(
            String str, String str2, String str3, Function0 action, int idx, Composer composer, int changed
    ) {
        ConfigShareDialogSections.renderDialogHeader(
                str, str2, str3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(
            boolean flag, boolean flag2, boolean flag3, Function0 action, int idx, Composer composer, int changed
    ) {
        renderPanelExtra(flag, flag2, flag3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelItem(
            String str, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        ConfigShareDialogSections.renderWarningBanner(
                str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(
            String str, Function3 content, Function3 content2, int idx, int index, Composer composer, int changed
    ) {
        ConfigShareEntryComponents.renderGroupCard(
                str, content, content2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(
            SharingEntry sharingEntry, boolean flag, Function0 action, Function5 function5,
            int idx, Composer composer, int changed
    ) {
        renderPanelEntry(
                sharingEntry, flag, action, function5, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;

        public AsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec animationSpec =
                            ComposeInteraction.tween(180, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    this.label = 1;
                    Object animated = ComposeInteraction.animateTo(
                            this.animatable, Float.valueOf(1.0F), animationSpec, null, null, 12, this
                    );
                    if (animated == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class RowContentHolder {
        public static final RowContentHolder INSTANCE = new RowContentHolder();
        public static Function5 composableContent = ComposableLambdaKt.composableLambdaInstance(
                1336246361, false,
                (Function5) (rowScope, sharingEntry, boolVal, composer, number) -> renderContent(
                        (RowScope) rowScope, (SharingEntry) sharingEntry,
                        ((Boolean) boolVal).booleanValue(), (Composer) composer, ((Number) number).intValue()
                )
        );

        public final Function5 getComposableContent() {
            return composableContent;
        }

        @Composable
        public static final Unit renderContent(
                RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx
        ) {
            if (!composer.shouldExecute((idx & 1025) != 1024, idx & 1)) {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
