package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import java.util.List;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.mining.hotm.ui.HotmOrderReviewTabUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmPerkInspectorUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmPlanWidgetsUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmPlannerRootSectionUi;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;

/** Extracted helper routines for {@link HotmTreePlannerView}. */
public final class HotmTreePlannerViewSections {
    private HotmTreePlannerViewSections() {
    }

    @Composable
    public static void renderSectionEntry(
        HotmPlannerConfig hotmPlannerConfig,
        Function1 callback,
        Function1 callback2,
        Function0 action,
        Composer composer,
        int idx
    ) {
        HotmPlannerRootSectionUi.renderPlannerModalRoot(hotmPlannerConfig, callback, callback2, action, composer, idx);
    }

    @Composable
    public static void renderSectionAlt(
        HotmPlan hotmPlan,
        HotmSummaryCategory hotmSummaryCategory,
        List list,
        Function1 callback,
        Function1 callback2,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmOrderReviewTabUi.renderOrderReviewTab(hotmPlan, hotmSummaryCategory, list, callback, callback2, modifier, composer, idx, defaultFlags);
    }

    @Composable
    public static void processHotmPlan(
        HotmPlan hotmPlan,
        HotmPerkId hotmPerkId,
        boolean flag,
        String str,
        Function0 action,
        Function1 callback,
        Function1 callback2,
        Function2 block,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmPerkInspectorUi.renderPerkInspectorPanel(
            hotmPlan,
            hotmPerkId,
            flag,
            str,
            action,
            callback,
            callback2,
            block,
            modifier,
            composer,
            idx,
            defaultFlags
        );
    }

    @Composable
    public static void renderSection(
        String str,
        String str2,
        String str3,
        boolean flag,
        boolean flag2,
        boolean flag3,
        String str4,
        Function0 action,
        Function0 action2,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmPlanWidgetsUi.renderPlanLibraryCard(
            str,
            str2,
            str3,
            flag,
            flag2,
            flag3,
            str4,
            action,
            action2,
            composer,
            idx,
            defaultFlags
        );
    }

    @Composable
    public static void renderSection(
        HotmPlanSettingState hotmPlanSettingState,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmPlanWidgetsUi.renderPlanSettingWidget(hotmPlanSettingState, modifier, composer, idx, defaultFlags);
    }

    @Composable
    public static void renderSectionAlt(
        String str,
        TextStyle textStyle,
        long longVal,
        long longVal2,
        Modifier modifier,
        TextAlign textAlign,
        int idx,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        HotmPlanWidgetsUi.renderStyledText(str, textStyle, longVal, longVal2, modifier, textAlign, idx, composer, changed, defaultFlags);
    }
}
