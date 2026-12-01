package zip.nebula.client.feature.kuudrautils;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Objects;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineEvent.Type;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetRepository;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.KuudraUtilsModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
public final class KuudraLegoSoundFeature implements FeatureBase {
   public static final KuudraLegoSoundFeature INSTANCE = new KuudraLegoSoundFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory kuudraLegoSoundCategory = ConfigManager.getOrCreateCategoryWithDefaults(KuudraUtilsModule.INSTANCE.getConfigManager(), "Kuudra Lego Sound", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Kuudra Lego Building Sound", null, null, null, 28, null
   );
   public static final SliderSetting soundVolumeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 50, "Sound volume", "Volume percentage.", 1, 200, 0, null, ((kotlin.jvm.functions.Function0) KuudraLegoSoundFeature::shouldLegoSound), null, 352, null
   );






   private Number getSoundVolume() {
      return (Number)soundVolumeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return kuudraLegoSoundCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(KuudraLegoSoundFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(KuudraLegoSoundFeature.class, "soundVolume", "getSoundVolume()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (Objects.equals(str, "[NPC] Elle: Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!")) {
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new KuudraLegoSoundFeature.LoadTaskCoroutine(null));
         }
      }
   }

   public static final Number resolveAmount(KuudraLegoSoundFeature kuudraLegoSoundFeature) {
      return kuudraLegoSoundFeature.getSoundVolume();
   }

   public static final boolean shouldLegoSound() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final class LoadTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object value;
      public int counter;
      public Object receiver;

      public LoadTaskCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         CoroutineScope scope = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         try {
            Object assetObj;
            switch (this.counter) {
               case 0:
                  ResultKt.throwOnFailure(param1);
                  this.receiver = null;
                  this.value = null;
                  this.counter = 1;
                  assetObj = AssetRepository.INSTANCE.executeAsync("kuudra-lego.wav", this);
                  if (assetObj == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(param1);
                  assetObj = param1;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            try (ByteArrayInputStream bais = (ByteArrayInputStream)assetObj;
                 AudioInputStream audioIn = AudioSystem.getAudioInputStream(bais)) {
               Clip clip = AudioSystem.getClip();
               try {
                  clip.open(audioIn);
                  FloatControl gain = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
                  float volume = KuudraLegoSoundFeature.resolveAmount(KuudraLegoSoundFeature.INSTANCE).floatValue() / 100.0F;
                  float db;
                  if (volume <= 0.0F) {
                     db = gain.getMinimum();
                  } else if (volume >= 1.0F) {
                     db = gain.getMaximum();
                  } else {
                     db = 20.0F * (float)Math.log10(volume);
                  }
                  gain.setValue(RangesKt.coerceIn(db, gain.getMinimum(), gain.getMaximum()));
                  clip.addLineListener(KuudraLegoSoundFeature.LoadTaskCoroutine::cancelLineEvent);
                  clip.start();
               } catch (Throwable t) {
                  clip.close();
                  throw t;
               }
            }
         } catch (Throwable t) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to play lego sound", t);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         KuudraLegoSoundFeature.LoadTaskCoroutine loadTaskCoroutine = new KuudraLegoSoundFeature.LoadTaskCoroutine(continuation);
         loadTaskCoroutine.receiver = obj;
         return loadTaskCoroutine;
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((KuudraLegoSoundFeature.LoadTaskCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void cancelLineEvent(LineEvent lineEvent) {
         if (Objects.equals(lineEvent.getType(), Type.STOP)) {
            lineEvent.getLine().close();
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
