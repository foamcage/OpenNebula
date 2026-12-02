package zip.nebula.client.feature.dungeonutils.route;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.routes.engine.MovementRecordingCodec;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTunnelValidator;
import zip.nebula.client.feature.dungeonutils.qol.WalkDirection;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
public final class DungeonNodeDraft {
   public static final DungeonNodeDraft.Companion COMPANION = new DungeonNodeDraft.Companion(null);
   public final ConfigManager client;
   public final SettingCategory settingGroup;
   public final TextSetting textSetting;
   public final SliderSetting numberSetting;
   public final ToggleSetting toggleSetting;
   public final SliderSetting secondaryNumberSetting;
   public final ToggleSetting secondaryToggleSetting;
   public final ToggleSetting altToggleSetting;
   public final ToggleSetting fallbackToggleSetting;
   public final ToggleSetting extraToggleSetting;
   public final Map entries;
   public final SettingCategory secondarySettingGroup;
   public TextSetting secondaryTextSetting;
   public final ToggleSetting auxToggleSetting;
   public final ToggleSetting extendedToggleSetting;
   public final SliderSetting altNumberSetting;
   public final SliderSetting fallbackNumberSetting;
   public final SettingCategory altSettingGroup;
   public final DropdownSetting selectSetting;
   public final SliderSetting extraNumberSetting;
   public final SliderSetting auxNumberSetting;
   public TextSetting altTextSetting;
   public final TextSetting fallbackTextSetting;
   public final TextSetting extraTextSetting;
   public final ToggleSetting deferredToggleSetting;
   public final TextSetting auxTextSetting;
   public final ToggleSetting pendingToggleSetting;
   public String text;
   public Rotation rotation;
   public final DropdownSetting secondarySelectSetting;
   public final SliderSetting extendedNumberSetting;
   public StringListSetting entry;
   public final ToggleSetting cachedToggleSetting;
   public final TextSetting extendedTextSetting;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public DungeonNodeDraft(BlockPos pos, Rotation rotation2, DungeonNode dungeonNode) {
      String str = null;
      Object obj = null;
      Object item4 = null;
      Object item5 = null;
      Object item6 = null;
      Object item7 = null;
      Object item8 = null;
      String text2 = null;
      Object item9 = null;
      List list = null;
      BlockPos pos2;
      label439: {
         /* implicit super(); */
         this.client = new ConfigManager("Dungeon Node Draft");
         this.settingGroup = new SettingCategory(this.client, "Behavior");
         if (dungeonNode != null) {
            pos2 = dungeonNode.getPos();
            if (pos2 != null) {
               break label439;
            }
         }

         pos2 = pos;
      }

      this.textSetting = SettingCategory.invokeWithDefaults(
         this.settingGroup, COMPANION.resolveVarGet(pos2), "Position", "World coordinates: x y z", 0, null, null, 56, null
      );
      SettingCategory settingGroup2 = this.settingGroup;
      Number number = dungeonNode != null ? dungeonNode.getSecretCounter() : 0;
      Number number2 = 0;
      short mask = 100;
      int idx = dungeonNode != null ? dungeonNode.getSecretCounter() : 0;
      this.numberSetting = SettingCategory.invokeWithDefaults(settingGroup2, number, "Secret Counter", null, number2, Math.max(mask, idx), 0, null, null, null, 484, null);
      this.toggleSetting = SettingCategory.invokeWithDefaults(this.settingGroup, ((dungeonNode != null) && (dungeonNode.isAwaitBat())), "Await Bat", null, null, null, 28, null);
      settingGroup2 = this.settingGroup;
      number = dungeonNode != null ? dungeonNode.getNextDelay() : 0;
      number2 = 0;
      mask = 1200;
      idx = dungeonNode != null ? dungeonNode.getNextDelay() : 0;
      this.secondaryNumberSetting = SettingCategory.invokeWithDefaults(
         settingGroup2, number, "Next Delay", "Additional delay in ticks", number2, Math.max(mask, idx), 0, null, null, null, 480, null
      );
      this.secondaryToggleSetting = SettingCategory.invokeWithDefaults(this.settingGroup, ((dungeonNode != null) && (dungeonNode.isManual())), "Manual", null, null, null, 28, null);
      this.altToggleSetting = SettingCategory.invokeWithDefaults(this.settingGroup, ((dungeonNode != null) && (dungeonNode.isChain())), "Chain", null, null, null, 28, null);
      this.fallbackToggleSetting = SettingCategory.invokeWithDefaults(
         this.settingGroup, ((dungeonNode != null) && (dungeonNode.isStart())), "Start", "Allow starting the route at this node", null, null, 24, null
      );
      this.extraToggleSetting = SettingCategory.invokeWithDefaults(
         this.settingGroup,
         ((dungeonNode != null) && (dungeonNode.isEnd())),
         "End",
         "Mark the room as done after this node runs, then move on to the next queued room",
         null,
         null,
         24,
         null
      );
      Iterable entries2 = DungeonNodeType.getEntries();
      LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries2, 10)), 16));
      Map map2 = map;

      for (Object item : entries2) {
         DungeonNodeType dungeonNodeType = (DungeonNodeType)item;
         SettingCategory settingCategory = new SettingCategory(this.client, dungeonNodeType.getLabel());
         map2.put(item, settingCategory);
      }

      DungeonNodeDraft dungeonNodeDraft;
      label427: {
         this.entries = map2;
         this.secondarySettingGroup = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.ETHERWARP);
         dungeonNodeDraft = this;
         settingGroup2 = this.secondarySettingGroup;
         EtherwarpDungeonNode etherwarpDungeonNode = dungeonNode instanceof EtherwarpDungeonNode ? (EtherwarpDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof EtherwarpDungeonNode) {
            BlockPos targetPos = etherwarpDungeonNode.getTargetPos();
            if (targetPos != null) {
               BlockPos pos3 = targetPos;
               DungeonNodeDraft.Companion companion = COMPANION;
               SettingCategory settingCategory2 = settingGroup2;
               String text3 = companion.resolveVarGet(pos3);
               dungeonNodeDraft = this;
               settingGroup2 = settingCategory2;
               str = text3;
               break label427;
            }
         }

         str = null;
      }

      if (str == null) {
         str = "";
      }

      label419: {
         dungeonNodeDraft.secondaryTextSetting = SettingCategory.invokeWithDefaults(settingGroup2, str, "Target Block", "World coordinates: x y z", 0, null, null, 56, null);
         this.auxToggleSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup,
            ((dungeonNode instanceof EtherwarpDungeonNode) && ((dungeonNode instanceof EtherwarpDungeonNode ? (EtherwarpDungeonNode)dungeonNode : null).isAwaitLOS())),
            "Await Line of Sight",
            null,
            null,
            null,
            28,
            null
         );
         this.extendedToggleSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup,
            (
                  dungeonNode instanceof EtherwarpDungeonNode
                     ? (dungeonNode instanceof EtherwarpDungeonNode ? (EtherwarpDungeonNode)dungeonNode : null).getRotation()
                     : null
               )
               != null,
            "Use Recorded Rotation",
            null,
            null,
            null,
            28,
            null
         );
         settingGroup2 = this.secondarySettingGroup;
         obj = Rotation.COMPANION;
         EtherwarpDungeonNode etherwarpDungeonNode2 = dungeonNode instanceof EtherwarpDungeonNode ? (EtherwarpDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof EtherwarpDungeonNode) {
            Rotation rotation3 = etherwarpDungeonNode2.getRotation();
            if (rotation3 != null) {
               item4 = rotation3.getYaw();
               break label419;
            }
         }

         item4 = rotation2.getYaw();
      }

      label413: {
         this.altNumberSetting = SettingCategory.invokeWithDefaults(
            settingGroup2, ((Rotation.Companion)(obj)).resolveFactorAlt(KotlinReflectBridge.unboxFloat(item4)), "Yaw", null, -180, 180, 2, null, ((kotlin.jvm.functions.Function0) () -> DungeonNodeDraft.shouldExtendedToggle(this)), null, 324, null
         );
         settingGroup2 = this.secondarySettingGroup;
         EtherwarpDungeonNode etherwarpDungeonNode3 = dungeonNode instanceof EtherwarpDungeonNode ? (EtherwarpDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof EtherwarpDungeonNode) {
            Rotation rotation4 = etherwarpDungeonNode3.getRotation();
            if (rotation4 != null) {
               item5 = rotation4.getPitch();
               break label413;
            }
         }

         item5 = rotation2.getPitch();
      }

      label407: {
         this.fallbackNumberSetting = SettingCategory.invokeWithDefaults(settingGroup2, ((java.lang.Number)(item5)), "Pitch", null, -90, 90, 2, null, ((kotlin.jvm.functions.Function0) () -> DungeonNodeDraft.shouldExtendedToggleSecondary(this)), null, 324, null);
         this.altSettingGroup = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.ROTATE);
         settingGroup2 = this.altSettingGroup;
         int index = (
                  dungeonNode instanceof RotateDungeonNode
                     ? (dungeonNode instanceof RotateDungeonNode ? (RotateDungeonNode)dungeonNode : null).getTargetPos()
                     : null
               )
               != null
            ? 1
            : 0;
         String[] strs = new String[]{"Rotation", "Block"};
         this.selectSetting = SettingCategory.invokeWithDefaultsExtra(settingGroup2, index, "Look At", null, strs, null, null, 52, null);
         settingGroup2 = this.altSettingGroup;
         item6 = Rotation.COMPANION;
         RotateDungeonNode rotateDungeonNode = dungeonNode instanceof RotateDungeonNode ? (RotateDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof RotateDungeonNode) {
            Rotation rotation5 = rotateDungeonNode.getRotation();
            if (rotation5 != null) {
               item7 = rotation5.getYaw();
               break label407;
            }
         }

         item7 = rotation2.getYaw();
      }

      label401: {
         this.extraNumberSetting = SettingCategory.invokeWithDefaults(
            settingGroup2, ((Rotation.Companion)(item6)).resolveFactorAlt(KotlinReflectBridge.unboxFloat(item7)), "Yaw", null, -180, 180, 2, null, ((kotlin.jvm.functions.Function0) () -> DungeonNodeDraft.shouldSelectSetting(this)), null, 324, null
         );
         settingGroup2 = this.altSettingGroup;
         RotateDungeonNode rotateDungeonNode2 = dungeonNode instanceof RotateDungeonNode ? (RotateDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof RotateDungeonNode) {
            Rotation rotation6 = rotateDungeonNode2.getRotation();
            if (rotation6 != null) {
               item8 = rotation6.getPitch();
               break label401;
            }
         }

         item8 = rotation2.getPitch();
      }

      label395: {
         this.auxNumberSetting = SettingCategory.invokeWithDefaults(settingGroup2, ((java.lang.Number)(item8)), "Pitch", null, -90, 90, 2, null, ((kotlin.jvm.functions.Function0) () -> DungeonNodeDraft.shouldSelectSettingSecondary(this)), null, 324, null);
         dungeonNodeDraft = this;
         settingGroup2 = this.altSettingGroup;
         RotateDungeonNode rotateDungeonNode3 = dungeonNode instanceof RotateDungeonNode ? (RotateDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof RotateDungeonNode) {
            BlockPos targetPos2 = rotateDungeonNode3.getTargetPos();
            if (targetPos2 != null) {
               BlockPos pos4 = targetPos2;
               DungeonNodeDraft.Companion companion2 = COMPANION;
               SettingCategory settingCategory3 = settingGroup2;
               String text4 = companion2.resolveVarGet(pos4);
               dungeonNodeDraft = this;
               settingGroup2 = settingCategory3;
               text2 = text4;
               break label395;
            }
         }

         text2 = null;
      }

      if (text2 == null) {
         text2 = "";
      }

      dungeonNodeDraft.altTextSetting = SettingCategory.invokeWithDefaults(
         settingGroup2, text2, "Target Block", "World coordinates: x y z", 0, ((kotlin.jvm.functions.Function0) () -> DungeonNodeDraft.shouldSelectSettingAlt(this)), null, 40, null
      );
      settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.LEFT_CLICK);
      String text5 = dungeonNode instanceof LeftClickItemDungeonNode
         ? (dungeonNode instanceof LeftClickItemDungeonNode ? (LeftClickItemDungeonNode)dungeonNode : null).getItemName()
         : null;
      if (text5 == null) {
         text5 = "";
      }

      this.fallbackTextSetting = SettingCategory.invokeWithDefaults(
         settingGroup2,
         text5,
         "Item Name",
         "Match part of a hotbar item's name. Wither Blade or any blade's name matches all wither blades",
         0,
         null,
         null,
         56,
         null
      );
      settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.RIGHT_CLICK);
      String text6 = dungeonNode instanceof RightClickItemDungeonNode
         ? (dungeonNode instanceof RightClickItemDungeonNode ? (RightClickItemDungeonNode)dungeonNode : null).getItemName()
         : null;
      if (text6 == null) {
         text6 = "";
      }

      this.extraTextSetting = SettingCategory.invokeWithDefaults(
         settingGroup2,
         text6,
         "Item Name",
         "Match part of a hotbar item's name. Wither Blade or any blade's name matches all wither blades",
         0,
         null,
         null,
         56,
         null
      );
      this.deferredToggleSetting = SettingCategory.invokeWithDefaults(
         (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.RIGHT_CLICK),
         ((dungeonNode instanceof RightClickItemDungeonNode) && ((dungeonNode instanceof RightClickItemDungeonNode ? (RightClickItemDungeonNode)dungeonNode : null).isAwaitSecret())),
         "Await Secret",
         "Wait until you are looking at a secret block before right-clicking (like chest, essence, etc.)",
         null,
         null,
         24,
         null
      );
      settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.SWAP_ITEM);
      String text7 = dungeonNode instanceof SwapItemDungeonNode
         ? (dungeonNode instanceof SwapItemDungeonNode ? (SwapItemDungeonNode)dungeonNode : null).getItemName()
         : null;
      if (text7 == null) {
         text7 = "";
      }

      this.auxTextSetting = SettingCategory.invokeWithDefaults(
         settingGroup2,
         text7,
         "Item Name",
         "Match part of a hotbar item's name. Wither Blade or any blade's name matches all wither blades",
         0,
         null,
         null,
         56,
         null
      );
      this.pendingToggleSetting = SettingCategory.invokeWithDefaults(
         (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.MOVEMENT_RECORDER),
         ((dungeonNode instanceof MovementRecorderDungeonNode) && ((dungeonNode instanceof MovementRecorderDungeonNode ? (MovementRecorderDungeonNode)dungeonNode : null).isRecordRotation())),
         "Record Rotation",
         "Re-record after changing this. When off, your camera is locked while recording.",
         null,
         null,
         24,
         null
      );
      String text8 = dungeonNode instanceof MovementRecorderDungeonNode
         ? (dungeonNode instanceof MovementRecorderDungeonNode ? (MovementRecorderDungeonNode)dungeonNode : null).getRecording()
         : null;
      if (text8 == null) {
         text8 = "";
      }

      label375: {
         this.text = text8;
         this.rotation = dungeonNode instanceof MovementRecorderDungeonNode
            ? (dungeonNode instanceof MovementRecorderDungeonNode ? (MovementRecorderDungeonNode)dungeonNode : null).getStartRotation()
            : null;
         settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.WALK);
         WalkDungeonNode walkDungeonNode = dungeonNode instanceof WalkDungeonNode ? (WalkDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof WalkDungeonNode) {
            item9 = walkDungeonNode.getDirection();
            if (item9 != null) {
               break label375;
            }
         }

         item9 = WalkDirection.Forward;
      }

      int index2 = ((Enum)item9).ordinal();
      Iterable entries3 = WalkDirection.getEntries();
      String text9 = "Movement relative to where you are facing";
      String text10 = "Direction";
      int index3 = index2;
      SettingCategory settingCategory4 = settingGroup2;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries3, 10));

      for (Object item2 : entries3) {
         WalkDirection walkDirection = (WalkDirection)item2;
         list2.add(walkDirection.name());
      }

      label363: {
         List list3 = (List)list2;
         Collection collection = list3;
         this.secondarySelectSetting = SettingCategory.invokeWithDefaultsExtra(settingCategory4, index3, text10, text9, (String[])collection.toArray(new String[0]), null, null, 48, null);
         this.extendedNumberSetting = SettingCategory.invokeWithDefaults(
            (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.WALK),
            dungeonNode instanceof WalkDungeonNode
               ? (dungeonNode instanceof WalkDungeonNode ? (WalkDungeonNode)dungeonNode : null).getDistance()
               : 1.0,
            "Distance",
            "Blocks to walk from the node",
            0.01,
            1000,
            2,
            null,
            null,
            null,
            448,
            null
         );
         dungeonNodeDraft = this;
         settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.DUNGEON_BREAKER);
         DungeonBreakerDungeonNode dungeonBreakerDungeonNode = dungeonNode instanceof DungeonBreakerDungeonNode ? (DungeonBreakerDungeonNode)dungeonNode : null;
         if (dungeonNode instanceof DungeonBreakerDungeonNode) {
            List blocks = dungeonBreakerDungeonNode.getBlocks();
            if (blocks != null) {
               Iterable iterable = blocks;
               DungeonNodeDraft.Companion companion3 = COMPANION;
               settingCategory4 = settingGroup2;
               Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item3 : iterable) {
                  BlockPos pos5 = (BlockPos)item3;
                  list4.add(companion3.resolveVarGet(pos5));
               }

               List list5 = (List)list4;
               dungeonNodeDraft = this;
               settingGroup2 = settingCategory4;
               list = list5;
               break label363;
            }
         }

         list = null;
      }

      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      dungeonNodeDraft.entry = SettingCategory.invokeWithDefaults(settingGroup2, list, "Blocks", "One world position per entry: x y z", 4096, 64, null, null, 96, null);
      this.cachedToggleSetting = SettingCategory.invokeWithDefaults(
         (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.DUNGEON_BREAKER),
         ((dungeonNode instanceof DungeonBreakerDungeonNode) && ((dungeonNode instanceof DungeonBreakerDungeonNode ? (DungeonBreakerDungeonNode)dungeonNode : null).isTunnel())),
         "Tunnel",
         "Mine and walk through a straight, two-block-high tunnel. Ignores the Legit Dungeon Breaker setting.",
         null,
         null,
         24,
         null
      );
      settingGroup2 = (SettingCategory)MapsKt.getValue(this.entries, DungeonNodeType.CHAT);
      String text11 = dungeonNode instanceof ChatDungeonNode
         ? (dungeonNode instanceof ChatDungeonNode ? (ChatDungeonNode)dungeonNode : null).getMessage()
         : null;
      if (text11 == null) {
         text11 = "";
      }

      this.extendedTextSetting = SettingCategory.invokeWithDefaults(settingGroup2, text11, "Message", "Start with / to run a command", 256, null, null, 48, null);
   }

   public DungeonNodeDraft(BlockPos pos, Rotation rotation2, DungeonNode dungeonNode, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         dungeonNode = null;
      }

      this(pos, rotation2, dungeonNode);
   }

   public final SettingCategory getSettingGroup() {
      return this.settingGroup;
   }

   public final TextSetting getText() {
      return this.textSetting;
   }

   public final SliderSetting getNumber() {
      return this.numberSetting;
   }

   public final ToggleSetting getToggle() {
      return this.toggleSetting;
   }

   public final SliderSetting getSecondaryNumber() {
      return this.secondaryNumberSetting;
   }

   public final ToggleSetting getSecondaryToggle() {
      return this.secondaryToggleSetting;
   }

   public final ToggleSetting getAltToggle() {
      return this.altToggleSetting;
   }

   public final Map getEntries() {
      return this.entries;
   }

   public final TextSetting getSecondaryText() {
      return this.secondaryTextSetting;
   }

   public final ToggleSetting getAuxToggle() {
      return this.auxToggleSetting;
   }

   public final ToggleSetting getExtendedToggle() {
      return this.extendedToggleSetting;
   }

   public final SliderSetting getAltNumber() {
      return this.altNumberSetting;
   }

   public final SliderSetting getFallbackNumber() {
      return this.fallbackNumberSetting;
   }

   public final ToggleSetting getPendingToggle() {
      return this.pendingToggleSetting;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   public final void setRotation(Rotation rotation2) {
      this.rotation = rotation2;
   }

   public final int getCount() {

      Object obj;
      try {
         obj = this;
         obj = KotlinResultUtils.of(MovementRecordingCodec.INSTANCE.decodeRecording(((DungeonNodeDraft)obj).text).getFrames().size());
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Integer intVal = 0;
      return ((Number)(KotlinResultUtils.isFailure(obj) ? intVal : obj)).intValue();
   }

   public final StringListSetting getEntry() {
      return this.entry;
   }

   public final DungeonNode resolveDungeonNode(DungeonNodeType dungeonNodeType, BlockPos pos) {
      BlockPos pos2 = pos;
      if (pos == null) {
         pos2 = COMPANION.extractBlockPos((String)this.textSetting.getValue(), "Position");
      }

      BlockPos pos3 = pos2;

      DungeonNode dungeonNode = switch (dungeonNodeType) {
         case ETHERWARP -> {
            BlockPos pos4 = COMPANION.extractBlockPos((String)this.secondaryTextSetting.getValue(), "Target Block");
            if (Objects.equals(pos4, pos3)) {
               String str = "Etherwarp target must differ from the node position.";
               throw new IllegalArgumentException(str.toString());
            }

            yield new EtherwarpDungeonNode(pos4, ((Boolean)(this.extendedToggleSetting.getValue())).booleanValue()
                  ? new Rotation(((Number)this.altNumberSetting.getValue()).floatValue(), ((Number)this.fallbackNumberSetting.getValue()).floatValue())
                  : null, (Boolean)this.auxToggleSetting.getValue(), pos3, 0, false, 0, false, false);
         }
         case ROTATE -> (DungeonNode)(
         new RotateDungeonNode(((Number)this.selectSetting.getValue()).intValue() == 0
               ? new Rotation(((Number)this.extraNumberSetting.getValue()).floatValue(), ((Number)this.auxNumberSetting.getValue()).floatValue())
               : null, ((Number)this.selectSetting.getValue()).intValue() == 1 ? COMPANION.extractBlockPos((String)this.altTextSetting.getValue(), "Target Block") : null, pos3, 0, false, 0, false, false)
      );
         case LEFT_CLICK -> (DungeonNode)(
         new LeftClickItemDungeonNode(this.resolveCannotEmpty((String)this.fallbackTextSetting.getValue(), "Item Name"), pos3, 0, false, 0, false, false)
      );
         case RIGHT_CLICK -> (DungeonNode)(
         new RightClickItemDungeonNode(this.resolveCannotEmpty((String)this.extraTextSetting.getValue(), "Item Name"), (Boolean)this.deferredToggleSetting.getValue(), pos3, 0, false, 0, false, false)
      );
         case SWAP_ITEM -> (DungeonNode)(
         new SwapItemDungeonNode(this.resolveCannotEmpty((String)this.auxTextSetting.getValue(), "Item Name"), pos3, 0, false, 0, false, false)
      );
         case MOVEMENT_RECORDER -> {
            if (this.text.length() <= 0) {
               String text2 = "Record movement before saving this node.";
               throw new IllegalArgumentException(text2.toString());
            }

            MovementRecorderDungeonNode movementRecorderDungeonNode = new MovementRecorderDungeonNode((Boolean)this.pendingToggleSetting.getValue(), this.rotation, this.text, pos3, 0, false, 0, false, false);
            movementRecorderDungeonNode.getText();
            yield movementRecorderDungeonNode;
         }
         case WALK -> (DungeonNode)(
         new WalkDungeonNode((WalkDirection)WalkDirection.getEntries().get(((Number)this.secondarySelectSetting.getValue()).intValue()), ((Number)this.extendedNumberSetting.getValue()).doubleValue(), pos3, 0, false, 0, false, false)
      );
         case DUNGEON_BREAKER -> {
            if (((Collection)this.entry.getValue()).isEmpty()) {
               String text3 = "Add or record at least one block.";
               throw new IllegalArgumentException(text3.toString());
            }

            Iterable value = (Iterable)this.entry.getValue();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(value, 10));
            int idx = 0;

            for (Object item : value) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               String text4 = (String)item;
               list.add(COMPANION.extractBlockPos(text4, "Block " + (index + 1)));
            }

            List list2 = CollectionsKt.distinct((List)list);
            boolean value2 = (Boolean)this.cachedToggleSetting.getValue();
            Object obj = null;
            short mask = 768;
            boolean flag = false;
            boolean matched = false;
            boolean matched2 = false;
            boolean matched3 = false;
            byte sizeDp = 0;
            boolean matched4 = false;
            byte sizeDp2 = 0;
            boolean matched5 = value2;
            List list3 = list2;
            DungeonBreakerDungeonNode dungeonBreakerDungeonNode = new DungeonBreakerDungeonNode(
               list3, matched5, pos3, sizeDp2, matched4, sizeDp, matched3, matched2, matched, flag, mask, (DefaultConstructorMarker)obj
            );
            if (dungeonBreakerDungeonNode.isTunnel()) {
               new DungeonTunnelValidator(dungeonBreakerDungeonNode);
            }

            yield dungeonBreakerDungeonNode;
         }
         case CHAT -> (DungeonNode)(
         new ChatDungeonNode(this.resolveCannotEmpty((String)this.extendedTextSetting.getValue(), "Message"), pos3, 0, false, 0, false, false)
      );
         default -> throw new NoWhenBranchMatchedException();
      };
      dungeonNode.setSecretCounter(((Number)this.numberSetting.getValue()).intValue());
      dungeonNode.setAwaitBat((Boolean)this.toggleSetting.getValue());
      dungeonNode.setNextDelay(((Number)this.secondaryNumberSetting.getValue()).intValue());
      dungeonNode.setManual((Boolean)this.secondaryToggleSetting.getValue());
      dungeonNode.setChain((Boolean)this.altToggleSetting.getValue());
      dungeonNode.setStart((Boolean)this.fallbackToggleSetting.getValue());
      dungeonNode.setEnd((Boolean)this.extraToggleSetting.getValue());
      return dungeonNode;
   }

   public static DungeonNode invokeWithDefaults(DungeonNodeDraft dungeonNodeDraft, DungeonNodeType dungeonNodeType, BlockPos pos, int idx, Object obj) {
      if ((idx & 2) != 0) {
         pos = null;
      }

      return dungeonNodeDraft.resolveDungeonNode(dungeonNodeType, pos);
   }

   private String resolveCannotEmpty(String str, String str2) {
      if (StringsKt.isBlank(str)) {
         String text2 = str2 + " cannot be empty.";
         throw new IllegalArgumentException(text2.toString());
      } else {
         return str;
      }
   }

   public static final boolean shouldExtendedToggle(DungeonNodeDraft dungeonNodeDraft) {
      return !(Boolean)dungeonNodeDraft.extendedToggleSetting.getValue();
   }

   public static final boolean shouldExtendedToggleSecondary(DungeonNodeDraft dungeonNodeDraft) {
      return !(Boolean)dungeonNodeDraft.extendedToggleSetting.getValue();
   }

   public static final boolean shouldSelectSetting(DungeonNodeDraft dungeonNodeDraft) {
      return ((Number)dungeonNodeDraft.selectSetting.getValue()).intValue() != 0;
   }

   public static final boolean shouldSelectSettingSecondary(DungeonNodeDraft dungeonNodeDraft) {
      return ((Number)dungeonNodeDraft.selectSetting.getValue()).intValue() != 0;
   }

   public static final boolean shouldSelectSettingAlt(DungeonNodeDraft dungeonNodeDraft) {
      return ((Number)dungeonNodeDraft.selectSetting.getValue()).intValue() != 1;
   }

   public static final class Companion {
      public Companion() {
      }

      public final String resolveVarGet(BlockPos pos) {
         return pos.getX() + " " + pos.getY() + " " + pos.getZ();
      }

      public final BlockPos extractBlockPos(String str, String str2) {
      List list = null;
         CharSequence text2 = StringsKt.trim(str).toString();
         Regex regex = new Regex("[\\s,]+");
         byte sizeDp = 0;
         List list2 = regex.split(text2, sizeDp);
         Iterable iterable = list2;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            String text3 = (String)item;
            list3.add(StringsKt.toIntOrNull(text3));
         }

         boolean matched;
         label48: {
            list = (List)list3;
            if (list.size() == 3) {
               Iterable iterable2 = list;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  matched = true;
               } else {
                  label60: {
                     for (Object item2 : iterable2) {
                        Integer intVal = (Integer)item2;
                        if (intVal == null) {
                           matched = false;
                           break label60;
                        }
                     }

                     matched = true;
                  }
               }

               if (matched) {
                  matched = true;
                  break label48;
               }
            }

            matched = false;
         }

         if (!matched) {
            String text4 = str2 + " must contain three whole numbers: x y z.";
            throw new IllegalArgumentException(text4.toString());
         } else {
            return new BlockPos(((Number)list.get(0)).intValue(), ((Number)list.get(1)).intValue(), ((Number)list.get(2)).intValue());
         }
      }

      public static BlockPos invokeWithDefaults(DungeonNodeDraft.Companion companion, String str, String str2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            str2 = "Position";
         }

         return companion.extractBlockPos(str, str2);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   

   public DungeonNodeDraft(BlockPos pos, Rotation rotation2) {
      this(pos, rotation2, (DungeonNode) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
