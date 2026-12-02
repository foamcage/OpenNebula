package zip.nebula.client.feature.combat.healing;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import zip.nebula.client.feature.slayer.core.HotbarHeal;

public final class AutoHealDecisionEngine {

    public static final AutoHealDecisionEngine INSTANCE = new AutoHealDecisionEngine();

    public final List resolveItems(HealState healState, HealingPolicy healingPolicy) {
        List list = new ArrayList();
        HealState healState2 = healState;
        while (healState2 != null) {
            HealDecision healDecision = this.resolveFullHealth(healState2, healingPolicy);
            HotbarHeal heal = healDecision.getHeal();
            if (heal == null) {
                break;
            }
            HotbarHeal hotbarHeal = heal;
            list.add(healDecision);
            healState2 = healState2.applyHealAction(hotbarHeal);
        }
        return list;
    }

    public final HealDecision resolveFullHealth(HealState healState, HealingPolicy healingPolicy) {
        Object hotbarHeal = null;
        if (healState.getHealth() >= 1.0) {
            return this.createText("full health");
        } else if (healState.getHeals().isEmpty()) {
            return this.createText("no heal items in the hotbar");
        } else {
            Integer maxHealth = healState.getMaxHealth();
            int idx = maxHealth.intValue();
            Object intVal = idx > 0 ? maxHealth : null;
            Double value;
            if ((idx > 0 ? maxHealth : null) != null) {
                idx = KotlinReflectBridge.unboxInt(intVal);
                value = (1.0 - healState.getHealth()) * (double) idx;
            } else {
                value = null;
            }
            Double value2 = value;
            if (healState.getHealth() < healingPolicy.getEmergencyBelow()) {
                Iterable heals = healState.getHeals();
                Collection list = new ArrayList();
                for (Object item : heals) {
                    HotbarHeal hotbarHeal2 = (HotbarHeal) item;
                    if (hotbarHeal2.isInstant() && INSTANCE.isCount(hotbarHeal2.getCost(), healState.getVitality(), 0)) {
                        list.add(item);
                    }
                }
                label236: {
                    List list2 = (List) list;
                    if (value2 != null) {
                        double value3 = value2.doubleValue();
                        Iterable iterable = list2;
                        Collection list3 = new ArrayList();
                        int index = 0;
                        for (Object item2 : iterable) {
                            HotbarHeal hotbarHeal3 = (HotbarHeal) item2;
                            if ((double) hotbarHeal3.getTotal() >= value3) {
                                list3.add(item2);
                            }
                        }
                        iterable = (List) list3;
                        Iterator it = iterable.iterator();
                        if (!it.hasNext()) {
                            intVal = null;
                        } else {
                            Object obj = it.next();
                            if (!it.hasNext()) {
                                intVal = obj;
                            } else {
                                HotbarHeal hotbarHeal4 = (HotbarHeal) obj;
                                index = hotbarHeal4.getTotal();
                                do {
                                    Object item4 = it.next();
                                    HotbarHeal hotbarHeal5 = (HotbarHeal) item4;
                                    int total = hotbarHeal5.getTotal();
                                    if (index > total) {
                                        obj = item4;
                                        index = total;
                                    }
                                } while (it.hasNext());
                                intVal = obj;
                            }
                        }
                        hotbarHeal = (intVal);
                        if ((HotbarHeal)(intVal) != null) {
                            break label236;
                        }
                    }
                    Iterable iterable2 = list2;
                    Iterator it2 = iterable2.iterator();
                    if (!it2.hasNext()) {
                        intVal = null;
                    } else {
                        Object item5 = it2.next();
                        if (!it2.hasNext()) {
                            intVal = item5;
                        } else {
                            HotbarHeal hotbarHeal6 = (HotbarHeal) item5;
                            int total2 = hotbarHeal6.getTotal();
                            do {
                                Object item6 = it2.next();
                                HotbarHeal hotbarHeal7 = (HotbarHeal) item6;
                                int total3 = hotbarHeal7.getTotal();
                                if (total2 < total3) {
                                    item5 = item6;
                                    total2 = total3;
                                }
                            } while (it2.hasNext());
                            intVal = item5;
                        }
                    }
                    hotbarHeal = (intVal);
                }
                HotbarHeal hotbarHeal8 = ((HotbarHeal) hotbarHeal);
                if (hotbarHeal8 != null) {
                    return new HealDecision(hotbarHeal8, "emergency");
                } else {
                    HotbarHeal hotbarHeal9 = this.resolveTarget(healState, 0);
                    if (hotbarHeal9 == null) {
                        return this.createText("emergency, nothing usable");
                    } else {
                        HotbarHeal hotbarHeal10 = hotbarHeal9;
                        return new HealDecision(hotbarHeal10, "emergency, no instant heal affordable");
                    }
                }
            } else if (healState.getHealth() >= healingPolicy.getHealBelow()) {
                return this.createText("above thresholds");
            } else if (healState.isHealing()) {
                return this.createText("heal over time running");
            } else {
                int index2 = this.resolveCount(healState, healingPolicy);
                HotbarHeal hotbarHeal11 = this.resolveTarget(healState, index2);
                if (hotbarHeal11 != null) {
                    return new HealDecision(hotbarHeal11, "calm");
                } else if (value2 == null) {
                    return this.createText("calm, max health unknown");
                } else {
                    Iterable heals2 = healState.getHeals();
                    Collection list4 = new ArrayList();
                    int index3 = 0;
                    for (Object item3 : heals2) {
                        HotbarHeal hotbarHeal12 = (HotbarHeal) item3;
                        if (hotbarHeal12.isInstant() && INSTANCE.isCount(hotbarHeal12.getCost(), healState.getVitality(), index2) && (double) hotbarHeal12.getTotal() * 0.8 <= value2) {
                            list4.add(item3);
                        }
                    }
                    Iterable iterable3 = (List) list4;
                    Iterator it3 = iterable3.iterator();
                    if (!it3.hasNext()) {
                        intVal = null;
                    } else {
                        Object item7 = it3.next();
                        if (!it3.hasNext()) {
                            intVal = item7;
                        } else {
                            HotbarHeal hotbarHeal13 = (HotbarHeal) item7;
                            index3 = hotbarHeal13.getTotal();
                            do {
                                Object item8 = it3.next();
                                HotbarHeal hotbarHeal14 = (HotbarHeal) item8;
                                int total4 = hotbarHeal14.getTotal();
                                if (index3 < total4) {
                                    item7 = item8;
                                    index3 = total4;
                                }
                            } while (it3.hasNext());
                            intVal = item7;
                        }
                    }
                    Object hotbarHeal15 = (intVal);
                    if ((HotbarHeal)(intVal) == null) {
                        return this.createText("calm, nothing fits");
                    } else {
                        HotbarHeal hotbarHeal16 = ((HotbarHeal) hotbarHeal15);
                        return new HealDecision(hotbarHeal16, "calm, no wand usable");
                    }
                }
            }
        }
    }

    private HotbarHeal resolveTarget(HealState healState, int idx) {
        HotbarHeal hotbarHeal;
        if (healState.isHealing()) {
            hotbarHeal = null;
        } else {
            Iterable heals = healState.getHeals();
            Collection list = new ArrayList();
            int index = 0;
            for (Object item : heals) {
                HotbarHeal hotbarHeal2 = (HotbarHeal) item;
                if (!hotbarHeal2.isInstant() && INSTANCE.isCount(hotbarHeal2.getCost(), healState.getVitality(), idx)) {
                    list.add(item);
                }
            }
            heals = (List) list;
            Iterator it = heals.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item2 = it.next();
                if (!it.hasNext()) {
                    obj = item2;
                } else {
                    HotbarHeal hotbarHeal3 = (HotbarHeal) item2;
                    index = hotbarHeal3.getTotal();
                    do {
                        Object item3 = it.next();
                        HotbarHeal hotbarHeal4 = (HotbarHeal) item3;
                        int total = hotbarHeal4.getTotal();
                        if (index < total) {
                            item2 = item3;
                            index = total;
                        }
                    } while (it.hasNext());
                    obj = item2;
                }
            }
            hotbarHeal = (HotbarHeal) obj;
        }
        return hotbarHeal;
    }

    public final String resolveText(HealState healState, List list, HealingPolicy healingPolicy) {
        boolean flag = healState.getHealth() < healingPolicy.getEmergencyBelow();
        String str;
        switch(healingPolicy.getWitherShield()) {
            case OFF:
                return null;
            case EMERGENCY:
                if (!flag) {
                    return null;
                }
                str = "emergency";
                break;
            case ALWAYS:
                str = flag ? "emergency" : "always";
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        String text = str;
        Iterable iterable = list;
        Integer vitality = healState.getVitality();
        Integer intVal = vitality;
        for (Object item : iterable) {
            HotbarHeal hotbarHeal = (HotbarHeal) item;
            intVal = intVal != null ? intVal - hotbarHeal.getCost() : null;
        }
        return INSTANCE.isCount(50, intVal, flag ? 0 : INSTANCE.resolveCount(healState, healingPolicy)) ? text : null;
    }

    private int resolveCount(HealState healState, HealingPolicy healingPolicy) {
        int vitalityReserve = healingPolicy.getVitalityReserve();
        Iterable heals = healState.getHeals();
        Collection list = new ArrayList();
        for (Object item : heals) {
            HotbarHeal hotbarHeal = (HotbarHeal) item;
            if (hotbarHeal.isInstant()) {
                list.add(item);
            }
        }
        Iterator it = ((List) list).iterator();
        Comparable comparable;
        if (!it.hasNext()) {
            comparable = null;
        } else {
            HotbarHeal hotbarHeal2 = (HotbarHeal) it.next();
            Comparable cost = hotbarHeal2.getCost();
            while (it.hasNext()) {
                HotbarHeal hotbarHeal3 = (HotbarHeal) it.next();
                Comparable cost2 = hotbarHeal3.getCost();
                if (cost.compareTo(cost2) > 0) {
                    cost = cost2;
                }
            }
            comparable = cost;
        }
        int idx = (Integer) comparable != null ? (Integer) comparable : 0;
        return Math.max(vitalityReserve, idx);
    }

    private boolean isCount(int idx, Integer intVal, int index) {
        return intVal == null || intVal - idx >= index;
    }

    private HealDecision createText(String str) {
        return new HealDecision(null, str);
    }

    
}
