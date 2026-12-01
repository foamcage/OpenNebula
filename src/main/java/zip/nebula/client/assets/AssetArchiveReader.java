package zip.nebula.client.assets;

import java.io.Closeable;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.utils.SeekableInMemoryByteChannel;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AssetArchiveReader implements Closeable {
   public final byte[] byteValArray;
   public ZipFile zipFile;
   public LinkedHashMap orderedMap;
   public byte[] activeByteValArray;

   public final Set getTrackedSet() {
      return this.orderedMap.keySet();
   }

   public final synchronized boolean isText(String str, OutputStream outputStream) {
      try {
      ZipArchiveEntry zipArchiveEntry = (ZipArchiveEntry)this.orderedMap.get(str);
      if (zipArchiveEntry == null) {
         return false;
      } else {
         ZipArchiveEntry zipArchiveEntry2 = zipArchiveEntry;
         byte[] activeByteValArray2 = this.activeByteValArray;
         if (this.activeByteValArray == null) {
            byte[] byteVals = new byte[65536];
            this.activeByteValArray = byteVals;
            activeByteValArray2 = byteVals;
         }

         byte[] byteVals2 = activeByteValArray2;

         try {
            Closeable inputStream = this.zipFile.getInputStream(zipArchiveEntry2);
            Throwable ex = null;

            try {
               InputStream inputStream2 = (InputStream)inputStream;
               long val = 0L;

               while (true) {
                  int idx = inputStream2.read(byteVals2);
                  if (idx == -1) {
                     if (val != zipArchiveEntry2.getSize()) {
                        String text = "Invalid asset entry length";
                        throw new IllegalStateException(text.toString());
                     }

                     return true;
                  }

                  val += (long)idx;
                  if (val > zipArchiveEntry2.getSize()) {
                     String text2 = "Invalid asset entry length";
                     throw new IllegalStateException(text2.toString());
                  }

                  outputStream.write(byteVals2, 0, idx);
               }
            } catch (Throwable throwable) {
               ex = throwable;
               throw throwable;
            } finally {
               CloseableKt.closeFinally(inputStream, ex);
            }
         } finally {
            KotlinStdlib.fillBytes(byteVals2, (byte)0, 0, 0, 6);
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final synchronized boolean isTextAlt(String str, Path path) {
      try {
      ZipArchiveEntry zipArchiveEntry = (ZipArchiveEntry)this.orderedMap.get(str);
      if (zipArchiveEntry == null) {
         return false;
      } else {
         ZipArchiveEntry zipArchiveEntry2 = zipArchiveEntry;
         LinkOption[] linkOptions = new LinkOption[]{LinkOption.NOFOLLOW_LINKS};
         if (Files.isRegularFile(path, linkOptions) && Files.size(path) == zipArchiveEntry2.getSize()) {
            Closeable inputStream = this.zipFile.getInputStream(zipArchiveEntry2);
            Throwable ex = null;

            boolean flag;
            try {
               InputStream inputStream2 = (InputStream)inputStream;
               Closeable closeable = Files.newInputStream(path);
               Throwable ex2 = null;

               boolean matched;
               try {
                  InputStream inputStream3 = (InputStream)closeable;
                  matched = this.canInputStream(inputStream2, inputStream3);
               } catch (Throwable throwable) {
                  ex2 = throwable;
                  throw throwable;
               } finally {
                  CloseableKt.closeFinally(closeable, ex2);
               }

               flag = matched;
            } catch (Throwable throwable2) {
               ex = throwable2;
               throw throwable2;
            } finally {
               CloseableKt.closeFinally(inputStream, ex);
            }

            return flag;
         } else {
            return false;
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public AssetArchiveReader(byte[] byteVals, boolean flag) {
      try {
      boolean matched = false;
      LinkedHashMap map = null;
      this.byteValArray = byteVals;

      ZipFile zipFile2;
      AssetArchiveReader assetArchiveReader;
      try {
         assetArchiveReader = this;
         zipFile2 = ZipFile.builder().setSeekableByteChannel(new SeekableInMemoryByteChannel(this.byteValArray)).get();
      } catch (Throwable throwable) {
         KotlinStdlib.fillBytes(this.byteValArray, (byte)0, 0, 0, 6);
         throw throwable;
      }

      assetArchiveReader.zipFile = zipFile2;

      try {
         LinkedHashMap map2 = new LinkedHashMap();

         for (ZipArchiveEntry zipArchiveEntry : KotlinResultUtils.iterable(SequencesKt.asSequence(CollectionsKt.iterator(this.zipFile.getEntries())))) {
            if (!zipArchiveEntry.isDirectory()) {
               label195: {
                  byte[] rawName = zipArchiveEntry.getRawName();
                  if ((!(rawName != null) || (!ArraysKt.contains(rawName, (byte)92))) && (flag || !zipArchiveEntry.isUnixSymlink()) && zipArchiveEntry.getName().length() <= 1024) {
                     CharSequence name = zipArchiveEntry.getName();
                     char[] chs = new char[]{'/'};
                     Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(name, chs, false, 0, 6, null);
                     boolean matched2;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        matched2 = true;
                     } else {
                        label213: {
                           for (Object item : iterable) {
                              String str = (String)item;
                              if (str.length() <= 0 || Objects.equals(str, ".") || Objects.equals(str, "..")) {
                                 matched2 = false;
                                 break label213;
                              }
                           }

                           matched2 = true;
                        }
                     }

                     if (matched2 && !KotlinStdlib.containsChar(zipArchiveEntry.getName(), '\\', false, 2)) {
                        matched = true;
                        break label195;
                     }
                  }

                  matched = false;
               }

               if (!matched) {
                  String text = "Invalid asset archive entry";
                  throw new IllegalArgumentException(text.toString());
               }

               if (map2.put(zipArchiveEntry.getName(), zipArchiveEntry) != null) {
                  String text2 = "Duplicate asset archive entry";
                  throw new IllegalArgumentException(text2.toString());
               }
            }
         }

         assetArchiveReader = this;
         map = map2;
      } catch (Throwable throwable2) {
         try {
            this.zipFile.close();
         } finally {
            KotlinStdlib.fillBytes(this.byteValArray, (byte)0, 0, 0, 6);
         }

         throw throwable2;
      }

      assetArchiveReader.orderedMap = map;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public AssetArchiveReader(byte[] byteVals, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      this(byteVals, flag);
   }

   @Override
   public synchronized void close() {
      try {
      try {
         this.zipFile.close();
      } finally {
         KotlinStdlib.fillBytes(this.byteValArray, (byte)0, 0, 0, 6);
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final synchronized String formatText(String str) {
      try {
      ZipArchiveEntry zipArchiveEntry = (ZipArchiveEntry)this.orderedMap.get(str);
      if (zipArchiveEntry == null) {
         return null;
      } else {
         ZipArchiveEntry zipArchiveEntry2 = zipArchiveEntry;
         if (!zipArchiveEntry2.isUnixSymlink()) {
            return null;
         } else {
            long size = zipArchiveEntry2.getSize();
            if (!(1L <= size) || (size >= 4097L)) {
               String text = "Invalid native symlink target length";
               throw new IllegalArgumentException(text.toString());
            } else {
               Closeable inputStream = this.zipFile.getInputStream(zipArchiveEntry2);
               Throwable ex = null;

               String text2;
               try {
                  InputStream inputStream2 = (InputStream)inputStream;
                  byte[] byteVals = inputStream2.readNBytes(4097);

                  String text3;
                  try {
                     if ((long)byteVals.length != zipArchiveEntry2.getSize()) {
                        String text4 = "Invalid native symlink target length";
                        throw new IllegalArgumentException(text4.toString());
                     }

                     text3 = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(byteVals)).toString();
                  } finally {
                     KotlinStdlib.fillBytes(byteVals, (byte)0, 0, 0, 6);
                  }

                  text2 = text3;
               } catch (Throwable throwable) {
                  ex = throwable;
                  throw throwable;
               } finally {
                  CloseableKt.closeFinally(inputStream, ex);
               }

               return text2;
            }
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private boolean canInputStream(InputStream inputStream, InputStream inputStream2) {
      try {
      byte[] byteVals = new byte[65536];
      byte[] byteVals2 = new byte[byteVals.length];

      try {
         while (true) {
            int idx = inputStream.readNBytes(byteVals, 0, byteVals.length);
            if (idx == 0) {
               return true;
            }

            if (inputStream2.readNBytes(byteVals2, 0, idx) == idx) {
               if (Arrays.equals(byteVals, 0, idx, byteVals2, 0, idx)) {
                  continue;
               }

               return false;
            }

            return false;
         }
      } finally {
         KotlinStdlib.fillBytes(byteVals, (byte)0, 0, 0, 6);
         KotlinStdlib.fillBytes(byteVals2, (byte)0, 0, 0, 6);
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public AssetArchiveReader(byte[] byteVals) {
      this(byteVals, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
