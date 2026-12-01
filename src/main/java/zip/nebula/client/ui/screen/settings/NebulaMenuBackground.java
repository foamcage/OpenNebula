package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.AnimatedImageView;
import zip.nebula.client.ui.shader.RuntimeShaderBrush;
import zip.nebula.client.ui.shader.ShaderProgramRegistry;
import zip.nebula.client.ui.theme.NebulaShaderColors;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaMenuBackground {
   public static final NebulaMenuBackground INSTANCE = new NebulaMenuBackground();
   public static final long TIMESTAMP = System.currentTimeMillis();
   public static final ShaderProgramRegistry shaderProgram = ShaderProgramRegistry.COMPANION.computeShaderProgramRegistry("nebula_background");

   public final void processGuiGraphics(GuiGraphicsExtractor graphics, boolean flag) {
      AnimatedImageAsset state = CustomBackgroundManager.INSTANCE.getState();
      if (state != null) {
         float amount = flag && CustomBackgroundManager.INSTANCE.isState()
            ? (float)MinecraftAccessor.getInstance().options.getMenuBackgroundBlurriness()
            : 0.0F;

         try {
            ComposeGuiBridge.valueWithDefaults(
               graphics,
               CustomBackgroundManager.INSTANCE,
               ComposeTextUnitReflectBridge.DensityKt_Density$default(1.0F, 0.0F, 2, null),
               false,
               ComposableLambdaKt.composableLambdaInstance(-280602534, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaMenuBackground.renderContent(state, amount, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))),
               4,
               null
            );
            return;
         } catch (Exception ex) {
            CustomBackgroundManager.INSTANCE.processTarget(state, ex);
         }
      }

      float amount2 = (float)(System.currentTimeMillis() - TIMESTAMP) / 1000.0F;
      NebulaShaderColors currentShaderColors = NebulaTheme.getCurrentShaderColors();
      ShaderProgramRegistry shaderProgramRegistry = shaderProgram;
      float[] floatVals = new float[]{
         currentShaderColors.getLight().getRed(),
         currentShaderColors.getLight().getGreen(),
         currentShaderColors.getLight().getBlue(),
         amount2,
         currentShaderColors.getDark().getRed(),
         currentShaderColors.getDark().getGreen(),
         currentShaderColors.getDark().getBlue(),
         0.0F
      };
      RuntimeShaderBrush runtimeShaderBrush = new RuntimeShaderBrush(shaderProgramRegistry, floatVals);
      ComposeGuiBridge.valueWithDefaults(graphics, null, ((kotlin.jvm.functions.Function1) drawScope -> NebulaMenuBackground.resolveTargetAlt(runtimeShaderBrush, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)), 1, null);
   }

   public final void applyGuiGraphics(GuiGraphicsExtractor graphics) {
      invokeWithDefaults(this, graphics, false, 2, null);
   }

   public static final Unit renderContent(NebulaMenuBackground nebulaMenuBackground, AnimatedImageAsset animatedImageAsset, float floatVal, int idx, Composer composer, int changed) {
      nebulaMenuBackground.renderSection(animatedImageAsset, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(AnimatedImageAsset animatedImageAsset, float floatVal, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         INSTANCE.renderSection(animatedImageAsset, floatVal, composer, 384 | AnimatedImageAsset.STABILITY_FLAGS);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveTarget(AnimatedImageAsset animatedImageAsset, Exception ex) {
      CustomBackgroundManager.INSTANCE.processTarget(animatedImageAsset, ex);
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetAlt(RuntimeShaderBrush runtimeShaderBrush, DrawScope drawScope) {
      ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, runtimeShaderBrush, 0L, 0L, 0.0F, null, null, 0, 126, null);
      return Unit.INSTANCE;
   }

   private void renderSection(AnimatedImageAsset animatedImageAsset, float floatVal, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1607733014);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(animatedImageAsset) : composer2.changedInstance(animatedImageAsset)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(floatVal) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         byte sizeDp = 6;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         AnimatedImageAsset animatedImageAsset2 = animatedImageAsset;
         String str = "Custom menu background";
         Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         Object modifier4;
         if (floatVal > 0.0F) {
            modifier4 = Modifier.Companion;
            modifier4 = ComposeUiReflectBridge.BlurKt_blur_F8QBwvs$default(((Modifier) modifier4), ComposeUnits.dp(floatVal + 0.0F), null, 2, null);
         } else {
            modifier4 = Modifier.Companion;
         }

         modifier3 = modifier3.then(((Modifier) modifier4));
         modifier4 = null;
         ContentScale crop = ContentScale.Companion.getCrop();
         boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(animatedImageAsset);
         Object obj = composer2.rememberedValue();
         Object item;
         if (!matched && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            ContentScale contentScale = crop;
            Object item2 = null;
            Modifier modifier5 = modifier3;
            String text = "Custom menu background";
            Function1 callback = ex -> NebulaMenuBackground.resolveTarget(animatedImageAsset, (java.lang.Exception) ex);
            animatedImageAsset2 = animatedImageAsset;
            str = text;
            modifier3 = modifier5;
            modifier4 = item2;
            crop = contentScale;
            composer2.updateRememberedValue(callback);
            item = callback;
         }

         AnimatedImageView.renderSection(
            animatedImageAsset2, str, modifier3, ((androidx.compose.ui.Alignment)(modifier4)), crop, (Function1)item, composer2, 24624 | AnimatedImageAsset.STABILITY_FLAGS | 14 & index, 8
         );
         if (CustomBackgroundManager.INSTANCE.getFactor() > 0.0F) {
            composer2.startReplaceGroup(1436152392);
            BoxKt.Box(
               ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ComposeGraphicsReflectBridge.Color$Companion_getDarkGray_0d7_KjU(Color.Companion), CustomBackgroundManager.INSTANCE.getFactor()), null, 2),
               composer2,
               0
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(1436273478);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaMenuBackground.renderContent(this, animatedImageAsset, floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static void invokeWithDefaults(NebulaMenuBackground nebulaMenuBackground, GuiGraphicsExtractor graphics, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      nebulaMenuBackground.processGuiGraphics(graphics, flag);
   }
}
