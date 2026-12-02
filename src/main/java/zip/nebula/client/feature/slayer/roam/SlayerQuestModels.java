package zip.nebula.client.feature.slayer.roam;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class SlayerQuestModels {
    private static final Regex TIER_ROMAN_PATTERN = new Regex("(I{1,3}|IV|V)$");
    private static final Regex PROGRESS_PATTERN = new Regex("\\(?([\\d,.]+k?)/([\\d,.]+k?)\\)?\\s+(?:C\\w+|K\\w+)", RegexOption.IGNORE_CASE);

    private SlayerQuestModels() {
    }

    public static long parseCompactCount(String raw) {
        String text = StringsKt.trim(raw).toString();
        if (StringsKt.endsWith(text, "k", true)) {
            String numeric = KotlinStdlib.replaceString(StringsKt.dropLast(text, 1), ",", ".", false, 4).replace(" ", "");
            Double parsed = StringsKt.toDoubleOrNull(numeric);
            return parsed != null ? (long) (parsed * 1000.0) : 0L;
        }
        String numeric = KotlinStdlib.replaceString(text, ",", "", false, 4).replace(".", "");
        Long parsed = StringsKt.toLongOrNull(numeric);
        return parsed != null ? parsed : 0L;
    }

    public static List<String> extractTabSlayerLines() {
        List<String> result = new ArrayList<>();
        boolean inSection = false;
        for (Object item : TabListManager.INSTANCE.getStrippedLines()) {
            String rawLine = (String) item;
            String trimmed = StringsKt.trim(rawLine).toString();
            if (inSection) {
                if (trimmed.isEmpty()) {
                    break;
                }
                result.add(trimmed);
            } else if (trimmed.contains("Slayer:")) {
                inSection = true;
                result.add(trimmed);
            }
        }
        return result;
    }

    public static SlayerSection parseQuestScoreboard(List<?> rawLines, String headerMarker) {
        List<String> cleaned = cleanLines(rawLines);
        int headerIdx = findHeaderIndex(cleaned, headerMarker);
        if (headerIdx == -1) {
            return null;
        }
        String bossLine = CollectionsKt.getOrNull(cleaned, headerIdx + 1);
        SlayerBossType boss = matchBossType(bossLine);
        int tier = parseBossTier(bossLine);
        List<String> remaining = CollectionsKt.drop(cleaned, headerIdx + 1);
        List<SlayerLine> parsedLines = new ArrayList<>(remaining.size());
        for (String lineText : remaining) {
            parsedLines.add(parseSlayerLine(lineText));
        }
        return new SlayerSection(boss, tier, parsedLines);
    }

    private static List<String> cleanLines(List<?> rawLines) {
        List<String> cleaned = new ArrayList<>(rawLines.size());
        for (Object item : rawLines) {
            String raw = (String) item;
            String stripped = NebulaRuntime.parseTextPrimary(NebulaRuntime.parseTextSecondary(raw));
            cleaned.add(StringsKt.trim(stripped).toString());
        }
        return cleaned;
    }

    private static int findHeaderIndex(List<String> lines, String headerMarker) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(headerMarker)) {
                return i;
            }
        }
        return -1;
    }

    private static SlayerBossType matchBossType(String bossLine) {
        if (bossLine == null) {
            return null;
        }
        for (SlayerBossType candidate : SlayerBossType.values()) {
            if (bossLine.contains(candidate.getLabel())) {
                return candidate;
            }
        }
        return null;
    }

    private static int parseBossTier(String bossLine) {
        if (bossLine == null) {
            return 0;
        }
        MatchResult tierMatch = KotlinStringUtils.regexFind(TIER_ROMAN_PATTERN, bossLine);
        if (tierMatch == null) {
            return 0;
        }
        return switch (tierMatch.getValue()) {
            case "I" -> 1;
            case "II" -> 2;
            case "III" -> 3;
            case "IV" -> 4;
            case "V" -> 5;
            default -> 0;
        };
    }

    private static SlayerLine parseSlayerLine(String lineText) {
        MatchResult progMatch = KotlinStringUtils.regexFind(PROGRESS_PATTERN, lineText);
        Pair<Long, Long> progress = null;
        if (progMatch != null) {
            long current = parseCompactCount(progMatch.getGroupValues().get(1));
            long required = parseCompactCount(progMatch.getGroupValues().get(2));
            progress = TuplesKt.to(current, required);
        }
        boolean slayBoss = lineText.contains("Slay the boss!");
        boolean bossSlain = lineText.contains("Boss slain!");
        return new SlayerLine(progress, slayBoss, bossSlain);
    }

    public record SlayerLine(Pair<Long, Long> progress, boolean slayBoss, boolean bossSlain) {
        public Pair<Long, Long> getProgress() {
            return this.progress;
        }

        public boolean isSlayBoss() {
            return this.slayBoss;
        }

        public boolean isBossSlain() {
            return this.bossSlain;
        }
    }

    public record QuestBoss(SlayerBossType name, int tier) {
        public SlayerBossType getName() {
            return this.name;
        }

        public int getTier() {
            return this.tier;
        }
    }

    public record SlayerSection(SlayerBossType boss, int tier, List<SlayerLine> lines) {
        public SlayerBossType getBoss() {
            return this.boss;
        }

        public int getTier() {
            return this.tier;
        }

        public List<SlayerLine> getLines() {
            return this.lines;
        }
    }

    public static final class AtonedHorrorBoss extends SlayerBossMatcher {
        public static final AtonedHorrorBoss INSTANCE = new AtonedHorrorBoss();
        private static final String[] BOSS_HEAD_TEXTURES = new String[]{
            "ewogICJ0aW1lc3RhbXAiIDogMTYxNDc0MTY0MTc3NiwKICAicHJvZmlsZUlkIiA6ICIzOTg5OGFiODFmMjU0NmQxOGIyY2ExMTE1MDRkZGU1MCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNeVV1aWRJcyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8xZmMwMTg0NDczZmU4ODJkMjg5NWNlN2NiYzgxOTdiZDQwZmY3MGJmMTBkMzc0NWRlOTdiNmMyYTljNWZjNzhmIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=",
            "ewogICJ0aW1lc3RhbXAiIDogMTYwODU2NTQ2MzMyMywKICAicHJvZmlsZUlkIiA6ICJmNzg4YzU5ZGY2MzU0M2MxOGMzY2M5YjczMzM4NGZlNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCd2VlZjY5IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJiMGFhZDJmNGYwNmQyZTBjYTgzYzU0NjI0NjAwNjVmYzRhMGQzMDkzYWI2N2M1NjRhNWFlNWQ4OWRiZjAyYjQiCiAgICB9CiAgfQp9",
            "ewogICJ0aW1lc3RhbXAiIDogMTY5OTYzOTM0Mjk1OCwKICAicHJvZmlsZUlkIiA6ICJkMWYxODM4YjRlMTU0NTk0OGQwMjUwNzNkMzhjNWNjNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJadWthWnVrYW1pIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzhhMmE0N2EzODU5NjRiNjQzZjdmM2RhMjhhZGNkMjcxZjZhZjIwMTFiMTRkYjBhYTg5MDYwMjlhMmNmYTdiOTciCiAgICB9CiAgfQp9"
        };

        @Override
        public boolean isBossEntity(LivingEntity livingEntity) {
            if (!(livingEntity instanceof Zombie)) {
                return false;
            }
            String label = MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null);
            return label != null && NebulaRuntime.isPayloadAlt(label, (Object[]) BOSS_HEAD_TEXTURES);
        }

        @Override
        public boolean isMinibossEntity(LivingEntity livingEntity) {
            if (!(livingEntity instanceof Zombie zombie) || livingEntity instanceof ZombieVillager) {
                return false;
            }
            if (zombie.isDeadOrDying() || zombie.getHealth() < 0.0F || zombie.isInvisible()) {
                return false;
            }
            Item chestItem = zombie.getItemBySlot(EquipmentSlot.CHEST).getItem();
            return Objects.equals(chestItem, Items.DIAMOND_CHESTPLATE)
                || Objects.equals(chestItem, Items.LEATHER_CHESTPLATE)
                || Objects.equals(chestItem, Items.IRON_CHESTPLATE);
        }

        @Override
        public boolean isBossNametag(ArmorStand armorStand) {
            Component customName = armorStand.getCustomName();
            if (customName == null) {
                return false;
            }
            String text = customName.getString();
            if (text == null) {
                return false;
            }
            String[] labels = new String[]{SlayerBossType.RevenantHorror.getLabel(), "Atoned Horror"};
            return NebulaRuntime.valueWithDefaults(text, labels, false, 2, null);
        }
    }

    public static final class BloodfiendBoss extends SlayerBossMatcher {
        public static final BloodfiendBoss INSTANCE = new BloodfiendBoss();
        private static final Regex TIMER_PATTERN = new Regex("\\d{1,2}:\\d{1,2}");

        @Override
        public boolean isBossEntity(LivingEntity livingEntity) {
            if (!(livingEntity instanceof RemotePlayer player)) {
                return false;
            }
            String cleanName = StringsKt.trim(NebulaRuntime.parseTextSecondary(player.getName().getString())).toString();
            return Objects.equals(cleanName, "Bloodfiend");
        }

        @Override
        public boolean isMinibossEntity(LivingEntity livingEntity) {
            return false;
        }

        @Override
        public boolean isBossNametag(ArmorStand armorStand) {
            Component customName = armorStand.getCustomName();
            if (customName == null) {
                return false;
            }
            String raw = customName.getString();
            if (raw == null) {
                return false;
            }
            String parsed = NebulaRuntime.parseTextSecondary(raw);
            if (parsed == null) {
                return false;
            }
            return TIMER_PATTERN.containsMatchIn(StringsKt.trim(parsed).toString());
        }
    }
}
