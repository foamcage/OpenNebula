package zip.nebula.client.feature.combat.healing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.combat.core.HotbarShield;
public final class HealingItemParser {

    public static final Regex VITALITY_COST_PATTERN = new Regex("Vitality Cost: ([\\d,]+)");

    public static final Regex HEAL_PATTERN = new Regex("Heal for ([\\d,]+)\u2764");

    public static final Regex MATCH_PATTERN = new Regex("Heal ([\\d,]+)\u2764 per second for (\\d+)s");

    public static final boolean matchesItemStack(ItemStack stack) {
        Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String str = (String) obj;
                if (NebulaRuntime.parseTextSecondary(str).contains("Ability: Wither Impact")) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final HotbarShield resolveEntry() {
        Iterator it = (new IntRange(0, 8)).iterator();
        HotbarShield hotbarShield;
        while (true) {
            if (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
                if (matchesItemStack(itemStack)) {
                    Integer intVal = SkyBlockItemUtils.applyWithDefaults(itemStack, false, 1, null);
                    hotbarShield = new HotbarShield(idx, intVal != null ? intVal : 0);
                } else {
                    hotbarShield = null;
                }
                HotbarShield hotbarShield2 = hotbarShield;
                if (hotbarShield2 == null) {
                    continue;
                }
                hotbarShield = hotbarShield2;
                break;
            }
            hotbarShield = null;
            break;
        }
        return hotbarShield;
    }

    public static final List resolveItems() {
        Iterable intRange = new IntRange(0, 8);
        Collection list = new ArrayList();
        Iterator it = intRange.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
            HealingItemType healingItemType = HealingItemType.Companion.computeHealingItemType(SkyBlockItemUtils.resolveText(itemStack));
            HotbarHeal hotbarHeal;
            if (healingItemType == null) {
                hotbarHeal = null;
            } else {
                HealingItemType healingItemType2 = healingItemType;
                Iterable iterable = SkyBlockItemUtils.resolveItems(itemStack);
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    String str = (String) item;
                    list2.add(NebulaRuntime.parseTextSecondary(str));
                }
                List list3 = (List) list2;
                Integer intVal = findCount(list3, VITALITY_COST_PATTERN);
                hotbarHeal = new HotbarHeal(idx, healingItemType2, intVal != null ? intVal : healingItemType2.getCountSecondary(), resolveCount(healingItemType2, list3));
            }
            if (hotbarHeal != null) {
                HotbarHeal hotbarHeal2 = hotbarHeal;
                list.add(hotbarHeal2);
            }
        }
        return (List) list;
    }

    private static final int resolveCount(HealingItemType healingItemType, List list) {
        MatchResult match = null;
        int idx;
        if (healingItemType.getCountPrimary() == 0) {
            Integer intVal = findCount(list, HEAL_PATTERN);
            idx = intVal != null ? intVal : healingItemType.getCount();
        } else {
            Iterator it = list.iterator();
            match = null;
            while (it.hasNext()) {
                String str = (String) it.next();
                MatchResult match2 = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
                if (match2 != null) {
                    match = match2;
                    break;
                }
            }
            MatchResult match3 = match;
            if (match3 != null) {
                idx = Integer.parseInt(((String) match3.getGroupValues().get(1)).replace(",", "")) * Integer.parseInt((String) match3.getGroupValues().get(2));
            } else {
                idx = healingItemType.getCount() * healingItemType.getCountPrimary();
            }
        }
        return idx;
    }

    private static final Integer findCount(List list, Regex regex) {
        Iterator it = list.iterator();
        MatchResult match;
        match = null;
        while (it.hasNext()) {
                String str = (String) it.next();
                MatchResult match2 = KotlinStringUtils.regexFind(regex, str);
                if (match2 == null) {
                    continue;
                }
                match = match2;
                break;
            }
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String text = (String) groups.get(1);
                if (text != null) {
                    String text2 = text.replace(",", "");
                    if (text2 != null) {
                        return StringsKt.toIntOrNull(text2);
                    }
                }
            }
        }
        return null;
    }
}
