package zip.nebula.client.ui.widget.surface;

import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class BannerSettingState extends SettingUiState {
   public final BannerSetting.BannerLevel bannerSeverity;
   public static final int STABILITY_FLAGS = 8;

   public final BannerSetting.BannerLevel getBannerSeverity() {
      return this.bannerSeverity;
   }

   public BannerSettingState(BannerSetting bannerSetting) {
      super(bannerSetting, null);
      this.bannerSeverity = bannerSetting.getLevel();
   }
}
