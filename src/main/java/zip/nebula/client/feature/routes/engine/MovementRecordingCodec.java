package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmField;
import kotlin.math.MathKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.rotation.core.Rotation;
public final class MovementRecordingCodec {
   public static final MovementRecordingCodec INSTANCE = new MovementRecordingCodec();

   public final int captureHeldKeysMask(LocalPlayer player) {
      Input keyPresses = player.input.keyPresses;
      byte sizeDp = 0;
      if (keyPresses.forward()) {
         sizeDp |= 1;
      }

      if (keyPresses.backward()) {
         sizeDp |= 2;
      }

      if (keyPresses.left()) {
         sizeDp |= 4;
      }

      if (keyPresses.right()) {
         sizeDp |= 8;
      }

      if (keyPresses.jump()) {
         sizeDp |= 16;
      }

      if (keyPresses.shift()) {
         sizeDp |= 32;
      }

      if (player.isSprinting()) {
         sizeDp |= 64;
      }

      return sizeDp;
   }

   public final String encodeRecording(List list, Rotation rotation) {
      int count = list.size();
      if (!(1 <= count) || (count >= 1001)) {
         String str = "Record between 1 and 1000 ticks.";
         throw new IllegalArgumentException(str.toString());
      } else {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         Closeable dataOutputStream = new DataOutputStream(byteArrayOutputStream);
         Throwable ex = null;

         try {
            DataOutputStream dataOutputStream2 = (DataOutputStream)dataOutputStream;
            dataOutputStream2.writeByte(1);
            dataOutputStream2.writeByte(rotation != null ? 1 : 0);
            dataOutputStream2.writeShort(list.size());

            for (MovementRecordingCodec.RecordedFrame recordedFrame : ((Iterable<MovementRecordingCodec.RecordedFrame>)(list))) {
               if ((recordedFrame.getHeld() & 511) != recordedFrame.getHeld()) {
                  String text = "Failed requirement.";
                  throw new IllegalArgumentException(text.toString());
               }

               boolean flag;
               label159: {
                  int attackPresses = recordedFrame.getAttackPresses();
                  if ((0 <= attackPresses) && (attackPresses < 256)) {
                     attackPresses = recordedFrame.getUsePresses();
                     if ((0 <= attackPresses) && (attackPresses < 256)) {
                        flag = true;
                        break label159;
                     }
                  }

                  flag = false;
               }

               if (!flag) {
                  String text2 = "Failed requirement.";
                  throw new IllegalArgumentException(text2.toString());
               }

               int held = recordedFrame.getHeld();
               if (recordedFrame.getAttackPresses() > 0) {
                  held |= 512;
               }

               if (recordedFrame.getUsePresses() > 0) {
                  held |= 1024;
               }

               dataOutputStream2.writeShort(held);
               if (recordedFrame.getAttackPresses() > 0) {
                  dataOutputStream2.writeByte(recordedFrame.getAttackPresses());
               }

               if (recordedFrame.getUsePresses() > 0) {
                  dataOutputStream2.writeByte(recordedFrame.getUsePresses());
               }

               if (rotation != null) {
                  Rotation rotation2 = recordedFrame.getRotation();
                  if (rotation2 == null) {
                     String text3 = "Required value was null.";
                     throw new IllegalArgumentException(text3.toString());
                  }

                  Rotation rotation3 = rotation2;
                  dataOutputStream2.writeShort(INSTANCE.quantizeRotationAngle(rotation3.getYaw() - rotation.getYaw()));
                  dataOutputStream2.writeShort(INSTANCE.quantizeRotationAngle(rotation3.getPitch() - rotation.getPitch()));
               }
            }

         } catch (Throwable throwable) {
            ex = throwable;
            throw KotlinResultUtils.sneakyThrow(throwable);
         } finally {
            CloseableKt.closeFinally(dataOutputStream, ex);
         }

         return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
      }
   }

   public final MovementRecordingCodec.RecordingData decodeRecording(String str) {
      if (str.length() > 10672) {
         String text = "Movement recording is too large.";
         throw new IllegalArgumentException(text.toString());
      } else {
         byte[] byteVals = Base64.getDecoder().decode(str);
         int length = byteVals.length;
         if (!(4 <= length) || (length >= 8005)) {
            String text2 = "Invalid movement recording size.";
            throw new IllegalArgumentException(text2.toString());
         } else {
            ByteBuffer byteBuffer = ByteBuffer.wrap(byteVals);
            if (byteBuffer.get() != 1) {
               String text3 = "Unsupported movement recording version.";
               throw new IllegalArgumentException(text3.toString());
            } else {
               byte sizeDp = byteBuffer.get();
               if (!(0 <= sizeDp) || (sizeDp >= 2)) {
                  String text4 = "Invalid movement recording flags.";
                  throw new IllegalArgumentException(text4.toString());
               } else {
                  int idx = byteBuffer.getShort() & '\uffff';
                  if (!(1 <= idx) || (idx >= 1001)) {
                     String text5 = "Invalid movement recording length.";
                     throw new IllegalArgumentException(text5.toString());
                  } else {
                     ArrayList list = new ArrayList(idx);

                     for (int i = 0; i < idx; i++) {
                        if (byteBuffer.remaining() < 2) {
                           String text6 = "Truncated movement recording.";
                           throw new IllegalArgumentException(text6.toString());
                        }

                        int index = byteBuffer.getShort() & '\uffff';
                        if ((index & 2047) != index) {
                           String text7 = "Invalid movement recording keys.";
                           throw new IllegalArgumentException(text7.toString());
                        }

                        int index2 = ((index & 512) != 0 ? 1 : 0) + ((index & 1024) != 0 ? 1 : 0) + (sizeDp == 1 ? 4 : 0);
                        if (byteBuffer.remaining() < index2) {
                           String text8 = "Truncated movement recording.";
                           throw new IllegalArgumentException(text8.toString());
                        }

                        int index3 = (index & 512) != 0 ? byteBuffer.get() & 255 : 0;
                        int index4 = (index & 1024) != 0 ? byteBuffer.get() & 255 : 0;
                        Rotation rotation = sizeDp == 1
                           ? new Rotation((float)byteBuffer.getShort() * 180.0F / 32767.0F, (float)byteBuffer.getShort() * 180.0F / 32767.0F)
                           : null;
                        list.add(new MovementRecordingCodec.RecordedFrame(index & 511, index3, index4, rotation));
                     }

                     if (byteBuffer.hasRemaining()) {
                        String text9 = "Unexpected movement recording data.";
                        throw new IllegalArgumentException(text9.toString());
                     } else {
                        return new MovementRecordingCodec.RecordingData(list, sizeDp == 1);
                     }
                  }
               }
            }
         }
      }
   }

   private int quantizeRotationAngle(float floatVal) {
      if (!(Math.abs(floatVal) <= Float.MAX_VALUE)) {
         String str = "Invalid recorded rotation.";
         throw new IllegalArgumentException(str.toString());
      } else {
         float amount = ((-180.0F <= floatVal) && (floatVal <= 180.0F)) ? floatVal : Rotation.COMPANION.resolveFactorAlt(floatVal);
         return MathKt.roundToInt(amount / 180.0F * 32767.0F);
      }
   }

   public static final int quantizeRotationAngleBridge(MovementRecordingCodec movementRecordingCodec, float floatVal) {
      return movementRecordingCodec.quantizeRotationAngle(floatVal);
   }

   public static final class RecordingSession {
      public final Rotation initialRotation;
      public final ArrayList recordedFrames;
      public int firstActiveIndex;
      public int lastActiveIndex;

      public final Rotation getActiveStartRotation() {
         return this.initialRotation != null && this.firstActiveIndex >= 0
            ? (this.firstActiveIndex == 0 ? this.initialRotation : ((MovementRecordingCodec.RecordedFrame)this.recordedFrames.get(this.firstActiveIndex - 1)).getRotation())
            : null;
      }

      public final String finishAndEncode() {
         if (this.getActiveFrameCount() <= 0) {
            String str = "No movement, clicks, or rotation were recorded.";
            throw new IllegalArgumentException(str.toString());
         } else {
            return MovementRecordingCodec.INSTANCE.encodeRecording(this.recordedFrames.subList(this.firstActiveIndex, this.lastActiveIndex + 1), this.getActiveStartRotation());
         }
      }

      public RecordingSession(Rotation initialRotation2) {
         this.initialRotation = initialRotation2;
         this.recordedFrames = new ArrayList(1000);
         this.firstActiveIndex = -1;
         this.lastActiveIndex = -1;
      }

      public final void appendFrame(MovementRecordingCodec.RecordedFrame recordedFrame) {
         if (this.recordedFrames.size() >= 1000) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
         } else {
            Rotation rotation;
            label74: {
               MovementRecordingCodec.RecordedFrame recordedFrame2 = (MovementRecordingCodec.RecordedFrame)CollectionsKt.lastOrNull(this.recordedFrames);
               if (recordedFrame2 != null) {
                  rotation = recordedFrame2.getRotation();
                  if (rotation != null) {
                     break label74;
                  }
               }

               rotation = this.initialRotation;
            }

            Rotation rotation2 = rotation;
            boolean flag = this.initialRotation != null
               && recordedFrame.getRotation() != null
               && rotation2 != null
               && (
                  MovementRecordingCodec.quantizeRotationAngleBridge(MovementRecordingCodec.INSTANCE, recordedFrame.getRotation().getYaw() - rotation2.getYaw()) != 0
                     || MovementRecordingCodec.quantizeRotationAngleBridge(MovementRecordingCodec.INSTANCE, recordedFrame.getRotation().getPitch() - rotation2.getPitch()) != 0
               );
            if (recordedFrame.getHeld() != 0 || recordedFrame.getAttackPresses() > 0 || recordedFrame.getUsePresses() > 0 || flag) {
               if (this.firstActiveIndex < 0) {
                  this.firstActiveIndex = this.recordedFrames.size();
               }

               this.lastActiveIndex = this.recordedFrames.size();
            }

            this.recordedFrames.add(recordedFrame);
         }
      }

      public final int getTotalFrameCount() {
         return this.recordedFrames.size();
      }

      public final int getActiveFrameCount() {
         return this.firstActiveIndex < 0 ? 0 : this.lastActiveIndex - this.firstActiveIndex + 1;
      }
   }

   public static final class RecordedFrame {
      public final int held;
      public final int attackPresses;
      public final int usePresses;
      public final Rotation rotation;

      public RecordedFrame(int held2, int attackPresses2, int usePresses2, Rotation rotation2) {
         this.held = held2;
         this.attackPresses = attackPresses2;
         this.usePresses = usePresses2;
         this.rotation = rotation2;
      }

      public final int getHeld() {
         return this.held;
      }

      public final int getAttackPresses() {
         return this.attackPresses;
      }

      public final int getUsePresses() {
         return this.usePresses;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      public final boolean isKeyHeld(int idx) {
         return (this.held & idx) != 0;
      }

      public final MovementRecordingCodec.RecordedFrame copyFrame(int idx, int index, int offset, Rotation rotation2) {
         return new MovementRecordingCodec.RecordedFrame(idx, index, offset, rotation2);
      }

      public static MovementRecordingCodec.RecordedFrame copyWithDefaults(
         MovementRecordingCodec.RecordedFrame recordedFrame, int idx, int index, int offset, Rotation rotation2, int step, Object obj
      ) {
         if ((step & 1) != 0) {
            idx = recordedFrame.held;
         }

         if ((step & 2) != 0) {
            index = recordedFrame.attackPresses;
         }

         if ((step & 4) != 0) {
            offset = recordedFrame.usePresses;
         }

         if ((step & 8) != 0) {
            rotation2 = recordedFrame.rotation;
         }

         return recordedFrame.copyFrame(idx, index, offset, rotation2);
      }

      @Override
      public String toString() {
         Rotation rotation2 = this.rotation;
         int usePresses2 = this.usePresses;
         int attackPresses2 = this.attackPresses;
         int held2 = this.held;
         return "Frame(held=" + held2 + ", attackPresses=" + attackPresses2 + ", usePresses=" + usePresses2 + ", rotation=" + rotation2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.held);
         idx = idx * 31 + Integer.hashCode(this.attackPresses);
         idx = idx * 31 + Integer.hashCode(this.usePresses);
         return idx * 31 + (this.rotation == null ? 0 : this.rotation.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementRecordingCodec.RecordedFrame)) {
            return false;
         } else {
            MovementRecordingCodec.RecordedFrame recordedFrame = (MovementRecordingCodec.RecordedFrame)other;
            if (this.held != recordedFrame.held) {
               return false;
            } else if (this.attackPresses != recordedFrame.attackPresses) {
               return false;
            } else {
               return !(this.usePresses != recordedFrame.usePresses) && (Objects.equals(this.rotation, recordedFrame.rotation));
            }
         }
      }
   }

   public static final class RecordingData {
      public final List frames;
      public final boolean hasRotation;

      public RecordingData(List frames2, boolean hasRotation2) {
         this.frames = frames2;
         this.hasRotation = hasRotation2;
      }

      public final List getFrames() {
         return this.frames;
      }

      public final boolean hasRotation() {
         return this.hasRotation;
      }

      @Override
      public String toString() {
         return "Data(frames=" + this.frames + ", hasRotation=" + this.hasRotation + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.frames.hashCode();
         return idx * 31 + Boolean.hashCode(this.hasRotation);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementRecordingCodec.RecordingData)) {
            return false;
         } else {
            MovementRecordingCodec.RecordingData recordingData = (MovementRecordingCodec.RecordingData)other;
            return (Objects.equals(this.frames, recordingData.frames)) && (this.hasRotation == recordingData.hasRotation);
         }
      }
   }
}
