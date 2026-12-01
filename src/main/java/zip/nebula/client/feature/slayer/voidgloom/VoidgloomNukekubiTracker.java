package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
public final class VoidgloomNukekubiTracker {
   public static final VoidgloomNukekubiTracker INSTANCE = new VoidgloomNukekubiTracker();
   public static final List entriesList = new ArrayList();
   public static final List items = entriesList;

   public final List getItems() {
      return items;
   }

   public final void processEntry(Render3DEvent render3DEvent) {

      for (ArmorStand armorStand : ((Iterable<ArmorStand>)(entriesList))) {
         Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(armorStand, render3DEvent.getTickDelta()).add(0.0, 1.25, 0.0);
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               WorldUtils.cubeAround(vec, 0.3),
               ColorUtil.withAlpha(Color.MAGENTA, 70),
               ColorUtil.withAlpha(Color.MAGENTA, 210),
               1.5,
               false,
               false
            );
         WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec, ColorUtil.withAlpha(Color.MAGENTA, 150), 0.0, false, 12, null);
      }
   }

   public final void updateEntriesList() {
      CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) armorStand -> VoidgloomNukekubiTracker.canHandleArmorStandSecondary((ArmorStand) armorStand)));
      EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
      if (enderMan != null) {
         EnderMan enderMan2 = enderMan;
         AABB bounds = enderMan2.getBoundingBox().inflate(1.5);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, VoidgloomNukekubiTracker.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> VoidgloomNukekubiTracker.checkEntriesList(enderMan2, (ArmorStand) armorStand)));

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            ArmorStand armorStand2 = (ArmorStand)item;
            entriesList.add(armorStand2);
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Nukekubi head spawned (" + entriesList.size() + " alive)");
         }
      }
   }

   public final void pruneEntriesList(ArmorStand armorStand) {
      entriesList.remove(armorStand);
   }

   public final Vec3 registerPosition(ArmorStand armorStand) {
      return armorStand.position().add(0.0, 1.25, 0.0);
   }

   public final void clearState() {
      entriesList.clear();
   }

   private boolean computeDistance(ArmorStand armorStand, EnderMan enderMan) {
      return Math.hypot(armorStand.getX() - enderMan.getX(), armorStand.getZ() - enderMan.getZ()) <= 1.5 && Math.abs(armorStand.getY() - enderMan.getY() - 0.94) <= 0.5;
   }

   private boolean canHandleArmorStand(ArmorStand armorStand) {
      String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
      boolean flag;
      if (str != null) {
         String text = str;

         Object obj;
         try {
            byte[] byteVals = Base64.getDecoder().decode(text);
            Charset UTF_8 = Charsets.UTF_8;
            obj = KotlinResultUtils.of(KotlinStdlib.containsSeq(new String(byteVals, UTF_8), "eb07594e2df273921a77c101d0bfdfa1115abed5b9b2029eb496ceba9bdbb4b3", false, 2));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Boolean boolVal = false;
         flag = (Boolean)(KotlinResultUtils.isFailure(obj) ? boolVal : obj);
      } else {
         flag = false;
      }

      return flag;
   }

   public static final boolean canHandleArmorStandSecondary(ArmorStand armorStand) {
      return MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand);
   }

   public static final boolean checkEntriesList(EnderMan enderMan, ArmorStand armorStand) {
      return armorStand.tickCount <= 2 && !entriesList.contains(armorStand) && INSTANCE.computeDistance(armorStand, enderMan) && INSTANCE.canHandleArmorStand(armorStand);
   }

   public static final class ActionCallback implements Function1 {
      public static final VoidgloomNukekubiTracker.ActionCallback INSTANCE = new VoidgloomNukekubiTracker.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
