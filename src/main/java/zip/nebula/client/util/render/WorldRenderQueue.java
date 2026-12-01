package zip.nebula.client.util.render;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.jvm.JvmField;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
public final class WorldRenderQueue {
   public static final WorldRenderQueue INSTANCE = new WorldRenderQueue();
   public static final List ITEMS = new ArrayList();
   public static final List ACTIVE_ITEMS = new ArrayList();
   public static final List CURRENT_ITEMS = new ArrayList();
   public static final List PRIMARY_ITEMS = new ArrayList();
   public static final List SECONDARY_ITEMS = new ArrayList();
   public static final List CACHED_ITEMS = new ArrayList();
   public static final List NEXT_ITEMS = new ArrayList();
   public static final List PENDING_ITEMS = new ArrayList();
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();
   public static final List TARGET_ITEMS = new ArrayList();
   public static final List LATEST_ITEMS = new ArrayList();
   public static final List PREVIOUS_ITEMS = new ArrayList();
   public static final List INITIAL_ITEMS = new ArrayList();

   public final void handleVoxelShape(VoxelShape voxelShape, Vec3 vec, Color color, double doubleVal, boolean flag) {
      WorldRenderQueue.DeferredVoxelShapeEdges deferredVoxelShapeEdges = new WorldRenderQueue.DeferredVoxelShapeEdges(voxelShape, vec, color, doubleVal);
      if (flag) {
         INITIAL_ITEMS.add(deferredVoxelShapeEdges);
      } else {
         PREVIOUS_ITEMS.add(deferredVoxelShapeEdges);
      }
   }

   public final void handleVoxelShape(VoxelShape voxelShape, Vec3 vec, Color color, boolean flag) {
      WorldRenderQueue.DeferredVoxelShapeSides deferredVoxelShapeSides = new WorldRenderQueue.DeferredVoxelShapeSides(voxelShape, vec, color);
      if (flag) {
         LATEST_ITEMS.add(deferredVoxelShapeSides);
      } else {
         TARGET_ITEMS.add(deferredVoxelShapeSides);
      }
   }

   public final void handlePosition(Vec3 vec, Component component, Color color, double doubleVal, boolean flag, float floatVal, Color color2, boolean flag2) {
      WorldRenderQueue.DeferredString deferredString = new WorldRenderQueue.DeferredString(vec, component, color, doubleVal, flag, floatVal, color2);
      if (flag2) {
         PENDING_ITEMS.add(deferredString);
      } else {
         NEXT_ITEMS.add(deferredString);
      }
   }

   public final void handleBounds(AABB bounds, Color color, boolean flag) {
      WorldRenderQueue.DeferredBox deferredBox = new WorldRenderQueue.DeferredBox(bounds, color);
      if (flag) {
         ACTIVE_ITEMS.add(deferredBox);
      } else {
         ITEMS.add(deferredBox);
      }
   }

   public final void handleBounds(AABB bounds, Color color, double doubleVal, boolean flag) {
      WorldRenderQueue.DeferredEdges deferredEdges = new WorldRenderQueue.DeferredEdges(bounds, color, doubleVal);
      if (flag) {
         PRIMARY_ITEMS.add(deferredEdges);
      } else {
         CURRENT_ITEMS.add(deferredEdges);
      }
   }

   public final void handleItems(List list, List list2, double doubleVal, boolean flag) {
      WorldRenderQueue.DeferredLines deferredLines = new WorldRenderQueue.DeferredLines(list, list2, doubleVal);
      if (flag) {
         CACHED_ITEMS.add(deferredLines);
      } else {
         SECONDARY_ITEMS.add(deferredLines);
      }
   }

   public final void handleIdentifier(
      Identifier identifier, Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4, Color color, float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx, boolean flag
   ) {
      WorldRenderQueue.DeferredTexturedRect deferredTexturedRect = new WorldRenderQueue.DeferredTexturedRect(vec, vec2, vec3, vec4, color, floatVal, floatVal2, floatVal3, floatVal4, idx);
      Map map = flag ? ENTRIES_BY_KEY : ACTIVE_ENTRIES_BY_KEY;
      Object obj = map.get(identifier);
      Object item;
      if (obj == null) {
         List list = new ArrayList();
         map.put(identifier, list);
         item = list;
      } else {
         item = obj;
      }

      ((List)item).add(deferredTexturedRect);
   }

   @Subscribe(
      priority = -10000
   )
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      render3DEvent.setDepthEnabled(false);
      render3DEvent.setFlushed(true);
      render3DEvent.getMatrices().pushPose();
      Vec3 vec = render3DEvent.getCamera().position().reverse();
      render3DEvent.getMatrices().translate(vec.x, vec.y, vec.z);
      Iterable iterable = ITEMS;

      for (Object item : iterable) {
         WorldRenderQueue.DeferredBox deferredBox = (WorldRenderQueue.DeferredBox)item;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredBox.getAabb(), deferredBox.getColor(), false);
      }

      ITEMS.clear();
      iterable = TARGET_ITEMS;

      for (Object item2 : iterable) {
         WorldRenderQueue.DeferredVoxelShapeSides deferredVoxelShapeSides = (WorldRenderQueue.DeferredVoxelShapeSides)item2;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredVoxelShapeSides.getShape(), deferredVoxelShapeSides.getOffset(), deferredVoxelShapeSides.getColor(), false);
      }

      TARGET_ITEMS.clear();
      iterable = ACTIVE_ITEMS;

      for (Object item3 : iterable) {
         WorldRenderQueue.DeferredBox deferredBox2 = (WorldRenderQueue.DeferredBox)item3;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredBox2.getAabb(), deferredBox2.getColor(), true);
      }

      ACTIVE_ITEMS.clear();
      iterable = LATEST_ITEMS;

      for (Object item4 : iterable) {
         WorldRenderQueue.DeferredVoxelShapeSides deferredVoxelShapeSides2 = (WorldRenderQueue.DeferredVoxelShapeSides)item4;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredVoxelShapeSides2.getShape(), deferredVoxelShapeSides2.getOffset(), deferredVoxelShapeSides2.getColor(), true);
      }

      LATEST_ITEMS.clear();
      iterable = CURRENT_ITEMS;

      for (Object item5 : iterable) {
         WorldRenderQueue.DeferredEdges deferredEdges = (WorldRenderQueue.DeferredEdges)item5;
         WorldRender3D.INSTANCE.handleRenderDEventEntry(render3DEvent, deferredEdges.getAabb(), deferredEdges.getColor(), deferredEdges.getLineWidth(), false);
      }

      CURRENT_ITEMS.clear();
      iterable = PREVIOUS_ITEMS;

      for (Object item6 : iterable) {
         WorldRenderQueue.DeferredVoxelShapeEdges deferredVoxelShapeEdges = (WorldRenderQueue.DeferredVoxelShapeEdges)item6;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredVoxelShapeEdges.getShape(), deferredVoxelShapeEdges.getOffset(), deferredVoxelShapeEdges.getColor(), deferredVoxelShapeEdges.getLineWidth(), false);
      }

      PREVIOUS_ITEMS.clear();
      iterable = SECONDARY_ITEMS;

      for (Object item7 : iterable) {
         WorldRenderQueue.DeferredLines deferredLines = (WorldRenderQueue.DeferredLines)item7;
         WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, deferredLines.getPoints(), deferredLines.getColors(), deferredLines.getLineWidth(), false);
      }

      SECONDARY_ITEMS.clear();
      iterable = PRIMARY_ITEMS;

      for (Object item8 : iterable) {
         WorldRenderQueue.DeferredEdges deferredEdges2 = (WorldRenderQueue.DeferredEdges)item8;
         WorldRender3D.INSTANCE.handleRenderDEventEntry(render3DEvent, deferredEdges2.getAabb(), deferredEdges2.getColor(), deferredEdges2.getLineWidth(), true);
      }

      PRIMARY_ITEMS.clear();
      iterable = INITIAL_ITEMS;

      for (Object item9 : iterable) {
         WorldRenderQueue.DeferredVoxelShapeEdges deferredVoxelShapeEdges2 = (WorldRenderQueue.DeferredVoxelShapeEdges)item9;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, deferredVoxelShapeEdges2.getShape(), deferredVoxelShapeEdges2.getOffset(), deferredVoxelShapeEdges2.getColor(), deferredVoxelShapeEdges2.getLineWidth(), true);
      }

      INITIAL_ITEMS.clear();
      iterable = CACHED_ITEMS;

      for (Object item10 : iterable) {
         WorldRenderQueue.DeferredLines deferredLines2 = (WorldRenderQueue.DeferredLines)item10;
         WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, deferredLines2.getPoints(), deferredLines2.getColors(), deferredLines2.getLineWidth(), true);
      }

      CACHED_ITEMS.clear();
      Map map = ACTIVE_ENTRIES_BY_KEY;

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         Identifier key = (Identifier)entry.getKey();
         List value = (List)entry.getValue();
         Iterable iterable2 = value;

         for (Object item11 : iterable2) {
            WorldRenderQueue.DeferredTexturedRect deferredTexturedRect = (WorldRenderQueue.DeferredTexturedRect)item11;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  key,
                  deferredTexturedRect.getBottomLeft(),
                  deferredTexturedRect.getBottomRight(),
                  deferredTexturedRect.getTopRight(),
                  deferredTexturedRect.getTopLeft(),
                  deferredTexturedRect.getColor(),
                  deferredTexturedRect.getUMin(),
                  deferredTexturedRect.getVMin(),
                  deferredTexturedRect.getUMax(),
                  deferredTexturedRect.getVMax(),
                  deferredTexturedRect.getLight(),
                  false
               );
         }
      }

      ACTIVE_ENTRIES_BY_KEY.clear();
      Map map2 = ENTRIES_BY_KEY;

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
         Identifier key2 = (Identifier)entry2.getKey();
         List value2 = (List)entry2.getValue();
         Iterable iterable3 = value2;

         for (Object item12 : iterable3) {
            WorldRenderQueue.DeferredTexturedRect deferredTexturedRect2 = (WorldRenderQueue.DeferredTexturedRect)item12;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  key2,
                  deferredTexturedRect2.getBottomLeft(),
                  deferredTexturedRect2.getBottomRight(),
                  deferredTexturedRect2.getTopRight(),
                  deferredTexturedRect2.getTopLeft(),
                  deferredTexturedRect2.getColor(),
                  deferredTexturedRect2.getUMin(),
                  deferredTexturedRect2.getVMin(),
                  deferredTexturedRect2.getUMax(),
                  deferredTexturedRect2.getVMax(),
                  deferredTexturedRect2.getLight(),
                  true
               );
         }
      }

      ENTRIES_BY_KEY.clear();
      render3DEvent.getMatrices().popPose();
      render3DEvent.setFlushed(false);
      iterable = NEXT_ITEMS;

      for (Object item13 : iterable) {
         WorldRenderQueue.DeferredString deferredString = (WorldRenderQueue.DeferredString)item13;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               deferredString.getLocation(),
               deferredString.getText(),
               deferredString.getColor(),
               false,
               deferredString.getScale(),
               deferredString.isShadow(),
               deferredString.getYOffset(),
               deferredString.getBackgroundColor()
            );
      }

      NEXT_ITEMS.clear();
      iterable = PENDING_ITEMS;

      for (Object item14 : iterable) {
         WorldRenderQueue.DeferredString deferredString2 = (WorldRenderQueue.DeferredString)item14;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               deferredString2.getLocation(),
               deferredString2.getText(),
               deferredString2.getColor(),
               true,
               deferredString2.getScale(),
               deferredString2.isShadow(),
               deferredString2.getYOffset(),
               deferredString2.getBackgroundColor()
            );
      }

      PENDING_ITEMS.clear();
   }

   public static final class DeferredVoxelShapeEdges {
      public final VoxelShape shape;
      public final Vec3 offset;
      public final Color color;
      public final double lineWidth;

      public DeferredVoxelShapeEdges(VoxelShape shape2, Vec3 offset2, Color color2, double lineWidth2) {
         this.shape = shape2;
         this.offset = offset2;
         this.color = color2;
         this.lineWidth = lineWidth2;
      }

      public final VoxelShape getShape() {
         return this.shape;
      }

      public final Vec3 getOffset() {
         return this.offset;
      }

      public final Color getColor() {
         return this.color;
      }

      public final double getLineWidth() {
         return this.lineWidth;
      }

      @Override
      public String toString() {
         double lineWidth2 = this.lineWidth;
         Color color2 = this.color;
         Vec3 offset2 = this.offset;
         VoxelShape shape2 = this.shape;
         return "DeferredVoxelShapeEdges(shape=" + shape2 + ", offset=" + offset2 + ", color=" + color2 + ", lineWidth=" + lineWidth2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.shape.hashCode();
         idx = idx * 31 + this.offset.hashCode();
         idx = idx * 31 + this.color.hashCode();
         return idx * 31 + Double.hashCode(this.lineWidth);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredVoxelShapeEdges)) {
            return false;
         } else {
            WorldRenderQueue.DeferredVoxelShapeEdges deferredVoxelShapeEdges = (WorldRenderQueue.DeferredVoxelShapeEdges)other;
            if (!Objects.equals(this.shape, deferredVoxelShapeEdges.shape)) {
               return false;
            } else if (!Objects.equals(this.offset, deferredVoxelShapeEdges.offset)) {
               return false;
            } else {
               return (Objects.equals(this.color, deferredVoxelShapeEdges.color)) && (Double.compare(this.lineWidth, deferredVoxelShapeEdges.lineWidth) == 0);
            }
         }
      }
   }

   public static final class DeferredTexturedRect {
      public final Vec3 bottomLeft;
      public final Vec3 bottomRight;
      public final Vec3 topRight;
      public final Vec3 topLeft;
      public final Color color;
      public final float uMin;
      public final float vMin;
      public final float uMax;
      public final float vMax;
      public final int light;

      public DeferredTexturedRect(Vec3 bottomLeft2, Vec3 bottomRight2, Vec3 topRight2, Vec3 topLeft2, Color color2, float uMin2, float vMin2, float uMax2, float vMax2, int light2) {
         this.bottomLeft = bottomLeft2;
         this.bottomRight = bottomRight2;
         this.topRight = topRight2;
         this.topLeft = topLeft2;
         this.color = color2;
         this.uMin = uMin2;
         this.vMin = vMin2;
         this.uMax = uMax2;
         this.vMax = vMax2;
         this.light = light2;
      }

      public final Vec3 getBottomLeft() {
         return this.bottomLeft;
      }

      public final Vec3 getBottomRight() {
         return this.bottomRight;
      }

      public final Vec3 getTopRight() {
         return this.topRight;
      }

      public final Vec3 getTopLeft() {
         return this.topLeft;
      }

      public final Color getColor() {
         return this.color;
      }

      public final float getUMin() {
         return this.uMin;
      }

      public final float getVMin() {
         return this.vMin;
      }

      public final float getUMax() {
         return this.uMax;
      }

      public final float getVMax() {
         return this.vMax;
      }

      public final int getLight() {
         return this.light;
      }

      @Override
      public String toString() {
         int light2 = this.light;
         float vMax2 = this.vMax;
         float uMax2 = this.uMax;
         float vMin2 = this.vMin;
         float uMin2 = this.uMin;
         Color color2 = this.color;
         Vec3 topLeft2 = this.topLeft;
         Vec3 topRight2 = this.topRight;
         Vec3 bottomRight2 = this.bottomRight;
         Vec3 bottomLeft2 = this.bottomLeft;
         return "DeferredTexturedRect(bottomLeft="
            + bottomLeft2
            + ", bottomRight="
            + bottomRight2
            + ", topRight="
            + topRight2
            + ", topLeft="
            + topLeft2
            + ", color="
            + color2
            + ", uMin="
            + uMin2
            + ", vMin="
            + vMin2
            + ", uMax="
            + uMax2
            + ", vMax="
            + vMax2
            + ", light="
            + light2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.bottomLeft.hashCode();
         idx = idx * 31 + this.bottomRight.hashCode();
         idx = idx * 31 + this.topRight.hashCode();
         idx = idx * 31 + this.topLeft.hashCode();
         idx = idx * 31 + this.color.hashCode();
         idx = idx * 31 + Float.hashCode(this.uMin);
         idx = idx * 31 + Float.hashCode(this.vMin);
         idx = idx * 31 + Float.hashCode(this.uMax);
         idx = idx * 31 + Float.hashCode(this.vMax);
         return idx * 31 + Integer.hashCode(this.light);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredTexturedRect)) {
            return false;
         } else {
            WorldRenderQueue.DeferredTexturedRect deferredTexturedRect = (WorldRenderQueue.DeferredTexturedRect)other;
            if (!Objects.equals(this.bottomLeft, deferredTexturedRect.bottomLeft)) {
               return false;
            } else if (!Objects.equals(this.bottomRight, deferredTexturedRect.bottomRight)) {
               return false;
            } else if (!Objects.equals(this.topRight, deferredTexturedRect.topRight)) {
               return false;
            } else if (!Objects.equals(this.topLeft, deferredTexturedRect.topLeft)) {
               return false;
            } else if (!Objects.equals(this.color, deferredTexturedRect.color)) {
               return false;
            } else if (Float.compare(this.uMin, deferredTexturedRect.uMin) != 0) {
               return false;
            } else if (Float.compare(this.vMin, deferredTexturedRect.vMin) != 0) {
               return false;
            } else if (Float.compare(this.uMax, deferredTexturedRect.uMax) != 0) {
               return false;
            } else {
               return !(Float.compare(this.vMax, deferredTexturedRect.vMax) != 0) && (this.light == deferredTexturedRect.light);
            }
         }
      }
   }

   public static final class DeferredLines {
      public final List points;
      public final List colors;
      public final double lineWidth;

      public DeferredLines(List points2, List colors2, double lineWidth2) {
         this.points = points2;
         this.colors = colors2;
         this.lineWidth = lineWidth2;
      }

      public final List getPoints() {
         return this.points;
      }

      public final List getColors() {
         return this.colors;
      }

      public final double getLineWidth() {
         return this.lineWidth;
      }

      @Override
      public String toString() {
         double lineWidth2 = this.lineWidth;
         List colors2 = this.colors;
         List points2 = this.points;
         return "DeferredLines(points=" + points2 + ", colors=" + colors2 + ", lineWidth=" + lineWidth2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.points.hashCode();
         idx = idx * 31 + this.colors.hashCode();
         return idx * 31 + Double.hashCode(this.lineWidth);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredLines)) {
            return false;
         } else {
            WorldRenderQueue.DeferredLines deferredLines = (WorldRenderQueue.DeferredLines)other;
            if (!Objects.equals(this.points, deferredLines.points)) {
               return false;
            } else {
               return (Objects.equals(this.colors, deferredLines.colors)) && (Double.compare(this.lineWidth, deferredLines.lineWidth) == 0);
            }
         }
      }
   }

   public static final class DeferredVoxelShapeSides {
      public final VoxelShape shape;
      public final Vec3 offset;
      public final Color color;

      public DeferredVoxelShapeSides(VoxelShape shape2, Vec3 offset2, Color color2) {
         this.shape = shape2;
         this.offset = offset2;
         this.color = color2;
      }

      public final VoxelShape getShape() {
         return this.shape;
      }

      public final Vec3 getOffset() {
         return this.offset;
      }

      public final Color getColor() {
         return this.color;
      }

      @Override
      public String toString() {
         Color color2 = this.color;
         Vec3 offset2 = this.offset;
         VoxelShape shape2 = this.shape;
         return "DeferredVoxelShapeSides(shape=" + shape2 + ", offset=" + offset2 + ", color=" + color2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.shape.hashCode();
         idx = idx * 31 + this.offset.hashCode();
         return idx * 31 + this.color.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredVoxelShapeSides)) {
            return false;
         } else {
            WorldRenderQueue.DeferredVoxelShapeSides deferredVoxelShapeSides = (WorldRenderQueue.DeferredVoxelShapeSides)other;
            if (!Objects.equals(this.shape, deferredVoxelShapeSides.shape)) {
               return false;
            } else {
               return (Objects.equals(this.offset, deferredVoxelShapeSides.offset)) && (Objects.equals(this.color, deferredVoxelShapeSides.color));
            }
         }
      }
   }

   public static final class DeferredBox {
      public final AABB aabb;
      public final Color color;

      public DeferredBox(AABB aabb2, Color color2) {
         this.aabb = aabb2;
         this.color = color2;
      }

      public final AABB getAabb() {
         return this.aabb;
      }

      public final Color getColor() {
         return this.color;
      }

      @Override
      public String toString() {
         return "DeferredBox(aabb=" + this.aabb + ", color=" + this.color + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.aabb.hashCode();
         return idx * 31 + this.color.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredBox)) {
            return false;
         } else {
            WorldRenderQueue.DeferredBox deferredBox = (WorldRenderQueue.DeferredBox)other;
            return (Objects.equals(this.aabb, deferredBox.aabb)) && (Objects.equals(this.color, deferredBox.color));
         }
      }
   }

   public static final class DeferredEdges {
      public final AABB aabb;
      public final Color color;
      public final double lineWidth;

      public DeferredEdges(AABB aabb2, Color color2, double lineWidth2) {
         this.aabb = aabb2;
         this.color = color2;
         this.lineWidth = lineWidth2;
      }

      public final AABB getAabb() {
         return this.aabb;
      }

      public final Color getColor() {
         return this.color;
      }

      public final double getLineWidth() {
         return this.lineWidth;
      }

      @Override
      public String toString() {
         double lineWidth2 = this.lineWidth;
         Color color2 = this.color;
         AABB aabb2 = this.aabb;
         return "DeferredEdges(aabb=" + aabb2 + ", color=" + color2 + ", lineWidth=" + lineWidth2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.aabb.hashCode();
         idx = idx * 31 + this.color.hashCode();
         return idx * 31 + Double.hashCode(this.lineWidth);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredEdges)) {
            return false;
         } else {
            WorldRenderQueue.DeferredEdges deferredEdges = (WorldRenderQueue.DeferredEdges)other;
            if (!Objects.equals(this.aabb, deferredEdges.aabb)) {
               return false;
            } else {
               return (Objects.equals(this.color, deferredEdges.color)) && (Double.compare(this.lineWidth, deferredEdges.lineWidth) == 0);
            }
         }
      }
   }

   public static final class DeferredString {
      public final Vec3 location;
      public final Component text;
      public final Color color;
      public final double scale;
      public final boolean shadow;
      public final float yOffset;
      public final Color backgroundColor;

      public DeferredString(Vec3 location2, Component text2, Color color2, double scale2, boolean shadow2, float yOffset2, Color backgroundColor2) {
         this.location = location2;
         this.text = text2;
         this.color = color2;
         this.scale = scale2;
         this.shadow = shadow2;
         this.yOffset = yOffset2;
         this.backgroundColor = backgroundColor2;
      }

      public final Vec3 getLocation() {
         return this.location;
      }

      public final Component getText() {
         return this.text;
      }

      public final Color getColor() {
         return this.color;
      }

      public final double getScale() {
         return this.scale;
      }

      public final boolean isShadow() {
         return this.shadow;
      }

      public final float getYOffset() {
         return this.yOffset;
      }

      public final Color getBackgroundColor() {
         return this.backgroundColor;
      }

      @Override
      public String toString() {
         Color backgroundColor2 = this.backgroundColor;
         float yOffset2 = this.yOffset;
         boolean shadow2 = this.shadow;
         double scale2 = this.scale;
         Color color2 = this.color;
         Component text2 = this.text;
         Vec3 location2 = this.location;
         return "DeferredString(location="
            + location2
            + ", text="
            + text2
            + ", color="
            + color2
            + ", scale="
            + scale2
            + ", shadow="
            + shadow2
            + ", yOffset="
            + yOffset2
            + ", backgroundColor="
            + backgroundColor2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.location.hashCode();
         idx = idx * 31 + this.text.hashCode();
         idx = idx * 31 + this.color.hashCode();
         idx = idx * 31 + Double.hashCode(this.scale);
         idx = idx * 31 + Boolean.hashCode(this.shadow);
         idx = idx * 31 + Float.hashCode(this.yOffset);
         return idx * 31 + this.backgroundColor.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldRenderQueue.DeferredString)) {
            return false;
         } else {
            WorldRenderQueue.DeferredString deferredString = (WorldRenderQueue.DeferredString)other;
            if (!Objects.equals(this.location, deferredString.location)) {
               return false;
            } else if (!Objects.equals(this.text, deferredString.text)) {
               return false;
            } else if (!Objects.equals(this.color, deferredString.color)) {
               return false;
            } else if (Double.compare(this.scale, deferredString.scale) != 0) {
               return false;
            } else if (this.shadow != deferredString.shadow) {
               return false;
            } else {
               return !(Float.compare(this.yOffset, deferredString.yOffset) != 0) && (Objects.equals(this.backgroundColor, deferredString.backgroundColor));
            }
         }
      }
   }
}
