package zip.nebula.client.ui.compose.bridge;

import androidx.annotation.EmptySuper;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope.DrawParams;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.node.DrawModifierNode;
import androidx.compose.ui.node.DrawModifierNodeKt;
import androidx.compose.ui.node.ModifierNodeElement;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.LayoutDirection;
import com.mojang.blaze3d.platform.Window;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.ui.compose.adapter.PointerInputModifierNodeAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.render.canvas.ComposeClipMask;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.GuiGraphicsComposeSink;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ComposeGuiBridge {
    private static final long LOWER_32_BIT_MASK = 0xFFFFFFFFL;
    private static final float ITEM_ICON_SIZE = 16.0F;
    private static final int PLAYER_FACE_SIZE = 8;

    public static final CanvasDrawScope canvasDrawScope = new CanvasDrawScope();

    private ComposeGuiBridge() {
    }

    @SuppressWarnings("rawtypes")
    public static void valueWithDefaults(
        GuiGraphicsExtractor graphics,
        Object key,
        Density density,
        boolean interactive,
        Function2 content,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 2) != 0) {
            density = resolveDensity();
        }
        if ((defaultMask & 4) != 0) {
            interactive = false;
        }
        processGuiGraphicsAlt(graphics, key, density, interactive, content);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void processGuiGraphics(
        GuiGraphicsExtractor graphics,
        float offsetX,
        float offsetY,
        Function1 callback
    ) {
        Matrix3x2fStack pose = graphics.pose();
        if (pose == null) {
            return;
        }
        int guiScaleInt = resolveCountPrimary();
        float guiScale = (float) guiScaleInt;
        float[] matrix = new float[16];
        matrix[0] = pose.m00();
        matrix[1] = pose.m01();
        matrix[4] = pose.m10();
        matrix[5] = pose.m11();
        matrix[10] = 1.0F;
        matrix[12] = guiScale * (pose.m00() * offsetX + pose.m10() * offsetY + pose.m20());
        matrix[13] = guiScale * (pose.m01() * offsetX + pose.m11() * offsetY + pose.m21());
        matrix[15] = 1.0F;

        Window window = MinecraftAccessor.getInstance().getWindow();
        ScreenRectangle scissor = graphics.scissorStack.peek();
        ComposeClipMask clipMask = scissor != null
            ? new ComposeClipMask(
                (float) scissor.left() * guiScale,
                (float) scissor.top() * guiScale,
                (float) scissor.right() * guiScale,
                (float) scissor.bottom() * guiScale
            )
            : ComposeClipMask.COMPANION.createFactor((float) window.getWidth(), (float) window.getHeight());

        GuiGraphicsComposeSink sink = new GuiGraphicsComposeSink(
            ComposeGpuResources.INSTANCE.getVertexBatchAlt(),
            graphics,
            guiScaleInt
        );
        NebulaComposeCanvas canvas = new NebulaComposeCanvas(sink, window.getWidth(), window.getHeight(), matrix, clipMask);
        try {
            callback.invoke(canvas);
        } finally {
            canvas.flushAndRestoreAll();
        }
    }

    @SuppressWarnings("rawtypes")
    public static Unit resolveScopedContent(Function3 content, DrawScope drawScope) {
        float guiScale = (float) resolveCountPrimary();
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float scaledWidth = Float.intBitsToFloat((int) (scopeSize >> 32)) / guiScale;
        float scaledHeight = Float.intBitsToFloat((int) (scopeSize & LOWER_32_BIT_MASK)) / guiScale;
        Rect rect = ComposeTextUnitReflectBridge.SizeKt_toRect_uvyYCjk(scopeSize);
        renderDrawScope(
            drawScope,
            rect,
            graphics -> resolveScopedContent(content, scaledWidth, scaledHeight, (GuiGraphicsExtractor) graphics)
        );
        return Unit.INSTANCE;
    }

    public static Density resolveDensity() {
        return ComposeTextUnitReflectBridge.DensityKt_Density$default(MinecraftAccessor.getWindowContentScale(), 0.0F, 2, null);
    }

    public static Density resolveDensityPrimary() {
        return DensityKt.Density((float) resolveCountPrimary(), 1.0F);
    }

    public static int resolveCount() {
        return resolveCountPrimary();
    }

    @SuppressWarnings("rawtypes")
    public static void processGuiGraphics(GuiGraphicsExtractor graphics, Density density, Function1 callback) {
        Window window = MinecraftAccessor.getInstance().getWindow();
        processGuiGraphics(
            graphics,
            0.0F,
            0.0F,
            (float) window.getGuiScaledWidth(),
            (float) window.getGuiScaledHeight(),
            density,
            callback
        );
    }

    public static void processGuiGraphics(
        GuiGraphicsExtractor graphics,
        ComposeScene composeScene,
        long nanoTime,
        float offsetX,
        float offsetY
    ) {
        processGuiGraphics(
            graphics,
            offsetX,
            offsetY,
            canvas -> resolveComposeScene(composeScene, nanoTime, (NebulaCanvasBase) canvas)
        );
        ComposeSceneManager.applyPointerCursor(graphics, composeScene);
    }

    @SuppressWarnings("rawtypes")
    public static void valueWithDefaults(
        GuiGraphicsExtractor graphics,
        Density density,
        Function1 callback,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 1) != 0) {
            density = resolveDensityPrimary();
        }
        processGuiGraphics(graphics, density, callback);
    }

    @SuppressWarnings("rawtypes")
    public static void processGuiGraphicsAlt(
        GuiGraphicsExtractor graphics,
        Object key,
        Density density,
        boolean interactive,
        Function2 content
    ) {
        Window window = MinecraftAccessor.getInstance().getWindow();
        float guiScale = (float) resolveCountPrimary();
        processGuiGraphics(
            graphics,
            key,
            0.0F,
            0.0F,
            (float) window.getWidth() / guiScale,
            (float) window.getHeight() / guiScale,
            density,
            interactive,
            content
        );
    }

    public static Unit resolveTimestamp(long packedOffset, float sizePx, PlayerSkin skin, GuiGraphicsExtractor graphics) {
        float guiScale = (float) resolveCountPrimary();
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        float tx = Float.intBitsToFloat((int) (packedOffset >> 32)) / guiScale;
        float ty = Float.intBitsToFloat((int) (packedOffset & LOWER_32_BIT_MASK)) / guiScale;
        pose.translate(tx, ty);
        pose.scale(sizePx / guiScale / (float) PLAYER_FACE_SIZE);
        PlayerFaceExtractor.extractRenderState(graphics, skin, 0, 0, PLAYER_FACE_SIZE);
        pose.popMatrix();
        return Unit.INSTANCE;
    }

    public static Unit resolveComposeScene(ComposeScene composeScene, long nanoTime, NebulaCanvasBase canvas) {
        ComposeSceneManager.renderScene(composeScene, canvas, nanoTime);
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    public static Modifier resolveModifier(
        Modifier modifier,
        boolean showDecorations,
        boolean showHoverTooltip,
        Function2 extraOverlay,
        Function0 itemSupplier
    ) {
        Modifier targetModifier = showHoverTooltip ? resolveModifierPrimary(modifier, itemSupplier) : modifier;
        return resolveModifierAlt(
            targetModifier,
            (graphics, widthObj, heightObj) -> resolveActionCallback(
                itemSupplier,
                showDecorations,
                extraOverlay,
                (GuiGraphicsExtractor) graphics,
                KotlinReflectBridge.unboxFloat(widthObj),
                KotlinReflectBridge.unboxFloat(heightObj)
            )
        );
    }

    private static int resolveCountPrimary() {
        return MinecraftAccessor.getInstance().getWindow().getGuiScale();
    }

    public static void processDrawScope(DrawScope drawScope, PlayerSkin skin, long topLeftOffset, float sizePx) {
        long sizeBits = (long) Float.floatToRawIntBits(sizePx);
        long packedSize = ComposeUnits.sizeRaw((sizeBits << 32) | (sizeBits & LOWER_32_BIT_MASK));
        renderDrawScope(
            drawScope,
            ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(topLeftOffset, packedSize),
            graphics -> resolveTimestamp(topLeftOffset, sizePx, skin, (GuiGraphicsExtractor) graphics)
        );
    }

    public static void invokeWithDefaults(
        GuiGraphicsExtractor graphics,
        ComposeScene composeScene,
        long nanoTime,
        float offsetX,
        float offsetY,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 2) != 0) {
            nanoTime = System.nanoTime();
        }
        if ((defaultMask & 4) != 0) {
            offsetX = 0.0F;
        }
        if ((defaultMask & 8) != 0) {
            offsetY = 0.0F;
        }
        processGuiGraphics(graphics, composeScene, nanoTime, offsetX, offsetY);
    }

    @SuppressWarnings("rawtypes")
    public static void valueWithDefaults(
        GuiGraphicsExtractor graphics,
        Object key,
        float offsetX,
        float offsetY,
        float width,
        float height,
        Density density,
        boolean interactive,
        Function2 content,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 32) != 0) {
            density = resolveDensityPrimary();
        }
        if ((defaultMask & 64) != 0) {
            interactive = false;
        }
        processGuiGraphics(graphics, key, offsetX, offsetY, width, height, density, interactive, content);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void processGuiGraphics(
        GuiGraphicsExtractor graphics,
        Object key,
        float offsetX,
        float offsetY,
        float width,
        float height,
        Density density,
        boolean interactive,
        Function2 content
    ) {
        float guiScale = (float) resolveCountPrimary();
        ComposeScene scene = ComposeSceneCache.INSTANCE.getOrCreateScene(key, interactive, content);
        int pixelWidth = (int) ((float) Math.ceil((double) (width * guiScale)));
        int pixelHeight = (int) ((float) Math.ceil((double) (height * guiScale)));
        long packedIntSize = ComposeUnits.intSize(((long) pixelWidth << 32) | ((long) pixelHeight & LOWER_32_BIT_MASK));
        ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(scene, ComposeUnits.intSizeBox(packedIntSize));
        scene.setDensity(density);
        processGuiGraphics(graphics, scene, System.nanoTime(), offsetX, offsetY);
    }

    private static void processGuiGraphicsAlt(
        GuiGraphicsExtractor graphics,
        ItemStack stack,
        float width,
        float height
    ) {
        Matrix3x2fStack pose = graphics.pose();
        Window window = MinecraftAccessor.getInstance().getWindow();
        double mouseX = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
        double mouseY = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
        float left = pose.m20();
        float top = pose.m21();
        float right = left + width * pose.m00();
        float bottom = top + height * pose.m11();
        boolean insideBounds = mouseX >= (double) left
            && mouseX < (double) right
            && mouseY >= (double) top
            && mouseY < (double) bottom;
        if (insideBounds && graphics.containsPointInScissor((int) mouseX, (int) mouseY)) {
            graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, stack, (int) mouseX, (int) mouseY);
        }
    }

    @SuppressWarnings("rawtypes")
    public static Unit resolveActionCallback(Function0 skinSupplier, DrawScope drawScope) {
        PlayerSkin skin = (PlayerSkin) skinSupplier.invoke();
        if (skin != null) {
            long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
            float width = Float.intBitsToFloat((int) (scopeSize >> 32));
            float height = Float.intBitsToFloat((int) (scopeSize & LOWER_32_BIT_MASK));
            processDrawScope(drawScope, skin, ComposeUnits.offsetZero(), Math.min(width, height));
        }
        return Unit.INSTANCE;
    }

    public static void processGuiGraphicsPrimary(
        GuiGraphicsExtractor graphics,
        ItemStack stack,
        float width,
        float height
    ) {
        processGuiGraphicsAlt(graphics, stack, width, height);
    }

    @SuppressWarnings("rawtypes")
    public static Unit renderContent(
        Modifier modifier,
        Function3 content,
        int changed,
        int defaultFlags,
        Composer composer,
        int scopeChanged
    ) {
        renderSection(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), defaultFlags);
        return Unit.INSTANCE;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Unit resolveScopedContent(
        Function3 content,
        float width,
        float height,
        GuiGraphicsExtractor graphics
    ) {
        content.invoke(graphics, width, height);
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    public static Modifier resolveModifier(Modifier modifier, Function0 skinSupplier) {
        return DrawModifierKt.drawBehind(modifier, drawScope -> resolveActionCallback(skinSupplier, drawScope));
    }

    @SuppressWarnings("rawtypes")
    public static void renderSection(
        Modifier modifier,
        Function3 content,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1402401601);
        int dirty = changed;
        if ((defaultFlags & 1) != 0) {
            dirty |= 6;
        } else if ((changed & 6) == 0) {
            dirty |= composer.changed(modifier) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(content) ? 32 : 16;
        }

        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            SpacerKt.Spacer(resolveModifierAlt(modifier, content), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedModifier = modifier;
            scope.updateScope((recomposer, flags) -> renderContent(
                capturedModifier,
                content,
                changed,
                defaultFlags,
                (Composer) recomposer,
                ((Number) flags).intValue()
            ));
        }
    }

    @SuppressWarnings("rawtypes")
    public static Modifier invokeWithDefaultsAlt(
        Modifier modifier,
        boolean showDecorations,
        boolean showHoverTooltip,
        Function2 extraOverlay,
        Function0 itemSupplier,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 1) != 0) {
            showDecorations = false;
        }
        if ((defaultMask & 2) != 0) {
            showHoverTooltip = false;
        }
        if ((defaultMask & 4) != 0) {
            extraOverlay = null;
        }
        return resolveModifier(modifier, showDecorations, showHoverTooltip, extraOverlay, itemSupplier);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Unit resolveActionCallback(
        Function0 itemSupplier,
        boolean showDecorations,
        Function2 extraOverlay,
        GuiGraphicsExtractor graphics,
        float width,
        float height
    ) {
        ItemStack stack = (ItemStack) itemSupplier.invoke();
        if (stack.isEmpty()) {
            return Unit.INSTANCE;
        }
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(width / ITEM_ICON_SIZE, height / ITEM_ICON_SIZE);
        graphics.item(stack, 0, 0);
        if (showDecorations) {
            graphics.itemDecorations(MinecraftAccessor.getInstance().font, stack, 0, 0);
        }
        if (extraOverlay != null) {
            extraOverlay.invoke(graphics, stack);
        }
        pose.popMatrix();
        return Unit.INSTANCE;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Unit resolveDensity(
        Density density,
        float width,
        float guiScale,
        float height,
        Function1 callback,
        NebulaCanvasBase nebulaCanvas
    ) {
        CanvasDrawScope scope = canvasDrawScope;
        long widthBits = (long) Float.floatToRawIntBits(width * guiScale);
        long heightBits = (long) Float.floatToRawIntBits(height * guiScale);
        long targetSize = ComposeUnits.sizeRaw((widthBits << 32) | (heightBits & LOWER_32_BIT_MASK));

        DrawParams saved = scope.getDrawParams();
        Density prevDensity = saved.component1();
        LayoutDirection prevDirection = saved.component2();
        Canvas prevCanvas = saved.component3();
        long prevSize = ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_component4_NH_jbRc(saved);

        DrawParams active = scope.getDrawParams();
        active.setDensity(density);
        active.setLayoutDirection(LayoutDirection.Ltr);
        active.setCanvas(nebulaCanvas);
        ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_setSize_uvyYCjk(active, targetSize);

        nebulaCanvas.save();
        try {
            callback.invoke(scope);
        } finally {
            nebulaCanvas.restore();
            DrawParams restore = scope.getDrawParams();
            restore.setDensity(prevDensity);
            restore.setLayoutDirection(prevDirection);
            restore.setCanvas(prevCanvas);
            ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_setSize_uvyYCjk(restore, prevSize);
        }
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    public static Modifier resolveModifierPrimary(Modifier modifier, Function0 itemSupplier) {
        return modifier.then(new CallbackModifierElement(itemSupplier));
    }

    @SuppressWarnings("rawtypes")
    public static void processGuiGraphics(
        GuiGraphicsExtractor graphics,
        float offsetX,
        float offsetY,
        float width,
        float height,
        Density density,
        Function1 callback
    ) {
        float guiScale = (float) resolveCountPrimary();
        processGuiGraphics(
            graphics,
            offsetX,
            offsetY,
            canvas -> resolveDensity(density, width, guiScale, height, callback, (NebulaCanvasBase) canvas)
        );
    }

    @SuppressWarnings("rawtypes")
    public static void renderDrawScope(DrawScope drawScope, Rect rect, Function1 callback) {
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        if (canvas instanceof NebulaCanvasBase nebulaCanvas) {
            nebulaCanvas.drawCustomLayer(rect, callback);
        }
    }

    @SuppressWarnings("rawtypes")
    public static Modifier resolveModifierAlt(Modifier modifier, Function3 content) {
        return DrawModifierKt.drawBehind(modifier, drawScope -> resolveScopedContent(content, drawScope));
    }

    @SuppressWarnings("rawtypes")
    public static final class CallbackModifierElement extends ModifierNodeElement<InteractiveDrawModifierNode> {
        public final Function0 callback;

        public CallbackModifierElement(Function0 callback) {
            this.callback = callback;
        }

        public InteractiveDrawModifierNode createModifierNode() {
            return new InteractiveDrawModifierNode(this.callback);
        }

        public void updateModifierNode(InteractiveDrawModifierNode node) {
            node.setActionCallback(this.callback);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof CallbackModifierElement element && element.callback == this.callback;
        }

        @Override
        public int hashCode() {
            return this.callback.hashCode();
        }

        @Override
        public InteractiveDrawModifierNode create() {
            return this.createModifierNode();
        }

        @Override
        public void update(InteractiveDrawModifierNode node) {
            this.updateModifierNode(node);
        }
    }

    @SuppressWarnings("rawtypes")
    public static final class InteractiveDrawModifierNode extends PointerInputModifierNodeAdapter implements DrawModifierNode {
        public Function0 actionCallback;
        public boolean active;

        public InteractiveDrawModifierNode(Function0 actionCallback) {
            this.actionCallback = actionCallback;
        }

        public void setActionCallback(Function0 actionCallback) {
            this.actionCallback = actionCallback;
        }

        private void updateActiveState(boolean nextActive) {
            if (this.active != nextActive) {
                this.active = nextActive;
                DrawModifierNodeKt.invalidateDraw(this);
            }
        }

        public void onPointerEvent_H0pRuoY(PointerEvent pointerEvent, PointerEventPass pass, long bounds) {
            if (pass != PointerEventPass.Main) {
                return;
            }
            int eventType = ComposeInteraction.pointerEventType(pointerEvent);
            int enterType = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
            int moveType = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
            int exitType = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);

            if (ComposeInteraction.pointerEventTypeEquals(eventType, enterType)
                || ComposeInteraction.pointerEventTypeEquals(eventType, moveType)) {
                this.updateActiveState(true);
            } else if (ComposeInteraction.pointerEventTypeEquals(eventType, exitType)) {
                this.updateActiveState(false);
            }
        }

        @Override
        public void onCancelPointerInput() {
            this.updateActiveState(false);
        }

        @Override
        public void draw(ContentDrawScope contentDrawScope) {
            contentDrawScope.drawContent();
            if (!this.active) {
                return;
            }
            ItemStack stack = (ItemStack) this.actionCallback.invoke();
            if (stack.isEmpty()) {
                return;
            }

            float guiScale = (float) ComposeGuiBridge.resolveCount();
            long scopeSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            float scaledWidth = Float.intBitsToFloat((int) (scopeSize >> 32)) / guiScale;
            float scaledHeight = Float.intBitsToFloat((int) (scopeSize & LOWER_32_BIT_MASK)) / guiScale;
            ComposeGuiBridge.renderDrawScope(
                contentDrawScope,
                ComposeTextUnitReflectBridge.SizeKt_toRect_uvyYCjk(scopeSize),
                graphics -> handleItemStack(stack, scaledWidth, scaledHeight, (GuiGraphicsExtractor) graphics)
            );
        }

        @EmptySuper
        @Override
        public void onDensityChange() {
            super.onDensityChange();
        }

        @Override
        public boolean interceptOutOfBoundsChildEvents() {
            return super.interceptOutOfBoundsChildEvents();
        }

        @Override
        public boolean sharePointerInputWithSiblings() {
            return super.sharePointerInputWithSiblings();
        }

        @Override
        public void onViewConfigurationChange() {
            super.onViewConfigurationChange();
        }

        public long getTouchBoundsExpansion_RZrCHBk() {
            return KotlinReflectBridge.super_PointerInputModifierNode_getTouchBoundsExpansion_RZrCHBk(this);
        }

        public static Unit handleItemStack(ItemStack stack, float width, float height, GuiGraphicsExtractor graphics) {
            ComposeGuiBridge.processGuiGraphicsPrimary(graphics, stack, width, height);
            return Unit.INSTANCE;
        }
    }
}
