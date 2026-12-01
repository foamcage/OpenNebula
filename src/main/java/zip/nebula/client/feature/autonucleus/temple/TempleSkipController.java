package zip.nebula.client.feature.autonucleus.temple;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusNpcTalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRetrieveItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
public final class TempleSkipController {
   public static final TempleSkipController INSTANCE = new TempleSkipController();
   public static final Vec3i offset = new Vec3i(29, -32, 48);
   public static final List items;
   public static final Set entries;
   public static final AimSettings entry = new AimSettings(0.4);
   public static final Color color = Color.getHSBColor(0.78F, 0.85F, 1.0F);
   public static final Color secondaryColor = ColorUtil.withAlpha(Color.white, 160);
   public static boolean active;
   public static boolean secondaryActive;
   public static final NucleusTaskQueue idle = new NucleusTaskQueue("Temple Skip");
   public static boolean altActive;
   public static boolean fallbackActive;
   public static final HashSet trackedSet = new HashSet();
   public static final HashMap entriesMap = new HashMap();
   public static final HashSet secondaryTrackedSet = new HashSet();
   public static List entriesList = CollectionsKt.emptyList();
   public static Set secondaryEntries = SetsKt.emptySet();

   public final String getText() {
      List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      Iterable iterable = itemsFallback;
      TempleSkipController templeSkipController = INSTANCE;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = true;
      } else {
         Iterator it = iterable.iterator();

         matched = true;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (templeSkipController.matchesItemStack(stack)) {
               matched = false;
               break;
            }
         }
      }

      String str;
      if (matched) {
         str = "fishing rod";
      } else {
         iterable = itemsFallback;
         templeSkipController = INSTANCE;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = true;
         } else {
            Iterator it2 = iterable.iterator();

            matched = true;
            while (it2.hasNext()) {

               Object item = it2.next();
               ItemStack stack2 = (ItemStack)item;
               if (templeSkipController.matchesItemStackSecondary(stack2)) {
                  matched = false;
                  break;
               }
            }
         }

         str = matched ? "pickaxe or drill" : null;
      }

      return str;
   }

   public static final double resolveAmount(BlockPos pos) {
      return (double)pos.getX();
   }

   private boolean matchesItemStack(ItemStack stack) {
      return stack.getItem() instanceof FishingRodItem;
   }

   public final List resolveItems(Function0 action, MacroTravelSettings macroTravelSettings) {
      Function0 action2 = () -> TempleSkipController.resolveBlockPosSecondary(action);
      Function0 action3 = () -> TempleSkipController.resolveBlockPosFallback(action);
      NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[]{
         new DiggingState("the first skip waypoint", action3, macroTravelSettings, action, true, action),
         new DiggingState("the second skip waypoint", ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPos(action)), macroTravelSettings, action, true, action3),
         new DiggingState("the temple wall", ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPosExtraAlt(action2)), macroTravelSettings, action, true, ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPosAlt(action2)), ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveItems(action2))),
         new NucleusRetrieveItemStep("fishing rod", ((kotlin.jvm.functions.Function1) (_a0) -> ((TempleSkipController)(this)).matchesItemStackExtra(((ItemStack) _a0))), ((kotlin.jvm.functions.Function1) stack -> TempleSkipController.matchesItemStackAlt((ItemStack) stack))),
         new TempleSkipController.PushingThroughState(1, action2, ((kotlin.jvm.functions.Function1) pos -> TempleSkipController.resolveAmount((BlockPos) pos)), ((kotlin.jvm.functions.Function1) pos -> TempleSkipController.resolveAmountAlt((BlockPos) pos))),
         new TempleSkipController.PushingThroughState(2, action2, ((kotlin.jvm.functions.Function1) pos -> TempleSkipController.resolveAmountSecondary((BlockPos) pos)), ((kotlin.jvm.functions.Function1) pos -> TempleSkipController.resolveAmountFallback((BlockPos) pos)))
      };
      return CollectionsKt.listOf(nucleusTaskSteps);
   }

   public static final BlockPos resolveBlockPos(Function0 action) {
      BlockPos pos = TempleSkipController.FirstKind.SECOND.resolveBlockPos((BlockPos)action.invoke());
      return pos != null ? pos.above() : null;
   }

   private boolean matchesItemStackSecondary(ItemStack stack) {
      return NebulaRuntime.valueWithDefaultsAlt(
         NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), MiningMacroFeature.INSTANCE.getItemsSecondary(), false, 2, null
      );
   }

   private BlockPos resolveBlockPos() {
      NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
      if (uiState != null) {
         CrystalZoneState crystalZoneState = uiState.computeAutoNucleus(NucleusCrystalStage.JUNGLE_TEMPLE);
         if (crystalZoneState != null) {
            return crystalZoneState.getSpotPosition(NucleusWaypointRole.NPC);
         }
      }

      return null;
   }

   private void updateAltActive(String str) {
      altActive = false;
      idle.processTargetPrimary();
      if (str == null) {
         NebulaChatLogger.processTextAlternate("Temple Skip", "Through the wall.");
      } else {
         NebulaChatLogger.processTextSecondary("Temple Skip", str);
      }
   }

   public static final List resolveItems(Function0 action) {
      BlockPos pos = (BlockPos)action.invoke();
      List list;
      if (pos != null) {
         BlockPos pos2 = pos;
         TempleSkipController.PositionState[] positionStates = new TempleSkipController.PositionState[]{
            new TempleSkipController.PositionState(pos2, true),
            new TempleSkipController.PositionState(pos2.above().north(), false),
            new TempleSkipController.PositionState(pos2.east(), false),
            new TempleSkipController.PositionState(pos2.above().east(), false),
            new TempleSkipController.PositionState(pos2.above(2), true),
            new TempleSkipController.PositionState(pos2.south(2), false),
            new TempleSkipController.PositionState(pos2.south().east(), false),
            new TempleSkipController.PositionState(pos2.south(2).east(), false)
         };
         list = CollectionsKt.listOf(positionStates);
      } else {
         list = null;
      }

      return list;
   }

   private void updateBlockPos(BlockPos pos) {
      List list;
      if (pos != null) {
         BlockPos pos2 = pos;
         Iterable iterable = items;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            Vec3i vec3i = (Vec3i)pair.component1();
            Vec3i vec3i2 = (Vec3i)pair.component2();
            list2.add(BoundingBox.fromCorners(pos2.offset(vec3i), pos2.offset(vec3i2)));
         }

         list = (List)list2;
      } else {
         list = null;
      }

      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      entriesList = list;
      HashSet set;
      if (pos != null) {
         BlockPos pos3 = pos;
         Iterable entries2 = TempleSkipController.FirstKind.getEntries();
         Collection set2 = new HashSet();

         for (Object item2 : entries2) {
            TempleSkipController.FirstKind firstKind = (TempleSkipController.FirstKind)item2;
            BlockPos pos4 = firstKind.resolveBlockPos(pos3);
            if (pos4 != null) {
               BlockPos pos5 = pos4;
               set2.add(pos5);
            }
         }

         set = (HashSet)set2;
      } else {
         set = null;
      }

      Set set3 = set;
      if (set == null) {
         set3 = SetsKt.emptySet();
      }

      secondaryEntries = set3;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (altActive) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (str.startsWith("[NPC] Kalhuiki Door Guardian:")) {
            fallbackActive = true;
         }

         idle.applyText(str);
      }
   }

   public final void updateStopped() {
      if (altActive) {
         this.updateAltActive("Stopped.");
      } else if (this.resolveBlockPos() == null) {
         NebulaChatLogger.processTextSecondary("Temple Skip", "Set up the Jungle Temple in /nebula nucleus setup first.");
      } else {
         String text = this.getText();
         if (text != null) {
            NebulaChatLogger.processTextSecondary("Temple Skip", "The skip takes a " + text + ", there's none in your inventory.");
         } else {
            altActive = true;
            fallbackActive = false;
            NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[]{
               new NucleusPathWalkStep("the Kalhuiki Door Guardian", ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPosExtra((TempleSkipController)(this))), 3.0, null, 8, null),
               new NucleusNpcTalkStep("Kalhuiki Door Guardian", ((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPosExtra((TempleSkipController)(this))), ((kotlin.jvm.functions.Function0) TempleSkipController::isFallbackActive))
            };
            List list = CollectionsKt.plus(CollectionsKt.listOf(nucleusTaskSteps), this.resolveItems(((kotlin.jvm.functions.Function0) () -> TempleSkipController.resolveBlockPosExtra((TempleSkipController)(this))), AutoNucleusFeature.INSTANCE.getTravelConfig()));
            idle.processItems(list, ((kotlin.jvm.functions.Function0) TempleSkipController::resolveTempleSkip), ((kotlin.jvm.functions.Function1) str -> TempleSkipController.resolveText((java.lang.String) str)));
            NebulaChatLogger.processText("Temple Skip", "Trying the skip, run /nebula nucleus skip again to stop.");
         }
      }
   }

   private boolean shouldEntriesList(BlockPos pos) {
      Iterable iterable = entriesList;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BoundingBox boundingBox = (BoundingBox)obj;
            if (boundingBox.isInside(pos)) {
               flag = true;
               break;
            }
         }
      }

      if (!flag) {
         Integer intVal = (Integer)entriesMap.get(BlockPos.asLong(pos.getX(), 0, pos.getZ()));
         if ((intVal != null ? intVal : Integer.MIN_VALUE) < pos.getY()) {
            return false;
         }
      }

      return true;
   }

   public final void setSecondaryActive(boolean flag) {
      secondaryActive = flag;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      trackedSet.clear();
      entriesMap.clear();
      active = false;
      secondaryActive = false;
      this.updateBlockPos(null);
      if (altActive) {
         this.updateAltActive("The world changed.");
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (altActive || secondaryActive || LobbySetupFeature.INSTANCE.isSetupReady() && AutoNucleusFeature.INSTANCE.getTempleSkip()) {
         BlockPos pos = this.resolveBlockPos();
         Iterable entries2 = TempleSkipController.FirstKind.getEntries();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));

         for (Object item : entries2) {
            TempleSkipController.FirstKind firstKind = (TempleSkipController.FirstKind)item;
            list.add(TuplesKt.to(firstKind.getText(), firstKind.resolveBlockPos(pos)));
         }

         BlockPos pos2;
         Collection collection;
         label43: {
            collection = (List)list;
            if (pos != null) {
               pos2 = pos.offset(offset);
               if (pos2 != null) {
                  pos2 = pos2.south();
                  break label43;
               }
            }

            pos2 = null;
         }

         List list2 = CollectionsKt.plus(collection, TuplesKt.to("Waypoint 3", pos2));
         double value = Math.sin((double)System.currentTimeMillis() / 1500.0);
         double value2 = value * value;
         double value3 = ((double)20 + (double)180 * value2) / (double)220 * (double)2 + (double)1;
         Vec3 vec = render3DEvent.getCamera().position();

         for (Pair pair : ((Iterable<kotlin.Pair>)(list2))) {
            String str = (String)pair.component1();
            BlockPos pos3 = (BlockPos)pair.component2();
            if (pos3 != null) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  new AABB(pos3),
                  secondaryColor,
                  ColorUtil.withAlpha(color, 150),
                  value3,
                  false,
                  false,
                  16,
                  null
               );
               Vec3 vec2 = WorldUtils.centerOf(pos3).add(0.0, 1.5, 0.0);
               if (!vec2.closerThan(vec, 3.0)) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     vec2,
                     NebulaChatLogger.resolveLabelComponent("Temple Skip: " + str),
                     color,
                     false,
                     0.0,
                     false,
                     0.0F,
                     null,
                     240,
                     null
                  );
               }
            }
         }
      }
   }

   public static final boolean canHandleTempleSkip(TempleSkipController templeSkipController, BlockPos pos) {
      return templeSkipController.shouldEntriesList(pos);
   }

   public static final boolean canHandleTempleSkipAlt(TempleSkipController templeSkipController, ItemStack stack) {
      return templeSkipController.matchesItemStackSecondary(stack);
   }

   public static final AimSettings getEntry() {
      return entry;
   }

   public static final Unit resolveText(String str) {
      INSTANCE.updateAltActive(str);
      return Unit.INSTANCE;
   }

   public static final Set getEntries() {
      return entries;
   }

   public static final Unit resolveTempleSkip() {
      INSTANCE.updateAltActive(null);
      return Unit.INSTANCE;
   }

   public static final BlockPos resolveBlockPosSecondary(Function0 action) {
      BlockPos pos = (BlockPos)action.invoke();
      return pos != null ? pos.offset(offset) : null;
   }

   static {
      Pair[] pairs = new Pair[]{TuplesKt.to(new Vec3i(-25, -80, -10), new Vec3i(28, -17, 63)), TuplesKt.to(new Vec3i(-16, -6, -8), new Vec3i(10, 14, 16))};
      items = CollectionsKt.listOf(pairs);
      Block[] blocks = new Block[]{
         Blocks.CLAY,
         Blocks.TERRACOTTA,
         (Block)Blocks.DYED_TERRACOTTA.cyan(),
         (Block)Blocks.DYED_TERRACOTTA.brown(),
         (Block)Blocks.DYED_TERRACOTTA.gray(),
         (Block)Blocks.DYED_TERRACOTTA.lightGray(),
         (Block)Blocks.DYED_TERRACOTTA.black(),
         (Block)Blocks.DYED_TERRACOTTA.lime(),
         (Block)Blocks.DYED_TERRACOTTA.green(),
         (Block)Blocks.DYED_TERRACOTTA.blue(),
         (Block)Blocks.DYED_TERRACOTTA.red(),
         (Block)Blocks.WOOL.gray(),
         (Block)Blocks.WOOL.green(),
         (Block)Blocks.WOOL.lightBlue(),
         Blocks.PRISMARINE,
         Blocks.PRISMARINE_BRICKS,
         Blocks.DARK_PRISMARINE,
         Blocks.DIRT,
         Blocks.COARSE_DIRT
      };
      entries = SetsKt.setOf(blocks);
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public static final HashMap getEntriesMap() {
      return entriesMap;
   }

   public static final boolean isFallbackActive() {
      return fallbackActive;
   }

   public static final BlockPos resolveBlockPosAlt(Function0 action) {
      BlockPos pos = (BlockPos)action.invoke();
      return pos != null ? pos.above() : null;
   }

   public static final BlockPos resolveBlockPosExtra(TempleSkipController templeSkipController) {
      return templeSkipController.resolveBlockPos();
   }

   public static final double resolveAmountSecondary(BlockPos pos) {
      return (double)pos.getX() - 1.0;
   }

   public static final HashSet getSecondaryTrackedSet() {
      return secondaryTrackedSet;
   }

   public static final double resolveAmountAlt(BlockPos pos) {
      return (double)pos.getX() - 0.65;
   }

   public final boolean isAltActive() {
      return altActive;
   }

   public static final BlockPos resolveBlockPosFallback(Function0 action) {
      BlockPos pos = TempleSkipController.FirstKind.FIRST.resolveBlockPos((BlockPos)action.invoke());
      return pos != null ? pos.above() : null;
   }

   public final boolean isActive() {
      return active;
   }

   public static final boolean canHandleTempleSkipSecondary(TempleSkipController templeSkipController, ItemStack stack) {
      return templeSkipController.matchesItemStack(stack);
   }

   public static final double resolveAmountFallback(BlockPos pos) {
      return (double)pos.getX() - 2.7;
   }

   public static final boolean matchesItemStackAlt(ItemStack stack) {
      return INSTANCE.matchesItemStack(stack);
   }

   public static final HashSet getTrackedSet() {
      return trackedSet;
   }

   public static final void updateTempleSkip(TempleSkipController templeSkipController, BlockPos pos) {
      templeSkipController.updateBlockPos(pos);
   }

   public static final boolean canHandleTempleSkipAltAlt(TempleSkipController templeSkipController, ItemStack stack) {
      return templeSkipController.matchesItemStackFallback(stack);
   }

   private boolean matchesItemStackFallback(ItemStack stack) {
      return Objects.equals(stack.getItem(), Items.COBBLESTONE);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (altActive) {
         idle.processTargetSecondary();
      }
   }

   public static final BlockPos resolveBlockPosExtraAlt(Function0 action) {
      BlockPos pos = (BlockPos)action.invoke();
      if (pos != null) {
         pos = pos.above();
         if (pos != null) {
            return pos.south();
         }
      }

      return null;
   }

   public final boolean matchesItemStackExtra(ItemStack stack) {
      return this.matchesItemStack(stack) || this.matchesItemStackSecondary(stack) || this.matchesItemStackFallback(stack);
   }

   public static final Set getSecondaryEntries() {
      return secondaryEntries;
   }



   public static final class PositionState {
      public final BlockPos blockPos;
      public final boolean enabled;

      public PositionState(BlockPos blockPos2, boolean enabled2) {
         this.blockPos = blockPos2;
         this.enabled = enabled2;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

   public static final class PushingThroughState extends NucleusTaskStep {
      public final int count;
      public final Function0 callback;
      public final Function1 handler;
      public final Function1 secondaryHandler;
      public TempleSkipController.PushingThroughState.Phase entry;
      public final CooldownTimer cooldownTimer;
      public final CooldownTimer secondaryCooldownTimer;
      public final CooldownTimer altCooldownTimer;
      public int secondaryCount;
      public int altCount;
      public int fallbackCount;
      public boolean enabled;
      public double amount;
      public RotationHandle secondaryEntry;
      public final HashSet trackedSet;
      public Integer extraCount;
      public int auxCount;
      public final float factor;
      public final float secondaryFactor;
      public float altFactor;
      public Rotation rotation;
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(150, DurationUnit.MILLISECONDS);
      public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(100, DurationUnit.MILLISECONDS);
      public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.MILLISECONDS);
      public static final long FALLBACK_TIMEOUT_DURATION = DurationKt.toDuration(700, DurationUnit.MILLISECONDS);
      public static final long EXTRA_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
      public static final long AUX_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

      public PushingThroughState(int count2, Function0 callback2, Function1 handler2, Function1 secondaryHandler2) {
         super("Pushing through the temple wall (" + count2 + "/2)");
         this.count = count2;
         this.callback = callback2;
         this.handler = handler2;
         this.secondaryHandler = secondaryHandler2;
         this.entry = TempleSkipController.PushingThroughState.Phase.SUMMONING;
         this.cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
         this.secondaryCooldownTimer = new CooldownTimer(FALLBACK_TIMEOUT_DURATION);
         this.altCooldownTimer = new CooldownTimer(ALT_TIMEOUT_DURATION, KotlinStdlib.durationZero(), SECONDARY_TIMEOUT_DURATION, null);
         this.trackedSet = new HashSet();
         this.factor = 135.0F + (float)Random.Default.nextDouble(-4.0, 4.0);
         this.secondaryFactor = (float)Random.Default.nextDouble(75.0, 80.0);
      }

      @Override
      public String getStatusLabel() {
         return this.getStepName() + ": " + this.entry.name().toLowerCase(Locale.ROOT);
      }

      @Override
      public void onStepStart() {
         Iterable intRange = new IntRange(0, 8);
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               int idx = ((Number)item2).intValue();
               if (!TempleSkipController.canHandleTempleSkipSecondary(TempleSkipController.INSTANCE, MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
                  continue;
               }

               obj = (Integer)item2;
               break;
            }

         if (obj == null) {
            this.abortStepWithReset("The fishing rod for the temple skip isn't in your hotbar.");
         } else {
            int index = ((Number)(obj)).intValue();
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, index, "Auto Nucleus Skip", null, 4, null);
            this.secondaryCooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
            this.cooldownTimer.reset();
            Collection trackedSet2 = this.trackedSet;
            intRange = this.resolveItems(4.0);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));

            for (Object item : intRange) {
               Zombie zombie = (Zombie)item;
               list.add(zombie.getId());
            }

            intRange = (List)list;
            CollectionsKt.addAll(trackedSet2, intRange);
            if (!this.trackedSet.isEmpty()) {
               NebulaChatLogger.logText(this.getStepName(), this.trackedSet.size() + " Armadillo out here already, not the player's");
            }

            this.altFactor = this.trackedSet.isEmpty() ? this.secondaryFactor : 0.0F;
         }
      }

      private void updateEntry(TempleSkipController.PushingThroughState.Phase entry2) {
         NebulaChatLogger.logText(this.getStepName(), this.entry + " -> " + entry2 + ", " + this.describeProgress());
         this.entry = entry2;
         this.cooldownTimer.reset();
         this.enabled = false;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         this.amount = player != null ? player.getX() : 0.0;
         this.secondaryCount = 0;
         this.fallbackCount = 0;
      }

      @Override
      public void tickStep() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            BlockPos pos = (BlockPos)this.callback.invoke();
            if (pos == null) {
               this.failStep("Where the Kalhuiki Door Guardian stands isn't known.");
            } else {
               BlockPos pos2 = pos;
               int idx = this.altCount++;
               if (KotlinStdlib.durationCompare(this.cooldownTimer.getElapsedDuration(), AUX_TIMEOUT_DURATION) > 0) {
                  this.failStep("The temple skip got stuck " + this.entry.name().toLowerCase(Locale.ROOT) + ".");
               } else {
                  switch (this.entry) {
                     case SUMMONING:
                        this.updateFactor(this.count == 1 ? this.factor : 90.0F, this.altFactor);
                        if (this.resolveEntity() == null) {
                           this.updateSecondaryCount(6, "Autopet didn't bring out the Armadillo, check its rules for the rod.");
                           return;
                        }

                        this.updateEntry(TempleSkipController.PushingThroughState.Phase.MOUNTING);
                        break;
                     case MOUNTING:
                        if (player2.getVehicle() != null) {
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.RIDING);
                           return;
                        }

                        Entity entity = this.resolveEntity();
                        if (entity == null) {
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.SUMMONING);
                           return;
                        }

                        Entity entity2 = entity;
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null;
                        EntityHitResult entityHitResult2;
                        if (hitResult instanceof EntityHitResult) {
                           EntityHitResult entityHitResult3 = entityHitResult;
                           entityHitResult2 = entityHitResult3.getEntity().position().distanceToSqr(entity2.position()) <= 1.0 ? entityHitResult3 : null;
                        } else {
                           entityHitResult2 = null;
                        }

                        EntityHitResult entityHitResult4 = entityHitResult2;
                        if (entityHitResult4 == null) {
                           this.secondaryEntry = RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new EntityAim(entity2),
                              TempleSkipController.getEntry(),
                              false,
                              4,
                              null
                           );
                           this.rotation = null;
                        }

                        EntityHitResult entityHitResult5 = entityHitResult4;
                        if (entityHitResult4 == null) {
                           EntityHitResult entityHitResult6 = null;
                           Entity entity3 = MinecraftAccessor.getLevel().getEntity(entity2.getId() - 1);
                           if (entity3 == null) {
                              entity3 = entity2;
                           }

                           entityHitResult6 = new EntityHitResult(entity3);
                           EntityHitResult entityHitResult7 = entityHitResult6;
                           entityHitResult5 = KotlinStdlib.durationCompare(this.cooldownTimer.getElapsedDuration(), TIMEOUT_DURATION) > 0 ? entityHitResult7 : null;
                        }

                        EntityHitResult entityHitResult8 = entityHitResult5;
                        if (entityHitResult8 == null || !this.shouldAltCooldown()) {
                           return;
                        }

                        this.secondaryCount++;
                        if (this.secondaryCount > 12) {
                           this.auxCount++;
                           if (this.auxCount > 2) {
                              this.failStep("Couldn't get on the Armadillo.");
                              return;
                           }

                           NebulaChatLogger.logText(
                              this.getStepName(),
                              "The Armadillo at " + PowderMacroLogger.INSTANCE.resolveText(entity2.position()) + " won't be mounted, it isn't the player's"
                           );
                           this.trackedSet.add(entity2.getId());
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.SUMMONING);
                           return;
                        }

                        PlayerInteractionUtil.interactEntityDefault(entityHitResult8, null, 2, null);
                        break;
                     case RIDING:
                        Entity vehicle = player2.getVehicle();
                        if (vehicle == null) {
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.SUMMONING);
                           return;
                        }

                        Entity entity4 = vehicle;
                        boolean flag = this.count == 1 && entity4.getZ() > (double)pos2.getZ() + 0.65;
                        boolean matched = entity4.getX() <= ((Number)this.handler.invoke(pos2)).doubleValue() + 0.8;
                        this.updateSecondaryFactor(this.count != 1 || !flag && matched ? 90.0F : this.factor);
                        this.updateThroughStateSecondary();
                        this.fallbackCount = !flag
                              && entity4.getX() <= ((Number)this.handler.invoke(pos2)).doubleValue() + 0.2
                              && ((this.secondaryEntry != null) && (this.secondaryEntry.isState()))
                           ? this.fallbackCount + 1
                           : 0;
                        if (this.altCount % 5 == 0) {
                           String stepName2 = this.getStepName();
                           String str = "%.2f %.2f %.2f";
                           Object[] objs = new Object[]{entity4.getX(), entity4.getY(), entity4.getZ()};
                           String formatted = String.format(str, objs);
                           boolean matched2 = entity4.onGround();
                           int fallbackCount2 = this.fallbackCount;
                           boolean matched3 = matched2;
                           String text2 = formatted;
                           NebulaChatLogger.logText(
                              stepName2, "Riding at " + text2 + ", on ground " + matched3 + ", into the gap " + flag + ", pressed " + fallbackCount2
                           );
                        }

                        if (this.fallbackCount >= 4) {
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.SWAPPING);
                        }
                        break;
                     case SWAPPING:
                        if (player2.getVehicle() == null) {
                           this.updateEntry(TempleSkipController.PushingThroughState.Phase.WALKING);
                           return;
                        }

                        this.updateSecondaryFactor(90.0F);
                        this.updateSecondaryCount(4, "Autopet didn't swap the Armadillo out, check its rules for the rod.");
                        break;
                     case WALKING:
                        this.updateSecondaryFactor();
                        if (this.count == 1) {
                           this.updateThroughStateSecondary();
                        }

                        if (player2.getX() - this.amount > 0.3) {
                           this.enabled = true;
                        }

                        this.amount = player2.getX();
                        if ((this.enabled || KotlinStdlib.durationCompare(this.cooldownTimer.getElapsedDuration(), EXTRA_TIMEOUT_DURATION) > 0)
                           && player2.getX() <= ((Number)this.secondaryHandler.invoke(pos2)).doubleValue()) {
                           NebulaChatLogger.logText(this.getStepName(), "Through at " + PowderMacroLogger.INSTANCE.resolveText(player2.position()));
                           this.completeStep();
                        }
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            }
         }
      }

      private void updateFactor(float floatVal, float floatVal2) {
         Rotation rotation2 = new Rotation(floatVal, floatVal2);
         Rotation rotation3 = this.rotation;
         if (this.secondaryEntry == null || rotation3 == null || !(Math.abs(rotation3.getYaw() - floatVal) < 0.5F) || !(Math.abs(rotation3.getPitch() - floatVal2) < 0.5F)) {
            this.rotation = rotation2;
            this.secondaryEntry = RotationController.invokeWithDefaults(
               RotationController.INSTANCE, new ExactAim(rotation2), TempleSkipController.getEntry(), false, 4, null
            );
         }
      }

      private void updateSecondaryFactor(float floatVal) {
         this.updateFactor(floatVal, this.secondaryFactor);
         this.updateThroughState();
      }

      private void updateSecondaryFactor() {
         this.updateFactor(90.0F, this.secondaryFactor);
         this.updateThroughState();
      }

      private void updateThroughState() {
         boolean flag = this.altCount % 2 == 0;
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, flag, null, true, 46, null);
      }

      private boolean shouldSecondaryCooldown() {
         return HotbarSlotStack.INSTANCE.isState() && this.secondaryCooldownTimer.hasElapsed(true);
      }

      private boolean shouldAltCooldown() {
         return HotbarSlotStack.INSTANCE.isState() && this.altCooldownTimer.hasElapsed(true);
      }

      private void updateSecondaryCount(int idx, String str) {
         if (this.shouldSecondaryCooldown()) {
            this.secondaryCount++;
            if (this.secondaryCount > idx) {
               this.failStep(str);
            } else {
               String stepName2 = this.getStepName();
               int secondaryCount2 = this.secondaryCount;
               TempleSkipController.PushingThroughState.Phase entry2 = this.entry;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               boolean flag = (player != null ? player.fishing : null) != null;
               TempleSkipController.PushingThroughState.Phase phase = entry2;
               int index = secondaryCount2;
               NebulaChatLogger.logText(stepName2, "Rod click " + index + " in " + phase + ", rod out " + flag);
               InputController.INSTANCE.rightClick();
            }
         }
      }

      private void updateThroughStateSecondary() {
         if (MinecraftAccessor.getPlayer().fishing != null && this.shouldSecondaryCooldown()) {
            NebulaChatLogger.logText(this.getStepName(), "Reeling the rod in while " + this.entry);
            InputController.INSTANCE.rightClick();
         }
      }

      private List resolveItems(double doubleVal) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         AABB bounds = player.getBoundingBox().inflate(doubleVal, 1.0, doubleVal);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         return SequencesKt.toList(
            SequencesKt.filter(SequencesKt.filter(sequence, TempleSkipController.PushingThroughState.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) zombie -> TempleSkipController.PushingThroughState.matchesTrackedSet(this, player, (Zombie) zombie)))
         );
      }

      private Entity resolveEntity() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         List list = this.resolveItems(1.5);
         Iterable iterable = list;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            Zombie zombie = (Zombie)item2;
            if (this.extraCount != null && zombie.getId() == this.extraCount) {
               obj = (Entity)item2;
               break;
            }
         }

         obj = (Zombie)obj;
         if ((Zombie)obj != null) {
            obj = (Entity)obj;
         } else {
            Iterable iterable2 = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable2) {
               Zombie zombie2 = (Zombie)item;
               if (zombie2.distanceToSqr(player) <= 1.0) {
                  list2.add(item);
               }
            }

            Iterable iterable3 = (List)list2;
            Iterator it2 = iterable3.iterator();
            if (!it2.hasNext()) {
               obj = null;
            } else {
               Object item3 = it2.next();
               if (!it2.hasNext()) {
                  obj = (Entity)item3;
               } else {
                  Zombie zombie3 = (Zombie)item3;
                  double distSq = zombie3.distanceToSqr(player);

                  do {
                     Object item4 = it2.next();
                     Zombie zombie4 = (Zombie)item4;
                     double distSq2 = zombie4.distanceToSqr(player);
                     if (Double.compare(distSq, distSq2) > 0) {
                        item3 = item4;
                        distSq = distSq2;
                     }
                  } while (it2.hasNext());

                  obj = (Entity)item3;
               }
            }

            Zombie zombie5 = (Zombie)obj;
            Zombie zombie6;
            if ((Zombie)obj != null) {
               Zombie zombie7 = zombie5;
               this.extraCount = zombie7.getId();
               zombie6 = zombie7;
            } else {
               zombie6 = null;
            }

            obj = zombie6;
         }

         return ((Entity)(obj));
      }

      @Override
      public String describeProgress() {
      Object obj = null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return "";
         } else {
            LocalPlayer player2;
            String str;
            String text2;
            label35: {
               player2 = player;
               obj = this.entry;
               text2 = PowderMacroLogger.INSTANCE.resolveText(player2.position());
               Entity vehicle = player2.getVehicle();
               if (vehicle != null) {
                  Vec3 vec = vehicle.position();
                  if (vec != null) {
                     str = PowderMacroLogger.INSTANCE.resolveText(vec);
                     break label35;
                  }
               }

               str = null;
            }

            String text3;
            label30: {
               Entity entity = this.resolveEntity();
               if (entity != null) {
                  Vec3 vec2 = entity.position();
                  if (vec2 != null) {
                     text3 = PowderMacroLogger.INSTANCE.resolveText(vec2);
                     break label30;
                  }
               }

               text3 = null;
            }

            boolean flag = player2.fishing != null;
            int secondaryCount2 = this.secondaryCount;
            boolean matched = flag;
            String text4 = text3;
            String text5 = str;
            String text6 = text2;
            return obj + ", player " + text6 + ", vehicle " + text5 + ", armadillo " + text4 + ", rod out " + matched + ", clicks " + secondaryCount2;
         }
      }

      @Override
      public void onStepStop() {
         if (this.secondaryEntry != null) {
            this.secondaryEntry.processTarget();
         }

         this.secondaryEntry = null;
         this.rotation = null;
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         HotbarSlotStack.INSTANCE.applyText("Auto Nucleus Skip");
      }

      public static final boolean matchesTrackedSet(TempleSkipController.PushingThroughState pushingThroughState, LocalPlayer player, Zombie zombie) {
         if (zombie.isBaby() && zombie.isInvisible() && !pushingThroughState.trackedSet.contains(zombie.getId())) {
            Iterable passengers = zombie.getPassengers();
            boolean flag;
            if (passengers instanceof Collection && ((Collection)passengers).isEmpty()) {
               flag = true;
            } else {
               label55: {
                  for (Object item : passengers) {
                     Entity entity = (Entity)item;
                     if (!Objects.equals(entity, player)) {
                        flag = false;
                        break label55;
                     }
                  }

                  flag = true;
               }
            }

            if (flag) {
               return true;
            }
         }

         return false;
      }

      

      public static enum Phase {
         SUMMONING,
         MOUNTING,
         RIDING,
         SWAPPING,
         WALKING;

         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      }

      public static final class ActionCallback implements Function1 {
         public static final TempleSkipController.PushingThroughState.ActionCallback INSTANCE = new TempleSkipController.PushingThroughState.ActionCallback();

         public final Boolean resolveFlag(Object obj) {
            return obj instanceof Zombie;
         }

         @Override
         public Object invoke(Object obj) {
            return this.resolveFlag(obj);
         }
      }

   }

   public static enum FirstKind {
      FIRST("Waypoint 1", new Vec3i(4, 10, 65)),
      SECOND("Waypoint 2", new Vec3i(29, -32, 65));

      public final String text;
      public final Vec3i offset;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private FirstKind(String text2, Vec3i offset2) {
         this.text = text2;
         this.offset = offset2;
      }

      public final String getText() {
         return this.text;
      }

      public final BlockPos resolveBlockPos(BlockPos pos) {
         NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
         if (uiState != null) {
            Map uiStatePrimary = uiState.getUiStatePrimary();
            if (uiStatePrimary != null) {
               BlockPos pos2 = (BlockPos)uiStatePrimary.get(this);
               if (pos2 != null) {
                  return pos2;
               }
            }
         }

         return pos != null ? pos.offset(this.offset) : null;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }




}
