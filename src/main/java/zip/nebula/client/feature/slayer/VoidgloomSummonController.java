package zip.nebula.client.feature.slayer;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;

public final class VoidgloomSummonController {
    private static final String TAG_BOSS_WEAPON = "slayer-killingbossweapon";
    private static final String TAG_MOBS_WEAPON = "slayer-killingmobsweapon";
    private static final String TAG_SUMMONS = "slayer-voidgloom-summons";
    private static final String TAG_RAGNAROCK = "slayer-voidgloom-ragnarock";
    private static final String TAG_KATANA = "slayer-voidgloom-katana";
    private static final String TAG_CLOAK = "slayer-voidgloom-cloak";

    public static final VoidgloomSummonController INSTANCE = new VoidgloomSummonController();
    public static final List<String> items = CollectionsKt.listOf(new String[]{"TERMINATOR", "JUJU_SHORTBOW"});
    public static final List<String> secondaryItems = CollectionsKt.listOf(new String[]{"SUMMONING_RING", "NECROMANCER_SWORD", "REAPER_SCYTHE"});
    public static final List<String> altItems = CollectionsKt.listOf(new String[]{"VORPAL_KATANA", "VOIDEDGE_KATANA", "ATOMSPLIT_KATANA"});
    public static final Regex MATCH_PATTERN = new Regex("This ability is on cooldown for (\\d+)s\\.");
    public static final Regex ALT_MATCH_PATTERN = new Regex("Ragnarock was cancelled due to (?:being hit|taking damage)!");
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
    public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(
        DurationKt.toDuration(4, DurationUnit.SECONDS),
        DurationKt.toDuration(500, DurationUnit.MILLISECONDS)
    );
    public static long timestamp;
    public static Long secondaryTimestamp;
    public static Long altTimestamp;
    public static Long fallbackTimestamp;
    public static boolean active;
    public static Long extraTimestamp;
    public static Long auxTimestamp;
    public static boolean secondaryActive;

    public Regex getMATCH_PATTERN() { return MATCH_PATTERN; }
    public boolean isSlayerVoidgloom() { return HotbarSlotStack.INSTANCE.isText(TAG_SUMMONS); }
    public boolean isSlayerVoidgloomSecondary() { return HotbarSlotStack.INSTANCE.isText(TAG_RAGNAROCK); }
    public boolean isSecondaryActive() { return secondaryActive; }
    public Integer getItems() { return SkyBlockMenuHelper.INSTANCE.findCount(items); }
    public Integer getSecondaryItems() { return SkyBlockMenuHelper.INSTANCE.findCount(secondaryItems); }
    public Integer getRagnarockAxe() { return SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"RAGNAROCK_AXE"}); }
    public Integer getWitherCloak() { return SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"WITHER_CLOAK"}); }
    private Integer findKatanaSlot() { return SkyBlockMenuHelper.INSTANCE.findCount(altItems); }

    public boolean isSummonReady() {
        return this.isSlayerVoidgloom()
            || this.isSlayerVoidgloomSecondary()
            || HotbarSlotStack.INSTANCE.isText(TAG_KATANA)
            || HotbarSlotStack.INSTANCE.isText(TAG_CLOAK);
    }

    public boolean isSummonReadySecondary() {
        return this.isSummonReady() || ActionLockRegistry.INSTANCE.isAnyLockActive();
    }

    public boolean isExtraTimestamp() {
        return extraTimestamp != null && ServerTickClock.INSTANCE.getTimestampAlt() - extraTimestamp <= 40L;
    }

    public Integer getCount() {
        return VoidgloomSlayerMacroFeature.INSTANCE.isMacroReady() ? this.getItems() : null;
    }

    public boolean shouldAuxTimestamp(long targetTick) {
        return this.getWitherCloak() != null && (auxTimestamp == null || targetTick >= auxTimestamp);
    }

    public void setSlayerKillingbossweapon(int slotIdx) {
        if (this.isSummonReadySecondary() || HotbarSlotStack.INSTANCE.isCount(slotIdx, TAG_BOSS_WEAPON)) {
            return;
        }
        if (!HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty() && !HotbarSlotStack.INSTANCE.isTextPrimary(TAG_BOSS_WEAPON)) {
            return;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slotIdx, TAG_BOSS_WEAPON, null, 4, null);
        String itemId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(slotIdx));
        String displayId = itemId.isEmpty() ? "-" : itemId;
        NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Base slot -> " + slotIdx + " (" + displayId + ")");
    }

    public void updateSlayerKillingmobsweapon() {
        if (HotbarSlotStack.INSTANCE.isText(TAG_MOBS_WEAPON)) {
            HotbarSlotStack.INSTANCE.applyText(TAG_MOBS_WEAPON);
        }
    }

    public boolean canHandleCount(int slotIdx, String tag) {
        return HotbarSlotStack.INSTANCE.isCount(slotIdx, tag)
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == slotIdx
            && !HotbarSwapManager.INSTANCE.isState();
    }

    public static boolean invokeWithDefaults(VoidgloomSummonController controller, int slotIdx, String tag, int mask, Object marker) {
        if ((mask & 2) != 0) {
            tag = TAG_BOSS_WEAPON;
        }
        return controller.canHandleCount(slotIdx, tag);
    }

    public boolean isSlayerKillingbossweapon() {
        return !this.isSummonReadySecondary() && HotbarSlotStack.INSTANCE.isTextPrimary(TAG_BOSS_WEAPON);
    }

    public boolean isSummonReadyAlt() {
        Integer summonSlot = this.getSecondaryItems();
        if (summonSlot == null || VoidgloomBossTracker.INSTANCE.isEnabled() || ServerTickClock.INSTANCE.getTimestampAlt() < timestamp) {
            return false;
        }
        Integer manaCost = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(summonSlot), false, 1, null);
        if (manaCost != null && ActionBarStatsParser.INSTANCE.isCount(manaCost)) {
            timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 100L;
            NebulaChatLogger.logText(
                VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                "Summons on hold: " + ActionBarStatsParser.INSTANCE.getCountPrimary() + " mana for a cost of " + manaCost
            );
            return false;
        }
        NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summoning with slot " + summonSlot);
        this.pushTemporarySlotUse(summonSlot, TAG_SUMMONS, VoidgloomSummonController::resolveVoidgloomSummon);
        return true;
    }

    public boolean isSummonReadyFallback() {
        Integer katanaSlot = this.findKatanaSlot();
        if (katanaSlot == null) {
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null) || JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
            return false;
        }
        this.pushTemporarySlotUse(katanaSlot, TAG_KATANA, VoidgloomSummonController::resolveVoidgloomSummonSecondary);
        return true;
    }

    public boolean isSummonReadyExtra() {
        if (this.isSummonReadySecondary()) {
            return false;
        }
        Integer katanaSlot = this.findKatanaSlot();
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        if (katanaSlot == null || katanaSlot != selectedSlot || !CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) {
            return false;
        }
        return this.castSoulcryRightClick();
    }

    public boolean isSummonReadyAuxiliary() {
        Integer axeSlot = this.getRagnarockAxe();
        Long laserRemaining = VoidgloomLaserTracker.INSTANCE.getTimestamp();
        if (axeSlot == null || laserRemaining == null) {
            return false;
        }
        if ((fallbackTimestamp != null && ServerTickClock.INSTANCE.getTimestampAlt() < fallbackTimestamp) || laserRemaining < 80L) {
            return false;
        }
        Integer manaCost = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(axeSlot), false, 1, null);
        if (manaCost != null && ActionBarStatsParser.INSTANCE.isCount(manaCost)) {
            if (!active) {
                NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock skipped, not enough mana for " + manaCost);
            }
            active = true;
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, axeSlot, TAG_RAGNAROCK, null, 4, null);
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Ragnarock: taking the axe from slot " + axeSlot + " (" + laserRemaining + "t until it must be active)"
        );
        return true;
    }

    public void updateVoidgloomSummon() {
        Integer cloakSlot = this.getWitherCloak();
        if (cloakSlot == null || this.isExtraTimestamp() || ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return;
        }
        if (this.isSummonReady() && !this.isSlayerVoidgloomSecondary()) {
            return;
        }
        if (this.isSlayerVoidgloomSecondary()) {
            this.abortRagnarock("the hand is needed for the cloak");
        }
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            secondaryActive ? "Cloak: turning Creeper Veil off" : "Cloak: casting Creeper Veil"
        );
        this.pushTemporarySlotUse(cloakSlot, TAG_CLOAK, VoidgloomSummonController::resolveExtraTimestamp);
    }

    public void updateVoidgloomSummonSecondary() {
        if (!this.isSlayerVoidgloomSecondary()) {
            return;
        }
        Long laserRemaining = VoidgloomLaserTracker.INSTANCE.getTimestamp();
        Integer axeSlot = this.getRagnarockAxe();
        boolean holdingAxe = axeSlot != null && this.canHandleCount(axeSlot, TAG_RAGNAROCK);
        if (altTimestamp != null && !holdingAxe) {
            altTimestamp = null;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock: the axe was put away mid-channel");
        }
        if (laserRemaining == null) {
            this.abortRagnarock("the lasers ended before it was active");
        } else if (axeSlot == null) {
            this.abortRagnarock("the axe left the hotbar");
        } else if (altTimestamp == null) {
            if (laserRemaining < 80L) {
                this.abortRagnarock("too little laser time left for a channel");
            } else if (holdingAxe) {
                this.beginRagnarockChannel(laserRemaining);
            }
        }
    }

    public void setAltTimestamp(String actionBarText) {
        if (altTimestamp == null || !actionBarText.endsWith("CASTING")) {
            return;
        }
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        long channelDuration = nowTick - altTimestamp;
        altTimestamp = null;
        fallbackTimestamp = nowTick + 400L;
        HotbarSlotStack.INSTANCE.applyText(TAG_RAGNAROCK);
        NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock active after " + channelDuration + "t");
    }

    public void extractAltMatch(String message) {
        if (ALT_MATCH_PATTERN.matches(message)) {
            if (altTimestamp != null) {
                altTimestamp = null;
                NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock cancelled by damage, recasting if the lasers allow");
            }
            return;
        }
        if (Objects.equals(message, "Creeper Veil Activated!") || message.endsWith("Creeper Veil De-activated!")) {
            this.onCreeperVeilChat(message);
            return;
        }
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        if (message.startsWith("Not enough mana to summon")) {
            timestamp = nowTick + 100L;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons on hold: not enough mana");
            return;
        }
        MatchResult match = MATCH_PATTERN.matchEntire(message);
        if (match != null && match.getGroupValues().size() > 1) {
            int cooldownSec = Integer.parseInt(match.getGroupValues().get(1));
            this.handleAbilityCooldown(cooldownSec, nowTick);
        }
    }

    private void handleAbilityCooldown(int cooldownSec, long nowTick) {
        if (isRecentCast(nowTick, extraTimestamp)) {
            extraTimestamp = null;
            auxTimestamp = nowTick + (long) cooldownSec * 20L;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Cloak: Creeper Veil is on cooldown for " + cooldownSec + "s");
        } else if (isRecentCast(nowTick, altTimestamp)) {
            fallbackTimestamp = nowTick + (long) cooldownSec * 20L;
            this.abortRagnarock("it's on cooldown for " + cooldownSec + "s");
        } else if (isRecentCast(nowTick, secondaryTimestamp)) {
            secondaryTimestamp = null;
            long retryIn = KotlinStdlib.durationMinus(DurationKt.toDuration(cooldownSec, DurationUnit.SECONDS), TIMEOUT_DURATION);
            ALT_TIMEOUT_DURATION.rewindByDuration(retryIn);
            NebulaChatLogger.logText(
                VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                "Soulcry was early (" + cooldownSec + "s left), retrying in " + KotlinStdlib.durationToString(retryIn)
            );
        }
    }

    public void setEntry(ClickInteractionEvent.StartUseItem startUseItem) {
        if (!this.isSummonReady()) {
            return;
        }
        if (startUseItem.getHitResult() instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof RemotePlayer) {
            startUseItem.cancel();
            MinecraftAccessor.getInstance().gameMode.useItem(MinecraftAccessor.getPlayer(), InteractionHand.MAIN_HAND);
        }
    }

    public void updateAltTimestamp() {
        altTimestamp = null;
        active = false;
        secondaryActive = false;
        extraTimestamp = null;
        HotbarSlotStack.INSTANCE.applyText("slayer-voidgloom-");
    }

    private boolean castSoulcryRightClick() {
        if (JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
            return false;
        }
        ALT_TIMEOUT_DURATION.reset();
        secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        InputController.INSTANCE.rightClick();
        return true;
    }

    private void pushTemporarySlotUse(int slotIdx, String tag, Function0 action) {
        HotbarSlotStack.INSTANCE.processCount(slotIdx, tag, () -> resolveText(tag, action, slotIdx));
    }

    private void onCreeperVeilChat(String message) {
        secondaryActive = Objects.equals(message, "Creeper Veil Activated!");
        extraTimestamp = null;
        if (secondaryActive) {
            auxTimestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 200L;
        }
        NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Cloak: " + message);
    }

    private void beginRagnarockChannel(long laserRemaining) {
        altTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        InputController.INSTANCE.rightClick();
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Ragnarock: channel started (" + laserRemaining + "t until it must be active)"
        );
    }

    private void abortRagnarock(String reason) {
        altTimestamp = null;
        HotbarSlotStack.INSTANCE.applyText(TAG_RAGNAROCK);
        NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock: gave up, " + reason);
    }

    private static boolean isRecentCast(long nowTick, Long castTick) {
        return castTick != null && nowTick - castTick <= 20L;
    }

    public static Unit resolveVoidgloomSummon() {
        if (MovementController.INSTANCE.isMovementLocked()) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summon skipped, still sneaking");
            return Unit.INSTANCE;
        }
        timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 40L;
        InputController.INSTANCE.rightClick();
        return Unit.INSTANCE;
    }

    public static Unit resolveVoidgloomSummonSecondary() {
        INSTANCE.castSoulcryRightClick();
        return Unit.INSTANCE;
    }

    public static Unit resolveExtraTimestamp() {
        extraTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        InputController.INSTANCE.rightClick();
        return Unit.INSTANCE;
    }

    public static Unit resolveText(String tag, Function0 action, int slotIdx) {
        if (HotbarSlotStack.INSTANCE.isText(tag)) {
            action.invoke();
        }
        HotbarSlotStack.INSTANCE.processCount(slotIdx, tag);
        return Unit.INSTANCE;
    }
}
