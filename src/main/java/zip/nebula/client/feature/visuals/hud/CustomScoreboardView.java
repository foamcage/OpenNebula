package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.CrossfadeKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.RoundRectKt;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.MinecraftLine;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.overlay.ScoreboardColorPalette;
import zip.nebula.client.ui.hud.overlay.ScoreboardLineElement;
import zip.nebula.client.ui.hud.core.TextInsets;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.TextRun;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class CustomScoreboardView {

    public static final Regex MATCH_PATTERN = new Regex("^\\s*(\\d{1,2}/\\d{1,2}/\\d{2,4})\\s+\\S+\\s*$");

    public static final Regex WWW_ALPHA_PATTERN = new Regex("^\\s*(?:www|alpha)\\.hypixel\\.net\\s*$");

    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?");

    public static final Regex ORPG_PATTERN = new Regex("&(?=[0-9a-fk-orpg#/])", RegexOption.IGNORE_CASE);

    public static final com.github.benmanes.caffeine.cache.Cache cache = Caffeine.newBuilder().maximumSize(16L).build();

    public static final TabListStateTracker.Sidebar switchMappings;

    public static final Map lookupMap;

    private static final void processMutableLongState(MutableLongState mutableLongState, long longVal) {
        mutableLongState.setLongValue(longVal);
    }

    private static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(113508852);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 3;
            modifier = ComposeLayout.paddingHVDefault(modifier, 0.0F, ComposeUnits.dp((float) sizeDp), 1);
            sizeDp = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.hudBorder(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit composeContent(CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, ScoreboardLineElement.Line line, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(line) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            renderSection(line, scoreboardRenderConfig, composer, 14 & index);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final TextInsets resolveTextInsetsForRatio(float floatVal, float floatVal2) {
        return resolveTextInsetsForRatioPrimary(floatVal, floatVal2);
    }

    private static final long computeTimestamp(MutableLongState mutableLongState) {
        LongState longState = mutableLongState;
        return longState.getLongValue();
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final void renderSection(List list, boolean flag, CustomScoreboardFeature.Direction direction, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1956294834);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(direction.ordinal()) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(scoreboardRenderConfig) : composer2.changedInstance(scoreboardRenderConfig)) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            if (scoreboardRenderConfig.getContext().getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft) {
                composer2.startReplaceGroup(1568338615);
                Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Alignment alignment = computeAlignment(direction);
                byte sizeDp = 6;
                boolean matched = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(alignment, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
                renderSection(list, flag, scoreboardRenderConfig, flag2, null, null, composer2, 14 & index | 112 & index | 896 & index >> 3 | 7168 & index >> 3, 48);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1568494793);
                renderSection(list, flag, scoreboardRenderConfig, flag2, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.textAlignBox(resolveCountForSwitchMappings(direction)), composer2, 24576 | 14 & index | 112 & index | 896 & index >> 3 | 7168 & index >> 3, 0);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured1 = flag2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContent(list, flag, direction, scoreboardRenderConfig, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSection(ScoreboardLineElement.Line line, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1525361278);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(line) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(scoreboardRenderConfig) : composer2.changedInstance(scoreboardRenderConfig)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if (line.getScore().isEmpty()) {
                composer2.startReplaceGroup(1283943024);
                List name = line.getName();
                boolean isAccent = line.isAccent();
                CustomScoreboardFeature.Direction alignment = line.getAlignment();
                if (alignment == null) {
                    alignment = scoreboardRenderConfig.getContext().getDirectionSecondary();
                }
                renderSection(name, isAccent, alignment, scoreboardRenderConfig, false, composer2, 7168 & index << 6, 16);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentAlt(line, scoreboardRenderConfig, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(1284054500);
            composer2.endReplaceGroup();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Horizontal start = Arrangement.INSTANCE.getStart();
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSection(line.getName(), line.isAccent(), scoreboardRenderConfig, false, null, null, composer2, 896 & index << 3, 56);
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 8;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            renderSection(line.getScore(), false, scoreboardRenderConfig, false, null, null, composer2, 48 | 896 & index << 3, 56);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentPrimary(line, scoreboardRenderConfig, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final List transformItems(List list, int idx) {
        int index = 0;
        index = idx;
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            TextRun textRun = (TextRun) item;
            TextRun textRun2;
            if (index <= 0) {
                textRun2 = null;
            } else {
                String str = StringsKt.take(textRun.getText(), index);
                index -= str.length();
                textRun2 = TextRun.copyWithDefaults(textRun, str, null, false, false, false, false, null, 126, null);
            }
            if (textRun2 != null) {
                TextRun textRun3 = textRun2;
                list2.add(textRun3);
            }
        }
        return (List) list2;
    }

    private static final int resolveCountForSwitchMappings(CustomScoreboardFeature.Direction direction) {
        return switch(direction) {
            case Left ->
                ComposeGraphics.textAlignStart();
            case Center ->
                ComposeGraphics.textAlignCenter();
            case Right ->
                ComposeGraphics.textAlignEnd();
        };
    }

    public static final Unit composeContent(CustomScoreboardFeature.Style style, float floatVal, TextInsets textInsets, TextInsets textInsets2, TabListStateTracker.Sidebar sidebar, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, List list, BoxScope boxScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = Modifier.Companion.then(style.isEnabledAlt() ? ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(Modifier.Companion, ComposeInteraction.tween(200, 0, null, 6), null, 2, null) : Modifier.Companion);
            float ratioFallback = style.getRatioFallback();
            byte sizeDp = 0;
            Modifier modifier2 = IntrinsicKt.width(ComposeLayout.widthIn(modifier, ComposeUnits.dp(ratioFallback + 0.0F), 0.0F, 2), IntrinsicSize.Max);
            float ratio = textInsets.getRatio();
            byte sizeDp2 = 0;
            Dp dp = ComposeUnits.dpBox(ComposeUnits.dp(floatVal - ratio + 0.0F));
            sizeDp = 0;
            ratioFallback = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp))));
            float ratioPrimary = textInsets2.getRatioPrimary();
            Dp dp2 = ComposeUnits.dpBox(ComposeUnits.dp(floatVal - ratioPrimary + 0.0F));
            byte sizeDp3 = 0;
            sizeDp2 = 0;
            float amount = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp2, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp3))));
            modifier2 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier2, floatVal, ratioFallback, floatVal, amount);
            sizeDp2 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            renderSectionAlt(sidebar.getTitle(), scoreboardRenderConfig, composer2, 0);
            if (style.isEnabled()) {
                composer2.startReplaceGroup(521133206);
                modifier = Modifier.Companion;
                float ratioPrimary2 = textInsets.getRatioPrimary();
                Dp dp3 = ComposeUnits.dpBox(ComposeUnits.dp(floatVal - ratioPrimary2 + 0.0F));
                byte sizeDp4 = 0;
                SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp3, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp4))))), composer2, 0);
                modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                sizeDp4 = 1;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp4)), ThemeColors.INSTANCE.hudBorder(composer2, 6), null, 2), composer2, 0);
                modifier = Modifier.Companion;
                ratioPrimary2 = textInsets2.getRatio();
                dp3 = ComposeUnits.dpBox(ComposeUnits.dp(floatVal - ratioPrimary2 + 0.0F));
                sizeDp4 = 0;
                SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp3, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp4))))), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(521434433);
                modifier = Modifier.Companion;
                float ratioPrimary3 = textInsets.getRatioPrimary();
                float dpSize = ComposeUnits.dp(floatVal - ratioPrimary3 + 0.0F);
                ratioPrimary3 = textInsets2.getRatio();
                Dp dp4 = ComposeUnits.dpBox(ComposeUnits.dp(dpSize - ratioPrimary3 + 0.0F));
                byte sizeDp5 = 0;
                SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp4, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp5))))), composer2, 0);
                composer2.endReplaceGroup();
            }
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            float ratioPrimary4 = style.getRatioPrimary();
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(ratioPrimary4 + 0.0F));
            byte sizeDp6 = 6;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            Composer composer5 = composer2;
            composer2.startReplaceGroup(736857437);
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                ScoreboardLineElement scoreboardLineElement = (ScoreboardLineElement) item;
                composer5.startMovableGroup(-86990417, index2);
                if (Objects.equals(scoreboardLineElement, ScoreboardLineElement.DividerEntry.INSTANCE)) {
                    composer5.startReplaceGroup(-86987367);
                    renderSection(composer5, 0);
                    composer5.endReplaceGroup();
                } else {
                    if (!(scoreboardLineElement instanceof ScoreboardLineElement.Line)) {
                        composer5.startReplaceGroup(-86989172);
                        composer5.endReplaceGroup();
                        throw new NoWhenBranchMatchedException();
                    }
                    composer5.startReplaceGroup(-86984645);
                    if (style.isEnabledAlt()) {
                        composer5.startReplaceGroup(1598461252);
                        CrossfadeKt.Crossfade(scoreboardLineElement, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeInteraction.tween(150, 0, null, 6), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1717335396, true, ((kotlin.jvm.functions.Function3) (line, composer, number) -> CustomScoreboardView.composeContent(scoreboardRenderConfig, (ScoreboardLineElement.Line) line, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer5, 54))), composer5, 25008, 8);
                        composer5.endReplaceGroup();
                    } else {
                        composer5.startReplaceGroup(1598616283);
                        renderSection((ScoreboardLineElement.Line) scoreboardLineElement, scoreboardRenderConfig, composer5, 0);
                        composer5.endReplaceGroup();
                    }
                    composer5.endReplaceGroup();
                }
                composer5.endMovableGroup();
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Component component, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, int idx, Composer composer, int changed) {
        renderSectionAlt(component, scoreboardRenderConfig, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final List parseText(String str, String str2) {
        CharSequence text = str;
        Regex regex = ORPG_PATTERN;
        String text2 = "\u00a7";
        return MinecraftTextRenderer.parseFormattedString(regex.replace(text, text2));
    }

    private static final void renderSection(List list, boolean flag, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag2, Modifier modifier, TextAlign textAlign, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1707311531);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(scoreboardRenderConfig) : composer2.changedInstance(scoreboardRenderConfig)) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(textAlign) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 32) != 0) {
                textAlign = null;
            }
            if (scoreboardRenderConfig.getContext().getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft) {
                composer2.startReplaceGroup(1515351581);
                ScoreboardColorPalette scoreboardColorPalette = scoreboardRenderConfig.getScoreboardColorPalette();
                boolean isEnabledExtra = scoreboardRenderConfig.getContext().isEnabledExtra();
                boolean matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | (index & 112) == 32 | composer2.changed(scoreboardColorPalette) | composer2.changed(isEnabledExtra);
                Object obj = composer2.rememberedValue();
                Object item3;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item3 = (ScopeUpdateScope) obj;
                } else {
                    Iterable iterable = list;
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        TextRun textRun2 = (TextRun) item;
                        list2.add(TextRun.copyWithDefaults(textRun2, null, scoreboardRenderConfig.getScoreboardColorPalette().resolveCountForTextRun(textRun2, flag), false, false, false, false, null, 125, null));
                    }
                    item3 = (List) list2;
                    boolean isEnabledExtra2 = scoreboardRenderConfig.getContext().isEnabledExtra();
                    List list3 = (List) item3;
                    MinecraftLine minecraftLine = new MinecraftLine(list3, isEnabledExtra2);
                    composer2.updateRememberedValue(minecraftLine);
                    item3 = minecraftLine;
                }
                MinecraftLine minecraftLine2 = (MinecraftLine) item3;
                MinecraftTextRenderer.renderMinecraftLine(minecraftLine2, scoreboardRenderConfig.getRatio(), modifier, composer2, MinecraftLine.COUNT | 896 & index >> 6, 0);
                composer2.endReplaceGroup();
                item3 = composer2.endRestartGroup();
                if (item3 != null) {
                    final boolean captured2 = flag2;
                    final androidx.compose.ui.Modifier captured3 = modifier;
                    final androidx.compose.ui.text.style.TextAlign captured4 = textAlign;
                    ((androidx.compose.runtime.ScopeUpdateScope) item3).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentPrimaryAlt(list, flag, scoreboardRenderConfig, captured2, captured3, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(1515745591);
            composer2.endReplaceGroup();
            float amount = flag2 ? scoreboardRenderConfig.getContext().getRatio() + (float) 2 : scoreboardRenderConfig.getContext().getRatio();
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean matched2 = false;
            boolean matched3 = false;
            Object item4 = composer2.consume(localDensity);
            Density density = (Density) item4;
            ScoreboardColorPalette scoreboardColorPalette2 = scoreboardRenderConfig.getScoreboardColorPalette();
            matched2 = scoreboardRenderConfig.getContext().isEnabledExtra();
            float ratio = scoreboardRenderConfig.getRatio();
            boolean matched4 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | (index & 112) == 32 | composer2.changed(scoreboardColorPalette2) | composer2.changed(matched2) | composer2.changed(ratio) | composer2.changed(density);
            boolean matched5 = false;
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                zip.nebula.client.ui.font.MinecraftTextRenderer minecraftTextRenderer = new zip.nebula.client.ui.font.MinecraftTextRenderer(list, scoreboardRenderConfig.getRatio(), density, scoreboardRenderConfig.getContext().isEnabledExtra(), ((kotlin.jvm.functions.Function1) textRun -> CustomScoreboardView.computeCount(scoreboardRenderConfig, flag, (TextRun) textRun)), null);
                composer2.updateRememberedValue(minecraftTextRenderer);
                item5 = minecraftTextRenderer;
            }
            zip.nebula.client.ui.font.MinecraftTextRenderer minecraftTextRenderer2 = (zip.nebula.client.ui.font.MinecraftTextRenderer) item5;
            matched3 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object cachedValue2 = composer2.rememberedValue();
            matched5 = false;
            if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                item5 = cachedValue2;
            } else {
                Iterable iterable2 = list;
                boolean matched6;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched6 = false;
                } else {
                    label290: {
                        for (Object item2 : iterable2) {
                            TextRun textRun3 = (TextRun) item2;
                            if (textRun3.getEffect() != null) {
                                matched6 = true;
                                break label290;
                            }
                        }
                        matched6 = false;
                    }
                }
                Boolean boolVal = matched6;
                composer2.updateRememberedValue(boolVal);
                item5 = boolVal;
            }
            boolean matched7 = (Boolean) item5;
            long val;
            if (matched7) {
                composer2.startReplaceGroup(48915676);
                long val2 = updateComposeState(composer2, 0);
                composer2.endReplaceGroup();
                val = val2;
            } else {
                composer2.startReplaceGroup(1516408307);
                composer2.endReplaceGroup();
                val = 0L;
            }
            long val3 = val;
            matched5 = composer2.changed(minecraftTextRenderer2) | composer2.changed(val3);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched5 && cachedValue3 != Composer.Companion.getEmpty()) {
                item5 = cachedValue3;
            } else {
                DynamicTextContext dynamicTextContext = matched7 ? new DynamicTextContext(val3) : null;
                AnnotatedString annotatedString = MinecraftTextRenderer.toAnnotatedString(list, FontWeight.Companion.getSemiBold(), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((zip.nebula.client.ui.font.MinecraftTextRenderer) (minecraftTextRenderer2)).resolveLabelForTextRun(((zip.nebula.client.util.text.TextRun) _a0), KotlinReflectBridge.unboxInt(_a1))), new CustomScoreboardView.ConsumerCallback(scoreboardRenderConfig, flag, dynamicTextContext));
                composer2.updateRememberedValue(annotatedString);
                item5 = annotatedString;
            }
            item4 = (AnnotatedString) item5;
            Map lookupMap2 = minecraftTextRenderer2.getLookupMap();
            cachedValue = scoreboardRenderConfig.getTextStyle();
            long sp = TextUnitKt.getSp(amount);
            long sp2 = TextUnitKt.getSp(amount * 1.4F);
            FontWeight fontWeight = flag2 ? FontWeight.Companion.getMedium() : null;
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default((TextStyle) cachedValue, 0L, sp, fontWeight, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646137, null);
            ComposeUiReflectBridge.TextKt_Text_Z58ophY((AnnotatedString) item4, modifier, 0L, null, 0L, null, null, null, 0L, null, textAlign, 0L, 0, false, 1, 0, lookupMap2, null, textStyle, composer2, 112 & index >> 9, 27648 | 14 & index >> 15, 171004);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured5 = flag2;
            final androidx.compose.ui.Modifier captured6 = modifier;
            final androidx.compose.ui.text.style.TextAlign captured7 = textAlign;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentAlt(list, flag, scoreboardRenderConfig, captured5, captured6, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(78365985);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CustomScoreboardFeature.Style uiState = CustomScoreboardFeature.INSTANCE.getUiState();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            Object sidebar = (Boolean) obj ? null : CustomScoreboardFeature.INSTANCE.getUiStatePrimary();
            if (sidebar == null) {
                sidebar = switchMappings;
            }
            TabListStateTracker.Sidebar sidebar2 = ((TabListStateTracker.Sidebar) sidebar);
            boolean matched = composer2.changed(sidebar2) | composer2.changed(uiState);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                sidebar = cachedValue;
            } else {
                Object list = resolveItemsForSwitchMappings(sidebar2, uiState);
                composer2.updateRememberedValue(list);
                sidebar = ((list));
            }
            Object list2 = (sidebar);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object item = composer2.consume(localDensity);
            float density = ((Density) item).getDensity();
            float amount = uiState.getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft ? uiState.getRatio() / 8.0F : uiState.getRatio() / 9.0F;
            float amount2 = RangesKt.coerceAtLeast((float) Math.rint((double) (amount * density)), 1.0F) / density;
            float dpSize = ComposeUnits.dp(amount2 + 0.0F);
            CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig = null;
            ScoreboardColorPalette scoreboardColorPalette = computeScoreboardColorPalette(uiState.isEnabledFallback(), composer2, 0);
            obj = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(uiState.getRatio());
            long sp2 = TextUnitKt.getSp(uiState.getRatio() * 1.4F);
            Shadow shadow;
            if (uiState.isEnabledExtra()) {
                long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.6F);
                float amount3 = 1.5F;
                float amount4 = 1.5F;
                long val = (long) Float.floatToRawIntBits(amount3);
                long val2 = (long) Float.floatToRawIntBits(amount4);
                shadow = KotlinReflectBridge.newSynthetic(Shadow.class, "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V", color, ComposeUnits.offset(val << 32 | val2 & 4294967295L), 1.5F, null);
            } else {
                shadow = null;
            }
            Shadow shadow2 = shadow;
            scoreboardRenderConfig = new CustomScoreboardView.ScoreboardRenderConfig(uiState, scoreboardColorPalette, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default((TextStyle) obj, 0L, sp, null, null, null, null, null, 0L, null, null, null, 0L, null, shadow2, null, 0, 0, sp2, null, null, null, 0, 0, null, 16637949, null), dpSize, null);
            CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig2 = scoreboardRenderConfig;
            float ratioSecondary = uiState.getRatioSecondary();
            float dpSize2 = ComposeUnits.dp(ratioSecondary + 0.0F);
            item = scoreboardRenderConfig2.getTextInsets();
            TextInsets textInsetsPrimary = scoreboardRenderConfig2.getTextInsetsPrimary();
            final TextInsets captured8 = (TextInsets) item;
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(-1365063031, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> CustomScoreboardView.composeContentPrimary(uiState, dpSize2, captured8, textInsetsPrimary, sidebar2, scoreboardRenderConfig2, ((List) list2), (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final List resolveItemsForSwitchMappings(TabListStateTracker.Sidebar sidebar, CustomScoreboardFeature.Style style) {
        ArrayList list = new ArrayList();
        for (TabListStateTracker.SidebarLine sidebarLine : ((Iterable<TabListStateTracker.SidebarLine>)(sidebar.getLines()))) {
            List list2 = MinecraftTextRenderer.parseComponent(sidebarLine.getName());
            boolean flag = false;
            CustomScoreboardFeature.Direction direction = null;
            String str = MinecraftTextRenderer.joinRunsToPlainText(list2);
            if (StringsKt.isBlank(str)) {
                switch(style.getKeepOption()) {
                    case Keep -> list.add(new ScoreboardLineElement.Line(CollectionsKt.emptyList(), CollectionsKt.emptyList()));
                    case Dividers -> {
                        if (!Objects.equals(CollectionsKt.lastOrNull(list), ScoreboardLineElement.DividerEntry.INSTANCE)) {
                            list.add(ScoreboardLineElement.DividerEntry.INSTANCE);
                        }
                    }
                    case Remove -> {}
                }
            } else {
                if (WWW_ALPHA_PATTERN.matches(str)) {
                    direction = style.getDirectionPrimary();
                    switch(style.getMode()) {
                        case Original:
                            break;
                        case Custom:
                            list2 = resolveItemsForLabel(style.getLabelPrimary());
                            flag = true;
                            break;
                        case Hide:
                            continue;
                    }
                }
                MatchResult match2 = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
                if (match2 != null) {
                    switch(style.getShowOption()) {
                        case Show:
                            break;
                        case HideId:
                            list2 = transformItems(list2, match2.getGroups().get(1).getRange().getLast() + 1);
                            break;
                        case HideLine:
                            continue;
                    }
                }
                if (style.isEnabledPrimary()) {
                    Iterable iterable = list2;
                    Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        TextRun textRun = (TextRun) item;
                        list3.add(TextRun.copyWithDefaults(textRun, MATCH_PATTERN_PRIMARY.replace(textRun.getText(), ((kotlin.jvm.functions.Function1) match -> CustomScoreboardView.parseText((kotlin.text.MatchResult) match))), null, false, false, false, false, null, 126, null));
                    }
                    list2 = (List) list3;
                }
                List list4 = style.isEnabledSecondary() ? CollectionsKt.emptyList() : MinecraftTextRenderer.parseComponent(sidebarLine.getScore());
                list.add(new ScoreboardLineElement.Line(list2, list4, flag, direction));
            }
        }
        if (Objects.equals(CollectionsKt.firstOrNull(list), ScoreboardLineElement.DividerEntry.INSTANCE)) {
            list.remove(0);
        }
        if (Objects.equals(CollectionsKt.lastOrNull(list), ScoreboardLineElement.DividerEntry.INSTANCE)) {
            list.remove(CollectionsKt.getLastIndex(list));
        }
        return list;
    }

    public static final Unit composeContentAlt(ScoreboardLineElement.Line line, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, int idx, Composer composer, int changed) {
        renderSection(line, scoreboardRenderConfig, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final Alignment computeAlignment(CustomScoreboardFeature.Direction direction) {
        return switch(direction) {
            case Left ->
                Alignment.Companion.getCenterStart();
            case Center ->
                Alignment.Companion.getCenter();
            case Right ->
                Alignment.Companion.getCenterEnd();
        };
    }

    private static final long updateComposeState(Composer composer, int idx) {
        Object remembered = ComposeStateUtils.remember(composer, () -> SnapshotLongStateKt.mutableLongStateOf(System.currentTimeMillis()));
        MutableLongState mutableLongState2 = (MutableLongState) remembered;
        remembered = Unit.INSTANCE;
        Object remembered2 = ComposeStateUtils.remember(composer, () -> new CustomScoreboardView.MutableLongStateTask(mutableLongState2, null));
        EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer, 6);
        return computeTimestamp(mutableLongState2);
    }

    private static final void renderSectionAlt(Component component, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2073020995);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(component) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(scoreboardRenderConfig) : composer2.changedInstance(scoreboardRenderConfig)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            CustomScoreboardFeature.Style context = scoreboardRenderConfig.getContext();
            CustomScoreboardFeature.Direction direction = context.getDirection();
            if (context.getModePrimary() == CustomScoreboardFeature.ModePrimary.Nebula) {
                composer2.startReplaceGroup(-691642725);
                Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                TextAlign textAlign = ComposeGraphics.textAlignBox(resolveCountForSwitchMappings(direction));
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(context.getRatio() + (float) 6);
                long sp2 = TextUnitKt.getSp((context.getRatio() + (float) 6) * 1.3F);
                FontWeight semiBold = FontWeight.Companion.getSemiBold();
                Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
                Color[] colors = new Color[] { ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer2, 6)), ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer2, 6)) };
                androidx.compose.ui.graphics.Brush brush = ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14);
                Shadow shadow = KotlinReflectBridge.newSynthetic(Shadow.class, "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), ComposeUnits.offsetZero(), 18.0F, null);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("nebula", modifier, 0L, null, 0L, null, null, null, 0L, null, textAlign, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_Ns73l9s$default(body_medium_style, brush, 0.0F, sp, semiBold, null, null, null, null, 0L, null, null, null, 0L, null, shadow, null, 0, 0, sp2, null, null, null, 0, 0, null, 33275890, null), composer2, 54, 0, 130044);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(34481198);
                List list = context.getModePrimary() == CustomScoreboardFeature.ModePrimary.Custom ? resolveItemsForLabel(context.getLabel()) : MinecraftTextRenderer.parseComponent(component);
                renderSection(list, false, direction, scoreboardRenderConfig, true, composer2, 24624 | 7168 & index << 6, 0);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContent(component, scoreboardRenderConfig, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSectionExtra(CustomScoreboardFeature.Style style, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1253584463);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(style) : composer2.changedInstance(style)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float ratioAux = style.getRatioAux();
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(ratioAux + 0.0F));
            Modifier modifier;
            if (style.isEnabledNext()) {
                modifier = Modifier.Companion;
                float ratioAux2 = style.getRatioAux();
                float dpSize = ComposeUnits.dp(ratioAux2 + 0.0F);
                float ratioNext = style.getRatioNext();
                modifier = transformModifier(modifier, dpSize, ComposeUnits.dp(ratioNext + 0.0F), style.getRatioAlt());
            } else {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = modifier;
            Modifier modifier3 = switch(style.getNoneOption()) {
                case None ->
                    {
                        composer2.startReplaceGroup(-2103814665);
                        composer2.endReplaceGroup();
                        yield modifier2;
                    }
                case Subtle ->
                    {
                        composer2.startReplaceGroup(-2103813253);
                        byte sizeDp = 1;
                        Modifier modifier4 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.hudBorder(composer2, 6), roundedCornerShape);
                        composer2.endReplaceGroup();
                        yield modifier4;
                    }
                case Accent ->
                    {
                        composer2.startReplaceGroup(-2103810721);
                        byte sizeDp2 = 1;
                        Modifier modifier5 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp2), ThemeColors.INSTANCE.primary(composer2, 6), roundedCornerShape);
                        composer2.endReplaceGroup();
                        yield modifier5;
                    }
                case Gradient ->
                    {
                        composer2.startReplaceGroup(-2103807942);
                        byte sizeDp3 = 1;
                        float dpSize2 = ComposeUnits.dp((float) sizeDp3);
                        Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
                        Color[] colors = new Color[] { ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer2, 6)), ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer2, 6)) };
                        Modifier modifier6 = ComposeGraphics.borderBrush(modifier2, dpSize2, ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14), roundedCornerShape);
                        composer2.endReplaceGroup();
                        yield modifier6;
                    }
                default ->
                    {
                        composer2.startReplaceGroup(-2103815872);
                        composer2.endReplaceGroup();
                        throw new NoWhenBranchMatchedException();
                    }
            };
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), style.getRatioExtra());
            if (style.isEnabledAux()) {
                composer2.startReplaceGroup(-793322674);
                float ratioAux3 = style.getRatioAux();
                BlurContainers.frostedPanel(modifier3, ComposeUnits.dp(ratioAux3 + 0.0F), color, 20.0F, roundedCornerShape, content, composer2, 3072 | 458752 & index << 12, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-793157320);
                Modifier modifier7 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier3, roundedCornerShape), color, null, 2);
                int index2 = 7168 & index << 6;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier7);
                content.invoke(BoxScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardView.composeContentExtra(style, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final TextInsets resolveTextInsetsForRatio(float floatVal) {
        return resolveTextInsetsForRatioPrimary(floatVal);
    }

    public static final int computeCount(CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag, TextRun textRun) {
        return scoreboardRenderConfig.getScoreboardColorPalette().resolveCountForTextRun(textRun, flag);
    }

    private static final ScoreboardColorPalette computeScoreboardColorPalette(boolean flag, Composer composer, int idx) {
        long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
        long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
        long color3 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
        long color4 = ThemeColors.INSTANCE.primary(composer, 6);
        boolean matched = ((idx & 14 ^ 6) > 4 && composer.changed(flag) || (idx & 6) == 4) | composer.changed(color) | composer.changed(color2) | composer.changed(color3) | composer.changed(color4);
        Object obj = composer.rememberedValue();
        Object item;
        if (!matched && obj != Composer.Companion.getEmpty()) {
            item = obj;
        } else {
            if (flag) {
                Map map = lookupMap;
                Pair[] pairs = new Pair[] { TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.WHITE), ComposeGraphics.colorBox(color)), TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.GRAY), ComposeGraphics.colorBox(color2)), TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.DARK_GRAY), ComposeGraphics.colorBox(color3)) };
                item = new ScoreboardColorPalette(color, color4, MapsKt.plus(map, MapsKt.mapOf(pairs)), null);
            } else {
                item = new ScoreboardColorPalette(ComposeGraphics.colorWhite(), color4, MapsKt.emptyMap(), null);
            }
            ScoreboardColorPalette scoreboardColorPalette = (ScoreboardColorPalette) item;
            composer.updateRememberedValue(scoreboardColorPalette);
            item = scoreboardColorPalette;
        }
        return (ScoreboardColorPalette) item;
    }

    public static final Unit composeContentPrimary(ScoreboardLineElement.Line line, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, int idx, Composer composer, int changed) {
        renderSection(line, scoreboardRenderConfig, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(List list, boolean flag, CustomScoreboardFeature.Direction direction, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag2, int idx, int index, Composer composer, int changed) {
        renderSection(list, flag, direction, scoreboardRenderConfig, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final Modifier transformModifier(Modifier modifier, float floatVal, float floatVal2, float floatVal3) {
        return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> CustomScoreboardView.onRatio(floatVal, floatVal3, floatVal2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
    }

    public static final Unit composeContentAlt(List list, boolean flag, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag2, Modifier modifier, TextAlign textAlign, int idx, int index, Composer composer, int changed) {
        renderSection(list, flag, scoreboardRenderConfig, flag2, modifier, textAlign, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static {
        Component component = Component.literal("\u00a7e\u00a7lSKYBLOCK");
        String[] strs = new String[] { "\u00a7709/30/26 \u00a78m66\u00a7y\u00a78AB", "  \u00a7x", " Summer 13th\u00a7w", " \u00a772:30pm \u00a7e\u2600\u00a7v", " \u00a77\u23e3 \u00a7aYour Isla\u00a7u\u00a7and", "      \u00a7t", "Purse: \u00a762,435,3\u00a7s\u00a7650,080", "Bits: \u00a7b10,151\u00a7q", "         \u00a7p", "Objective\u00a7j", "\u00a7eCraft a workbe\u00a7i\u00a7ench", "            \u00a7h", "\u00a7ewww.hypixel.ne\u00a7g\u00a7et" };
        Iterable iterable = CollectionsKt.listOf(strs);
        Component component2 = component;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        int idx = 0;
        for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            String str = (String) item;
            list.add(new TabListStateTracker.SidebarLine(Component.literal(str), Component.literal("\u00a7c" + (13 - index))));
        }
        List list2 = (List) list;
        switchMappings = new TabListStateTracker.Sidebar(component2, list2);
        Pair[] pairs = new Pair[] { TuplesKt.to(ChatFormatting.BLACK, ComposeGraphics.colorBox(ColorKt.Color(4283058775L))), TuplesKt.to(ChatFormatting.DARK_BLUE, ComposeGraphics.colorBox(ColorKt.Color(4284181749L))), TuplesKt.to(ChatFormatting.DARK_GREEN, ComposeGraphics.colorBox(ColorKt.Color(4283221114L))), TuplesKt.to(ChatFormatting.DARK_AQUA, ComposeGraphics.colorBox(ColorKt.Color(4282367940L))), TuplesKt.to(ChatFormatting.DARK_RED, ComposeGraphics.colorBox(ColorKt.Color(4292432478L))), TuplesKt.to(ChatFormatting.DARK_PURPLE, ComposeGraphics.colorBox(ColorKt.Color(4289752032L))), TuplesKt.to(ChatFormatting.GOLD, ComposeGraphics.colorBox(ColorKt.Color(4294424917L))), TuplesKt.to(ChatFormatting.BLUE, ComposeGraphics.colorBox(ColorKt.Color(4286682111L))), TuplesKt.to(ChatFormatting.GREEN, ComposeGraphics.colorBox(ColorKt.Color(4286310047L))), TuplesKt.to(ChatFormatting.AQUA, ComposeGraphics.colorBox(ColorKt.Color(4286569970L))), TuplesKt.to(ChatFormatting.RED, ComposeGraphics.colorBox(ColorKt.Color(4294931840L))), TuplesKt.to(ChatFormatting.LIGHT_PURPLE, ComposeGraphics.colorBox(ColorKt.Color(4293235967L))), TuplesKt.to(ChatFormatting.YELLOW, ComposeGraphics.colorBox(ColorKt.Color(4294959229L))) };
        Map map = MapsKt.mapOf(pairs);
        Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
        Iterable entries = map.entrySet();
        Map map3 = map2;
        for (Object item2 : entries) {
            Entry entry = (Entry) item2;
            Integer intVal = resolveCountForChatFormatting((ChatFormatting) entry.getKey());
            Entry entry2 = (Entry) item2;
            Integer intVal2 = intVal;
            entry = (Entry) entry2.getValue();
            map3.put(intVal2, entry);
        }
        lookupMap = map3;
    }

    private static final int resolveCountForChatFormatting(ChatFormatting chatFormatting) {
        return TextColor.fromLegacyFormat(chatFormatting).getValue();
    }

    public static final List resolveItemsForFunction(Function1 callback, Object obj) {
        return (List) callback.invoke(obj);
    }

    public static final void processMutableLongStatePrimary(MutableLongState mutableLongState, long longVal) {
        processMutableLongState(mutableLongState, longVal);
    }

    public static final Unit composeContentPrimary(CustomScoreboardFeature.Style style, float floatVal, TextInsets textInsets, TextInsets textInsets2, TabListStateTracker.Sidebar sidebar, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, List list, BoxScope boxScope2, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionExtra(style, ComposableLambdaKt.rememberComposableLambda(1090623443, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> CustomScoreboardView.composeContent(style, floatVal, textInsets, textInsets2, sidebar, scoreboardRenderConfig, list, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | CustomScoreboardFeature.Style.COUNT);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final CharSequence parseText(MatchResult match) {
        return NebulaRuntime.computeText(Double.parseDouble(match.getValue().replace(",", "")));
    }

    private static final List resolveItemsForLabel(String str2) {
        final kotlin.jvm.functions.Function1 captured9 = str -> CustomScoreboardView.parseText(str2, (java.lang.String) str);
        return (List) cache.get(str2, ((java.util.function.Function) arg -> CustomScoreboardView.resolveItemsForFunction(captured9, arg)));
    }

    private static final TextInsets resolveTextInsetsForRatioPrimary(float floatVal, float floatVal2) {
        float amount = (1.4F - floatVal2) / 2.0F;
        float amount2 = floatVal * (0.352F - amount);
        float dpSize = ComposeUnits.dp(amount2 + 0.0F);
        amount2 = floatVal * (0.35F - amount);
        return new TextInsets(dpSize, ComposeUnits.dp(amount2 + 0.0F), null);
    }

    public static final Unit onRatio(float floatVal, float floatVal2, float floatVal3, DrawScope drawScope) {
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, floatVal);
        NebulaPaint nebulaPaint = new NebulaPaint();
        nebulaPaint.setColor_8_81llA(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), floatVal2));
        nebulaPaint.setStrokeStyle(new NebulaBlurFilter(ComposeGraphics.drawScopeToPx(drawScope, floatVal3) / 2.0F));
        Path path = Path_nonAndroidKt.Path();
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount = Float.intBitsToFloat(idx);
        val = ComposeGraphics.drawScopeSize(drawScope);
        idx = (int) (val & 4294967295L);
        index = 0;
        ComposeGraphicsReflectBridge.Path_addRoundRect$default(path, RoundRectKt.RoundRect(0.0F, 0.0F, amount, Float.intBitsToFloat(idx), pxValue, pxValue), null, 2, null);
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        ComposeGraphicsReflectBridge.Canvas_clipPath_mtrdD_E(canvas, path, ComposeGraphicsReflectBridge.ClipOp$Companion_getDifference_rtfAjoo(ClipOp.Companion));
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val2 >> 32);
        amount = Float.intBitsToFloat(index);
        val2 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val2 & 4294967295L);
        canvas.drawRoundRect(0.0F, 0.0F, amount, Float.intBitsToFloat(index), pxValue, pxValue, nebulaPaint);
        canvas.restore();
        return Unit.INSTANCE;
    }

    private static final TextInsets resolveTextInsetsForRatioPrimary(float floatVal) {
        byte sizeDp = 0;
        byte sizeDp2 = 0;
        float dpSize = ComposeUnits.dp((float) sizeDp);
        sizeDp2 = 2;
        return new TextInsets(dpSize, ComposeUnits.dp(floatVal * (float) sizeDp2 + 0.0F), null);
    }

    public static final Unit composeContentExtra(CustomScoreboardFeature.Style style, Function3 content, int idx, Composer composer, int changed) {
        renderSectionExtra(style, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimaryAlt(List list, boolean flag, CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig, boolean flag2, Modifier modifier, TextAlign textAlign, int idx, int index, Composer composer, int changed) {
        renderSection(list, flag, scoreboardRenderConfig, flag2, modifier, textAlign, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final class MutableLongStateTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableLongState mutableLongState;

        public MutableLongStateTask(MutableLongState mutableLongState2, Continuation continuation) {
            super(2, continuation);
            this.mutableLongState = mutableLongState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Function1 callback;
            Continuation continuation;
            do {
                callback = ((kotlin.jvm.functions.Function1) number -> CustomScoreboardView.MutableLongStateTask.onMutableLongState(this.mutableLongState, KotlinReflectBridge.unboxLong(number)));
                continuation = this;
                this.label = 1;
            } while (MonotonicFrameClockKt.withFrameMillis(callback, continuation) != coroutineSuspended);
            return coroutineSuspended;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CustomScoreboardView.MutableLongStateTask(this.mutableLongState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((CustomScoreboardView.MutableLongStateTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onMutableLongState(MutableLongState mutableLongState2, long longVal) {
            CustomScoreboardView.processMutableLongStatePrimary(mutableLongState2, System.currentTimeMillis());
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ConsumerCallback implements Function1 {

        public final CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig;

        public final boolean enabled;

        public final DynamicTextContext dynamicTextContext;

        public final long resolveTimestampForTextRun(TextRun textRun) {
            return this.scoreboardRenderConfig.getScoreboardColorPalette().resolveTimestampForTextRun(textRun, this.enabled, this.dynamicTextContext);
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveTimestampForTextRun((TextRun) obj));
        }

        public ConsumerCallback(CustomScoreboardView.ScoreboardRenderConfig scoreboardRenderConfig2, boolean enabled2, DynamicTextContext dynamicTextContext2) {
            this.scoreboardRenderConfig = scoreboardRenderConfig2;
            this.enabled = enabled2;
            this.dynamicTextContext = dynamicTextContext2;
        }
    }


   public final static class ScoreboardRenderConfig {
      public final CustomScoreboardFeature.Style context;
      public final ScoreboardColorPalette scoreboardColorPalette;
      public final TextStyle textStyle;
      public final float ratio;

      public final TextInsets getTextInsets() {
         return this.context.getModePrimary() == CustomScoreboardFeature.ModePrimary.Nebula
            ? CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio() + (float)6, 1.3F)
            : (this.isReady() ? CustomScoreboardView.resolveTextInsetsForRatio(this.ratio) : CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio() + (float)2, 1.4F));
      }

      public final ScoreboardColorPalette getScoreboardColorPalette() {
         return this.scoreboardColorPalette;
      }

      public final CustomScoreboardFeature.Style getContext() {
         return this.context;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public ScoreboardRenderConfig(CustomScoreboardFeature.Style context2, ScoreboardColorPalette scoreboardColorPalette2, TextStyle textStyle2, float ratio2) {
         this.context = context2;
         this.scoreboardColorPalette = scoreboardColorPalette2;
         this.textStyle = textStyle2;
         this.ratio = ratio2;
      }

      public ScoreboardRenderConfig(CustomScoreboardFeature.Style style, ScoreboardColorPalette scoreboardColorPalette2, TextStyle textStyle2, float floatVal, DefaultConstructorMarker defaultMarker) {
         this(style, scoreboardColorPalette2, textStyle2, floatVal);
      }

      public final boolean isReady() {
         return this.context.getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft;
      }

      public final TextStyle getTextStyle() {
         return this.textStyle;
      }

      public final TextInsets getTextInsetsPrimary() {
         return this.isReady() ? CustomScoreboardView.resolveTextInsetsForRatio(this.ratio) : CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio(), 1.4F);
      }
   }
}
