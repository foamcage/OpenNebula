package zip.nebula.client.ui.hud.core;

import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.powder.PowderSessionTracker;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public final class MacroHudComponents {

    public static final long TIMESTAMP = ColorKt.Color(4287328767L);

    public static final float FACTOR;

    public static final ProvidableCompositionLocal COMPOSITION_LOCAL =
        CompositionLocalKt.staticCompositionLocalOf(MacroHudComponents.Holder.INSTANCE);

    public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4293240139L);

    static {
        FACTOR = ComposeUnits.dp(270.0F);
    }

    public static final ProvidableCompositionLocal getCOMPOSITION_LOCAL() {
        return COMPOSITION_LOCAL;
    }

    public static final long getTIMESTAMP() {
        return TIMESTAMP;
    }

    public static final float resolveFactor() {
        return 0.0F;
    }

    public static final float resolveFactor(float floatVal) {
        return RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
    }

    static MacroStatsTracker.NamedEntry getPowderEntry(
        MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType
    ) {
        String label = PowderSessionTracker.INSTANCE.resolveLabelForHotmPowderType(hotmPowderType);
        return (MacroStatsTracker.NamedEntry) macroStatsTracker.getObservableMap().get(label);
    }

    static MacroStatsTracker.NamedEntry getProfitEntry(MacroStatsTracker macroStatsTracker) {
        return (MacroStatsTracker.NamedEntry) macroStatsTracker.getObservableMap().get("Profit");
    }

    public static final HudStat createText(String label, MacroStatsTracker.NamedEntry namedEntry) {
        return new HudStat(label, String.format("%,d", (long) namedEntry.getDistance()));
    }

    public static final HudStat resolveHR(String label, MacroStatsTracker.NamedEntry namedEntry) {
        return new HudStat(label + " / HR", String.format("%,.0f", namedEntry.getDistancePrimary()));
    }

    public static final HudStat resolveText(String label, MacroStatsTracker.NamedEntry namedEntry) {
        return new HudStat(
            label,
            String.format("%,d (%,.0f/h)", (long) namedEntry.getDistance(), namedEntry.getDistancePrimary())
        );
    }

    public static final HudStat createSessionTime(MacroStatsTracker macroStatsTracker) {
        return new HudStat("Session Time", macroStatsTracker.getText());
    }

    public static final HudStat resolveTarget() {
        HudLayoutRegistry.INSTANCE.getTimestampSecondary();
        Duration duration = SchedulerFeature.INSTANCE.getDuration();
        String formatted = duration != null ? NebulaRuntime.resolveTextExtra(KotlinStdlib.durationUnbox(duration)) : null;
        if (formatted == null) {
            formatted = "N/A";
        }
        boolean warning = duration != null
            && KotlinStdlib.durationInWholeSeconds(KotlinStdlib.durationUnbox(duration)) < 60L;
        return new HudStat("Next Break", formatted, warning);
    }

    public static final HudStat getState(SkillXpTracker.CombatOption combatOption) {
        SkillXpTracker.DataHolder dataHolder =
            (SkillXpTracker.DataHolder) SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
        if (dataHolder == null) {
            return new HudStat("Next Level", "N/A");
        }
        String value = dataHolder.getCountPrimary() >= combatOption.getCount()
            ? "Maxed"
            : dataHolder.resolveMax();
        return new HudStat("Next Level", value);
    }

    public static final HudStat resolveLevel(SkillXpTracker.CombatOption combatOption) {
        String label = combatOption.name() + " Level";
        SkillXpTracker.DataHolder dataHolder =
            (SkillXpTracker.DataHolder) SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
        if (dataHolder == null) {
            return new HudStat(label, "N/A");
        }
        String value = dataHolder.getCountPrimary() >= combatOption.getCount()
            ? combatOption.name() + " " + dataHolder.getCountPrimary()
            : dataHolder.resolveMaxPrimary();
        return new HudStat(label, value);
    }

    public static final float getFactor(SkillXpTracker.CombatOption combatOption) {
        SkillXpTracker.DataHolder dataHolder =
            (SkillXpTracker.DataHolder) SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
        if (dataHolder == null || dataHolder.getCountPrimary() >= dataHolder.getCombatOption().getCount()) {
            return 1.0F;
        }
        float denominator = RangesKt.coerceAtLeast(
            (float) (dataHolder.getDistancePrimary() + dataHolder.getUiStatePrimary()), 1.0F
        );
        return RangesKt.coerceIn((float) dataHolder.getUiStatePrimary() / denominator, 0.0F, 1.0F);
    }

    public static final HudStat rememberUiValue(
        MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer, int idx, int defaultFlags
    ) {
        composer.startReplaceGroup(-272159128);
        if ((defaultFlags & 2) != 0) {
            hotmPowderType = PowderSessionTracker.INSTANCE.getHotmPowderType();
        }
        String label = hotmPowderType.getLabel() + " Powder";
        boolean editMode = (Boolean) composer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
        if (editMode) {
            HudStat stat = new HudStat(label, "41,230");
            composer.endReplaceGroup();
            return stat;
        }
        MacroStatsTracker.NamedEntry entry = getPowderEntry(macroStatsTracker, hotmPowderType);
        long amount = entry != null ? (long) entry.getDistance() : 0L;
        HudStat stat = new HudStat(label, String.format("%,d", amount));
        composer.endReplaceGroup();
        return stat;
    }

    public static final HudStat rememberUiValue(MacroStatsTracker macroStatsTracker, Composer composer, int idx) {
        composer.startReplaceGroup(1599510696);
        boolean editMode = (Boolean) composer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
        if (editMode) {
            HudStat stat = new HudStat("Total Profit", "1.25M");
            composer.endReplaceGroup();
            return stat;
        }
        MacroStatsTracker.NamedEntry profit = getProfitEntry(macroStatsTracker);
        double total = profit != null ? profit.getDistance() : 0.0;
        HudStat stat = new HudStat("Total Profit", NebulaRuntime.computeText(Math.rint(total)));
        composer.endReplaceGroup();
        return stat;
    }

    public static final HudStat rememberUiValuePrimary(MacroStatsTracker macroStatsTracker, Composer composer, int idx) {
        composer.startReplaceGroup(-190462800);
        boolean editMode = (Boolean) composer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
        if (editMode) {
            HudStat stat = new HudStat("Profit", "1.25M (2.5M/h)");
            composer.endReplaceGroup();
            return stat;
        }
        MacroStatsTracker.NamedEntry profit = getProfitEntry(macroStatsTracker);
        double total = profit != null ? profit.getDistance() : 0.0;
        double rate = profit != null ? profit.getDistancePrimary() : 0.0;
        String formatted = NebulaRuntime.computeText(Math.rint(total))
            + " (" + NebulaRuntime.computeText(Math.rint(rate)) + "/h)";
        HudStat stat = new HudStat("Profit", formatted);
        composer.endReplaceGroup();
        return stat;
    }

    public static final HudStat rememberUiValuePrimary(
        MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer, int idx, int defaultFlags
    ) {
        composer.startReplaceGroup(889582568);
        if ((defaultFlags & 2) != 0) {
            hotmPowderType = PowderSessionTracker.INSTANCE.getHotmPowderType();
        }
        String label = hotmPowderType.getLabel() + " / HR";
        boolean editMode = (Boolean) composer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
        if (editMode) {
            HudStat stat = new HudStat(label, "40,112");
            composer.endReplaceGroup();
            return stat;
        }
        MacroStatsTracker.NamedEntry entry = getPowderEntry(macroStatsTracker, hotmPowderType);
        double rate = entry != null ? entry.getDistancePrimary() : 0.0;
        HudStat stat = new HudStat(label, String.format("%,.0f", rate));
        composer.endReplaceGroup();
        return stat;
    }

    public static final void renderSection(
        String str, String str2, Painter painter, String str3, long longVal, Function0 action,
        String str4, float floatVal, boolean flag, boolean flag2, Function3 content,
        Composer composer2, int idx, int changed, int defaultFlags
    ) {
        MacroHudSectionComponents.renderHudCardFrame(
            str, str2, painter, str3, longVal, action, str4, floatVal, flag, flag2,
            content, composer2, idx, changed, defaultFlags
        );
    }

    public static final void renderSection(
        Modifier modifier, float floatVal, float floatVal2, Function3 content, Composer composer2, int idx, int defaultFlags
    ) {
        MacroHudSectionComponents.renderFrostedPanel(modifier, floatVal, floatVal2, content, composer2, idx, defaultFlags);
    }

    public static final void renderSection(MacroStatsTracker macroStatsTracker, Composer composer2, int idx) {
        MacroHudStatComponents.renderProfitPerHour(macroStatsTracker, composer2, idx);
    }

    public static final void renderSection(
        String str, String str2, long longVal, Composer composer2, int idx, int defaultFlags
    ) {
        MacroHudStatComponents.renderHeroMetric(str, str2, longVal, composer2, idx, defaultFlags);
    }

    public static final void renderSection(float floatVal, String str, Composer composer2, int idx, int defaultFlags) {
        MacroHudStatComponents.renderProgressRow(floatVal, str, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer2, int idx
    ) {
        MacroHudStatComponents.renderPowderPerHour(macroStatsTracker, hotmPowderType, composer2, idx);
    }

    public static final void renderSectionPrimary(
        String str, String str2, long longVal, Composer composer2, int idx, int defaultFlags
    ) {
        MacroHudStatComponents.renderStatKeyValueRow(str, str2, longVal, composer2, idx, defaultFlags);
    }

    public static final void renderSectionSecondary(String str, Function3 content, Composer composer2, int idx) {
        MacroHudStatComponents.renderLabeledSection(str, content, composer2, idx);
    }

    public static final void renderSectionAlt(
        String str, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        MacroHudStatComponents.renderSectionLabel(str, modifier, composer2, idx, defaultFlags);
    }

    public static final void renderSectionExtra(List list, List list2, Composer composer2, int idx) {
        MacroHudStatComponents.renderTwoColumnStatGrid(list, list2, composer2, idx);
    }

    public static final Unit renderContent(String str, Function3 content, int idx, Composer composer, int changed) {
        renderSectionSecondary(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(float floatVal, int idx, Composer composer, int changed) {
        MacroHudSectionComponents.renderMacroWarningBanner(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        float floatVal, boolean flag, String str, Painter painter, String str2, String str3,
        Function0 action, String str4, Function3 content, boolean flag2, Composer composer2, int idx
    ) {
        return MacroHudSectionComponents.renderResizeWrapper(
            floatVal, flag, str, painter, str2, str3, action, str4, content, flag2, composer2, idx
        );
    }

    public static final Unit renderContent(
        String str, Painter painter, String str2, String str3, Function0 action, String str4,
        Function3 content, boolean flag, BoxScope boxScope, Composer composer, int idx
    ) {
        return MacroHudSectionComponents.renderCardInnerBody(
            str, painter, str2, str3, action, str4, content, flag, boxScope, composer, idx
        );
    }

    public static final Unit renderContent(
        String str, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSectionAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        String str, String str2, long longVal, int idx, int index, Composer composer, int changed
    ) {
        renderSectionPrimary(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        Modifier modifier, float floatVal, float floatVal2, Function3 content, int idx, int index, Composer composer, int changed
    ) {
        renderSection(modifier, floatVal, floatVal2, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        float floatVal, boolean flag, String str, Painter painter, String str2, String str3,
        Function0 action, String str4, Function3 content, boolean flag2, BoxScope boxScope2, Composer composer2, int idx
    ) {
        return MacroHudSectionComponents.renderCardOuterColumn(
            floatVal, flag, str, painter, str2, str3, action, str4, content, flag2, boxScope2, composer2, idx
        );
    }

    public static final Unit renderContent(
        String str, String str2, Painter painter, String str3, long longVal, Function0 action,
        String str4, float floatVal, boolean flag, boolean flag2, Function3 content,
        int idx, int index, int offset, Composer composer, int changed
    ) {
        renderSection(
            str, str2, painter, str3, longVal, action, str4, floatVal, flag, flag2, content, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index), offset
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(float floatVal, int idx, Composer composer, int changed) {
        MacroHudSectionComponents.renderMacroWarningBanner(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(
        String str, String str2, long longVal, int idx, int index, Composer composer, int changed
    ) {
        renderSection(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(float floatVal, int idx, Composer composer, int changed) {
        MacroHudSectionComponents.renderMacroWarningBanner(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(List list, List list2, int idx, Composer composer, int changed) {
        renderSectionExtra(list, list2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlternate(float floatVal, int idx, Composer composer, int changed) {
        MacroHudSectionComponents.renderMacroWarningBanner(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(MacroStatsTracker macroStatsTracker, int idx, Composer composer, int changed) {
        renderSection(macroStatsTracker, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, int idx, Composer composer, int changed
    ) {
        renderSection(macroStatsTracker, hotmPowderType, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        float floatVal, String str, int idx, int index, Composer composer, int changed
    ) {
        renderSection(floatVal, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        String str, Painter painter, String str2, Function0 action, String str3, int idx, Composer composer, int changed
    ) {
        MacroHudSectionComponents.renderCardHeader(
            str, painter, str2, action, str3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, int idx, Composer composer, int changed) {
        MacroHudStatComponents.renderBadgeChip(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
        HudStat hudStat, Horizontal horizontal, int idx, Composer composer, int changed
    ) {
        MacroHudStatComponents.renderStatCell(hudStat, horizontal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class Holder implements Function0 {

        public static final MacroHudComponents.Holder INSTANCE = new MacroHudComponents.Holder();

        public final long getTimestamp() {
            return MacroHudComponents.getTIMESTAMP();
        }

        @Override
        public Object invoke() {
            return ComposeGraphics.colorBox(this.getTimestamp());
        }
    }
}
