package zip.nebula.client.feature.dungeonutils.map;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.PointerMatcher;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.MutableSnapshot;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.CornerRadius;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Paint_nonAndroidKt;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawStyle;
import androidx.compose.ui.graphics.drawscope.Fill;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerButton;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.runtime.ComposeFrameClock;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCell;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomTravelController;
import zip.nebula.client.feature.dungeonutils.room.DungeonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonTabTracker;
import zip.nebula.client.feature.dungeonutils.room.ScoreCalculationFeature;
import zip.nebula.client.feature.dungeonutils.room.UnknownDungeonRoom;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
public final class DungeonMapHudRenderer {

    public static final List items;

    @Composable
    static final androidx.compose.runtime.State renderPanel(Setting setting, Composer composer, int idx) {
        boolean flag = (idx & 14 ^ 6) > 4 && composer.changed(setting) || (idx & 6) == 4;
        Object obj = composer.rememberedValue();
        Object item;
        if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
        } else {
            MutableState state = ComposeStateUtils.mutableStateOf(setting.getValue());
            composer.updateRememberedValue(state);
            item = state;
        }
        MutableState state2 = (MutableState) item;
        item = setting;
        flag = composer.changed(state2) | ((idx & 14 ^ 6) > 4 && composer.changedInstance(setting) || (idx & 6) == 4);
        obj = composer.rememberedValue();
        Object item2;
        if (!flag && obj != Composer.Companion.getEmpty()) {
            item2 = obj;
        } else {
            item2 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> DungeonMapHudRenderer.resolveDisposableEffect(state2, setting, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
            item = setting;
            Function1 callback = (Function1) item2;
            composer.updateRememberedValue(callback);
            item2 = callback;
        }
        EffectsKt.DisposableEffect(item, (Function1) item2, composer, 14 & idx);
        return state2;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer2, int idx) {
        DungeonMapHudTasks.renderContent(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Modifier modifier, Function2 block, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        DungeonMapHudTasks.renderPanel(modifier, block, callback, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Modifier modifier, String str, String str2, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        DungeonMapHudTasks.renderPanel(modifier, str, str2, callback, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(RowScope rowScope, String str, String str2, long longVal, long longVal2, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1149845493);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(longVal) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(longVal2) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(flag) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Horizontal horizontal = Objects.equals(str, "DEATHS") ? Alignment.Companion.getEnd() : Alignment.Companion.getStart();
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, horizontal, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val = flag ? TextUnitKt.getSp(5) : TextUnitKt.getSp(5.5);
            long val2 = flag ? TextUnitKt.getSp(5.5) : TextUnitKt.getSp(6);
            long sp = TextUnitKt.getSp(0.25);
            FontWeight bold = FontWeight.Companion.getBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal2, null, val, null, bold, null, sp, null, null, val2, 0, false, 0, 0, null, body_style, composer2, 102236160 | 14 & index >> 3 | 896 & index >> 6, 0, 128682);
            body_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            val = flag ? TextUnitKt.getSp(7.5) : TextUnitKt.getSp(8);
            val2 = flag ? TextUnitKt.getSp(8) : TextUnitKt.getSp(9);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, longVal, null, val, null, null, null, 0L, null, null, val2, 0, false, 0, 0, null, body_style, composer2, 14 & index >> 6 | 896 & index >> 3, 0, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudRenderer.renderPanel(rowScope, str, str2, longVal, longVal2, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Modifier modifier, boolean flag, androidx.compose.runtime.State state, TextMeasurer textMeasurer, long longVal, long longVal2, boolean flag2, Function2 block, Function1 callback, boolean flag3, boolean flag4, String str, Function1 callback2, Composer composer2, int idx, int changed, int defaultFlags) {
        DungeonMapHudTasks.renderPanel(modifier, flag, state, textMeasurer, longVal, longVal2, flag2, block, callback, flag3, flag4, str, callback2, composer2, idx, changed, defaultFlags);
    }

    @Composable
    static final DungeonMapPalette renderPanel(Composer composer, int idx) {
        return new DungeonMapPalette(resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getNormalRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getRareRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getChampionRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getEntranceRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getFairyRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getPuzzleRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getTrapRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getBloodRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getMimicRoomColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getNormalDoorColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getWitherDoorColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getRoomTextColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getRoomTextOutlineColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getMapOutlineColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getMapShadowColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getClearedColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getCompletedColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getFailedColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getArcherColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getBerserkColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getHealerColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getMageColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getTankColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getUnknownPlayerColor()), resolveTimestampAlt(DungeonMapHudFeature.INSTANCE.getLocalPlayerColor()), null);
    }

    static final List resolveItems() {
        List list;
        try {
            Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(printDungeon, 10));
            for (Object item : printDungeon) {
                DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil) item;
                DungeonRoom room = dungeonRoomNameUtil.getRoom();
                int idx = ((Number) dungeonRoomNameUtil.getPairPrimary().getFirst()).intValue();
                int index = ((Number) dungeonRoomNameUtil.getPairPrimary().getSecond()).intValue();
                String name = room.getData().getName();
                DungeonRoomCategory type = room.getData().getType();
                int secrets = room.getData().getSecrets();
                DungeonRoomCheckmark checkmark = room.getCheckmark();
                Iterable items2 = dungeonRoomNameUtil.getItems();
                DungeonRoomCheckmark dungeonRoomCheckmark = checkmark;
                int index2 = secrets;
                DungeonRoomCategory dungeonRoomCategory = type;
                String str = name;
                int index3 = index;
                int index4 = idx;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
                for (Object item2 : items2) {
                    Pair pair = (Pair) item2;
                    list3.add((Pair) pair.getSecond());
                }
                List list4 = (List) list3;
                list2.add(new RoomOverlay(index4, index3, str, dungeonRoomCategory, index2, dungeonRoomCheckmark, dungeonRoomNameUtil, list4));
            }
            list = (List) list2;
        } catch (ConcurrentModificationException ex) {
            list = CollectionsKt.emptyList();
        }
        return list;
    }

    static final void updateDrawScope(DrawScope drawScope, DungeonGridCell[] dungeonGridCells, DungeonMapPalette dungeonMapPalette, float floatVal) {
        if (DungeonMapHudFeature.INSTANCE.getShowMapShadow()) {
            long backupTimestamp = dungeonMapPalette.getBackupTimestamp();
            Canvas canvas = drawScope.getDrawContext().getCanvas();
            Paint paint = Paint_nonAndroidKt.Paint();
            paint.setAlpha(ComposeGraphics.colorAlpha(backupTimestamp));
            canvas.saveLayer(new Rect(-128.0F, -128.0F, 256.0F, 256.0F), paint);
            long color = ComposeGraphics.colorWithAlpha(backupTimestamp, 1.0F);
            applyWithDefaults(drawScope, dungeonGridCells, dungeonMapPalette, ComposeGraphics.colorBox(color), resolveTimestamp(floatVal), null, 16, null);
            canvas.restore();
        }
        if (DungeonMapHudFeature.INSTANCE.getShowMapOutline()) {
            applyWithDefaults(drawScope, dungeonGridCells, dungeonMapPalette, ComposeGraphics.colorBox(dungeonMapPalette.getPrimaryTimestamp()), 0L, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 1.15F, 0.0F, 0, 0, null, 30, null), 8, null);
        }
        applyWithDefaults(drawScope, dungeonGridCells, dungeonMapPalette, null, 0L, null, 28, null);
    }

    static final void updateDrawScope(DrawScope drawScope, DungeonGridCell[] dungeonGridCells, DungeonMapPalette dungeonMapPalette, Color color, long longVal, DrawStyle drawStyle) {
        int count = DungeonMapCoordinateMapper.INSTANCE.getCount();
        int secondaryCount = DungeonMapCoordinateMapper.INSTANCE.getSecondaryCount();
        int idx = count + secondaryCount;
        float amount = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).intValue();
        float amount2 = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).intValue();
        boolean roundedMapTiles = DungeonMapHudFeature.INSTANCE.getRoundedMapTiles();
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 11; j++) {
                for (int k = 0; k < 11; k++) {
                    DungeonGridCell orNull = (DungeonGridCell) ArraysKt.getOrNull(dungeonGridCells, j * 11 + k);
                    if (orNull != null) {
                        DungeonGridCell dungeonGridCell = orNull;
                        if (!(dungeonGridCell instanceof UnknownDungeonRoom)) {
                            boolean flag = k % 2 == 0 && j % 2 == 0 && dungeonGridCell instanceof DungeonRoom;
                            if (i == 0 != flag) {
                                float amount3 = amount + (float) ((k >> 1) * idx);
                                float amount4 = amount2 + (float) ((j >> 1) * idx);
                                long val = color != null ? ComposeGraphics.colorUnbox(color) : (dungeonGridCell instanceof DungeonDoor && ((DungeonDoor) dungeonGridCell).isOpened() ? resolveTimestamp(dungeonGridCell, dungeonMapPalette) : resolveTimestampExtra(resolveTimestamp(dungeonGridCell, dungeonMapPalette), dungeonGridCell.getCheckmark()));
                                if (flag) {
                                    long val2 = (long) Float.floatToRawIntBits(amount3);
                                    long val3 = (long) Float.floatToRawIntBits(amount4);
                                    long val4 = ComposeUnits.offsetPlus(ComposeUnits.offset(val2 << 32 | val3 & 4294967295L), longVal);
                                    float amount5 = (float) count;
                                    float amount6 = (float) count;
                                    val2 = (long) Float.floatToRawIntBits(amount5);
                                    val3 = (long) Float.floatToRawIntBits(amount6);
                                    long val5 = ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L);
                                    amount5 = roundedMapTiles ? 2.2F : 0.0F;
                                    val2 = (long) Float.floatToRawIntBits(amount5);
                                    val3 = (long) Float.floatToRawIntBits(amount5);
                                    ComposeGraphics.drawRoundRect(drawScope, val, val4, val5, ComposeUnits.cornerRadius(val2 << 32 | val3 & 4294967295L), drawStyle, 0.0F, null, 0, 224);
                                } else {
                                    updateDrawScope(drawScope, amount3, amount4, k, j, dungeonGridCell, val, count, secondaryCount, roundedMapTiles, longVal, drawStyle);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void applyWithDefaults(DrawScope drawScope, DungeonGridCell[] dungeonGridCells, DungeonMapPalette dungeonMapPalette, Color color, long longVal, DrawStyle drawStyle, int idx, Object obj) {
        if ((idx & 4) != 0) {
            color = null;
        }
        if ((idx & 8) != 0) {
            longVal = ComposeUnits.offsetZero();
        }
        if ((idx & 16) != 0) {
            drawStyle = Fill.INSTANCE;
        }
        updateDrawScope(drawScope, dungeonGridCells, dungeonMapPalette, color, longVal, drawStyle);
    }

    static final void updateDrawScope(DrawScope drawScope, float floatVal, float floatVal2, int idx, int index, DungeonGridCell dungeonGridCell, long longVal, int offset, int step, boolean flag, long longVal2, DrawStyle drawStyle) {
        if (idx % 2 == 1 && index % 2 == 1) {
            float amount = floatVal + (float) offset;
            float amount2 = floatVal2 + (float) offset;
            long val = (long) Float.floatToRawIntBits(amount);
            long val2 = (long) Float.floatToRawIntBits(amount2);
            long val3 = ComposeUnits.offsetPlus(ComposeUnits.offset(val << 32 | val2 & 4294967295L), longVal2);
            amount = (float) step;
            amount2 = (float) step;
            val = (long) Float.floatToRawIntBits(amount);
            val2 = (long) Float.floatToRawIntBits(amount2);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal, val3, ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L), 0.0F, drawStyle, null, 0, 104, null);
        } else {
            boolean matched = idx % 2 == 1;
            boolean matched2 = dungeonGridCell instanceof DungeonDoor;
            float amount3 = offset == 16 ? 5.0F : 6.0F;
            float amount4 = matched2 ? 6.0F : (float) offset;
            float amount5 = 2.2F;
            float amount6 = matched ? floatVal + (float) offset - amount5 : floatVal;
            float amount7 = matched ? floatVal2 : floatVal2 + (float) offset - amount5;
            if (matched2) {
                if (matched) {
                    amount7 += amount3;
                } else {
                    amount6 += amount3;
                }
            }
            long val4 = (long) Float.floatToRawIntBits(amount6);
            long val5 = (long) Float.floatToRawIntBits(amount7);
            long val6 = ComposeUnits.offsetPlus(ComposeUnits.offset(val4 << 32 | val5 & 4294967295L), longVal2);
            float amount8 = matched ? (float) step + amount5 * 2.0F : amount4;
            float amount9 = matched ? amount4 : (float) step + amount5 * 2.0F;
            val4 = (long) Float.floatToRawIntBits(amount8);
            val5 = (long) Float.floatToRawIntBits(amount9);
            long val7 = ComposeUnits.sizeRaw(val4 << 32 | val5 & 4294967295L);
            amount8 = flag ? (matched2 ? 1.0F : 0.5F) : 0.0F;
            val4 = (long) Float.floatToRawIntBits(amount8);
            val5 = (long) Float.floatToRawIntBits(amount8);
            ComposeGraphics.drawRoundRect(drawScope, longVal, val6, val7, ComposeUnits.cornerRadius(val4 << 32 | val5 & 4294967295L), drawStyle, 0.0F, null, 0, 224);
        }
    }

    static final void updateDrawScope(DrawScope drawScope, DungeonMapPalette dungeonMapPalette, float floatVal) {
        DungeonMapHudTasks.updateDrawScope(drawScope, dungeonMapPalette, floatVal);
    }

    static final List resolveItems(RoomOverlay roomOverlay) {
        float count = (float) DungeonMapCoordinateMapper.INSTANCE.getCount();
        float secondaryCount = (float) DungeonMapCoordinateMapper.INSTANCE.getSecondaryCount();
        float amount = count + secondaryCount;
        float amount2 = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).intValue();
        float amount3 = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).intValue();
        boolean roundedMapTiles = DungeonMapHudFeature.INSTANCE.getRoundedMapTiles();
        float amount4 = 2.2F;
        Iterable tilePositions = roomOverlay.getTilePositions();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tilePositions, 10));
        for (Object item : tilePositions) {
            Pair pair = (Pair) item;
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            float amount5 = amount2 + (float) (idx >> 1) * amount;
            float amount6 = amount3 + (float) (index >> 1) * amount;
            DungeonMapHudRenderer.RoomShape roomShape;
            if (idx % 2 == 0 && index % 2 == 0) {
                Rect rect = new Rect(amount5, amount6, amount5 + count, amount6 + count);
                float amount7 = roundedMapTiles ? 2.2F : 0.0F;
                long val = (long) Float.floatToRawIntBits(amount7);
                long val2 = (long) Float.floatToRawIntBits(amount7);
                roomShape = new DungeonMapHudRenderer.RoomShape(rect, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), null);
            } else if (idx % 2 == 1 && index % 2 == 1) {
                roomShape = new DungeonMapHudRenderer.RoomShape(new Rect(amount5 + count, amount6 + count, amount5 + count + secondaryCount, amount6 + count + secondaryCount), ComposeTextUnitReflectBridge.CornerRadius$Companion_getZero_kKHJgLs(CornerRadius.Companion), null);
            } else if (idx % 2 == 1) {
                Rect rect2 = new Rect(amount5 + count - amount4, amount6, amount5 + count + secondaryCount + amount4, amount6 + count);
                float amount8 = roundedMapTiles ? 0.5F : 0.0F;
                long val3 = (long) Float.floatToRawIntBits(amount8);
                long val4 = (long) Float.floatToRawIntBits(amount8);
                roomShape = new DungeonMapHudRenderer.RoomShape(rect2, ComposeUnits.cornerRadius(val3 << 32 | val4 & 4294967295L), null);
            } else {
                Rect rect3 = new Rect(amount5, amount6 + count - amount4, amount5 + count, amount6 + count + secondaryCount + amount4);
                float amount9 = roundedMapTiles ? 0.5F : 0.0F;
                long val5 = (long) Float.floatToRawIntBits(amount9);
                long val6 = (long) Float.floatToRawIntBits(amount9);
                roomShape = new DungeonMapHudRenderer.RoomShape(rect3, ComposeUnits.cornerRadius(val5 << 32 | val6 & 4294967295L), null);
            }
            list.add(roomShape);
        }
        return (List) list;
    }

    static final Rect resolveRect(int idx, int index) {
        int count = DungeonMapCoordinateMapper.INSTANCE.getCount();
        float secondaryCount = (float) DungeonMapCoordinateMapper.INSTANCE.getSecondaryCount();
        float amount = (float) count + secondaryCount;
        float amount2 = ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).floatValue() + (float) (idx >> 1) * amount;
        float amount3 = ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).floatValue() + (float) (index >> 1) * amount;
        float amount4 = count == 16 ? 5.0F : 6.0F;
        Rect rect;
        if (idx % 2 == 1) {
            float amount5 = amount2 + (float) count;
            float amount6 = amount3 + amount4;
            long val = (long) Float.floatToRawIntBits(amount5);
            long val2 = (long) Float.floatToRawIntBits(amount6);
            long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            amount6 = 6.0F;
            val = (long) Float.floatToRawIntBits(secondaryCount);
            val2 = (long) Float.floatToRawIntBits(amount6);
            rect = ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(val3, ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L));
        } else {
            float amount7 = amount2 + amount4;
            float amount8 = amount3 + (float) count;
            long val4 = (long) Float.floatToRawIntBits(amount7);
            long val5 = (long) Float.floatToRawIntBits(amount8);
            long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
            amount7 = 6.0F;
            val4 = (long) Float.floatToRawIntBits(amount7);
            val5 = (long) Float.floatToRawIntBits(secondaryCount);
            rect = ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(val6, ComposeUnits.sizeRaw(val4 << 32 | val5 & 4294967295L));
        }
        return rect;
    }

    static final Offset resolveOffset(long longVal, long longVal2, float floatVal, long longVal3) {
        int idx = 0;
        if ((int) (longVal2 >> 32) > 0) {
            idx = 0;
            if ((int) (longVal2 & 4294967295L) > 0) {
                int index = (int) (longVal2 >> 32);
                idx = (int) (longVal2 & 4294967295L);
                float amount = (float) Math.min(index, idx) / 128.0F;
                if (amount <= 0.0F) {
                    return null;
                }
                float amount2 = ((float) ((int) (longVal2 >> 32)) - 128.0F * amount) / 2.0F;
                float amount3 = ((float) ((int) (longVal2 & 4294967295L)) - 128.0F * amount) / 2.0F;
                long val = (long) Float.floatToRawIntBits(amount2);
                long val2 = (long) Float.floatToRawIntBits(amount3);
                long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
                long val4 = ComposeTextUnitReflectBridge.Offset_div_tuRUvjQ(ComposeUnits.offsetMinus(longVal, val3), amount);
                int index2 = (int) (val4 >> 32);
                float amount4 = Float.intBitsToFloat(index2);
                if ((0.0F <= amount4) && (amount4 <= 128.0F)) {
                    index2 = (int) (val4 & 4294967295L);
                    float amount5 = Float.intBitsToFloat(index2);
                    if ((0.0F <= amount5) && (amount5 <= 128.0F)) {
                        float amount6 = 64.0F;
                        float amount7 = 64.0F;
                        long val5 = (long) Float.floatToRawIntBits(amount6);
                        long val6 = (long) Float.floatToRawIntBits(amount7);
                        long val7 = ComposeUnits.offsetMinus(val4, ComposeUnits.offset(val5 << 32 | val6 & 4294967295L));
                        double value = Math.toRadians(-((double) floatVal));
                        float amount8 = (float) Math.cos(value);
                        float amount9 = (float) Math.sin(value);
                        int index3 = (int) (val7 >> 32);
                        int index4 = 0;
                        float amount10 = Float.intBitsToFloat(index3) * amount8;
                        index3 = (int) (val7 & 4294967295L);
                        index4 = 0;
                        amount10 -= Float.intBitsToFloat(index3) * amount9;
                        index3 = (int) (longVal3 >> 32);
                        index4 = 0;
                        float amount11 = amount10 + Float.intBitsToFloat(index3);
                        index4 = (int) (val7 >> 32);
                        amount10 = Float.intBitsToFloat(index4) * amount9;
                        index4 = (int) (val7 & 4294967295L);
                        amount10 += Float.intBitsToFloat(index4) * amount8;
                        index4 = (int) (longVal3 & 4294967295L);
                        float amount12 = amount10 + Float.intBitsToFloat(index4);
                        long val8 = (long) Float.floatToRawIntBits(amount11);
                        long val9 = (long) Float.floatToRawIntBits(amount12);
                        return ComposeUnits.offsetBox(ComposeUnits.offset(val8 << 32 | val9 & 4294967295L));
                    }
                }
                return null;
            }
        }
        return null;
    }

    public static final String resolveText(long longVal, long longVal2, Collection collection) {
        return DungeonMapHudTasks.resolveText(longVal, longVal2, collection);
    }

    static final DungeonGridCell resolveEntry(long longVal, long longVal2, List list, DungeonGridCell[] dungeonGridCells, float floatVal, long longVal3, DungeonRoomNameUtil dungeonRoomNameUtil) {
        return DungeonMapHudTasks.resolveEntry(longVal, longVal2, list, dungeonGridCells, floatVal, longVal3, dungeonRoomNameUtil);
    }

    static final void updateDrawScopeAlt(DrawScope drawScope, RoomOverlay roomOverlay, long longVal) {
        if (roomOverlay != null) {
            Iterable iterable = resolveItems(roomOverlay);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                DungeonMapHudRenderer.RoomShape roomShape = (DungeonMapHudRenderer.RoomShape) item;
                Path path = Path_nonAndroidKt.Path();
                ComposeGraphicsReflectBridge.Path_addRoundRect$default(path, ComposeTextUnitReflectBridge.RoundRectKt_RoundRect_sniSvfs(roomShape.getBounds(), roomShape.getCornerRadius()), null, 2, null);
                list.add(path);
            }
            List list2 = (List) list;
            Iterable iterable2 = list2;
            Iterator it = iterable2.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item2 = it.next();
                while (it.hasNext()) {
                    Path path2 = (Path) it.next();
                    Path path3 = (Path) item2;
                    item2 = path3.plus(path2);
                }
                obj = item2;
            }
            obj = (Path) obj;
            if ((Path) obj != null) {
                Path path4 = (Path) obj;
                ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope, path4, longVal, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0.8F, 0.0F, 0, 0, null, 30, null), null, 0, 52, null);
            }
        }
    }

    static final long resolveTimestamp(float floatVal) {
        double value = Math.toRadians((double) floatVal);
        float amount = (float) Math.cos(value);
        float amount2 = (float) Math.sin(value);
        float amount3 = 1.0F;
        float amount4 = 1.35F;
        long val = (long) Float.floatToRawIntBits(amount3);
        long val2 = (long) Float.floatToRawIntBits(amount4);
        long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
        int idx = (int) (val3 >> 32);
        int index = 0;
        float amount5 = Float.intBitsToFloat(idx) * amount;
        int index2 = (int) (val3 & 4294967295L);
        index = 0;
        amount3 = amount5 + Float.intBitsToFloat(index2) * amount2;
        index = (int) (val3 >> 32);
        amount5 = -Float.intBitsToFloat(index) * amount2;
        index = (int) (val3 & 4294967295L);
        amount4 = amount5 + Float.intBitsToFloat(index) * amount;
        val = (long) Float.floatToRawIntBits(amount3);
        val2 = (long) Float.floatToRawIntBits(amount4);
        return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
    }

    static final void updateItems(DrawScope drawScope, List list, float floatVal, DungeonMapPalette dungeonMapPalette, Map map, TextMeasurer textMeasurer, float floatVal2, boolean flag) {
        DungeonMapHudTasks.updateItems(drawScope, list, floatVal, dungeonMapPalette, map, textMeasurer, floatVal2, flag);
    }

    static final List resolveItems(RoomOverlay roomOverlay, boolean flag) {
        boolean matched;
        label62: {
            label51: if (!flag && DungeonMapHudFeature.INSTANCE.getRoomNamesMode() != 2) {
                if (DungeonMapHudFeature.INSTANCE.getRoomNamesMode() == 1) {
                    DungeonRoomCategory type = roomOverlay.getType();
                    DungeonRoomCategory[] dungeonRoomCategorys = new DungeonRoomCategory[] { DungeonRoomCategory.PUZZLE, DungeonRoomCategory.TRAP };
                    if (NebulaRuntime.isPayloadAlt(type, dungeonRoomCategorys)) {
                        break label51;
                    }
                }
                matched = false;
                break label62;
            }
            matched = true;
        }
        boolean matched2 = matched;
        boolean matched3 = roomOverlay.getType() == DungeonRoomCategory.NORMAL && DungeonMapHudFeature.INSTANCE.getShowSecretCount();
        List listBuilder = CollectionsKt.createListBuilder();
        if (matched2) {
            CharSequence name = roomOverlay.getName();
            char[] chs = new char[] { ' ' };
            Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(name, chs, false, 0, 6, null);
            Collection list = new ArrayList();
            for (Object item : iterable) {
                String str = (String) item;
                if (!StringsKt.isBlank(str)) {
                    list.add(item);
                }
            }
            listBuilder.addAll((List) list);
        }
        if (matched3) {
            listBuilder.add(String.valueOf(roomOverlay.getSecrets()));
        }
        return CollectionsKt.build(listBuilder);
    }

    static final void updateDrawScopeAlt(DrawScope drawScope, String str, long longVal, float floatVal, long longVal2, long longVal3, TextMeasurer textMeasurer, float floatVal2, float floatVal3, int idx, float floatVal4, Size size) {
        long sp = TextUnitKt.getSp(floatVal2 / floatVal3);
        long sp2 = TextUnitKt.getSp((floatVal2 + 0.4F) / floatVal3);
        FontWeight semiBold = FontWeight.Companion.getSemiBold();
        FontFamily poppins_font_family = NebulaTypography.INSTANCE.getPOPPINS_FONT_FAMILY();
        int index = ComposeGraphics.textAlignCenter();
        TextStyle textStyle = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal2, sp, semiBold, null, null, poppins_font_family, null, 0L, null, null, null, 0L, null, null, null, index, 0, sp2, null, null, null, 0, 0, null, 16613336, null);
        TextLayoutResult textLayoutResult = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, str, textStyle, ComposeGraphics.textOverflowVisible(), false, idx, 0L, null, null, null, false, null, 2016, null);
        TextLayoutResult textLayoutResult2 = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, str, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(textStyle, longVal3, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0.65F, 0.0F, 0, 0, null, 30, null), 0, 0, 0L, null, null, null, 0, 0, null, 16760830, null), ComposeGraphics.textOverflowVisible(), false, idx, 0L, null, null, null, false, null, 2016, null);
        Rect rect = resolveRectAlt(str, textLayoutResult);
        float amount;
        if (size != null) {
            long val = ComposeUnits.sizeUnbox(size);
            int index2 = (int) (val >> 32);
            int index3 = 0;
            amount = Float.intBitsToFloat(index2);
            float amount2 = amount / RangesKt.coerceAtLeast(rect.getRight() - rect.getLeft(), 1.0F);
            index3 = (int) (val & 4294967295L);
            amount = Float.intBitsToFloat(index3);
            float amount3 = amount / RangesKt.coerceAtLeast(rect.getBottom() - rect.getTop(), 1.0F);
            amount = RangesKt.coerceIn(Math.min(amount2, amount3), 0.5F, 1.5F);
        } else {
            amount = 1.0F;
        }
        float amount4 = amount;
        float amount5 = amount4 * floatVal4;
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        int index4 = (int) (longVal >> 32);
        float amount6 = Float.intBitsToFloat(index4);
        index4 = (int) (longVal & 4294967295L);
        canvas.translate(amount6, Float.intBitsToFloat(index4));
        canvas.rotate(-floatVal);
        canvas.scale(amount5, amount5);
        long val2 = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect);
        int index5 = (int) (val2 >> 32);
        int index6 = 0;
        float amount7 = -Float.intBitsToFloat(index5);
        long val3 = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect);
        index6 = (int) (val3 & 4294967295L);
        float amount8 = -Float.intBitsToFloat(index6);
        long val4 = (long) Float.floatToRawIntBits(amount7);
        long val5 = (long) Float.floatToRawIntBits(amount8);
        long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
        ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(drawScope, textLayoutResult2, 0L, val6, 0.0F, null, null, null, 0, 250, null);
        ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(drawScope, textLayoutResult, 0L, val6, 0.0F, null, null, null, 0, 250, null);
        canvas.restore();
    }

    public static void applyWithDefaults(DrawScope drawScope, String str, long longVal, float floatVal, long longVal2, long longVal3, TextMeasurer textMeasurer, float floatVal2, float floatVal3, int idx, float floatVal4, Size size, int index, Object obj) {
        if ((index & 256) != 0) {
            idx = Integer.MAX_VALUE;
        }
        if ((index & 512) != 0) {
            floatVal4 = 1.0F;
        }
        if ((index & 1024) != 0) {
            size = null;
        }
        updateDrawScopeAlt(drawScope, str, longVal, floatVal, longVal2, longVal3, textMeasurer, floatVal2, floatVal3, idx, floatVal4, size);
    }

    static final Rect resolveRectAlt(String str, TextLayoutResult textLayoutResult) {
        ObjectRef objectRef = new ObjectRef();
        Iterable indices = StringsKt.getIndices(str);
        Iterator it = indices.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            if (!CharsKt.isWhitespace(str.charAt(idx))) {
                Rect boundingBox = textLayoutResult.getBoundingBox(idx);
                ObjectRef objectRef2 = objectRef;
                Rect element = (Rect) objectRef.element;
                if ((Rect) objectRef.element != null) {
                    Rect rect = element;
                    element = new Rect(Math.min(rect.getLeft(), boundingBox.getLeft()), Math.min(rect.getTop(), boundingBox.getTop()), Math.max(rect.getRight(), boundingBox.getRight()), Math.max(rect.getBottom(), boundingBox.getBottom()));
                    objectRef2 = objectRef;
                } else {
                    element = boundingBox;
                }
                objectRef2.element = element;
            }
        }
        Rect element2 = (Rect) objectRef.element;
        if ((Rect) objectRef.element == null) {
            long val = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
            float amount = (float) ((int) (val >> 32));
            long val2 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
            element2 = new Rect(0.0F, 0.0F, amount, (float) ((int) (val2 & 4294967295L)));
        }
        return element2;
    }

    static final void updateItems(DrawScope drawScope, long longVal, float floatVal, DungeonRoomCheckmark dungeonRoomCheckmark, DungeonMapPalette dungeonMapPalette, Map map, float floatVal2) {
        DungeonMapHudTasks.updateItems(drawScope, longVal, floatVal, dungeonRoomCheckmark, dungeonMapPalette, map, floatVal2);
    }

    public static void applyWithDefaults(DrawScope drawScope, long longVal, float floatVal, DungeonRoomCheckmark dungeonRoomCheckmark, DungeonMapPalette dungeonMapPalette, Map map, float floatVal2, int idx, Object obj) {
        if ((idx & 32) != 0) {
            floatVal2 = 1.0F;
        }
        updateItems(drawScope, longVal, floatVal, dungeonRoomCheckmark, dungeonMapPalette, map, floatVal2);
    }

    static final DungeonPlayer.MapPosition resolveEntry(DungeonPlayer dungeonPlayer) {
        AbstractClientPlayer abstractClientPlayer;
        if (dungeonPlayer.isExtraEnabled()) {
            abstractClientPlayer = MinecraftAccessor.getPlayer();
        } else {
            Iterable iterable = MinecraftAccessor.getLevel().players();
            Iterator it = iterable.iterator();
            abstractClientPlayer = null;
            while (it.hasNext()) {
                Object obj = it.next();
                AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer) obj;
                if (Objects.equals(abstractClientPlayer2.getGameProfile().name(), dungeonPlayer.getText())) {
                    abstractClientPlayer = (AbstractClientPlayer) obj;
                    break;
                }
            }
        }
        AbstractClientPlayer abstractClientPlayer3 = abstractClientPlayer;
        if (abstractClientPlayer3 == null) {
            return dungeonPlayer.resolveEnabled(DungeonMapHudFeature.INSTANCE.getMovementSmoothing().intValue());
        } else {
            float gameTimeDeltaPartialTick = MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
            Vec3 position = abstractClientPlayer3.getPosition(gameTimeDeltaPartialTick);
            float amount = DungeonMapCoordinateMapper.INSTANCE.resolveAmountSecondary(position.x);
            float amount2 = DungeonMapCoordinateMapper.INSTANCE.resolveAmount(position.z);
            return new DungeonPlayer.MapPosition(amount, amount2, abstractClientPlayer3.getViewYRot(gameTimeDeltaPartialTick));
        }
    }

    static final void processDrawScope(DrawScope drawScope, List list, Map map, float floatVal, DungeonMapPalette dungeonMapPalette, TextMeasurer textMeasurer, long longVal, boolean flag, float floatVal2) {
        Iterable iterable = list;
        for (Object item : iterable) {
            DungeonPlayer dungeonPlayer = (DungeonPlayer) item;
            if (!dungeonPlayer.isFallbackEnabled() && dungeonPlayer.isEnabled()) {
                DungeonPlayer.MapPosition mapPosition = resolveEntry(dungeonPlayer);
                float x = mapPosition.getX();
                float z = mapPosition.getZ();
                long val = (long) Float.floatToRawIntBits(x);
                long val2 = (long) Float.floatToRawIntBits(z);
                updateDrawScope(drawScope, ComposeUnits.offset(val << 32 | val2 & 4294967295L), mapPosition.getYaw(), dungeonPlayer.getText(), dungeonPlayer.getEntry(), dungeonPlayer.isExtraEnabled(), (PlayerSkin) map.get(dungeonPlayer.getText()), floatVal, dungeonMapPalette, textMeasurer, longVal, flag, floatVal2);
            }
        }
    }

    static final void updateDrawScope(DrawScope drawScope, List list, Map map, float floatVal, DungeonMapPalette dungeonMapPalette, TextMeasurer textMeasurer, long longVal, boolean flag, float floatVal2) {
        Iterable iterable = list;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                DungeonPlayer dungeonPlayer = (DungeonPlayer) obj;
                if (dungeonPlayer.isExtraEnabled() && dungeonPlayer.isEnabled()) {
                    matched = true;
                    break;
                }
            }
        }
        if (!matched) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                float amount = DungeonMapCoordinateMapper.INSTANCE.resolveAmountSecondary(player2.getX());
                float amount2 = DungeonMapCoordinateMapper.INSTANCE.resolveAmount(player2.getZ());
                long val = (long) Float.floatToRawIntBits(amount);
                long val2 = (long) Float.floatToRawIntBits(amount2);
                long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
                float yRot = player2.getYRot();
                String str = player2.getGameProfile().name();
                DungeonPlayer.ArcherKind EMPTY = DungeonPlayer.ArcherKind.EMPTY;
                PlayerSkin playerSkin = (PlayerSkin) map.get(player2.getGameProfile().name());
                if (playerSkin == null) {
                    playerSkin = player2.getSkin();
                }
                updateDrawScope(drawScope, val3, yRot, str, EMPTY, true, playerSkin, floatVal, dungeonMapPalette, textMeasurer, longVal, flag, floatVal2);
            }
        }
    }

    static final void updateDrawScopeAlt(DrawScope drawScope, float floatVal, DungeonMapPalette dungeonMapPalette, TextMeasurer textMeasurer, long longVal, float floatVal2) {
        float amount = 64.0F;
        float amount2 = 73.0F;
        long val = (long) Float.floatToRawIntBits(amount);
        long val2 = (long) Float.floatToRawIntBits(amount2);
        updateDrawScope(drawScope, ComposeUnits.offset(val << 32 | val2 & 4294967295L), 25.0F, "You", DungeonPlayer.ArcherKind.Mage, true, null, floatVal, dungeonMapPalette, textMeasurer, longVal, true, floatVal2);
        amount = 84.0F;
        amount2 = 73.0F;
        val = (long) Float.floatToRawIntBits(amount);
        val2 = (long) Float.floatToRawIntBits(amount2);
        updateDrawScope(drawScope, ComposeUnits.offset(val << 32 | val2 & 4294967295L), 270.0F, "Teammate", DungeonPlayer.ArcherKind.Archer, false, null, floatVal, dungeonMapPalette, textMeasurer, longVal, true, floatVal2);
    }

    static final void updateDrawScope(DrawScope drawScope, long longVal, float floatVal, String str, DungeonPlayer.ArcherKind archerKind, boolean flag, PlayerSkin playerSkin, float floatVal2, DungeonMapPalette dungeonMapPalette, TextMeasurer textMeasurer, long longVal2, boolean flag2, float floatVal3) {
        float amount = DungeonMapHudFeature.INSTANCE.getPlayerSize().floatValue() * 1.25F;
        float amount2 = amount / 2.0F;
        long val = flag ? dungeonMapPalette.getActiveTimestamp() : resolveTimestampAlt(dungeonMapPalette, archerKind);
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        int idx = (int) (longVal >> 32);
        float amount3 = Float.intBitsToFloat(idx);
        idx = (int) (longVal & 4294967295L);
        canvas.translate(amount3, Float.intBitsToFloat(idx));
        canvas.rotate(floatVal + 180.0F);
        float amount4 = flag ? 1.35F : 0.9F;
        long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.62F);
        float amount5 = -amount2 - 1.0F;
        float amount6 = -amount2 - 0.55F;
        long val2 = (long) Float.floatToRawIntBits(amount5);
        long val3 = (long) Float.floatToRawIntBits(amount6);
        long val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
        amount5 = amount + 2.0F;
        float amount7 = amount + 2.0F;
        long val5 = (long) Float.floatToRawIntBits(amount5);
        val3 = (long) Float.floatToRawIntBits(amount7);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, color, val4, ComposeUnits.sizeRaw(val5 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
        amount5 = -amount2 - amount4;
        float amount8 = -amount2 - amount4;
        long val6 = (long) Float.floatToRawIntBits(amount5);
        val3 = (long) Float.floatToRawIntBits(amount8);
        val4 = ComposeUnits.offset(val6 << 32 | val3 & 4294967295L);
        amount5 = amount + amount4 * 2.0F;
        float amount9 = amount + amount4 * 2.0F;
        long val7 = (long) Float.floatToRawIntBits(amount5);
        val3 = (long) Float.floatToRawIntBits(amount9);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, val, val4, ComposeUnits.sizeRaw(val7 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
        if (playerSkin != null) {
            amount5 = -amount2;
            float amount10 = -amount2;
            long val8 = (long) Float.floatToRawIntBits(amount5);
            val3 = (long) Float.floatToRawIntBits(amount10);
            ComposeGuiBridge.processDrawScope(drawScope, playerSkin, ComposeUnits.offset(val8 << 32 | val3 & 4294967295L), amount);
        } else {
            long color2 = ComposeGraphics.colorWithAlpha(val, 0.55F);
            amount5 = -amount2;
            float amount11 = -amount2;
            long val9 = (long) Float.floatToRawIntBits(amount5);
            val3 = (long) Float.floatToRawIntBits(amount11);
            val4 = ComposeUnits.offset(val9 << 32 | val3 & 4294967295L);
            long val10 = (long) Float.floatToRawIntBits(amount);
            val3 = (long) Float.floatToRawIntBits(amount);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, color2, val4, ComposeUnits.sizeRaw(val10 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
        }
        canvas.restore();
        if (flag2 && !StringsKt.isBlank(str)) {
            updateDrawScope(drawScope, str, longVal, floatVal2, amount2, textMeasurer, longVal2, floatVal3);
        }
    }

    static final void updateDrawScope(DrawScope drawScope, String str, long longVal, float floatVal, float floatVal2, TextMeasurer textMeasurer, long longVal2, float floatVal3) {
        TextLayoutResult textLayoutResult = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, str, KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.colorWhite(), TextUnitKt.getSp(4.5F / floatVal3), FontWeight.Companion.getMedium(), null, null, NebulaTypography.INSTANCE.getPOPPINS_FONT_FAMILY(), null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777176, null), 0, false, 0, 0L, null, null, null, false, null, 2044, null);
        long val = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
        float amount = (float) ((int) (val >> 32)) + 4.0F;
        long val2 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
        float amount2 = (float) ((int) (val2 & 4294967295L)) + 1.5F;
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        int idx = (int) (longVal >> 32);
        float amount3 = Float.intBitsToFloat(idx);
        idx = (int) (longVal & 4294967295L);
        canvas.translate(amount3, Float.intBitsToFloat(idx));
        canvas.rotate(-floatVal);
        float amount4 = -amount / 2.0F;
        float amount5 = floatVal2 + 3.2F;
        long val3 = (long) Float.floatToRawIntBits(amount4);
        long val4 = (long) Float.floatToRawIntBits(amount5);
        long val5 = ComposeUnits.offset(val3 << 32 | val4 & 4294967295L);
        long color = ComposeGraphics.colorWithAlpha(longVal2, 0.72F);
        val3 = (long) Float.floatToRawIntBits(amount);
        val4 = (long) Float.floatToRawIntBits(amount2);
        long val6 = ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L);
        float amount6 = 2.0F;
        val3 = (long) Float.floatToRawIntBits(amount6);
        val4 = (long) Float.floatToRawIntBits(amount6);
        ComposeGraphics.drawRoundRect(drawScope, color, val5, val6, ComposeUnits.cornerRadius(val3 << 32 | val4 & 4294967295L), null, 0.0F, null, 0, 240);
        float amount7 = 2.0F;
        float amount8 = 0.5F;
        val3 = (long) Float.floatToRawIntBits(amount7);
        val4 = (long) Float.floatToRawIntBits(amount8);
        ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(drawScope, textLayoutResult, 0L, ComposeUnits.offsetPlus(val5, ComposeUnits.offset(val3 << 32 | val4 & 4294967295L)), 0.0F, null, null, null, 0, 250, null);
        canvas.restore();
    }

    static final long resolveTimestamp(DungeonGridCell dungeonGridCell, DungeonMapPalette dungeonMapPalette) {
        return switch ((Object) (dungeonGridCell)) {
         case zip.nebula.client.feature.dungeonutils.room.DungeonRoom _ -> {
                    DungeonRoomCategory type = ((DungeonRoom) dungeonGridCell).getData().getType();
                    DungeonRoomNameUtil unknown = ((DungeonRoom) dungeonGridCell).getUnknown();
                    yield resolveTimestamp(type, ((unknown != null) && (unknown.isEnabled())), dungeonMapPalette);
                }
         case zip.nebula.client.feature.dungeonutils.map.DungeonDoor _ -> {
                    switch(DungeonMapHudRenderer.StateSnapshot.secondaryStateIndices[((DungeonDoor) dungeonGridCell).getType().ordinal()]) {
                        case 1:
                            yield dungeonMapPalette.getDeferredTimestamp();
                        case 2:
                            yield dungeonMapPalette.getFallbackTimestamp();
                        case 3:
                            yield dungeonMapPalette.getLatestTimestamp();
                        case 4:
                            yield dungeonMapPalette.getCachedTimestamp();
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
         case null, default -> ComposeGraphics.colorTransparent();
      };
    }

    static final long resolveTimestamp(DungeonRoomCategory dungeonRoomCategory, boolean flag, DungeonMapPalette dungeonMapPalette) {
        if (flag) {
            return dungeonMapPalette.getPendingTimestamp();
        } else {
            return switch(DungeonMapHudRenderer.StateSnapshot.altStateIndices[dungeonRoomCategory.ordinal()]) {
                case 1 ->
                    dungeonMapPalette.getDeferredTimestamp();
                case 2 ->
                    dungeonMapPalette.getAltTimestamp();
                case 3 ->
                    dungeonMapPalette.getFallbackTimestamp();
                case 4 ->
                    dungeonMapPalette.getExtraTimestamp();
                case 5 ->
                    dungeonMapPalette.getAuxTimestamp();
                case 6 ->
                    dungeonMapPalette.getSecondaryTimestamp();
                case 7 ->
                    dungeonMapPalette.getExtendedTimestamp();
                case 8 ->
                    dungeonMapPalette.getTimestamp();
                default ->
                    throw new NoWhenBranchMatchedException();
            };
        }
    }

    static final long resolveItemsAlt(DungeonMapPalette dungeonMapPalette, DungeonRoomCheckmark dungeonRoomCheckmark) {
        return switch(DungeonMapHudRenderer.StateSnapshot.stateIndices[dungeonRoomCheckmark.ordinal()]) {
            case 1 ->
                dungeonMapPalette.getLocalTimestamp();
            case 2 ->
                dungeonMapPalette.getCustomTimestamp();
            case 3 ->
                dungeonMapPalette.getRemoteTimestamp();
            default ->
                dungeonMapPalette.getPreviousTimestamp();
        };
    }

    static final long resolveTimestampAlt(DungeonMapPalette dungeonMapPalette, DungeonPlayer.ArcherKind archerKind) {
        return switch(DungeonMapHudRenderer.StateSnapshot.fallbackStateIndices[archerKind.ordinal()]) {
            case 1 ->
                dungeonMapPalette.getInnerTimestamp();
            case 2 ->
                dungeonMapPalette.getOuterTimestamp();
            case 3 ->
                dungeonMapPalette.getDetailedTimestamp();
            case 4 ->
                dungeonMapPalette.getCompactTimestamp();
            case 5 ->
                dungeonMapPalette.getFilteredTimestamp();
            case 6 ->
                dungeonMapPalette.getResolvedTimestamp();
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    static final long resolveTimestampExtra(long longVal, DungeonRoomCheckmark dungeonRoomCheckmark) {
        if (DungeonMapHudFeature.INSTANCE.getDarkenRooms() && DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryTimestamp() != 0L) {
            DungeonRoomCheckmark[] dungeonRoomCheckmarks = new DungeonRoomCheckmark[] { DungeonRoomCheckmark.UNDISCOVERED, DungeonRoomCheckmark.UNOPENED };
            if (NebulaRuntime.isPayloadAlt(dungeonRoomCheckmark, dungeonRoomCheckmarks)) {
                float amount = 1.0F - DungeonMapHudFeature.INSTANCE.getDarkenPercentage().floatValue() / 100.0F;
                return ComposeGraphics.colorCopy(longVal, 0.0F, ComposeGraphics.colorRed(longVal) * amount, ComposeGraphics.colorGreen(longVal) * amount, ComposeGraphics.colorBlue(longVal) * amount, 1);
            }
        }
        return longVal;
    }

    static final long resolveTimestampAlt(java.awt.Color color) {
        return ColorKt.Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    static final float resolveFactor() {
        return switch(DungeonMapHudFeature.INSTANCE.getRotationMode()) {
            case 1 ->
                DungeonRoomCell.INSTANCE.getFactor();
            case 2 ->
                {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    yield -(player != null ? player.getYRot() : 180.0F) + 180.0F;
                }
            default ->
                0.0F;
        };
    }

    static final long resolveTimestampExtra(boolean flag) {
        if (DungeonMapHudFeature.INSTANCE.getRotationMode() == 2 && DungeonMapHudFeature.INSTANCE.getCenterOnPlayer() && !flag) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                float amount = 64.0F;
                float amount2 = 64.0F;
                long val = (long) Float.floatToRawIntBits(amount);
                long val2 = (long) Float.floatToRawIntBits(amount2);
                return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            } else {
                LocalPlayer player2 = player;
                float amount3 = DungeonMapCoordinateMapper.INSTANCE.resolveAmountSecondary(player2.getX());
                float amount4 = DungeonMapCoordinateMapper.INSTANCE.resolveAmount(player2.getZ());
                long val3 = (long) Float.floatToRawIntBits(amount3);
                long val4 = (long) Float.floatToRawIntBits(amount4);
                return ComposeUnits.offset(val3 << 32 | val4 & 4294967295L);
            }
        } else {
            float amount5 = 64.0F;
            float amount6 = 64.0F;
            long val5 = (long) Float.floatToRawIntBits(amount5);
            long val6 = (long) Float.floatToRawIntBits(amount6);
            return ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
        }
    }

    static final boolean shouldMapReady() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem != null) {
                Component hoverName = mainHandItem.getHoverName();
                if (hoverName != null) {
                    String text = hoverName.getString();
                    if (text != null) {
                        String str = text;
                        return StringsKt.contains(str, "Leap", true) || StringsKt.contains(str, "Haunt", true);
                    }
                }
            }
        }
        return false;
    }

    static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageAlt(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageExtra(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageAuxiliary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final DungeonGridCell resolveEntryAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (DungeonGridCell) state2.getValue();
    }

    static final void updateUiState(MutableState state, DungeonGridCell dungeonGridCell) {
        state.setValue(dungeonGridCell);
    }

    static final long resolveTimestampSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ComposeUnits.intSizeUnbox((IntSize) state2.getValue());
    }

    static final void updateUiStateAlt(MutableState state, long longVal) {
        IntSize intSize = ComposeUnits.intSizeBox(longVal);
        state.setValue(intSize);
    }

    static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void updateUiStateExtra(MutableState state, String str) {
        state.setValue(str);
    }

    static final void processItems(List list, long longVal, float floatVal, float floatVal2, DrawScope drawScope, Color color, float floatVal3, long longVal2) {
        Iterable iterable = list;
        for (Object item : iterable) {
            Triple triple = (Triple) item;
            Pair pair = (Pair) triple.component1();
            Pair pair2 = (Pair) triple.component2();
            long val = ComposeGraphics.colorUnbox((Color) triple.component3());
            int idx = (int) (longVal >> 32);
            int index = 0;
            float amount = Float.intBitsToFloat(idx) + ((Number) pair.getFirst()).floatValue() * floatVal + floatVal2 / 2.0F;
            index = (int) (longVal & 4294967295L);
            int index2 = 0;
            float amount2 = Float.intBitsToFloat(index) + ((Number) pair.getSecond()).floatValue() * floatVal + floatVal2 / 2.0F;
            index2 = (int) (longVal >> 32);
            int index3 = 0;
            float amount3 = Float.intBitsToFloat(index2) + ((Number) pair2.getFirst()).floatValue() * floatVal + floatVal2 / 2.0F;
            index3 = (int) (longVal & 4294967295L);
            float amount4 = Float.intBitsToFloat(index3) + ((Number) pair2.getSecond()).floatValue() * floatVal + floatVal2 / 2.0F;
            long val2 = color != null ? ComposeGraphics.colorUnbox(color) : val;
            long val3 = (long) Float.floatToRawIntBits(amount);
            long val4 = (long) Float.floatToRawIntBits(amount2);
            long val5 = ComposeUnits.offsetPlus(ComposeUnits.offset(val3 << 32 | val4 & 4294967295L), longVal2);
            val3 = (long) Float.floatToRawIntBits(amount3);
            val4 = (long) Float.floatToRawIntBits(amount4);
            ComposeGraphics.drawLine(drawScope, val2, val5, ComposeUnits.offsetPlus(ComposeUnits.offset(val3 << 32 | val4 & 4294967295L), longVal2), floatVal3, ComposeGraphics.strokeCapSquare(), null, 0.0F, null, 0, 480);
        }
    }

    public static void applyWithDefaults(List list, long longVal, float floatVal, float floatVal2, DrawScope drawScope, Color color, float floatVal3, long longVal2, int idx, Object obj) {
        if ((idx & 128) != 0) {
            longVal2 = ComposeUnits.offsetZero();
        }
        processItems(list, longVal, floatVal, floatVal2, drawScope, color, floatVal3, longVal2);
    }

    // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static final Unit resolveUiState(MutableState state, Object obj) {
        Companion Companion = Snapshot.Companion;
        MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
        boolean flag = false;
        boolean matched = false;
        try {
            matched = true;
            Snapshot snapshot = mutableSnapshot;
            Snapshot snapshot2 = snapshot.makeCurrent();
            try {
                state.setValue(obj);
            } finally {
                snapshot.restoreCurrent(snapshot2);
            }
            matched = false;
        } catch (Throwable throwable) {
            flag = true;
            throw throwable;
        } finally {
            if (matched) {
                if (!flag) {
                    mutableSnapshot.apply().check();
                }
                mutableSnapshot.dispose();
            }
        }
        mutableSnapshot.apply().check();
        mutableSnapshot.dispose();
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult resolveDisposableEffect(MutableState state, Setting setting, DisposableEffectScope disposableEffectScope) {
        Function1 callback = arg -> DungeonMapHudRenderer.resolveUiState(state, arg);
        state.setValue(setting.getValue());
        setting.addChangeListener(callback);
        return new DungeonMapHudRenderer.Entry(setting, callback);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(float floatVal, float floatVal2, long longVal, long longVal2, androidx.compose.runtime.State state, long longVal3, long longVal4, String str, androidx.compose.runtime.State state2, androidx.compose.runtime.State state3, boolean flag, androidx.compose.runtime.State state4, TextMeasurer textMeasurer, long longVal5, androidx.compose.runtime.State state5, int idx, long longVal6, String str2, int index, long longVal7, int offset, long longVal8, BoxScope boxScope, Composer composer, int changed) {
        return DungeonMapHudTasks.renderContent(floatVal, floatVal2, longVal, longVal2, state, longVal3, longVal4, str, state2, state3, flag, state4, textMeasurer, longVal5, state5, idx, longVal6, str2, index, longVal7, offset, longVal8, boxScope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(long longVal, long longVal2, Function3 content, androidx.compose.runtime.State state, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (canHandleSnakeMessageAlt(state)) {
                composer.startReplaceGroup(489465281);
                Modifier Companion = Modifier.Companion;
                short mask = 198;
                Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float) mask));
                byte sizeDp = 1;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 10;
                Companion = ComposeGraphics.border(Companion, dpSize, longVal, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                sizeDp = 10;
                BlurContainers.frostedPanel(Companion, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(longVal2, 0.62F), 22.0F, null, content, composer, 199728, 16);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(489827547);
                Modifier Companion2 = Modifier.Companion;
                short mask2 = 198;
                Modifier modifier = ComposeLayout.width(Companion2, ComposeUnits.dp((float) mask2));
                short mask3 = 3078;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
                content.invoke(BoxScopeInstance.INSTANCE, composer, 6 | 112 & mask3 >> 6);
                composer.endNode();
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(Modifier modifier, Function2 block, Function1 callback, int idx, int index, Composer composer, int changed) {
        renderPanel(modifier, block, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, LayoutCoordinates layoutCoordinates) {
        callback.invoke(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(Modifier modifier, String str, String str2, Function1 callback, int idx, int index, Composer composer, int changed) {
        renderPanel(modifier, str, str2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(RowScope rowScope, String str, String str2, long longVal, long longVal2, boolean flag, int idx, Composer composer, int changed) {
        renderPanel(rowScope, str, str2, longVal, longVal2, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final DungeonGridCell resolveEntry(Function2 block, androidx.compose.runtime.State state, Function1 callback, androidx.compose.runtime.State state2, boolean flag, androidx.compose.runtime.State state3, MutableState state4, Offset offset) {
        return resolveEntry(ComposeUnits.offsetUnbox(offset), resolveTimestampSecondary(state4), block != null ? (List) state.getValue() : CollectionsKt.emptyList(), callback != null ? (DungeonGridCell[]) state2.getValue() : new DungeonGridCell[0], resolveFactor(), resolveTimestampExtra(flag), (DungeonRoomNameUtil) state3.getValue());
    }

    public static final Unit resolveHandler(Function1 callback, MutableState state, Offset offset) {
        updateUiState(state, (DungeonGridCell) callback.invoke(offset));
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, Function1 callback2, Function2 block, Offset offset, boolean flag) {
        DungeonGridCell dungeonGridCell = (DungeonGridCell) callback.invoke(offset);
        switch ((Object) (dungeonGridCell)) {
           case zip.nebula.client.feature.dungeonutils.room.DungeonRoom _ -> {
      DungeonRoomNameUtil unknown = ((DungeonRoom) dungeonGridCell).getUnknown();
      if (unknown != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
                    if (block != null) {
                        block.invoke(dungeonRoomNameUtil, flag);
                    }
                }
           }
           case zip.nebula.client.feature.dungeonutils.map.DungeonDoor _ -> {
      if (callback2 != null) {
                    callback2.invoke(dungeonGridCell);
                }
           }
           case null, default -> {}
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state, IntSize intSize) {
        updateUiStateAlt(state, ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandlerAlt(Function1 callback, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        PointerInputChange pointerInputChange = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
        if (pointerInputChange != null) {
            callback.invoke(ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(pointerInputChange)));
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandlerSecondary(Function1 callback, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        PointerInputChange pointerInputChange = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
        if (pointerInputChange != null) {
            callback.invoke(ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(pointerInputChange)));
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        updateUiState(state, null);
        return Unit.INSTANCE;
    }

    public static final String resolveText(MutableState state, Offset offset) {
        Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
        Collection list = new ArrayList();
        for (Object item : values) {
            DungeonPlayer dungeonPlayer = (DungeonPlayer) item;
            if (!dungeonPlayer.isExtraEnabled()) {
                list.add(item);
            }
        }
        values = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
        for (Object item2 : values) {
            DungeonPlayer dungeonPlayer2 = (DungeonPlayer) item2;
            list.add(dungeonPlayer2.getText());
        }
        List list2 = (List) list;
        return resolveText(ComposeUnits.offsetUnbox(offset), resolveTimestampSecondary(state), list2);
    }

    public static final Unit resolveUiStateSecondary(MutableState state, IntSize intSize) {
        updateUiStateAlt(state, ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        updateUiStateExtra(state, (String) callback.invoke(ComposeUnits.offsetBox(ComposeInteraction.pointerPosition((PointerInputChange) CollectionsKt.first(pointerEvent.getChanges())))));
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandlerSecondary(Function1 callback, MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        updateUiStateExtra(state, (String) callback.invoke(ComposeUnits.offsetBox(ComposeInteraction.pointerPosition((PointerInputChange) CollectionsKt.first(pointerEvent.getChanges())))));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        updateUiStateExtra(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveSnakeMessage(androidx.compose.runtime.State state, boolean flag, long longVal, DungeonMapPalette dungeonMapPalette, DungeonGridCell[] dungeonGridCells, List list, long longVal2, Map map, TextMeasurer textMeasurer, float floatVal, boolean flag2, boolean flag3, long longVal3, List list2, Map map2, boolean flag4, MutableState state2, String str, DrawScope drawScope) {
        return DungeonMapHudTasks.resolveSnakeMessage(state, flag, longVal, dungeonMapPalette, dungeonGridCells, list, longVal2, map, textMeasurer, floatVal, flag2, flag3, longVal3, list2, map2, flag4, state2, str, drawScope);
    }

    public static final Unit renderPanel(Modifier modifier, boolean flag, androidx.compose.runtime.State state, TextMeasurer textMeasurer, long longVal, long longVal2, boolean flag2, Function2 block, Function1 callback, boolean flag3, boolean flag4, String str, Function1 callback2, int idx, int index, int offset, Composer composer, int changed) {
        renderPanel(modifier, flag, state, textMeasurer, longVal, longVal2, flag2, block, callback, flag3, flag4, str, callback2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index), offset);
        return Unit.INSTANCE;
    }

    static {
        RoomOverlay[] roomOverlays = new RoomOverlay[] { new RoomOverlay(2, 2, "Entrance", DungeonRoomCategory.ENTRANCE, 0, DungeonRoomCheckmark.GREEN), new RoomOverlay(4, 2, "Old Trap", DungeonRoomCategory.TRAP, 0, DungeonRoomCheckmark.CLEARED), new RoomOverlay(6, 2, "Three Weirdos", DungeonRoomCategory.PUZZLE, 0, DungeonRoomCheckmark.DISCOVERED), new RoomOverlay(6, 4, "Mines", DungeonRoomCategory.NORMAL, 5, DungeonRoomCheckmark.GREEN), new RoomOverlay(8, 4, "Blood", DungeonRoomCategory.BLOOD, 0, DungeonRoomCheckmark.UNOPENED) };
        items = CollectionsKt.listOf(roomOverlays);
    }

    public static final class Entry implements DisposableEffectResult {

        public final Setting entry;

        public final Function1 handler;

        public Entry(Setting entry2, Function1 handler2) {
            this.entry = entry2;
            this.handler = handler2;
        }

        @Override
        public void dispose() {
            this.entry.removeChangeListener(this.handler);
        }
    }

    public static final class SecondaryEntry implements PointerInputEventHandler {

        public final Function2 biHandler;

        public SecondaryEntry(Function2 biHandler2) {
            this.biHandler = biHandler2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> DungeonMapHudRenderer.SecondaryEntry.resolveBiHandler(this.biHandler, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveBiHandler(Function2 block, Offset offset) {
            block.invoke(offset, true);
            return Unit.INSTANCE;
        }
    }

    public static final class AltEntry implements PointerInputEventHandler {

        public final Function2 biHandler;

        public AltEntry(Function2 biHandler2) {
            this.biHandler = biHandler2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeUiReflectBridge.TapGesturesDetector_skikoKt_detectTapGestures$default(pointerInputScope, ComposeUiReflectBridge.PointerMatcher$Companion_mouse_txVtsXU(PointerMatcher.Companion, ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion)), null, null, null, null, ((kotlin.jvm.functions.Function1) offset -> DungeonMapHudRenderer.AltEntry.resolveBiHandler(this.biHandler, (androidx.compose.ui.geometry.Offset) offset)), continuation, 30, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveBiHandler(Function2 block, Offset offset) {
            block.invoke(offset, false);
            return Unit.INSTANCE;
        }
    }

    public static final class MapLeapToRef extends FunctionReferenceImpl implements Function1 {

        public MapLeapToRef(Object obj) {
            super(1, obj, DungeonMapHudFeature.class, "mapLeapTo", "mapLeapTo(Ljava/lang/String;)V", 0);
        }

        public final void setText(String str) {
            ((DungeonMapHudFeature) this.receiver).setText(str);
        }

        @Override
        public Object invoke(Object obj) {
            this.setText((String) obj);
            return Unit.INSTANCE;
        }
    }

    public static final class StateSnapshot {

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        public static final int[] altStateIndices;

        public static final int[] fallbackStateIndices;

        static {
            int[] idxs = new int[DungeonRoomCheckmark.values().length];
            try {
                idxs[DungeonRoomCheckmark.GREEN.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[DungeonRoomCheckmark.CLEARED.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            try {
                idxs[DungeonRoomCheckmark.FAILED.ordinal()] = 3;
            } catch (NoSuchFieldError ex3) {
            }
            stateIndices = idxs;
            idxs = new int[DungeonDoorType.values().length];
            try {
                idxs[DungeonDoorType.BLOOD.ordinal()] = 1;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[DungeonDoorType.ENTRANCE.ordinal()] = 2;
            } catch (NoSuchFieldError ex5) {
            }
            try {
                idxs[DungeonDoorType.WITHER.ordinal()] = 3;
            } catch (NoSuchFieldError ex6) {
            }
            try {
                idxs[DungeonDoorType.NORMAL.ordinal()] = 4;
            } catch (NoSuchFieldError ex7) {
            }
            secondaryStateIndices = idxs;
            idxs = new int[DungeonRoomCategory.values().length];
            try {
                idxs[DungeonRoomCategory.BLOOD.ordinal()] = 1;
            } catch (NoSuchFieldError ex8) {
            }
            try {
                idxs[DungeonRoomCategory.CHAMPION.ordinal()] = 2;
            } catch (NoSuchFieldError ex9) {
            }
            try {
                idxs[DungeonRoomCategory.ENTRANCE.ordinal()] = 3;
            } catch (NoSuchFieldError ex10) {
            }
            try {
                idxs[DungeonRoomCategory.FAIRY.ordinal()] = 4;
            } catch (NoSuchFieldError ex11) {
            }
            try {
                idxs[DungeonRoomCategory.PUZZLE.ordinal()] = 5;
            } catch (NoSuchFieldError ex12) {
            }
            try {
                idxs[DungeonRoomCategory.RARE.ordinal()] = 6;
            } catch (NoSuchFieldError ex13) {
            }
            try {
                idxs[DungeonRoomCategory.TRAP.ordinal()] = 7;
            } catch (NoSuchFieldError ex14) {
            }
            try {
                idxs[DungeonRoomCategory.NORMAL.ordinal()] = 8;
            } catch (NoSuchFieldError ex15) {
            }
            altStateIndices = idxs;
            idxs = new int[DungeonPlayer.ArcherKind.values().length];
            try {
                idxs[DungeonPlayer.ArcherKind.Archer.ordinal()] = 1;
            } catch (NoSuchFieldError ex16) {
            }
            try {
                idxs[DungeonPlayer.ArcherKind.Berserk.ordinal()] = 2;
            } catch (NoSuchFieldError ex17) {
            }
            try {
                idxs[DungeonPlayer.ArcherKind.Healer.ordinal()] = 3;
            } catch (NoSuchFieldError ex18) {
            }
            try {
                idxs[DungeonPlayer.ArcherKind.Mage.ordinal()] = 4;
            } catch (NoSuchFieldError ex19) {
            }
            try {
                idxs[DungeonPlayer.ArcherKind.Tank.ordinal()] = 5;
            } catch (NoSuchFieldError ex20) {
            }
            try {
                idxs[DungeonPlayer.ArcherKind.EMPTY.ordinal()] = 6;
            } catch (NoSuchFieldError ex21) {
            }
            fallbackStateIndices = idxs;
        }
    }

    public static final class FallbackEntry implements PointerInputEventHandler {

        public final Function1 handler;

        public final Function1 secondaryHandler;

        public FallbackEntry(Function1 handler2, Function1 secondaryHandler2) {
            this.handler = handler2;
            this.secondaryHandler = secondaryHandler2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> DungeonMapHudRenderer.FallbackEntry.resolveHandler(this.handler, this.secondaryHandler, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveHandler(Function1 callback, Function1 callback2, Offset offset) {
            String str = (String) callback.invoke(offset);
            if (str != null) {
                String text = str;
                callback2.invoke(text);
            }
            return Unit.INSTANCE;
        }
    }


   public final static class RoomShape {
      public final Rect bounds;
      public final long cornerRadius;

      public RoomShape(Rect bounds2, long cornerRadius2) {
         this.bounds = bounds2;
         this.cornerRadius = cornerRadius2;
      }

      public final Rect getBounds() {
         return this.bounds;
      }

      public final long getCornerRadius() {
         return this.cornerRadius;
      }

      @Override
      public String toString() {
         return "RoomShape(bounds=" + this.bounds + ", cornerRadius=" + ComposeTextUnitReflectBridge.CornerRadius_toString_impl(this.cornerRadius) + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.bounds.hashCode();
         return idx * 31 + ComposeTextUnitReflectBridge.CornerRadius_hashCode_impl(this.cornerRadius);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DungeonMapHudRenderer.RoomShape)) {
            return false;
         } else {
            DungeonMapHudRenderer.RoomShape roomShape = (DungeonMapHudRenderer.RoomShape)other;
            return (Objects.equals(this.bounds, roomShape.bounds)) && (ComposeTextUnitReflectBridge.CornerRadius_equals_impl0(this.cornerRadius, roomShape.cornerRadius));
         }
      }

      public RoomShape(Rect rect, long longVal, DefaultConstructorMarker defaultMarker) {
         this(rect, longVal);
      }
   }
}
