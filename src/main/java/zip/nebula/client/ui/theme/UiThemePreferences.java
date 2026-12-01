package zip.nebula.client.ui.theme;

import androidx.compose.runtime.MutableState;
import java.util.List;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class UiThemePreferences {
   public static final UiThemePreferences INSTANCE = new UiThemePreferences();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(SeasonalThemePreset.Default);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(UiThemeMode.Dark);

   private void updateDarkEnum(UiThemeMode uiThemeMode) {
      MutableState state = primaryUiState;
      state.setValue(uiThemeMode);
   }

   public final void applyCount(int idx) {
      UiThemePreferences uiThemePreferences = this;
      List entries = SeasonalThemePreset.getEntries();
      Object obj;
      if ((0 <= idx) && (idx < entries.size())) {
         obj = entries.get(idx);
      } else {
         obj = SeasonalThemePreset.Default;
         uiThemePreferences = this;
      }

      uiThemePreferences.updateDefaultItemEnum((SeasonalThemePreset)obj);
   }

   private void updateDefaultItemEnum(SeasonalThemePreset seasonalThemePreset) {
      MutableState state = uiState;
      state.setValue(seasonalThemePreset);
   }

   public final SeasonalThemePreset getDefaultItemEnum() {
      androidx.compose.runtime.State state = uiState;
      return (SeasonalThemePreset)state.getValue();
   }

   public final UiThemeMode getDarkEnum() {
      androidx.compose.runtime.State state = primaryUiState;
      return (UiThemeMode)state.getValue();
   }

   public final void applyCountPrimary(int idx) {
      UiThemePreferences uiThemePreferences = this;
      List entries = UiThemeMode.getEntries();
      Object obj;
      if ((0 <= idx) && (idx < entries.size())) {
         obj = entries.get(idx);
      } else {
         obj = UiThemeMode.Dark;
         uiThemePreferences = this;
      }

      uiThemePreferences.updateDarkEnum((UiThemeMode)obj);
   }
}
