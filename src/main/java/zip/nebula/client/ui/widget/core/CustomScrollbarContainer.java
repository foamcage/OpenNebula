package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.input.ChipItem;
public final class CustomScrollbarContainer {

    public static final Unit renderContent(List list, String str, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(list, str, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSection(List list, String str, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-2012058625);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            byte sizeDp = 36;
            byte sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp = 24;
            sizeDp2 = 0;
            Modifier modifier3 = ScrollFadeModifiers.applySmoothWheelScroll(ScrollFadeModifiers.applyEdgeScrollFade(modifier2, lazyListState, ComposeUnits.dp((float) sizeDp), composer2, 384), lazyListState, composer2, 0);
            sizeDp2 = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            modifier2 = modifier3;
            LazyListState lazyListState2 = lazyListState;
            Object obj = null;
            boolean flag = false;
            Horizontal horizontal = horizontalOrVertical;
            Vertical vertical = centerVertically;
            Object item = null;
            boolean matched = false;
            Object item2 = null;
            Object item3 = null;
            boolean matched2 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | (index & 112) == 32 | (index & 896) == 256;
            Object cachedValue = composer2.rememberedValue();
            Object item4;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                Object item5 = null;
                Object item6 = null;
                boolean matched3 = false;
                Object item7 = null;
                Horizontal horizontal2 = horizontal;
                boolean matched4 = false;
                Object item8 = null;
                Function1 callback2 = lazyListScope -> CustomScrollbarContainer.resolveItems(list, str, callback, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier2 = modifier3;
                lazyListState2 = lazyListState;
                obj = item8;
                flag = matched4;
                horizontal = horizontal2;
                vertical = centerVertically;
                item = item7;
                matched = matched3;
                item2 = item6;
                item3 = item5;
                composer2.updateRememberedValue(callback2);
                item4 = callback2;
            }
            LazyDslKt.LazyRow(modifier2, lazyListState2, (PaddingValues) obj, flag, horizontal, vertical, (FlingBehavior) item, matched, (OverscrollEffect) item2, (LazyLayoutCacheWindow) item3, (Function1) item4, composer2, 221184, 0, 972);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScrollbarContainer.renderContent(list, str, callback, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void renderSectionAlt(String str, boolean flag, Function0 action, Modifier modifier, Composer composer, int idx, int defaultFlags) {
        renderSectionPrimary(str, flag, action, modifier, composer, idx, defaultFlags);
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveItems(List list, String str, Function1 callback, LazyListScope lazyListScope) {
        Function1 callback2 = chipItem -> CustomScrollbarContainer.resolveTarget((ChipItem) chipItem);
        Function1 callback3 = CustomScrollbarContainer.Holder.INSTANCE;
        lazyListScope.items(list.size(), callback2 != null ? new CustomScrollbarContainer.SecondaryActionEntry(callback2, list) : null, new CustomScrollbarContainer.PrimaryActionEntry(callback3, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new CustomScrollbarContainer.AndroidxCompose(list, str, callback)))));
        return Unit.INSTANCE;
    }

    public static final Object resolveTarget(ChipItem chipItem) {
        return chipItem.getId();
    }

    private static final void renderSectionPrimary(String str, boolean flag, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(293938805);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag) {
                composer2.startReplaceGroup(-992637784);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.15F);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(-992635704);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-992633784);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-992629054);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(-992627424);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(-992626014);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color6;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            byte sizeDp = 8;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestamp(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 12;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            byte sizeDp3 = 5;
            obj = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp3));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            TextStyle textStyle = flag ? NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE() : NebulaTypography.INSTANCE.getBODY_STYLE();
            long val3 = resolveTimestampPrimary(state3);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScrollbarContainer.renderContentAlt(str, flag, action, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentAlt(String str, boolean flag, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSectionPrimary(str, flag, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final class ActionEntry implements Function0 {

        public final Function1 transformCallback;

        public final ChipItem clientClass;

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }

        public ActionEntry(Function1 transformCallback2, ChipItem clientClass2) {
            this.transformCallback = transformCallback2;
            this.clientClass = clientClass2;
        }

        public final void processTarget() {
            this.transformCallback.invoke(this.clientClass.getId());
        }
    }

    public static final class Holder implements Function1 {

        public static final CustomScrollbarContainer.Holder INSTANCE = new CustomScrollbarContainer.Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }
    }

    public static final class SecondaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public SecondaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final String text;

        public final Function1 transformCallback;

        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                ChipItem chipItem = (ChipItem) obj;
                composer.startReplaceGroup(2014165584);
                String label = chipItem.getLabel();
                boolean flag = Objects.equals(chipItem.getId(), this.text);
                boolean matched = composer.changed(this.transformCallback) | ((index2 & 112 ^ 48) > 32 && composer.changed(chipItem) || (index2 & 48) == 32);
                Object remembered = ComposeStateUtils.remember(composer, matched, () -> new CustomScrollbarContainer.ActionEntry(this.transformCallback, chipItem));
                CustomScrollbarContainer.renderSectionAlt(label, flag, (Function0) remembered, null, composer, 0, 8);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }

        public AndroidxCompose(List items2, String text2, Function1 transformCallback2) {
            this.items = items2;
            this.text = text2;
            this.transformCallback = transformCallback2;
        }
    }
}
