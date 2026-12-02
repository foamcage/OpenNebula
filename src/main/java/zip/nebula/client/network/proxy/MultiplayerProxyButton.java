package zip.nebula.client.network.proxy;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.Density;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeAbstractWidget;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class MultiplayerProxyButton {
    public static final MultiplayerProxyButton INSTANCE = new MultiplayerProxyButton();
    public static final MutableComponent labelComponent = Component.literal("Proxy");

    @JvmStatic
    public static final ComposeSceneWidget createJoinMultiplayerScreen(
        JoinMultiplayerScreen joinMultiplayerScreen
    ) {
        return new ComposeSceneWidget(
            joinMultiplayerScreen,
            labelComponent,
            (Function0) MultiplayerProxyButton::resolveDensity,
            (Function3) (widget, widthObj, heightObj) -> resolveJoinMultiplayerScreen(
                joinMultiplayerScreen,
                (ComposeSceneWidget) widget,
                KotlinReflectBridge.unboxInt(widthObj),
                KotlinReflectBridge.unboxInt(heightObj)
            ),
            ComposableLambdaKt.composableLambdaInstance(
                794531431,
                true,
                (Function2) (composer, number) -> renderContentPrimary(
                    joinMultiplayerScreen,
                    (Composer) composer,
                    ((Number) number).intValue()
                )
            )
        );
    }

    public static final Density resolveDensity() {
        float guiScale = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale();
        return ComposeTextUnitReflectBridge.DensityKt_Density$default(guiScale, 0.0F, 2, null);
    }

    public static final Unit resolveJoinMultiplayerScreen(
        JoinMultiplayerScreen joinMultiplayerScreen,
        ComposeSceneWidget composeSceneWidget,
        int idx,
        int index
    ) {
        composeSceneWidget.setPosition(joinMultiplayerScreen.width - 5 - idx, 6);
        return Unit.INSTANCE;
    }

    public static final Unit resolveJoinMultiplayerScreen(JoinMultiplayerScreen joinMultiplayerScreen) {
        ProxyManagerScreen.INSTANCE.openParentScreen(joinMultiplayerScreen);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @SuppressWarnings("unchecked")
    public static final Unit renderContent(
        JoinMultiplayerScreen joinMultiplayerScreen,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changedInstance(joinMultiplayerScreen);
            Object remembered = ComposeStateUtils.remember(
                composer,
                changed,
                () -> (Function0) () -> resolveJoinMultiplayerScreen(joinMultiplayerScreen)
            );
            float scale = RangesKt.coerceAtLeast(MinecraftAccessor.getWindowContentScale(), 0.5F);
            ProxyManagerPanel.renderPanelSecondary((Function0) remembered, scale, null, composer, 0, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @SuppressWarnings("unchecked")
    public static final Unit renderContentPrimary(
        JoinMultiplayerScreen joinMultiplayerScreen,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            Function2 contentLambda = ComposableLambdaKt.rememberComposableLambda(
                -400258205,
                true,
                (Function2) (composer, number) -> renderContent(
                    joinMultiplayerScreen,
                    (Composer) composer,
                    ((Number) number).intValue()
                ),
                composer2,
                54
            );
            NebulaTheme.provideTheme(null, null, null, contentLambda, composer2, 3072, 7);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class ComposeSceneWidget extends ComposeAbstractWidget {
        public final Object sceneKey;
        public final Function0 densityProvider;
        public final Function3 onMeasured;
        public final Function2 content;

        public ComposeSceneWidget(
            Object sceneKey2,
            Component component,
            Function0 densityProvider2,
            Function3 onMeasured2,
            Function2 content2
        ) {
            super(component);
            this.sceneKey = sceneKey2;
            this.densityProvider = densityProvider2;
            this.onMeasured = onMeasured2;
            this.content = content2;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ComposeScene createComposeScene() {
            ComposeScene scene = ComposeSceneCache.getOrCreateSceneDefault(
                ComposeSceneCache.INSTANCE,
                this.sceneKey,
                false,
                this.content,
                2,
                null
            );
            scene.setDensity((Density) this.densityProvider.invoke());
            int winWidth = MinecraftAccessor.getInstance().getWindow().getWidth();
            int winHeight = MinecraftAccessor.getInstance().getWindow().getHeight();
            long packedSize = ((long) winWidth << 32) | ((long) winHeight & 0xFFFFFFFFL);
            ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
                scene,
                ComposeUnits.intSizeBox(ComposeUnits.intSize(packedSize))
            );
            return scene;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int idx, int offset, float floatVal) {
            ComposeScene composeScene = this.createComposeScene();
            ComposeSceneManager.stepSceneFrame(composeScene, System.nanoTime());
            float guiScale = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale();
            long measuredSize = ComposeSceneCache.INSTANCE.getMeasuredSize(this.sceneKey);
            int scaledWidth = (int) Math.ceil(((float) ((int) (measuredSize >> 32))) / guiScale);
            int scaledHeight = (int) Math.ceil(((float) ((int) (measuredSize & 0xFFFFFFFFL))) / guiScale);
            this.setSize(scaledWidth, scaledHeight);
            this.onMeasured.invoke(this, Integer.valueOf(this.width), Integer.valueOf(this.height));
            this.getSceneHost().setOriginX(this.getX());
            this.getSceneHost().setOriginY(this.getY());
            this.syncWindowScale();
            ComposeGuiBridge.processGuiGraphics(
                graphics,
                (float) this.getX(),
                (float) this.getY(),
                (Function1) canvas -> drawComposeScene(composeScene, (NebulaCanvasBase) canvas)
            );
            ComposeSceneManager.applyPointerCursor(graphics, composeScene);
        }

        public static final Unit drawComposeScene(ComposeScene composeScene, NebulaCanvasBase nebulaCanvasBase) {
            composeScene.draw(nebulaCanvasBase);
            return Unit.INSTANCE;
        }
    }
}
