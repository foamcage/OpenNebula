package zip.nebula.client.ui.hud.core;

import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class MacroHudSectionComponents {

    private MacroHudSectionComponents() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderHudCardFrame(
        String title,
        String iconPath,
        Painter painter,
        String subtitle,
        long accentColor,
        Function0 progressProvider,
        String badgeText,
        float cardWidth,
        boolean showTopProfit,
        boolean showBanwaveWarning,
        Function3 content,
        Composer composer,
        int idx,
        int changed,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(29296291);
        int index = idx;
        int index2 = changed;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(iconPath) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= dirtyFlag(composer2, idx, 512, painter, 256, 128);
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(subtitle) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= (defaultFlags & 16) == 0 && composer2.changed(accentColor) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(progressProvider) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(badgeText) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(cardWidth) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changed(showTopProfit) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((idx & 805306368) == 0) {
            index |= composer2.changed(showBanwaveWarning) ? 536870912 : 268435456;
        }
        if ((changed & 6) == 0) {
            index2 = changed | (composer2.changedInstance(content) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 3) != 2, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 16) != 0) {
                    index &= -57345;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    painter = null;
                }
                if ((defaultFlags & 8) != 0) {
                    subtitle = null;
                }
                if ((defaultFlags & 16) != 0) {
                    accentColor = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.COMPOSITION_LOCAL));
                    index &= -57345;
                }
                if ((defaultFlags & 32) != 0) {
                    progressProvider = null;
                }
                if ((defaultFlags & 64) != 0) {
                    badgeText = null;
                }
                if ((defaultFlags & 128) != 0) {
                    cardWidth = MacroHudComponents.FACTOR;
                }
                if ((defaultFlags & 256) != 0) {
                    showTopProfit = false;
                }
                if ((defaultFlags & 512) != 0) {
                    showBanwaveWarning = true;
                }
            }
            composer2.endDefaults();
            final float capWidth = cardWidth;
            final boolean capWarning = showBanwaveWarning;
            final Painter capPainter = painter;
            final String capSubtitle = subtitle;
            final Function0 capProgress = progressProvider;
            final String capBadge = badgeText;
            final boolean capProfit = showTopProfit;
            CompositionLocalKt.CompositionLocalProvider(
                MacroHudComponents.COMPOSITION_LOCAL.provides(ComposeGraphics.colorBox(accentColor)),
                (Function2) ComposableLambdaKt.rememberComposableLambda(
                    1318599139,
                    true,
                    (Function2) (innerComposer, innerChanged) -> MacroHudComponents.renderContent(
                        capWidth, capWarning, title, capPainter, iconPath, capSubtitle,
                        capProgress, capBadge, content, capProfit,
                        (Composer) innerComposer, KotlinReflectBridge.unboxInt(innerChanged)
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | ProvidedValue.$stable
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Painter capPainter2 = painter;
            final String capSubtitle2 = subtitle;
            final long capAccent = accentColor;
            final Function0 capProgress2 = progressProvider;
            final String capBadge2 = badgeText;
            final float capWidth2 = cardWidth;
            final boolean capProfit2 = showTopProfit;
            final boolean capWarning2 = showBanwaveWarning;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                title, iconPath, capPainter2, capSubtitle2, capAccent, capProgress2, capBadge2,
                capWidth2, capProfit2, capWarning2, content, idx, changed, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit renderResizeWrapper(
        float cardWidth,
        boolean showWarning,
        String title,
        Painter painter,
        String iconPath,
        String subtitle,
        Function0 progressProvider,
        String badgeText,
        Function3 content,
        boolean showTopProfit,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -260212357,
                    true,
                    (Function3) (boxScope, innerComposer, innerChanged) -> MacroHudComponents.renderContent(
                        cardWidth, showWarning, title, painter, iconPath, subtitle,
                        progressProvider, badgeText, content, showTopProfit,
                        (BoxScope) boxScope, (Composer) innerComposer, KotlinReflectBridge.unboxInt(innerChanged)
                    ),
                    composer,
                    54
                ),
                composer,
                384,
                3
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderCardOuterColumn(
        float cardWidth,
        boolean showWarning,
        String title,
        Painter painter,
        String iconPath,
        String subtitle,
        Function0 progressProvider,
        String badgeText,
        Function3 content,
        boolean showTopProfit,
        BoxScope boxScope2,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            byte mask = 48;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, Alignment.Companion.getStart(), composer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
            MacroHudComponents.renderSection(
                ComposeLayout.width(Modifier.Companion, cardWidth),
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(
                    -1255466203,
                    true,
                    (Function3) (boxScope, innerComposer, innerChanged) -> MacroHudComponents.renderContent(
                        title, painter, iconPath, subtitle, progressProvider, badgeText, content, showTopProfit,
                        (BoxScope) boxScope, (Composer) innerComposer, KotlinReflectBridge.unboxInt(innerChanged)
                    ),
                    composer,
                    54
                ),
                composer,
                3072,
                6
            );
            if (showWarning) {
                composer.startReplaceGroup(-837641368);
                renderMacroWarningBanner(cardWidth, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-197056527);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderCardInnerBody(
        String title,
        Painter painter,
        String iconPath,
        String subtitle,
        Function0 progressProvider,
        String badgeText,
        Function3 content,
        boolean showTopProfit,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier padMod = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(12.0F));
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            byte mask = 54;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, Alignment.Companion.getStart(), composer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, padMod);
            int scopeFlags = 6 | 112 & mask >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Painter resolvedPainter;
            if (painter == null) {
                composer.startReplaceGroup(-1926473311);
                if (iconPath == null) {
                    composer.startReplaceGroup(-1926473312);
                    composer.endReplaceGroup();
                    resolvedPainter = null;
                } else {
                    composer.startReplaceGroup(-1926473311);
                    resolvedPainter = ComposeImageResources.rememberImagePainter(
                        iconPath,
                        ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion),
                        composer,
                        0,
                        0
                    );
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1461875702);
                composer.endReplaceGroup();
                resolvedPainter = painter;
            }
            renderCardHeader(title, resolvedPainter, subtitle, progressProvider, badgeText, composer, Painter.$stable << 3);
            content.invoke(columnScope, composer, 14 & scopeFlags);
            if (showTopProfit) {
                composer.startReplaceGroup(1461881217);
                TopProfitItemsWidget.renderSection(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1926305229);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderFrostedPanel(
        Modifier modifier, float cornerRadius, float bgAlpha, Function3 content, Composer composer, int idx, int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(631515798);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(cornerRadius) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(bgAlpha) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(content) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 2) != 0) {
                cornerRadius = ComposeUnits.dp(10.0F);
            }
            if ((defaultFlags & 4) != 0) {
                bgAlpha = 0.55F;
            }
            BlurContainers.frostedPanel(
                ComposeGraphics.border(
                    modifier,
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.hudBorder(composer2, 6),
                    ComposeGraphics.roundedCornerShape(cornerRadius)
                ),
                cornerRadius,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), bgAlpha),
                20.0F,
                null,
                content,
                composer2,
                3072 | 112 & index | 458752 & index << 6,
                16
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final float capRadius = cornerRadius;
            final float capAlpha = bgAlpha;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                capMod, capRadius, capAlpha, content, idx, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderMacroWarningBanner(float cardWidth, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(1602219255);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(cardWidth) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((Boolean) composer2.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE())) {
                ScopeUpdateScope scope = composer2.endRestartGroup();
                if (scope != null) {
                    scope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentPrimary(
                        cardWidth, idx, (Composer) recomposer, ((Number) rechanged).intValue()
                    ));
                }
                return;
            }
            Pair pair = MacroLifecycleManager.INSTANCE.getPair();
            if (pair == null) {
                ScopeUpdateScope scope2 = composer2.endRestartGroup();
                if (scope2 != null) {
                    scope2.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentSecondary(
                        cardWidth, idx, (Composer) recomposer, ((Number) rechanged).intValue()
                    ));
                }
                return;
            }
            int windowHours = ((Number) pair.component1()).intValue();
            long elapsedMillis = KotlinReflectBridge.unboxLong(pair.component2());
            double ratio = (double) elapsedMillis
                / (double) KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(windowHours, DurationUnit.HOURS));
            if (ratio <= 0.3) {
                ScopeUpdateScope scope3 = composer2.endRestartGroup();
                if (scope3 != null) {
                    scope3.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentAlternate(
                        cardWidth, idx, (Composer) recomposer, ((Number) rechanged).intValue()
                    ));
                }
                return;
            }
            boolean severe = ratio > 0.4;
            long warnColor;
            if (severe) {
                composer2.startReplaceGroup(2134422077);
                warnColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2134422476);
                composer2.endReplaceGroup();
                warnColor = MacroHudComponents.PRIMARY_TIMESTAMP;
            }
            long totalMinutes = KotlinReflectBridge.Duration_getInWholeMinutes_impl(
                DurationKt.toDuration(elapsedMillis, DurationUnit.MILLISECONDS)
            );
            long mins = totalMinutes % 60L;
            long hours = totalMinutes / 60L;
            String prefix = "You macroed " + hours + "h " + mins + "m in the last " + windowHours + "h.";
            String message = severe
                ? prefix + " You may not pass staff checks, and this many hours will likely get you flagged in a banwave."
                : prefix + " Macroing much longer will likely get you flagged in a banwave.";
            Modifier bannerMod = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                    ComposeGraphics.background(
                        ComposeGraphics.background(
                            ComposeLayout.width(Modifier.Companion, cardWidth),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), 0.85F),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ComposeGraphics.colorWithAlpha(warnColor, 0.14F),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                    ),
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorWithAlpha(warnColor, 0.6F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeUnits.dp(10.0F),
                ComposeUnits.dp(8.0F)
            );
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, bannerMod);
            Painter alertPainter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                alertPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(24.0F)),
                warnColor, composer2, 432 | Painter.$stable, 0
            );
            TextStyle style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                message, null, warnColor, null, TextUnitKt.getSp(11), null, null, null, 0L, null, null,
                TextUnitKt.getSp(14), 0, false, 0, 0, null, style, composer2, 24576, 48, 129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope4 = composer2.endRestartGroup();
        if (scopeUpdateScope4 != null) {
            scopeUpdateScope4.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                cardWidth, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderCardHeader(
        String title,
        Painter painter,
        String subtitle,
        Function0 progressProvider,
        String badgeText,
        Composer composer,
        int idx
    ) {
        Composer composer2 = composer.startRestartGroup(827910260);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyFlag(composer2, idx, 64, painter, 32, 16);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(subtitle) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(progressProvider) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(badgeText) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            long accentColor = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.COMPOSITION_LOCAL));
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (painter != null) {
                composer2.startReplaceGroup(-1878585221);
                Modifier iconBoxMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(42.0F));
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, iconBoxMod);
                Function0 resolvedProgress;
                if (progressProvider == null) {
                    composer2.startReplaceGroup(884488781);
                    Object cachedZero = composer2.rememberedValue();
                    if (cachedZero == Composer.Companion.getEmpty()) {
                        cachedZero = (Function0) MacroHudComponents::resolveFactor;
                        composer2.updateRememberedValue(cachedZero);
                    }
                    resolvedProgress = (Function0) cachedZero;
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(998362849);
                    composer2.endReplaceGroup();
                    resolvedProgress = progressProvider;
                }
                Modifier ringMod = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(2.0F)
                );
                ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_IyT6zlY(
                    resolvedProgress, ringMod, accentColor, ComposeUnits.dp(3.0F),
                    ThemeColors.INSTANCE.progressTrack(composer2, 6),
                    ComposeGraphics.strokeCapRound(), 0.0F, composer2, 3120, 64
                );
                ImageKt.Image(
                    painter,
                    null,
                    ClipKt.clip(
                        ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F)),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                    ),
                    null, null, 0.0F, null, composer2,
                    48 | Painter.$stable | 14 & index >> 3, 120
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1877938158);
                composer2.endReplaceGroup();
            }
            Modifier colMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
            MeasurePolicy titleRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, titleRowPolicy, Modifier.Companion);
            RowScope titleRowScope = RowScopeInstance.INSTANCE;
            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                title,
                titleRowScope.weight(Modifier.Companion, 1.0F, false),
                accentColor, null, TextUnitKt.getSp(14), null, null, null, 0L, null, null,
                TextUnitKt.getSp(16), ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                titleStyle, composer2, 24576 | 14 & index, 25008, 108520
            );
            if (badgeText != null) {
                composer2.startReplaceGroup(-800602166);
                MacroHudStatComponents.renderBadgeChip(badgeText, composer2, 14 & index >> 12);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(951155852);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (subtitle != null) {
                composer2.startReplaceGroup(-236549382);
                TextStyle subStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    subtitle, null, ThemeColors.INSTANCE.hudTextSecondary(composer2, 6), null,
                    TextUnitKt.getSp(11), null, null, null, 0L, null, null, TextUnitKt.getSp(13),
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null, subStyle,
                    composer2, 24576 | 14 & index >> 6, 25008, 108522
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-236214520);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentAlt(
                title, painter, subtitle, progressProvider, badgeText, idx,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
