package zip.nebula.client.ui.widget.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Set;

public final class KeyboardInteractionState {
   public final Key selectedKey;
   public final Key hoveredKey;
   public final Key primaryModifierKey;
   public final Key secondaryModifierKey;
   public final Set pressedKeys;
   public final boolean isRecordingBind;
   public static final int STABILITY_FLAGS = 8;

   public final Key getHoveredKey() {
      return this.hoveredKey;
   }

   public final Key getSecondaryModifierKey() {
      return this.secondaryModifierKey;
   }

   public final Key getPrimaryModifierKey() {
      return this.primaryModifierKey;
   }

   public final boolean isRecordingBind() {
      return this.isRecordingBind;
   }

   public KeyboardInteractionState(Key selectedKey2, Key hoveredKey2, Key primaryModifierKey2, Key secondaryModifierKey2, Set pressedKeys2, boolean isRecordingBind2) {
      this.selectedKey = selectedKey2;
      this.hoveredKey = hoveredKey2;
      this.primaryModifierKey = primaryModifierKey2;
      this.secondaryModifierKey = secondaryModifierKey2;
      this.pressedKeys = pressedKeys2;
      this.isRecordingBind = isRecordingBind2;
   }

   public final Set getPressedKeys() {
      return this.pressedKeys;
   }

   public final Key getSelectedKey() {
      return this.selectedKey;
   }
}
