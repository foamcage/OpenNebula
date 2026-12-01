package zip.nebula.client.ui.hud.core;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.unit.IntSize;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudLayout;
public final class HudPanelEntry {
   public final String text;
   public final String primaryText;
   public final boolean enabled;
   public final Function0 actionCallback;
   public final Function0 primaryActionCallback;
   public final long timestamp;
   public final HudLayout clientClass;
   public final boolean primaryEnabled;
   public final Function2 composableContent;
   public String secondaryText;
   public int count;
   public int primaryCount;
   public Color accentColor;
   public final MutableState uiState;
   public final MutableState primaryUiState;
   public final MutableState secondaryUiState;
   public final MutableState alternateUiState;
   public final MutableState fallbackUiState;
   public final MutableIntState counterState;
   public boolean secondaryEnabled;
   public long primaryTimestamp;
   public static final int STABILITY_FLAGS = 8;

   public final int getCount() {
      IntState counterState2 = this.counterState;
      return counterState2.getIntValue();
   }

   public final void setAccentColor(Color accentColor2) {
      this.accentColor = accentColor2;
   }

   public final void setPrimaryCount(int primaryCount2) {
      this.primaryCount = primaryCount2;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }

   public final HudLayout getState() {
      androidx.compose.runtime.State secondaryUiState2 = this.secondaryUiState;
      return (HudLayout)secondaryUiState2.getValue();
   }

   public final void applyEnabled(boolean flag) {
      MutableState fallbackUiState2 = this.fallbackUiState;
      Boolean boolVal = flag;
      fallbackUiState2.setValue(boolVal);
   }

   public final void updateState(HudLayout hudLayout) {
      MutableState secondaryUiState2 = this.secondaryUiState;
      secondaryUiState2.setValue(hudLayout);
   }

   public final boolean isState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (Boolean)uiState2.getValue();
   }

   public final Color getAccentColor() {
      return this.accentColor;
   }

   public final void processTarget() {
      boolean flag = false;
      boolean matched = false;

      try {
         flag = (Boolean)this.actionCallback.invoke();
         matched = flag && (Boolean)this.primaryActionCallback.invoke();
      } catch (Throwable throwable) {
         if (!this.secondaryEnabled) {
            NebulaClient.INSTANCE.getLOGGER().error("HUD '" + this.text + "' visibility check failed", throwable);
         }

         this.secondaryEnabled = true;
         this.processEnabledPrimary(false);
         this.processEnabled(false);
         return;
      }

      this.processEnabledPrimary(flag);
      long nowMs = System.currentTimeMillis();
      if (matched) {
         this.primaryTimestamp = nowMs;
      }

      this.processEnabled(matched || flag && nowMs - this.primaryTimestamp < this.timestamp);
   }

   public final void applyCount(int idx) {
      MutableIntState counterState2 = this.counterState;
      counterState2.setIntValue(idx);
   }

   private void processEnabled(boolean flag) {
      MutableState primaryUiState2 = this.primaryUiState;
      Boolean boolVal = flag;
      primaryUiState2.setValue(boolVal);
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final void setSecondaryText(String secondaryText2) {
      this.secondaryText = secondaryText2;
   }

   public final String getPrimaryText() {
      return this.primaryText;
   }

   private void processEnabledPrimary(boolean flag) {
      MutableState uiState2 = this.uiState;
      Boolean boolVal = flag;
      uiState2.setValue(boolVal);
   }

   public final boolean isStatePrimary() {
      androidx.compose.runtime.State fallbackUiState2 = this.fallbackUiState;
      return (Boolean)fallbackUiState2.getValue();
   }

   public static final boolean isStateSecondary() {
      return true;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final HudLayout getClientClass() {
      return this.clientClass;
   }

   public final String getText() {
      return this.text;
   }

   public final long getTimestamp() {
      androidx.compose.runtime.State alternateUiState2 = this.alternateUiState;
      return ComposeUnits.intSizeUnbox((IntSize)alternateUiState2.getValue());
   }

   public final int getCountAlt() {
      return this.count;
   }

   public final boolean isStateAlternate() {
      androidx.compose.runtime.State primaryUiState2 = this.primaryUiState;
      return (Boolean)primaryUiState2.getValue();
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final Function2 getComposableContent() {
      return this.composableContent;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public HudPanelEntry(
      String str,
      String str2,
      boolean flag,
      Function0 action,
      Function0 action2,
      long longVal,
      HudLayout hudLayout,
      boolean flag2,
      Function2 block,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         str2 = str;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) HudPanelEntry::isStateSecondary);
      }

      if ((idx & 32) != 0) {
         longVal = 0L;
      }

      if ((idx & 64) != 0) {
         hudLayout = null;
      }

      if ((idx & 128) != 0) {
         flag2 = false;
      }

      this(str, str2, flag, action, action2, longVal, hudLayout, flag2, block);
   }

   public HudPanelEntry(String text2, String primaryText2, boolean enabled2, Function0 actionCallback2, Function0 primaryActionCallback2, long timestamp2, HudLayout clientClass2, boolean primaryEnabled2, Function2 composableContent2) {
      super();
      this.text = text2;
      this.primaryText = primaryText2;
      this.enabled = enabled2;
      this.actionCallback = actionCallback2;
      this.primaryActionCallback = primaryActionCallback2;
      this.timestamp = timestamp2;
      this.clientClass = clientClass2;
      this.primaryEnabled = primaryEnabled2;
      this.composableContent = composableContent2;
      this.secondaryText = "Other";
      this.uiState = ComposeStateUtils.mutableStateOf(false);
      this.primaryUiState = ComposeStateUtils.mutableStateOf(false);
      this.secondaryUiState = ComposeStateUtils.mutableStateOf(null);
      this.alternateUiState = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));
      this.fallbackUiState = ComposeStateUtils.mutableStateOf(false);
      this.counterState = SnapshotIntStateKt.mutableIntStateOf(0);
   }

   public final void applyTimestamp(long longVal) {
      MutableState alternateUiState2 = this.alternateUiState;
      IntSize intSize = ComposeUnits.intSizeBox(longVal);
      alternateUiState2.setValue(intSize);
   }

   public HudPanelEntry(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, false, action, action2, 0L, (HudLayout) null, false, block, 230, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, false, action, (kotlin.jvm.functions.Function0) null, 0L, (HudLayout) null, false, block, 246, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, boolean flag, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, false, action, action2, 0L, (HudLayout) null, flag, block, 102, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, String str2, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, long longVal, kotlin.jvm.functions.Function2 block) {
      this(str, str2, false, action, action2, longVal, (HudLayout) null, false, block, 196, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, kotlin.jvm.functions.Function0 action, HudLayout hudLayout, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, false, action, (kotlin.jvm.functions.Function0) null, 0L, hudLayout, false, block, 182, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, boolean flag, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, flag, action, (kotlin.jvm.functions.Function0) null, 0L, (HudLayout) null, false, block, 242, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, String str2, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, kotlin.jvm.functions.Function2 block) {
      this(str, str2, false, action, action2, 0L, (HudLayout) null, false, block, 228, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, String str2, kotlin.jvm.functions.Function0 action, HudLayout hudLayout, kotlin.jvm.functions.Function2 block) {
      this(str, str2, false, action, (kotlin.jvm.functions.Function0) null, 0L, hudLayout, false, block, 180, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudPanelEntry(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, HudLayout hudLayout, kotlin.jvm.functions.Function2 block) {
      this(str, (String) null, false, action, action2, 0L, hudLayout, false, block, 166, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
