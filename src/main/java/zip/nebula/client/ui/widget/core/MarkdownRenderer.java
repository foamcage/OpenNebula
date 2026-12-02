package zip.nebula.client.ui.widget.core;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.AnnotatedString.Builder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.InlineMatch;
import zip.nebula.client.util.text.MarkdownSpanStyle;

public final class MarkdownRenderer {

    public static final List INLINE_PATTERNS;

    private static final Regex RULE_REGEX = new Regex("^([-*_])\\1{2,}$");

    private static final Regex BULLET_MATCH_REGEX = new Regex("^[-*+]\\s+.*");

    private static final Regex BULLET_PREFIX_REGEX = new Regex("^[-*+]\\s+");

    private static final Regex NUMBERED_MATCH_REGEX = new Regex("^\\d+[.)]\\s+.*");

    private static final Regex NUMBERED_EXTRACT_REGEX = new Regex("^(\\d+)[.)]\\s+(.*)");

    private static final Comparator<InlineMatch> INLINE_MATCH_COMPARATOR = (a, b) -> {
        int startCmp = ComparisonsKt.compareValues(
            a.getMatch().getRange().getFirst(), b.getMatch().getRange().getFirst()
        );
        if (startCmp != 0) {
            return startCmp;
        }
        return ComparisonsKt.compareValues(a.getKind().ordinal(), b.getKind().ordinal());
    };

    private static final String SPAN_STYLE_DESC =
        "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;"
            + "Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;"
            + "Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;J"
            + "Landroidx/compose/ui/text/style/BaselineShift;"
            + "Landroidx/compose/ui/text/style/TextGeometricTransform;"
            + "Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;"
            + "Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;"
            + "Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V";

    static {
        Pair[] pairs = new Pair[] {
            TuplesKt.to(MarkdownSpanStyle.LINK, new Regex("\\[([^]]+)]\\(([^)]+)\\)")),
            TuplesKt.to(MarkdownSpanStyle.BOLD, new Regex("\\*\\*(.+?)\\*\\*|__(.+?)__")),
            TuplesKt.to(MarkdownSpanStyle.CODE, new Regex("`([^`]+)`")),
            TuplesKt.to(MarkdownSpanStyle.STRIKE, new Regex("~~(.+?)~~")),
            TuplesKt.to(MarkdownSpanStyle.ITALIC, new Regex("(?<!\\*)\\*([^*]+)\\*(?!\\*)|(?<!_)_([^_]+)_(?!_)"))
        };
        INLINE_PATTERNS = CollectionsKt.listOf(pairs);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderScrollableMarkdown(
        String str, Modifier modifier, ScrollState scrollState, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-856829050);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(scrollState) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
                    index &= -897;
                }
            }
            composer2.endDefaults();
            boolean strChanged = (index & 14) == 4;
            Object cachedBlocks = composer2.rememberedValue();
            List blocks;
            if (!strChanged && cachedBlocks != Composer.Companion.getEmpty()) {
                blocks = (List) cachedBlocks;
            } else {
                blocks = parseMarkdownBlocks(str);
                composer2.updateRememberedValue(blocks);
            }
            Modifier scrollMod = ComposeLayout.verticalScroll(modifier, scrollState, false, null, false, 14);
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(7.0F));
            byte colMask = 48;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, Alignment.Companion.getStart(), composer2, 14 & colMask >> 3 | 112 & colMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, scrollMod);
            composer2.startReplaceGroup(-84229483);
            for (Object item : blocks) {
                MarkdownBlock block = (MarkdownBlock) item;
                if (block instanceof MarkdownBlock.Heading heading) {
                    composer2.startReplaceGroup(1769849337);
                    AnnotatedString headingText = formatInlineMarkdown(heading.getText(), composer2, 0);
                    long fontSize = switch (heading.getLevel()) {
                        case 1 -> TextUnitKt.getSp(17);
                        case 2 -> TextUnitKt.getSp(15);
                        default -> TextUnitKt.getSp(14);
                    };
                    long lineHeight = switch (heading.getLevel()) {
                        case 1 -> TextUnitKt.getSp(23);
                        case 2 -> TextUnitKt.getSp(21);
                        default -> TextUnitKt.getSp(20);
                    };
                    ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                        headingText, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null,
                        fontSize, null, null, null, 0L, null, null, lineHeight, 0, false, 0, 0,
                        null, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        composer2, 0, 0, 260074
                    );
                    composer2.endReplaceGroup();
                } else if (block instanceof MarkdownBlock.Paragraph paragraph) {
                    composer2.startReplaceGroup(-1051268128);
                    renderMarkdown(paragraph.getText(), null, composer2, 0, 2);
                    composer2.endReplaceGroup();
                } else if (block instanceof MarkdownBlock.Bullet bullet) {
                    composer2.startReplaceGroup(-1051265751);
                    renderListItem("\u2022", bullet.getText(), bullet.getLevel(), composer2, 6);
                    composer2.endReplaceGroup();
                } else if (block instanceof MarkdownBlock.Numbered numbered) {
                    composer2.startReplaceGroup(-1051262024);
                    renderListItem(
                        numbered.getNumber() + ".", numbered.getText(), numbered.getLevel(), composer2, 0
                    );
                    composer2.endReplaceGroup();
                } else if (block instanceof MarkdownBlock.Quote quote) {
                    composer2.startReplaceGroup(-1051257130);
                    Modifier quoteRowMod = IntrinsicKt.height(Modifier.Companion, IntrinsicSize.Min);
                    byte rowMask = 54;
                    MeasurePolicy quoteRowPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                        Alignment.Companion.getTop(),
                        composer2,
                        14 & rowMask >> 3 | 112 & rowMask >> 3
                    );
                    ComposeLayoutHelpers.beginLayoutNode(composer2, quoteRowPolicy, quoteRowMod);
                    RowScope rowScope = RowScopeInstance.INSTANCE;
                    BoxKt.Box(
                        ComposeGraphics.backgroundDefault(
                            ComposeLayout.fillMaxHeight(
                                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), 0.0F, 1
                            ),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.65F),
                            null,
                            2
                        ),
                        composer2,
                        0
                    );
                    AnnotatedString quoteText = formatInlineMarkdown(quote.getText(), composer2, 0);
                    int italicCode = ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(
                        FontStyle.Companion
                    );
                    ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                        quoteText,
                        ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                        ThemeColors.INSTANCE.onSurface(composer2, 6),
                        null,
                        TextUnitKt.getSp(12),
                        ComposeTextUnitReflectBridge.FontStyle_box_impl(italicCode),
                        null, null, 0L, null, null, TextUnitKt.getSp(20),
                        0, false, 0, 0, null, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(),
                        composer2, 24576, 48, 260040
                    );
                    composer2.endNode();
                    composer2.endReplaceGroup();
                } else if (block instanceof MarkdownBlock.Code codeBlock) {
                    composer2.startReplaceGroup(1771646376);
                    Modifier codeMod = ComposeLayout.paddingHV(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                                ),
                                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                                null,
                                2
                            ),
                            ComposeUnits.dp(1.0F),
                            ThemeColors.INSTANCE.divider(composer2, 6),
                            NebulaUiPrimitives.getCORNER_SHAPE()
                        ),
                        ComposeUnits.dp(10.0F),
                        ComposeUnits.dp(8.0F)
                    );
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        codeBlock.getText(), codeMod, ThemeColors.INSTANCE.onBackground(composer2, 6),
                        null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(18),
                        0, false, 0, 0, null, NebulaTypography.INSTANCE.getMONO_STYLE(),
                        composer2, 24576, 48, 129000
                    );
                    composer2.endReplaceGroup();
                } else if (Objects.equals(block, MarkdownBlock.Rule.INSTANCE)) {
                    composer2.startReplaceGroup(-1051208876);
                    NebulaUiPrimitives.renderSection(
                        ComposeLayout.paddingHVDefault(Modifier.Companion, 0.0F, ComposeUnits.dp(4.0F), 1),
                        composer2, 6, 0
                    );
                    composer2.endReplaceGroup();
                } else if (Objects.equals(block, MarkdownBlock.Space.INSTANCE)) {
                    composer2.startReplaceGroup(-1051206048);
                    SpacerKt.Spacer(
                        ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1051286541);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured1 = modifier;
            final ScrollState captured2 = scrollState;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeScrollableMarkdown(
                str, captured1, captured2, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderMarkdown(
        String str, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-342288905);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            AnnotatedString annotatedString = formatInlineMarkdown(str, composer2, 14 & index);
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                annotatedString, modifier, ThemeColors.INSTANCE.onSurface(composer2, 6), null,
                TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(20),
                0, false, 0, 0, null, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 24576 | 112 & index, 48, 260072
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured3 = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeMarkdown(
                str, captured3, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderListItem(
        String marker, String text, int indentLevel, Composer composer2, int changed
    ) {
        composer2 = composer2.startRestartGroup(284004445);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(marker) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(text) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(indentLevel) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier rowMod = ComposeLayout.paddingLTRB(
                Modifier.Companion, ComposeUnits.dp((float) (indentLevel * 14)), 0.0F, 0.0F, 0.0F, 14
            );
            byte mask = 48;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getTop(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                marker, null, ThemeColors.INSTANCE.primary(composer2, 6), null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, TextUnitKt.getSp(20), 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576 | 14 & index, 48, 129002
            );
            renderMarkdown(
                text, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                composer2, 14 & index >> 3, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeListItem(
                marker, text, indentLevel, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static List<MarkdownBlock> parseMarkdownBlocks(String rawMarkdown) {
        String normalized = KotlinStdlib.replaceChar(rawMarkdown.replace("\r\n", "\n"), '\r', '\n', false, 4);
        List<String> lines = StringsKt.lines(normalized);
        List<MarkdownBlock> blocks = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String rawLine = lines.get(i);
            String trimmed = StringsKt.trim(rawLine).toString();
            if (trimmed.startsWith("```")) {
                List<String> codeLines = new ArrayList<>();
                i++;
                while (i < lines.size() && !StringsKt.trim(lines.get(i)).toString().startsWith("```")) {
                    codeLines.add(lines.get(i));
                    i++;
                }
                blocks.add(new MarkdownBlock.Code(KotlinStringUtils.joinToString(codeLines, "\n")));
            } else if (trimmed.isEmpty()) {
                if (!Objects.equals(CollectionsKt.lastOrNull(blocks), MarkdownBlock.Space.INSTANCE)) {
                    blocks.add(MarkdownBlock.Space.INSTANCE);
                }
            } else {
                blocks.add(parseSingleLineBlock(rawLine, trimmed));
            }
        }
        return trimTrailingSpaceBlocks(blocks);
    }

    private static MarkdownBlock parseSingleLineBlock(String rawLine, String trimmed) {
        if (RULE_REGEX.matches(trimmed)) {
            return MarkdownBlock.Rule.INSTANCE;
        }
        if (KotlinReflectBridge.StringsKt_startsWith$default_2(trimmed, '#', false, 2, null)) {
            return parseHeadingBlock(trimmed);
        }
        if (BULLET_MATCH_REGEX.matches(trimmed)) {
            return new MarkdownBlock.Bullet(
                BULLET_PREFIX_REGEX.replaceFirst(trimmed, ""), countLeadingIndent(rawLine)
            );
        }
        if (NUMBERED_MATCH_REGEX.matches(trimmed)) {
            MatchResult match = KotlinStringUtils.regexFind(NUMBERED_EXTRACT_REGEX, trimmed);
            return new MarkdownBlock.Numbered(
                match.getGroupValues().get(1),
                match.getGroupValues().get(2),
                countLeadingIndent(rawLine)
            );
        }
        if (KotlinReflectBridge.StringsKt_startsWith$default_2(trimmed, '>', false, 2, null)) {
            return new MarkdownBlock.Quote(StringsKt.trimStart(StringsKt.drop(trimmed, 1)).toString());
        }
        return new MarkdownBlock.Paragraph(trimmed);
    }

    private static MarkdownBlock.Heading parseHeadingBlock(String trimmed) {
        int hashCount = trimmed.length();
        for (int idx = 0; idx < trimmed.length(); idx++) {
            if (trimmed.charAt(idx) != '#') {
                hashCount = idx;
                break;
            }
        }
        int level = RangesKt.coerceAtMost(hashCount, 6);
        String headingText = StringsKt.trimStart(StringsKt.drop(trimmed, level)).toString();
        return new MarkdownBlock.Heading(level, headingText);
    }

    private static List<MarkdownBlock> trimTrailingSpaceBlocks(List<MarkdownBlock> blocks) {
        if (blocks.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        ListIterator<MarkdownBlock> iterator = blocks.listIterator(blocks.size());
        while (iterator.hasPrevious()) {
            MarkdownBlock block = iterator.previous();
            if (!Objects.equals(block, MarkdownBlock.Space.INSTANCE)) {
                return CollectionsKt.take(blocks, iterator.nextIndex() + 1);
            }
        }
        return CollectionsKt.emptyList();
    }

    private static int countLeadingIndent(String rawLine) {
        int firstNonWs = -1;
        for (int idx = 0; idx < rawLine.length(); idx++) {
            if (!CharsKt.isWhitespace(rawLine.charAt(idx))) {
                firstNonWs = idx;
                break;
            }
        }
        return RangesKt.coerceAtMost(RangesKt.coerceAtLeast(firstNonWs, 0) / 2, 3);
    }

    @Composable
    private static AnnotatedString formatInlineMarkdown(String str, Composer composer, int idx) {
        long linkColor = ThemeColors.INSTANCE.primary(composer, 6);
        long emphasisColor = ThemeColors.INSTANCE.onBackground(composer, 6);
        long codeBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
        boolean strDirty = ((idx & 14 ^ 6) > 4 && composer.changed(str)) || (idx & 6) == 4;
        boolean dirty = strDirty
            | composer.changed(linkColor)
            | composer.changed(emphasisColor)
            | composer.changed(codeBgColor);
        Object cached = composer.rememberedValue();
        if (!dirty && cached != Composer.Companion.getEmpty()) {
            return (AnnotatedString) cached;
        }
        AnnotatedString built = buildInlineAnnotatedString(str, linkColor, emphasisColor, codeBgColor);
        composer.updateRememberedValue(built);
        return built;
    }

    private static AnnotatedString buildInlineAnnotatedString(
        String str, long linkColor, long emphasisColor, long codeBgColor
    ) {
        Builder builder = KotlinReflectBridge.newSynthetic(
            Builder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null
        );
        int cursor = 0;
        while (cursor < str.length()) {
            InlineMatch nextMatch = findNextInlineMatch(str, cursor);
            if (nextMatch == null) {
                builder.append(str.substring(cursor));
                break;
            }
            builder.append(str.substring(cursor, nextMatch.getMatch().getRange().getFirst()));
            appendStyledInlineMatch(builder, nextMatch, linkColor, emphasisColor, codeBgColor);
            cursor = nextMatch.getMatch().getRange().getLast() + 1;
        }
        return builder.toAnnotatedString();
    }

    private static InlineMatch findNextInlineMatch(String str, int startIndex) {
        List<InlineMatch> candidates = new ArrayList<>();
        for (Object item : INLINE_PATTERNS) {
            Pair pair = (Pair) item;
            MarkdownSpanStyle kind = (MarkdownSpanStyle) pair.component1();
            Regex regex = (Regex) pair.component2();
            MatchResult match = regex.find(str, startIndex);
            if (match != null) {
                candidates.add(new InlineMatch(kind, match));
            }
        }
        return CollectionsKt.minWithOrNull(candidates, INLINE_MATCH_COMPARATOR);
    }

    private static void appendStyledInlineMatch(
        Builder builder, InlineMatch inlineMatch, long linkColor, long emphasisColor, long codeBgColor
    ) {
        List<String> groups = inlineMatch.getMatch().getGroupValues();
        SpanStyle style = createInlineSpanStyle(inlineMatch.getKind(), linkColor, emphasisColor, codeBgColor);
        String content = switch (inlineMatch.getKind()) {
            case BOLD, ITALIC -> groups.get(1).isEmpty() ? groups.get(2) : groups.get(1);
            case LINK, CODE, STRIKE -> groups.get(1);
        };
        int styleIdx = builder.pushStyle(style);
        try {
            builder.append(content);
        } finally {
            builder.pop(styleIdx);
        }
    }

    private static SpanStyle createInlineSpanStyle(
        MarkdownSpanStyle kind, long linkColor, long emphasisColor, long codeBgColor
    ) {
        return switch (kind) {
            case LINK -> KotlinReflectBridge.newSynthetic(
                SpanStyle.class, SPAN_STYLE_DESC, linkColor, 0L, null, null, null, null, null, 0L,
                null, null, null, 0L, TextDecoration.Companion.getUnderline(), null, null, null, 61438, null
            );
            case BOLD -> KotlinReflectBridge.newSynthetic(
                SpanStyle.class, SPAN_STYLE_DESC, emphasisColor, 0L, FontWeight.Companion.getSemiBold(),
                null, null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65530, null
            );
            case CODE -> {
                FontFamily monoFamily = NebulaTypography.INSTANCE.getMONO_STYLE().getFontFamily();
                yield KotlinReflectBridge.newSynthetic(
                    SpanStyle.class, SPAN_STYLE_DESC, emphasisColor, 0L, null, null, null, monoFamily,
                    null, 0L, null, null, null, codeBgColor, null, null, null, null, 63454, null
                );
            }
            case STRIKE -> KotlinReflectBridge.newSynthetic(
                SpanStyle.class, SPAN_STYLE_DESC, 0L, 0L, null, null, null, null, null, 0L,
                null, null, null, 0L, TextDecoration.Companion.getLineThrough(), null, null, null, 61439, null
            );
            case ITALIC -> {
                Object italicBox = ComposeTextUnitReflectBridge.FontStyle_box_impl(
                    ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion)
                );
                yield KotlinReflectBridge.newSynthetic(
                    SpanStyle.class, SPAN_STYLE_DESC, 0L, 0L, null, italicBox, null, null, null, 0L,
                    null, null, null, 0L, null, null, null, null, 65527, null
                );
            }
        };
    }

    public static final Unit recomposeScrollableMarkdown(
        String str, Modifier modifier, ScrollState scrollState, int idx, int index, Composer composer, int changed
    ) {
        renderScrollableMarkdown(
            str, modifier, scrollState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit recomposeMarkdown(
        String str, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderMarkdown(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeListItem(
        String str, String str2, int idx, int index, Composer composer, int changed
    ) {
        renderListItem(str, str2, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }
}
