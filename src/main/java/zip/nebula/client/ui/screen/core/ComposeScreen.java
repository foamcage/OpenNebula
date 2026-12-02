package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.scene.ComposeSceneContext;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public abstract class ComposeScreen extends Screen {
    public final boolean active;
    public final ComposeScene composeScene;
    public final ComposeInputBridge composeHost;
    public final MutableState mutableState;
    public final State uiState;
    public final MutableState activeMutableState;
    public boolean currentActive;

    public ComposeScreen(String title, boolean active) {
        super(Component.nullToEmpty(title));
        this.active = active;
        this.composeScene = ComposeSceneManager.createSceneWithDefaults(null, 1, null);
        this.composeHost = new ComposeInputBridge((Function0) () -> resolveComposeScene(this));
        this.mutableState = ComposeStateUtils.mutableStateOf(new MutableTransitionState(false));
        this.uiState = this.mutableState;
        this.activeMutableState = ComposeStateUtils.mutableStateOf(false);
    }

    public abstract void renderContent(Composer composer, int changed);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        ComposeGuiBridge.invokeWithDefaults(graphics, this.composeScene, 0L, 0.0F, 0.0F, 14, null);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.active) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void repositionElements() {
        this.syncSceneMetrics();
        super.repositionElements();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !(Boolean) this.activeMutableState.getValue();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        this.composeHost.onMousePressed(event);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }
        this.composeHost.onMouseScrolled(mouseX, mouseY, scrollX, scrollY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return this.composeHost.onMouseReleased(event) || super.mouseReleased(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        this.composeHost.onKeyReleased(event);
        return super.keyReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        this.composeHost.onKeyPressed(event);
        return super.keyPressed(event);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
        this.composeHost.onMouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        this.composeHost.onCharTyped(event);
        return true;
    }

    public void renderBackground(GuiGraphicsExtractor graphics) {
        if (!this.active && this.minecraft != null && this.minecraft.level == null) {
            NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
        }
    }

    @Override
    public void added() {
        this.ensureSceneInitialized();
        this.syncSceneMetrics();
        MutableTransitionState transition = new MutableTransitionState(false);
        transition.setTargetState(true);
        this.mutableState.setValue(transition);
        super.added();
    }

    @Override
    public void removed() {
        this.composeHost.releaseAllInputs();
        ((ComposeSceneContext) this.composeScene).getPlatformContext().setPointerIcon(PointerIcon.Companion.getDefault());
        super.removed();
    }

    public final State getTransitionState() {
        return this.uiState;
    }

    public final ComposeScene getComposeScene() {
        return this.composeScene;
    }

    public final MutableState getEscBlockedState() {
        return this.activeMutableState;
    }

    public static final ComposeScene resolveComposeScene(ComposeScreen screen) {
        return screen.composeScene;
    }

    public static final Unit renderCompose(ComposeScreen screen, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            screen.renderContent(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private void syncSceneMetrics() {
        int windowWidth = MinecraftAccessor.getInstance().getWindow().getWidth();
        int windowHeight = MinecraftAccessor.getInstance().getWindow().getHeight();
        long packedSize = (long) windowWidth << 32 | (long) windowHeight & 0xFFFFFFFFL;
        ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
                this.composeScene,
                ComposeUnits.intSizeBox(ComposeUnits.intSize(packedSize))
        );
        this.composeScene.setDensity(
                ComposeTextUnitReflectBridge.DensityKt_Density$default(
                        MinecraftAccessor.getWindowContentScale(),
                        0.0F,
                        2,
                        null
                )
        );
    }

    private void ensureSceneInitialized() {
        if (!this.currentActive) {
            this.currentActive = true;
            ComposeSceneManager.setSceneContent(
                    this.composeScene,
                    ComposableLambdaKt.composableLambdaInstance(
                            2086655598,
                            true,
                            (Function2) (composer, changed) -> renderCompose(
                                    this,
                                    (Composer) composer,
                                    ((Number) changed).intValue()
                            )
                    )
            );
        }
    }
}
