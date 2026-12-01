package zip.nebula.client.module.general;

import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.visuals.overlay.AntiDebuffFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.feature.visuals.hud.CrosshairIndicatorFeature;
import zip.nebula.client.feature.visuals.overlay.CustomBlockHighlightFeature;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.feature.visuals.overlay.CustomEspFeature;
import zip.nebula.client.feature.visuals.hud.CustomGifHudFeature;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardFeature;
import zip.nebula.client.feature.visuals.environment.CustomSkyFeature;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;
import zip.nebula.client.feature.visuals.environment.DisableWeatherFeature;
import zip.nebula.client.feature.visuals.overlay.EtherwarpOverlayFeature;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.feature.visuals.camera.FreeLookFeature;
import zip.nebula.client.feature.visuals.environment.FullBrightFeature;
import zip.nebula.client.feature.visuals.camera.HandChamsFeature;
import zip.nebula.client.feature.visuals.overlay.HideDamageTextFeature;
import zip.nebula.client.feature.visuals.overlay.HideEntityFireFeature;
import zip.nebula.client.feature.visuals.overlay.HideParticlesFeature;
import zip.nebula.client.feature.visuals.hud.HideStatusEffectsFeature;
import zip.nebula.client.feature.visuals.hud.InventoryPreviewFeature;
import zip.nebula.client.feature.visuals.camera.ItemAnimationsFeature;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.feature.visuals.camera.MotionBlurFeature;
import zip.nebula.client.feature.visuals.MusicHudFeature;
import zip.nebula.client.feature.visuals.overlay.NickProtectFeature;
import zip.nebula.client.feature.visuals.camera.PlayerModelScalingFeature;
import zip.nebula.client.feature.visuals.overlay.ProfileIdProtectFeature;
import zip.nebula.client.feature.visuals.hud.StatusHudFeature;
import zip.nebula.client.module.FeatureModule;

public final class VisualsModule extends FeatureModule {
   public static final VisualsModule INSTANCE = new VisualsModule();
   public static final String PALETTE = "palette";
   public static List items;
   @Override
   public String getIconName() {
      return PALETTE;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public void unregisterFeatures() {
      CustomGifHudFeature.INSTANCE.updateStatePrimary();
      super.unregisterFeatures();
   }

   public VisualsModule() {
      super("General", "Visuals", "Client-side visual tweaks, camera tools, ESP and HUD widgets.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FeatureBase[] featureBases = new FeatureBase[]{
            StatusHudFeature.INSTANCE,
            CustomScoreboardFeature.INSTANCE,
            CustomChatFeature.INSTANCE,
            LagDetectorFeature.INSTANCE,
            MusicHudFeature.INSTANCE,
            InventoryPreviewFeature.INSTANCE,
            CustomGifHudFeature.INSTANCE,
            CrosshairIndicatorFeature.INSTANCE,
            CustomBlockHighlightFeature.INSTANCE,
            EtherwarpOverlayFeature.INSTANCE,
            FreeCamFeature.INSTANCE,
            FreeLookFeature.INSTANCE,
            CameraPerspectiveFeature.INSTANCE,
            AntiDebuffFeature.INSTANCE,
            HideStatusEffectsFeature.INSTANCE,
            FullBrightFeature.INSTANCE,
            DisableWeatherFeature.INSTANCE,
            HideParticlesFeature.INSTANCE,
            HideDamageTextFeature.INSTANCE,
            HideEntityFireFeature.INSTANCE,
            ItemAnimationsFeature.INSTANCE,
            HandChamsFeature.INSTANCE,
            MotionBlurFeature.INSTANCE,
            CustomSkyFeature.INSTANCE,
            CustomWeatherFeature.INSTANCE,
            PlayerModelScalingFeature.INSTANCE,
            CustomEspFeature.INSTANCE,
            NickProtectFeature.INSTANCE,
            ProfileIdProtectFeature.INSTANCE
         };
         items = CollectionsKt.listOf(featureBases);
      listsInitialized = true;
   }
}
