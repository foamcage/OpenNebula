package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class PresetSlot {
   public static final PresetSlot.Companion COMPANION = new PresetSlot.Companion(null);
   public final PresetSlotMatchMode rule;
   public final PresetItemMatcher item;
   public static final int COUNT = PresetItemMatcher.COMPOSE_STABILITY;
   public static final PresetSlot INSTANCE = new PresetSlot(PresetSlotMatchMode.ANY);
   public static final PresetSlot presetSlot = new PresetSlot(PresetSlotMatchMode.EMPTY);

   public final PresetItemMatcher getItem() {
      return this.item;
   }

   public static final PresetSlot getPresetSlot() {
      return presetSlot;
   }

   public final PresetSlotMatchMode getRule() {
      return this.rule;
   }

   public static final PresetSlot getINSTANCE() {
      return INSTANCE;
   }

   public PresetSlot(PresetSlotMatchMode presetSlotMatchMode, PresetItemMatcher presetItemMatcher, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         presetItemMatcher = null;
      }

      this(presetSlotMatchMode, presetItemMatcher);
   }

   public PresetSlot(PresetSlotMatchMode rule2, PresetItemMatcher item2) {
      super();
      this.rule = rule2;
      this.item = item2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PresetSlot)) {
         return false;
      } else {
         PresetSlot presetSlot2 = (PresetSlot)other;
         return !(this.rule != presetSlot2.rule) && (Objects.equals(this.item, presetSlot2.item));
      }
   }

   @Override
   public String toString() {
      return "PresetSlot(rule=" + this.rule + ", item=" + this.item + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rule.hashCode();
      return idx * 31 + (this.item == null ? 0 : this.item.hashCode());
   }

   public static final class Companion {
      public Companion() {
      }

      public final PresetSlot getPresetSlot() {
         return PresetSlot.getINSTANCE();
      }

      public final PresetSlot getPresetSlotPrimary() {
         return PresetSlot.getPresetSlot();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public PresetSlot(PresetSlotMatchMode presetSlotMatchMode) {
      this(presetSlotMatchMode, (PresetItemMatcher) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
