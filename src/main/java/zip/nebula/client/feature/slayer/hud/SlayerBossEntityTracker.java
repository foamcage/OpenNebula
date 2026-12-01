package zip.nebula.client.feature.slayer.hud;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
public final class SlayerBossEntityTracker {

    public static final SlayerBossEntityTracker INSTANCE = new SlayerBossEntityTracker();

    public static final SlayerBossEntityTracker.EntitySnapshot entry = new SlayerBossEntityTracker.EntitySnapshot();

    public static final SlayerBossEntityTracker.EntitySnapshot secondaryEntry = new SlayerBossEntityTracker.EntitySnapshot();

    public static final Regex SLAYER_BOSS_PATTERN = new Regex("^(?:(\\w+)'s? )?SLAYER BOSS$");

    public static final Regex ALT_SLAYER_BOSS_PATTERN = new Regex("^SLAYER BOSS! The .+ spawned!$");

    public static final IntRange intRange = new IntRange(-1, 5);

    public static int count;

    public static Integer secondaryCount;

    public static LivingEntity livingEntity;

    public static ArmorStand armorStand;

    public static ArmorStand secondaryArmorStand;

    public static Vec3 position;

    public static Vec3 secondaryPosition;

    public static final boolean canHandleLivingEntity(LivingEntity livingEntity2) {
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2);
    }

    public static final boolean canHandleCount(int idx, LivingEntity livingEntity2) {
        if (!(livingEntity2 instanceof ArmorStand) && !(livingEntity2 instanceof Player) && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2)) {
            IntRange intRange2 = intRange;
            int first = intRange2.getFirst();
            int last = intRange2.getLast();
            int index = count - livingEntity2.tickCount - idx;
            if ((first <= index) && (index <= last)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (ALT_SLAYER_BOSS_PATTERN.matches(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString())) {
            secondaryCount = count;
        }
    }

    public final boolean canHandleEntity(Entity entity) {
        String str = this.resolveText(entity);
        boolean flag;
        if (str != null) {
            String text = str;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            flag = Objects.equals(player != null ? MobHeadTextureUtil.matchesPlayerPrimary(player, text) : null, true);
        } else {
            flag = false;
        }
        return flag;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LivingEntity livingEntity2 = null;
        EntityType entityType = null;
        int idx = count++;
        if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.None && SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.BossSlain && SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && !RouteExecutor.INSTANCE.isRunning()) {
            if (livingEntity != null && livingEntity.getHealth() <= 0.0F) {
                if (!new PlayerInteractionEvent.SecondaryEntityAttack(livingEntity.position(), livingEntity).postEvent()) {
                    if (armorStand != null) {
                        armorStand.discard();
                    }
                    NebulaChatLogger.logText("Boss entity died, resetting boss");
                    new PlayerInteractionEvent.EntityAttack(livingEntity.position(), livingEntity).postEvent();
                    SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.BossSlain, "entity-death");
                    livingEntity = null;
                    SlayerQuestTracker.INSTANCE.updateExtraActive();
                }
            } else {
                if (MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand)) {
                    ArmorStand armorStand2 = this.resolveLivingEntity();
                    if (armorStand2 == null) {
                        this.updateSecondaryCount();
                        return;
                    }
                    ArmorStand armorStand3 = armorStand2;
                    armorStand = armorStand3;
                    secondaryCount = null;
                    Vec3 vec = armorStand3.position();
                    int tickCount = armorStand3.tickCount;
                    float amount = NebulaRuntime.computeFactor(armorStand3.distanceTo(MinecraftAccessor.getPlayer()), 1);
                    int index = tickCount;
                    Vec3 vec2 = vec;
                    NebulaChatLogger.logText("Boss name tag found: " + armorStand3 + " at " + vec2 + ", age " + index + ", " + amount + " away");
                }
                if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand)) {
                    ArmorStand armorStand4 = (ArmorStand) secondaryEntry.resolveLivingEntity(this.resolveArmorStand(armorStand), secondaryArmorStand);
                    if (armorStand4 != null) {
                        secondaryArmorStand = armorStand4;
                        NebulaChatLogger.logText("Boss additional name tag found: " + armorStand4 + " at " + armorStand4.position());
                    }
                    if (MobHeadTextureUtil.matchesEntityPrimaryAlt(secondaryArmorStand)) {
                        return;
                    }
                }
                if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand)) {
                    LivingEntity livingEntity3 = entry.resolveLivingEntity(this.resolveLivingEntity(armorStand), livingEntity);
                    if (livingEntity3 == null) {
                        return;
                    }
                    Vec3 vec3;
                    SlayerQuestStage slayerQuestStage;
                    String str;
                    label70: {
                        livingEntity2 = livingEntity3;
                        entityType = livingEntity2.getType();
                        vec3 = livingEntity2.position();
                        slayerQuestStage = SlayerQuestTracker.INSTANCE.getUiState();
                        if (livingEntity != null) {
                            LivingEntity livingEntity4 = livingEntity;
                            SlayerQuestStage slayerQuestStage2 = slayerQuestStage;
                            Vec3 vec4 = vec3;
                            EntityType entityType2 = entityType;
                            String text = ", replacing " + livingEntity4;
                            entityType = entityType2;
                            vec3 = vec4;
                            slayerQuestStage = slayerQuestStage2;
                            str = text;
                            if (text != null) {
                                break label70;
                            }
                        }
                        str = "";
                    }
                    String text2 = str;
                    SlayerQuestStage slayerQuestStage3 = slayerQuestStage;
                    Vec3 vec5 = vec3;
                    EntityType entityType3 = entityType;
                    NebulaChatLogger.logText("Boss candidate matched near name tag: " + entityType3 + " at " + vec5 + ", quest=" + slayerQuestStage3 + text2);
                    SlayerQuestTracker.INSTANCE.setSecondaryUi(SlayerQuestTracker.INSTANCE.getAltUi());
                    livingEntity = livingEntity2;
                    boolean flag = SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.BossSpawned, "entity-found");
                    livingEntity3 = livingEntity;
                    MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                    LivingEntity livingEntity5 = livingEntity3;
                    NebulaChatLogger.logText("Posting BossSpawned for " + livingEntity5 + " (transitioned=" + flag + ", macro=" + activeMacro + ")");
                    new PlayerInteractionEvent.AlternateEntityAttack(livingEntity).postEvent();
                    this.setPosition(null);
                    secondaryPosition = null;
                    livingEntity3 = livingEntity;
                    vec3 = livingEntity.position();
                    float health = livingEntity.getHealth();
                    boolean matched = MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
                    Vec3 vec6 = vec3;
                    LivingEntity livingEntity6 = livingEntity3;
                    NebulaChatLogger.logText("Boss entity found: " + livingEntity6 + " at " + vec6 + ", " + matched + " " + health);
                }
            }
        }
    }

    public final boolean canHandleEntitySecondary(Entity entity) {
        return this.resolveText(entity) != null;
    }

    public static final boolean canHandleArmorStand(ArmorStand armorStand2) {
        SlayerBossMatcher entry2 = SlayerQuestTracker.INSTANCE.getEntry();
        return (entry2 != null) && (entry2.isBossNametag(armorStand2));
    }

    public final ArmorStand getSecondaryArmorStand() {
        return secondaryArmorStand;
    }

    public final void setPosition(Vec3 vec) {
        position = vec;
    }

    public final ArmorStand getArmorStand() {
        return armorStand;
    }

    private LivingEntity resolveLivingEntity(ArmorStand armorStand2, Sequence sequence, LivingEntity livingEntity2) {
        Sequence sequence2 = SequencesKt.distinct(SequencesKt.filter(SequencesKt.plus(sequence, CollectionsKt.listOfNotNull(livingEntity2)), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerBossEntityTracker.canHandleLivingEntity((LivingEntity) livingEntity))));
        List list = SequencesKt.toList(SequencesKt.sortedWith(sequence2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            LivingEntity cmpLivingEntity2 = (LivingEntity) _cmpA1;
            Comparable cmpComparable = WorldUtils.horizontalDistance(cmpLivingEntity2.position(), (armorStand2).position());
            cmpLivingEntity2 = (LivingEntity) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalDistance(cmpLivingEntity2.position(), (armorStand2).position()));
        })));
        LivingEntity livingEntity3 = (LivingEntity) CollectionsKt.firstOrNull(list);
        if (livingEntity3 == null) {
            return null;
        } else {
            LivingEntity livingEntity4 = livingEntity3;
            livingEntity3 = (LivingEntity) CollectionsKt.getOrNull(list, 1);
            if (livingEntity3 == null) {
                return livingEntity4;
            } else {
                LivingEntity livingEntity5 = livingEntity3;
                return WorldUtils.horizontalDistance(livingEntity5.position(), armorStand2.position()) > WorldUtils.horizontalDistance(livingEntity4.position(), armorStand2.position()) * 2.0 ? livingEntity4 : null;
            }
        }
    }

    private ArmorStand resolveLivingEntity() {
        LivingEntity livingEntity2;
        if (livingEntity != null) {
            LivingEntity livingEntity3 = livingEntity;
            livingEntity2 = !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity3) ? livingEntity3 : null;
        } else {
            livingEntity2 = null;
        }
        LivingEntity livingEntity4 = livingEntity2;
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, SlayerBossEntityTracker.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> SlayerBossEntityTracker.canHandleLivingEntity(livingEntity4, (ArmorStand) armorStand)));
        Iterator it = sequence.iterator();
        if (!it.hasNext()) {
            livingEntity2 = null;
        } else {
            Object obj = it.next();
            if (!it.hasNext()) {
                livingEntity2 = (LivingEntity) obj;
            } else {
                ArmorStand armorStand2 = (ArmorStand) obj;
                int tickCount = armorStand2.tickCount;
                do {
                    Object item = it.next();
                    ArmorStand armorStand3 = (ArmorStand) item;
                    int tickCount2 = armorStand3.tickCount;
                    if (tickCount > tickCount2) {
                        obj = item;
                        tickCount = tickCount2;
                    }
                } while (it.hasNext());
                livingEntity2 = (LivingEntity) obj;
            }
        }
        return (ArmorStand) livingEntity2;
    }

    public static final boolean canHandleLivingEntitySecondary(LivingEntity livingEntity2) {
        SlayerBossMatcher entry2 = SlayerQuestTracker.INSTANCE.getEntry();
        return (entry2 != null) && (entry2.isBossEntity(livingEntity2));
    }

    public static final boolean canHandleLivingEntity(LivingEntity livingEntity2, ArmorStand armorStand2) {
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand2) && INSTANCE.canHandleEntity(armorStand2) && (livingEntity2 == null || INSTANCE.resolveBounds(armorStand2).intersects(livingEntity2.getBoundingBox()));
    }

    public final LivingEntity getLivingEntity() {
        return livingEntity;
    }

    private String resolveText(Entity entity) {
        if (!(entity instanceof ArmorStand)) {
            return null;
        } else {
            Component customName = ((ArmorStand) entity).getCustomName();
            if (customName != null) {
                String text = customName.getString();
                if (text != null) {
                    String str = NebulaRuntime.parseTextSecondary(text);
                    if (str != null) {
                        String text2 = StringsKt.trim(str).toString();
                        if (text2 != null) {
                            String text3 = text2;
                            MatchResult match = SLAYER_BOSS_PATTERN.matchEntire(text3);
                            if (match != null) {
                                List groups = match.getGroupValues();
                                if (groups != null) {
                                    return (String) groups.get(1);
                                }
                            }
                            return null;
                        }
                    }
                }
            }
            return null;
        }
    }

    private ArmorStand resolveArmorStand(ArmorStand armorStand2) {
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(this.resolveBounds(armorStand2));
        return (ArmorStand) this.resolveLivingEntity(armorStand2, SequencesKt.filter(SequencesKt.filter(sequence, SlayerBossEntityTracker.AltActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> SlayerBossEntityTracker.canHandleArmorStand((ArmorStand) armorStand))), secondaryArmorStand);
    }

    private void updateSecondaryCount() {
        if (secondaryCount != null) {
            int idx = secondaryCount;
            if (livingEntity == null && count - idx > intRange.getLast()) {
                secondaryCount = null;
                Sequence sequence = MobHeadTextureUtil.getSequence();
                sequence = SequencesKt.filter(SequencesKt.filter(sequence, SlayerBossEntityTracker.FallbackActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerBossEntityTracker.canHandleCount(idx, (LivingEntity) livingEntity)));
                Iterator it = sequence.iterator();
                Object obj;
                if (!it.hasNext()) {
                    obj = null;
                } else {
                    Object item = it.next();
                    if (!it.hasNext()) {
                        obj = item;
                    } else {
                        LivingEntity livingEntity2 = (LivingEntity) item;
                        float maxHealth = livingEntity2.getMaxHealth();
                        do {
                            Object item2 = it.next();
                            LivingEntity livingEntity3 = (LivingEntity) item2;
                            float maxHealth2 = livingEntity3.getMaxHealth();
                            if (Float.compare(maxHealth, maxHealth2) < 0) {
                                item = item2;
                                maxHealth = maxHealth2;
                            }
                        } while (it.hasNext());
                        obj = item;
                    }
                }
                obj = (LivingEntity) obj;
                if ((LivingEntity) obj != null) {
                    LivingEntity livingEntity4 = (LivingEntity) obj;
                    secondaryPosition = livingEntity4.position();
                    float amount = NebulaRuntime.computeFactor(livingEntity4.distanceTo(MinecraftAccessor.getPlayer()), 1);
                    EntityType type = livingEntity4.getType();
                    Vec3 vec = livingEntity4.position();
                    float maxHealth3 = livingEntity4.getMaxHealth();
                    EntityType entityType = type;
                    float amount2 = amount;
                    NebulaChatLogger.logText("No label of our boss in sight, it spawned " + amount2 + " away: " + entityType + " with " + maxHealth3 + " health at " + vec);
                }
            }
        }
    }

    public final Vec3 getPosition() {
        return position;
    }

    private AABB resolveBounds(ArmorStand armorStand2) {
        return WorldUtils.boxAround(armorStand2.position(), 2.0, 4.0, 2.0);
    }

    public final Vec3 getSecondaryPosition() {
        return secondaryPosition;
    }

    public final double getLivingEntityAlt() {
        return livingEntity != null && livingEntity.getHealth() != 1024.0F ? (double) livingEntity.getHealth() / MobHeadTextureUtil.resolveDistanceForEntity(livingEntity) * 100.0 : 100.0;
    }

    private LivingEntity resolveLivingEntity(ArmorStand armorStand2) {
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(this.resolveBounds(armorStand2));
        return this.resolveLivingEntity(armorStand2, SequencesKt.filter(SequencesKt.filter(sequence, SlayerBossEntityTracker.SecondaryActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerBossEntityTracker.canHandleLivingEntitySecondary((LivingEntity) livingEntity))), livingEntity);
    }

    public final void updateLivingEntity() {
        livingEntity = null;
        armorStand = null;
        secondaryArmorStand = null;
        position = null;
        secondaryPosition = null;
        secondaryCount = null;
        entry.updateLivingEntity();
        secondaryEntry.updateLivingEntity();
    }

    public final boolean canHandleEntityAlt(Entity entity) {
        String str = this.resolveText(entity);
        CharSequence text = str;
        if (text != null && text.length() != 0) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (!(player != null) || (!MobHeadTextureUtil.matchesPlayerPrimary(player, str))) {
                return true;
            }
        }
        return false;
    }

    public static final class ActionCallback implements Function1 {

        public static final SlayerBossEntityTracker.ActionCallback INSTANCE = new SlayerBossEntityTracker.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }


    public static final class EntitySnapshot {

        public LivingEntity livingEntity;

        public int count;

        public final LivingEntity resolveLivingEntity(LivingEntity livingEntity2, LivingEntity livingEntity3) {
            if (livingEntity2 == null || Objects.equals(livingEntity2, livingEntity3)) {
                this.updateLivingEntity();
                return null;
            } else if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity3)) {
                this.updateLivingEntity();
                return livingEntity2;
            } else {
                if (!Objects.equals(livingEntity2, this.livingEntity)) {
                    this.livingEntity = livingEntity2;
                    this.count = 0;
                }
                int idx = this.count++;
                if (this.count < 20) {
                    return null;
                } else {
                    this.updateLivingEntity();
                    return livingEntity2;
                }
            }
        }

        public final void updateLivingEntity() {
            this.livingEntity = null;
            this.count = 0;
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public static final SlayerBossEntityTracker.SecondaryActionCallback INSTANCE = new SlayerBossEntityTracker.SecondaryActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class AltActionCallback implements Function1 {

        public static final SlayerBossEntityTracker.AltActionCallback INSTANCE = new SlayerBossEntityTracker.AltActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class FallbackActionCallback implements Function1 {

        public static final SlayerBossEntityTracker.FallbackActionCallback INSTANCE = new SlayerBossEntityTracker.FallbackActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }
}
