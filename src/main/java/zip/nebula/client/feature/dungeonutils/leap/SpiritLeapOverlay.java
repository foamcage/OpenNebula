package zip.nebula.client.feature.dungeonutils.leap;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Density;
import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.ChestMenu;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapHudRenderer;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class SpiritLeapOverlay {

    public static final SpiritLeapOverlay INSTANCE = new SpiritLeapOverlay();

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(null);

    public static Rect rect;

    public static ChestMenu chestMenu;

    private SpiritLeapOverlay.MapLeapView resolveSecondaryUi() {
        androidx.compose.runtime.State state = secondaryUiState;
        return (SpiritLeapOverlay.MapLeapView) state.getValue();
    }

    public final void updateChestMenu(List list, int idx, int index) {
        chestMenu = SpiritLeapFeature.INSTANCE.getSecondaryActive();
        this.updateUiState(null);
        this.updateSecondaryUi(new SpiritLeapOverlay.MapLeapView(this.resolveRect((double) idx, (double) index, list), SpiritLeapFeature.INSTANCE.getEntry()));
    }

    public static final SpiritLeapOverlay.MapLeapView resolveEntry(SpiritLeapOverlay spiritLeapOverlay) {
        return spiritLeapOverlay.resolveSecondaryUi();
    }

    public final String resolveRect(double doubleVal, double doubleVal2, Collection collection) {
        if (rect != null) {
            Rect rect2 = rect;
            int idx = 0;
            Rect rect3 = INSTANCE.resolveSecondaryUi() != null ? rect2 : null;
            if (rect3 != null) {
                Rect rect4 = rect3;
                float guiScale = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale();
                float amount = (float) doubleVal * guiScale - rect4.getLeft();
                float amount2 = (float) doubleVal2 * guiScale - rect4.getTop();
                long val = (long) Float.floatToRawIntBits(amount);
                long val2 = (long) Float.floatToRawIntBits(amount2);
                long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
                idx = 0;
                int index = MathKt.roundToInt(rect4.getRight() - rect4.getLeft());
                idx = MathKt.roundToInt(rect4.getBottom() - rect4.getTop());
                return DungeonMapHudRenderer.resolveText(val3, ComposeUnits.intSize((long) index << 32 | (long) idx & 4294967295L), collection);
            }
        }
        return null;
    }

    public final void updateChestMenuSecondary(List list, int idx, int offset) {
        Object obj = null;
        chestMenu = SpiritLeapFeature.INSTANCE.getSecondaryActive();
        this.updateSecondaryUi(null);
        float amount = RangesKt.coerceAtLeast(Math.min(SpiritLeapMenuFeature.INSTANCE.getScale().floatValue(), Math.min((float) MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth() / 432.0F, (float) MinecraftAccessor.getInstance().getWindow().getGuiScaledHeight() / 232.0F)), 0.1F);
        Iterable iterable = list;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        int index = 0;
        for (Object item : iterable) {
            int index2 = index++;
            if (index2 < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            LeapPlayer leapPlayer = (LeapPlayer) item;
            SpiritLeapCard spiritLeapCard;
            if (leapPlayer == null) {
                spiritLeapCard = null;
            } else {
                LeapPlayer leapPlayer2 = leapPlayer;
                Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
                Iterator it = values.iterator();
                obj = null;
                while (it.hasNext()) {
                        Object item2 = it.next();
                        DungeonPlayer dungeonPlayer = (DungeonPlayer) item2;
                        if (!Objects.equals(dungeonPlayer.getText(), leapPlayer2.getName())) {
                            continue;
                        }
                        obj = item2;
                        break;
                    }
                DungeonPlayer dungeonPlayer2;
                int index3;
                String str;
                String text;
                label53: {
                    dungeonPlayer2 = (DungeonPlayer) obj;
                    str = leapPlayer2.getName();
                    text = leapPlayer2.getClassName();
                    if (dungeonPlayer2 != null) {
                        DungeonPlayer.ArcherKind entry = dungeonPlayer2.getEntry();
                        if (entry != null) {
                            Color color = entry.getColor();
                            if (color != null) {
                                index3 = color.getRGB();
                                break label53;
                            }
                        }
                    }
                    index3 = -1;
                }
                spiritLeapCard = new SpiritLeapCard(str, text, index3, dungeonPlayer2 != null ? dungeonPlayer2.getSkin() : null, leapPlayer2.isDead(), SpiritLeapFeature.INSTANCE.resolveCount(leapPlayer2.getName()) != null, SpiritLeapMenuFeature.INSTANCE.getShowDoorOpener() && StringsKt.equals(leapPlayer2.getName(), AutoLeapFeature.INSTANCE.getText(), true), SpiritLeapMenuFeature.INSTANCE.resolveText(index2, leapPlayer2));
            }
            list2.add(spiritLeapCard);
        }
        List list3 = (List) list2;
        int index4 = SpiritLeapMenuFeature.INSTANCE.resolveCount((double) idx, (double) offset);
        String entry2 = SpiritLeapFeature.INSTANCE.getEntry();
        int index5 = index4;
        List list4 = list3;
        this.updateUiState(new SpiritLeapView(list4, index5, entry2, amount));
    }

    public static final void renderPanel(SpiritLeapOverlay spiritLeapOverlay, SpiritLeapOverlay.MapLeapView mapLeapView, Composer composer, int idx) {
        spiritLeapOverlay.renderPanel(mapLeapView, composer, idx);
    }

    public final void updateChestMenu() {
        this.updateUiState(null);
        this.updateSecondaryUi(null);
        chestMenu = null;
    }

    public static final SpiritLeapView resolveSpiritLeap(SpiritLeapOverlay spiritLeapOverlay) {
        return spiritLeapOverlay.resolveUiState();
    }

    public final boolean isOverlayReady() {
        return (this.resolveUiState() != null || this.resolveSecondaryUi() != null) && SpiritLeapMenuFeature.INSTANCE.isMenuReady() && SpiritLeapFeature.INSTANCE.getSecondaryActive() == chestMenu;
    }

    private SpiritLeapView resolveUiState() {
        androidx.compose.runtime.State state = uiState;
        return (SpiritLeapView) state.getValue();
    }

    public static final Unit renderPanel(SpiritLeapOverlay spiritLeapOverlay, SpiritLeapOverlay.MapLeapView mapLeapView, int idx, Composer composer, int changed) {
        spiritLeapOverlay.renderPanel(mapLeapView, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private void updateUiState(SpiritLeapView spiritLeapView) {
        MutableState state = uiState;
        state.setValue(spiritLeapView);
    }

    private void updateSecondaryUi(SpiritLeapOverlay.MapLeapView mapLeapView) {
        MutableState state = secondaryUiState;
        state.setValue(mapLeapView);
    }

    public final void setGuiGraphics(GuiGraphicsExtractor graphics) {
        if (this.isOverlayReady()) {
            Window window = MinecraftAccessor.getInstance().getWindow();
            float guiScale = (float) window.getGuiScale();
            float amount;
            if (this.resolveSecondaryUi() != null) {
                amount = 1.0F;
            } else {
                SpiritLeapView spiritLeapView = this.resolveUiState();
                amount = spiritLeapView != null ? spiritLeapView.getScale() : 1.0F;
            }
            Density density = ComposeTextUnitReflectBridge.DensityKt_Density$default(guiScale * amount, 0.0F, 2, null);
            ComposeGuiBridge.valueWithDefaults(graphics, INSTANCE, 0.0F, 0.0F, (float) window.getGuiScaledWidth(), (float) window.getGuiScaledHeight(), density, false, SpiritLeapOverlay.OverlayContentHolder.INSTANCE.getSecondaryComposableContent(), 64, null);
        }
    }

    public static final Unit resolveRect(Rect rect2) {
        rect = rect2;
        return Unit.INSTANCE;
    }

    private void renderPanel(SpiritLeapOverlay.MapLeapView mapLeapView, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(202874743);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(mapLeapView) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.45F), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 48;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            int index2 = 112 & sizeDp << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            float amount = (float) 128 * SpiritLeapMenuFeature.INSTANCE.getMapLeapScale().floatValue();
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp(amount + 0.0F);
            Modifier modifier3 = ComposeLayout.width(Modifier.Companion, dpSize);
            sizeDp2 = 24;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            modifier3 = ComposeLayout.height(modifier3, ComposeUnits.dp(dpSize + dpSize2 + 0.0F));
            String hovered = mapLeapView.getHovered();
            String pending = mapLeapView.getPending();
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (rect -> SpiritLeapOverlay.resolveRect((androidx.compose.ui.geometry.Rect) rect)));
            DungeonMapHudRenderer.renderPanel(modifier3, hovered, pending, (Function1) remembered, composer2, 3072, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SpiritLeapOverlay.renderPanel(this, mapLeapView, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final class MapLeapView {

        public final String hovered;

        public final String pending;

        public final String getHovered() {
            return this.hovered;
        }

        public final String getPending() {
            return this.pending;
        }

        public MapLeapView(String hovered2, String pending2) {
            this.hovered = hovered2;
            this.pending = pending2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SpiritLeapOverlay.MapLeapView)) {
                return false;
            } else {
                SpiritLeapOverlay.MapLeapView mapLeapView = (SpiritLeapOverlay.MapLeapView) other;
                return (Objects.equals(this.hovered, mapLeapView.hovered)) && (Objects.equals(this.pending, mapLeapView.pending));
            }
        }

        @Override
        public String toString() {
            return "MapLeapView(hovered=" + this.hovered + ", pending=" + this.pending + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.hovered == null ? 0 : this.hovered.hashCode();
            return idx * 31 + (this.pending == null ? 0 : this.pending.hashCode());
        }
    }

   public final static class OverlayContentHolder {
      public static final SpiritLeapOverlay.OverlayContentHolder INSTANCE = new SpiritLeapOverlay.OverlayContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1941968087, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SpiritLeapOverlay.OverlayContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 secondaryComposableContent = ComposableLambdaKt.composableLambdaInstance(-1210734629, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SpiritLeapOverlay.OverlayContentHolder.renderContentSecondary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getSecondaryComposableContent() {
         return secondaryComposableContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SpiritLeapOverlay.MapLeapView mapLeapView = SpiritLeapOverlay.resolveEntry(SpiritLeapOverlay.INSTANCE);
            Unit unit;
            if (mapLeapView == null) {
               composer.startReplaceGroup(-38169774);
               composer.endReplaceGroup();
               unit = null;
            } else {
               composer.startReplaceGroup(-38169773);
               SpiritLeapOverlay.renderPanel(SpiritLeapOverlay.INSTANCE, mapLeapView, composer, 48);
               composer.endReplaceGroup();
               unit = Unit.INSTANCE;
            }

            Unit unit2 = unit;
            if (unit2 == null) {
               composer.startReplaceGroup(-38135952);
               SpiritLeapView spiritLeapView = SpiritLeapOverlay.resolveSpiritLeap(SpiritLeapOverlay.INSTANCE);
               if (spiritLeapView == null) {
                  composer.startReplaceGroup(-38135953);
                  composer.endReplaceGroup();
                  unit = null;
               } else {
                  composer.startReplaceGroup(-38135952);
                  SpiritLeapCardGrid.renderPanel(spiritLeapView, composer, SpiritLeapView.COMPOSE_STABILITY);
                  composer.endReplaceGroup();
               }

               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-2079441507);
               composer.endReplaceGroup();
            }
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContentSecondary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, composableContent, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
