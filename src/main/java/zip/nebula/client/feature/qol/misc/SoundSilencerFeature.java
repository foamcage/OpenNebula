package zip.nebula.client.feature.qol.misc;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SoundSilencerFeature implements FeatureBase {
   public static final SoundSilencerFeature INSTANCE = new SoundSilencerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory soundSilencerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Sound Silencer", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Sound Silencer", null, null, null, 28, null);
   public static final ToggleSetting silenceHyperionSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Silence Hyperion Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReadyAuxiliary), null, 20, null
   );
   public static final ToggleSetting silenceAotvSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Silence AOTV Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReady), null, 20, null
   );
   public static final ToggleSetting silenceGiantsSwordSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Silence Giant's Sword Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReadySecondary), null, 20, null
   );
   public static final ToggleSetting silenceEnderDragonSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Silence Ender Dragon Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReadyExtra), null, 20, null
   );
   public static final ToggleSetting silenceEndermenSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Silence Endermen Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReadyAlt), null, 20, null
   );
   public static final ToggleSetting silenceGhastSoundsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Silence Ghast Sounds", null, ((kotlin.jvm.functions.Function0) SoundSilencerFeature::shouldSilencerReadyFallback), null, 20, null
   );
   public static volatile Instant instant = Instant.Companion.getDISTANT_PAST();
   public static volatile Instant secondaryInstant = Instant.Companion.getDISTANT_PAST();
   public static volatile Instant altInstant = Instant.Companion.getDISTANT_PAST();

   public static final boolean shouldSilencerReady() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      instant = Instant.Companion.getDISTANT_PAST();
      secondaryInstant = Instant.Companion.getDISTANT_PAST();
      altInstant = Instant.Companion.getDISTANT_PAST();
   }

   private boolean getSilenceEndermenSounds() {
      return (Boolean)silenceEndermenSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean shouldEntityEnder(String str) {
      return this.getSilenceEnderDragonSounds()
            && (
               str.startsWith("entity.ender_dragon.")
                  || str.startsWith("mob.enderdragon.")
            )
         || this.getSilenceEndermenSounds()
            && (
               str.startsWith("entity.enderman.")
                  || str.startsWith("mob.endermen.")
            )
         || this.getSilenceGhastSounds()
            && (
               str.startsWith("entity.ghast.")
                  || str.startsWith("mob.ghast.")
            );
   }

   public static final boolean shouldSilencerReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getSilenceEnderDragonSounds() {
      return (Boolean)silenceEnderDragonSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getSilenceAotvSounds() {
      return (Boolean)silenceAotvSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   public static final boolean shouldSilencerReadyAlt() {
      return !INSTANCE.getEnabled();
   }




   private boolean matchesText(String str, float floatVal, float floatVal2, float floatVal3, float floatVal4, String... strs) {
      return ArraysKt.contains(strs, str) && floatVal == floatVal3 && floatVal2 == floatVal4;
   }

   public static final boolean shouldSilencerReadyFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldSilencerReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.getEnabled()) {
         Instant instant2;
         String str;
         label48: {
            instant2 = System.INSTANCE.now();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               ItemStack mainHandItem = player.getMainHandItem();
               if (mainHandItem != null) {
                  str = SkyBlockItemUtils.resolveText(mainHandItem);
                  break label48;
               }
            }

            str = null;
         }

         String text = str;
         if (text != null) {
            switch (text.hashCode()) {
               case -1369828948:
                  if (text.equals("GIANTS_SWORD") && this.getSilenceGiantsSwordSounds()) {
                     altInstant = instant2;
                  }
                  break;
               case 668312092:
                  if (text.equals("HYPERION") && this.getSilenceHyperionSounds()) {
                     instant = instant2;
                  }
                  break;
               case 916370627:
                  if (text.equals("ASPECT_OF_THE_VOID") && this.getSilenceAotvSounds()) {
                     secondaryInstant = instant2;
                  }
            }
         }
      }
   }

   private boolean getSilenceGhastSounds() {
      return (Boolean)silenceGhastSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return soundSilencerCategory;
   }











   public static final boolean shouldSilencerReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getSilenceGiantsSwordSounds() {
      return (Boolean)silenceGiantsSwordSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean getSilenceHyperionSounds() {
      return (Boolean)silenceHyperionSoundsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SoundSilencerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceHyperionSounds", "getSilenceHyperionSounds()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceAotvSounds", "getSilenceAotvSounds()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceGiantsSwordSounds", "getSilenceGiantsSwordSounds()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceEnderDragonSounds", "getSilenceEnderDragonSounds()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceEndermenSounds", "getSilenceEndermenSounds()Z", 0),
         new PropertyReference1Impl(SoundSilencerFeature.class, "silenceGhastSounds", "getSilenceGhastSounds()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean matchesTextAlt(String str, float floatVal, float floatVal2, double doubleVal, double doubleVal2, double doubleVal3) {
      Instant instant2 = System.INSTANCE.now();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean flag;
      if (player != null) {
         double distSq = player.distanceToSqr(doubleVal, doubleVal2, doubleVal3);
         flag = distSq <= 4.0;
      } else {
         flag = false;
      }

      boolean matched = flag;
      if (matched
         && this.getSilenceHyperionSounds()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, instant), DurationKt.toDuration(3, DurationUnit.SECONDS))
            < 0) {
         String[] strs = new String[]{"entity.enderman.teleport", "mob.endermen.portal"};
         if (this.matchesText(str, floatVal, floatVal2, 1.0F, 1.0F, strs)) {
            return true;
         }

         strs = new String[]{"entity.generic.explode", "random.explode"};
         if (this.matchesText(str, floatVal, floatVal2, 1.0F, 1.0F, strs)) {
            return true;
         }

         strs = new String[]{"entity.zombie_villager.cure", "mob.zombie.remedy"};
         if (this.matchesText(str, floatVal, floatVal2, 1.0F, 0.6984127F, strs)) {
            return true;
         }
      }

      if (matched
         && this.getSilenceAotvSounds()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, secondaryInstant), DurationKt.toDuration(3, DurationUnit.SECONDS))
            < 0) {
         String[] strs2 = new String[]{"entity.enderman.teleport", "mob.endermen.portal"};
         if (this.matchesText(str, floatVal, floatVal2, 1.0F, 1.0F, strs2)) {
            return true;
         }
      }

      if (matched
         && this.getSilenceGiantsSwordSounds()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, altInstant), DurationKt.toDuration(3, DurationUnit.SECONDS))
            < 0) {
         String[] strs3 = new String[]{"block.anvil.land", "random.anvil_land"};
         if (this.matchesText(str, floatVal, floatVal2, 1.0F, 0.4920635F, strs3)) {
            return true;
         }
      }

      return this.shouldEntityEnder(str);
   }

   @Subscribe
   private void onSoundPlayEvent(SoundPlayEvent soundPlayEvent) {
      if (this.getEnabled()) {
         String trimmed = StringsKt.removePrefix(soundPlayEvent.getSound().getIdentifier().toString(), "minecraft:");
         if (this.matchesTextAlt(trimmed, soundPlayEvent.getVolume(), soundPlayEvent.getPitch(), soundPlayEvent.getSound().getX(), soundPlayEvent.getSound().getY(), soundPlayEvent.getSound().getZ())) {
            soundPlayEvent.cancel();
         }
      }
   }

}
