package zip.nebula.client.feature.misc.general;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.List;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.SplitMixRandom;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.HandProfile;
import zip.nebula.client.util.rotation.human.HandTraits;
import zip.nebula.client.util.rotation.human.MeasuredHand;
import zip.nebula.client.util.rotation.human.MouseHandCalibrator;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.rotation.human.MouseTrajectoryProfile;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MouseHandFeature implements FeatureBase, SettingsOwner {
   public static final MouseHandFeature INSTANCE = new MouseHandFeature();
   public static final SettingCategory mouseHandCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Mouse Hand", null, 2, null);
   public static final Role role = Role.User;
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Mouse Hand Recording", ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandDirect), MouseHandFeature.MouseHandHudSingletons.INSTANCE.getComposableContent())
   );
   public static final List ACTIVE_ITEMS;
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState currentMutableState = ComposeStateUtils.mutableStateOf(false);
   public static final DropdownSetting dropdownSetting;
   public static final SliderSetting speedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getSpeed(),
      "Speed",
      "How fast strokes are, by Fitts' law. Faster hands are less precise and overshoot more.",
      null,
      null,
      0,
      null,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHand),
      null,
      376,
      null
   );
   public static final SliderSetting precisionSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getPrecision(),
      "Precision",
      "How tightly strokes land around the aimed spot. Limited by Speed: at most "
         + (int)HandTraits.COMPANION.resolveCompanionFast(100.0)
         + " at full speed.",
      null,
      null,
      0,
      null,
      null,
      null,
      504,
      null
   );
   public static final SliderSetting overshootSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getOvershoot(),
      "Overshoot",
      "How often the first stroke goes past the target and comes back. Raised by Speed: at least "
         + (int)HandTraits.COMPANION.resolveCompanionCached(100.0)
         + " at full speed.",
      null,
      null,
      0,
      null,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandActive),
      null,
      376,
      null
   );
   public static final SliderSetting reactionTimeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getReactionMs(),
      "Reaction Time",
      "Milliseconds before the hand notices something unexpected (a server rotation, a target jumping away). Corrections start about a third of it after a stroke slows down.",
      150.0,
      320.0,
      0,
      null,
      null,
      null,
      480,
      null
   );
   public static final SliderSetting steadinessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getSteadiness(),
      "Steadiness",
      "How little the hand wobbles and wavers off its path while moving. Limited by Speed: at most "
         + (int)HandTraits.COMPANION.resolveCompanion(100.0)
         + " at full speed. A hand at rest never shakes.",
      null,
      null,
      0,
      null,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandFast),
      null,
      376,
      null
   );
   public static final SliderSetting curveSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getCurve(),
      "Curve",
      "How much strokes bend. A hand bends strokes in the same direction the same way.",
      null,
      null,
      0,
      null,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandNow),
      null,
      376,
      null
   );
   public static final SliderSetting holdActivitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      HandTraits.COMPANION.getHandTraits().getActivity(),
      "Hold Activity",
      "How often the hand nudges the view a little while holding it on a target, staying on the target.",
      null,
      null,
      0,
      null,
      null,
      null,
      504,
      null
   );
   public static final ToggleSetting leftHandedSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Left Handed", "Mirrors which way horizontal strokes bend.", ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandNext), null, 16, null
   );
   public static final ActionSetting randomizeSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::updateMouseHandNow),
      "Randomize",
      "Draws a new hand from the population of players.",
      ((kotlin.jvm.functions.Function0) MouseHandFeature::formatRandomize),
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandCached),
      null,
      32,
      null
   );
   public static final ActionSetting recordSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::updateMouseHandLocal),
      "Record",
      "Measures your hand from your own mouse while you play, then moves macro rotations like it. Act natural and play the way you always do. Don't force yourself to make different rotations, that measures a hand that isn't yours. Press again to stop. A few hundred turns, usually 5 to 10 minutes of play, measure the hand fully. Nothing is recorded while a menu is open or a macro turns your view. Recording again replaces the recorded hand.",
      ((kotlin.jvm.functions.Function0) MouseHandFeature::formatStopRecording),
      null,
      null,
      48,
      null
   );
   public static final ActionSetting addToRecordingSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::updateMouseHandCached),
      "Add to Recording",
      "Records more of your mouse and adds it to the recorded hand, to adjust it with more of your movements. Act natural, as when recording.",
      ((kotlin.jvm.functions.Function0) MouseHandFeature::formatAddTo),
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandLocal),
      null,
      32,
      null
   );
   public static final ActionSetting forgetRecordingSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) MouseHandFeature::updateMouseHandNext),
      "Forget Recording",
      "Deletes the recorded hand and goes back to the values above.",
      ((kotlin.jvm.functions.Function0) MouseHandFeature::formatForgetRecording),
      ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandInternal),
      null,
      32,
      null
   );
   public static final SliderSetting handGenerationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Hand Generation", null, 0, 1000, 0, null, ((kotlin.jvm.functions.Function0) MouseHandFeature::shouldMouseHand), null, 356, null
   );
   public static final TextSetting recordedHandSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "", "Recorded Hand", null, 1000000, ((kotlin.jvm.functions.Function0) MouseHandFeature::shouldMouseHandNow), null, 36, null
   );
   public static final List CURRENT_ITEMS;
   public static boolean active;
   public static boolean currentActive;

   public static final boolean shouldMouseHand() {
      return true;
   }

   public final HandProfile getMotorProfile() {
      return this.getHandTraits().resolveMotorProfile(this.getMeasuredHand());
   }

   private void updateMouseHand() {
      MouseTrajectoryProfile mouseTrajectoryProfile = null;
      MouseMovementSimulator handRecorder = this.getHandRecorder();
      if (handRecorder != null) {
         MouseMovementSimulator mouseMovementSimulator = handRecorder;
         this.handleHandRecorder(null);
         int movements = mouseMovementSimulator.getSplineGenerator().getMovements();
         if (movements < 20) {
            NebulaChatLogger.processTextSecondary("Mouse Hand", "Only " + movements + " turns were recorded, too few to measure your hand. Record for longer.");
         } else {
            label32: {
               MouseHandFeature.CalibrationStorage calibrationStorage = this.resolveCalibrationStorage();
               if (calibrationStorage != null) {
                  MouseTrajectoryProfile stats = calibrationStorage.getStats();
                  if (stats != null) {
                     MouseTrajectoryProfile mouseTrajectoryProfile2 = stats;
                     MouseTrajectoryProfile mouseTrajectoryProfile3 = mouseMovementSimulator.isEnabled() ? mouseTrajectoryProfile2 : null;
                     if (mouseTrajectoryProfile3 != null) {
                        mouseTrajectoryProfile = mouseTrajectoryProfile3.resolveMouseTrajectory(mouseMovementSimulator.getSplineGenerator());
                        if (mouseTrajectoryProfile != null) {
                           break label32;
                        }
                     }
                  }
               }

               mouseTrajectoryProfile = mouseMovementSimulator.getSplineGenerator();
            }

            MouseTrajectoryProfile mouseTrajectoryProfile4 = mouseTrajectoryProfile;
            HandTraits handTraits = this.getHandTraits();
            this.handleMouseHandSafe(true);
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), Dispatchers.getDefault(), new MouseHandFeature.AsyncFetchCoroutine(mouseTrajectoryProfile4, handTraits, null));
         }
      }
   }

   public static final String formatStopRecording() {
      return INSTANCE.shouldMouseHandSafe()
         ? "Measuring..."
         : (INSTANCE.getHandRecorder() != null ? "Stop Recording" : (INSTANCE.getMeasuredHand() != null ? "Record Again" : "Record"));
   }

   public final MouseMovementSimulator getHandRecorder() {
      State state = activeMutableState;
      return (MouseMovementSimulator)state.getValue();
   }

   public static final String formatAddTo() {
      return "Add to Recording";
   }

   public static final Unit updateMouseHandNow() {
      INSTANCE.updateMouseHandInternal();
      return Unit.INSTANCE;
   }

   public static final TextSetting getRecordedHand() {
      return recordedHandSetting;
   }

   private void handleHandRecorder(MouseMovementSimulator mouseMovementSimulator) {
      MutableState state = activeMutableState;
      state.setValue(mouseMovementSimulator);
   }

   private void updateMouseHandSafe() {
      if (!active) {
         this.updateMouseHandActive();
         if (currentActive) {
            dropdownSetting.setValue(Integer.valueOf(0));
         }
      }
   }

   private String formatText(MouseHandFeature.CalibrationStorage calibrationStorage) {
      Encoder encoder = Base64.getEncoder();
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      return encoder.encodeToString(cbor.encodeToByteArray(MouseHandFeature.CalibrationStorage.COMPANION.getSerializer(), calibrationStorage));
   }

   public static final void handleMouseHandFeature(MouseHandFeature mouseHandFeature, boolean flag) {
      mouseHandFeature.handleMouseHandSafe(flag);
   }

   private void handleHandTraits(HandTraits handTraits) {
      HandTraits handTraits2 = HandTraits.copyWithDefaults(handTraits, 0.0, 1, null);
      active = true;
      speedSetting.setValue(Double.valueOf(handTraits2.getSpeed()));
      precisionSetting.setValue(Double.valueOf(handTraits2.getPrecision()));
      overshootSetting.setValue(Double.valueOf(handTraits2.getOvershoot()));
      reactionTimeSetting.setValue(Double.valueOf(handTraits2.getReactionMs()));
      steadinessSetting.setValue(Double.valueOf(handTraits2.getSteadiness()));
      curveSetting.setValue(Double.valueOf(handTraits2.getCurve()));
      holdActivitySetting.setValue(Double.valueOf(handTraits2.getActivity()));
      leftHandedSetting.setValue(Boolean.valueOf(handTraits2.isLeftHanded()));
      active = false;
   }


   private MouseHandFeature.CalibrationStorage resolveCalibrationStorage(String str) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      byte[] byteVals = Base64.getDecoder().decode(str);
      cbor.getSerializersModule();
      return (MouseHandFeature.CalibrationStorage)cbor.decodeFromByteArray(MouseHandFeature.CalibrationStorage.COMPANION.getSerializer(), byteVals);
   }

   public static final boolean hasMouseHand() {
      return INSTANCE.getMeasuredHand() != null;
   }

   public static final Unit handleText(String str) {
      INSTANCE.updateMouseHandDirect();
      return Unit.INSTANCE;
   }

   public static final Unit handleMouseHand(int idx) {
      HandTraits orNull = (HandTraits)CollectionsKt.getOrNull(ACTIVE_ITEMS, idx);
      if (orNull != null) {
         HandTraits handTraits = orNull;
         INSTANCE.handleHandTraits(handTraits);
      }

      return Unit.INSTANCE;
   }


   public static final Unit onOpacitySliderChanged(Number number) {
      INSTANCE.updateMouseHandSafe();
      return Unit.INSTANCE;
   }

   public static final String formatForgetRecording() {
      return "Forget Recording";
   }



   public static final boolean hasMouseHandNow() {
      return INSTANCE.getMeasuredHand() != null;
   }

   private void updateMouseHandDirect() {
      String value = (String)recordedHandSetting.getValue();
      MouseHandFeature mouseHandFeature = this;
      MouseHandFeature.CalibrationStorage calibrationStorage;
      if (StringsKt.isBlank(value)) {
         calibrationStorage = null;
      } else {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(((MouseHandFeature)obj).resolveCalibrationStorage(value));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         mouseHandFeature = this;
         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().warn("Couldn't read the recorded mouse hand", (Throwable)obj);
            mouseHandFeature = this;
         }

         calibrationStorage = (MouseHandFeature.CalibrationStorage)(KotlinResultUtils.isFailure(obj) ? null : obj);
      }

      mouseHandFeature.handleCalibrationStorage(calibrationStorage);
      if (currentActive) {
         this.updateMouseHandActive();
      }
   }

   private void updateMouseHandFast() {
      recordedHandSetting.setValue("");
      MiscModule.INSTANCE.getConfigManager().saveConfig();
      NebulaChatLogger.processText("Mouse Hand", "Forgot the recorded hand. Macro rotations use the values you set again.");
   }

   @Subscribe
   public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      MouseMovementSimulator handRecorder = this.getHandRecorder();
      if (handRecorder != null) {
         handRecorder.updateSimulation();
      }
   }

   public static final String formatRandomize() {
      return "Randomize";
   }

   public final MeasuredHand getMeasuredHand() {
      MouseHandFeature.CalibrationStorage calibrationStorage = this.resolveCalibrationStorage();
      return calibrationStorage != null ? calibrationStorage.getHand() : null;
   }

   public static final Unit updateMouseHandCached() {
      INSTANCE.handleMouseHandAlt(true);
      return Unit.INSTANCE;
   }

   private void updateMouseHandActive() {
      HandTraits handTraits = HandTraits.copyWithDefaults(this.getHandTraits(), 0.0, 1, null);
      active = true;
      SliderSetting sliderSetting = precisionSetting;
      double precision = handTraits.getPrecision();
      HandTraits.Companion COMPANION = HandTraits.COMPANION;
      MeasuredHand measuredHand = this.getMeasuredHand();
      sliderSetting.setValue(Double.valueOf(RangesKt.coerceAtMost(precision, COMPANION.resolveCompanionFast(measuredHand != null ? measuredHand.getSpeed() : handTraits.getSpeed()))));
      overshootSetting.setValue(Double.valueOf(handTraits.getOvershoot()));
      steadinessSetting.setValue(Double.valueOf(handTraits.getSteadiness()));
      active = false;
   }


   private void handleMouseHandAlt(boolean flag) {
      if (!this.shouldMouseHandSafe() && this.getHandRecorder() == null) {
         this.handleHandRecorder(new MouseMovementSimulator(flag));
      }
   }

   public static final String formatText(MouseHandFeature mouseHandFeature, MouseHandFeature.CalibrationStorage calibrationStorage) {
      return mouseHandFeature.formatText(calibrationStorage);
   }

   public static final boolean hasMouseHandSafe() {
      return INSTANCE.getMeasuredHand() != null;
   }

   public static final boolean hasMouseHandDirect() {
      return INSTANCE.getHandRecorder() != null;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mouseHandCategory;
   }





   @Override
   public Role getRequiredRole() {
      return role;
   }






   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static final boolean hasMouseHandFast() {
      return INSTANCE.getMeasuredHand() != null;
   }

   static {
      HandTraits[] handTraitsArr = new HandTraits[]{
         null,
         HandTraits.COMPANION.getHandTraitsNow(),
         HandTraits.COMPANION.getHandTraits(),
         HandTraits.COMPANION.getHandTraitsDirect(),
         HandTraits.COMPANION.getHandTraitsSafe()
      };
      ACTIVE_ITEMS = CollectionsKt.listOf(handTraitsArr);
      FeatureBase.decoratorSettingWithDefaults(
         INSTANCE,
         "How your hand moves",
         "Macro rotations move like a person on a mouse: quick strokes that land a little short or long and get corrected. These values describe that person. They were randomized for you on first launch. Per-macro rotation speed settings still scale them.",
         null,
         null,
         ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandFallback),
         null,
         44,
         null
      );
      FeatureBase.decoratorSettingWithDefaults(
         INSTANCE,
         "Your recorded hand",
         "Macro rotations move like your own mouse: speed, curve, handedness, overshoots, corrections and steadiness were measured from your play. The values below can't be measured from free play, so they stay yours to set. Per-macro rotation speed settings still scale the hand.",
         null,
         null,
         ((kotlin.jvm.functions.Function0) MouseHandFeature::isMouseHand),
         null,
         44,
         null
      );
      String[] strs = new String[]{"Custom", "Calm", "Average", "Quick", "Precise"};
      dropdownSetting = INSTANCE.selectorSetting(
         0,
         "Preset",
         "Fills in the values below. Changing any of them switches back to Custom.",
         strs,
         ((kotlin.jvm.functions.Function0) MouseHandFeature::hasMouseHandSafe),
         ((kotlin.jvm.functions.Function1) number -> MouseHandFeature.handleMouseHand(KotlinReflectBridge.unboxInt(number)))
      );
      SliderSetting[] sliderSettings = new SliderSetting[]{
         speedSetting, precisionSetting, overshootSetting, reactionTimeSetting, steadinessSetting, curveSetting, holdActivitySetting
      };
      CURRENT_ITEMS = CollectionsKt.listOf(sliderSettings);
      Iterable iterable = CURRENT_ITEMS;

      for (Object item : iterable) {
         SliderSetting sliderSetting = (SliderSetting)item;
         sliderSetting.addChangeListener(((kotlin.jvm.functions.Function1) number -> MouseHandFeature.onOpacitySliderChanged((java.lang.Number) number)));
      }

      leftHandedSetting.addChangeListener(((kotlin.jvm.functions.Function1) boolVal -> MouseHandFeature.handleMouseHandNow(((java.lang.Boolean) boolVal).booleanValue())));
      recordedHandSetting.addChangeListener(((kotlin.jvm.functions.Function1) str -> MouseHandFeature.handleText((java.lang.String) str)));
   }

   public static final Unit updateMouseHandNext() {
      INSTANCE.updateMouseHandFast();
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      MouseMovementSimulator handRecorder = this.getHandRecorder();
      if (handRecorder != null) {
         MouseMovementSimulator mouseMovementSimulator = handRecorder;
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundPlayerPositionPacket) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
                  return;
               }
      LocalPlayer player2 = player;
      PositionMoveRotation positionMoveRotation = PositionMoveRotation.calculateAbsolute(
                  PositionMoveRotation.of(player2), ((ClientboundPlayerPositionPacket)packet).change(), ((ClientboundPlayerPositionPacket)packet).relatives()
               );
      mouseMovementSimulator.setTargetCoords(positionMoveRotation.yRot(), positionMoveRotation.xRot());
         } else if (packet instanceof ClientboundPlayerRotationPacket || packet instanceof ClientboundPlayerLookAtPacket) {
      mouseMovementSimulator.requestReset();
         }
      }
   }

   public static final boolean shouldMouseHandNow() {
      return true;
   }

   private MouseHandFeature.CalibrationStorage resolveCalibrationStorage() {
      State state = mutableState;
      return (MouseHandFeature.CalibrationStorage)state.getValue();
   }

   public final HandTraits getHandTraits() {
      return new HandTraits(
         ((Number)speedSetting.getValue()).doubleValue(),
         ((Number)precisionSetting.getValue()).doubleValue(),
         ((Number)overshootSetting.getValue()).doubleValue(),
         ((Number)reactionTimeSetting.getValue()).doubleValue(),
         ((Number)steadinessSetting.getValue()).doubleValue(),
         ((Number)curveSetting.getValue()).doubleValue(),
         ((Number)holdActivitySetting.getValue()).doubleValue(),
         (Boolean)leftHandedSetting.getValue()
      );
   }

   public final void updateMouseHandFallback() {
      if (((Number)handGenerationSetting.getValue()).intValue() < 2) {
         this.updateMouseHandInternal();
         handGenerationSetting.setValue(Integer.valueOf(2));
      }

      this.updateMouseHandDirect();
      this.updateMouseHandActive();
      currentActive = true;
   }

   public static final boolean hasMouseHandCached() {
      return INSTANCE.getMeasuredHand() != null;
   }

   public static final Unit handleMouseHandNow(boolean flag) {
      INSTANCE.updateMouseHandSafe();
      return Unit.INSTANCE;
   }

   public static final boolean hasMouseHandActive() {
      return INSTANCE.getMeasuredHand() != null;
   }

   public static final boolean isMouseHand() {
      return INSTANCE.getMeasuredHand() == null;
   }

   private void updateMouseHandInternal() {
      this.handleHandTraits(HandTraits.COMPANION.resolveHandTraits(new SplitMixRandom(System.nanoTime())));
      dropdownSetting.setValue(Integer.valueOf(0));
   }

   public static final boolean hasMouseHandNext() {
      return INSTANCE.getMeasuredHand() != null;
   }

   public static final boolean hasMouseHandFallback() {
      return INSTANCE.getMeasuredHand() != null;
   }

   private void handleCalibrationStorage(MouseHandFeature.CalibrationStorage calibrationStorage) {
      MutableState state = mutableState;
      state.setValue(calibrationStorage);
   }

   public static final boolean hasMouseHandInternal() {
      return INSTANCE.getMeasuredHand() == null || INSTANCE.getHandRecorder() != null;
   }

   private void handleMouseHandSafe(boolean flag) {
      MutableState state = currentMutableState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private boolean shouldMouseHandSafe() {
      State state = currentMutableState;
      return (Boolean)state.getValue();
   }


   public static final boolean hasMouseHandLocal() {
      return INSTANCE.getMeasuredHand() == null || INSTANCE.getHandRecorder() != null;
   }

   public static final Unit updateMouseHandLocal() {
      if (INSTANCE.getHandRecorder() == null) {
         INSTANCE.handleMouseHandAlt(false);
      } else {
         INSTANCE.updateMouseHand();
      }

      return Unit.INSTANCE;
   }

   @Serializable
   public static final class CalibrationStorage {
      public static final MouseHandFeature.CalibrationStorage.Companion COMPANION = new MouseHandFeature.CalibrationStorage.Companion(null);
      public final MouseTrajectoryProfile stats;
      public final MeasuredHand hand;

      public final MouseTrajectoryProfile getStats() {
         return this.stats;
      }

      public final MeasuredHand getHand() {
         return this.hand;
      }

      @JvmStatic
      public static final void writeSelf(MouseHandFeature.CalibrationStorage calibrationStorage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, calibrationStorage.stats);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, MeasuredHand.Serializer.INSTANCE, calibrationStorage.hand);
      }

      public CalibrationStorage(int idx, MouseTrajectoryProfile stats2, MeasuredHand hand2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, MouseHandFeature.CalibrationStorage.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.stats = stats2;
         this.hand = hand2;
      }

      public CalibrationStorage(MouseTrajectoryProfile stats2, MeasuredHand hand2) {
         super();
         this.stats = stats2;
         this.hand = hand2;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final MouseHandFeature.CalibrationStorage.Serializer INSTANCE = new MouseHandFeature.CalibrationStorage.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(kotlinx.serialization.encoding.Encoder encoder, MouseHandFeature.CalibrationStorage calibrationStorage) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            MouseHandFeature.CalibrationStorage.writeSelf(calibrationStorage, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final MouseHandFeature.CalibrationStorage deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            MouseTrajectoryProfile mouseTrajectoryProfile = null;
            MeasuredHand measuredHand = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               mouseTrajectoryProfile = (MouseTrajectoryProfile)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, mouseTrajectoryProfile);
               idx |= 1;
               measuredHand = (MeasuredHand)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, MeasuredHand.Serializer.INSTANCE, measuredHand);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        mouseTrajectoryProfile = (MouseTrajectoryProfile)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, MouseTrajectoryProfile.Serializer.INSTANCE, mouseTrajectoryProfile);
                        idx |= 1;
                        break;
                     case 1:
                        measuredHand = (MeasuredHand)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, MeasuredHand.Serializer.INSTANCE, measuredHand);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new MouseHandFeature.CalibrationStorage(idx, mouseTrajectoryProfile, measuredHand, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{MouseTrajectoryProfile.Serializer.INSTANCE, MeasuredHand.Serializer.INSTANCE};
         }


         @Override
         public void serialize(kotlinx.serialization.encoding.Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (MouseHandFeature.CalibrationStorage)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.misc.features.MouseHand.Recorded", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("stats", false);
            pluginGeneratedSerialDescriptor.addElement("hand", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getSerializer() {
            return MouseHandFeature.CalibrationStorage.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final MouseTrajectoryProfile calibrationData;
      public final HandTraits handTraits;

      public AsyncFetchCoroutine(MouseTrajectoryProfile calibrationData2, HandTraits handTraits2, Continuation continuation) {
         super(2, continuation);
         this.calibrationData = calibrationData2;
         this.handTraits = handTraits2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               MouseTrajectoryProfile calibrationData2 = this.calibrationData;
               HandTraits handTraits2 = this.handTraits;

               Object item;
               try {
                  item = KotlinResultUtils.of(MouseHandCalibrator.INSTANCE.resolveMeasuredHand(calibrationData2, handTraits2));
               } catch (Throwable throwable) {
                  item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               final java.lang.Object captured1 = item;
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> MouseHandFeature.AsyncFetchCoroutine.handleMouseTrajectoryProfile(captured1, this.calibrationData)));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         MouseHandFeature.AsyncFetchCoroutine asyncFetchCoroutine = new MouseHandFeature.AsyncFetchCoroutine(this.calibrationData, this.handTraits, continuation);
         asyncFetchCoroutine.receiver = obj;
         return asyncFetchCoroutine;
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((MouseHandFeature.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void handleMouseTrajectoryProfile(Object obj, MouseTrajectoryProfile mouseTrajectoryProfile) {
         MouseHandFeature.handleMouseHandFeature(MouseHandFeature.INSTANCE, false);
         if (KotlinStdlib.resultIsSuccess(obj)) {
            MeasuredHand measuredHand = (MeasuredHand)obj;
            MouseHandFeature.getRecordedHand()
               .setValue(MouseHandFeature.formatText(MouseHandFeature.INSTANCE, new MouseHandFeature.CalibrationStorage(mouseTrajectoryProfile, measuredHand)));
            MiscModule.INSTANCE.getConfigManager().saveConfig();
            if (mouseTrajectoryProfile.getMovements() < 300) {
               NebulaChatLogger.processText(
                  "Mouse Hand",
                  "Measured your hand from " + mouseTrajectoryProfile.getMovements() + " of the 300 turns that measure it fully. Add to the recording to measure the rest."
               );
            } else {
               NebulaChatLogger.processText("Mouse Hand", "Measured your hand from " + mouseTrajectoryProfile.getMovements() + " turns.");
            }
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            Throwable ex2 = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Measuring the mouse hand failed", ex2);
            NebulaChatLogger.processTextSecondary("Mouse Hand", "Couldn't measure your hand from the recording.");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class MouseHandHudSingletons {
      public static final MouseHandFeature.MouseHandHudSingletons INSTANCE = new MouseHandFeature.MouseHandHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-2052836646, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MouseHandFeature.MouseHandHudSingletons.renderHandHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderHandHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MouseHandHudOverlay.renderMouseHand(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }
}
