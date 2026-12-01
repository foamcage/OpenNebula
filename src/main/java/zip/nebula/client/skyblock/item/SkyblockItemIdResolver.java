package zip.nebula.client.skyblock.item;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyblockItemIdResolver {

    public static final SkyblockItemIdResolver INSTANCE = new SkyblockItemIdResolver();

    public static final Regex ENCHANTED_BOOK_NAME_REGEX = new Regex("^Enchanted Book \\((.+) ([IVXLC]+)\\)$");

    public static final List RARITY_TIERS;

    public static final Map ROMAN_CHAR_VALUES;

    public static final List ROMAN_NUMERAL_TABLE;

    public static final Regex NON_ALPHANUMERIC_REGEX = new Regex("[^A-Z0-9]+");

    public static final Regex ENCHANTMENT_ID_REGEX = new Regex("^ENCHANTMENT_(.+)_(\\d+)$");

    public static final Map SHARD_DISPLAY_TO_ID_ALIASES;

    public static final Map SHARD_ID_TO_DISPLAY_ALIASES;

    public final String resolveItemId(ItemStack stack) {
        String str = SkyBlockItemUtils.resolveText(stack);
        if (str.length() == 0 || Objects.equals(str, "SKYBLOCK_MENU")) {
            return null;
        } else if (Objects.equals(str, "ENCHANTED_BOOK")) {
            Map map = SkyBlockItemUtils.resolveEntriesSecondary(stack);
            if (map != null) {
                Set entries = map.entrySet();
                if (entries != null) {
                    Entry entry = (Entry) CollectionsKt.singleOrNull(entries);
                    if (entry != null) {
                        Entry entry2 = entry;
                        return this.buildEnchantmentId((String) entry2.getKey(), ((Number) entry2.getValue()).intValue());
                    }
                }
            }
            return str;
        } else if (Objects.equals(str, "PET")) {
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
            if (compoundTag != null) {
                Optional text = compoundTag.getString("petInfo");
                if (text != null) {
                    String orNull = (String) OptionalsKt.getOrNull(text);
                    if (orNull != null) {
                        String text2 = orNull;
                        Object obj;
                        try {
                            obj = this;
                            obj = KotlinResultUtils.of(JsonElementKt.getJsonObject(NebulaRuntime.getJSON().parseToJsonElement(text2)));
                        } catch (Throwable throwable) {
                            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                        }
                        JsonObject jsonObj = (JsonObject) (KotlinResultUtils.isFailure(obj) ? null : obj);
                        if (jsonObj == null) {
                            return str;
                        }
                        JsonObject jsonObj2 = jsonObj;
                        JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj2, "type");
                        if (jsonElem != null) {
                            JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                            if (jsonPrimitive != null) {
                                String content = jsonPrimitive.getContent();
                                if (content != null) {
                                    String text3 = content;
                                    JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj2, "tier");
                                    if (jsonElem2 != null) {
                                        JsonPrimitive jsonPrimitive2 = JsonElementKt.getJsonPrimitive(jsonElem2);
                                        if (jsonPrimitive2 != null) {
                                            String content2 = jsonPrimitive2.getContent();
                                            if (content2 != null) {
                                                String text4 = content2;
                                                String text5 = this.buildPetId(text3, text4);
                                                if (text5 == null) {
                                                    text5 = text3.toUpperCase(Locale.ROOT);
                                                }
                                                return text5;
                                            }
                                        }
                                    }
                                    return text3.toUpperCase(Locale.ROOT);
                                }
                            }
                        }
                        return str;
                    }
                }
            }
            return str;
        } else if (Objects.equals(str, "RUNE") || Objects.equals(str, "UNIQUE_RUNE")) {
            CompoundTag compoundTag2 = SkyBlockItemUtils.resolveCompoundTag(stack);
            if (compoundTag2 != null) {
                Optional compound = compoundTag2.getCompound("runes");
                if (compound != null) {
                    compoundTag2 = (CompoundTag) OptionalsKt.getOrNull(compound);
                    if (compoundTag2 != null) {
                        Set keys = compoundTag2.keySet();
                        if (keys != null) {
                            String text6 = (String) CollectionsKt.firstOrNull(keys);
                            if (text6 != null) {
                                String text7 = text6;
                                return text7.toUpperCase(Locale.ROOT) + "_RUNE";
                            }
                        }
                    }
                }
            }
            return str;
        } else if (str.startsWith("TALISMAN_ENRICHMENT_") && !Objects.equals(str, "TALISMAN_ENRICHMENT_SWAPPER")) {
            return "TALISMAN_ENRICHMENT";
        } else {
            return str.startsWith("STARRED_") && !str.startsWith("STARRED_MIDAS") && !str.startsWith("STARRED_DAEDALUS") ? StringsKt.removePrefix(str, "STARRED_") : str;
        }
    }

    public final String resolveIdFromDisplayName(String str) {
        String text = this.parseEnchantedBookName(str);
        if (text != null) {
            String text2 = text;
            return text2;
        } else {
            SkyBlockItemApiClient.INSTANCE.updateActive();
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(str);
            if (apiItem != null) {
                text = apiItem.getId();
                if (text != null) {
                    return text;
                }
            }
            text = this.parseShardDisplayName(str);
            if (text == null) {
                CharSequence text3 = str.toUpperCase(Locale.ROOT);
                Regex regex = NON_ALPHANUMERIC_REGEX;
                String text4 = "_";
                text = regex.replace(text3, text4);
                char[] chs = new char[] { '_' };
                text = StringsKt.trim(text, chs);
            }
            return text;
        }
    }

    public final String buildEnchantmentId(String str, int idx) {
        CharSequence text = str.toUpperCase(Locale.ROOT);
        Regex regex = NON_ALPHANUMERIC_REGEX;
        String text2 = "_";
        String text3 = regex.replace(text, text2);
        char[] chs = new char[] { '_' };
        return "ENCHANTMENT_" + StringsKt.trim(text3, chs) + "_" + idx;
    }

    public final String parseEnchantedBookName(String str) {
        MatchResult match = ENCHANTED_BOOK_NAME_REGEX.matchEntire(str);
        if (match == null) {
            return null;
        } else {
            MatchResult match2 = match;
            Integer intVal = this.parseRomanNumeral((String) match2.getGroupValues().get(2));
            if (intVal != null) {
                int idx = intVal;
                return this.buildEnchantmentId((String) match2.getGroupValues().get(1), idx);
            } else {
                return null;
            }
        }
    }

    public final String parseShardDisplayName(String str) {
        if (!str.endsWith(" Shard")) {
            return null;
        } else {
            CharSequence text = StringsKt.removeSuffix(str, " Shard").toUpperCase(Locale.ROOT);
            Regex regex = NON_ALPHANUMERIC_REGEX;
            String text2 = "_";
            String text3 = regex.replace(text, text2);
            char[] chs = new char[] { '_' };
            String trimmed = StringsKt.trim(text3, chs);
            text3 = (String) SHARD_DISPLAY_TO_ID_ALIASES.get(trimmed);
            if (text3 == null) {
                text3 = trimmed;
            }
            return "SHARD_" + text3;
        }
    }

    public final String formatShardId(String str) {
        if (!str.startsWith("SHARD_")) {
            return null;
        } else {
            String trimmed = StringsKt.removePrefix(str, "SHARD_");
            String text = (String) SHARD_ID_TO_DISPLAY_ALIASES.get(trimmed);
            if (text == null) {
                text = trimmed;
            }
            return NebulaRuntime.resolveTextAlt(text) + " Shard";
        }
    }

    public final String buildPetId(String str, String str2) {
        Integer intVal = RARITY_TIERS.indexOf(str2.toUpperCase(Locale.ROOT));
        int idx = intVal.intValue();
        if ((idx >= 0 ? intVal : null) != null) {
            int index = (idx >= 0 ? intVal : null);
            return str.toUpperCase(Locale.ROOT) + ";" + index;
        } else {
            return null;
        }
    }

    public final String formatEnchantmentId(String str) {
        MatchResult match = ENCHANTMENT_ID_REGEX.matchEntire(str);
        if (match == null) {
            return null;
        } else {
            MatchResult match2 = match;
            int idx = Integer.parseInt((String) match2.getGroupValues().get(2));
            return "Enchanted Book (" + NebulaRuntime.resolveTextAlt((String) match2.getGroupValues().get(1)) + " " + this.toRomanNumeral(idx) + ")";
        }
    }

    public final String formatPetId(String str) {
        CharSequence trimmed = StringsKt.substringBefore(str, ';', "");
        if (trimmed.length() == 0) {
            return null;
        } else {
            String text = (String) trimmed;
            List list = RARITY_TIERS;
            Integer parsedInt = StringsKt.toIntOrNull(KotlinStringUtils.substringAfter(str, ';'));
            if (parsedInt != null) {
                String orNull = (String) CollectionsKt.getOrNull(list, parsedInt);
                if (orNull == null) {
                    return null;
                } else {
                    String text2 = orNull;
                    return "[" + NebulaRuntime.resolveTextAlt(text2) + "] " + NebulaRuntime.resolveTextAlt(text);
                }
            } else {
                return null;
            }
        }
    }

    public final Integer parseRomanNumeral(String str) {
        int idx = 0;
        int index = 0;
        int index2 = 0;
        for (int i = str.length(); index2 < i; index2++) {
            Integer intVal = (Integer) ROMAN_CHAR_VALUES.get(str.charAt(index2));
            if (intVal == null) {
                return null;
            }
            int index3;
            label43: {
                index3 = intVal;
                Character orNull = StringsKt.getOrNull(str, index2 + 1);
                if (orNull != null) {
                    Character character = orNull;
                    Map map = ROMAN_CHAR_VALUES;
                    char ch = character;
                    intVal = (Integer) map.get(ch);
                    if (intVal != null) {
                        idx = intVal;
                        break label43;
                    }
                }
                idx = 0;
            }
            int index4 = idx;
            index += index3 < index4 ? -index3 : index3;
        }
        Integer intVal2 = index;
        int index5 = intVal2.intValue();
        return index5 > 0 ? intVal2 : null;
    }

    private String toRomanNumeral(int idx) {
        int index = 0;
        index = idx;
        StringBuilder sb = new StringBuilder();
        StringBuilder stringBuilder = sb;
        for (Pair pair : ((Iterable<kotlin.Pair>)(ROMAN_NUMERAL_TABLE))) {
            int index2 = ((Number) pair.component1()).intValue();
            for (String str = (String) pair.component2(); index >= index2; index -= index2) {
                stringBuilder.append(str);
            }
        }
        return sb.toString();
    }

    static {
        String[] strs = new String[] { "COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC", "DIVINE", "SPECIAL", "VERY_SPECIAL", "ULTIMATE", "ADMIN" };
        RARITY_TIERS = CollectionsKt.listOf(strs);
        Pair[] pairs = new Pair[] { TuplesKt.to('I', 1), TuplesKt.to('V', 5), TuplesKt.to('X', 10), TuplesKt.to('L', 50), TuplesKt.to('C', 100) };
        ROMAN_CHAR_VALUES = MapsKt.mapOf(pairs);
        Pair[] pairs2 = new Pair[] { TuplesKt.to(100, "C"), TuplesKt.to(90, "XC"), TuplesKt.to(50, "L"), TuplesKt.to(40, "XL"), TuplesKt.to(10, "X"), TuplesKt.to(9, "IX"), TuplesKt.to(5, "V"), TuplesKt.to(4, "IV"), TuplesKt.to(1, "I") };
        ROMAN_NUMERAL_TABLE = CollectionsKt.listOf(pairs2);
        Pair[] pairs3 = new Pair[] { TuplesKt.to("STRIDERSURFER", "STRIDER_SURFER"), TuplesKt.to("ABYSSAL_LANTERNFISH", "ABYSSAL_LANTERN"), TuplesKt.to("CINDERBAT", "CINDER_BAT"), TuplesKt.to("END_STONE_PROTECTOR", "ENDSTONE_PROTECTOR"), TuplesKt.to("LOCH_EMPEROR", "SEA_EMPEROR"), TuplesKt.to("BOGGED", "SEA_ARCHER"), TuplesKt.to("INFERNO_DEMONLORD", "BURNINGSOUL"), TuplesKt.to("FLIPFLOPPER", "FLIP_FLOPPER"), TuplesKt.to("INKLING", "NIGHT_SQUID"), TuplesKt.to("LOTUSFISH", "LOTUS_FISH"), TuplesKt.to("SEASHINE", "SEA_SHINE") };
        SHARD_DISPLAY_TO_ID_ALIASES = MapsKt.mapOf(pairs3);
        Iterable entries = SHARD_DISPLAY_TO_ID_ALIASES.entrySet();
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : entries) {
            Entry entry = (Entry) item;
            String key = (String) entry.getKey();
            String value = (String) entry.getValue();
            Pair pair = TuplesKt.to(value, key);
            map.put(pair.getFirst(), pair.getSecond());
        }
        SHARD_ID_TO_DISPLAY_ALIASES = map;
    }
}
