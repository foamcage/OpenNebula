package zip.nebula.client.ui.widget.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;

public final class KeyboardLayoutBuilder {
   public static final KeyboardLayoutBuilder INSTANCE = new KeyboardLayoutBuilder();
   public static final OS CURRENT_OS = Util.getPlatform();
   public static final String SUPER_KEY_LABEL;
   public static final int ISO_BACKSLASH_KEYCODE;
   public static final List ANSI_LAYOUT;
   public static final List ISO_LAYOUT;

   private List buildMouseButtons() {
      float amount = 2.14F;
      float amount2 = 0.42F;
      float amount3 = (amount - 0.2F - amount2) / (float)2;
      float amount4 = 23.6F;
      float amount5 = 1.35F;
      float amount6 = 0.3F;
      float amount7 = 0.75F;
      VirtualKeyCap[] virtualKeyCaps = new VirtualKeyCap[]{
         new VirtualKeyCap(this.mouseKey(0), amount4, amount5, amount3 + 0.11F, 1.5600001F, "Left", VirtualKeyShape.MouseLeft),
         new VirtualKeyCap(this.mouseKey(1), amount4 + amount3 + amount2, amount5, amount3 + 0.11F, 1.5600001F, "Right", VirtualKeyShape.MouseRight),
         new VirtualKeyCap(this.mouseKey(2), amount4 + amount3 + (amount2 - amount6) / (float)2, 1.6F, amount6 + 0.11F, 0.91F, VirtualKeyShape.Pill),
         new VirtualKeyCap(this.mouseKey(4), 23.0F, 2.85F, 0.55F, 0.85F, "M5", VirtualKeyShape.Pill),
         new VirtualKeyCap(this.mouseKey(3), 23.0F, 3.7F, 0.55F, 0.85F, "M4", VirtualKeyShape.Pill),
         new VirtualKeyCap(this.mouseKey(5), 23.5F, 5.25F, amount7, "M6"),
         new VirtualKeyCap(this.mouseKey(6), 23.5F + amount7, 5.25F, amount7, "M7"),
         new VirtualKeyCap(this.mouseKey(7), 23.5F + (float)2 * amount7, 5.25F, amount7, "M8")
      };
      return CollectionsKt.listOf(virtualKeyCaps);
   }

   private Key mouseKey(int idx) {
      return com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(idx);
   }

   public static final Unit populateBottomAlphaRow(boolean flag, KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      if (flag) {
         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 340, "Shift", 1.25F, 0.0F, null, 24, null);
         KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, ISO_BACKSLASH_KEYCODE, "<", 0.0F, 4, null);
      } else {
         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 340, "Shift", 2.25F, 0.0F, null, 24, null);
      }

      CharSequence str = "ZXCVBNM";

      for (int i = 0; i < str.length(); i++) {
         char ch = str.charAt(i);
         KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, ch, String.valueOf(ch), 0.0F, 4, null);
      }

      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 44, ",", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 46, ".", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 47, "/", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 344, "Shift", 2.75F, 0.0F, null, 24, null);
      keyRowBuilder.setCursorX(16.25F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 265, "Up", 0.0F, 0.0F, "chevron-up", 12, null);
      keyRowBuilder.setCursorX(18.5F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 321, "1", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 322, "2", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 323, "3", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 335, "Enter", 0.0F, 2.0F, null, 20, null);
      return Unit.INSTANCE;
   }

   public static final Unit populateSpacebarRow(KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 341, "Ctrl", 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 343, SUPER_KEY_LABEL, 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 342, "Alt", 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 32, "", 6.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 346, "Alt", 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 347, SUPER_KEY_LABEL, 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 348, "Menu", 1.25F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 345, "Ctrl", 1.25F, 0.0F, null, 24, null);
      keyRowBuilder.setCursorX(15.25F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 263, "Left", 0.0F, 0.0F, "chevron-left", 12, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 264, "Down", 0.0F, 0.0F, "chevron-down", 12, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 262, "Right", 0.0F, 0.0F, "chevron-right", 12, null);
      keyRowBuilder.setCursorX(18.5F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 320, "0", 2.0F, 0.0F, null, 24, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 330, ".", 0.0F, 0.0F, null, 28, null);
      return Unit.INSTANCE;
   }

   private List buildLayout(KeyboardLayoutStandard keyboardLayoutStandard) {
      List list = new ArrayList();
      boolean flag = keyboardLayoutStandard == KeyboardLayoutStandard.ISO;
      addRow(list, 0.0F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateFunctionRow((KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      addRow(list, 1.25F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateNumberRow((KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      addRow(list, 2.25F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateTopAlphaRow(flag, (KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      if (flag) {
         list.add(new VirtualKeyCap(this.keyboardKey(257), 13.5F, 2.25F, 1.5F, 2.0F, "Enter", VirtualKeyShape.IsoEnter));
      }

      addRow(list, 3.25F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateHomeAlphaRow(flag, (KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      addRow(list, 4.25F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateBottomAlphaRow(flag, (KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      addRow(list, 5.25F, ((kotlin.jvm.functions.Function1) keyRowBuilder -> KeyboardLayoutBuilder.populateSpacebarRow((KeyboardLayoutBuilder.KeyRowBuilder) keyRowBuilder)));
      CollectionsKt.addAll(list, this.buildMouseButtons());
      return list;
   }

   static {
      SUPER_KEY_LABEL = switch (KeyboardLayoutBuilder.LayoutMappings.OS_ORDINALS[CURRENT_OS.ordinal()]) {
         case 1 -> "Win";
         case 2 -> "Cmd";
         default -> "Super";
      };
      ISO_BACKSLASH_KEYCODE = CURRENT_OS == OS.WINDOWS ? 162 : 161;
      ANSI_LAYOUT = INSTANCE.buildLayout(KeyboardLayoutStandard.ANSI);
      ISO_LAYOUT = INSTANCE.buildLayout(KeyboardLayoutStandard.ISO);
   }

   public static final Key keyboardKeyBridge(KeyboardLayoutBuilder keyboardLayoutBuilder, int idx) {
      return keyboardLayoutBuilder.keyboardKey(idx);
   }

   public static final Unit populateTopAlphaRow(boolean flag, KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 258, "Tab", 1.5F, 0.0F, null, 24, null);
      CharSequence str = "QWERTYUIOP";

      for (int i = 0; i < str.length(); i++) {
         char ch = str.charAt(i);
         KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, ch, String.valueOf(ch), 0.0F, 4, null);
      }

      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 91, "[", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 93, "]", 0.0F, 4, null);
      if (!flag) {
         keyRowBuilder.addLocalizedKey(92, "\\", 1.5F);
      }

      keyRowBuilder.setCursorX(15.25F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 261, "Del", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 269, "End", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 267, "PgDn", 0.0F, 0.0F, null, 28, null);
      keyRowBuilder.setCursorX(18.5F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 327, "7", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 328, "8", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 329, "9", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 334, "+", 0.0F, 2.0F, null, 20, null);
      return Unit.INSTANCE;
   }

   private Key keyboardKey(int idx) {
      return com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(idx);
   }

   public static final Unit populateHomeAlphaRow(boolean flag, KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 280, "Caps Lock", 1.75F, 0.0F, null, 24, null);
      CharSequence str = "ASDFGHJKL";

      for (int i = 0; i < str.length(); i++) {
         char ch = str.charAt(i);
         KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, ch, String.valueOf(ch), 0.0F, 4, null);
      }

      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 59, ";", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 39, "'", 0.0F, 4, null);
      if (flag) {
         KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 92, "#", 0.0F, 4, null);
      } else {
         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 257, "Enter", 2.25F, 0.0F, null, 24, null);
      }

      keyRowBuilder.setCursorX(18.5F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 324, "4", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 325, "5", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 326, "6", 0.0F, 0.0F, null, 28, null);
      return Unit.INSTANCE;
   }

   public static final Unit populateNumberRow(KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 96, "`", 0.0F, 4, null);
      keyRowBuilder.addKeyRange(new IntRange(49, 57), "123456789");
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 48, "0", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 45, "-", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addLocalizedKeyDefault(keyRowBuilder, 61, "=", 0.0F, 4, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 259, "Backspace", 2.0F, 0.0F, null, 24, null);
      keyRowBuilder.setCursorX(15.25F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 260, "Ins", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 268, "Home", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 266, "PgUp", 0.0F, 0.0F, null, 28, null);
      keyRowBuilder.setCursorX(18.5F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 282, "Num", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 331, "/", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 332, "*", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 333, "-", 0.0F, 0.0F, null, 28, null);
      return Unit.INSTANCE;
   }

   public final List getKeycapsForLayout(KeyboardLayoutStandard keyboardLayoutStandard) {
      return switch (KeyboardLayoutBuilder.LayoutMappings.LAYOUT_ORDINALS[keyboardLayoutStandard.ordinal()]) {
         case 1 -> ANSI_LAYOUT;
         case 2 -> ISO_LAYOUT;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final Unit populateFunctionRow(KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder) {
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 256, "Esc", 0.0F, 0.0F, null, 28, null);
      keyRowBuilder.setCursorX(2.0F);
      Iterable intRange = new IntRange(290, 293);
      int idx = 0;
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         int index2 = idx++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, index, "F" + (index2 + 1), 0.0F, 0.0F, null, 28, null);
      }

      keyRowBuilder.setCursorX(6.5F);
      intRange = new IntRange(294, 297);
      idx = 0;
      it = intRange.iterator();

      while (it.hasNext()) {
         int index3 = ((IntIterator)it).nextInt();
         int index4 = idx++;
         if (index4 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, index3, "F" + (index4 + 5), 0.0F, 0.0F, null, 28, null);
      }

      keyRowBuilder.setCursorX(11.0F);
      intRange = new IntRange(298, 301);
      idx = 0;
      it = intRange.iterator();

      while (it.hasNext()) {
         int index5 = ((IntIterator)it).nextInt();
         int index6 = idx++;
         if (index6 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, index5, "F" + (index6 + 9), 0.0F, 0.0F, null, 28, null);
      }

      keyRowBuilder.setCursorX(15.25F);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 283, "PrtSc", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 281, "ScrLk", 0.0F, 0.0F, null, 28, null);
      KeyboardLayoutBuilder.KeyRowBuilder.addFixedKeyDefault(keyRowBuilder, 284, "Pause", 0.0F, 0.0F, null, 28, null);
      return Unit.INSTANCE;
   }

   private static final void addRow(List list, float floatVal, Function1 callback) {
      callback.invoke(new KeyboardLayoutBuilder.KeyRowBuilder(floatVal, list));
   }

   public static final class LayoutMappings {
      public static final int[] OS_ORDINALS;
      public static final int[] LAYOUT_ORDINALS;

      static {
         int[] idxs = new int[OS.values().length];

         try {
            idxs[OS.WINDOWS.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[OS.OSX.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         OS_ORDINALS = idxs;
         idxs = new int[KeyboardLayoutStandard.values().length];

         try {
            idxs[KeyboardLayoutStandard.ANSI.ordinal()] = 1;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[KeyboardLayoutStandard.ISO.ordinal()] = 2;
         } catch (NoSuchFieldError ex4) {
         }

         LAYOUT_ORDINALS = idxs;
      }
   }

   public static final class KeyRowBuilder {
      public final float rowY;
      public final List outputKeys;
      public float cursorX;

      public static void addLocalizedKeyDefault(KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder, int idx, String str, float floatVal, int index, Object obj) {
         if ((index & 4) != 0) {
            floatVal = 1.0F;
         }

         keyRowBuilder.addLocalizedKey(idx, str, floatVal);
      }

      public final void addKeyRange(IntRange intRange, String str) {
         Iterable iterable = intRange;
         int idx = 0;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index = ((IntIterator)it).nextInt();
            int index2 = idx++;
            if (index2 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            addLocalizedKeyDefault(this, index, String.valueOf(str.charAt(index2)), 0.0F, 4, null);
         }
      }

      public final void addFixedKey(int idx, String str, float floatVal, float floatVal2, String str2) {
         this.outputKeys
            .add(
               new VirtualKeyCap(KeyboardLayoutBuilder.keyboardKeyBridge(KeyboardLayoutBuilder.INSTANCE, idx), this.cursorX, this.rowY, floatVal, floatVal2, str, str2)
            );
         this.cursorX += floatVal;
      }

      public final void setCursorX(float cursorX2) {
         this.cursorX = cursorX2;
      }

      public KeyRowBuilder(float rowY2, List outputKeys2) {
         this.rowY = rowY2;
         this.outputKeys = outputKeys2;
      }

      public static void addFixedKeyDefault(KeyboardLayoutBuilder.KeyRowBuilder keyRowBuilder, int idx, String str, float floatVal, float floatVal2, String str2, int index, Object obj) {
         if ((index & 4) != 0) {
            floatVal = 1.0F;
         }

         if ((index & 8) != 0) {
            floatVal2 = 1.0F;
         }

         if ((index & 16) != 0) {
            str2 = null;
         }

         keyRowBuilder.addFixedKey(idx, str, floatVal, floatVal2, str2);
      }

      public final void addLocalizedKey(int idx, String str, float floatVal) {
         this.outputKeys
            .add(
               new VirtualKeyCap(KeyboardLayoutBuilder.keyboardKeyBridge(KeyboardLayoutBuilder.INSTANCE, idx), this.cursorX, this.rowY, floatVal, str, true)
            );
         this.cursorX += floatVal;
      }
   }
}
