package zip.nebula.client.feature.hunting;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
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
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.facade.ComposeInteraction;
public final class AttributeMaxerHudOverlay {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderAttributeMaxer(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1660194465);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            AttributeMaxerFeature.ShardItem shardItem = AttributeMaxerFeature.INSTANCE.getShardItem();
            int index = AttributeMaxerFeature.INSTANCE.getActiveItems().size() + (shardItem != null ? 1 : 0);
            int count = AttributeMaxerFeature.INSTANCE.getItems().size();
            long color = ColorKt.Color(4291269354L);
            String text = AttributeMaxerFeature.INSTANCE.getText();
            MacroHudComponents.renderSection("Attribute Maxer", "diamond_sword.png", null, text, color, null, null, 0.0F, true, false, ComposableLambdaKt.rememberComposableLambda(-380093952, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AttributeMaxerHudOverlay.renderAttributeMaxer(index, count, shardItem, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 100687926, 6, 740);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AttributeMaxerHudOverlay.renderAttributeMaxer(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final int resolveMaxerHud(int idx) {
        return idx;
    }

    public static final int resolveMaxerHudNow(int idx) {
        return -idx;
    }

    public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        return AnimatedContentKt.togetherWith(ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(null, ((kotlin.jvm.functions.Function1) number -> AttributeMaxerHudOverlay.resolveMaxerHud(KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(null, ((kotlin.jvm.functions.Function1) number -> AttributeMaxerHudOverlay.resolveMaxerHudNow(KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAttributeMaxer(AttributeMaxerFeature.ShardItem shardItem, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = shardItem != null ? shardItem.getName() : null;
            Object obj = null;
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                String text = str;
                Function1 callback = animatedContentTransitionScope -> AttributeMaxerHudOverlay.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                str = text;
                obj = item2;
                composer.updateRememberedValue(callback);
                item = callback;
            } else {
                item = cachedValue;
            }
            AnimatedContentKt.AnimatedContent(str, (Modifier) obj, (Function1) item, null, "TargetText", null, AttributeMaxerHudOverlay.TargetTextContent.INSTANCE.getComposableContent(), composer, 1597824, 42);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAttributeMaxer(int idx, int offset, AttributeMaxerFeature.ShardItem shardItem, ColumnScope columnScope2, Composer composer2, int changed) {
        List list = null;
        HudStat[] hudStats = null;
        int index = 0;
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            HudStat[] hudStats2;
            String str;
            HudStat[] hudStats3;
            byte sizeDp;
            String text;
            label30: {
                String text2 = "%,d";
                Object[] objs = new Object[] { idx };
                MacroHudComponents.renderSection("Shards Left", String.format(text2, objs), 0L, composer2, 6, 4);
                MacroHudComponents.renderSectionSecondary("Current Target", ComposableLambdaKt.rememberComposableLambda(599308290, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AttributeMaxerHudOverlay.renderAttributeMaxer(shardItem, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                hudStats2 = new HudStat[2];
                String text3 = "%,d";
                Object[] objs2 = new Object[] { offset };
                hudStats2[0] = new HudStat("Found", String.format(text3, objs2));
                hudStats3 = hudStats2;
                sizeDp = 1;
                text = "Amount";
                if (shardItem != null) {
                    Integer amount = shardItem.getAmount();
                    if (amount != null) {
                        int index2 = amount.intValue();
                        String text4 = "Amount";
                        byte sizeDp2 = 1;
                        String text5 = "%,d";
                        Object[] objs3 = new Object[] { index2 };
                        String formatted = String.format(text5, objs3);
                        hudStats3 = hudStats2;
                        sizeDp = sizeDp2;
                        text = text4;
                        str = formatted;
                        if (formatted != null) {
                            break label30;
                        }
                    }
                }
                str = "N/A";
            }
            String text6;
            label24: {
                Object obj = null;
                byte sizeDp3 = 28;
                Object item = null;
                boolean flag = false;
                Object item2 = null;
                String text7 = str;
                String text8 = text;
                hudStats3[sizeDp] = new HudStat(text8, text7, (Color) item2, flag, (String) item, sizeDp3, (DefaultConstructorMarker) obj);
                list = CollectionsKt.listOf(hudStats2);
                hudStats2 = new HudStat[] { MacroHudComponents.createSessionTime(AttributeMaxerFeature.INSTANCE.getSessionStats()), null };
                hudStats = hudStats2;
                index = 1;
                str = "Price";
                if (shardItem != null) {
                    Integer price = shardItem.getPrice();
                    if (price != null) {
                        int index3 = price.intValue();
                        String text9 = "Price";
                        byte sizeDp4 = 1;
                        List list2 = list;
                        String text10 = "%,d";
                        Object[] objs4 = new Object[] { index3 };
                        String formatted2 = String.format(text10, objs4);
                        list = list2;
                        hudStats = hudStats2;
                        index = sizeDp4;
                        str = text9;
                        text6 = formatted2;
                        if (formatted2 != null) {
                            break label24;
                        }
                    }
                }
                text6 = "N/A";
            }
            Object item3 = null;
            byte sizeDp5 = 28;
            Object item4 = null;
            boolean matched = false;
            Object item5 = null;
            String text11 = text6;
            String text12 = str;
            hudStats[index] = new HudStat(text12, text11, (Color) item5, matched, (String) item4, sizeDp5, (DefaultConstructorMarker) item3);
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderAttributeMaxer(int idx, Composer composer, int changed) {
        renderAttributeMaxer(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

   public final static class TargetTextContent {
      public static final AttributeMaxerHudOverlay.TargetTextContent INSTANCE = new AttributeMaxerHudOverlay.TargetTextContent();
      public static Function4 composableContent = ComposableLambdaKt.composableLambdaInstance(-1575915732, false, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> AttributeMaxerHudOverlay.TargetTextContent.renderTextContent((androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function4 getComposableContent() {
         return composableContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderTextContent(AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
         int index = idx;
         if ((idx & 48) == 0) {
            index = idx | (composer.changed(str) ? 32 : 16);
         }

         if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            String text = str;
            if (str == null) {
               text = "None";
            }

            String text2 = text;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
