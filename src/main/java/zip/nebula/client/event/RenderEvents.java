package zip.nebula.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.util.render.WorldGeometryBatch;

/** Consolidated RenderEvents family. */
public final class RenderEvents {
    private RenderEvents() {}

    public static final class Render2DEvent extends ClientEvent {
       public final GuiGraphicsExtractor drawContext;
       public final int screenWidth;
       public final int screenHeight;
       public final float tickDelta;

       public final int getScreenHeight() {
          return this.screenHeight;
       }

       public final int getScreenWidth() {
          return this.screenWidth;
       }

       public final GuiGraphicsExtractor getDrawContext() {
          return this.drawContext;
       }

       public Render2DEvent(GuiGraphicsExtractor drawContext2, int screenWidth2, int screenHeight2, float tickDelta2) {
          this.drawContext = drawContext2;
          this.screenWidth = screenWidth2;
          this.screenHeight = screenHeight2;
          this.tickDelta = tickDelta2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof Render2DEvent)) {
             return false;
          } else {
             Render2DEvent render2DEvent = (Render2DEvent)other;
             if (!Objects.equals(this.drawContext, render2DEvent.drawContext)) {
                return false;
             } else if (this.screenWidth != render2DEvent.screenWidth) {
                return false;
             } else {
                return !(this.screenHeight != render2DEvent.screenHeight) && (Float.compare(this.tickDelta, render2DEvent.tickDelta) == 0);
             }
          }
       }

       @Override
       public String toString() {
          float tickDelta2 = this.tickDelta;
          int screenHeight2 = this.screenHeight;
          int screenWidth2 = this.screenWidth;
          GuiGraphicsExtractor drawContext2 = this.drawContext;
          return "Render2DEvent(drawContext=" + drawContext2 + ", screenWidth=" + screenWidth2 + ", screenHeight=" + screenHeight2 + ", tickDelta=" + tickDelta2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.drawContext.hashCode();
          idx = idx * 31 + Integer.hashCode(this.screenWidth);
          idx = idx * 31 + Integer.hashCode(this.screenHeight);
          return idx * 31 + Float.hashCode(this.tickDelta);
       }
    }

    public static final class Render3DEvent extends ClientEvent {
       public final PoseStack matrices;
       public final WorldGeometryBatch geometry;
       public final float tickDelta;
       public final Camera camera;
       public final Frustum frustum;
       public boolean depthEnabled;
       public boolean flushed;


       public final boolean isDepthEnabled() {
          return this.depthEnabled;
       }

       public final boolean isFlushed() {
          return this.flushed;
       }

       public final void setDepthEnabled(boolean depthEnabled2) {
          this.depthEnabled = depthEnabled2;
       }

       public final Frustum getFrustum() {
          return this.frustum;
       }

       public final PoseStack getMatrices() {
          return this.matrices;
       }

       public final float getTickDelta() {
          return this.tickDelta;
       }

       public final Camera getCamera() {
          return this.camera;
       }


       public Render3DEvent(PoseStack matrices2, WorldGeometryBatch geometry2, float tickDelta2, Camera camera2, Frustum frustum2) {
          this.matrices = matrices2;
          this.geometry = geometry2;
          this.tickDelta = tickDelta2;
          this.camera = camera2;
          this.frustum = frustum2;
          this.depthEnabled = true;
       }



       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof Render3DEvent)) {
             return false;
          } else {
             Render3DEvent render3DEvent = (Render3DEvent)other;
             if (!Objects.equals(this.matrices, render3DEvent.matrices)) {
                return false;
             } else if (!Objects.equals(this.geometry, render3DEvent.geometry)) {
                return false;
             } else if (Float.compare(this.tickDelta, render3DEvent.tickDelta) != 0) {
                return false;
             } else {
                return (Objects.equals(this.camera, render3DEvent.camera)) && (Objects.equals(this.frustum, render3DEvent.frustum));
             }
          }
       }

       @Override
       public String toString() {
          Frustum frustum2 = this.frustum;
          Camera camera2 = this.camera;
          float tickDelta2 = this.tickDelta;
          WorldGeometryBatch geometry2 = this.geometry;
          PoseStack matrices2 = this.matrices;
          return "Render3DEvent(matrices=" + matrices2 + ", geometry=" + geometry2 + ", tickDelta=" + tickDelta2 + ", camera=" + camera2 + ", frustum=" + frustum2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.matrices.hashCode();
          idx = idx * 31 + this.geometry.hashCode();
          idx = idx * 31 + Float.hashCode(this.tickDelta);
          idx = idx * 31 + this.camera.hashCode();
          return idx * 31 + this.frustum.hashCode();
       }

       public final WorldGeometryBatch getGeometry() {
          return this.geometry;
       }


       public final void setFlushed(boolean flushed2) {
          this.flushed = flushed2;
       }
    }

    public static final class RenderScreenEvent extends ClientEvent {
       public final Screen screen;
       public final GuiGraphicsExtractor drawContext;
       public final int mouseX;
       public final int mouseY;
       public final float deltaTicks;
       public final int leftPos;
       public final int topPos;
       public final int imageWidth;
       public final int imageHeight;

       public final int getMouseX() {
          return this.mouseX;
       }

       public final GuiGraphicsExtractor getDrawContext() {
          return this.drawContext;
       }

       public final int getTopPos() {
          return this.topPos;
       }

       public final int getMouseY() {
          return this.mouseY;
       }

       public RenderScreenEvent(Screen screen2, GuiGraphicsExtractor drawContext2, int mouseX2, int mouseY2, float deltaTicks2) {
          this.screen = screen2;
          this.drawContext = drawContext2;
          this.mouseX = mouseX2;
          this.mouseY = mouseY2;
          this.deltaTicks = deltaTicks2;
          if (this.screen instanceof AbstractContainerScreen) {
             this.leftPos = ((AbstractContainerScreenAccessor)this.screen).nebulaClient$getLeftPos();
             this.topPos = ((AbstractContainerScreenAccessor)this.screen).nebulaClient$getTopPos();
             this.imageWidth = ((AbstractContainerScreenAccessor)this.screen).nebulaClient$getImageWidth();
             this.imageHeight = ((AbstractContainerScreenAccessor)this.screen).nebulaClient$getImageHeight();
          } else {
             this.leftPos = 0;
             this.topPos = 0;
             this.imageWidth = this.screen.width;
             this.imageHeight = this.screen.height;
          }
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RenderScreenEvent)) {
             return false;
          } else {
             RenderScreenEvent renderScreenEvent = (RenderScreenEvent)other;
             if (!Objects.equals(this.screen, renderScreenEvent.screen)) {
                return false;
             } else if (!Objects.equals(this.drawContext, renderScreenEvent.drawContext)) {
                return false;
             } else if (this.mouseX != renderScreenEvent.mouseX) {
                return false;
             } else {
                return !(this.mouseY != renderScreenEvent.mouseY) && (Float.compare(this.deltaTicks, renderScreenEvent.deltaTicks) == 0);
             }
          }
       }

       @Override
       public String toString() {
          float deltaTicks2 = this.deltaTicks;
          int mouseY2 = this.mouseY;
          int mouseX2 = this.mouseX;
          GuiGraphicsExtractor drawContext2 = this.drawContext;
          Screen screen2 = this.screen;
          return "RenderScreenEvent(screen=" + screen2 + ", drawContext=" + drawContext2 + ", mouseX=" + mouseX2 + ", mouseY=" + mouseY2 + ", deltaTicks=" + deltaTicks2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.screen.hashCode();
          idx = idx * 31 + this.drawContext.hashCode();
          idx = idx * 31 + Integer.hashCode(this.mouseX);
          idx = idx * 31 + Integer.hashCode(this.mouseY);
          return idx * 31 + Float.hashCode(this.deltaTicks);
       }

       public final int getLeftPos() {
          return this.leftPos;
       }

       public final Screen getScreen() {
          return this.screen;
       }
    }

    public static final class RenderTickStartEvent extends ClientEvent implements DispatchableEvent {
    }

    public static final class ScreenRenderPreEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final Screen screen;
       public final GuiGraphicsExtractor graphics;
       public final int mouseX;
       public final int mouseY;
       public final float delta;
       public static final int STABILITY = 8;

       public final float getDelta() {
          return this.delta;
       }

       public final Screen getScreen() {
          return this.screen;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public final int getMouseY() {
          return this.mouseY;
       }

       public ScreenRenderPreEvent(Screen screen2, GuiGraphicsExtractor graphics2, int mouseX2, int mouseY2, float delta2) {
          this.screen = screen2;
          this.graphics = graphics2;
          this.mouseX = mouseX2;
          this.mouseY = mouseY2;
          this.delta = delta2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ScreenRenderPreEvent)) {
             return false;
          } else {
             ScreenRenderPreEvent screenRenderPreEvent = (ScreenRenderPreEvent)other;
             if (!Objects.equals(this.screen, screenRenderPreEvent.screen)) {
                return false;
             } else if (!Objects.equals(this.graphics, screenRenderPreEvent.graphics)) {
                return false;
             } else if (this.mouseX != screenRenderPreEvent.mouseX) {
                return false;
             } else {
                return !(this.mouseY != screenRenderPreEvent.mouseY) && (Float.compare(this.delta, screenRenderPreEvent.delta) == 0);
             }
          }
       }

       @Override
       public String toString() {
          float delta2 = this.delta;
          int mouseY2 = this.mouseY;
          int mouseX2 = this.mouseX;
          GuiGraphicsExtractor graphics2 = this.graphics;
          Screen screen2 = this.screen;
          return "ScreenRenderPreEvent(screen=" + screen2 + ", graphics=" + graphics2 + ", mouseX=" + mouseX2 + ", mouseY=" + mouseY2 + ", delta=" + delta2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.screen.hashCode();
          idx = idx * 31 + this.graphics.hashCode();
          idx = idx * 31 + Integer.hashCode(this.mouseX);
          idx = idx * 31 + Integer.hashCode(this.mouseY);
          return idx * 31 + Float.hashCode(this.delta);
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }

       public final int getMouseX() {
          return this.mouseX;
       }

       public final GuiGraphicsExtractor getGraphics() {
          return this.graphics;
       }
    }

    public static final class HudRenderEvent extends ClientEvent {
       public final GuiGraphicsExtractor graphics;
       public final float tickDelta;

       public HudRenderEvent(GuiGraphicsExtractor graphics2, float tickDelta2) {
          this.graphics = graphics2;
          this.tickDelta = tickDelta2;
       }

       public final GuiGraphicsExtractor getGraphics() {
          return this.graphics;
       }
    }

    public static final class BossBarRenderEvent extends ClientEvent implements DispatchableEvent {
       public final BossEvent bossEvent;
       public Component component;

       public final BossEvent getBossEvent() {
          return this.bossEvent;
       }

       public final void setComponent(Component component2) {
          this.component = component2;
       }

       public final Component getComponent() {
          return this.component;
       }

       public BossBarRenderEvent(BossEvent bossEvent2, Component component2) {
          this.bossEvent = bossEvent2;
          this.component = component2;
       }
    }

    public static final class EntityRenderStateEvent extends ClientEvent {
       public final Entity entity;
       public final EntityRenderState renderState;

       public final EntityRenderState getRenderState() {
          return this.renderState;
       }

       public final Entity getEntity() {
          return this.entity;
       }

       public EntityRenderStateEvent(Entity entity2, EntityRenderState renderState2) {
          this.entity = entity2;
          this.renderState = renderState2;
       }
    }

    public static final class LivingEntityScaleEvent extends ClientEvent implements DispatchableEvent {
       public static final LivingEntityScaleEvent.Companion COMPANION = new LivingEntityScaleEvent.Companion(null);
       public final LivingEntityScaleEvent.NoneOption noneOption;
       public float ratio;
       public float ratioPrimary;
       public float ratioSecondary;
       public static final int COUNT = 8;

       public final void applyPoseStack(PoseStack poseStack) {
          if (this.ratio != 1.0F || this.ratioPrimary != 1.0F || this.ratioSecondary != 1.0F) {
             poseStack.scale(this.ratio, this.ratioPrimary, this.ratioSecondary);
          }
       }

       @JvmStatic
       public static final LivingEntityScaleEvent.NoneOption resolveNoneOptionForEntity(LivingEntity livingEntity) {
          return COMPANION.resolveNoneOptionForEntity(livingEntity);
       }

       public final LivingEntityScaleEvent.NoneOption getNoneOption() {
          return this.noneOption;
       }

       public final void applyRatio(float floatVal, float factor, float nextFactor) {
          this.ratio *= floatVal;
          this.ratioPrimary *= factor;
          this.ratioSecondary *= nextFactor;
       }

       public LivingEntityScaleEvent(LivingEntityScaleEvent.NoneOption noneOption2) {
          this.noneOption = noneOption2;
          this.ratio = 1.0F;
          this.ratioPrimary = 1.0F;
          this.ratioSecondary = 1.0F;
       }

       public static enum NoneOption {
          NONE,
          OWN_PLAYER,
          OTHER_PLAYER,
          MOB;

          public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       }

       public static final class Companion {
          @JvmStatic
          public final LivingEntityScaleEvent.NoneOption resolveNoneOptionForEntity(LivingEntity livingEntity) {
             return switch (livingEntity) {
             case LocalPlayer _ -> LivingEntityScaleEvent.NoneOption.OWN_PLAYER;
             case Player _ -> LivingEntityScaleEvent.NoneOption.OTHER_PLAYER;
             case Mob _ -> LivingEntityScaleEvent.NoneOption.MOB;
             case null, default -> LivingEntityScaleEvent.NoneOption.NONE;
          };
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }
}
