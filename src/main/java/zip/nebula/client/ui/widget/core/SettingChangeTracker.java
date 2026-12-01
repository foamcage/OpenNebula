package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.snapshots.MutableSnapshot;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;

import zip.nebula.client.ui.widget.surface.SettingSectionModel;
public final class SettingChangeTracker {
   public final List trackedSettings;
   public final MutableIntState revisionState;
   public int observerCount;
   public final Function1 changeListener;
   public static final int STABILITY_FLAGS = 8;

   private void setRevision(int idx) {
      MutableIntState revisionState2 = this.revisionState;
      revisionState2.setIntValue(idx);
   }

   public final List getTrackedSettings() {
      return this.trackedSettings;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static final Unit onSettingChanged(SettingChangeTracker settingChangeTracker, Object obj) {
      Companion Companion = Snapshot.Companion;
      MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
      boolean flag = false;
      boolean matched = false /* VF: Semaphore variable */;

      try {
         matched = true;
         Snapshot snapshot = mutableSnapshot;
         Snapshot snapshot2 = snapshot.makeCurrent();

         try {
            int revision = settingChangeTracker.getRevision();
            settingChangeTracker.setRevision(revision + 1);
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

   public final int observeRevision(Composer composer, int idx) {
      SettingChangeTracker settingChangeTracker = this;
      boolean flag = composer.changedInstance(this);
      Object obj = composer.rememberedValue();
      Object item;
      if (!flag && obj != Composer.Companion.getEmpty()) {
         item = obj;
      } else {
         item = ((kotlin.jvm.functions.Function1) disposableEffectScope -> SettingChangeTracker.attachDisposable(this, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
         settingChangeTracker = this;
         Function1 callback = (Function1)item;
         composer.updateRememberedValue(callback);
         item = callback;
      }

      EffectsKt.DisposableEffect(settingChangeTracker, (Function1)item, composer, 14 & idx);
      return this.getRevision();
   }

   public static final int getObserverCount(SettingChangeTracker settingChangeTracker) {
      return settingChangeTracker.observerCount;
   }

   public static final DisposableEffectResult attachDisposable(SettingChangeTracker settingChangeTracker, DisposableEffectScope disposableEffectScope) {
      int idx = settingChangeTracker.observerCount++;
      if (idx == 0) {
         Iterable trackedSettings2 = settingChangeTracker.getTrackedSettings();

         for (Object item : trackedSettings2) {
            SettingSectionModel settingSectionModel = (SettingSectionModel)item;
            Iterable itemsAlt = settingSectionModel.getItemsAlt();

            for (Object item2 : itemsAlt) {
               SettingUiState settingUiState = (SettingUiState)item2;
               Setting setting = settingUiState.getSetting();
               setting.addChangeListener(settingChangeTracker.changeListener);
            }
         }
      }

      return new SettingChangeTracker.ListenerDisposable(settingChangeTracker);
   }

   public SettingChangeTracker(ConfigManager configManager) {
      Iterable categories = configManager.getCategories();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(categories, 10));

      for (Object item : categories) {
         SettingCategory settingCategory = (SettingCategory)item;
         list.add(new SettingSectionModel(settingCategory));
      }

      this.trackedSettings = (List)list;
      this.revisionState = SnapshotIntStateKt.mutableIntStateOf(0);
      this.changeListener = ((kotlin.jvm.functions.Function1) arg -> SettingChangeTracker.onSettingChanged(this, arg));
   }

   public static final void setObserverCount(SettingChangeTracker settingChangeTracker, int idx) {
      settingChangeTracker.observerCount = idx;
   }

   private int getRevision() {
      IntState revisionState2 = this.revisionState;
      return revisionState2.getIntValue();
   }

   public static final Function1 getChangeListener(SettingChangeTracker settingChangeTracker) {
      return settingChangeTracker.changeListener;
   }

   public static final class ListenerDisposable implements DisposableEffectResult {
      public final SettingChangeTracker this$0;

      public ListenerDisposable(SettingChangeTracker this0) {
         this.this$0 = this0;
      }

      @Override
      public void dispose() {
         SettingChangeTracker.setObserverCount(this.this$0, SettingChangeTracker.getObserverCount(this.this$0) + -1);
         if (SettingChangeTracker.getObserverCount(this.this$0) == 0) {
            SettingChangeTracker this0 = this.this$0;
            Iterable trackedSettings2 = this0.getTrackedSettings();

            for (Object item : trackedSettings2) {
               SettingSectionModel settingSectionModel = (SettingSectionModel)item;
               Iterable itemsAlt = settingSectionModel.getItemsAlt();

               for (Object item2 : itemsAlt) {
                  SettingUiState settingUiState = (SettingUiState)item2;
                  Setting setting = settingUiState.getSetting();
                  setting.removeChangeListener(SettingChangeTracker.getChangeListener(this.this$0));
               }
            }
         }
      }
   }
}
