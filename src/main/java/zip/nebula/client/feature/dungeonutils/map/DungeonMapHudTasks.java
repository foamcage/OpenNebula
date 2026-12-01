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

/** Extracted helper routines for {@link DungeonMapHudRenderer}. */
final class DungeonMapHudTasks {
    private DungeonMapHudTasks() {}

    static void renderPanel(Modifier modifier, boolean flag, androidx.compose.runtime.State state, TextMeasurer textMeasurer, long longVal, long longVal2, boolean flag2, Function2 block, Function1 callback, boolean flag3, boolean flag4, String str, Function1 callback2, Composer composer2, int idx, int primaryChanged, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-189710517);
        int index = idx;
        int index2 = primaryChanged;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(state) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(textMeasurer) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(longVal) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(longVal2) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(flag2) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(block) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(callback) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((idx & 805306368) == 0) {
            index |= composer2.changed(flag3) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1024) != 0) {
            index2 = primaryChanged | 6;
        } else if ((primaryChanged & 6) == 0) {
            index2 = primaryChanged | (composer2.changed(flag4) ? 4 : 2);
        }
        if ((defaultFlags & 2048) != 0) {
            index2 |= 48;
        } else if ((primaryChanged & 48) == 0) {
            index2 |= composer2.changed(str) ? 32 : 16;
        }
        if ((defaultFlags & 4096) != 0) {
            index2 |= 384;
        } else if ((primaryChanged & 384) == 0) {
            index2 |= composer2.changedInstance(callback2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 147) != 146, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 128) != 0) {
                block = null;
            }
            if ((defaultFlags & 256) != 0) {
                callback = null;
            }
            if ((defaultFlags & 512) != 0) {
                flag3 = false;
            }
            if ((defaultFlags & 1024) != 0) {
                flag4 = false;
            }
            if ((defaultFlags & 2048) != 0) {
                str = null;
            }
            if ((defaultFlags & 4096) != 0) {
                callback2 = null;
            }
            HudLayoutRegistry.INSTANCE.getTimestamp();
            DungeonMapPalette dungeonMapPalette = DungeonMapHudRenderer.renderPanel(composer2, 0);
            Pair[] pairs = new Pair[] { TuplesKt.to(DungeonRoomCheckmark.CLEARED, ComposeImageResources.rememberImagePainter("dungeons/checkmarks/white_check.png", ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer2, 6, 0)), TuplesKt.to(DungeonRoomCheckmark.GREEN, ComposeImageResources.rememberImagePainter("dungeons/checkmarks/green_check.png", ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer2, 6, 0)), TuplesKt.to(DungeonRoomCheckmark.FAILED, ComposeImageResources.rememberImagePainter("dungeons/checkmarks/cross.png", ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer2, 6, 0)) };
            Map map = MapsKt.mapOf(pairs);
            Object dungeonGridCells;
            if (flag) {
                dungeonGridCells = new DungeonGridCell[0];
            } else {
                dungeonGridCells = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
                dungeonGridCells = Arrays.copyOf((Object[]) dungeonGridCells, ((DungeonGridCell[]) dungeonGridCells).length);
            }
            DungeonGridCell[] dungeonGridCells2 = ((DungeonGridCell[]) dungeonGridCells);
            List list = flag ? DungeonMapHudRenderer.items : DungeonMapHudRenderer.resolveItems();
            List list2;
            if (flag) {
                list2 = CollectionsKt.emptyList();
            } else {
                List list3;
                try {
                    list3 = CollectionsKt.toList(DungeonScannerFeature.INSTANCE.getEntriesMap().values());
                } catch (ConcurrentModificationException ex) {
                    list3 = CollectionsKt.emptyList();
                }
                list2 = list3;
            }
            List list4 = list2;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            int index3 = 0;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            float amount = density.getDensity() * density.getFontScale();
            Iterable iterable = list4;
            index3 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
            Map map2 = new LinkedHashMap(index3);
            for (Object item : iterable) {
                DungeonPlayer dungeonPlayer = (DungeonPlayer) item;
                Pair pair = TuplesKt.to(dungeonPlayer.getText(), dungeonPlayer.getSkin());
                map2.put(pair.getFirst(), pair.getSecond());
            }
            boolean matched = flag4 || callback2 != null || DungeonMapHudFeature.INSTANCE.getPlayerNamesMode() == 2 || DungeonMapHudFeature.INSTANCE.getPlayerNamesMode() == 1 && DungeonMapHudRenderer.shouldMapReady();
            DungeonRoomNameUtil dungeonRoomNameUtil;
            if (block != null && !flag3) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    LocalPlayer player2 = player;
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(player2.blockPosition());
                    dungeonRoomNameUtil = dungeonRoom != null ? dungeonRoom.getUnknown() : null;
                } else {
                    dungeonRoomNameUtil = null;
                }
            } else {
                dungeonRoomNameUtil = null;
            }
            DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object state2 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state2);
                dungeonGridCells = ((state2));
            } else {
                dungeonGridCells = cachedValue;
            }
            Object state3 = (dungeonGridCells);
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Object state4 = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));
                composer2.updateRememberedValue(state4);
                dungeonGridCells = ((state4));
            } else {
                dungeonGridCells = cachedValue2;
            }
            obj = (androidx.compose.runtime.MutableState)(dungeonGridCells);
            androidx.compose.runtime.State state5 = SnapshotStateKt.rememberUpdatedState(list, composer2, 0);
            androidx.compose.runtime.State state6 = SnapshotStateKt.rememberUpdatedState(dungeonGridCells2, composer2, 0);
            cachedValue = SnapshotStateKt.rememberUpdatedState(dungeonRoomNameUtil2, composer2, DungeonRoomNameUtil.COUNT);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier modifier2;
            if (block == null && callback == null) {
                composer2.startReplaceGroup(-1923039405);
                composer2.endReplaceGroup();
                modifier2 = modifier;
            } else {
                composer2.startReplaceGroup(513470232);
                boolean matched2 = (index & 29360128) == 8388608 | composer2.changed(state5) | (index & 234881024) == 67108864 | composer2.changed(state6) | (index & 112) == 32 | composer2.changed(cachedValue);
                boolean matched3 = false;
                Object cachedValue3 = composer2.rememberedValue();
                if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                    dungeonGridCells = cachedValue3;
                } else {
                    final kotlin.jvm.functions.Function2 captured3 = block;
                    final kotlin.jvm.functions.Function1 captured4 = callback;
                    final androidx.compose.runtime.State captured5 = (androidx.compose.runtime.State) cachedValue;
                    final androidx.compose.runtime.MutableState captured6 = (MutableState) obj;
                    Object callback3 = (kotlin.jvm.functions.Function1) (offset -> DungeonMapHudRenderer.resolveEntry(captured3, state5, captured4, state6, flag, captured5, captured6, (androidx.compose.ui.geometry.Offset) offset));
                    composer2.updateRememberedValue(callback3);
                    dungeonGridCells = ((callback3));
                }
                Object callback4 = (dungeonGridCells);
                matched3 = composer2.changed(callback4);
                Object cachedValue4 = composer2.rememberedValue();
                if (!matched3 && cachedValue4 != Composer.Companion.getEmpty()) {
                    dungeonGridCells = cachedValue4;
                } else {
                    Object callback5 = (kotlin.jvm.functions.Function1) (offset -> DungeonMapHudRenderer.resolveHandler(((Function1) callback4), ((MutableState) state3), (androidx.compose.ui.geometry.Offset) offset));
                    composer2.updateRememberedValue(callback5);
                    dungeonGridCells = ((callback5));
                }
                Object callback6 = (dungeonGridCells);
                boolean matched4 = composer2.changed(callback4) | (index & 29360128) == 8388608 | (index & 234881024) == 67108864;
                Object cachedValue5 = composer2.rememberedValue();
                if (!matched4 && cachedValue5 != Composer.Companion.getEmpty()) {
                    dungeonGridCells = cachedValue5;
                } else {
                    final kotlin.jvm.functions.Function1 captured7 = callback;
                    final kotlin.jvm.functions.Function2 captured8 = block;
                    Object block2 = (kotlin.jvm.functions.Function2) ((offset, boolVal) -> DungeonMapHudRenderer.resolveHandler(((Function1) callback4), captured7, captured8, (androidx.compose.ui.geometry.Offset) offset, ((java.lang.Boolean) boolVal).booleanValue()));
                    composer2.updateRememberedValue(block2);
                    dungeonGridCells = ((block2));
                }
                Object block3 = (dungeonGridCells);
                Modifier modifier3 = modifier;
                Object cachedValue6 = composer2.rememberedValue();
                Object item2;
                if (cachedValue6 == Composer.Companion.getEmpty()) {
                    final androidx.compose.runtime.MutableState captured9 = (MutableState) obj;
                    item2 = ((kotlin.jvm.functions.Function1) intSize -> DungeonMapHudRenderer.resolveUiStateAlt(captured9, (androidx.compose.ui.unit.IntSize) intSize));
                    modifier3 = modifier;
                    Function1 callback7 = (Function1) item2;
                    composer2.updateRememberedValue(callback7);
                    item2 = callback7;
                } else {
                    item2 = cachedValue6;
                }
                Modifier modifier4 = OnRemeasuredModifierKt.onSizeChanged(modifier3, (Function1) item2);
                int index4 = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
                Object item3 = null;
                boolean changed = composer2.changed(callback6);
                Object cachedValue7 = composer2.rememberedValue();
                Object item4;
                if (!changed && cachedValue7 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue7;
                } else {
                    Object item5 = null;
                    int index5 = index4;
                    Modifier modifier5 = modifier4;
                    Function2 block4 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveHandlerAlt(((Function1) callback6), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier4 = modifier5;
                    index4 = index5;
                    item3 = item5;
                    composer2.updateRememberedValue(block4);
                    item4 = block4;
                }
                Modifier modifier6 = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier4, index4, (PointerEventPass) item3, (Function2) item4, 2, null);
                int index6 = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
                item3 = null;
                boolean changed2 = composer2.changed(callback6);
                Object cachedValue8 = composer2.rememberedValue();
                if (!changed2 && cachedValue8 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue8;
                } else {
                    Object item6 = null;
                    int index7 = index6;
                    Modifier modifier7 = modifier6;
                    Function2 block5 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveHandlerSecondary(((Function1) callback6), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier6 = modifier7;
                    index6 = index7;
                    item3 = item6;
                    composer2.updateRememberedValue(block5);
                    item4 = block5;
                }
                Modifier modifier8 = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier6, index6, (PointerEventPass) item3, (Function2) item4, 2, null);
                int index8 = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
                item3 = null;
                Object cachedValue9 = composer2.rememberedValue();
                if (cachedValue9 == Composer.Companion.getEmpty()) {
                    Object item7 = null;
                    int index9 = index8;
                    Modifier modifier9 = modifier8;
                    Function2 block6 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveUiState(((MutableState) state3), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier8 = modifier9;
                    index8 = index9;
                    item3 = item7;
                    composer2.updateRememberedValue(block6);
                    item4 = block6;
                } else {
                    item4 = cachedValue9;
                }
                Modifier modifier10 = ComposeInteraction.pointerHoverIcon(ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier8, index8, (PointerEventPass) item3, (Function2) item4, 2, null), DungeonMapHudRenderer.resolveEntryAlt(((MutableState) state3)) != null ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
                item2 = block;
                item3 = callback;
                boolean changed3 = composer2.changed(block3);
                Object cachedValue10 = composer2.rememberedValue();
                if (!changed3 && cachedValue10 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue10;
                } else {
                    Modifier modifier11 = modifier10;
                    PointerInputEventHandler secondaryEntry = new DungeonMapHudRenderer.SecondaryEntry(((Function2) block3));
                    modifier10 = modifier11;
                    item2 = block;
                    item3 = callback;
                    composer2.updateRememberedValue(secondaryEntry);
                    item4 = secondaryEntry;
                }
                Modifier modifier12 = SuspendingPointerInputFilterKt.pointerInput(modifier10, item2, item3, (PointerInputEventHandler) item4);
                item2 = block;
                item3 = callback;
                boolean changed4 = composer2.changed(block3);
                Object cachedValue11 = composer2.rememberedValue();
                if (!changed4 && cachedValue11 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue11;
                } else {
                    Modifier modifier13 = modifier12;
                    PointerInputEventHandler altEntry = new DungeonMapHudRenderer.AltEntry(((Function2) block3));
                    modifier12 = modifier13;
                    item2 = block;
                    item3 = callback;
                    composer2.updateRememberedValue(altEntry);
                    item4 = altEntry;
                }
                Modifier modifier14 = SuspendingPointerInputFilterKt.pointerInput(modifier12, item2, item3, (PointerInputEventHandler) item4);
                composer2.endReplaceGroup();
                modifier2 = modifier14;
            }
            Modifier modifier15 = modifier2;
            Object cachedValue12 = composer2.rememberedValue();
            boolean matched5 = false;
            if (cachedValue12 == Composer.Companion.getEmpty()) {
                Object state7 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state7);
                dungeonGridCells = ((state7));
            } else {
                dungeonGridCells = cachedValue12;
            }
            Object state8 = (dungeonGridCells);
            Modifier modifier16;
            if (callback2 != null) {
                composer2.startReplaceGroup(515479094);
                matched5 = false;
                Object cachedValue13 = composer2.rememberedValue();
                if (cachedValue13 == Composer.Companion.getEmpty()) {
                    final androidx.compose.runtime.MutableState captured10 = (MutableState) obj;
                    Object callback8 = (kotlin.jvm.functions.Function1) (offset -> DungeonMapHudRenderer.resolveText(captured10, (androidx.compose.ui.geometry.Offset) offset));
                    composer2.updateRememberedValue(callback8);
                    dungeonGridCells = ((callback8));
                } else {
                    dungeonGridCells = cachedValue13;
                }
                Object callback9 = (dungeonGridCells);
                Modifier Companion = Modifier.Companion;
                matched5 = false;
                cachedValue13 = composer2.rememberedValue();
                Object item8;
                if (cachedValue13 == Composer.Companion.getEmpty()) {
                    Modifier modifier17 = Companion;
                    final androidx.compose.runtime.MutableState captured11 = (MutableState) obj;
                    item8 = ((kotlin.jvm.functions.Function1) intSize -> DungeonMapHudRenderer.resolveUiStateSecondary(captured11, (androidx.compose.ui.unit.IntSize) intSize));
                    Companion = modifier17;
                    Function1 callback10 = (Function1) item8;
                    composer2.updateRememberedValue(callback10);
                    item8 = callback10;
                } else {
                    item8 = cachedValue13;
                }
                Modifier modifier18 = OnRemeasuredModifierKt.onSizeChanged(Companion, (Function1) item8);
                int index10 = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
                Object item9 = null;
                matched5 = false;
                cachedValue13 = composer2.rememberedValue();
                Object item10;
                if (cachedValue13 == Composer.Companion.getEmpty()) {
                    Object item11 = null;
                    int index11 = index10;
                    Modifier modifier19 = modifier18;
                    Function2 block7 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveHandler(((Function1) callback9), ((MutableState) state8), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier18 = modifier19;
                    index10 = index11;
                    item9 = item11;
                    composer2.updateRememberedValue(block7);
                    item10 = block7;
                } else {
                    item10 = cachedValue13;
                }
                Modifier modifier20 = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier18, index10, (PointerEventPass) item9, (Function2) item10, 2, null);
                int index12 = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
                item9 = null;
                matched5 = false;
                cachedValue13 = composer2.rememberedValue();
                if (cachedValue13 == Composer.Companion.getEmpty()) {
                    Object item12 = null;
                    int index13 = index12;
                    Modifier modifier21 = modifier20;
                    Function2 block8 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveHandlerSecondary(((Function1) callback9), ((MutableState) state8), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier20 = modifier21;
                    index12 = index13;
                    item9 = item12;
                    composer2.updateRememberedValue(block8);
                    item10 = block8;
                } else {
                    item10 = cachedValue13;
                }
                Modifier modifier22 = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier20, index12, (PointerEventPass) item9, (Function2) item10, 2, null);
                int index14 = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
                item9 = null;
                matched5 = false;
                cachedValue13 = composer2.rememberedValue();
                if (cachedValue13 == Composer.Companion.getEmpty()) {
                    Object item13 = null;
                    int index15 = index14;
                    Modifier modifier23 = modifier22;
                    Function2 block9 = (awaitPointerEventScope, pointerEvent) -> DungeonMapHudRenderer.resolveUiStateSecondary(((MutableState) state8), (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    modifier22 = modifier23;
                    index14 = index15;
                    item9 = item13;
                    composer2.updateRememberedValue(block9);
                    item10 = block9;
                } else {
                    item10 = cachedValue13;
                }
                Modifier modifier24 = ComposeInteraction.pointerHoverIcon(ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(modifier22, index14, (PointerEventPass) item9, (Function2) item10, 2, null), DungeonMapHudRenderer.resolveText(((MutableState) state8)) != null ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
                item8 = callback2;
                matched5 = (index2 & 896) == 256;
                cachedValue13 = composer2.rememberedValue();
                if (!matched5 && cachedValue13 != Composer.Companion.getEmpty()) {
                    item9 = cachedValue13;
                } else {
                    Modifier modifier25 = modifier24;
                    PointerInputEventHandler fallbackEntry = new DungeonMapHudRenderer.FallbackEntry(((Function1) callback9), callback2);
                    modifier24 = modifier25;
                    item8 = callback2;
                    composer2.updateRememberedValue(fallbackEntry);
                    item9 = fallbackEntry;
                }
                Modifier modifier26 = SuspendingPointerInputFilterKt.pointerInput(modifier24, item8, (PointerInputEventHandler) item9);
                composer2.endReplaceGroup();
                modifier16 = modifier26;
            } else {
                composer2.startReplaceGroup(-1923006285);
                composer2.endReplaceGroup();
                modifier16 = Modifier.Companion;
            }
            Modifier modifier27 = modifier16;
            String text = str;
            if (str == null) {
                text = DungeonMapHudRenderer.resolveText(((MutableState) state8));
            }
            String text2 = text;
            Modifier modifier28 = modifier15.then(modifier27);
            boolean matched6 = (index & 896) == 256 | (index & 112) == 32 | (index & 57344) == 16384 | composer2.changed(dungeonMapPalette) | composer2.changedInstance(dungeonGridCells2) | composer2.changedInstance(list) | composer2.changed(color) | composer2.changedInstance(map) | (index & 7168) == 2048 | composer2.changed(amount) | (index & 3670016) == 1048576 | (index2 & 14) == 4 | (index & 458752) == 131072 | composer2.changedInstance(list4) | composer2.changedInstance(map2) | composer2.changed(matched) | composer2.changed(text2);
            matched5 = false;
            Object cachedValue14 = composer2.rememberedValue();
            Object item14;
            if (!matched6 && cachedValue14 != Composer.Companion.getEmpty()) {
                item14 = cachedValue14;
            } else {
                Modifier modifier29 = modifier28;
                final boolean captured12 = flag2;
                final boolean captured13 = flag4;
                item14 = ((kotlin.jvm.functions.Function1) drawScope -> DungeonMapHudRenderer.resolveSnakeMessage(state, flag, longVal, dungeonMapPalette, dungeonGridCells2, list, color, map, textMeasurer, amount, captured12, captured13, longVal2, list4, map2, matched, ((MutableState) state3), text2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                modifier28 = modifier29;
                Function1 callback11 = (Function1) item14;
                composer2.updateRememberedValue(callback11);
                item14 = callback11;
            }
            CanvasKt.Canvas(modifier28, (Function1) item14, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured14 = flag2;
            final kotlin.jvm.functions.Function2 captured15 = block;
            final kotlin.jvm.functions.Function1 captured16 = callback;
            final boolean captured17 = flag3;
            final boolean captured18 = flag4;
            final java.lang.String captured19 = str;
            final kotlin.jvm.functions.Function1 captured20 = callback2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudRenderer.renderPanel(modifier, flag, state, textMeasurer, longVal, longVal2, captured14, captured15, captured16, captured17, captured18, captured19, captured20, idx, primaryChanged, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit resolveSnakeMessage(androidx.compose.runtime.State state, boolean flag, long longVal, DungeonMapPalette dungeonMapPalette, DungeonGridCell[] dungeonGridCells, List list, long longVal2, Map map, TextMeasurer textMeasurer, float floatVal, boolean flag2, boolean flag3, long longVal3, List list2, Map map2, boolean flag4, MutableState state2, String str, DrawScope drawScope) {
        state.getValue();
        float amount = DungeonMapHudRenderer.resolveFactor();
        long val = DungeonMapHudRenderer.resolveTimestampExtra(flag);
        float amount2 = ComposeTextUnitReflectBridge.Size_getMinDimension_impl(ComposeGraphics.drawScopeSize(drawScope)) / 8.0F;
        for (int i = 1; i < 8; i++) {
            float amount3 = (float) i * amount2;
            float amount4 = 0.0F;
            long val2 = (long) Float.floatToRawIntBits(amount3);
            long val3 = (long) Float.floatToRawIntBits(amount4);
            long val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
            amount3 = (float) i * amount2;
            long val5 = ComposeGraphics.drawScopeSize(drawScope);
            int idx = (int) (val5 & 4294967295L);
            amount4 = Float.intBitsToFloat(idx);
            val2 = (long) Float.floatToRawIntBits(amount3);
            val3 = (long) Float.floatToRawIntBits(amount4);
            ComposeGraphics.drawLine(drawScope, longVal, val4, ComposeUnits.offset(val2 << 32 | val3 & 4294967295L), 0.6F, 0, null, 0.0F, null, 0, 496);
            amount3 = 0.0F;
            amount4 = (float) i * amount2;
            val2 = (long) Float.floatToRawIntBits(amount3);
            val3 = (long) Float.floatToRawIntBits(amount4);
            val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
            long val6 = ComposeGraphics.drawScopeSize(drawScope);
            int index = (int) (val6 >> 32);
            amount3 = Float.intBitsToFloat(index);
            amount4 = (float) i * amount2;
            val2 = (long) Float.floatToRawIntBits(amount3);
            val3 = (long) Float.floatToRawIntBits(amount4);
            ComposeGraphics.drawLine(drawScope, longVal, val4, ComposeUnits.offset(val2 << 32 | val3 & 4294967295L), 0.6F, 0, null, 0.0F, null, 0, 496);
        }
        long val7 = ComposeGraphics.drawScopeSize(drawScope);
        int index2 = (int) (val7 >> 32);
        int index3 = 0;
        float amount5 = Float.intBitsToFloat(index2);
        long val8 = ComposeGraphics.drawScopeSize(drawScope);
        int index4 = 0;
        int index5 = 0;
        index3 = (int) (val8 & 4294967295L);
        float amount6 = Float.intBitsToFloat(index3);
        float amount7 = Math.min(amount5, amount6) / 128.0F;
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        val8 = ComposeGraphics.drawScopeSize(drawScope);
        index4 = 0;
        index5 = 0;
        index3 = (int) (val8 >> 32);
        float amount8 = (Float.intBitsToFloat(index3) - 128.0F * amount7) / 2.0F;
        val8 = ComposeGraphics.drawScopeSize(drawScope);
        index4 = 0;
        index5 = 0;
        index3 = (int) (val8 & 4294967295L);
        canvas.translate(amount8, (Float.intBitsToFloat(index3) - 128.0F * amount7) / 2.0F);
        canvas.scale(amount7, amount7);
        ComposeGraphicsReflectBridge.Canvas_clipRect_N_I0leg$default(canvas, 0.0F, 0.0F, 128.0F, 128.0F, 0, 16, null);
        canvas.translate(64.0F, 64.0F);
        canvas.rotate(amount);
        index4 = 0;
        index5 = 0;
        index3 = (int) (val >> 32);
        amount8 = -Float.intBitsToFloat(index3);
        index4 = 0;
        index5 = 0;
        index3 = (int) (val & 4294967295L);
        canvas.translate(amount8, -Float.intBitsToFloat(index3));
        if (flag) {
            DungeonMapHudRenderer.updateDrawScope(drawScope, dungeonMapPalette, amount);
        } else {
            DungeonMapHudRenderer.updateDrawScope(drawScope, dungeonGridCells, dungeonMapPalette, amount);
            Iterable iterable = list;
            for (Object item : iterable) {
                RoomOverlay roomOverlay = (RoomOverlay) item;
                index5 = 0;
                DungeonRoomNameUtil uniqueRoom = roomOverlay.getUniqueRoom();
                if (uniqueRoom != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil = uniqueRoom;
                    java.awt.Color color = DungeonSplitsFeature.INSTANCE.resolveColor(dungeonRoomNameUtil);
                    if (color != null) {
                        java.awt.Color color2 = color;
                        DungeonMapHudRenderer.updateDrawScopeAlt(drawScope, roomOverlay, DungeonMapHudRenderer.resolveTimestampAlt(color2));
                    } else {
                        uniqueRoom = null;
                    }
                } else {
                    uniqueRoom = null;
                }
            }
        }
        DungeonGridCell dungeonGridCell = DungeonMapHudRenderer.resolveEntryAlt(state2);
        switch ((Object) (dungeonGridCell)) {
           case zip.nebula.client.feature.dungeonutils.room.DungeonRoom _ -> {
      Iterable iterable2 = list;
      Object obj;
      label145: {
                    for (Object item2 : iterable2) {
                        RoomOverlay roomOverlay2 = (RoomOverlay) item2;
                        if (roomOverlay2.getUniqueRoom() == ((DungeonRoom) dungeonGridCell).getUnknown()) {
                            obj = item2;
                            break label145;
                        }
                    }
                    obj = null;
                }
      DungeonMapHudRenderer.updateDrawScopeAlt(drawScope, (RoomOverlay) obj, longVal2);
           }
           case zip.nebula.client.feature.dungeonutils.map.DungeonDoor _ -> {
      DungeonGridCell[] dungeonGridCells2 = dungeonGridCells;
      index5 = 0;
      int index6;
      label135: {
                    for (int j = dungeonGridCells.length; index5 < j; index5++) {
                        DungeonGridCell dungeonGridCell2 = dungeonGridCells2[index5];
                        if (dungeonGridCell2 == dungeonGridCell) {
                            index6 = index5;
                            break label135;
                        }
                    }
                    index6 = -1;
                }
      index4 = index6;
      if (index4 >= 0) {
                    Rect rect = DungeonMapHudRenderer.resolveRect(index4 % 11, index4 / 11);
                    long val9 = ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect);
                    long val10 = ComposeTextUnitReflectBridge.Rect_getSize_NH_jbRc(rect);
                    float amount9 = DungeonMapHudFeature.INSTANCE.getRoundedMapTiles() ? 1.0F : 0.0F;
                    long val11 = (long) Float.floatToRawIntBits(amount9);
                    long val12 = (long) Float.floatToRawIntBits(amount9);
                    ComposeGraphics.drawRoundRect(drawScope, longVal2, val9, val10, ComposeUnits.cornerRadius(val11 << 32 | val12 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0.8F, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
                }
           }
           case null, default -> {}
        }
        DungeonMapHudRenderer.updateItems(drawScope, list, amount, dungeonMapPalette, map, textMeasurer, floatVal, flag2);
        if (!flag) {
            Iterable iterable3 = list;
            for (Object item3 : iterable3) {
                RoomOverlay roomOverlay3 = (RoomOverlay) item3;
                DungeonRoomNameUtil uniqueRoom2 = roomOverlay3.getUniqueRoom();
                if (uniqueRoom2 != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil2 = uniqueRoom2;
                    Integer intVal = DungeonRoomTravelController.INSTANCE.resolveSecondaryActive(dungeonRoomNameUtil2);
                    if (intVal != null) {
                        int index7 = intVal;
                        DungeonMapHudRenderer.RoomShape roomShape = (DungeonMapHudRenderer.RoomShape) CollectionsKt.firstOrNull(DungeonMapHudRenderer.resolveItems(roomOverlay3));
                        if (roomShape != null) {
                            Rect bounds = roomShape.getBounds();
                            if (bounds != null) {
                                Rect rect2 = bounds;
                                long val13 = ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect2);
                                float amount10 = 3.5F;
                                float amount11 = 3.5F;
                                long val14 = (long) Float.floatToRawIntBits(amount10);
                                long val15 = (long) Float.floatToRawIntBits(amount11);
                                long val16 = ComposeUnits.offsetPlus(val13, ComposeUnits.offset(val14 << 32 | val15 & 4294967295L));
                                ComposeGraphics.drawCircle(drawScope, dungeonMapPalette.getNextTimestamp(), 3.2F, val16, 0.0F, null, null, 0, 120);
                                DungeonMapHudRenderer.applyWithDefaults(drawScope, String.valueOf(index7), val16, amount, longVal2, dungeonMapPalette.getNextTimestamp(), textMeasurer, 4.4F, floatVal, 1, 0.0F, null, 1536, null);
                            }
                        }
                    }
                }
            }
        }
        if ((DungeonMapHudFeature.INSTANCE.getShowPlayers() || flag3) && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() || flag) {
            if (flag) {
                DungeonMapHudRenderer.updateDrawScopeAlt(drawScope, amount, dungeonMapPalette, textMeasurer, longVal3, floatVal);
            } else {
                DungeonMapHudRenderer.processDrawScope(drawScope, list2, map2, amount, dungeonMapPalette, textMeasurer, longVal3, flag4, floatVal);
                Iterable iterable4 = list2;
                Iterator it = iterable4.iterator();
                Object item4;
                item4 = null;
                while (it.hasNext()) {
                    Object item5 = it.next();
                    DungeonPlayer dungeonPlayer = (DungeonPlayer) item5;
                    if (Objects.equals(dungeonPlayer.getText(), str) && !dungeonPlayer.isFallbackEnabled() && dungeonPlayer.isEnabled()) {
                        item4 = item5;
                        break;
                    }
                }
                item4 = (DungeonPlayer) item4;
                if ((DungeonPlayer) item4 != null) {
                    DungeonPlayer dungeonPlayer2 = (DungeonPlayer) item4;
                    DungeonPlayer.MapPosition mapPosition = DungeonMapHudRenderer.resolveEntry(dungeonPlayer2);
                    float amount12 = DungeonMapHudFeature.INSTANCE.getPlayerSize().floatValue() * 1.25F + 4.0F;
                    float amount13 = mapPosition.getX() - amount12 / 2.0F;
                    float amount14 = mapPosition.getZ() - amount12 / 2.0F;
                    long val17 = (long) Float.floatToRawIntBits(amount13);
                    long val18 = (long) Float.floatToRawIntBits(amount14);
                    long val19 = ComposeUnits.offset(val17 << 32 | val18 & 4294967295L);
                    val17 = (long) Float.floatToRawIntBits(amount12);
                    val18 = (long) Float.floatToRawIntBits(amount12);
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal2, val19, ComposeUnits.sizeRaw(val17 << 32 | val18 & 4294967295L), 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 1.2F, 0.0F, 0, 0, null, 30, null), null, 0, 104, null);
                } else {
                    item4 = null;
                }
                DungeonMapHudRenderer.updateDrawScope(drawScope, list2, map2, amount, dungeonMapPalette, textMeasurer, longVal3, flag4, floatVal);
            }
        }
        canvas.restore();
        return Unit.INSTANCE;
    }

    static Unit renderContent(float floatVal, float floatVal2, long longVal, long longVal2, androidx.compose.runtime.State state, long longVal3, long longVal4, String str, androidx.compose.runtime.State state2, androidx.compose.runtime.State state3, boolean flag, androidx.compose.runtime.State state4, TextMeasurer textMeasurer, long longVal5, androidx.compose.runtime.State state5, int idx, long longVal6, String str2, int offset, long longVal7, int step, long longVal8, BoxScope boxScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 8;
            Modifier modifier = ComposeLayout.paddingHV(Companion, ComposeUnits.dp((float) sizeDp), floatVal);
            Vertical vertical = ComposeLayout.spacedBy(floatVal2);
            byte sizeDp2 = 0;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            if (DungeonMapHudRenderer.canHandleSnakeMessage(state)) {
                composer.startReplaceGroup(1708382680);
                Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                short mask = 390;
                androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
                Companion = Modifier.Companion;
                byte sizeDp3 = 17;
                Companion = ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3));
                sizeDp3 = 23;
                Companion = ComposeLayout.widthIn(Companion, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
                sizeDp3 = 5;
                Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ComposeGraphics.colorWithAlpha(longVal3, 0.14F), null, 2);
                sizeDp3 = 5;
                Modifier modifier5 = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
                Alignment center = Alignment.Companion.getCenter();
                byte sizeDp4 = 48;
                boolean matched = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier5);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(8);
                long sp2 = TextUnitKt.getSp(9);
                FontWeight bold = FontWeight.Companion.getBold();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal3, null, sp, null, bold, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer, 1597440, 48, 128938);
                composer.endNode();
                Companion = Modifier.Companion;
                sizeDp3 = 5;
                SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp3)), composer, 6);
                TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp3 = TextUnitKt.getSp(9.5);
                long sp4 = TextUnitKt.getSp(10);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Dungeon Map", null, longVal4, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_medium_style2, composer, 24582, 48, 129002);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1709661771);
                composer.endReplaceGroup();
            }
            Companion = ComposeUiReflectBridge.AspectRatioKt_aspectRatio$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2, null);
            Modifier modifier7;
            if (DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2)) {
                modifier7 = Modifier.Companion;
                byte sizeDp5 = 9;
                modifier7 = ClipKt.clip(modifier7, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp5)));
                Modifier modifier8;
                if (!DungeonMapHudRenderer.canHandleSnakeMessageAlt(state3)) {
                    modifier8 = Modifier.Companion;
                    sizeDp5 = 9;
                    modifier8 = BlurContainers.backdropBlur(modifier8, ComposeUnits.dp((float) sizeDp5), 22.0F);
                } else {
                    modifier8 = Modifier.Companion;
                }
                modifier7 = ComposeGraphics.backgroundDefault(modifier7.then(modifier8), longVal, null, 2);
                sizeDp5 = 1;
                float dpSize = ComposeUnits.dp((float) sizeDp5);
                long color = ComposeGraphics.colorWithAlpha(longVal2, 0.75F);
                sizeDp5 = 9;
                modifier7 = ComposeGraphics.border(modifier7, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp5)));
            } else {
                modifier7 = Modifier.Companion;
            }
            Companion = Companion.then(modifier7);
            float amount;
            if (DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2)) {
                byte sizeDp6 = 4;
                amount = ComposeUnits.dp((float) sizeDp6);
            } else {
                byte sizeDp7 = 0;
                amount = ComposeUnits.dp((float) sizeDp7);
            }
            Modifier modifier9 = ComposeLayout.paddingAll(Companion, amount);
            byte sizeDp8 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            int index = 112 & sizeDp8 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier9);
            int index3 = 6 | 112 & sizeDp8 >> 6;
            Companion = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean matched3 = flag;
            androidx.compose.runtime.State state6 = state4;
            TextMeasurer textMeasurer2 = textMeasurer;
            long val = longVal5;
            long color2 = ComposeGraphics.colorWithAlpha(longVal, 0.88F);
            boolean matched4 = false;
            Object obj = null;
            Object item = null;
            boolean matched5 = false;
            boolean matched6 = false;
            Object item2 = null;
            KFunction kFunction;
            if (DungeonMapHudFeature.INSTANCE.isMapReady()) {
                composer.startReplaceGroup(-994629587);
                Object cachedValue = composer.rememberedValue();
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Object item3 = null;
                    boolean matched7 = false;
                    boolean matched8 = false;
                    Object item4 = null;
                    Object item5 = null;
                    boolean matched9 = false;
                    long val2 = color2;
                    Modifier modifier11 = Companion;
                    KFunction mapLeapToRef = new DungeonMapHudRenderer.MapLeapToRef(DungeonMapHudFeature.INSTANCE);
                    Companion = modifier11;
                    matched3 = flag;
                    state6 = state4;
                    textMeasurer2 = textMeasurer;
                    val = longVal5;
                    color2 = val2;
                    matched4 = matched9;
                    obj = item5;
                    item = item4;
                    matched5 = matched8;
                    matched6 = matched7;
                    item2 = item3;
                    composer.updateRememberedValue(mapLeapToRef);
                    kFunction = mapLeapToRef;
                } else {
                    kFunction = (KFunction) cachedValue;
                }
                KFunction kFunction2 = kFunction;
                composer.endReplaceGroup();
                kFunction = kFunction2;
            } else {
                composer.startReplaceGroup(-994600448);
                composer.endReplaceGroup();
                kFunction = null;
            }
            DungeonMapHudRenderer.renderPanel(Companion, matched3, state6, textMeasurer2, val, color2, matched4, (Function2) obj, (Function1) item, matched5, matched6, (String) item2, (Function1) kFunction, composer, 6, 0, 4032);
            composer.endNode();
            if (DungeonMapHudRenderer.canHandleSnakeMessageSecondary(state5)) {
                composer.startReplaceGroup(1710998274);
                if (DungeonMapHudRenderer.canHandleSnakeMessageAlt(state3)) {
                    composer.startReplaceGroup(1711013991);
                    Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                    byte sizeDp9 = 1;
                    BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp9)), longVal2, null, 2), composer, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1711110091);
                    composer.endReplaceGroup();
                }
                modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp10 = 4;
                matched2 = false;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp10));
                sizeDp8 = 54;
                androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
                measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, top, composer, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
                index = 112 & sizeDp8 << 3;
                index2 = 896 & index << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier9);
                index3 = 6 | 112 & sizeDp8 >> 6;
                RowScope rowScope = RowScopeInstance.INSTANCE;
                DungeonMapHudRenderer.renderPanel(rowScope, "SCORE", String.valueOf(idx), longVal3, longVal6, !DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2), composer, 48 | 14 & index3);
                DungeonMapHudRenderer.renderPanel(rowScope, "SECRETS", str2, longVal3, longVal6, !DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2), composer, 48 | 14 & index3);
                DungeonMapHudRenderer.renderPanel(rowScope, "CRYPTS", String.valueOf(offset), longVal7, longVal6, !DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2), composer, 48 | 14 & index3);
                DungeonMapHudRenderer.renderPanel(rowScope, "DEATHS", String.valueOf(step), step == 0 ? longVal7 : longVal8, longVal6, !DungeonMapHudRenderer.canHandleSnakeMessageFallback(state2), composer, 48 | 14 & index3);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1711744971);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanel(Modifier modifier, String str, String str2, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1669561762);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = ComposeFrameClock.rememberFrameTimeNanos(composer2, 0);
            androidx.compose.runtime.State state2 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getMapBackgroundBorder(), composer2, ToggleSetting.STABILITY_FLAGS);
            long color = ThemeColors.INSTANCE.hudBorder(composer2, 6);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.18F);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.035F);
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            Object modifier2;
            if (DungeonMapHudRenderer.canHandleSnakeMessageAuxiliary(state2)) {
                modifier2 = Modifier.Companion;
                byte sizeDp = 12;
                modifier2 = ClipKt.clip(((Modifier) modifier2), ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                sizeDp = 12;
                modifier2 = ComposeGraphics.backgroundDefault(BlurContainers.backdropBlur(((Modifier) modifier2), ComposeUnits.dp((float) sizeDp), 22.0F), color2, null, 2);
                sizeDp = 1;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                long color4 = ComposeGraphics.colorWithAlpha(color, 0.75F);
                sizeDp = 12;
                modifier2 = ComposeGraphics.border(((Modifier) modifier2), dpSize, color4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            } else {
                modifier2 = Modifier.Companion;
            }
            Modifier modifier3 = modifier.then(((Modifier) modifier2));
            float amount;
            if (DungeonMapHudRenderer.canHandleSnakeMessageAuxiliary(state2)) {
                byte sizeDp2 = 7;
                amount = ComposeUnits.dp((float) sizeDp2);
            } else {
                byte sizeDp3 = 0;
                amount = ComposeUnits.dp((float) sizeDp3);
            }
            Modifier modifier4 = ComposeLayout.paddingAll(modifier3, amount);
            byte sizeDp4 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            String text = str2 != null ? "Leaping to " + str2 + "..." : "Click a teammate to leap to them";
            long color5 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            Object body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(11);
            int index2 = ComposeGraphics.textAlignCenter();
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 6;
            Modifier modifier6 = ComposeLayout.paddingLTRB(modifier3, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp5), 7);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier6, color5, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index2), 0L, 0, false, 0, 0, null, ((TextStyle) body_medium_style), composer2, 24624, 0, 130024);
            modifier3 = ComposeLayout.columnWeight(columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2);
            boolean matched = (index & 7168) == 2048;
            body_medium_style = composer2.rememberedValue();
            if (!matched && body_medium_style != Composer.Companion.getEmpty()) {
                modifier2 = ((body_medium_style));
            } else {
                Modifier modifier7 = modifier3;
                Function1 callback2 = layoutCoordinates -> DungeonMapHudRenderer.resolveHandler(callback, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                modifier3 = modifier7;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                modifier2 = ((callback3));
            }
            DungeonMapHudRenderer.renderPanel(OnGloballyPositionedModifierKt.onGloballyPositioned(modifier3, (Function1) modifier2), false, state, textMeasurer, color3, ComposeGraphics.colorWithAlpha(color2, 0.88F), false, null, null, false, true, str, null, composer2, 48, 6 | 112 & index, 5056);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudRenderer.renderPanelAlt(captured2, str, str2, callback, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void updateDrawScope(DrawScope drawScope, DungeonMapPalette dungeonMapPalette, float floatVal) {
        float amount = 18.0F;
        float amount2 = 22.0F;
        float amount3 = 9.0F;
        float amount4 = 20.0F;
        long val = (long) Float.floatToRawIntBits(amount3);
        long val2 = (long) Float.floatToRawIntBits(amount4);
        long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
        Triple[] triples = new Triple[] { new Triple(TuplesKt.to(1, 1), DungeonRoomCategory.ENTRANCE, DungeonRoomCheckmark.GREEN), new Triple(TuplesKt.to(2, 1), DungeonRoomCategory.TRAP, DungeonRoomCheckmark.CLEARED), new Triple(TuplesKt.to(3, 1), DungeonRoomCategory.PUZZLE, DungeonRoomCheckmark.DISCOVERED), new Triple(TuplesKt.to(3, 2), DungeonRoomCategory.NORMAL, DungeonRoomCheckmark.GREEN), new Triple(TuplesKt.to(4, 2), DungeonRoomCategory.BLOOD, DungeonRoomCheckmark.UNOPENED) };
        List list = CollectionsKt.listOf(triples);
        Triple[] triples2 = new Triple[] { new Triple(TuplesKt.to(1, 1), TuplesKt.to(2, 1), ComposeGraphics.colorBox(dungeonMapPalette.getCachedTimestamp())), new Triple(TuplesKt.to(2, 1), TuplesKt.to(3, 1), ComposeGraphics.colorBox(dungeonMapPalette.getCachedTimestamp())), new Triple(TuplesKt.to(3, 1), TuplesKt.to(3, 2), ComposeGraphics.colorBox(dungeonMapPalette.getLatestTimestamp())), new Triple(TuplesKt.to(3, 2), TuplesKt.to(4, 2), ComposeGraphics.colorBox(dungeonMapPalette.getDeferredTimestamp())) };
        List list2 = CollectionsKt.listOf(triples2);
        float amount5 = DungeonMapHudFeature.INSTANCE.getRoundedMapTiles() ? 2.4F : 0.0F;
        long val4 = (long) Float.floatToRawIntBits(amount5);
        long val5 = (long) Float.floatToRawIntBits(amount5);
        long val6 = ComposeUnits.cornerRadius(val4 << 32 | val5 & 4294967295L);
        if (DungeonMapHudFeature.INSTANCE.getShowMapShadow()) {
            long val7 = DungeonMapHudRenderer.resolveTimestamp(floatVal);
            long backupTimestamp = dungeonMapPalette.getBackupTimestamp();
            Canvas canvas = drawScope.getDrawContext().getCanvas();
            Paint paint = Paint_nonAndroidKt.Paint();
            paint.setAlpha(ComposeGraphics.colorAlpha(backupTimestamp));
            canvas.saveLayer(new Rect(-128.0F, -128.0F, 256.0F, 256.0F), paint);
            long color = ComposeGraphics.colorWithAlpha(backupTimestamp, 1.0F);
            DrawScope drawScope2 = drawScope;
            DungeonMapHudRenderer.processItems(list2, val3, amount2, amount, drawScope, ComposeGraphics.colorBox(color), 4.0F, val7);
            Iterable iterable = list;
            for (Object item : iterable) {
                Triple triple = (Triple) item;
                Pair pair = (Pair) triple.component1();
                int idx = (int) (val3 >> 32);
                int index = 0;
                float amount6 = Float.intBitsToFloat(idx) + ((Number) pair.getFirst()).floatValue() * amount2;
                index = (int) (val3 & 4294967295L);
                float amount7 = Float.intBitsToFloat(index) + ((Number) pair.getSecond()).floatValue() * amount2;
                long val8 = (long) Float.floatToRawIntBits(amount6);
                long val9 = (long) Float.floatToRawIntBits(amount7);
                long val10 = ComposeUnits.offsetPlus(ComposeUnits.offset(val8 << 32 | val9 & 4294967295L), val7);
                val8 = (long) Float.floatToRawIntBits(amount);
                val9 = (long) Float.floatToRawIntBits(amount);
                ComposeGraphics.drawRoundRect(drawScope2, color, val10, ComposeUnits.sizeRaw(val8 << 32 | val9 & 4294967295L), val6, null, 0.0F, null, 0, 240);
            }
            canvas.restore();
        }
        if (DungeonMapHudFeature.INSTANCE.getShowMapOutline()) {
            DungeonMapHudRenderer.applyWithDefaults(list2, val3, amount2, amount, drawScope, ComposeGraphics.colorBox(dungeonMapPalette.getPrimaryTimestamp()), 6.3F, 0L, 128, null);
            Iterable iterable2 = list;
            for (Object item2 : iterable2) {
                Triple triple2 = (Triple) item2;
                Pair pair2 = (Pair) triple2.component1();
                int index2 = (int) (val3 >> 32);
                int index3 = 0;
                float amount8 = Float.intBitsToFloat(index2) + ((Number) pair2.getFirst()).floatValue() * amount2;
                index3 = (int) (val3 & 4294967295L);
                float amount9 = Float.intBitsToFloat(index3) + ((Number) pair2.getSecond()).floatValue() * amount2;
                long val11 = (long) Float.floatToRawIntBits(amount8);
                long val12 = (long) Float.floatToRawIntBits(amount9);
                long val13 = ComposeUnits.offset(val11 << 32 | val12 & 4294967295L);
                long primaryTimestamp = dungeonMapPalette.getPrimaryTimestamp();
                val11 = (long) Float.floatToRawIntBits(amount);
                val12 = (long) Float.floatToRawIntBits(amount);
                ComposeGraphics.drawRoundRect(drawScope, primaryTimestamp, val13, ComposeUnits.sizeRaw(val11 << 32 | val12 & 4294967295L), val6, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 1.15F, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
            }
        }
        DungeonMapHudRenderer.applyWithDefaults(list2, val3, amount2, amount, drawScope, null, 4.0F, 0L, 128, null);
        Iterable iterable3 = list;
        for (Object item3 : iterable3) {
            Triple triple3 = (Triple) item3;
            Pair pair3 = (Pair) triple3.component1();
            DungeonRoomCategory dungeonRoomCategory = (DungeonRoomCategory) triple3.component2();
            DungeonRoomCheckmark dungeonRoomCheckmark = (DungeonRoomCheckmark) triple3.component3();
            int index4 = (int) (val3 >> 32);
            int index5 = 0;
            float amount10 = Float.intBitsToFloat(index4) + ((Number) pair3.getFirst()).floatValue() * amount2;
            index5 = (int) (val3 & 4294967295L);
            float amount11 = Float.intBitsToFloat(index5) + ((Number) pair3.getSecond()).floatValue() * amount2;
            long val14 = DungeonMapHudRenderer.resolveTimestampExtra(DungeonMapHudRenderer.resolveTimestamp(dungeonRoomCategory, false, dungeonMapPalette), dungeonRoomCheckmark);
            long val15 = (long) Float.floatToRawIntBits(amount10);
            long val16 = (long) Float.floatToRawIntBits(amount11);
            long val17 = ComposeUnits.offset(val15 << 32 | val16 & 4294967295L);
            val15 = (long) Float.floatToRawIntBits(amount);
            val16 = (long) Float.floatToRawIntBits(amount);
            ComposeGraphics.drawRoundRect(drawScope, val14, val17, ComposeUnits.sizeRaw(val15 << 32 | val16 & 4294967295L), val6, null, 0.0F, null, 0, 240);
        }
    }

    static void renderPanel(Modifier modifier, Function2 block, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1824467517);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = ComposeFrameClock.rememberFrameTimeNanos(composer2, 0);
            androidx.compose.runtime.State state2 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getMapBackgroundBorder(), composer2, ToggleSetting.STABILITY_FLAGS);
            long color = ThemeColors.INSTANCE.hudBorder(composer2, 6);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.18F);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.035F);
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            Modifier modifier2;
            if (DungeonMapHudRenderer.canHandleSnakeMessageExtra(state2)) {
                modifier2 = Modifier.Companion;
                byte sizeDp = 12;
                modifier2 = ClipKt.clip(modifier2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                sizeDp = 12;
                modifier2 = ComposeGraphics.backgroundDefault(BlurContainers.backdropBlur(modifier2, ComposeUnits.dp((float) sizeDp), 22.0F), color2, null, 2);
                sizeDp = 1;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                long color4 = ComposeGraphics.colorWithAlpha(color, 0.75F);
                sizeDp = 12;
                modifier2 = ComposeGraphics.border(modifier2, dpSize, color4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            } else {
                modifier2 = Modifier.Companion;
            }
            Modifier modifier3 = modifier.then(modifier2);
            float amount;
            if (DungeonMapHudRenderer.canHandleSnakeMessageExtra(state2)) {
                byte sizeDp2 = 7;
                amount = ComposeUnits.dp((float) sizeDp2);
            } else {
                byte sizeDp3 = 0;
                amount = ComposeUnits.dp((float) sizeDp3);
            }
            Modifier modifier4 = ComposeLayout.paddingAll(modifier3, amount);
            byte sizeDp4 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            String str = RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary() ? "Left-click to queue \u2022 Click a selected room to start \u2022 Right-click to remove" : (RoomEtherwarpFeature.INSTANCE.getTargetStartNodes() ? "Left-click to go to a start node \u2022 Right-click to go to the room normally" : "Left-click or right-click to go to a room \u2022 Enable Target Start Nodes to target route starts");
            long color5 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(11);
            int index2 = ComposeGraphics.textAlignCenter();
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 6;
            Modifier modifier6 = ComposeLayout.paddingLTRB(modifier3, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp5), 7);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier6, color5, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index2), 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24624, 0, 130024);
            modifier3 = ComposeLayout.columnWeight(columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2);
            long color6 = ComposeGraphics.colorWithAlpha(color2, 0.88F);
            boolean matched = true;
            long val = color6;
            boolean matched2 = false;
            Modifier modifier7 = modifier3;
            boolean isEtherwarpReadySecondary = RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary();
            DungeonMapHudRenderer.renderPanel(modifier7, matched2, state, textMeasurer, color3, val, matched, block, !isEtherwarpReadySecondary ? callback : null, RoomEtherwarpFeature.INSTANCE.getTargetStartNodes(), false, null, null, composer2, 1572912 | 29360128 & index << 18, 0, 7168);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudRenderer.renderPanelAlt(captured1, block, callback, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1696003625);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            androidx.compose.runtime.State state = ComposeFrameClock.rememberFrameTimeNanos(composer2, 0);
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean flag = (Boolean) obj;
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            long color = ThemeColors.INSTANCE.hudBackground(composer2, 6);
            long color2 = ThemeColors.INSTANCE.hudBorder(composer2, 6);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.18F);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.035F);
            long color5 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            long color6 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            long color7 = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            long color8 = ThemeColors.INSTANCE.primary(composer2, 6);
            long color9 = ThemeColors.INSTANCE.error(composer2, 6);
            String str;
            if (flag) {
                str = "F7";
            } else {
                str = DungeonBossPhaseTracker.INSTANCE.getText();
                if (str == null) {
                    str = "?";
                }
            }
            String text = str;
            int index = flag ? 286 : ScoreCalculationFeature.INSTANCE.getMutableInt();
            int index2 = Math.max(DungeonTabTracker.INSTANCE.getCountSecondary(), DungeonScannerFeature.CannotRenameState.INSTANCE.getFallbackCount());
            if (flag) {
                str = "42/57";
            } else {
                int fallbackMutable = DungeonTabTracker.INSTANCE.getFallbackMutable();
                Integer intVal = index2;
                int index3 = intVal.intValue();
                int index4 = fallbackMutable;
                boolean matched = index3 > 0;
                Object item = matched ? intVal : null;
                if ((matched ? intVal : null) == null) {
                    item = "?";
                }
                str = index4 + "/" + item;
            }
            String text2 = str;
            int index5 = flag ? 4 : DungeonTabTracker.INSTANCE.getAltMutable();
            int index6 = flag ? 1 : DungeonTabTracker.INSTANCE.getMutableInt();
            androidx.compose.runtime.State state2 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getShowHeader(), composer2, ToggleSetting.STABILITY_FLAGS);
            androidx.compose.runtime.State state3 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getShowRunInfo(), composer2, ToggleSetting.STABILITY_FLAGS);
            androidx.compose.runtime.State state4 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getHudBackgroundBorder(), composer2, ToggleSetting.STABILITY_FLAGS);
            androidx.compose.runtime.State state5 = DungeonMapHudRenderer.renderPanel(DungeonMapHudFeature.INSTANCE.getMapBackgroundBorder(), composer2, ToggleSetting.STABILITY_FLAGS);
            float amount;
            if (DungeonMapHudRenderer.canHandleSnakeMessageFallback(state5)) {
                byte sizeDp = 8;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                byte sizeDp2 = 4;
                amount = ComposeUnits.dp((float) sizeDp2);
            }
            float amount2 = amount;
            float amount3;
            if (DungeonMapHudRenderer.canHandleSnakeMessageFallback(state5)) {
                byte sizeDp3 = 5;
                amount3 = ComposeUnits.dp((float) sizeDp3);
            } else {
                byte sizeDp4 = 2;
                amount3 = ComposeUnits.dp((float) sizeDp4);
            }
            float amount4 = amount3;
            Function3 content = ComposableLambdaKt.rememberComposableLambda(590352961, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonMapHudRenderer.renderContent(amount2, amount4, color3, color2, state2, color8, color5, text, state5, state4, flag, state, textMeasurer, color4, state3, index, color7, text2, index5, color6, index6, color9, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54);
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(1835155857, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonMapHudRenderer.renderContent(color2, color, content, state4, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonMapHudRenderer.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void updateItems(DrawScope drawScope, long longVal, float floatVal, DungeonRoomCheckmark dungeonRoomCheckmark, DungeonMapPalette dungeonMapPalette, Map map, float floatVal2) {
        long val;
        switch(DungeonMapHudRenderer.StateSnapshot.stateIndices[dungeonRoomCheckmark.ordinal()]) {
            case 1:
                val = dungeonMapPalette.getLocalTimestamp();
                break;
            case 2:
                val = dungeonMapPalette.getCustomTimestamp();
                break;
            case 3:
                val = dungeonMapPalette.getRemoteTimestamp();
                break;
            default:
                return;
        }
        long val2 = val;
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        canvas.save();
        int idx = (int) (longVal >> 32);
        float amount = Float.intBitsToFloat(idx);
        idx = (int) (longVal & 4294967295L);
        canvas.translate(amount, Float.intBitsToFloat(idx));
        canvas.rotate(-floatVal);
        canvas.scale(floatVal2, floatVal2);
        Painter painter = DungeonMapHudFeature.INSTANCE.getCheckmarkStyle() == 0 ? (Painter) map.get(dungeonRoomCheckmark) : null;
        if (painter != null) {
            canvas.translate(-5.0F, -5.0F);
            float amount2 = 10.0F;
            float amount3 = 10.0F;
            long val3 = (long) Float.floatToRawIntBits(amount2);
            long val4 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphicsReflectBridge.Painter_draw_x_KDEd0$default(painter, drawScope, ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L), 0.0F, null, 6, null);
        } else if (dungeonRoomCheckmark == DungeonRoomCheckmark.FAILED) {
            float amount4 = -2.7F;
            float amount5 = -2.7F;
            long val5 = (long) Float.floatToRawIntBits(amount4);
            long val6 = (long) Float.floatToRawIntBits(amount5);
            long val7 = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
            amount4 = 2.7F;
            float amount6 = 2.7F;
            long val8 = (long) Float.floatToRawIntBits(amount4);
            val6 = (long) Float.floatToRawIntBits(amount6);
            ComposeGraphics.drawLine(drawScope, val2, val7, ComposeUnits.offset(val8 << 32 | val6 & 4294967295L), 1.15F, ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
            amount4 = 2.7F;
            float amount7 = -2.7F;
            long val9 = (long) Float.floatToRawIntBits(amount4);
            val6 = (long) Float.floatToRawIntBits(amount7);
            val7 = ComposeUnits.offset(val9 << 32 | val6 & 4294967295L);
            amount4 = -2.7F;
            float amount8 = 2.7F;
            long val10 = (long) Float.floatToRawIntBits(amount4);
            val6 = (long) Float.floatToRawIntBits(amount8);
            ComposeGraphics.drawLine(drawScope, val2, val7, ComposeUnits.offset(val10 << 32 | val6 & 4294967295L), 1.15F, ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
        } else {
            Offset[] offsets = new Offset[3];
            float amount9 = -3.2F;
            float amount10 = 0.0F;
            long val11 = (long) Float.floatToRawIntBits(amount9);
            long val12 = (long) Float.floatToRawIntBits(amount10);
            offsets[0] = ComposeUnits.offsetBox(ComposeUnits.offset(val11 << 32 | val12 & 4294967295L));
            amount9 = -0.8F;
            amount10 = 2.4F;
            val11 = (long) Float.floatToRawIntBits(amount9);
            val12 = (long) Float.floatToRawIntBits(amount10);
            offsets[1] = ComposeUnits.offsetBox(ComposeUnits.offset(val11 << 32 | val12 & 4294967295L));
            amount9 = 3.6F;
            amount10 = -2.8F;
            val11 = (long) Float.floatToRawIntBits(amount9);
            val12 = (long) Float.floatToRawIntBits(amount10);
            offsets[2] = ComposeUnits.offsetBox(ComposeUnits.offset(val11 << 32 | val12 & 4294967295L));
            List list = CollectionsKt.listOf(offsets);
            ComposeGraphics.drawLine(drawScope, val2, ComposeUnits.offsetUnbox((Offset) list.get(0)), ComposeUnits.offsetUnbox((Offset) list.get(1)), 1.2F, ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
            ComposeGraphics.drawLine(drawScope, val2, ComposeUnits.offsetUnbox((Offset) list.get(1)), ComposeUnits.offsetUnbox((Offset) list.get(2)), 1.2F, ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
        }
        canvas.restore();
    }

    static void updateItems(DrawScope drawScope, List list, float floatVal, DungeonMapPalette dungeonMapPalette, Map map, TextMeasurer textMeasurer, float floatVal2, boolean flag) {
        boolean matched = list == DungeonMapHudRenderer.items;
        float amount = matched ? 18.0F : (float) DungeonMapCoordinateMapper.INSTANCE.getCount();
        float amount2 = matched ? 22.0F : (float) (DungeonMapCoordinateMapper.INSTANCE.getCount() + DungeonMapCoordinateMapper.INSTANCE.getSecondaryCount());
        long val;
        if (matched) {
            float amount3 = 9.0F;
            float amount4 = 20.0F;
            long val2 = (long) Float.floatToRawIntBits(amount3);
            long val3 = (long) Float.floatToRawIntBits(amount4);
            val = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
        } else {
            float amount5 = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).intValue();
            float amount6 = (float) ((Number) DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).intValue();
            long val4 = (long) Float.floatToRawIntBits(amount5);
            long val5 = (long) Float.floatToRawIntBits(amount6);
            val = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
        }
        long val6 = val;
        Iterable iterable = list;
        for (Object item : iterable) {
            RoomOverlay roomOverlay = (RoomOverlay) item;
            if (matched) {
                int idx = (int) (val6 >> 32);
                int index = 0;
                float amount7 = Float.intBitsToFloat(idx) + (float) roomOverlay.getArrayX() / 2.0F * amount2 + amount / 2.0F;
                index = (int) (val6 & 4294967295L);
                float amount8 = Float.intBitsToFloat(index) + (float) roomOverlay.getArrayY() / 2.0F * amount2 + amount / 2.0F;
                long val7 = (long) Float.floatToRawIntBits(amount7);
                long val8 = (long) Float.floatToRawIntBits(amount8);
                val = ComposeUnits.offset(val7 << 32 | val8 & 4294967295L);
            } else {
                int index2 = (int) (val6 >> 32);
                int index3 = 0;
                float amount9 = Float.intBitsToFloat(index2) + (float) roomOverlay.getArrayX() / 2.0F * amount2 + amount / 2.0F;
                index3 = (int) (val6 & 4294967295L);
                float amount10 = Float.intBitsToFloat(index3) + (float) roomOverlay.getArrayY() / 2.0F * amount2 + amount / 2.0F;
                long val9 = (long) Float.floatToRawIntBits(amount9);
                long val10 = (long) Float.floatToRawIntBits(amount10);
                val = ComposeUnits.offset(val9 << 32 | val10 & 4294967295L);
            }
            long val11 = val;
            List list2 = DungeonMapHudRenderer.resolveItems(roomOverlay, flag);
            if (!list2.isEmpty()) {
                float amount11 = 4.1F * (flag ? 1.0F : 1.2F);
                String str = KotlinStringUtils.joinToString(list2, "\n");
                long val12 = DungeonMapHudRenderer.resolveItemsAlt(dungeonMapPalette, roomOverlay.getState());
                long nextTimestamp = dungeonMapPalette.getNextTimestamp();
                float amount12 = DungeonMapHudFeature.INSTANCE.getRoomTextScale().floatValue();
                Size size;
                if (DungeonMapHudFeature.INSTANCE.getAutoScaleRoomText()) {
                    float amount13 = amount - 2.0F;
                    float amount14 = amount - 2.0F;
                    long val13 = (long) Float.floatToRawIntBits(amount13);
                    long val14 = (long) Float.floatToRawIntBits(amount14);
                    size = ComposeUnits.sizeBox(ComposeUnits.sizeRaw(val13 << 32 | val14 & 4294967295L));
                } else {
                    size = null;
                }
                DungeonMapHudRenderer.applyWithDefaults(drawScope, str, val11, floatVal, val12, nextTimestamp, textMeasurer, amount11, floatVal2, 0, amount12, size, 256, null);
            }
            if (flag && DungeonMapHudFeature.INSTANCE.getShowCheckmarks()) {
                float amount15 = amount * 0.29F;
                float amount16 = -amount * 0.29F;
                long val15 = (long) Float.floatToRawIntBits(amount15);
                long val16 = (long) Float.floatToRawIntBits(amount16);
                DungeonMapHudRenderer.updateItems(drawScope, ComposeUnits.offsetPlus(val11, ComposeUnits.offset(val15 << 32 | val16 & 4294967295L)), floatVal, roomOverlay.getState(), dungeonMapPalette, map, 0.72F);
            } else if (list2.isEmpty() && DungeonMapHudFeature.INSTANCE.getShowCheckmarks()) {
                DungeonMapHudRenderer.applyWithDefaults(drawScope, val11, floatVal, roomOverlay.getState(), dungeonMapPalette, map, 0.0F, 32, null);
            }
        }
    }

    static DungeonGridCell resolveEntry(long longVal, long longVal2, List list, DungeonGridCell[] dungeonGridCells, float floatVal, long longVal3, DungeonRoomNameUtil dungeonRoomNameUtil) {
        boolean flag = false;
        Object offset = DungeonMapHudRenderer.resolveOffset(longVal, longVal2, floatVal, longVal3);
        if (offset == null) {
            return null;
        } else {
            long val = ComposeUnits.offsetUnbox(((Offset) offset));
            int idx = 0;
            for (int i = dungeonGridCells.length; idx < i; idx++) {
                DungeonGridCell dungeonGridCell = dungeonGridCells[idx];
                if (dungeonGridCell instanceof DungeonDoor && ComposeUnits.rectContains(DungeonMapHudRenderer.resolveRect(idx % 11, idx / 11), val)) {
                    return dungeonGridCell;
                }
            }
            Iterable iterable = CollectionsKt.asReversed(list);
            Iterator it = iterable.iterator();
            offset = null;
            while (it.hasNext()) {
                Object obj;
                label66: {
                    obj = it.next();
                    RoomOverlay roomOverlay = (RoomOverlay) obj;
                    DungeonRoomNameUtil uniqueRoom = roomOverlay.getUniqueRoom();
                    if (uniqueRoom != null && uniqueRoom != dungeonRoomNameUtil && !StringsKt.startsWith(roomOverlay.getName(), "Unknown", true)) {
                        Iterable iterable2 = DungeonMapHudRenderer.resolveItems(roomOverlay);
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it2 = iterable2.iterator();
                            matched = false;
                            while (it2.hasNext()) {
                                Object item = it2.next();
                                DungeonMapHudRenderer.RoomShape roomShape = (DungeonMapHudRenderer.RoomShape) item;
                                if (ComposeUnits.rectContains(roomShape.getBounds(), val)) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            flag = true;
                            break label66;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    offset = obj;
                    break;
                }
            }
            Object roomOverlay2 = (offset);
            if (roomOverlay2 != null) {
                DungeonRoomNameUtil uniqueRoom2 = ((RoomOverlay) roomOverlay2).getUniqueRoom();
                if (uniqueRoom2 != null) {
                    return uniqueRoom2.getRoom();
                }
            }
            return (DungeonGridCell) null;
        }
    }

    static String resolveText(long longVal, long longVal2, Collection collection) {
        Object offset = DungeonMapHudRenderer.resolveOffset(longVal, longVal2, DungeonMapHudRenderer.resolveFactor(), DungeonMapHudRenderer.resolveTimestampExtra(false));
        if (offset == null) {
            return null;
        } else {
            long val = ComposeUnits.offsetUnbox(((Offset) offset));
            float amount = Math.max(7.0F, DungeonMapHudFeature.INSTANCE.getPlayerSize().floatValue() * 1.25F / 2.0F + 2.0F);
            Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
            Collection list = new ArrayList();
            for (Object item : values) {
                DungeonPlayer dungeonPlayer = (DungeonPlayer) item;
                if (collection.contains(dungeonPlayer.getText()) && !dungeonPlayer.isFallbackEnabled() && dungeonPlayer.isEnabled()) {
                    list.add(item);
                }
            }
            values = (List) list;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
            for (Object item2 : values) {
                DungeonPlayer dungeonPlayer2 = (DungeonPlayer) item2;
                DungeonPlayer.MapPosition mapPosition = DungeonMapHudRenderer.resolveEntry(dungeonPlayer2);
                String text = dungeonPlayer2.getText();
                float x = mapPosition.getX();
                float z = mapPosition.getZ();
                long val2 = (long) Float.floatToRawIntBits(x);
                long val3 = (long) Float.floatToRawIntBits(z);
                list.add(TuplesKt.to(text, ComposeTextUnitReflectBridge.Offset_getDistance_impl(ComposeUnits.offsetMinus(ComposeUnits.offset(val2 << 32 | val3 & 4294967295L), val))));
            }
            values = (List) list;
            list = new ArrayList();
            for (Object item3 : values) {
                Pair pair = (Pair) item3;
                if (((Number) pair.getSecond()).floatValue() <= amount) {
                    list.add(item3);
                }
            }
            values = (List) list;
            Iterator it = values.iterator();
            if (!it.hasNext()) {
                offset = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    offset = obj;
                } else {
                    Pair pair2 = (Pair) obj;
                    float amount2 = ((Number) pair2.getSecond()).floatValue();
                    do {
                        Object item4 = it.next();
                        Pair pair3 = (Pair) item4;
                        float amount3 = ((Number) pair3.getSecond()).floatValue();
                        if (Float.compare(amount2, amount3) > 0) {
                            obj = item4;
                            amount2 = amount3;
                        }
                    } while (it.hasNext());
                    offset = obj;
                }
            }
            Object pair4 = (offset);
            return pair4 != null ? (String) ((Pair) pair4).getFirst() : null;
        }
    }
}
