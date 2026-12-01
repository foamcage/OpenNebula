package zip.nebula.client.feature.inventoryqol.wardrobe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.presets.ui.AbstractPresetOverlayFeature;
public final class WardrobeFeature extends AbstractPresetOverlayFeature {

    public static final WardrobeFeature INSTANCE = new WardrobeFeature();

    public static final Set itemSet;

    public static final List items;

    public static final List itemsPrimary;

    @Override
    public String formatPresetSlotTitle(WardrobeSlot wardrobeSlot) {
        Iterable armorItems = wardrobeSlot.getArmorItems();
        Collection list = new ArrayList();
        for (Object item : armorItems) {
            ItemStack stack = (ItemStack) item;
            if (!stack.isEmpty()) {
                list.add(item);
            }
        }
        armorItems = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(armorItems, 10));
        for (Object item2 : armorItems) {
            ItemStack stack2 = (ItemStack) item2;
            list.add(this.resolveItemsForItemStack(stack2));
        }
        List list2 = (List) list;
        if (list2.isEmpty()) {
            return "Slot " + wardrobeSlot.getSlotNumber();
        } else if (list2.size() == 1) {
            armorItems = (Iterable) list2.get(0);
            list = new ArrayList();
            for (Object item3 : armorItems) {
                String str = (String) item3;
                if (!itemSet.contains(str.toLowerCase(Locale.ROOT))) {
                    list.add(item3);
                }
            }
            CharSequence formatted = KotlinStringUtils.joinToString((List) list, " ");
            Object obj;
            if (formatted.length() == 0) {
                obj = "Slot " + wardrobeSlot.getSlotNumber();
            } else {
                obj = formatted;
            }
            return (String) obj;
        } else {
            Iterable iterable = list2;
            Collection list3 = new ArrayList();
            for (Object item4 : iterable) {
                List list4 = (List) item4;
                Iterable iterable2 = list4;
                Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item5 : iterable2) {
                    String text = (String) item5;
                    list5.add(text.toLowerCase(Locale.ROOT));
                }
                Iterable iterable3 = CollectionsKt.distinct((List) list5);
                CollectionsKt.addAll(list3, iterable3);
            }
            Iterable iterable4 = (List) list3;
            Map map = GroupingKt.eachCount(new WardrobeFeature.IterableHolder(iterable4));
            Iterable iterable5 = CollectionsKt.flatten(list2);
            Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));
            for (Object item6 : iterable5) {
                String text2 = (String) item6;
                list6.add(StringsKt.removeSuffix(text2, "'s"));
            }
            Iterable iterable6 = (List) list6;
            HashSet set = new HashSet();
            ArrayList list7 = new ArrayList();
            for (Object item7 : iterable6) {
                String text3 = (String) item7;
                text3 = text3.toLowerCase(Locale.ROOT);
                if (set.add(text3)) {
                    list7.add(item7);
                }
            }
            Iterable iterable7 = list7;
            Collection list8 = new ArrayList();
            for (Object item8 : iterable7) {
                int idx;
                label121: {
                    String text4 = (String) item8;
                    String text5 = text4.toLowerCase(Locale.ROOT);
                    if (!itemSet.contains(text5) && !Objects.equals(text5, "of") && !Objects.equals(text5, "the")) {
                        Integer intVal = (Integer) map.get(text5);
                        if (intVal != null) {
                            idx = intVal;
                        } else {
                            intVal = (Integer) map.get(text5 + "'s");
                            idx = intVal != null ? intVal : 0;
                        }
                        if (idx * 2 >= list2.size()) {
                            idx = 1;
                            break label121;
                        }
                    }
                    idx = 0;
                }
                if (((idx) != 0)) {
                    list8.add(item8);
                }
            }
            List list9 = (List) list8;
            CharSequence formatted2 = KotlinStringUtils.joinToString(list9, " ");
            Object item9;
            if (formatted2.length() == 0) {
                item9 = "Slot " + wardrobeSlot.getSlotNumber();
            } else {
                item9 = formatted2;
            }
            return (String) item9;
        }
    }

    @Override
    public boolean isPresetSwapRunning() {
        return WardrobeSwapperTask.INSTANCE.isRunning();
    }

    @Override
    public boolean canOpenPresetOverlay() {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Iterable values = this.getCachedPages().getSnapshotStateMap().values();
            Iterator it = values.iterator();
            player = null;
            while (it.hasNext()) {
                    Object obj = it.next();
                    WardrobeSlot wardrobeSlot = (WardrobeSlot) obj;
                    if (wardrobeSlot.getStatus() != WardrobeSlotStatus.EQUIPPED) {
                        continue;
                    }
                    player = obj;
                    break;
                }
            Object wardrobeSlot2 = (player);
            if ((WardrobeSlot)(player) == null) {
                return false;
            } else {
                WardrobeSlot wardrobeSlot3 = ((WardrobeSlot) wardrobeSlot2);
                if (!wardrobeSlot3.hasAnyArmor()) {
                    return false;
                } else {
                    Iterable indices = CollectionsKt.getIndices(wardrobeSlot3.getArmorItems());
                    boolean flag;
                    if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
                        flag = false;
                    } else {
                        Iterator it2 = indices.iterator();
                        while (it2.hasNext()) {
                            int idx = ((IntIterator) it2).nextInt();
                            if (!new AbstractPresetOverlayFeature.LabelHolder((ItemStack) wardrobeSlot3.getArmorItems().get(idx)).canHandleLabelHolder(new AbstractPresetOverlayFeature.LabelHolder(player2.getItemBySlot((EquipmentSlot) items.get(idx))))) {
                                return true;
                            }
                        }
                        flag = false;
                    }
                    return flag;
                }
            }
        }
    }

    @Override
    public Identifier getSlotPlaceholderIcon(int idx) {
        return (Identifier) itemsPrimary.get(idx);
    }

    public WardrobeFeature() {
        super(ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Wardrobe", null, 2, null), "Armor Sets", "Wardrobe", "wardrobe", "armor", "wardrobe", true);
    }

    static {
        String[] strs = new String[] { "helmet", "chestplate", "leggings", "boots" };
        itemSet = SetsKt.setOf(strs);
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        items = CollectionsKt.listOf(equipmentSlots);
        Identifier[] identifiers = new Identifier[] { InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS };
        itemsPrimary = CollectionsKt.listOf(identifiers);
    }

    private List resolveItemsForItemStack(ItemStack stack) {
        boolean flag = false;
        Object str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        char[] chs = new char[] { ' ' };
        Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(((CharSequence) str), chs, false, 0, 6, null);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            String text2 = (String) item;
            CharSequence text3 = text2;
            int idx = 0;
            int index = text3.length() - 1;
            boolean matched = false;
            while (idx <= index) {
                int index2 = !matched ? idx : index;
                char ch = text3.charAt(index2);
                boolean matched2 = !Character.isLetter(ch) && ch != '\'';
                if (!matched) {
                    if (!matched2) {
                        matched = true;
                    } else {
                        idx++;
                    }
                } else {
                    if (!matched2) {
                        break;
                    }
                    index--;
                }
            }
            list.add(text3.subSequence(idx, index + 1).toString());
        }
        Iterable iterable2 = (List) list;
        list = new ArrayList();
        for (Object item2 : iterable2) {
            String text4 = (String) item2;
            CharSequence text5 = text4;
            int index3 = 0;
            flag = false;
            for (; index3 < text5.length(); index3++) {
                char ch2 = text5.charAt(index3);
                if (Character.isLetter(ch2)) {
                    flag = true;
                    break;
                }
                }
            if (flag) {
                list.add(item2);
            }
        }
        List list2 = CollectionsKt.toMutableList((List) list);
        if (Objects.equals(CollectionsKt.firstOrNull(list2), "Shiny")) {
            list2.remove(0);
        }
        label85: {
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
            if (compoundTag != null) {
                Optional text = compoundTag.getString("modifier");
                if (text != null) {
                    String orNull = (String) OptionalsKt.getOrNull(text);
                    if (orNull != null) {
                        str = KotlinStdlib.replaceChar(orNull, '_', ' ', false, 4);
                        break label85;
                    }
                }
            }
            str = null;
        }
        Object text6 = ((str));
        if (text6 != null) {
            String text7 = (String) CollectionsKt.firstOrNull(list2);
            if ((text7 != null) && (StringsKt.equals(text7, ((String) text6), true))) {
                list2.remove(0);
            }
        }
        return list2;
    }

    @Override
    public Boolean canEquipPresetEntry(AbstractPresetOverlayFeature.ItemsHolder itemsHolder2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            Iterable items2 = itemsHolder2.getItems();
            boolean flag;
            if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                flag = true;
            } else {
                Iterator it = items2.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    AbstractPresetOverlayFeature.LabelHolder labelHolder = (AbstractPresetOverlayFeature.LabelHolder) obj;
                    if (!labelHolder.isReady()) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                return null;
            } else {
                Iterable iterable = items;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    EquipmentSlot equipmentSlot = (EquipmentSlot) item;
                    list.add(new AbstractPresetOverlayFeature.LabelHolder(player2.getItemBySlot(equipmentSlot)));
                }
                List list2 = (List) list;
                Boolean boolVal;
                if (itemsHolder2.isEnabled()) {
                    Iterable indices = CollectionsKt.getIndices(itemsHolder2.getItems());
                    boolean matched;
                    if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
                        matched = true;
                    } else {
                        Iterator it2 = indices.iterator();
                        matched = true;
                        while (it2.hasNext()) {
                            int idx = ((IntIterator) it2).nextInt();
                            if (!((AbstractPresetOverlayFeature.LabelHolder) itemsHolder2.getItems().get(idx)).isReady() && ((AbstractPresetOverlayFeature.LabelHolder) itemsHolder2.getItems().get(idx)).canHandleLabelHolder((AbstractPresetOverlayFeature.LabelHolder) list2.get(idx))) {
                                matched = false;
                                break;
                            }
                        }
                    }
                    boolVal = matched;
                } else {
                    Iterable indices2 = CollectionsKt.getIndices(itemsHolder2.getItems());
                    boolean matched2;
                    if (indices2 instanceof Collection && ((Collection) indices2).isEmpty()) {
                        matched2 = true;
                    } else {
                        Iterator it3 = indices2.iterator();
                        matched2 = true;
                        while (it3.hasNext()) {
                            int index = ((IntIterator) it3).nextInt();
                            if (!((AbstractPresetOverlayFeature.LabelHolder) itemsHolder2.getItems().get(index)).canHandleLabelHolder((AbstractPresetOverlayFeature.LabelHolder) list2.get(index))) {
                                matched2 = false;
                                break;
                            }
                        }
                    }
                    boolVal = matched2;
                }
                return boolVal;
            }
        }
    }

    public static final class IterableHolder implements Grouping {

        public final Iterable iterable;

        public IterableHolder(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            String str = (String) obj;
            return str;
        }
    }
}
