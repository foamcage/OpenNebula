package zip.nebula.client.config.setting;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.config.CommandBindsManager;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.screen.core.CommandBindsEditorUi;

public abstract class KeybindEntry {
   public static final int STABLE_MASK = 8;

   public abstract boolean isConflictHighlighted();

   public abstract String getSubCategory();

   public abstract ConflictInfo checkConflictForKey(Keybind keybind);

   public abstract String getCategoryName();

   public abstract boolean matchesSearchQuery(String str);

   public KeybindEntry(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public KeybindEntry() {
   }

   public abstract String getEntryId();

   public abstract String getDisplayName();

   public abstract ConflictInfo getCurrentConflict();

   public abstract Keybind getBoundKey();

   public static final class SettingBind extends KeybindEntry {
      public final LocatedKeybindSetting descriptor;
      public final String id;
      public final Keybind keybind;
      public final String title;
      public final String category;
      public final String subtitle;
      public final boolean allowGlobal;
      public static final int STABLE_MASK = Keybind.STABILITY_FLAGS | LocatedKeybindSetting.STABILITY_FLAGS;

      @Override
      public boolean isConflictHighlighted() {
         return this.allowGlobal;
      }

      @Override
      public String getSubCategory() {
         return this.subtitle;
      }

      @Override
      public ConflictInfo checkConflictForKey(Keybind keybind2) {
         ConflictInfo conflictInfo = CommandBindsManager.INSTANCE.resolveTarget(this.descriptor.getSetting(), keybind2);
         if (conflictInfo != null) {
            ConflictInfo conflictInfo2 = conflictInfo;
            conflictInfo = conflictInfo2.getSeverity() == HotmValidationSeverity.BLOCKED ? conflictInfo2 : null;
         } else {
            conflictInfo = null;
         }

         return conflictInfo;
      }

      @Override
      public String getCategoryName() {
         return this.category;
      }

      @Override
      public boolean matchesSearchQuery(String str) {
         if (!StringsKt.contains(this.getDisplayName(), str, true)
            && !StringsKt.contains(this.descriptor.getSetting().getName(), str, true)
            && !StringsKt.contains(this.getCategoryName(), str, true)
            && !StringsKt.contains(this.getSubCategory(), str, true)) {
            String description = this.descriptor.getSetting().getDescription();
            if (!(description != null) || (!StringsKt.contains(description, str, true))) {
               return false;
            }
         }

         return true;
      }

      public final LocatedKeybindSetting getDescriptor() {
         return this.descriptor;
      }

      public SettingBind(LocatedKeybindSetting descriptor2) {
         super(null);
         this.descriptor = descriptor2;
         this.id = "setting:" + System.identityHashCode(this.descriptor.getSetting());
         this.keybind = (Keybind)this.descriptor.getSetting().getValue();
         this.title = this.descriptor.getDisplayName();
         this.category = this.descriptor.getOwnerName();
         this.subtitle = this.descriptor.getCategoryName();
         this.allowGlobal = this.descriptor.isMacroKeybind();
      }

      @Override
      public String getEntryId() {
         return this.id;
      }

      @Override
      public String getDisplayName() {
         return this.title;
      }

      @Override
      public ConflictInfo getCurrentConflict() {
         return CommandBindsManager.INSTANCE.resolveTarget(this.descriptor.getSetting());
      }

      @Override
      public Keybind getBoundKey() {
         return this.keybind;
      }
   }

   public static final class CommandBind extends KeybindEntry {
      public final int index;
      public final CommandKeybind commandBind;
      public final String id;
      public final Keybind keybind;
      public final String title;
      public final String category;
      public final String subtitle;
      public boolean allowGlobal;
      @JvmField
      public static final int STABLE_MASK = Keybind.STABILITY_FLAGS | CommandKeybind.count;

      public CommandBind(int index2, CommandKeybind commandBind2) {
         super(null);
         this.index = index2;
         this.commandBind = commandBind2;
         this.id = "command:" + this.index;
         this.keybind = this.commandBind.getEntry();
         this.title = this.commandBind.getText();
         this.category = "Command Binds";
         String str = (String)CommandBindsEditorUi.getLookupMap().get(this.commandBind.getMode());
         if (str == null) {
            str = "";
         }

         this.subtitle = str;
      }

      public final int getIndex() {
         return this.index;
      }

      public final CommandKeybind getCommandBind() {
         return this.commandBind;
      }

      @Override
      public String getEntryId() {
         return this.id;
      }

      @Override
      public Keybind getBoundKey() {
         return this.keybind;
      }

      @Override
      public String getDisplayName() {
         return this.title;
      }

      @Override
      public String getCategoryName() {
         return this.category;
      }

      @Override
      public String getSubCategory() {
         return this.subtitle;
      }

      @Override
      public boolean isConflictHighlighted() {
         return this.allowGlobal;
      }

      @Override
      public boolean matchesSearchQuery(String str) {
         return StringsKt.contains(this.commandBind.getCommand(), str, true)
            || StringsKt.contains(this.getCategoryName(), str, true)
            || StringsKt.contains(this.getSubCategory(), str, true);
      }

      @Override
      public ConflictInfo getCurrentConflict() {
         return CommandBindsManager.INSTANCE.resolveCount(this.index, this.getBoundKey());
      }

      @Override
      public ConflictInfo checkConflictForKey(Keybind keybind2) {
         return null;
      }
   }
}
