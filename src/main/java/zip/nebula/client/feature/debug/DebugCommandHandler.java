package zip.nebula.client.feature.debug;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.network.packet.ModerationPackets.BanwavePacket;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.JsonOps;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ModerationEvents.BanwaveEvent;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafterSettings;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.RiftReturnFeature;
import zip.nebula.client.feature.rift.navigation.RiftReturnSettings;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.nativebridge.WindowFocusBridge;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
@Command(
   name = "nebula debug",
   aliases = {"nebula dev"}
)
public final class DebugCommandHandler {
   public static final DebugCommandHandler INSTANCE = new DebugCommandHandler();

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "inventory status"
   )
   public final void executeInventoryStatus() {
      NebulaChatLogger.processText("Inventory Manager", "running=" + InventoryTaskManager.INSTANCE.isRunning());
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rendersphere"
   )
   public final void executeRendersphere(@Arg("x") double doubleVal, @Arg("y") double doubleVal2, @Arg("z") double doubleVal3, @Arg("radius") double doubleVal4) {
      if (!(Math.abs(doubleVal) <= Double.MAX_VALUE) || !(Math.abs(doubleVal2) <= Double.MAX_VALUE) || !(Math.abs(doubleVal3) <= Double.MAX_VALUE)) {
         NebulaChatLogger.processTextSecondary("RenderSphere", "Coordinates must be finite");
      } else if (Math.abs(doubleVal4) <= Double.MAX_VALUE && !(doubleVal4 <= 0.0)) {
         DebugBoundsOverlay.INSTANCE.applyVec(new Vec3(doubleVal, doubleVal2, doubleVal3), doubleVal4);
         NebulaChatLogger.processTextAlternate("RenderSphere", "Rendering sphere at (" + doubleVal + ", " + doubleVal2 + ", " + doubleVal3 + ") with radius " + doubleVal4);
      } else {
         NebulaChatLogger.processTextSecondary("RenderSphere", "Radius must be finite and > 0");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "craft ecobble"
   )
   public final void executeCraftEcobble(@Arg("amount") int idx) {
      CraftingIngredient craftingIngredient = new CraftingIngredient("Cobblestone", 32);
      CraftingIngredient[] craftingIngredients = new CraftingIngredient[]{null, craftingIngredient, null, craftingIngredient, craftingIngredient, craftingIngredient, null, craftingIngredient, null};
      CraftingRecipe craftingRecipe = new CraftingRecipe("Enchanted Cobblestone", CollectionsKt.listOf(craftingIngredients));
      int index = idx <= 0 ? Integer.MAX_VALUE : idx;
      AutoCrafter.INSTANCE.startCraft(craftingRecipe, new AutoCrafterSettings(index));
      String str = index == Integer.MAX_VALUE ? "until out of ingredients" : index + "x";
      NebulaChatLogger.processText("Debug", "Crafting Enchanted Cobblestone " + str + "...");
   }

   public static final CharSequence computeText(SkyBlockProfileTracker.Stage stage) {
      return stage.name().toLowerCase(Locale.ROOT);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test prince"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestPrince() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_PRINCE, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "arrowrefill status"
   )
   public final void executeArrowrefillStatus() {
      NebulaChatLogger.processText("Arrow Refill", ArrowQuiverRefillTask.INSTANCE.getLabel());
   }

   public static final Unit resolveInventoryManager(String str, int idx, boolean flag) {
      if (flag) {
         NebulaChatLogger.processTextAlternate("Inventory Manager", "Moved name~\"" + str + "\" to hotbar " + idx);
      } else {
         NebulaChatLogger.processTextPrimary("Inventory Manager", "Move name \"" + str + "\" failed");
      }

      return Unit.INSTANCE;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "dump tablist"
   )
   public final void executeDumpTablist() {
      KeyboardHandler keyboardHandler = MinecraftAccessor.getInstance().keyboardHandler;
      List listBuilder = CollectionsKt.createListBuilder();
      KeyboardHandler keyboardHandler2 = keyboardHandler;
      listBuilder.add(TabListManager.INSTANCE.getCurrentHeader());
      listBuilder.addAll(TabListManager.INSTANCE.getCurrentDisplayComponents());
      listBuilder.add(TabListManager.INSTANCE.getCurrentFooter());
      keyboardHandler2.setClipboard(
         KotlinStringUtils.joinToString(CollectionsKt.build(listBuilder), "\n", ((kotlin.jvm.functions.Function1) component -> DebugCommandHandler.resolveTextForComponent((Component) component)))
      );
      NebulaChatLogger.processTextAlternate("Tablist Dump", "Copied tablist to clipboard.");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test gillman"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestGillman() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_GILLMAN, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "vampiresell"
   )
   public final void executeVampiresell() {
      if (!MacroLifecycleManager.INSTANCE.hasState() && !RiftDropSellerTask.INSTANCE.isRunning() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         RiftDropSellerTask.INSTANCE.handleResult(Unit.INSTANCE, new RiftDropSellerTask.Settings(((kotlin.jvm.functions.Function1) str -> DebugCommandHandler.resolveVampireSell((java.lang.String) str))));
         NebulaChatLogger.processText("Vampire Sell", "Debug sell started.");
      } else {
         NebulaChatLogger.processTextSecondary("Vampire Sell", "Requires the Rift and no active macro or sell");
      }
   }

   public static final String resolveLabelForJsonElement(JsonElement jsonElem) {
      return jsonElem.toString();
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "supercraft"
   )
   public final void executeSupercraft(@Arg("amount") int idx, @Join("name") String str) {
      int index = idx <= 0 ? Integer.MAX_VALUE : idx;
      AutoCrafter.INSTANCE.startSupercraft(str, new AutoCrafterSettings(index));
      String text = index == Integer.MAX_VALUE ? "max" : index + "x";
      NebulaChatLogger.processText("Debug", "Supercrafting " + str + " " + text + "...");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "craft stop"
   )
   public final void executeCraftStop() {
      if (!AutoCrafter.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Debug", "Auto Crafter is not running.");
      } else {
         AutoCrafter.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Debug", "Auto Crafter stopped.");
      }
   }

   public static final CharSequence resolveTextForComponent(Component component) {
      if (component != null) {
         String text = component.getString();
         if (text != null) {
            return text;
         }
      }

      return "";
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "testalttab"
   )
   public final void executeTestalttab(@Arg("ticks") int idx) {
      if (idx < 0) {
         NebulaChatLogger.processTextSecondary("Debug", "Ticks must be >= 0");
      } else {
         double value2 = (double)idx / 20.0;
         NebulaChatLogger.processText("Debug", "Bringing window to front in " + idx + " ticks (" + value2 + "s)...");
         TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(idx, ((kotlin.jvm.functions.Function0) DebugCommandHandler::resolveDebug));
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "pickitems"
   )
   public final void executePickitems(@Arg("range") double doubleVal) {
      if (doubleVal <= 0.0) {
         NebulaChatLogger.processTextSecondary("Debug", "Range must be > 0");
      } else {
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         AABB bounds = new AABB(
            vec.x - doubleVal - (double)1,
            vec.y - doubleVal - (double)1,
            vec.z - doubleVal - (double)1,
            vec.x + doubleVal + (double)1,
            vec.y + doubleVal + (double)1,
            vec.z + doubleVal + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toMutableList(
            SequencesKt.filter(SequencesKt.filter(sequence, DebugCommandHandler.ConsumerCallback.INSTANCE), new DebugCommandHandler.ConsumerCallbackPrimary(vec, doubleVal))
         );
         if (list.isEmpty()) {
            NebulaChatLogger.processText("Debug", "No item entities found within " + doubleVal + " blocks.");
         } else {
            int count = list.size();
            NebulaChatLogger.processText("Debug", "Found " + count + " item entities within " + doubleVal + " blocks:");

            for (ItemEntity itemEntity : ((Iterable<ItemEntity>)(list))) {
               String str = "%.1f";
               Object[] objs = new Object[]{itemEntity.distanceTo(MinecraftAccessor.getPlayer())};
               String formatted = String.format(str, objs);
               String text = itemEntity.getItem().getHoverName().getString();
               int count2 = itemEntity.getItem().getCount();
               String text2 = text;
               NebulaChatLogger.processText("Debug", " - " + text2 + " x" + count2 + " (" + formatted + "m)");
            }

            DropsPickerTask.INSTANCE.processTarget(new DropsPickerTask.DropsPickerTarget(list), new DropsPickerTask.DropsPickerSettings(true));
            NebulaChatLogger.processTextAlternate("Debug", "Started DropsPicker for " + list.size() + " items.");
         }
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "skills"
   )
   public final void executeSkills() {
      SnapshotStateMap snapshotStateMap = SkillXpTracker.INSTANCE.getSnapshotStateMap();
      if (snapshotStateMap.isEmpty()) {
         NebulaChatLogger.processText("Skills", "No skill data collected yet.");
      } else {
         NebulaChatLogger.processText("Skills", "--- Skill Tracker Debug (" + snapshotStateMap.size() + " skills) ---");
         Map map = snapshotStateMap;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            SkillXpTracker.CombatOption key = (SkillXpTracker.CombatOption)entry.getKey();
            SkillXpTracker.DataHolder value = (SkillXpTracker.DataHolder)entry.getValue();
            double distancePrimary = value.getDistancePrimary();
            String str;
            if (distancePrimary == -1.0) {
               str = "MAX";
            } else {
               int uiStatePrimary = (int)value.getUiStatePrimary();
               Integer[] indexArray = SkillXpTracker.INSTANCE.getIndexArray();
               int idx = value.getCountPrimary() + 1;
               Integer intVal;
               if ((0 <= idx) && (idx < indexArray.length)) {
                  intVal = indexArray[idx];
               } else {
                  int index = uiStatePrimary;
                  Integer intVal2 = 0;
                  uiStatePrimary = index;
                  intVal = intVal2;
               }

               double value2 = value.getUiStatePrimary() / (value.getUiStatePrimary() + distancePrimary) * (double)100;
               Integer intVal3 = intVal;
               int index2 = uiStatePrimary;
               String text = "%.2f";
               Object[] objs = new Object[]{value2};
               String formatted = String.format(text, objs);
               str = index2 + " / " + intVal3 + " (" + formatted + "%)";
            }

            String text2;
            String text3;
            int index3;
            String text4;
            int index4;
            int index5;
            String text5;
            label57: {
               String text6 = str;
               int count = value.getCount();
               str = "Skills";
               text2 = key.name();
               index3 = value.getCountPrimary();
               text4 = text6;
               index4 = (int)value.getDistanceSecondary();
               index5 = count;
               text5 = value.resolveMax();
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro != null) {
                  MacroBase macroBase = activeMacro;
                  String text7 = text5;
                  int index6 = index4;
                  int index7 = index3;
                  String text8 = text2;
                  String text9 = "Skills";
                  String text10 = macroBase.getSessionStats().getText() + (macroBase.getSessionStats().isState() ? "" : " [PAUSED]");
                  str = text9;
                  text2 = text8;
                  index3 = index7;
                  text4 = text6;
                  index4 = index6;
                  index5 = count;
                  text5 = text7;
                  text3 = text10;
                  if (text10 != null) {
                     break label57;
                  }
               }

               text3 = "no macro";
            }

            String text11 = text3;
            String text12 = text5;
            int index8 = index5;
            int index9 = index4;
            String text13 = text4;
            int index10 = index3;
            NebulaChatLogger.processText(
               str, text2 + " Lv" + index10 + " | " + text13 + " | Session: " + index9 + " XP | " + index8 + "/hr | Next: " + text12 + " | Macro time: " + text11
            );
         }
      }
   }

   private static final boolean matchesBlockPos(BlockPos pos) {
      BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
      return blockState.isAir() || blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty();
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "nearestedge testwalk"
   )
   @Permission({"nebula.dev"})
   public final void executeNearestedgeTestwalk() {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
      if (blockHitResult != null && blockHitResult.getType() == HitResult.Type.BLOCK) {
         Vec3 vec = this.resolveVecForBlockPos(blockHitResult.getBlockPos(), "looked block");
         if (vec != null) {
            Vec3 vec2 = vec;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec2);
            PathTravelModes pathTravelModes = PathfindingEngine.INSTANCE.resolveTravelModes(new PathTravelModes(true));
            WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEAR_END);
            Vec3 vec3 = WorldUtils.centerOf(blockHitResult.getBlockPos());
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               pathTravelModes,
               new PathfindingEngine.Settings(0.25, vec3, walkSettings),
               null,
               8,
               null
            );
            NebulaChatLogger.processText("Debug", "Pathfinding to nearest edge marker.");
         }
      } else {
         NebulaChatLogger.processTextSecondary("Debug", "Look at a block first.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "inventory movemin"
   )
   public final void executeInventoryMovemin(@Arg("hotbarSlot") int idx, @Arg("minStack") int index, @Join("itemId") String str) {
      if (!(0 <= idx) || (idx >= 9)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "hotbarSlot must be 0-8");
      } else if (StringsKt.isBlank(str)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "itemId is empty");
      } else {
         NebulaChatLogger.processText("Inventory Manager", "Queueing move \"" + str + "\" (>=" + index + ") -> hotbar " + idx);
         String[] strs = new String[]{str};
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), idx, index, false, ((kotlin.jvm.functions.Function1) boolVal -> DebugCommandHandler.resolveInventoryManager(str, index, idx, ((java.lang.Boolean) boolVal).booleanValue())), 8, null
         );
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "renderbox"
   )
   public final void executeRenderbox(
      @Arg("x1") int idx,
      @Arg("y1") int index,
      @Arg("z1") int offset,
      @OptionalArg("x2") Integer intVal,
      @OptionalArg("y2") Integer intVal2,
      @OptionalArg("z2") Integer intVal3
   ) {
      BlockPos pos = new BlockPos(idx, index, offset);
      BlockPos pos2 = intVal != null && intVal2 != null && intVal3 != null ? new BlockPos(intVal, intVal2, intVal3) : pos;
      DebugBoundsOverlay.INSTANCE.applyBlockPos(pos, pos2);
      NebulaChatLogger.processTextAlternate("RenderBox", "Rendering box from " + pos + " to " + pos2);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "renderbox reset"
   )
   public final void executeRenderboxReset() {
      DebugBoundsOverlay.INSTANCE.updateState();
      NebulaChatLogger.processTextAlternate("RenderBox", "Disabled render box");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "floodfill"
   )
   @Permission({"nebula.dev"})
   public final void executeFloodfill(@Arg("maxCheckedBlocks") Optional optional) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         NebulaChatLogger.processTextSecondary("FloodFill", "Player is null");
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            NebulaChatLogger.processTextSecondary("FloodFill", "World is null");
         } else {
            ClientLevel level2 = level;
            Integer intVal = (Integer)optional.orElse(30000);
            int idx = intVal != null ? intVal : 30000;
            if (idx <= 0) {
               NebulaChatLogger.processTextSecondary("FloodFill", "maxCheckedBlocks must be > 0");
            } else {
               BlockPos pos = BlockPos.containing(player2.position());
               int index = 1;
               if (!matchesBlockPos(pos)) {
                  BlockState blockState = level2.getBlockState(pos);
                  NebulaChatLogger.processTextSecondary(
                     "FloodFill", "Player position block is collidable: " + pos + " (" + blockState.getBlock().getName().getString() + ")"
                  );
               } else {
                  ArrayDeque arrayDeque = new ArrayDeque();
                  HashSet set = new HashSet();
                  arrayDeque.add(pos);
                  set.add(pos);
                  int index2 = 1;
                  int x = pos.getX();
                  int y = pos.getY();
                  int z = pos.getZ();
                  int x2 = pos.getX();
                  int y2 = pos.getY();
                  int z2 = pos.getZ();
                  boolean flag = false;

                  label83:
                  while (!arrayDeque.isEmpty()) {
                     BlockPos pos2 = (BlockPos)arrayDeque.removeFirst();
                     Iterator it = DebugCommandHandler.EntriesHolder.entries.iterator();

                     while (true) {
                        if (it.hasNext()) {
                           Direction direction = (Direction)it.next();
                           BlockPos pos3 = pos2.relative(direction);
                           int minY = level2.getMinY();
                           int maxY = level2.getMaxY();
                           int y3 = pos3.getY();
                           if ((!(minY <= y3) || (y3 > maxY)) || set.contains(pos3)) {
                              continue;
                           }

                           if (index < idx) {
                              set.add(pos3);
                              index++;
                              if (matchesBlockPos(pos3)) {
                                 arrayDeque.add(pos3);
                                 index2++;
                                 x = Math.min(x, pos3.getX());
                                 y = Math.min(y, pos3.getY());
                                 z = Math.min(z, pos3.getZ());
                                 x2 = Math.max(x2, pos3.getX());
                                 y2 = Math.max(y2, pos3.getY());
                                 z2 = Math.max(z2, pos3.getZ());
                              }
                              continue;
                           }

                           flag = true;
                        }

                        if (flag) {
                           break label83;
                        }
                        break;
                     }
                  }

                  BlockPos pos4 = new BlockPos(x, y, z);
                  BlockPos pos5 = new BlockPos(x2, y2, z2);
                  DebugBoundsOverlay.INSTANCE.applyBlockPos(pos4, pos5);
                  String str = flag ? " (hit limit)" : "";
                  NebulaChatLogger.processTextAlternate(
                     "FloodFill", "Rendering box from " + pos4 + " to " + pos5 + " (" + index2 + " fill blocks, " + index + " checked)" + str
                  );
               }
            }
         }
      }
   }

   private Vec3 resolveVecForBlockPos(BlockPos pos, String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         NebulaChatLogger.processTextSecondary("Debug", "Player is null");
         return null;
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = WorldUtils.closestPointOnBlock(pos, player2.position());
         String text = "(%.3f, %.3f, %.3f)";
         Object[] objs = new Object[]{vec.x, vec.y, vec.z};
         String formatted = String.format(text, objs);
         NebulaChatLogger.processTextAlternate("Debug", "Nearest floor edge for " + str + " " + pos + ": " + formatted + ", rendering 0.05x0.05x0.05 marker");
         DebugBoundsOverlay.INSTANCE.setBounds(WorldUtils.cubeAround(vec, 0.025));
         return vec;
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "craft pickaxe"
   )
   public final void executeCraftPickaxe() {
      CraftingIngredient[] craftingIngredients = new CraftingIngredient[]{
         new CraftingIngredient("Oak Planks"),
         new CraftingIngredient("Oak Planks"),
         new CraftingIngredient("Oak Planks"),
         null,
         new CraftingIngredient("Stick"),
         null,
         null,
         new CraftingIngredient("Stick"),
         null
      };
      CraftingRecipe craftingRecipe = new CraftingRecipe("Wooden Pickaxe", CollectionsKt.listOf(craftingIngredients));
      AutoCrafter.INSTANCE.startCraft(craftingRecipe, new AutoCrafterSettings(1));
      NebulaChatLogger.processText("Debug", "Crafting Wooden Pickaxe...");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "dump blocks"
   )
   @Permission({"nebula.dev"})
   public final void executeDumpBlocks(@Arg("x1") int idx, @Arg("y1") int offset, @Arg("z1") int step, @Arg("x2") int cursor, @Arg("y2") int count, @Arg("z2") int limit) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         NebulaChatLogger.processTextSecondary("Block Dump", "World is null");
      } else {
         ClientLevel level2 = level;
         BlockPos pos = new BlockPos(Math.min(idx, cursor), Math.min(offset, count), Math.min(step, limit));
         BlockPos pos2 = new BlockPos(Math.max(idx, cursor), Math.max(offset, count), Math.max(step, limit));
         int index = 0;
         StringBuilder sb = new StringBuilder();
         NebulaChatLogger.processText("Block Dump", "Blocks from " + pos + " to " + pos2 + ":");

         for (BlockPos pos3 : BlockPos.betweenClosed(pos, pos2)) {
            int x = pos3.getX();
            int y = pos3.getY();
            int z = pos3.getZ();
            Identifier key = BuiltInRegistries.BLOCK.getKey(level2.getBlockState(pos3).getBlock());
            int index2 = z;
            int index3 = y;
            String str = x + " " + index3 + " " + index2 + ": " + key;
            String text = "Block Dump";
            sb.append(str).append('\n');
            NebulaChatLogger.processText(text, str);
            index++;
         }

         MinecraftAccessor.getInstance().keyboardHandler.setClipboard(sb.toString());
         NebulaChatLogger.processTextAlternate("Block Dump", "Dumped " + index + " blocks and copied to clipboard.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "renderchunkbox here"
   )
   @Permission({"nebula.dev"})
   public final void executeRenderchunkboxHere() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         NebulaChatLogger.processTextSecondary("RenderChunkBox", "Player is null");
      } else {
         LocalPlayer player2 = player;
         int idx = player2.chunkPosition().x();
         int index = player2.chunkPosition().z();
         DebugBoundsOverlay.INSTANCE.applyCount(idx, index, idx, index);
         int index2 = idx << 4;
         int index3 = index << 4;
         int index4 = idx + 1 << 4;
         int index5 = index + 1 << 4;
         NebulaChatLogger.processTextAlternate(
            "RenderChunkBox", "Chunk (" + idx + ", " + index + ") | Blocks (" + index2 + ", " + index3 + ") to (" + index4 + ", " + index5 + ")"
         );
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test bankster"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestBankster() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_BANKSTER, false, 2, null);
   }

   public static final Unit resolveVampireSell(String str) {
      NebulaChatLogger.processTextSecondary("Vampire Sell", "Debug sell failed: " + str);
      return Unit.INSTANCE;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test intruder"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestIntruder() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_INTRUDER, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "dump item"
   )
   public final void executeDumpItem() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem != null) {
            ItemStack stack = mainHandItem;
            if (stack.isEmpty()) {
               NebulaChatLogger.processTextSecondary("Item Metadata Copier", "You are not holding an item.");
               return;
            }

            ItemMetadataCopierFeature.INSTANCE.applyItemStack(stack);
            return;
         }
      }

      NebulaChatLogger.processTextSecondary("Item Metadata Copier", "Player is null");
   }

   private String getLabel() {
      return KotlinStringUtils.joinToString(ArrowQuiverRefillTask.FlintOption.getEntries(), ", ", ((kotlin.jvm.functions.Function1) flintOption -> DebugCommandHandler.resolveTextForEntriesHolder((ArrowQuiverRefillTask.FlintOption) flintOption)));
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "headtextures"
   )
   public final void executeHeadtextures(@Arg("range") Optional optional) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         NebulaChatLogger.processTextSecondary("Head Textures", "Player is null");
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            NebulaChatLogger.processTextSecondary("Head Textures", "World is null");
         } else {
            ClientLevel level2 = level;
            Integer intVal = (Integer)optional.orElse(32);
            int idx = intVal != null ? intVal : 32;
            if (idx <= 0) {
               NebulaChatLogger.processTextSecondary("Head Textures", "Range must be > 0");
            } else {
               List list = SequencesKt.toList(
                  SequencesKt.mapNotNull(
                     SequencesKt.mapNotNull(BlockQueryUtil.spherePositions(player2.position(), (double)idx), ((kotlin.jvm.functions.Function1) pos -> DebugCommandHandler.computeSkullBlockEntity(level2, (BlockPos) pos))),
                     ((kotlin.jvm.functions.Function1) skullBlockEntity -> DebugCommandHandler.computeLabel((SkullBlockEntity) skullBlockEntity))
                  )
               );
               if (list.isEmpty()) {
                  NebulaChatLogger.processText("Head Textures", "No textured player head blocks found within " + idx + " blocks.");
               } else {
                  MinecraftAccessor.getInstance()
                     .keyboardHandler
                     .setClipboard(KotlinStringUtils.joinToString(list, "\n"));
                  NebulaChatLogger.processTextAlternate("Head Textures", "Copied " + list.size() + " nearby player head block textures to clipboard.");
               }
            }
         }
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "arrowrefill start"
   )
   public final void executeArrowrefillStart(@Arg("arrowType") Optional optional) {
      if (ArrowQuiverRefillTask.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Arrow Refill", "ArrowRefillService is already running.");
      } else {
         String text = (String)optional.orElse("FLINT");
         ArrowQuiverRefillTask.FlintOption flintOption = this.resolveEntriesHolderForLabel(text);
         if (flintOption == null) {
            NebulaChatLogger.processTextSecondary("Arrow Refill", "Unknown arrow type \"" + text + "\". Valid: " + this.getLabel());
         } else {
            ArrowQuiverRefillTask.FlintOption flintOption2 = flintOption;
            ArrowQuiverRefillTask.INSTANCE
               .applyUnit(
                  Unit.INSTANCE,
                  new ArrowQuiverRefillTask.Settings(flintOption2, ((Runnable) DebugCommandHandler::handleArrowRefill), ((kotlin.jvm.functions.Function1) str -> DebugCommandHandler.resolveArrowRefill((java.lang.String) str)))
               );
            NebulaChatLogger.processText("Arrow Refill", "Debug refill started for " + flintOption2.getLabel() + ".");
         }
      }
   }

   public static final CharSequence resolveTextForEntriesHolder(ArrowQuiverRefillTask.FlintOption flintOption) {
      return flintOption.name().toLowerCase(Locale.ROOT);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "inventory move"
   )
   public final void executeInventoryMove(@Arg("hotbarSlot") int idx, @Join("itemId") String str) {
      if (!(0 <= idx) || (idx >= 9)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "hotbarSlot must be 0-8");
      } else if (StringsKt.isBlank(str)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "itemId is empty");
      } else {
         NebulaChatLogger.processText("Inventory Manager", "Queueing move \"" + str + "\" -> hotbar " + idx);
         String[] strs = new String[]{str};
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), idx, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> DebugCommandHandler.resolveInventoryManagerPrimary(str, idx, ((java.lang.Boolean) boolVal).booleanValue())), 12, null
         );
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test livingcave"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestLivingcave() {
      this.handleLivingCave(RiftWarpDestination.THE_BABA_YAGA, true);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "inventory cancel"
   )
   public final void executeInventoryCancel() {
      if (!InventoryTaskManager.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "Nothing running.");
      } else {
         InventoryTaskManager.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Inventory Manager", "Cancelled.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "renderchunkbox reset"
   )
   @Permission({"nebula.dev"})
   public final void executeRenderchunkboxReset() {
      DebugBoundsOverlay.INSTANCE.updateStateSecondary();
      NebulaChatLogger.processTextAlternate("RenderChunkBox", "Disabled render chunk box");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "logs clear"
   )
   public final void executeLogsClear() {
      NebulaChatLogger.processTextAlternate("DebugLogs", "Cleared " + DebugLogStore.INSTANCE.getCount() + " debug logs older than 10 days");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "dump scoreboard"
   )
   public final void executeDumpScoreboard() {
      TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
      KeyboardHandler keyboardHandler = MinecraftAccessor.getInstance().keyboardHandler;
      StringBuilder sb = new StringBuilder();
      StringBuilder stringBuilder = sb;
      KeyboardHandler keyboardHandler2 = keyboardHandler;
      sb.append(KotlinStringUtils.joinToString(TabListStateTracker.INSTANCE.getItems(), "\n"))
         .append('\n');
      if (nestedState != null) {
         sb.append('\n');
         sb.append("title: " + INSTANCE.resolveLabelForComponent(nestedState.getTitle())).append('\n');
         Iterable lines = nestedState.getLines();

         for (Object item : lines) {
            TabListStateTracker.SidebarLine sidebarLine = (TabListStateTracker.SidebarLine)item;
            stringBuilder.append(INSTANCE.resolveLabelForComponent(sidebarLine.getName()) + " | score: " + INSTANCE.resolveLabelForComponent(sidebarLine.getScore())).append('\n');
         }
      }

      keyboardHandler2.setClipboard(sb.toString());
      NebulaChatLogger.processTextAlternate("Scoreboard Dump", "Copied scoreboard to clipboard.");
   }

   public static final String resolveLabelForFunction(Function1 callback, Object obj) {
      return (String)callback.invoke(obj);
   }

   public static final String computeLabel(SkullBlockEntity skullBlockEntity) {
      ResolvableProfile ownerProfile = skullBlockEntity.getOwnerProfile();
      if (ownerProfile != null) {
         GameProfile gameProfile = ownerProfile.partialProfile();
         if (gameProfile != null) {
            PropertyMap propertyMap = gameProfile.properties();
            if (propertyMap != null) {
               Collection collection = propertyMap.get("textures");
               if (collection != null) {
                  Property property = (Property)CollectionsKt.firstOrNull(collection);
                  if (property != null) {
                     String str = property.value();
                     if (str != null) {
                        String text = str;
                        int x = skullBlockEntity.getBlockPos().getX();
                        int z = skullBlockEntity.getBlockPos().getZ();
                        int y = skullBlockEntity.getBlockPos().getY();
                        return x + " " + y + " " + z + ": " + text;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static final Unit resolveArrowRefill(String str) {
      NebulaChatLogger.processTextSecondary("Arrow Refill", "Debug refill failed: " + str);
      return Unit.INSTANCE;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test babayaga"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestBabayaga() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_BABA_YAGA, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "logs test"
   )
   public final void executeLogsTest() {
      NebulaChatLogger.logText("DebugLogs", "Testing debug messages in separate hud");
      NebulaChatLogger.processTextAlternate("DebugLogs", "Wrote debug message in the hud");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test seventhsin"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestSeventhsin() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_SEVENTH_SIN, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "nearestedge testwalk reset"
   )
   @Permission({"nebula.dev"})
   public final void executeNearestedgeTestwalkReset() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "banwave"
   )
   @Permission({"nebula.dev"})
   public final void executeBanwave() {
      new BanwaveEvent(new BanwavePacket()).postEvent();
      NebulaChatLogger.processTextAlternate("Debug", "Testing banwave handler");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "setlocation"
   )
   @Permission({"nebula.dev"})
   public final void executeSetlocation(@Arg("location") String str) {
      Iterable entries = SkyBlockProfileTracker.Stage.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         SkyBlockProfileTracker.Stage stage2 = (SkyBlockProfileTracker.Stage)item;
         if (StringsKt.equals(stage2.name(), str, true) || StringsKt.equals(stage2.getText(), str, true)) {
            obj = item;
            break;
         }
      }

      obj = (SkyBlockProfileTracker.Stage)obj;
      if ((SkyBlockProfileTracker.Stage)obj == null) {
         NebulaChatLogger.processTextSecondary(
            "Debug",
            "Unknown location \""
               + str
               + "\". Valid: "
               + KotlinStringUtils.joinToString(SkyBlockProfileTracker.Stage.getEntries(), ", ", ((kotlin.jvm.functions.Function1) stage -> DebugCommandHandler.computeText((SkyBlockProfileTracker.Stage) stage)))
         );
      } else {
         SkyBlockProfileTracker.Stage stage3 = (SkyBlockProfileTracker.Stage)obj;
         SkyBlockProfileTracker.INSTANCE.setMini(stage3);
         PathfindingMapCache.INSTANCE.updateMapCacheSafe();
         NebulaChatLogger.processTextAlternate("Debug", "Location set to " + stage3.getSecondaryText() + " (" + stage3.getText() + ")");
      }
   }

   public static final void handleArrowRefill() {
      NebulaChatLogger.processTextAlternate("Arrow Refill", "Debug refill completed.");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "nearestedge block"
   )
   @Permission({"nebula.dev"})
   public final void executeNearestedgeBlock(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
      this.resolveVecForBlockPos(new BlockPos(idx, index, offset), "explicit block");
   }

   public static final Unit onLabel(String str, String str2) {
      LocalPlayer player = MinecraftAccessor.getInstance().player;
      Vec3 vec = player != null ? player.position() : null;
      String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
      Vec3 vec2 = vec;
      DebugLogStore.INSTANCE.resetDebug("RiftReturnTest", "PASS " + str + " " + str2 + " pos=" + vec2 + " area=" + deferred_text);
      NebulaChatLogger.processTextAlternate("RiftReturnTest", "PASS " + str + ": " + str2);
      return Unit.INSTANCE;
   }

   public static final Unit resolveInventoryManagerPrimary(String str, int idx, boolean flag) {
      if (flag) {
         NebulaChatLogger.processTextAlternate("Inventory Manager", "Moved \"" + str + "\" to hotbar " + idx);
      } else {
         NebulaChatLogger.processTextPrimary("Inventory Manager", "Move \"" + str + "\" failed");
      }

      return Unit.INSTANCE;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rendersphere reset"
   )
   public final void executeRendersphereReset() {
      DebugBoundsOverlay.INSTANCE.updateStatePrimary();
      NebulaChatLogger.processTextAlternate("RenderSphere", "Disabled render sphere");
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "rift return test gooey"
   )
   @Permission({"nebula.beta"})
   public final void executeRiftReturnTestGooey() {
      processDebugCommandHandler(this, RiftWarpDestination.THE_GOOEY, false, 2, null);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "vampiresell stop"
   )
   public final void executeVampiresellStop() {
      if (!RiftDropSellerTask.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Vampire Sell", "VampireSellService is not running.");
      } else {
         RiftDropSellerTask.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Vampire Sell", "VampireSellService stopped.");
      }
   }

   private String resolveLabelForComponent(Component component) {
      final kotlin.jvm.functions.Function1 captured1 = jsonElem -> DebugCommandHandler.resolveLabelForJsonElement((com.google.gson.JsonElement) jsonElem);
      return (String)ComponentSerialization.CODEC
         .encodeStart(JsonOps.INSTANCE, component)
         .result()
         .map(((java.util.function.Function) arg -> DebugCommandHandler.resolveLabelForFunction(captured1, arg)))
         .orElse(component.getString());
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "arrowrefill stop"
   )
   public final void executeArrowrefillStop() {
      if (!ArrowQuiverRefillTask.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Arrow Refill", "ArrowRefillService is not running.");
      } else {
         ArrowQuiverRefillTask.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Arrow Refill", "ArrowRefillService stopped.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "profit"
   )
   public final void executeProfit() {
      Iterable iterable = StringsKt.lines(LootValueTracker.INSTANCE.getLabel());

      for (Object item : iterable) {
         String str = (String)item;
         NebulaChatLogger.processText("Profit", str);
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "pickitems stop"
   )
   public final void executePickitemsStop() {
      if (!DropsPickerTask.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Debug", "DropsPicker is not running.");
      } else {
         DropsPickerTask.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Debug", "DropsPicker stopped.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "renderchunkbox"
   )
   @Permission({"nebula.dev"})
   public final void executeRenderchunkbox(@Arg("minChunkX") int idx, @Arg("minChunkZ") int offset, @Arg("maxChunkX") int step, @Arg("maxChunkZ") int cursor) {
      DebugBoundsOverlay.INSTANCE.applyCount(idx, offset, step, cursor);
      int index = idx << 4;
      int index2 = offset << 4;
      int index3 = step + 1 << 4;
      int index4 = cursor + 1 << 4;
      NebulaChatLogger.processTextAlternate("RenderChunkBox", "Chunks (" + idx + ", " + offset + ") to (" + step + ", " + cursor + ")");
      ChunkPos chunkPos = MinecraftAccessor.getPlayer().chunkPosition();
      NebulaChatLogger.processText("RenderChunkBox", "Blocks (" + index + ", " + index2 + ") to (" + index3 + ", " + index4 + ") | Player chunk: " + chunkPos);
   }

   public static void processDebugCommandHandler(DebugCommandHandler debugCommandHandler, RiftWarpDestination riftWarpDestination, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      debugCommandHandler.handleLivingCave(riftWarpDestination, flag);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "inventory movename"
   )
   public final void executeInventoryMovename(@Arg("hotbarSlot") int idx, @Join("itemName") String str) {
      if (!(0 <= idx) || (idx >= 9)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "hotbarSlot must be 0-8");
      } else if (StringsKt.isBlank(str)) {
         NebulaChatLogger.processTextSecondary("Inventory Manager", "itemName is empty");
      } else {
         NebulaChatLogger.processText("Inventory Manager", "Queueing move name \"" + str + "\" -> hotbar " + idx);
         String[] strs = new String[]{str};
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ByName(strs), idx, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> DebugCommandHandler.resolveInventoryManager(str, idx, ((java.lang.Boolean) boolVal).booleanValue())), 12, null
         );
      }
   }

   public static final Unit onLabelPrimary(String str, String str2) {
      LocalPlayer player = MinecraftAccessor.getInstance().player;
      Vec3 vec = player != null ? player.position() : null;
      String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
      Vec3 vec2 = vec;
      DebugLogStore.INSTANCE.resetDebug("RiftReturnTest", "FAIL " + str + " " + str2 + " pos=" + vec2 + " area=" + deferred_text);
      NebulaChatLogger.processTextSecondary("RiftReturnTest", "FAIL " + str + ": " + str2);
      return Unit.INSTANCE;
   }

   public static final Unit resolveInventoryManager(String str, int idx, int index, boolean flag) {
      if (flag) {
         NebulaChatLogger.processTextAlternate("Inventory Manager", "Moved \"" + str + "\" (>=" + idx + ") to hotbar " + index);
      } else {
         NebulaChatLogger.processTextPrimary("Inventory Manager", "Move \"" + str + "\" (>=" + idx + ") failed");
      }

      return Unit.INSTANCE;
   }

   private void handleLivingCave(RiftWarpDestination riftWarpDestination, boolean flag) {
      String text = flag ? "Living Cave via " + riftWarpDestination.getLabel() : riftWarpDestination.getLabel();
      if (!MacroLifecycleManager.INSTANCE.hasState()
         && !PathfindingEngine.INSTANCE.hasPathfindingEngine()
         && !RiftReturnFeature.INSTANCE.isRunning()
         && MinecraftAccessor.getInstance().level != null
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         LocalPlayer player = MinecraftAccessor.getInstance().player;
         Vec3 vec = player != null ? player.position() : null;
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         Vec3 vec2 = vec;
         DebugLogStore.INSTANCE.resetDebug("RiftReturnTest", "BEGIN " + text + " pos=" + vec2 + " area=" + deferred_text);
         RiftReturnFeature.INSTANCE
            .handleRiftWarpDestination(riftWarpDestination, new RiftReturnSettings(((kotlin.jvm.functions.Function1) str -> DebugCommandHandler.onLabel(text, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) str -> DebugCommandHandler.onLabelPrimary(text, (java.lang.String) str)), flag));
      } else {
         NebulaChatLogger.processTextSecondary("RiftReturnTest", "Requires the Rift and no active macro/navigation");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "logs folder"
   )
   public final void executeLogsFolder() {
      DebugLogStore.INSTANCE.processTargetPrimary();
      Util.getPlatform().openFile(DebugLogStore.INSTANCE.getDebugLogs());
   }

   public static final SkullBlockEntity computeSkullBlockEntity(ClientLevel level, BlockPos pos) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      return blockEntity instanceof SkullBlockEntity ? (SkullBlockEntity)blockEntity : null;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "nearestedge"
   )
   @Permission({"nebula.dev"})
   public final void executeNearestedge() {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
      if (blockHitResult != null && blockHitResult.getType() == HitResult.Type.BLOCK) {
         this.resolveVecForBlockPos(blockHitResult.getBlockPos(), "looked block");
      } else {
         NebulaChatLogger.processTextSecondary("Debug", "Look at a block first.");
      }
   }

   private ArrowQuiverRefillTask.FlintOption resolveEntriesHolderForLabel(String str) {
      Iterable entries = ArrowQuiverRefillTask.FlintOption.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         ArrowQuiverRefillTask.FlintOption flintOption = (ArrowQuiverRefillTask.FlintOption)item;
         if (StringsKt.equals(flintOption.name(), str, true) || StringsKt.equals(flintOption.getLabel(), str, true)) {
            obj = item;
            break;
         }
      }

      return (ArrowQuiverRefillTask.FlintOption)obj;
   }

   public static final Unit resolveDebug() {
      NebulaChatLogger.processText("Debug", "Firing bringWindowToFront now!");
      WindowFocusBridge.INSTANCE.bringWindowToFront();
      return Unit.INSTANCE;
   }

   public static final class ConsumerCallback implements Function1 {
      public static final DebugCommandHandler.ConsumerCallback INSTANCE = new DebugCommandHandler.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ItemEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class EntriesHolder {
      public static final EnumEntries entries = EnumEntriesKt.enumEntries(Direction.values());
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackPrimary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }
}
