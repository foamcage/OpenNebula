package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.text.TextLayoutResult;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.hud.overlay.CustomChatOverlayUi;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ChatTextLayoutCache {

    public static final ChatTextLayoutCache.Companion COMPANION = new ChatTextLayoutCache.Companion(null);

    public final List items;

    public final List itemsPrimary;

    public final int[] countArray;

    public final Float factor;

    public final float ratio;

    public TextLayoutResult textLayout;

    public LayoutCoordinates layoutCoords;

    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    public ChatTextLayoutCache(List items2, float floatVal, int idx) {
        int[] idxs = null;
        this.items = items2;
        Iterable items3 = this.items;
        int index = 0;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items3, 10));
        for (Object item : items3) {
            Pair pair = (Pair) item;
            list.add((TextRun) pair.getFirst());
        }
        this.itemsPrimary = (List) list;
        int index2 = 0;
        index = 0;
        int count = this.items.size();
        for (idxs = new int[count]; index < count; index++) {
            index2 += ((TextRun) ((Pair) this.items.get(index)).getFirst()).getText().length();
            idxs[index] = index2;
        }
        this.countArray = idxs;
        this.factor = idx >= 3 && !this.itemsPrimary.isEmpty() ? floatVal + (float) MinecraftAccessor.getInstance().font.width(MinecraftTextRenderer.toMinecraftComponent(this.itemsPrimary)) / 2.0F : null;
        this.ratio = this.factor == null ? floatVal : 0.0F;
    }

    public final List getItemsPrimary() {
        return this.itemsPrimary;
    }

    public final Float getFactor() {
        return this.factor;
    }

    public final float getRatio() {
        return this.ratio;
    }

    public final void setTextLayout(TextLayoutResult textLayout2) {
        this.textLayout = textLayout2;
    }

    public final void setLayoutCoords(LayoutCoordinates layoutCoords2) {
        this.layoutCoords = layoutCoords2;
    }

    public final Style resolveStyleForTimestamp(long longVal) {
        int idx = 0;
        if (this.textLayout == null) {
            return null;
        } else {
            TextLayoutResult textLayout2 = this.textLayout;
            Rect rect = CustomChatOverlayUi.resolveBoundsRect(this.layoutCoords);
            if (!ComposeUnits.rectContains(rect, longVal)) {
                return null;
            } else {
                long val = ComposeUnits.offsetMinus(longVal, ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect));
                int index = ComposeTextUnitReflectBridge.TextLayoutResult_getOffsetForPosition_k_4lQ0M(textLayout2, val);
                Iterable intRange = new IntRange(index - 1, index);
                Iterator it = intRange.iterator();
                Object obj;
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        int index2 = ((Number) item).intValue();
                        if ((!(0 <= index2) || (index2 >= textLayout2.getLayoutInput().getText().length())) || !ComposeUnits.rectContains(textLayout2.getBoundingBox(index2), val)) {
                            continue;
                        }
                        obj = (Integer) item;
                        break;
                    }
                if (obj == null) {
                    return null;
                } else {
                    int index3 = ((Number)(obj)).intValue();
                    int[] countArray2 = this.countArray;
                    List items2 = this.items;
                    int index4 = 0;
                    int length = countArray2.length;
                    idx = -1;
                    for (; index4 < length; index4++) {
                        int index5 = countArray2[index4];
                        if (index5 > index3) {
                            idx = index4;
                            break;
                        }
                        }
                    int index6 = idx;
                    Pair orNull = (Pair) CollectionsKt.getOrNull(items2, index6);
                    return orNull != null ? (Style) orNull.getSecond() : null;
                }
            }
        }
    }

    public final void resetState() {
        this.textLayout = null;
        this.layoutCoords = null;
    }

    public ChatTextLayoutCache(List list, float floatVal, int idx, DefaultConstructorMarker defaultMarker) {
        this(list, floatVal, idx);
    }

    public static final class Companion {

        public Companion() {
        }

        public final ChatTextLayoutCache computeChatTextLayoutCache(List list) {
            float amount = 0.0F;
            int idx = 0;
            ArrayList list2 = new ArrayList();
            for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
                TextRun textRun = (TextRun) pair.component1();
                Style style = (Style) pair.component2();
                String text = textRun.getText();
                if (list2.isEmpty()) {
                    char[] chs = new char[] { ' ' };
                    String str = StringsKt.trimStart(text, chs);
                    int index = text.length() - str.length();
                    if (index > 0) {
                        amount += (float) MinecraftAccessor.getInstance().font.width(FormattedText.of(StringsKt.repeat(" ", index), Style.EMPTY.withBold(textRun.isBold())));
                        idx += index;
                    }
                    text = str;
                }
                if (text.length() > 0) {
                    list2.add(TuplesKt.to(TextRun.copyWithDefaults(textRun, text, null, false, false, false, false, null, 126, null), style));
                }
            }
            return new ChatTextLayoutCache(list2, amount, idx, null);
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }
    }
}
