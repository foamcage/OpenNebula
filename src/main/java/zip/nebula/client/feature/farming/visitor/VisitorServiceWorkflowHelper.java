package zip.nebula.client.feature.farming.visitor;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.farming.VisitorMenuParser;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class VisitorServiceWorkflowHelper {
    private VisitorServiceWorkflowHelper() {
    }

    public static Set buildAutoSellSources() {
        Set builder = SetsKt.createSetBuilder();
        if (VisitorsMacroFeature.INSTANCE.getSellInventory()) {
            builder.add(AutoSellSource.INVENTORY);
        }
        if (VisitorsMacroFeature.INSTANCE.getSellSacks()) {
            builder.add(AutoSellSource.SACKS);
        }
        return SetsKt.build(builder);
    }

    public static VisitorServiceTask.Status resolveOpenOrTeleportStatus() {
        Iterable visitors = VisitorMenuParser.INSTANCE.getLookupMap().values();
        if (visitors instanceof Collection && ((Collection) visitors).isEmpty()) {
            return VisitorServiceTask.Status.TELEPORT_BARN;
        }
        for (Object obj : visitors) {
            VisitorRewardModel model = (VisitorRewardModel) obj;
            if (model.getEntity() != null && MinecraftAccessor.getPlayer().distanceTo(model.getEntity()) < 5.0F) {
                return VisitorServiceTask.Status.OPEN_VISITOR;
            }
        }
        return VisitorServiceTask.Status.TELEPORT_BARN;
    }

    public static void onTickStart(VisitorServiceTask self) {
        if (!self.isRunning() || !CooldownTimer.hasElapsedWithDefaults(VisitorServiceTask.context, false, 1, null)) {
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(VisitorServiceTask.contextFallback, false, 1, null)) {
            handleExecutionTimeout(self);
            return;
        }
        String blocker = validateEnvironmentBlocker();
        if (blocker != null) {
            self.applyLabelPrimary(blocker);
            return;
        }
        if (shouldStopBecauseNoPendingVisitors(self)) {
            return;
        }
        dispatchStatusStep(self);
    }

    private static void handleExecutionTimeout(VisitorServiceTask self) {
        NebulaChatLogger.processTextSecondary(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Execution timeout exceeded (5 minutes), disabling macro"
        );
        self.stopTask();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private static String validateEnvironmentBlocker() {
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            return "Not on Skyblock";
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return "Not in Garden";
        }
        if (!VisitorMenuParser.INSTANCE.isEnabled()) {
            return "Unable to parse all visitors, tablist is cut off!";
        }
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            return "Cookie buff is not active";
        }
        return null;
    }

    private static boolean shouldStopBecauseNoPendingVisitors(VisitorServiceTask self) {
        if (VisitorServiceTask.currentStatus == VisitorServiceTask.Status.NONE
            || VisitorServiceTask.currentStatus == VisitorServiceTask.Status.ENABLE_COMPACTORS) {
            return false;
        }
        if (hasAnyServableVisitor()) {
            return false;
        }
        if (!VisitorServiceTask.ENABLED) {
            self.applyLabel("No visitors to serve");
            return true;
        }
        self.applyStatus(VisitorServiceTask.Status.ENABLE_COMPACTORS);
        return false;
    }

    private static boolean hasAnyServableVisitor() {
        for (Object obj : VisitorMenuParser.INSTANCE.getLookupMap().values()) {
            VisitorRewardModel model = (VisitorRewardModel) obj;
            VisitorOfferState state = model.getNEWItemEnum();
            if (state == VisitorOfferState.NEW || state == VisitorOfferState.HAS_ITEMS) {
                return true;
            }
        }
        return false;
    }

    private static void dispatchStatusStep(VisitorServiceTask self) {
        switch (VisitorServiceTask.currentStatus) {
            case NONE -> {
            }
            case SELL -> tickSell(self);
            case TELEPORT_BARN -> {
                NebulaChatLogger.valueWithDefaults("/tptoplot barn", false, 2, null);
                self.applyStatus(VisitorServiceTask.Status.WAITING_FOR_TP);
                VisitorServiceTask.enabled = true;
            }
            case WAITING_FOR_TP -> tickWaitingForTeleport(self);
            case DISABLE_COMPACTORS -> toggleCompactors(self, false, VisitorServiceTask::getStatus);
            case OPEN_VISITOR -> tickOpenVisitor(self);
            case WAIT_FOR_GUI -> tickWaitForGui(self);
            case FETCH_PRICES -> tickFetchPrices(self);
            case WAIT_FOR_PRICES -> tickWaitForPrices(self);
            case BUY_ITEMS -> tickBuyItems(self);
            case ACCEPT_VISITOR -> tickAcceptVisitor(self);
            case REFUSE_VISITOR -> tickRefuseVisitor(self);
            case IGNORE_VISITOR -> tickIgnoreVisitor(self);
            case ENABLE_COMPACTORS -> toggleCompactors(self, true, VisitorServiceTask::getStatusSecondary);
            case COMPLETE -> VisitorServiceTask.processVisitorServiceTask(self, null, 1, null);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void tickSell(VisitorServiceTask self) {
        if (BazaarInstantSeller.INSTANCE.isRunning()) {
            return;
        }
        BazaarInstantSellSettings sellSettings = new BazaarInstantSellSettings(
            VisitorServiceTask::updateStateNext,
            (Function1) reason -> VisitorServiceTask.onBazaarFailureReason((BazaarFailureReason) reason)
        );
        BazaarInstantSeller.INSTANCE.startInstantSell(buildAutoSellSources(), sellSettings);
    }

    private static void tickWaitingForTeleport(VisitorServiceTask self) {
        if (findNextLoadedServableVisitor() == null) {
            return;
        }
        VisitorServiceTask.enabled = false;
        VisitorServiceTask.context.reset();
        self.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
    }

    private static VisitorRewardModel findNextLoadedServableVisitor() {
        for (Object obj : VisitorMenuParser.INSTANCE.getLookupMap().values()) {
            VisitorRewardModel model = (VisitorRewardModel) obj;
            VisitorOfferState state = model.getNEWItemEnum();
            if (state != VisitorOfferState.NEW && state != VisitorOfferState.HAS_ITEMS) {
                continue;
            }
            LivingEntity entity = model.getEntity();
            if (entity != null && MinecraftAccessor.getLevel().getEntity(entity.getId()) != null) {
                return model;
            }
        }
        return null;
    }

    private static void toggleCompactors(VisitorServiceTask self, boolean enableFlag, Function0 nextStatusProvider) {
        if (PersonalCompactorManager.INSTANCE.isRunning()) {
            return;
        }
        PersonalCompactorManager.ActionEntry actionEntry = new PersonalCompactorManager.ActionEntry(
            () -> VisitorServiceTask.onEnabled(enableFlag, nextStatusProvider),
            (Function1) error -> {
                VisitorServiceTask.processVisitorServiceTask(self, (String) error);
                return Unit.INSTANCE;
            }
        );
        PersonalCompactorManager.INSTANCE.processEnabled(enableFlag, actionEntry);
    }

    private static boolean shouldDisableCompactorsFirst() {
        return VisitorServiceTask.visitorSettings.isSellItemsFirst()
            && !VisitorServiceTask.ENABLED
            && !PersonalCompactorManager.INSTANCE.resolveItems(true).isEmpty();
    }

    private static void tickOpenVisitor(VisitorServiceTask self) {
        if (shouldDisableCompactorsFirst()) {
            self.applyStatus(VisitorServiceTask.Status.DISABLE_COMPACTORS);
            return;
        }
        VisitorRewardModel current = VisitorServiceTask.visitorRewardModel;
        boolean currentValid = current != null
            && current.getEntity() != null
            && MinecraftAccessor.getLevel().getEntity(current.getEntity().getId()) != null;
        if (!currentValid) {
            VisitorServiceTask.visitorRewardModel = findNextLoadedServableVisitor();
            if (VisitorServiceTask.visitorRewardModel == null) {
                VisitorServiceTask.Status finishStatus = VisitorServiceTask.ENABLED
                    ? VisitorServiceTask.Status.ENABLE_COMPACTORS
                    : VisitorServiceTask.Status.COMPLETE;
                self.applyStatus(finishStatus);
                return;
            }
            NebulaChatLogger.processText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Serving " + VisitorServiceTask.visitorRewardModel.getName()
            );
        }
        if (VisitorServiceApproachHelper.ensureContainerOrApproach(self)) {
            self.applyStatus(VisitorServiceTask.Status.WAIT_FOR_GUI);
        }
    }

    private static void tickWaitForGui(VisitorServiceTask self) {
        if (VisitorServiceTask.visitorRewardModel == null) {
            VisitorServiceTask.Status finishStatus = VisitorServiceTask.ENABLED
                ? VisitorServiceTask.Status.ENABLE_COMPACTORS
                : VisitorServiceTask.Status.COMPLETE;
            self.applyStatus(finishStatus);
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (screen instanceof ContainerScreen containerScreen) {
            String title = NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString());
            String expected = NebulaRuntime.parseTextSecondary(VisitorServiceTask.visitorRewardModel.getName());
            if (Objects.equals(title, expected)) {
                self.applyStatus(VisitorServiceTask.Status.FETCH_PRICES);
            }
        }
    }

    private static void tickFetchPrices(VisitorServiceTask self) {
        if (VisitorServiceTask.ENABLED_PRIMARY) {
            return;
        }
        VisitorServiceTask.ENABLED_PRIMARY = true;
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VisitorServiceTask.PriceFetchTask(null));
        self.applyStatus(VisitorServiceTask.Status.WAIT_FOR_PRICES);
    }

    private static void tickWaitForPrices(VisitorServiceTask self) {
        if (VisitorServiceTask.ENABLED_PRIMARY) {
            return;
        }
        VisitorRewardModel model = VisitorServiceTask.visitorRewardModel;
        if (Double.isInfinite(model.getDistanceAlt()) && !model.isReady()) {
            NebulaChatLogger.processTextSecondary(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Can't find items in bazaar for " + model.getName()
            );
            self.applyStatus(VisitorServiceTask.Status.REFUSE_VISITOR);
            return;
        }
        VisitorServiceTask.VisitorProfitEvaluator.AcceptOption decision =
            VisitorServiceTask.VisitorProfitEvaluator.INSTANCE.computeAcceptOption(model);
        VisitorServiceTask.Status nextStatus = switch (decision) {
            case ACCEPT -> resolveAcceptStatus(model);
            case REFUSE -> VisitorServiceTask.Status.REFUSE_VISITOR;
            case IGNORE -> VisitorServiceTask.Status.IGNORE_VISITOR;
        };
        self.applyStatus(nextStatus);
    }

    private static VisitorServiceTask.Status resolveAcceptStatus(VisitorRewardModel model) {
        if (model.isReady()) {
            return VisitorServiceTask.Status.ACCEPT_VISITOR;
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        return VisitorServiceTask.Status.BUY_ITEMS;
    }

    private static void tickBuyItems(VisitorServiceTask self) {
        if (VisitorServiceTask.contextPrimary == null && !selectNextItemToBuy(self)) {
            return;
        }
        if (!BazaarAutomationManager.INSTANCE.isRunning()) {
            VisitorRewardModel.Item itemToBuy = VisitorServiceTask.contextPrimary;
            BazaarTarget target = new BazaarTarget(itemToBuy.getName(), BazaarOrderSide.BUY, itemToBuy.getAmount());
            BazaarSettings settings = new BazaarSettings(
                itemToBuy.getPrice(),
                VisitorServiceTask::handleSuccessfullyBought,
                (Function1) reason -> VisitorServiceTask.onBazaarFailureReasonPrimary((BazaarFailureReason) reason)
            );
            BazaarAutomationManager.INSTANCE.startOrUpdate(target, settings);
        }
    }

    private static boolean selectNextItemToBuy(VisitorServiceTask self) {
        BazaarAutomationManager.INSTANCE.stopTask();
        if (VisitorServiceTask.visitorRewardModel.isReady()) {
            if (MinecraftAccessor.getInstance().gui.screen() != null) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
            self.applyStatus(VisitorServiceTask.Status.ACCEPT_VISITOR);
            VisitorServiceTask.context.reset();
            return false;
        }
        VisitorServiceTask.contextPrimary = VisitorServiceTask.visitorRewardModel.getItem();
        if (VisitorServiceTask.contextPrimary == null) {
            self.applyStatus(VisitorServiceTask.Status.IGNORE_VISITOR);
            NebulaChatLogger.processText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Not enough items to serve " + VisitorServiceTask.visitorRewardModel.getName() + ", ignoring."
            );
            return false;
        }
        return true;
    }

    private static void tickAcceptVisitor(VisitorServiceTask self) {
        if (!VisitorServiceApproachHelper.ensureContainerOrApproach(self)) {
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof ContainerScreen containerScreen)) {
            return;
        }
        Slot acceptSlot = ((ChestMenu) containerScreen.getMenu()).getSlot(29);
        if (acceptSlot.hasItem()) {
            VisitorMenuParser.INSTANCE.setVisitorRewardModel(VisitorServiceTask.visitorRewardModel);
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(29, ClickAction.PRIMARY, ContainerInput.PICKUP);
            VisitorServiceTask.visitorRewardModel.setNEWItemEnum(VisitorOfferState.ACCEPTED);
            VisitorServiceTask.visitorRewardModel = null;
            VisitorServiceTask.context.reset();
            self.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
        }
    }

    private static void tickRefuseVisitor(VisitorServiceTask self) {
        if (!VisitorServiceApproachHelper.ensureContainerOrApproach(self)) {
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof ContainerScreen containerScreen)) {
            return;
        }
        Slot refuseSlot = ((ChestMenu) containerScreen.getMenu()).getSlot(33);
        if (refuseSlot.hasItem()) {
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(33, ClickAction.PRIMARY, ContainerInput.PICKUP);
            incrementMacroStat("Visitors Rejected");
            VisitorServiceTask.visitorRewardModel.setNEWItemEnum(VisitorOfferState.REFUSED);
            VisitorServiceTask.visitorRewardModel = null;
            VisitorServiceTask.context.reset();
            self.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
        }
    }

    private static void tickIgnoreVisitor(VisitorServiceTask self) {
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            VisitorServiceTask.context.reset();
            return;
        }
        incrementMacroStat("Visitors Ignored");
        VisitorServiceTask.visitorRewardModel.setNEWItemEnum(VisitorOfferState.IGNORED);
        VisitorServiceTask.visitorRewardModel = null;
        VisitorServiceTask.context.reset();
        self.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
    }

    private static void incrementMacroStat(String statName) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return;
        }
        MacroStatsTracker sessionStats = activeMacro.getSessionStats();
        if (sessionStats == null) {
            return;
        }
        MacroStatsTracker.NamedEntry entry = sessionStats.getText(statName);
        if (entry != null) {
            entry.applyDistance(1.0);
        }
    }

    public static VisitorServiceTask.VisitorProfitEvaluator.AcceptOption evaluateVisitorProfit(VisitorRewardModel model) {
        if (matchesPrefixList(model.getName(), VisitorsMacroFeature.INSTANCE.getIgnoredVisitors())) {
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.IGNORE;
        }
        if (matchesPrefixList(model.getName(), VisitorsMacroFeature.INSTANCE.getRefusedVisitors())) {
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.REFUSE;
        }
        int option = switch (model.getHypixelId()) {
            case UNCOMMON -> VisitorsMacroFeature.INSTANCE.getUncommonVisitorsOption();
            case RARE -> VisitorsMacroFeature.INSTANCE.getRareVisitorsOption();
            case LEGENDARY -> VisitorsMacroFeature.INSTANCE.getLegendaryVisitorsOption();
            case MYTHIC -> VisitorsMacroFeature.INSTANCE.getMythicVisitorsOption();
            case SPECIAL -> VisitorsMacroFeature.INSTANCE.getSpecialVisitorsOption();
            default -> throw new NoWhenBranchMatchedException();
        };
        return evaluateRarityRule(model, option);
    }

    private static boolean matchesPrefixList(String visitorName, Iterable prefixes) {
        if (prefixes instanceof Collection && ((Collection) prefixes).isEmpty()) {
            return false;
        }
        for (Object obj : prefixes) {
            if (visitorName.startsWith((String) obj)) {
                return true;
            }
        }
        return false;
    }

    private static VisitorServiceTask.VisitorProfitEvaluator.AcceptOption evaluateRarityRule(VisitorRewardModel model, int option) {
        return switch (option) {
            case 0 -> VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.ACCEPT;
            case 1 -> evaluateMaxPaymentRule(model);
            case 2 -> evaluateProfitableRule(model);
            case 3 -> VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.IGNORE;
            case 4 -> VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.REFUSE;
            default -> VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.IGNORE;
        };
    }

    private static VisitorServiceTask.VisitorProfitEvaluator.AcceptOption evaluateMaxPaymentRule(VisitorRewardModel model) {
        double cost = model.getDistanceAlt();
        double maxPayment = VisitorsMacroFeature.INSTANCE.getMaxPaymentPerVisitor().doubleValue() * 1000.0;
        if (!Double.isNaN(cost) && cost > maxPayment) {
            NebulaChatLogger.processText("Auto Visitor", "Visitor " + model.getName() + " has too high cost, refusing");
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.REFUSE;
        }
        return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.ACCEPT;
    }

    private static VisitorServiceTask.VisitorProfitEvaluator.AcceptOption evaluateProfitableRule(VisitorRewardModel model) {
        double rewardValue = model.getDistance();
        double itemCost = model.getDistanceAlt();
        if (!areAllOfferPricesFinite(rewardValue, itemCost, model.getLookupMap().values())) {
            NebulaChatLogger.processText("Auto Visitor", "Profit calculation is unavailable, ignoring visitor " + model.getName());
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.IGNORE;
        }
        if (rewardValue < itemCost) {
            NebulaChatLogger.processText("Auto Visitor", "Visitor " + model.getName() + " is not profitable, refusing");
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.REFUSE;
        }
        return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.ACCEPT;
    }

    private static boolean areAllOfferPricesFinite(double rewardValue, double itemCost, Collection prices) {
        if (!Double.isFinite(rewardValue) || !Double.isFinite(itemCost)) {
            return false;
        }
        for (Object val : prices) {
            if (!Double.isFinite(((Number) val).doubleValue())) {
                return false;
            }
        }
        return true;
    }
}
