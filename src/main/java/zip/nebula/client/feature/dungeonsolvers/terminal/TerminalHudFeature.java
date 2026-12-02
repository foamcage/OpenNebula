package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonSectionCompletionEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.TerminalMelodyTracker;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.TerminalSectionHudOverlay;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TerminalHudFeature implements FeatureBase, SettingsOwner {
    public static final TerminalHudFeature INSTANCE = new TerminalHudFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(TerminalHudFeature.class, "sectionHud", "getSectionHud()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "detailedHud", "getDetailedHud()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "melodyHud", "getMelodyHud()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "titleMode", "getTitleMode()I", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "titleTypes", "getTitleTypes()[I", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "ownTitlesOnly", "getOwnTitlesOnly()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "titleFormat", "getTitleFormat()Ljava/lang/String;", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "subtitle", "getSubtitle()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "clickSound", "getClickSound()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "completionSound", "getCompletionSound()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "melodyAnnounce", "getMelodyAnnounce()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "melodyMessage", "getMelodyMessage()Ljava/lang/String;", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "melodyProgress", "getMelodyProgress()Z", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "progressFormat", "getProgressFormat()I", 0),
        new PropertyReference1Impl(TerminalHudFeature.class, "compactMessages", "getCompactMessages()I", 0)
    };
    public static final SettingCategory terminalQolCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Terminal QoL", null, 2, null
    );
    public static final List<HudPanelEntry> ITEMS;
    public static final ToggleSetting sectionHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Terminal Section HUD", null, null, null, 28, null
    );
    public static final ToggleSetting detailedHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Detailed Terminal HUD", null, () -> !INSTANCE.getSectionHud(), null, 20, null
    );
    public static final ToggleSetting melodyHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Teammate Melody HUD", null, null, null, 28, null
    );
    public static final DropdownSetting titleModeDelegate;
    public static final OrderableMultiSelectSetting titleTypesDelegate;
    public static final ToggleSetting ownTitlesOnlySetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Customize Own Titles Only", null, () -> INSTANCE.getTitleMode() != 1, null, 20, null
    );
    public static final TextSetting titleFormatSetting = FeatureBase.textSettingWithDefaults(
        INSTANCE, "{name}: {type} {current}/{total}", "Terminal Title Format",
        "Placeholders: {name}, {action}, {type}, {current}, {total}.",
        0, () -> INSTANCE.getTitleMode() != 1, null, 40, null
    );
    public static final ToggleSetting subtitleSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Terminal Title As Subtitle", null, () -> INSTANCE.getTitleMode() != 1, null, 20, null
    );
    public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, () -> INSTANCE.getTitleMode() != 1, null, 324, null
    );
    public static final ToggleSetting clickSoundSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Terminal Click Sound", null, null, null, 28, null
    );
    public static final ToggleSetting completionSoundSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Terminal Completion Sound", null, null, null, 28, null
    );
    public static final ToggleSetting melodyAnnounceSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Announce Melody", "Send a party message when opening Melody.", null, null, 24, null
    );
    public static final TextSetting melodyMessageSetting = FeatureBase.textSettingWithDefaults(
        INSTANCE, "Melody", "Melody Opening Message", null, 0, () -> !INSTANCE.getMelodyAnnounce(), null, 44, null
    );
    public static final ToggleSetting melodyProgressSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Announce Melody Progress", null, () -> !INSTANCE.getMelodyAnnounce(), null, 20, null
    );
    public static final DropdownSetting progressFormatDelegate;
    public static final DropdownSetting compactMessagesDelegate;
    public static final TerminalMelodyTracker melodyProgressTracker = new TerminalMelodyTracker();
    public static final TerminalMelodyTracker.TimingTracker terminalTimingTracker = new TerminalMelodyTracker.TimingTracker();
    public static final Regex MATCH_REGEX = new Regex("^Party > (?:\\[[^]]+] )?(\\w{1,16}): (.+)$");
    private static final Regex COLOR_CODE_REGEX = new Regex("&([0-9a-fk-or])", RegexOption.IGNORE_CASE);
    private static final List<String> COMPLETION_TYPES = CollectionsKt.listOf(new String[]{"terminal", "lever", "device"});
    public static final List<Long> ACTIVE_ITEMS = new ArrayList<>();
    public static long lastTimestamp = -1L;

    static {
        ITEMS = CollectionsKt.listOf(
            new HudPanelEntry[]{
                new HudPanelEntry(
                    "Terminal Section",
                    INSTANCE::getSectionHud,
                    TerminalSolverFeature.INSTANCE::shouldTerminalSolverNext,
                    TerminalSectionHudOverlay.INSTANCE.getComposableContent()
                ),
                new HudPanelEntry(
                    "Terminal Melody",
                    INSTANCE::getMelodyHud,
                    () -> TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext() && !INSTANCE.getItems().isEmpty(),
                    TerminalSectionHudOverlay.INSTANCE.getActiveComposableContent()
                )
            }
        );
        titleModeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Terminal Completion Titles", null, new String[]{"Vanilla", "Custom", "Hide All", "Only Own"},
            null, null, 52, null
        );
        titleTypesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE, new int[]{0, 1, 2}, "Completion Title Types", null, new String[]{"Terminal", "Lever", "Device"},
            null, () -> INSTANCE.getTitleMode() == 0, null, 84, null
        );
        progressFormatDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Melody Progress Format", null, new String[]{"Fraction", "Percent"},
            () -> !INSTANCE.getMelodyAnnounce(), null, 36, null
        );
        compactMessagesDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Melody Party Messages", null, new String[]{"Normal", "Compact", "Hide"},
            null, null, 52, null
        );
    }

    @Subscribe
    public final void onDungeonSectionCompletionEvent(DungeonSectionCompletionEvent event) {
        if (!Objects.equals(event.getType(), "terminal")) {
            return;
        }
        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        melodyProgressTracker.markCompleted(event.getName(), nowMs);

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || !MobHeadTextureUtil.matchesPlayerPrimary(player, event.getName())) {
            return;
        }
        this.announceProgressStep(terminalTimingTracker.resolveCurrentCompletion(nowMs));
        CollectionsKt.removeAll(ACTIVE_ITEMS, (Function1) num -> nowMs - KotlinReflectBridge.unboxLong(num) > 5000L);
        if (!ACTIVE_ITEMS.isEmpty()) {
            ACTIVE_ITEMS.remove(0);
            return;
        }
        TerminalStateTracker altSession = TerminalSolverFeature.INSTANCE.getTerminalSessionAlt();
        if (altSession != null && altSession.getFirstClickAtMs() != null) {
            lastTimestamp = altSession.getOpenedAtMs();
        }
        this.playCompletionSoundIfEnabled();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateSectionHudNow();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            return;
        }
        Integer floor = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
        if (floor == null || floor != 7) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (Objects.equals(text, "[BOSS] Goldor: Who dares trespass into my domain?")) {
            this.updateSectionHudNow();
        }
        if (!TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
            return;
        }
        if (Objects.equals(text, "The Core entrance is opening!")) {
            melodyProgressTracker.reset();
            terminalTimingTracker.reset();
            return;
        }
        this.handlePartyMelodyChat(receive, text);
    }

    private void handlePartyMelodyChat(ChatEvent.Receive receive, String text) {
        MatchResult match = MATCH_REGEX.matchEntire(text);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        String sender = groups.get(1);
        MelodyPlayer updated = melodyProgressTracker.resolveTerminalProgress(
            sender, groups.get(2), TerminalSolverFeature.INSTANCE.getTerminalSolver()
        );
        if (updated == null || updated.getProgress() == null || this.getCompactMessages() == 0) {
            return;
        }
        receive.cancel();
        if (this.getCompactMessages() == 1) {
            String prefix = "Melody \u2022 " + sender + ":";
            NebulaChatLogger.processTextDirect(prefix);
            NebulaChatLogger.processTextExtended(prefix + " " + updated.getProgress());
        }
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        this.handleOverlayTitle(subTitle, subTitle.getText());
    }

    @Subscribe
    public final void onTitle(OverlayTitleEvent.Title title) {
        this.handleOverlayTitle(title, title.getText());
    }

    private void handleOverlayTitle(OverlayTitleEvent event, Component component) {
        if (!TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext() || this.getTitleMode() == 0) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(component.getString());
        MatchResult match = DungeonBossPhaseTracker.INSTANCE.getPATTERN().matchEntire(text);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        String playerName = groups.get(1);
        String type = groups.get(3);
        if (!ArraysKt.contains(this.getTitleTypes(), COMPLETION_TYPES.indexOf(type))) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean isOwn = player != null && MobHeadTextureUtil.matchesPlayerPrimary(player, playerName);
        int mode = this.getTitleMode();
        if (mode == 3) {
            if (!isOwn) {
                event.cancel();
            }
            return;
        }
        if (mode == 1 && this.getOwnTitlesOnly() && !isOwn) {
            return;
        }
        event.cancel();
        if (mode == 1) {
            String formatted = formatCustomTitle(this.getTitleFormat(), playerName, groups.get(2), type, groups.get(4), groups.get(5));
            ScreenTitleManager.showTitleDefault(
                ScreenTitleManager.INSTANCE, this, formatted,
                this.getSubtitle() ? ScreenTitleManager.TitlePosition.BELOW : ScreenTitleManager.TitlePosition.ABOVE,
                40, this.getTextSize().floatValue(), -1, false, null, 192, null
            );
        }
    }

    private static String formatCustomTitle(
        String template,
        String name,
        String action,
        String type,
        String current,
        String total
    ) {
        String replaced = KotlinStdlib.replaceString(
            KotlinStdlib.replaceString(
                KotlinStdlib.replaceString(
                    KotlinStdlib.replaceString(template, "{name}", name, false, 4),
                    "{action}", action, false, 4
                ),
                "{type}", type, false, 4
            ),
            "{current}", current, false, 4
        ).replace("{total}", total);
        return COLOR_CODE_REGEX.replace(replaced, "\u00a7$1");
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (this.getTitleMode() != 1 || !TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
            ScreenTitleManager.INSTANCE.removeTitle(this);
        }
        if (TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
            melodyProgressTracker.pruneExpired(TerminalSolverFeature.INSTANCE.getTerminalSolver());
        } else {
            melodyProgressTracker.reset();
            terminalTimingTracker.reset();
        }
    }

    public final void setTerminalSession(TerminalStateTracker tracker) {
        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        if (terminalTimingTracker.onSessionOpened(tracker, nowMs) && this.getMelodyAnnounce()) {
            NebulaChatLogger.valueWithDefaults("/pc " + StringsKt.take(this.getMelodyMessage(), 100), false, 2, null);
        }
    }

    public final void setTerminalSessionNow(TerminalStateTracker tracker) {
        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        this.announceProgressStep(terminalTimingTracker.resolveCompletion(nowMs, tracker.getOpenedAtMs()));
        if (tracker.getOpenedAtMs() != lastTimestamp) {
            ACTIVE_ITEMS.add(nowMs);
            this.playCompletionSoundIfEnabled();
        }
    }

    public final void handleTerminalSession(TerminalStateTracker tracker, TerminalSolution solution) {
        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        this.announceProgressStep(terminalTimingTracker.resolveStep(tracker, solution, nowMs));
    }

    private void announceProgressStep(TerminalMelodyTracker.MelodyProgressStep step) {
        if (!this.getMelodyAnnounce() || !this.getMelodyProgress() || step == null) {
            return;
        }
        String text = this.getProgressFormat() == 0
            ? step.current() + "/" + step.total()
            : (step.current() * 100 / step.total()) + "%";
        NebulaChatLogger.valueWithDefaults("/pc Melody " + text, false, 2, null);
    }

    private void playCompletionSoundIfEnabled() {
        if (!this.getCompletionSound()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.5F);
        }
    }

    public final void updateSectionHudNow() {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        melodyProgressTracker.reset();
        terminalTimingTracker.reset();
        ACTIVE_ITEMS.clear();
        lastTimestamp = -1L;
    }

    public final List<MelodyPlayer> getItems() {
        return melodyProgressTracker.getItems();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return terminalQolCategory;
    }

    @Override
    public List<HudPanelEntry> getFeatureSettings() {
        return ITEMS;
    }

    public final boolean getSectionHud() {
        return (Boolean) sectionHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean getDetailedHud() {
        return (Boolean) detailedHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final boolean getMelodyHud() {
        return (Boolean) melodyHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private int getTitleMode() {
        return ((Number) titleModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private int[] getTitleTypes() {
        return (int[]) titleTypesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getOwnTitlesOnly() {
        return (Boolean) ownTitlesOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private String getTitleFormat() {
        return (String) titleFormatSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private boolean getSubtitle() {
        return (Boolean) subtitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Number getTextSize() {
        return (Number) textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public final boolean getClickSound() {
        return (Boolean) clickSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private boolean getCompletionSound() {
        return (Boolean) completionSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private boolean getMelodyAnnounce() {
        return (Boolean) melodyAnnounceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    private String getMelodyMessage() {
        return (String) melodyMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    private boolean getMelodyProgress() {
        return (Boolean) melodyProgressSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    private int getProgressFormat() {
        return ((Number) progressFormatDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14])).intValue();
    }

    private int getCompactMessages() {
        return ((Number) compactMessagesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15])).intValue();
    }
}
