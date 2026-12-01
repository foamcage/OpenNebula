package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.MutableState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7DragonTimerFormatter {
   public static final M7DragonTimerFormatter INSTANCE = new M7DragonTimerFormatter();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public static final MutableState fallbackUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public static final MutableState extraUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public static final MutableState auxUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

   public final List getAuxUi() {
      androidx.compose.runtime.State state = auxUiState;
      return (List)state.getValue();
   }

   private void updateSecondaryUi(List list) {
      MutableState state = secondaryUiState;
      state.setValue(list);
   }

   public final List getFallbackUi() {
      androidx.compose.runtime.State state = fallbackUiState;
      return (List)state.getValue();
   }

   private void updateUiState(List list) {
      MutableState state = uiState;
      state.setValue(list);
   }

   private void updateAltUi(List list) {
      MutableState state = altUiState;
      state.setValue(list);
   }

   private void updateExtraUi(List list) {
      MutableState state = extraUiState;
      state.setValue(list);
   }

   private void updateAuxUi(List list) {
      MutableState state = auxUiState;
      state.setValue(list);
   }

   public final List getExtraUi() {
      androidx.compose.runtime.State state = extraUiState;
      return (List)state.getValue();
   }

   private void updateFallbackUi(List list) {
      MutableState state = fallbackUiState;
      state.setValue(list);
   }

   @Subscribe(
      priority = -1000
   )
   public final void onStart(ClientTickEvent.Start start) {
      boolean isHealth = DungeonListener.INSTANCE.isHealth();
      M7DragonTimerFormatter m7DragonTimerFormatter = this;
      List list;
      if (isHealth && M7SpawnTimersFeature.INSTANCE.getEnabled() && M7SpawnTimersFeature.INSTANCE.getHud()) {
         Iterable values = DungeonListener.INSTANCE.getHealth().getOrderedMap().values();
         Collection list2 = new ArrayList();

         for (Object item : values) {
            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)item;
            if (m7DragonAttempt.getState() == M7DragonLifecycleState.SPAWNING) {
               list2.add(item);
            }
         }

         values = (List)list2;
         list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item2 : values) {
            M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt)item2;
            list2.add(
               new M7HudLine(
                  (m7DragonAttempt2.getColor() == DungeonListener.INSTANCE.getRed() ? "\u2192 " : "")
                     + m7DragonAttempt2.getColor().getLabel()
                     + (m7DragonAttempt2.isHighSpawn() ? " HIGH" : "")
                     + ": "
                     + M7SpawnTimersFeature.INSTANCE.resolveText(m7DragonAttempt2.getTicksUntilSpawn(DungeonListener.INSTANCE.getTimestampSecondary())),
                  m7DragonAttempt2.getColor().getCount()
               )
            );
         }

         list = (List)list2;
         m7DragonTimerFormatter = this;
      } else {
         list = CollectionsKt.emptyList();
      }

      m7DragonTimerFormatter.updateUiState(list);
      Long timestamp = DungeonListener.INSTANCE.getTimestamp();
      long val = (timestamp != null ? timestamp : DungeonListener.INSTANCE.getTimestampSecondary()) - DungeonListener.INSTANCE.getTimestampSecondary();
      if (isHealth && M7RelicHelperFeature.INSTANCE.getEnabled() && M7RelicHelperFeature.INSTANCE.getTimer() && val > 0L) {
         String str = "Relics: %.2fs";
         Object[] objs = new Object[]{(double)val / 20.0};
         list = CollectionsKt.listOf(new M7HudLine(String.format(str, objs), 11163135));
      } else {
         list = CollectionsKt.emptyList();
      }

      this.updateSecondaryUi(list);
      this.updateAltUi(
         isHealth && M7DragonSplitsFeature.INSTANCE.getEnabled() && M7DragonSplitsFeature.INSTANCE.getDecisionHud()
            ? CollectionsKt.listOf(new M7HudLine(M7DragonSplitsFeature.INSTANCE.getUiState()))
            : CollectionsKt.emptyList()
      );
      this.updateFallbackUi(
         isHealth
               && M7ArrowStackGuideFeature.INSTANCE.getEnabled()
               && M7ArrowStackGuideFeature.INSTANCE.getHud()
               && M7ArrowStackGuideFeature.INSTANCE.getUiState().length() > 0
            ? CollectionsKt.listOf(new M7HudLine(M7ArrowStackGuideFeature.INSTANCE.getUiState(), 5636095))
            : CollectionsKt.emptyList()
      );
      this.updateExtraUi(
         M7ArrivalCounterFeature.INSTANCE.isCounterReady() && M7ArrivalCounterFeature.INSTANCE.getEnabled() && M7ArrivalCounterFeature.INSTANCE.getUiState().length() > 0
            ? CollectionsKt.listOf(new M7HudLine(M7ArrivalCounterFeature.INSTANCE.getUiState(), 5614335))
            : CollectionsKt.emptyList()
      );
      this.updateAuxUi(
         !DungeonListener.INSTANCE.isListenerReadySecondary() || !M7P5TimingFeature.INSTANCE.getEnabled() || !isHealth && !DungeonListener.INSTANCE.getHealth().isPrimaryEnabled()
            ? CollectionsKt.emptyList()
            : CollectionsKt.listOf(new M7HudLine(M7P5TimingFeature.INSTANCE.getText()))
      );
   }

   public final List getSecondaryUi() {
      androidx.compose.runtime.State state = secondaryUiState;
      return (List)state.getValue();
   }

   public final List getAltUi() {
      androidx.compose.runtime.State state = altUiState;
      return (List)state.getValue();
   }

   public final List getUiState() {
      androidx.compose.runtime.State state = uiState;
      return (List)state.getValue();
   }
}
