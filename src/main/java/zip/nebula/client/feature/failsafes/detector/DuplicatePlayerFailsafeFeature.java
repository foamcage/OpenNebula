package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class DuplicatePlayerFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final DuplicatePlayerFailsafeFeature INSTANCE = new DuplicatePlayerFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String DUPLICATE_PLAYER_LABEL = "Duplicate Player";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null
         && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPausedOrTravelling()
         && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)
         && !FreeCamFeature.INSTANCE.isENABLED()) {
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         double value = 3.0;
         AABB bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toList(
            SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, DuplicatePlayerFailsafeFeature.ActionCallback.INSTANCE), new DuplicatePlayerFailsafeFeature.SecondaryActionCallback(vec, value)),
               ((kotlin.jvm.functions.Function1) remotePlayer -> DuplicatePlayerFailsafeFeature.canHandleRemotePlayer((RemotePlayer) remotePlayer))
            )
         );
         if (!list.isEmpty()) {
            TIMEOUT_DURATION.reset();
            this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("samePlayersCount", list.size())));
         }
      }
   }

   @Override
   public String getFailsafeName() {
      return DUPLICATE_PLAYER_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
   }



   @Override
   public void resetDetector() {
      TIMEOUT_DURATION.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
   }

   public static final boolean canHandleRemotePlayer(RemotePlayer remotePlayer) {
      return Objects.equals(remotePlayer.getUUID(), MinecraftAccessor.getInstance().getUser().getProfileId())
         && Objects.equals(remotePlayer.getGameProfile().name(), MinecraftAccessor.getInstance().getUser().getName())
         && remotePlayer.tickCount < 1200;
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(DuplicatePlayerFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }


   public static final class ActionCallback implements Function1 {
      public static final DuplicatePlayerFailsafeFeature.ActionCallback INSTANCE = new DuplicatePlayerFailsafeFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public SecondaryActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }
}
