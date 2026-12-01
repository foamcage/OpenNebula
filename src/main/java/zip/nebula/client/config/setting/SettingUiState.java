package zip.nebula.client.config.setting;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.MutableSnapshot;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public abstract class SettingUiState {
   public final Setting setting;
   public final MutableState state;
   public final Function1 changeListener;
   public int observerCount;

   public static final int getObserverCount(SettingUiState settingUiState) {
      return settingUiState.observerCount;
   }

   public static final void setObserverCount(SettingUiState settingUiState, int idx) {
      settingUiState.observerCount = idx;
   }

   public final androidx.compose.runtime.State observeAsState(Composer composer, int idx) {
      Setting setting2 = this.setting;
      boolean flag = composer.changedInstance(this);
      Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) disposableEffectScope -> SettingUiState.attachObserver(this, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope)));

      EffectsKt.DisposableEffect(setting2, (Function1)remembered, composer, 0);
      return this.state;
   }

   public final void updateValue(Object obj) {
      this.setting.setValue(obj);
   }

   public SettingUiState(Setting setting2, DefaultConstructorMarker defaultMarker) {
      this(setting2);
   }

   public SettingUiState(Setting setting2) {
      this.setting = setting2;
      this.state = ComposeStateUtils.mutableStateOf(this.setting.getValue());
      this.changeListener = ((kotlin.jvm.functions.Function1) arg -> SettingUiState.onSettingChanged(this, arg));
   }

   public static final Function1 getChangeListener(SettingUiState settingUiState) {
      return settingUiState.changeListener;
   }

   public final Setting getSetting() {
      return this.setting;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static final Unit onSettingChanged(SettingUiState settingUiState, Object obj) {
      Companion Companion = Snapshot.Companion;
      MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
      boolean flag = false;
      boolean matched = false /* VF: Semaphore variable */;

      try {
         matched = true;
         Snapshot snapshot = mutableSnapshot;
         Snapshot snapshot2 = snapshot.makeCurrent();

         try {
            settingUiState.state.setValue(obj);
         } finally {
            snapshot.restoreCurrent(snapshot2);
         }

         matched = false;
      } catch (Throwable throwable) {
         flag = true;
         throw throwable;
      } finally {
         if (matched) {
            if (!flag) {
               mutableSnapshot.apply().check();
            }

            mutableSnapshot.dispose();
         }
      }

      mutableSnapshot.apply().check();
      mutableSnapshot.dispose();
      return Unit.INSTANCE;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static final DisposableEffectResult attachObserver(SettingUiState settingUiState, DisposableEffectScope disposableEffectScope) {
      if (settingUiState.observerCount == 0) {
         Companion Companion = Snapshot.Companion;
         MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
         boolean flag = false;
         boolean matched = false /* VF: Semaphore variable */;

         try {
            matched = true;
            Snapshot snapshot = mutableSnapshot;
            Snapshot snapshot2 = snapshot.makeCurrent();

            try {
               settingUiState.state.setValue(settingUiState.setting.getValue());
            } finally {
               snapshot.restoreCurrent(snapshot2);
            }

            matched = false;
         } catch (Throwable throwable) {
            flag = true;
            throw throwable;
         } finally {
            if (matched) {
               if (!flag) {
                  mutableSnapshot.apply().check();
               }

               mutableSnapshot.dispose();
            }
         }

         mutableSnapshot.apply().check();
         mutableSnapshot.dispose();
         settingUiState.setting.addChangeListener(settingUiState.changeListener);
      }

      int idx = settingUiState.observerCount++;
      return new SettingUiState.SubscriptionHandle(settingUiState);
   }

   public static final class SubscriptionHandle implements DisposableEffectResult {
      public final SettingUiState this$0;

      public SubscriptionHandle(SettingUiState this0) {
         this.this$0 = this0;
      }

      @Override
      public void dispose() {
         int observerCount2 = SettingUiState.getObserverCount(this.this$0);
         SettingUiState.setObserverCount(this.this$0, observerCount2 + -1);
         if (SettingUiState.getObserverCount(this.this$0) == 0) {
            this.this$0.getSetting().removeChangeListener(SettingUiState.getChangeListener(this.this$0));
         }
      }
   }
}
