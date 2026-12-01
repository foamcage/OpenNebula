package zip.nebula.client.ui.theme;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;

@Serializable
public final class ThemePalette {
   public final long background;
   public final long surface;
   public final long surfaceVariant;
   public final long onBackground;
   public final long onSurface;
   public final long onSurfaceVariant;
   public final long primary;
   public final long onPrimary;
   public final long secondary;
   public final long onSecondary;
   public final long tertiary;
   public final long outline;
   public final long outlineVariant;
   public final long error;
   public final long onError;
   public final long scrim;
   public final long overlay;
   public final long divider;
   public final long progressTrack;
   public final long hudBackground;
   public final long hudBorder;
   public final long hudTextPrimary;
   public final long hudTextSecondary;
   public final long hudTextMuted;

   public ThemePalette(
      long background2,
      long surface2,
      long surfaceVariant2,
      long onBackground2,
      long onSurface2,
      long onSurfaceVariant2,
      long primary2,
      long onPrimary2,
      long secondary2,
      long onSecondary2,
      long tertiary2,
      long outline2,
      long outlineVariant2,
      long error2,
      long onError2,
      long scrim2,
      long overlay2,
      long divider2,
      long progressTrack2,
      long hudBackground2,
      long hudBorder2,
      long hudTextPrimary2,
      long hudTextSecondary2,
      long hudTextMuted2
   ) {
      this.background = background2;
      this.surface = surface2;
      this.surfaceVariant = surfaceVariant2;
      this.onBackground = onBackground2;
      this.onSurface = onSurface2;
      this.onSurfaceVariant = onSurfaceVariant2;
      this.primary = primary2;
      this.onPrimary = onPrimary2;
      this.secondary = secondary2;
      this.onSecondary = onSecondary2;
      this.tertiary = tertiary2;
      this.outline = outline2;
      this.outlineVariant = outlineVariant2;
      this.error = error2;
      this.onError = onError2;
      this.scrim = scrim2;
      this.overlay = overlay2;
      this.divider = divider2;
      this.progressTrack = progressTrack2;
      this.hudBackground = hudBackground2;
      this.hudBorder = hudBorder2;
      this.hudTextPrimary = hudTextPrimary2;
      this.hudTextSecondary = hudTextSecondary2;
      this.hudTextMuted = hudTextMuted2;
   }

   public final long getBackground() {
      return this.background;
   }

   public final long getSurface() {
      return this.surface;
   }

   public final long getSurfaceVariant() {
      return this.surfaceVariant;
   }

   public final long getOnBackground() {
      return this.onBackground;
   }

   public final long getOnSurface() {
      return this.onSurface;
   }

   public final long getOnSurfaceVariant() {
      return this.onSurfaceVariant;
   }

   public final long getPrimary() {
      return this.primary;
   }

   public final long getOnPrimary() {
      return this.onPrimary;
   }

   public final long getSecondary() {
      return this.secondary;
   }

   public final long getOnSecondary() {
      return this.onSecondary;
   }

   public final long getTertiary() {
      return this.tertiary;
   }

   public final long getOutline() {
      return this.outline;
   }

   public final long getOutlineVariant() {
      return this.outlineVariant;
   }

   public final long getError() {
      return this.error;
   }

   public final long getOnError() {
      return this.onError;
   }

   public final long getScrim() {
      return this.scrim;
   }

   public final long getOverlay() {
      return this.overlay;
   }

   public final long getDivider() {
      return this.divider;
   }

   public final long getProgressTrack() {
      return this.progressTrack;
   }

   public final long getHudBackground() {
      return this.hudBackground;
   }

   public final long getHudBorder() {
      return this.hudBorder;
   }

   public final long getHudTextPrimary() {
      return this.hudTextPrimary;
   }

   public final long getHudTextSecondary() {
      return this.hudTextSecondary;
   }

   public final long getHudTextMuted() {
      return this.hudTextMuted;
   }

   public final ThemePalette copy(
      long longVal,
      long longVal2,
      long longVal3,
      long longVal4,
      long longVal5,
      long longVal6,
      long longVal7,
      long longVal8,
      long longVal9,
      long longVal10,
      long longVal11,
      long longVal12,
      long longVal13,
      long longVal14,
      long longVal15,
      long longVal16,
      long longVal17,
      long longVal18,
      long longVal19,
      long longVal20,
      long longVal21,
      long longVal22,
      long longVal23,
      long longVal24
   ) {
      return new ThemePalette(
         longVal,
         longVal2,
         longVal3,
         longVal4,
         longVal5,
         longVal6,
         longVal7,
         longVal8,
         longVal9,
         longVal10,
         longVal11,
         longVal12,
         longVal13,
         longVal14,
         longVal15,
         longVal16,
         longVal17,
         longVal18,
         longVal19,
         longVal20,
         longVal21,
         longVal22,
         longVal23,
         longVal24
      );
   }

   public static ThemePalette copyWithDefaults(
      ThemePalette themePalette,
      long longVal,
      long longVal2,
      long longVal3,
      long longVal4,
      long longVal5,
      long longVal6,
      long longVal7,
      long longVal8,
      long longVal9,
      long longVal10,
      long longVal11,
      long longVal12,
      long longVal13,
      long longVal14,
      long longVal15,
      long longVal16,
      long longVal17,
      long longVal18,
      long longVal19,
      long longVal20,
      long longVal21,
      long longVal22,
      long longVal23,
      long longVal24,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         longVal = themePalette.background;
      }

      if ((idx & 2) != 0) {
         longVal2 = themePalette.surface;
      }

      if ((idx & 4) != 0) {
         longVal3 = themePalette.surfaceVariant;
      }

      if ((idx & 8) != 0) {
         longVal4 = themePalette.onBackground;
      }

      if ((idx & 16) != 0) {
         longVal5 = themePalette.onSurface;
      }

      if ((idx & 32) != 0) {
         longVal6 = themePalette.onSurfaceVariant;
      }

      if ((idx & 64) != 0) {
         longVal7 = themePalette.primary;
      }

      if ((idx & 128) != 0) {
         longVal8 = themePalette.onPrimary;
      }

      if ((idx & 256) != 0) {
         longVal9 = themePalette.secondary;
      }

      if ((idx & 512) != 0) {
         longVal10 = themePalette.onSecondary;
      }

      if ((idx & 1024) != 0) {
         longVal11 = themePalette.tertiary;
      }

      if ((idx & 2048) != 0) {
         longVal12 = themePalette.outline;
      }

      if ((idx & 4096) != 0) {
         longVal13 = themePalette.outlineVariant;
      }

      if ((idx & 8192) != 0) {
         longVal14 = themePalette.error;
      }

      if ((idx & 16384) != 0) {
         longVal15 = themePalette.onError;
      }

      if ((idx & 32768) != 0) {
         longVal16 = themePalette.scrim;
      }

      if ((idx & 65536) != 0) {
         longVal17 = themePalette.overlay;
      }

      if ((idx & 131072) != 0) {
         longVal18 = themePalette.divider;
      }

      if ((idx & 262144) != 0) {
         longVal19 = themePalette.progressTrack;
      }

      if ((idx & 524288) != 0) {
         longVal20 = themePalette.hudBackground;
      }

      if ((idx & 1048576) != 0) {
         longVal21 = themePalette.hudBorder;
      }

      if ((idx & 2097152) != 0) {
         longVal22 = themePalette.hudTextPrimary;
      }

      if ((idx & 4194304) != 0) {
         longVal23 = themePalette.hudTextSecondary;
      }

      if ((idx & 8388608) != 0) {
         longVal24 = themePalette.hudTextMuted;
      }

      return themePalette.copy(
         longVal,
         longVal2,
         longVal3,
         longVal4,
         longVal5,
         longVal6,
         longVal7,
         longVal8,
         longVal9,
         longVal10,
         longVal11,
         longVal12,
         longVal13,
         longVal14,
         longVal15,
         longVal16,
         longVal17,
         longVal18,
         longVal19,
         longVal20,
         longVal21,
         longVal22,
         longVal23,
         longVal24
      );
   }

   @Override
   public String toString() {
      long hudTextMuted2 = this.hudTextMuted;
      long hudTextSecondary2 = this.hudTextSecondary;
      long hudTextPrimary2 = this.hudTextPrimary;
      long hudBorder2 = this.hudBorder;
      long hudBackground2 = this.hudBackground;
      long progressTrack2 = this.progressTrack;
      long divider2 = this.divider;
      long overlay2 = this.overlay;
      long scrim2 = this.scrim;
      long onError2 = this.onError;
      long error2 = this.error;
      long outlineVariant2 = this.outlineVariant;
      long outline2 = this.outline;
      long tertiary2 = this.tertiary;
      long onSecondary2 = this.onSecondary;
      long secondary2 = this.secondary;
      long onPrimary2 = this.onPrimary;
      long primary2 = this.primary;
      long onSurfaceVariant2 = this.onSurfaceVariant;
      long onSurface2 = this.onSurface;
      long onBackground2 = this.onBackground;
      long surfaceVariant2 = this.surfaceVariant;
      long surface2 = this.surface;
      long background2 = this.background;
      return "ThemePalette(background="
         + background2
         + ", surface="
         + surface2
         + ", surfaceVariant="
         + surfaceVariant2
         + ", onBackground="
         + onBackground2
         + ", onSurface="
         + onSurface2
         + ", onSurfaceVariant="
         + onSurfaceVariant2
         + ", primary="
         + primary2
         + ", onPrimary="
         + onPrimary2
         + ", secondary="
         + secondary2
         + ", onSecondary="
         + onSecondary2
         + ", tertiary="
         + tertiary2
         + ", outline="
         + outline2
         + ", outlineVariant="
         + outlineVariant2
         + ", error="
         + error2
         + ", onError="
         + onError2
         + ", scrim="
         + scrim2
         + ", overlay="
         + overlay2
         + ", divider="
         + divider2
         + ", progressTrack="
         + progressTrack2
         + ", hudBackground="
         + hudBackground2
         + ", hudBorder="
         + hudBorder2
         + ", hudTextPrimary="
         + hudTextPrimary2
         + ", hudTextSecondary="
         + hudTextSecondary2
         + ", hudTextMuted="
         + hudTextMuted2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Long.hashCode(this.background);
      idx = idx * 31 + Long.hashCode(this.surface);
      idx = idx * 31 + Long.hashCode(this.surfaceVariant);
      idx = idx * 31 + Long.hashCode(this.onBackground);
      idx = idx * 31 + Long.hashCode(this.onSurface);
      idx = idx * 31 + Long.hashCode(this.onSurfaceVariant);
      idx = idx * 31 + Long.hashCode(this.primary);
      idx = idx * 31 + Long.hashCode(this.onPrimary);
      idx = idx * 31 + Long.hashCode(this.secondary);
      idx = idx * 31 + Long.hashCode(this.onSecondary);
      idx = idx * 31 + Long.hashCode(this.tertiary);
      idx = idx * 31 + Long.hashCode(this.outline);
      idx = idx * 31 + Long.hashCode(this.outlineVariant);
      idx = idx * 31 + Long.hashCode(this.error);
      idx = idx * 31 + Long.hashCode(this.onError);
      idx = idx * 31 + Long.hashCode(this.scrim);
      idx = idx * 31 + Long.hashCode(this.overlay);
      idx = idx * 31 + Long.hashCode(this.divider);
      idx = idx * 31 + Long.hashCode(this.progressTrack);
      idx = idx * 31 + Long.hashCode(this.hudBackground);
      idx = idx * 31 + Long.hashCode(this.hudBorder);
      idx = idx * 31 + Long.hashCode(this.hudTextPrimary);
      idx = idx * 31 + Long.hashCode(this.hudTextSecondary);
      return idx * 31 + Long.hashCode(this.hudTextMuted);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ThemePalette)) {
         return false;
      } else {
         ThemePalette themePalette = (ThemePalette)other;
         if (this.background != themePalette.background) {
            return false;
         } else if (this.surface != themePalette.surface) {
            return false;
         } else if (this.surfaceVariant != themePalette.surfaceVariant) {
            return false;
         } else if (this.onBackground != themePalette.onBackground) {
            return false;
         } else if (this.onSurface != themePalette.onSurface) {
            return false;
         } else if (this.onSurfaceVariant != themePalette.onSurfaceVariant) {
            return false;
         } else if (this.primary != themePalette.primary) {
            return false;
         } else if (this.onPrimary != themePalette.onPrimary) {
            return false;
         } else if (this.secondary != themePalette.secondary) {
            return false;
         } else if (this.onSecondary != themePalette.onSecondary) {
            return false;
         } else if (this.tertiary != themePalette.tertiary) {
            return false;
         } else if (this.outline != themePalette.outline) {
            return false;
         } else if (this.outlineVariant != themePalette.outlineVariant) {
            return false;
         } else if (this.error != themePalette.error) {
            return false;
         } else if (this.onError != themePalette.onError) {
            return false;
         } else if (this.scrim != themePalette.scrim) {
            return false;
         } else if (this.overlay != themePalette.overlay) {
            return false;
         } else if (this.divider != themePalette.divider) {
            return false;
         } else if (this.progressTrack != themePalette.progressTrack) {
            return false;
         } else if (this.hudBackground != themePalette.hudBackground) {
            return false;
         } else if (this.hudBorder != themePalette.hudBorder) {
            return false;
         } else if (this.hudTextPrimary != themePalette.hudTextPrimary) {
            return false;
         } else {
            return !(this.hudTextSecondary != themePalette.hudTextSecondary) && (this.hudTextMuted == themePalette.hudTextMuted);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(ThemePalette themePalette, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeLongElement(serialDescriptor, 0, themePalette.background);
      compositeEncoder.encodeLongElement(serialDescriptor, 1, themePalette.surface);
      compositeEncoder.encodeLongElement(serialDescriptor, 2, themePalette.surfaceVariant);
      compositeEncoder.encodeLongElement(serialDescriptor, 3, themePalette.onBackground);
      compositeEncoder.encodeLongElement(serialDescriptor, 4, themePalette.onSurface);
      compositeEncoder.encodeLongElement(serialDescriptor, 5, themePalette.onSurfaceVariant);
      compositeEncoder.encodeLongElement(serialDescriptor, 6, themePalette.primary);
      compositeEncoder.encodeLongElement(serialDescriptor, 7, themePalette.onPrimary);
      compositeEncoder.encodeLongElement(serialDescriptor, 8, themePalette.secondary);
      compositeEncoder.encodeLongElement(serialDescriptor, 9, themePalette.onSecondary);
      compositeEncoder.encodeLongElement(serialDescriptor, 10, themePalette.tertiary);
      compositeEncoder.encodeLongElement(serialDescriptor, 11, themePalette.outline);
      compositeEncoder.encodeLongElement(serialDescriptor, 12, themePalette.outlineVariant);
      compositeEncoder.encodeLongElement(serialDescriptor, 13, themePalette.error);
      compositeEncoder.encodeLongElement(serialDescriptor, 14, themePalette.onError);
      compositeEncoder.encodeLongElement(serialDescriptor, 15, themePalette.scrim);
      compositeEncoder.encodeLongElement(serialDescriptor, 16, themePalette.overlay);
      compositeEncoder.encodeLongElement(serialDescriptor, 17, themePalette.divider);
      compositeEncoder.encodeLongElement(serialDescriptor, 18, themePalette.progressTrack);
      compositeEncoder.encodeLongElement(serialDescriptor, 19, themePalette.hudBackground);
      compositeEncoder.encodeLongElement(serialDescriptor, 20, themePalette.hudBorder);
      compositeEncoder.encodeLongElement(serialDescriptor, 21, themePalette.hudTextPrimary);
      compositeEncoder.encodeLongElement(serialDescriptor, 22, themePalette.hudTextSecondary);
      compositeEncoder.encodeLongElement(serialDescriptor, 23, themePalette.hudTextMuted);
   }

   public ThemePalette(
      int idx,
      long background2,
      long surface2,
      long surfaceVariant2,
      long onBackground2,
      long onSurface2,
      long onSurfaceVariant2,
      long primary2,
      long onPrimary2,
      long secondary2,
      long onSecondary2,
      long tertiary2,
      long outline2,
      long outlineVariant2,
      long error2,
      long onError2,
      long scrim2,
      long overlay2,
      long divider2,
      long progressTrack2,
      long hudBackground2,
      long hudBorder2,
      long hudTextPrimary2,
      long hudTextSecondary2,
      long hudTextMuted2,
      SerializationConstructorMarker serializationMarker
   ) {
      if (16777215 != (16777215 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 16777215, ThemePalette.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.background = background2;
      this.surface = surface2;
      this.surfaceVariant = surfaceVariant2;
      this.onBackground = onBackground2;
      this.onSurface = onSurface2;
      this.onSurfaceVariant = onSurfaceVariant2;
      this.primary = primary2;
      this.onPrimary = onPrimary2;
      this.secondary = secondary2;
      this.onSecondary = onSecondary2;
      this.tertiary = tertiary2;
      this.outline = outline2;
      this.outlineVariant = outlineVariant2;
      this.error = error2;
      this.onError = onError2;
      this.scrim = scrim2;
      this.overlay = overlay2;
      this.divider = divider2;
      this.progressTrack = progressTrack2;
      this.hudBackground = hudBackground2;
      this.hudBorder = hudBorder2;
      this.hudTextPrimary = hudTextPrimary2;
      this.hudTextSecondary = hudTextSecondary2;
      this.hudTextMuted = hudTextMuted2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ThemePalette.Serializer INSTANCE = new ThemePalette.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ThemePalette themePalette) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ThemePalette.writeSelf(themePalette, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ThemePalette deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         long val = 0L;
         long val2 = 0L;
         long val3 = 0L;
         long val4 = 0L;
         long val5 = 0L;
         long val6 = 0L;
         long val7 = 0L;
         long val8 = 0L;
         long val9 = 0L;
         long val10 = 0L;
         long val11 = 0L;
         long val12 = 0L;
         long val13 = 0L;
         long val14 = 0L;
         long val15 = 0L;
         long val16 = 0L;
         long val17 = 0L;
         long val18 = 0L;
         long val19 = 0L;
         long val20 = 0L;
         long val21 = 0L;
         long val22 = 0L;
         long val23 = 0L;
         long val24 = 0L;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
            idx |= 1;
            val2 = compositeDecoder.decodeLongElement(serialDescriptor, 1);
            idx |= 2;
            val3 = compositeDecoder.decodeLongElement(serialDescriptor, 2);
            idx |= 4;
            val4 = compositeDecoder.decodeLongElement(serialDescriptor, 3);
            idx |= 8;
            val5 = compositeDecoder.decodeLongElement(serialDescriptor, 4);
            idx |= 16;
            val6 = compositeDecoder.decodeLongElement(serialDescriptor, 5);
            idx |= 32;
            val7 = compositeDecoder.decodeLongElement(serialDescriptor, 6);
            idx |= 64;
            val8 = compositeDecoder.decodeLongElement(serialDescriptor, 7);
            idx |= 128;
            val9 = compositeDecoder.decodeLongElement(serialDescriptor, 8);
            idx |= 256;
            val10 = compositeDecoder.decodeLongElement(serialDescriptor, 9);
            idx |= 512;
            val11 = compositeDecoder.decodeLongElement(serialDescriptor, 10);
            idx |= 1024;
            val12 = compositeDecoder.decodeLongElement(serialDescriptor, 11);
            idx |= 2048;
            val13 = compositeDecoder.decodeLongElement(serialDescriptor, 12);
            idx |= 4096;
            val14 = compositeDecoder.decodeLongElement(serialDescriptor, 13);
            idx |= 8192;
            val15 = compositeDecoder.decodeLongElement(serialDescriptor, 14);
            idx |= 16384;
            val16 = compositeDecoder.decodeLongElement(serialDescriptor, 15);
            idx |= 32768;
            val17 = compositeDecoder.decodeLongElement(serialDescriptor, 16);
            idx |= 65536;
            val18 = compositeDecoder.decodeLongElement(serialDescriptor, 17);
            idx |= 131072;
            val19 = compositeDecoder.decodeLongElement(serialDescriptor, 18);
            idx |= 262144;
            val20 = compositeDecoder.decodeLongElement(serialDescriptor, 19);
            idx |= 524288;
            val21 = compositeDecoder.decodeLongElement(serialDescriptor, 20);
            idx |= 1048576;
            val22 = compositeDecoder.decodeLongElement(serialDescriptor, 21);
            idx |= 2097152;
            val23 = compositeDecoder.decodeLongElement(serialDescriptor, 22);
            idx |= 4194304;
            val24 = compositeDecoder.decodeLongElement(serialDescriptor, 23);
            idx |= 8388608;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     val2 = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     val3 = compositeDecoder.decodeLongElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     val4 = compositeDecoder.decodeLongElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     val5 = compositeDecoder.decodeLongElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     val6 = compositeDecoder.decodeLongElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     val7 = compositeDecoder.decodeLongElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     val8 = compositeDecoder.decodeLongElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     val9 = compositeDecoder.decodeLongElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     val10 = compositeDecoder.decodeLongElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  case 10:
                     val11 = compositeDecoder.decodeLongElement(serialDescriptor, 10);
                     idx |= 1024;
                     break;
                  case 11:
                     val12 = compositeDecoder.decodeLongElement(serialDescriptor, 11);
                     idx |= 2048;
                     break;
                  case 12:
                     val13 = compositeDecoder.decodeLongElement(serialDescriptor, 12);
                     idx |= 4096;
                     break;
                  case 13:
                     val14 = compositeDecoder.decodeLongElement(serialDescriptor, 13);
                     idx |= 8192;
                     break;
                  case 14:
                     val15 = compositeDecoder.decodeLongElement(serialDescriptor, 14);
                     idx |= 16384;
                     break;
                  case 15:
                     val16 = compositeDecoder.decodeLongElement(serialDescriptor, 15);
                     idx |= 32768;
                     break;
                  case 16:
                     val17 = compositeDecoder.decodeLongElement(serialDescriptor, 16);
                     idx |= 65536;
                     break;
                  case 17:
                     val18 = compositeDecoder.decodeLongElement(serialDescriptor, 17);
                     idx |= 131072;
                     break;
                  case 18:
                     val19 = compositeDecoder.decodeLongElement(serialDescriptor, 18);
                     idx |= 262144;
                     break;
                  case 19:
                     val20 = compositeDecoder.decodeLongElement(serialDescriptor, 19);
                     idx |= 524288;
                     break;
                  case 20:
                     val21 = compositeDecoder.decodeLongElement(serialDescriptor, 20);
                     idx |= 1048576;
                     break;
                  case 21:
                     val22 = compositeDecoder.decodeLongElement(serialDescriptor, 21);
                     idx |= 2097152;
                     break;
                  case 22:
                     val23 = compositeDecoder.decodeLongElement(serialDescriptor, 22);
                     idx |= 4194304;
                     break;
                  case 23:
                     val24 = compositeDecoder.decodeLongElement(serialDescriptor, 23);
                     idx |= 8388608;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ThemePalette(
            idx,
            val,
            val2,
            val3,
            val4,
            val5,
            val6,
            val7,
            val8,
            val9,
            val10,
            val11,
            val12,
            val13,
            val14,
            val15,
            val16,
            val17,
            val18,
            val19,
            val20,
            val21,
            val22,
            val23,
            val24,
            null
         );
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ThemePalette)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.ui.theme.ThemePalette", INSTANCE, 24
         );
         pluginGeneratedSerialDescriptor.addElement("background", false);
         pluginGeneratedSerialDescriptor.addElement("surface", false);
         pluginGeneratedSerialDescriptor.addElement("surfaceVariant", false);
         pluginGeneratedSerialDescriptor.addElement("onBackground", false);
         pluginGeneratedSerialDescriptor.addElement("onSurface", false);
         pluginGeneratedSerialDescriptor.addElement("onSurfaceVariant", false);
         pluginGeneratedSerialDescriptor.addElement("primary", false);
         pluginGeneratedSerialDescriptor.addElement("onPrimary", false);
         pluginGeneratedSerialDescriptor.addElement("secondary", false);
         pluginGeneratedSerialDescriptor.addElement("onSecondary", false);
         pluginGeneratedSerialDescriptor.addElement("tertiary", false);
         pluginGeneratedSerialDescriptor.addElement("outline", false);
         pluginGeneratedSerialDescriptor.addElement("outlineVariant", false);
         pluginGeneratedSerialDescriptor.addElement("error", false);
         pluginGeneratedSerialDescriptor.addElement("onError", false);
         pluginGeneratedSerialDescriptor.addElement("scrim", false);
         pluginGeneratedSerialDescriptor.addElement("overlay", false);
         pluginGeneratedSerialDescriptor.addElement("divider", false);
         pluginGeneratedSerialDescriptor.addElement("progressTrack", false);
         pluginGeneratedSerialDescriptor.addElement("hudBackground", false);
         pluginGeneratedSerialDescriptor.addElement("hudBorder", false);
         pluginGeneratedSerialDescriptor.addElement("hudTextPrimary", false);
         pluginGeneratedSerialDescriptor.addElement("hudTextSecondary", false);
         pluginGeneratedSerialDescriptor.addElement("hudTextMuted", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
