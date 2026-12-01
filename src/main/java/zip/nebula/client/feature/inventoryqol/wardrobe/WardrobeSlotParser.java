package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import net.minecraft.world.item.Items;
import zip.nebula.client.feature.inventoryqol.presets.WardrobePageSnapshot;
public final class WardrobeSlotParser {

    public static final WardrobeSlotParser INSTANCE = new WardrobeSlotParser();

    public static final Regex MATCH_PATTERN = new Regex("^Slot (\\d+): (Equipped|Ready|Empty|Locked)$");

    public final WardrobePageSnapshot computeWardrobePageSnapshot(ChestMenu chestMenu, int idx, int index) {
        Object obj = null;
        if (chestMenu.getRowCount() != 6) {
            return null;
        } else {
            Container container = chestMenu.getContainer();
            ArrayList list = new ArrayList(9);
            for (int i = 0; i < 9; i++) {
                MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, StringsKt.trim(NebulaRuntime.parseTextSecondary(container.getItem(36 + i).getHoverName().getString())).toString());
                if (match == null) {
                    return null;
                }
                MatchResult match2 = match;
                WardrobeSlotStatus wardrobeSlotStatus = WardrobeSlotStatus.valueOf(((String) match2.getGroupValues().get(2)).toUpperCase(Locale.ROOT));
                byte sizeDp = 4;
                ArrayList list2 = new ArrayList(sizeDp);
                for (int j = 0; j < sizeDp; j++) {
                    label46: {
                        ItemStack itemStack = container.getItem(j * 9 + i);
                        ItemStack stack = SkyBlockItemUtils.resolveText(itemStack).length() > 0 ? itemStack : null;
                        if (stack != null) {
                            obj = stack.copy();
                            if (obj != null) {
                                break label46;
                            }
                        }
                        obj = ItemStack.EMPTY;
                    }
                    list2.add(obj);
                }
                List list3 = list2;
                list.add(new WardrobeSlot(Integer.parseInt((String) match2.getGroupValues().get(1)), wardrobeSlotStatus, list3));
            }
            return new WardrobePageSnapshot(idx, index, list);
        }
    }

    public final boolean canHandleChestMenu(ChestMenu chestMenu) {
        return !chestMenu.getContainer().getItem(49).isEmpty();
    }

    public final boolean canHandleChestMenuPrimary(ChestMenu chestMenu) {
        if (chestMenu.getRowCount() != 6) {
            return false;
        } else {
            Container container = chestMenu.getContainer();
            if (Objects.equals(NebulaRuntime.parseTextSecondary(container.getItem(50).getHoverName().getString()), "Clear Selection")) {
                return true;
            } else {
                Iterable iterable = RangesKt.until(0, 9);
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        int idx = ((IntIterator) it).nextInt();
                        if ((StringsKt.trim(NebulaRuntime.parseTextSecondary(container.getItem(36 + idx).getHoverName().getString())).toString()).endsWith(": Selected")) {
                            flag = true;
                            break;
                        }
                    }
                }
                return flag;
            }
        }
    }

    public final boolean canHandleItemStack(ItemStack stack) {
        return Objects.equals(stack.getItem(), Items.ARROW);
    }

    public final String resolveLabelForChestMenu(ChestMenu chestMenu) {
        ItemStack itemStack = chestMenu.getContainer().getItem(48);
        if (this.canHandleItemStack(itemStack) && Objects.equals(NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()), "Go Back")) {
            String str;
            label36: {
                ItemLore itemLore = (ItemLore) itemStack.get(DataComponents.LORE);
                if (itemLore != null) {
                    List list = itemLore.lines();
                    if (list != null) {
                        Component component = (Component) CollectionsKt.firstOrNull(list);
                        if (component != null) {
                            str = component.getString();
                            if (str != null) {
                                str = NebulaRuntime.parseTextSecondary(str);
                                if (str != null) {
                                    str = StringsKt.trim(str).toString();
                                    break label36;
                                }
                            }
                        }
                    }
                }
                str = null;
            }
            if (str == null) {
                str = "";
            }
            return str;
        } else {
            return null;
        }
    }
}
