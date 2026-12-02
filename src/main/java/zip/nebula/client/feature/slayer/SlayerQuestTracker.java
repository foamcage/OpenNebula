package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.slayer.core.RevenantBoss;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerCocoonWatcher;
import zip.nebula.client.feature.slayer.core.SlayerFireVeilHelper;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels.AtonedHorrorBoss;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels.BloodfiendBoss;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels.QuestBoss;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels.SlayerLine;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels.SlayerSection;
import zip.nebula.client.feature.slayer.roam.SlayerQuestModels;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomBoss;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlayerQuestTracker {
    private static final String LOG_TAG = "Quest Tracker";
    private static final String MISSING_INFO_WARNING =
        "Slayer info not visible on scoreboard or tab. In Hypixel's tab widget settings enable Slayer Widget or third column, then resume macro.";
    private static final int AUTO_SLAYER_FALLBACK_SLOT = 27;
    private static final long LAG_GRACE_MS = 300L;
    private static final int POLL_INTERVAL_MS = 100;
    private static final int MISSING_INFO_TIMEOUT_SECONDS = 5;
    private static final double POST_CANCEL_COOLDOWN_SECONDS = 1.5;
    private static final long WARNING_TOAST_MS = 10000L;

    public static final SlayerQuestTracker INSTANCE = new SlayerQuestTracker();
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(SlayerQuestStage.None);
    public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(0L);
    public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(0L);
    public static long timestamp;
    public static boolean active;
    public static boolean secondaryActive;
    public static boolean altActive;
    public static final Regex MATCH_PATTERN = new Regex("\u00bb Slay (\\d{1,3}(?:,\\d{3})*) Combat XP worth of (\\w+).");
    public static final Regex IV_PATTERN = new Regex("(I{1,3}|IV|V)$");
    public static final Regex ALT_MATCH_PATTERN = new Regex("\\(?([\\d,.]+k?)/([\\d,.]+k?)\\)?\\s+(?:C\\w+|K\\w+)", RegexOption.IGNORE_CASE);
    public static Instant instant = System.INSTANCE.now();
    public static boolean fallbackActive;
    public static boolean extraActive;
    public static Instant secondaryInstant;
    public static Instant altInstant;
    public static SlayerSection entry;
    public static SlayerSection secondaryEntry;
    public static boolean enabled = true;
    public static final Map<SlayerQuestStage, Set<SlayerQuestStage>> entries = MapsKt.mapOf(
        TuplesKt.to(SlayerQuestStage.None, SetsKt.setOf(SlayerQuestStage.Started)),
        TuplesKt.to(SlayerQuestStage.Started, SetsKt.setOf(SlayerQuestStage.BossSpawning, SlayerQuestStage.BossSpawned, SlayerQuestStage.None)),
        TuplesKt.to(SlayerQuestStage.BossSpawning, SetsKt.setOf(SlayerQuestStage.BossSpawned, SlayerQuestStage.Started, SlayerQuestStage.None)),
        TuplesKt.to(SlayerQuestStage.BossSpawned, SetsKt.setOf(SlayerQuestStage.BossSlain, SlayerQuestStage.None)),
        TuplesKt.to(SlayerQuestStage.BossSlain, SetsKt.setOf(SlayerQuestStage.None, SlayerQuestStage.Started))
    );

    public final void clearState() {
        snapshotStateMap.clear();
        this.updateEnabled();
    }

    public final boolean isSecondaryActive() {
        return secondaryActive;
    }

    public final boolean isActive() {
        return active;
    }

    public final void setActive(boolean flag) {
        active = flag;
    }

    public final boolean isAltActive() {
        return altActive && secondaryActive;
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final void setTimestamp(long longVal) {
        timestamp = longVal;
    }

    public final long getSecondaryUi() {
        State state = secondaryUiState;
        return ((Number) state.getValue()).longValue();
    }

    public final void setSecondaryUi(long longVal) {
        secondaryUiState.setValue(longVal);
    }

    public final long getAltUi() {
        State state = altUiState;
        return ((Number) state.getValue()).longValue();
    }

    private void updateAltUi(long longVal) {
        altUiState.setValue(longVal);
    }

    public final SlayerQuestStage getUiState() {
        State state = uiState;
        return (SlayerQuestStage) state.getValue();
    }

    private void updateUiState(SlayerQuestStage slayerQuestStage) {
        uiState.setValue(slayerQuestStage);
    }

    public final void updateAltInstant() {
        altInstant = null;
    }

    public final SkyblockRealm getOverworld() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
            ? SkyblockRealm.RIFT
            : SkyblockRealm.OVERWORLD;
    }

    public final SkyblockRealm getOverworldSecondary() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro instanceof AbstractSlayerMacro slayerMacro) {
            SkyblockRealm slayerDimension = slayerMacro.getSlayerDimension();
            if (slayerDimension != null) {
                return slayerDimension;
            }
        }
        return this.getOverworld();
    }

    public final SlayerQuestStage resolveNone(SkyblockRealm skyblockRealm) {
        if (skyblockRealm == this.getOverworldSecondary() && skyblockRealm == this.getOverworld()) {
            return this.getUiState();
        }
        return SlayerQuestStage.None;
    }

    public final int resolveSnapshotState(SkyblockRealm skyblockRealm) {
        QuestBoss questBoss = (QuestBoss) snapshotStateMap.get(skyblockRealm);
        return questBoss != null ? questBoss.getTier() : 0;
    }

    public final SlayerBossType resolveSnapshotStateSecondary(SkyblockRealm skyblockRealm) {
        QuestBoss questBoss = (QuestBoss) snapshotStateMap.get(skyblockRealm);
        return questBoss != null ? questBoss.getName() : null;
    }

    public final int getCount() {
        return this.resolveSnapshotState(this.getOverworldSecondary());
    }

    public final int getCountSecondary() {
        long total = this.getAltUi();
        if (total <= 0L) {
            return 0;
        }
        int percent = (int) ((double) this.getSecondaryUi() / (double) total * 100.0);
        return RangesKt.coerceAtMost(percent, 100);
    }

    public final SlayerBossType getRevenantHorror() {
        return this.resolveSnapshotStateSecondary(this.getOverworldSecondary());
    }

    public final SlayerBossMatcher getEntry() {
        return switch (this.getRevenantHorror()) {
            case RevenantHorror -> AtonedHorrorBoss.INSTANCE;
            case TarantulaBroodfather -> TarantulaBoss.INSTANCE;
            case SvenPackmaster -> RevenantBoss.INSTANCE;
            case VoidgloomSeraph -> VoidgloomBoss.INSTANCE;
            case RiftstalkerBloodfiend -> BloodfiendBoss.INSTANCE;
            case InfernoDemonlord -> BlazeDemonTracker.INSTANCE;
            case null -> null;
        };
    }

    public final boolean matchesSlayerQuestLine(SlayerQuestStage slayerQuestStage, String source) {
        SlayerQuestStage current = this.getUiState();
        Set<SlayerQuestStage> allowed = entries.get(current);
        if (allowed != null && !allowed.contains(slayerQuestStage)) {
            NebulaChatLogger.logText(
                LOG_TAG,
                "Rejected quest transition: " + current + " -> " + slayerQuestStage + " (from " + source + "; allowed=" + allowed + ")"
            );
            return false;
        }
        NebulaChatLogger.logText(LOG_TAG, "Quest transition: " + current + " -> " + slayerQuestStage + " (from " + source + ")");
        this.updateUiState(slayerQuestStage);
        return true;
    }

    public final void updateEnabled() {
        enabled = true;
        this.setSecondaryUi(0L);
        this.updateAltUi(0L);
        secondaryActive = true;
        altActive = false;
        fallbackActive = false;
        extraActive = false;
        secondaryInstant = null;
        altInstant = null;
        this.updateUiState(SlayerQuestStage.None);
        SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
        SlayerFireVeilHelper.INSTANCE.updateEntryCache();
        SlayerMinibossTracker.INSTANCE.clearState();
        SlayerCocoonWatcher.INSTANCE.updateActive();
        SlayerSpawnSoundWatcher.INSTANCE.updateEntryCache();
    }

    public final void updateExtraActive() {
        this.updateAltInstant();
        extraActive = fallbackActive && !SlayerCocoonWatcher.INSTANCE.isActive();
        SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
        SlayerMinibossTracker.INSTANCE.clearStateSecondary();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (message.contains(":")) {
            return;
        }
        if (message.contains("SLAYER QUEST FAILED!")) {
            this.handleQuestFailed();
            return;
        }
        if (message.contains("Your Slayer Quest has been cancelled!")) {
            this.handleQuestCancelled();
            return;
        }
        if (this.getOverworldSecondary() != this.getOverworld()) {
            return;
        }
        this.handleActiveRealmChatMessage(message);
    }

    private void handleQuestFailed() {
        NebulaChatLogger.logText(LOG_TAG, "Boss failed");
        this.updateExtraActive();
        this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-failed");
        secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(POST_CANCEL_COOLDOWN_SECONDS, DurationUnit.SECONDS));
        new PlayerInteractionEvent.SecondaryVariant().postEvent();
    }

    private void handleQuestCancelled() {
        NebulaChatLogger.logText(LOG_TAG, "Boss quest cancelled");
        snapshotStateMap.remove(this.getOverworld());
        this.updateEnabled();
        secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(POST_CANCEL_COOLDOWN_SECONDS, DurationUnit.SECONDS));
    }

    private void handleActiveRealmChatMessage(String message) {
        if (message.startsWith("SLAYER QUEST COMPLETE!")) {
            this.handleAutoQuestComplete();
            return;
        }
        boolean manualFinish = message.startsWith("NICE! SLAYER BOSS SLAIN!")
            || StringsKt.removePrefix(message, "\u00bb ").startsWith("Talk to Maddox to claim your");
        if (manualFinish) {
            this.handleManualQuestComplete();
            return;
        }
        if (MATCH_PATTERN.matches(message) || Objects.equals(message, "SLAYER QUEST STARTED!")) {
            this.handleQuestStarted();
        }
    }

    private void handleAutoQuestComplete() {
        if (SlayerCocoonWatcher.INSTANCE.isActive()) {
            NebulaChatLogger.logText(LOG_TAG, "Suppressed quest finish during cocoon, only marking receivedQuestCompletionMessage");
            active = true;
            return;
        }
        this.onSlayerChatMessage("chat-quest-complete");
        this.updateExtraActive();
        if (!altActive && !SlayerMaddoxNavigator.INSTANCE.isRunning()) {
            secondaryActive = true;
            altActive = true;
        }
        NebulaChatLogger.logText(LOG_TAG, "Boss quest finished (auto slayer: " + secondaryActive + ")");
        this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-complete");
        active = true;
        new PlayerInteractionEvent.InternalVariant().postEvent();
    }

    private void handleManualQuestComplete() {
        if (SlayerCocoonWatcher.INSTANCE.isActive()) {
            NebulaChatLogger.logText(LOG_TAG, "Suppressed quest finish (no auto) during cocoon, only marking receivedQuestCompletionMessage");
            active = true;
            return;
        }
        this.onSlayerChatMessage("chat-quest-complete-no-auto");
        this.updateExtraActive();
        secondaryActive = false;
        altActive = true;
        NebulaChatLogger.logText(LOG_TAG, "Boss quest finished (auto slayer: " + secondaryActive + ")");
        active = true;
        this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-complete-no-auto");
        new PlayerInteractionEvent.InternalVariant().postEvent();
    }

    private void handleQuestStarted() {
        NebulaChatLogger.logText(LOG_TAG, "Boss quest started");
        if (this.matchesSlayerQuestLine(SlayerQuestStage.Started, "chat-quest-start")) {
            this.updateExtraActive();
            this.setSecondaryUi(0L);
            this.updateAltUi(0L);
            new PlayerInteractionEvent.ExtendedVariant().postEvent();
        }
    }

    private void onSlayerChatMessage(String source) {
        if (this.getUiState() == SlayerQuestStage.BossSpawned && this.matchesSlayerQuestLine(SlayerQuestStage.BossSlain, source)) {
            LivingEntity boss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
            NebulaChatLogger.logText(LOG_TAG, "Boss slain from " + source + ", entity death not seen");
            new PlayerInteractionEvent.EntityAttack(boss != null ? boss.position() : null, boss).postEvent();
        }
    }

    @Subscribe
    public final void onDirectVariant(PlayerInteractionEvent.DirectVariant directVariant) {
        if (directVariant.isEnabled()) {
            active = false;
        }
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        enabled = true;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateEnabled();
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (tabListUpdateEvent.isState()) {
            enabled = true;
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Instant now = System.INSTANCE.now();
        if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, instant), DurationKt.toDuration(POLL_INTERVAL_MS, DurationUnit.MILLISECONDS)) >= 0) {
            instant = now;
            this.pollScoreboardAndTabList();
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
        if (!inventory.getText().endsWith("Slayer")) {
            return;
        }
        Pair<Integer, ItemStack> autoSlayerPair = SkyBlockMenuHelper.INSTANCE.resolvePair(inventory, new String[]{"Auto-Slayer"});
        if (autoSlayerPair == null) {
            ItemStack fallbackStack = (ItemStack) inventory.getLookupMap().get(AUTO_SLAYER_FALLBACK_SLOT);
            if (fallbackStack != null && Objects.equals(fallbackStack.getItem(), Items.STAINED_GLASS_PANE.black())) {
                secondaryActive = false;
                altActive = true;
                NebulaChatLogger.logText(LOG_TAG, "Auto Slayer: false. Found in Maddox menu");
            }
            return;
        }
        ItemStack iconStack = autoSlayerPair.getSecond();
        if (iconStack.getItem() instanceof DyeItem) {
            DyeColor dyeColor = SkyBlockItemUtils.resolveDyeColor(iconStack);
            secondaryActive = dyeColor == DyeColor.LIME;
            NebulaChatLogger.logText(LOG_TAG, "Auto Slayer: " + secondaryActive + ". Found in Maddox menu");
            altActive = true;
        }
    }

    private void pollScoreboardAndTabList() {
        if (enabled) {
            enabled = false;
            entry = SlayerQuestModels.parseQuestScoreboard(TabListStateTracker.INSTANCE.getSecondaryItems(), "Slayer Quest");
            secondaryEntry = SlayerQuestModels.parseQuestScoreboard(SlayerQuestModels.extractTabSlayerLines(), "Slayer:");
        }
        Instant cooldownUntil = secondaryInstant;
        if (cooldownUntil != null && System.INSTANCE.now().compareTo(cooldownUntil) < 0) {
            altInstant = null;
            return;
        }
        if (this.getOverworldSecondary() != this.getOverworld()) {
            this.syncInactiveRealmSection();
            return;
        }
        if (this.matchesQuestState(entry, "scoreboard") || this.matchesQuestState(secondaryEntry, "tablist")) {
            altInstant = null;
            return;
        }
        if (ServerTickTracker.INSTANCE.hasReceivedPing() && ServerTickTracker.INSTANCE.isLaggingOverMs(LAG_GRACE_MS)) {
            altInstant = null;
            return;
        }
        this.handleMissingQuestVisibility();
    }

    private void syncInactiveRealmSection() {
        SlayerSection activeSection = entry != null ? entry : secondaryEntry;
        this.updateEntry(activeSection);
        if (this.getUiState() != SlayerQuestStage.None) {
            this.updateEnabled();
        }
        altInstant = null;
    }

    private void handleMissingQuestVisibility() {
        if (this.getUiState() != SlayerQuestStage.None) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            AbstractSlayerMacro slayerMacro = activeMacro instanceof AbstractSlayerMacro m ? m : null;
            boolean timedOut = altInstant != null
                && KotlinStdlib.durationCompare(
                    KotlinStdlib.instantMinus(System.INSTANCE.now(), altInstant),
                    DurationKt.toDuration(MISSING_INFO_TIMEOUT_SECONDS, DurationUnit.SECONDS)
                ) >= 0;
            if (slayerMacro == null || (!slayerMacro.isPaused() && !SlayerMaddoxNavigator.INSTANCE.isRunning() && timedOut)) {
                this.matchesSlayerQuestLine(SlayerQuestStage.None, "scoreboard-fallback");
            }
        }
        this.checkMissingSlayerInfoPause();
    }

    private void checkMissingSlayerInfoPause() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (!(activeMacro instanceof AbstractSlayerMacro slayerMacro)) {
            altInstant = null;
            return;
        }
        if (slayerMacro.isPaused() || SlayerMaddoxNavigator.INSTANCE.isRunning()) {
            altInstant = null;
            return;
        }
        Instant now = System.INSTANCE.now();
        Instant missingSince = altInstant;
        if (missingSince == null) {
            altInstant = now;
            return;
        }
        if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, missingSince), DurationKt.toDuration(MISSING_INFO_TIMEOUT_SECONDS, DurationUnit.SECONDS)) >= 0) {
            altInstant = null;
            slayerMacro.pause(MacroInterruptType.MISSING_SLAYER_INFO);
            NebulaChatLogger.processTextPrimary(slayerMacro.getMacroName(), MISSING_INFO_WARNING);
            ToastNotificationManager.showToastWithDefaults(
                ToastNotificationManager.INSTANCE,
                slayerMacro.getMacroName(),
                MISSING_INFO_WARNING,
                NotificationSeverity.WARNING,
                WARNING_TOAST_MS,
                null,
                16,
                null
            );
            DesktopNotificationService.INSTANCE.processText(slayerMacro.getMacroName(), MISSING_INFO_WARNING);
        }
    }

    private boolean matchesQuestState(SlayerSection slayerSection, String source) {
        if (slayerSection == null) {
            return false;
        }
        this.updateEntry(slayerSection);
        SlayerBossType boss = slayerSection.getBoss();
        if ((boss != null ? boss.getSkyblockRealm() : null) != this.getOverworldSecondary()) {
            return true;
        }
        for (SlayerLine line : slayerSection.getLines()) {
            this.applySectionLine(line, source);
        }
        return true;
    }

    private void applySectionLine(SlayerLine line, String source) {
        Pair<Long, Long> progress = line.getProgress();
        if (progress != null) {
            this.setSecondaryUi(progress.getFirst());
            this.updateAltUi(progress.getSecond());
            if (this.getUiState() == SlayerQuestStage.None && this.matchesSlayerQuestLine(SlayerQuestStage.Started, source)) {
                active = false;
                new PlayerInteractionEvent.ExtendedVariant().postEvent();
            }
            fallbackActive = false;
            extraActive = false;
            return;
        }
        if (line.isSlayBoss()) {
            this.applySlayBossLine(source);
            return;
        }
        if (line.isBossSlain()) {
            this.applyBossSlainLine(source);
        }
    }

    private void applySlayBossLine(String source) {
        if (SlayerCocoonWatcher.INSTANCE.isActive()) {
            return;
        }
        if (extraActive) {
            NebulaChatLogger.logText(LOG_TAG, "Suppressed BossSpawning from " + source + " \u2014 waiting for 'Slay the boss!' to clear after previous kill");
        } else if (this.matchesSlayerQuestLine(SlayerQuestStage.BossSpawned, source)) {
            new PlayerInteractionEvent.DirectVariant(true, false, 2, null).postEvent();
            NebulaChatLogger.logText(LOG_TAG, "Boss spawning from " + source);
        }
        fallbackActive = true;
    }

    private void applyBossSlainLine(String source) {
        if (this.getUiState() == SlayerQuestStage.BossSpawned) {
            LivingEntity bossEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
            if ((bossEntity == null || MobHeadTextureUtil.matchesEntityPrimary(bossEntity))
                && this.matchesSlayerQuestLine(SlayerQuestStage.BossSlain, source)) {
                new PlayerInteractionEvent.EntityAttack(null, null, 3, null).postEvent();
                this.updateExtraActive();
                NebulaChatLogger.logText(LOG_TAG, "Boss slain from " + source);
            }
        }
        fallbackActive = false;
        extraActive = false;
    }

    private void updateEntry(SlayerSection slayerSection) {
        if (slayerSection == null || slayerSection.getBoss() == null) {
            return;
        }
        SlayerBossType boss = slayerSection.getBoss();
        QuestBoss questBoss = new QuestBoss(boss, slayerSection.getTier());
        if (!Objects.equals(snapshotStateMap.get(boss.getSkyblockRealm()), questBoss)) {
            snapshotStateMap.put(boss.getSkyblockRealm(), questBoss);
        }
    }
}
