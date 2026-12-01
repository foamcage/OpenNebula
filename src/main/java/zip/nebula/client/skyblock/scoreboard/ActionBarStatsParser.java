package zip.nebula.client.skyblock.scoreboard;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.azureaaron.hmapi.data.rank.MonthlyPackageRank;
import net.azureaaron.hmapi.data.rank.PackageRank;
import net.azureaaron.hmapi.data.rank.PlayerRank;
import net.azureaaron.hmapi.network.packet.v1.s2c.PlayerInfoS2CPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PlayerInfoPacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class ActionBarStatsParser {

    public static final ActionBarStatsParser INSTANCE = new ActionBarStatsParser();

    public static final Pattern REGEX_PATTERN;

    public static final Pattern PRIMARY_REGEX_PATTERN;

    public static final Pattern SECONDARY_REGEX_PATTERN;

    public static final Pattern ALTERNATE_REGEX_PATTERN;

    public static final Pattern FALLBACK_REGEX_PATTERN;

    public static final Pattern EXTENDED_REGEX_PATTERN;

    public static final Pattern INTERNAL_REGEX_PATTERN;

    public static final Pattern DIRECT_REGEX_PATTERN;

    public static int count = -1;

    public static int primaryCount = -1;

    public static int secondaryCount;

    public static long timestamp;

    public static int alternateCount = -1;

    public static int fallbackCount = -1;

    public static int extendedCount = -1;

    public static long primaryTimestamp;

    public static long secondaryTimestamp;

    public static int internalCount = -1;

    public static int directCount = -1;

    public static long alternateTimestamp;

    public static long fallbackTimestamp;

    public static int cachedCount = -1;

    public static int resolvedCount = -1;

    public static int checkedCount;

    public static int filteredCount = -1;

    public static int normalizedCount = -1;

    public static long extendedTimestamp;

    public static ActionBarStatsParser.Mode nestedState = ActionBarStatsParser.Mode.NON;

    public static boolean enabled;

    public final long getPrimaryTimestamp() {
        return primaryTimestamp;
    }

    public final int getFallbackCount() {
        return fallbackCount;
    }

    public final long getSecondaryTimestamp() {
        return secondaryTimestamp;
    }

    public final int getInternalCount() {
        return internalCount;
    }

    public final int getExtendedCount() {
        return extendedCount;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.processTarget();
    }

    public final long getAlternateTimestamp() {
        return alternateTimestamp;
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Integer intVal = null;
        Integer intVal2 = null;
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundSystemChatPacket) {
            ClientboundSystemChatPacket clientboundSystemChatPacket = (packet instanceof ClientboundSystemChatPacket ? (ClientboundSystemChatPacket) packet : null);
            if (clientboundSystemChatPacket.overlay()) {
                String text = clientboundSystemChatPacket.content().getString();
                try {
                    Object actionBarStatsParser = this;
                    Matcher matcher = REGEX_PATTERN.matcher(text);
                    if (matcher.find()) {
                        label171: {
                            count = Integer.parseInt((matcher.group("health")).replace(",", ""));
                            primaryCount = Integer.parseInt((matcher.group("max")).replace(",", ""));
                            String str = matcher.group("healing");
                            if (str != null) {
                                String text2 = str.replace(",", "");
                                if (text2 != null) {
                                    Integer parsedInt = StringsKt.toIntOrNull(text2);
                                    if (parsedInt != null) {
                                        intVal = parsedInt;
                                        break label171;
                                    }
                                }
                            }
                            intVal = 0;
                        }
                        secondaryCount = intVal;
                        timestamp = System.currentTimeMillis();
                    }
                    actionBarStatsParser = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable) {
                    Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                }
                try {
                    Object actionBarStatsParser2 = this;
                    Matcher matcher2 = PRIMARY_REGEX_PATTERN.matcher(text);
                    if (matcher2.find()) {
                        alternateCount = Integer.parseInt((matcher2.group("defense")).replace(",", ""));
                    }
                    actionBarStatsParser2 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable2) {
                    Object item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
                }
                try {
                    Object actionBarStatsParser3 = this;
                    Matcher matcher3 = ALTERNATE_REGEX_PATTERN.matcher(text);
                    if (matcher3.find()) {
                        label158: {
                            fallbackCount = Integer.parseInt((matcher3.group("mana")).replace(",", ""));
                            extendedCount = Integer.parseInt((matcher3.group("max")).replace(",", ""));
                            String text3 = matcher3.group("overflow");
                            if (text3 != null) {
                                String text4 = text3.replace(",", "");
                                if (text4 != null) {
                                    Integer parsedInt2 = StringsKt.toIntOrNull(text4);
                                    if (parsedInt2 != null) {
                                        intVal2 = parsedInt2;
                                        break label158;
                                    }
                                }
                            }
                            intVal2 = 0;
                        }
                        resolvedCount = intVal2;
                        primaryTimestamp = System.currentTimeMillis();
                    }
                    actionBarStatsParser3 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable3) {
                    Object item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable3));
                }
                try {
                    Object actionBarStatsParser4 = this;
                    Matcher matcher4 = FALLBACK_REGEX_PATTERN.matcher(NebulaRuntime.parseTextSecondary(text));
                    if (matcher4.find()) {
                        internalCount = Integer.parseInt((matcher4.group("vitality")).replace(",", ""));
                        directCount = Integer.parseInt((matcher4.group("max")).replace(",", ""));
                        alternateTimestamp = System.currentTimeMillis();
                    }
                    actionBarStatsParser4 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable4) {
                    Object item3 = KotlinResultUtils.of(ResultKt.createFailure(throwable4));
                }
                Object item4;
                try {
                    item4 = this;
                    Matcher matcher5 = INTERNAL_REGEX_PATTERN.matcher(text);
                    if (!matcher5.find()) {
                        checkedCount = 0;
                    } else {
                        CharSequence text5 = matcher5.group("stack");
                        Regex regex = new Regex("[^0-9]");
                        String text6 = "";
                        checkedCount = Integer.parseInt(regex.replace(text5, text6));
                    }
                    Matcher matcher6 = INTERNAL_REGEX_PATTERN.matcher(text);
                    int idx;
                    if (matcher6.find()) {
                        CharSequence text7 = matcher6.group("stack");
                        Regex regex2 = new Regex("[^0-9]");
                        String text8 = "";
                        idx = Integer.parseInt(regex2.replace(text7, text8));
                    } else {
                        idx = 0;
                    }
                    checkedCount = idx;
                    item4 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable5) {
                    item4 = KotlinResultUtils.of(ResultKt.createFailure(throwable5));
                }
                if (KotlinResultUtils.exceptionOrNull(item4) != null) {
                    checkedCount = 0;
                }
                if (text.contains("NOT ENOUGH MANA")) {
                    fallbackCount = 0;
                    resolvedCount = 0;
                    primaryTimestamp = System.currentTimeMillis();
                    secondaryTimestamp = primaryTimestamp;
                }
                if (text.contains("NOT ENOUGH VITALITY")) {
                    internalCount = 0;
                    alternateTimestamp = System.currentTimeMillis();
                    fallbackTimestamp = alternateTimestamp;
                }
                try {
                    item4 = this;
                    Matcher matcher7 = DIRECT_REGEX_PATTERN.matcher(NebulaRuntime.parseTextSecondary(text));
                    if (matcher7.find()) {
                        Double value = NebulaRuntime.resolveValue(matcher7.group("fuel"));
                        if (value != null) {
                            double value2 = value;
                            Double value3 = NebulaRuntime.resolveValue(matcher7.group("max"));
                            if (value3 != null) {
                                double value4 = value3;
                                filteredCount = (int) value2;
                                normalizedCount = (int) value4;
                                extendedTimestamp = System.currentTimeMillis();
                            }
                        }
                    }
                    item4 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable6) {
                    item4 = KotlinResultUtils.of(ResultKt.createFailure(throwable6));
                }
                try {
                    item4 = this;
                    Matcher matcher8 = EXTENDED_REGEX_PATTERN.matcher(text);
                    if (matcher8.find()) {
                        cachedCount = MinecraftAccessor.getPlayer().experienceLevel;
                    }
                    item4 = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable7) {
                    item4 = KotlinResultUtils.of(ResultKt.createFailure(throwable7));
                }
            }
        }
    }

    private void processTarget() {
        count = -1;
        primaryCount = -1;
        secondaryCount = 0;
        timestamp = 0L;
        alternateCount = -1;
        fallbackCount = -1;
        extendedCount = -1;
        internalCount = -1;
        directCount = -1;
        alternateTimestamp = 0L;
        cachedCount = -1;
        resolvedCount = -1;
        checkedCount = 0;
        filteredCount = -1;
        normalizedCount = -1;
        extendedTimestamp = 0L;
        enabled = false;
    }

    public final int getNormalizedCount() {
        return normalizedCount;
    }

    public final int getResolvedCount() {
        return resolvedCount;
    }

    public final long getExtendedTimestamp() {
        return extendedTimestamp;
    }

    public final int getFilteredCount() {
        return filteredCount;
    }

    public final Integer getIndex() {
        if (internalCount >= 0 && directCount > 0) {
            long val = (System.currentTimeMillis() - alternateTimestamp) / (long) 1000;
            return (int) Math.min((long) directCount, (long) internalCount + val * (long) ((int) ((double) directCount * 0.05)));
        } else {
            return null;
        }
    }

    public final int getSecondaryCount() {
        return secondaryCount;
    }

    public final int getCount() {
        return (int) (MinecraftAccessor.getPlayer().getAbilities().getWalkingSpeed() * (float) 1000);
    }

    public final int getPrimaryCount() {
        return primaryCount;
    }

    static {
        String str = "\u00a7[6c](?<health>[\\d,]+)/(?<max>[\\d,]+)\ue010(?: *\\+\u00a7c(?<healing>[\\d,]+).)?";
        byte byteVal = 0;
        REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "\u00a7a(?<defense>[\\d,]+)\ue008";
        byteVal = 0;
        PRIMARY_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "\u00a7b-([\\d,]+) Mana \\(\u00a7.*?\\)";
        byteVal = 0;
        SECONDARY_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "\u00a7b(?<mana>[\\d,]+)/(?<max>[\\d,]+)\ue003(?: Mana|\\s*\u00a73(?<overflow>[\\d,]+)\ue017)?";
        byteVal = 0;
        ALTERNATE_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "(?<vitality>[\\d,]+)/(?<max>[\\d,]+)\ue028";
        byteVal = 0;
        FALLBACK_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "\u00a7[a7](?:[\\d,]+m)?[\\d,]+s\ue020 Left *";
        byteVal = 0;
        EXTENDED_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "(?:\u00a76|\u00a76\u00a7l)(?<stack>\\d+[\u1750\u2051|\u0489\u046a\u26b6])";
        byteVal = 0;
        INTERNAL_REGEX_PATTERN = Pattern.compile(str, byteVal);
        str = "(?<fuel>[\\d,.]+[kM]?)/(?<max>[\\d,.]+[kM]?) Drill Fuel";
        byteVal = 0;
        DIRECT_REGEX_PATTERN = Pattern.compile(str, byteVal);
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final boolean isCount(int idx) {
        return fallbackCount >= 0 && System.currentTimeMillis() - primaryTimestamp <= 3000L && this.getCountPrimary() < idx;
    }

    @Subscribe
    public final void onPlayerInfoPacketEvent(PlayerInfoPacketEvent playerInfoPacketEvent) {
        PlayerInfoS2CPacket packet = playerInfoPacketEvent.getPacket();
        boolean flag = packet.packageRank() != PackageRank.NONE || packet.playerRank() != PlayerRank.NORMAL || packet.monthlyPackageRank() != MonthlyPackageRank.NONE;
        nestedState = flag ? ActionBarStatsParser.Mode.RANKED : ActionBarStatsParser.Mode.NON;
        enabled = true;
    }

    public final int getCheckedCount() {
        return checkedCount;
    }

    public final long getFallbackTimestamp() {
        return fallbackTimestamp;
    }

    public final int getCountPrimary() {
        return fallbackCount + resolvedCount;
    }

    public static enum Mode {

        NON, RANKED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
