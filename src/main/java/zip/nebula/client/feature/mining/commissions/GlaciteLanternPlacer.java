package zip.nebula.client.feature.mining.commissions;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
public final class GlaciteLanternPlacer {
   public static final GlaciteLanternPlacer INSTANCE = new GlaciteLanternPlacer();
   public static final List items;
   public static final List itemsPrimary;
   public static final List itemsSecondary;
   public static GlaciteLanternPlacer.VecHolder vecHolder;
   public static long lastTimestampMs;
   public static String label = "";

   public final String getLabel() {
      Integer index = this.getIndex();
      if (index != null) {
         int idx = index;
         index = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(idx), false, 1, null);
         int index2 = index != null ? index : ActionBarStatsParser.INSTANCE.getExtendedCount() / 2;
         return ActionBarStatsParser.INSTANCE.isCount(index2)
            ? "too little Mana"
            : (
               Objects.equals(label, SkyBlockProfileTracker.INSTANCE.getTEXT()) && System.currentTimeMillis() - lastTimestampMs < 20000L
                  ? "tried under 20 s ago"
                  : (((vecHolder != null) && (vecHolder.isReady())) ? "one is placed nearby" : null)
            );
      } else {
         return "no Will-o'-wisp or Glacite Lantern on the hotbar";
      }
   }

   public final GlaciteLanternPlacer.MiningDeployableEntry computeMiningDeployableEntry(Float floatVal, Function1 callback) {
      lastTimestampMs = System.currentTimeMillis();
      label = SkyBlockProfileTracker.INSTANCE.getTEXT();
      Integer index = this.getIndex();
      if (index != null) {
         int idx = index;
         Rotation rotation = this.resolveRotationForRatio(floatVal != null ? floatVal : MinecraftAccessor.getPlayer().getYRot(), callback);
         if (rotation == null) {
            return null;
         } else {
            Rotation rotation2 = rotation;
            return new GlaciteLanternPlacer.MiningDeployableEntry(idx, rotation2);
         }
      } else {
         return null;
      }
   }

   public static GlaciteLanternPlacer.MiningDeployableEntry computeMiningDeployableEntry(GlaciteLanternPlacer glaciteLanternPlacer, Float floatVal, Function1 callback, int idx, Object obj) {
      if ((idx & 1) != 0) {
         floatVal = null;
      }

      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) rotation -> GlaciteLanternPlacer.matchesRotation((Rotation) rotation));
      }

      return glaciteLanternPlacer.computeMiningDeployableEntry(floatVal, callback);
   }

   private Integer getIndex() {
      Iterator it = items.iterator();

      Integer intVal;
      intVal = null;
      while (it.hasNext()) {
            String str = (String)it.next();
            String[] strs = new String[]{str};
            Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal2 == null) {
               continue;
            }

            intVal = intVal2;
            break;
         }

      return intVal;
   }

   private Rotation resolveRotationForRatio(float floatVal, Function1 callback) {
      Iterable iterable = itemsPrimary;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         float amount = ((Number)item).floatValue();
         Iterable iterable2 = itemsSecondary;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            float amount2 = ((Number)item2).floatValue();
            list2.add(new Rotation(Mth.wrapDegrees(floatVal + amount), amount2));
         }

         Iterable iterable3 = (List)list2;
         CollectionsKt.addAll(list, iterable3);
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item3 : iterable) {
         if ((Boolean)callback.invoke(item3)) {
            list.add(item3);
         }
      }

      List list3 = (List)list;
      Iterable iterable4 = list3;
      Iterator it = iterable4.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item4 = it.next();
            Rotation rotation = (Rotation)item4;
            if (RaycastUtil.raycastCombinedByRotationDefault(
                     RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, 0.0, 0.0, null, false, false, null, 252, null
                  )
                  .getType()
               != HitResult.Type.MISS) {
               continue;
            }

            obj = (Rotation)item4;
            break;
         }

      if (obj == null) {
         Iterable iterable5 = list3;
         Iterator it2 = iterable5.iterator();

         obj = null;
         while (it2.hasNext()) {

            Object item5 = it2.next();
            Rotation rotation2 = (Rotation)item5;
            if (this.canHandleRotation(rotation2)) {
               obj = (Rotation)item5;
               break;
            }
         }

      }

      return ((Rotation)(obj));
   }

   private boolean canHandleRotation(Rotation rotation) {
      return InteractionChecks.plainRightClick(
         RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, 0.0, 0.0, null, false, false, null, 252, null
         )
      );
   }

   public static final boolean matchesRotation(Rotation rotation) {
      return true;
   }

   public static final boolean matchesGlaciteLanternPlacer(GlaciteLanternPlacer glaciteLanternPlacer, Rotation rotation) {
      return glaciteLanternPlacer.canHandleRotation(rotation);
   }

   public static final void setVecHolder(GlaciteLanternPlacer.VecHolder vecHolder2) {
      vecHolder = vecHolder2;
   }

   static {
      String[] strs = new String[]{"WILL_O_WISP", "GLACITE_LANTERN"};
      items = CollectionsKt.listOf(strs);
      Float[] floatVals = new Float[]{0.0F, 45.0F, -45.0F, 90.0F, -90.0F, 135.0F, -135.0F, 180.0F};
      itemsPrimary = CollectionsKt.listOf(floatVals);
      Float[] floatVals2 = new Float[]{-10.0F, 0.0F, -30.0F};
      itemsSecondary = CollectionsKt.listOf(floatVals2);
   }

   public static final class MiningDeployableEntry extends AbstractHeldItemAction {
      public final Rotation rotation;
      public Integer index;

      public MiningDeployableEntry(int idx, Rotation rotation2) {
         super("mining-deployable", idx, 100);
         this.rotation = rotation2;
      }

      @Override
      public AbstractHeldItemAction.ActionResult tickExecution() {
         Integer index2 = this.index;
         if (index2 != null) {
            int idx = index2.intValue();
            return this.getElapsedTicks() - idx < 2 ? AbstractHeldItemAction.ActionResult.Working.INSTANCE : AbstractHeldItemAction.ActionResult.Done.INSTANCE;
         } else if (!this.rotateTowardTarget(
            new ViewAim(this.rotation, ((kotlin.jvm.functions.Function1) (_a0) -> GlaciteLanternPlacer.matchesGlaciteLanternPlacer((GlaciteLanternPlacer)(GlaciteLanternPlacer.INSTANCE), ((zip.nebula.client.util.rotation.core.Rotation) _a0)))),
            false,
            ((kotlin.jvm.functions.Function1) obj -> InteractionChecks.plainRightClick(((HitResult)obj)))
         )) {
            return AbstractHeldItemAction.ActionResult.Working.INSTANCE;
         } else {
            this.index = this.getElapsedTicks();
            GlaciteLanternPlacer.setVecHolder(
               new GlaciteLanternPlacer.VecHolder(MinecraftAccessor.getPlayer().position(), SkyBlockProfileTracker.INSTANCE.getTEXT(), System.currentTimeMillis())
            );
            return AbstractHeldItemAction.ActionResult.Working.INSTANCE;
         }
      }

      @Override
      public String getFailureReason() {
         return "the aim didn't settle on a free view";
      }


   }

   public static final class VecHolder {
      public final Vec3 vec;
      public final String label;
      public final long timestamp;

      public VecHolder(Vec3 vec2, String label2, long timestamp2) {
         this.vec = vec2;
         this.label = label2;
         this.timestamp = timestamp2;
      }

      public final boolean isReady() {
         long val = System.currentTimeMillis() - this.timestamp;
         boolean flag = val < 90000L
            || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT
            || MinecraftAccessor.getPlayer().position().distanceTo(this.vec) <= 30.0;
         return ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() < this.timestamp && Objects.equals(this.label, SkyBlockProfileTracker.INSTANCE.getTEXT()) && val < 300000L && flag;
      }
   }
}
