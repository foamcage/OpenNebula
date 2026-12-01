package zip.nebula.client.feature.failsafes.detector;

import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.farming.macro.BlocksPerSecondTracker;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class LowBpsFailsafe implements FailsafeDetector {
   public static final LowBpsFailsafe INSTANCE;
   public static final String TEXT;
   public static final boolean ENABLED;
   public static Instant lastUpdateInstant;
   public static final CooldownTimer cooldownTimer;
   public static int count;

   @Override
   public String getFailsafeName() {
      return TEXT;
   }


   @Override
   public void triggerFailsafe(Object obj) {
      boolean flag;
      String str;
      String text;
      boolean matched;
      int idx;
      boolean matched2;
      boolean matched3;
      boolean matched4;
      label35: {
         flag = FarmingMacroFeature.INSTANCE.isReadyCached();
         text = this.getFailsafeName();
         matched = MinecraftAccessor.getInstance().options.keyAttack.isDown();
         idx = InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack);
         matched2 = MinecraftAccessor.getInstance().mouseHandler.isMouseGrabbed();
         matched3 = MouseUngrabController.INSTANCE.isMouseUngrabbed();
         matched4 = InputInterceptor.INSTANCE.isIntercepting();
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen != null) {
            Class classVal = screen.getClass();
            if (classVal != null) {
               str = classVal.getSimpleName();
               break label35;
            }
         }

         str = null;
      }

      int missTime = MinecraftAccessor.getInstance().missTime;
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      HitResult.Type type = hitResult != null ? hitResult.getType() : null;
      HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
      Vec3 vec = hitResult2 != null ? hitResult2.getLocation() : null;
      HitResult.Type type2 = type;
      int index = missTime;
      String text2 = str;
      boolean matched5 = matched4;
      boolean matched6 = matched3;
      boolean matched7 = matched2;
      int index2 = idx;
      boolean matched8 = matched;
      NebulaChatLogger.logText(
         text,
         "attackHeld="
            + matched8
            + ", queuedClicks="
            + index2
            + ", mouseGrabbed="
            + matched7
            + ", ungrabbed="
            + matched6
            + ", duelInput="
            + matched5
            + ", screen="
            + text2
            + ", attackCooldown="
            + index
            + ", crosshair="
            + type2
            + "/"
            + vec
      );
      if (!flag) {
         FarmingMacroFeature.INSTANCE.setEnabledPrimary(true);
      }

      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, flag ? 50 : 100, obj);
   }

   @Override
   public void resetDetector() {
      lastUpdateInstant = null;
      cooldownTimer.setBaseDuration(KotlinStdlib.durationZero());
   }

   @Override
   public boolean getEnabled() {
      return ENABLED;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         Instant instant = System.INSTANCE.now();
         double distance = FarmingMacroFeature.INSTANCE.getBPS().getDistance();
         if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)
            && FarmingMacroFeature.INSTANCE.isReadyPending()
            && !macroBase.isPausedOrTravelling()
            && !ServerTickTracker.INSTANCE.isLaggingOverMs(300L)
            && !(ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0)
            && BlocksPerSecondTracker.INSTANCE.isReady()
            && !(distance >= 10.0)) {
            Instant instant2 = lastUpdateInstant;
            if (lastUpdateInstant == null) {
               lastUpdateInstant = instant;
               instant2 = instant;
            }

            Instant instant3 = instant2;
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant3), DurationKt.toDuration(5, DurationUnit.SECONDS))
               >= 0) {
               lastUpdateInstant = null;
               cooldownTimer.setBaseDuration(DurationKt.toDuration(2, DurationUnit.MINUTES));
               cooldownTimer.reset();
               Pair[] pairs = new Pair[]{TuplesKt.to("bps", distance), TuplesKt.to("onRoute", FarmingMacroFeature.INSTANCE.isReadyCached())};
               this.triggerFailsafe(MapsKt.mapOf(pairs));
            }
         } else {
            lastUpdateInstant = null;
         }
      }
   }

   public static void setCount(int idx) {
      count = idx;
   }


   static {
      if (getCount() != 0) {
         setCount(89);
      }

      INSTANCE = new LowBpsFailsafe();
      TEXT = "Low BPS";
      ENABLED = true;
      cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   }


   public static int getCount() {
      return count;
   }
}
