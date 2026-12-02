package zip.nebula.client.feature.visuals;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Entity;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.duck.ChatComponentAccess;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.mixins.render.MixinDisplay_TextDisplay;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.Nick;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.LegacyColorTextParser;
import zip.nebula.client.util.text.RichFormattedCharSequence;

public final class NickProtectFormatter {
    public static final NickProtectFormatter INSTANCE = new NickProtectFormatter();
    public static final TextColor textColor = TextColor.fromRgb(11141290);
    public static final Cache cache = Caffeine.newBuilder()
        .expireAfterAccess(1L, TimeUnit.MINUTES)
        .maximumSize(2000L)
        .build();
    public static volatile Cache cachePrimary = createSequenceCache();
    public static volatile Cache cacheSecondary = createSequenceCache();
    public static volatile boolean enabled;
    public static final AtomicBoolean activeFlag = new AtomicBoolean();
    public static final Regex MATCH_PATTERN = new Regex(
        "(?<level>(?:\u00a7.)*\\[(?:\u00a7.)*\\d+(?:\u00a7.)*])? ?(?<emblem>(?:\u00a7.)*[^\\w\\s\u00a7\\[\\]])? ?(?<prefix>(?:\u00a7.)*\\[\\w\\w\\w(?:(?:\u00a7.)*\\+{1,2})?(?:\u00a7.)*])? ?(?<dungeonclass>\\[\\w])? ?(?:\u00a7.)*(?<username>[0-9a-fA-F]{8}-(?:[0-9a-fA-F]{4}-){3}[0-9a-fA-F]{12}|[0-9a-fA-F]{32}|\\w{3,16})(?:\u00a7.)*(?:'s)?(?:\u00a7.)*"
    );

    private static Cache createSequenceCache() {
        return Caffeine.newBuilder().expireAfterAccess(1L, TimeUnit.MINUTES).maximumSize(2000L).build();
    }

    public static final Set getItemSet() {
        return NickCosmeticAnimator.getItemSet();
    }

    @SuppressWarnings("unchecked")
    public static final void setItemSet(Set set) {
        NickCosmeticAnimator.setItemSet(set);
    }

    public final void runNativeAction() {
        ClientEventBus.processPayloadPrimary(this);
        if (NebulaClient.INSTANCE.isDevUser()) {
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new NickCosmeticAnimator.AsyncTask(null));
        }
    }

    public final void applyCosmeticDTO(CosmeticDTO cosmeticDTO) {
        NickCosmeticAnimator.removeCosmeticByDto(cosmeticDTO);
        processNickProtectFormatter(this, false, 1, null);
    }

    public final void applyCosmeticDTOPrimary(CosmeticDTO cosmeticDTO) {
        if (NickCosmeticAnimator.registerCosmetic(cosmeticDTO)) {
            processNickProtectFormatter(this, false, 1, null);
        }
    }

    public final void applyItems(List list) {
        NickCosmeticAnimator.replaceAllCosmetics(list);
        processNickProtectFormatter(this, false, 1, null);
    }

    public final void applyLabel(String username) {
        if (NickCosmeticAnimator.removeLocalNick(username)) {
            processNickProtectFormatter(this, false, 1, null);
        }
    }

    public final void applyLabel(String username, String replacement) {
        if (NickCosmeticAnimator.putLocalNick(username, replacement)) {
            processNickProtectFormatter(this, false, 1, null);
        }
    }

    public final void applyEnabled(boolean includeDevBadges) {
        NickCosmeticAnimator.rebuildActiveHashes(includeDevBadges);
        cache.invalidateAll();
        cachePrimary = createSequenceCache();
        cacheSecondary = createSequenceCache();
        this.scheduleUiRefresh();
    }

    public static void processNickProtectFormatter(
        NickProtectFormatter formatter, boolean includeDevBadges, int mask, Object marker
    ) {
        boolean effectiveFlag = (mask & 1) != 0 ? ClientGeneralSettings.INSTANCE.getShowNebulaBadges() : includeDevBadges;
        formatter.applyEnabled(effectiveFlag);
    }

    private void scheduleUiRefresh() {
        if (activeFlag.compareAndSet(false, true)) {
            NebulaRuntime.processCompletionCallbackSecondary(NickProtectFormatter::updateStatePrimary);
        }
    }

    public static final void updateStatePrimary() {
        activeFlag.set(false);
        Gui gui = MinecraftAccessor.getInstance().gui;
        ChatComponent chat = (gui != null && gui.hud != null) ? gui.hud.getChat() : null;
        if (chat instanceof ChatComponentAccess chatAccess) {
            chatAccess.nebula$refreshTrimmedMessages();
        }

        ClientLevel level = MinecraftAccessor.getInstance().level;
        if (level == null) {
            return;
        }
        Iterable entities = level.entitiesForRendering();
        if (entities == null) {
            return;
        }
        for (Object item : entities) {
            Entity entity = (Entity) item;
            if (entity instanceof TextDisplay) {
                ((MixinDisplay_TextDisplay) entity).nebulaClient$setClientDisplayCache(null);
            }
        }
    }

    public final FormattedText transformFormattedText(FormattedText formattedText) {
        if (!NickCosmeticAnimator.hasCandidateInFormattedText(formattedText, enabled)) {
            return formattedText;
        }
        RichFormattedCharSequence transformed = this.transformContext(this.computeContext(formattedText));
        if (transformed == null) {
            return formattedText;
        }
        FormattedText cachedText = transformed.getCachedFormattedText();
        return cachedText != null ? cachedText : formattedText;
    }

    @SuppressWarnings("unchecked")
    public final FormattedText transformFormattedTextPrimary(FormattedText formattedText) {
        if (!NickCosmeticAnimator.hasCandidateInFormattedText(formattedText, false)) {
            return formattedText;
        }
        RichFormattedCharSequence sourceSeq = this.computeContext(formattedText);
        if (sourceSeq.isPrimaryEnabled()) {
            return formattedText;
        }
        NickCosmeticAnimator.DataHolder holder = (NickCosmeticAnimator.DataHolder) cacheSecondary.get(
            sourceSeq, key -> resolveDataHolderForContextPrimary((RichFormattedCharSequence) key)
        );
        RichFormattedCharSequence markedContext = holder.getContext();
        if (markedContext == null) {
            return formattedText;
        }
        enabled = true;
        return markedContext.getCachedFormattedText();
    }

    public final FormattedCharSequence transformFormattedCharSequence(FormattedCharSequence sequence) {
        if (!NickCosmeticAnimator.hasCandidateInCharSequence(sequence, enabled)) {
            return sequence;
        }
        RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
        sequence.accept(preparedText);
        RichFormattedCharSequence transformed = this.transformContext(preparedText.getState());
        return transformed != null ? transformed : sequence;
    }

    @SuppressWarnings("unchecked")
    public final String transformLabel(String str) {
        if (!NickCosmeticAnimator.hasCandidateInString(str)) {
            return str;
        }
        String cached = (String) cache.getIfPresent(str);
        if (cached != null) {
            return cached;
        }

        StringBuilder sb = new StringBuilder();
        int cursor = 0;
        boolean hasAnimated = false;
        boolean anyReplaced = false;
        Iterable<MatchResult> matches = KotlinResultUtils.iterable(
            KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, str, 0, 2, null)
        );
        for (MatchResult match : matches) {
            MatchGroup userGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "username");
            if (userGroup == null) {
                continue;
            }
            NickCosmeticAnimator.NickHolder holder = resolveDefaultNickHolder(userGroup.getValue());
            if (holder == null) {
                continue;
            }
            hasAnimated |= holder.isEnabledPrimary();
            anyReplaced = true;
            cursor = appendStringReplacement(str, cursor, match, userGroup, holder, sb);
        }

        if (!anyReplaced) {
            cache.put(str, str);
            return str;
        }
        sb.append(str, cursor, str.length());
        String result = sb.toString();
        if (!hasAnimated) {
            cache.put(str, result);
        }
        return result;
    }

    private static int appendStringReplacement(
        String str,
        int cursor,
        MatchResult match,
        MatchGroup userGroup,
        NickCosmeticAnimator.NickHolder holder,
        StringBuilder sb
    ) {
        Nick nick = holder.getNick();
        String customPrefix = nick != null ? nick.getPrefix() : null;
        MatchGroup prefixGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "prefix");
        if (customPrefix != null && prefixGroup != null) {
            sb.append(str, cursor, prefixGroup.getRange().getFirst());
            sb.append(customPrefix);
            sb.append(str, prefixGroup.getRange().getLast() + 1, userGroup.getRange().getFirst());
        } else {
            sb.append(str, cursor, userGroup.getRange().getFirst());
        }
        if (holder.isEnabled()) {
            sb.append("\u00a75[N] \u00a7r");
        }
        String customName = (nick != null && nick.getNick() != null) ? nick.getNick() : userGroup.getValue();
        sb.append(customName);
        return userGroup.getRange().getLast() + 1;
    }

    private static NickCosmeticAnimator.NickHolder resolveDefaultNickHolder(String username) {
        return NickCosmeticAnimator.resolveNickHolder(
            username, cosmetic -> NickCosmeticAnimator.resolveAnimatedNick((NickCosmeticAnimator.NickCosmetic) cosmetic)
        );
    }

    @SuppressWarnings("unchecked")
    private RichFormattedCharSequence transformContext(RichFormattedCharSequence seq) {
        Cache seqCache = cachePrimary;
        NickCosmeticAnimator.DataHolder cached = (NickCosmeticAnimator.DataHolder) seqCache.getIfPresent(seq);
        if (cached != null) {
            return cached.getContext();
        }
        NickCosmeticAnimator.DataHolder computed = seq.isPrimaryEnabled()
            ? this.resolveMarkedDataHolder(seq)
            : this.resolveRegexDataHolder(seq, false);
        if (!computed.isEnabled()) {
            seqCache.put(seq, computed);
        }
        return computed.getContext();
    }

    private NickCosmeticAnimator.DataHolder resolveMarkedDataHolder(RichFormattedCharSequence seq) {
        RichFormattedCharSequence.PreparedText out = new RichFormattedCharSequence.PreparedText();
        boolean hasAnimated = false;
        int idx = 0;
        int total = seq.getCount();

        while (idx < total) {
            LabelHolder mark = seq.resolveCountPrimary(idx);
            int runEnd = idx + 1;
            while (runEnd < total && seq.resolveCountPrimary(runEnd) == mark) {
                runEnd++;
            }
            if (mark != null && runEnd - idx == mark.getCountSecondary()) {
                RichFormattedCharSequence markedCtx = mark.getContext();
                NickCosmeticAnimator.NickHolder holder = resolveDefaultNickHolder(mark.getLabel());
                if (holder == null) {
                    RichFormattedCharSequence.PreparedText.invokeWithDefaults(out, markedCtx, 0, 0, 6, null);
                } else {
                    hasAnimated |= holder.isEnabledPrimary();
                    this.appendStyledNickRun(out, markedCtx, 0, mark.getCount(), mark.getCountPrimary(), markedCtx.getCount(), holder);
                }
            } else {
                out.processRichFormattedCharSequence(seq, idx, runEnd);
            }
            idx = runEnd;
        }
        return new NickCosmeticAnimator.DataHolder(out.getState(), hasAnimated);
    }

    private NickCosmeticAnimator.DataHolder resolveRegexDataHolder(RichFormattedCharSequence seq, boolean embedMarks) {
        RichFormattedCharSequence.PreparedText out = null;
        int cursor = 0;
        boolean hasAnimated = false;
        Iterable<MatchResult> matches = KotlinResultUtils.iterable(
            KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, seq.formatText(), 0, 2, null)
        );

        for (MatchResult match : matches) {
            MatchGroup userGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "username");
            if (userGroup == null) {
                continue;
            }
            MatchGroup prefixGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "prefix");
            String username = userGroup.getValue();
            int userStart = userGroup.getRange().getFirst();
            int userEnd = userGroup.getRange().getLast() + 1;
            int spanStart = resolveSpanStart(prefixGroup, userStart);
            int prefixEnd = prefixGroup != null ? prefixGroup.getRange().getLast() + 1 : -1;

            NickCosmeticAnimator.NickHolder holder = embedMarks
                ? this.resolveWidestNickHolder(username, seq, spanStart, prefixEnd, userStart)
                : resolveDefaultNickHolder(username);
            if (holder == null) {
                continue;
            }
            hasAnimated |= holder.isEnabledPrimary();
            if (out == null) {
                out = new RichFormattedCharSequence.PreparedText();
            }
            out.processRichFormattedCharSequence(seq, cursor, spanStart);
            this.appendMatchedRichSpan(out, seq, username, spanStart, prefixEnd, userStart, userEnd, holder, embedMarks);
            cursor = userEnd;
        }

        if (out == null) {
            return new NickCosmeticAnimator.DataHolder(null, hasAnimated);
        }
        RichFormattedCharSequence.PreparedText.invokeWithDefaults(out, seq, cursor, 0, 4, null);
        return new NickCosmeticAnimator.DataHolder(out.getState(), hasAnimated);
    }

    private void appendMatchedRichSpan(
        RichFormattedCharSequence.PreparedText out,
        RichFormattedCharSequence seq,
        String username,
        int spanStart,
        int prefixEnd,
        int userStart,
        int userEnd,
        NickCosmeticAnimator.NickHolder holder,
        boolean embedMarks
    ) {
        if (!embedMarks) {
            this.appendStyledNickRun(out, seq, spanStart, prefixEnd, userStart, userEnd, holder);
            return;
        }
        int relPrefixEnd = prefixEnd >= 0 ? prefixEnd - spanStart : -1;
        LabelHolder mark = new LabelHolder(username, sliceSequence(seq, spanStart, userEnd), relPrefixEnd, userStart - spanStart);
        RichFormattedCharSequence.PreparedText temp = new RichFormattedCharSequence.PreparedText();
        this.appendStyledNickRun(temp, mark.getContext(), 0, mark.getCount(), mark.getCountPrimary(), mark.getContext().getCount(), holder);
        appendWithNickMark(out, temp.getState(), mark);
    }

    private NickCosmeticAnimator.NickHolder resolveWidestNickHolder(
        String username, RichFormattedCharSequence seq, int spanStart, int prefixEnd, int userStart
    ) {
        return NickCosmeticAnimator.resolveNickHolder(username, cosmetic -> {
            RichFormattedCharSequence prefixSlice = prefixEnd >= 0 ? sliceSequence(seq, spanStart, prefixEnd) : null;
            return NickCosmeticAnimator.resolveWidestNick(
                (NickCosmeticAnimator.NickCosmetic) cosmetic, seq, spanStart, prefixEnd, userStart, prefixSlice
            );
        });
    }

    private static int resolveSpanStart(MatchGroup prefixGroup, int userStart) {
        if (prefixGroup != null) {
            IntRange range = prefixGroup.getRange();
            if (range != null) {
                return range.getFirst();
            }
        }
        return userStart;
    }

    private static void appendWithNickMark(
        RichFormattedCharSequence.PreparedText out, RichFormattedCharSequence markedState, LabelHolder mark
    ) {
        Style lastSourceStyle = null;
        Style markedStyle = Style.EMPTY;
        int len = markedState.getCount();
        for (int i = 0; i < len; i++) {
            Style current = markedState.resolveTextStyle(i);
            if (current != lastSourceStyle) {
                lastSourceStyle = current;
                markedStyle = DynamicTextStyleHelper.withNickMark(current, mark);
            }
            out.processTextStyle(markedStyle, markedState.resolveCount(i));
        }
        mark.setCountSecondary(len);
    }

    private void appendStyledNickRun(
        RichFormattedCharSequence.PreparedText out,
        RichFormattedCharSequence seq,
        int spanStart,
        int prefixEnd,
        int userStart,
        int userEnd,
        NickCosmeticAnimator.NickHolder holder
    ) {
        Nick nick = holder.getNick();
        String customPrefix = nick != null ? nick.getPrefix() : null;
        if (customPrefix != null && prefixEnd >= 0) {
            RichFormattedCharSequence parsedPrefix = LegacyColorTextParser.INSTANCE.resolveText(
                customPrefix, seq.resolveTextStyle(spanStart)
            );
            RichFormattedCharSequence.PreparedText.invokeWithDefaults(out, parsedPrefix, 0, 0, 6, null);
            out.processRichFormattedCharSequence(seq, prefixEnd, userStart);
        } else {
            out.processRichFormattedCharSequence(seq, spanStart, userStart);
        }

        Style userStyle = seq.resolveTextStyle(userStart);
        if (holder.isEnabled()) {
            out.processText("[N] ", userStyle.withColor(textColor));
        }
        if (nick != null) {
            RichFormattedCharSequence parsedNick = LegacyColorTextParser.INSTANCE.resolveText(nick.getNick(), userStyle);
            RichFormattedCharSequence.PreparedText.invokeWithDefaults(out, parsedNick, 0, 0, 6, null);
        } else {
            out.processRichFormattedCharSequence(seq, userStart, userEnd);
        }
    }

    private static RichFormattedCharSequence sliceSequence(RichFormattedCharSequence seq, int start, int end) {
        RichFormattedCharSequence.PreparedText out = new RichFormattedCharSequence.PreparedText();
        out.processRichFormattedCharSequence(seq, start, end);
        return out.getState();
    }

    private RichFormattedCharSequence computeContext(FormattedText formattedText) {
        RichFormattedCharSequence.PreparedText out = new RichFormattedCharSequence.PreparedText();
        StringDecomposer.iterateFormatted(formattedText, Style.EMPTY, out);
        return out.getState();
    }

    public static final NickCosmeticAnimator.DataHolder resolveDataHolderForContextPrimary(RichFormattedCharSequence seq) {
        return INSTANCE.resolveRegexDataHolder(seq, true);
    }

    public static final NickCosmeticAnimator.DataHolder resolveDataHolderForFunction(Function1 callback, Object obj) {
        return (NickCosmeticAnimator.DataHolder) callback.invoke(obj);
    }

    public static final class LabelHolder {
        public static final int COUNT = 8;

        public final String label;
        public final RichFormattedCharSequence context;
        public final int count;
        public final int countPrimary;
        public int countSecondary;

        public LabelHolder(String label, RichFormattedCharSequence context, int count, int countPrimary) {
            this.label = label;
            this.context = context;
            this.count = count;
            this.countPrimary = countPrimary;
        }

        public final String getLabel() { return this.label; }
        public final RichFormattedCharSequence getContext() { return this.context; }
        public final int getCount() { return this.count; }
        public final int getCountPrimary() { return this.countPrimary; }
        public final int getCountSecondary() { return this.countSecondary; }
        public final void setCountSecondary(int countSecondary) { this.countSecondary = countSecondary; }
    }
}
