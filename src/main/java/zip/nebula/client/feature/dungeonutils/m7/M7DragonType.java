package zip.nebula.client.feature.dungeonutils.m7;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public enum M7DragonType {

    RED('r', "Red", "Power", 16733525, "\u00a7c", 27, 59, 50), ORANGE('o', "Orange", "Flame", 16755200, "\u00a76", 85, 56, 62), GREEN('g', "Green", "Apex", 5635925, "\u00a7a", 27, 94, 52), BLUE('b', "Blue", "Ice", 5636095, "\u00a7b", 84, 94, 47), PURPLE('p', "Purple", "Soul", 11141290, "\u00a75", 56, 125, 38);

    public static final M7DragonType.CompanionHandler Companion = new M7DragonType.CompanionHandler(null);

    public final char symbol;

    public final String label;

    public final String labelPrimary;

    public final int count;

    public final String labelSecondary;

    public final int countPrimary;

    public final int countSecondary;

    public final int countFallback;

    public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


    public static boolean isReady() {
        return true;
    }


    public final int getCountSecondary() {
        return this.countSecondary;
    }

    public final String getLabelPrimary() {
        return this.labelPrimary;
    }

    public final int getCountPrimary() {
        return this.countPrimary;
    }

    public final String getLabel() {
        return this.label;
    }

    private M7DragonType(char symbol2, String label2, String labelPrimary2, int count2, String labelSecondary2, int countPrimary2, int countSecondary2, int countFallback2) {
        this.symbol = symbol2;
        this.label = label2;
        this.labelPrimary = labelPrimary2;
        this.count = count2;
        this.labelSecondary = labelSecondary2;
        this.countPrimary = countPrimary2;
        this.countSecondary = countSecondary2;
        this.countFallback = countFallback2;
    }

    static {
        if (!isReady()) {
        }
    }


    public static EnumEntries getEntries() {
        return ENTRIES;
    }

    public final char getSymbol() {
        return this.symbol;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getCountFallback() {
        return this.countFallback;
    }


    public final String getLabelSecondary() {
        return this.labelSecondary;
    }

    public static final class CompanionHandler {

        public final List resolveItemsForLabel(String str) {
      try {
            String text = str.toLowerCase(Locale.ROOT);
            CharSequence text2 = text;
            Appendable sb = new StringBuilder();
            for (int i = 0; i < text2.length(); i++) {
                char ch = text2.charAt(i);
                if (!CharsKt.isWhitespace(ch)) {
                    sb.append(ch);
                }
            }
            String text3 = ((StringBuilder) sb).toString();
            if (text3.length() == M7DragonType.getEntries().size()) {
                Set set = StringsKt.toSet(text3);
                Iterable entries = M7DragonType.getEntries();
                Set set2 = set;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
                for (Object item : entries) {
                    M7DragonType m7DragonType = (M7DragonType) item;
                    list.add(m7DragonType.getSymbol());
                }
                if (Objects.equals(set2, CollectionsKt.toSet((List) list))) {
                    CharSequence text4 = text3;
                    text2 = text4;
                    Collection list2 = new ArrayList(text4.length());
                    int idx = 0;
                    label44: while (idx < text2.length()) {
                        char ch2 = text2.charAt(idx);
                        char ch3 = ch2;
                        Iterable entries2 = M7DragonType.getEntries();
                        for (Object item2 : entries2) {
                            M7DragonType m7DragonType2 = (M7DragonType) item2;
                            if (m7DragonType2.getSymbol() == ch3) {
                                list2.add((M7DragonType) item2);
                                idx++;
                                continue label44;
                            }
                        }
                        throw new NoSuchElementException("Collection contains no element matching the predicate.");
                    }
                    return (List) list2;
                }
            }
            return null;
        
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

        public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public CompanionHandler() {
        }

        public final M7DragonType resolveMDragonTypeForDistance(double doubleVal, double doubleVal2, double doubleVal3, int idx, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
            boolean flag = false;
            if ((doubleVal2 == 19.0 || doubleVal2 == 27.0) && idx == 20 && floatVal == 2.0F && floatVal2 == 3.0F && floatVal3 == 2.0F && floatVal4 == 0.0F) {
                if (doubleVal % (double) 1 == 0.0 && doubleVal3 % (double) 1 == 0.0) {
                    Iterable entries = M7DragonType.getEntries();
                    Iterator it = entries.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            M7DragonType m7DragonType = (M7DragonType) item;
                            label106: {
                                IntRange intRange = switch(m7DragonType) {
                                    case GREEN ->
                                        new IntRange(23, 29);
                                    case BLUE ->
                                        new IntRange(82, 88);
                                    default ->
                                        new IntRange(m7DragonType.getCountPrimary() - 3, m7DragonType.getCountPrimary() + 3);
                                };
                                int first = intRange.getFirst();
                                int last = intRange.getLast();
                                int index = (int) doubleVal;
                                if ((first <= index) && (index <= last)) {
                                    first = m7DragonType.getCountSecondary() - 3;
                                    last = m7DragonType.getCountSecondary() + 3;
                                    index = (int) doubleVal3;
                                    if ((first <= index) && (index <= last)) {
                                        flag = true;
                                        break label106;
                                    }
                                }
                                flag = false;
                            }
                            if (!flag) {
                                continue;
                            }
                            obj = item;
                            break;
                        }
                    return (M7DragonType) obj;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }

        
    }
}
