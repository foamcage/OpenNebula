package zip.nebula.client.feature.misc;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.misc.general.AlchemyMacroHudOverlay;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AlchemyBrewingCycleExecutor {
    public static final int INGREDIENT_SLOT = 13;
    public static final int TIMER_SLOT = 22;
    public static final int BOTTLE_SLOT_LEFT = 38;
    public static final int BOTTLE_SLOT_MIDDLE = 40;
    public static final int BOTTLE_SLOT_RIGHT = 42;
    private static final int[] BOTTLE_SLOTS = new int[] {BOTTLE_SLOT_LEFT, BOTTLE_SLOT_MIDDLE, BOTTLE_SLOT_RIGHT};
    private static final int[] ALL_BREW_SLOTS = new int[] {
        BOTTLE_SLOT_LEFT, BOTTLE_SLOT_MIDDLE, BOTTLE_SLOT_RIGHT, INGREDIENT_SLOT
    };
    private static final long BASE_BREW_DURATION_MS = 20_000L;
    private static final double WITCH_PET_SPEEDUP_PER_LEVEL = 0.005;
    private static final long SLOT_ACTION_DELAY_MS = 250L;
    private static final long LAST_BOTTLE_EXTRA_DELAY_MS = 500L;
    private static final int HUD_LAMBDA_KEY = 1423272894;
    private static final Regex WITCH_PET_REGEX = new Regex("\\[Lvl ([1-9]\\d?|100)] Witch\\b");

    public static final Map<String, Map<String, Integer>> BASE_INGREDIENT_RECIPES = Map.of(
        "Water Bottle",
        Map.of("Nether Wart", 5, "Enchanted Fermented Spider Eye", 15000),
        "Awkward Potion",
        Map.of(
            "Enchanted Blaze Rod", 23000,
            "Enchanted Cooked Mutton", 15000,
            "Enchanted Sugar Cane", 15000,
            "Enchanted Gold Block", 15000,
            "Enchanted Cookie", 12000
        )
    );

    public static final Function2 HUD_COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        HUD_LAMBDA_KEY,
        false,
        (Function2) (composer, number) -> renderAlchemyHud((Composer) composer, ((Number) number).intValue())
    );

    private AlchemyBrewingCycleExecutor() {
    }

    public static Unit renderAlchemyHud(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            AlchemyMacroHudOverlay.renderAlchemyMacro(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static long randomScreenDelayDuration() {
        long jitterMs = 300L + (long) (Math.random() * 250.0);
        return DurationKt.toDuration(jitterMs, DurationUnit.MILLISECONDS);
    }

    public static long resolveWitchBrewDuration() {
        for (Object compObj : TabListManager.INSTANCE.getCurrentDisplayComponents()) {
            Component component = (Component) compObj;
            String cleanText = NebulaRuntime.parseTextSecondary(component.getString());
            MatchResult match = KotlinStringUtils.regexFind(WITCH_PET_REGEX, cleanText);
            if (match != null && match.getGroupValues().size() > 1) {
                Integer parsedLevel = StringsKt.toIntOrNull(match.getGroupValues().get(1));
                if (parsedLevel != null) {
                    int clampedLevel = RangesKt.coerceIn(parsedLevel.intValue(), 1, 100);
                    long adjustedMs = (long) (BASE_BREW_DURATION_MS * (1.0 - clampedLevel * WITCH_PET_SPEEDUP_PER_LEVEL));
                    return DurationKt.toDuration(adjustedMs, DurationUnit.MILLISECONDS);
                }
            }
        }
        return DurationKt.toDuration(20, DurationUnit.SECONDS);
    }

    public static boolean hasAtLeastThreeBaseBottles() {
        List<ItemStack> inventoryItems = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        int waterBottles = 0;
        int awkwardPotions = 0;
        for (ItemStack stack : inventoryItems) {
            String skyblockId = SkyBlockItemUtils.resolveText(stack);
            if (Objects.equals(skyblockId, "WATER_BOTTLE")) {
                waterBottles += stack.getCount();
            } else if (Objects.equals(skyblockId, "POTION_AWKWARD")) {
                awkwardPotions += stack.getCount();
            }
        }
        return waterBottles >= 3 || awkwardPotions >= 3;
    }

    public static boolean hasAnyPotionInInventory() {
        for (Object itemObj : SkyBlockMenuHelper.INSTANCE.getItemsFallback()) {
            ItemStack stack = (ItemStack) itemObj;
            if (!stack.isEmpty() && stack.getHoverName().getString().contains("Potion")) {
                return true;
            }
        }
        return false;
    }

    public static List<String> finishedPotionSuffixes(int upgradeIngredientIndex) {
        return upgradeIngredientIndex == 0
            ? List.of("V Potion")
            : List.of("VI Potion", "VII Potion", "VIII Potion");
    }

    public static boolean isFinishedPotionName(String rawName, int upgradeIngredientIndex) {
        String clean = NebulaRuntime.parseTextSecondary(rawName);
        if (upgradeIngredientIndex == 0) {
            return clean.endsWith("V Potion");
        }
        return clean.endsWith("VI Potion") || clean.endsWith("VII Potion") || clean.endsWith("VIII Potion");
    }

    public static void refreshStandPotionLabel(BrewingStand stand, int upgradeIngredientIndex) {
        if (stand == null) {
            return;
        }
        List<ItemStack> bottleStacks = new ArrayList<>(3);
        List<ItemStack> nonEmptyBottles = new ArrayList<>(3);
        for (int slotIdx : BOTTLE_SLOTS) {
            ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(slotIdx);
            bottleStacks.add(stack);
            if (stack != null && !stack.isEmpty()) {
                nonEmptyBottles.add(stack);
            }
        }
        boolean allEmpty = nonEmptyBottles.isEmpty();
        List<String> targetSuffixes = finishedPotionSuffixes(upgradeIngredientIndex);
        boolean hasFinishedTier = anyStackMatchesSuffixes(bottleStacks, targetSuffixes);
        boolean uniformNames = areHoverNamesUniform(nonEmptyBottles);

        String resolvedLabel;
        if (!uniformNames && nonEmptyBottles.size() > 1 && !hasFinishedTier) {
            resolvedLabel = "\u00a7cMixed";
        } else if (allEmpty) {
            resolvedLabel = "\u00a77Empty";
        } else {
            ItemStack firstNonEmpty = CollectionsKt.firstOrNull(nonEmptyBottles);
            Component hoverName = firstNonEmpty != null ? firstNonEmpty.getHoverName() : null;
            String nameStr = hoverName != null ? hoverName.getString() : null;
            resolvedLabel = nameStr != null ? nameStr : "\u00a77Empty";
        }
        stand.setPotionName(resolvedLabel);
    }

    private static boolean anyStackMatchesSuffixes(List<ItemStack> stacks, List<String> suffixes) {
        for (ItemStack stack : stacks) {
            if (stack == null) {
                continue;
            }
            Component hoverName = stack.getHoverName();
            String text = hoverName != null ? hoverName.getString() : null;
            if (text != null && NebulaRuntime.valueWithDefaultsAlt(text, suffixes, false, 2, null)) {
                return true;
            }
        }
        return false;
    }

    private static boolean areHoverNamesUniform(List<ItemStack> nonEmptyStacks) {
        if (nonEmptyStacks.size() <= 1) {
            return true;
        }
        String firstName = nonEmptyStacks.get(0).getHoverName().getString();
        for (int i = 1; i < nonEmptyStacks.size(); i++) {
            if (!Objects.equals(nonEmptyStacks.get(i).getHoverName().getString(), firstName)) {
                return false;
            }
        }
        return true;
    }

    public static boolean tryCollectOrInsertBottles(
        AlchemyMacroFeature feature, CooldownTimer timeoutTimer,
        boolean autoPickUpFinished, boolean autoPutWaterBottles, int upgradeIngredientIndex
    ) {
        Pair<Integer, Long>[] slotSchedule = new Pair[] {
            TuplesKt.to(BOTTLE_SLOT_LEFT, 0L),
            TuplesKt.to(BOTTLE_SLOT_MIDDLE, 0L),
            TuplesKt.to(BOTTLE_SLOT_RIGHT, LAST_BOTTLE_EXTRA_DELAY_MS)
        };
        for (Pair<Integer, Long> entry : slotSchedule) {
            int bottleSlot = entry.component1();
            long extraDelayMs = entry.component2();
            ItemStack bottleStack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(bottleSlot);
            ItemStack ingredientStack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(INGREDIENT_SLOT);
            if (bottleStack == null || ingredientStack == null) {
                return false;
            }
            if (autoPickUpFinished
                && !bottleStack.isEmpty()
                && isFinishedPotionName(bottleStack.getHoverName().getString(), upgradeIngredientIndex)) {
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(bottleSlot, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
                timeoutTimer.setBaseDuration(
                    DurationKt.toDuration(SLOT_ACTION_DELAY_MS + extraDelayMs, DurationUnit.MILLISECONDS)
                );
                timeoutTimer.reset();
                return true;
            }
            if (bottleStack.isEmpty()
                && (ingredientStack.isEmpty() || !Objects.equals(ingredientStack.getHoverName().getString(), "Water Bottle"))
                && autoPutWaterBottles
                && findFallbackInventorySlot("Water Bottle") != null) {
                placeItemIntoStandSlot(feature, timeoutTimer, bottleSlot, "Water Bottle", SLOT_ACTION_DELAY_MS + extraDelayMs);
                return true;
            }
        }
        return false;
    }

    public static boolean tryInsertIngredient(
        AlchemyMacroFeature feature, BrewingStand stand, CooldownTimer timeoutTimer,
        boolean autoPutIngredients, int upgradeIngredientIndex, String[] upgradeIngredientNames
    ) {
        if (stand == null) {
            return false;
        }
        ItemStack ingredientSlotStack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(INGREDIENT_SLOT);
        if (ingredientSlotStack == null) {
            return false;
        }
        if (!ingredientSlotStack.isEmpty()) {
            stand.setIngredientName(ingredientSlotStack.getHoverName().getString());
            return false;
        }
        stand.setIngredientName("");
        if (stand.isBrewingActive() || !autoPutIngredients) {
            return false;
        }
        String cleanPotionName = NebulaRuntime.parseTextSecondary(stand.getPotionName());
        if (needsUpgradeIngredient(stand, cleanPotionName, upgradeIngredientIndex)) {
            String upgradeItem = upgradeIngredientNames[upgradeIngredientIndex];
            if (findFallbackInventorySlot(upgradeItem) != null) {
                placeItemIntoStandSlot(feature, timeoutTimer, INGREDIENT_SLOT, upgradeItem, SLOT_ACTION_DELAY_MS);
                return true;
            }
            NebulaChatLogger.processTextSecondary(feature.getMacroName(), "Cannot find " + upgradeItem + "! Disabling...");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(feature, MacroLifecycleManager.Mode.ERROR);
            return false;
        }

        Map<String, Integer> recipeOptions = BASE_INGREDIENT_RECIPES.get(cleanPotionName);
        if (recipeOptions != null) {
            String availableIngredient = findFirstAvailableIngredient(recipeOptions.keySet());
            if (availableIngredient != null) {
                placeItemIntoStandSlot(feature, timeoutTimer, INGREDIENT_SLOT, availableIngredient, SLOT_ACTION_DELAY_MS);
                return true;
            }
            markStandNoIngredientAndClose(
                feature, stand, timeoutTimer, "No ingredients for " + cleanPotionName + ", ignoring this stand."
            );
            return true;
        }
        if (Objects.equals(cleanPotionName, NebulaRuntime.parseTextSecondary("\u00a77Empty"))) {
            return false;
        }
        markStandNoIngredientAndClose(
            feature, stand, timeoutTimer, "No recipe for " + cleanPotionName + ", ignoring this stand."
        );
        return true;
    }

    private static boolean needsUpgradeIngredient(BrewingStand stand, String cleanPotionName, int upgradeIngredientIndex) {
        return upgradeIngredientIndex != 0
            && !isFinishedPotionName(cleanPotionName, upgradeIngredientIndex)
            && !cleanPotionName.contains("Water Bottle")
            && !cleanPotionName.contains("Awkward Potion")
            && !Objects.equals(stand.getPotionName(), "\u00a77Empty")
            && !Objects.equals(stand.getPotionName(), "\u00a7cMixed")
            && !Objects.equals(stand.getPotionName(), "\u00a7cNo Ingredient");
    }

    private static String findFirstAvailableIngredient(Set<String> candidateNames) {
        for (String name : candidateNames) {
            if (findFallbackInventorySlot(name) != null) {
                return name;
            }
        }
        return null;
    }

    private static void markStandNoIngredientAndClose(
        AlchemyMacroFeature feature, BrewingStand stand, CooldownTimer timeoutTimer, String logMessage
    ) {
        stand.setPotionName("\u00a7cNo Ingredient");
        NebulaChatLogger.processText(feature.getMacroName(), logMessage);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        timeoutTimer.setBaseDuration(randomScreenDelayDuration());
        timeoutTimer.reset();
    }

    public static boolean areAllBrewSlotsPopulated() {
        for (int slotIdx : ALL_BREW_SLOTS) {
            ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(slotIdx);
            if (stack == null || stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static Integer findFallbackInventorySlot(String itemName) {
        List<ItemStack> fallbackItems = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        for (int idx = 0; idx < fallbackItems.size(); idx++) {
            ItemStack stack = fallbackItems.get(idx);
            if (!stack.isEmpty()
                && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), itemName, true)) {
                return idx;
            }
        }
        return null;
    }

    public static Integer findContainerPlayerSlot(String itemName) {
        for (IndexedValue indexed : (Iterable<IndexedValue>) SkyBlockMenuHelper.INSTANCE.getItemsAlt()) {
            int slotIdx = indexed.component1();
            ItemStack stack = (ItemStack) indexed.component2();
            if (!stack.isEmpty()
                && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), itemName, true)) {
                return slotIdx;
            }
        }
        return null;
    }

    public static void placeItemIntoStandSlot(
        AlchemyMacroFeature feature, CooldownTimer timeoutTimer, int targetStandSlot, String itemName, long delayMs
    ) {
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return;
        }
        Integer sourceSlot = findContainerPlayerSlot(itemName);
        if (sourceSlot == null) {
            return;
        }
        ItemStack sourceStack = MinecraftAccessor.getPlayer().containerMenu.getSlot(sourceSlot).getItem();
        NebulaChatLogger.logText(
            feature.getMacroName(), "Putting " + itemName + " in slot " + targetStandSlot + " from slot " + sourceSlot
        );
        timeoutTimer.setBaseDuration(DurationKt.toDuration(delayMs, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
        if (sourceStack.getCount() == 1) {
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(sourceSlot, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
        } else {
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(sourceSlot, ClickAction.PRIMARY, ContainerInput.PICKUP);
            CoroutineUtils.launch(
                ClientCoroutineScope.getCLIENT_SCOPE(),
                new DelayedTaskCoroutine(delayMs, targetStandSlot, null)
            );
        }
    }

    public static final class BrewingStand {
        public final BlockPos pos;
        public String potionName;
        public String ingredientName;
        public Instant brewEndTime;

        public BrewingStand(BlockPos pos, String potionName, String ingredientName, Instant brewEndTime) {
            this.pos = pos;
            this.potionName = potionName;
            this.ingredientName = ingredientName;
            this.brewEndTime = brewEndTime;
        }

        public BrewingStand(
            BlockPos pos, String potionName, String ingredientName,
            Instant brewEndTime, int mask, DefaultConstructorMarker defaultMarker
        ) {
            this(
                pos,
                (mask & 2) != 0 ? "" : potionName,
                (mask & 4) != 0 ? "" : ingredientName,
                (mask & 8) != 0 ? Instant.Companion.getDISTANT_PAST() : brewEndTime
            );
        }

        public BrewingStand(BlockPos pos) {
            this(pos, null, null, null, 14, null);
        }

        public final BlockPos getPos() { return this.pos; }
        public final String getPotionName() { return this.potionName; }
        public final void setPotionName(String potionName) { this.potionName = potionName; }
        public final void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
        public final Instant getBrewEndTime() { return this.brewEndTime; }

        public final boolean isBrewingActive() {
            return System.INSTANCE.now().compareTo(this.brewEndTime) < 0;
        }

        public final long getRemainingBrewDuration() {
            return KotlinStdlib.durationUnbox(
                (Duration) RangesKt.coerceAtLeast(
                    KotlinStdlib.durationBox(KotlinStdlib.instantMinus(this.brewEndTime, System.INSTANCE.now())),
                    KotlinStdlib.durationBox(KotlinStdlib.durationZero())
                )
            );
        }

        public final void scheduleBrewDuration(long duration) {
            this.brewEndTime = KotlinStdlib.instantPlus(System.INSTANCE.now(), duration);
        }

        public final void clearBrewTimer() {
            this.brewEndTime = Instant.Companion.getDISTANT_PAST();
        }

        @Override
        public String toString() {
            return "BrewingStand(pos=" + this.pos + ", potionName=" + this.potionName
                + ", ingredientName=" + this.ingredientName + ", brewEndTime=" + this.brewEndTime + ")";
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.pos, this.potionName, this.ingredientName, this.brewEndTime);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof BrewingStand that)) {
                return false;
            }
            return Objects.equals(this.pos, that.pos)
                && Objects.equals(this.potionName, that.potionName)
                && Objects.equals(this.ingredientName, that.ingredientName)
                && Objects.equals(this.brewEndTime, that.brewEndTime);
        }
    }

    public static final class DelayedTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final long lastTimestamp;
        public final int counter;

        public DelayedTaskCoroutine(long lastTimestamp, int counter, Continuation continuation) {
            super(2, continuation);
            this.lastTimestamp = lastTimestamp;
            this.counter = counter;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    long halfDelay = DurationKt.toDuration(this.lastTimestamp / 2L, DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(halfDelay, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            if (AlchemyMacroFeature.getBrewingStand() != null) {
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(this.counter, ClickAction.SECONDARY, ContainerInput.PICKUP);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DelayedTaskCoroutine(this.lastTimestamp, this.counter, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((DelayedTaskCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
