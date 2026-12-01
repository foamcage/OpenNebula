package zip.nebula.client.ui.compose.bridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.platform.ClipEntry;
import androidx.compose.ui.platform.Clipboard;
import androidx.compose.ui.platform.ClipboardManager;
import androidx.compose.ui.platform.PlatformClipboard_desktopKt;
import androidx.compose.ui.scene.ComposeSceneContext;
import androidx.compose.ui.scene.ComposeSceneLayer;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.LayoutDirection;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import androidx.compose.foundation.ContextMenuProvider_desktopKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.platform.FrameRecomposer;
import androidx.compose.ui.platform.PlatformContext;
import androidx.compose.ui.platform.UriHandler;
import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeRenderDispatcher;
import zip.nebula.client.ui.compose.runtime.NebulaContextMenuRepresentation;
public final class ComposeSceneManager {
   public static final ConcurrentHashMap SCENE_STATES = new ConcurrentHashMap();
   public static final ConcurrentHashMap THREAD_DISPATCHERS = new ConcurrentHashMap();
   public static final NebulaClipboard CLIPBOARD_BRIDGE = new NebulaClipboard(((kotlin.jvm.functions.Function0) ComposeSceneManager::readClipboard), ((kotlin.jvm.functions.Function1) str -> ComposeSceneManager.writeClipboard((java.lang.String) str)));
   public static final UriHandler URI_HANDLER = new UriHandler() {
      @Override
      public void openUri(String str) {
         Util.getPlatform().openUri(str);
      }
   };

   public static ComposeScene createSceneWithDefaults(PlatformContext platformContext, int idx, Object obj) {
      if ((idx & 1) != 0) {
         platformContext = new NebulaComposeSceneContext().getPlatformContext();
      }

      return createScene(platformContext);
   }

   public static final void setSceneContent(ComposeScene composeScene, Function2 block) {
      ComposeUiReflectBridge.ComposeScene_setContent$default(
         composeScene, null, ComposableLambdaKt.composableLambdaInstance(1117007740, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ComposeSceneManager.provideCompositionLocals(block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 1, null
      );
   }

   public static final String readClipboard() {
      return MinecraftAccessor.getInstance().keyboardHandler.getClipboard();
   }

   public static final void renderScene(ComposeScene composeScene, Canvas canvas, long longVal) {
      stepSceneFrame(composeScene, longVal);
      composeScene.draw(canvas);
   }

   public static final void applyPointerCursor(GuiGraphicsExtractor graphics, ComposeScene composeScene) {
      PointerIcon pointerIcon;
      label27: {
         ComposeSceneManager.SceneRuntime sceneRuntime = (ComposeSceneManager.SceneRuntime)SCENE_STATES.get(composeScene);
         if (sceneRuntime != null) {
            NebulaPlatformContext platform = sceneRuntime.getPlatform();
            if (platform != null) {
               pointerIcon = platform.getPointerIcon();
               break label27;
            }
         }

         pointerIcon = null;
      }

      PointerIcon pointerIcon2 = pointerIcon;
      CursorType cursorType;
      if (Objects.equals(pointerIcon2, PointerIcon.Companion.getHand())) {
         cursorType = CursorTypes.POINTING_HAND;
      } else if (Objects.equals(pointerIcon2, PointerIcon.Companion.getText())) {
         cursorType = CursorTypes.IBEAM;
      } else if (Objects.equals(pointerIcon2, PointerIcon.Companion.getCrosshair())) {
         cursorType = CursorTypes.CROSSHAIR;
      } else {
         if (!Objects.equals(pointerIcon2, NebulaPointerIcon.INSTANCE)) {
            return;
         }

         cursorType = CursorTypes.RESIZE_EW;
      }

      CursorType cursorType2 = cursorType;
      graphics.requestCursor(cursorType2);
   }

   public static final void disposeAllScenes() {
      Iterable iterable = CollectionsKt.toList(SCENE_STATES.keySet());

      for (Object item : iterable) {
         ComposeScene composeScene = (ComposeScene)item;
         closeScene(composeScene);
      }

      iterable = THREAD_DISPATCHERS.values();

      for (Object item2 : iterable) {
         ComposeRenderDispatcher composeRenderDispatcher = (ComposeRenderDispatcher)item2;
         composeRenderDispatcher.drainPendingTasks();
      }

      THREAD_DISPATCHERS.clear();
   }

   public static final void stepSceneFrame(ComposeScene composeScene, long longVal) {
      ComposeSceneManager.SceneRuntime sceneRuntime = (ComposeSceneManager.SceneRuntime)SCENE_STATES.get(composeScene);
      if (sceneRuntime != null) {
         ComposeSceneManager.SceneRuntime sceneRuntime2 = sceneRuntime;
         sceneRuntime2.getDispatcher().drainPendingTasks();
         sceneRuntime2.getRecomposer().performFrame(longVal);
      }

      composeScene.measureAndLayout();
   }

   public static final ComposeScene createScene(PlatformContext platformContext) {
      Thread thread2 = Thread.currentThread();
      final kotlin.jvm.functions.Function1 captured1 = thread -> ComposeSceneManager.createThreadDispatcher((java.lang.Thread) thread);
      ComposeRenderDispatcher composeRenderDispatcher = (ComposeRenderDispatcher)THREAD_DISPATCHERS.computeIfAbsent(thread2, ((java.util.function.Function) arg -> ComposeSceneManager.invokeDispatcherFactory(captured1, arg)));
      FrameRecomposer frameRecomposer = KotlinReflectBridge.newSynthetic(FrameRecomposer.class, "(Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function0;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", composeRenderDispatcher, null, 2, null);
      ComposeScene composeScene = ComposeUiReflectBridge.CanvasLayersComposeScene_skikoKt_CanvasLayersComposeScene_QZifGB8$default(
         frameRecomposer, null, null, null, platformContext, null, null, 110, null
      );
      SCENE_STATES.put(composeScene, new ComposeSceneManager.SceneRuntime(composeRenderDispatcher, frameRecomposer, platformContext instanceof NebulaPlatformContext ? (NebulaPlatformContext)platformContext : null));
      return composeScene;
   }

   public static final void closeScene(ComposeScene composeScene) {
      ComposeSceneManager.SceneRuntime sceneRuntime = (ComposeSceneManager.SceneRuntime)SCENE_STATES.remove(composeScene);
      if (sceneRuntime != null) {
         ComposeSceneManager.SceneRuntime sceneRuntime2 = sceneRuntime;

         try {
            composeScene.close();
         } finally {
            sceneRuntime2.getRecomposer().close();
         }
      }
   }

   public static final Unit writeClipboard(String str) {
      MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
      return Unit.INSTANCE;
   }

   public static final NebulaClipboard getCLIPBOARD_BRIDGE() {
      return CLIPBOARD_BRIDGE;
   }

   public static final UriHandler getURI_HANDLER() {
      return URI_HANDLER;
   }

   public static final ConcurrentHashMap getTHREAD_DISPATCHERS() {
      return THREAD_DISPATCHERS;
   }

   public static final Unit provideCompositionLocals(Function2 block, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         ProvidedValue[] providedValues = new ProvidedValue[]{
            CompositionLocalsKt.getLocalClipboard().provides(CLIPBOARD_BRIDGE),
            CompositionLocalsKt.getLocalClipboardManager().provides(CLIPBOARD_BRIDGE),
            CompositionLocalsKt.getLocalUriHandler().provides(URI_HANDLER),
            ContextMenuProvider_desktopKt.getLocalContextMenuRepresentation().provides(NebulaContextMenuRepresentation.INSTANCE)
         };
         CompositionLocalKt.CompositionLocalProvider(providedValues, block, composer, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final ComposeRenderDispatcher createThreadDispatcher(Thread thread) {
      return new ComposeRenderDispatcher(thread);
   }

   public static final ComposeRenderDispatcher invokeDispatcherFactory(Function1 callback, Object obj) {
      return (ComposeRenderDispatcher)callback.invoke(obj);
   }

   public final static class SceneRuntime {
      public final ComposeRenderDispatcher dispatcher;
      public final FrameRecomposer recomposer;
      public final NebulaPlatformContext platform;

      public final NebulaPlatformContext getPlatform() {
         return this.platform;
      }

      public final FrameRecomposer getRecomposer() {
         return this.recomposer;
      }

      public SceneRuntime(ComposeRenderDispatcher dispatcher2, FrameRecomposer recomposer2, NebulaPlatformContext platform2) {
         this.dispatcher = dispatcher2;
         this.recomposer = recomposer2;
         this.platform = platform2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ComposeSceneManager.SceneRuntime)) {
            return false;
         } else {
            ComposeSceneManager.SceneRuntime sceneRuntime = (ComposeSceneManager.SceneRuntime)other;
            if (!Objects.equals(this.dispatcher, sceneRuntime.dispatcher)) {
               return false;
            } else {
               return (Objects.equals(this.recomposer, sceneRuntime.recomposer)) && (Objects.equals(this.platform, sceneRuntime.platform));
            }
         }
      }

      @Override
      public String toString() {
         NebulaPlatformContext platform2 = this.platform;
         FrameRecomposer recomposer2 = this.recomposer;
         ComposeRenderDispatcher dispatcher2 = this.dispatcher;
         return "SceneRuntime(dispatcher=" + dispatcher2 + ", recomposer=" + recomposer2 + ", platform=" + platform2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.dispatcher.hashCode();
         idx = idx * 31 + this.recomposer.hashCode();
         return idx * 31 + (this.platform == null ? 0 : this.platform.hashCode());
      }

      public final ComposeRenderDispatcher getDispatcher() {
         return this.dispatcher;
      }
   }

    public static final class NebulaClipboard implements Clipboard, ClipboardManager {
       public final Function0 actionCallback;
       public final Function1 handlerCallback;
       public final java.awt.datatransfer.Clipboard clipboard;

       @Override
       public Object getClipEntry(Continuation continuation) {
          return this.getClip();
       }

       @Override
       public Object getNativeClipboard() {
          return this.getClipboard();
       }

       @Override
       public Object setClipEntry(ClipEntry clipEntry, Continuation continuation) {
          this.setClip(clipEntry);
          return Unit.INSTANCE;
       }

       public static final Function0 resolveActionCallback(NebulaClipboard nebulaClipboard) {
          return nebulaClipboard.actionCallback;
       }


       public NebulaClipboard(Function0 actionCallback2, Function1 handlerCallback2) {
          this.actionCallback = actionCallback2;
          this.handlerCallback = handlerCallback2;
          this.clipboard = new NebulaClipboard.MinecraftClipboardAdapter(this);
       }

       @Override
       public void setText(AnnotatedString annotatedString) {
          this.handlerCallback.invoke(annotatedString.getText());
       }

       @Override
       public AnnotatedString getText() {
          Object obj = this.actionCallback.invoke();
          String str = (String)obj;
          String text = (String)(str.length() > 0 ? obj : null);
          AnnotatedString annotatedString;
          if (text != null) {
             str = text;
             annotatedString = KotlinReflectBridge.newSynthetic(AnnotatedString.class, "(Ljava/lang/String;Ljava/util/List;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", str, null, 2, null);
          } else {
             annotatedString = null;
          }

          return annotatedString;
       }

       public static final Function1 resolveHandlerCallback(NebulaClipboard nebulaClipboard) {
          return nebulaClipboard.handlerCallback;
       }

       @Override
       public void setClip(ClipEntry clipEntry) {
          if (clipEntry == null) {
             this.handlerCallback.invoke("");
          } else {
             Transferable asAwtTransferable = PlatformClipboard_desktopKt.getAsAwtTransferable(clipEntry);
             if (asAwtTransferable != null) {
                Transferable transferable = asAwtTransferable;
                this.getClipboard().setContents(transferable, null);
             }
          }
       }

       @Override
       public ClipEntry getClip() {
          Transferable contents = this.getClipboard().getContents(null);
          ClipEntry clipEntry;
          if (contents != null) {
             Transferable transferable = contents;
             clipEntry = new ClipEntry(transferable);
          } else {
             clipEntry = null;
          }

          return clipEntry;
       }

       public java.awt.datatransfer.Clipboard getClipboard() {
          return this.clipboard;
       }

       public static final class MinecraftClipboardAdapter extends java.awt.datatransfer.Clipboard {
          public final NebulaClipboard this$0;

          @Override
          public void setContents(Transferable transferable, ClipboardOwner clipboardOwner) {
          try {
             if (transferable == null) {
                NebulaClipboard.resolveHandlerCallback(this.this$0).invoke("");
             } else if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                NebulaClipboard.resolveHandlerCallback(this.this$0).invoke((String)transferable.getTransferData(DataFlavor.stringFlavor));
             }

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

          @Override
          public DataFlavor[] getAvailableDataFlavors() {
             Transferable contents2 = this.getContents(null);
             if (contents2 != null) {
                DataFlavor[] transferDataFlavors = contents2.getTransferDataFlavors();
                if (transferDataFlavors != null) {
                   return transferDataFlavors;
                }
             }

             return new DataFlavor[0];
          }

          @Override
          public boolean isDataFlavorAvailable(DataFlavor dataFlavor) {
             Transferable contents2 = this.getContents(null);
             return (contents2 != null) && (contents2.isDataFlavorSupported(dataFlavor));
          }

          public MinecraftClipboardAdapter(NebulaClipboard this0) {
             super("Minecraft");
             this.this$0 = this0;
          }

          @Override
          public Object getData(DataFlavor dataFlavor) {
          try {
             Transferable contents2 = this.getContents(null);
             if (contents2 != null) {
                Object transferData = contents2.getTransferData(dataFlavor);
                if (transferData != null) {
                   return transferData;
                }
             }

             throw new UnsupportedFlavorException(dataFlavor);

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

          @Override
          public Transferable getContents(Object obj) {
             Object item = NebulaClipboard.resolveActionCallback(this.this$0).invoke();
             String str = (String)item;
             String text = (String)(str.length() > 0 ? item : null);
             StringSelection stringSelection;
             if (text != null) {
                str = text;
                stringSelection = new StringSelection(str);
             } else {
                stringSelection = null;
             }

             return stringSelection;
          }
       }
    }

    public static final class NebulaComposeSceneContext implements ComposeSceneContext {
       public final PlatformContext platformContext = new NebulaPlatformContext();

       @Override
       public PlatformContext getPlatformContext() {
          return this.platformContext;
       }

    }

    public static final class NebulaPointerIcon implements PointerIcon {
       public static final NebulaPointerIcon INSTANCE = new NebulaPointerIcon();
    }
}
