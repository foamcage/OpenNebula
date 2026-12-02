package zip.nebula.client.feature.rift.bacte;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteSlimecopterEvader {
   public static final BacteSlimecopterEvader INSTANCE = new BacteSlimecopterEvader();
   public static final WalkPathExecutor.Controls component = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
   public static final List ITEMS = BacteMove.COMPANION.getItems();
   public static final List ACTIVE_ITEMS;
   public static final Color GREEN_COLOR = ColorUtil.withAlpha(Color.GREEN, 200);
   public static boolean active;
   public static Integer count;
   public static boolean currentActive;
   public static Integer activeCount;
   public static boolean primaryActive;
   public static BacteSlimecopterEvader.HopActionSpec hopActionSpec;
   public static long lastTimestamp;
   public static List items;
   public static String label;

   public final boolean isActive() {
      return active;
   }

   public final Integer getCount() {
      return count;
   }

   public final boolean isCurrentActive() {
      return currentActive;
   }

   public final boolean isPrimaryActive() {
      return primaryActive;
   }

   public final boolean hasSlimecopterEvader() {
      return hopActionSpec != null;
   }

   public final boolean hasSlimecopterEvaderNow() {
      return !active || hopActionSpec == null && (activeCount != null ? activeCount : 4) >= 4;
   }

   public final void setSlimecopterEvader(boolean flag) {
      if (flag != active) {
         active = flag;
         String macroName = BacteMacroFeature.INSTANCE.getMacroName();
         String str;
         if (flag) {
            str = count != null ? count.toString() : "?";
            str = "Hops on, a blade in " + str + "t";
         } else {
            str = "Hops off";
         }

         NebulaChatLogger.logText(macroName, str);
         if (!flag) {
            this.updateSlimecopterEvader();
         }
      }
   }

   public final void setPosition(Vec3 vec) {
      if (!BacteSlimecopterTracker.INSTANCE.hasDistanceHolder()) {
         count = null;
      } else {
         BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace = this.resolveTrajectoryTrace(SlayerFootworkController.COMPANION.getPosition(), vec);
         Integer intVal;
         if (trajectoryTrace != null) {
            intVal = resolveBacteSlimecopterEvader(INSTANCE, trajectoryTrace, BacteTickClock.INSTANCE.getClientTickCount(), false, 4, null);
         } else {
            intVal = null;
         }

         count = intVal;
      }
   }

   public final WalkPathExecutor.Controls resolveComponent(Vec3 vec, Vec3 vec2) {
      long clientTickCount = BacteTickClock.INSTANCE.getClientTickCount();
      currentActive = false;
      activeCount = null;
      if (hopActionSpec != null) {
         BacteSlimecopterEvader.HopActionSpec hopActionSpec2 = hopActionSpec;
         int idx = (int)(clientTickCount - lastTimestamp);
         if (INSTANCE.isHopActionSpec(hopActionSpec2, idx)) {
            return hopActionSpec2.resolveComponent(idx);
         }

         hopActionSpec = null;
      }

      BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace = this.resolveTrajectoryTrace(SlayerFootworkController.COMPANION.getPosition(), vec);
      if (trajectoryTrace == null) {
         this.handleText("settling", "can't come to rest, standing");
         return component;
      } else {
         Integer intVal = resolveBacteSlimecopterEvader(this, trajectoryTrace, clientTickCount, false, 4, null);
         if (intVal == null) {
            items = null;
            this.handleText("idle", "no blade due");
            return component;
         } else {
            Integer intVal2 = this.resolveTrajectoryTrace(trajectoryTrace, clientTickCount, true);
            int index = intVal2 != null ? intVal2 : intVal;
            int index2 = this.resolveTrajectoryTrace(trajectoryTrace, clientTickCount, index, true);
            Iterable iterable = this.collectItems(trajectoryTrace.getSimPlayerState(), vec2);
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BacteSlimecopterEvader.HopActionSpec hopActionSpec3 = (BacteSlimecopterEvader.HopActionSpec)item;
               BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan = INSTANCE.resolveEvaluatedHopPlan(
                  hopActionSpec3, resolveTrajectoryTrace(INSTANCE, trajectoryTrace.getSimPlayerState(), vec, 30, ((kotlin.jvm.functions.Function1) (_a0) -> ((BacteSlimecopterEvader.HopActionSpec)(hopActionSpec3)).resolveComponent(KotlinReflectBridge.unboxInt(_a0))), null, 16, null), trajectoryTrace, clientTickCount, index, index2
               );
               if (evaluatedHopPlan != null) {
                  BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan2 = evaluatedHopPlan;
                  list.add(evaluatedHopPlan2);
               }
            }

            List list2 = (List)list;
            Iterable iterable2 = list2;
            Collection list3 = new ArrayList();

            for (Object item2 : iterable2) {
               BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan3 = (BacteSlimecopterEvader.EvaluatedHopPlan)item2;
               if (evaluatedHopPlan3.isActive()) {
                  list3.add(item2);
               }
            }

            List list4 = (List)list3;
            Iterable iterable3 = list4;
            Collection list5 = new ArrayList();
            int index3 = 0;

            for (Object item3 : iterable3) {
               BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan4 = (BacteSlimecopterEvader.EvaluatedHopPlan)item3;
               if (evaluatedHopPlan4.getHopActionSpec().isActive() && evaluatedHopPlan4.getActiveCounter() >= 2) {
                  list5.add(item3);
               }
            }

            Iterable iterable4 = (List)list5;
            Iterator it = iterable4.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item5 = it.next();
               if (!it.hasNext()) {
                  obj = item5;
               } else {
                  BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan5 = (BacteSlimecopterEvader.EvaluatedHopPlan)item5;
                  index3 = evaluatedHopPlan5.getActiveCounter();

                  do {
                     Object item6 = it.next();
                     BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan6 = (BacteSlimecopterEvader.EvaluatedHopPlan)item6;
                     int activeCounter = evaluatedHopPlan6.getActiveCounter();
                     if (index3 < activeCounter) {
                        item5 = item6;
                        index3 = activeCounter;
                     }
                  } while (it.hasNext());

                  obj = item5;
               }
            }

            obj = (BacteSlimecopterEvader.EvaluatedHopPlan)obj;
            if ((BacteSlimecopterEvader.EvaluatedHopPlan)obj == null) {
               Iterable iterable5 = list4;
               Collection list6 = new ArrayList();
               int index4 = 0;

               for (Object item4 : iterable5) {
                  BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan7 = (BacteSlimecopterEvader.EvaluatedHopPlan)item4;
                  if (evaluatedHopPlan7.getActiveCounter() >= 2) {
                     list6.add(item4);
                  }
               }

               Iterable iterable6 = (List)list6;
               Iterator it2 = iterable6.iterator();
               if (!it2.hasNext()) {
                  obj = null;
               } else {
                  Object item7 = it2.next();
                  if (!it2.hasNext()) {
                     obj = item7;
                  } else {
                     BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan8 = (BacteSlimecopterEvader.EvaluatedHopPlan)item7;
                     index4 = evaluatedHopPlan8.getActiveCounter();

                     do {
                        Object item8 = it2.next();
                        BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan9 = (BacteSlimecopterEvader.EvaluatedHopPlan)item8;
                        int activeCounter2 = evaluatedHopPlan9.getActiveCounter();
                        if (index4 < activeCounter2) {
                           item7 = item8;
                           index4 = activeCounter2;
                        }
                     } while (it2.hasNext());

                     obj = item7;
                  }
               }

               obj = (BacteSlimecopterEvader.EvaluatedHopPlan)obj;
               if ((BacteSlimecopterEvader.EvaluatedHopPlan)obj == null) {
                  Iterable iterable7 = list4;
                  Iterator it3 = iterable7.iterator();
                  if (!it3.hasNext()) {
                     obj = null;
                  } else {
                     Object item9 = it3.next();
                     if (!it3.hasNext()) {
                        obj = item9;
                     } else {
                        BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan10 = (BacteSlimecopterEvader.EvaluatedHopPlan)item9;
                        int activeCounter3 = evaluatedHopPlan10.getActiveCounter();

                        do {
                           Object item10 = it3.next();
                           BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan11 = (BacteSlimecopterEvader.EvaluatedHopPlan)item10;
                           int activeCounter4 = evaluatedHopPlan11.getActiveCounter();
                           if (activeCounter3 < activeCounter4) {
                              item9 = item10;
                              activeCounter3 = activeCounter4;
                           }
                        } while (it3.hasNext());

                        obj = item9;
                     }
                  }

                  obj = (BacteSlimecopterEvader.EvaluatedHopPlan)obj;
                  if ((BacteSlimecopterEvader.EvaluatedHopPlan)obj == null) {
                     Iterable iterable8 = list2;
                     Iterator it4 = iterable8.iterator();
                     if (!it4.hasNext()) {
                        obj = null;
                     } else {
                        Object item11 = it4.next();
                        if (!it4.hasNext()) {
                           obj = item11;
                        } else {
                           BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan12 = (BacteSlimecopterEvader.EvaluatedHopPlan)item11;
                           int currentCounter = evaluatedHopPlan12.getCurrentCounter();

                           do {
                              Object item12 = it4.next();
                              BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan13 = (BacteSlimecopterEvader.EvaluatedHopPlan)item12;
                              int currentCounter2 = evaluatedHopPlan13.getCurrentCounter();
                              if (currentCounter > currentCounter2) {
                                 item11 = item12;
                                 currentCounter = currentCounter2;
                              }
                           } while (it4.hasNext());

                           obj = item11;
                        }
                     }

                     obj = (BacteSlimecopterEvader.EvaluatedHopPlan)obj;
                  }
               }
            }

            BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan14 = (BacteSlimecopterEvader.EvaluatedHopPlan)obj;
            currentActive = evaluatedHopPlan14 == null || !evaluatedHopPlan14.isActive();
            if (evaluatedHopPlan14 == null) {
               items = null;
               this.handleText("none", "no hop for the blade due in " + index + "t");
               return component;
            } else {
               items = evaluatedHopPlan14.getTrajectoryTrace().getItems();
               String str = evaluatedHopPlan14.isActive() ? "margin " + evaluatedHopPlan14.getActiveCounter() + "t" : "best, touching " + evaluatedHopPlan14.getCurrentCounter() + "t";
               if (evaluatedHopPlan14.getCounter() <= 0 && trajectoryTrace.getItems().isEmpty()) {
                  hopActionSpec = evaluatedHopPlan14.getHopActionSpec();
                  lastTimestamp = clientTickCount;
                  primaryActive = evaluatedHopPlan14.isActive();
                  String text = "hop " + clientTickCount;
                  String label2 = evaluatedHopPlan14.getHopActionSpec().getLabel();
                  this.handleText(text, "hop " + label2 + " (" + str + ", blade in " + index + "t)");
                  return evaluatedHopPlan14.getHopActionSpec().resolveComponent(0);
               } else {
                  activeCount = trajectoryTrace.getItems().size() + evaluatedHopPlan14.getCounter();
                  String text2 = "wait " + evaluatedHopPlan14.getHopActionSpec().getLabel() + " " + evaluatedHopPlan14.isActive();
                  String label3 = evaluatedHopPlan14.getHopActionSpec().getLabel();
                  int counter = evaluatedHopPlan14.getCounter();
                  this.handleText(text2, "waiting " + counter + "t to hop " + label3 + " (" + str + ", blade in " + index + "t)");
                  return component;
               }
            }
         }
      }
   }

   public static WalkPathExecutor.Controls resolveComponent(BacteSlimecopterEvader bacteSlimecopterEvader, Vec3 vec, Vec3 vec2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec2 = null;
      }

      return bacteSlimecopterEvader.resolveComponent(vec, vec2);
   }

   public final boolean isSlimecopterEvader() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         if (BacteSlimecopterTracker.INSTANCE.hasDistanceHolder() && player2.onGround()) {
            long clientTickCount = BacteTickClock.INSTANCE.getClientTickCount();
            Vec3 deltaMovement = player2.getDeltaMovement();
            Integer intVal = null;
            Integer intVal2 = null;

            for (int i = 0; i < 17; i++) {
               Vec3 vec = player2.position().add(deltaMovement.x * (double)(i + 1), 0.0, deltaMovement.z * (double)(i + 1));
               boolean flag = BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(
                        BacteHazardEvaluator.INSTANCE, this.resolveBounds(vec, vec), clientTickCount + (long)i + 1L, 0.0, 4, null
                     )
                     .getValue()
                  < 0.1;
               if (flag && intVal == null) {
                  intVal = i;
               }

               if (!flag && intVal != null) {
                  intVal2 = i;
                  break;
               }
            }

            if (intVal != null) {
               int idx = intVal;
               int index = intVal2 != null ? intVal2 : idx + 20;
               return idx - 2 + (index - 8) <= 0;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public final Vec3 resolvePosition(double doubleVal) {
      Vec3 vec = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         Vec3 vec2 = this.resolvePositionAlt(player2.getX(), player2.getZ());
         if (vec2 == null) {
            return null;
         } else {
            Vec3 vec3 = vec2;
            double value = Math.toDegrees(Math.atan2(vec3.z, vec3.x));
            Iterator it = ACTIVE_ITEMS.iterator();

            vec = null;
            while (it.hasNext()) {

               double value2 = ((Number)it.next()).doubleValue();
               double value3 = Math.toRadians(value + value2);
               Vec3 vec4 = new Vec3(Math.cos(value3), 0.0, Math.sin(value3));
               Vec3 vec5 = INSTANCE.resolvePosition(player2.position(), vec4, doubleVal);
               Vec3 vec6;
               if (vec5 == null) {
                  vec6 = null;
               } else {
                  Vec3 vec7 = vec5;
                  vec6 = INSTANCE.canPosition(vec7) && BacteArenaOverlayFeature.INSTANCE.canPosition(vec7, BacteHazardEvaluator.INSTANCE.getArenaEdgeMargin()) ? vec4 : null;
               }

               Vec3 vec8 = vec6;
               if (vec8 != null) {
                  vec = vec8;
                  break;
               }
            }

            return vec;
         }
      }
   }

   public final boolean canPosition(Vec3 vec) {
      long clientTickCount = BacteTickClock.INSTANCE.getClientTickCount();
      AABB bounds = this.resolveBounds(vec, vec);
      Iterable intRange = new IntRange(1, 20);
      boolean flag;
      if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
         flag = true;
      } else {
         Iterator it = intRange.iterator();

         flag = true;
         while (it.hasNext()) {

            int idx = ((IntIterator)it).nextInt();
            double value = BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(clientTickCount + (long)idx);
            if (!(BacteHazardEvaluator.INSTANCE.evaluateSlimecopterClearance(bounds, clientTickCount + (long)idx, value).getValue() >= 0.1)
               || !(BacteHazardEvaluator.INSTANCE.evaluateStaticHazards(bounds, value).getValue() >= 0.1)) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   public final void setRenderDEvent(Render3DEvent render3DEvent) {
      if (items != null) {
         List list = items;
         WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list, GREEN_COLOR, 2.0, false);
      }
   }

   public final void updateSlimecopterEvader() {
      hopActionSpec = null;
      items = null;
      label = null;
      count = null;
      currentActive = false;
      activeCount = null;
   }

   private boolean isHopActionSpec(BacteSlimecopterEvader.HopActionSpec hopActionSpec2, int idx) {
      boolean flag = MinecraftAccessor.getPlayer().onGround();
      if (idx == 1 && flag) {
         NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Hop " + hopActionSpec2.getLabel() + " didn't leave the ground");
         return false;
      } else {
         return idx <= 30 && !flag;
      }
   }

   private BacteSlimecopterEvader.TrajectoryTrace resolveTrajectoryTrace(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      if (this.canPlayerPhysicsSimulator(playerPhysicsSimulator)) {
         return new BacteSlimecopterEvader.TrajectoryTrace(CollectionsKt.emptyList(), playerPhysicsSimulator, null, false);
      } else {
         BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace = this.resolveTrajectoryTrace(playerPhysicsSimulator, vec, 12, ((kotlin.jvm.functions.Function1) number -> BacteSlimecopterEvader.resolveComponent(KotlinReflectBridge.unboxInt(number))), ((kotlin.jvm.functions.Function1) (_a0) -> BacteSlimecopterEvader.canBacteSlimecopterEvader((BacteSlimecopterEvader)(this), ((zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator) _a0))));
         return trajectoryTrace.getLabel() == null && INSTANCE.canPlayerPhysicsSimulator(trajectoryTrace.getSimPlayerState()) ? trajectoryTrace : null;
      }
   }

   private boolean canPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() < 0.01;
   }

   private Integer resolveTrajectoryTrace(BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace, long longVal, boolean flag) {
      Vec3 position = trajectoryTrace.getSimPlayerState().getPosition();
      AABB bounds = this.resolveBounds(position, position);

      for (int i = trajectoryTrace.getItems().size(); i < 51; i++) {
         if (this.resolveBacteClearance(bounds, longVal + (long)i + 1L, flag).getValue() < 0.1) {
            return i;
         }
      }

      return null;
   }

   public static Integer resolveBacteSlimecopterEvader(BacteSlimecopterEvader bacteSlimecopterEvader, BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace, long longVal, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return bacteSlimecopterEvader.resolveTrajectoryTrace(trajectoryTrace, longVal, flag);
   }

   private int resolveTrajectoryTrace(BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace, long longVal, int idx, boolean flag) {
      Vec3 position = trajectoryTrace.getSimPlayerState().getPosition();
      AABB bounds = this.resolveBounds(position, position);
      int index = idx + 1;
      int index2 = idx + 20;
      for (; index <= index2; index++) {
            if (this.resolveBacteClearance(bounds, longVal + (long)index + 1L, flag).getValue() >= 0.1) {
               return index;
            }

      }

      return idx + 20;
   }

   private BacteClearance resolveBacteClearance(AABB bounds, long longVal, boolean flag) {
      return flag
         ? BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, bounds, longVal, 0.0, 4, null)
         : BacteHazardEvaluator.evaluateSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, bounds, longVal, 0.0, 4, null);
   }

   private List collectItems(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      boolean flag = false;
      Integer intVal;
      if (vec != null) {
         double value = vec.x - playerPhysicsSimulator.getDistanceSecondary();
         double value2 = vec.z - playerPhysicsSimulator.getDistanceInternal();
         double value3 = Math.hypot(value, value2);
         intVal = value3 < 2.0 ? null : INSTANCE.resolvePosition(playerPhysicsSimulator.getFactorAlt(), new Vec3(value / value3, 0.0, value2 / value3));
      } else {
         intVal = null;
      }

      Integer intVal2 = intVal;
      BacteSlimecopterEvader.HopActionSpec hopActionSpec2;
      if (intVal2 != null) {
         int idx = intVal2.intValue();
         hopActionSpec2 = new BacteSlimecopterEvader.HopActionSpec(
            "ahead~10",
            ((Number)((Pair)ITEMS.get(idx)).getFirst()).intValue(),
            ((Number)((Pair)ITEMS.get(idx)).getSecond()).intValue(),
            10
         );
      } else {
         hopActionSpec2 = null;
      }

      BacteSlimecopterEvader.HopActionSpec hopActionSpec3 = hopActionSpec2;
      Vec3 vec2 = this.resolvePositionAlt(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceInternal());
      if (vec2 == null) {
         BacteSlimecopterEvader.HopActionSpec[] hopActionSpecs = new BacteSlimecopterEvader.HopActionSpec[]{new BacteSlimecopterEvader.HopActionSpec("up", 0, 0, 0), hopActionSpec3};
         return CollectionsKt.listOfNotNull(hopActionSpecs);
      } else {
         List list;
         label81: {
            Vec3 vec3 = vec2;
            int index = this.resolvePosition(playerPhysicsSimulator.getFactorAlt(), vec3);
            Pair pair = (Pair)ITEMS.get(index);
            int index2 = ((Number)pair.component1()).intValue();
            int index3 = ((Number)pair.component2()).intValue();
            Pair pair2 = (Pair)ITEMS.get((index + 1) % ITEMS.size());
            int index4 = ((Number)pair2.component1()).intValue();
            int index5 = ((Number)pair2.component2()).intValue();
            Pair pair3 = (Pair)ITEMS.get((index + ITEMS.size() - 1) % ITEMS.size());
            int index6 = ((Number)pair3.component1()).intValue();
            int index7 = ((Number)pair3.component2()).intValue();
            BacteSlimecopterEvader.HopActionSpec[] hopActionSpecs2 = new BacteSlimecopterEvader.HopActionSpec[]{
               new BacteSlimecopterEvader.HopActionSpec("toward~8", index2, index3, 8),
               new BacteSlimecopterEvader.HopActionSpec("toward~14", index2, index3, 14),
               new BacteSlimecopterEvader.HopActionSpec("toward-left~10", index4, index5, 10),
               new BacteSlimecopterEvader.HopActionSpec("toward-right~10", index6, index7, 10),
               new BacteSlimecopterEvader.HopActionSpec("up", 0, 0, 0)
            };
            list = CollectionsKt.listOf(hopActionSpecs2);
            if (hopActionSpec3 != null) {
               Iterable iterable = list;
               boolean matched;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it = iterable.iterator();

                  matched = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     BacteSlimecopterEvader.HopActionSpec hopActionSpec4 = (BacteSlimecopterEvader.HopActionSpec)obj;
                     if (hopActionSpec4.getCounter() == hopActionSpec3.getCounter()
                        && hopActionSpec4.getActiveCounter() == hopActionSpec3.getActiveCounter()
                        && hopActionSpec4.getCurrentCounter() == hopActionSpec3.getCurrentCounter()) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (matched) {
                  flag = true;
                  break label81;
               }
            }

            flag = false;
         }

         boolean matched2 = flag;
         return hopActionSpec3 != null && !matched2 ? CollectionsKt.plus(list, hopActionSpec3) : list;
      }
   }

   private int resolvePosition(float floatVal, Vec3 vec) {
      double value = Math.toRadians((double)floatVal);
      Iterable indices = CollectionsKt.getIndices(ITEMS);
      Iterator it = indices.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         int idx = ((IntIterator)it).nextInt();
         int index;
         if (!it.hasNext()) {
            index = idx;
         } else {
            Pair pair = (Pair)ITEMS.get(idx);
            int index2 = ((Number)pair.component1()).intValue();
            int index3 = ((Number)pair.component2()).intValue();
            double value2 = (double)(-index2) * Math.sin(value) + (double)index3 * Math.cos(value);
            double value3 = (double)index2 * Math.cos(value) + (double)index3 * Math.sin(value);
            double value4 = (value2 * vec.x + value3 * vec.z) / new Vec3(value2, 0.0, value3).length();

            do {
               int index4 = ((IntIterator)it).nextInt();
               Pair pair2 = (Pair)ITEMS.get(index4);
               index3 = ((Number)pair2.component1()).intValue();
               int index5 = ((Number)pair2.component2()).intValue();
               double value5 = (double)(-index3) * Math.sin(value) + (double)index5 * Math.cos(value);
               double value6 = (double)index3 * Math.cos(value) + (double)index5 * Math.sin(value);
               double value7 = (value5 * vec.x + value6 * vec.z) / new Vec3(value5, 0.0, value6).length();
               if (Double.compare(value4, value7) < 0) {
                  idx = index4;
                  value4 = value7;
               }
            } while (it.hasNext());

            index = idx;
         }

         return index;
      }
   }

   private Vec3 resolvePositionAlt(double doubleVal, double doubleVal2) {
      Double score = BacteSlimecopterTracker.INSTANCE.getScore();
      if (score != null) {
         double value = score;
         double value2 = Math.atan2(doubleVal2 - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z, doubleVal - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x);
         return new Vec3(Math.sin(value2), 0.0, -Math.cos(value2)).scale(Math.signum(value));
      } else {
         return null;
      }
   }

   private BacteSlimecopterEvader.EvaluatedHopPlan resolveEvaluatedHopPlan(BacteSlimecopterEvader.HopActionSpec hopActionSpec2, BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace, BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace2, long longVal, int idx, int offset) {
      if (trajectoryTrace.getLabel() == null && trajectoryTrace.isActive()) {
         long val = longVal + (long)trajectoryTrace2.getItems().size();
         Iterable indices = CollectionsKt.getIndices(trajectoryTrace.getItems());
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
         int index = 0;
         Iterator it = indices.iterator();

         while (it.hasNext()) {
            int index2 = ((IntIterator)it).nextInt();
            list.add(INSTANCE.resolveBounds((Vec3)trajectoryTrace.getItems().get(index2), (Vec3)trajectoryTrace.getItems().get(Math.max(index2 - 1, 0))));
         }

         List list2 = (List)list;
         Vec3 vec = (Vec3)CollectionsKt.last(trajectoryTrace.getItems());
         AABB bounds = INSTANCE.resolveBounds(vec, vec);
         long val2 = longVal + (long)offset + 1L + 1L;
         int index3 = idx - trajectoryTrace2.getItems().size();
         if (index3 < 0) {
            return null;
         } else {
            index = Math.max(-4, index3 - 24);
            long val3 = val + (long)index + (long)list2.size() + 1L;
            int[] idxs = new int[Math.max((int)(val2 - val3 + (long)2), 1)];

            for (int i = idxs.length - 2; -1 < i; i--) {
               idxs[i] = idxs[i + 1]
                  + (BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, bounds, val3 + (long)i, 0.0, 4, null).getValue() < 0.1 ? 1 : 0);
            }

            int index4 = 0;
            int index5 = index3 - index + 1;

            int[] idxs2;
            for (idxs2 = new int[index5]; index4 < index5; index4++) {
               long val4 = val + (long)index + (long)index4;
               Iterable indices2 = CollectionsKt.getIndices(list2);
               int index6;
               if (indices2 instanceof Collection && ((Collection)indices2).isEmpty()) {
                  index6 = 0;
               } else {
                  int index7 = 0;
                  Iterator it2 = indices2.iterator();

                  while (it2.hasNext()) {
                     int index8 = ((IntIterator)it2).nextInt();
                     if (BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, (AABB)list2.get(index8), val4 + (long)index8 + 1L, 0.0, 4, null)
                           .getValue()
                        < 0.1) {
                        if (++index7 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index6 = index7;
               }

               int index9 = index6;
               idxs2[index4] = index9 + idxs[Math.min(index4, ArraysKt.getLastIndex(idxs))];
            }

            int[] idxs3 = idxs2;
            IntRange intRange = this.resolveIntRange(idxs2, index, 0);
            BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan;
            if (intRange != null) {
               int index10 = Math.max((intRange.getFirst() + intRange.getLast()) / 2, 0);
               evaluatedHopPlan = new BacteSlimecopterEvader.EvaluatedHopPlan(hopActionSpec2, trajectoryTrace, index10, Math.min(index10 - intRange.getFirst(), intRange.getLast() - index10), 0);
            } else {
               Iterator it3 = (new IntRange(Math.max(index, 0), index3)).iterator();
               if (!it3.hasNext()) {
                  throw new NoSuchElementException();
               }

               int index11 = ((IntIterator)it3).nextInt();
               int index12 = 0;
               index11 = idxs2[index11 - index];

               while (it3.hasNext()) {
                  index12 = ((IntIterator)it3).nextInt();
                  index12 = idxs3[index12 - index];
                  if (index11 > index12) {
                     index11 = index12;
                  }
               }

               IntRange intRange2 = this.resolveIntRange(idxs3, index, index11);
               if (intRange2 == null) {
                  return null;
               }

               IntRange intRange3 = intRange2;
               evaluatedHopPlan = new BacteSlimecopterEvader.EvaluatedHopPlan(hopActionSpec2, trajectoryTrace, Math.max((intRange3.getFirst() + intRange3.getLast() + 1) / 2, 0), 0, index11);
            }

            BacteSlimecopterEvader.EvaluatedHopPlan evaluatedHopPlan2 = evaluatedHopPlan;
            long val5 = val + (long)evaluatedHopPlan2.getCounter();
            Iterable indices3 = CollectionsKt.getIndices(list2);
            boolean flag;
            if (indices3 instanceof Collection && ((Collection)indices3).isEmpty()) {
               flag = true;
            } else {
               label169: {
                  Iterator it4 = indices3.iterator();

                  while (it4.hasNext()) {
                     int index13 = ((IntIterator)it4).nextInt();
                     if (!(
                        BacteHazardEvaluator.INSTANCE
                              .evaluateStaticHazards((AABB)list2.get(index13), BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(val5 + (long)index13 + 1L))
                              .getValue()
                           >= 0.1
                     )) {
                        flag = false;
                        break label169;
                     }
                  }

                  flag = true;
               }
            }

            boolean matched = flag
               && BacteHazardEvaluator.INSTANCE.evaluateStaticHazards(bounds, BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(val5 + (long)list2.size() + 1L)).getValue() >= 0.1;
            return matched ? evaluatedHopPlan2 : null;
         }
      } else {
         return null;
      }
   }

   private IntRange resolveIntRange(int[] idxs, int idx, int offset) {
      int index = idx + ArraysKt.getLastIndex(idxs);
      Iterable intRange = new IntRange(Math.max(idx, 0), index);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int index2 = ((Number)item).intValue();
            if (idxs[index2 - idx] != offset) {
               continue;
            }

            obj = (Integer)item;
            break;
         }

      if (obj == null) {
         return null;
      } else {
         int index3 = ((Number)(obj)).intValue();
         int index4 = index3;
         int index5 = index3;

         while (index4 > idx && idxs[index4 - 1 - idx] == offset) {
            index4--;
         }

         while (index5 < index && idxs[index5 + 1 - idx] == offset) {
            index5++;
         }

         return new IntRange(index4, index5);
      }
   }

   private BacteSlimecopterEvader.TrajectoryTrace resolveTrajectoryTrace(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, Function1 callback, Function1 callback2) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      double value;
      if (positionPrimary.isEnabled()) {
         value = positionPrimary.getDistanceAlternate();
      } else {
         Vec3 positionAlt = positionPrimary.getPositionAlt();
         value = positionAlt != null ? positionAlt.y : positionPrimary.getDistanceAlternate();
      }

      double value2 = value;
      ArrayList list = new ArrayList(idx);
      boolean flag = false;
      float amount = 0.0F;
      amount = positionPrimary.getFactorAlt();

      for (int i = 0; i < idx; i++) {
         positionPrimary.setFactor(amount);
         ((WalkPathExecutor.Controls)callback.invoke(i)).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         list.add(positionPrimary.getPosition());
         if (i == 0) {
            flag = !positionPrimary.isEnabled();
         }

         String str = this.formatText(positionPrimary, value2);
         if (str != null) {
            return new BacteSlimecopterEvader.TrajectoryTrace(list, positionPrimary, str, flag);
         }

         if (vec != null) {
            amount = BacteMoveSimulator.INSTANCE.collectPlayerPhysicsSimulator(amount, positionPrimary, vec);
         }

         if (i > 0 && (Boolean)callback2.invoke(positionPrimary)) {
            break;
         }
      }

      return new BacteSlimecopterEvader.TrajectoryTrace(list, positionPrimary, null, flag);
   }

   public static BacteSlimecopterEvader.TrajectoryTrace resolveTrajectoryTrace(BacteSlimecopterEvader bacteSlimecopterEvader, PlayerPhysicsSimulator playerPhysicsSimulator2, Vec3 vec, int idx, Function1 callback, Function1 callback2, int index, Object obj) {
      if ((index & 16) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) playerPhysicsSimulator -> BacteSlimecopterEvader.canPlayerPhysicsSimulatorNow((PlayerPhysicsSimulator) playerPhysicsSimulator));
      }

      return bacteSlimecopterEvader.resolveTrajectoryTrace(playerPhysicsSimulator2, vec, idx, callback, callback2);
   }

   private String formatText(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
      return Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE
         ? (
            !MinecraftAccessor.getLevel().isLoaded(BlockPos.containing(playerPhysicsSimulator.getPosition()))
               ? "unloaded"
               : (playerPhysicsSimulator.isStatePrimary() ? "fluid" : (doubleVal - playerPhysicsSimulator.getDistanceAlternate() > 3.0 ? "drop" : null))
         )
         : "non-finite";
   }

   public final Vec3 resolvePosition(Vec3 vec, Vec3 vec2, double doubleVal) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         Vec3 vec3 = null;

         for (double value = 0.5; value <= doubleVal; value += 0.5) {
            Vec3 vec4 = vec.add(vec2.scale(value));
            BlockPos pos = BlockPos.containing(vec4);
            if (!level2.getBlockState(pos).getCollisionShape(level2, pos).isEmpty()
               || !level2.getBlockState(pos.above()).getCollisionShape(level2, pos.above()).isEmpty()) {
               break;
            }

            vec3 = vec4;
         }

         return vec3;
      }
   }

   private AABB resolveBounds(Vec3 vec, Vec3 vec2) {
      return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 1.8, vec.z + 0.3)
         .minmax(new AABB(vec2.x - 0.3, vec2.y, vec2.z - 0.3, vec2.x + 0.3, vec2.y + 1.8, vec2.z + 0.3));
   }

   private void handleText(String str, String str2) {
      if (!Objects.equals(str, label)) {
         label = str;
         NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Hops: " + str2);
      }
   }

   public static final WalkPathExecutor.Controls resolveComponent(int idx) {
      return component;
   }

   public static final boolean canPlayerPhysicsSimulatorNow(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return playerPhysicsSimulator.isEnabled();
   }

   public static final boolean canBacteSlimecopterEvader(BacteSlimecopterEvader bacteSlimecopterEvader, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return bacteSlimecopterEvader.canPlayerPhysicsSimulator(playerPhysicsSimulator);
   }

   static {
      Double[] doubleVals = new Double[]{0.0, 45.0, -45.0, 90.0, -90.0};
      ACTIVE_ITEMS = CollectionsKt.listOf(doubleVals);
   }

   public static final class HopActionSpec {
      public final String label;
      public final int counter;
      public final int activeCounter;
      public final int currentCounter;
      public final boolean active;

      public HopActionSpec(String label2, int counter2, int activeCounter2, int currentCounter2) {
         super();
         this.label = label2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.active = this.counter != 0 || this.activeCounter != 0;
      }

      public final String getLabel() {
         return this.label;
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

      public final boolean isActive() {
         return this.active;
      }

      public final WalkPathExecutor.Controls resolveComponent(int idx) {
         boolean flag = idx == 0;
         return this.active && idx < this.currentCounter
            ? new WalkPathExecutor.Controls(this.counter, this.activeCounter, flag, this.counter > 0)
            : new WalkPathExecutor.Controls(0, 0, flag, false, false, false, 59, null);
      }
   }

   public static final class EvaluatedHopPlan {
      public final BacteSlimecopterEvader.HopActionSpec hopActionSpec;
      public final BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace;
      public final int counter;
      public final int activeCounter;
      public final int currentCounter;
      public final boolean active;

      public EvaluatedHopPlan(BacteSlimecopterEvader.HopActionSpec hopActionSpec2, BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace2, int counter2, int activeCounter2, int currentCounter2) {
         this.hopActionSpec = hopActionSpec2;
         this.trajectoryTrace = trajectoryTrace2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.active = this.currentCounter == 0;
      }

      public final BacteSlimecopterEvader.HopActionSpec getHopActionSpec() {
         return this.hopActionSpec;
      }

      public final BacteSlimecopterEvader.TrajectoryTrace getTrajectoryTrace() {
         return this.trajectoryTrace;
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

      public final boolean isActive() {
         return this.active;
      }
   }

   public static final class TrajectoryTrace {
      public final List items;
      public final PlayerPhysicsSimulator simPlayerState;
      public final String label;
      public final boolean active;

      public TrajectoryTrace(List items2, PlayerPhysicsSimulator simPlayerState2, String label2, boolean active2) {
         this.items = items2;
         this.simPlayerState = simPlayerState2;
         this.label = label2;
         this.active = active2;
      }

      public final List getItems() {
         return this.items;
      }

      public final PlayerPhysicsSimulator getSimPlayerState() {
         return this.simPlayerState;
      }

      public final String getLabel() {
         return this.label;
      }

      public final boolean isActive() {
         return this.active;
      }
   }


}
