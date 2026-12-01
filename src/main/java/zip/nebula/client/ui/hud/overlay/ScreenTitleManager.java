package zip.nebula.client.ui.hud.overlay;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class ScreenTitleManager {
   public static final ScreenTitleManager INSTANCE = new ScreenTitleManager();
   public static final Map TITLES_BY_POSITION;

   public final void showTitle(Object obj, String str, ScreenTitleManager.TitlePosition titlePosition, Integer intVal, float floatVal, int idx, boolean flag, Function0 action) {
      if (!(Math.abs(floatVal) <= Float.MAX_VALUE) || !(floatVal > 0.0F)) {
         String text2 = "Title size must be finite and positive";
         throw new IllegalArgumentException(text2.toString());
      } else if (intVal != null && intVal <= 0) {
         this.removeTitle(obj);
      } else {
         LinkedHashMap value = (LinkedHashMap)MapsKt.getValue(TITLES_BY_POSITION, titlePosition);
         ScreenTitleManager.Title title = (ScreenTitleManager.Title)value.get(obj);
         int index = title != null ? title.getSoundTicks() : 0;
         Map map = TITLES_BY_POSITION;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            ScreenTitleManager.TitlePosition key = (ScreenTitleManager.TitlePosition)entry.getKey();
            LinkedHashMap value2 = (LinkedHashMap)entry.getValue();
            if (key != titlePosition) {
               value2.remove(obj);
            }
         }

         value.put(obj, new ScreenTitleManager.Title(str, intVal, floatVal * (float)2, idx, flag, action, index));
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.clearAllTitles();
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onRender2DEvent(Render2DEvent render2DEvent) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         for (Entry entry : ((Iterable<java.util.Map.Entry>)(TITLES_BY_POSITION.entrySet()))) {
            ScreenTitleManager.TitlePosition key = (ScreenTitleManager.TitlePosition)entry.getKey();
            LinkedHashMap value = (LinkedHashMap)entry.getValue();
            Iterable iterable = CollectionsKt.toList(value.values());
            Collection list = new ArrayList();

            for (Object item : iterable) {
               ScreenTitleManager.Title title;
               String str;
               label124: {
                  title = (ScreenTitleManager.Title)item;
                  Function0 dynamicText = title.getDynamicText();
                  if (dynamicText != null) {
                     str = (String)dynamicText.invoke();
                     if (str != null) {
                        break label124;
                     }
                  }

                  str = title.getText();
               }

               String text2 = str;
               Pair pair = text2.length() == 0 ? null : TuplesKt.to(title, StringsKt.lines(text2));
               if (pair != null) {
                  Pair pair2 = pair;
                  list.add(pair2);
               }
            }

            List list2 = (List)list;
            Iterable iterable2 = list2;
            double value2 = 0.0;

            for (Object item2 : iterable2) {
               Pair pair3 = (Pair)item2;
               ScreenTitleManager.Title title2 = (ScreenTitleManager.Title)pair3.component1();
               List list3 = (List)pair3.component2();
               double value3 = (double)INSTANCE.measureBlockHeight(list3.size(), title2.getSize());
               value2 += value3;
            }

            float amount = (float)value2 + (float)RangesKt.coerceAtLeast(list2.size() - 1, 0) * 5.0F;
            float amount2 = (float)render2DEvent.getScreenHeight() / 2.0F + (key == ScreenTitleManager.TitlePosition.ABOVE ? -15.0F - amount : 15.0F);

            for (Pair pair4 : ((Iterable<kotlin.Pair>)(list2))) {
               ScreenTitleManager.Title title3 = (ScreenTitleManager.Title)pair4.component1();
               List list4 = (List)pair4.component2();
               Matrix3x2fStack matrix3x2fStack = render2DEvent.getDrawContext().pose();
               matrix3x2fStack.pushMatrix();

               try {
                  matrix3x2fStack.translate((float)render2DEvent.getScreenWidth() / 2.0F, amount2);
                  matrix3x2fStack.scale(title3.getSize(), title3.getSize());
                  Iterable iterable3 = list4;
                  int idx = 0;

                  for (Object item3 : iterable3) {
                     int index = idx++;
                     if (index < 0) {
                        CollectionsKt.throwIndexOverflow();
                     }

                     String text3 = (String)item3;
                     render2DEvent.getDrawContext()
                        .centeredText(
                           MinecraftAccessor.getInstance().font,
                           text3,
                           0,
                           index * (MinecraftAccessor.getInstance().font.lineHeight + 2),
                           title3.getColor()
                        );
                  }
               } finally {
                  matrix3x2fStack.popMatrix();
               }

               amount2 += this.measureBlockHeight(list4.size(), title3.getSize()) + 5.0F;
            }
         }
      }
   }

   private float measureBlockHeight(int idx, float floatVal) {
      return (float)(idx * MinecraftAccessor.getInstance().font.lineHeight + (idx - 1) * 2) * floatVal;
   }

   @Subscribe
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         boolean flag = false;

         for (LinkedHashMap map : ((Iterable<java.util.LinkedHashMap>)(TITLES_BY_POSITION.values()))) {
            Iterator it = map.values().iterator();

            while (it.hasNext()) {
               ScreenTitleManager.Title title = (ScreenTitleManager.Title)it.next();
               Integer ticks = title.getTicks();
               if (ticks != null && ticks <= 1) {
                  it.remove();
               } else {
                  if (title.isSound()) {
                     int soundTicks = title.getSoundTicks();
                     title.setSoundTicks(soundTicks + 1);
                     if (soundTicks % 2 == 0) {
                        flag = true;
                     }
                  }

                  if (ticks != null) {
                     title.setTicks(ticks - 1);
                  }
               }
            }
         }

         if (flag) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            }
         }
      } else {
         this.clearAllTitles();
      }
   }

   public final void removeTitle(Object obj) {
      Iterable values = TITLES_BY_POSITION.values();

      for (Object item : values) {
         LinkedHashMap map = (LinkedHashMap)item;
         map.remove(obj);
      }
   }

   public static void showTitleDefault(
      ScreenTitleManager screenTitleManager,
      Object obj,
      String str,
      ScreenTitleManager.TitlePosition titlePosition,
      Integer intVal,
      float floatVal,
      int idx,
      boolean flag,
      Function0 action,
      int index,
      Object obj2
   ) {
      if ((index & 8) != 0) {
         intVal = null;
      }

      if ((index & 16) != 0) {
         floatVal = 1.0F;
      }

      if ((index & 32) != 0) {
         idx = Color.RED.getRGB();
      }

      if ((index & 64) != 0) {
         flag = false;
      }

      if ((index & 128) != 0) {
         action = null;
      }

      screenTitleManager.showTitle(obj, str, titlePosition, intVal, floatVal, idx, flag, action);
   }

   static {
      Iterable entries = ScreenTitleManager.TitlePosition.getEntries();
      LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16));
      Map map2 = map;

      for (Object item : entries) {
         ScreenTitleManager.TitlePosition titlePosition = (ScreenTitleManager.TitlePosition)item;
         LinkedHashMap map3 = new LinkedHashMap();
         map2.put(item, map3);
      }

      TITLES_BY_POSITION = map2;
   }

   public final void clearAllTitles() {
      Iterable values = TITLES_BY_POSITION.values();

      for (Object item : values) {
         LinkedHashMap map = (LinkedHashMap)item;
         map.clear();
      }
   }

   public static final class Title {
      public final String text;
      public Integer ticks;
      public final float size;
      public final int color;
      public final boolean sound;
      public final Function0 dynamicText;
      public int soundTicks;

      public Title(String text2, Integer ticks2, float size2, int color2, boolean sound2, Function0 dynamicText2, int soundTicks2) {
         this.text = text2;
         this.ticks = ticks2;
         this.size = size2;
         this.color = color2;
         this.sound = sound2;
         this.dynamicText = dynamicText2;
         this.soundTicks = soundTicks2;
      }

      public final String getText() {
         return this.text;
      }

      public final Integer getTicks() {
         return this.ticks;
      }

      public final void setTicks(Integer ticks2) {
         this.ticks = ticks2;
      }

      public final float getSize() {
         return this.size;
      }

      public final int getColor() {
         return this.color;
      }

      public final boolean isSound() {
         return this.sound;
      }

      public final Function0 getDynamicText() {
         return this.dynamicText;
      }

      public final int getSoundTicks() {
         return this.soundTicks;
      }

      public final void setSoundTicks(int soundTicks2) {
         this.soundTicks = soundTicks2;
      }

      @Override
      public String toString() {
         int soundTicks2 = this.soundTicks;
         Function0 dynamicText2 = this.dynamicText;
         boolean sound2 = this.sound;
         int color2 = this.color;
         float size2 = this.size;
         Integer ticks2 = this.ticks;
         String text2 = this.text;
         return "Title(text="
            + text2
            + ", ticks="
            + ticks2
            + ", size="
            + size2
            + ", color="
            + color2
            + ", sound="
            + sound2
            + ", dynamicText="
            + dynamicText2
            + ", soundTicks="
            + soundTicks2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.text.hashCode();
         idx = idx * 31 + (this.ticks == null ? 0 : this.ticks.hashCode());
         idx = idx * 31 + Float.hashCode(this.size);
         idx = idx * 31 + Integer.hashCode(this.color);
         idx = idx * 31 + Boolean.hashCode(this.sound);
         idx = idx * 31 + (this.dynamicText == null ? 0 : this.dynamicText.hashCode());
         return idx * 31 + Integer.hashCode(this.soundTicks);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ScreenTitleManager.Title)) {
            return false;
         } else {
            ScreenTitleManager.Title title = (ScreenTitleManager.Title)other;
            if (!Objects.equals(this.text, title.text)) {
               return false;
            } else if (!Objects.equals(this.ticks, title.ticks)) {
               return false;
            } else if (Float.compare(this.size, title.size) != 0) {
               return false;
            } else if (this.color != title.color) {
               return false;
            } else if (this.sound != title.sound) {
               return false;
            } else {
               return (Objects.equals(this.dynamicText, title.dynamicText)) && (this.soundTicks == title.soundTicks);
            }
         }
      }
   }

   public static enum TitlePosition {
      ABOVE,
      BELOW;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }
}
