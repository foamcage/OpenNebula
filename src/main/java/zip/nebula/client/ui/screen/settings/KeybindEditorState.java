package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.snapshots.MutableSnapshot;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.command.CommandKeybindManager;
import zip.nebula.client.config.KeybindCatalog;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.config.setting.LocatedKeybindSetting;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class KeybindEditorState {
   public final List bindableModules;
   public final MutableIntState changeVersion;
   public final MutableState macroEntriesState;
   public final Function1 changeListener;

   public final ConflictInfo assignKeybind(KeybindEntry keybindEntry, Keybind keybind) {
      ConflictInfo conflictInfo = keybindEntry.checkConflictForKey(keybind);
      if (conflictInfo != null) {
         return conflictInfo;
      } else {
         switch ((Object) (keybindEntry)) {
            case zip.nebula.client.config.setting.KeybindEntry.SettingBind _ -> {
      ((KeybindEntry.SettingBind)keybindEntry).getDescriptor().getSetting().setValue(keybind);
            }
            case zip.nebula.client.config.setting.KeybindEntry.CommandBind _ -> {
      CommandKeybindManager.INSTANCE
                  .updateKeybindAt(((KeybindEntry.CommandBind)keybindEntry).getIndex(), ((KeybindEntry.CommandBind)keybindEntry).getCommandBind().resolveCommandKeybind(keybind));
      this.setMacroEntries(CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds()));
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         return null;
      }
   }

   public final void clearKeybind(KeybindEntry keybindEntry) {
      this.assignKeybind(keybindEntry, new Keybind(InputConstants.UNKNOWN));
   }

   public final List getMacroEntries() {
      androidx.compose.runtime.State macroEntriesState2 = this.macroEntriesState;
      return (List)macroEntriesState2.getValue();
   }

   public final void attachListeners() {
      Iterable bindableModules2 = this.bindableModules;

      for (Object item : bindableModules2) {
         LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting)item;
         locatedKeybindSetting.getSetting().addChangeListener(this.changeListener);
      }
   }

   private void setMacroEntries(List list) {
      MutableState macroEntriesState2 = this.macroEntriesState;
      macroEntriesState2.setValue(list);
   }

   public final void detachListeners() {
      Iterable bindableModules2 = this.bindableModules;

      for (Object item : bindableModules2) {
         LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting)item;
         locatedKeybindSetting.getSetting().removeChangeListener(this.changeListener);
      }
   }

   public KeybindEditorState() {
      Iterable items = KeybindCatalog.INSTANCE.getItems();
      Collection list = new ArrayList();

      for (Object item : items) {
         LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting)item;
         if (locatedKeybindSetting.isAccessible()) {
            list.add(item);
         }
      }

      this.bindableModules = (List)list;
      this.changeVersion = SnapshotIntStateKt.mutableIntStateOf(0);
      this.macroEntriesState = ComposeStateUtils.mutableStateOf(CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds()));
      this.changeListener = ((kotlin.jvm.functions.Function1) keybind -> KeybindEditorState.onKeybindChanged(this, (Keybind) keybind));
   }

   public final int getChangeVersion() {
      IntState changeVersion2 = this.changeVersion;
      return changeVersion2.getIntValue();
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static final Unit onKeybindChanged(KeybindEditorState keybindEditorState, Keybind keybind) {
      Companion Companion = Snapshot.Companion;
      MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
      boolean flag = false;
      boolean matched = false /* VF: Semaphore variable */;

      try {
         matched = true;
         Snapshot snapshot = mutableSnapshot;
         Snapshot snapshot2 = snapshot.makeCurrent();

         try {
            int changeVersion2 = keybindEditorState.getChangeVersion();
            keybindEditorState.setChangeVersion(changeVersion2 + 1);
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

   private void setChangeVersion(int idx) {
      MutableIntState changeVersion2 = this.changeVersion;
      changeVersion2.setIntValue(idx);
   }

   public final List getVisibleEntries() {
      Iterable bindableModules2 = this.bindableModules;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(bindableModules2, 10));

      for (Object item : bindableModules2) {
         LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting)item;
         list.add(new KeybindEntry.SettingBind(locatedKeybindSetting));
      }

      bindableModules2 = (List)list;
      list = new ArrayList();

      for (Object item2 : bindableModules2) {
         KeybindEntry.SettingBind settingBind = (KeybindEntry.SettingBind)item2;
         if (!settingBind.getDescriptor().getSetting().isHidden() || !settingBind.getBoundKey().isState()) {
            list.add(item2);
         }
      }

      Collection collection = (List)list;
      bindableModules2 = this.getMacroEntries();
      Collection collection2 = collection;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(bindableModules2, 10));
      int idx = 0;

      for (Object item3 : bindableModules2) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         CommandKeybind commandKeybind = (CommandKeybind)item3;
         list.add(new KeybindEntry.CommandBind(index, commandKeybind));
      }

      return CollectionsKt.plus(collection2, (List)list);
   }
}
