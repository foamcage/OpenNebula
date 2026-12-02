package zip.nebula.client.feature.mining.hotm.upgrader;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.IndexedValue;
import kotlin.ranges.IntRange;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.feature.mining.AutoHotmUpgrader;
import zip.nebula.client.feature.mining.HotmUpgradeExecutor;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
import zip.nebula.client.feature.mining.hotm.HotmPerkAction;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmPowderCost;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;

public final class HotmUpgradeStepHandler {
    private HotmUpgradeStepHandler() {
    }

    public static void handleReadyTick(AutoHotmUpgrader upgrader) {
        AutoHotmUpgrader.ActionEntry actionEntry = AutoHotmUpgrader.primaryNestedState;
        if (actionEntry == null) {
            upgrader.stopTask();
            return;
        }
        AutoHotmUpgrader.PageView pageView = AutoHotmUpgrader.secondaryNestedState;
        if (pageView == null) {
            return;
        }
        if (actionEntry.getClientInterface() != null) {
            upgrader.failSession("Lost the pending HOTM verification state.");
            return;
        }

        HotmPlan plan = actionEntry.getUnknown();
        if (!HotmUpgradeExecutor.INSTANCE.isUnknown(plan, AutoHotmUpgrader.clientClass)) {
            scanNextMissingTier(upgrader, plan, pageView);
            return;
        }

        HotmPerkAction nextAction = HotmUpgradeExecutor.INSTANCE.selectNextHotmUpgrade(
            plan,
            AutoHotmUpgrader.clientClass,
            actionEntry.getClientClass()
        );
        if (nextAction == null) {
            AutoHotmUpgrader.alternateTimeoutDuration.reset();
            upgrader.finishUpgradePass();
            return;
        }

        executePerkAction(upgrader, pageView, nextAction);
    }

    public static void verifyPendingAction(AutoHotmUpgrader upgrader, boolean afterThrottle) {
        AutoHotmUpgrader.ActionEntry actionEntry = AutoHotmUpgrader.primaryNestedState;
        if (actionEntry == null) {
            upgrader.stopTask();
            return;
        }
        HotmPerkAction pendingAction = actionEntry.getClientInterface();
        if (pendingAction == null) {
            upgrader.failSession("Lost the pending HOTM action.");
            return;
        }
        AutoHotmUpgrader.PageView pageView = AutoHotmUpgrader.secondaryNestedState;
        if (pageView == null) {
            return;
        }
        IndexedValue<?> indexedNode = (IndexedValue<?>) pageView.getNodes().get(pendingAction.getStatType());
        if (indexedNode == null) {
            if (afterThrottle) {
                upgrader.failSession(
                    "Could not verify " + pendingAction.getStatType().getLabelPrimary() + " after refreshing the HOTM page."
                );
            }
            return;
        }
        HotmMenuNode node = (HotmMenuNode) indexedNode.getValue();
        if (pendingAction instanceof HotmPerkAction.Unlock unlock) {
            verifyUnlockAction(upgrader, unlock, node, afterThrottle);
            return;
        }
        if (pendingAction instanceof HotmPerkAction.Upgrade upgrade) {
            verifyUpgradeAction(upgrader, upgrade, node, afterThrottle);
            return;
        }
        throw new NoWhenBranchMatchedException();
    }

    public static void navigateToTier(
        AutoHotmUpgrader upgrader,
        int targetTier,
        AutoHotmUpgrader.Mode nextMode,
        AutoHotmUpgrader.PageView pageView
    ) {
        AutoHotmUpgrader.ActionEntry actionEntry = AutoHotmUpgrader.primaryNestedState;
        if (actionEntry == null) {
            upgrader.stopTask();
            return;
        }
        if (isTierInRange(targetTier, pageView.getTiers())) {
            AutoHotmUpgrader.primaryNestedState = actionEntry.withIndex(null);
            AutoHotmUpgrader.nestedState = nextMode;
            AutoHotmUpgrader.secondaryTimeoutDuration.reset();
            return;
        }
        String scrollButtonLabel = targetTier < pageView.getTiers().getFirst() ? "Scroll Down" : "Scroll Up";
        Integer scrollSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{scrollButtonLabel});
        if (scrollSlot == null) {
            upgrader.failSession("Could not navigate to HOTM tier " + targetTier + ".");
            return;
        }
        AutoHotmUpgrader.primaryNestedState = actionEntry.withIndex(targetTier);
        AutoHotmUpgrader.secondaryNestedState = null;
        AutoHotmUpgrader.nestedState = nextMode;
        AutoHotmUpgrader.secondaryTimeoutDuration.reset();
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(scrollSlot, ClickAction.SECONDARY, ContainerInput.PICKUP);
    }

    public static boolean isTierInRange(int tier, IntRange range) {
        return range.getFirst() <= tier && tier <= range.getLast();
    }

    private static void scanNextMissingTier(
        AutoHotmUpgrader upgrader,
        HotmPlan plan,
        AutoHotmUpgrader.PageView pageView
    ) {
        if (!AutoHotmUpgrader.clientClass.isTokensKnown()) {
            upgrader.failSession("The HOTM menu does not contain an unambiguous Token of the Mountain total.");
            return;
        }
        Integer unscannedTier = HotmUpgradeExecutor.INSTANCE.resolveIndex(plan, AutoHotmUpgrader.clientClass);
        if (unscannedTier == null) {
            return;
        }
        if (isTierInRange(unscannedTier, pageView.getTiers())) {
            upgrader.failSession("HOTM tier " + unscannedTier + " could not be scanned completely.");
            return;
        }
        navigateToTier(upgrader, unscannedTier, AutoHotmUpgrader.Mode.WAITING_FOR_PAGE, pageView);
    }

    private static void executePerkAction(
        AutoHotmUpgrader upgrader,
        AutoHotmUpgrader.PageView pageView,
        HotmPerkAction nextAction
    ) {
        int perkTier = nextAction.getStatType().getCount();
        if (!isTierInRange(perkTier, pageView.getTiers())) {
            navigateToTier(upgrader, perkTier, AutoHotmUpgrader.Mode.WAITING_FOR_PAGE, pageView);
            return;
        }
        IndexedValue<?> indexedNode = (IndexedValue<?>) pageView.getNodes().get(nextAction.getStatType());
        if (indexedNode == null) {
            upgrader.failSession(
                "Could not find " + nextAction.getStatType().getLabelPrimary() + " on the current HOTM page."
            );
            return;
        }
        HotmMenuNode node = (HotmMenuNode) indexedNode.getValue();
        int slotIndex = indexedNode.getIndex();

        boolean clicked;
        if (nextAction instanceof HotmPerkAction.Unlock unlock) {
            clicked = clickUnlockNode(upgrader, unlock, node, slotIndex);
        } else if (nextAction instanceof HotmPerkAction.Upgrade upgrade) {
            clicked = clickUpgradeNode(upgrader, upgrade, node, slotIndex);
        } else {
            throw new NoWhenBranchMatchedException();
        }
        if (!clicked) {
            return;
        }

        AutoHotmUpgrader.ActionEntry current = AutoHotmUpgrader.primaryNestedState;
        if (current != null) {
            AutoHotmUpgrader.primaryNestedState = current.withClientInterface(nextAction);
        }
        AutoHotmUpgrader.secondaryNestedState = null;
        AutoHotmUpgrader.nestedState = AutoHotmUpgrader.Mode.WAITING_FOR_UPDATE;
        AutoHotmUpgrader.secondaryTimeoutDuration.reset();
    }

    private static boolean clickUnlockNode(
        AutoHotmUpgrader upgrader,
        HotmPerkAction.Unlock unlock,
        HotmMenuNode node,
        int slotIndex
    ) {
        HotmPerkId perk = unlock.getStatType();
        if (node.isUnlocked()) {
            upgrader.failSession(perk.getLabelPrimary() + " changed before its unlock click.");
            return false;
        }
        if (!node.isUnlockAvailable() || !HotmUpgradeExecutor.INSTANCE.isMININGSPEEDEnum(perk, AutoHotmUpgrader.clientClass)) {
            upgrader.failSession(perk.getLabelPrimary() + " is not currently connected and available to unlock.");
            return false;
        }
        if (AutoHotmUpgrader.clientClass.getAvailableTokens() < perk.getCountFallback()) {
            upgrader.failSession("Not enough Tokens of the Mountain to unlock " + perk.getLabelPrimary() + ".");
            return false;
        }
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(slotIndex, ClickAction.PRIMARY, ContainerInput.PICKUP);
        return true;
    }

    private static boolean clickUpgradeNode(
        AutoHotmUpgrader upgrader,
        HotmPerkAction.Upgrade upgrade,
        HotmMenuNode node,
        int slotIndex
    ) {
        HotmPerkId perk = upgrade.getStatType();
        if (!node.isUnlocked() || node.getLevel() != upgrade.getOldLevel()) {
            upgrader.failSession(perk.getLabelPrimary() + " changed before its upgrade click.");
            return false;
        }
        if (perk == HotmPerkId.CORE_OF_THE_MOUNTAIN
            && !Objects.equals(node.getNextUpgrade(), new HotmPowderCost(upgrade.getPowder(), upgrade.getCost()))) {
            upgrader.failSession(perk.getLabelPrimary() + " changed before its upgrade click.");
            return false;
        }
        ClickAction clickAction = upgrade.getLevelsToBuy() > 1 ? ClickAction.SECONDARY : ClickAction.PRIMARY;
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(slotIndex, clickAction, ContainerInput.PICKUP);
        return true;
    }

    private static void verifyUnlockAction(
        AutoHotmUpgrader upgrader,
        HotmPerkAction.Unlock unlock,
        HotmMenuNode node,
        boolean afterThrottle
    ) {
        if (node.isUnlocked()) {
            markStatsDirtyIfRelevant(unlock.getStatType());
            upgrader.markActionVerified();
            return;
        }
        if (!afterThrottle) {
            return;
        }
        if (AutoHotmUpgrader.clientClass.getAvailableTokens() == unlock.getOldTokens()) {
            upgrader.markActionVerified();
        } else {
            upgrader.failSession(
                "Unexpected HOTM state after throttling while unlocking " + unlock.getStatType().getLabelPrimary() + "."
            );
        }
    }

    private static void verifyUpgradeAction(
        AutoHotmUpgrader upgrader,
        HotmPerkAction.Upgrade upgrade,
        HotmMenuNode node,
        boolean afterThrottle
    ) {
        int expectedLevel = upgrade.getOldLevel() + upgrade.getLevelsToBuy();
        if (node.getLevel() >= expectedLevel) {
            deductSpentPowder(upgrade, upgrade.getCost());
            markStatsDirtyIfRelevant(upgrade.getStatType());
            upgrader.markActionVerified();
            return;
        }
        if (node.getLevel() > upgrade.getOldLevel()) {
            long spent = upgrade.getStatType() == HotmPerkId.CORE_OF_THE_MOUNTAIN
                ? upgrade.getCost()
                : upgrade.getStatType().resolveTimestampForCount(upgrade.getOldLevel(), node.getLevel());
            deductSpentPowder(upgrade, spent);
            markStatsDirtyIfRelevant(upgrade.getStatType());
            upgrader.markActionVerified();
            return;
        }
        if (afterThrottle) {
            upgrader.markActionVerified();
        }
    }

    private static void deductSpentPowder(HotmPerkAction.Upgrade upgrade, long spent) {
        AutoHotmUpgrader.ActionEntry current = AutoHotmUpgrader.primaryNestedState;
        if (current == null) {
            return;
        }
        HotmPowderBalances updated = current.getClientClass().computeHotmPowderBalances(upgrade.getPowder(), spent);
        AutoHotmUpgrader.primaryNestedState = current.withClientClass(updated);
    }

    private static void markStatsDirtyIfRelevant(HotmPerkId perkId) {
        AutoHotmUpgrader.ActionEntry current = AutoHotmUpgrader.primaryNestedState;
        if (current != null && AutoHotmUpgrader.itemSet.contains(perkId)) {
            AutoHotmUpgrader.primaryNestedState = current.withEnabled(true);
        }
    }
}
