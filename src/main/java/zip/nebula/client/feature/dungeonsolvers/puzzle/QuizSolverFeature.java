package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
public final class QuizSolverFeature implements FeatureBase {

    public static final QuizSolverFeature INSTANCE = new QuizSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final List ITEMS;

    public static final SettingCategory quizSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Quiz Solver", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Quiz Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> QuizSolverFeature.handleQuizSolver(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Quiz", null, ((kotlin.jvm.functions.Function0) QuizSolverFeature::shouldQuizSolver), null, 20, null);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));

    public static DungeonRoom aimState;

    public static List items;

    public static final String[] TEXT_ARRAY = new String[3];

    public static boolean active;

    public static BlockPos targetPos;

    public static PuzzleCompletionState puzzleCompletionState;

    public static boolean yikes;

    public static boolean currentActive;

    public static final Regex MATCH_REGEX = new Regex("^([\u24d0\u24d1\u24d2])\\s+(.+)$");

    public static final Map ENTRIES_BY_KEY;

    public static final boolean shouldQuizSolver() {
        return !INSTANCE.getEnabled();
    }

    private DungeonRoom resolveAimState() {
        DungeonRoom dungeonRoom = this.resolveAimStateNow();
        if (dungeonRoom != aimState) {
            targetPos = null;
            aimState = dungeonRoom;
        }
        return dungeonRoom;
    }

    private void updateQuizSolver() {
        items = null;
        KotlinReflectBridge.ArraysKt_fill$default(TEXT_ARRAY, null, 0, 0, 6, null);
        active = false;
        targetPos = null;
        timeoutTimer.reset();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        this.updateQuizSolverNow();
        this.updateQuizSolverDirect();
        DungeonRoom dungeonRoom = this.resolveAimState();
        if (dungeonRoom != null) {
            DungeonRoom dungeonRoom2 = dungeonRoom;
            targetPos = this.resolveBlockPosAlt(dungeonRoom2);
        }
    }

    private void updateQuizSolverNow() {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
            PuzzleCompletionState puzzleCompletionState2 = (PuzzleCompletionState) DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryEntries().get(DungeonPuzzleType.QUIZ);
            if (puzzleCompletionState2 != null) {
                PuzzleCompletionState puzzleCompletionState3 = puzzleCompletionState2;
                if (puzzleCompletionState == PuzzleCompletionState.FAILED && puzzleCompletionState3 == PuzzleCompletionState.UNSOLVED) {
                    this.updateQuizSolver();
                    yikes = false;
                    currentActive = false;
                }
                puzzleCompletionState = puzzleCompletionState3;
                if (puzzleCompletionState3 == PuzzleCompletionState.FAILED) {
                    yikes = true;
                }
                if (puzzleCompletionState3 == PuzzleCompletionState.SOLVED) {
                    currentActive = true;
                }
                if (yikes || currentActive) {
                    targetPos = null;
                }
            }
        }
    }


    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private BlockPos resolveBlockPos(BlockPos pos) {
        BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
        return Objects.equals(loadedBlockState.getBlock(), Blocks.STONE_BUTTON) && loadedBlockState.getValue(BlockStateProperties.ATTACH_FACE) == AttachFace.WALL ? pos.relative(((Direction) loadedBlockState.getValue(BlockStateProperties.HORIZONTAL_FACING)).getOpposite()) : null;
    }

    public static final boolean isDungeonRoom(DungeonRoom dungeonRoom, ArmorStand armorStand) {
        return armorStand.isAlive() && !armorStand.isRemoved() && DungeonRoomCatalog.INSTANCE.resolveEntry(armorStand.blockPosition()) == dungeonRoom;
    }


    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }



    private DungeonRoom resolveAimStateNow() {
        if (!this.getEnabled() || !DungeonBossPhaseTracker.INSTANCE.isActive() || DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() || MinecraftAccessor.getLevel() == null || MinecraftAccessor.getPlayer() == null) {
            return null;
        } else if (!yikes && !currentActive) {
            PuzzleCompletionState puzzleCompletionState2 = (PuzzleCompletionState) DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryEntries().get(DungeonPuzzleType.QUIZ);
            if (puzzleCompletionState2 != PuzzleCompletionState.FAILED && puzzleCompletionState2 != PuzzleCompletionState.SOLVED) {
                if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.QUIZ), true)) {
                    return null;
                } else {
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
                    if (dungeonRoom == null) {
                        return null;
                    } else {
                        DungeonRoom dungeonRoom2 = dungeonRoom;
                        if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.QUIZ.getLabel())) {
                            return null;
                        } else {
                            return puzzleCompletionState2 != null || dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED ? dungeonRoom2 : null;
                        }
                    }
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private BlockPos resolveBlockPosAlt(DungeonRoom dungeonRoom) {
        if (items == null) {
            return null;
        } else {
            List list = items;
            Iterable indices = ArraysKt.getIndices(TEXT_ARRAY);
            Object obj = null;
            boolean flag = false;
            Iterator it = indices.iterator();
            Object item;
            while (true) {
                if (!it.hasNext()) {
                    item = (Integer) (!flag ? null : obj);
                    break;
                }
                Object item2 = it.next();
                int idx = ((Number) item2).intValue();
                if (CollectionsKt.contains(list, TEXT_ARRAY[idx])) {
                    if (flag) {
                        item = null;
                        break;
                    }
                    obj = item2;
                    flag = true;
                }
            }
            if (item == null) {
                return null;
            } else {
                int index = ((Number)(item)).intValue();
                DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                if (unknown != null) {
                    RoomTransform roomTransform = unknown.getRoomTransform();
                    if (roomTransform != null) {
                        return roomTransform.localToWorldPos((BlockPos) ITEMS.get(index));
                    }
                }
                return null;
            }
        }
    }


    private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
        String[] strs = TEXT_ARRAY;
        int idx = 0;
        int length = strs.length;
        boolean flag;
        flag = ((0) != 0);
        for (; idx < length; idx++) {
            String str = strs[idx];
            if (str == null) {
                flag = ((1) != 0);
                break;
            }
            }
        if (flag) {
            return false;
        } else {
            AABB bounds = new AABB((double) dungeonRoom.getGridX() - 15.0, 68.0, (double) dungeonRoom.getGridZ() - 15.0, (double) dungeonRoom.getGridX() + 16.0, 80.0, (double) dungeonRoom.getGridZ() + 16.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            int index = 0;
            List list = SequencesKt.toList(SequencesKt.mapNotNull(SequencesKt.filter(SequencesKt.filter(sequence, QuizSolverFeature.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> QuizSolverFeature.isDungeonRoom(dungeonRoom, (ArmorStand) armorStand))), ((kotlin.jvm.functions.Function1) armorStand -> QuizSolverFeature.formatText((ArmorStand) armorStand))));
            String[] strs2 = TEXT_ARRAY;
            int index2 = 0;
            index = strs2.length;
            flag = true;
            for (; index2 < index; index2++) {
                String text = strs2[index2];
                String text2 = text;
                Iterable iterable = list;
                boolean matchedOption;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matchedOption = false;
                } else {
                    int index3 = 0;
                    for (Object item : iterable) {
                        String text3 = (String) item;
                        if (Objects.equals(text3, text2)) {
                            if (++index3 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    matchedOption = (index3 == 1);
                }
                if (!matchedOption) {
                    flag = false;
                    break;
                }
            }
            return flag;
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return quizSolverCategory;
    }











    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateQuizSolverSafe();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(QuizSolverFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(QuizSolverFeature.class, "auto", "getAuto()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        BlockPos[] posArr = new BlockPos[] { new BlockPos(20, 70, 6), new BlockPos(15, 70, 9), new BlockPos(10, 70, 6) };
        ITEMS = CollectionsKt.listOf(posArr);
        Pair[] pairs = new Pair[] { TuplesKt.to("What is the status of The Watcher?", CollectionsKt.listOf("Stalker")), TuplesKt.to("What is the status of Bonzo?", CollectionsKt.listOf("New Necromancer")), TuplesKt.to("What is the status of Scarf?", CollectionsKt.listOf("Apprentice Necromancer")), TuplesKt.to("What is the status of The Professor?", CollectionsKt.listOf("Professor")), TuplesKt.to("What is the status of Thorn?", CollectionsKt.listOf("Shaman Necromancer")), TuplesKt.to("What is the status of Livid?", CollectionsKt.listOf("Master Necromancer")), TuplesKt.to("What is the status of Sadan?", CollectionsKt.listOf("Necromancer Lord")), TuplesKt.to("What is the status of Maxor, Storm, Goldor, and Necron?", CollectionsKt.listOf("The Wither Lords")), TuplesKt.to("How many total Fairy Souls are there?", CollectionsKt.listOf("289 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Spider's Den?", CollectionsKt.listOf("19 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Spiders Den?", CollectionsKt.listOf("19 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in The End?", CollectionsKt.listOf("12 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in The Farming Islands?", CollectionsKt.listOf("20 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Crimson Isle?", CollectionsKt.listOf("29 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in The Park?", CollectionsKt.listOf("12 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Jerry's Workshop?", CollectionsKt.listOf("5 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Backwater Bayou?", CollectionsKt.listOf("5 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Hub?", CollectionsKt.listOf("80 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in The Hub?", CollectionsKt.listOf("80 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Deep Caverns?", CollectionsKt.listOf("21 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Gold Mine?", CollectionsKt.listOf("12 Fairy Souls")), TuplesKt.to("How many Fairy Souls are there in Dungeon Hub?", CollectionsKt.listOf("7 Fairy Souls")), TuplesKt.to("Which brother is on the Spider's Den?", CollectionsKt.listOf("Rick")), TuplesKt.to("Which brother is on the Spiders Den?", CollectionsKt.listOf("Rick")), TuplesKt.to("What is the name of Rick's brother?", CollectionsKt.listOf("Pat")), TuplesKt.to("What is the name of the vendor in the Hub who sells stained glass?", CollectionsKt.listOf("Wool Weaver")), TuplesKt.to("What is the name of the person that upgrades pets?", CollectionsKt.listOf("Kat")), TuplesKt.to("What is the name of the lady of the Nether?", CollectionsKt.listOf("Elle")), TuplesKt.to("Which villager in the Village gives you a Rogue Sword?", CollectionsKt.listOf("Jamie")), TuplesKt.to("How many unique minions are there?", CollectionsKt.listOf("61 Minions")), null, null, null, null };
        String[] strs = new String[] { "Zombie Spider", "Cave Spider", "Wither Skeleton", "Dashing Spooder", "Broodfather", "Night Spider" };
        pairs[30] = TuplesKt.to("Which of these enemies does not spawn in the Spider's Den?", CollectionsKt.listOf(strs));
        strs = new String[] { "Zombie Spider", "Cave Spider", "Wither Skeleton", "Dashing Spooder", "Broodfather", "Night Spider" };
        pairs[31] = TuplesKt.to("Which of these enemies does not spawn in the Spiders Den?", CollectionsKt.listOf(strs));
        strs = new String[] { "Zombie Villager", "Ghast" };
        pairs[32] = TuplesKt.to("Which of these monsters only spawns at night?", CollectionsKt.listOf(strs));
        strs = new String[] { "Zoomer Dragon", "Weak Dragon", "Stonk Dragon", "Holy Dragon", "Boomer Dragon", "Booger Dragon", "Older Dragon", "Elder Dragon", "Stable Dragon", "Professor Dragon" };
        pairs[33] = TuplesKt.to("Which of these is not a dragon in The End?", CollectionsKt.listOf(strs));
        ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            this.updateQuizSolverNow();
            if (!yikes && !currentActive) {
                String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
                if (str.startsWith("[STATUE] Oruo the Omniscient: ")) {
                    this.updateQuizSolver();
                    String trimmed = StringsKt.removePrefix(str, "[STATUE] Oruo the Omniscient: ");
                    currentActive = trimmed.contains("answered the final question correctly!");
                    yikes = trimmed.startsWith("Yikes");
                } else {
                    MatchResult match = MATCH_REGEX.matchEntire(str);
                    if (match == null) {
                        if (KotlinReflectBridge.StringsKt_endsWith$default_2(str, '?', false, 2, null)) {
                            List list;
                            if (Objects.equals(str, "What SkyBlock year is it?")) {
                                long val = (System.currentTimeMillis() / (long) 1000 - (long) 1560276000) / (long) 446400 + 1L;
                                list = CollectionsKt.listOf("Year " + val);
                            } else {
                                list = Objects.equals(str, "glass?") ? (List) ENTRIES_BY_KEY.get("What is the name of the vendor in the Hub who sells stained glass?") : (List) ENTRIES_BY_KEY.get(str);
                            }
                            if (list != null) {
                                List list2 = list;
                                this.updateQuizSolver();
                                items = list2;
                            }
                        }
                    } else if (items != null) {
                        int idx = KotlinReflectBridge.StringsKt_indexOf$default_2("\u24d0\u24d1\u24d2", (String) match.getGroupValues().get(1), 0, false, 6, null);
                        String text = StringsKt.trim((String) match.getGroupValues().get(2)).toString();
                        TEXT_ARRAY[idx] = text;
                        DungeonRoom dungeonRoom = this.resolveAimState();
                        BlockPos pos;
                        if (dungeonRoom != null) {
                            DungeonRoom dungeonRoom2 = dungeonRoom;
                            pos = this.resolveBlockPosAlt(dungeonRoom2);
                        } else {
                            pos = null;
                        }
                        targetPos = pos;
                    }
                }
            }
        }
    }

    public static final Unit handleQuizSolver(boolean flag) {
        if (!flag) {
            INSTANCE.updateQuizSolverSafe();
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        DungeonRoom dungeonRoom = this.resolveAimStateNow();
        if (dungeonRoom != null) {
            DungeonRoom dungeonRoom2 = dungeonRoom;
            if (dungeonRoom2 == aimState && !currentActive) {
                if (targetPos != null) {
                    BlockPos pos = targetPos;
                    BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
                    if (loadedBlockState.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos)) {
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), ColorUtil.withAlpha(Color.GREEN, 80), Color.GREEN, 0.0, false, false, 8, null);
                    }
                }
            }
        }
    }

    public static final String formatText(ArmorStand armorStand) {
        String str = null;
        Component customName = armorStand.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String text2 = NebulaRuntime.parseTextSecondary(text);
                if (text2 != null) {
                    String text3 = StringsKt.trim(text2).toString();
                    if (text3 != null) {
                        label32: {
                            String text4 = text3;
                            MatchResult match = MATCH_REGEX.matchEntire(text4);
                            if (match != null) {
                                List groups = match.getGroupValues();
                                if (groups != null) {
                                    String text5 = (String) groups.get(2);
                                    if (text5 != null) {
                                        str = StringsKt.trim(text5).toString();
                                        if (str != null) {
                                            break label32;
                                        }
                                    }
                                }
                            }
                            str = text4;
                        }
                        String text6 = str;
                        return StringsKt.removeSuffix(text6, ".");
                    }
                }
            }
        }
        return null;
    }

    private void updateQuizSolverSafe() {
        this.updateQuizSolver();
        aimState = null;
        puzzleCompletionState = null;
        yikes = false;
        currentActive = false;
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.getAuto() && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null) && MinecraftAccessor.getInstance().gui.screen() == null) {
            this.updateQuizSolverNow();
            DungeonRoom dungeonRoom = this.resolveAimState();
            if (dungeonRoom != null) {
                DungeonRoom dungeonRoom2 = dungeonRoom;
                if (!currentActive && MinecraftAccessor.getInstance().gameMode != null && !MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy()) {
                    BlockPos pos = this.resolveBlockPosAlt(dungeonRoom2);
                    if (pos != null) {
                        BlockPos pos2 = pos;
                        if (this.canDungeonRoom(dungeonRoom2)) {
                            Iterable HORIZONTAL = Plane.HORIZONTAL;
                            boolean flag;
                            if (HORIZONTAL instanceof Collection && ((Collection) HORIZONTAL).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it = HORIZONTAL.iterator();
                                flag = false;
                                while (it.hasNext()) {
                                    Object obj = it.next();
                                    Direction direction = (Direction) obj;
                                    BlockPos pos3 = pos2.relative(direction);
                                    BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos3);
                                    if (Objects.equals(INSTANCE.resolveBlockPos(pos3), pos2) && (Boolean) loadedBlockState.getValue(BlockStateProperties.POWERED)) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            if (!flag) {
                                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                                Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, 4.5, null, true, false, false, false, false, false, false, null, 2036, null);
                                if (rotation != null) {
                                    Rotation rotation2 = rotation;
                                    BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotation2, 4.5, false, false, false, false, null, 248, null);
                                    if (blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos2) && !(eyePosition.distanceTo(blockHitResult.getLocation()) > 4.5)) {
                                        PlayerInteractionUtil.interactBlockDefault(blockHitResult, null, 2, null);
                                        timeoutTimer.reset();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateQuizSolverDirect() {
        Object obj = null;
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !yikes && !currentActive && !active) {
            if (items != null) {
                List list = items;
                String[] strs = TEXT_ARRAY;
                int idx = 0;
                int length = strs.length;
                boolean flag;
                flag = false;
                for (; idx < length; idx++) {
                    String str = strs[idx];
                    if (str == null) {
                        flag = true;
                        break;
                    }
                    }
                if (!flag) {
                    Iterable indices = ArraysKt.getIndices(TEXT_ARRAY);
                    Object item = null;
                    boolean matched = false;
                    Iterator it = indices.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            obj = !matched ? null : item;
                            break;
                        }
                        Object item2 = it.next();
                        int index = ((Number) item2).intValue();
                        if (CollectionsKt.contains(list, TEXT_ARRAY[index])) {
                            if (matched) {
                                obj = null;
                                break;
                            }
                            item = item2;
                            matched = true;
                        }
                    }
                    Integer intVal = (Integer) obj;
                    if ((Integer) obj != null) {
                        int index2 = intVal;
                        active = true;
                        NebulaChatLogger.processTextAlternate("Quiz Solver", "\u24d0\u24d1\u24d2".charAt(index2) + " " + TEXT_ARRAY[index2]);
                    }
                }
            }
        }
    }


    public static final class ArmorStandFilter implements Function1 {

        public static final QuizSolverFeature.ArmorStandFilter INSTANCE = new QuizSolverFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }
}
