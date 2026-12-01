package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.util.math.BoundingBoxD;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.world.PackedBlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MiningBlockShapeParser {

    public static final MiningBlockShapeParser INSTANCE = new MiningBlockShapeParser();

    public static final BoundingBoxD FULL_CUBE_BOX = new BoundingBoxD(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);

    public static final PathBlockInfo EMPTY_SHAPE = new PathBlockInfo(CollectionsKt.emptyList(), CollectionsKt.emptyList(), true);

    public static final PathBlockInfo FULL_CUBE_SHAPE = new PathBlockInfo(CollectionsKt.listOf(FULL_CUBE_BOX), CollectionsKt.listOf(FULL_CUBE_BOX));

    public static final Map COLOR_TO_GEMSTONE;

    public static final Regex BLOCK_STATE_REGEX = new Regex("Block\\{(?:[a-z0-9_.-]+:)?([a-z0-9_/]+)\\}(?:\\[(.*)])?");

    public static final Set AIR_BLOCK_IDS;

    public static final Set FOSSIL_BLOCK_IDS;

    public static final Set SMALL_NON_COLLIDING_IDS;

    public final BoundingBoxD getFULL_CUBE_BOX() {
        return FULL_CUBE_BOX;
    }

    public final PathBlockInfo getEMPTY_SHAPE() {
        return EMPTY_SHAPE;
    }

    public final PathBlockInfo getFULL_CUBE_SHAPE() {
        return FULL_CUBE_SHAPE;
    }

    public final PathBlockInfo parseBlockState(String str) {
        Map map = null;
        MatchResult match = BLOCK_STATE_REGEX.matchEntire(StringsKt.trim(str).toString());
        if (match == null) {
            return FULL_CUBE_SHAPE;
        } else {
            MatchResult match2;
            label56: {
                match2 = match;
                Object obj = match2.getGroupValues().get(2);
                String text = (String) obj;
                String text2 = (String) (text.length() > 0 ? obj : null);
                if (text2 != null) {
                    CharSequence text3 = text2;
                    String[] strs = new String[] { "," };
                    List list = KotlinStdlib.splitStrings(text3, strs, false, 0, 6);
                    if (list != null) {
                        Iterable iterable = list;
                        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
                        Map map2 = new LinkedHashMap(idx);
                        for (Object item : iterable) {
                            String text4 = (String) item;
                            CharSequence text5 = text4;
                            String[] strs2 = new String[] { "=" };
                            List list2 = KotlinStdlib.splitStrings(text5, strs2, false, 2, 2);
                            match = (MatchResult) list2.get(0);
                            byte sizeDp = 1;
                            Object item2;
                            if (sizeDp < list2.size()) {
                                item2 = list2.get(sizeDp);
                            } else {
                                Object item3 = match;
                                item2 = "";
                                match = (MatchResult) item3;
                            }
                            Pair pair = TuplesKt.to(match, item2);
                            map2.put(pair.getFirst(), pair.getSecond());
                        }
                        map = map2;
                        break label56;
                    }
                }
                map = null;
            }
            if (map == null) {
                map = MapsKt.emptyMap();
            }
            Map map3 = map;
            return this.resolveShape((String) match2.getGroupValues().get(1), map3);
        }
    }

    public final PathBlockInfo resolveShape(String str, Map map) {
        if (AIR_BLOCK_IDS.contains(str)) {
            return EMPTY_SHAPE;
        } else if (str.endsWith("_stained_glass_pane") || Objects.equals(str, "glass_pane") || Objects.equals(str, "iron_bars")) {
            List list = this.buildPaneBoxes(map);
            return new PathBlockInfo(list, list, this.resolveGemstoneType(StringsKt.removeSuffix(str, "_stained_glass_pane")), true);
        } else if (str.endsWith("_stained_glass")) {
            return new PathBlockInfo(CollectionsKt.listOf(FULL_CUBE_BOX), CollectionsKt.listOf(FULL_CUBE_BOX), this.resolveGemstoneType(StringsKt.removeSuffix(str, "_stained_glass")));
        } else if (Objects.equals(str, "snow")) {
            int idx;
            label133: {
                String text = (String) map.get("layers");
                if (text != null) {
                    Integer parsedInt = StringsKt.toIntOrNull(text);
                    if (parsedInt != null) {
                        idx = parsedInt;
                        break label133;
                    }
                }
                idx = 1;
            }
            int index = idx;
            List list2 = index <= 1 ? CollectionsKt.emptyList() : CollectionsKt.listOf(this.createHorizontalLayerBox(0.0, (double) ((index - 1) * 2) * 0.0625));
            return new PathBlockInfo(CollectionsKt.listOf(this.createHorizontalLayerBox(0.0, (double) (index * 2) * 0.0625)), list2);
        } else if (str.endsWith("_carpet")) {
            return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(this.createHorizontalLayerBox(0.0, 0.0625)), null, 2, null);
        } else {
            String text2 = "Fossil";
            String text3 = FOSSIL_BLOCK_IDS.contains(str) ? text2 : null;
            if (str.endsWith("_slab")) {
                String text4 = (String) map.get("type");
                if (text4 == null) {
                    text4 = "bottom";
                }
                return this.createSymmetricShape(CollectionsKt.listOf(this.buildSlabBox(text4)), text3);
            } else if (str.endsWith("_stairs")) {
                return this.createSymmetricShape(this.buildStairsBoxes(map), text3);
            } else if (str.endsWith("_fence_gate")) {
                return this.buildFenceGateShape(map);
            } else if (str.endsWith("_fence")) {
                return this.buildPostAndWallShape(map, 6.0, 7.0, 16.0);
            } else if (str.endsWith("_wall") && !str.endsWith("_sign") && !str.endsWith("_torch")) {
                return this.buildPostAndWallShape(map, 4.0, 5.0, 14.0);
            } else if (Objects.equals(str, "ladder")) {
                return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(this.buildLadderBox((String) map.get("facing"))), null, 2, null);
            } else if (str.endsWith("_trapdoor")) {
                return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(this.buildTrapdoorBox(map)), null, 2, null);
            } else if (SMALL_NON_COLLIDING_IDS.contains(str) || str.endsWith("_button") || str.endsWith("_sign") || Objects.equals(str, "fire")) {
                return new PathBlockInfo(CollectionsKt.listOf(new BoundingBoxD(0.3, 0.0, 0.3, 0.7, 0.6, 0.7)), CollectionsKt.emptyList());
            } else if (!Objects.equals(str, "rail") && !str.endsWith("_rail")) {
                switch(str.hashCode()) {
                    case -761143606:
                        if (str.equals("ender_chest")) {
                            return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(new BoundingBoxD(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375)), null, 2, null);
                        }
                        break;
                    case -155548860:
                        if (str.equals("trapped_chest")) {
                            return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(new BoundingBoxD(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375)), null, 2, null);
                        }
                        break;
                    case 94627585:
                        if (str.equals("chest")) {
                            return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(new BoundingBoxD(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375)), null, 2, null);
                        }
                }
                if (Objects.equals(str, "end_portal_frame")) {
                    return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(this.createHorizontalLayerBox(0.0, 0.8125)), null, 2, null);
                } else if (!Objects.equals(str, "player_head") && !Objects.equals(str, "skeleton_skull")) {
                    return text3 == null ? FULL_CUBE_SHAPE : this.createSymmetricShape(CollectionsKt.listOf(FULL_CUBE_BOX), text3);
                } else {
                    return createSymmetricShapeWithDefault(this, CollectionsKt.listOf(new BoundingBoxD(0.25, 0.0, 0.25, 0.75, 0.5, 0.75)), null, 2, null);
                }
            } else {
                return new PathBlockInfo(CollectionsKt.listOf(this.createHorizontalLayerBox(0.0, 0.125)), CollectionsKt.emptyList());
            }
        }
    }

    private String resolveGemstoneType(String str) {
        return (String) COLOR_TO_GEMSTONE.get(str);
    }

    private PathBlockInfo createSymmetricShape(List list, String str) {
        return new PathBlockInfo(list, list, str);
    }

    public static PathBlockInfo createSymmetricShapeWithDefault(MiningBlockShapeParser miningBlockShapeParser, List list, String str, int idx, Object obj) {
        if ((idx & 2) != 0) {
            str = null;
        }
        return miningBlockShapeParser.createSymmetricShape(list, str);
    }

    private BoundingBoxD createHorizontalLayerBox(double doubleVal, double doubleVal2) {
        return new BoundingBoxD(0.0, doubleVal, 0.0, 1.0, doubleVal2, 1.0);
    }

    private BoundingBoxD buildSlabBox(String str) {
        return Objects.equals(str, "top") ? this.createHorizontalLayerBox(0.5, 1.0) : (Objects.equals(str, "double") ? FULL_CUBE_BOX : this.createHorizontalLayerBox(0.0, 0.5));
    }

    private List buildPaneBoxes(Map map) {
        List listBuilder = CollectionsKt.createListBuilder();
        listBuilder.add(new BoundingBoxD(0.4375, 0.0, 0.4375, 0.5625, 1.0, 0.5625));
        if (Objects.equals(map.get("north"), "true")) {
            listBuilder.add(new BoundingBoxD(0.4375, 0.0, 0.0, 0.5625, 1.0, 0.4375));
        }
        if (Objects.equals(map.get("south"), "true")) {
            listBuilder.add(new BoundingBoxD(0.4375, 0.0, 0.5625, 0.5625, 1.0, 1.0));
        }
        if (Objects.equals(map.get("west"), "true")) {
            listBuilder.add(new BoundingBoxD(0.0, 0.0, 0.4375, 0.4375, 1.0, 0.5625));
        }
        if (Objects.equals(map.get("east"), "true")) {
            listBuilder.add(new BoundingBoxD(0.5625, 0.0, 0.4375, 1.0, 1.0, 0.5625));
        }
        return CollectionsKt.build(listBuilder);
    }

    private List buildStairsBoxes(Map map) {
        BoundingBoxD boundingBoxD;
        BoundingBoxD boundingBoxD2;
        label40: {
            boolean flag = Objects.equals(map.get("half"), "top");
            boundingBoxD = flag ? this.createHorizontalLayerBox(0.5, 1.0) : this.createHorizontalLayerBox(0.0, 0.5);
            double value = flag ? 0.0 : 0.5;
            double value2 = flag ? 0.5 : 1.0;
            String str = (String) map.get("facing");
            if (str != null) {
                switch(str.hashCode()) {
                    case 3105789:
                        if (str.equals("east")) {
                            boundingBoxD2 = new BoundingBoxD(0.5, value, 0.0, 1.0, value2, 1.0);
                            break label40;
                        }
                        break;
                    case 3645871:
                        if (str.equals("west")) {
                            boundingBoxD2 = new BoundingBoxD(0.0, value, 0.0, 0.5, value2, 1.0);
                            break label40;
                        }
                        break;
                    case 109627853:
                        if (str.equals("south")) {
                            boundingBoxD2 = new BoundingBoxD(0.0, value, 0.5, 1.0, value2, 1.0);
                            break label40;
                        }
                }
            }
            boundingBoxD2 = new BoundingBoxD(0.0, value, 0.0, 1.0, value2, 0.5);
        }
        BoundingBoxD boundingBoxD3 = boundingBoxD2;
        BoundingBoxD[] boundingBoxDs = new BoundingBoxD[] { boundingBoxD, boundingBoxD3 };
        return CollectionsKt.listOf(boundingBoxDs);
    }

    private PathBlockInfo buildPostAndWallShape(Map map, double doubleVal, double doubleVal2, double doubleVal3) {
        double value = (double) 16 - doubleVal;
        double value2 = (double) 16 - doubleVal2;
        List list = CollectionsKt.plus(CollectionsKt.listOf(new BoundingBoxD(doubleVal * 0.0625, 0.0, doubleVal * 0.0625, value * 0.0625, 1.0, value * 0.0625)), buildConnectedArmBoxes(map, doubleVal2, value2, doubleVal3 * 0.0625));
        List list2 = CollectionsKt.plus(CollectionsKt.listOf(new BoundingBoxD(doubleVal * 0.0625, 0.0, doubleVal * 0.0625, value * 0.0625, 1.5, value * 0.0625)), buildConnectedArmBoxes(map, doubleVal2, value2, 1.5));
        return new PathBlockInfo(list, list2);
    }

    private PathBlockInfo buildFenceGateShape(Map map) {
        boolean flag = Objects.equals(map.get("facing"), "north") || Objects.equals(map.get("facing"), "south");
        BoundingBoxD boundingBoxD = flag ? new BoundingBoxD(0.0, 0.0, 0.375, 1.0, 1.0, 0.625) : new BoundingBoxD(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
        return Objects.equals(map.get("open"), "true") ? new PathBlockInfo(CollectionsKt.emptyList(), CollectionsKt.emptyList()) : new PathBlockInfo(CollectionsKt.listOf(boundingBoxD), CollectionsKt.listOf(BoundingBoxD.copyWithDefaults(boundingBoxD, 0.0, 0.0, 0.0, 0.0, 1.5, 0.0, 47, null)));
    }

    private BoundingBoxD buildLadderBox(String str) {
        if (str != null) {
            switch(str.hashCode()) {
                case 3105789:
                    if (str.equals("east")) {
                        return new BoundingBoxD(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
                    }
                    break;
                case 3645871:
                    if (str.equals("west")) {
                        return new BoundingBoxD(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
                    }
                    break;
                case 109627853:
                    if (str.equals("south")) {
                        return new BoundingBoxD(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
                    }
            }
        }
        return new BoundingBoxD(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
    }

    private BoundingBoxD buildTrapdoorBox(Map map) {
        if (!Objects.equals(map.get("open"), "true")) {
            return Objects.equals(map.get("half"), "top") ? this.createHorizontalLayerBox(0.8125, 1.0) : this.createHorizontalLayerBox(0.0, 0.1875);
        } else {
            String str = (String) map.get("facing");
            if (str != null) {
                switch(str.hashCode()) {
                    case 3105789:
                        if (str.equals("east")) {
                            return new BoundingBoxD(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
                        }
                        break;
                    case 3645871:
                        if (str.equals("west")) {
                            return new BoundingBoxD(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
                        }
                        break;
                    case 109627853:
                        if (str.equals("south")) {
                            return new BoundingBoxD(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
                        }
                }
            }
            return new BoundingBoxD(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
        }
    }

    private static final List buildConnectedArmBoxes(Map map, double doubleVal, double doubleVal2, double doubleVal3) {
        List listBuilder = CollectionsKt.createListBuilder();
        String str = (String) map.get("north");
        if (Objects.equals(str, "true") || Objects.equals(str, "low") || Objects.equals(str, "tall")) {
            listBuilder.add(new BoundingBoxD(doubleVal * 0.0625, 0.0, 0.0, doubleVal2 * 0.0625, doubleVal3, doubleVal * 0.0625));
        }
        str = (String) map.get("south");
        if (Objects.equals(str, "true") || Objects.equals(str, "low") || Objects.equals(str, "tall")) {
            listBuilder.add(new BoundingBoxD(doubleVal * 0.0625, 0.0, doubleVal2 * 0.0625, doubleVal2 * 0.0625, doubleVal3, 1.0));
        }
        str = (String) map.get("west");
        if (Objects.equals(str, "true") || Objects.equals(str, "low") || Objects.equals(str, "tall")) {
            listBuilder.add(new BoundingBoxD(0.0, 0.0, doubleVal * 0.0625, doubleVal * 0.0625, doubleVal3, doubleVal2 * 0.0625));
        }
        str = (String) map.get("east");
        if (Objects.equals(str, "true") || Objects.equals(str, "low") || Objects.equals(str, "tall")) {
            listBuilder.add(new BoundingBoxD(doubleVal2 * 0.0625, 0.0, doubleVal * 0.0625, 1.0, doubleVal3, doubleVal2 * 0.0625));
        }
        return CollectionsKt.build(listBuilder);
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to("red", "Ruby"), TuplesKt.to("orange", "Amber"), TuplesKt.to("purple", "Amethyst"), TuplesKt.to("lime", "Jade"), TuplesKt.to("light_blue", "Sapphire"), TuplesKt.to("yellow", "Topaz"), TuplesKt.to("magenta", "Jasper"), TuplesKt.to("white", "Opal"), TuplesKt.to("blue", "Aquamarine"), TuplesKt.to("brown", "Citrine"), TuplesKt.to("black", "Onyx"), TuplesKt.to("green", "Peridot") };
        COLOR_TO_GEMSTONE = MapsKt.mapOf(pairs);
        String[] strs = new String[] { "air", "cave_air", "void_air" };
        AIR_BLOCK_IDS = SetsKt.setOf(strs);
        String[] strs2 = new String[] { "quartz_block", "quartz_stairs", "quartz_slab" };
        FOSSIL_BLOCK_IDS = SetsKt.setOf(strs2);
        String[] strs3 = new String[] { "torch", "wall_torch", "redstone_wire", "redstone_torch", "redstone_wall_torch", "lever", "tripwire" };
        SMALL_NON_COLLIDING_IDS = SetsKt.setOf(strs3);
    }
}
