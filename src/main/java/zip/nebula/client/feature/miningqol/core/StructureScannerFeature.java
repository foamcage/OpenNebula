package zip.nebula.client.feature.miningqol.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.GetStructuresEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsConstants;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AddServerStructurePacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.GetServerStructuresPacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
@Command(
   name = "nebula structurescanner"
)
public final class StructureScannerFeature implements FeatureBase {
   public static final StructureScannerFeature INSTANCE = new StructureScannerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory structureScannerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Structure Scanner", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Structure Scanner",
      "Detect Crystal Hollows structures from loaded blocks, nearby entities, and the current area",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting showWaypointsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Waypoints", null, ((kotlin.jvm.functions.Function0) StructureScannerFeature::shouldStructureScannerFast), null, 20, null
   );
   public static final ToggleSetting announceDetectionsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Announce Detections", null, ((kotlin.jvm.functions.Function0) StructureScannerFeature::shouldStructureScannerNow), null, 20, null
   );
   public static final ToggleSetting shareStructuresSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Share Structures",
      "Share found structures with Nebula users in the same lobby and load the ones they found, marked (S)",
      ((kotlin.jvm.functions.Function0) StructureScannerFeature::shouldStructureScannerSafe),
      null,
      16,
      null
   );
   public static final OrderableMultiSelectSetting selectedStructuresDelegate;
   public static final StructureScannerFeature.StructureBlockMatcher structureBlockMatcher;
   public static final StructureScannerFeature.StructureBlockMatcher activeStructureBlockMatcher;
   public static final StructureScannerFeature.StructureBlockMatcher currentStructureBlockMatcher;
   public static final StructureScannerFeature.StructureBlockMatcher primaryStructureBlockMatcher;
   public static final StructureScannerFeature.StructureBlockMatcher secondaryStructureBlockMatcher;
   public static final StructureScannerFeature.StructureBlockMatcher cachedStructureBlockMatcher;
   public static final List ITEMS;
   public static final Map ENTRIES_BY_KEY;
   public static final List ACTIVE_ITEMS;
   public static final List CURRENT_ITEMS;
   public static final ConcurrentLinkedQueue pendingQueue;
   public static final HashSet visitedSet;
   public static boolean active;
   public static String label;
   public static String activeLabel;
   public static int counter;
   public static final BoundingBox boundingBox;
   public static final BoundingBox activeBoundingBox;
   public static final Set TRACKED_SET;
   public static boolean currentActive;

   private boolean canChunk(LevelChunk levelChunk, BlockPos pos, StructureScannerFeature.StructureBlueprint structureBlueprint) {
      if (pos.getY() >= boundingBox.minY() && pos.getY() + CollectionsKt.getLastIndex(structureBlueprint.getItems()) <= boundingBox.maxY()) {
         MutableBlockPos mutableBlockPos = new MutableBlockPos();
         Iterator it = structureBlueprint.getItems().iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            StructureScannerFeature.StructureBlockMatcher structureBlockMatcher2 = (StructureScannerFeature.StructureBlockMatcher)it.next();
            mutableBlockPos.set(pos.getX(), pos.getY() + index, pos.getZ());
            if (!structureBlockMatcher2.matchesBlockStateSerializer(levelChunk.getBlockState(mutableBlockPos))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private StructureScannerFeature.DetectedStructure resolveDetectedStructure(StructureScannerFeature.CrystalStructureType crystalStructureType, BlockPos pos, StructureScannerFeature.DetectionSource detectionSource) {
      Object obj = null;
      if (crystalStructureType != StructureScannerFeature.CrystalStructureType.FAIRY_GROTTO || !activeBoundingBox.isInside(pos)) {
         Iterable iterable = CURRENT_ITEMS;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object item = it.next();
               StructureScannerFeature.IgnoredDetection ignoredDetection = (StructureScannerFeature.IgnoredDetection)item;
               if (ignoredDetection.getStructure() == crystalStructureType && INSTANCE.computeCrystalStructureType(crystalStructureType, ignoredDetection.getPosition(), pos)) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            Iterable iterable2 = ACTIVE_ITEMS;
            Iterator it2 = iterable2.iterator();

            obj = null;
            while (it2.hasNext()) {

               Object item2 = it2.next();
               StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item2;
               if (detectedStructure.getCrystalStructureType() == crystalStructureType && INSTANCE.computeCrystalStructureType(crystalStructureType, detectedStructure.getTargetPos(), pos)) {
                  obj = item2;
                  break;
               }
            }

            StructureScannerFeature.DetectedStructure detectedStructure2 = (StructureScannerFeature.DetectedStructure)obj;
            if (detectedStructure2 != null) {
               if (detectionSource.compareTo(detectedStructure2.getDetectionSource()) > 0) {
                  detectedStructure2.setTargetPos(pos);
                  detectedStructure2.setDetectionSource(detectionSource);
               }

               return detectedStructure2;
            }

            StructureScannerFeature.DetectedStructure detectedStructure3 = new StructureScannerFeature.DetectedStructure(crystalStructureType, pos, detectionSource);
            ACTIVE_ITEMS.add(detectedStructure3);
            if (this.getEnabled() && this.getAnnounceDetections() && detectionSource != StructureScannerFeature.DetectionSource.REMOTE && this.matchesCrystalStructureType(crystalStructureType)) {
               ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
               String label2 = crystalStructureType.getLabel();
               int x = pos.getX();
               int z = pos.getZ();
               int y = pos.getY();
               int idx = x;
               String str = label2;
               chatComponentBuilder.setText("Structure Scanner: Found " + str + " at " + idx + ", " + y + ", " + z + " ");
               chatComponentBuilder.setColor(Color.GREEN);
               ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
               chatComponentBuilder2.setText("[IGNORE]");
               chatComponentBuilder2.setColor(Color.RED);
               chatComponentBuilder2.setBold(true);
               String text = crystalStructureType.name();
               int x2 = pos.getX();
               int z2 = pos.getZ();
               int y2 = pos.getY();
               int index = x2;
               String text2 = text;
               chatComponentBuilder2.setClickEvent(new RunCommand("/nebula structurescanner ignore " + text2 + " " + index + " " + y2 + " " + z2));
               chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Hide this waypoint until you leave the lobby")));
               chatComponentBuilder.append(chatComponentBuilder2);
               NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
            }

            return detectedStructure3;
         }
      }

      return null;
   }

   private void updateStructureScanner() {
      String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
      if (this.getShareStructures() && SkyBlockProfileTracker.INSTANCE.isAltActive() && text.length() != 0 && !Objects.equals(text, label)) {
         if (BackendConnectionManager.INSTANCE.isBackendConnected()) {
            label = text;
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new GetServerStructuresPacket(text));
         }
      }
   }

   private boolean matchesCrystalStructureType(StructureScannerFeature.CrystalStructureType crystalStructureType) {
      return ArraysKt.contains(this.getSelectedStructures(), crystalStructureType.ordinal());
   }

   private void handleBlockPos(BlockPos pos) {
      if (boundingBox.isInside(pos)) {
         StructureScannerFeature.DetectedStructure detectedStructure = this.resolveDetectedStructure(StructureScannerFeature.CrystalStructureType.FAIRY_GROTTO, pos, StructureScannerFeature.DetectionSource.BLOCK);
         if (detectedStructure != null) {
            detectedStructure.recordBlockPos(pos, counter);
         }
      }
   }

   private boolean canBlockPos(BlockPos pos) {
      ChunkPos chunkPos = ChunkPos.containing(pos);
      int idx = chunkPos.x() - 2;
      int index = chunkPos.x() + 2;
      for (; idx <= index; idx++) {
            int index2 = chunkPos.z() - 2;
            int index3 = chunkPos.z() + 2;
            for (; index2 <= index3; index2++) {
                  ChunkPos chunkPos2 = new ChunkPos(idx, index2);
                  if (this.canChunkPos(chunkPos2) && !visitedSet.contains(chunkPos2.pack())) {
                     return false;
                  }

            }

      }

      return true;
   }

   public static final void handleGetStructuresEvent(GetStructuresEvent getStructuresEvent) {
      GetServerStructuresPacket packet = getStructuresEvent.getPacket();
      if (INSTANCE.shouldStructureScanner() && INSTANCE.getShareStructures() && INSTANCE.isStructureScanner() && SkyBlockProfileTracker.INSTANCE.isAltActive()) {
         if (Objects.equals(packet.getServerId(), SkyBlockProfileTracker.INSTANCE.getTEXT())) {
            activeLabel = packet.getServerId();
            Map structures = packet.getStructures();

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(structures.entrySet()))) {
               String key = (String)entry.getKey();
               String value = (String)entry.getValue();
               INSTANCE.handleText(key, value);
            }

            Iterable iterable = ACTIVE_ITEMS;
            int idx;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               idx = 0;
            } else {
               int index = 0;

               for (Object item : iterable) {
                  StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
                  if (detectedStructure.getDetectionSource() == StructureScannerFeature.DetectionSource.REMOTE && INSTANCE.matchesCrystalStructureType(detectedStructure.getCrystalStructureType())) {
                     if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               idx = index;
            }

            int index2 = idx;
            int count = packet.getStructures().size();
            Map structures2 = packet.getStructures();
            String serverId = packet.getServerId();
            int index3 = count;
            NebulaChatLogger.logText("Structure Scanner", "Received " + index3 + " shared structures for " + serverId + ": " + structures2);
            if (INSTANCE.getEnabled() && INSTANCE.getAnnounceDetections() && index2 > 0) {
               NebulaChatLogger.processTextAlternate("Structure Scanner", "Loaded " + index2 + " shared structures for this lobby");
            }
         }
      }
   }


   private boolean shouldStructureScanner() {
      return this.getEnabled() || currentActive;
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "ignore"
   )
   public final void executeIgnore(@Arg("structure") String str, @Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
      Iterable entries = StructureScannerFeature.CrystalStructureType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            StructureScannerFeature.CrystalStructureType crystalStructureType = (StructureScannerFeature.CrystalStructureType)item2;
            if (!StringsKt.equals(crystalStructureType.name(), str, true)) {
               continue;
            }

            obj = item2;
            break;
         }

      obj = (StructureScannerFeature.CrystalStructureType)obj;
      if ((StructureScannerFeature.CrystalStructureType)obj == null) {
         NebulaChatLogger.processTextSecondary("Structure Scanner", "Unknown structure");
      } else {
         StructureScannerFeature.CrystalStructureType crystalStructureType2 = (StructureScannerFeature.CrystalStructureType)obj;
         BlockPos pos = new BlockPos(idx, index, offset);
         Iterable iterable = ACTIVE_ITEMS;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
            if (detectedStructure.getCrystalStructureType() == crystalStructureType2) {
               list.add(item);
            }
         }

         Iterable iterable2 = (List)list;
         Iterator it2 = iterable2.iterator();
         if (!it2.hasNext()) {
            obj = null;
         } else {
            Object item3 = it2.next();
            if (!it2.hasNext()) {
               obj = item3;
            } else {
               StructureScannerFeature.DetectedStructure detectedStructure2 = (StructureScannerFeature.DetectedStructure)item3;
               double distSq = WorldUtils.centerOf(detectedStructure2.getTargetPos()).distanceToSqr(WorldUtils.centerOf(pos));

               do {
                  Object item4 = it2.next();
                  StructureScannerFeature.DetectedStructure detectedStructure3 = (StructureScannerFeature.DetectedStructure)item4;
                  double distSq2 = WorldUtils.centerOf(detectedStructure3.getTargetPos()).distanceToSqr(WorldUtils.centerOf(pos));
                  if (Double.compare(distSq, distSq2) > 0) {
                     item3 = item4;
                     distSq = distSq2;
                  }
               } while (it2.hasNext());

               obj = item3;
            }
         }

         StructureScannerFeature.DetectedStructure detectedStructure4 = (StructureScannerFeature.DetectedStructure)obj;
         if (detectedStructure4 != null) {
            StructureScannerFeature.DetectedStructure detectedStructure5 = INSTANCE.computeCrystalStructureType(crystalStructureType2, detectedStructure4.getTargetPos(), pos) ? detectedStructure4 : null;
            if (detectedStructure5 != null) {
               ACTIVE_ITEMS.remove(detectedStructure5);
               CURRENT_ITEMS.add(new StructureScannerFeature.IgnoredDetection(crystalStructureType2, detectedStructure5.getTargetPos()));
               NebulaChatLogger.processTextAlternate("Structure Scanner", "Ignored " + crystalStructureType2.getLabel() + " for this lobby");
               return;
            }
         }

         NebulaChatLogger.processTextSecondary("Structure Scanner", "That waypoint is no longer active");
      }
   }


   public static final String formatText(String str) {
      return StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
   }


   public final BlockPos resolveBlockPos(String str) {
      Iterable iterable = ACTIVE_ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
         if (StringsKt.equals(detectedStructure.getCrystalStructureType().getLabel(), str, true)) {
            list.add(item);
         }
      }

      iterable = (List)list;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            StructureScannerFeature.DetectedStructure detectedStructure2 = (StructureScannerFeature.DetectedStructure)item2;
            Comparable detectionSource = detectedStructure2.getDetectionSource();

            do {
               Object item3 = it.next();
               StructureScannerFeature.DetectedStructure detectedStructure3 = (StructureScannerFeature.DetectedStructure)item3;
               Comparable detectionSource2 = detectedStructure3.getDetectionSource();
               if (detectionSource.compareTo(detectionSource2) < 0) {
                  item2 = item3;
                  detectionSource = detectionSource2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      StructureScannerFeature.DetectedStructure detectedStructure4 = (StructureScannerFeature.DetectedStructure)obj;
      return detectedStructure4 != null ? detectedStructure4.getTargetPos() : null;
   }


   private boolean getShowWaypoints() {
      return (Boolean)showWaypointsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final BlockPos getBlockPos() {
      Iterable iterable = ACTIVE_ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
         if (detectedStructure.getCrystalStructureType() == StructureScannerFeature.CrystalStructureType.JUNGLE_TEMPLE) {
            list.add(item);
         }
      }

      iterable = (List)list;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            StructureScannerFeature.DetectedStructure detectedStructure2 = (StructureScannerFeature.DetectedStructure)item2;
            Comparable detectionSource = detectedStructure2.getDetectionSource();

            do {
               Object item3 = it.next();
               StructureScannerFeature.DetectedStructure detectedStructure3 = (StructureScannerFeature.DetectedStructure)item3;
               Comparable detectionSource2 = detectedStructure3.getDetectionSource();
               if (detectionSource.compareTo(detectionSource2) < 0) {
                  item2 = item3;
                  detectionSource = detectionSource2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      obj = (StructureScannerFeature.DetectedStructure)obj;
      if ((StructureScannerFeature.DetectedStructure)obj == null) {
         return null;
      } else {
         StructureScannerFeature.DetectedStructure detectedStructure4 = (StructureScannerFeature.DetectedStructure)obj;

         return switch (detectedStructure4.getDetectionSource()) {
            case AREA -> null;
            case ENTITY -> detectedStructure4.getTargetPos().offset(CrystalHollowsConstants.getJUNGLE_TEMPLE_ENTITY_OFFSET());
            case REMOTE, BLOCK -> detectedStructure4.getTargetPos().offset(CrystalHollowsConstants.getJUNGLE_TEMPLE_BLOCK_OFFSET());
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   public static final boolean matchesBlockStateSerializer(BlockState blockState) {
      return TRACKED_SET.contains(blockState.getBlock());
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final void setCurrentActive(boolean flag) {
      currentActive = flag;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && this.getShowWaypoints() && this.isStructureScanner()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(player, render3DEvent.getTickDelta());
            if (vec != null) {
               Vec3 vec2 = vec;

               for (StructureScannerFeature.DetectedStructure detectedStructure : ((Iterable<StructureScannerFeature.DetectedStructure>)(ACTIVE_ITEMS))) {
                  StructureScannerFeature.CrystalStructureType crystalStructureType = detectedStructure.getCrystalStructureType();
                  if (this.matchesCrystalStructureType(crystalStructureType)) {
                     Vec3 vec3 = WorldUtils.centerOf(detectedStructure.getTargetPos()).add(0.0, 1.0, 0.0);
                     double value = NebulaRuntime.computeDistance(vec3.distanceTo(vec2), 1);
                     Integer detectedStructure2 = detectedStructure.getDetectedStructure();
                     String str;
                     if (detectedStructure2 != null) {
                        int idx = detectedStructure2.intValue();
                        str = " (" + idx + ")";
                     } else {
                        str = null;
                     }

                     if (str == null) {
                        str = "";
                     }

                     String text = str;
                     String text2 = detectedStructure.getDetectionSource() == StructureScannerFeature.DetectionSource.REMOTE ? " (S)" : "";
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        vec3,
                        NebulaChatLogger.resolveLabelComponent(crystalStructureType.getLabel() + text + text2 + " \u00a7f" + value + "m"),
                        crystalStructureType.getColor(),
                        false,
                        this.resolveStructureScanner(value),
                        false,
                        0.0F,
                        null,
                        224,
                        null
                     );
                  }
               }

               return;
            }
         }
      }
   }

   private void updateStructureScannerNow() {
      long nowNanos = System.nanoTime();

      do {
         LevelChunk levelChunk = (LevelChunk)pendingQueue.poll();
         if (levelChunk == null) {
            return;
         }

         LevelChunk levelChunk2 = levelChunk;
         this.handleChunk(levelChunk2);
         if (visitedSet.add(levelChunk2.getPos().pack())) {
            this.handleChunkNow(levelChunk2);
         }
      } while (System.nanoTime() - nowNanos < KotlinReflectBridge.Duration_getInWholeNanoseconds_impl(DurationKt.toDuration(5, DurationUnit.MILLISECONDS)));
   }

   public static final boolean matchesVisitedSet(HashSet set, BlockState blockState) {
      return set.contains(blockState.getBlock());
   }

   private void updateStructureScannerSafe() {
      Sequence sequence = MobHeadTextureUtil.getSequence();

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         Entity entity = (Entity)item;
         if (!(entity instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(entity instanceof Player ? (Player)entity : null))) {
            String[] strs = new String[]{entity.getName().getString(), null, null};
            Component customName = entity.getCustomName();
            strs[1] = customName != null ? customName.getString() : null;
            strs[2] = entity.getDisplayName().getString();
            Sequence sequence2 = SequencesKt.sequenceOf(strs);
            Sequence sequence3 = SequencesKt.map(SequencesKt.filterNotNull(sequence2), ((kotlin.jvm.functions.Function1) str -> StructureScannerFeature.formatText((java.lang.String) str)));
            StructureScannerFeature.CrystalStructureType.CompanionHandler Companion = StructureScannerFeature.CrystalStructureType.Companion;
            Iterator it = sequence3.iterator();

            StructureScannerFeature.CrystalStructureType crystalStructureType;
            crystalStructureType = null;
            while (it.hasNext()) {

               String text = (String)it.next();
               StructureScannerFeature.CrystalStructureType crystalStructureType2 = Companion.resolveCrystalStructureType(text);
               if (crystalStructureType2 != null) {
                  crystalStructureType = crystalStructureType2;
                  break;
               }
            }

            if (crystalStructureType != null) {
               StructureScannerFeature.CrystalStructureType crystalStructureType3 = crystalStructureType;
               INSTANCE.resolveDetectedStructure(crystalStructureType3, entity.blockPosition(), StructureScannerFeature.DetectionSource.ENTITY);
            }
         }
      }
   }

   private boolean isStructureScanner() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
   }

   private double resolveStructureScanner(double doubleVal) {
      return RangesKt.coerceIn(doubleVal / 18.0, 0.75, 14.0);
   }

   private void handleText(String str, String str2) {
      StructureScannerFeature.DetectedStructure detectedStructure = null;
      boolean flag = false;
      Iterable entries = StructureScannerFeature.CrystalStructureType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            StructureScannerFeature.CrystalStructureType crystalStructureType = (StructureScannerFeature.CrystalStructureType)item2;
            if (!Objects.equals(crystalStructureType.name(), KotlinReflectBridge.StringsKt_substringBefore$default_2(str, '@', null, 2, null))) {
               continue;
            }

            obj = item2;
            break;
         }

      obj = (StructureScannerFeature.CrystalStructureType)obj;
      if ((StructureScannerFeature.CrystalStructureType)obj != null) {
         StructureScannerFeature.CrystalStructureType crystalStructureType2 = (StructureScannerFeature.CrystalStructureType)obj;
         obj = str2;
         char[] chs = new char[]{','};
         entries = KotlinReflectBridge.StringsKt_split$default_2((CharSequence)obj, chs, false, 0, 6, null);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

         for (Object item : entries) {
            String text = (String)item;
            obj = StringsKt.toLongOrNull(text);
            if (obj == null) {
               return;
            }

            list.add(obj);
         }

         List list2 = (List)list;
         if (list2.size() >= 3) {
            BlockPos pos = new BlockPos(
               (int)((Number)list2.get(0)).longValue(), (int)((Number)list2.get(1)).longValue(), (int)((Number)list2.get(2)).longValue()
            );
            if (boundingBox.isInside(pos)) {
               obj = (Long)CollectionsKt.getOrNull(list2, 3);
               Integer intVal = obj != null ? (int)((Number)(obj)).longValue() : null;
               obj = this.resolveDetectedStructure(crystalStructureType2, pos, StructureScannerFeature.DetectionSource.REMOTE);
               if (obj != null) {
                  label70: {
                     detectedStructure = (StructureScannerFeature.DetectedStructure)obj;
                     if (detectedStructure.getDetectionSource() == StructureScannerFeature.DetectionSource.REMOTE) {
                        int idx = intVal != null ? intVal : 0;
                        Integer count = detectedStructure.getCount();
                        if (idx > (count != null ? count : 0)) {
                           flag = true;
                           break label70;
                        }
                     }

                     flag = false;
                  }

                  boolean matched = flag;
                  if (detectedStructure.getSharedState() == null || matched) {
                     if (detectedStructure.getDetectionSource() == StructureScannerFeature.DetectionSource.REMOTE) {
                        detectedStructure.setTargetPos(pos);
                        detectedStructure.setCount(intVal);
                     }

                     detectedStructure.setLabel(str);
                     detectedStructure.setSharedState(new StructureScannerFeature.SharedState(pos, intVal));
                  }
               }
            }
         }
      }
   }

   private StructureScannerFeature.StructureBlockMatcher resolveStructureBlockMatcher(TagKey tagKey) {
      return new StructureScannerFeature.StructureBlockMatcher(tagKey);
   }

   private boolean canChunkPos(ChunkPos chunkPos) {
      return boundingBox.intersects(chunkPos.getMinBlockX(), chunkPos.getMinBlockZ(), chunkPos.getMinBlockX() + 15, chunkPos.getMinBlockZ() + 15);
   }


   private void handleChunk(LevelChunk levelChunk) {
      Iterable iterable = ACTIVE_ITEMS;
      int idx = 0;

      for (Object item : iterable) {
         StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
         detectedStructure.handleChunkPos(levelChunk.getPos(), counter);
      }

      LevelChunkSection[] sections = levelChunk.getSections();
      idx = 0;

      for (int i = sections.length; idx < i; idx++) {
         LevelChunkSection levelChunkSection = sections[idx];
         LevelChunkSection levelChunkSection2 = levelChunkSection;
         if (!levelChunkSection.hasOnlyAir() && levelChunkSection.maybeHas(((java.util.function.Predicate) blockState -> StructureScannerFeature.matchesBlockStateSerializer((BlockState) blockState)))) {
            int index = levelChunk.getMinY() + idx * 16;

            for (int j = 0; j < 16; j++) {
               for (int k = 0; k < 16; k++) {
                  for (int m = 0; m < 16; m++) {
                     if (TRACKED_SET.contains(levelChunkSection2.getBlockState(k, j, m).getBlock())) {
                        this.handleBlockPos(new BlockPos(levelChunk.getPos().getMinBlockX() + k, index + j, levelChunk.getPos().getMinBlockZ() + m));
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return structureScannerCategory;
   }









   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetStructureScanner();
   }



   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (this.shouldStructureScanner() && this.isStructureScanner()) {
         boolean flag = TRACKED_SET.contains(changed.getNewState().getBlock());
         if (TRACKED_SET.contains(changed.getOldState().getBlock()) != flag) {
            if (flag) {
               this.handleBlockPos(changed.getPos().immutable());
            } else {
               Iterable iterable = ACTIVE_ITEMS;

               for (Object item : iterable) {
                  StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)item;
                  detectedStructure.removeDetectedStructure(changed.getPos().asLong(), counter);
               }
            }
         }
      }
   }

   public static final boolean shouldStructureScannerNow() {
      return !INSTANCE.getEnabled();
   }

   private int[] getSelectedStructures() {
      return (int[])selectedStructuresDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(StructureScannerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(StructureScannerFeature.class, "showWaypoints", "getShowWaypoints()Z", 0),
         new PropertyReference1Impl(StructureScannerFeature.class, "announceDetections", "getAnnounceDetections()Z", 0),
         new PropertyReference1Impl(StructureScannerFeature.class, "shareStructures", "getShareStructures()Z", 0),
         new MutablePropertyReference1Impl(StructureScannerFeature.class, "selectedStructures", "getSelectedStructures()[I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Object featureBase = INSTANCE;
      int[] idxs = CollectionsKt.toIntArray(CollectionsKt.toList(CollectionsKt.getIndices(StructureScannerFeature.CrystalStructureType.getEntries())));
      Iterable entries = StructureScannerFeature.CrystalStructureType.getEntries();
      String str = "Choose which structures to detect and display";
      String str2 = "Structures";
      int[] idxs2 = idxs;
      FeatureBase featureBase2 = ((FeatureBase) featureBase);
      byte byteVal = 0;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         StructureScannerFeature.CrystalStructureType crystalStructureType = (StructureScannerFeature.CrystalStructureType)item;
         list.add(crystalStructureType.getLabel());
      }

      List list2 = (List)list;
      Collection collection = list2;
      byteVal = 0;
      selectedStructuresDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase2, idxs2, str2, str, (String[])collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) StructureScannerFeature::shouldStructureScannerDirect), null, 80, null
      );
      structureBlockMatcher = new StructureScannerFeature.StructureBlockMatcher(null, null, 3, null);
      activeStructureBlockMatcher = INSTANCE.resolveStructureBlockMatcher(BlockTags.WOOL);
      currentStructureBlockMatcher = INSTANCE.resolveStructureBlockMatcher(BlockTags.PLANKS);
      primaryStructureBlockMatcher = INSTANCE.resolveStructureBlockMatcher(BlockTags.WOOL_CARPETS);
      secondaryStructureBlockMatcher = INSTANCE.resolveStructureBlockMatcher(BlockTags.WOODEN_SLABS);
      Block[] blocks = new Block[]{
         Blocks.SKELETON_SKULL,
         Blocks.SKELETON_WALL_SKULL,
         Blocks.WITHER_SKELETON_SKULL,
         Blocks.WITHER_SKELETON_WALL_SKULL,
         Blocks.ZOMBIE_HEAD,
         Blocks.ZOMBIE_WALL_HEAD,
         Blocks.PLAYER_HEAD,
         Blocks.PLAYER_WALL_HEAD,
         Blocks.CREEPER_HEAD,
         Blocks.CREEPER_WALL_HEAD,
         Blocks.DRAGON_HEAD,
         Blocks.DRAGON_WALL_HEAD
      };
      cachedStructureBlockMatcher = INSTANCE.resolveStructureBlockMatcherExtra(blocks);
      StructureScannerFeature.StructureBlueprint[] structureBlueprints = new StructureScannerFeature.StructureBlueprint[10];
      StructureScannerFeature.CrystalStructureType GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.GOBLIN_QUEENS_DEN;
      Collection collection2 = CollectionsKt.listOf(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE));
      byteVal = 4;
      Collection collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType2 = GOBLIN_QUEENS_DEN;
      byte byteVal2 = 0;
      ArrayList list3 = new ArrayList(byteVal);

      for (int i = 0; i < byteVal; i++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.ACACIA_WOOD));
      }

      List list4 = list3;
      List list5 = CollectionsKt.plus(CollectionsKt.plus(collection3, list4), INSTANCE.resolveStructureBlockMatcherAlt(Blocks.CAULDRON));
      BlockPos pos = new BlockPos(0, 5, 0);
      StructureScannerFeature.HollowsRegion GOBLIN_HOLDOUT = StructureScannerFeature.HollowsRegion.GOBLIN_HOLDOUT;
      BlockPos pos2 = pos;
      byte byteVal3 = 5;
      List list6 = list5;
      structureBlueprints[byteVal2] = new StructureScannerFeature.StructureBlueprint(crystalStructureType2, list6, byteVal3, pos2, GOBLIN_HOLDOUT);
      StructureScannerFeature.CrystalStructureType MINES_OF_DIVAN = StructureScannerFeature.CrystalStructureType.MINES_OF_DIVAN;
      Block[] blocks2 = new Block[]{Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_STAIRS, Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICKS};
      structureBlueprints[1] = new StructureScannerFeature.StructureBlueprint(MINES_OF_DIVAN, INSTANCE.collectItems(blocks2), 1, new BlockPos(0, 5, 0), StructureScannerFeature.HollowsRegion.MITHRIL_DEPOSITS);
      GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.MINES_OF_DIVAN;
      collection2 = CollectionsKt.listOf(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.QUARTZ_STAIRS));
      byteVal = 12;
      collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType3 = GOBLIN_QUEENS_DEN;
      byte byteVal4 = 2;
      list3 = new ArrayList(byteVal);

      for (int j = 0; j < byteVal; j++) {
         list3.add(structureBlockMatcher);
      }

      list4 = list3;
      List list7 = CollectionsKt.plus(CollectionsKt.plus(collection3, list4), INSTANCE.resolveStructureBlockMatcherAlt(Blocks.BARRIER));
      pos = new BlockPos(0, 13, 0);
      StructureScannerFeature.HollowsRegion MITHRIL_DEPOSITS = StructureScannerFeature.HollowsRegion.MITHRIL_DEPOSITS;
      BlockPos pos3 = pos;
      byte byteVal5 = 13;
      List list8 = list7;
      structureBlueprints[byteVal4] = new StructureScannerFeature.StructureBlueprint(crystalStructureType3, list8, byteVal5, pos3, MITHRIL_DEPOSITS);
      GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.LOST_PRECURSOR_CITY;
      collection2 = CollectionsKt.listOf(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE_BRICKS));
      byteVal = 4;
      collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType4 = GOBLIN_QUEENS_DEN;
      byte byteVal6 = 3;
      list3 = new ArrayList(byteVal);

      for (int k = 0; k < byteVal; k++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.COBBLESTONE));
      }

      list4 = list3;
      collection2 = CollectionsKt.plus(collection3, list4);
      Block[] blocks3 = new Block[]{Blocks.COBBLESTONE_STAIRS, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.DARK_OAK_STAIRS};
      List list9 = CollectionsKt.plus(collection2, INSTANCE.collectItems(blocks3));
      pos = new BlockPos(24, 0, -17);
      StructureScannerFeature.HollowsRegion PRECURSOR_REMNANTS = StructureScannerFeature.HollowsRegion.PRECURSOR_REMNANTS;
      BlockPos pos4 = pos;
      byte byteVal7 = 5;
      List list10 = list9;
      structureBlueprints[byteVal6] = new StructureScannerFeature.StructureBlueprint(crystalStructureType4, list10, byteVal7, pos4, PRECURSOR_REMNANTS);
      byteVal = 4;
      StructureScannerFeature.CrystalStructureType JUNGLE_TEMPLE = StructureScannerFeature.CrystalStructureType.JUNGLE_TEMPLE;
      byte byteVal8 = 4;
      list3 = new ArrayList(byteVal);

      for (int m = 0; m < byteVal; m++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.BEDROCK));
      }

      List list11 = list3;
      collection2 = list11;
      Block[] blocks4 = new Block[]{
         Blocks.STONE,
         Blocks.CLAY,
         Blocks.CLAY,
         Blocks.CLAY,
         Blocks.OAK_LEAVES,
         Blocks.OAK_LEAVES,
         (Block)Blocks.DYED_TERRACOTTA.lime(),
         (Block)Blocks.DYED_TERRACOTTA.lime(),
         (Block)Blocks.DYED_TERRACOTTA.green()
      };
      List list12 = CollectionsKt.plus(collection2, INSTANCE.collectItems(blocks4));
      pos = new BlockPos(-45, 47, -18);
      StructureScannerFeature.HollowsRegion JUNGLE = StructureScannerFeature.HollowsRegion.JUNGLE;
      BlockPos pos5 = pos;
      byte byteVal9 = 5;
      List list13 = list12;
      structureBlueprints[byteVal8] = new StructureScannerFeature.StructureBlueprint(JUNGLE_TEMPLE, list13, byteVal9, pos5, JUNGLE);
      GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.KING_YOLKAR;
      collection2 = CollectionsKt.listOf(activeStructureBlockMatcher);
      byteVal = 3;
      collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType5 = GOBLIN_QUEENS_DEN;
      byte byteVal10 = 5;
      list3 = new ArrayList(byteVal);

      for (int n = 0; n < byteVal; n++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.DARK_OAK_STAIRS));
      }

      list4 = list3;
      List list14 = CollectionsKt.plus(collection3, list4);
      pos = new BlockPos(1, -1, 2);
      StructureScannerFeature.HollowsRegion GOBLIN_HOLDOUT2 = StructureScannerFeature.HollowsRegion.GOBLIN_HOLDOUT;
      BlockPos pos6 = pos;
      byte byteVal11 = 1;
      List list15 = list14;
      structureBlueprints[byteVal10] = new StructureScannerFeature.StructureBlueprint(crystalStructureType5, list15, byteVal11, pos6, GOBLIN_HOLDOUT2);
      GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.KHAZAD_DUM;
      collection2 = CollectionsKt.listOf(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.LAVA));
      byteVal = 10;
      collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType6 = GOBLIN_QUEENS_DEN;
      byte byteVal12 = 6;
      list3 = new ArrayList(byteVal);

      for (int i2 = 0; i2 < byteVal; i2++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.BARRIER));
      }

      list4 = list3;
      List list16 = CollectionsKt.plus(collection3, list4);
      pos = new BlockPos(0, 1, 0);
      StructureScannerFeature.HollowsRegion MAGMA_FIELDS = StructureScannerFeature.HollowsRegion.MAGMA_FIELDS;
      BlockPos pos7 = pos;
      byte byteVal13 = 1;
      List list17 = list16;
      structureBlueprints[byteVal12] = new StructureScannerFeature.StructureBlueprint(crystalStructureType6, list17, byteVal13, pos7, MAGMA_FIELDS);
      GOBLIN_QUEENS_DEN = StructureScannerFeature.CrystalStructureType.DRAGONS_LAIR;
      collection2 = CollectionsKt.listOf(INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE));
      byteVal = 3;
      collection3 = collection2;
      StructureScannerFeature.CrystalStructureType crystalStructureType7 = GOBLIN_QUEENS_DEN;
      byte byteVal14 = 7;
      list3 = new ArrayList(byteVal);

      for (int i3 = 0; i3 < byteVal; i3++) {
         list3.add(INSTANCE.resolveStructureBlockMatcherAlt((Block)Blocks.DYED_TERRACOTTA.red()));
      }

      list4 = list3;
      collection2 = CollectionsKt.plus(collection3, list4);
      StructureScannerFeature.StructureBlockMatcher[] structureBlockMatchers = new StructureScannerFeature.StructureBlockMatcher[]{cachedStructureBlockMatcher, INSTANCE.resolveStructureBlockMatcherAlt((Block)Blocks.WOOL.red())};
      List list18 = CollectionsKt.plus(collection2, CollectionsKt.listOf(structureBlockMatchers));
      pos = new BlockPos(0, -3, 5);
      Object obj = null;
      byte byteVal15 = 16;
      Object obj2 = null;
      BlockPos pos8 = pos;
      byte byteVal16 = 4;
      List list19 = list18;
      structureBlueprints[byteVal14] = new StructureScannerFeature.StructureBlueprint(crystalStructureType7, list19, byteVal16, pos8, (StructureScannerFeature.HollowsRegion)obj2, byteVal15, (DefaultConstructorMarker)obj);
      MINES_OF_DIVAN = StructureScannerFeature.CrystalStructureType.ODAWA;
      Block[] blocks5 = new Block[]{
         Blocks.JUNGLE_LOG,
         Blocks.SPRUCE_STAIRS,
         Blocks.SPRUCE_STAIRS,
         Blocks.JUNGLE_LOG,
         Blocks.SPRUCE_STAIRS,
         Blocks.SPRUCE_STAIRS,
         Blocks.JUNGLE_LOG,
         Blocks.JUNGLE_LOG,
         Blocks.JUNGLE_LOG,
         Blocks.HAY_BLOCK,
         (Block)Blocks.DYED_TERRACOTTA.yellow()
      };
      structureBlueprints[8] = new StructureScannerFeature.StructureBlueprint(MINES_OF_DIVAN, INSTANCE.collectItems(blocks5), 10, StructureScannerFeature.HollowsRegion.JUNGLE);
      MINES_OF_DIVAN = StructureScannerFeature.CrystalStructureType.KEY_GUARDIAN;
      Block[] blocks6 = new Block[]{Blocks.JUNGLE_STAIRS};
      Collection collection4 = INSTANCE.collectItems(blocks6);
      StructureScannerFeature.StructureBlockMatcher[] structureBlockMatchers2 = new StructureScannerFeature.StructureBlockMatcher[]{
         currentStructureBlockMatcher,
         INSTANCE.resolveStructureBlockMatcherAlt(Blocks.GLOWSTONE),
         primaryStructureBlockMatcher,
         structureBlockMatcher,
         secondaryStructureBlockMatcher,
         structureBlockMatcher,
         INSTANCE.resolveStructureBlockMatcherAlt(Blocks.JUNGLE_STAIRS),
         INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE),
         INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE),
         INSTANCE.resolveStructureBlockMatcherAlt(Blocks.STONE)
      };
      structureBlueprints[9] = new StructureScannerFeature.StructureBlueprint(MINES_OF_DIVAN, CollectionsKt.plus(collection4, CollectionsKt.listOf(structureBlockMatchers2)), 2, StructureScannerFeature.HollowsRegion.JUNGLE);
      ITEMS = CollectionsKt.listOf(structureBlueprints);
      Iterable iterable = ITEMS;
      list = new ArrayList();

      for (Object item2 : iterable) {
         StructureScannerFeature.StructureBlueprint structureBlueprint = (StructureScannerFeature.StructureBlueprint)item2;
         Iterable trackedSet = structureBlueprint.getTrackedSet();
         Collection list20 = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSet, 10));

         for (Object item3 : trackedSet) {
            Block block = (Block)item3;
            list20.add(TuplesKt.to(block, structureBlueprint));
         }

         Iterable iterable2 = (List)list20;
         CollectionsKt.addAll(list, iterable2);
      }

      Iterable iterable3 = (List)list;
      Map map = new LinkedHashMap();

      for (Object item4 : iterable3) {
         Pair pair = (Pair)item4;
         Block first = (Block)pair.getFirst();
         Object obj3 = map.get(first);
         featureBase = obj3;
         if (obj3 == null) {
            Object list21 = new ArrayList();
            map.put(first, ((List) list21));
            featureBase = ((list21));
         }

         List list22 = (List)featureBase;
         Pair pair2 = (Pair)item4;
         list22.add((StructureScannerFeature.StructureBlueprint)pair2.getSecond());
      }

      ENTRIES_BY_KEY = map;
      ACTIVE_ITEMS = new ArrayList();
      CURRENT_ITEMS = new ArrayList();
      pendingQueue = new ConcurrentLinkedQueue();
      visitedSet = new HashSet();
      label = "";
      activeLabel = "";
      boundingBox = new BoundingBox(202, 31, 202, 823, 188, 823);
      activeBoundingBox = new BoundingBox(462, 63, 461, 564, 181, 565);
      TRACKED_SET = MiningBlockPresets.Ruby.INSTANCE.getPureDiamondPreset().getBlocks();
   }

   private StructureScannerFeature.StructureBlockMatcher resolveStructureBlockMatcherAlt(Block block) {
      return new StructureScannerFeature.StructureBlockMatcher(SetsKt.setOf(block));
   }

   private boolean getShareStructures() {
      return (Boolean)shareStructuresSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private List collectItems(Block... blocks) {
      Block[] blocks2 = blocks;
      Collection list = new ArrayList(blocks.length);
      int idx = 0;

      for (int i = blocks.length; idx < i; idx++) {
         Block block = blocks2[idx];
         list.add(this.resolveStructureBlockMatcherAlt(block));
      }

      return (List)list;
   }

   private void updateStructureScannerDirect() {
      String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
      if (this.getShareStructures() && SkyBlockProfileTracker.INSTANCE.isAltActive() && Objects.equals(text, activeLabel)) {
         if (BackendConnectionManager.INSTANCE.isBackendConnected()) {
            for (StructureScannerFeature.DetectedStructure detectedStructure : ((Iterable<StructureScannerFeature.DetectedStructure>)(ACTIVE_ITEMS))) {
               if (detectedStructure.getDetectionSource().compareTo(StructureScannerFeature.DetectionSource.ENTITY) >= 0
                  && counter - detectedStructure.getCounter() >= 100
                  && (detectedStructure.getCrystalStructureType() != StructureScannerFeature.CrystalStructureType.FAIRY_GROTTO || this.canBlockPos(detectedStructure.getTargetPos()))) {
                  StructureScannerFeature.SharedState sharedState = new StructureScannerFeature.SharedState(detectedStructure.getTargetPos(), detectedStructure.getDetectedStructure());
                  if (!Objects.equals(sharedState, detectedStructure.getSharedState())) {
                     detectedStructure.setSharedState(sharedState);
                     Integer[] intVals = new Integer[]{sharedState.getPosition().getX(), sharedState.getPosition().getY(), sharedState.getPosition().getZ(), sharedState.getCount()};
                     List list = CollectionsKt.listOfNotNull(intVals);
                     BackendConnectionManager.INSTANCE
                        .dispatchIncomingPacket(
                           new AddServerStructurePacket(
                              text, detectedStructure.getLabel(), KotlinStringUtils.joinToString(list, ",")
                           )
                        );
                  }
               }
            }
         }
      }
   }

   private StructureScannerFeature.StructureBlockMatcher resolveStructureBlockMatcherExtra(Block... blocks) {
      return new StructureScannerFeature.StructureBlockMatcher(ArraysKt.toSet(blocks));
   }

   private boolean getAnnounceDetections() {
      return (Boolean)announceDetectionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldStructureScannerSafe() {
      return !INSTANCE.getEnabled();
   }

   private boolean computeCrystalStructureType(StructureScannerFeature.CrystalStructureType crystalStructureType, BlockPos pos, BlockPos pos2) {
      return !crystalStructureType.isActive() || WorldUtils.centerOf(pos).distanceToSqr(WorldUtils.centerOf(pos2)) <= 9216.0;
   }

   public static final boolean shouldStructureScannerDirect() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onUnload(ChunkEvent.Unload unload) {
      if (this.shouldStructureScanner() && this.isStructureScanner() && this.canChunkPos(unload.getChunk().getPos())) {
         pendingQueue.add(unload.getChunk());
      }
   }

   private void updateStructureScannerFast() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            ChunkPos chunkPos = player.chunkPosition();
            if (chunkPos != null) {
               ChunkPos chunkPos2 = chunkPos;
               int idx = ((Number)MinecraftAccessor.getInstance().options.renderDistance().get()).intValue();
               List list = new ArrayList();
               int index = chunkPos2.x() - idx;
               int index2 = chunkPos2.x() + idx;
               for (; index <= index2; index++) {
                     int index3 = chunkPos2.z() - idx;
                     int index4 = chunkPos2.z() + idx;
                     for (; index3 <= index4; index3++) {
                           if (level2.getChunkSource().hasChunk(index, index3) && this.canChunkPos(new ChunkPos(index, index3))) {
                              list.add(level2.getChunk(index, index3));
                           }

                     }

               }

               Iterable iterable = list;
               Iterable iterable2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LevelChunk cmpLevelChunk = (LevelChunk)_cmpA1;
         int cmpIdx = cmpLevelChunk.getPos().x() - (chunkPos2).x();
         int cmpIdx2 = cmpLevelChunk.getPos().z() - (chunkPos2).z();
         Comparable cmpComparable = cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2;
         cmpLevelChunk = (LevelChunk)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         cmpIdx = cmpLevelChunk.getPos().x() - (chunkPos2).x();
         cmpIdx2 = cmpLevelChunk.getPos().z() - (chunkPos2).z();
         return ComparisonsKt.compareValues(cmpComparable2, cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2);
      }));
               ConcurrentLinkedQueue concurrentLinkedQueue = pendingQueue;

               for (Object item : iterable2) {
                  LevelChunk levelChunk = (LevelChunk)item;
                  concurrentLinkedQueue.add(levelChunk);
               }

               return;
            }
         }
      }
   }

   private void handleChunkNow(LevelChunk levelChunk) {
      Iterable iterable = ITEMS;
      Collection set = new HashSet();
      int idx = 0;

      for (Object item : iterable) {
         boolean flag;
         label150: {
            StructureScannerFeature.StructureBlueprint structureBlueprint = (StructureScannerFeature.StructureBlueprint)item;
            if (!structureBlueprint.getCrystalStructureType().isActive()) {
               Iterable iterable2 = ACTIVE_ITEMS;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it = iterable2.iterator();

                  flag = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     StructureScannerFeature.DetectedStructure detectedStructure = (StructureScannerFeature.DetectedStructure)obj;
                     if (detectedStructure.getCrystalStructureType() == structureBlueprint.getCrystalStructureType() && detectedStructure.getDetectionSource() == StructureScannerFeature.DetectionSource.BLOCK) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (!flag) {
                  flag = false;
                  break label150;
               }
            }

            flag = true;
         }

         if (flag) {
            set.add(item);
         }
      }

      HashSet set2 = (HashSet)set;
      if (!set2.isEmpty()) {
         Iterable iterable3 = set2;
         Collection set3 = new HashSet();

         for (Object item2 : iterable3) {
            StructureScannerFeature.StructureBlueprint structureBlueprint2 = (StructureScannerFeature.StructureBlueprint)item2;
            Iterable trackedSet = structureBlueprint2.getTrackedSet();
            CollectionsKt.addAll(set3, trackedSet);
         }

         HashSet set4 = (HashSet)set3;
         int minBlockX = levelChunk.getPos().getMinBlockX();
         idx = levelChunk.getPos().getMinBlockZ();
         Set set5 = new LinkedHashSet();
         LevelChunkSection[] sections = levelChunk.getSections();
         int index = 0;

         for (int i = sections.length; index < i; index++) {
            LevelChunkSection levelChunkSection = sections[index];
            LevelChunkSection levelChunkSection2 = levelChunkSection;
            if (!levelChunkSection.hasOnlyAir()) {
               int index2 = levelChunk.getMinY() + index * 16;
               if (index2 <= boundingBox.maxY() && index2 + 15 >= boundingBox.minY() && levelChunkSection.maybeHas(((java.util.function.Predicate) blockState -> StructureScannerFeature.matchesVisitedSet(set4, (BlockState) blockState)))) {
                  int index3 = Math.max(0, boundingBox.minY() - index2);
                  int index4 = Math.min(15, boundingBox.maxY() - index2);
                  for (int index5 = index3; index5 <= index4; index5++) {
                        int index6 = index2 + index5;

                        for (int j = 0; j < 16; j++) {
                           for (int k = 0; k < 16; k++) {
                              BlockState blockState2 = levelChunkSection2.getBlockState(j, index5, k);
                              List list = (List)ENTRIES_BY_KEY.get(blockState2.getBlock());
                              if (list != null) {
                                 for (StructureScannerFeature.StructureBlueprint structureBlueprint3 : ((Iterable<StructureScannerFeature.StructureBlueprint>)(list))) {
                                    if (set2.contains(structureBlueprint3) && !set5.contains(structureBlueprint3.getCrystalStructureType())) {
                                       BlockPos pos = new BlockPos(minBlockX + j, index6 - structureBlueprint3.getCounter(), idx + k);
                                       if (structureBlueprint3.getHollowsRegion().canBlockPos(pos) && this.canChunk(levelChunk, pos, structureBlueprint3)) {
                                          set5.add(structureBlueprint3.getCrystalStructureType());
                                          this.resolveDetectedStructure(structureBlueprint3.getCrystalStructureType(), pos.offset(structureBlueprint3.getTargetPos()), StructureScannerFeature.DetectionSource.BLOCK);
                                       }
                                    }
                                 }
                              }
                           }
                        }

                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onGetStructuresEvent(GetStructuresEvent getStructuresEvent) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> StructureScannerFeature.handleGetStructuresEvent(getStructuresEvent)));
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldStructureScanner()) {
         if (active || !ACTIVE_ITEMS.isEmpty() || !pendingQueue.isEmpty()) {
            this.resetStructureScanner();
         }
      } else if (this.isStructureScanner()) {
         if (!active) {
            this.updateStructureScannerFast();
            active = true;
         }

         this.updateStructureScanner();
         this.updateStructureScannerNow();
         counter++;
         if (counter % 20 == 0) {
            StructureScannerFeature.CrystalStructureType crystalStructureType = StructureScannerFeature.CrystalStructureType.Companion.resolveCrystalStructureTypeNow(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
            if (crystalStructureType != null) {
               StructureScannerFeature.CrystalStructureType crystalStructureType2 = crystalStructureType;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  BlockPos pos = player.blockPosition();
                  if (pos != null) {
                     BlockPos pos2 = pos;
                     INSTANCE.resolveDetectedStructure(crystalStructureType2, pos2, StructureScannerFeature.DetectionSource.AREA);
                  }
               }
            }

            this.updateStructureScannerSafe();
            this.updateStructureScannerDirect();
         }
      }
   }

   public static final boolean shouldStructureScannerFast() {
      return !INSTANCE.getEnabled();
   }


   private void resetStructureScanner() {
      ACTIVE_ITEMS.clear();
      CURRENT_ITEMS.clear();
      pendingQueue.clear();
      visitedSet.clear();
      active = false;
      label = "";
      activeLabel = "";
      counter = 0;
   }

   public static final class SharedState {
      public final BlockPos position;
      public final Integer count;

      public SharedState(BlockPos position2, Integer count2) {
         this.position = position2;
         this.count = count2;
      }

      public final BlockPos getPosition() {
         return this.position;
      }

      public final Integer getCount() {
         return this.count;
      }

      @Override
      public String toString() {
         return "SharedState(position=" + this.position + ", count=" + this.count + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         return idx * 31 + (this.count == null ? 0 : this.count.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StructureScannerFeature.SharedState)) {
            return false;
         } else {
            StructureScannerFeature.SharedState sharedState = (StructureScannerFeature.SharedState)other;
            return (Objects.equals(this.position, sharedState.position)) && (Objects.equals(this.count, sharedState.count));
         }
      }
   }

   

   public static final class DetectedStructure {
      public final StructureScannerFeature.CrystalStructureType crystalStructureType;
      public BlockPos targetPos;
      public StructureScannerFeature.DetectionSource detectionSource;
      public String label;
      public StructureScannerFeature.SharedState sharedState;
      public Integer count;
      public int counter;
      public final LongOpenHashSet longOpenHashSet;
      public long lastTimestamp;
      public long activeLastTimestamp;
      public long currentLastTimestamp;

      public final void setLabel(String label2) {
         this.label = label2;
      }

      public final void removeDetectedStructure(long longVal, int idx) {
         if (this.longOpenHashSet.remove(longVal)) {
            this.handleDetectedStructure(BlockPos.getX(longVal), BlockPos.getY(longVal), BlockPos.getZ(longVal), -1, idx);
         }
      }

      public final void recordBlockPos(BlockPos pos, int idx) {
         if (this.longOpenHashSet.add(pos.asLong())) {
            this.handleDetectedStructure(pos.getX(), pos.getY(), pos.getZ(), 1, idx);
         }
      }

      public final void setCount(Integer count2) {
         this.count = count2;
      }

      public final Integer getDetectedStructure() {
         return this.crystalStructureType != StructureScannerFeature.CrystalStructureType.FAIRY_GROTTO
            ? null
            : (this.detectionSource == StructureScannerFeature.DetectionSource.BLOCK ? this.longOpenHashSet.size() : this.count);
      }

      public final void handleChunkPos(ChunkPos chunkPos, int idx) {
         LongIterator it = this.longOpenHashSet.iterator();

         while (it.hasNext()) {
            long val = it.nextLong();
            int x = BlockPos.getX(val);
            int z = BlockPos.getZ(val);
            if (SectionPos.blockToSectionCoord(x) == chunkPos.x() && SectionPos.blockToSectionCoord(z) == chunkPos.z()) {
               it.remove();
               this.handleDetectedStructure(x, BlockPos.getY(val), z, -1, idx);
            }
         }
      }

      public final StructureScannerFeature.CrystalStructureType getCrystalStructureType() {
         return this.crystalStructureType;
      }

      private void handleDetectedStructure(int idx, int index, int offset, int step, int counter2) {
         this.lastTimestamp += (long)(idx * step);
         this.activeLastTimestamp += (long)(index * step);
         this.currentLastTimestamp += (long)(offset * step);
         this.counter = counter2;
         if (!this.longOpenHashSet.isEmpty()) {
            this.targetPos = new BlockPos(
               (int)(this.lastTimestamp / (long)this.longOpenHashSet.size()),
               (int)(this.activeLastTimestamp / (long)this.longOpenHashSet.size()),
               (int)(this.currentLastTimestamp / (long)this.longOpenHashSet.size())
            );
         }
      }

      public final void setTargetPos(BlockPos targetPos2) {
         this.targetPos = targetPos2;
      }

      public final int getCounter() {
         return this.counter;
      }

      public DetectedStructure(StructureScannerFeature.CrystalStructureType crystalStructureType2, BlockPos targetPos2, StructureScannerFeature.DetectionSource detectionSource2) {
         super();
         this.crystalStructureType = crystalStructureType2;
         this.targetPos = targetPos2;
         this.detectionSource = detectionSource2;
         this.label = this.crystalStructureType.isActive()
            ? this.crystalStructureType.name() + "@" + this.targetPos.getX() + "," + this.targetPos.getY() + "," + this.targetPos.getZ()
            : this.crystalStructureType.name();
         this.longOpenHashSet = new LongOpenHashSet();
      }

      public final StructureScannerFeature.SharedState getSharedState() {
         return this.sharedState;
      }

      public final void setSharedState(StructureScannerFeature.SharedState sharedState2) {
         this.sharedState = sharedState2;
      }

      public final void setDetectionSource(StructureScannerFeature.DetectionSource detectionSource2) {
         this.detectionSource = detectionSource2;
      }

      public final String getLabel() {
         return this.label;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final StructureScannerFeature.DetectionSource getDetectionSource() {
         return this.detectionSource;
      }

      public final Integer getCount() {
         return this.count;
      }
   }

   public static final class IgnoredDetection {
      public final StructureScannerFeature.CrystalStructureType structure;
      public final BlockPos position;

      public IgnoredDetection(StructureScannerFeature.CrystalStructureType structure2, BlockPos position2) {
         this.structure = structure2;
         this.position = position2;
      }

      public final StructureScannerFeature.CrystalStructureType getStructure() {
         return this.structure;
      }

      public final BlockPos getPosition() {
         return this.position;
      }

      @Override
      public String toString() {
         return "IgnoredDetection(structure=" + this.structure + ", position=" + this.position + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.structure.hashCode();
         return idx * 31 + this.position.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StructureScannerFeature.IgnoredDetection)) {
            return false;
         } else {
            StructureScannerFeature.IgnoredDetection ignoredDetection = (StructureScannerFeature.IgnoredDetection)other;
            return !(this.structure != ignoredDetection.structure) && (Objects.equals(this.position, ignoredDetection.position));
         }
      }
   }


   public static enum CrystalStructureType {
      JUNGLE_TEMPLE("Jungle Temple", new Color(170, 70, 255), CollectionsKt.listOf("Kalhuiki Door Guardian"), false, null, 24, null),
      MINES_OF_DIVAN("Mines of Divan", new Color(70, 220, 90), null, false, null, 28, null),
      GOBLIN_QUEENS_DEN("Goblin Queen's Den", new Color(255, 170, 40), null, false, null, 28, null),
      LOST_PRECURSOR_CITY("Lost Precursor City", new Color(70, 220, 255), CollectionsKt.listOf("Professor Robot"), false, null, 24, null),
      KHAZAD_DUM("Khazad-d\u00fbm", new Color(255, 215, 40), null, false, CrystalHollowsConstants.getBAL_NAME_REGEX(), 12, null),
      FAIRY_GROTTO("Fairy Grotto", new Color(255, 90, 220), CollectionsKt.listOf("[Lv100] Butterfly"), true, null, 16, null),
      DRAGONS_LAIR("Dragon's Lair", new Color(255, 170, 40), null, false, null, 28, null),
      CORLEONE("Boss Corleone", new Color(220, 220, 220), CollectionsKt.listOf("Boss Corleone"), false, null, 24, null),
      KING_YOLKAR("King Yolkar", new Color(255, 80, 80), CollectionsKt.listOf("King Yolkar"), false, null, 24, null),
      ODAWA("Odawa", new Color(230, 70, 230), CollectionsKt.listOf("Odawa"), false, null, 24, null),
      KEY_GUARDIAN("Key Guardian", new Color(190, 190, 190), CollectionsKt.listOf("Key Guardian"), false, null, 24, null),
      XALX("Xalx", new Color(70, 220, 90), CollectionsKt.listOf("Xalx"), false, null, 24, null);

      public static final StructureScannerFeature.CrystalStructureType.CompanionHandler Companion = new StructureScannerFeature.CrystalStructureType.CompanionHandler(null);
      public final String label;
      public final Color color;
      public final List items;
      public final boolean active;
      public final Regex regex;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final List getItems() {
         return this.items;
      }

      public final String getLabel() {
         return this.label;
      }

      public final boolean isActive() {
         return this.active;
      }

      private CrystalStructureType(String label2, Color color2, List items2, boolean active2, Regex regex2) {
         this.label = label2;
         this.color = color2;
         this.items = items2;
         this.active = active2;
         this.regex = regex2;
      }

      CrystalStructureType(String str, Color color2, List list, boolean flag, Regex regex2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 8) != 0) {
            flag = false;
         }

         if ((idx & 16) != 0) {
            regex2 = null;
         }

         this(str, color2, list, flag, regex2);
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public final Regex getRegex() {
         return this.regex;
      }


      public final Color getColor() {
         return this.color;
      }

      public static final class CompanionHandler {
         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public CompanionHandler() {
         }

         public final StructureScannerFeature.CrystalStructureType resolveCrystalStructureType(String str) {
      boolean flag = false;
            Iterable entries = StructureScannerFeature.CrystalStructureType.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            while (true) {
               if (!it.hasNext()) {
                  obj = null;
                  break;
               }

               Object item = it.next();
               StructureScannerFeature.CrystalStructureType crystalStructureType = (StructureScannerFeature.CrystalStructureType)item;
               Iterable items2 = crystalStructureType.getItems();
               boolean matched;
               if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it2 = items2.iterator();

                  matched = false;
                  while (it2.hasNext()) {

                     Object item2 = it2.next();
                     String text = (String)item2;
                     if (StringsKt.contains(str, text, true)) {
                        matched = true;
                        break;
                     }
                  }
               }

               label42: {
                  if (!matched) {
                     obj = crystalStructureType.getRegex();
                     if (!(obj != null) || (!((Regex)obj).containsMatchIn(str))) {
                        flag = false;
                        break label42;
                     }
                  }

                  flag = true;
               }

               if (flag) {
                  obj = item;
                  break;
               }
            }

            return (StructureScannerFeature.CrystalStructureType)obj;
         }

         public final StructureScannerFeature.CrystalStructureType resolveCrystalStructureTypeNow(String str) {
            Iterable entries = StructureScannerFeature.CrystalStructureType.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  StructureScannerFeature.CrystalStructureType crystalStructureType = (StructureScannerFeature.CrystalStructureType)item;
                  if (!StringsKt.equals(str, crystalStructureType.getLabel(), true)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (StructureScannerFeature.CrystalStructureType)obj;
         }
      }
   }

   public static final class StructureBlueprint {
      public final StructureScannerFeature.CrystalStructureType crystalStructureType;
      public final List items;
      public final int counter;
      public final BlockPos targetPos;
      public final StructureScannerFeature.HollowsRegion hollowsRegion;
      public final Set trackedSet;

      public final StructureScannerFeature.HollowsRegion getHollowsRegion() {
         return this.hollowsRegion;
      }

      public final List getItems() {
         return this.items;
      }

      public StructureBlueprint(StructureScannerFeature.CrystalStructureType crystalStructureType2, List items2, int counter2, BlockPos targetPos2, StructureScannerFeature.HollowsRegion hollowsRegion2) {
         this.crystalStructureType = crystalStructureType2;
         this.items = items2;
         this.counter = counter2;
         this.targetPos = targetPos2;
         this.hollowsRegion = hollowsRegion2;
         Set trackedSet2 = ((StructureScannerFeature.StructureBlockMatcher)this.items.get(this.counter)).getTrackedSet();
         if (trackedSet2 == null) {
            String str = "Structure anchors must use concrete blocks";
            throw new IllegalArgumentException(str.toString());
         } else {
            this.trackedSet = trackedSet2;
         }
      }

      public StructureBlueprint(
         StructureScannerFeature.CrystalStructureType crystalStructureType2, List list, int idx, BlockPos pos, StructureScannerFeature.HollowsRegion hollowsRegion2, int index, DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 8) != 0) {
            pos = BlockPos.ZERO;
         }

         if ((index & 16) != 0) {
            hollowsRegion2 = StructureScannerFeature.HollowsRegion.ANY;
         }

         this(crystalStructureType2, list, idx, pos, hollowsRegion2);
      }

      public final Set getTrackedSet() {
         return this.trackedSet;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final StructureScannerFeature.CrystalStructureType getCrystalStructureType() {
         return this.crystalStructureType;
      }

      public final int getCounter() {
         return this.counter;
      }
   
      public StructureBlueprint(StructureScannerFeature.CrystalStructureType crystalStructureType2, java.util.List list, int idx, StructureScannerFeature.HollowsRegion hollowsRegion2) {
         this(crystalStructureType2, list, idx, (BlockPos) null, hollowsRegion2, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum HollowsRegion {
      ANY,
      JUNGLE,
      MITHRIL_DEPOSITS,
      GOBLIN_HOLDOUT,
      PRECURSOR_REMNANTS,
      MAGMA_FIELDS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final boolean canBlockPos(BlockPos pos) {
         return switch (this) {
            case ANY -> true;
            case JUNGLE -> pos.getX() <= 576 && pos.getZ() <= 576;
            case MITHRIL_DEPOSITS -> pos.getX() > 448 && pos.getZ() <= 576;
            case GOBLIN_HOLDOUT -> pos.getX() <= 576 && pos.getZ() > 448;
            case PRECURSOR_REMNANTS -> pos.getX() > 448 && pos.getZ() > 448;
            case MAGMA_FIELDS -> pos.getY() < 80;
            default -> throw new NoWhenBranchMatchedException();
         };
      }


      
   }

   public static enum DetectionSource {
      AREA,
      REMOTE,
      ENTITY,
      BLOCK;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public final static class StructureBlockMatcher {
      public final Set trackedSet;
      public final TagKey tagKey;

      public StructureBlockMatcher() {
         this(null, null, 3, null);
      }

      public StructureBlockMatcher(Set set, TagKey tagKey2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            set = null;
         }

         if ((idx & 2) != 0) {
            tagKey2 = null;
         }

         this(set, tagKey2);
      }

      public StructureBlockMatcher(Set trackedSet2, TagKey tagKey2) {
         super();
         this.trackedSet = trackedSet2;
         this.tagKey = tagKey2;
      }

      public final Set getTrackedSet() {
         return this.trackedSet;
      }

      public final boolean matchesBlockStateSerializer(BlockState blockState) {
         return this.trackedSet != null ? this.trackedSet.contains(blockState.getBlock()) : (!(this.tagKey != null) || (blockState.is(this.tagKey)));
      }
   
      public StructureBlockMatcher(TagKey tagKey2) {
         this((java.util.Set) null, tagKey2, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public StructureBlockMatcher(java.util.Set set) {
         this(set, (TagKey) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
