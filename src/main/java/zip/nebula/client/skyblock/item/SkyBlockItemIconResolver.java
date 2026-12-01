package zip.nebula.client.skyblock.item;

import androidx.compose.runtime.internal.StabilityInferred;
import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.text.Charsets;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyBlockItemIconResolver {

    public static final SkyBlockItemIconResolver INSTANCE = new SkyBlockItemIconResolver();

    public static final HashMap entryMap = new HashMap();

    public static final HashMap primaryEntryMap = new HashMap();

    public static final Map lookupMap;

    public static final Map primaryLookupMap;

    public final ItemStack getItemStack(String str) {
        ItemStack stack = (ItemStack) entryMap.get(str);
        if (stack == null) {
            ItemStack stack2 = this.createCOINS(str);
            if (!stack2.isEmpty()) {
                entryMap.put(str, stack2);
            }
            stack = stack2;
        }
        ItemStack stack3 = stack;
        stack = (ItemStack) primaryEntryMap.get(str);
        if (stack != null) {
            ItemStack stack4 = stack;
            stack = !(MinecraftAccessor.getInstance().getModelManager().getItemModel((Identifier) stack4.get(DataComponents.ITEM_MODEL)) instanceof MissingItemModel) ? stack4 : null;
            if (stack != null) {
                return stack;
            }
        }
        return stack3;
    }

    public final ItemStack getItemStack(String str, String str2) {
        Map map = entryMap;
        Object obj = map.get(str);
        Object item;
        if (obj == null) {
            ItemStack stack = INSTANCE.resolveTextures(new ItemStack(Items.PLAYER_HEAD), str2);
            map.put(str, stack);
            item = stack;
        } else {
            item = obj;
        }
        return (ItemStack) item;
    }

    public final void processText(String str, ItemStack stack) {
        ItemStack stack2 = (ItemStack) entryMap.get(str);
        if (!(stack2 != null) || (stack2.isEmpty())) {
            entryMap.put(str, stack.copyWithCount(1));
        }
    }

    private ItemStack createCOINS(String str) {
        int idx = 0;
        Object obj = null;
        if (Objects.equals(str, "COINS")) {
            return new ItemStack(Items.GOLD_NUGGET);
        } else if (str.startsWith("ENCHANTMENT_")) {
            return new ItemStack(Items.ENCHANTED_BOOK);
        } else {
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(str);
            if (apiItem != null) {
                Map extraData = apiItem.getExtraData();
                if (extraData != null) {
                    Map map = extraData;
                    Object item3 = map.get("material");
                    JsonPrimitive jsonPrim = item3 instanceof JsonPrimitive ? (JsonPrimitive) item3 : null;
                    if (item3 instanceof JsonPrimitive) {
                        String content = jsonPrim.getContent();
                        if (content != null) {
                            String text;
                            label121: {
                                text = content;
                                Object item4 = map.get("durability");
                                JsonPrimitive jsonPrim2 = item4 instanceof JsonPrimitive ? (JsonPrimitive) item4 : null;
                                if (item4 instanceof JsonPrimitive) {
                                    Integer intOrNull = JsonElementKt.getIntOrNull(jsonPrim2);
                                    if (intOrNull != null) {
                                        idx = intOrNull;
                                        break label121;
                                    }
                                }
                                idx = 0;
                            }
                            label116: {
                                int index = idx;
                                List list = (List) primaryLookupMap.get(text);
                                if (list != null) {
                                    obj = (String) CollectionsKt.getOrNull(list, index);
                                    if (obj != null) {
                                        break label116;
                                    }
                                }
                                obj = (String) lookupMap.get(text);
                                if (obj == null) {
                                    obj = text.toLowerCase(Locale.ROOT);
                                }
                            }
                            item3 = obj;
                            Item item = (Item) BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace((String) item3)).orElse(null);
                            if (item == null) {
                                return ItemStack.EMPTY;
                            }
                            Item item2 = item;
                            ItemStack stack = new ItemStack(item2);
                            JsonElement jsonElem = (JsonElement) map.get("skin");
                            String text2 = switch ((Object) (jsonElem)) {
         case kotlinx.serialization.json.JsonObject _ -> {
                                        JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet((JsonObject) jsonElem, "value");
                                        if (jsonElem2 != null) {
                                            JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem2);
                                            if (jsonPrimitive != null) {
                                                yield jsonPrimitive.getContent();
                                            }
                                        }
                                        yield null;
                                    }
         case kotlinx.serialization.json.JsonPrimitive _ -> ((JsonPrimitive) jsonElem).getContent();
         case null, default -> null;
      };
                            if (stack.is(Items.PLAYER_HEAD) && text2 != null) {
                                this.resolveTextures(stack, text2);
                            }
                            Object item5 = map.get("glowing");
                            if ((item5 instanceof JsonPrimitive) && (Objects.equals(JsonElementKt.getBooleanOrNull(item5 instanceof JsonPrimitive ? (JsonPrimitive) item5 : null), true))) {
                                stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                            }
                            item5 = map.get("item_model");
                            JsonPrimitive jsonPrim3 = item5 instanceof JsonPrimitive ? (JsonPrimitive) item5 : null;
                            if (item5 instanceof JsonPrimitive) {
                                String content2 = jsonPrim3.getContent();
                                if (content2 != null) {
                                    String text3 = content2;
                                    Identifier identifier = Identifier.tryParse(text3);
                                    if (identifier != null) {
                                        Identifier identifier2 = identifier;
                                        Map map2 = primaryEntryMap;
                                        ItemStack stack2 = stack.copy();
                                        stack2.set(DataComponents.ITEM_MODEL, identifier2);
                                        map2.put(str, stack2);
                                    }
                                }
                            }
                            return stack;
                        }
                    }
                    return ItemStack.EMPTY;
                }
            }
            ItemStack EMPTY = ItemStack.EMPTY;
            SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
            return EMPTY;
        }
    }

    private ItemStack resolveTextures(ItemStack stack, String str) {
        PropertyMap propertyMap = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", str)));
        stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(new GameProfile(java.util.UUID.nameUUIDFromBytes(str.getBytes(Charsets.UTF_8)), "", propertyMap)));
        return stack;
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to("SULPHUR", "gunpowder"), TuplesKt.to("RAW_CHICKEN", "chicken"), TuplesKt.to("PORK", "porkchop"), TuplesKt.to("RAW_BEEF", "beef"), TuplesKt.to("CARROT_ITEM", "carrot"), TuplesKt.to("POTATO_ITEM", "potato"), TuplesKt.to("NETHER_STALK", "nether_wart"), TuplesKt.to("MELON", "melon_slice"), TuplesKt.to("MELON_BLOCK", "melon"), TuplesKt.to("SEEDS", "wheat_seeds"), TuplesKt.to("SNOW_BALL", "snowball"), TuplesKt.to("WATER_LILY", "lily_pad"), TuplesKt.to("ENDER_STONE", "end_stone"), TuplesKt.to("HARD_CLAY", "terracotta"), TuplesKt.to("RED_ROSE", "poppy"), TuplesKt.to("YELLOW_FLOWER", "dandelion"), TuplesKt.to("SAPLING", "oak_sapling"), TuplesKt.to("WOOD", "oak_planks") };
        lookupMap = MapsKt.mapOf(pairs);
        pairs = new Pair[5];
        String[] strs = new String[] { "ink_sac", "red_dye", "green_dye", "cocoa_beans", "lapis_lazuli" };
        pairs[0] = TuplesKt.to("INK_SACK", CollectionsKt.listOf(strs));
        strs = new String[] { "cod", "salmon", "tropical_fish", "pufferfish" };
        pairs[1] = TuplesKt.to("RAW_FISH", CollectionsKt.listOf(strs));
        strs = new String[] { "oak_log", "spruce_log", "birch_log", "jungle_log" };
        pairs[2] = TuplesKt.to("LOG", CollectionsKt.listOf(strs));
        strs = new String[] { "acacia_log", "dark_oak_log" };
        pairs[3] = TuplesKt.to("LOG_2", CollectionsKt.listOf(strs));
        strs = new String[] { "skeleton_skull", "wither_skeleton_skull", "zombie_head", "player_head", "creeper_head" };
        pairs[4] = TuplesKt.to("SKULL_ITEM", CollectionsKt.listOf(strs));
        primaryLookupMap = MapsKt.mapOf(pairs);
    }
}
