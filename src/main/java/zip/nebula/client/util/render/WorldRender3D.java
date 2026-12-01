package zip.nebula.client.util.render;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.WeakHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.GlyphVisitor;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
public final class WorldRender3D {

    public static final WorldRender3D INSTANCE = new WorldRender3D();

    public static final WeakHashMap weakCache = new WeakHashMap();

    public static final WeakHashMap activeWeakCache = new WeakHashMap();


    public final void handleRenderDEvent(Render3DEvent render3DEvent, AABB bounds, Color color, boolean flag) {
        if (render3DEvent.getFrustum().isVisible(bounds)) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handleBounds(bounds, color, flag);
            } else {
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().pushPose();
                    Vec3 vec = render3DEvent.getCamera().position().reverse();
                    render3DEvent.getMatrices().translate(vec.x, vec.y, vec.z);
                }
                RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderType(!flag);
                VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
                Matrix4f matrix4f = render3DEvent.getMatrices().last().pose();
                this.handleVertexConsumer(vertexConsumer, matrix4f, (float) bounds.minX, (float) bounds.minY, (float) bounds.minZ, (float) bounds.maxX, (float) bounds.maxY, (float) bounds.maxZ, (float) color.getRed() / 255.0F, (float) color.getGreen() / 255.0F, (float) color.getBlue() / 255.0F, (float) color.getAlpha() / 255.0F);
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().popPose();
                }
            }
        }
    }

    private void handleVertexConsumer(VertexConsumer vertexConsumer, Matrix4f matrix4f, VoxelShape voxelShape, Vec3 vec, Color color) {
        Map map = weakCache;
        Object obj = map.get(voxelShape);
        Object item;
        if (obj == null) {
            double[] doubleVals = INSTANCE.resolveFactorArray(voxelShape);
            map.put(voxelShape, doubleVals);
            item = doubleVals;
        } else {
            item = obj;
        }
        double[] doubleVals2 = (double[]) item;
        float amount = (float) color.getRed() / 255.0F;
        float amount2 = (float) color.getGreen() / 255.0F;
        float amount3 = (float) color.getBlue() / 255.0F;
        float amount4 = (float) color.getAlpha() / 255.0F;
        int idx = doubleVals2.length + -1;
        byte sizeDp = 0;
        int progressionLastElement = ProgressionUtilKt.getProgressionLastElement(0, idx, 3);
        if (sizeDp <= progressionLastElement) {
            while (true) {
                vertexConsumer.addVertex(matrix4f, (float) (doubleVals2[sizeDp] + vec.x), (float) (doubleVals2[sizeDp + 1] + vec.y), (float) (doubleVals2[sizeDp + 2] + vec.z)).setColor(amount, amount2, amount3, amount4);
                if (sizeDp == progressionLastElement) {
                    break;
                }
                sizeDp += 3;
            }
        }
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, Render3DEvent render3DEvent, AABB bounds, Color color, Color color2, double doubleVal, boolean flag, boolean flag2, int idx, Object obj) {
        if ((idx & 8) != 0) {
            doubleVal = 1.0;
        }
        if ((idx & 16) != 0) {
            flag = true;
        }
        if ((idx & 32) != 0) {
            flag2 = true;
        }
        worldRender3D.handleRenderDEvent(render3DEvent, bounds, color, color2, doubleVal, flag, flag2);
    }

    public final void handleVertexConsumer(VertexConsumer vertexConsumer, Matrix4f matrix4f, Pose pose, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, int index, int offset, int step, int cursor, int count, int limit, int bound) {
        float amount = floatVal4 - floatVal;
        float amount2 = floatVal5 - floatVal2;
        float amount3 = floatVal6 - floatVal3;
        float amount4 = (float) Math.sqrt((double) (amount * amount + amount2 * amount2 + amount3 * amount3));
        float amount5 = amount / amount4;
        float amount6 = amount2 / amount4;
        float amount7 = amount3 / amount4;
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, amount5, amount6, amount7).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, amount5, amount6, amount7).setColor(cursor, count, limit, bound);
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, VoxelShape voxelShape, Vec3 vec, Color color, double doubleVal, boolean flag) {
        if (!voxelShape.isEmpty() && render3DEvent.getFrustum().isVisible(voxelShape.bounds().move(vec))) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handleVoxelShape(voxelShape, vec, color, doubleVal, flag);
            } else {
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().pushPose();
                    Vec3 vec2 = render3DEvent.getCamera().position().reverse();
                    render3DEvent.getMatrices().translate(vec2.x, vec2.y, vec2.z);
                }
                Pose pose = render3DEvent.getMatrices().last();
                Matrix4f matrix4f = pose.pose();
                VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(NebulaRenderTypes.INSTANCE.resolveRenderTypePrimary(!flag));
                Map map = activeWeakCache;
                int idx = 0;
                Object obj = map.get(voxelShape);
                Object item;
                if (obj == null) {
                    double[] doubleVals = INSTANCE.resolveFactorArrayNow(voxelShape);
                    map.put(voxelShape, doubleVals);
                    item = doubleVals;
                } else {
                    item = obj;
                }
                double[] doubleVals2 = (double[]) item;
                int index = doubleVals2.length + -1;
                byte sizeDp = 0;
                idx = ProgressionUtilKt.getProgressionLastElement(0, index, 6);
                if (sizeDp <= idx) {
                    while (true) {
                        handleWorldRender(this, vertexConsumer, matrix4f, pose, (float) (doubleVals2[sizeDp] + vec.x), (float) (doubleVals2[sizeDp + 1] + vec.y), (float) (doubleVals2[sizeDp + 2] + vec.z), (float) (doubleVals2[sizeDp + 3] + vec.x), (float) (doubleVals2[sizeDp + 4] + vec.y), (float) (doubleVals2[sizeDp + 5] + vec.z), (float) doubleVal, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 0, 0, 0, 0, 245760, null);
                        if (sizeDp == idx) {
                            break;
                        }
                        sizeDp += 6;
                    }
                }
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().popPose();
                }
            }
        }
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, Render3DEvent render3DEvent, AABB bounds, Color color, boolean flag, int idx, Object obj) {
        if ((idx & 4) != 0) {
            flag = true;
        }
        worldRender3D.handleRenderDEvent(render3DEvent, bounds, color, flag);
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, Vec3 vec, Component component, Color color, boolean flag, double doubleVal, boolean flag2, float floatVal, Color color2) {
        if (render3DEvent.getFrustum().isVisible(new AABB(vec.x - (double) 2, vec.y - (double) 1, vec.z - (double) 2, vec.x + (double) 2, vec.y + (double) 1, vec.z + (double) 2))) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handlePosition(vec, component, color, doubleVal, flag2, floatVal, color2, flag);
            } else {
                Matrix4f matrix4f = new Matrix4f();
                Vec3 vec2 = render3DEvent.getCamera().position();
                Font font = MinecraftAccessor.getInstance().font;
                float amount = (float) (doubleVal * 0.05);
                matrix4f.translate((float) (vec.x - vec2.x()), (float) (vec.y - vec2.y() + (double) (floatVal * amount)), (float) (vec.z - vec2.z())).rotate(render3DEvent.getCamera().rotation()).scale(amount, -amount, amount);
                float amount2 = (float) (-font.width(component)) / 2.0F;
                DisplayMode displayMode = !flag ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL;
                font.prepareText(component.getVisualOrderText(), amount2, 0.0F, color.getRGB(), flag2, false, color2.getRGB()).visit(new WorldRender3D.WorldGlyphVisitor(matrix4f, render3DEvent, displayMode));
            }
        }
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, VoxelShape voxelShape, Vec3 vec, Color color, boolean flag) {
        if (!voxelShape.isEmpty() && render3DEvent.getFrustum().isVisible(voxelShape.bounds().move(vec))) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handleVoxelShape(voxelShape, vec, color, flag);
            } else {
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().pushPose();
                    Vec3 vec2 = render3DEvent.getCamera().position().reverse();
                    render3DEvent.getMatrices().translate(vec2.x, vec2.y, vec2.z);
                }
                Matrix4f matrix4f = render3DEvent.getMatrices().last().pose();
                VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(NebulaRenderTypes.INSTANCE.resolveRenderType(!flag));
                this.handleVertexConsumer(vertexConsumer, matrix4f, voxelShape, vec, color);
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().popPose();
                }
            }
        }
    }


    public final void handleRenderDEventAlt(Render3DEvent render3DEvent, Vec3 vec, double doubleVal, Color color, boolean flag, int idx) {
        render3DEvent.getMatrices().pushPose();
        Vec3 vec2 = render3DEvent.getCamera().position().reverse();
        render3DEvent.getMatrices().translate(vec2.x, vec2.y, vec2.z);
        RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderType(!flag);
        VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
        Pose pose = render3DEvent.getMatrices().last();
        Matrix4f matrix4f = pose.pose();
        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();
        int alpha = color.getAlpha();
        int index = idx * 2;
        double[] doubleVals = new double[idx + 1];
        double[] doubleVals2 = new double[idx + 1];
        int index2 = 0;
        for (; index2 <= idx; index2++) {
                double value = Math.PI * (double) index2 / (double) idx;
                doubleVals[index2] = Math.sin(value);
                doubleVals2[index2] = Math.cos(value);
                        }
        double[] doubleVals3 = new double[index + 1];
        double[] doubleVals4 = new double[index + 1];
        int index3 = 0;
        for (; index3 <= index; index3++) {
                double value2 = (Math.PI * 2) * (double) index3 / (double) index;
                doubleVals3[index3] = Math.sin(value2);
                doubleVals4[index3] = Math.cos(value2);
                        }
        for (int i = 0; i < idx; i++) {
            double value3 = doubleVals[i];
            double value4 = doubleVals2[i];
            double value5 = doubleVals[i + 1];
            double value6 = doubleVals2[i + 1];
            for (int j = 0; j < index; j++) {
                double value7 = doubleVals4[j];
                double value8 = doubleVals3[j];
                double value9 = doubleVals4[j + 1];
                double value10 = doubleVals3[j + 1];
                float amount = (float) (vec.x + doubleVal * value3 * value7);
                float amount2 = (float) (vec.y + doubleVal * value4);
                float amount3 = (float) (vec.z + doubleVal * value3 * value8);
                float amount4 = (float) (vec.x + doubleVal * value5 * value7);
                float amount5 = (float) (vec.y + doubleVal * value6);
                float amount6 = (float) (vec.z + doubleVal * value5 * value8);
                float amount7 = (float) (vec.x + doubleVal * value5 * value9);
                float amount8 = (float) (vec.y + doubleVal * value6);
                float amount9 = (float) (vec.z + doubleVal * value5 * value10);
                float amount10 = (float) (vec.x + doubleVal * value3 * value9);
                float amount11 = (float) (vec.y + doubleVal * value4);
                float amount12 = (float) (vec.z + doubleVal * value3 * value10);
                vertexConsumer.addVertex(matrix4f, amount, amount2, amount3).setColor(red, green, blue, alpha).addVertex(matrix4f, amount4, amount5, amount6).setColor(red, green, blue, alpha).addVertex(matrix4f, amount7, amount8, amount9).setColor(red, green, blue, alpha).addVertex(matrix4f, amount10, amount11, amount12).setColor(red, green, blue, alpha);
            }
        }
        render3DEvent.getMatrices().popPose();
    }

    private Pair resolvePairValue(Vec3 vec, Vec3 vec2, Vec3 vec3, Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3) {
        Vector4f vector4f = resolveVectorFour(vec3, matrix4f, matrix4f2, vec);
        Vector4f vector4f2 = resolveVectorFour(vec3, matrix4f, matrix4f2, vec2);
        if (vector4f.isFinite() && vector4f2.isFinite()) {
            double value = (double) vector4f.z - -0.9 * (double) vector4f.w;
            double value2 = (double) vector4f2.z - -0.9 * (double) vector4f2.w;
            if (!(vector4f.w <= 0.0F) && !(value <= 0.0)) {
                Vec3 vec4 = vec2;
                if (value2 < 0.0) {
                    float x = vector4f2.x;
                    float y = vector4f2.y;
                    float amount = Math.max(Math.abs(x), Math.abs(y));
                    if (amount < 1.0E-6F * Math.max(1.0F, Math.abs(vector4f2.w))) {
                        if (vector4f2.w >= 0.0F) {
                            return null;
                        }
                        x = 0.0F;
                        y = -1.0F;
                        amount = 1.0F;
                    }
                    Vector4f vector4f3 = new Vector4f(x / amount * 1.05F, y / amount * 1.05F, vector4f.z / vector4f.w, 1.0F).mul(matrix4f3);
                    if (!vector4f3.isFinite() || vector4f3.w == 0.0F) {
                        return null;
                    }
                    vector4f3.div(vector4f3.w);
                    vec4 = vec3.add((double) vector4f3.x, (double) vector4f3.y, (double) vector4f3.z);
                    vector4f2 = resolveVectorFour(vec3, matrix4f, matrix4f2, vec4);
                }
                if (!vector4f2.isFinite() || vector4f2.w <= 0.0F) {
                    return null;
                } else if (Math.abs(vector4f2.x / vector4f2.w - vector4f.x / vector4f.w) < 1.0E-6F && Math.abs(vector4f2.y / vector4f2.w - vector4f.y / vector4f.w) < 1.0E-6F) {
                    return null;
                } else {
                    return vector4f2.w < vector4f.w ? TuplesKt.to(vec4, vec) : TuplesKt.to(vec, vec4);
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private double[] resolveFactorArray(VoxelShape voxelShape) {
        boolean[][][] flagsArrs = null;
        DoubleList coords = voxelShape.getCoords(Axis.X);
        DoubleList coords2 = voxelShape.getCoords(Axis.Y);
        DoubleList coords3 = voxelShape.getCoords(Axis.Z);
        Iterable indices = CollectionsKt.getIndices(coords);
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indices, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : indices) {
            int index = ((Number) item).intValue();
            map.put(coords.getDouble(index), item);
        }
        Iterable indices2 = CollectionsKt.getIndices(coords2);
        int index2 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indices2, 10)), 16);
        Map map2 = new LinkedHashMap(index2);
        for (Object item2 : indices2) {
            int index3 = ((Number) item2).intValue();
            map2.put(coords2.getDouble(index3), item2);
        }
        Iterable indices3 = CollectionsKt.getIndices(coords3);
        int index4 = 0;
        int index5 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indices3, 10)), 16);
        Map map3 = new LinkedHashMap(index5);
        int index6 = 0;
        for (Object item3 : indices3) {
            int index7 = ((Number) item3).intValue();
            map3.put(coords3.getDouble(index7), item3);
        }
        index4 = 0;
        int index8 = coords.size() - 1;
        for (flagsArrs = new boolean[index8][][]; index4 < index8; index4++) {
            index6 = 0;
            int index9 = coords2.size() - 1;
            boolean[][] flagsArr;
            for (flagsArr = new boolean[index9][]; index6 < index9; index6++) {
                flagsArr[index6] = new boolean[coords3.size() - 1];
            }
            flagsArrs[index4] = flagsArr;
        }
        boolean[][][] flagsArrs2 = flagsArrs;
        final boolean[][][] captured1 = flagsArrs;
        voxelShape.forAllBoxes(((Shapes.DoubleLineConsumer) (arg, doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5) -> WorldRender3D.handleEntriesByKey(map, map2, map3, captured1, arg, doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5)));
        List list = new ArrayList();
        int index10 = 0;
        for (int i = ((Object[]) flagsArrs).length; index10 < i; index10++) {
            double value = coords.getDouble(index10);
            double value2 = coords.getDouble(index10 + 1);
            int index11 = 0;
            for (int j = ((Object[]) flagsArrs2[index10]).length; index11 < j; index11++) {
                double value3 = coords2.getDouble(index11);
                double value4 = coords2.getDouble(index11 + 1);
                int index12 = 0;
                for (int k = flagsArrs2[index10][index11].length; index12 < k; index12++) {
                    if (flagsArrs2[index10][index11][index12]) {
                        double value5 = coords3.getDouble(index12);
                        double value6 = coords3.getDouble(index12 + 1);
                        if (index11 == 0 || !flagsArrs2[index10][index11 - 1][index12]) {
                            recordItems(list, value, value3, value5);
                            recordItems(list, value2, value3, value5);
                            recordItems(list, value2, value3, value6);
                            recordItems(list, value, value3, value6);
                        }
                        if (index11 == ArraysKt.getLastIndex((Object[]) flagsArrs2[index10]) || !flagsArrs2[index10][index11 + 1][index12]) {
                            recordItems(list, value, value4, value5);
                            recordItems(list, value, value4, value6);
                            recordItems(list, value2, value4, value6);
                            recordItems(list, value2, value4, value5);
                        }
                        if (index12 == 0 || !flagsArrs2[index10][index11][index12 - 1]) {
                            recordItems(list, value, value3, value5);
                            recordItems(list, value, value4, value5);
                            recordItems(list, value2, value4, value5);
                            recordItems(list, value2, value3, value5);
                        }
                        if (index12 == ArraysKt.getLastIndex(flagsArrs2[index10][index11]) || !flagsArrs2[index10][index11][index12 + 1]) {
                            recordItems(list, value, value3, value6);
                            recordItems(list, value2, value3, value6);
                            recordItems(list, value2, value4, value6);
                            recordItems(list, value, value4, value6);
                        }
                        if (index10 == 0 || !flagsArrs2[index10 - 1][index11][index12]) {
                            recordItems(list, value, value3, value5);
                            recordItems(list, value, value3, value6);
                            recordItems(list, value, value4, value6);
                            recordItems(list, value, value4, value5);
                        }
                        if (index10 == ArraysKt.getLastIndex((Object[]) flagsArrs2) || !flagsArrs2[index10 + 1][index11][index12]) {
                            recordItems(list, value2, value3, value5);
                            recordItems(list, value2, value4, value5);
                            recordItems(list, value2, value4, value6);
                            recordItems(list, value2, value3, value6);
                        }
                    }
                }
            }
        }
        return CollectionsKt.toDoubleArray(list);
    }

    public final void handleVertexConsumer(VertexConsumer vertexConsumer, Matrix4f matrix4f, Pose pose, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, int index, int offset, int step) {
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 0.0F, 1.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 1.0F, 0.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setLineWidth(floatVal7).setNormal(pose, 0.0F, 1.0F, 0.0F).setColor(idx, index, offset, step);
    }

    public final void handleVertexConsumer(VertexConsumer vertexConsumer, Matrix4f matrix4f, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, float floatVal8, float floatVal9, float floatVal10) {
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal3).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal5, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
        vertexConsumer.addVertex(matrix4f, floatVal4, floatVal2, floatVal6).setColor(floatVal7, floatVal8, floatVal9, floatVal10);
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, Render3DEvent render3DEvent, Vec3 vec, Component component, Color color, boolean flag, double doubleVal, boolean flag2, float floatVal, Color color2, int idx, Object obj) {
        if ((idx & 4) != 0) {
            color = Color.WHITE;
        }
        if ((idx & 8) != 0) {
            flag = true;
        }
        if ((idx & 16) != 0) {
            doubleVal = 0.53333333;
        }
        if ((idx & 32) != 0) {
            flag2 = false;
        }
        if ((idx & 64) != 0) {
            floatVal = 0.0F;
        }
        if ((idx & 128) != 0) {
            color2 = ColorUtil.withAlpha(Color.BLACK, 63);
        }
        worldRender3D.handleRenderDEvent(render3DEvent, vec, component, color, flag, doubleVal, flag2, floatVal, color2);
    }

    public final void handleRenderDEventAlt(Render3DEvent render3DEvent, List list, Color color, double doubleVal, boolean flag) {
        this.handleRenderDEventExtra(render3DEvent, list, Collections.nCopies(list.size(), color), doubleVal, flag);
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, VoxelShape voxelShape, Vec3 vec, Color color, Color color2, double doubleVal, boolean flag, boolean flag2) {
        if (color.getAlpha() > 0) {
            this.handleRenderDEvent(render3DEvent, voxelShape, vec, color, flag);
        }
        if (color2.getAlpha() > 0 && doubleVal > 0.0) {
            this.handleRenderDEvent(render3DEvent, voxelShape, vec, color2, doubleVal, flag2);
        }
    }

    private double[] resolveFactorArrayNow(VoxelShape voxelShape) {
        List list = new ArrayList();
        voxelShape.forAllEdges(((Shapes.DoubleLineConsumer) (arg, doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5) -> WorldRender3D.recordItems(list, arg, doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5)));
        return CollectionsKt.toDoubleArray(list);
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, Render3DEvent render3DEvent, Vec3 vec, Color color, double doubleVal, boolean flag, int idx, Object obj) {
        if ((idx & 4) != 0) {
            doubleVal = 1.0;
        }
        if ((idx & 8) != 0) {
            flag = false;
        }
        worldRender3D.handleRenderDEventSecondary(render3DEvent, vec, color, doubleVal, flag);
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, Render3DEvent render3DEvent, Vec3 vec, double doubleVal, Color color, boolean flag, int idx, int index, Object obj) {
        if ((index & 8) != 0) {
            flag = true;
        }
        if ((index & 16) != 0) {
            idx = 32;
        }
        worldRender3D.handleRenderDEventAlt(render3DEvent, vec, doubleVal, color, flag, idx);
    }

    public static void handleWorldRenderAlt(WorldRender3D worldRender3D, Render3DEvent render3DEvent, Vec3 vec, double doubleVal, double doubleVal2, Color color, boolean flag, int idx, int index, Object obj) {
        if ((index & 16) != 0) {
            flag = true;
        }
        if ((index & 32) != 0) {
            idx = 32;
        }
        worldRender3D.handleRenderDEventAlt(render3DEvent, vec, doubleVal, doubleVal2, color, flag, idx);
    }

    public static final void handleEntriesByKey(Map map, Map map2, Map map3, boolean[][][] flagsArrs, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6) {
        int idx = ((Number) MapsKt.getValue(map, Double.valueOf(doubleVal))).intValue();
        for (int i = ((Number) MapsKt.getValue(map, Double.valueOf(doubleVal4))).intValue(); idx < i; idx++) {
            int index = ((Number) MapsKt.getValue(map2, Double.valueOf(doubleVal2))).intValue();
            for (int j = ((Number) MapsKt.getValue(map2, Double.valueOf(doubleVal5))).intValue(); index < j; index++) {
                int index2 = ((Number) MapsKt.getValue(map3, Double.valueOf(doubleVal3))).intValue();
                for (int k = ((Number) MapsKt.getValue(map3, Double.valueOf(doubleVal6))).intValue(); index2 < k; index2++) {
                    flagsArrs[idx][index][index2] = true;
                }
            }
        }
    }

    private static final void recordItems(List list, double doubleVal, double doubleVal2, double doubleVal3) {
        list.add(doubleVal);
        list.add(doubleVal2);
        list.add(doubleVal3);
    }


    public final void handleRenderDEventExtra(Render3DEvent render3DEvent, List list, List list2, double doubleVal, boolean flag) {
        if (list.size() >= 2 && list2.size() == list.size()) {
            Frustum frustum = render3DEvent.getFrustum();
            Iterable iterable = list;
            Frustum frustum2 = frustum;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Vec3 vec = (Vec3) it.next();
                double x = vec.x;
                while (it.hasNext()) {
                    Vec3 vec2 = (Vec3) it.next();
                    double x2 = vec2.x;
                    x = Math.min(x, x2);
                }
                iterable = list;
                it = iterable.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    vec = (Vec3) it.next();
                    x = vec.y;
                    while (it.hasNext()) {
                        Vec3 vec3 = (Vec3) it.next();
                        double y = vec3.y;
                        x = Math.min(x, y);
                    }
                    iterable = list;
                    it = iterable.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        vec = (Vec3) it.next();
                        x = vec.z;
                        while (it.hasNext()) {
                            Vec3 vec4 = (Vec3) it.next();
                            double z = vec4.z;
                            x = Math.min(x, z);
                        }
                        iterable = list;
                        it = iterable.iterator();
                        if (!it.hasNext()) {
                            throw new NoSuchElementException();
                        } else {
                            vec = (Vec3) it.next();
                            x = vec.x;
                            while (it.hasNext()) {
                                Vec3 vec5 = (Vec3) it.next();
                                double x3 = vec5.x;
                                x = Math.max(x, x3);
                            }
                            iterable = list;
                            it = iterable.iterator();
                            if (!it.hasNext()) {
                                throw new NoSuchElementException();
                            } else {
                                vec = (Vec3) it.next();
                                x = vec.y;
                                while (it.hasNext()) {
                                    Vec3 vec6 = (Vec3) it.next();
                                    double y2 = vec6.y;
                                    x = Math.max(x, y2);
                                }
                                iterable = list;
                                it = iterable.iterator();
                                if (!it.hasNext()) {
                                    throw new NoSuchElementException();
                                } else {
                                    vec = (Vec3) it.next();
                                    x = vec.z;
                                    while (it.hasNext()) {
                                        Vec3 vec7 = (Vec3) it.next();
                                        double z2 = vec7.z;
                                        x = Math.max(x, z2);
                                    }
                                    if (frustum2.isVisible(new AABB(x, x, x, x, x, x))) {
                                        if (render3DEvent.isDepthEnabled()) {
                                            WorldRenderQueue.INSTANCE.handleItems(list, list2, doubleVal, flag);
                                        } else {
                                            if (!render3DEvent.isFlushed()) {
                                                render3DEvent.getMatrices().pushPose();
                                                Vec3 vec8 = render3DEvent.getCamera().position().reverse();
                                                render3DEvent.getMatrices().translate(vec8.x, vec8.y, vec8.z);
                                            }
                                            RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderTypePrimary(!flag);
                                            VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
                                            Pose pose = render3DEvent.getMatrices().last();
                                            Matrix4f matrix4f = pose.pose();
                                            int idx = 0;
                                            for (int i = list.size() - 1; idx < i; idx++) {
                                                Vec3 vec9 = (Vec3) list.get(idx);
                                                Vec3 vec10 = (Vec3) list.get(idx + 1);
                                                Color color = (Color) list2.get(idx);
                                                Color color2 = (Color) list2.get(idx + 1);
                                                this.handleVertexConsumer(vertexConsumer, matrix4f, pose, (float) vec9.x, (float) vec9.y, (float) vec9.z, (float) vec10.x, (float) vec10.y, (float) vec10.z, (float) doubleVal, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), color2.getRed(), color2.getGreen(), color2.getBlue(), color2.getAlpha());
                                            }
                                            if (!render3DEvent.isFlushed()) {
                                                render3DEvent.getMatrices().popPose();
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void handleWorldRender(WorldRender3D worldRender3D, VertexConsumer vertexConsumer, Matrix4f matrix4f, Pose pose, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, int index, int offset, int step, int cursor, int count, int limit, int bound, int slot, Object obj) {
        if ((slot & 16384) != 0) {
            cursor = idx;
        }
        if ((slot & 32768) != 0) {
            count = index;
        }
        if ((slot & 65536) != 0) {
            limit = offset;
        }
        if ((slot & 131072) != 0) {
            bound = step;
        }
        worldRender3D.handleVertexConsumer(vertexConsumer, matrix4f, pose, floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7, idx, index, offset, step, cursor, count, limit, bound);
    }

    public static final void recordItems(List list, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6) {
        list.add(doubleVal);
        list.add(doubleVal2);
        list.add(doubleVal3);
        list.add(doubleVal4);
        list.add(doubleVal5);
        list.add(doubleVal6);
    }

    private static final Vector4f resolveVectorFour(Vec3 vec, Matrix4f matrix4f, Matrix4f matrix4f2, Vec3 vec2) {
        Vec3 vec3 = vec2.subtract(vec);
        return new Vector4f((float) vec3.x, (float) vec3.y, (float) vec3.z, 1.0F).mul(matrix4f).mul(matrix4f2);
    }

    static {
    }

    public static void handleWorldRenderAlt(WorldRender3D worldRender3D, Render3DEvent render3DEvent, AABB bounds, Color color, double doubleVal, boolean flag, int idx, Object obj) {
        if ((idx & 4) != 0) {
            doubleVal = 1.0;
        }
        if ((idx & 8) != 0) {
            flag = true;
        }
        worldRender3D.handleRenderDEventEntry(render3DEvent, bounds, color, doubleVal, flag);
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, AABB bounds, Color color, Color color2, double doubleVal, boolean flag, boolean flag2) {
        if (color.getAlpha() > 0) {
            this.handleRenderDEvent(render3DEvent, bounds, color, flag);
        }
        if (color2.getAlpha() > 0 && doubleVal > 0.0) {
            this.handleRenderDEventEntry(render3DEvent, bounds, color2, doubleVal, flag2);
        }
    }

    public final void handleRenderDEventSecondary(Render3DEvent render3DEvent, Vec3 vec, Color color, double doubleVal, boolean flag) {
        if (Math.abs(doubleVal) <= Double.MAX_VALUE && !(doubleVal <= 0.0) && color.getAlpha() != 0) {
            Vec3 vec2 = flag ? WorldProjectionMatrices.INSTANCE.getActiveTargetPosition() : WorldProjectionMatrices.INSTANCE.getTargetPosition();
            if (vec2 != null) {
                Vec3 vec3 = vec2;
                Matrix4f matrix4f = flag ? WorldProjectionMatrices.INSTANCE.getPRIMARY_MATRIX() : WorldProjectionMatrices.INSTANCE.getCURRENT_MATRIX();
                Matrix4f matrix4f2 = flag ? WorldProjectionMatrices.INSTANCE.getCACHED_MATRIX() : WorldProjectionMatrices.INSTANCE.getSECONDARY_MATRIX();
                Pair pair = this.resolvePairValue(vec3, vec, render3DEvent.getCamera().position(), matrix4f, WorldProjectionMatrices.INSTANCE.getMATRIX(), matrix4f2);
                if (pair != null) {
                    Pair pair2 = pair;
                    Vec3 vec4 = (Vec3) pair2.component1();
                    Vec3 vec5 = (Vec3) pair2.component2();
                    this.handleRenderDEventExtra(render3DEvent, vec4, vec5, color, doubleVal, flag);
                }
            }
        }
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, Identifier identifier, Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4, Color color, float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx, boolean flag) {
        double[] doubleVals = new double[] { vec2.x, vec3.x, vec4.x };
        double value = ComparisonsKt.minOf(vec.x, doubleVals);
        doubleVals = new double[] { vec2.y, vec3.y, vec4.y };
        double value2 = ComparisonsKt.minOf(vec.y, doubleVals);
        doubleVals = new double[] { vec2.z, vec3.z, vec4.z };
        double value3 = ComparisonsKt.minOf(vec.z, doubleVals);
        doubleVals = new double[] { vec2.x, vec3.x, vec4.x };
        double value4 = ComparisonsKt.maxOf(vec.x, doubleVals);
        doubleVals = new double[] { vec2.y, vec3.y, vec4.y };
        double value5 = ComparisonsKt.maxOf(vec.y, doubleVals);
        doubleVals = new double[] { vec2.z, vec3.z, vec4.z };
        AABB bounds = new AABB(value, value2, value3, value4, value5, ComparisonsKt.maxOf(vec.z, doubleVals));
        if (render3DEvent.getFrustum().isVisible(bounds)) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handleIdentifier(identifier, vec, vec2, vec3, vec4, color, floatVal, floatVal2, floatVal3, floatVal4, idx, flag);
            } else {
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().pushPose();
                    Vec3 vec5 = render3DEvent.getCamera().position().reverse();
                    render3DEvent.getMatrices().translate(vec5.x, vec5.y, vec5.z);
                }
                RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderTypePrimary(identifier, !flag);
                VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
                Matrix4f matrix4f = render3DEvent.getMatrices().last().pose();
                int red = color.getRed();
                int green = color.getGreen();
                int blue = color.getBlue();
                int alpha = color.getAlpha();
                vertexConsumer.addVertex(matrix4f, (float) vec.x, (float) vec.y, (float) vec.z).setUv(floatVal, floatVal4).setColor(red, green, blue, alpha).setLight(idx);
                vertexConsumer.addVertex(matrix4f, (float) vec2.x, (float) vec2.y, (float) vec2.z).setUv(floatVal3, floatVal4).setColor(red, green, blue, alpha).setLight(idx);
                vertexConsumer.addVertex(matrix4f, (float) vec3.x, (float) vec3.y, (float) vec3.z).setUv(floatVal3, floatVal2).setColor(red, green, blue, alpha).setLight(idx);
                vertexConsumer.addVertex(matrix4f, (float) vec4.x, (float) vec4.y, (float) vec4.z).setUv(floatVal, floatVal2).setColor(red, green, blue, alpha).setLight(idx);
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().popPose();
                }
            }
        }
    }

    public final void handleRenderDEventAlt(Render3DEvent render3DEvent, Vec3 vec, double doubleVal, double doubleVal2, Color color, boolean flag, int idx) {
        render3DEvent.getMatrices().pushPose();
        Vec3 vec2 = render3DEvent.getCamera().position().reverse();
        render3DEvent.getMatrices().translate(vec2.x, vec2.y, vec2.z);
        RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderType(!flag);
        VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
        Matrix4f matrix4f = render3DEvent.getMatrices().last().pose();
        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();
        int alpha = color.getAlpha();
        float y = (float) vec.y;
        float amount = (float) (vec.y + doubleVal2);
        for (int i = 0; i < idx; i++) {
            double value = (Math.PI * 2) * (double) i / (double) idx;
            double value2 = (Math.PI * 2) * (double) (i + 1) / (double) idx;
            float amount2 = (float) (vec.x + doubleVal * Math.cos(value));
            float amount3 = (float) (vec.z + doubleVal * Math.sin(value));
            float amount4 = (float) (vec.x + doubleVal * Math.cos(value2));
            float amount5 = (float) (vec.z + doubleVal * Math.sin(value2));
            vertexConsumer.addVertex(matrix4f, amount2, y, amount3).setColor(red, green, blue, alpha);
            vertexConsumer.addVertex(matrix4f, amount4, y, amount5).setColor(red, green, blue, alpha);
            vertexConsumer.addVertex(matrix4f, amount4, amount, amount5).setColor(red, green, blue, alpha);
            vertexConsumer.addVertex(matrix4f, amount2, amount, amount3).setColor(red, green, blue, alpha);
        }
        render3DEvent.getMatrices().popPose();
    }

    public final void handleRenderDEventExtra(Render3DEvent render3DEvent, Vec3 vec, Vec3 vec2, Color color, double doubleVal, boolean flag) {
        Vec3[] vecs = new Vec3[] { vec, vec2 };
        this.handleRenderDEventAlt(render3DEvent, CollectionsKt.listOf(vecs), color, doubleVal, flag);
    }

    public static void handleWorldRenderAlt(WorldRender3D worldRender3D, Render3DEvent render3DEvent, Vec3 vec, Vec3 vec2, Color color, double doubleVal, boolean flag, int idx, Object obj) {
        if ((idx & 8) != 0) {
            doubleVal = 1.0;
        }
        if ((idx & 16) != 0) {
            flag = true;
        }
        worldRender3D.handleRenderDEventExtra(render3DEvent, vec, vec2, color, doubleVal, flag);
    }

    public final void handleRenderDEventEntry(Render3DEvent render3DEvent, AABB bounds, Color color, double doubleVal, boolean flag) {
        if (render3DEvent.getFrustum().isVisible(bounds)) {
            if (render3DEvent.isDepthEnabled()) {
                WorldRenderQueue.INSTANCE.handleBounds(bounds, color, doubleVal, flag);
            } else {
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().pushPose();
                    Vec3 vec = render3DEvent.getCamera().position().reverse();
                    render3DEvent.getMatrices().translate(vec.x, vec.y, vec.z);
                }
                RenderType renderType = NebulaRenderTypes.INSTANCE.resolveRenderTypePrimary(!flag);
                VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(renderType);
                Pose pose = render3DEvent.getMatrices().last();
                this.handleVertexConsumer(vertexConsumer, pose.pose(), pose, (float) bounds.minX, (float) bounds.minY, (float) bounds.minZ, (float) bounds.maxX, (float) bounds.maxY, (float) bounds.maxZ, (float) doubleVal, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                if (!render3DEvent.isFlushed()) {
                    render3DEvent.getMatrices().popPose();
                }
            }
        }
    }

    public static final class WorldGlyphVisitor implements GlyphVisitor {

        public final Matrix4f matrix;

        public final Render3DEvent renderContext;

        public final DisplayMode displayMode;

        public WorldGlyphVisitor(Matrix4f matrix2, Render3DEvent renderContext2, DisplayMode displayMode2) {
            this.matrix = matrix2;
            this.renderContext = renderContext2;
            this.displayMode = displayMode2;
        }

        @Override
        public void acceptRenderable(TextRenderable textRenderable) {
            textRenderable.render(this.matrix, this.renderContext.getGeometry().resolveCannotAppend(textRenderable.renderType(this.displayMode)), 15728880, false);
        }
    }
}
