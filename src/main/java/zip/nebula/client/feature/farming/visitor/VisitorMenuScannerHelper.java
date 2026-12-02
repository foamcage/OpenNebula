package zip.nebula.client.feature.farming.visitor;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.SetsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.farming.VisitorMenuParser;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class VisitorMenuScannerHelper {
    private static final Regex VISITOR_HEADER_COUNT_REGEX = new Regex("\\((\\d+)\\)");

    private VisitorMenuScannerHelper() {
    }

    public static void onInventoryOpened(VisitorMenuParser parser, InventoryEvent.InventoryOpened inventoryOpened) {
        String containerTitle = inventoryOpened.getInventory().getText();
        if (!VisitorMenuParser.lookupMap.keySet().contains(containerTitle)) {
            return;
        }
        Map slots = inventoryOpened.getInventory().getLookupMap();
        ItemStack acceptStack = (ItemStack) slots.get(29);
        ItemStack refuseStack = (ItemStack) slots.get(33);
        if (acceptStack == null || refuseStack == null) {
            return;
        }
        if (!acceptStack.getHoverName().getString().contains("Accept Offer")) {
            return;
        }
        if (!refuseStack.getHoverName().getString().contains("Refuse Offer")) {
            return;
        }
        VisitorRewardModel model = (VisitorRewardModel) VisitorMenuParser.lookupMap.get(containerTitle);
        if (model != null) {
            parseAcceptButtonLore(parser, model, acceptStack);
        }
    }

    public static void parseAcceptButtonLore(VisitorMenuParser parser, VisitorRewardModel model, ItemStack stack) {
        List loreLines = SkyBlockItemUtils.resolveItems(stack);
        if (loreLines.isEmpty()) {
            return;
        }
        Map rewardsMap = new LinkedHashMap();
        Map requiredMap = new LinkedHashMap();
        boolean inRewardsSection = false;
        boolean afterRewardsSection = false;
        for (Object rawObj : loreLines) {
            String text = StringsKt.trim(NebulaRuntime.parseTextSecondary((String) rawObj)).toString();
            if (text.contains("Items Required") || text.contains("Rewards")) {
                continue;
            }
            if (afterRewardsSection && text.contains("Click to give!")) {
                model.setEnabled(true);
                model.setNEWItemEnum(VisitorOfferState.HAS_ITEMS);
                break;
            }
            if (afterRewardsSection) {
                continue;
            }
            if (!inRewardsSection && text.isEmpty()) {
                inRewardsSection = true;
            } else if (inRewardsSection && text.isEmpty()) {
                afterRewardsSection = true;
            } else if (inRewardsSection) {
                accumulateRewardEntry(parser, rewardsMap, text);
            } else {
                parseRequiredItemEntry(model, requiredMap, text);
            }
        }
        model.setPrice(requiredMap);
        model.setAmount(rewardsMap);
    }

    private static void accumulateRewardEntry(VisitorMenuParser parser, Map rewardsMap, String text) {
        Pair parsed = parser.parseText(text);
        if (parsed == null) {
            return;
        }
        String rewardName = (String) parsed.component1();
        float delta = ((Number) parsed.component2()).floatValue();
        Float existing = (Float) rewardsMap.get(rewardName);
        float base = existing != null ? existing.floatValue() : 0.0F;
        rewardsMap.put(rewardName, base + delta);
    }

    private static void parseRequiredItemEntry(VisitorRewardModel model, Map requiredMap, String text) {
        if (!text.contains("x") && !text.isEmpty()) {
            requiredMap.put(text, buildRequiredItem(model, text, 1));
            return;
        }
        MatchResult match = KotlinStringUtils.regexFind(VisitorMenuParser.MATCH_PATTERN, text);
        if (match != null) {
            String itemName = (String) match.getGroupValues().get(1);
            int amount = Integer.parseInt(((String) match.getGroupValues().get(2)).replace(",", ""));
            requiredMap.put(itemName, buildRequiredItem(model, itemName, amount));
        }
    }

    private static VisitorRewardModel.Item buildRequiredItem(VisitorRewardModel model, String itemName, int amount) {
        VisitorRewardModel.Item existing = (VisitorRewardModel.Item) model.getPrice().get(itemName);
        if (existing != null) {
            return VisitorRewardModel.Item.copyWithDefaults(existing, null, null, 0.0, amount, 7, null);
        }
        return new VisitorRewardModel.Item(itemName, "", Double.POSITIVE_INFINITY, amount);
    }

    public static void syncVisitorsFromTabList() {
        boolean inVisitorsSection = false;
        int expectedCount = 0;
        int parsedCount = 0;
        int headerLineIdx = 0;
        Map updatedVisitors = new LinkedHashMap();
        List components = TabListManager.INSTANCE.getCurrentDisplayComponents();
        for (int lineIdx = 0; lineIdx < components.size(); lineIdx++) {
            Component component = (Component) components.get(lineIdx);
            String trimmed = StringsKt.trim(component.getString()).toString();
            if (trimmed.startsWith("Visitors:")) {
                inVisitorsSection = true;
                headerLineIdx = lineIdx;
                expectedCount = parseHeaderVisitorCount(trimmed);
                continue;
            }
            if (!inVisitorsSection) {
                continue;
            }
            if (trimmed.contains("Next Visitor") || trimmed.isEmpty() || parsedCount >= expectedCount) {
                break;
            }
            if (tryRegisterTabVisitor(component, trimmed, updatedVisitors)) {
                parsedCount++;
            }
        }
        VisitorMenuParser.enabled = headerLineIdx + expectedCount + 1 <= components.size();
        Set staleKeys = SetsKt.minus(VisitorMenuParser.lookupMap.keySet(), updatedVisitors.keySet());
        if (!staleKeys.isEmpty()) {
            VisitorMenuParser.lookupMap.keySet().removeAll(staleKeys);
        }
        VisitorMenuParser.lookupMap.putAll(updatedVisitors);
    }

    private static int parseHeaderVisitorCount(String headerLine) {
        MatchResult match = KotlinStringUtils.regexFind(VISITOR_HEADER_COUNT_REGEX, headerLine);
        if (match == null) {
            return 0;
        }
        List groups = match.getGroupValues();
        if (groups == null || groups.size() <= 1) {
            return 0;
        }
        String rawDigits = (String) groups.get(1);
        if (rawDigits == null) {
            return 0;
        }
        Integer parsed = StringsKt.toIntOrNull(rawDigits);
        return parsed != null ? parsed.intValue() : 0;
    }

    private static boolean tryRegisterTabVisitor(Component component, String trimmed, Map updatedVisitors) {
        Integer colorRgb = extractComponentColorValue(component);
        VisitorRarityTier tier = VisitorRarityTier.Companion.computeVisitorRarityTier(colorRgb);
        if (tier == null || trimmed.isEmpty()) {
            return false;
        }
        String cleanName = StringsKt.removeSuffix(StringsKt.trim(trimmed).toString(), " NEW!");
        Object model = VisitorMenuParser.lookupMap.getOrDefault(cleanName, new VisitorRewardModel(cleanName, tier));
        updatedVisitors.put(cleanName, model);
        return true;
    }

    private static Integer extractComponentColorValue(Component component) {
        TextColor directColor = component.getStyle().getColor();
        if (directColor != null) {
            return directColor.getValue();
        }
        for (Component sibling : component.getSiblings()) {
            TextColor siblingColor = sibling.getStyle().getColor();
            if (siblingColor != null) {
                return siblingColor.getValue();
            }
        }
        return null;
    }

    public static void bindVisitorEntitiesInWorld() {
        if (VisitorMenuParser.lookupMap.isEmpty() || MinecraftAccessor.getLevel() == null) {
            return;
        }
        Iterable worldEntities = MinecraftAccessor.getLevel().entitiesForRendering();
        for (Object entryObj : VisitorMenuParser.lookupMap.entrySet()) {
            VisitorRewardModel model = (VisitorRewardModel) ((Entry) entryObj).getValue();
            bindSingleVisitorEntity(worldEntities, model);
        }
    }

    private static void bindSingleVisitorEntity(Iterable worldEntities, VisitorRewardModel model) {
        if (model.getEntity() == null) {
            ArmorStand labelStand = findMatchingNameTagStand(worldEntities, model.getName());
            if (labelStand == null) {
                return;
            }
            LivingEntity npcEntity = findClosestNpcNearStand(worldEntities, labelStand);
            if (npcEntity == null) {
                return;
            }
            model.setEntity(npcEntity);
        }
        if (MinecraftAccessor.getLevel().getEntity(model.getEntity().getId()) == null) {
            model.setEntity(null);
        }
    }

    private static ArmorStand findMatchingNameTagStand(Iterable worldEntities, String visitorName) {
        for (Object item : worldEntities) {
            if (!(item instanceof ArmorStand stand) || !stand.hasCustomName()) {
                continue;
            }
            Component customName = stand.getCustomName();
            if (customName == null || !Objects.equals(customName.getString(), visitorName)) {
                continue;
            }
            Integer colorRgb = extractComponentColorValue(customName);
            if (VisitorRarityTier.Companion.computeVisitorRarityTier(colorRgb) != null) {
                return stand;
            }
        }
        return null;
    }

    private static LivingEntity findClosestNpcNearStand(Iterable worldEntities, ArmorStand stand) {
        LivingEntity bestNpc = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (Object item : worldEntities) {
            if (!(item instanceof LivingEntity living) || living instanceof ArmorStand) {
                continue;
            }
            double horizDist = WorldUtils.horizontalDistance(living.position(), stand.position());
            if (horizDist < 0.4 && Double.compare(bestDist, horizDist) > 0) {
                bestNpc = living;
                bestDist = horizDist;
            }
        }
        return bestNpc;
    }

    public static void renderVisitorHighlights(Render3DEvent event) {
        if (VisitorMenuParser.lookupMap.isEmpty()) {
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        for (Object entryObj : VisitorMenuParser.lookupMap.entrySet()) {
            VisitorRewardModel model = (VisitorRewardModel) ((Entry) entryObj).getValue();
            renderSingleVisitor(event, model);
        }
    }

    private static void renderSingleVisitor(Render3DEvent event, VisitorRewardModel model) {
        LivingEntity entity = model.getEntity();
        if (entity == null || MinecraftAccessor.getLevel().getEntity(entity.getId()) == null) {
            return;
        }
        Color baseColor = resolveOfferStateColor(model.getNEWItemEnum());
        Color outlineColor = ColorUtil.withAlpha(baseColor, 160);
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            MobHeadTextureUtil.resolveBoundsForEntity(entity, event.getTickDelta()),
            ColorUtil.withAlpha(outlineColor, 80),
            outlineColor,
            0.0,
            false,
            false,
            56,
            null
        );
        double itemCost = model.getDistanceAlt();
        boolean validCost = !Double.isNaN(itemCost)
            && !Double.isInfinite(itemCost)
            && itemCost > 0.0
            && itemCost < Double.MAX_VALUE;
        if (validCost) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                MobHeadTextureUtil.resolveVecForEntity(entity, event.getTickDelta())
                    .add(0.0, (double) entity.getBbHeight() + 1.75, 0.0),
                NebulaChatLogger.resolveLabelComponent("Cost: " + itemCost),
                outlineColor,
                false,
                0.0,
                false,
                0.0F,
                null,
                248,
                null
            );
        }
    }

    private static Color resolveOfferStateColor(VisitorOfferState state) {
        return switch (state) {
            case NEW -> Color.YELLOW;
            case HAS_ITEMS -> Color.BLUE;
            case ACCEPTED -> Color.GREEN;
            case REFUSED -> Color.RED;
            case IGNORED -> Color.GRAY;
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static Pair parseRewardLine(String rawLine) {
        String cleaned = StringsKt.trim(NebulaRuntime.parseTextSecondary(rawLine)).toString();
        MatchResult match = KotlinStringUtils.regexFind(VisitorMenuParser.MATCH_PATTERN_PRIMARY, cleaned);
        if (match == null) {
            return null;
        }
        String prefixAmount = (String) match.getGroupValues().get(1);
        String suffixCount = (String) match.getGroupValues().get(3);
        String rawQuantity;
        if (!prefixAmount.isEmpty()) {
            rawQuantity = prefixAmount;
        } else if (!suffixCount.isEmpty()) {
            rawQuantity = suffixCount;
        } else {
            rawQuantity = "1";
        }
        int multiplier = rawQuantity.contains("k") ? 1000 : 1;
        String numericPart = KotlinStdlib.replaceString(rawQuantity, "k", "", false, 4).replace(",", "");
        Float parsed = StringsKt.toFloatOrNull(numericPart);
        if (parsed == null) {
            return null;
        }
        float total = parsed.floatValue() * (float) multiplier;
        if (Math.abs(total) <= Float.MAX_VALUE && total > 0.0F) {
            return TuplesKt.to(match.getGroupValues().get(2), total);
        }
        return null;
    }
}
