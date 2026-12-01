package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderChestGeometry;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusBlockMineStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRunSettings;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointSorter;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
public final class CrystalRunCoordinator {
   public static final CrystalRunCoordinator INSTANCE = new CrystalRunCoordinator();
   public static final Map entries;
   public static final BlockPos blockPos = new BlockPos(513, 106, 551);
   public static int count;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

   public final int getCount() {
      return count;
   }

   public final List resolveItems(NucleusRunSettings nucleusRunSettings) {
      Iterable items = CrystalPlacementTracker.INSTANCE.getItems();
      Collection list = new ArrayList();

      for (Object item : items) {
         String text2 = (String)item;
         if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(text2) == CrystalAcquisitionState.FOUND) {
            list.add(item);
         }
      }

      List list2;
      BlockPos pos;
      label43: {
         list2 = (List)list;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            pos = player.blockPosition();
            if (pos != null) {
               break label43;
            }
         }

         pos = blockPos;
      }

      Iterable iterable = NucleusWaypointSorter.resolveItems(list2, pos, ((kotlin.jvm.functions.Function1) str -> CrystalRunCoordinator.resolveEntries((java.lang.String) str)));
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         String text3 = (String)item2;
         list3.add(new CrystalRunCoordinator.PlacingState(text3, (BoundingBox)MapsKt.getValue(entries, text3)));
      }

      List list4 = (List)list3;
      if (nucleusRunSettings.getPlacingLoadout() == 0) {
         return CollectionsKt.plus(list4, new CrystalRunCoordinator.CollectingLootState());
      } else {
         JungleTempleController.SwappingLoadoutState swappingLoadoutState = nucleusRunSettings.getMainLoadout() > 0 ? new JungleTempleController.SwappingLoadoutState(nucleusRunSettings.getMainLoadout()) : null;
         Collection collection = CollectionsKt.plus(CollectionsKt.listOf(new JungleTempleController.SwappingLoadoutState(nucleusRunSettings.getPlacingLoadout())), list4);
         NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[]{new CrystalRunCoordinator.CollectingLootState(), swappingLoadoutState};
         return CollectionsKt.plus(collection, CollectionsKt.listOfNotNull(nucleusTaskSteps));
      }
   }

   public static final BlockPos resolveEntries(String str) {
      return ((BoundingBox)MapsKt.getValue(entries, str)).getCenter();
   }

   public static final long getTIMEOUT_DURATION() {
      return TIMEOUT_DURATION;
   }

   public static final void setCount(int idx) {
      count = idx;
   }

   public static final BlockPos getBlockPos() {
      return blockPos;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to("Amber", new BoundingBox(474, 111, 524, 485, 124, 535)),
         TuplesKt.to("Amethyst", new BoundingBox(474, 111, 492, 485, 124, 503)),
         TuplesKt.to("Topaz", new BoundingBox(508, 111, 473, 519, 124, 484)),
         TuplesKt.to("Jade", new BoundingBox(542, 111, 492, 553, 124, 503)),
         TuplesKt.to("Sapphire", new BoundingBox(542, 111, 524, 553, 124, 535))
      };
      entries = MapsKt.mapOf(pairs);
   }

   public static final class PlacingState extends NucleusBlockMineStep {
      public final String text;
      public final BoundingBox boundingBox;
      public final AABB bounds;
      public final Vec3 position;
      public Set entries;
      public int count;

      public PlacingState(String text2, BoundingBox boundingBox2) {
         super("Placing the " + text2 + " crystal", "the " + text2 + " statue", true, AutoNucleusFeature.INSTANCE.getTravelConfig(), null, false, true, null, 176, null);
         this.text = text2;
         this.boundingBox = boundingBox2;
         this.bounds = AABB.of(this.boundingBox);
         this.position = this.bounds.getCenter().add(Random.Default.nextDouble(-2.5, 2.5), 0.0, Random.Default.nextDouble(-2.5, 2.5));
         this.entries = SetsKt.emptySet();
      }

      private BlockPos resolveEntries(Vec3 vec) {
         Iterable entries2 = this.entries;
         Iterator it = entries2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               BlockPos pos = (BlockPos)item;
               if (!(new AABB(pos).distanceToSqr(vec) <= 9.0)) {
                  continue;
               }

               obj = (BlockPos)item;
               break;
            }

         if (obj == null) {
            entries2 = this.entries;
            it = entries2.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = (BlockPos)item2;
            } else {
               BlockPos pos2 = (BlockPos)item2;
               double distSq = Vec3.atCenterOf(pos2).distanceToSqr(vec);

               do {
                  Object item3 = it.next();
                  BlockPos pos3 = (BlockPos)item3;
                  double distSq2 = Vec3.atCenterOf(pos3).distanceToSqr(vec);
                  if (Double.compare(distSq, distSq2) > 0) {
                     item2 = item3;
                     distSq = distSq2;
                  }
               } while (it.hasNext());

               obj = (BlockPos)item2;
            }

         }

         return ((BlockPos)(obj));
      }

      @Override
      public void tickStep() {
         if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(this.text) == CrystalAcquisitionState.PLACED) {
            this.completeStep();
         } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), CrystalRunCoordinator.getTIMEOUT_DURATION()) > 0) {
            this.failStep("Couldn't place the " + this.text + " crystal.");
         } else {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               ClientLevel level2 = level;
               if (level2.hasChunksAt(this.boundingBox.minX(), this.boundingBox.minZ(), this.boundingBox.maxX(), this.boundingBox.maxZ())) {
                  label69: {
                     if (!this.entries.isEmpty()) {
                        int idx = this.count++;
                        if (idx % 10 != 0) {
                           break label69;
                        }
                     }

                     Iterable iterable = BlockPos.betweenClosed(
                        this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.minZ(), this.boundingBox.maxX(), this.boundingBox.maxY(), this.boundingBox.maxZ()
                     );
                     Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                     for (Object item : iterable) {
                        BlockPos pos = (BlockPos)item;
                        list.add(pos.immutable());
                     }

                     iterable = (List)list;
                     list = new ArrayList();

                     for (Object item2 : iterable) {
                        BlockPos pos2 = (BlockPos)item2;
                        if (level2.getBlockState(pos2).is(Blocks.BARRIER)) {
                           list.add(item2);
                        }
                     }

                     iterable = (List)list;
                     this.entries = (Set)CollectionsKt.toCollection(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (first, second) -> PlacingState.compareEntryEntries(this, first, second))), new LinkedHashSet());
                  }

                  if (!this.entries.isEmpty()) {
                     String str = this.getBlockMiner().resolveText(this.bounds, this.entries, ((kotlin.jvm.functions.Function1) (_a0) -> CrystalRunCoordinator.PlacingState.resolveBlockPos((CrystalRunCoordinator.PlacingState)(this), ((Vec3) _a0))));
                     if (str != null) {
                        String text2 = str;
                        this.failStep(text2);
                     }
                  }
               }
            }
         }
      }

      @Override
      public String describeProgress() {
         return this.getBlockMiner().getBlockPos();
      }

      @Override
      public void onChatMessage(String str) {
         if (Objects.equals(str, "\u2726 You placed the " + this.text + " Crystal!") || Objects.equals(str, "CRYSTAL NUCLEUS LOOT BUNDLE")) {
            this.completeStep();
         }
      }

      public static final Vec3 resolvePosition(CrystalRunCoordinator.PlacingState placingState) {
         return placingState.position;
      }

      public static final BlockPos resolveBlockPos(CrystalRunCoordinator.PlacingState placingState, Vec3 vec) {
         return placingState.resolveEntries(vec);
      }


   public static int compareEntryEntries(CrystalRunCoordinator.PlacingState capTarget, Object obj, Object obj2) {
      BlockPos pos = (BlockPos)obj;
            Comparable comparable = Vec3.atCenterOf(pos).distanceToSqr(CrystalRunCoordinator.PlacingState.resolvePosition(capTarget));
            pos = (BlockPos)obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, Vec3.atCenterOf(pos).distanceToSqr(CrystalRunCoordinator.PlacingState.resolvePosition(capTarget)));
   }
   }

   public static final class CollectingLootState extends NucleusTaskStep {
      public boolean enabled;
      public final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(14, DurationUnit.SECONDS));
      public final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
      public final HashSet trackedSet = new HashSet();
      public final HashSet secondaryTrackedSet = new HashSet();
      public Entity entity;
      public int count;
      public final NucleusTravelFallback nucleusTravelFallback = new NucleusTravelFallback(((kotlin.jvm.functions.Function1) str -> CrystalRunCoordinator.CollectingLootState.resolveEntity(this, (java.lang.String) str)));
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(40, DurationUnit.SECONDS);

      public CollectingLootState() {
         super("Collecting the loot bundle");
      }

      @Override
      public void onStepStart() {
         CrystalRunCoordinator.setCount(0);
      }

      private List resolveItems() {
         return SequencesKt.toList(
            SequencesKt.filter(
               MobHeadTextureUtil.resolveSequenceForBounds(new AABB(CrystalRunCoordinator.getBlockPos()).inflate(7.0, 1.0, 7.0)), ((kotlin.jvm.functions.Function1) entity -> CrystalRunCoordinator.CollectingLootState.matchesSecondaryTracked(this, (Entity) entity))
            )
         );
      }

      private BlockPos findBlockPos() {
         byte sizeDp = 8;

         for (int i = 0; i < sizeDp; i++) {
            int idx = this.count++;
            double value = (Math.PI * 2) * (double)idx / (double)8;
            BlockPos pos = CrystalRunCoordinator.getBlockPos()
               .offset(MathKt.roundToInt(4.0 * Math.cos(value)), 0, 3 + MathKt.roundToInt(4.0 * Math.sin(value)));
            if (PowderChestGeometry.INSTANCE.isStandableSpot(pos)) {
               return pos;
            }
         }

         return null;
      }

      @Override
      public void tickStep() {
         if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
            this.completeStep();
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (!this.enabled) {
                  if (!player2.blockPosition().closerThan(CrystalRunCoordinator.getBlockPos(), 3.0)) {
                     NucleusTravelFallback.invokeWithDefaults(this.nucleusTravelFallback, CrystalRunCoordinator.getBlockPos(), 2.0, null, false, 12, null);
                     return;
                  }

                  this.enabled = true;
                  this.timeoutDuration.reset();
                  this.nucleusTravelFallback.updateBlockPos();
                  NucleusSlotQueue.INSTANCE.setText("the loot bundle");
               }

               List list = this.resolveItems();
               Iterable iterable = list;

               for (Object item : iterable) {
                  Entity entity2 = (Entity)item;
                  this.trackedSet.add(entity2.getId());
               }

               CrystalRunCoordinator.setCount(this.trackedSet.size() - list.size());
               if (!list.isEmpty()) {
                  this.secondaryTimeoutDuration.reset();
                  Iterable iterable2 = list;
                  Iterator it = iterable2.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     Object obj = it.next();
                     if (!it.hasNext()) {
                        player = (LocalPlayer)obj;
                     } else {
                        Entity entity3 = (Entity)obj;
                        double distSq = entity3.distanceToSqr(player2);

                        do {
                           Object item2 = it.next();
                           Entity entity4 = (Entity)item2;
                           double distSq2 = entity4.distanceToSqr(player2);
                           if (Double.compare(distSq, distSq2) > 0) {
                              obj = item2;
                              distSq = distSq2;
                           }
                        } while (it.hasNext());

                        player = (LocalPlayer)obj;
                     }

                     Entity entity5 = player;
                     BlockPos pos = BlockPos.containing(
                        entity5.getX(), (double)CrystalRunCoordinator.getBlockPos().getY(), entity5.getZ()
                     );
                     BlockPos blockPos2 = this.nucleusTravelFallback.getBlockPos();
                     if (blockPos2 == null || blockPos2.distManhattan(pos) > 2) {
                        this.nucleusTravelFallback.updateBlockPos();
                        this.entity = entity5;
                        NebulaChatLogger.logText(
                           this.getStepName(), "Going through " + NucleusSlotQueue.INSTANCE.resolveTextExtra(entity5) + ", " + list.size() + " left"
                        );
                        NucleusTravelFallback.invokeWithDefaults(this.nucleusTravelFallback, pos, 0.6, null, false, 12, null);
                     }
                  }
               } else if (!this.trackedSet.isEmpty()) {
                  this.nucleusTravelFallback.updateBlockPos();
                  if (CooldownTimer.hasElapsedWithDefaults(this.secondaryTimeoutDuration, false, 1, null)) {
                     this.completeStep();
                  }
               } else if (CooldownTimer.hasElapsedWithDefaults(this.timeoutDuration, false, 1, null)) {
                  this.completeStep();
               } else {
                  if (this.nucleusTravelFallback.getBlockPos() == null) {
                     BlockPos pos2 = this.findBlockPos();
                     if (pos2 != null) {
                        BlockPos pos3 = pos2;
                        NucleusTravelFallback.invokeWithDefaults(this.nucleusTravelFallback, pos3, 1.0, null, false, 12, null);
                     }
                  }
               }
            }
         }
      }

      @Override
      public String describeProgress() {
         String str;
         String text2;
         int idx;
         int index;
         int index2;
         label20: {
            idx = this.resolveItems().size();
            index = this.trackedSet.size();
            index2 = CrystalRunCoordinator.INSTANCE.getCount();
            BlockPos blockPos2 = this.nucleusTravelFallback.getBlockPos();
            str = blockPos2 != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2) : null;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Vec3 vec = player.position();
               if (vec != null) {
                  double distance = vec.distanceTo(WorldUtils.centerOf(CrystalRunCoordinator.getBlockPos()));
                  text2 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, distance, 0, 1, null);
                  break label20;
               }
            }

            text2 = null;
         }

         String text3 = text2;
         String text4 = str;
         int index3 = index2;
         int index4 = index;
         return idx + " rewards at the vault, " + index4 + " seen, picked " + index3 + ", walking to " + text4 + ", " + text3 + " from the vault";
      }

      @Override
      public void onStepStop() {
         this.nucleusTravelFallback.updateBlockPos();
      }

      public static final Unit resolveEntity(CrystalRunCoordinator.CollectingLootState collectingLootState, String str) {
         String stepName2 = collectingLootState.getStepName();
         String text2;
         if (collectingLootState.entity != null) {
            Entity entity2 = collectingLootState.entity;
            String text3 = stepName2;
            text2 = NucleusSlotQueue.INSTANCE.resolveTextExtra(entity2);
            stepName2 = text3;
         } else {
            text2 = null;
         }

         NebulaChatLogger.logText(stepName2, "No way to " + text2 + ": " + str);
         if (collectingLootState.entity != null) {
            Entity entity3 = collectingLootState.entity;
            collectingLootState.secondaryTrackedSet.add(entity3.getId());
         }

         collectingLootState.entity = null;
         return Unit.INSTANCE;
      }

      public static final boolean matchesSecondaryTracked(CrystalRunCoordinator.CollectingLootState collectingLootState, Entity entity2) {
         if (!collectingLootState.secondaryTrackedSet.contains(entity2.getId()) && entity2.isAlive()) {
            if (entity2 instanceof ItemEntity || entity2 instanceof ItemDisplay) {
               return true;
            }

            if (entity2 instanceof ArmorStand && ((ArmorStand)entity2).isInvisible()) {
               ItemStack stack = NucleusSlotQueue.INSTANCE.resolveItems((ArmorStand)entity2);
               boolean flag;
               if (stack != null) {
                  ItemStack stack2 = stack;
                  flag = SkyBlockItemUtils.resolveText(stack2).length() > 0 || !stack2.is(Items.PLAYER_HEAD);
               } else {
                  flag = false;
               }

               if (flag) {
                  return true;
               }
            }
         }

         return false;
      }

   }
}
