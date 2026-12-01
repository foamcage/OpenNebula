package zip.nebula.client.ui.compose.bridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.IntSize;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
public final class ComposeSceneCache {
   public static final ComposeSceneCache INSTANCE = new ComposeSceneCache();
   public static final HashMap entries = new HashMap();

   public final void releaseScene(Object obj) {
      ComposeSceneCache.SceneEntry sceneEntry = (ComposeSceneCache.SceneEntry)entries.remove(obj);
      if (sceneEntry != null) {
         ComposeScene scene = sceneEntry.getScene();
         if (scene != null) {
            ComposeSceneManager.closeScene(scene);
         }
      }
   }

   public static final Unit renderMeasuredWrapper(ComposeSceneCache.SceneEntry sceneEntry, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         Modifier modifier = ComposeUiReflectBridge.SizeKt_wrapContentSize$default(Modifier.Companion, Alignment.Companion.getTopStart(), false, 2, null);
         boolean flag = composer.changedInstance(sceneEntry);
         boolean matched = false;
         Object obj = composer.rememberedValue();
         byte sizeDp = 0;
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            Modifier modifier2 = modifier;
            item = ((kotlin.jvm.functions.Function1) intSize -> ComposeSceneCache.updateMeasuredSize(sceneEntry, (androidx.compose.ui.unit.IntSize) intSize));
            modifier = modifier2;
            Function1 callback = (Function1)item;
            composer.updateRememberedValue(callback);
            item = callback;
         }

         Modifier modifier3 = OnRemeasuredModifierKt.onSizeChanged(modifier, (Function1)item);
         sizeDp = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier3);
         ((Function2)sceneEntry.getContentState().getValue()).invoke(composer, 0);
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public final long getMeasuredSize(Object obj) {
      ComposeSceneCache.SceneEntry sceneEntry = (ComposeSceneCache.SceneEntry)entries.get(obj);
      return sceneEntry != null ? sceneEntry.getMeasuredSize() : ComposeUnits.intSizeZero();
   }

   public static final Unit updateMeasuredSize(ComposeSceneCache.SceneEntry sceneEntry, IntSize intSize) {
      sceneEntry.setMeasuredSize(ComposeUnits.intSizeUnbox(intSize));
      return Unit.INSTANCE;
   }

   public final void evictStaleScenes() {
      long timestamp = ComposeGpuResources.INSTANCE.getTimestamp();
      Iterator it = entries.values().iterator();

      while (it.hasNext()) {
         ComposeSceneCache.SceneEntry sceneEntry = (ComposeSceneCache.SceneEntry)it.next();
         if (!sceneEntry.isPinned() && timestamp - sceneEntry.getLastUsedFrame() > 600L) {
            it.remove();
            ComposeSceneManager.closeScene(sceneEntry.getScene());
         }
      }
   }

   public static ComposeScene getOrCreateSceneDefault(ComposeSceneCache composeSceneCache, Object obj, boolean flag, Function2 block, int idx, Object obj2) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return composeSceneCache.getOrCreateScene(obj, flag, block);
   }

   public final ComposeScene getOrCreateScene(Object obj, boolean flag, Function2 block) {
      Map map = entries;
      Object item = map.get(obj);
      Object item2;
      if (item == null) {
         ComposeSceneCache.SceneEntry sceneEntry = new ComposeSceneCache.SceneEntry(ComposeStateUtils.mutableStateOf(block), flag);
         sceneEntry.setScene(ComposeSceneManager.createSceneWithDefaults(null, 1, null));
         ComposeSceneManager.setSceneContent(
            sceneEntry.getScene(), ComposableLambdaKt.composableLambdaInstance(670416285, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ComposeSceneCache.renderMeasuredWrapper(sceneEntry, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))
         );
         map.put(obj, sceneEntry);
         item2 = sceneEntry;
      } else {
         item2 = item;
      }

      ComposeSceneCache.SceneEntry sceneEntry2 = (ComposeSceneCache.SceneEntry)item2;
      if (sceneEntry2.getContentState().getValue() != block) {
         sceneEntry2.getContentState().setValue(block);
      }

      sceneEntry2.setLastUsedFrame(ComposeGpuResources.INSTANCE.getTimestamp());
      return sceneEntry2.getScene();
   }

   public final ComposeScene findScene(Object obj) {
      ComposeSceneCache.SceneEntry sceneEntry = (ComposeSceneCache.SceneEntry)entries.get(obj);
      return sceneEntry != null ? sceneEntry.getScene() : null;
   }

   public static final class SceneEntry {
      public final MutableState contentState;
      public final boolean pinned;
      public ComposeScene scene;
      public long measuredSize;
      public long lastUsedFrame;

      public final ComposeScene getScene() {
         return this.scene != null ? this.scene : null;
      }

      public final long getLastUsedFrame() {
         return this.lastUsedFrame;
      }

      public final void setMeasuredSize(long measuredSize2) {
         this.measuredSize = measuredSize2;
      }

      public final void setLastUsedFrame(long lastUsedFrame2) {
         this.lastUsedFrame = lastUsedFrame2;
      }

      public final boolean isPinned() {
         return this.pinned;
      }

      public SceneEntry(MutableState contentState2, boolean pinned2) {
         this.contentState = contentState2;
         this.pinned = pinned2;
         this.measuredSize = ComposeUnits.intSizeZero();
      }

      public final void setScene(ComposeScene scene2) {
         this.scene = scene2;
      }

      public final long getMeasuredSize() {
         return this.measuredSize;
      }

      public final MutableState getContentState() {
         return this.contentState;
      }
   }
}
