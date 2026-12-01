package zip.nebula.client.skyblock.pet;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.inventoryqol.pets.PetCacheStatus;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PetMenuParser {

    public static final PetMenuParser INSTANCE = new PetMenuParser();

    public static final Regex PET_TITLE_REGEX = new Regex("^(\u2b50 )?\\[Lvl (\\d+)] (.+?)(?: \u2726)?$");

    public static final char SECTION_SIGN = 167;

    public static final Regex PETS_MENU_TITLE_REGEX = new Regex("^(?:\\((\\d+)/(\\d+)\\) )?Pets$");

    public static final Regex CHOOSE_PET_TITLE_REGEX = new Regex("^(?:\\((\\d+)/(\\d+)\\) )?Choose Pet$");

    public final int gridIndexToSlot(int idx) {
        return 10 + idx / 7 * 9 + idx % 7;
    }

    public final ParsedPetName parsePetHeader(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        } else {
            MatchResult match = KotlinStringUtils.regexFind(PET_TITLE_REGEX, StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString());
            if (match == null) {
                return null;
            } else {
                MatchResult match2 = match;
                return new ParsedPetName(((CharSequence) match2.getGroupValues().get(1)).length() > 0, Integer.parseInt((String) match2.getGroupValues().get(2)), (String) match2.getGroupValues().get(3));
            }
        }
    }

    public final SkyBlockPet parsePetItem(ItemStack stack) {
        ParsedPetName parsedPetName = null;
        Object obj = null;
        if (!Objects.equals(SkyBlockItemUtils.resolveText(stack), "PET")) {
            return null;
        } else {
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
            if (compoundTag != null) {
                Optional text = compoundTag.getString("petInfo");
                if (text != null) {
                    String orNull = (String) OptionalsKt.getOrNull(text);
                    if (orNull != null) {
                        String str = orNull;
                        Object item;
                        try {
                            item = this;
                            item = KotlinResultUtils.of(JsonElementKt.getJsonObject(NebulaRuntime.getJSON().parseToJsonElement(str)));
                        } catch (Throwable throwable) {
                            item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                        }
                        JsonObject jsonObj = (JsonObject) (KotlinResultUtils.isFailure(item) ? null : item);
                        if (jsonObj == null) {
                            return null;
                        }
                        JsonObject jsonObj2 = jsonObj;
                        JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj2, "uniqueId");
                        if (jsonElem != null) {
                            JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                            if (jsonPrimitive != null) {
                                String contentOrNull = JsonElementKt.getContentOrNull(jsonPrimitive);
                                if (contentOrNull != null) {
                                    String text2 = contentOrNull;
                                    ParsedPetName parsedPetName2 = this.parsePetHeader(stack);
                                    if (parsedPetName2 == null) {
                                        return null;
                                    }
                                    String text3;
                                    String text4;
                                    int idx;
                                    label112: {
                                        parsedPetName = parsedPetName2;
                                        item = this.readPlainLoreLines(stack);
                                        text4 = parsedPetName.getName();
                                        idx = parsedPetName.getLevel();
                                        JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj2, "tier");
                                        if (jsonElem2 != null) {
                                            JsonPrimitive jsonPrimitive2 = JsonElementKt.getJsonPrimitive(jsonElem2);
                                            if (jsonPrimitive2 != null) {
                                                text3 = JsonElementKt.getContentOrNull(jsonPrimitive2);
                                                break label112;
                                            }
                                        }
                                        text3 = null;
                                    }
                                    if (text3 == null) {
                                        text3 = "";
                                    }
                                    String text5;
                                    label106: {
                                        text5 = (String) CollectionsKt.firstOrNull((List) item);
                                        if (text5 != null) {
                                            text5 = StringsKt.removeSuffix(text5, " Pet");
                                            if (text5 != null) {
                                                text5 = StringsKt.trim(text5).toString();
                                                break label106;
                                            }
                                        }
                                        text5 = null;
                                    }
                                    if (text5 == null) {
                                        text5 = "";
                                    }
                                    Iterable iterable = (Iterable) item;
                                    String text6 = text5;
                                    String text7 = text3;
                                    int index = idx;
                                    String text8 = text4;
                                    Iterator it = iterable.iterator();
                                    obj = null;
                                    while (it.hasNext()) {
                                            Object item2 = it.next();
                                            String text9 = (String) item2;
                                            if (!text9.startsWith("Held Item: ")) {
                                                continue;
                                            }
                                            obj = item2;
                                            break;
                                        }
                                    Object item3 = obj;
                                    String text10 = (String) item3 != null ? StringsKt.removePrefix((String) item3, "Held Item: ") : null;
                                    if (text10 == null) {
                                        text10 = "";
                                    }
                                    boolean flag;
                                    boolean matched;
                                    label92: {
                                        matched = parsedPetName.isFavorite();
                                        JsonElement jsonElem3 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj2, "active");
                                        if (jsonElem3 != null) {
                                            JsonPrimitive jsonPrimitive3 = JsonElementKt.getJsonPrimitive(jsonElem3);
                                            if (jsonPrimitive3 != null) {
                                                flag = Objects.equals(JsonElementKt.getBooleanOrNull(jsonPrimitive3), true);
                                                break label92;
                                            }
                                        }
                                        flag = false;
                                    }
                                    ItemStack stack2 = stack.copy();
                                    boolean matched2 = flag;
                                    boolean matched3 = matched;
                                    String text11 = text10;
                                    return new SkyBlockPet(text2, text8, index, text7, text6, text11, matched3, matched2, stack2);
                                }
                            }
                        }
                        return null;
                    }
                }
            }
            return null;
        }
    }

    public final boolean isPetActive(ItemStack stack) {
        SkyBlockPet skyBlockPet = this.parsePetItem(stack);
        if (!(skyBlockPet != null) || (!skyBlockPet.isActive())) {
            Iterable iterable = this.readPlainLoreLines(stack);
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String str = (String) obj;
                    if (str.startsWith("Click to despawn")) {
                        flag = true;
                        break;
                    }
                }
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    public final List readPlainLoreLines(ItemStack stack) {
        ItemLore itemLore = (ItemLore) stack.get(DataComponents.LORE);
        if (itemLore != null) {
            List list = itemLore.lines();
            if (list != null) {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    Component component = (Component) item;
                    list2.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString());
                }
                return (List) list2;
            }
        }
        return CollectionsKt.emptyList();
    }

    public final List extractColoredSpans(Component component) {
        ArrayList list = new ArrayList();
        component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return PetMenuParser.collectColoredTextRuns(list, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
        return list;
    }

    public final Integer extractPetNameColor(Component component) {
        Object obj = null;
        List list = this.extractColoredSpans(component);
        int idx = 0;
        Iterator it = list.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object item = it.next();
            Pair pair = (Pair) item;
            if (KotlinStringUtils.contains((CharSequence) pair.getFirst(), "[Lvl ", false)) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 < 0) {
            return null;
        } else if (!StringsKt.isBlank(KotlinStdlib.substringAfter((String) ((Pair) list.get(index2)).getFirst(), "]", null, 2))) {
            return (Integer) ((Pair) list.get(index2)).getSecond();
        } else {
            Iterable iterable = CollectionsKt.drop(list, index2 + 1);
            it = iterable.iterator();
            obj = null;
            while (it.hasNext()) {
                    Object item2 = it.next();
                    Pair pair2 = (Pair) item2;
                    if (StringsKt.isBlank((CharSequence) pair2.getFirst())) {
                        continue;
                    }
                    obj = item2;
                    break;
                }
            return (Pair) obj != null ? (Integer) ((Pair) obj).getSecond() : null;
        }
    }

    public final Integer extractItemPetColor(ItemStack stack) {
        return stack.isEmpty() ? null : this.extractPetNameColor(stack.getHoverName());
    }

    public final Pair parsePetsMenuPage(String str) {
        return this.parsePageTitle(PETS_MENU_TITLE_REGEX, str);
    }

    public final Pair parseChoosePetMenuPage(String str) {
        return this.parsePageTitle(CHOOSE_PET_TITLE_REGEX, str);
    }

    private Pair parsePageTitle(Regex regex, String str) {
        MatchResult match = KotlinStringUtils.regexFind(regex, NebulaRuntime.parseTextSecondary(str));
        if (match == null) {
            return null;
        } else {
            MatchResult match2 = match;
            Integer parsedInt = StringsKt.toIntOrNull((String) match2.getGroupValues().get(1));
            Integer intVal = parsedInt != null ? parsedInt : 1;
            Integer parsedInt2 = StringsKt.toIntOrNull((String) match2.getGroupValues().get(2));
            return TuplesKt.to(intVal, parsedInt2 != null ? parsedInt2 : 1);
        }
    }

    public final boolean hasFooterCloseButton(ChestMenu chestMenu) {
        return !chestMenu.getContainer().getItem(49).isEmpty();
    }

    public final boolean isLastSlotPopulated(ChestMenu chestMenu) {
        return !chestMenu.getContainer().getItem(chestMenu.getContainer().getContainerSize() - 1).isEmpty();
    }

    public final boolean isPetFilterMenu(ChestMenu chestMenu) {
        if (chestMenu.getRowCount() != 6) {
            return false;
        } else {
            Container container = chestMenu.getContainer();
            if (Objects.equals(NebulaRuntime.parseTextSecondary(container.getItem(50).getHoverName().getString()), "Clear Selection")) {
                return true;
            } else {
                Iterable iterable = RangesKt.until(0, 28);
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        int idx = ((IntIterator) it).nextInt();
                        ItemStack itemStack = container.getItem(INSTANCE.gridIndexToSlot(idx));
                        if (INSTANCE.parsePetHeader(itemStack) != null && !Objects.equals(SkyBlockItemUtils.resolveText(itemStack), "PET")) {
                            flag = true;
                            break;
                        }
                    }
                }
                return flag;
            }
        }
    }

    public final boolean isArrowItem(ItemStack stack) {
        return Objects.equals(stack.getItem(), Items.ARROW);
    }

    public final String readGoBackTarget(ChestMenu chestMenu) {
        ItemStack itemStack = chestMenu.getContainer().getItem(48);
        if (this.isArrowItem(itemStack) && Objects.equals(NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()), "Go Back")) {
            String str = (String) CollectionsKt.firstOrNull(this.readPlainLoreLines(itemStack));
            if (str == null) {
                str = "";
            }
            return str;
        } else {
            return null;
        }
    }

    public final List parsePetGrid(ChestMenu chestMenu) {
        ArrayList list = new ArrayList(28);
        for (int i = 0; i < 28; i++) {
            ItemStack itemStack = chestMenu.getContainer().getItem(this.gridIndexToSlot(i));
            if (!itemStack.isEmpty()) {
                SkyBlockPet skyBlockPet = this.parsePetItem(itemStack);
                if (skyBlockPet != null) {
                    SkyBlockPet skyBlockPet2 = skyBlockPet;
                    list.add(skyBlockPet2);
                }
            }
        }
        return list;
    }

    public final List parseExpShareSlots(ChestMenu chestMenu) {
        String str = null;
        String text = null;
        byte sizeDp = 3;
        ArrayList list = new ArrayList(sizeDp);
        for (int i = 0; i < sizeDp; i++) {
            List list2 = INSTANCE.readPlainLoreLines(chestMenu.getContainer().getItem(21 + i));
            Iterable iterable = list2;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text2 = (String) obj;
                    if (Objects.equals(text2, "ACTIVE")) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            Iterator it2 = list2.iterator();
            str = null;
            while (it2.hasNext()) {
                label59: {
                    String text3 = (String) it2.next();
                    MatchResult match = KotlinStringUtils.regexFind(new Regex("gaining ([\\d.]+%)"), text3);
                    if (match != null) {
                        List groups = match.getGroupValues();
                        if (groups != null) {
                            text = (String) groups.get(1);
                            break label59;
                        }
                    }
                    text = null;
                }
                String text4 = text;
                if (text4 != null) {
                    str = text4;
                    break;
                }
            }
            if (str == null) {
                str = "";
            }
            String text5 = str;
            list.add(new PetCacheStatus(matched, matched ? text5 : "", INSTANCE.parsePetItem(chestMenu.getContainer().getItem(30 + i))));
        }
        return list;
    }

    public static final Optional collectColoredTextRuns(ArrayList list, Style style, String str) {
        TextColor color = style.getColor();
        Integer intVal = color != null ? color.getValue() : null;
        StringBuilder sb = new StringBuilder();
        int idx = 0;
        while (idx < str.length()) {
            char ch = str.charAt(idx);
            if (ch == SECTION_SIGN && idx + 1 < str.length()) {
                if (sb.length() > 0) {
                    list.add(TuplesKt.to(sb.toString(), intVal));
                }
                StringsKt.clear(sb);
                ChatFormatting byCode = ChatFormatting.getByCode(str.charAt(idx + 1));
                if (byCode != null) {
                    color = TextColor.fromLegacyFormat(byCode);
                } else {
                    color = null;
                }
                TextColor textColor = color;
                if (textColor != null) {
                    intVal = textColor.getValue();
                } else if (byCode == ChatFormatting.RESET) {
                    color = style.getColor();
                    intVal = color != null ? color.getValue() : null;
                }
                idx += 2;
            } else {
                sb.append(ch);
                idx++;
            }
        }
        if (sb.length() > 0) {
            list.add(TuplesKt.to(sb.toString(), intVal));
        }
        return Optional.empty();
    }
}
