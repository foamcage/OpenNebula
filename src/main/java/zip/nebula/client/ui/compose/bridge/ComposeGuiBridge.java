package zip.nebula.client.ui.compose.bridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.annotation.EmptySuper;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.node.DrawModifierNode;
import androidx.compose.ui.node.DrawModifierNodeKt;
import androidx.compose.ui.node.PointerInputModifierNode;
import zip.nebula.client.ui.compose.adapter.PointerInputModifierNodeAdapter;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope.DrawParams;
import androidx.compose.ui.graphics.drawscope.DrawScope;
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
import zip.nebula.client.ui.render.canvas.ComposeClipMask;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.GuiGraphicsComposeSink;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
public final class ComposeGuiBridge {
   public static final CanvasDrawScope canvasDrawScope = new CanvasDrawScope();

   public static void valueWithDefaults(GuiGraphicsExtractor graphics, Object obj, Density density, boolean flag, Function2 block, int idx, Object obj2) {
      if ((idx & 2) != 0) {
         density = resolveDensity();
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      processGuiGraphicsAlt(graphics, obj, density, flag, block);
   }

   public static final void processGuiGraphics(GuiGraphicsExtractor graphics, float floatVal, float floatVal2, Function1 callback) {
      Matrix3x2fStack matrix3x2fStack = graphics.pose();
      if (matrix3x2fStack != null) {
         float amount = (float)resolveCountPrimary();
         float[] floatVals = new float[16];
         floatVals[0] = matrix3x2fStack.m00();
         floatVals[1] = matrix3x2fStack.m01();
         floatVals[4] = matrix3x2fStack.m10();
         floatVals[5] = matrix3x2fStack.m11();
         floatVals[10] = 1.0F;
         floatVals[12] = amount * (matrix3x2fStack.m00() * floatVal + matrix3x2fStack.m10() * floatVal2 + matrix3x2fStack.m20());
         floatVals[13] = amount * (matrix3x2fStack.m01() * floatVal + matrix3x2fStack.m11() * floatVal2 + matrix3x2fStack.m21());
         floatVals[15] = 1.0F;
         Window window = MinecraftAccessor.getInstance().getWindow();
         ScreenRectangle screenRectangle = graphics.scissorStack.peek();
         ComposeClipMask composeClipMask = screenRectangle != null
            ? new ComposeClipMask((float)screenRectangle.left() * amount, (float)screenRectangle.top() * amount, (float)screenRectangle.right() * amount, (float)screenRectangle.bottom() * amount)
            : ComposeClipMask.COMPANION.createFactor((float)window.getWidth(), (float)window.getHeight());
         NebulaComposeCanvas nebulaComposeCanvas = new NebulaComposeCanvas(
            new GuiGraphicsComposeSink(ComposeGpuResources.INSTANCE.getVertexBatchAlt(), graphics, resolveCountPrimary()), window.getWidth(), window.getHeight(), floatVals, composeClipMask
         );

         try {
            callback.invoke(nebulaComposeCanvas);
         } finally {
            nebulaComposeCanvas.flushAndRestoreAll();
         }
      }
   }

   public static final Unit resolveScopedContent(Function3 content, DrawScope drawScope) {
      float amount = (float)resolveCountPrimary();
      long val = ComposeGraphics.drawScopeSize(drawScope);
      int idx = (int)(val >> 32);
      int index = 0;
      float amount2 = Float.intBitsToFloat(idx) / amount;
      long val2 = ComposeGraphics.drawScopeSize(drawScope);
      index = (int)(val2 & 4294967295L);
      float amount3 = Float.intBitsToFloat(index) / amount;
      renderDrawScope(
         drawScope,
         ComposeTextUnitReflectBridge.SizeKt_toRect_uvyYCjk(ComposeGraphics.drawScopeSize(drawScope)),
         ((kotlin.jvm.functions.Function1) graphics -> ComposeGuiBridge.resolveScopedContent(content, amount2, amount3, (GuiGraphicsExtractor) graphics))
      );
      return Unit.INSTANCE;
   }

   public static final Density resolveDensity() {
      return ComposeTextUnitReflectBridge.DensityKt_Density$default(MinecraftAccessor.getWindowContentScale(), 0.0F, 2, null);
   }

   public static final Density resolveDensityPrimary() {
      return DensityKt.Density((float)resolveCountPrimary(), 1.0F);
   }

   public static final int resolveCount() {
      return resolveCountPrimary();
   }

   public static final void processGuiGraphics(GuiGraphicsExtractor graphics, Density density, Function1 callback) {
      Window window = MinecraftAccessor.getInstance().getWindow();
      processGuiGraphics(graphics, 0.0F, 0.0F, (float)window.getGuiScaledWidth(), (float)window.getGuiScaledHeight(), density, callback);
   }

   public static final void processGuiGraphics(GuiGraphicsExtractor graphics, ComposeScene composeScene, long longVal, float floatVal, float floatVal2) {
      processGuiGraphics(graphics, floatVal, floatVal2, ((kotlin.jvm.functions.Function1) nebulaCanvasBase -> ComposeGuiBridge.resolveComposeScene(composeScene, longVal, (NebulaCanvasBase) nebulaCanvasBase)));
      ComposeSceneManager.applyPointerCursor(graphics, composeScene);
   }

   public static void valueWithDefaults(GuiGraphicsExtractor graphics, Density density, Function1 callback, int idx, Object obj) {
      if ((idx & 1) != 0) {
         density = resolveDensityPrimary();
      }

      processGuiGraphics(graphics, density, callback);
   }

   public static final void processGuiGraphicsAlt(GuiGraphicsExtractor graphics, Object obj, Density density, boolean flag, Function2 block) {
      Window window = MinecraftAccessor.getInstance().getWindow();
      float amount = (float)resolveCountPrimary();
      processGuiGraphics(graphics, obj, 0.0F, 0.0F, (float)window.getWidth() / amount, (float)window.getHeight() / amount, density, flag, block);
   }

   public static final Unit resolveTimestamp(long longVal, float floatVal, PlayerSkin playerSkin, GuiGraphicsExtractor graphics) {
      float amount = (float)resolveCountPrimary();
      Matrix3x2fStack matrix3x2fStack = graphics.pose();
      matrix3x2fStack.pushMatrix();
      int idx = (int)(longVal >> 32);
      float amount2 = Float.intBitsToFloat(idx) / amount;
      idx = (int)(longVal & 4294967295L);
      matrix3x2fStack.translate(amount2, Float.intBitsToFloat(idx) / amount);
      matrix3x2fStack.scale(floatVal / amount / 8.0F);
      PlayerFaceExtractor.extractRenderState(graphics, playerSkin, 0, 0, 8);
      matrix3x2fStack.popMatrix();
      return Unit.INSTANCE;
   }

   public static final Unit resolveComposeScene(ComposeScene composeScene, long longVal, NebulaCanvasBase nebulaCanvasBase) {
      ComposeSceneManager.renderScene(composeScene, nebulaCanvasBase, longVal);
      return Unit.INSTANCE;
   }

   public static final Modifier resolveModifier(Modifier modifier, boolean flag, boolean flag2, Function2 block, Function0 action) {
      return resolveModifierAlt(flag2 ? resolveModifierPrimary(modifier, action) : modifier, ((kotlin.jvm.functions.Function3) (graphics, number, number2) -> ComposeGuiBridge.resolveActionCallback(action, flag, block, (GuiGraphicsExtractor) graphics, ((java.lang.Number) number).floatValue(), ((java.lang.Number) number2).floatValue())));
   }

   private static final int resolveCountPrimary() {
      return MinecraftAccessor.getInstance().getWindow().getGuiScale();
   }

   public static final void processDrawScope(DrawScope drawScope, PlayerSkin playerSkin, long longVal, float floatVal) {
      long val = (long)Float.floatToRawIntBits(floatVal);
      long val2 = (long)Float.floatToRawIntBits(floatVal);
      renderDrawScope(
         drawScope,
         ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(longVal, ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L)),
         ((kotlin.jvm.functions.Function1) graphics -> ComposeGuiBridge.resolveTimestamp(longVal, floatVal, playerSkin, (GuiGraphicsExtractor) graphics))
      );
   }

   public static void invokeWithDefaults(GuiGraphicsExtractor graphics, ComposeScene composeScene, long longVal, float floatVal, float floatVal2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = System.nanoTime();
      }

      if ((idx & 4) != 0) {
         floatVal = 0.0F;
      }

      if ((idx & 8) != 0) {
         floatVal2 = 0.0F;
      }

      processGuiGraphics(graphics, composeScene, longVal, floatVal, floatVal2);
   }

   public static void valueWithDefaults(
      GuiGraphicsExtractor graphics,
      Object obj,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      Density density,
      boolean flag,
      Function2 block,
      int idx,
      Object obj2
   ) {
      if ((idx & 32) != 0) {
         density = resolveDensityPrimary();
      }

      if ((idx & 64) != 0) {
         flag = false;
      }

      processGuiGraphics(graphics, obj, floatVal, floatVal2, floatVal3, floatVal4, density, flag, block);
   }

   public static final void processGuiGraphics(
      GuiGraphicsExtractor graphics, Object obj, float floatVal, float floatVal2, float floatVal3, float floatVal4, Density density, boolean flag, Function2 block
   ) {
      float amount = (float)resolveCountPrimary();
      ComposeScene orCreateScene = ComposeSceneCache.INSTANCE.getOrCreateScene(obj, flag, block);
      int idx = (int)((float)Math.ceil((double)(floatVal3 * amount)));
      int index = (int)((float)Math.ceil((double)(floatVal4 * amount)));
      ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
         orCreateScene, ComposeUnits.intSizeBox(ComposeUnits.intSize((long)idx << 32 | (long)index & 4294967295L))
      );
      orCreateScene.setDensity(density);
      processGuiGraphics(graphics, orCreateScene, System.nanoTime(), floatVal, floatVal2);
   }

   private static final void processGuiGraphicsAlt(GuiGraphicsExtractor graphics, ItemStack stack, float floatVal, float floatVal2) {
      Matrix3x2fStack matrix3x2fStack = graphics.pose();
      Window window = MinecraftAccessor.getInstance().getWindow();
      double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
      double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
      float amount = matrix3x2fStack.m20();
      float amount2 = matrix3x2fStack.m21();
      float amount3 = amount + floatVal * matrix3x2fStack.m00();
      float amount4 = amount2 + floatVal2 * matrix3x2fStack.m11();
      boolean flag = scaledXPos >= (double)amount && scaledXPos < (double)amount3 && scaledYPos >= (double)amount2 && scaledYPos < (double)amount4;
      if (flag && graphics.containsPointInScissor((int)scaledXPos, (int)scaledYPos)) {
         graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, stack, (int)scaledXPos, (int)scaledYPos);
      }
   }

   public static final Unit resolveActionCallback(Function0 action, DrawScope drawScope) {
      PlayerSkin playerSkin = (PlayerSkin)action.invoke();
      if (playerSkin != null) {
         PlayerSkin playerSkin2 = playerSkin;
         long val = ComposeUnits.offsetZero();
         long val2 = ComposeGraphics.drawScopeSize(drawScope);
         int idx = (int)(val2 >> 32);
         int index = 0;
         float amount = Float.intBitsToFloat(idx);
         long val3 = ComposeGraphics.drawScopeSize(drawScope);
         index = (int)(val3 & 4294967295L);
         float amount2 = Float.intBitsToFloat(index);
         processDrawScope(drawScope, playerSkin2, val, Math.min(amount, amount2));
      }

      return Unit.INSTANCE;
   }

   public static final void processGuiGraphicsPrimary(GuiGraphicsExtractor graphics, ItemStack stack, float floatVal, float floatVal2) {
      processGuiGraphicsAlt(graphics, stack, floatVal, floatVal2);
   }

   public static final Unit renderContent(Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
      renderSection(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit resolveScopedContent(Function3 content, float floatVal, float floatVal2, GuiGraphicsExtractor graphics) {
      content.invoke(graphics, floatVal, floatVal2);
      return Unit.INSTANCE;
   }

   public static final Modifier resolveModifier(Modifier modifier, Function0 action) {
      return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> ComposeGuiBridge.resolveActionCallback(action, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
   }

   public static final void renderSection(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1402401601);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(content) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if ((defaultFlags & 1) != 0) {
            modifier = Modifier.Companion;
         }

         SpacerKt.Spacer(resolveModifierAlt(modifier, content), composer2, 0);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ComposeGuiBridge.renderContent(captured1, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static Modifier invokeWithDefaultsAlt(Modifier modifier, boolean flag, boolean flag2, Function2 block, Function0 action, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         flag2 = false;
      }

      if ((idx & 4) != 0) {
         block = null;
      }

      return resolveModifier(modifier, flag, flag2, block, action);
   }

   public static final Unit resolveActionCallback(Function0 action, boolean flag, Function2 block, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
      ItemStack stack = (ItemStack)action.invoke();
      if (stack.isEmpty()) {
         return Unit.INSTANCE;
      } else {
         Matrix3x2fStack matrix3x2fStack = graphics.pose();
         matrix3x2fStack.pushMatrix();
         matrix3x2fStack.scale(floatVal / 16.0F, floatVal2 / 16.0F);
         graphics.item(stack, 0, 0);
         if (flag) {
            graphics.itemDecorations(MinecraftAccessor.getInstance().font, stack, 0, 0);
         }

         if (block != null) {
            block.invoke(graphics, stack);
         }

         matrix3x2fStack.popMatrix();
         return Unit.INSTANCE;
      }
   }

   public static final Unit resolveDensity(Density density, float floatVal, float floatVal2, float floatVal3, Function1 callback, NebulaCanvasBase nebulaCanvasBase) {
      CanvasDrawScope canvasDrawScope2 = canvasDrawScope;
      LayoutDirection Ltr = LayoutDirection.Ltr;
      Canvas canvas = nebulaCanvasBase;
      float amount = floatVal * floatVal2;
      float amount2 = floatVal3 * floatVal2;
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      long val3 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
      DrawParams drawParams = canvasDrawScope2.getDrawParams();
      Density density2 = drawParams.component1();
      LayoutDirection layoutDirection = drawParams.component2();
      Canvas canvas2 = drawParams.component3();
      long val4 = ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_component4_NH_jbRc(drawParams);
      DrawParams drawParams2 = canvasDrawScope2.getDrawParams();
      drawParams2.setDensity(density);
      drawParams2.setLayoutDirection(Ltr);
      drawParams2.setCanvas(canvas);
      ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_setSize_uvyYCjk(drawParams2, val3);
      canvas.save();
      callback.invoke(canvasDrawScope2);
      canvas.restore();
      drawParams2 = canvasDrawScope2.getDrawParams();
      drawParams2.setDensity(density2);
      drawParams2.setLayoutDirection(layoutDirection);
      drawParams2.setCanvas(canvas2);
      ComposeGraphicsReflectBridge.CanvasDrawScope$DrawParams_setSize_uvyYCjk(drawParams2, val4);
      return Unit.INSTANCE;
   }

   public static final Modifier resolveModifierPrimary(Modifier modifier, Function0 action) {
      return modifier.then(new ComposeGuiBridge.CallbackModifierElement(action));
   }

   public static final void processGuiGraphics(GuiGraphicsExtractor graphics, float floatVal, float floatVal2, float floatVal3, float floatVal4, Density density, Function1 callback) {
      float amount = (float)resolveCountPrimary();
      processGuiGraphics(graphics, floatVal, floatVal2, ((kotlin.jvm.functions.Function1) nebulaCanvasBase -> ComposeGuiBridge.resolveDensity(density, floatVal3, amount, floatVal4, callback, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final void renderDrawScope(DrawScope drawScope, Rect rect, Function1 callback) {
      Canvas canvas = drawScope.getDrawContext().getCanvas();
      if (canvas instanceof NebulaCanvasBase) {
         (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase)canvas : null).drawCustomLayer(rect, callback);
      }
   }

   public static final Modifier resolveModifierAlt(Modifier modifier, Function3 content) {
      return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> ComposeGuiBridge.resolveScopedContent(content, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
   }

   public final static class CallbackModifierElement extends ModifierNodeElement {
      public final Function0 callback;

      public CallbackModifierElement(Function0 callback2) {
         this.callback = callback2;
      }

      public InteractiveDrawModifierNode createModifierNode() {
         return new InteractiveDrawModifierNode(this.callback);
      }

      public void updateModifierNode(InteractiveDrawModifierNode interactiveDrawModifierNode) {
         interactiveDrawModifierNode.setActionCallback(this.callback);
      }

      @Override
      public boolean equals(Object other) {
         return other instanceof ComposeGuiBridge.CallbackModifierElement && ((ComposeGuiBridge.CallbackModifierElement)other).callback == this.callback;
      }

      @Override
      public int hashCode() {
         return this.callback.hashCode();
      }

      @Override
      public androidx.compose.ui.Modifier.Node create() {
         return this.createModifierNode();
      }

      @Override
      public void update(androidx.compose.ui.Modifier.Node node) {
         this.updateModifierNode((InteractiveDrawModifierNode)node);
      }
   }

    public static final class InteractiveDrawModifierNode extends PointerInputModifierNodeAdapter implements DrawModifierNode {
       public Function0 actionCallback;
       public boolean active;

       public InteractiveDrawModifierNode(Function0 actionCallback2) {
          this.actionCallback = actionCallback2;
       }

       public final void setActionCallback(Function0 actionCallback2) {
          this.actionCallback = actionCallback2;
       }

       private void drawModifierNode(boolean flag) {
          if (this.active != flag) {
             this.active = flag;
             DrawModifierNodeKt.invalidateDraw(this);
          }
       }

       public void onPointerEvent_H0pRuoY(PointerEvent pointerEvent, PointerEventPass pointerEventPass, long longVal) {
          if (pointerEventPass == PointerEventPass.Main) {
             int idx = ComposeInteraction.pointerEventType(pointerEvent);
             if (ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion))
                || ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion))
                )
              {
                this.drawModifierNode(true);
             } else if (ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion))) {
                this.drawModifierNode(false);
             }
          }
       }

       @Override
       public void onCancelPointerInput() {
          this.drawModifierNode(false);
       }

       @Override
       public void draw(ContentDrawScope contentDrawScope) {
          contentDrawScope.drawContent();
          if (this.active) {
             ItemStack stack = (ItemStack)this.actionCallback.invoke();
             if (!stack.isEmpty()) {
                float amount = (float)ComposeGuiBridge.resolveCount();
                long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                int idx = (int)(val >> 32);
                int index = 0;
                float amount2 = Float.intBitsToFloat(idx) / amount;
                long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                index = (int)(val2 & 4294967295L);
                float amount3 = Float.intBitsToFloat(index) / amount;
                ComposeGuiBridge.renderDrawScope(
                   contentDrawScope,
                   ComposeTextUnitReflectBridge.SizeKt_toRect_uvyYCjk(ComposeGraphics.contentDrawScopeSize(contentDrawScope)),
                   ((kotlin.jvm.functions.Function1) graphics -> InteractiveDrawModifierNode.handleItemStack(stack, amount2, amount3, (GuiGraphicsExtractor) graphics))
                );
             }
          }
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

       public static final Unit handleItemStack(ItemStack stack, float floatVal, float floatVal2, GuiGraphicsExtractor graphics) {
          ComposeGuiBridge.processGuiGraphicsPrimary(graphics, stack, floatVal, floatVal2);
          return Unit.INSTANCE;
       }
    }
}
