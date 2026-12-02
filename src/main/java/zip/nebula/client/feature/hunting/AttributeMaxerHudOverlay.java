package zip.nebula.client.feature.hunting;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class AttributeMaxerHudOverlay {

    private static final long ACCENT_COLOR = ColorKt.Color(0xFFC792EAL);

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderAttributeMaxer(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1660194465);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            AttributeMaxerFeature feature = AttributeMaxerFeature.INSTANCE;
            AttributeMaxerFeature.ShardItem shardItem = feature.getShardItem();
            int remainingCount = feature.getActiveItems().size() + (shardItem != null ? 1 : 0);
            int foundCount = feature.getItems().size();
            String statusText = feature.getText();
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> content =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    -380093952,
                    true,
                    (Function3) (columnScope, composer, number) -> renderAttributeMaxer(
                        remainingCount,
                        foundCount,
                        shardItem,
                        (ColumnScope) columnScope,
                        (Composer) composer,
                        ((Number) number).intValue()
                    ),
                    composer2,
                    54
                );
            MacroHudComponents.renderSection(
                "Attribute Maxer",
                "diamond_sword.png",
                null,
                statusText,
                ACCENT_COLOR,
                null,
                null,
                0.0F,
                true,
                false,
                content,
                composer2,
                100687926,
                6,
                740
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderAttributeMaxer(
                    idx,
                    (Composer) composer,
                    ((Number) number).intValue()
                )
            );
        }
    }

    public static final int resolveMaxerHud(int idx) {
        return idx;
    }

    public static final int resolveMaxerHudNow(int idx) {
        return -idx;
    }

    public static final ContentTransform resolveContentTransform(
        AnimatedContentTransitionScope animatedContentTransitionScope
    ) {
        return AnimatedContentKt.togetherWith(
            ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                null,
                (Function1) number -> resolveMaxerHud(KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
            ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(
                null,
                (Function1) number -> resolveMaxerHudNow(KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAttributeMaxer(
        AttributeMaxerFeature.ShardItem shardItem,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String targetName = shardItem != null ? shardItem.getName() : null;
            Object cachedValue = composer.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                Function1 callback = scope -> resolveContentTransform((AnimatedContentTransitionScope) scope);
                composer.updateRememberedValue(callback);
                cachedValue = callback;
            }
            AnimatedContentKt.AnimatedContent(
                targetName,
                (Modifier) null,
                (Function1) cachedValue,
                null,
                "TargetText",
                null,
                TargetTextContent.INSTANCE.getComposableContent(),
                composer,
                1597824,
                42
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAttributeMaxer(
        int remainingCount,
        int foundCount,
        AttributeMaxerFeature.ShardItem shardItem,
        ColumnScope columnScope2,
        Composer composer2,
        int changed
    ) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(
                "Shards Left",
                String.format("%,d", remainingCount),
                0L,
                composer2,
                6,
                4
            );
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> targetContent =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    599308290,
                    true,
                    (Function3) (columnScope, composer, number) -> renderAttributeMaxer(
                        shardItem,
                        (ColumnScope) columnScope,
                        (Composer) composer,
                        ((Number) number).intValue()
                    ),
                    composer2,
                    54
                );
            MacroHudComponents.renderSectionSecondary("Current Target", targetContent, composer2, 54);
            String amountValue = formatNullableStat(shardItem != null ? shardItem.getAmount() : null);
            String priceValue = formatNullableStat(shardItem != null ? shardItem.getPrice() : null);
            List<HudStat> leftColumn = CollectionsKt.listOf(
                new HudStat("Found", String.format("%,d", foundCount)),
                new HudStat("Amount", amountValue, (Color) null, false, (String) null, 28, (DefaultConstructorMarker) null)
            );
            List<HudStat> rightColumn = CollectionsKt.listOf(
                MacroHudComponents.createSessionTime(AttributeMaxerFeature.INSTANCE.getSessionStats()),
                new HudStat("Price", priceValue, (Color) null, false, (String) null, 28, (DefaultConstructorMarker) null)
            );
            MacroHudComponents.renderSectionExtra(
                leftColumn,
                rightColumn,
                composer2,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static String formatNullableStat(Integer value) {
        return value != null ? String.format("%,d", value.intValue()) : "N/A";
    }

    public static final Unit renderAttributeMaxer(int idx, Composer composer, int changed) {
        renderAttributeMaxer(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class TargetTextContent {

        public static final TargetTextContent INSTANCE = new TargetTextContent();
        public static Function4 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1575915732,
            false,
            (Function4) (animatedContentScope, str, composer, number) -> renderTextContent(
                (AnimatedContentScope) animatedContentScope,
                (String) str,
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function4 getComposableContent() {
            return composableContent;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderTextContent(
            AnimatedContentScope animatedContentScope,
            String str,
            Composer composer,
            int idx
        ) {
            int dirty = idx;
            if ((idx & 48) == 0) {
                dirty = idx | (composer.changed(str) ? 32 : 16);
            }
            if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
                String label = str != null ? str : "None";
                TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long fontSize = TextUnitKt.getSp(12);
                long textColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    null,
                    textColor,
                    null,
                    fontSize,
                    null,
                    null,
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
                    bodyMediumStyle,
                    composer,
                    24576,
                    0,
                    131050
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
