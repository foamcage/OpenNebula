package zip.nebula.client.config.setting;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Locale;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
public final class Keybind {
   public final Key key;
   public final int modifiers;
   public static final int STABILITY_FLAGS = 8;

   public final boolean isState() {
      return Objects.equals(this.key, InputConstants.UNKNOWN);
   }

   public static Keybind copyWithDefaults(Keybind keybind, Key key2, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         key2 = keybind.key;
      }

      if ((index & 2) != 0) {
         idx = keybind.modifiers;
      }

      return keybind.copy(key2, idx);
   }

   public final Keybind copy(Key key2, int idx) {
      return new Keybind(key2, idx);
   }

   public final boolean isCount(int idx) {
      return this.modifiers == 0 || (idx & 15 & ~KeybindDisplayFormatter.INSTANCE.resolveCount(this.key)) == this.modifiers;
   }

   public static boolean invokeWithDefaults(Keybind keybind, Key key2, int idx, int index, Object obj) {
      if ((index & 2) != 0) {
         idx = KeybindDisplayFormatter.INSTANCE.getCount();
      }

      return keybind.isKey(key2, idx);
   }

   public final Keybind getKeybind() {
      return copyWithDefaults(this, null, this.isState() ? 0 : this.modifiers & 15 & ~KeybindDisplayFormatter.INSTANCE.resolveCount(this.key), 1, null);
   }

   public final String getText() {
      return KeybindDisplayFormatter.INSTANCE.resolveText(this.modifiers, this.key.getDisplayName().getString().toUpperCase(Locale.ROOT));
   }

   public final int getModifiers() {
      return this.modifiers;
   }

   public final boolean isKey(Key key2, int idx) {
      return !this.isState() && Objects.equals(this.key, key2) && this.isCount(idx);
   }

   public final boolean isKeybind(Keybind keybind) {
      return !this.isState() && Objects.equals(this.key, keybind.key) && (this.modifiers == 0 || keybind.modifiers == 0 || this.modifiers == keybind.modifiers);
   }

   public final Key getKey() {
      return this.key;
   }

   public Keybind(Key key2, int modifiers2) {
      this.key = key2;
      this.modifiers = modifiers2;
   }

   public Keybind(Key key2, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         idx = 0;
      }

      this(key2, idx);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof Keybind)) {
         return false;
      } else {
         Keybind keybind = (Keybind)other;
         return (Objects.equals(this.key, keybind.key)) && (this.modifiers == keybind.modifiers);
      }
   }

   @Override
   public String toString() {
      return "Keybind(key=" + this.key + ", modifiers=" + this.modifiers + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.key.hashCode();
      return idx * 31 + Integer.hashCode(this.modifiers);
   }

   public Keybind(com.mojang.blaze3d.platform.InputConstants.Key key2) {
      this(key2, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
