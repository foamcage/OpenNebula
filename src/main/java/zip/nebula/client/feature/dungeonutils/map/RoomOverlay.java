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

public final class RoomOverlay {
      public final int arrayX;
      public final int arrayY;
      public final String name;
      public final DungeonRoomCategory type;
      public final int secrets;
      public final DungeonRoomCheckmark state;
      public final DungeonRoomNameUtil uniqueRoom;
      public final List tilePositions;

      public RoomOverlay(int arrayX2, int arrayY2, String name2, DungeonRoomCategory type2, int secrets2, DungeonRoomCheckmark state2, DungeonRoomNameUtil uniqueRoom2, List tilePositions2) {
         this.arrayX = arrayX2;
         this.arrayY = arrayY2;
         this.name = name2;
         this.type = type2;
         this.secrets = secrets2;
         this.state = state2;
         this.uniqueRoom = uniqueRoom2;
         this.tilePositions = tilePositions2;
      }

      public RoomOverlay(
         int idx, int index, String str, DungeonRoomCategory dungeonRoomCategory, int offset, DungeonRoomCheckmark dungeonRoomCheckmark, DungeonRoomNameUtil dungeonRoomNameUtil, List list, int step, DefaultConstructorMarker defaultMarker
      ) {
         if ((step & 64) != 0) {
            dungeonRoomNameUtil = null;
         }

         if ((step & 128) != 0) {
            list = CollectionsKt.emptyList();
         }

         this(idx, index, str, dungeonRoomCategory, offset, dungeonRoomCheckmark, dungeonRoomNameUtil, list);
      }

      public final int getArrayX() {
         return this.arrayX;
      }

      public final int getArrayY() {
         return this.arrayY;
      }

      public final String getName() {
         return this.name;
      }

      public final DungeonRoomCategory getType() {
         return this.type;
      }

      public final int getSecrets() {
         return this.secrets;
      }

      public final DungeonRoomCheckmark getState() {
         return this.state;
      }

      public final DungeonRoomNameUtil getUniqueRoom() {
         return this.uniqueRoom;
      }

      public final List getTilePositions() {
         return this.tilePositions;
      }

      @Override
      public String toString() {
         List tilePositions2 = this.tilePositions;
         DungeonRoomNameUtil uniqueRoom2 = this.uniqueRoom;
         DungeonRoomCheckmark state2 = this.state;
         int secrets2 = this.secrets;
         DungeonRoomCategory type2 = this.type;
         String name2 = this.name;
         int arrayY2 = this.arrayY;
         int arrayX2 = this.arrayX;
         return "RoomOverlay(arrayX="
            + arrayX2
            + ", arrayY="
            + arrayY2
            + ", name="
            + name2
            + ", type="
            + type2
            + ", secrets="
            + secrets2
            + ", state="
            + state2
            + ", uniqueRoom="
            + uniqueRoom2
            + ", tilePositions="
            + tilePositions2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.arrayX);
         idx = idx * 31 + Integer.hashCode(this.arrayY);
         idx = idx * 31 + this.name.hashCode();
         idx = idx * 31 + this.type.hashCode();
         idx = idx * 31 + Integer.hashCode(this.secrets);
         idx = idx * 31 + this.state.hashCode();
         idx = idx * 31 + (this.uniqueRoom == null ? 0 : this.uniqueRoom.hashCode());
         return idx * 31 + this.tilePositions.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RoomOverlay)) {
            return false;
         } else {
            RoomOverlay roomOverlay = (RoomOverlay)other;
            if (this.arrayX != roomOverlay.arrayX) {
               return false;
            } else if (this.arrayY != roomOverlay.arrayY) {
               return false;
            } else if (!Objects.equals(this.name, roomOverlay.name)) {
               return false;
            } else if (this.type != roomOverlay.type) {
               return false;
            } else if (this.secrets != roomOverlay.secrets) {
               return false;
            } else if (this.state != roomOverlay.state) {
               return false;
            } else {
               return (Objects.equals(this.uniqueRoom, roomOverlay.uniqueRoom)) && (Objects.equals(this.tilePositions, roomOverlay.tilePositions));
            }
         }
      }
   
      public RoomOverlay(int idx, int index, String str, DungeonRoomCategory dungeonRoomCategory, int offset, DungeonRoomCheckmark dungeonRoomCheckmark) {
         this(idx, index, str, dungeonRoomCategory, offset, dungeonRoomCheckmark, (DungeonRoomNameUtil) null, (java.util.List) null, 192, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
