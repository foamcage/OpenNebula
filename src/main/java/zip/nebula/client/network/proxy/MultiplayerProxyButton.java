package zip.nebula.client.network.proxy;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.Density;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import zip.nebula.client.ui.compose.runtime.ComposeAbstractWidget;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class MultiplayerProxyButton {
   public static final MultiplayerProxyButton INSTANCE = new MultiplayerProxyButton();
   public static final MutableComponent labelComponent = Component.literal("Proxy");

   @JvmStatic
   public static final MultiplayerProxyButton.ComposeSceneWidget createJoinMultiplayerScreen(JoinMultiplayerScreen joinMultiplayerScreen) {
      return new MultiplayerProxyButton.ComposeSceneWidget(
         joinMultiplayerScreen,
         labelComponent,
         ((kotlin.jvm.functions.Function0) MultiplayerProxyButton::resolveDensity),
         ((kotlin.jvm.functions.Function3) (composeSceneWidget, number, number2) -> MultiplayerProxyButton.resolveJoinMultiplayerScreen(joinMultiplayerScreen, (MultiplayerProxyButton.ComposeSceneWidget) composeSceneWidget, KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2))),
         ComposableLambdaKt.composableLambdaInstance(794531431, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiplayerProxyButton.renderContentPrimary(joinMultiplayerScreen, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))
      );
   }

   public static final Density resolveDensity() {
      return ComposeTextUnitReflectBridge.DensityKt_Density$default((float)MinecraftAccessor.getInstance().getWindow().getGuiScale(), 0.0F, 2, null);
   }

   public static final Unit resolveJoinMultiplayerScreen(JoinMultiplayerScreen joinMultiplayerScreen, MultiplayerProxyButton.ComposeSceneWidget composeSceneWidget, int idx, int index) {
      composeSceneWidget.setPosition(joinMultiplayerScreen.width - 5 - idx, 6);
      return Unit.INSTANCE;
   }

   public static final Unit resolveJoinMultiplayerScreen(JoinMultiplayerScreen joinMultiplayerScreen) {
      ProxyManagerScreen.INSTANCE.openParentScreen(joinMultiplayerScreen);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(JoinMultiplayerScreen joinMultiplayerScreen, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         boolean flag = composer.changedInstance(joinMultiplayerScreen);
         Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function0) (() -> MultiplayerProxyButton.resolveJoinMultiplayerScreen(joinMultiplayerScreen)));

         ProxyManagerPanel.renderPanelSecondary((Function0)remembered, RangesKt.coerceAtLeast(MinecraftAccessor.getWindowContentScale(), 0.5F), null, composer, 0, 4);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContentPrimary(JoinMultiplayerScreen joinMultiplayerScreen, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         NebulaTheme.provideTheme(
            null, null, null, ComposableLambdaKt.rememberComposableLambda(-400258205, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiplayerProxyButton.renderContent(joinMultiplayerScreen, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public final static class ComposeSceneWidget extends ComposeAbstractWidget {
      public final Object sceneKey;
      public final Function0 densityProvider;
      public final Function3 onMeasured;
      public final Function2 content;

      public ComposeSceneWidget(Object sceneKey2, Component component, Function0 densityProvider2, Function3 onMeasured2, Function2 content2) {
         super(component);
         this.sceneKey = sceneKey2;
         this.densityProvider = densityProvider2;
         this.onMeasured = onMeasured2;
         this.content = content2;
      }

      @Override
      public ComposeScene createComposeScene() {
         ComposeScene orCreateSceneDefault = ComposeSceneCache.getOrCreateSceneDefault(ComposeSceneCache.INSTANCE, this.sceneKey, false, this.content, 2, null);
         orCreateSceneDefault.setDensity((Density)this.densityProvider.invoke());
         int width2 = MinecraftAccessor.getInstance().getWindow().getWidth();
         int height2 = MinecraftAccessor.getInstance().getWindow().getHeight();
         ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
            orCreateSceneDefault, ComposeUnits.intSizeBox(ComposeUnits.intSize((long)width2 << 32 | (long)height2 & 4294967295L))
         );
         return orCreateSceneDefault;
      }

      @Override
      public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int idx, int offset, float floatVal) {
         ComposeScene composeScene = this.createComposeScene();
         ComposeSceneManager.stepSceneFrame(composeScene, System.nanoTime());
         float guiScale = (float)MinecraftAccessor.getInstance().getWindow().getGuiScale();
         long measuredSize = ComposeSceneCache.INSTANCE.getMeasuredSize(this.sceneKey);
         int index = (int)((float)Math.ceil((double)((float)((int)(measuredSize >> 32)) / guiScale)));
         this.setSize(index, (int)((float)Math.ceil((double)((float)((int)(measuredSize & 4294967295L)) / guiScale))));
         this.onMeasured.invoke(this, this.width, this.height);
         this.getSceneHost().setOriginX((double)this.getX());
         this.getSceneHost().setOriginY((double)this.getY());
         this.syncWindowScale();
         ComposeGuiBridge.processGuiGraphics(graphics, (float)this.getX(), (float)this.getY(), ((kotlin.jvm.functions.Function1) nebulaCanvasBase -> MultiplayerProxyButton.ComposeSceneWidget.drawComposeScene(composeScene, (NebulaCanvasBase) nebulaCanvasBase)));
         ComposeSceneManager.applyPointerCursor(graphics, composeScene);
      }

      public static final Unit drawComposeScene(ComposeScene composeScene, NebulaCanvasBase nebulaCanvasBase) {
         composeScene.draw(nebulaCanvasBase);
         return Unit.INSTANCE;
      }
   }
}
