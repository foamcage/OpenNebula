package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
public final class ItemCategoryClassifier {

    public static final ItemCategoryClassifier INSTANCE = new ItemCategoryClassifier();

    public static final List items;

    public static final List itemsPrimary;

    public static final Comparator comparator;

    public static final Comparator comparatorPrimary = (stack, stack2) -> ItemCategoryClassifier.resolveCountForItemStack((ItemStack) stack, (ItemStack) stack2);

    public final Comparator getComparatorPrimary() {
        return comparatorPrimary;
    }

    private ItemCategoryClassifier.LabelHolder computeLabelHolder(ItemStack stack) {
        String str = this.resolveLabelForItemStack(stack);
        String text = SkyBlockItemUtils.resolveText(stack);
        int idx;
        if (str.length() == 0) {
            idx = itemsPrimary.size() + 1;
        } else {
            Integer intVal = itemsPrimary.indexOf(str);
            int index = intVal.intValue();
            idx = (index >= 0 ? intVal : null) != null ? index >= 0 ? intVal : null : itemsPrimary.size();
        }
        int index2 = idx;
        String trimmed = StringsKt.removePrefix(text, "ENCHANTED_");
        int index3 = trimmed.length() < text.length() ? 1 : 0;
        if (index3 == 1 && trimmed.endsWith("_BLOCK")) {
            trimmed = StringsKt.removeSuffix(trimmed, "_BLOCK");
            index3 = 2;
        }
        return new ItemCategoryClassifier.LabelHolder(index2, str, trimmed, index3, PresetItemMatcher.COMPANION.extractCleanName(stack), text, SkyBlockItemUtils.resolveTextSecondary(stack));
    }

    private String resolveLabelForItemStack(ItemStack stack) {
        Object obj = null;
        boolean flag = false;
        boolean matched = false;
        ItemLore itemLore = (ItemLore) stack.get(DataComponents.LORE);
        if (itemLore != null) {
            List list = itemLore.lines();
            if (list != null) {
                List list2 = list;
                ListIterator listIterator = list2.listIterator(list2.size());
                label103: {
                    while (listIterator.hasPrevious()) {
                        Object item2 = listIterator.previous();
                        Component component = (Component) item2;
                        if (!StringsKt.isBlank(component.getString())) {
                            obj = item2;
                            break label103;
                        }
                    }
                    obj = null;
                }
                Component component2 = (Component) obj;
                if ((Component) obj != null) {
                    String text = component2.getString();
                    if (text != null) {
                        String str = NebulaRuntime.parseTextSecondary(text);
                        if (str != null) {
                            String text2 = str;
                            CharSequence text3 = text2;
                            char[] chs = new char[] { ' ' };
                            Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(text3, chs, false, 0, 6, null);
                            Collection list3 = new ArrayList();
                            for (Object item : iterable) {
                                label87: {
                                    String text4 = (String) item;
                                    if (text4.length() > 0) {
                                        CharSequence text5 = text4;
                                        int idx = 0;
                                        flag = true;
                                        for (; idx < text5.length(); idx++) {
                                            char ch = text5.charAt(idx);
                                            if (!Character.isUpperCase(ch)) {
                                                flag = false;
                                                break;
                                            }
                                            }
                                        if (flag) {
                                            matched = true;
                                            break label87;
                                        }
                                    }
                                    matched = false;
                                }
                                if (matched) {
                                    list3.add(item);
                                }
                            }
                            List list4 = CollectionsKt.toMutableList((List) list3);
                            while (!list4.isEmpty() && items.contains(CollectionsKt.first(list4))) {
                                list4.remove(0);
                            }
                            if (Objects.equals(CollectionsKt.firstOrNull(list4), "DUNGEON")) {
                                list4.remove(0);
                            }
                            return KotlinStringUtils.joinToString(list4, " ");
                        }
                    }
                }
            }
        }
        return "";
    }

    public static final Comparable computeComparable(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getCount();
    }

    public static final Comparable computeComparablePrimary(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getLabel();
    }

    public static final Comparable computeComparableSecondary(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getLabelPrimary();
    }

    public static final Comparable computeComparableFallback(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getCountPrimary();
    }

    public static final Comparable computeComparableExtra(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getLabelSecondary();
    }

    public static final Comparable computeComparableAux(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getLabelFallback();
    }

    public static final Comparable computeComparableNext(ItemCategoryClassifier.LabelHolder labelHolder) {
        return labelHolder.getLabelExtra();
    }

    public static final int resolveCountForItemStack(ItemStack stack, ItemStack stack2) {
        return comparator.compare(INSTANCE.computeLabelHolder(stack), INSTANCE.computeLabelHolder(stack2));
    }

    static {
        String[] strs = new String[] { "COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC", "DIVINE", "SPECIAL", "VERY", "ULTIMATE", "ADMIN" };
        items = CollectionsKt.listOf(strs);
        strs = new String[] { "SWORD", "LONGSWORD", "BOW", "WAND", "DEPLOYABLE", "FISHING WEAPON", "FISHING ROD", "PICKAXE", "DRILL", "GAUNTLET", "AXE", "HOE", "SHOVEL", "SHEARS", "HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS", "NECKLACE", "CLOAK", "BELT", "GLOVES", "BRACELET", "ACCESSORY", "HATCESSORY", "POWER STONE", "REFORGE STONE", "PET ITEM", "COSMETIC" };
        itemsPrimary = CollectionsKt.listOf(strs);
        Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparable((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparablePrimary((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparableSecondary((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparableFallback((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparableExtra((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparableAux((ItemCategoryClassifier.LabelHolder) labelHolder)), ((kotlin.jvm.functions.Function1) labelHolder -> ItemCategoryClassifier.computeComparableNext((ItemCategoryClassifier.LabelHolder) labelHolder)) };
        comparator = ComparisonsKt.compareBy(callbacks);
    }

    public static final class LabelHolder {

        public final int count;

        public final String label;

        public final String labelPrimary;

        public final int countPrimary;

        public final String labelSecondary;

        public final String labelFallback;

        public final String labelExtra;

        public LabelHolder(int count2, String label2, String labelPrimary2, int countPrimary2, String labelSecondary2, String labelFallback2, String labelExtra2) {
            this.count = count2;
            this.label = label2;
            this.labelPrimary = labelPrimary2;
            this.countPrimary = countPrimary2;
            this.labelSecondary = labelSecondary2;
            this.labelFallback = labelFallback2;
            this.labelExtra = labelExtra2;
        }

        public final int getCount() {
            return this.count;
        }

        public final String getLabel() {
            return this.label;
        }

        public final String getLabelPrimary() {
            return this.labelPrimary;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final String getLabelSecondary() {
            return this.labelSecondary;
        }

        public final String getLabelFallback() {
            return this.labelFallback;
        }

        public final String getLabelExtra() {
            return this.labelExtra;
        }
    }
}
