package zip.nebula.client.ui.font;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.text.Charsets;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;
import zip.nebula.client.ui.image.BoxBlurFilter;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
public final class TrueTypeHintingCache {
   public static final TrueTypeHintingCache INSTANCE = new TrueTypeHintingCache();
   public static final HashMap entryMap = new HashMap();
   public static final HashMap primaryEntryMap = new HashMap();
   public static final HashMap secondaryEntryMap = new HashMap();

   public final TrueTypeHintingCache.SecondaryStateData resolveFontFace(FontFace fontFace, int idx, int offset, int step, boolean flag, float floatVal) {
      TrueTypeHintingCache.Key key = new TrueTypeHintingCache.Key(fontFace.getText(), idx, offset, step, flag);
      TrueTypeHintingCache.BlurredKey blurredKey = new TrueTypeHintingCache.BlurredKey(key, MathKt.roundToInt(floatVal * 4.0F));
      Map map = primaryEntryMap;
      Object obj = map.get(blurredKey);
      Object item;
      if (obj == null) {
         Map map2 = entryMap;
         int index = 0;
         Object item2 = map2.get(key);
         if (item2 == null) {
            TrueTypeHintingCache.PrimaryStateData primaryStateData = INSTANCE.resolveFontFace(fontFace, idx, (float)offset / 4.0F, (float)step / (float)4, flag);
            map2.put(key, primaryStateData);
            item = primaryStateData;
         } else {
            item = item2;
         }

         TrueTypeHintingCache.PrimaryStateData primaryStateData2 = (TrueTypeHintingCache.PrimaryStateData)item;
         byte[] flagByteArray = primaryStateData2.getFlagByteArray();
         if (flagByteArray != null && !primaryStateData2.isEnabled()) {
            float amount = (float)blurredKey.getBlur() / 4.0F;
            index = (int)((float)Math.ceil((double)(3.0F * amount)));
            int index2 = primaryStateData2.getSecondaryCount() + 2 * index;
            int index3 = primaryStateData2.getAlternateCount() + 2 * index;
            byte[] byteVals = new byte[index2 * index3];
            int index4 = 0;

            for (int i = primaryStateData2.getAlternateCount(); index4 < i; index4++) {
               System.arraycopy(flagByteArray, index4 * primaryStateData2.getSecondaryCount(), byteVals, (index4 + index) * index2 + index, primaryStateData2.getSecondaryCount());
            }

            BoxBlurFilter.INSTANCE.blurInPlace(byteVals, index2, index3, amount);
            item = new TrueTypeHintingCache.PrimaryStateData(byteVals, primaryStateData2.getCount() - index, primaryStateData2.getPrimaryCount() + index, index2, index3);
         } else {
            item = new TrueTypeHintingCache.PrimaryStateData(null, 0, 0, 0, 0);
         }

         TrueTypeHintingCache.PrimaryStateData primaryStateData3 = (TrueTypeHintingCache.PrimaryStateData)item;
         map.put(blurredKey, primaryStateData3);
         item = primaryStateData3;
      } else {
         item = obj;
      }

      TrueTypeHintingCache.PrimaryStateData primaryStateData4 = (TrueTypeHintingCache.PrimaryStateData)item;
      item = primaryStateData4.getFlagByteArray();
      if (item == null) {
         return null;
      } else {
         byte[] byteVals2 = (byte[])item;
         TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
         item = transientItem.computeGpuTextureHolderHolder(blurredKey);
         if (item == null) {
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals2.length * 4);
            int index5 = 0;

            for (int j = byteVals2.length; index5 < j; index5++) {
               byte sizeDp = byteVals2[index5];
               byteBuffer.put((byte)-1).put((byte)-1).put((byte)-1).put(sizeDp);
            }

            byteBuffer.flip();
            item = transientItem.computeGpuTextureHolderHolderPrimary(blurredKey, primaryStateData4.getSecondaryCount(), primaryStateData4.getAlternateCount(), byteBuffer);
         }

         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = (TextureAtlasAllocator.GpuTextureHolderHolder)item;
         return new TrueTypeHintingCache.SecondaryStateData(gpuTextureHolderHolder, primaryStateData4.getCount(), primaryStateData4.getPrimaryCount(), primaryStateData4.getSecondaryCount(), primaryStateData4.getAlternateCount(), false);
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private TrueTypeHintingCache.StateData getFontFace(FontFace fontFace) {
      Map map = secondaryEntryMap;
      String text = fontFace.getText();
      Object obj = map.get(text);
      Object item;
      if (obj == null) {
         item = fontFace.getFlagByteArray();
         if (item == null) {
            item = null;
         } else {
            label87: {
               Object item2;
               Object item3;
               label76: {
                  byte[] byteVals = (byte[])item;
                  boolean isByte = INSTANCE.isByte(byteVals);
                  ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals.length).put(byteVals).flip();
                  item2 = FreeTypeUtil.LIBRARY_LOCK;
                  TrueTypeHintingCache.StateData stateData;
                  synchronized (item2) {
                     label85: {
                        AutoCloseable autoCloseable = MemoryStack.stackPush();
                        Throwable ex = null;

                        Object item4;
                        label72: {
                           TrueTypeHintingCache.StateData stateData2;
                           try {
                              MemoryStack memoryStack = (MemoryStack)autoCloseable;
                              PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
                              if (FreeType.FT_New_Memory_Face(FreeTypeUtil.getLibrary(), byteBuffer, 0L, pointerBuffer) != 0) {
                                 MemoryUtil.memFree(byteBuffer);
                                 item4 = null;
                                 break label72;
                              }

                              stateData2 = new TrueTypeHintingCache.StateData(FT_Face.create(pointerBuffer.get()), isByte);
                           } catch (Throwable throwable) {
                              ex = throwable;
                              throw throwable;
                           } finally {
                              AutoCloseableKt.closeFinally(autoCloseable, ex);
                           }

                           stateData = stateData2;
                           break label85;
                        }

                        item3 = item4;
                        break label76;
                     }
                  }

                  // $VF: monitorexit
                  item = stateData;
                  break label87;
               }

               // $VF: monitorexit
               item = item3;
            }
         }

         TrueTypeHintingCache.StateData stateData3 = (TrueTypeHintingCache.StateData)item;
         map.put(text, stateData3);
         item = stateData3;
      } else {
         item = obj;
      }

      return (TrueTypeHintingCache.StateData)item;
   }

   public final int resolveCount(float floatVal) {
      return MathKt.roundToInt(floatVal * 4.0F);
   }

   private TrueTypeHintingCache.PrimaryStateData resolveFontFace(FontFace fontFace, int idx, float floatVal, float floatVal2, boolean flag) {
      TrueTypeHintingCache.StateData fontFace2 = this.getFontFace(fontFace);
      if (fontFace.isPrimaryEnabled()) {
         if (fontFace2 != null) {
            TrueTypeHintingCache.PrimaryStateData primaryStateData = INSTANCE.resolveTarget(fontFace2, idx, floatVal, floatVal2, false, true);
            if (primaryStateData != null) {
               return primaryStateData;
            }
         }

         return new TrueTypeHintingCache.PrimaryStateData(null, 0, 0, 0, 0);
      } else {
         if (fontFace2 != null) {
            TrueTypeHintingCache.PrimaryStateData primaryStateData2 = INSTANCE.resolveTarget(fontFace2, idx, floatVal, floatVal2, flag, false);
            if (primaryStateData2 != null) {
               return primaryStateData2;
            }
         }

         return this.resolveFontFacePrimary(fontFace, idx, floatVal, floatVal2, flag);
      }
   }

   private boolean isByte(byte[] byteVals) {
      if (byteVals.length < 12) {
         return false;
      } else {
         int idx = (byteVals[4] & 255) << 8 | byteVals[5] & 255;
         int index = 0;

         while (index < idx) {
            int index2 = 12 + index * 16;
            if (index2 + 4 <= byteVals.length) {
               String str = new String(byteVals, index2, 4, Charsets.ISO_8859_1);
               if (!Objects.equals(str, "fpgm") && !Objects.equals(str, "prep")) {
                  index++;
                  continue;
               }

               return true;
            }
            break;
         }

         return false;
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private TrueTypeHintingCache.PrimaryStateData resolveTarget(TrueTypeHintingCache.StateData stateData, int idx, float floatVal, float floatVal2, boolean flag, boolean flag2) {
      Object obj;
      Object item;
      label272: {
         Object item2;
         label271: {
            Object item3;
            label270: {
               Object item4;
               label269: {
                  TrueTypeHintingCache.PrimaryStateData primaryStateData;
                  label268: {
                     Object item5;
                     label267: {
                        TrueTypeHintingCache.PrimaryStateData primaryStateData2;
                        label266: {
                           obj = FreeTypeUtil.LIBRARY_LOCK;
                           TrueTypeHintingCache.PrimaryStateData primaryStateData3;
                           synchronized (obj) {
                              label276: {
                                 FT_Face ftFace = stateData.getFTFace();
                                 AutoCloseable autoCloseable = MemoryStack.stackPush();
                                 Throwable ex = null;

                                 TrueTypeHintingCache.PrimaryStateData primaryStateData4;
                                 label262: {
                                    Object item6;
                                    label261: {
                                       Object item7;
                                       label260: {
                                          Object item8;
                                          label259: {
                                             Object item9;
                                             label258: {
                                                TrueTypeHintingCache.PrimaryStateData primaryStateData5;
                                                label257: {
                                                   Object item10;
                                                   label256: {
                                                      TrueTypeHintingCache.PrimaryStateData primaryStateData6;
                                                      try {
                                                         MemoryStack memoryStack = (MemoryStack)autoCloseable;
                                                         if (FreeType.FT_Set_Char_Size(ftFace, 0L, (long)MathKt.roundToInt(floatVal * 64.0F), 72, 72) != 0) {
                                                            item6 = null;
                                                            break label261;
                                                         }

                                                         FT_Vector fT_Vector = FT_Vector.malloc(memoryStack).set((long)MathKt.roundToInt(floatVal2 * 64.0F), 0L);
                                                         FreeType.FT_Set_Transform(ftFace, null, fT_Vector);
                                                         int index = flag2 ? 1048578 : (stateData.isEnabled() ? 8 : 10);
                                                         if (FreeType.FT_Load_Glyph(ftFace, idx, index) != 0) {
                                                            item7 = null;
                                                            break label260;
                                                         }

                                                         FT_GlyphSlot fT_GlyphSlot = ftFace.glyph();
                                                         if (fT_GlyphSlot == null) {
                                                            item8 = null;
                                                            break label259;
                                                         }

                                                         FT_GlyphSlot fT_GlyphSlot2 = fT_GlyphSlot;
                                                         if (flag) {
                                                            FreeType.FT_Outline_Embolden(fT_GlyphSlot2.outline(), (long)MathKt.roundToInt(floatVal * 64.0F / 24.0F));
                                                         }

                                                         if (FreeType.FT_Render_Glyph(fT_GlyphSlot2, 0) != 0) {
                                                            item9 = null;
                                                            break label258;
                                                         }

                                                         FT_Bitmap fT_Bitmap = fT_GlyphSlot2.bitmap();
                                                         int index2 = fT_Bitmap.width();
                                                         int index3 = fT_Bitmap.rows();
                                                         if (index2 <= 0 || index3 <= 0) {
                                                            primaryStateData5 = new TrueTypeHintingCache.PrimaryStateData(null, 0, 0, 0, 0);
                                                            break label257;
                                                         }

                                                         int index4 = fT_Bitmap.pitch();
                                                         ByteBuffer byteBuffer = fT_Bitmap.buffer(Math.abs(index4) * index3);
                                                         if (byteBuffer == null) {
                                                            item10 = null;
                                                            break label256;
                                                         }

                                                         ByteBuffer byteBuffer2 = byteBuffer;
                                                         if (fT_Bitmap.pixel_mode() == 7) {
                                                            byte[] byteVals = new byte[index2 * index3 * 4];

                                                            for (int i = 0; i < index3; i++) {
                                                               int index5 = (index4 >= 0 ? i : index3 - 1 - i) * Math.abs(index4);

                                                               for (int j = 0; j < index2; j++) {
                                                                  int index6 = index5 + j * 4;
                                                                  int index7 = (i * index2 + j) * 4;
                                                                  byteVals[index7] = byteBuffer2.get(index6 + 2);
                                                                  byteVals[index7 + 1] = byteBuffer2.get(index6 + 1);
                                                                  byteVals[index7 + 2] = byteBuffer2.get(index6);
                                                                  byteVals[index7 + 3] = byteBuffer2.get(index6 + 3);
                                                               }
                                                            }

                                                            primaryStateData4 = new TrueTypeHintingCache.PrimaryStateData(byteVals, fT_GlyphSlot2.bitmap_left(), fT_GlyphSlot2.bitmap_top(), index2, index3, true);
                                                            break label262;
                                                         }

                                                         byte[] byteVals2 = new byte[index2 * index3];

                                                         for (int k = 0; k < index3; k++) {
                                                            int index8 = index4 >= 0 ? k : index3 - 1 - k;

                                                            for (int m = 0; m < index2; m++) {
                                                               byteVals2[k * index2 + m] = byteBuffer2.get(index8 * Math.abs(index4) + m);
                                                            }
                                                         }

                                                         primaryStateData6 = new TrueTypeHintingCache.PrimaryStateData(byteVals2, fT_GlyphSlot2.bitmap_left(), fT_GlyphSlot2.bitmap_top(), index2, index3);
                                                      } catch (Throwable throwable) {
                                                         ex = throwable;
                                                         throw throwable;
                                                      } finally {
                                                         AutoCloseableKt.closeFinally(autoCloseable, ex);
                                                      }

                                                      primaryStateData3 = primaryStateData6;
                                                      break label276;
                                                   }

                                                   item5 = item10;
                                                   break label267;
                                                }

                                                primaryStateData = primaryStateData5;
                                                break label268;
                                             }

                                             item4 = item9;
                                             break label269;
                                          }

                                          item3 = item8;
                                          break label270;
                                       }

                                       item2 = item7;
                                       break label271;
                                    }

                                    item = item6;
                                    break label272;
                                 }

                                 primaryStateData2 = primaryStateData4;
                                 break label266;
                              }
                           }

                           // $VF: monitorexit
                           return primaryStateData3;
                        }

                        // $VF: monitorexit
                        return primaryStateData2;
                     }

                     // $VF: monitorexit
                     return (TrueTypeHintingCache.PrimaryStateData)item5;
                  }

                  // $VF: monitorexit
                  return primaryStateData;
               }

               // $VF: monitorexit
               return (TrueTypeHintingCache.PrimaryStateData)item4;
            }

            // $VF: monitorexit
            return (TrueTypeHintingCache.PrimaryStateData)item3;
         }

         // $VF: monitorexit
         return (TrueTypeHintingCache.PrimaryStateData)item2;
      }

      // $VF: monitorexit
      return (TrueTypeHintingCache.PrimaryStateData)item;
   }

   private TrueTypeHintingCache.PrimaryStateData resolveFontFacePrimary(FontFace fontFace, int idx, float floatVal, float floatVal2, boolean flag) {
      Font font = fontFace.getAwtFont().deriveFont(floatVal);
      FontRenderContext fontRenderContext = FontFace.COMPANION.getFontRenderContext();
      int[] idxs = new int[]{idx};
      GlyphVector glyphVector = font.createGlyphVector(fontRenderContext, idxs);
      Rectangle glyphPixelBounds = glyphVector.getGlyphPixelBounds(0, FontFace.COMPANION.getFontRenderContext(), floatVal2, 0.0F);
      if (glyphPixelBounds.width > 0 && glyphPixelBounds.height > 0) {
         int index = flag ? 1 : 0;
         int index2 = glyphPixelBounds.width + index * 2;
         int index3 = glyphPixelBounds.height + index * 2;
         BufferedImage bufferedImage = new BufferedImage(index2, index3, 10);
         Graphics2D graphics2D = bufferedImage.createGraphics();
         graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         graphics2D.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
         graphics2D.setColor(Color.WHITE);
         float amount = floatVal2 - (float)glyphPixelBounds.x + (float)index;
         float amount2 = -((float)glyphPixelBounds.y) + (float)index;
         graphics2D.drawGlyphVector(glyphVector, amount, amount2);
         if (flag) {
            graphics2D.drawGlyphVector(glyphVector, amount + floatVal / 48.0F, amount2);
         }

         graphics2D.dispose();
         byte[] byteVals = new byte[index2 * index3];
         bufferedImage.getRaster().getDataElements(0, 0, index2, index3, byteVals);
         return new TrueTypeHintingCache.PrimaryStateData(byteVals, glyphPixelBounds.x - index, -glyphPixelBounds.y + index, index2, index3);
      } else {
         return new TrueTypeHintingCache.PrimaryStateData(null, 0, 0, 0, 0);
      }
   }

   public final TrueTypeHintingCache.SecondaryStateData resolveFontFaceAlt(FontFace fontFace, int idx, int offset, int step, boolean flag) {
      TrueTypeHintingCache.Key key = new TrueTypeHintingCache.Key(fontFace.getText(), idx, offset, step, flag);
      Map map = entryMap;
      Object obj = map.get(key);
      Object item;
      if (obj == null) {
         TrueTypeHintingCache.PrimaryStateData primaryStateData = INSTANCE.resolveFontFace(fontFace, idx, (float)offset / 4.0F, (float)step / (float)4, flag);
         map.put(key, primaryStateData);
         item = primaryStateData;
      } else {
         item = obj;
      }

      TrueTypeHintingCache.PrimaryStateData primaryStateData2 = (TrueTypeHintingCache.PrimaryStateData)item;
      item = primaryStateData2.getFlagByteArray();
      if (item == null) {
         return null;
      } else {
         byte[] byteVals = (byte[])item;
         TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
         item = transientItem.computeGpuTextureHolderHolder(key);
         if (item == null) {
            if (primaryStateData2.isEnabled()) {
               item = MemoryUtil.memAlloc(byteVals.length).put(byteVals);
            } else {
               ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals.length * 4);
               ByteBuffer byteBuffer2 = byteBuffer;
               int index = 0;

               for (int i = byteVals.length; index < i; index++) {
                  byte sizeDp = byteVals[index];
                  byteBuffer2.put((byte)-1).put((byte)-1).put((byte)-1).put(sizeDp);
               }

               item = byteBuffer;
            }

            ByteBuffer byteBuffer3 = (ByteBuffer)item;
            byteBuffer3.flip();
            item = transientItem.computeGpuTextureHolderHolderPrimary(key, primaryStateData2.getSecondaryCount(), primaryStateData2.getAlternateCount(), byteBuffer3);
         }

         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = (TextureAtlasAllocator.GpuTextureHolderHolder)item;
         return new TrueTypeHintingCache.SecondaryStateData(gpuTextureHolderHolder, primaryStateData2.getCount(), primaryStateData2.getPrimaryCount(), primaryStateData2.getSecondaryCount(), primaryStateData2.getAlternateCount(), primaryStateData2.isEnabled());
      }
   }

   public static final class Key {
      public final String face;
      public final int glyph;
      public final int size;
      public final int subpixel;
      public final boolean bold;

      public Key(String face2, int glyph2, int size2, int subpixel2, boolean bold2) {
         this.face = face2;
         this.glyph = glyph2;
         this.size = size2;
         this.subpixel = subpixel2;
         this.bold = bold2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TrueTypeHintingCache.Key)) {
            return false;
         } else {
            TrueTypeHintingCache.Key key = (TrueTypeHintingCache.Key)other;
            if (!Objects.equals(this.face, key.face)) {
               return false;
            } else if (this.glyph != key.glyph) {
               return false;
            } else if (this.size != key.size) {
               return false;
            } else {
               return !(this.subpixel != key.subpixel) && (this.bold == key.bold);
            }
         }
      }

      @Override
      public String toString() {
         boolean bold2 = this.bold;
         int subpixel2 = this.subpixel;
         int size2 = this.size;
         int glyph2 = this.glyph;
         String face2 = this.face;
         return "Key(face=" + face2 + ", glyph=" + glyph2 + ", size=" + size2 + ", subpixel=" + subpixel2 + ", bold=" + bold2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.face.hashCode();
         idx = idx * 31 + Integer.hashCode(this.glyph);
         idx = idx * 31 + Integer.hashCode(this.size);
         idx = idx * 31 + Integer.hashCode(this.subpixel);
         return idx * 31 + Boolean.hashCode(this.bold);
      }
   }

   public static final class StateData {
      public final FT_Face fTFace;
      public final boolean enabled;

      public final FT_Face getFTFace() {
         return this.fTFace;
      }

      public StateData(FT_Face fTFace2, boolean enabled2) {
         this.fTFace = fTFace2;
         this.enabled = enabled2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

   public static final class PrimaryStateData {
      public final byte[] flagByteArray;
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public final int alternateCount;
      public final boolean enabled;

      public final int getCount() {
         return this.count;
      }

      public final byte[] getFlagByteArray() {
         return this.flagByteArray;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public PrimaryStateData(byte[] flagByteArray2, int count2, int primaryCount2, int secondaryCount2, int alternateCount2, boolean enabled2) {
         this.flagByteArray = flagByteArray2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.alternateCount = alternateCount2;
         this.enabled = enabled2;
      }

      public PrimaryStateData(byte[] byteVals, int idx, int index, int offset, int step, boolean flag, int cursor, DefaultConstructorMarker defaultMarker) {
         if ((cursor & 32) != 0) {
            flag = false;
         }

         this(byteVals, idx, index, offset, step, flag);
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }
   
      public PrimaryStateData(byte[] byteVals, int idx, int index, int offset, int step) {
         this(byteVals, idx, index, offset, step, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class SecondaryStateData {
      public final TextureAtlasAllocator.GpuTextureHolderHolder nestedState;
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public final int alternateCount;
      public final boolean enabled;

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public SecondaryStateData(TextureAtlasAllocator.GpuTextureHolderHolder nestedState2, int count2, int primaryCount2, int secondaryCount2, int alternateCount2, boolean enabled2) {
         this.nestedState = nestedState2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.alternateCount = alternateCount2;
         this.enabled = enabled2;
      }

      public final TextureAtlasAllocator.GpuTextureHolderHolder getNestedState() {
         return this.nestedState;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }
   }

   public static final class BlurredKey {
      public final TrueTypeHintingCache.Key glyph;
      public final int blur;

      public BlurredKey(TrueTypeHintingCache.Key glyph2, int blur2) {
         this.glyph = glyph2;
         this.blur = blur2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TrueTypeHintingCache.BlurredKey)) {
            return false;
         } else {
            TrueTypeHintingCache.BlurredKey blurredKey = (TrueTypeHintingCache.BlurredKey)other;
            return (Objects.equals(this.glyph, blurredKey.glyph)) && (this.blur == blurredKey.blur);
         }
      }

      @Override
      public String toString() {
         return "BlurredKey(glyph=" + this.glyph + ", blur=" + this.blur + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.glyph.hashCode();
         return idx * 31 + Integer.hashCode(this.blur);
      }

      public final int getBlur() {
         return this.blur;
      }
   }
}
