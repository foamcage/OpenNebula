package zip.nebula.client.feature.farming.visitor;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
public final class VisitorRewardModel {

    public final String name;

    public final VisitorRarityTier hypixelId;

    public Map price;

    public Map amount;

    public double distance;

    public Map lookupMap;

    public boolean enabled;

    public LivingEntity entity;

    public VisitorOfferState nEWItemEnum;


    public VisitorRewardModel(String name2, VisitorRarityTier hypixelId2) {
        this.name = name2;
        this.hypixelId = hypixelId2;
        this.price = new LinkedHashMap();
        this.amount = new LinkedHashMap();
        this.distance = Double.NaN;
        this.lookupMap = MapsKt.emptyMap();
        this.nEWItemEnum = VisitorOfferState.NEW;
    }

    public final String getName() {
        return this.name;
    }

    public final VisitorRarityTier getHypixelId() {
        return this.hypixelId;
    }

    public final Map getPrice() {
        return this.price;
    }

    public final void setPrice(Map price2) {
        this.price = price2;
    }

    public final Map getAmount() {
        return this.amount;
    }

    public final void setAmount(Map amount2) {
        this.amount = amount2;
    }

    public final double getDistance() {
        return this.distance;
    }

    public final void setDistance(double distance2) {
        this.distance = distance2;
    }

    public final Map getLookupMap() {
        return this.lookupMap;
    }

    public final void setLookupMap(Map lookupMap2) {
        this.lookupMap = lookupMap2;
    }

    public final void setEnabled(boolean enabled2) {
        this.enabled = enabled2;
    }

    public final LivingEntity getEntity() {
        return this.entity;
    }

    public final void setEntity(LivingEntity entity2) {
        this.entity = entity2;
    }

    public final VisitorOfferState getNEWItemEnum() {
        return this.nEWItemEnum;
    }

    public final void setNEWItemEnum(VisitorOfferState nEWItemEnum2) {
        this.nEWItemEnum = nEWItemEnum2;
    }

    public final Map getLookupMapAlt() {
        Map amount2 = this.amount;
        LinkedHashMap map = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(amount2.entrySet()))) {
            String key = (String) entry.getKey();
            if (!VisitorRewardModel.VisitorCurrencyReward.getItemSet().contains(key) && !key.endsWith("XP") && !key.endsWith("Experience")) {
                map.put(entry.getKey(), entry.getValue());
            }
        }
        return map;
    }

    public final double getDistanceAlt() {
        double value;
        if (this.price.isEmpty()) {
            value = 0.0;
        } else {
            Iterable values = this.price.values();
            double value2 = 0.0;
            for (Object item : values) {
                VisitorRewardModel.Item item2 = (VisitorRewardModel.Item) item;
                double value3 = item2.getPrice() * (double) item2.getAmount();
                value2 += value3;
            }
            value = NebulaRuntime.computeDistance(value2, 2);
        }
        return value;
    }

    public final boolean isReady() {
        if (this.enabled) {
            if (this.nEWItemEnum == VisitorOfferState.NEW) {
                this.nEWItemEnum = VisitorOfferState.HAS_ITEMS;
            }
            return true;
        } else {
            Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
            Map map = new LinkedHashMap();
            int idx = 0;
            for (Object item : itemsFallback) {
                ItemStack stack = (ItemStack) item;
                String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
                Object obj = map.get(str);
                Object item4;
                if (obj == null) {
                    List list = new ArrayList();
                    map.put(str, list);
                    item4 = list;
                } else {
                    item4 = obj;
                }
                List list2 = (List) item4;
                list2.add(item);
            }
            Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
            idx = 0;
            Iterable entries = map.entrySet();
            Map map3 = map2;
            for (Object item2 : entries) {
                Entry entry = (Entry) item2;
                Object key = entry.getKey();
                Entry entry2 = (Entry) item2;
                Object item5 = key;
                Iterable value = (Iterable) entry2.getValue();
                int index = 0;
                for (Object item3 : value) {
                    ItemStack stack2 = (ItemStack) item3;
                    int count = stack2.getCount();
                    index += count;
                }
                Integer intVal = index;
                map3.put(item5, intVal);
            }
            Map map4 = map3;
            for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(this.price.entrySet()))) {
                String key2 = (String) entry3.getKey();
                VisitorRewardModel.Item value2 = (VisitorRewardModel.Item) entry3.getValue();
                Integer intVal2 = (Integer) map4.get(key2);
                idx = intVal2 != null ? intVal2 : 0;
                if (idx < value2.getAmount()) {
                    return false;
                }
            }
            return !map4.isEmpty();
        }
    }

    public final VisitorRewardModel.Item getItem() {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        Map map = new LinkedHashMap();
        int idx = 0;
        for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack) item;
            String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            Object obj = map.get(str);
            Object item4;
            if (obj == null) {
                List list = new ArrayList();
                map.put(str, list);
                item4 = list;
            } else {
                item4 = obj;
            }
            List list2 = (List) item4;
            list2.add(item);
        }
        Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
        idx = 0;
        Iterable entries = map.entrySet();
        Map map3 = map2;
        for (Object item2 : entries) {
            Entry entry = (Entry) item2;
            Object key = entry.getKey();
            Entry entry2 = (Entry) item2;
            Object item5 = key;
            Iterable value = (Iterable) entry2.getValue();
            int index = 0;
            for (Object item3 : value) {
                ItemStack stack2 = (ItemStack) item3;
                int count = stack2.getCount();
                index += count;
            }
            Integer intVal = index;
            map3.put(item5, intVal);
        }
        Map map4 = map3;
        for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(this.price.entrySet()))) {
            String key2 = (String) entry3.getKey();
            VisitorRewardModel.Item value2 = (VisitorRewardModel.Item) entry3.getValue();
            Integer intVal2 = (Integer) map4.get(key2);
            idx = intVal2 != null ? intVal2 : 0;
            if (idx < value2.getAmount()) {
                return VisitorRewardModel.Item.copyWithDefaults(value2, null, null, 0.0, value2.getAmount() - idx, 7, null);
            }
        }
        return null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return ((other instanceof VisitorRewardModel)) && (Objects.equals(this.name, ((VisitorRewardModel) other).name));
        }
    }

    @Override
    public int hashCode() {
        int idx = Boolean.hashCode(this.enabled);
        idx = 31 * idx + this.name.hashCode();
        idx = 31 * idx + this.hypixelId.hashCode();
        idx = 31 * idx + this.price.hashCode();
        return 31 * idx + this.amount.hashCode();
    }

    public static final class Item {

        public final String name;

        public String hypixelId;

        public double price;

        public int amount;


        public Item(String name2, String hypixelId2, double price2, int amount2) {
            this.name = name2;
            this.hypixelId = hypixelId2;
            this.price = price2;
            this.amount = amount2;
        }

        public final String getName() {
            return this.name;
        }

        public final void setHypixelId(String hypixelId2) {
            this.hypixelId = hypixelId2;
        }

        public final double getPrice() {
            return this.price;
        }

        public final void setPrice(double price2) {
            this.price = price2;
        }

        public final int getAmount() {
            return this.amount;
        }

        public final VisitorRewardModel.Item resolveItemForLabel(String str, String str2, double doubleVal, int idx) {
            return new VisitorRewardModel.Item(str, str2, doubleVal, idx);
        }

        public static VisitorRewardModel.Item copyWithDefaults(VisitorRewardModel.Item item, String str, String str2, double doubleVal, int idx, int index, Object obj) {
            if ((index & 1) != 0) {
                str = item.name;
            }
            if ((index & 2) != 0) {
                str2 = item.hypixelId;
            }
            if ((index & 4) != 0) {
                doubleVal = item.price;
            }
            if ((index & 8) != 0) {
                idx = item.amount;
            }
            return item.resolveItemForLabel(str, str2, doubleVal, idx);
        }

        @Override
        public String toString() {
            int amount2 = this.amount;
            double price2 = this.price;
            String hypixelId2 = this.hypixelId;
            String name2 = this.name;
            return "Item(name=" + name2 + ", hypixelId=" + hypixelId2 + ", price=" + price2 + ", amount=" + amount2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + this.hypixelId.hashCode();
            idx = idx * 31 + Double.hashCode(this.price);
            return idx * 31 + Integer.hashCode(this.amount);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof VisitorRewardModel.Item)) {
                return false;
            } else {
                VisitorRewardModel.Item item = (VisitorRewardModel.Item) other;
                if (!Objects.equals(this.name, item.name)) {
                    return false;
                } else if (!Objects.equals(this.hypixelId, item.hypixelId)) {
                    return false;
                } else {
                    return !(Double.compare(this.price, item.price) != 0) && (this.amount == item.amount);
                }
            }
        }
    }

   public final static class VisitorCurrencyReward {
      public static final Set itemSet;

      public static final Set getItemSet() {
         return itemSet;
      }

      static {
         String[] strs = new String[]{"Coins", "Copper", "Bits"};
         itemSet = SetsKt.setOf(strs);
      }
   }
}
