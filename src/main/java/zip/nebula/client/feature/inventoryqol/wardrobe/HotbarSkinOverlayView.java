package zip.nebula.client.feature.inventoryqol.wardrobe;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
public final class HotbarSkinOverlayView {

    public static final HotbarSkinOverlayView INSTANCE = new HotbarSkinOverlayView();

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, TextUnitKt.getSp(5), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(6), null, null, null, 0, 0, null, 16646141, null);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final Function2 function = HotbarSkinOverlayView.HotbarOverlayComposables.INSTANCE.getFunctionPrimary();

    private HotbarLayout getUiState() {
        androidx.compose.runtime.State state = uiState;
        return (HotbarLayout) state.getValue();
    }

    private void setUiState(HotbarLayout hotbarLayout) {
        MutableState state = uiState;
        state.setValue(hotbarLayout);
    }

    private int getCountState() {
        IntState intState = countState;
        return intState.getIntValue();
    }

    private void setCountState(int idx) {
        MutableIntState intState = countState;
        intState.setIntValue(idx);
    }

    public final void applyGuiGraphicsExtractor(GuiGraphicsExtractor graphics, HotbarLayout hotbarLayout, int idx) {
        if (!Objects.equals(this.getUiState(), hotbarLayout)) {
            this.setUiState(hotbarLayout);
        }
        this.setCountState(idx);
        Snapshot.Companion.sendApplyNotifications();
        int index = graphics.guiWidth() / 2;
        int index2 = graphics.guiHeight() - 22;
        ComposeGuiBridge.valueWithDefaults(graphics, INSTANCE, (float) (index - 119 - 2), (float) (index2 - 2), 242.0F, (float) (graphics.guiHeight() - index2 + 2), ComposeGuiBridge.resolveDensityPrimary(), false, function, 64, null);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(HotbarLayout hotbarLayout, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(61399019);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(hotbarLayout) : composer2.changedInstance(hotbarLayout)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), hotbarLayout.getOpacity());
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), ComposeGraphics.colorAlpha(ThemeColors.INSTANCE.divider(composer2, 6)) * hotbarLayout.getOpacity());
            byte sizeDp = 31;
            Companion Companion = Modifier.Companion;
            Modifier modifier;
            if (hotbarLayout.isBlur()) {
                modifier = Modifier.Companion;
                byte sizeDp2 = 4;
                modifier = BlurContainers.backdropBlur(modifier, ComposeUnits.dp((float) sizeDp2), 20.0F);
            } else {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = ComposeGraphics.background(Companion.then(modifier), color, CORNER_SHAPE);
            double value = 0.5;
            byte sizeDp3 = 0;
            Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) value + 0.0F), color2, CORNER_SHAPE);
            Modifier Companion2 = Modifier.Companion;
            int index2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            byte sizeDp4 = 2;
            index2 = 0;
            Modifier modifier4 = ComposeLayout.offsetDp(Companion2, dpSize, ComposeUnits.dp((float) sizeDp4));
            short mask = 180;
            index2 = 0;
            float dpSize2 = ComposeUnits.dp((float) mask);
            byte sizeDp5 = 20;
            index2 = 0;
            Modifier modifier5 = ComposeLayout.sizeWH(modifier4, dpSize2, ComposeUnits.dp((float) sizeDp5)).then(modifier3);
            byte sizeDp6 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            sizeDp3 = 0;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, ((sizeDp3) != 0));
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(1220193382);
            Iterator it = hotbarLayout.getTints().iterator();
            int index3 = 0;
            while (it.hasNext()) {
                int index4 = index3++;
                int index5 = ((Number) it.next()).intValue();
                if (index5 != 0) {
                    composer4.startReplaceGroup(1220195848);
                    INSTANCE.renderSectionAlt(index5, index4 * 20, composer4, 384);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(-828612271);
                    composer4.endReplaceGroup();
                }
            }
            composer4.endReplaceGroup();
            INSTANCE.renderSection(idx, composer4, 48 | 14 & index >> 3);
            composer4.startReplaceGroup(1220198515);
            it = hotbarLayout.getKeys().iterator();
            index3 = 0;
            while (it.hasNext()) {
                int index6 = index3++;
                String str = (String) it.next();
                INSTANCE.renderSectionExtra(str, index6 * 20, composer4, 384);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
            HotbarLayout.Direction offhand = hotbarLayout.getOffhand();
            if (offhand == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.composeContent(this, hotbarLayout, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            HotbarLayout.Direction direction = offhand;
            index2 = direction == HotbarLayout.Direction.LEFT ? 2 : 220;
            Modifier Companion3 = Modifier.Companion;
            float dpSize3 = ComposeUnits.dp((float) index2);
            sizeDp3 = 2;
            Modifier modifier7 = ComposeLayout.offsetDp(Companion3, dpSize3, ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 20;
            Modifier modifier8 = ComposeLayout.size(modifier7, ComposeUnits.dp((float) sizeDp3)).then(modifier3);
            byte sizeDp7 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier8);
            if (hotbarLayout.getOffhandTint() != 0) {
                composer2.startReplaceGroup(580529379);
                INSTANCE.renderSectionAlt(hotbarLayout.getOffhandTint(), 0, composer2, 432);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(816567514);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.composeContentPrimary(this, hotbarLayout, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSectionAlt(int idx, int offset, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1302866286);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(offset) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            int index2 = offset + 1;
            float dpSize = ComposeUnits.dp((float) index2);
            byte sizeDp = 1;
            Companion = ComposeLayout.offsetDp(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp = 18;
            BoxKt.Box(ComposeGraphics.background(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), CustomInventoryFeature.INSTANCE.resolveTimestampForCount(idx), CustomInventoryFeature.INSTANCE.getShape()), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.composeContentAlt(this, idx, offset, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-786192448);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(this) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState((float) (idx * 20), ComposeInteraction.tween(100, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            Modifier Companion = Modifier.Companion;
            float amount = resolveRatioForSnakeMessage(state);
            float dpSize = ComposeUnits.dp(amount + 0.0F);
            byte sizeDp = 0;
            Companion = ComposeLayout.offsetDp(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 20;
            Companion = ComposeGraphics.background(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp2)), ComposeGraphics.colorWithAlpha(color, 0.18F), CORNER_SHAPE);
            byte sizeDp3 = 1;
            BoxKt.Box(ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp3), ComposeGraphics.colorWithAlpha(color, 0.85F), CORNER_SHAPE), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.composeContent(this, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSectionExtra(String str, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-1009430298);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier Companion = Modifier.Companion;
            int index2 = idx + 1;
            float dpSize = ComposeUnits.dp((float) index2);
            byte sizeDp = 1;
            Companion = ComposeLayout.offsetDp(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp = 16;
            Modifier modifier = ComposeLayout.widthIn(Companion, 0.0F, ComposeUnits.dp((float) sizeDp), 1);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.75F);
            TextStyle textStyle2 = textStyle;
            int index3 = ComposeGraphics.textOverflowClip();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier, color, null, 0L, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, textStyle2, composer2, 14 & index, 28032, 102392);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.composeContentExtra(this, str, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final float resolveRatioForSnakeMessage(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit composeContent(HotbarSkinOverlayView hotbarSkinOverlayView, HotbarLayout hotbarLayout, int idx, int index, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSection(hotbarLayout, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(HotbarSkinOverlayView hotbarSkinOverlayView, HotbarLayout hotbarLayout, int idx, int index, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSection(hotbarLayout, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(HotbarSkinOverlayView hotbarSkinOverlayView, int idx, int index, int offset, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSectionAlt(idx, index, composer, RecomposeScopeImplKt.updateChangedFlags(offset | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(HotbarSkinOverlayView hotbarSkinOverlayView, int idx, int index, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSection(idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(HotbarSkinOverlayView hotbarSkinOverlayView, String str, int idx, int index, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSectionExtra(str, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final HotbarLayout computeHotbarLayout(HotbarSkinOverlayView hotbarSkinOverlayView) {
        return hotbarSkinOverlayView.getUiState();
    }

    public static final void processHotbarSkinOverlayView(HotbarSkinOverlayView hotbarSkinOverlayView, HotbarLayout hotbarLayout, int idx, Composer composer, int changed) {
        hotbarSkinOverlayView.renderSection(hotbarLayout, idx, composer, changed);
    }

    public static final int computeCount(HotbarSkinOverlayView hotbarSkinOverlayView) {
        return hotbarSkinOverlayView.getCountState();
    }

    static {
        byte byteVal = 4;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

   public final static class HotbarOverlayComposables {
      public static final HotbarSkinOverlayView.HotbarOverlayComposables INSTANCE = new HotbarSkinOverlayView.HotbarOverlayComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(2094278812, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.HotbarOverlayComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(-489502696, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HotbarSkinOverlayView.HotbarOverlayComposables.composeContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getFunctionPrimary() {
         return functionPrimary;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HotbarLayout hotbarLayout = HotbarSkinOverlayView.computeHotbarLayout(HotbarSkinOverlayView.INSTANCE);
            if (hotbarLayout == null) {
               composer.startReplaceGroup(1965157385);
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(1965157386);
               HotbarSkinOverlayView.processHotbarSkinOverlayView(HotbarSkinOverlayView.INSTANCE, hotbarLayout, HotbarSkinOverlayView.computeCount(HotbarSkinOverlayView.INSTANCE), composer, 384);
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
      public static final Unit composeContentPrimary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, function, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
