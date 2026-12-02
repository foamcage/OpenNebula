package zip.nebula.client.ui.hud.core;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.scene.ComposeScene;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.feature.debug.DebugHudRegistry;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class HudOverlayInputHandler {

    public static final HudOverlayInputHandler INSTANCE = new HudOverlayInputHandler();

    public static final MutableComponent HUD_TITLE = Component.literal("HUD");

    public static final ComposeOverlayWidget defaultBridge = new ComposeOverlayWidget(
        HUD_TITLE,
        (Function0) HudOverlayInputHandler::provideDefaultScene,
        (Function2) (x, y) -> isPointerOverInteractiveHud(
            KotlinReflectBridge.unboxDouble(x), KotlinReflectBridge.unboxDouble(y)
        )
    );

    public static final ComposeInputBridge debugLogsScrollRouter =
        new ComposeInputBridge((Function0) HudOverlayInputHandler::provideScopedScene);

    private static long toScaledOffset(double cursorX, double cursorY) {
        double guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
        float scaledX = (float) (cursorX * guiScale);
        float scaledY = (float) (cursorY * guiScale);
        long rawX = (long) Float.floatToRawIntBits(scaledX);
        long rawY = (long) Float.floatToRawIntBits(scaledY);
        return ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
    }

    public static final ComposeScene provideDefaultScene() {
        return HudOverlayRenderer.INSTANCE.getOrCreateScene();
    }

    public final ComposeOverlayWidget getDefaultBridge() {
        return defaultBridge;
    }

    public final void pollDefaultBridge() {
        if (!(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
            defaultBridge.closeComposeScene();
        }
    }

    public static final ComposeScene provideScrollScene() {
        return HudOverlayRenderer.INSTANCE.getOrCreateScene();
    }

    @JvmStatic
    public static final boolean tryHandleDebugLogsScroll(long windowHandle, double scrollX, double scrollY) {
        boolean ctrlHeld = GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
        if (!ctrlHeld || !DebugHudRegistry.getHudPanel().isStateAlternate()) {
            return false;
        }
        Rect bounds = HudLayoutRegistry.INSTANCE.resolveBoundsRect(DebugHudRegistry.getHudPanel());
        if (bounds == null) {
            return false;
        }
        debugLogsScrollRouter.dispatchScrollEvent(
            ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(bounds), scrollX, scrollY
        );
        return true;
    }

    public static final boolean isPointerOverInteractiveHud(double cursorX, double cursorY) {
        return INSTANCE.isCursorOverHudElement(cursorX, cursorY);
    }

    public static final boolean evaluateScopedHitTest(Function1 callback, double cursorX, double cursorY) {
        long scaledOffset = toScaledOffset(cursorX, cursorY);
        return !(Boolean) callback.invoke(ComposeUnits.offsetBox(scaledOffset));
    }

    private boolean isCursorOverHudElement(double cursorX, double cursorY) {
        if (HudLayoutRegistry.INSTANCE.isState() || MinecraftAccessor.getInstance().gui.hud.isHidden()) {
            return false;
        }
        long scaledOffset = toScaledOffset(cursorX, cursorY);
        for (Object item : HudLayoutRegistry.INSTANCE.getObservableList()) {
            HudPanelEntry entry = (HudPanelEntry) item;
            if (!entry.isPrimaryEnabled() || !HudLayoutRegistry.INSTANCE.isHudPanel(entry)) {
                continue;
            }
            Rect bounds = HudLayoutRegistry.INSTANCE.resolveBoundsRect(entry);
            if (bounds != null && ComposeUnits.rectContains(bounds, scaledOffset)) {
                return true;
            }
        }
        return false;
    }

    public final ComposeOverlayWidget createScopedBridge(Function1 callback) {
        return new ComposeOverlayWidget(
            HUD_TITLE,
            (Function0) HudOverlayInputHandler::provideScrollScene,
            (Function2) (x, y) -> evaluateScopedHitTest(
                callback, KotlinReflectBridge.unboxDouble(x), KotlinReflectBridge.unboxDouble(y)
            )
        );
    }

    public static final ComposeScene provideScopedScene() {
        return HudOverlayRenderer.INSTANCE.getOrCreateScene();
    }
}
