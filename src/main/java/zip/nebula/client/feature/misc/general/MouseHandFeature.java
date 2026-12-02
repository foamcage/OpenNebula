package zip.nebula.client.feature.misc.general;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.List;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.SplitMixRandom;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.HandProfile;
import zip.nebula.client.util.rotation.human.HandTraits;
import zip.nebula.client.util.rotation.human.MeasuredHand;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.rotation.human.MouseTrajectoryProfile;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MouseHandFeature implements FeatureBase, SettingsOwner {
    private static final int MIN_TURNS_FOR_CALIBRATION = 20;
    private static final int CURRENT_HAND_GENERATION = 2;
    private static final int RECORDED_HAND_MAX_TEXT_LENGTH = 1_000_000;
    private static final double MIN_REACTION_TIME_MS = 150.0;
    private static final double MAX_REACTION_TIME_MS = 320.0;
    private static final double FULL_SPEED_REFERENCE = 100.0;

    public static final MouseHandFeature INSTANCE = new MouseHandFeature();
    public static final SettingCategory mouseHandCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        MiscModule.INSTANCE.getConfigManager(), "Mouse Hand", null, 2, null
    );
    public static final Role role = Role.User;
    public static final List ITEMS = CollectionsKt.listOf(
        new HudPanelEntry(
            "Mouse Hand Recording",
            (Function0) MouseHandFeature::hasActiveRecorder,
            MouseHandCalibrationWorker.HUD_COMPOSABLE_CONTENT
        )
    );
    public static final List ACTIVE_ITEMS;
    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableState currentMutableState = ComposeStateUtils.mutableStateOf(false);
    public static final DropdownSetting dropdownSetting;

    public static final SliderSetting speedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getSpeed(), "Speed",
        "How fast strokes are, by Fitts' law. Faster hands are less precise and overshoot more.",
        null, null, 0, null, (Function0) MouseHandFeature::hasRecordedHand, null, 376, null
    );
    public static final SliderSetting precisionSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getPrecision(), "Precision",
        "How tightly strokes land around the aimed spot. Limited by Speed: at most "
            + (int) HandTraits.COMPANION.resolveCompanionFast(FULL_SPEED_REFERENCE) + " at full speed.",
        null, null, 0, null, null, null, 504, null
    );
    public static final SliderSetting overshootSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getOvershoot(), "Overshoot",
        "How often the first stroke goes past the target and comes back. Raised by Speed: at least "
            + (int) HandTraits.COMPANION.resolveCompanionCached(FULL_SPEED_REFERENCE) + " at full speed.",
        null, null, 0, null, (Function0) MouseHandFeature::hasRecordedHand, null, 376, null
    );
    public static final SliderSetting reactionTimeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getReactionMs(), "Reaction Time",
        "Milliseconds before the hand notices something unexpected (a server rotation, a target jumping away). Corrections start about a third of it after a stroke slows down.",
        MIN_REACTION_TIME_MS, MAX_REACTION_TIME_MS, 0, null, null, null, 480, null
    );
    public static final SliderSetting steadinessSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getSteadiness(), "Steadiness",
        "How little the hand wobbles and wavers off its path while moving. Limited by Speed: at most "
            + (int) HandTraits.COMPANION.resolveCompanion(FULL_SPEED_REFERENCE) + " at full speed. A hand at rest never shakes.",
        null, null, 0, null, (Function0) MouseHandFeature::hasRecordedHand, null, 376, null
    );
    public static final SliderSetting curveSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getCurve(), "Curve",
        "How much strokes bend. A hand bends strokes in the same direction the same way.",
        null, null, 0, null, (Function0) MouseHandFeature::hasRecordedHand, null, 376, null
    );
    public static final SliderSetting holdActivitySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, HandTraits.COMPANION.getHandTraits().getActivity(), "Hold Activity",
        "How often the hand nudges the view a little while holding it on a target, staying on the target.",
        null, null, 0, null, null, null, 504, null
    );
    public static final ToggleSetting leftHandedSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Left Handed", "Mirrors which way horizontal strokes bend.",
        (Function0) MouseHandFeature::hasRecordedHand, null, 16, null
    );
    public static final ActionSetting randomizeSetting = FeatureBase.buttonSettingWithDefaults(
        INSTANCE, (Function0) MouseHandFeature::updateMouseHandNow, "Randomize",
        "Draws a new hand from the population of players.",
        (Function0) MouseHandFeature::formatRandomize, (Function0) MouseHandFeature::hasRecordedHand, null, 32, null
    );
    public static final ActionSetting recordSetting = FeatureBase.buttonSettingWithDefaults(
        INSTANCE, (Function0) MouseHandFeature::updateMouseHandLocal, "Record",
        "Measures your hand from your own mouse while you play, then moves macro rotations like it. Act natural and play the way you always do. Don't force yourself to make different rotations, that measures a hand that isn't yours. Press again to stop. A few hundred turns, usually 5 to 10 minutes of play, measure the hand fully. Nothing is recorded while a menu is open or a macro turns your view. Recording again replaces the recorded hand.",
        (Function0) MouseHandFeature::formatStopRecording, null, null, 48, null
    );
    public static final ActionSetting addToRecordingSetting = FeatureBase.buttonSettingWithDefaults(
        INSTANCE, (Function0) MouseHandFeature::updateMouseHandCached, "Add to Recording",
        "Records more of your mouse and adds it to the recorded hand, to adjust it with more of your movements. Act natural, as when recording.",
        (Function0) MouseHandFeature::formatAddTo, (Function0) MouseHandFeature::isAddOrForgetHidden, null, 32, null
    );
    public static final ActionSetting forgetRecordingSetting = FeatureBase.buttonSettingWithDefaults(
        INSTANCE, (Function0) MouseHandFeature::updateMouseHandNext, "Forget Recording",
        "Deletes the recorded hand and goes back to the values above.",
        (Function0) MouseHandFeature::formatForgetRecording, (Function0) MouseHandFeature::isAddOrForgetHidden, null, 32, null
    );
    public static final SliderSetting handGenerationSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0, "Hand Generation", null, 0, 1000, 0, null,
        (Function0) MouseHandFeature::alwaysHidden, null, 356, null
    );
    public static final TextSetting recordedHandSetting = FeatureBase.textSettingWithDefaults(
        INSTANCE, "", "Recorded Hand", null, RECORDED_HAND_MAX_TEXT_LENGTH,
        (Function0) MouseHandFeature::alwaysHidden, null, 36, null
    );
    public static final List<SliderSetting> CURRENT_ITEMS;
    public static boolean active;
    public static boolean currentActive;

    static {
        HandTraits[] presets = new HandTraits[] {
            null,
            HandTraits.COMPANION.getHandTraitsNow(),
            HandTraits.COMPANION.getHandTraits(),
            HandTraits.COMPANION.getHandTraitsDirect(),
            HandTraits.COMPANION.getHandTraitsSafe()
        };
        ACTIVE_ITEMS = CollectionsKt.listOf(presets);
        FeatureBase.decoratorSettingWithDefaults(
            INSTANCE, "How your hand moves",
            "Macro rotations move like a person on a mouse: quick strokes that land a little short or long and get corrected. These values describe that person. They were randomized for you on first launch. Per-macro rotation speed settings still scale them.",
            null, null, (Function0) MouseHandFeature::hasRecordedHand, null, 44, null
        );
        FeatureBase.decoratorSettingWithDefaults(
            INSTANCE, "Your recorded hand",
            "Macro rotations move like your own mouse: speed, curve, handedness, overshoots, corrections and steadiness were measured from your play. The values below can't be measured from free play, so they stay yours to set. Per-macro rotation speed settings still scale the hand.",
            null, null, (Function0) MouseHandFeature::lacksRecordedHand, null, 44, null
        );
        dropdownSetting = INSTANCE.selectorSetting(
            0, "Preset", "Fills in the values below. Changing any of them switches back to Custom.",
            new String[] {"Custom", "Calm", "Average", "Quick", "Precise"},
            MouseHandFeature::hasRecordedHand,
            number -> MouseHandFeature.handleMouseHand(KotlinReflectBridge.unboxInt(number))
        );
        CURRENT_ITEMS = List.of(
            speedSetting, precisionSetting, overshootSetting, reactionTimeSetting,
            steadinessSetting, curveSetting, holdActivitySetting
        );
        for (SliderSetting slider : CURRENT_ITEMS) {
            slider.addChangeListener((Function1) number -> MouseHandFeature.onTraitSliderChanged((Number) number));
        }
        leftHandedSetting.addChangeListener((Function1) boolVal -> MouseHandFeature.handleLeftHandedChanged((Boolean) boolVal));
        recordedHandSetting.addChangeListener((Function1) str -> MouseHandFeature.handleRecordedHandTextChanged((String) str));
    }

    public static final boolean alwaysHidden() { return true; }
    public static final boolean hasRecordedHand() { return INSTANCE.getMeasuredHand() != null; }
    public static final boolean lacksRecordedHand() { return INSTANCE.getMeasuredHand() == null; }
    public static final boolean hasActiveRecorder() { return INSTANCE.getHandRecorder() != null; }
    public static final boolean isAddOrForgetHidden() { return INSTANCE.getMeasuredHand() == null || INSTANCE.getHandRecorder() != null; }
    public static final String formatAddTo() { return "Add to Recording"; }
    public static final String formatForgetRecording() { return "Forget Recording"; }
    public static final String formatRandomize() { return "Randomize"; }
    public static final TextSetting getRecordedHand() { return recordedHandSetting; }

    public final HandProfile getMotorProfile() {
        return this.getHandTraits().resolveMotorProfile(this.getMeasuredHand());
    }

    private void stopRecordingAndMeasure() {
        MouseMovementSimulator recorder = this.getHandRecorder();
        if (recorder == null) {
            return;
        }
        this.setHandRecorder(null);
        int recordedMovements = recorder.getSplineGenerator().getMovements();
        if (recordedMovements < MIN_TURNS_FOR_CALIBRATION) {
            NebulaChatLogger.processTextSecondary(
                "Mouse Hand",
                "Only " + recordedMovements + " turns were recorded, too few to measure your hand. Record for longer."
            );
            return;
        }
        MouseTrajectoryProfile combinedProfile = this.resolveCombinedTrajectory(recorder);
        HandTraits traits = this.getHandTraits();
        this.setMeasuringState(true);
        CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            Dispatchers.getDefault(),
            new MouseHandCalibrationWorker.AsyncFetchCoroutine(combinedProfile, traits, null)
        );
    }

    private MouseTrajectoryProfile resolveCombinedTrajectory(MouseMovementSimulator recorder) {
        if (!recorder.isEnabled()) {
            return recorder.getSplineGenerator();
        }
        CalibrationStorage existingStorage = this.getCalibrationStorage();
        if (existingStorage == null || existingStorage.getStats() == null) {
            return recorder.getSplineGenerator();
        }
        MouseTrajectoryProfile merged = existingStorage.getStats().resolveMouseTrajectory(recorder.getSplineGenerator());
        return merged != null ? merged : recorder.getSplineGenerator();
    }

    public static final String formatStopRecording() {
        if (INSTANCE.isMeasuring()) {
            return "Measuring...";
        }
        if (INSTANCE.getHandRecorder() != null) {
            return "Stop Recording";
        }
        return INSTANCE.getMeasuredHand() != null ? "Record Again" : "Record";
    }

    public final MouseMovementSimulator getHandRecorder() {
        return (MouseMovementSimulator) ((State) activeMutableState).getValue();
    }

    private void setHandRecorder(MouseMovementSimulator recorder) {
        activeMutableState.setValue(recorder);
    }

    private void onManualTraitEdited() {
        if (active) {
            return;
        }
        this.clampDependentTraitSliders();
        if (currentActive) {
            dropdownSetting.setValue(0);
        }
    }

    public static final void handleMouseHandFeature(MouseHandFeature feature, boolean measuring) {
        feature.setMeasuringState(measuring);
    }

    private void applyHandTraitsToSliders(HandTraits traits) {
        HandTraits clamped = HandTraits.copyWithDefaults(traits, 0.0, 1, null);
        active = true;
        speedSetting.setValue(clamped.getSpeed());
        precisionSetting.setValue(clamped.getPrecision());
        overshootSetting.setValue(clamped.getOvershoot());
        reactionTimeSetting.setValue(clamped.getReactionMs());
        steadinessSetting.setValue(clamped.getSteadiness());
        curveSetting.setValue(clamped.getCurve());
        holdActivitySetting.setValue(clamped.getActivity());
        leftHandedSetting.setValue(clamped.isLeftHanded());
        active = false;
    }

    public static final Unit updateMouseHandNow() { INSTANCE.randomizeHandTraits(); return Unit.INSTANCE; }
    public static final Unit handleRecordedHandTextChanged(String text) { INSTANCE.reloadCalibrationFromSetting(); return Unit.INSTANCE; }
    public static final Unit onTraitSliderChanged(Number value) { INSTANCE.onManualTraitEdited(); return Unit.INSTANCE; }
    public static final Unit handleLeftHandedChanged(boolean leftHanded) { INSTANCE.onManualTraitEdited(); return Unit.INSTANCE; }
    public static final Unit updateMouseHandCached() { INSTANCE.startRecordingSession(true); return Unit.INSTANCE; }
    public static final Unit updateMouseHandNext() { INSTANCE.forgetRecordedHand(); return Unit.INSTANCE; }

    public static final Unit handleMouseHand(int presetIndex) {
        HandTraits preset = (HandTraits) CollectionsKt.getOrNull(ACTIVE_ITEMS, presetIndex);
        if (preset != null) {
            INSTANCE.applyHandTraitsToSliders(preset);
        }
        return Unit.INSTANCE;
    }

    public static final Unit updateMouseHandLocal() {
        if (INSTANCE.getHandRecorder() == null) {
            INSTANCE.startRecordingSession(false);
        } else {
            INSTANCE.stopRecordingAndMeasure();
        }
        return Unit.INSTANCE;
    }

    private void reloadCalibrationFromSetting() {
        String encoded = (String) recordedHandSetting.getValue();
        CalibrationStorage decoded = null;
        if (!StringsKt.isBlank(encoded)) {
            try {
                decoded = MouseHandCalibrationWorker.decodeCalibration(encoded);
            } catch (RuntimeException ex) {
                NebulaClient.INSTANCE.getLOGGER().warn("Couldn't read the recorded mouse hand", ex);
            }
        }
        this.setCalibrationStorage(decoded);
        if (currentActive) {
            this.clampDependentTraitSliders();
        }
    }

    private void forgetRecordedHand() {
        recordedHandSetting.setValue("");
        MiscModule.INSTANCE.getConfigManager().saveConfig();
        NebulaChatLogger.processText(
            "Mouse Hand", "Forgot the recorded hand. Macro rotations use the values you set again."
        );
    }

    @Subscribe
    public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
        MouseMovementSimulator recorder = this.getHandRecorder();
        if (recorder != null) {
            recorder.updateSimulation();
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        MouseMovementSimulator recorder = this.getHandRecorder();
        if (recorder == null) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket positionPacket) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return;
            }
            PositionMoveRotation resolved = PositionMoveRotation.calculateAbsolute(
                PositionMoveRotation.of(player), positionPacket.change(), positionPacket.relatives()
            );
            recorder.setTargetCoords(resolved.yRot(), resolved.xRot());
        } else if (packet instanceof ClientboundPlayerRotationPacket || packet instanceof ClientboundPlayerLookAtPacket) {
            recorder.requestReset();
        }
    }

    public final MeasuredHand getMeasuredHand() {
        CalibrationStorage storage = this.getCalibrationStorage();
        return storage != null ? storage.getHand() : null;
    }

    private void clampDependentTraitSliders() {
        HandTraits traits = HandTraits.copyWithDefaults(this.getHandTraits(), 0.0, 1, null);
        active = true;
        MeasuredHand measuredHand = this.getMeasuredHand();
        double effectiveSpeed = measuredHand != null ? measuredHand.getSpeed() : traits.getSpeed();
        double maxPrecision = HandTraits.COMPANION.resolveCompanionFast(effectiveSpeed);
        precisionSetting.setValue(RangesKt.coerceAtMost(traits.getPrecision(), maxPrecision));
        overshootSetting.setValue(traits.getOvershoot());
        steadinessSetting.setValue(traits.getSteadiness());
        active = false;
    }

    private void startRecordingSession(boolean appendToExisting) {
        if (!this.isMeasuring() && this.getHandRecorder() == null) {
            this.setHandRecorder(new MouseMovementSimulator(appendToExisting));
        }
    }

    public static final String formatText(MouseHandFeature feature, CalibrationStorage storage) {
        return MouseHandCalibrationWorker.encodeCalibration(storage);
    }

    @Override public SettingCategory getSettingCategory() { return mouseHandCategory; }
    @Override public Role getRequiredRole() { return role; }
    @Override public List getFeatureSettings() { return ITEMS; }

    private CalibrationStorage getCalibrationStorage() {
        return (CalibrationStorage) ((State) mutableState).getValue();
    }

    private void setCalibrationStorage(CalibrationStorage storage) {
        mutableState.setValue(storage);
    }

    public final HandTraits getHandTraits() {
        return new HandTraits(
            ((Number) speedSetting.getValue()).doubleValue(),
            ((Number) precisionSetting.getValue()).doubleValue(),
            ((Number) overshootSetting.getValue()).doubleValue(),
            ((Number) reactionTimeSetting.getValue()).doubleValue(),
            ((Number) steadinessSetting.getValue()).doubleValue(),
            ((Number) curveSetting.getValue()).doubleValue(),
            ((Number) holdActivitySetting.getValue()).doubleValue(),
            (Boolean) leftHandedSetting.getValue()
        );
    }

    public final void updateMouseHandFallback() {
        if (((Number) handGenerationSetting.getValue()).intValue() < CURRENT_HAND_GENERATION) {
            this.randomizeHandTraits();
            handGenerationSetting.setValue(CURRENT_HAND_GENERATION);
        }
        this.reloadCalibrationFromSetting();
        this.clampDependentTraitSliders();
        currentActive = true;
    }

    private void randomizeHandTraits() {
        this.applyHandTraitsToSliders(HandTraits.COMPANION.resolveHandTraits(new SplitMixRandom(System.nanoTime())));
        dropdownSetting.setValue(0);
    }

    private void setMeasuringState(boolean measuring) {
        currentMutableState.setValue(measuring);
    }

    private boolean isMeasuring() {
        return (Boolean) ((State) currentMutableState).getValue();
    }

    @Serializable
    public static final class CalibrationStorage {
        public static final CalibrationStorage.Companion COMPANION = new CalibrationStorage.Companion(null);
        public final MouseTrajectoryProfile stats;
        public final MeasuredHand hand;

        public CalibrationStorage(
            int seenMask, MouseTrajectoryProfile stats, MeasuredHand hand,
            SerializationConstructorMarker serializationMarker
        ) {
            if (3 != (3 & seenMask)) {
                PluginExceptionsKt.throwMissingFieldException(
                    seenMask, 3, CalibrationStorage.Serializer.INSTANCE.getDescriptor()
                );
            }
            this.stats = stats;
            this.hand = hand;
        }

        public CalibrationStorage(MouseTrajectoryProfile stats, MeasuredHand hand) {
            this.stats = stats;
            this.hand = hand;
        }

        public final MouseTrajectoryProfile getStats() { return this.stats; }
        public final MeasuredHand getHand() { return this.hand; }

        @JvmStatic
        public static final void writeSelf(
            CalibrationStorage storage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor
        ) {
            compositeEncoder.encodeSerializableElement(
                serialDescriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, storage.stats
            );
            compositeEncoder.encodeSerializableElement(
                serialDescriptor, 1, MeasuredHand.Serializer.INSTANCE, storage.hand
            );
        }

        @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
        public static final class Serializer implements GeneratedSerializer {
            public static final CalibrationStorage.Serializer INSTANCE = new CalibrationStorage.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor descriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.modules.impl.misc.features.MouseHand.Recorded", INSTANCE, 2
                );
                descriptor.addElement("stats", false);
                descriptor.addElement("hand", false);
                DESCRIPTOR = descriptor;
            }

            public final void serializeTyped(Encoder encoder, CalibrationStorage storage) {
                SerialDescriptor descriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(descriptor);
                CalibrationStorage.writeSelf(storage, compositeEncoder, descriptor);
                compositeEncoder.endStructure(descriptor);
            }

            public final CalibrationStorage deserializeTyped(Decoder decoder) {
                SerialDescriptor descriptor = DESCRIPTOR;
                int seenMask = 0;
                MouseTrajectoryProfile decodedStats = null;
                MeasuredHand decodedHand = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(descriptor);
                if (compositeDecoder.decodeSequentially()) {
                    decodedStats = (MouseTrajectoryProfile) compositeDecoder.decodeSerializableElement(
                        descriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, decodedStats
                    );
                    seenMask |= 1;
                    decodedHand = (MeasuredHand) compositeDecoder.decodeSerializableElement(
                        descriptor, 1, MeasuredHand.Serializer.INSTANCE, decodedHand
                    );
                    seenMask |= 2;
                } else {
                    boolean reading = true;
                    while (reading) {
                        int index = compositeDecoder.decodeElementIndex(descriptor);
                        switch (index) {
                            case -1 -> reading = false;
                            case 0 -> {
                                decodedStats = (MouseTrajectoryProfile) compositeDecoder.decodeSerializableElement(
                                    descriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, decodedStats
                                );
                                seenMask |= 1;
                            }
                            case 1 -> {
                                decodedHand = (MeasuredHand) compositeDecoder.decodeSerializableElement(
                                    descriptor, 1, MeasuredHand.Serializer.INSTANCE, decodedHand
                                );
                                seenMask |= 2;
                            }
                            default -> throw new UnknownFieldException(index);
                        }
                    }
                }
                compositeDecoder.endStructure(descriptor);
                return new CalibrationStorage(seenMask, decodedStats, decodedHand, null);
            }

            @Override public final SerialDescriptor getDescriptor() { return DESCRIPTOR; }

            @Override
            public final KSerializer[] childSerializers() {
                return new KSerializer[] {MouseTrajectoryProfile.Serializer.INSTANCE, MeasuredHand.Serializer.INSTANCE};
            }

            @Override public void serialize(Encoder encoder, Object obj) { this.serializeTyped(encoder, (CalibrationStorage) obj); }
            @Override public Object deserialize(Decoder decoder) { return this.deserializeTyped(decoder); }
        }

        public static final class Companion {
            public Companion() {}
            public Companion(DefaultConstructorMarker defaultMarker) { this(); }
            public final KSerializer getSerializer() { return CalibrationStorage.Serializer.INSTANCE; }
        }
    }
}
