package zip.nebula.client.feature.visuals.hud.scoreboard;

import androidx.compose.animation.CrossfadeKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import net.minecraft.network.chat.Component;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardFeature;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardView;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.MinecraftLine;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.TextInsets;
import zip.nebula.client.ui.hud.overlay.ScoreboardColorPalette;
import zip.nebula.client.ui.hud.overlay.ScoreboardLineElement;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;

public final class CustomScoreboardSections {
    private CustomScoreboardSections() {
    }

    public static int slotChangedFlag(Composer composer, Object value, boolean checkInstance, int trueBits, int falseBits) {
        boolean changed = checkInstance ? composer.changedInstance(value) : composer.changed(value);
        return changed ? trueBits : falseBits;
    }

    public static void renderDivider(Composer composer, int idx) {
        composer = composer.startRestartGroup(113508852);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            modifier = ComposeLayout.paddingHVDefault(modifier, 0.0F, ComposeUnits.dp(3.0F), 1);
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(modifier, ComposeUnits.dp(1.0F)),
                    ThemeColors.INSTANCE.hudBorder(composer, 6),
                    null,
                    2
                ),
                composer,
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContent(idx, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public static void renderHeader(
        Component titleComponent, CustomScoreboardView.ScoreboardRenderConfig config, Composer composer, int idx
    ) {
        composer = composer.startRestartGroup(2073020995);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changedInstance(titleComponent) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= slotChangedFlag(composer, config, (idx & 64) != 0, 32, 16);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            CustomScoreboardFeature.Style style = config.getContext();
            CustomScoreboardFeature.Direction direction = style.getDirection();
            if (style.getModePrimary() == CustomScoreboardFeature.ModePrimary.Nebula) {
                composer.startReplaceGroup(-691642725);
                Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                TextAlign textAlign = ComposeGraphics.textAlignBox(resolveTextAlignCode(direction));
                long fontSizeSp = TextUnitKt.getSp(style.getRatio() + 6.0F);
                long lineHeightSp = TextUnitKt.getSp((style.getRatio() + 6.0F) * 1.3F);
                Color[] colors = new Color[]{
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer, 6)),
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer, 6))
                };
                Brush brush = ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14);
                Shadow shadow = KotlinReflectBridge.newSynthetic(
                    Shadow.class,
                    "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    ThemeColors.INSTANCE.primary(composer, 6),
                    ComposeUnits.offsetZero(),
                    18.0F,
                    null
                );
                TextStyle titleStyle = ComposeTextUnitReflectBridge.TextStyle_copy_Ns73l9s$default(
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    brush, 0.0F, fontSizeSp, FontWeight.Companion.getSemiBold(),
                    null, null, null, null, 0L, null, null, null, 0L, null,
                    shadow, null, 0, 0, lineHeightSp, null, null, null, 0, 0, null, 33275890, null
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "nebula", modifier, 0L, null, 0L, null, null, null, 0L, null,
                    textAlign, 0L, 0, false, 0, 0, null, titleStyle, composer, 54, 0, 130044
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(34481198);
                List runs = style.getModePrimary() == CustomScoreboardFeature.ModePrimary.Custom
                    ? CustomScoreboardView.resolveCachedFormattedRuns(style.getLabel())
                    : MinecraftTextRenderer.parseComponent(titleComponent);
                renderAlignedRuns(runs, false, direction, config, true, composer, 24624 | (7168 & (dirty << 6)), 0);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContent(
                    titleComponent, config, idx, (Composer) c, ((Number) n).intValue()
                )
            );
        }
    }

    public static void renderAlignedRuns(
        List runs,
        boolean accent,
        CustomScoreboardFeature.Direction direction,
        CustomScoreboardView.ScoreboardRenderConfig config,
        boolean isTitle,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1956294834);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | slotChangedFlag(composer, runs, (idx & 8) != 0, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(accent) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changed(direction.ordinal()) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= slotChangedFlag(composer, config, (idx & 4096) != 0, 2048, 1024);
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(isTitle) ? 16384 : 8192;
        }

        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            if ((defaultFlags & 16) != 0) {
                isTitle = false;
            }
            int childFlags = (14 & dirty) | (112 & dirty) | (896 & (dirty >> 3)) | (7168 & (dirty >> 3));
            if (config.getContext().getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft) {
                composer.startReplaceGroup(1568338615);
                Modifier boxMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                MeasurePolicy policy = BoxKt.maybeCachedBoxMeasurePolicy(resolveBoxAlignment(direction), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, policy, boxMod);
                renderStyledRuns(runs, accent, config, isTitle, null, null, composer, childFlags, 48);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1568494793);
                Modifier fullWidth = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                TextAlign align = ComposeGraphics.textAlignBox(resolveTextAlignCode(direction));
                renderStyledRuns(runs, accent, config, isTitle, fullWidth, align, composer, 24576 | childFlags, 0);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            final boolean capturedTitle = isTitle;
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContent(
                    runs, accent, direction, config, capturedTitle, idx, defaultFlags, (Composer) c, ((Number) n).intValue()
                )
            );
        }
    }

    public static void renderLineItem(
        ScoreboardLineElement.Line line, CustomScoreboardView.ScoreboardRenderConfig config, Composer composer, int idx
    ) {
        composer = composer.startRestartGroup(1525361278);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changed(line) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= slotChangedFlag(composer, config, (idx & 64) != 0, 32, 16);
        }

        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if (line.getScore().isEmpty()) {
                composer.startReplaceGroup(1283943024);
                CustomScoreboardFeature.Direction alignment = line.getAlignment();
                if (alignment == null) {
                    alignment = config.getContext().getDirectionSecondary();
                }
                renderAlignedRuns(line.getName(), line.isAccent(), alignment, config, false, composer, 7168 & (dirty << 6), 16);
                composer.endReplaceGroup();
                ScopeUpdateScope earlyScope = composer.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope(
                        (Function2) (c, n) -> CustomScoreboardView.composeContentAlt(
                            line, config, idx, (Composer) c, ((Number) n).intValue()
                        )
                    );
                }
                return;
            }
            composer.startReplaceGroup(1284054500);
            composer.endReplaceGroup();

            Modifier rowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy policy = RowKt.rowMeasurePolicy(start, top, composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, policy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderStyledRuns(line.getName(), line.isAccent(), config, false, null, null, composer, 896 & (dirty << 3), 56);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            renderStyledRuns(line.getScore(), false, config, false, null, null, composer, 48 | (896 & (dirty << 3)), 56);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContentPrimary(
                    line, config, idx, (Composer) c, ((Number) n).intValue()
                )
            );
        }
    }

    public static void renderStyledRuns(
        List runs,
        boolean accent,
        CustomScoreboardView.ScoreboardRenderConfig config,
        boolean isTitle,
        Modifier modifier,
        TextAlign textAlign,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1707311531);
        int dirty = computeStyledRunsDirtyFlags(runs, accent, config, isTitle, modifier, textAlign, composer, idx, defaultFlags);

        if (composer.shouldExecute((dirty & 74899) != 74898, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                isTitle = false;
            }
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 32) != 0) {
                textAlign = null;
            }
            if (config.getContext().getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft) {
                composer.startReplaceGroup(1515351581);
                ScoreboardColorPalette palette = config.getScoreboardColorPalette();
                boolean shadowEnabled = config.getContext().isEnabledExtra();
                boolean lineChanged = isListDirty(composer, runs, dirty)
                    | ((dirty & 112) == 32)
                    | composer.changed(palette)
                    | composer.changed(shadowEnabled);
                Object cachedLine = composer.rememberedValue();
                MinecraftLine mcLine;
                if (!lineChanged && cachedLine != Composer.Companion.getEmpty()) {
                    mcLine = (MinecraftLine) cachedLine;
                } else {
                    mcLine = buildMinecraftLine(runs, accent, config, shadowEnabled);
                    composer.updateRememberedValue(mcLine);
                }
                MinecraftTextRenderer.renderMinecraftLine(
                    mcLine, config.getRatio(), modifier, composer, MinecraftLine.COUNT | (896 & (dirty >> 6)), 0
                );
                composer.endReplaceGroup();
                ScopeUpdateScope mcScope = composer.endRestartGroup();
                if (mcScope != null) {
                    final boolean capTitle = isTitle;
                    final Modifier capMod = modifier;
                    final TextAlign capAlign = textAlign;
                    mcScope.updateScope(
                        (Function2) (c, n) -> CustomScoreboardView.composeContentPrimaryAlt(
                            runs, accent, config, capTitle, capMod, capAlign, idx, defaultFlags, (Composer) c, ((Number) n).intValue()
                        )
                    );
                }
                return;
            }

            composer.startReplaceGroup(1515745591);
            composer.endReplaceGroup();
            float fontSize = isTitle ? config.getContext().getRatio() + 2.0F : config.getContext().getRatio();
            Density density = (Density) composer.consume(CompositionLocalsKt.getLocalDensity());
            ScoreboardColorPalette palette = config.getScoreboardColorPalette();
            boolean shadowEnabled = config.getContext().isEnabledExtra();
            float scaleRatio = config.getRatio();
            boolean rendererDirty = isListDirty(composer, runs, dirty)
                | ((dirty & 112) == 32)
                | composer.changed(palette)
                | composer.changed(shadowEnabled)
                | composer.changed(scaleRatio)
                | composer.changed(density);
            Object cachedRenderer = composer.rememberedValue();
            zip.nebula.client.ui.font.MinecraftTextRenderer textRenderer;
            if (!rendererDirty && cachedRenderer != Composer.Companion.getEmpty()) {
                textRenderer = (zip.nebula.client.ui.font.MinecraftTextRenderer) cachedRenderer;
            } else {
                textRenderer = new zip.nebula.client.ui.font.MinecraftTextRenderer(
                    runs,
                    scaleRatio,
                    density,
                    shadowEnabled,
                    (Function1) run -> CustomScoreboardView.computeCount(config, accent, (TextRun) run),
                    null
                );
                composer.updateRememberedValue(textRenderer);
            }

            boolean listDirty = isListDirty(composer, runs, dirty);
            Object cachedHasEffect = composer.rememberedValue();
            Boolean hasEffectBox;
            if (!listDirty && cachedHasEffect != Composer.Companion.getEmpty()) {
                hasEffectBox = (Boolean) cachedHasEffect;
            } else {
                hasEffectBox = Boolean.valueOf(hasAnyTextEffect(runs));
                composer.updateRememberedValue(hasEffectBox);
            }
            boolean hasEffect = hasEffectBox.booleanValue();
            long animClockMs;
            if (hasEffect) {
                composer.startReplaceGroup(48915676);
                animClockMs = rememberAnimationClockMs(composer);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1516408307);
                composer.endReplaceGroup();
                animClockMs = 0L;
            }

            boolean textDirty = composer.changed(textRenderer) | composer.changed(animClockMs);
            Object cachedAnnotated = composer.rememberedValue();
            AnnotatedString annotated;
            if (!textDirty && cachedAnnotated != Composer.Companion.getEmpty()) {
                annotated = (AnnotatedString) cachedAnnotated;
            } else {
                DynamicTextContext dynCtx = hasEffect ? new DynamicTextContext(animClockMs) : null;
                final zip.nebula.client.ui.font.MinecraftTextRenderer capRenderer = textRenderer;
                annotated = MinecraftTextRenderer.toAnnotatedString(
                    runs,
                    FontWeight.Companion.getSemiBold(),
                    (Function2) (run, idxObj) -> capRenderer.resolveLabelForTextRun((TextRun) run, KotlinReflectBridge.unboxInt(idxObj)),
                    new CustomScoreboardView.ConsumerCallback(config, accent, dynCtx)
                );
                composer.updateRememberedValue(annotated);
            }

            Map inlineContent = textRenderer.getLookupMap();
            FontWeight weight = isTitle ? FontWeight.Companion.getMedium() : null;
            TextStyle resolvedStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                config.getTextStyle(), 0L, TextUnitKt.getSp(fontSize), weight, null, null, null, null, 0L,
                null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(fontSize * 1.4F),
                null, null, null, 0, 0, null, 16646137, null
            );
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                annotated, modifier, 0L, null, 0L, null, null, null, 0L, null, textAlign,
                0L, 0, false, 1, 0, inlineContent, null, resolvedStyle, composer,
                112 & (dirty >> 9), 27648 | (14 & (dirty >> 15)), 171004
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            final boolean capTitle = isTitle;
            final Modifier capMod = modifier;
            final TextAlign capAlign = textAlign;
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContentAlt(
                    runs, accent, config, capTitle, capMod, capAlign, idx, defaultFlags, (Composer) c, ((Number) n).intValue()
                )
            );
        }
    }

    private static int computeStyledRunsDirtyFlags(
        List runs,
        boolean accent,
        CustomScoreboardView.ScoreboardRenderConfig config,
        boolean isTitle,
        Modifier modifier,
        TextAlign textAlign,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= slotChangedFlag(composer, runs, (idx & 8) != 0, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(accent) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= slotChangedFlag(composer, config, (idx & 512) != 0, 256, 128);
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changed(isTitle) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(modifier) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((idx & 196608) == 0) {
            dirty |= composer.changed(textAlign) ? 131072 : 65536;
        }
        return dirty;
    }

    private static boolean isListDirty(Composer composer, List runs, int dirty) {
        return (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changed(runs));
    }

    private static MinecraftLine buildMinecraftLine(
        List runs, boolean accent, CustomScoreboardView.ScoreboardRenderConfig config, boolean shadowEnabled
    ) {
        Collection coloredRuns = new ArrayList(CollectionsKt.collectionSizeOrDefault(runs, 10));
        ScoreboardColorPalette palette = config.getScoreboardColorPalette();
        for (Object item : runs) {
            TextRun run = (TextRun) item;
            coloredRuns.add(
                TextRun.copyWithDefaults(run, null, palette.resolveCountForTextRun(run, accent), false, false, false, false, null, 125, null)
            );
        }
        return new MinecraftLine((List) coloredRuns, shadowEnabled);
    }

    private static boolean hasAnyTextEffect(List runs) {
        if (runs.isEmpty()) {
            return false;
        }
        for (Object item : runs) {
            if (((TextRun) item).getEffect() != null) {
                return true;
            }
        }
        return false;
    }

    private static long rememberAnimationClockMs(Composer composer) {
        MutableLongState clockState = (MutableLongState) ComposeStateUtils.remember(
            composer, () -> SnapshotLongStateKt.mutableLongStateOf(System.currentTimeMillis())
        );
        Function2 clockTask = (Function2) ComposeStateUtils.remember(
            composer, () -> new CustomScoreboardView.MutableLongStateTask(clockState, null)
        );
        EffectsKt.LaunchedEffect(Unit.INSTANCE, clockTask, composer, 6);
        LongState readable = clockState;
        return readable.getLongValue();
    }

    public static Unit renderScoreboardBody(
        CustomScoreboardFeature.Style style,
        float outerPadDp,
        TextInsets headerInsets,
        TextInsets bodyInsets,
        TabListStateTracker.Sidebar sidebar,
        CustomScoreboardView.ScoreboardRenderConfig config,
        List elements,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier animMod = style.isEnabledAlt()
                ? ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
                    Modifier.Companion, ComposeInteraction.tween(200, 0, null, 6), null, 2, null
                )
                : Modifier.Companion;
            Modifier colMod = IntrinsicKt.width(
                ComposeLayout.widthIn(Modifier.Companion.then(animMod), ComposeUnits.dp(style.getRatioFallback()), 0.0F, 2),
                IntrinsicSize.Max
            );
            float topPad = coercePositiveDp(outerPadDp - headerInsets.getRatio());
            float bottomPad = coercePositiveDp(outerPadDp - bodyInsets.getRatioPrimary());
            colMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(colMod, outerPadDp, topPad, outerPadDp, bottomPad);

            MeasurePolicy outerPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerPolicy, colMod);
            renderHeader(sidebar.getTitle(), config, composer, 0);

            if (style.isEnabled()) {
                composer.startReplaceGroup(521133206);
                SpacerKt.Spacer(
                    ComposeLayout.height(Modifier.Companion, coercePositiveDp(outerPadDp - headerInsets.getRatioPrimary())),
                    composer, 0
                );
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
                        ThemeColors.INSTANCE.hudBorder(composer, 6),
                        null,
                        2
                    ),
                    composer, 0
                );
                SpacerKt.Spacer(
                    ComposeLayout.height(Modifier.Companion, coercePositiveDp(outerPadDp - bodyInsets.getRatio())),
                    composer, 0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(521434433);
                float combinedGap = ComposeUnits.dp(outerPadDp - headerInsets.getRatioPrimary()) - bodyInsets.getRatio();
                SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, coercePositiveDp(combinedGap)), composer, 0);
                composer.endReplaceGroup();
            }

            Modifier listColMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy listPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(style.getRatioPrimary())),
                Alignment.Companion.getStart(),
                composer,
                0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, listPolicy, listColMod);
            composer.startReplaceGroup(736857437);
            int rowIdx = 0;
            for (Object item : elements) {
                int currentIdx = rowIdx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                ScoreboardLineElement element = (ScoreboardLineElement) item;
                composer.startMovableGroup(-86990417, currentIdx);
                if (Objects.equals(element, ScoreboardLineElement.DividerEntry.INSTANCE)) {
                    composer.startReplaceGroup(-86987367);
                    renderDivider(composer, 0);
                    composer.endReplaceGroup();
                } else {
                    if (!(element instanceof ScoreboardLineElement.Line lineItem)) {
                        composer.startReplaceGroup(-86989172);
                        composer.endReplaceGroup();
                        throw new NoWhenBranchMatchedException();
                    }
                    composer.startReplaceGroup(-86984645);
                    if (style.isEnabledAlt()) {
                        composer.startReplaceGroup(1598461252);
                        CrossfadeKt.Crossfade(
                            lineItem,
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            ComposeInteraction.tween(150, 0, null, 6),
                            null,
                            (Function3) ComposableLambdaKt.rememberComposableLambda(
                                -1717335396,
                                true,
                                (Function3) (line, c, n) -> CustomScoreboardView.composeContent(
                                    config, (ScoreboardLineElement.Line) line, (Composer) c, ((Number) n).intValue()
                                ),
                                composer,
                                54
                            ),
                            composer,
                            25008,
                            8
                        );
                        composer.endReplaceGroup();
                    } else {
                        composer.startReplaceGroup(1598616283);
                        renderLineItem(lineItem, config, composer, 0);
                        composer.endReplaceGroup();
                    }
                    composer.endReplaceGroup();
                }
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static float coercePositiveDp(float value) {
        Dp boxed = ComposeUnits.dpBox(ComposeUnits.dp(value));
        Dp zero = ComposeUnits.dpBox(ComposeUnits.dp(0.0F));
        return ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(boxed, zero));
    }

    public static int resolveTextAlignCode(CustomScoreboardFeature.Direction direction) {
        return switch (direction) {
            case Left -> ComposeGraphics.textAlignStart();
            case Center -> ComposeGraphics.textAlignCenter();
            case Right -> ComposeGraphics.textAlignEnd();
        };
    }

    public static Alignment resolveBoxAlignment(CustomScoreboardFeature.Direction direction) {
        return switch (direction) {
            case Left -> Alignment.Companion.getCenterStart();
            case Center -> Alignment.Companion.getCenter();
            case Right -> Alignment.Companion.getCenterEnd();
        };
    }
}
