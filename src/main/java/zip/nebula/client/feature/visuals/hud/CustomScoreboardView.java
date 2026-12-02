package zip.nebula.client.feature.visuals.hud;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.RoundRectKt;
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
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import zip.nebula.client.feature.visuals.hud.scoreboard.CustomScoreboardSections;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.TextInsets;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.overlay.ScoreboardColorPalette;
import zip.nebula.client.ui.hud.overlay.ScoreboardLineElement;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.TextRun;

public final class CustomScoreboardView {
    public static final Regex MATCH_PATTERN = new Regex("^\\s*(\\d{1,2}/\\d{1,2}/\\d{2,4})\\s+\\S+\\s*$");
    public static final Regex WWW_ALPHA_PATTERN = new Regex("^\\s*(?:www|alpha)\\.hypixel\\.net\\s*$");
    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?");
    public static final Regex ORPG_PATTERN = new Regex("&(?=[0-9a-fk-orpg#/])", RegexOption.IGNORE_CASE);
    public static final Cache cache = Caffeine.newBuilder().maximumSize(16L).build();
    public static final TabListStateTracker.Sidebar switchMappings = createPreviewSidebar();
    public static final Map lookupMap = createDefaultColorMap();

    private static TabListStateTracker.Sidebar createPreviewSidebar() {
        String[] sampleLines = new String[]{
            "\u00a7709/30/26 \u00a78m66\u00a7y\u00a78AB", "  \u00a7x", " Summer 13th\u00a7w", " \u00a772:30pm \u00a7e\u2600\u00a7v",
            " \u00a77\u23e3 \u00a7aYour Isla\u00a7u\u00a7and", "      \u00a7t", "Purse: \u00a762,435,3\u00a7s\u00a7650,080",
            "Bits: \u00a7b10,151\u00a7q", "         \u00a7p", "Objective\u00a7j",
            "\u00a7eCraft a workbe\u00a7i\u00a7ench", "            \u00a7h", "\u00a7ewww.hypixel.ne\u00a7g\u00a7et"
        };
        List<TabListStateTracker.SidebarLine> builtLines = new ArrayList<>(sampleLines.length);
        for (int i = 0; i < sampleLines.length; i++) {
            builtLines.add(new TabListStateTracker.SidebarLine(
                Component.literal(sampleLines[i]), Component.literal("\u00a7c" + (13 - i))
            ));
        }
        return new TabListStateTracker.Sidebar(Component.literal("\u00a7e\u00a7lSKYBLOCK"), builtLines);
    }

    private static Map<Integer, Color> createDefaultColorMap() {
        Pair[] pairs = new Pair[]{
            TuplesKt.to(ChatFormatting.BLACK, ComposeGraphics.colorBox(ColorKt.Color(4283058775L))),
            TuplesKt.to(ChatFormatting.DARK_BLUE, ComposeGraphics.colorBox(ColorKt.Color(4284181749L))),
            TuplesKt.to(ChatFormatting.DARK_GREEN, ComposeGraphics.colorBox(ColorKt.Color(4283221114L))),
            TuplesKt.to(ChatFormatting.DARK_AQUA, ComposeGraphics.colorBox(ColorKt.Color(4282367940L))),
            TuplesKt.to(ChatFormatting.DARK_RED, ComposeGraphics.colorBox(ColorKt.Color(4292432478L))),
            TuplesKt.to(ChatFormatting.DARK_PURPLE, ComposeGraphics.colorBox(ColorKt.Color(4289752032L))),
            TuplesKt.to(ChatFormatting.GOLD, ComposeGraphics.colorBox(ColorKt.Color(4294424917L))),
            TuplesKt.to(ChatFormatting.BLUE, ComposeGraphics.colorBox(ColorKt.Color(4286682111L))),
            TuplesKt.to(ChatFormatting.GREEN, ComposeGraphics.colorBox(ColorKt.Color(4286310047L))),
            TuplesKt.to(ChatFormatting.AQUA, ComposeGraphics.colorBox(ColorKt.Color(4286569970L))),
            TuplesKt.to(ChatFormatting.RED, ComposeGraphics.colorBox(ColorKt.Color(4294931840L))),
            TuplesKt.to(ChatFormatting.LIGHT_PURPLE, ComposeGraphics.colorBox(ColorKt.Color(4293235967L))),
            TuplesKt.to(ChatFormatting.YELLOW, ComposeGraphics.colorBox(ColorKt.Color(4294959229L)))
        };
        Map<ChatFormatting, Color> source = MapsKt.mapOf(pairs);
        Map<Integer, Color> mapped = new LinkedHashMap<>(MapsKt.mapCapacity(source.size()));
        for (Map.Entry<ChatFormatting, Color> entry : source.entrySet()) {
            mapped.put(Integer.valueOf(resolveCountForChatFormatting(entry.getKey())), entry.getValue());
        }
        return mapped;
    }

    private static int resolveCountForChatFormatting(ChatFormatting formatting) {
        return TextColor.fromLegacyFormat(formatting).getValue();
    }

    public static final void renderSectionPrimary(Composer composer, int idx) {
        composer = composer.startRestartGroup(78365985);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            CustomScoreboardFeature.Style uiState = CustomScoreboardFeature.INSTANCE.getUiState();
            boolean editMode = (Boolean) composer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
            TabListStateTracker.Sidebar activeSidebar = editMode ? null : CustomScoreboardFeature.INSTANCE.getUiStatePrimary();
            if (activeSidebar == null) {
                activeSidebar = switchMappings;
            }
            final TabListStateTracker.Sidebar sidebar = activeSidebar;

            boolean linesDirty = composer.changed(sidebar) | composer.changed(uiState);
            Object cachedLines = composer.rememberedValue();
            List resolvedElements;
            if (!linesDirty && cachedLines != Composer.Companion.getEmpty()) {
                resolvedElements = (List) cachedLines;
            } else {
                resolvedElements = resolveItemsForSwitchMappings(sidebar, uiState);
                composer.updateRememberedValue(resolvedElements);
            }

            float density = ((Density) composer.consume(CompositionLocalsKt.getLocalDensity())).getDensity();
            float baseScale = uiState.getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft
                ? uiState.getRatio() / 8.0F
                : uiState.getRatio() / 9.0F;
            float snappedDp = ComposeUnits.dp(RangesKt.coerceAtLeast((float) Math.rint(baseScale * density), 1.0F) / density);
            ScoreboardColorPalette palette = computeScoreboardColorPalette(uiState.isEnabledFallback(), composer, 0);

            Shadow textShadow = null;
            if (uiState.isEnabledExtra()) {
                long shadowColor = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.6F);
                long packedOffset = ((long) Float.floatToRawIntBits(1.5F) << 32) | ((long) Float.floatToRawIntBits(1.5F) & 4294967295L);
                textShadow = KotlinReflectBridge.newSynthetic(
                    Shadow.class,
                    "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    shadowColor,
                    ComposeUnits.offset(packedOffset),
                    1.5F,
                    null
                );
            }
            TextStyle baseTextStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(uiState.getRatio()), null, null, null, null, null, 0L, null, null, null, 0L,
                null, textShadow, null, 0, 0, TextUnitKt.getSp(uiState.getRatio() * 1.4F),
                null, null, null, 0, 0, null, 16637949, null
            );

            ScoreboardRenderConfig config = new ScoreboardRenderConfig(uiState, palette, baseTextStyle, snappedDp, null);
            float outerPaddingDp = ComposeUnits.dp(uiState.getRatioSecondary());
            TextInsets headerInsets = config.getTextInsets();
            TextInsets bodyInsets = config.getTextInsetsPrimary();
            final List capturedElements = resolvedElements;

            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1365063031,
                    true,
                    (Function3) (boxScope, c, n) -> CustomScoreboardView.composeContentPrimary(
                        uiState, outerPaddingDp, headerInsets, bodyInsets, sidebar, config, capturedElements,
                        (BoxScope) boxScope, (Composer) c, ((Number) n).intValue()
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
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContentPrimary(idx, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    private static void renderSectionExtra(CustomScoreboardFeature.Style style, Function3 content, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1253584463);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= CustomScoreboardSections.slotChangedFlag(composer, style, (idx & 8) != 0, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(content) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(style.getRatioAux()));
            Modifier baseModifier = style.isEnabledNext()
                ? transformModifier(
                    Modifier.Companion,
                    ComposeUnits.dp(style.getRatioAux()),
                    ComposeUnits.dp(style.getRatioNext()),
                    style.getRatioAlt()
                )
                : Modifier.Companion;

            Modifier borderedModifier = resolveBorderModifier(style, baseModifier, shape, composer);
            long bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer, 6), style.getRatioExtra());
            if (style.isEnabledAux()) {
                composer.startReplaceGroup(-793322674);
                BlurContainers.frostedPanel(
                    borderedModifier, ComposeUnits.dp(style.getRatioAux()), bgColor, 20.0F, shape,
                    content, composer, 3072 | (458752 & (dirty << 12)), 0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-793157320);
                Modifier clippedBg = ComposeGraphics.backgroundDefault(ClipKt.clip(borderedModifier, shape), bgColor, null, 2);
                MeasurePolicy policy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, policy, clippedBg);
                content.invoke(BoxScopeInstance.INSTANCE, composer, 6 | (112 & ((7168 & (dirty << 6)) >> 6)));
                composer.endNode();
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                (Function2) (c, n) -> CustomScoreboardView.composeContentExtra(
                    style, content, idx, (Composer) c, ((Number) n).intValue()
                )
            );
        }
    }

    private static Modifier resolveBorderModifier(
        CustomScoreboardFeature.Style style, Modifier baseModifier, RoundedCornerShape shape, Composer composer
    ) {
        return switch (style.getNoneOption()) {
            case None -> {
                composer.startReplaceGroup(-2103814665);
                composer.endReplaceGroup();
                yield baseModifier;
            }
            case Subtle -> {
                composer.startReplaceGroup(-2103813253);
                Modifier subtle = ComposeGraphics.border(baseModifier, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.hudBorder(composer, 6), shape);
                composer.endReplaceGroup();
                yield subtle;
            }
            case Accent -> {
                composer.startReplaceGroup(-2103810721);
                Modifier accent = ComposeGraphics.border(baseModifier, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.primary(composer, 6), shape);
                composer.endReplaceGroup();
                yield accent;
            }
            case Gradient -> {
                composer.startReplaceGroup(-2103807942);
                Color[] colors = new Color[]{
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer, 6)),
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer, 6))
                };
                Modifier grad = ComposeGraphics.borderBrush(
                    baseModifier, ComposeUnits.dp(1.0F), ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14), shape
                );
                composer.endReplaceGroup();
                yield grad;
            }
            default -> {
                composer.startReplaceGroup(-2103815872);
                composer.endReplaceGroup();
                throw new NoWhenBranchMatchedException();
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static ScoreboardColorPalette computeScoreboardColorPalette(boolean useThemeColors, Composer composer, int idx) {
        long textPrimary = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
        long textSecondary = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
        long textMuted = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
        long accentPrimary = ThemeColors.INSTANCE.primary(composer, 6);
        boolean flagDirty = ((idx & 14 ^ 6) > 4 && composer.changed(useThemeColors)) || (idx & 6) == 4;
        boolean dirty = flagDirty
            | composer.changed(textPrimary)
            | composer.changed(textSecondary)
            | composer.changed(textMuted)
            | composer.changed(accentPrimary);
        Object cached = composer.rememberedValue();
        if (!dirty && cached != Composer.Companion.getEmpty()) {
            return (ScoreboardColorPalette) cached;
        }
        ScoreboardColorPalette created;
        if (useThemeColors) {
            Pair[] overrides = new Pair[]{
                TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.WHITE), ComposeGraphics.colorBox(textPrimary)),
                TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.GRAY), ComposeGraphics.colorBox(textSecondary)),
                TuplesKt.to(resolveCountForChatFormatting(ChatFormatting.DARK_GRAY), ComposeGraphics.colorBox(textMuted))
            };
            created = new ScoreboardColorPalette(textPrimary, accentPrimary, MapsKt.plus(lookupMap, MapsKt.mapOf(overrides)), null);
        } else {
            created = new ScoreboardColorPalette(ComposeGraphics.colorWhite(), accentPrimary, MapsKt.emptyMap(), null);
        }
        composer.updateRememberedValue(created);
        return created;
    }

    private static List resolveItemsForSwitchMappings(TabListStateTracker.Sidebar sidebar, CustomScoreboardFeature.Style style) {
        ArrayList<ScoreboardLineElement> output = new ArrayList<>();
        for (TabListStateTracker.SidebarLine sidebarLine : (Iterable<TabListStateTracker.SidebarLine>) sidebar.getLines()) {
            List runs = MinecraftTextRenderer.parseComponent(sidebarLine.getName());
            String plainText = MinecraftTextRenderer.joinRunsToPlainText(runs);
            if (StringsKt.isBlank(plainText)) {
                appendBlankSidebarLine(output, style.getKeepOption());
            } else {
                ScoreboardLineElement.Line formatted = buildContentSidebarLine(sidebarLine, runs, plainText, style);
                if (formatted != null) {
                    output.add(formatted);
                }
            }
        }
        trimBoundaryDividers(output);
        return output;
    }

    private static void appendBlankSidebarLine(List<ScoreboardLineElement> output, CustomScoreboardFeature.KeepOption keepOption) {
        switch (keepOption) {
            case Keep -> output.add(new ScoreboardLineElement.Line(CollectionsKt.emptyList(), CollectionsKt.emptyList()));
            case Dividers -> {
                if (!Objects.equals(CollectionsKt.lastOrNull(output), ScoreboardLineElement.DividerEntry.INSTANCE)) {
                    output.add(ScoreboardLineElement.DividerEntry.INSTANCE);
                }
            }
            case Remove -> {
            }
        }
    }

    private static ScoreboardLineElement.Line buildContentSidebarLine(
        TabListStateTracker.SidebarLine sidebarLine, List runs, String plainText, CustomScoreboardFeature.Style style
    ) {
        boolean isAccent = false;
        CustomScoreboardFeature.Direction alignment = null;
        if (WWW_ALPHA_PATTERN.matches(plainText)) {
            alignment = style.getDirectionPrimary();
            switch (style.getMode()) {
                case Original -> {
                }
                case Custom -> {
                    runs = resolveCachedFormattedRuns(style.getLabelPrimary());
                    isAccent = true;
                }
                case Hide -> {
                    return null;
                }
            }
        }
        MatchResult dateMatch = KotlinStringUtils.regexFind(MATCH_PATTERN, plainText);
        if (dateMatch != null) {
            switch (style.getShowOption()) {
                case Show -> {
                }
                case HideId -> runs = takeRunsPrefix(runs, dateMatch.getGroups().get(1).getRange().getLast() + 1);
                case HideLine -> {
                    return null;
                }
            }
        }
        if (style.isEnabledPrimary()) {
            runs = compactNumbersInRuns(runs);
        }
        List scoreRuns = style.isEnabledSecondary()
            ? CollectionsKt.emptyList()
            : MinecraftTextRenderer.parseComponent(sidebarLine.getScore());
        return new ScoreboardLineElement.Line(runs, scoreRuns, isAccent, alignment);
    }

    private static List compactNumbersInRuns(List runs) {
        Collection compacted = new ArrayList(CollectionsKt.collectionSizeOrDefault(runs, 10));
        for (Object item : runs) {
            TextRun run = (TextRun) item;
            String replaced = MATCH_PATTERN_PRIMARY.replace(run.getText(), (Function1) match -> parseText((MatchResult) match));
            compacted.add(TextRun.copyWithDefaults(run, replaced, null, false, false, false, false, null, 126, null));
        }
        return (List) compacted;
    }

    private static void trimBoundaryDividers(List<ScoreboardLineElement> list) {
        if (Objects.equals(CollectionsKt.firstOrNull(list), ScoreboardLineElement.DividerEntry.INSTANCE)) {
            list.remove(0);
        }
        if (Objects.equals(CollectionsKt.lastOrNull(list), ScoreboardLineElement.DividerEntry.INSTANCE)) {
            list.remove(CollectionsKt.getLastIndex(list));
        }
    }

    private static List takeRunsPrefix(List runs, int maxChars) {
        int remaining = maxChars;
        List<TextRun> result = new ArrayList<>();
        for (Object item : runs) {
            if (remaining <= 0) {
                break;
            }
            TextRun run = (TextRun) item;
            String prefix = StringsKt.take(run.getText(), remaining);
            remaining -= prefix.length();
            result.add(TextRun.copyWithDefaults(run, prefix, null, false, false, false, false, null, 126, null));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static List resolveCachedFormattedRuns(String label) {
        return (List) cache.get(label, key -> parseText(label, (String) key));
    }

    public static final List parseText(String str, String unusedKey) {
        return MinecraftTextRenderer.parseFormattedString(ORPG_PATTERN.replace(str, "\u00a7"));
    }

    public static final CharSequence parseText(MatchResult match) {
        return NebulaRuntime.computeText(Double.parseDouble(match.getValue().replace(",", "")));
    }

    public static final List resolveItemsForFunction(Function1 callback, Object obj) {
        return (List) callback.invoke(obj);
    }

    public static final int computeCount(ScoreboardRenderConfig config, boolean accent, TextRun textRun) {
        return config.getScoreboardColorPalette().resolveCountForTextRun(textRun, accent);
    }

    public static final void processMutableLongStatePrimary(MutableLongState mutableLongState, long longVal) {
        mutableLongState.setLongValue(longVal);
    }

    public static final TextInsets resolveTextInsetsForRatio(float fontSize, float lineHeightFactor) {
        float halfExtra = (1.4F - lineHeightFactor) / 2.0F;
        return new TextInsets(
            ComposeUnits.dp(fontSize * (0.352F - halfExtra)),
            ComposeUnits.dp(fontSize * (0.35F - halfExtra)),
            null
        );
    }

    public static final TextInsets resolveTextInsetsForRatio(float snappedDp) {
        return new TextInsets(ComposeUnits.dp(0.0F), ComposeUnits.dp(snappedDp * 2.0F), null);
    }

    private static Modifier transformModifier(Modifier modifier, float cornerRadiusDp, float blurRadiusDp, float shadowAlpha) {
        return DrawModifierKt.drawBehind(
            modifier, (Function1) scope -> onRatio(cornerRadiusDp, shadowAlpha, blurRadiusDp, (DrawScope) scope)
        );
    }

    public static final Unit onRatio(float cornerRadiusDp, float shadowAlpha, float blurRadiusDp, DrawScope drawScope) {
        float cornerPx = ComposeGraphics.drawScopeToPx(drawScope, cornerRadiusDp);
        NebulaPaint paint = new NebulaPaint();
        paint.setColor_8_81llA(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), shadowAlpha));
        paint.setStrokeStyle(new NebulaBlurFilter(ComposeGraphics.drawScopeToPx(drawScope, blurRadiusDp) / 2.0F));

        long size = ComposeGraphics.drawScopeSize(drawScope);
        float width = Float.intBitsToFloat((int) (size >> 32));
        float height = Float.intBitsToFloat((int) (size & 4294967295L));
        Path clipPath = Path_nonAndroidKt.Path();
        ComposeGraphicsReflectBridge.Path_addRoundRect$default(
            clipPath, RoundRectKt.RoundRect(0.0F, 0.0F, width, height, cornerPx, cornerPx), null, 2, null
        );
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        ComposeGraphicsReflectBridge.Canvas_clipPath_mtrdD_E(
            canvas, clipPath, ComposeGraphicsReflectBridge.ClipOp$Companion_getDifference_rtfAjoo(ClipOp.Companion)
        );
        canvas.drawRoundRect(0.0F, 0.0F, width, height, cornerPx, cornerPx, paint);
        canvas.restore();
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(ScoreboardRenderConfig config, ScoreboardLineElement.Line line, Composer composer, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changed(line) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            CustomScoreboardSections.renderLineItem(line, config, composer, 14 & dirty);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        CustomScoreboardSections.renderDivider(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
        CustomScoreboardFeature.Style style, float outerPad, TextInsets headerInsets, TextInsets bodyInsets,
        TabListStateTracker.Sidebar sidebar, ScoreboardRenderConfig config, List elements, BoxScope boxScope,
        Composer composer, int idx
    ) {
        return CustomScoreboardSections.renderScoreboardBody(
            style, outerPad, headerInsets, bodyInsets, sidebar, config, elements, boxScope, composer, idx
        );
    }

    public static final Unit composeContentPrimary(
        CustomScoreboardFeature.Style style, float outerPad, TextInsets headerInsets, TextInsets bodyInsets,
        TabListStateTracker.Sidebar sidebar, ScoreboardRenderConfig config, List elements, BoxScope boxScope,
        Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionExtra(
                style,
                ComposableLambdaKt.rememberComposableLambda(
                    1090623443,
                    true,
                    (Function3) (scope, c, n) -> CustomScoreboardView.composeContent(
                        style, outerPad, headerInsets, bodyInsets, sidebar, config, elements,
                        (BoxScope) scope, (Composer) c, ((Number) n).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                48 | CustomScoreboardFeature.Style.COUNT
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Component component, ScoreboardRenderConfig config, int idx, Composer composer, int changed) {
        CustomScoreboardSections.renderHeader(component, config, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(
        ScoreboardLineElement.Line line, ScoreboardRenderConfig config, int idx, Composer composer, int changed
    ) {
        CustomScoreboardSections.renderLineItem(line, config, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(
        ScoreboardLineElement.Line line, ScoreboardRenderConfig config, int idx, Composer composer, int changed
    ) {
        CustomScoreboardSections.renderLineItem(line, config, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
        List runs, boolean accent, CustomScoreboardFeature.Direction direction, ScoreboardRenderConfig config,
        boolean isTitle, int idx, int defaults, Composer composer, int changed
    ) {
        CustomScoreboardSections.renderAlignedRuns(
            runs, accent, direction, config, isTitle, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(
        List runs, boolean accent, ScoreboardRenderConfig config, boolean isTitle, Modifier mod, TextAlign align,
        int idx, int defaults, Composer composer, int changed
    ) {
        CustomScoreboardSections.renderStyledRuns(
            runs, accent, config, isTitle, mod, align, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimaryAlt(
        List runs, boolean accent, ScoreboardRenderConfig config, boolean isTitle, Modifier mod, TextAlign align,
        int idx, int defaults, Composer composer, int changed
    ) {
        CustomScoreboardSections.renderStyledRuns(
            runs, accent, config, isTitle, mod, align, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(
        CustomScoreboardFeature.Style style, Function3 content, int idx, Composer composer, int changed
    ) {
        renderSectionExtra(style, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class MutableLongStateTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableLongState mutableLongState;

        public MutableLongStateTask(MutableLongState mutableLongState, Continuation continuation) {
            super(2, continuation);
            this.mutableLongState = mutableLongState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            if (this.label != 0 && this.label != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            do {
                Function1 tickCallback = number -> onMutableLongState(this.mutableLongState, KotlinReflectBridge.unboxLong(number));
                this.label = 1;
                if (MonotonicFrameClockKt.withFrameMillis(tickCallback, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } while (true);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MutableLongStateTask(this.mutableLongState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MutableLongStateTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onMutableLongState(MutableLongState state, long frameNanos) {
            CustomScoreboardView.processMutableLongStatePrimary(state, System.currentTimeMillis());
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ConsumerCallback implements Function1 {
        public final ScoreboardRenderConfig scoreboardRenderConfig;
        public final boolean enabled;
        public final DynamicTextContext dynamicTextContext;

        public ConsumerCallback(
            ScoreboardRenderConfig scoreboardRenderConfig, boolean enabled, DynamicTextContext dynamicTextContext
        ) {
            this.scoreboardRenderConfig = scoreboardRenderConfig;
            this.enabled = enabled;
            this.dynamicTextContext = dynamicTextContext;
        }

        public final long resolveTimestampForTextRun(TextRun textRun) {
            return this.scoreboardRenderConfig.getScoreboardColorPalette().resolveTimestampForTextRun(
                textRun, this.enabled, this.dynamicTextContext
            );
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveTimestampForTextRun((TextRun) obj));
        }
    }

    public static final class ScoreboardRenderConfig {
        public final CustomScoreboardFeature.Style context;
        public final ScoreboardColorPalette scoreboardColorPalette;
        public final TextStyle textStyle;
        public final float ratio;

        public ScoreboardRenderConfig(
            CustomScoreboardFeature.Style context,
            ScoreboardColorPalette scoreboardColorPalette,
            TextStyle textStyle,
            float ratio
        ) {
            this.context = context;
            this.scoreboardColorPalette = scoreboardColorPalette;
            this.textStyle = textStyle;
            this.ratio = ratio;
        }

        public ScoreboardRenderConfig(
            CustomScoreboardFeature.Style style,
            ScoreboardColorPalette scoreboardColorPalette,
            TextStyle textStyle,
            float ratio,
            DefaultConstructorMarker defaultMarker
        ) {
            this(style, scoreboardColorPalette, textStyle, ratio);
        }

        public final CustomScoreboardFeature.Style getContext() { return this.context; }
        public final ScoreboardColorPalette getScoreboardColorPalette() { return this.scoreboardColorPalette; }
        public final TextStyle getTextStyle() { return this.textStyle; }
        public final float getRatio() { return this.ratio; }

        public final boolean isReady() {
            return this.context.getNebulaOption() == CustomScoreboardFeature.NebulaOption.Minecraft;
        }

        public final TextInsets getTextInsets() {
            if (this.context.getModePrimary() == CustomScoreboardFeature.ModePrimary.Nebula) {
                return CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio() + 6.0F, 1.3F);
            }
            if (this.isReady()) {
                return CustomScoreboardView.resolveTextInsetsForRatio(this.ratio);
            }
            return CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio() + 2.0F, 1.4F);
        }

        public final TextInsets getTextInsetsPrimary() {
            if (this.isReady()) {
                return CustomScoreboardView.resolveTextInsetsForRatio(this.ratio);
            }
            return CustomScoreboardView.resolveTextInsetsForRatio(this.context.getRatio(), 1.4F);
        }
    }
}
