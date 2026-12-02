package zip.nebula.client.feature.pelthunter;

import java.awt.Color;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.combat.PeltHunterModule;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PeltEspFeature implements FeatureBase {
    public static final PeltEspFeature INSTANCE = new PeltEspFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(PeltEspFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(PeltEspFeature.class, "showTraces", "getShowTraces()Z", 0),
        new PropertyReference1Impl(PeltEspFeature.class, "autoAccept", "getAutoAccept()Z", 0),
        new PropertyReference1Impl(PeltEspFeature.class, "afterHuntAction", "getAfterHuntAction()I", 0)
    };
    public static final SettingCategory peltEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        PeltHunterModule.INSTANCE.getConfigManager(),
        "Pelt ESP",
        null,
        2,
        null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Pelt ESP",
        null,
        null,
        null,
        28,
        null
    );
    public static final ToggleSetting showTracesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Traces",
        "Shows lines from the middle of the screen to the pelts.",
        null,
        null,
        24,
        null
    );
    public static final ToggleSetting autoAcceptSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Auto Accept",
        "Automatically accepts Trevor quest.",
        null,
        null,
        24,
        null
    );
    public static final DropdownSetting afterHuntActionDelegate;
    public static PeltRarity peltRarity;
    public static Animal animal;
    public static Vec3 targetPosition;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
    public static CooldownTimer cooldownTimer;

    static {
        String[] actions = new String[]{"None", "Warp to Trapper", "Call Trapper"};
        afterHuntActionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "After Hunt Action",
            null,
            actions,
            null,
            number -> PeltEspFeature.handlePeltEsp(KotlinReflectBridge.unboxInt(number)),
            20,
            null
        );
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getShowTraces() {
        return (Boolean) showTracesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getAutoAccept() {
        return (Boolean) autoAcceptSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private int getAfterHuntAction() {
        return ((Number) afterHuntActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    public final PeltRarity getPeltRarity() {
        return peltRarity;
    }

    public final Animal getAnimal() {
        return animal;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return peltEspCategory;
    }

    public final void updatePeltEsp() {
        cooldownTimer = null;
        peltRarity = null;
        animal = null;
        targetPosition = null;
    }

    public static Unit handlePeltEsp(int actionIndex) {
        cooldownTimer = null;
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            cooldownTimer = null;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            return;
        }

        tickAutoCallTrapper();
        if (this.getEnabled()) {
            tickTrackedAnimal();
        }
    }

    private void tickAutoCallTrapper() {
        if (MinecraftAccessor.getPlayer() == null || cooldownTimer == null || !cooldownTimer.hasElapsed(true)) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ABIPHONE"}) == null) {
            cooldownTimer = null;
            NebulaChatLogger.processTextPrimary("Pelt Hunter", "No Abiphone in the hotbar, cannot call Trevor.");
            return;
        }
        NebulaChatLogger.processTextAlt("/call trevor", true);
    }

    private void tickTrackedAnimal() {
        PeltRarity currentRarity = peltRarity;
        if (currentRarity != null) {
            animal = PeltAnimalMatcher.INSTANCE.resolveAnimal(currentRarity);
        } else if (timeoutTimer.hasElapsed(true)) {
            scanForAnyPeltAnimal();
        }

        if (animal != null) {
            targetPosition = animal.position();
        }
    }

    private void scanForAnyPeltAnimal() {
        for (PeltRarity candidate : (Iterable<PeltRarity>) PeltRarity.getEntries()) {
            Animal found = PeltAnimalMatcher.INSTANCE.resolveAnimal(candidate);
            if (found != null) {
                animal = found;
                peltRarity = candidate;
                NebulaChatLogger.processText("Pelt Hunter", "Found " + candidate.name() + " animal");
                return;
            }
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.getEnabled() || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            return;
        }
        if (peltRarity == null || peltRarity.getColor() == null) {
            return;
        }

        Color espColor = peltRarity.getColor();
        Animal currentAnimal = animal;
        if (currentAnimal != null && currentAnimal.isAlive()) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                render3DEvent,
                MobHeadTextureUtil.resolveBoundsForEntity(currentAnimal, render3DEvent.getTickDelta()),
                ColorUtil.withAlpha(espColor, 80),
                ColorUtil.withAlpha(espColor, 150),
                0.0,
                false,
                false,
                8,
                null
            );
            if (this.getShowTraces()) {
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE,
                    render3DEvent,
                    MobHeadTextureUtil.resolveVecForEntity(currentAnimal, render3DEvent.getTickDelta()),
                    espColor,
                    3.0,
                    false,
                    8,
                    null
                );
            }
            return;
        }

        if (targetPosition != null && this.getShowTraces()) {
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, targetPosition, Color.GRAY, 0.0, false, 12, null);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        try {
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
                return;
            }
            handleFarmingIslandChat(receive);
        } catch (Throwable _sneaky) {
            throw KotlinResultUtils.sneakyThrow(_sneaky);
        }
    }

    private void handleFarmingIslandChat(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            cooldownTimer = null;
        }
        if (cooldownTimer != null) {
            updateAbiphoneCooldown(message);
        }

        if (message.startsWith("Accept the trapper")) {
            handleAcceptTrapperPrompt(receive.getMessage());
            return;
        }
        if (message.startsWith("[NPC] Trevor: You can find your")) {
            handleAnimalLocationMessage(message);
            return;
        }
        if (message.startsWith("Killing the animal rewarded you") || message.startsWith("Your mob died randomly")) {
            handleAnimalKilledMessage(message);
            return;
        }
        if (isHuntEndedMessage(message)) {
            handleHuntEndedMessage();
            return;
        }
        if (message.startsWith("You may now Fast Travel to Mushroom Desert - Trapper's Den!")) {
            NebulaChatLogger.processText("Pelt Hunter", "Fast Travel to Trapper's Den unlocked!");
        }
    }

    private boolean isHuntEndedMessage(String message) {
        return message.startsWith("Return to the Trapper soon to get a new animal to hunt!")
            || message.startsWith("You ran out of time and the animal disappeared!")
            || message.startsWith("The animal saw you and disappeared!");
    }

    private void updateAbiphoneCooldown(String message) {
        if (Objects.equals(message, "Unknown Abiphone Contact!")
            || Objects.equals(message, "You have not added this Contact to your Abiphone!")) {
            cooldownTimer = null;
            NebulaChatLogger.processTextPrimary("Pelt Hunter", "Trevor is not an available Abiphone contact.");
            return;
        }
        if (message.startsWith("[NPC] Trevor: You already have a mob spawned")) {
            cooldownTimer = null;
            return;
        }
        if (message.startsWith("[NPC] Trevor: Try coming back in")) {
            CooldownTimer timer = cooldownTimer;
            if (timer != null) {
                timer.rewindByDuration(parseRetryDuration(message));
            }
            return;
        }
        if (message.startsWith("\u2706 RING...") || message.startsWith("[NPC] Trevor:")) {
            CooldownTimer timer = cooldownTimer;
            if (timer != null) {
                timer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
            }
        }
    }

    private long parseRetryDuration(String message) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < message.length(); i++) {
            char ch = message.charAt(i);
            if (Character.isDigit(ch)) {
                digits.append(ch);
            }
        }
        Integer seconds = StringsKt.toIntOrNull(digits.toString());
        if (seconds != null) {
            return DurationKt.toDuration(RangesKt.coerceAtLeast(seconds - 2, 0), DurationUnit.SECONDS);
        }
        return DurationKt.toDuration(10, DurationUnit.SECONDS);
    }

    private void handleAcceptTrapperPrompt(Component rootMessage) {
        cooldownTimer = null;
        if (!this.getAutoAccept()) {
            return;
        }
        for (Component sibling : rootMessage.getSiblings()) {
            ClickEvent clickEvent = sibling.getStyle().getClickEvent();
            if (clickEvent != null && clickEvent.action() == Action.RUN_COMMAND) {
                String command = ((RunCommand) clickEvent).command();
                if (command.endsWith("YES")) {
                    NebulaChatLogger.processTextAlt(command, true);
                    return;
                }
            }
        }
    }

    private void handleAnimalLocationMessage(String message) {
        cooldownTimer = null;
        String lowerText = message.toLowerCase(Locale.ROOT);
        PeltRarity matchedRarity = null;
        for (PeltRarity candidate : (Iterable<PeltRarity>) PeltRarity.getEntries()) {
            Regex pattern = new Regex("\\b" + candidate.name().toLowerCase(Locale.ROOT) + "\\b");
            if (pattern.containsMatchIn(lowerText)) {
                matchedRarity = candidate;
                break;
            }
        }
        peltRarity = matchedRarity;
        animal = null;
        targetPosition = null;
    }

    private void handleAnimalKilledMessage(String message) {
        String beforePelts = KotlinReflectBridge.StringsKt_substringBefore$default(message, " pelts.", null, 2, null);
        Integer parsedPelts = StringsKt.toIntOrNull(KotlinStringUtils.substringAfterLast(beforePelts, " "));
        int peltsEarned = parsedPelts != null ? parsedPelts : 0;

        if (peltsEarned > 0 && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), PeltHunterFeature.INSTANCE)) {
            RotationController.INSTANCE.stopTask();
            PeltHunterFeature.INSTANCE.getPeltsStat().applyDistance(peltsEarned);
            PeltHunterFeature.INSTANCE.getKilledStat().applyDistance(1.0);
            if (peltRarity == PeltRarity.ELUSIVE) {
                JsonObjectBuilder payload = new JsonObjectBuilder();
                JsonElementBuildersKt.put(payload, "peltsEarned", peltsEarned);
                JsonElementBuildersKt.put(payload, "totalPeltsEarned", PeltHunterFeature.INSTANCE.getPeltsStat().toString());
                NebulaTelemetryClient.INSTANCE.sendTelemetryPayload("PELT_ELUSIVE_KILL", payload.build());
            }
        }
        this.updatePeltEsp();
    }

    private void handleHuntEndedMessage() {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), PeltHunterFeature.INSTANCE)) {
            PeltHunterFeature.INSTANCE.executePeltHunterNativeSafe();
        }
        this.updatePeltEsp();
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            return;
        }

        switch (this.getAfterHuntAction()) {
            case 1 -> NebulaChatLogger.processTextAlt("/warp trapper", true);
            case 2 -> {
                CooldownTimer nextCallTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
                nextCallTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
                cooldownTimer = nextCallTimer;
            }
            default -> {
            }
        }
    }

    @Subscribe
    public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
        cooldownTimer = null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updatePeltEsp();
    }

    public static final class PeltAnimalMatcher {
        public static final PeltAnimalMatcher INSTANCE = new PeltAnimalMatcher();

        public final boolean canAnimal(Animal candidate, PeltRarity rarity) {
            double maxHealth = MobHeadTextureUtil.resolveDistanceForEntity(candidate);
            if (candidate instanceof Horse && maxHealth >= 30000.0 && maxHealth <= 60000.0) {
                return rarity == PeltRarity.ELUSIVE;
            }
            double scaledHealth = candidate instanceof Horse ? maxHealth / 2.0 : maxHealth;
            return (int) scaledHealth == rarity.getCounter();
        }

        public final Animal resolveAnimal(PeltRarity rarity) {
            Sequence filtered = SequencesKt.filter(MobHeadTextureUtil.getSequence(), AnimalFilter.INSTANCE);
            Iterator iterator = filtered.iterator();
            while (iterator.hasNext()) {
                Animal candidate = (Animal) iterator.next();
                if (!(candidate instanceof Wolf) && candidate.tickCount > 30 && INSTANCE.canAnimal(candidate, rarity)) {
                    return candidate;
                }
            }
            return null;
        }

        public static final class AnimalFilter implements Function1 {
            public static final AnimalFilter INSTANCE = new AnimalFilter();

            public final Boolean canAnimalFilter(Object obj) {
                return obj instanceof Animal;
            }

            @Override
            public Object invoke(Object obj) {
                return this.canAnimalFilter(obj);
            }
        }
    }
}
