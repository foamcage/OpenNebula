package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.semantics.SemanticsPropertiesKt;
import androidx.compose.ui.semantics.SemanticsPropertyReceiver;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlinx.coroutines.CoroutineScope;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.render.world.NebulaRenderEffect;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.screen.settings.CustomBackgroundSettingsUi;
public final class MainMenuOverlayUi {
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(false);
   public static final float FACTOR;
   public static final float PRIMARY_FACTOR;

   public static final Unit renderContent(String str, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color = ThemeColors.INSTANCE.overlay(composer, 6);
         long sp = TextUnitKt.getSp(11);
         long sp2 = TextUnitKt.getSp(14);
         Modifier modifier = ComposeGraphics.background(Modifier.Companion, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F), NebulaUiPrimitives.getCORNER_SHAPE());
         byte sizeDp = 1;
         modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float)sizeDp), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.2F), NebulaUiPrimitives.getCORNER_SHAPE());
         sizeDp = 8;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 4;
         Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float)sizeDp));
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, modifier2, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer, 24576, 48, 129000
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final List resolveItems() {
      androidx.compose.runtime.State state = uiState;
      return (List)state.getValue();
   }

   public static final Unit renderContentAlt(Function0 action, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         List list = resolveItems();
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) MainMenuOverlayUi::resolveTarget));

         renderSection(list, (Function0)remembered, action, composer, 48);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderQuit(Function0 action, Function0 action2, RowScope rowScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         NebulaUiPrimitives.renderSection("Quit", action, null, null, ButtonStyleVariant.Ghost, false, composer, 24582, 44);
         NebulaUiPrimitives.renderSection("Continue", action2, null, null, ButtonStyleVariant.Primary, false, composer, 24582, 44);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      Function0 action, String str, boolean flag, Modifier modifier, MutableInteractionSource mutableInteractionSource, Function3 content, int idx, int index, Composer composer, int changed
   ) {
      renderSectionAlt(action, str, flag, modifier, mutableInteractionSource, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit resolveTarget() {
      resetEnabled(true);
      return Unit.INSTANCE;
   }

   public static final void renderSection(String str, Function0 action, Modifier modifier, String str2, boolean flag, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(2141244762);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= (defaultFlags & 8) == 0 && composer2.changed(str2) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(flag) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 8) != 0) {
               index &= -7169;
            }
         } else {
            if ((defaultFlags & 4) != 0) {
               modifier = Modifier.Companion;
            }

            if ((defaultFlags & 8) != 0) {
               str2 = str;
               index &= -7169;
            }

            if ((defaultFlags & 16) != 0) {
               flag = true;
            }
         }

         composer2.endDefaults();
         renderSectionAlt(
            action,
            str2,
            flag,
            ComposeLayout.height(modifier, MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getBUTTON_HEIGHT()),
            null,
            ComposableLambdaKt.rememberComposableLambda(-1238645307, true, new MainMenuOverlayUi.PrimaryNamedEntry(str), composer2, 54),
            composer2,
            196608 | 14 & index >> 3 | 112 & index >> 6 | 896 & index >> 6,
            16
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         final java.lang.String captured2 = str2;
         final boolean captured3 = flag;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(str, action, captured1, captured2, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContentExtra(List list, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier modifier = ComposeLayout.verticalScroll(Modifier.Companion, ScrollKt.rememberScrollState(0, composer, 0, 1), false, null, false, 14);
         byte sizeDp = 0;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         Composer composer3 = composer;
         composer.startReplaceGroup(-504519692);
         Iterable iterable = list;
         int index = 0;

         for (Object item : iterable) {
            int index2 = index++;
            if (index2 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String str = (String)item;
            if (index2 > 0) {
               composer3.startReplaceGroup(1461358769);
               byte sizeDp2 = 14;
               float dpSize = ComposeUnits.dp((float)sizeDp2);
               sizeDp2 = 14;
               NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float)sizeDp2), composer3, 54, 0);
               composer3.endReplaceGroup();
            } else {
               composer3.startReplaceGroup(-1942471326);
               composer3.endReplaceGroup();
            }

            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 14;
            float dpSize2 = ComposeUnits.dp((float)sizeDp3);
            sizeDp3 = 9;
            Modifier modifier4 = ComposeLayout.paddingHV(modifier3, dpSize2, ComposeUnits.dp((float)sizeDp3));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp4));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer3, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer3, measurePolicy2, modifier4);
            Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer3, 6);
            long color = ThemeColors.INSTANCE.error(composer3, 6);
            modifier3 = Modifier.Companion;
            byte sizeDp5 = 14;
            Modifier modifier6 = ComposeLayout.size(modifier3, ComposeUnits.dp((float)sizeDp5));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier6, color, composer3, 432 | Painter.$stable, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            color = ThemeColors.INSTANCE.onBackground(composer3, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(16);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color, null, sp, null, null, null, 0L, null, null, sp2, index3, false, 1, 0, null, body_medium_style, composer3, 24576, 25008, 108522
            );
            composer3.endNode();
         }

         composer3.endReplaceGroup();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final void resetItems(List list) {
      MutableState state = uiState;
      state.setValue(list);
   }

   public static final Unit resolveText(String str, SemanticsPropertyReceiver semanticsPropertyReceiver) {
      SemanticsPropertiesKt.setContentDescription(semanticsPropertyReceiver, str);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderSection(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      Modifier modifier,
      Composer composer2,
      int idx,
      int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-397884252);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action3) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(action4) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(action5) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(action6) ? 131072 : 65536;
      }

      if ((idx & 1572864) == 0) {
         index |= composer2.changedInstance(action7) ? 1048576 : 524288;
      }

      if ((idx & 12582912) == 0) {
         index |= composer2.changedInstance(action8) ? 8388608 : 4194304;
      }

      if ((idx & 100663296) == 0) {
         index |= composer2.changedInstance(action9) ? 67108864 : 33554432;
      }

      if ((defaultFlags & 512) != 0) {
         index |= 805306368;
      } else if ((idx & 805306368) == 0) {
         index |= composer2.changed(modifier) ? 536870912 : 268435456;
      }

      if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
         if ((defaultFlags & 512) != 0) {
            modifier = Modifier.Companion;
         }

         Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
         int index2 = 384 | 14 & index >> 27;
         Vertical top = Arrangement.INSTANCE.getTop();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, centerHorizontally, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
         SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
         Horizontal centerHorizontally2 = Alignment.Companion.getCenterHorizontally();
         Vertical vertical = ComposeLayout.spacedBy(MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getSECTION_SPACING());
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally2, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
         Modifier Companion2 = Modifier.Companion;
         boolean flag;
         boolean matched = flag = false;
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            boolean matched2 = false;
            Modifier modifier4 = Companion2;
            Function1 callback = semanticsPropertyReceiver -> MainMenuOverlayUi.resolveNebulaGame((androidx.compose.ui.semantics.SemanticsPropertyReceiver) semanticsPropertyReceiver);
            Companion2 = modifier4;
            matched = matched2;
            composer2.updateRememberedValue(callback);
            item = callback;
         } else {
            item = obj;
         }

         renderSection(ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(Companion2, matched, (Function1)item, 1, null), composer2, 0, 0);
         renderSection(
            action,
            action2,
            action3,
            action4,
            action5,
            action6,
            action7,
            action8,
            action9,
            composer2,
            14 & index | 112 & index | 896 & index | 7168 & index | 57344 & index | 458752 & index | 3670016 & index | 29360128 & index | 234881024 & index
         );
         composer2.endNode();
         SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured4 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(action, action2, action3, action4, action5, action6, action7, action8, action9, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit resolveMainMenu(SemanticsPropertyReceiver semanticsPropertyReceiver) {
      SemanticsPropertiesKt.setContentDescription(semanticsPropertyReceiver, "Main menu screen");
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary() {
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      Modifier modifier,
      int idx,
      int index,
      Composer composer,
      int changed
   ) {
      renderSection(action, action2, action3, action4, action5, action6, action7, action8, action9, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final List resolveItemsPrimary() {
      return resolveItems();
   }

   public static final void renderSection(
      String str,
      String str2,
      Function0 action,
      Modifier modifier,
      String str3,
      Alignment alignment,
      boolean flag,
      float floatVal,
      float floatVal2,
      Composer composer2,
      int idx,
      int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-389697933);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(modifier) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(str3) ? 16384 : 8192;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(alignment) ? 131072 : 65536;
      }

      if ((defaultFlags & 64) != 0) {
         index |= 1572864;
      } else if ((idx & 1572864) == 0) {
         index |= composer2.changed(flag) ? 1048576 : 524288;
      }

      if ((defaultFlags & 128) != 0) {
         index |= 12582912;
      } else if ((idx & 12582912) == 0) {
         index |= composer2.changed(floatVal) ? 8388608 : 4194304;
      }

      if ((defaultFlags & 256) != 0) {
         index |= 100663296;
      } else if ((idx & 100663296) == 0) {
         index |= composer2.changed(floatVal2) ? 67108864 : 33554432;
      }

      if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
         if ((defaultFlags & 8) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 16) != 0) {
            str3 = null;
         }

         if ((defaultFlags & 32) != 0) {
            alignment = Alignment.Companion.getTopCenter();
         }

         if ((defaultFlags & 64) != 0) {
            flag = true;
         }

         if ((defaultFlags & 128) != 0) {
            floatVal = MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getICON_SIZE();
         }

         if ((defaultFlags & 256) != 0) {
            floatVal2 = MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getICON_BUTTON_SIZE();
         }

         Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)remembered;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         Modifier modifier2 = ComposeLayout.size(modifier, floatVal2);
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp = 48;
         boolean matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         if (str3 == null) {
            composer2.startReplaceGroup(309648213);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(308468105);
            remembered = boxScope.align(Modifier.Companion, alignment);
            byte sizeDp2 = 6;
            boolean matched2 = false;
            float dpSize = ComposeUnits.dp((float)sizeDp2);
            matched2 = false;
            Modifier modifier4 = SizeKt.wrapContentSize(
               ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(
                  (Modifier)remembered, 0.0F, ComposeUnits.dp(floatVal2 + dpSize + 0.0F), 1, null
               ),
               alignment,
               true
            );
            int index2 = 112 & index >> 12;
            matched2 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(alignment, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            final java.lang.String captured5 = str3;
            AnimatedVisibilityKt.AnimatedVisibility(
               isStateHolder(state) && flag,
               null,
               ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
               ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
               null,
               ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-255378732, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> MainMenuOverlayUi.renderContent(captured5, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
               composer2,
               200064,
               18
            );
            composer2.endNode();
            composer2.endReplaceGroup();
         }

         Modifier modifier6 = ComposeLayout.size(Modifier.Companion, floatVal2);
         renderSectionAlt(
            action,
            str2,
            flag,
            modifier6,
            mutableInteractionSource2,
            ComposableLambdaKt.rememberComposableLambda(726378210, true, new MainMenuOverlayUi.NamedEntry(str, floatVal), composer2, 54),
            composer2,
            221184 | 14 & index >> 6 | 112 & index | 896 & index >> 12,
            0
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured6 = modifier;
         final java.lang.String captured7 = str3;
         final androidx.compose.ui.Alignment captured8 = alignment;
         final boolean captured9 = flag;
         final float captured10 = floatVal;
         final float captured11 = floatVal2;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(str, str2, action, captured6, captured7, captured8, captured9, captured10, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(505827433);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         if ((defaultFlags & 1) != 0) {
            modifier = Modifier.Companion;
         }

         TextStyle displayLarge = MaterialTheme.INSTANCE.getTypography(composer2, 6).getDisplayLarge();
         long color = ThemeColors.INSTANCE.overlay(composer2, 6);
         long sp = TextUnitKt.getSp(60);
         FontWeight bold = FontWeight.Companion.getBold();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            "NEBULA", modifier, color, null, sp, null, bold, null, 0L, null, null, 0L, 0, false, 0, 0, null, displayLarge, composer2, 1597446 | 112 & index << 3, 0, 130984
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured12 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(captured12, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit resolveNebulaGame(SemanticsPropertyReceiver semanticsPropertyReceiver) {
      SemanticsPropertiesKt.setContentDescription(semanticsPropertyReceiver, "Nebula game title");
      return Unit.INSTANCE;
   }

   private static final void resetEnabled(boolean flag) {
      MutableState state = primaryUiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final void renderSectionPrimary(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      Modifier modifier,
      Composer composer2,
      int idx,
      int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-1581632669);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action3) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(action4) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(action5) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(action6) ? 131072 : 65536;
      }

      if ((idx & 1572864) == 0) {
         index |= composer2.changedInstance(action7) ? 1048576 : 524288;
      }

      if ((idx & 12582912) == 0) {
         index |= composer2.changedInstance(action8) ? 8388608 : 4194304;
      }

      if ((defaultFlags & 256) != 0) {
         index |= 100663296;
      } else if ((idx & 100663296) == 0) {
         index |= composer2.changedInstance(action9) ? 67108864 : 33554432;
      }

      if ((defaultFlags & 512) != 0) {
         index |= 805306368;
      } else if ((idx & 805306368) == 0) {
         index |= composer2.changed(modifier) ? 536870912 : 268435456;
      }

      if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
         if ((defaultFlags & 256) != 0) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (MainMenuOverlayUi::resolveTargetPrimary));

            action9 = (Function0)remembered;
         }

         if ((defaultFlags & 512) != 0) {
            modifier = Modifier.Companion;
         }

         Unit unit = Unit.INSTANCE;
         Object remembered2 = ComposeStateUtils.remember(composer2, () -> new MainMenuOverlayUi.AsyncTask(null));

         EffectsKt.LaunchedEffect(unit, (Function2)remembered2, composer2, 6);
         List list = resolveItems();
         boolean matched = ((list != null) && (!list.isEmpty())) && !isState();
         Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
         boolean matched2 = false;
         Object cachedValue = composer2.rememberedValue();
         byte sizeDp = 0;
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            boolean matched3 = false;
            Modifier modifier3 = modifier2;
            Function1 callback = semanticsPropertyReceiver -> MainMenuOverlayUi.resolveMainMenu((androidx.compose.ui.semantics.SemanticsPropertyReceiver) semanticsPropertyReceiver);
            modifier2 = modifier3;
            matched2 = matched3;
            composer2.updateRememberedValue(callback);
            item = callback;
         } else {
            item = cachedValue;
         }

         Modifier modifier4 = ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(modifier2, matched2, (Function1)item, 1, null);
         sizeDp = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean matched4 = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
         renderSection(
            action,
            action2,
            action5,
            action3,
            action6,
            action7,
            action8,
            action4,
            action9,
            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
            composer2,
            805306368
               | 14 & index
               | 112 & index
               | 896 & index >> 6
               | 7168 & index << 3
               | 57344 & index >> 3
               | 458752 & index >> 3
               | 3670016 & index >> 3
               | 29360128 & index << 12
               | 234881024 & index,
            0
         );
         CustomBackgroundSettingsUi.renderSection(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), composer2, 6, 0);
         AnimatedVisibilityKt.AnimatedVisibility(
            matched,
            null,
            EnterTransition.Companion.getNone(),
            ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(598390341, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> MainMenuOverlayUi.renderContentAlt(action4, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            199680,
            18
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final kotlin.jvm.functions.Function0 captured13 = action9;
         final androidx.compose.ui.Modifier captured14 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContentPrimary(action, action2, action3, action4, action5, action6, action7, action8, captured13, captured14, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final boolean isStateHolder(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   static {
      byte byteVal = 24;
      FACTOR = ComposeUnits.dp((float)byteVal);
      byteVal = 6;
      PRIMARY_FACTOR = ComposeUnits.dp((float)byteVal);
   }

   private static final void renderSection(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      Composer composer2,
      int idx
   ) {
      composer2 = composer2.startRestartGroup(-1433228381);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action3) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(action4) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(action5) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(action6) ? 131072 : 65536;
      }

      if ((idx & 1572864) == 0) {
         index |= composer2.changedInstance(action7) ? 1048576 : 524288;
      }

      if ((idx & 12582912) == 0) {
         index |= composer2.changedInstance(action8) ? 8388608 : 4194304;
      }

      if ((idx & 100663296) == 0) {
         index |= composer2.changedInstance(action9) ? 67108864 : 33554432;
      }

      if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
         Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getBUTTON_SPACING());
         Modifier modifier = ComposeLayout.width(Modifier.Companion, MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getCOLUMN_WIDTH());
         Vertical vertical = horizontalOrVertical;
         short mask = 438;
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         renderSection("Singleplayer", action, modifier3, "Start singleplayer game", false, composer2, 3462 | 112 & index << 3, 16);
         modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         renderSection("Multiplayer", action2, modifier3, "Join multiplayer game", false, composer2, 3462 | 112 & index, 16);
         SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getGROUP_GAP_HEIGHT()), composer2, 6);
         renderSection(
            action3,
            action4,
            action5,
            action6,
            action7,
            action8,
            action9,
            composer2,
            14 & index >> 6 | 112 & index >> 6 | 896 & index >> 6 | 7168 & index >> 6 | 57344 & index >> 6 | 458752 & index >> 6 | 3670016 & index >> 6
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(action, action2, action3, action4, action5, action6, action7, action8, action9, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void renderSection(List list, Function0 action, Function0 action2, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1317249590);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action2) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         NebulaUiPrimitives.renderSection(
            "Incompatible Mods Detected",
            action,
            null,
            "The following mods are incompatible with Nebula and may break your game:",
            0.0F,
            false,
            ComposableLambdaKt.rememberComposableLambda(-81247892, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> MainMenuOverlayUi.renderQuit(action2, action, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            ComposableLambdaKt.rememberComposableLambda(-1969626283, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MainMenuOverlayUi.renderContentPrimary(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            14355462 | 112 & index,
            20
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(list, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(List list, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
      renderSection(list, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(
      Function0 action, Function0 action2, Function0 action3, Function0 action4, Function0 action5, Function0 action6, Function0 action7, int idx, Composer composer, int changed
   ) {
      renderSection(action, action2, action3, action4, action5, action6, action7, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str,
      String str2,
      Function0 action,
      Modifier modifier,
      String str3,
      Alignment alignment,
      boolean flag,
      float floatVal,
      float floatVal2,
      int idx,
      int index,
      Composer composer,
      int changed
   ) {
      renderSection(str, str2, action, modifier, str3, alignment, flag, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   private static final long resolveTimestamp(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final void renderSection(
      Function0 action, Function0 action2, Function0 action3, Function0 action4, Function0 action5, Function0 action6, Function0 action7, Composer composer2, int idx
   ) {
      composer2 = composer2.startRestartGroup(1242791369);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action3) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(action4) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(action5) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(action6) ? 131072 : 65536;
      }

      if ((idx & 1572864) == 0) {
         index |= composer2.changedInstance(action7) ? 1048576 : 524288;
      }

      if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {

            Object item2;
            try {
               item2 = KotlinResultUtils.of(Class.forName("com.terraformersmc.modmenu.gui.ModsScreen"));
            } catch (Throwable throwable) {
               item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Boolean boolVal = KotlinStdlib.resultIsSuccess(item2);
            composer2.updateRememberedValue(boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         boolean flag = (Boolean)item;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
            Arrangement.INSTANCE, MainMenuOverlayUi.TitleScreenMetrics.INSTANCE.getACTION_ROW_SPACING(), Alignment.Companion.getCenterHorizontally()
         );
         Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         byte sizeDp = 54;
         androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         renderSection("earth", "Minecraft Realms", action, null, "Realms", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index << 6, 488);
         renderSection("setting", "Game options and settings", action2, null, "Settings", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index << 3, 488);
         renderSection("wifi", "Proxy Manager", action7, null, "Proxies", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index >> 12, 488);
         renderSection("caption", "Accessibility options", action3, null, "Accessibility", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index, 488);
         renderSection("language", "Language settings", action4, null, "Language", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index >> 3, 488);
         if (flag) {
            composer2.startReplaceGroup(-2017823706);
            renderSection("boxes", "Mods", action5, null, "Mods", null, false, 0.0F, 0.0F, composer2, 24630 | 896 & index >> 6, 488);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-2017617091);
            composer2.endReplaceGroup();
         }

         byte sizeDp2 = 32;
         float dpSize = ComposeUnits.dp((float)sizeDp2);
         renderSection("close", "Quit game", action6, null, "Quit", null, false, dpSize, 0.0F, composer2, 12607542 | 896 & index >> 9, 360);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContentAlt(action, action2, action3, action4, action5, action6, action7, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContentPrimary(List list, ColumnScope columnScope2, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         short mask = 240;
         NebulaUiPrimitives.renderSectionExtra(
            ComposeLayout.heightIn(Companion, 0.0F, ComposeUnits.dp((float)mask), 1),
            ComposableLambdaKt.rememberComposableLambda(1106751100, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MainMenuOverlayUi.renderContentExtra(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            54,
            0
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final void renderSectionAlt(
      Function0 action, String str, boolean flag, Modifier modifier, MutableInteractionSource mutableInteractionSource, Function3 content, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-1796969205);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(str) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(flag) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(modifier) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(mutableInteractionSource) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(content) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 8) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 16) != 0) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

            mutableInteractionSource = (MutableInteractionSource)remembered;
         }

         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource, composer2, 14 & index >> 12);
         boolean matched = isStateHolderPrimary(state) && flag;
         TweenSpec tweenSpec = ComposeInteraction.tween(300, 0, EasingFunctionsKt.getEaseInOutCubic(), 2);
         androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), matched ? 0.15F : 0.1F),
            tweenSpec,
            "backgroundColor",
            null,
            composer2,
            384,
            8
         );
         androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), matched ? 0.4F : 0.2F),
            tweenSpec,
            "borderColor",
            null,
            composer2,
            384,
            8
         );
         long val;
         if (matched) {
            composer2.startReplaceGroup(-310524846);
            long color = ThemeColors.INSTANCE.overlay(composer2, 6);
            composer2.endReplaceGroup();
            val = color;
         } else {
            composer2.startReplaceGroup(-310524042);
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            composer2.endReplaceGroup();
            val = color2;
         }

         androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            val, tweenSpec, "contentColor", null, composer2, 384, 8
         );
         androidx.compose.runtime.State state5 = AnimateAsStateKt.animateFloatAsState(
            matched ? 1.02F : 1.0F,
            ComposeInteraction.tween(150, 0, EasingFunctionsKt.getEaseInOutCubic(), 2),
            0.0F,
            "scale",
            null,
            composer2,
            3072,
            20
         );
         CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
         boolean matched2 = false;
         Object item = composer2.consume(localDensity);
         Density density = (Density)item;
         matched2 = false;
         float amount = NebulaRenderEffect.COMPANION.resolveCompanion(ComposeUnits.densityToPx(density, FACTOR));
         Modifier modifier2 = modifier;
         boolean changed = composer2.changed(state5);
         matched2 = false;
         Object cachedValue = composer2.rememberedValue();
         Object item2;
         if (!changed && cachedValue != Composer.Companion.getEmpty()) {
            item2 = cachedValue;
         } else {
            item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> MainMenuOverlayUi.resolveStateHolder(state5, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
            modifier2 = modifier;
            Function1 callback = (Function1)item2;
            composer2.updateRememberedValue(callback);
            item2 = callback;
         }

         Modifier modifier3 = ComposeGraphics.background(BlurContainers.backdropBlur(
               ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer(modifier2, (Function1)item2), NebulaUiPrimitives.getCORNER_SHAPE()), PRIMARY_FACTOR, amount
            ), resolveTimestamp(state2), NebulaUiPrimitives.getCORNER_SHAPE());
         byte sizeDp = 1;
         Modifier modifier4 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border(modifier3, ComposeUnits.dp((float)sizeDp), resolveTimestampSecondary(state3), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource, null, flag, null, ComposeUiReflectBridge.Role_box_impl(ComposeUiReflectBridge.Role$Companion_getButton_o7Vup1c(Role.Companion)), action, 8), flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
         boolean matched3 = false;
         boolean matched4 = (index & 112) == 32;
         matched2 = false;
         Object cachedValue2 = composer2.rememberedValue();
         Object item3;
         if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
            item3 = cachedValue2;
         } else {
            boolean matched5 = false;
            Modifier modifier5 = modifier4;
            Function1 callback2 = semanticsPropertyReceiver -> MainMenuOverlayUi.resolveText(str, (androidx.compose.ui.semantics.SemanticsPropertyReceiver) semanticsPropertyReceiver);
            modifier4 = modifier5;
            matched3 = matched5;
            composer2.updateRememberedValue(callback2);
            item3 = callback2;
         }

         Modifier modifier6 = ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(modifier4, matched3, (Function1)item3, 1, null);
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp2 = 48;
         matched2 = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
         content.invoke(ComposeGraphics.colorBox(resolveTimestampPrimary(state4)), composer2, 112 & index >> 12);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured15 = modifier;
         final androidx.compose.foundation.interaction.MutableInteractionSource captured16 = mutableInteractionSource;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MainMenuOverlayUi.renderContent(action, str, flag, captured15, captured16, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
      graphicsLayerScope.setScaleX(getFactor(state));
      graphicsLayerScope.setScaleY(getFactor(state));
      return Unit.INSTANCE;
   }

   public static final void processItems(List list) {
      resetItems(list);
   }

   public static final Unit renderContent(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      int idx,
      Composer composer,
      int changed
   ) {
      renderSection(action, action2, action3, action4, action5, action6, action7, action8, action9, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   private static final boolean isState() {
      androidx.compose.runtime.State state = primaryUiState;
      return (Boolean)state.getValue();
   }

   public static final Unit renderContentPrimary(
      Function0 action,
      Function0 action2,
      Function0 action3,
      Function0 action4,
      Function0 action5,
      Function0 action6,
      Function0 action7,
      Function0 action8,
      Function0 action9,
      Modifier modifier,
      int idx,
      int index,
      Composer composer,
      int changed
   ) {
      renderSectionPrimary(action, action2, action3, action4, action5, action6, action7, action8, action9, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str, Function0 action, Modifier modifier, String str2, boolean flag, int idx, int index, Composer composer, int changed
   ) {
      renderSection(str, action, modifier, str2, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final float getFactor(androidx.compose.runtime.State state) {
      return KotlinReflectBridge.unboxFloat(state.getValue());
   }

   public static final class NamedEntry implements Function3 {
      public final String text;
      public final float factor;

      public NamedEntry(String text2, float factor2) {
         this.text = text2;
         this.factor = factor2;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public final void renderSection(long longVal, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(longVal) ? 4 : 2);
         }

         if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Painter painter = ComposeImageResources.rememberIconPainter(this.text, composer, 0);
            ColorFilter colorFilter = ComposeGraphicsReflectBridge.ColorFilter$Companion_tint_xETnrds$default(ColorFilter.Companion, longVal, 0, 2, null);
            Modifier modifier = ComposeLayout.size(Modifier.Companion, this.factor);
            ImageKt.Image(painter, null, modifier, null, null, 0.0F, colorFilter, composer, 48 | Painter.$stable, 56);
         } else {
            composer.skipToGroupEnd();
         }
      }

      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      @Override
      public Object invoke(Object obj, Object obj2, Object obj3) {
         this.renderSection(ComposeGraphics.colorUnbox((Color)obj), (Composer)obj2, ((Number)obj3).intValue());
         return Unit.INSTANCE;
      }
   }

   public static final class PrimaryNamedEntry implements Function3 {
      public final String text;

      public PrimaryNamedEntry(String text2) {
         this.text = text2;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public final void renderSection(long longVal, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(longVal) ? 4 : 2);
         }

         if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(16);
            long sp2 = TextUnitKt.getSp(20);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 16;
            Modifier modifier = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float)sizeDp), 0.0F, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               this.text,
               modifier,
               longVal,
               null,
               sp,
               null,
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
               body_medium_style,
               composer,
               24624 | 896 & index << 6,
               48,
               129000
            );
         } else {
            composer.skipToGroupEnd();
         }
      }

      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      @Override
      public Object invoke(Object obj, Object obj2, Object obj3) {
         this.renderSection(ComposeGraphics.colorUnbox((Color)obj), (Composer)obj2, ((Number)obj3).intValue());
         return Unit.INSTANCE;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public Object primaryPayload;
      public Object secondaryPayload;
      public Object alternatePayload;
      public Object fallbackPayload;
      public Object extendedPayload;
      public Object internalPayload;
      public Object directPayload;
      public Object cachedPayload;
      public int label;
      public Object receiver;

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item3;
         label93: {
            Object ex;
            label92: {
               label98: {
                  CoroutineScope receiver2 = (CoroutineScope)this.receiver;
                  Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  switch (this.label) {
                     case 0:
                        ResultKt.throwOnFailure(obj);
                        if (MainMenuOverlayUi.resolveItemsPrimary() != null) {
                           return Unit.INSTANCE;
                        }

                        CoroutineScope scope = receiver2;

                        try {
                           item3 = scope;
                           HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                           String str = "https://api.nebulaclient.net/client/unsupported";
                           HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                           HttpRequestKt.url(httpRequestBuilder, str);
                           httpRequestBuilder.setMethod(HttpMethod.Get);
                           HttpStatement httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                           this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                           this.payload = SpillingKt.nullOutSpilledVariable(scope);
                           this.primaryPayload = SpillingKt.nullOutSpilledVariable(http_client);
                           this.secondaryPayload = SpillingKt.nullOutSpilledVariable(str);
                           this.alternatePayload = SpillingKt.nullOutSpilledVariable(this);
                           this.fallbackPayload = SpillingKt.nullOutSpilledVariable(http_client);
                           this.extendedPayload = SpillingKt.nullOutSpilledVariable(http_client);
                           this.internalPayload = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                           this.directPayload = SpillingKt.nullOutSpilledVariable(http_client);
                           this.cachedPayload = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                           this.label = 1;
                           ex = httpStatement.execute(this);
                        } catch (Throwable throwable) {
                           ex = throwable;
                           break label92;
                        }

                        if (ex == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                        break;
                     case 1:
                        boolean flag = false;
                        boolean matched = false;
                        boolean matched2 = false;
                        boolean matched3 = false;
                        boolean matched4 = false;
                        HttpRequestBuilder cachedPayload2 = (HttpRequestBuilder)this.cachedPayload;
                        HttpClient directPayload2 = (HttpClient)this.directPayload;
                        HttpRequestBuilder internalPayload2 = (HttpRequestBuilder)this.internalPayload;
                        HttpClient extendedPayload2 = (HttpClient)this.extendedPayload;
                        HttpClient fallbackPayload2 = (HttpClient)this.fallbackPayload;
                        MainMenuOverlayUi.AsyncTask alternatePayload2 = (MainMenuOverlayUi.AsyncTask)this.alternatePayload;
                        String secondaryPayload2 = (String)this.secondaryPayload;
                        HttpClient primaryPayload2 = (HttpClient)this.primaryPayload;
                        item3 = (CoroutineScope)this.payload;

                        try {
                           ResultKt.throwOnFailure(obj);
                           ex = obj;
                           break;
                        } catch (Throwable throwable2) {
                           ex = throwable2;
                           break label92;
                        }
                     case 2:
                        boolean matched5 = false;
                        boolean matched6 = false;
                        MainMenuOverlayUi.AsyncTask secondaryPayload3 = (MainMenuOverlayUi.AsyncTask)this.secondaryPayload;
                        HttpResponse primaryPayload3 = (HttpResponse)this.primaryPayload;
                        item3 = (CoroutineScope)this.payload;

                        try {
                           ResultKt.throwOnFailure(obj);
                           ex = obj;
                           break label98;
                        } catch (Throwable throwable3) {
                           ex = throwable3;
                           break label92;
                        }
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  try {
                     Object httpResponse = (ex);
                     HttpClientCall call = ((HttpResponse) httpResponse).getCall();
                     KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(List.class);
                     KClass kClass = orCreateKotlinClass;

                     KType kType;
                     try {
                        kType = Reflection.typeOf(List.class, KTypeProjection.invariant(Reflection.typeOf(String.class)));
                     } catch (Throwable throwable4) {
                        kType = null;
                     }

                     TypeInfo typeInfo = new TypeInfo(kClass, false, kType);
                     this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                     this.payload = SpillingKt.nullOutSpilledVariable(item3);
                     this.primaryPayload = SpillingKt.nullOutSpilledVariable(httpResponse);
                     this.secondaryPayload = SpillingKt.nullOutSpilledVariable(this);
                     this.alternatePayload = null;
                     this.fallbackPayload = null;
                     this.extendedPayload = null;
                     this.internalPayload = null;
                     this.directPayload = null;
                     this.cachedPayload = null;
                     this.label = 2;
                     ex = call.bodyNullable(typeInfo, this);
                  } catch (Throwable throwable5) {
                     ex = throwable5;
                     break label92;
                  }

                  if (ex == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }

               try {
                  if (ex == null) {
                     throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.List<kotlin.String>");
                  }

                  List list = (List)ex;
                  HashSet set = CollectionsKt.toHashSet(list);
                  Iterable allMods = FabricLoader.getInstance().getAllMods();
                  Collection list2 = new ArrayList();

                  for (Object item : allMods) {
                     ModContainer modContainer = (ModContainer)item;
                     if (set.contains(modContainer.getMetadata().getId())) {
                        list2.add(item);
                     }
                  }

                  allMods = (List)list2;
                  list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(allMods, 10));

                  for (Object item2 : allMods) {
                     ModContainer modContainer2 = (ModContainer)item2;
                     list2.add(modContainer2.getMetadata().getName());
                  }

                  item3 = KotlinResultUtils.of((List)list2);
                  break label93;
               } catch (Throwable throwable6) {
                  ex = throwable6;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item3 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Object item4;
         if (KotlinResultUtils.exceptionOrNull(item3) == null) {
            item4 = item3;
         } else {
            item4 = CollectionsKt.emptyList();
         }

         MainMenuOverlayUi.processItems((List)item4);
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         MainMenuOverlayUi.AsyncTask asyncTask = new MainMenuOverlayUi.AsyncTask(continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((MainMenuOverlayUi.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class TitleScreenMetrics {
      public static final MainMenuOverlayUi.TitleScreenMetrics INSTANCE = new MainMenuOverlayUi.TitleScreenMetrics();
      public static final float BUTTON_HEIGHT;
      public static final float COLUMN_WIDTH;
      public static final float ICON_BUTTON_SIZE;
      public static final float ICON_SIZE;
      public static final float BUTTON_SPACING;
      public static final float SECTION_SPACING;
      public static final float ACTION_ROW_SPACING;
      public static final float GROUP_GAP_HEIGHT;

      public final float getBUTTON_HEIGHT() {
         return BUTTON_HEIGHT;
      }

      public final float getCOLUMN_WIDTH() {
         return COLUMN_WIDTH;
      }

      public final float getICON_BUTTON_SIZE() {
         return ICON_BUTTON_SIZE;
      }

      public final float getICON_SIZE() {
         return ICON_SIZE;
      }

      public final float getBUTTON_SPACING() {
         return BUTTON_SPACING;
      }

      public final float getSECTION_SPACING() {
         return SECTION_SPACING;
      }

      public final float getACTION_ROW_SPACING() {
         return ACTION_ROW_SPACING;
      }

      public final float getGROUP_GAP_HEIGHT() {
         return GROUP_GAP_HEIGHT;
      }

      static {
         short shortVal = 40;
         BUTTON_HEIGHT = ComposeUnits.dp((float)shortVal);
         shortVal = 400;
         COLUMN_WIDTH = ComposeUnits.dp((float)shortVal);
         byte byteVal = 40;
         ICON_BUTTON_SIZE = ComposeUnits.dp((float)byteVal);
         byteVal = 24;
         ICON_SIZE = ComposeUnits.dp((float)byteVal);
         byteVal = 4;
         BUTTON_SPACING = ComposeUnits.dp((float)byteVal);
         byteVal = 40;
         SECTION_SPACING = ComposeUnits.dp((float)byteVal);
         byteVal = 12;
         ACTION_ROW_SPACING = ComposeUnits.dp((float)byteVal);
         byteVal = 12;
         GROUP_GAP_HEIGHT = ComposeUnits.dp((float)byteVal);
      }
   }
}
