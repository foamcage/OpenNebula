package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class ForagingStatsFetcher {

    public static final ForagingStatsFetcher INSTANCE;

    public static final Regex PATTERN;

    public static final Regex PATTERN_PRIMARY;

    public static boolean enabled;

    public static final CooldownTimer context;

    public static ForagingStatsFetcher.NoneOption noneOption;

    public static Runnable task;

    public static boolean enabledPrimary;

    public static double distance;

    public static int count;

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String text = receive.getMessage().getString();
        MatchResult match = KotlinStringUtils.regexFind(PATTERN_PRIMARY, text);
        if (match != null && noneOption != ForagingStatsFetcher.NoneOption.None) {
            NebulaChatLogger.logText("Unknown command, disabling Foraging Sweep Fetcher");
            noneOption = ForagingStatsFetcher.NoneOption.None;
            if (task != null) {
                task.run();
            }
            task = null;
            enabled = false;
            new ForagingStatsFetcher.ForagingStatsUpdatedEvent.CountHolder().postEvent();
        }
    }

    public static void setCount(int idx) {
        count = idx;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (noneOption != ForagingStatsFetcher.NoneOption.None && context.hasElapsed(true)) {
            switch(noneOption) {
                case None:
                    return;
                case OpenStats:
                    if (!Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Stats & Equipment")) {
                        NebulaChatLogger.valueWithDefaults("/stats", false, 2, null);
                        return;
                    }
                    noneOption = ForagingStatsFetcher.NoneOption.ScanStats;
                    break;
                case ScanStats:
                    if (!enabledPrimary) {
                        return;
                    }
                    noneOption = ForagingStatsFetcher.NoneOption.None;
                    NebulaChatLogger.logText("Checked Foraging Sweep.");
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    if (task != null) {
                        task.run();
                    }
                    task = null;
                    enabled = true;
                    new ForagingStatsFetcher.ForagingStatsUpdatedEvent.CountHolderPrimary().postEvent();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        Double value = null;
        Double value2 = null;
        enabledPrimary = true;
        String text = inventoryOpened.getInventory().getText();
        if (Objects.equals(text, "Stats & Equipment")) {
            ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
            String[] strs = new String[] { "Foraging Stats" };
            Pair pair = SkyBlockMenuHelper.INSTANCE.resolvePair(inventory, strs);
            if (pair == null) {
                return;
            }
            ItemStack stack = (ItemStack) pair.component2();
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list.add(NebulaRuntime.parseTextSecondary(str));
            }
            List list2 = (List) list;
            Iterator it = list2.iterator();
            value = null;
            while (it.hasNext()) {
                label46: {
                    String text2 = (String) it.next();
                    MatchResult match = KotlinStringUtils.regexFind(PATTERN, text2);
                    if (match != null) {
                        List groups = match.getGroupValues();
                        if (groups != null) {
                            String text3 = (String) groups.get(1);
                            if (text3 != null) {
                                String text4 = text3.replace(",", "");
                                if (text4 != null) {
                                    value2 = StringsKt.toDoubleOrNull(text4);
                                    break label46;
                                }
                            }
                        }
                    }
                    value2 = null;
                }
                Double value3 = value2;
                if (value3 != null) {
                    value = value3;
                    break;
                }
            }
            if (value == null) {
                NebulaChatLogger.processText("Couldn't read Sweep from your stats, the foraging macro won't know which logs a hit sweeps.");
                return;
            }
            distance = value;
            NebulaChatLogger.logText("Foraging Sweep: " + distance);
            enabled = true;
        }
    }

    public static int getCount() {
        return 125;
    }

    public final double getDistance() {
        return distance;
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (send.getPacket() instanceof ServerboundSetCarriedItemPacket) {
            context.reset();
        }
    }

    static {
        if (getCountAlt() != 0) {
            setCount(98);
        }
        INSTANCE = new ForagingStatsFetcher();
        PATTERN = new Regex("Sweep\\s+([\\d,]+(?:\\.\\d+)?)");
        PATTERN_PRIMARY = new Regex("(^Unknown or incomplete command\\.)|^Unknown command. Type \"/help\" for help.");
        context = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
        noneOption = ForagingStatsFetcher.NoneOption.None;
    }

    public final void applyTask(Runnable task2) {
        if (enabled) {
            if (task2 != null) {
                task2.run();
            }
        } else if (noneOption != ForagingStatsFetcher.NoneOption.None) {
            task = task2;
        } else {
            task = task2;
            context.reset();
            noneOption = ForagingStatsFetcher.NoneOption.OpenStats;
            enabledPrimary = false;
            new ForagingStatsFetcher.ForagingStatsUpdatedEvent.CountHolderSecondary().postEvent();
        }
    }

    public static int getCountAlt() {
        return count;
    }

    

    public static enum NoneOption {

        None, OpenStats, ScanStats;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

   public abstract static class ForagingStatsUpdatedEvent extends ClientEvent {
      @JvmField
      public static final int COUNT = ClientEvent.COUNT;

      public static final class CountHolder extends ForagingStatsFetcher.ForagingStatsUpdatedEvent {
         @JvmField
         public static final int COUNT = ClientEvent.COUNT;
      }

      public static final class CountHolderPrimary extends ForagingStatsFetcher.ForagingStatsUpdatedEvent {
         @JvmField
         public static final int COUNT = ClientEvent.COUNT;
      }

      public static final class CountHolderSecondary extends ForagingStatsFetcher.ForagingStatsUpdatedEvent {
         @JvmField
         public static final int COUNT = ClientEvent.COUNT;
      }
   }
}
