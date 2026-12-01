package zip.nebula.client.command;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CommandKeybindManager {
   public static final CommandKeybindManager INSTANCE = new CommandKeybindManager();
   public static final File CONFIG_FILE = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "command_keybinds.json");
   public static final List keybinds = new ArrayList();
   public static final Set heldIndices = new LinkedHashSet();

   public static void addKeybindDefault(CommandKeybindManager commandKeybindManager, CommandKeybind commandKeybind, int idx, Object obj) {
      if ((idx & 1) != 0) {
         commandKeybind = new CommandKeybind(null, 0, null, null, 0, 31, null);
      }

      commandKeybindManager.addKeybind(commandKeybind);
   }

   public final void removeKeybindAt(int idx) {
      if ((0 <= idx) && (idx < keybinds.size())) {
         keybinds.remove(idx);
         heldIndices.clear();
         this.saveToDisk();
      }
   }

   public final List getKeybinds() {
      return keybinds;
   }

   private void loadFromDisk() {
      if (CONFIG_FILE.exists()) {

         Object obj;
         try {
            obj = this;
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(CONFIG_FILE, null, 1);
            json.getSerializersModule();
            List list = (List)json.decodeFromString(new ArrayListSerializer(CommandKeybind.COMPANION.createSerializer()), str);
            keybinds.clear();
            obj = KotlinResultUtils.of(keybinds.addAll(list));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load command keybinds", (Throwable)obj);
         }
      }
   }

   static {
      INSTANCE.loadFromDisk();
      ShutdownHookManager.INSTANCE.registerCloseHook(new CommandKeybindManager.SaveShutdownHook(null));
   }

   public final void saveToDisk() {

      Object obj;
      try {
         obj = this;
         CONFIG_FILE.getParentFile().mkdirs();
         File file = CONFIG_FILE;
         Json json = NebulaRuntime.getJSON();
         List list = keybinds;
         json.getSerializersModule();
         KotlinStdlib.writeText(file, json.encodeToString(new ArrayListSerializer(CommandKeybind.COMPANION.createSerializer()), list), null, 2);
         obj = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
      if (ex != null) {
         obj = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to save command keybinds", (Throwable)obj);
      }
   }

   public final void addKeybind(CommandKeybind commandKeybind) {
      keybinds.add(commandKeybind);
      this.saveToDisk();
   }

   public final void updateKeybindAt(int idx, CommandKeybind commandKeybind) {
      if ((0 <= idx) && (idx < keybinds.size())) {
         keybinds.set(idx, commandKeybind);
         heldIndices.remove(idx);
         this.saveToDisk();
      }
   }

   @Subscribe
   public final void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
      if (!MacroLifecycleManager.INSTANCE.hasState()) {
         boolean flag = rawKeyEvent.getAction() == 1;
         boolean matched = rawKeyEvent.getAction() == 0;
         if (flag || matched) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            boolean matched2 = screen != null;
            if (!(screen instanceof ChatScreen) && !((screen != null ? screen.getFocused() : null) instanceof EditBox)) {
               Iterable iterable = keybinds;
               int idx = 0;

               for (Object item : iterable) {
                  int index = idx++;
                  if (index < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }

                  CommandKeybind commandKeybind = (CommandKeybind)item;
                  if (Objects.equals(rawKeyEvent.getKey(), commandKeybind.getEntry().getKey())) {
                     if (matched) {
                        heldIndices.remove(index);
                     } else {
                        boolean matched3 = switch (commandKeybind.getMode()) {
                           case OUTSIDE_GUI -> !matched2;
                           case INSIDE_GUI -> matched2;
                           case EVERYWHERE -> true;
                           default -> throw new NoWhenBranchMatchedException();
                        };
                        if (matched3
                           && !heldIndices.contains(index)
                           && Keybind.invokeWithDefaults(commandKeybind.getEntry(), rawKeyEvent.getKey(), 0, 2, null)) {
                           heldIndices.add(index);
                           if (commandKeybind.getCommand().length() > 0) {
                              NebulaChatLogger.valueWithDefaults(commandKeybind.getText(), false, 2, null);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   

   public static final class SaveShutdownHook extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               CommandKeybindManager.INSTANCE.saveToDisk();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object runSaveHook(Continuation continuation) {
         return ((CommandKeybindManager.SaveShutdownHook)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.runSaveHook((Continuation)obj);
      }

      public SaveShutdownHook(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new CommandKeybindManager.SaveShutdownHook(continuation);
      }
   }
}
