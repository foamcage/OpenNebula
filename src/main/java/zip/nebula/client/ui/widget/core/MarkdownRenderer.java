package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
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
import java.util.Collection;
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
import kotlin.jvm.functions.Function0;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.InlineMatch;
import zip.nebula.client.util.text.MarkdownSpanStyle;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MarkdownRenderer {
   public static final List INLINE_PATTERNS;

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderScrollableMarkdown(String str, Modifier modifier, ScrollState scrollState, Composer composer2, int idx, int defaultFlags) {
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
         byte sizeDp = (((index & 14) == 4) ? (byte) 1 : (byte) 0);
         Object obj = composer2.rememberedValue();
         byte sizeDp2 = 0;
         Object item2;
         if (((sizeDp) == 0) && obj != Composer.Companion.getEmpty()) {
            item2 = obj;
         } else {
            List list = parseMarkdownBlocks(str);
            composer2.updateRememberedValue(list);
            item2 = list;
         }

         List list2 = (List)item2;
         Modifier modifier2 = ComposeLayout.verticalScroll(modifier, scrollState, false, null, false, 14);
         sizeDp = 7;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         sizeDp2 = 48;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         Composer composer4 = composer2;
         composer2.startReplaceGroup(-84229483);
         Iterable iterable = list2;

         for (Object item : iterable) {
            MarkdownBlock markdownBlock = (MarkdownBlock)item;
            if (markdownBlock instanceof MarkdownBlock.Heading) {
               composer4.startReplaceGroup(1769849337);
               AnnotatedString annotatedString = formatInlineMarkdown(((MarkdownBlock.Heading)markdownBlock).getText(), composer4, 0);
               TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
               long color = ThemeColors.INSTANCE.onBackground(composer4, 6);

               long val = switch (((MarkdownBlock.Heading)markdownBlock).getLevel()) {
                  case 1 -> TextUnitKt.getSp(17);
                  case 2 -> TextUnitKt.getSp(15);
                  default -> TextUnitKt.getSp(14);
               };

               long val2 = switch (((MarkdownBlock.Heading)markdownBlock).getLevel()) {
                  case 1 -> TextUnitKt.getSp(23);
                  case 2 -> TextUnitKt.getSp(21);
                  default -> TextUnitKt.getSp(20);
               };
               ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                  annotatedString, null, color, null, val, null, null, null, 0L, null, null, val2, 0, false, 0, 0, null, null, body_medium_style, composer4, 0, 0, 260074
               );
               composer4.endReplaceGroup();
            } else if (markdownBlock instanceof MarkdownBlock.Paragraph) {
               composer4.startReplaceGroup(-1051268128);
               renderMarkdown(((MarkdownBlock.Paragraph)markdownBlock).getText(), null, composer4, 0, 2);
               composer4.endReplaceGroup();
            } else if (markdownBlock instanceof MarkdownBlock.Bullet) {
               composer4.startReplaceGroup(-1051265751);
               renderListItem("\u2022", ((MarkdownBlock.Bullet)markdownBlock).getText(), ((MarkdownBlock.Bullet)markdownBlock).getLevel(), composer4, 6);
               composer4.endReplaceGroup();
            } else if (markdownBlock instanceof MarkdownBlock.Numbered) {
               composer4.startReplaceGroup(-1051262024);
               renderListItem(
                  ((MarkdownBlock.Numbered)markdownBlock).getNumber() + ".",
                  ((MarkdownBlock.Numbered)markdownBlock).getText(),
                  ((MarkdownBlock.Numbered)markdownBlock).getLevel(),
                  composer4,
                  0
               );
               composer4.endReplaceGroup();
            } else if (markdownBlock instanceof MarkdownBlock.Quote) {
               composer4.startReplaceGroup(-1051257130);
               Modifier modifier4 = IntrinsicKt.height(Modifier.Companion, IntrinsicSize.Min);
               byte sizeDp3 = 8;
               androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp3));
               byte sizeDp4 = 54;
               androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
               MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer4, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
               ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy2, modifier4);
               RowScope rowScope = RowScopeInstance.INSTANCE;
               item2 = Modifier.Companion;
               byte sizeDp5 = 2;
               BoxKt.Box(
                  ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier)item2, ComposeUnits.dp((float)sizeDp5)), 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer4, 6), 0.65F), null, 2),
                  composer4,
                  0
               );
               AnnotatedString annotatedString2 = formatInlineMarkdown(((MarkdownBlock.Quote)markdownBlock).getText(), composer4, 0);
               Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
               TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
               long color2 = ThemeColors.INSTANCE.onSurface(composer4, 6);
               long sp = TextUnitKt.getSp(12);
               long sp2 = TextUnitKt.getSp(20);
               int index2 = ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion);
               ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                  annotatedString2,
                  modifier6,
                  color2,
                  null,
                  sp,
                  ComposeTextUnitReflectBridge.FontStyle_box_impl(index2),
                  null,
                  null,
                  0L,
                  null,
                  null,
                  sp2,
                  0,
                  false,
                  0,
                  0,
                  null,
                  null,
                  body_style,
                  composer4,
                  24576,
                  48,
                  260040
               );
               composer4.endNode();
               composer4.endReplaceGroup();
            } else if (markdownBlock instanceof MarkdownBlock.Code) {
               composer4.startReplaceGroup(1771646376);
               String text = ((MarkdownBlock.Code)markdownBlock).getText();
               item2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer4, 6), 0.05F), null, 2);
               byte sizeDp6 = 1;
               item2 = ComposeGraphics.border((Modifier)item2, ComposeUnits.dp((float)sizeDp6), ThemeColors.INSTANCE.divider(composer4, 6), NebulaUiPrimitives.getCORNER_SHAPE());
               sizeDp6 = 10;
               float dpSize = ComposeUnits.dp((float)sizeDp6);
               sizeDp6 = 8;
               Modifier modifier7 = ComposeLayout.paddingHV((Modifier)item2, dpSize, ComposeUnits.dp((float)sizeDp6));
               TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
               long color3 = ThemeColors.INSTANCE.onBackground(composer4, 6);
               long sp3 = TextUnitKt.getSp(12);
               long sp4 = TextUnitKt.getSp(18);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  text, modifier7, color3, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, mono_style, composer4, 24576, 48, 129000
               );
               composer4.endReplaceGroup();
            } else if (Objects.equals(markdownBlock, MarkdownBlock.Rule.INSTANCE)) {
               composer4.startReplaceGroup(-1051208876);
               item2 = Modifier.Companion;
               byte sizeDp7 = 4;
               NebulaUiPrimitives.renderSection(
                  ComposeLayout.paddingHVDefault((Modifier)item2, 0.0F, ComposeUnits.dp((float)sizeDp7), 1),
                  composer4,
                  6,
                  0
               );
               composer4.endReplaceGroup();
            } else {
               if (!Objects.equals(markdownBlock, MarkdownBlock.Space.INSTANCE)) {
                  composer4.startReplaceGroup(-1051286541);
                  composer4.endReplaceGroup();
                  throw new NoWhenBranchMatchedException();
               }

               composer4.startReplaceGroup(-1051206048);
               item2 = Modifier.Companion;
               byte sizeDp8 = 2;
               SpacerKt.Spacer(ComposeLayout.height((Modifier)item2, ComposeUnits.dp((float)sizeDp8)), composer4, 6);
               composer4.endReplaceGroup();
            }
         }

         composer4.endReplaceGroup();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         final androidx.compose.foundation.ScrollState captured2 = scrollState;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MarkdownRenderer.recomposeScrollableMarkdown(str, captured1, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderMarkdown(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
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
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
         long sp = TextUnitKt.getSp(12);
         long sp2 = TextUnitKt.getSp(20);
         ComposeUiReflectBridge.TextKt_Text_Z58ophY(
            annotatedString, modifier, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, null, body_style, composer2, 24576 | 112 & index, 48, 260072
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured3 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MarkdownRenderer.recomposeMarkdown(str, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderListItem(String str, String str2, int idx, Composer composer2, int changed) {
      composer2 = composer2.startRestartGroup(284004445);
      int index = changed;
      if ((changed & 6) == 0) {
         index = changed | (composer2.changed(str) ? 4 : 2);
      }

      if ((changed & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((changed & 384) == 0) {
         index |= composer2.changed(idx) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         Modifier Companion = Modifier.Companion;
         int index2 = idx * 14;
         byte sizeDp = 0;
         Modifier modifier = ComposeLayout.paddingLTRB(Companion, ComposeUnits.dp((float)index2), 0.0F, 0.0F, 0.0F, 14);
         sizeDp = 8;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color = ThemeColors.INSTANCE.primary(composer2, 6);
         long sp = TextUnitKt.getSp(12);
         long sp2 = TextUnitKt.getSp(20);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002
         );
         renderMarkdown(str2, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 14 & index >> 3, 0);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MarkdownRenderer.recomposeListItem(str, str2, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final List parseMarkdownBlocks(String str) {
      List list = StringsKt.lines(
         KotlinStdlib.replaceChar(str.replace("\r\n", "\n"), '\r', '\n', false, 4)
      );
      List list2 = new ArrayList();

      for (int i = 0; i < list.size(); i++) {
         String text = (String)list.get(i);
         String text2 = StringsKt.trim(text).toString();
         if (text2.startsWith("```")) {
            List list3 = new ArrayList();
            i++;

            while (
               i < list.size() && !StringsKt.trim((String)list.get(i)).toString().startsWith("```")
            ) {
               list3.add(list.get(i));
               i++;
            }

            list2.add(new MarkdownBlock.Code(KotlinStringUtils.joinToString(list3, "\n")));
         } else if (text2.length() == 0) {
            if (!Objects.equals(CollectionsKt.lastOrNull(list2), MarkdownBlock.Space.INSTANCE)) {
               list2.add(MarkdownBlock.Space.INSTANCE);
            }
         } else {
            CharSequence text3 = text2;
            if (new Regex("^([-*_])\\1{2,}$").matches(text3)) {
               list2.add(MarkdownBlock.Rule.INSTANCE);
            } else if (!KotlinReflectBridge.StringsKt_startsWith$default_2(text2, '#', false, 2, null)) {
               text3 = text2;
               if (new Regex("^[-*+]\\s+.*").matches(text3)) {
                  Collection collection = list2;
                  CharSequence text4 = text2;
                  Regex regex = new Regex("^[-*+]\\s+");
                  String text5 = "";
                  collection.add(new MarkdownBlock.Bullet(regex.replaceFirst(text4, text5), countLeadingIndent(text)));
               } else {
                  text3 = text2;
                  if (new Regex("^\\d+[.)]\\s+.*").matches(text3)) {
                     MatchResult match = KotlinStringUtils.regexFind(new Regex("^(\\d+)[.)]\\s+(.*)"), text2);
                     list2.add(
                        new MarkdownBlock.Numbered((String)match.getGroupValues().get(1), (String)match.getGroupValues().get(2), countLeadingIndent(text))
                     );
                  } else if (KotlinReflectBridge.StringsKt_startsWith$default_2(text2, '>', false, 2, null)) {
                     list2.add(new MarkdownBlock.Quote(StringsKt.trimStart(StringsKt.drop(text2, 1)).toString()));
                  } else {
                     list2.add(new MarkdownBlock.Paragraph(text2));
                  }
               }
            } else {
               String text6 = text2;
               int idx = 0;
               int count = text2.length();

               String text7 = text6;
               for (; idx < count; idx++) {
                  if (text6.charAt(idx) != '#') {
                     text7 = text6.substring(0, idx);
                     break;
                  }
               }

               int index = RangesKt.coerceAtMost(text7.length(), 6);
               text6 = StringsKt.trimStart(StringsKt.drop(text2, index)).toString();
               list2.add(new MarkdownBlock.Heading(index, text6));
            }
         }
      }

      if (!list2.isEmpty()) {
         ListIterator listIterator = list2.listIterator(list2.size());

         while (listIterator.hasPrevious()) {
            MarkdownBlock markdownBlock = (MarkdownBlock)listIterator.previous();
            if (!Objects.equals(markdownBlock, MarkdownBlock.Space.INSTANCE)) {
               return CollectionsKt.take(list2, listIterator.nextIndex() + 1);
            }
         }
      }

      return CollectionsKt.emptyList();
   }

   private static final int countLeadingIndent(String str) {
      CharSequence text = str;
      int idx = 0;
      int count = text.length();

      int index;
      index = -1;
      for (; idx < count; idx++) {

         char ch = text.charAt(idx);
         if (!CharsKt.isWhitespace(ch)) {
            index = idx;
            break;
         }

         }

      return RangesKt.coerceAtMost(RangesKt.coerceAtLeast(index, 0) / 2, 3);
   }

   @Composable
   private static final AnnotatedString formatInlineMarkdown(String str, Composer composer, int idx) {
      long color = ThemeColors.INSTANCE.primary(composer, 6);
      long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
      long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
      boolean flag = ((idx & 14 ^ 6) > 4 && composer.changed(str) || (idx & 6) == 4) | composer.changed(color) | composer.changed(color2) | composer.changed(color3);
      Object obj = composer.rememberedValue();
      Object item2;
      if (!flag && obj != Composer.Companion.getEmpty()) {
         item2 = (Builder)obj;
      } else {
         Builder builder = KotlinReflectBridge.newSynthetic(Builder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
         Builder builder2 = builder;
         int index = 0;

         while (index < str.length()) {
            Iterable iterable = INLINE_PATTERNS;
            Collection list = new ArrayList();
            int index2 = 0;

            for (Object item : iterable) {
               Pair pair = (Pair)item;
               MarkdownSpanStyle markdownSpanStyle = (MarkdownSpanStyle)pair.component1();
               Regex regex = (Regex)pair.component2();
               item2 = regex.find(str, index);
               if (item2 != null) {
                  MatchResult match = (MatchResult)item2;
                  item2 = new InlineMatch(markdownSpanStyle, match);
               } else {
                  item2 = null;
               }

               if (item2 != null) {
                  InlineMatch inlineMatch = (InlineMatch)item2;
                  list.add(inlineMatch);
               }
            }

            item2 = (List)list;
            Comparator inlineMatchStartComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         InlineMatch cmpInlineMatch = (InlineMatch)_cmpA1;
         Comparable cmpFirst = cmpInlineMatch.getMatch().getRange().getFirst();
         cmpInlineMatch = (InlineMatch)_cmpB1;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, cmpInlineMatch.getMatch().getRange().getFirst());
      });
            InlineMatch inlineMatch2 = (InlineMatch)CollectionsKt.minWithOrNull((Iterable)item2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (inlineMatchStartComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            InlineMatch cmpInlineMatch2 = (InlineMatch)_cmpA2;
            Comparable cmpComparable2 = cmpInlineMatch2.getKind().ordinal();
            cmpInlineMatch2 = (InlineMatch)_cmpB2;
            Comparable cmpComparable22 = cmpComparable2;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, cmpInlineMatch2.getKind().ordinal());
         }

         return cmpIdx2;
      }));
            if (inlineMatch2 == null) {
               builder2.append(str.substring(index));
               break;
            }

            builder2.append(str.substring(index, inlineMatch2.getMatch().getRange().getFirst()));
            List groups = inlineMatch2.getMatch().getGroupValues();
            switch (inlineMatch2.getKind()) {
               case LINK:
                  Builder builder3 = builder2;
                  SpanStyle spanStyle = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", color, 0L, null, null, null, null, null, 0L, null, null, null, 0L, TextDecoration.Companion.getUnderline(), null, null, null, 61438, null);
                  boolean matched = false;
                  index2 = builder2.pushStyle(spanStyle);

                  try {
                     builder3.append((String)groups.get(1));
                     break;
                  } finally {
                     builder2.pop(index2);
                  }
               case BOLD:
                  Builder builder4 = builder2;
                  FontWeight semiBold = FontWeight.Companion.getSemiBold();
                  SpanStyle spanStyle2 = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", color2, 0L, semiBold, null, null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65530, null);
                  boolean matched2 = false;
                  index2 = builder2.pushStyle(spanStyle2);

                  try {
                     item2 = builder4;
                     CharSequence text = (CharSequence)groups.get(1);
                     Object item3;
                     if (text.length() == 0) {
                        item3 = (String)groups.get(2);
                        item2 = builder4;
                     } else {
                        item3 = text;
                     }

                     ((Builder)item2).append((String)item3);
                     break;
                  } finally {
                     builder2.pop(index2);
                  }
               case CODE:
                  Builder builder5 = builder2;
                  FontFamily fontFamily = NebulaTypography.INSTANCE.getMONO_STYLE().getFontFamily();
                  SpanStyle spanStyle3 = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", color2, 0L, null, null, null, fontFamily, null, 0L, null, null, null, color3, null, null, null, null, 63454, null);
                  boolean matched3 = false;
                  index2 = builder2.pushStyle(spanStyle3);

                  try {
                     builder5.append((String)groups.get(1));
                     break;
                  } finally {
                     builder2.pop(index2);
                  }
               case STRIKE:
                  Builder builder6 = builder2;
                  SpanStyle spanStyle4 = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, TextDecoration.Companion.getLineThrough(), null, null, null, 61439, null);
                  boolean matched4 = false;
                  index2 = builder2.pushStyle(spanStyle4);

                  try {
                     builder6.append((String)groups.get(1));
                     break;
                  } finally {
                     builder2.pop(index2);
                  }
               case ITALIC:
                  Builder builder7 = builder2;
                  SpanStyle spanStyle5 = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0L, 0L, null, ComposeTextUnitReflectBridge.FontStyle_box_impl(ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion)), null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65527, null);
                  boolean matched5 = false;
                  index2 = builder2.pushStyle(spanStyle5);

                  try {
                     item2 = builder7;
                     CharSequence text2 = (CharSequence)groups.get(1);
                     Object item4;
                     if (text2.length() == 0) {
                        item4 = (String)groups.get(2);
                        item2 = builder7;
                     } else {
                        item4 = text2;
                     }

                     ((Builder)item2).append((String)item4);
                     break;
                  } finally {
                     builder2.pop(index2);
                  }
               default:
                  throw new NoWhenBranchMatchedException();
            }

            index = inlineMatch2.getMatch().getRange().getLast() + 1;
         }

         AnnotatedString annotatedString = builder.toAnnotatedString();
         composer.updateRememberedValue(annotatedString);
         item2 = annotatedString;
      }

      return (AnnotatedString)item2;
   }

   public static final Unit recomposeScrollableMarkdown(String str, Modifier modifier, ScrollState scrollState, int idx, int index, Composer composer, int changed) {
      renderScrollableMarkdown(str, modifier, scrollState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeMarkdown(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderMarkdown(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeListItem(String str, String str2, int idx, int index, Composer composer, int changed) {
      renderListItem(str, str2, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
      return Unit.INSTANCE;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(MarkdownSpanStyle.LINK, new Regex("\\[([^]]+)]\\(([^)]+)\\)")),
         TuplesKt.to(MarkdownSpanStyle.BOLD, new Regex("\\*\\*(.+?)\\*\\*|__(.+?)__")),
         TuplesKt.to(MarkdownSpanStyle.CODE, new Regex("`([^`]+)`")),
         TuplesKt.to(MarkdownSpanStyle.STRIKE, new Regex("~~(.+?)~~")),
         TuplesKt.to(MarkdownSpanStyle.ITALIC, new Regex("(?<!\\*)\\*([^*]+)\\*(?!\\*)|(?<!_)_([^_]+)_(?!_)"))
      };
      INLINE_PATTERNS = CollectionsKt.listOf(pairs);
   }


   

}
