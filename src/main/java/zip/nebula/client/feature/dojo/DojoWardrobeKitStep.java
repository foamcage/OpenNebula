package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
public final class DojoWardrobeKitStep extends CrimsonFactionMenuTask {


    public final boolean active;

    public final Integer count;

    public final String armorSets;

    public final Regex regex;

    public Integer activeCount;

    public static final Regex WARDROBE_SLOT_REGEX = new Regex("^Slot (\\d+): (\\w+)");

    public static final IntRange INT_RANGE = new IntRange(36, 44);

    public DojoWardrobeKitStep(boolean active2, Integer count2) {
        super(active2 ? "/wardrobe" : "/equipment");
        this.active = active2;
        this.count = count2;
        this.armorSets = this.active ? "Armor Sets" : "Equipment Sets";
        this.regex = new Regex("\\((\\d+)/(\\d+)\\) " + this.armorSets);
    }

    @Override
    public TaskStepResult processMenuContents(String str, List list) {
        String text = null;
        MatchResult match = KotlinStringUtils.regexFind(this.regex, str);
        if (match == null) {
            return this.waitForMenuTransition(str);
        } else {
            MatchResult match2 = match;
            int idx = Integer.parseInt((String) match2.getGroupValues().get(1));
            int index = Integer.parseInt((String) match2.getGroupValues().get(2));
            Iterable iterable = INT_RANGE;
            Collection list2 = new ArrayList();
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                int index2;
                label61: {
                    index2 = ((IntIterator) it).nextInt();
                    ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list, index2);
                    if (orNull != null) {
                        Component hoverName = orNull.getHoverName();
                        if (hoverName != null) {
                            String text2 = hoverName.getString();
                            if (text2 != null) {
                                text = NebulaRuntime.parseTextSecondary(text2);
                                break label61;
                            }
                        }
                    }
                    text = null;
                }
                if (text == null) {
                    text = "";
                }
                String text3 = text;
                match = KotlinStringUtils.regexFind(WARDROBE_SLOT_REGEX, text3);
                DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry;
                if (match != null) {
                    MatchResult match3 = match;
                    equippedWardrobeEntry = new DojoWardrobeKitStep.EquippedWardrobeEntry(index2, Integer.parseInt((String) match3.getGroupValues().get(1)), (String) match3.getGroupValues().get(2));
                } else {
                    equippedWardrobeEntry = null;
                }
                if (equippedWardrobeEntry != null) {
                    DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry2 = equippedWardrobeEntry;
                    list2.add(equippedWardrobeEntry2);
                }
            }
            List list3 = (List) list2;
            StateLogger actionLogger = this.getActionLogger();
            iterable = list3;
            String armorSets2 = this.armorSets;
            StateLogger stateLogger = actionLogger;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry3 = (DojoWardrobeKitStep.EquippedWardrobeEntry) item;
                list2.add(equippedWardrobeEntry3.getActiveCounter() + " " + equippedWardrobeEntry3.getLabel());
            }
            List list4 = (List) list2;
            Integer activeCount2 = this.activeCount;
            Integer count2 = this.count;
            stateLogger.log(armorSets2 + " page " + idx + " of " + index + " shows " + list4 + ", wanted " + count2 + ", clicked " + activeCount2);
            return this.count == null ? this.resolveStepResult(idx, index, list, list3) : this.resolveStepResult(this.count, idx, index, list, list3);
        }
    }

    private TaskStepResult resolveStepResult(int idx, int offset, List list, List list2) {
        Iterable iterable = list2;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry = (DojoWardrobeKitStep.EquippedWardrobeEntry) item;
                if (!Objects.equals(equippedWardrobeEntry.getLabel(), "Equipped")) {
                    continue;
                }
                obj = (TaskStepResult) item;
                break;
            }
        DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry2 = (DojoWardrobeKitStep.EquippedWardrobeEntry) obj;
        Integer activeCount2 = this.activeCount;
        if (activeCount2 != null) {
            int index = activeCount2.intValue();
            if (equippedWardrobeEntry2 != null) {
                return new TaskStepResult.Failed(this.armorSets + " slot " + index + " stayed on");
            } else {
                NebulaChatLogger.logText("Faction Dojo Kit", "Took off " + this.armorSets + " slot " + index);
                CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoWardrobeKitStep.resolveBackpackState(this, index, (StashedKit) stashedKit)));
                return this.finishMenuTask();
            }
        } else if (equippedWardrobeEntry2 != null) {
            this.activeCount = equippedWardrobeEntry2.getActiveCounter();
            this.clickContainerSlot(equippedWardrobeEntry2.getCounter(), true);
            return TaskStepResult.Running.INSTANCE;
        } else {
            obj = this.selectNextUnvisitedPage(idx, offset, list, this.armorSets);
            if (obj == null) {
                obj = this.finishMenuTask();
            }
            return ((TaskStepResult)(obj));
        }
    }

    private TaskStepResult resolveStepResult(int idx, int offset, int step, List list, List list2) {
        int index = (idx - 1) / 9 + 1;
        if (offset != index) {
            return this.advanceOrRetryPage(index, offset, step, list, this.armorSets);
        } else {
            Iterable iterable = list2;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry = (DojoWardrobeKitStep.EquippedWardrobeEntry) item;
                    if (equippedWardrobeEntry.getActiveCounter() != idx) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            obj = (DojoWardrobeKitStep.EquippedWardrobeEntry) obj;
            if ((DojoWardrobeKitStep.EquippedWardrobeEntry) obj == null) {
                return new TaskStepResult.Failed("No " + this.armorSets + " slot " + idx);
            } else {
                DojoWardrobeKitStep.EquippedWardrobeEntry equippedWardrobeEntry2 = (DojoWardrobeKitStep.EquippedWardrobeEntry) obj;
                if (Objects.equals(equippedWardrobeEntry2.getLabel(), "Equipped")) {
                    NebulaChatLogger.logText("Faction Dojo Kit", "Put " + this.armorSets + " slot " + idx + " back on");
                    CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoWardrobeKitStep.resolveBackpackState(this, (StashedKit) stashedKit)));
                    return this.finishMenuTask();
                } else if (!Objects.equals(equippedWardrobeEntry2.getLabel(), "Ready")) {
                    return new TaskStepResult.Failed(this.armorSets + " slot " + idx + " is " + equippedWardrobeEntry2.getLabel());
                } else if (this.activeCount != null) {
                    return new TaskStepResult.Failed(this.armorSets + " slot " + idx + " didn't go back on");
                } else {
                    this.activeCount = idx;
                    this.clickContainerSlot(equippedWardrobeEntry2.getCounter(), true);
                    return TaskStepResult.Running.INSTANCE;
                }
            }
        }
    }

    public static final StashedKit resolveBackpackState(DojoWardrobeKitStep dojoWardrobeKitStep, int idx, StashedKit stashedKit) {
        return dojoWardrobeKitStep.active ? StashedKit.copyWithDefaults(stashedKit, idx, null, null, null, null, null, 62, null) : StashedKit.copyWithDefaults(stashedKit, null, idx, null, null, null, null, 61, null);
    }

    public static final StashedKit resolveBackpackState(DojoWardrobeKitStep dojoWardrobeKitStep, StashedKit stashedKit) {
        return dojoWardrobeKitStep.active ? StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, null, 62, null) : StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, null, 61, null);
    }

    public static final class EquippedWardrobeEntry {

        public final int counter;

        public final int activeCounter;

        public final String label;

        public EquippedWardrobeEntry(int counter2, int activeCounter2, String label2) {
            this.counter = counter2;
            this.activeCounter = activeCounter2;
            this.label = label2;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final String getLabel() {
            return this.label;
        }
    }

}
