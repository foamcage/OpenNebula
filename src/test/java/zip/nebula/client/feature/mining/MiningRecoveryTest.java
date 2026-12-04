package zip.nebula.client.feature.mining;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import kotlin.text.Regex;
import org.junit.jupiter.api.Test;
import zip.nebula.client.feature.mining.commissions.GlaciteCommissionsController;
import zip.nebula.client.feature.mining.hotm.HotmMilestone;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;

class MiningRecoveryTest {

    @Test
    void hotmPlanMilestoneInsertionPreservesExactListOrderWithoutBooleanIndexCorruption() {
        HotmPlan empty = new HotmPlan();
        HotmPerkId miningSpeed = HotmPerkId.MINING_SPEED;
        HotmPlan updated = empty.resolveHotmPlanAlt(miningSpeed, 10);
        List<?> mithril = updated.resolveItems(HotmPowderType.MITHRIL);
        assertEquals(1, mithril.size(), "First milestone should be inserted cleanly into empty list");
        HotmMilestone first = (HotmMilestone) mithril.get(0);
        assertEquals(miningSpeed.getLabel(), first.getPerkId());
        assertEquals(10, first.getTargetLevel());

        HotmPlan withHigher = updated.resolveHotmPlanAlt(miningSpeed, 25);
        List<?> afterHigher = withHigher.resolveItems(HotmPowderType.MITHRIL);
        assertEquals(2, afterHigher.size());
        assertEquals(10, ((HotmMilestone) afterHigher.get(0)).getTargetLevel());
        assertEquals(25, ((HotmMilestone) afterHigher.get(1)).getTargetLevel());
    }

    @Test
    void dwarvenCommissionSlotValidationAcceptsValidSlotsAndRejectsEmptyAreaForAreaComms() {
        assertTrue(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(0, "Royal Mines"));
        assertTrue(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(1, "Cliffside Veins"));
        assertFalse(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(0, ""));
        assertFalse(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(1, null));
        assertTrue(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(2, ""));
        assertTrue(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(7, ""));
        assertFalse(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(-1, "Royal Mines"));
        assertFalse(DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(8, ""));
    }

    @Test
    void glaciteCommissionRegexesMatchGemstoneAndOreCollectors() {
        List<Regex> regexes = GlaciteCommissionsController.createCommissionRegexes();
        assertEquals(2, regexes.size());
        assertTrue(regexes.get(0).matches("Aquamarine Gemstone Collector"));
        assertTrue(regexes.get(0).matches("Onyx Gemstone Collector"));
        assertEquals("Peridot", regexes.get(0).matchEntire("Peridot Gemstone Collector").getGroupValues().get(1));
        assertTrue(regexes.get(1).matches("Glacite Collector"));
        assertTrue(regexes.get(1).matches("Tungsten Collector"));
        assertTrue(regexes.get(1).matches("Umber Collector"));
        assertEquals("Tungsten", regexes.get(1).matchEntire("Tungsten Collector").getGroupValues().get(1));
    }

    @Test
    void noDecompilerNegativeBooleanSentinelRemainsInMainSources() throws IOException {
        Pattern badFlag = Pattern.compile("\\(\\(-\\d+\\)\\s*!=\\s*0\\)");
        Path mainJava = Path.of("src/main/java");
        try (Stream<Path> walk = Files.walk(mainJava)) {
            List<String> offending = walk
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> {
                    try {
                        return badFlag.matcher(Files.readString(p)).find();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .map(Path::toString)
                .toList();
            assertTrue(offending.isEmpty(), "Found decompiler negative-boolean sentinel bug in: " + offending);
        }
    }

    @Test
    void nebulaClientRegistersCriticalRuntimeAndMiningListeners() throws IOException {
        String src = Files.readString(Path.of("src/main/java/zip/nebula/client/NebulaClient.java"));
        List<String> required = List.of(
            "HotbarSlotStack.INSTANCE",
            "HotbarSwapManager.INSTANCE",
            "MiningStatsFetcher.INSTANCE",
            "AutoHotmUpgrader.INSTANCE",
            "PickaxeAbilityManager.INSTANCE",
            "PowderSessionTracker.INSTANCE",
            "VeinContestTracker.INSTANCE",
            "TickScheduler.INSTANCE",
            "ClientCoroutineScope.ClientTickDispatcher.INSTANCE",
            "NebulaRuntime.TickTaskQueue.INSTANCE",
            "MithrilGourmandHandler.GourmandProgressTracker.INSTANCE"
        );
        for (String listener : required) {
            assertTrue(src.contains(listener), "NebulaClient.registerCoreEventListeners missing " + listener);
        }
    }
}
