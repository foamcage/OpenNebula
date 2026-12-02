package zip.nebula.client.feature.fishing;

import com.mojang.math.Transformation;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Display.BillboardConstraints;
import net.minecraft.world.entity.Display.GenericInterpolator;
import net.minecraft.world.entity.Display.RenderState;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.mixins.render.MixinDisplay;
import zip.nebula.client.network.dto.telemetry.NamedVectorPayload;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Display;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FrogglesHotspotTracker {
   public static final FrogglesHotspotTracker INSTANCE = new FrogglesHotspotTracker();
   public static BlockPos ANCHOR_POS;
   public static int counter;
   public static int activeCounter;
   public static boolean active;
   public static int currentCounter;
   public static FrogglesHotspotTracker.RadarReading radarReading;

   private Quaternionf resolveQuaternionf(TextDisplay textDisplay, float floatVal) {
      Camera camera = MinecraftAccessor.getInstance().gameRenderer.mainCamera();

      Quaternionf quaternionf = new Quaternionf();
      float amount = switch (textDisplay.getBillboardConstraints()) {
         case VERTICAL, CENTER -> camera.yRot() - 180.0F;
         default -> textDisplay.getYRot(floatVal);
      };

      return quaternionf.rotationYXZ(
         (float) (-Math.PI / 180.0) * amount,
         (float) (Math.PI / 180.0) * switch (textDisplay.getBillboardConstraints()) {
            case CENTER, HORIZONTAL -> -camera.xRot();
            default -> textDisplay.getXRot(floatVal);
         },
         0.0F
      );
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateFrogglesHotspot();
      radarReading = null;
   }

   private boolean isFrogglesHotspot() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         if (MinecraftAccessor.getLevel() != null
            && MacroLifecycleManager.INSTANCE.hasState()
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            && FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
            && FishingMacroFeature.INSTANCE.getHotspotChangerTarget() == 1
            && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE)) {
            String str = SkyBlockItemUtils.resolveText(player2.getItemBySlot(EquipmentSlot.HEAD));
            if (Objects.equals(str, "FROGGLES_DIAMOND") || Objects.equals(str, "FROGGLES_GOLD")) {
               return true;
            }
         }

         return false;
      }
   }

   private static final Unit handlePosition(int idx, Vec3 vec, double doubleVal, double doubleVal2, byte byteVal, byte[] byteVals) {
      if (idx == currentCounter) {
         active = false;
         if (byteVal == 0) {

            Object obj;
            try {
               obj = KotlinResultUtils.of(FrogglesHotspotTracker.FrogglesRadarCoordinate.COMPANION.resolveFrogglesRadarCoordinate(byteVals));
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            if (KotlinStdlib.resultIsSuccess(obj)) {
               BlockPos pos = new BlockPos(((FrogglesHotspotTracker.FrogglesRadarCoordinate)(obj)).getCounter(), ((FrogglesHotspotTracker.FrogglesRadarCoordinate)(obj)).getActiveCounter(), ((FrogglesHotspotTracker.FrogglesRadarCoordinate)(obj)).getCurrentCounter());
               ANCHOR_POS = pos;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               counter = player != null ? player.tickCount : 0;
               radarReading = new FrogglesHotspotTracker.RadarReading(vec, doubleVal, doubleVal2, pos);
            }
         }
      }

      return Unit.INSTANCE;
   }

   private final void executeFrogglesHotspotNative(TextDisplay textDisplay, float floatVal, int idx) {
      Vector3f dir = this.resolveVectorThree(textDisplay, floatVal);
      double horizLen = Math.hypot((double)dir.x, (double)dir.z);
      if (!(horizLen > 0.01)) {
         return;
      }
      Vec3 pos = this.resolvePosition(textDisplay, floatVal);
      double dx = (double)dir.x / horizLen;
      double dz = (double)dir.z / horizLen;
      FrogglesHotspotTracker.RadarReading prev = radarReading;
      if (prev != null
         && prev.getTargetPosition().distanceTo(pos) <= 2.0
         && prev.getThreshold() * dx + prev.getActiveThreshold() * dz >= 0.999) {
         ANCHOR_POS = prev.getTargetPos();
         counter = idx;
         return;
      }
      int elapsedTicks = idx - activeCounter;
      if (0 <= elapsedTicks && elapsedTicks < 100) {
         return;
      }
      NamedVectorPayload payload = new NamedVectorPayload(SkyBlockProfileTracker.INSTANCE.getEntry().name(), pos.x, pos.z, dx, dz);
      int reqId = currentCounter;
      active = true;
      activeCounter = idx;
      BackendRpcClient.INSTANCE.sendRpcRequest(
         (short)2,
         payload.encodeToBytes(),
         (Function2)(statusObj, bytesObj) -> handlePosition(reqId, pos, dx, dz, ((Number)statusObj).byteValue(), (byte[])bytesObj)
      );
   }

   public final void updateFrogglesHotspot() {
      ANCHOR_POS = null;
      active = false;
      int idx = currentCounter++;
   }

private Vec3 resolvePosition(TextDisplay textDisplay, float floatVal) {
      Transformation transformation;
      label18: {
         RenderState renderState = textDisplay.renderState();
         if (renderState != null) {
            GenericInterpolator genericInterpolator = renderState.transformation();
            if (genericInterpolator != null) {
               transformation = (Transformation)genericInterpolator.get(textDisplay.calculateInterpolationProgress(floatVal));
               if (transformation != null) {
                  break label18;
               }
            }
         }

         transformation = MixinDisplay.nebulaClient$createTransformation(textDisplay.getEntityData());
      }

      Vector3fc vector3fc = transformation.translation();
      Vec3 vec = textDisplay.position();
      Vector3f vector3f = this.resolveQuaternionf(textDisplay, floatVal).transform(new Vector3f(vector3fc.x(), vector3fc.y(), vector3fc.z()));
      Vec3 vec2 = vec;
      return vec2.add(new Vec3((double)vector3f.x, (double)vector3f.y, (double)vector3f.z));
   }

   public final BlockPos getBlockPos() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         BlockPos pos;
         if (ANCHOR_POS != null) {
            BlockPos pos2 = ANCHOR_POS;
            pos = player2.tickCount - counter <= 60 ? pos2 : null;
         } else {
            pos = null;
         }

         return pos;
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         this.updateFrogglesHotspot();
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         if (this.isFrogglesHotspot() && !(player2.getDeltaMovement().horizontalDistanceSqr() >= 4.0E-4) && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(SequencesKt.filter(sequence, FrogglesHotspotTracker.TextDisplayFilter.INSTANCE), ((kotlin.jvm.functions.Function1) textDisplay -> FrogglesHotspotTracker.computeLocalPlayer(player2, (Display.TextDisplay) textDisplay)));
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
               player = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  player = obj;
               } else {
                  TextDisplay textDisplay2 = (TextDisplay)obj;
                  double distance = textDisplay2.position().distanceTo(player2.position());

                  do {
                     Object item = it.next();
                     TextDisplay textDisplay3 = (TextDisplay)item;
                     double distance2 = textDisplay3.position().distanceTo(player2.position());
                     if (Double.compare(distance, distance2) > 0) {
                        obj = item;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  player = obj;
               }
            }

            Object textDisplay4 = (player);
            if (textDisplay4 == null) {
               if (ANCHOR_POS != null && player2.tickCount - counter > 60) {
                  this.updateFrogglesHotspot();
               }
            } else if (ANCHOR_POS != null) {
               counter = player2.tickCount;
            } else {
               if (!active) {
                  if (radarReading == null) {
                     int idx = player2.tickCount - activeCounter;
                     if ((0 <= idx) && (idx < 100)) {
                        return;
                     }
                  }

                  this.executeFrogglesHotspotNative(((TextDisplay) textDisplay4), render3DEvent.getTickDelta(), player2.tickCount);
               }
            }
         } else {
            if (ANCHOR_POS != null || active) {
               this.updateFrogglesHotspot();
            }
         }
      }
   }

   private Vector3f resolveVectorThree(TextDisplay textDisplay, float floatVal) {
      Transformation transformation;
      label18: {
         RenderState renderState = textDisplay.renderState();
         if (renderState != null) {
            GenericInterpolator genericInterpolator = renderState.transformation();
            if (genericInterpolator != null) {
               transformation = (Transformation)genericInterpolator.get(textDisplay.calculateInterpolationProgress(floatVal));
               if (transformation != null) {
                  break label18;
               }
            }
         }

         transformation = MixinDisplay.nebulaClient$createTransformation(textDisplay.getEntityData());
      }

      Vector3f vector3f = transformation.getMatrix().transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
      return this.resolveQuaternionf(textDisplay, floatVal).transform(vector3f).normalize();
   }

   public static final boolean computeLocalPlayer(LocalPlayer player, TextDisplay textDisplay) {
      return textDisplay.position().distanceTo(player.position()) <= 3.0
         && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(textDisplay.getText().getString())).toString(), "\u2191");
   }

   

   public static final class RadarReading {
      public final Vec3 targetPosition;
      public final double threshold;
      public final double activeThreshold;
      public final BlockPos targetPos;

      public RadarReading(Vec3 targetPosition2, double threshold2, double activeThreshold2, BlockPos targetPos2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.targetPos = targetPos2;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final double getActiveThreshold() {
         return this.activeThreshold;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }
   }

   public static final class TextDisplayFilter implements Function1 {
      public static final FrogglesHotspotTracker.TextDisplayFilter INSTANCE = new FrogglesHotspotTracker.TextDisplayFilter();

      public final Boolean canDisplayFilter(Object obj) {
         return obj instanceof TextDisplay;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canDisplayFilter(obj);
      }
   }

   public final static class FrogglesRadarCoordinate {
      public static final FrogglesHotspotTracker.FrogglesRadarCoordinate.Companion COMPANION = new FrogglesHotspotTracker.FrogglesRadarCoordinate.Companion(null);
      public final int counter;
      public final int activeCounter;
      public final int currentCounter;

      public FrogglesRadarCoordinate(int counter2, int activeCounter2, int currentCounter2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final int getCurrentCounter() {
         return this.currentCounter;
      }

      public static final class Companion {
         public Companion() {
         }

         public final FrogglesHotspotTracker.FrogglesRadarCoordinate resolveFrogglesRadarCoordinate(byte[] byteVals) {
            ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
            return new FrogglesHotspotTracker.FrogglesRadarCoordinate(
               BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer)
            );
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
