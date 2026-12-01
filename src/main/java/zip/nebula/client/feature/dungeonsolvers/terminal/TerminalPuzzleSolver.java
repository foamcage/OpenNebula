package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TerminalPuzzleSolver {

    public static final TerminalPuzzleSolver INSTANCE = new TerminalPuzzleSolver();

    public static final List ITEMS;

    public static final TerminalSolution terminalSolution = new TerminalSolution(false);

    private List collectItems(IntRange intRange, IntRange intRange2) {
        Iterable iterable = intRange;
        Collection list = new ArrayList();
        Iterator it = iterable.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            int index = idx;
            Iterable iterable2 = intRange2;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            Iterator it2 = iterable2.iterator();
            while (it2.hasNext()) {
                int index2 = ((IntIterator) it2).nextInt();
                list2.add(index * 9 + index2);
            }
            Iterable iterable3 = (List) list2;
            CollectionsKt.addAll(list, iterable3);
        }
        return (List) list;
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final TerminalSolution matchesTerminalSolution(TerminalBoard terminalBoard, String str, boolean flag) {
        Integer[] intVals = new Integer[] { 36, 45, 54 };
        if (!CollectionsKt.listOf(intVals).contains(terminalBoard.getCells().size())) {
            return terminalSolution;
        } else {
            return switch(terminalBoard.getTerminalType()) {
                case null ->
                    terminalSolution;
                default ->
                    throw new NoWhenBranchMatchedException();
                case PANES ->
                    this.resolveTerminalSolution(terminalBoard);
                case NUMBERS ->
                    this.resolveTerminalSolutionNow(terminalBoard);
                case STARTS_WITH ->
                    this.resolveTerminalSolution(terminalBoard, false);
                case COLORS ->
                    this.resolveTerminalSolution(terminalBoard, true);
                case RUBIX ->
                    this.resolveTerminalSolution(terminalBoard, str, flag);
                case MELODY ->
                    this.resolveTerminalSolutionSafe(terminalBoard);
            };
        }
    }

    private TerminalSolution resolveTerminalSolution(TerminalBoard terminalBoard) {
        List list = this.collectItems(new IntRange(1, 3), new IntRange(2, 6));
        if (terminalBoard.getCells().size() == 45) {
            Iterable iterable = list;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                label67: {
                    for (Object item : iterable) {
                        int idx = ((Number) item).intValue();
                        String[] strs = new String[] { "red", "lime" };
                        if (!CollectionsKt.contains(CollectionsKt.listOf(strs), ((TerminalCell) terminalBoard.getCells().get(idx)).getPaneColor())) {
                            matched = true;
                            break label67;
                        }
                    }
                    matched = false;
                }
            }
            if (!matched) {
                iterable = list;
                boolean matched2 = true;
                Collection list2 = new ArrayList();
                for (Object item2 : iterable) {
                    int index = ((Number) item2).intValue();
                    if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(index)).getPaneColor(), "red")) {
                        list2.add(item2);
                    }
                }
                List list3 = (List) list2;
                iterable = list3;
                LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
                Map map2 = map;
                for (Object item3 : iterable) {
                    int index2 = ((Number) item3).intValue();
                    Integer intVal = 1;
                    map2.put(item3, intVal);
                }
                Object obj = null;
                byte sizeDp = 24;
                Object item4 = null;
                Object item5 = null;
                return new TerminalSolution(matched2, map2, list, (String) item5, (MelodyState) item4, sizeDp, (DefaultConstructorMarker) obj);
            }
        }
        return terminalSolution;
    }

    private TerminalSolution resolveTerminalSolutionNow(TerminalBoard terminalBoard) {
        if (terminalBoard.getCells().size() != 36) {
            return terminalSolution;
        } else {
            Iterable iterable = this.collectItems(new IntRange(1, 2), new IntRange(1, 7));
            Collection list = new ArrayList();
            for (Object item : iterable) {
                int idx = ((Number) item).intValue();
                String[] strs = new String[] { "red", "lime" };
                if (CollectionsKt.contains(CollectionsKt.listOf(strs), ((TerminalCell) terminalBoard.getCells().get(idx)).getPaneColor())) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (!Objects.equals(list2, this.collectItems(new IntRange(1, 2), new IntRange(1, 7))) && !Objects.equals(list2, this.collectItems(new IntRange(1, 2), new IntRange(2, 6)))) {
                return terminalSolution;
            } else {
                Iterable iterable2 = list2;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item2 : iterable2) {
                    int index = ((Number) item2).intValue();
                    list3.add(((TerminalCell) terminalBoard.getCells().get(index)).getCount());
                }
                List list4 = (List) list3;
                if (!Objects.equals(CollectionsKt.toSet(list4), CollectionsKt.toSet(new IntRange(1, list2.size())))) {
                    return terminalSolution;
                } else {
                    Iterable iterable3 = list2;
                    Collection list5 = new ArrayList();
                    for (Object item3 : iterable3) {
                        int index2 = ((Number) item3).intValue();
                        if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(index2)).getPaneColor(), "red")) {
                            list5.add(item3);
                        }
                    }
                    Iterable iterable4 = (List) list5;
                    List list6 = CollectionsKt.sortedWith(iterable4, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = ((Number) _cmpA1).intValue();
            Comparable cmpCount = ((TerminalCell) (terminalBoard).getCells().get(cmpIdx)).getCount();
            cmpIdx = ((Number) _cmpB1).intValue();
            Comparable cmpComparable = cmpCount;
            return ComparisonsKt.compareValues(cmpComparable, ((TerminalCell) (terminalBoard).getCells().get(cmpIdx)).getCount());
        }));
                    Iterable iterable5 = list6;
                    boolean flag = true;
                    LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable5, 10)), 16));
                    Map map2 = map;
                    for (Object item4 : iterable5) {
                        int index3 = ((Number) item4).intValue();
                        Integer intVal = 1;
                        map2.put(item4, intVal);
                    }
                    Object obj = null;
                    byte sizeDp = 24;
                    Object item5 = null;
                    Object item6 = null;
                    return new TerminalSolution(flag, map2, list2, (String) item6, (MelodyState) item5, sizeDp, (DefaultConstructorMarker) obj);
                }
            }
        }
    }

    private TerminalSolution resolveTerminalSolution(TerminalBoard terminalBoard, boolean flag) {
        String str = null;
        List list = null;
        if (terminalBoard.getCells().size() != (flag ? 54 : 45)) {
            return terminalSolution;
        } else {
            List list2 = this.collectItems(new IntRange(1, terminalBoard.getCells().size() / 9 - 2), new IntRange(1, 7));
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                Iterator it = iterable.iterator();
                matched = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    int idx = ((Number) obj).intValue();
                    if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(idx)).getItem(), "air")) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                return terminalSolution;
            } else {
                String text;
                if (flag) {
                    text = StringsKt.removeSuffix(StringsKt.removePrefix(terminalBoard.getTitle(), "Select all the "), " items!").toLowerCase(Locale.ROOT);
                } else {
                    String text2 = KotlinStdlib.substringAfter(terminalBoard.getTitle(), ": ", null, 2);
                    char[] chs = new char[] { '?', '\'', '"' };
                    text = StringsKt.trim(text2, chs).toLowerCase(Locale.ROOT);
                }
                label147: {
                    label146: {
                        str = text;
                        switch(str.hashCode()) {
                            case -902311155:
                                if (str.equals("silver")) {
                                    break label146;
                                }
                                break;
                            case -734239628:
                                if (str.equals("yellow")) {
                                    String[] strs = new String[] { "yellow", "dandelion" };
                                    list = CollectionsKt.listOf(strs);
                                    break label147;
                                }
                                break;
                            case -267123923:
                                if (str.equals("light gray")) {
                                    break label146;
                                }
                                break;
                            case 112785:
                                if (str.equals("red")) {
                                    String[] strs2 = new String[] { "red", "rose" };
                                    list = CollectionsKt.listOf(strs2);
                                    break label147;
                                }
                                break;
                            case 3027034:
                                if (str.equals("blue")) {
                                    String[] strs3 = new String[] { "blue", "lapis" };
                                    list = CollectionsKt.listOf(strs3);
                                    break label147;
                                }
                                break;
                            case 93818879:
                                if (str.equals("black")) {
                                    String[] strs4 = new String[] { "black", "ink" };
                                    list = CollectionsKt.listOf(strs4);
                                    break label147;
                                }
                                break;
                            case 94011702:
                                if (str.equals("brown")) {
                                    String[] strs5 = new String[] { "brown", "cocoa" };
                                    list = CollectionsKt.listOf(strs5);
                                    break label147;
                                }
                                break;
                            case 98619139:
                                if (str.equals("green")) {
                                    String[] strs6 = new String[] { "green", "cactus" };
                                    list = CollectionsKt.listOf(strs6);
                                    break label147;
                                }
                                break;
                            case 113101865:
                                if (str.equals("white")) {
                                    String[] strs7 = new String[] { "white", "bone", "wool" };
                                    list = CollectionsKt.listOf(strs7);
                                    break label147;
                                }
                        }
                        list = CollectionsKt.listOf(str);
                        break label147;
                    }
                    String[] strs8 = new String[] { "silver", "light gray" };
                    list = CollectionsKt.listOf(strs8);
                }
                List list3 = list;
                Iterable iterable2 = list2;
                Collection list4 = new ArrayList();
                for (Object item : iterable2) {
                    int index = ((Number) item).intValue();
                    TerminalCell terminalCell = (TerminalCell) terminalBoard.getCells().get(index);
                    if (!terminalCell.isCompleted() && !Objects.equals(terminalCell.getPaneColor(), "black")) {
                        if (!flag) {
                            matched = StringsKt.startsWith(INSTANCE.formatPlayerHead(terminalCell.getName()), str, true);
                        } else {
                            Iterable iterable3 = list3;
                            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                                matched = false;
                            } else {
                                Iterator it2 = iterable3.iterator();
                                matched = false;
                                while (it2.hasNext()) {
                                    Object item3 = it2.next();
                                    String text3 = (String) item3;
                                    if (Objects.equals(terminalCell.getName().toLowerCase(Locale.ROOT), text3) || terminalCell.getName().toLowerCase(Locale.ROOT).startsWith(text3 + " ")) {
                                        matched = true;
                                        break;
                                    }
                                }
                            }
                        }
                    } else {
                        matched = false;
                    }
                    if (matched) {
                        list4.add(item);
                    }
                }
                List list5 = (List) list4;
                iterable2 = list5;
                boolean matched2 = true;
                LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16));
                Map map2 = map;
                for (Object item2 : iterable2) {
                    int index2 = ((Number) item2).intValue();
                    Integer intVal = 1;
                    map2.put(item2, intVal);
                }
                Object item4 = null;
                byte sizeDp = 24;
                Object item5 = null;
                Object item6 = null;
                return new TerminalSolution(matched2, map2, list2, (String) item6, (MelodyState) item5, sizeDp, (DefaultConstructorMarker) item4);
            }
        }
    }

    private TerminalSolution resolveTerminalSolution(TerminalBoard terminalBoard, String str, boolean flag) {
        String text = null;
        List list = this.collectItems(new IntRange(1, 3), new IntRange(3, 5));
        if (terminalBoard.getCells().size() == 45) {
            Iterable iterable = list;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                label131: {
                    for (Object item : iterable) {
                        int idx = ((Number) item).intValue();
                        if (!CollectionsKt.contains(ITEMS, ((TerminalCell) terminalBoard.getCells().get(idx)).getPaneColor())) {
                            matched = true;
                            break label131;
                        }
                    }
                    matched = false;
                }
            }
            if (!matched) {
                label130: {
                    if (str != null) {
                        text = ITEMS.contains(str) ? str : null;
                        if (text != null) {
                            break label130;
                        }
                    }
                    Iterable iterable2 = ITEMS;
                    Iterator it = iterable2.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object obj = it.next();
                    Object item5;
                    if (!it.hasNext()) {
                        item5 = obj;
                    } else {
                        String text2 = (String) obj;
                        Iterable iterable3 = list;
                        int index = 0;
                        for (Object item2 : iterable3) {
                            int index2 = ((Number) item2).intValue();
                            int index3 = Math.abs(resolveTerminalBoard(terminalBoard, flag, index2, text2));
                            index += index3;
                        }
                        int index4 = index;
                        do {
                            text2 = (String) it.next();
                            String text3 = text2;
                            Iterable iterable4 = list;
                            int index5 = 0;
                            for (Object item3 : iterable4) {
                                int index6 = ((Number) item3).intValue();
                                int index7 = Math.abs(resolveTerminalBoard(terminalBoard, flag, index6, text3));
                                index5 += index7;
                            }
                            if (index4 > index5) {
                                obj = text2;
                                index4 = index5;
                            }
                        } while (it.hasNext());
                        item5 = obj;
                    }
                    text = (String) item5;
                }
                String text4 = text;
                Iterable iterable5 = list;
                boolean matched2 = true;
                LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable5, 10)), 16));
                Map map2 = map;
                int index8 = 0;
                for (Object item4 : iterable5) {
                    int index9 = ((Number) item4).intValue();
                    Integer intVal = resolveTerminalBoard(terminalBoard, flag, index9, text4);
                    map2.put(item4, intVal);
                }
                map = new LinkedHashMap();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                    index8 = ((Number) entry.getValue()).intValue();
                    if (index8 != 0) {
                        map.put(entry.getKey(), entry.getValue());
                    }
                }
                Map map3 = map;
                Object item6 = null;
                byte sizeDp = 16;
                Object item7 = null;
                return new TerminalSolution(matched2, map3, list, text4, (MelodyState) item7, sizeDp, (DefaultConstructorMarker) item6);
            }
        }
        return terminalSolution;
    }

    public final int resolveTerminalBoard(TerminalBoard terminalBoard) {
        Iterable intRange = new IntRange(1, terminalBoard.getCells().size() / 9 - 2);
        ArrayList list = new ArrayList();
        for (Object item : intRange) {
            int idx = ((Number) item).intValue();
            if (!(((TerminalCell) terminalBoard.getCells().get(idx * 9 + 7)).getItem()).endsWith("_terracotta")) {
                break;
            }
            list.add(item);
        }
        return list.size();
    }

    private TerminalSolution resolveTerminalSolutionSafe(TerminalBoard terminalBoard) {
        int idx = this.resolveTerminalBoard(terminalBoard);
        if (!(3 <= idx) || (idx >= 5)) {
            return terminalSolution;
        } else {
            Iterable intRange = new IntRange(1, idx);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int index = ((IntIterator) it).nextInt();
                list.add(index * 9 + 7);
            }
            List list2 = (List) list;
            Iterable intRange2 = new IntRange(1, 5);
            int index2 = 0;
            Collection list3 = new ArrayList();
            for (Object item : intRange2) {
                int index3 = ((Number) item).intValue();
                if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(index3)).getPaneColor(), "magenta")) {
                    list3.add(item);
                }
            }
            List list4 = (List) list3;
            if (list4.size() != 1) {
                return terminalSolution;
            } else {
                Iterable iterable = list2;
                Collection list5 = new ArrayList();
                int index4 = 0;
                for (Object item2 : iterable) {
                    int index5 = ((Number) item2).intValue();
                    if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(index5)).getItem(), "lime_terracotta")) {
                        list5.add(item2);
                    }
                }
                List list6 = (List) list5;
                if (list6.isEmpty()) {
                    Iterable iterable2 = list2;
                    boolean flag;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        flag = true;
                    } else {
                        Iterator it2 = iterable2.iterator();
                        flag = true;
                        while (it2.hasNext()) {
                            it = (Iterator) it2.next();
                            index4 = ((Number) it).intValue();
                            if (!Objects.equals(((TerminalCell) terminalBoard.getCells().get(index4)).getItem(), "green_terracotta")) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    if (flag) {
                        return new TerminalSolution(true, this.collectItems(new IntRange(0, idx + 1), new IntRange(1, 7)));
                    }
                }
                if (list6.size() != 1) {
                    return terminalSolution;
                } else {
                    index2 = ((Number) CollectionsKt.single(list6)).intValue() / 9;
                    Iterable intRange3 = new IntRange(1, 5);
                    Collection list7 = new ArrayList();
                    for (Object item3 : intRange3) {
                        int index6 = ((Number) item3).intValue();
                        if (Objects.equals(((TerminalCell) terminalBoard.getCells().get(index2 * 9 + index6)).getPaneColor(), "lime")) {
                            list7.add(item3);
                        }
                    }
                    List list8 = (List) list7;
                    if (list8.size() != 1) {
                        return terminalSolution;
                    } else {
                        MelodyState melodyState = new MelodyState(index2, idx, ((Number) CollectionsKt.single(list8)).intValue(), ((Number) CollectionsKt.single(list4)).intValue());
                        return new TerminalSolution(true, melodyState.isState() ? MapsKt.mapOf(TuplesKt.to(melodyState.getCount(), 1)) : MapsKt.emptyMap(), this.collectItems(new IntRange(0, idx + 1), new IntRange(1, 7)), melodyState);
                    }
                }
            }
        }
    }

    public final boolean canFloorSevenTerminalType(FloorSevenTerminalType floorSevenTerminalType, TerminalSolution terminalSolution2, TerminalAction terminalAction) {
        if (terminalSolution2.isValid()) {
            int button = terminalAction.getButton();
            if ((0 <= button) && (button < 3)) {
                Integer intVal = (Integer) terminalSolution2.getClicks().get(terminalAction.getSlot());
                if (intVal == null) {
                    return false;
                }
                button = intVal;
                if (floorSevenTerminalType == FloorSevenTerminalType.NUMBERS) {
                    int slot = terminalAction.getSlot();
                    Integer intVal2 = (Integer) CollectionsKt.firstOrNull(terminalSolution2.getClicks().keySet());
                    if (intVal2 == null) {
                        return false;
                    }
                    if (slot != intVal2) {
                        return false;
                    }
                }
                return floorSevenTerminalType != FloorSevenTerminalType.RUBIX || terminalAction.getButton() == 1 == button < 0;
            }
        }
        return false;
    }

    public final TerminalCell resolveTerminalCell(FloorSevenTerminalType floorSevenTerminalType, TerminalCell terminalCell, TerminalAction terminalAction) {
        return switch(floorSevenTerminalType) {
            case PANES, NUMBERS ->
                TerminalCell.copyWithDefaults(terminalCell, "lime_stained_glass_pane", null, 0, false, false, false, 62, null);
            case STARTS_WITH, COLORS ->
                TerminalCell.copyWithDefaults(terminalCell, null, null, 0, true, false, false, 55, null);
            case RUBIX ->
                TerminalCell.copyWithDefaults(terminalCell, ITEMS.get((CollectionsKt.indexOf(ITEMS, terminalCell.getPaneColor()) + (terminalAction.getButton() == 1 ? 4 : 1)) % 5) + "_stained_glass_pane", null, 0, false, false, false, 62, null);
            case MELODY ->
                TerminalCell.copyWithDefaults(terminalCell, "green_terracotta", null, 0, false, false, false, 62, null);
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public final String formatPlayerHead(String str) {
        switch(str.hashCode()) {
            case -2129468481:
                if (str.equals("Player Head")) {
                    return "Head";
                }
                break;
            case -2101973876:
                if (str.equals("White Wool")) {
                    return "Wool";
                }
                break;
            case -1947681566:
                if (str.equals("White Carpet")) {
                    return "Carpet";
                }
                break;
            case -1549193166:
                if (str.equals("Red Bed")) {
                    return "Bed";
                }
                break;
            case -1486976115:
                if (str.equals("Stone Button")) {
                    return "Button";
                }
                break;
            case -1273423806:
                if (str.equals("Brown Mushroom")) {
                    return "Mushroom";
                }
                break;
            case -1260388221:
                if (str.equals("Tall Grass")) {
                    return "Double Tallgrass";
                }
                break;
            case -1107130366:
                if (str.equals("Oak Trapdoor")) {
                    return "Wooden Trapdoor";
                }
                break;
            case -1040010367:
                if (str.equals("Damaged Anvil")) {
                    return "Very Damaged Anvil";
                }
                break;
            case -768445337:
                if (str.equals("Oak Boat")) {
                    return "Boat";
                }
                break;
            case -520693548:
                if (str.equals("Tropical Fish")) {
                    return "Clownfish";
                }
                break;
            case -426803863:
                if (str.equals("Wheat Seeds")) {
                    return "Seeds";
                }
                break;
            case -225620077:
                if (str.equals("Green Dye")) {
                    return "Cactus Green";
                }
                break;
            case -130988834:
                if (str.equals("Redstone Dust")) {
                    return "Redstone";
                }
                break;
            case 149235614:
                if (str.equals("Block of Lapis Lazuli")) {
                    return "Lapis Lazuli Block";
                }
                break;
            case 177792079:
                if (str.equals("Quartz Pillar")) {
                    return "Pillar Quartz Block";
                }
                break;
            case 264516761:
                if (str.equals("Oak Button")) {
                    return "Button";
                }
                break;
            case 347815882:
                if (str.equals("White Bed")) {
                    return "Bed";
                }
                break;
            case 582414281:
                if (str.equals("Empty Map")) {
                    return "Map";
                }
                break;
            case 588425733:
                if (str.equals("Terracotta")) {
                    return "Hardened Clay";
                }
                break;
            case 857722635:
                if (str.equals("Heavy Weighted Pressure Plate")) {
                    return "Weighted Pressure Plate (Heavy)";
                }
                break;
            case 1014886255:
                if (str.equals("Chipped Anvil")) {
                    return "Slightly Damaged Anvil";
                }
                break;
            case 1152767578:
                if (str.equals("Light Weighted Pressure Plate")) {
                    return "Weighted Pressure Plate (Light)";
                }
                break;
            case 1356219330:
                if (str.equals("Oak Pressure Plate")) {
                    return "Wooden Pressure Plate";
                }
                break;
            case 1420722372:
                if (str.equals("Yellow Dye")) {
                    return "Dandelion Yellow";
                }
                break;
            case 1465635124:
                if (str.equals("Nether Portal")) {
                    return "Portal";
                }
                break;
            case 1618968391:
                if (str.equals("Red Mushroom")) {
                    return "Mushroom";
                }
        }
        return str.startsWith("Infested ") ? StringsKt.removePrefix(str, "Infested ") + " Monster Egg" : str;
    }

    private static final int resolveTerminalBoard(TerminalBoard terminalBoard, boolean flag, int idx, String str) {
        int index = (ITEMS.indexOf(str) - CollectionsKt.indexOf(ITEMS, ((TerminalCell) terminalBoard.getCells().get(idx)).getPaneColor()) + 5) % 5;
        return !flag && index > 2 ? index - 5 : index;
    }

    static {
        String[] strs = new String[] { "orange", "yellow", "green", "blue", "red" };
        ITEMS = CollectionsKt.listOf(strs);
    }


    
}
