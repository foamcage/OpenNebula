package zip.nebula.client.feature.routes.editor;

import androidx.compose.ui.geometry.Rect;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.List;
import kotlin.ranges.RangesKt;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class RouteEditorInputHandler {

    private RouteEditorInputHandler() {
    }

    static void openPanelScreenIfReady(RouteEditorFeature feature) {
        if (feature.getBuilderSession() == null
            || MacroLifecycleManager.INSTANCE.getActiveMacro() != null
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.hud.isHidden()) {
            return;
        }
        HudLayoutRegistry.INSTANCE.applyHudPanel(RouteEditorFeature.hudPanel);
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new RouteEditorFeature.RouteEditorScreen());
    }

    static void cycleMode(RouteEditorFeature feature, boolean forward) {
        List modes = feature.getItems();
        int rawIndex = modes.indexOf(feature.getState()) + (forward ? 1 : -1);
        int modIndex = Math.floorMod(rawIndex, modes.size());
        feature.updateState((RouteEditorFeature.Mode) modes.get(modIndex));
    }

    static boolean handleEscapeKey(int keyCode, int action) {
        RouteDraft session = RouteEditorFeature.INSTANCE.getBuilderSession();
        if (session == null || keyCode != 256 || action != 1 || MinecraftAccessor.getInstance().gui.screen() != null) {
            return false;
        }
        long nowMs = System.currentTimeMillis();
        if (RouteEditorFeature.INSTANCE.isState() && nowMs > RouteEditorFeature.primaryTimestamp) {
            RouteEditorFeature.primaryTimestamp = nowMs + 2500L;
            RouteEditorFeature.INSTANCE.processText("Esc again to discard your changes", 2500L);
            return true;
        }
        if (RouteEditorFeature.INSTANCE.isState()) {
            NebulaChatLogger.processTextPrimary(
                "Route Editor",
                "Discarded the changes to \"" + session.getName() + "\"."
            );
        }
        RouteEditorFeature.INSTANCE.openTarget();
        return true;
    }

    static boolean handleShortcutKey(RouteEditorFeature feature, int keyCode) {
        boolean ctrlDown = isAnyKeyDown(341, 345);
        if (ctrlDown && keyCode == 90) {
            feature.processUndo();
            return true;
        }
        if (ctrlDown && keyCode == 89) {
            feature.processRedo();
            return true;
        }
        if (ctrlDown && keyCode == 83) {
            feature.processTargetAlternate();
            return true;
        }
        if (keyCode == 261) {
            feature.processTarget();
            return true;
        }
        if (keyCode == 91) {
            feature.applyCountSecondary(feature.getCount() - 1);
            return true;
        }
        if (keyCode == 93) {
            feature.applyCountSecondary(feature.getCount() + 1);
            return true;
        }
        return false;
    }

    static boolean isPanelKeyHeld(RouteEditorFeature feature) {
        Type keyType = feature.getPanelKey().getKey().getType();
        int keyValue = feature.getPanelKey().getKey().getValue();
        return switch (keyType) {
            case KEYSYM -> isAnyKeyDown(keyValue);
            case MOUSE -> GLFW.glfwGetMouseButton(MinecraftAccessor.getInstance().getWindow().handle(), keyValue) == 1;
            default -> false;
        };
    }

    static boolean isAnyKeyDown(int... keyCodes) {
        long windowHandle = MinecraftAccessor.getInstance().getWindow().handle();
        for (int keyCode : keyCodes) {
            if (GLFW.glfwGetKey(windowHandle, keyCode) == 1) {
                return true;
            }
        }
        return false;
    }

    static void onKeyPressed(RouteEditorFeature feature, KeyPressedEvent event) {
        if (feature.getBuilderSession() != null && !feature.hasState() && feature.isCount(event.getKey().getValue())) {
            event.cancel();
        }
    }

    static void onKeyState(RouteEditorFeature feature, KeyStateEvent event) {
        if (feature.getBuilderSession() != null
            && event.isState()
            && event.getKey().getValue() == 83
            && isAnyKeyDown(341, 345)) {
            event.cancel();
        }
    }

    static void onStartAttack(RouteEditorFeature feature, ClickInteractionEvent.StartAttack event) {
        if (feature.getBuilderSession() == null || feature.hasState()) {
            return;
        }
        RouteEditorFeature.Aim aim = feature.resolveTarget();
        if (aim != null) {
            event.cancel();
            feature.processBlockPos(aim.getPos());
        }
    }

    static void onStartUseItem(RouteEditorFeature feature, ClickInteractionEvent.StartUseItem event) {
        if (feature.getBuilderSession() == null
            || feature.hasState()
            || MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            return;
        }
        if (RouteEditorFeature.secondaryEnabled) {
            event.cancel();
            return;
        }
        if (!RouteEditorFeature.primaryEnabled) {
            RouteEditorFeature.Aim aim = feature.resolveTarget();
            if (aim != null && feature.hasBlockPos(aim.getPos())) {
                RouteEditorFeature.secondaryEnabled = true;
                event.cancel();
            }
        }
    }

    static void onPickBlock(RouteEditorFeature feature, ClickInteractionEvent.PickBlock event) {
        if (feature.getBuilderSession() != null && !feature.hasState()) {
            event.cancel();
            feature.applyEnabled(!MinecraftAccessor.getPlayer().isShiftKeyDown());
        }
    }

    static void onContinueAttack(RouteEditorFeature feature, ClickInteractionEvent.ContinueAttack event) {
        if (feature.getBuilderSession() != null && !feature.hasState()) {
            event.cancel();
        }
    }

    static void onTickEnd() {
        RouteEditorFeature.primaryEnabled = MinecraftAccessor.getInstance().options.keyUse.isDown();
        if (!RouteEditorFeature.primaryEnabled) {
            RouteEditorFeature.secondaryEnabled = false;
        }
    }

    static void updateHudPanelPosition(long packedOffset) {
        long screenSize = HudLayoutRegistry.INSTANCE.getTimestampPrimary();
        if (ComposeTextUnitReflectBridge.IntSize_equals_impl0(screenSize, ComposeUnits.intSizeZero())) {
            return;
        }
        float targetX = Float.intBitsToFloat((int) (packedOffset >> 32));
        float targetY = Float.intBitsToFloat((int) (packedOffset & 4294967295L));
        int screenW = (int) (screenSize >> 32);
        int screenH = (int) (screenSize & 4294967295L);
        long panelSize = RouteEditorFeature.hudPanel.getTimestamp();
        int panelW = (int) (panelSize >> 32);
        int panelH = (int) (panelSize & 4294967295L);

        float clampedX = RangesKt.coerceIn(targetX, 0.0F, (float) RangesKt.coerceAtLeast(screenW - panelW, 0));
        float clampedY = RangesKt.coerceIn(targetY, 0.0F, (float) RangesKt.coerceAtLeast(screenH - panelH, 0));
        HudLayout currentLayout = RouteEditorFeature.hudPanel.getState();
        if (currentLayout == null) {
            currentLayout = new HudLayout(0.0F, 0.0F);
        }
        RouteEditorFeature.hudPanel.updateState(
            HudLayout.copyWithDefaults(
                currentLayout,
                clampedX / (float) screenW,
                clampedY / (float) screenH,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                112,
                null
            )
        );
    }

    static boolean isCursorInsideHudPanel(double mouseX, double mouseY) {
        if (MinecraftAccessor.getInstance().gui.hud.isHidden()
            || !HudLayoutRegistry.INSTANCE.isHudPanel(RouteEditorFeature.hudPanel)) {
            return false;
        }
        Rect bounds = HudLayoutRegistry.INSTANCE.resolveBoundsRect(RouteEditorFeature.hudPanel);
        if (bounds == null) {
            return false;
        }
        int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
        float scaledX = (float) (mouseX * guiScale);
        float scaledY = (float) (mouseY * guiScale);
        long rawX = Float.floatToRawIntBits(scaledX);
        long rawY = Float.floatToRawIntBits(scaledY) & 4294967295L;
        return ComposeUnits.rectContains(bounds, ComposeUnits.offset((rawX << 32) | rawY));
    }

    static Boolean handleScreenKeyPressed(RouteEditorFeature.RouteEditorScreen screen, KeyEvent keyEvent) {
        if (RouteEditorFeature.INSTANCE.isEnabled()) {
            if (keyEvent.key() == 256) {
                RouteEditorFeature.INSTANCE.processTargetFallback();
            } else {
                screen.editorState.onKeyPressed(keyEvent);
            }
            return true;
        }
        if (RouteEditorFeature.INSTANCE.isType(Type.KEYSYM, keyEvent.key())) {
            return closeScreenIfNotHeld(screen);
        }
        int keyCode = keyEvent.key();
        if (keyCode >= 49 && keyCode < 58) {
            RouteEditorFeature.INSTANCE.applyCountPrimary(keyCode - 49);
            return true;
        }
        if (RouteEditorFeature.INSTANCE.isCount(keyCode)) {
            return true;
        }
        return null;
    }

    static boolean handleScreenKeyReleased(RouteEditorFeature.RouteEditorScreen screen, KeyEvent keyEvent) {
        if (RouteEditorFeature.INSTANCE.isType(Type.KEYSYM, keyEvent.key()) && screen.enabled) {
            return releaseScreenHoldClose(screen);
        }
        if (RouteEditorFeature.INSTANCE.isEnabled()) {
            screen.editorState.onKeyReleased(keyEvent);
        }
        return true;
    }

    static boolean closeScreenIfNotHeld(RouteEditorFeature.RouteEditorScreen screen) {
        if (!screen.enabled) {
            screen.onClose();
        }
        return true;
    }

    static boolean releaseScreenHoldClose(RouteEditorFeature.RouteEditorScreen screen) {
        screen.enabled = false;
        if (!RouteEditorFeature.INSTANCE.isEnabled() && System.currentTimeMillis() - screen.timestamp > 250L) {
            screen.onClose();
        }
        return true;
    }
}
