package zip.nebula.client.feature.economy;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.tracker.MuseumDonationEntry;
import zip.nebula.client.feature.economy.tracker.MuseumProgressSnapshot;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MuseumMacroHudView {
    private static final double ELEANOR_MAX_DISTANCE = 1.5;

    public static final Function2 COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        407498570,
        false,
        (Function2) (composer, number) -> MuseumMacroHudView.composeEntry((Composer) composer, ((Number) number).intValue())
    );

    private MuseumMacroHudView() {
    }

    public static Unit composeEntry(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderSection(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(Composer composer, int changed) {
        composer = composer.startRestartGroup(-1938379327);
        if (composer.shouldExecute(changed != 0, changed & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            MuseumDonationEntry currentEntry = MuseumMacroFeature.INSTANCE.getMuseumDonationEntry();
            MacroHudComponents.renderSection(
                "Museum Macro",
                "diamond_sword.png",
                null,
                MuseumMacroFeature.INSTANCE.getLabel(),
                0L,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    1266874144,
                    true,
                    (Function3) (columnScope, innerComposer, innerChanged) ->
                        composeCardBody(currentEntry, (ColumnScope) columnScope, (Composer) innerComposer, ((Number) innerChanged).intValue()),
                    composer,
                    54
                ),
                composer,
                54,
                6,
                1012
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdate = composer.endRestartGroup();
        if (scopeUpdate != null) {
            scopeUpdate.updateScope(
                (Function2) (recomposer, flags) -> recomposeSection(changed, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCurrentItem(MuseumDonationEntry entry, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            TextStyle titleStyle = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long titleSp = TextUnitKt.getSp(16);
            FontWeight semiBold = FontWeight.Companion.getSemiBold();
            long primaryColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            int ellipsis = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                entry.getLabel(), null, primaryColor, null, titleSp, null, semiBold, null, 0L, null, null, 0L,
                ellipsis, false, 1, 0, null, titleStyle, composer, 1597440, 24960, 110506
            );

            String costLabel = String.format("%,d coins", entry.getTimestamp());
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long bodySp = TextUnitKt.getSp(13);
            CompositionLocal localColor = MacroHudComponents.getCOMPOSITION_LOCAL();
            long subtitleColor = ComposeGraphics.colorUnbox((Color) composer.consume(localColor));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                costLabel, null, subtitleColor, null, bodySp, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, null, bodyStyle, composer, 24576, 0, 131050
            );

            int itemCount = entry.getItems().size();
            if (itemCount > 1) {
                composer.startReplaceGroup(872053602);
                int boughtIndex = RangesKt.coerceAtLeast(MuseumMacroFeature.INSTANCE.getTickCounterPrimary(), 0);
                MacroHudComponents.renderSection((float) boughtIndex / (float) itemCount, boughtIndex + "/" + itemCount, composer, 0, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(872231387);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCardBody(MuseumDonationEntry currentEntry, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            if (currentEntry != null) {
                composer.startReplaceGroup(1570058589);
                MacroHudComponents.renderSectionSecondary(
                    "Current Item",
                    ComposableLambdaKt.rememberComposableLambda(
                        -425992985,
                        true,
                        (Function3) (scope, innerComposer, innerChanged) ->
                            composeCurrentItem(currentEntry, (ColumnScope) scope, (Composer) innerComposer, ((Number) innerChanged).intValue()),
                        composer,
                        54
                    ),
                    composer,
                    54
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1570985954);
                composer.endReplaceGroup();
            }

            List<HudStat> primaryStats = CollectionsKt.listOf(
                new HudStat("Items Found", String.valueOf(MuseumMacroFeature.INSTANCE.getCount())),
                new HudStat("Remaining", String.valueOf(MuseumMacroFeature.INSTANCE.getCountPrimary())),
                new HudStat("Donated", String.format("%,d", (long) MuseumMacroFeature.INSTANCE.getItemsDonated().getDistance())),
                new HudStat("XP Gained", String.format("%,d", (long) MuseumMacroFeature.INSTANCE.getXPGained().getDistance()))
            );
            List<HudStat> secondaryStats = CollectionsKt.listOf(
                MacroHudComponents.createSessionTime(MuseumMacroFeature.INSTANCE.getSessionStats()),
                new HudStat("Purse", String.format("%,.0f", SkyBlockProfileTracker.INSTANCE.getAmount())),
                new HudStat("Spent", String.format("%,d", (long) MuseumMacroFeature.INSTANCE.getCoinsSpent().getDistance()))
            );
            MacroHudComponents.renderSectionExtra(
                primaryStats, secondaryStats, composer, HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit recomposeSection(int changed, Composer composer, int ignored) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static RemotePlayer findNearestEleanorNpc(Vec3 targetEyePos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || level.players() == null) {
            return null;
        }
        RemotePlayer closest = null;
        double closestDist = Double.MAX_VALUE;
        for (Player player : level.players()) {
            if (!(player instanceof RemotePlayer remotePlayer)) {
                continue;
            }
            if (!MobHeadTextureUtil.matchesPlayerSecondary(remotePlayer)) {
                continue;
            }
            double dist = remotePlayer.getEyePosition().distanceTo(targetEyePos);
            if (dist < ELEANOR_MAX_DISTANCE && dist < closestDist) {
                closest = remotePlayer;
                closestDist = dist;
            }
        }
        return closest;
    }

    static List<String> collectLockedItemNames(List<?> menuItems, boolean donateHighestTierOnly) {
        List<ItemStack> grayDyes = new ArrayList<>();
        for (Object item : menuItems) {
            ItemStack stack = (ItemStack) item;
            if (stack.getItem() instanceof DyeItem && SkyBlockItemUtils.resolveDyeColor(stack) == DyeColor.GRAY) {
                grayDyes.add(stack);
            }
        }
        NebulaChatLogger.logText("Found " + grayDyes.size() + " items locked.");

        List<String> eligibleNames = new ArrayList<>();
        for (ItemStack stack : grayDyes) {
            if (isEligibleLockedItem(stack, donateHighestTierOnly)) {
                eligibleNames.add(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()));
            }
        }
        return eligibleNames;
    }

    private static boolean isEligibleLockedItem(ItemStack stack, boolean donateHighestTierOnly) {
        if (!donateHighestTierOnly) {
            return true;
        }
        for (Object lineObj : SkyBlockItemUtils.resolveItems(stack)) {
            String cleanLine = StringsKt.trim(NebulaRuntime.parseTextSecondary((String) lineObj)).toString();
            if (StringsKt.startsWith(cleanLine, "Donating", true)) {
                return false;
            }
        }
        return true;
    }

    static List<String> collectSelectedCategoryNames(String[] allCategories, int[] selectedIndices) {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < allCategories.length; i++) {
            if (ArraysKt.contains(selectedIndices, i)) {
                selected.add(allCategories[i]);
            }
        }
        return selected;
    }

    static IndexedValue<?> findPurchasedInventorySlot(Iterable<?> menuSlots, Set<String> purchasedUuids, String fallbackHoverLabel) {
        for (Object elem : menuSlots) {
            IndexedValue<?> indexed = (IndexedValue<?>) elem;
            String itemUuid = SkyBlockItemUtils.resolveTextSecondary((ItemStack) indexed.getValue());
            if (!itemUuid.isEmpty() && purchasedUuids.contains(itemUuid)) {
                return indexed;
            }
        }
        for (Object elem : menuSlots) {
            IndexedValue<?> indexed = (IndexedValue<?>) elem;
            ItemStack stack = (ItemStack) indexed.getValue();
            String hoverName = NebulaRuntime.parseTextSecondary(StringsKt.trim(stack.getHoverName().getString()).toString());
            if (Objects.equals(hoverName, fallbackHoverLabel)) {
                return indexed;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    static void logDonationPlanSummary(String macroName, MuseumProgressSnapshot snapshot, Function1<Entry, CharSequence> entryFormatter) {
        int creditedCount = 0;
        long totalCoins = 0L;
        int totalXp = 0;
        for (Object item : snapshot.getItems()) {
            MuseumDonationEntry entry = (MuseumDonationEntry) item;
            creditedCount += entry.getItemsPrimary().size();
            totalCoins += entry.getTimestamp();
            totalXp += entry.getCount();
        }
        String suffix = creditedCount > 0 ? ", crediting " + creditedCount + " more along the way." : ".";
        String message = String.format(
            "Donating " + snapshot.getItems().size() + " items for %,d coins (+%,d SkyBlock XP)",
            totalCoins,
            totalXp
        ) + suffix;
        NebulaChatLogger.processTextAlternate(macroName, message);

        if (!snapshot.getLookupMap().isEmpty()) {
            String skipped = KotlinStdlib.joinToString(
                snapshot.getLookupMap().entrySet(), null, null, null, 0, null, entryFormatter, 31
            );
            NebulaChatLogger.processTextPrimary(macroName, "Skipped: " + skipped);
        }
    }
}
