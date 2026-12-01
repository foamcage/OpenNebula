package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.MutableState;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.BossBarUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonSectionCompletionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DungeonBossPhaseTracker {
   public static final DungeonBossPhaseTracker INSTANCE;
   public static boolean active;
   public static final MutableState uiState;
   public static String text;
   public static final MutableState secondaryUiState;
   public static boolean secondaryActive;
   public static Instant instant;
   public static Long timestamp;
   public static boolean altActive;
   public static final HashMap lookupMap;
   public static final MutableState altUiState;
   public static final MutableState fallbackUiState;
   public static final Regex PATTERN;
   public static final Set entries;
   public static boolean fallbackActive;
   public static Long secondaryTimestamp;

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      Object obj = null;
      if (active) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("[BOSS]")
            && str.contains(":")) {
            String text2 = StringsKt.trim(
                  KotlinStringUtils.substringBefore(KotlinStdlib.substringAfter(str, "[BOSS] ", null, 2), ":")
               )
               .toString();
            if (!secondaryActive && !Objects.equals(text2, "The Watcher") && text != null && this.matchesText(text, text2)) {
               secondaryActive = true;
               instant = System.INSTANCE.now();
               timestamp = ServerTickTracker.INSTANCE.getTotalServerTicks();
               Integer secondaryUi = this.getSecondaryUi();
               byte sizeDp = 7;
               if (secondaryUi != null && secondaryUi == sizeDp) {
                  this.setAltUi(1);
               }
            }

            if (Objects.equals(text2, "Sadan")) {
               if (str.contains("So you made it all the way here")) {
                  altActive = true;
               } else if (str.contains("ENOUGH!")
                  || str.contains("It was inevitable.")) {
                  altActive = false;
                  lookupMap.clear();
               }
            }
         }

         Integer secondaryUi2 = this.getSecondaryUi();
         byte sizeDp2 = 7;
         if (secondaryUi2 != null && secondaryUi2 == sizeDp2 && str.startsWith("[BOSS] ")) {
            label159: {
               obj = this.getAltUi();
               if (str.endsWith("Pathetic Maxor, just like expected.")) {
                  secondaryUi2 = this.getAltUi();
                  byte sizeDp3 = 1;
                  if (secondaryUi2 != null && secondaryUi2 == sizeDp3) {
                     this.setAltUi(2);
                     break label159;
                  }
               }

               if (str.endsWith("Who dares trespass into my domain?")) {
                  secondaryUi2 = this.getAltUi();
                  byte sizeDp4 = 2;
                  if (secondaryUi2 != null && secondaryUi2 == sizeDp4) {
                     this.setAltUi(3);
                     this.clearState();
                     break label159;
                  }
               }

               label131:
               if (!str.startsWith("[BOSS] Necron: ")
                  || !str.endsWith("You went further than any human before, congratulations.")
                     && !str.endsWith("Finally, I heard so much about you. The Eye likes you very much.")
                  )
                {
                  if (Objects.equals(str, "[BOSS] Necron: ARGH!")) {
                     secondaryUi2 = this.getAltUi();
                     byte sizeDp5 = 4;
                     if (secondaryUi2 != null && secondaryUi2 == sizeDp5) {
                        fallbackActive = true;
                        break label131;
                     }
                  }

                  if (str.endsWith("All this, for nothing...")) {
                     secondaryActive = true;
                     this.setAltUi(Objects.equals(text, "M7") ? 5 : null);
                  }
               } else {
                  secondaryActive = true;
                  this.setAltUi(4);
               }
            }

            if (!Objects.equals(obj, this.getAltUi())) {
               NebulaChatLogger.logText("Dungeons/Phase", obj + " -> " + this.getAltUi() + " source=" + str);
            }
         }

         secondaryUi2 = this.getSecondaryUi();
         sizeDp2 = 7;
         if (secondaryUi2 != null && secondaryUi2 == sizeDp2) {
            secondaryUi2 = this.getAltUi();
            sizeDp2 = 3;
            if (secondaryUi2 != null && secondaryUi2 == sizeDp2) {
               this.updateGateDestroyed(str);
            }
         }
      }
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   public final boolean isActive() {
      return active;
   }

   public final String getText() {
      return text;
   }

   private boolean matchesText(String str, String str2) {
      String text2;
      label97: {
         label96: {
            label95: {
               label94: {
                  label93: {
                     label92: {
                        label91: {
                           label90: {
                              switch (str.hashCode()) {
                                 case 69:
                                    if (str.equals("E")) {
                                       text2 = "The Watcher";
                                       break label97;
                                    }
                                    break;
                                 case 2219:
                                    if (str.equals("F1")) {
                                       break label96;
                                    }
                                    break;
                                 case 2220:
                                    if (str.equals("F2")) {
                                       break label95;
                                    }
                                    break;
                                 case 2221:
                                    if (str.equals("F3")) {
                                       break label94;
                                    }
                                    break;
                                 case 2222:
                                    if (str.equals("F4")) {
                                       break label93;
                                    }
                                    break;
                                 case 2223:
                                    if (str.equals("F5")) {
                                       break label92;
                                    }
                                    break;
                                 case 2224:
                                    if (str.equals("F6")) {
                                       break label91;
                                    }
                                    break;
                                 case 2225:
                                    if (str.equals("F7")) {
                                       break label90;
                                    }
                                    break;
                                 case 2436:
                                    if (str.equals("M1")) {
                                       break label96;
                                    }
                                    break;
                                 case 2437:
                                    if (str.equals("M2")) {
                                       break label95;
                                    }
                                    break;
                                 case 2438:
                                    if (str.equals("M3")) {
                                       break label94;
                                    }
                                    break;
                                 case 2439:
                                    if (str.equals("M4")) {
                                       break label93;
                                    }
                                    break;
                                 case 2440:
                                    if (str.equals("M5")) {
                                       break label92;
                                    }
                                    break;
                                 case 2441:
                                    if (str.equals("M6")) {
                                       break label91;
                                    }
                                    break;
                                 case 2442:
                                    if (str.equals("M7")) {
                                       break label90;
                                    }
                              }

                              text2 = null;
                              break label97;
                           }

                           text2 = "Maxor";
                           break label97;
                        }

                        text2 = "Sadan";
                        break label97;
                     }

                     text2 = "Livid";
                     break label97;
                  }

                  text2 = "Thorn";
                  break label97;
               }

               text2 = "The Professor";
               break label97;
            }

            text2 = "Scarf";
            break label97;
         }

         text2 = "Bonzo";
      }

      if (text2 == null) {
         return false;
      } else {
         String text3 = text2;
         return str2.endsWith(text3);
      }
   }

   public final Integer getSecondaryUi() {
      androidx.compose.runtime.State state = secondaryUiState;
      return (Integer)state.getValue();
   }

   private void updateActive(boolean flag) {
      if (active != flag) {
         active = flag;
         uiState.setValue(flag);
      }
   }


   public static final boolean canHandleInstant(Instant instant2, Entry entry) {
      return ((Instant)entry.getValue()).compareTo(instant2) < 0;
   }

   private void updateActiveAlt(List list) {
      if (active && text == null) {
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            String str = (String)item;
            list2.add(NebulaRuntime.parseTextPrimary(str));
         }

         Iterable iterable2 = (List)list2;
         Iterator it = iterable2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            String text2 = (String)item2;
            if (text2.contains("The Catacombs (")) {
               obj = item2;
               break;
            }
         }

         String text3 = (String)obj;
         if (text3 != null) {
            INSTANCE.setText(
               KotlinStringUtils.substringBefore(KotlinStdlib.substringAfter(text3, "(", null, 2), ")")
            );
         }
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundSoundPacket) {
         ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket)packet : null);
         if (active) {
            Integer secondaryUi = this.getSecondaryUi();
            byte sizeDp = 7;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               Integer altUi = this.getAltUi();
               sizeDp = 4;
               if (altUi != null && altUi == sizeDp && fallbackActive) {
                  if (Objects.equals(clientboundSoundPacket.getSound().value(), SoundEvents.WITHER_HURT) && clientboundSoundPacket.getVolume() == 15.0F && clientboundSoundPacket.getPitch() == 1.0F) {
                     secondaryTimestamp = ServerTickTracker.INSTANCE.getTotalServerTicks();
                     this.updateText("Necron death sound");
                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   private void updateGateDestroyed(String str) {
      if (Objects.equals(str, "The gate has been destroyed!")) {
         this.updateFallbackUi(DungeonBossPhaseTracker.Section.copyWithDefaults(this.getFallbackUi(), 0, 0, 0, false, true, 0, 0, 111, null));
         this.updateBossPhase();
      } else {
         MatchResult match = PATTERN.matchEntire(str);
         if (match != null) {
            MatchResult match2 = match;
            if (entries.add(str)) {
               Destructured destructured = match2.getDestructured();
               String text2 = (String)destructured.getMatch().getGroupValues().get(1);
               String text3 = (String)destructured.getMatch().getGroupValues().get(3);
               String text4 = (String)destructured.getMatch().getGroupValues().get(4);
               String text5 = (String)destructured.getMatch().getGroupValues().get(5);
               this.updateFallbackUi(
                  DungeonBossPhaseTracker.Section.copyWithDefaults(
                     this.getFallbackUi(),
                     0,
                     this.getFallbackUi().getTerminals() + (Objects.equals(text3, "terminal") ? 1 : 0),
                     this.getFallbackUi().getLevers() + (Objects.equals(text3, "lever") ? 1 : 0),
                     this.getFallbackUi().isDevice() || Objects.equals(text3, "device"),
                     false,
                     Integer.parseInt(text4),
                     Integer.parseInt(text5),
                     17,
                     null
                  )
               );
               this.updateBossPhase();
               new DungeonSectionCompletionEvent(text2, text3).postEvent();
            }
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateActive(false);
      this.setText(null);
      this.updateSecondaryUi(null);
      secondaryActive = false;
      instant = Instant.Companion.getDISTANT_PAST();
      timestamp = null;
      altActive = false;
      lookupMap.clear();
      this.setAltUi(null);
      fallbackActive = false;
      secondaryTimestamp = null;
      this.clearState();
   }


   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (!pre.isCancelled() && active && secondaryActive && altActive) {
         Packet packet = pre.getPacket();
         switch ((Object) (packet)) {
            case ClientboundBlockUpdatePacket _ -> {
      this.updateBlockPosSecondary(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> DungeonBossPhaseTracker.updateBlockPos((BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }
      }
   }

   public final Long getSecondaryTimestamp() {
      return secondaryTimestamp;
   }

   @Subscribe(
      priority = 100
   )
   public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      boolean flag = active;
      this.updateActive(SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DUNGEON);
      DungeonBossPhaseTracker dungeonBossPhaseTracker = this;
      List list;
      if (active && !flag) {
         list = TabListStateTracker.INSTANCE.getSecondaryItems();
      } else {
         Iterable items = scoreboardUpdateEvent.getItems();
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

         for (Object item : items) {
            String str = (String)item;
            list2.add(NebulaRuntime.parseTextSecondary(str));
         }

         list = (List)list2;
         dungeonBossPhaseTracker = this;
      }

      dungeonBossPhaseTracker.updateActiveAlt(list);
   }

   public final void setAltUi(Integer intVal) {
      MutableState state = altUiState;
      state.setValue(intVal);
   }

   public static final void updateBlockPos(BlockPos pos, BlockState blockState) {
      INSTANCE.updateBlockPosSecondary(pos, blockState);
   }

   private void updateFallbackUi(DungeonBossPhaseTracker.Section section) {
      MutableState state = fallbackUiState;
      state.setValue(section);
   }

   public final Long getTimestamp() {
      return timestamp;
   }

   static {

      INSTANCE = new DungeonBossPhaseTracker();
      uiState = ComposeStateUtils.mutableStateOf(false);
      secondaryUiState = ComposeStateUtils.mutableStateOf(null);
      instant = Instant.Companion.getDISTANT_PAST();
      lookupMap = new HashMap();
      altUiState = ComposeStateUtils.mutableStateOf(null);
      fallbackUiState = ComposeStateUtils.mutableStateOf(new DungeonBossPhaseTracker.Section(0, 0, 0, false, false, 0, 0, 127, null));
      PATTERN = new Regex("^(\\w{1,16}) (activated|completed) a (terminal|lever|device)! \\((\\d+)/(\\d+)\\)$");
      entries = new LinkedHashSet();
   }

   public final void setText(String str) {
      Object intVal;
      DungeonBossPhaseTracker dungeonBossPhaseTracker;
      label27: {
         text = str;
         dungeonBossPhaseTracker = this;
         if (str != null) {
            String text2 = StringsKt.drop(str, 1);
            if (text2 != null) {
               Object text3 = text2;
               if (((CharSequence) text3).length() == 0) {
                  intVal = (("0"));
                  dungeonBossPhaseTracker = this;
               } else {
                  intVal = ((text3));
               }

               intVal = StringsKt.toIntOrNull((java.lang.String)(intVal));
               break label27;
            }
         }

         intVal = null;
      }

      dungeonBossPhaseTracker.updateSecondaryUi(((Integer) intVal));
   }

   private void updateBossPhase() {
      if (this.getFallbackUi().isGate() && this.getFallbackUi().getDone() >= this.getFallbackUi().getTotal() && this.getFallbackUi().getNumber() < 4) {
         int idx = this.getFallbackUi().getNumber() + 1;
         this.updateFallbackUi(new DungeonBossPhaseTracker.Section(idx, idx == 2 ? 8 : 7));
         entries.clear();
         NebulaChatLogger.logText("Dungeons/Section", idx - 1 + " -> " + idx + "; gate destroyed and objectives complete");
      }
   }

   public final Integer getAltUi() {
      androidx.compose.runtime.State state = altUiState;
      return (Integer)state.getValue();
   }

   public final HashMap getLookupMap() {
      return lookupMap;
   }

   public final Instant getInstant() {
      return instant;
   }

   @Subscribe(
      priority = 100
   )
   public final void onStart(ClientTickEvent.Start start) {
      boolean flag = active;
      this.updateActive(SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DUNGEON);
      if (active && !flag) {
         this.updateActiveAlt(TabListStateTracker.INSTANCE.getSecondaryItems());
      }

      Instant instant2 = System.INSTANCE.now();
      CollectionsKt.removeAll(lookupMap.entrySet(), ((kotlin.jvm.functions.Function1) entry -> DungeonBossPhaseTracker.canHandleInstant(instant2, (java.util.Map.Entry) entry)));
   }

   public final Regex getPATTERN() {
      return PATTERN;
   }

   private void updateSecondaryUi(Integer intVal) {
      MutableState state = secondaryUiState;
      state.setValue(intVal);
   }

   private void updateText(String str) {
      this.setAltUi(Objects.equals(text, "M7") ? 5 : null);
      NebulaChatLogger.logText("Dungeons/Phase", "4 -> " + this.getAltUi() + " source=" + str);
   }

   private void clearState() {
      this.updateFallbackUi(new DungeonBossPhaseTracker.Section(0, 0, 0, false, false, 0, 0, 127, null));
      entries.clear();
   }

   @Subscribe
   public final void onBossBarUpdateEvent(BossBarUpdateEvent bossBarUpdateEvent) {
      if (active) {
         Integer secondaryUi = this.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            secondaryUi = this.getAltUi();
            sizeDp = 4;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               String str = NebulaRuntime.parseTextSecondary(bossBarUpdateEvent.getTitleComponent().getString());
               if (StringsKt.contains(str, "Wither King", true)) {
                  this.updateText("boss bar " + str);
               }

               return;
            }
         }
      }
   }

   public final boolean isAltActive() {
      return altActive;
   }

   public final DungeonBossPhaseTracker.Section getFallbackUi() {
      androidx.compose.runtime.State state = fallbackUiState;
      return (DungeonBossPhaseTracker.Section)state.getValue();
   }

   private void updateBlockPosSecondary(BlockPos pos, BlockState blockState) {
      if (Objects.equals(blockState.getBlock(), Blocks.POTTED_POPPY) && WorldUtils.getLoadedBlockState(pos).isAir()) {
         Map map = lookupMap;
         BlockPos pos2 = pos.immutable();
         Instant instant2 = KotlinStdlib.instantPlus(System.INSTANCE.now(), Objects.equals(text, "F6") ? DurationKt.toDuration(15, DurationUnit.SECONDS) : DurationKt.toDuration(12, DurationUnit.SECONDS));
         map.put(pos2, instant2);
      }
   }

   public static final class Section {
      public final int number;
      public final int terminals;
      public final int levers;
      public final boolean device;
      public final boolean gate;
      public final int done;
      public final int total;

      public static DungeonBossPhaseTracker.Section copyWithDefaults(
         DungeonBossPhaseTracker.Section section, int idx, int index, int offset, boolean flag, boolean flag2, int step, int cursor, int count, Object obj
      ) {
         if ((count & 1) != 0) {
            idx = section.number;
         }

         if ((count & 2) != 0) {
            index = section.terminals;
         }

         if ((count & 4) != 0) {
            offset = section.levers;
         }

         if ((count & 8) != 0) {
            flag = section.device;
         }

         if ((count & 16) != 0) {
            flag2 = section.gate;
         }

         if ((count & 32) != 0) {
            step = section.done;
         }

         if ((count & 64) != 0) {
            cursor = section.total;
         }

         return section.resolveEntry(idx, index, offset, flag, flag2, step, cursor);
      }

      public final DungeonBossPhaseTracker.Section resolveEntry(int idx, int index, int offset, boolean flag, boolean flag2, int step, int cursor) {
         return new DungeonBossPhaseTracker.Section(idx, index, offset, flag, flag2, step, cursor);
      }

      public final boolean isDevice() {
         return this.device;
      }

      public Section() {
         this(0, 0, 0, false, false, 0, 0, 127, null);
      }

      public Section(int number2, int terminals2, int levers2, boolean device2, boolean gate2, int done2, int total2) {
         this.number = number2;
         this.terminals = terminals2;
         this.levers = levers2;
         this.device = device2;
         this.gate = gate2;
         this.done = done2;
         this.total = total2;
      }

      public Section(int idx, int index, int offset, boolean flag, boolean flag2, int step, int cursor, int count, DefaultConstructorMarker defaultMarker) {
         if ((count & 1) != 0) {
            idx = 1;
         }

         if ((count & 2) != 0) {
            index = 0;
         }

         if ((count & 4) != 0) {
            offset = 0;
         }

         if ((count & 8) != 0) {
            flag = false;
         }

         if ((count & 16) != 0) {
            flag2 = false;
         }

         if ((count & 32) != 0) {
            step = 0;
         }

         if ((count & 64) != 0) {
            cursor = 7;
         }

         this(idx, index, offset, flag, flag2, step, cursor);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DungeonBossPhaseTracker.Section)) {
            return false;
         } else {
            DungeonBossPhaseTracker.Section section = (DungeonBossPhaseTracker.Section)other;
            if (this.number != section.number) {
               return false;
            } else if (this.terminals != section.terminals) {
               return false;
            } else if (this.levers != section.levers) {
               return false;
            } else if (this.device != section.device) {
               return false;
            } else if (this.gate != section.gate) {
               return false;
            } else {
               return !(this.done != section.done) && (this.total == section.total);
            }
         }
      }

      @Override
      public String toString() {
         int total2 = this.total;
         int done2 = this.done;
         boolean gate2 = this.gate;
         boolean device2 = this.device;
         int levers2 = this.levers;
         int terminals2 = this.terminals;
         int number2 = this.number;
         return "Section(number="
            + number2
            + ", terminals="
            + terminals2
            + ", levers="
            + levers2
            + ", device="
            + device2
            + ", gate="
            + gate2
            + ", done="
            + done2
            + ", total="
            + total2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.number);
         idx = idx * 31 + Integer.hashCode(this.terminals);
         idx = idx * 31 + Integer.hashCode(this.levers);
         idx = idx * 31 + Boolean.hashCode(this.device);
         idx = idx * 31 + Boolean.hashCode(this.gate);
         idx = idx * 31 + Integer.hashCode(this.done);
         return idx * 31 + Integer.hashCode(this.total);
      }

      public final int getLevers() {
         return this.levers;
      }

      public final boolean isGate() {
         return this.gate;
      }

      public final int getNumber() {
         return this.number;
      }

      public final int getTotal() {
         return this.total;
      }

      public final int getTerminals() {
         return this.terminals;
      }

      public final int getDone() {
         return this.done;
      }
   
      public Section(int idx, int index, int offset) {
         this(0, idx, index, false, false, offset, 0, 89, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Section(int idx, int index) {
         this(idx, 0, 0, false, false, 0, index, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
