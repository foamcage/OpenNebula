package zip.nebula.client.feature.inventoryqol.pets;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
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
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
public final class PetsOverlayView {

    public static final long TINT_COLOR = ColorKt.Color(4283826005L);

    public static final long TINT_COLOR_PRIMARY = ColorKt.Color(4294923605L);

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final RoundedCornerShape CORNER_SHAPE_SECONDARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStylePrimary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStyleSecondary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(6), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(8), null, null, null, 0, 0, null, 16646141, null);

    public static final Regex CURRENT_MAX_PATTERN = new Regex("^Current Max Pets: (\\d+)");

    public static final Regex RULES_USED_PATTERN = new Regex("^Rules used: (\\d+/\\d+)");

    public static final Function2 function = (graphics, stack) -> PetsOverlayView.onGuiGraphicsExtractor((GuiGraphicsExtractor) graphics, (ItemStack) stack);

    public static final Map lookupMap;

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    static final void renderSection(Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-501606742);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(block) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            CompositionLocalKt.CompositionLocalProvider(CompositionLocalsKt.getLocalDensity().provides(DensityKt.Density(density.getDensity() * 0.5F, density.getFontScale())), block, composer2, ProvidedValue.$stable | 112 & index << 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1973665009);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (PetsFeature.INSTANCE.isUiStatePending()) {
                composer2.startReplaceGroup(648063355);
                renderSectionExtra(composer2, 0);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(648086419);
            composer2.endReplaceGroup();
            List items = PetsFeature.INSTANCE.getUiState().getItems();
            Iterable iterable = items;
            Collection list = new ArrayList();
            int index = 0;
            for (Object item : iterable) {
                SkyBlockPet skyBlockPet = (SkyBlockPet) item;
                if (matchesContext(skyBlockPet, PetsFeature.INSTANCE.getUiStateFallback())) {
                    list.add(item);
                }
            }
            List list2 = transformItems((List) list, PetsFeature.INSTANCE.getUiStatePrimary().getSort());
            long containerSize = PetsFeature.INSTANCE.getContainerSize();
            short mask = 208;
            index = (int) (containerSize >> 32) - 190 - 8;
            int index2 = Math.min(mask, index);
            int index3 = (list2.size() + 9 - 1) / 9;
            byte sizeDp = 46;
            int index4 = RangesKt.coerceIn(((int) (containerSize & 4294967295L) - sizeDp) / 22, 1, Math.max(1, index3));
            Vertical top = Alignment.Companion.getTop();
            short mask2 = 384;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp2 = 95;
            SpacerKt.Spacer(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            PetsFeature.INSTANCE.renderFocusableRegion("pets", ComposableLambdaKt.rememberComposableLambda(1949258462, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(index2, PetsFeature.INSTANCE, items, list2, index4, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 438);
            Companion2 = Modifier.Companion;
            sizeDp2 = 3;
            SpacerKt.Spacer(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            PetsFeature.INSTANCE.renderFocusableRegion("share", PetsOverlayView.PetsOverlayComposables.INSTANCE.getFunction(), composer2, 438);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    static final Modifier transformModifier(Modifier modifier, Composer composer, int idx) {
        byte sizeDp = 6;
        Modifier modifier2 = InventoryPanelModifiers.inventoryPanelBackground(modifier, ComposeUnits.dp((float) sizeDp), composer, 48 | 14 & idx);
        double value = 0.5;
        return ComposeGraphics.border(modifier2, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer, 6), CORNER_SHAPE);
    }

    static final List transformItems(List list, PetSortMode petSortMode) {
        Comparator byLevelComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SkyBlockPet cmpSkyBlockPet = (SkyBlockPet)_cmpB1;
         Comparable cmpComparable = cmpSkyBlockPet.getRarity() == ItemRarity.UNKNOWN ? -1 : cmpSkyBlockPet.getRarity().ordinal();
         cmpSkyBlockPet = (SkyBlockPet)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpSkyBlockPet.getRarity() == ItemRarity.UNKNOWN ? -1 : cmpSkyBlockPet.getRarity().ordinal());
      });
        byLevelComparator = new PetsOverlayView.EntryComparatorSecondary(byLevelComparator);
        Comparator entryComparator = new PetsOverlayView.EntryComparator(byLevelComparator);
        List list2 = switch(petSortMode) {
            case RARITY ->
                CollectionsKt.sortedWith(list, entryComparator);
            case LEVEL ->
                CollectionsKt.sortedWith(list, ComparisonsKt.then(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         SkyBlockPet cmpSkyBlockPet2 = (SkyBlockPet)_cmpB2;
         Comparable cmpLevel = cmpSkyBlockPet2.getLevel();
         cmpSkyBlockPet2 = (SkyBlockPet)_cmpA2;
         Comparable cmpComparable3 = cmpLevel;
         return ComparisonsKt.compareValues(cmpComparable3, cmpSkyBlockPet2.getLevel());
      }), entryComparator));
            case NAME ->
                {
                    Iterable iterable = list;
                    Comparator bySkillComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         SkyBlockPet cmpSkyBlockPet3 = (SkyBlockPet)_cmpA3;
         Comparable cmpName = cmpSkyBlockPet3.getName();
         cmpSkyBlockPet3 = (SkyBlockPet)_cmpB3;
         Comparable cmpComparable4 = cmpName;
         return ComparisonsKt.compareValues(cmpComparable4, cmpSkyBlockPet3.getName());
      });
                    yield CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
            int cmpIdx = (bySkillComparator).compare(_cmpA4, _cmpB4);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                SkyBlockPet cmpSkyBlockPet4 = (SkyBlockPet) _cmpB4;
                Comparable cmpLevel2 = cmpSkyBlockPet4.getLevel();
                cmpSkyBlockPet4 = (SkyBlockPet) _cmpA4;
                Comparable cmpComparable5 = cmpLevel2;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable5, cmpSkyBlockPet4.getLevel());
            }
            return cmpIdx2;
        }));
                }
            case SKILL ->
                CollectionsKt.sortedWith(list, ComparisonsKt.then(((java.util.Comparator) (_cmpA5, _cmpB5) -> {
         SkyBlockPet cmpSkyBlockPet5 = (SkyBlockPet)_cmpA5;
         Comparable cmpCategory = cmpSkyBlockPet5.getCategory();
         cmpSkyBlockPet5 = (SkyBlockPet)_cmpB5;
         Comparable cmpComparable6 = cmpCategory;
         return ComparisonsKt.compareValues(cmpComparable6, cmpSkyBlockPet5.getCategory());
      }), entryComparator));
            default ->
                throw new NoWhenBranchMatchedException();
        };
        Iterable iterable2 = list2;
        return CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA6, _cmpB6) -> {
         SkyBlockPet cmpSkyBlockPet6 = (SkyBlockPet)_cmpB6;
         Comparable cmpIsFavorite = cmpSkyBlockPet6.isFavorite();
         cmpSkyBlockPet6 = (SkyBlockPet)_cmpA6;
         Comparable cmpComparable7 = cmpIsFavorite;
         return ComparisonsKt.compareValues(cmpComparable7, cmpSkyBlockPet6.isFavorite());
      }));
    }

    static final boolean matchesContext(SkyBlockPet skyBlockPet, String str) {
        String text = StringsKt.trim(str).toString();
        return (text.length() == 0) || (StringsKt.contains(skyBlockPet.getName(), text, true) || StringsKt.contains(skyBlockPet.getCategory(), text, true) || StringsKt.contains(KotlinStdlib.replaceChar(skyBlockPet.getTier(), '_', ' ', false, 4), text, true) || StringsKt.contains(skyBlockPet.getHeldItem(), text, true));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(int idx, Composer composer2, int changed) {
        PetsOverlayViewSections.renderSectionAlt(idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1896224273);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> new FocusRequester());
            FocusRequester focusRequester2 = (FocusRequester) remembered;
            remembered = PetsFeature.INSTANCE.getCountState();
            Object remembered2 = ComposeStateUtils.remember(composer2, () -> new PetsOverlayView.PetsFeatureTask(PetsFeature.INSTANCE, focusRequester2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            renderSection(ComposableLambdaKt.rememberComposableLambda(1155276376, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentItem(PetsFeature.INSTANCE, focusRequester2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final long resolveTimestampForContext(SkyBlockPet skyBlockPet) {
        Integer nameColor = skyBlockPet.getNameColor();
        long val;
        if (nameColor != null) {
            int idx = nameColor.intValue();
            val = ColorKt.Color(0xFF000000 | idx);
        } else {
            val = ComposeGraphics.colorWhite();
        }
        return val;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1794193056);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Integer uiStateActive = PetsFeature.INSTANCE.getUiStateActive();
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 92;
            Companion = transformModifier(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp)), composer2, 6);
            sizeDp = 5;
            Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 16;
            Modifier modifier3 = ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            String str = uiStateActive != null ? "Pick a pet" : "Exp Share";
            long val;
            if (uiStateActive != null) {
                composer2.startReplaceGroup(-1786099085);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-1786098095);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            TextStyle textStyle2 = textStyle;
            int index = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, 0L, null, null, null, 0L, null, null, 0L, index, false, 1, 0, null, textStyle2, composer2, 0, 12607872, 110586);
            composer2.endNode();
            Companion = Modifier.Companion;
            sizeDp3 = 3;
            SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            List uiStateFallback = PetsFeature.INSTANCE.getUiState().getUiStateFallback();
            composer2.startReplaceGroup(1657950703);
            for (int i = 0; i < 3; i++) {
                if (i > 0) {
                    composer4.startReplaceGroup(1657952743);
                    Companion = Modifier.Companion;
                    byte sizeDp4 = 2;
                    SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp4)), composer4, 6);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(-143044648);
                    composer4.endReplaceGroup();
                }
                renderSection(i, uiStateFallback != null ? (PetCacheStatus) CollectionsKt.getOrNull(uiStateFallback, i) : null, composer4, PetCacheStatus.COMPOSE_STABILITY << 3);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentFallback(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(int idx, PetCacheStatus petCacheStatus, Composer composer2, int changed) {
        PetsOverlayViewSections.renderSection(idx, petCacheStatus, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ItemStack stack, long longVal, Composer composer2, int idx, int defaultFlags) {
        PetsOverlayViewSections.renderSection(stack, longVal, composer2, idx, defaultFlags);
    }

    static final Modifier transformModifier(Modifier modifier, int idx, long longVal, long longVal2) {
        return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> PetsOverlayView.onCount(idx, longVal, longVal2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
    }

    static final Modifier transformModifierAlt(Modifier modifier, Object obj, Function1 callback) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, obj, new PetsOverlayView.FunctionHolder(callback));
    }

    static final Modifier transformModifier(Modifier modifier, Function0 action) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, Unit.INSTANCE, new PetsOverlayView.FunctionHolderPrimary(action));
    }

    @Composable
    static final Float resolveFactorForEnabled(boolean flag, Composer composer, int idx) {
        composer.startReplaceGroup(640429382);
        if (!flag) {
            composer.endReplaceGroup();
            return null;
        } else {
            InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer, 0, 1);
            float amount = ((Number) InfiniteTransitionKt.animateFloat(infiniteTransition, 0.25F, 1.0F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(450, 0, null, 6), RepeatMode.Reverse, 0L, 4, null), null, composer, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8).getValue()).floatValue();
            composer.endReplaceGroup();
            return amount;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(List list, int idx, Composer composer2, int changed) {
        PetsOverlayViewSections.renderSectionAlt(list, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(SkyBlockPet skyBlockPet, Composer composer2, int idx) {
        PetsOverlayViewSections.renderSectionExtra(skyBlockPet, composer2, idx);
    }

    static final void processContext(SkyBlockPet skyBlockPet, boolean flag) {
        if (PetsFeature.INSTANCE.isUiStateExtra()) {
            if (!flag) {
                PetsFeature.INSTANCE.applyLabelFallback(skyBlockPet.getUniqueId());
            }
        } else if (PetsFeature.INSTANCE.getUiStateActive() != null) {
            if (!flag) {
                PetsFeature.INSTANCE.applyLabel(skyBlockPet.getUniqueId());
            }
        } else {
            PetsFeature.INSTANCE.applyLabelAlt(skyBlockPet.getUniqueId(), flag);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-749100292);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            String str = !StringsKt.isBlank(PetsFeature.INSTANCE.getUiStateFallback()) ? "No pets match \"" + StringsKt.trim(PetsFeature.INSTANCE.getUiStateFallback()).toString() + "\"." : (!PetsFeature.INSTANCE.getUiState().isReady() ? "Reading your pets..." : "No pets yet.");
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            int index2 = Math.max(2, idx) * 22;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) index2));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 48;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 2, 0, null, textStyle2, composer2, 0, 12607488, 114682);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentPrimary(idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void processCount(int idx, Composer composer2, int changed) {
        PetsOverlayViewSections.processCount(idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str, ItemStack stack, Modifier modifier, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        PetsOverlayViewSections.renderSection(str, stack, modifier, callback, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionFallback(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2123860851);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            SkyBlockPet skyBlockPet = PetsFeature.INSTANCE.getUiState().resolveContextForLabel(PetsFeature.INSTANCE.getUiStateAux());
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 14;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 4;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(1181309213);
            if (skyBlockPet == null) {
                composer2.startReplaceGroup(1181309274);
                long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                TextStyle textStyle2 = textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Pick a pet to give it a key", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1181454385);
                composer2.endReplaceGroup();
                String name = skyBlockPet.getName();
                Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                long val = resolveTimestampForContext(skyBlockPet);
                TextStyle textStyle3 = textStylePrimary;
                int index = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, modifier4, val, null, 0L, null, null, null, 0L, null, null, 0L, index, false, 1, 0, null, textStyle3, composer2, 0, 12607872, 110584);
                boolean flag = Objects.equals(PetsFeature.INSTANCE.getUiStateNext(), skyBlockPet.getUniqueId());
                renderSection(ComposableLambdaKt.rememberComposableLambda(984500664, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentExtra(flag, PetsFeature.INSTANCE, skyBlockPet, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentExtra(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(682050182);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            int index = 4;
            byte sizeDp2 = 0;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) index));
            Modifier modifier3 = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            index = Math.max(2, PetsFeature.INSTANCE.getCountStateSecondary() - 14);
            sizeDp2 = 0;
            modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(modifier3, 0.0F, ComposeUnits.dp((float) index), 1, null), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.92F), null, 2);
            double value = 0.5;
            modifier3 = ComposeGraphics.border(modifier3, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            byte sizeDp3 = 5;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 2;
            sizeDp2 = 0;
            Modifier modifier4 = ComposeLayout.paddingHV(modifier3, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp2 = 3;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp4 = 48;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Hypixel's pet menu", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
            if (PetsFeature.INSTANCE.isInactivePrimary()) {
                composer2.startReplaceGroup(726286401);
                String str = PetsFeature.INSTANCE.getLabel() + " for Nebula's";
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                TextStyle textStyle3 = textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer2, 0, 12607488, 114682);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(726394994);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentAux(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit composeContent(Function2 block, int idx, Composer composer, int changed) {
        renderSection(block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(int idx, PetsFeature petsFeature, List list, List list2, int index, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            Companion = transformModifier(ComposeLayout.width(Companion, ComposeUnits.dp((float) idx)), composer, 0);
            Unit unit = Unit.INSTANCE;
            Object obj = composer.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                Modifier modifier = Companion;
                PointerInputEventHandler petsFeatureHolder = new PetsOverlayView.PetsFeatureHolder(petsFeature);
                Companion = modifier;
                unit = unit2;
                composer.updateRememberedValue(petsFeatureHolder);
                item = petsFeatureHolder;
            } else {
                item = obj;
            }
            Companion = SuspendingPointerInputFilterKt.pointerInput(Companion, unit, (PointerInputEventHandler) item);
            byte sizeDp2 = 5;
            Modifier modifier2 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            renderSectionAlt(list.size(), composer, 0);
            Companion = Modifier.Companion;
            byte sizeDp3 = 3;
            SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3)), composer, 6);
            if (list2.isEmpty()) {
                composer.startReplaceGroup(1138170559);
                renderSectionPrimary(index, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1138171491);
                renderSectionAlt(list2, index, composer, 0);
                composer.endReplaceGroup();
            }
            Companion = Modifier.Companion;
            sizeDp3 = 3;
            SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3)), composer, 6);
            if (petsFeature.isUiStateExtra()) {
                composer.startReplaceGroup(1138175027);
                renderSectionFallback(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1138175579);
                processCount(list.size(), composer, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(String str, PetsFeature petsFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String text = "chevron-left";
            CharSequence text2 = str;
            Object obj;
            if (text2.length() == 0) {
                String text3 = "chevron-left";
                obj = "Go Back";
                text = text3;
            } else {
                obj = text2;
            }
            obj = (String) obj;
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) () -> { ((PetsFeature) petsFeature).updateStatePrimary(); return kotlin.Unit.INSTANCE; }));
            remembered = (Function0) remembered;
            byte sizeDp = 15;
            NebulaUiPrimitives.renderSectionAlt(text, (String) obj, (Function0) remembered, null, false, false, false, 0.0F, ComposeUnits.dp((float) sizeDp), composer, 100663302, 248);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeature(PetsFeature petsFeature) {
        petsFeature.applyEnabled(true);
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeaturePrimary(PetsFeature petsFeature) {
        petsFeature.applyEnabled(false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(PetSortMode petSortMode, PetsFeature petsFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String label = petSortMode.getLabel();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) () -> PetsOverlayView.onPetsFeaturePrimary(petsFeature)));
            NebulaUiPrimitives.renderSection(label, (Function0) remembered, null, "list-ordered", null, false, composer, 3120, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(PetsFeature petsFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isReady = petsFeature.isReady();
            boolean isReadyPrimary = petsFeature.isReadyPrimary();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) () -> { ((PetsFeature) petsFeature).updateStateActive(); return kotlin.Unit.INSTANCE; }));
            RecacheButtonWidget.renderSection(isReady, isReadyPrimary, (Function0) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(boolean flag, PetsFeature petsFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = flag ? "Done" : "Edit";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = str;
                item = ((kotlin.jvm.functions.Function0) () -> { ((PetsFeature) (petsFeature)).updateStateAlt(); return kotlin.Unit.INSTANCE; });
                str = text;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, flag ? "check" : "pencil", flag ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 0, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentEntry(int idx, int index, Composer composer, int changed) {
        renderSectionAlt(idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeature(PetsFeature petsFeature, String str) {
        petsFeature.setUiStateFallback(str);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentItem(PetsFeature petsFeature, FocusRequester focusRequester, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String uiStateFallback = petsFeature.getUiStateFallback();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function1) str -> PetsOverlayView.onPetsFeature(petsFeature, (java.lang.String) str)));
            Function1 callback2 = (Function1) remembered;
            String text = uiStateFallback;
            remembered = Modifier.Companion;
            byte sizeDp = 96;
            Modifier modifier = petsFeature.trackFocusModifier(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) sizeDp)), "search");
            NebulaUiPrimitives.renderSection(text, callback2, modifier, "Search pets", "search", false, false, null, 0, null, null, focusRequester, null, null, composer, 27696, 48, 14304);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallback(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeature(PetsFeature petsFeature, int idx, boolean flag) {
        if (flag) {
            petsFeature.applyCount(idx);
        } else {
            petsFeature.applyCountPrimary(idx);
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, PetCacheStatus petCacheStatus, int index, Composer composer, int changed) {
        renderSection(idx, petCacheStatus, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStack(ItemStack stack) {
        return stack;
    }

    public static final ItemStack transformItemStackPrimary(ItemStack stack) {
        return stack;
    }

    public static final Unit composeContent(ItemStack stack, long longVal, int idx, int index, Composer composer, int changed) {
        renderSection(stack, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit onCount(int idx, long longVal, long longVal2, DrawScope drawScope) {
        byte sizeDp = 1;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        if (idx != 0) {
            long val = CustomInventoryFeature.INSTANCE.resolveTimestampForCount(idx);
            long val2 = (long) Float.floatToRawIntBits(pxValue);
            long val3 = (long) Float.floatToRawIntBits(pxValue);
            long val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
            long val5 = ComposeGraphics.drawScopeSize(drawScope);
            int index = (int) (val5 >> 32);
            int index2 = 0;
            float amount = Float.intBitsToFloat(index) - pxValue * (float) 2;
            long val6 = ComposeGraphics.drawScopeSize(drawScope);
            index2 = (int) (val6 & 4294967295L);
            float amount2 = Float.intBitsToFloat(index2) - pxValue * (float) 2;
            val2 = (long) Float.floatToRawIntBits(amount);
            val3 = (long) Float.floatToRawIntBits(amount2);
            long val7 = ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L);
            float pxValue2 = ComposeGraphics.drawScopeToPx(drawScope, CustomInventoryFeature.INSTANCE.getRatioPrimary());
            val2 = (long) Float.floatToRawIntBits(pxValue2);
            val3 = (long) Float.floatToRawIntBits(pxValue2);
            ComposeGraphics.drawRoundRect(drawScope, val, val4, val7, ComposeUnits.cornerRadius(val2 << 32 | val3 & 4294967295L), null, 0.0F, null, 0, 240);
        }
        float amount3 = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(CORNER_SHAPE_SECONDARY.getTopStart(), ComposeGraphics.drawScopeSize(drawScope), drawScope);
        if (ComposeGraphics.colorAlpha(longVal) > 0.0F) {
            long val8 = (long) Float.floatToRawIntBits(amount3);
            long val9 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphics.drawRoundRect(drawScope, longVal, 0L, 0L, ComposeUnits.cornerRadius(val8 << 32 | val9 & 4294967295L), null, 0.0F, null, 0, 246);
        }
        if (ComposeGraphics.colorAlpha(longVal2) > 0.0F) {
            byte sizeDp2 = 1;
            float pxValue3 = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2));
            float amount4 = pxValue3 / (float) 2;
            float amount5 = pxValue3 / (float) 2;
            long val10 = (long) Float.floatToRawIntBits(amount4);
            long val11 = (long) Float.floatToRawIntBits(amount5);
            long val12 = ComposeUnits.offset(val10 << 32 | val11 & 4294967295L);
            long val13 = ComposeGraphics.drawScopeSize(drawScope);
            int index3 = (int) (val13 >> 32);
            int index4 = 0;
            float amount6 = Float.intBitsToFloat(index3) - pxValue3;
            long val14 = ComposeGraphics.drawScopeSize(drawScope);
            index4 = (int) (val14 & 4294967295L);
            float amount7 = Float.intBitsToFloat(index4) - pxValue3;
            val10 = (long) Float.floatToRawIntBits(amount6);
            val11 = (long) Float.floatToRawIntBits(amount7);
            long val15 = ComposeUnits.sizeRaw(val10 << 32 | val11 & 4294967295L);
            float amount8 = amount3 - pxValue3 / (float) 2;
            val10 = (long) Float.floatToRawIntBits(amount8);
            val11 = (long) Float.floatToRawIntBits(amount8);
            ComposeGraphics.drawRoundRect(drawScope, longVal2, val12, val15, ComposeUnits.cornerRadius(val10 << 32 | val11 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", pxValue3, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
        }
        return Unit.INSTANCE;
    }

    public static final Object resolvePayloadForItems(List list) {
        return ((SkyBlockPet) CollectionsKt.first(list)).getUniqueId();
    }

    public static final Unit onItems(List list2, LazyListScope lazyListScope) {
        Function1 callback = list -> PetsOverlayView.resolvePayloadForItems((java.util.List) list);
        Function1 callback2 = PetsOverlayView.ConsumerCallback.INSTANCE;
        lazyListScope.items(list2.size(), callback != null ? new PetsOverlayView.ConsumerCallbackPrimary(callback, list2) : null, new PetsOverlayView.ConsumerCallbackSecondary(callback2, list2), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new PetsOverlayView.ReusableComposeNodeContent(list2)))));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(List list, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(list, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onContext(SkyBlockPet skyBlockPet, boolean flag) {
        processContext(skyBlockPet, flag);
        return Unit.INSTANCE;
    }

    public static final ItemStack resolveItemStackForContext(SkyBlockPet skyBlockPet) {
        return skyBlockPet.getItemStack();
    }

    public static final ItemStack resolveItemStackForContextPrimary(SkyBlockPet skyBlockPet) {
        return skyBlockPet.getItemStack();
    }

    public static final Unit composeContentData(SkyBlockPet skyBlockPet, int idx, Composer composer, int changed) {
        renderSectionExtra(skyBlockPet, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onGuiGraphicsExtractor(GuiGraphicsExtractor graphics, ItemStack stack) {
        Matrix3x2fStack matrix3x2fStack = graphics.pose();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.translate(-2.0F, -2.0F);
        matrix3x2fStack.scale(0.6F, 0.6F);
        graphics.text(MinecraftAccessor.getInstance().font, "\u2b50", 0, 0, -22016, true);
        matrix3x2fStack.popMatrix();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, int index, Composer composer, int changed) {
        renderSectionPrimary(idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeatureAlt(PetsFeature petsFeature, boolean flag) {
        PetsFeature.processPetsFeature(petsFeature, 8, false, 2, null);
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeaturePrimary(PetsFeature petsFeature, boolean flag) {
        PetsFeature.processPetsFeature(petsFeature, 46, false, 2, null);
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeatureSecondary(PetsFeature petsFeature, boolean flag) {
        petsFeature.applyCount(51, flag);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(int idx, int index, Composer composer, int changed) {
        processCount(idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStackSecondary(ItemStack stack) {
        return stack;
    }

    public static final Unit composeContent(String str, ItemStack stack, Modifier modifier, Function1 callback, int idx, int index, Composer composer, int changed) {
        renderSection(str, stack, modifier, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit onPetsFeatureExtra(PetsFeature petsFeature, SkyBlockPet skyBlockPet) {
        petsFeature.applyLabelSecondary(skyBlockPet.getUniqueId());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(boolean flag, PetsFeature petsFeature, SkyBlockPet skyBlockPet, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str;
            if (flag) {
                str = "Press a key, Esc clears";
            } else {
                str = petsFeature.transformLabel(skyBlockPet.getUniqueId());
                if (str == null) {
                    str = "None";
                }
                str = "Key: " + str;
            }
            boolean changed = composer.changedInstance(skyBlockPet);
            Object remembered = ComposeStateUtils.remember(composer, changed, () -> ((kotlin.jvm.functions.Function0) () -> PetsOverlayView.onPetsFeatureExtra(petsFeature, skyBlockPet)));
            NebulaUiPrimitives.renderSection(str, (Function0) remembered, null, "keyboard", flag ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 3072, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(int idx, Composer composer, int changed) {
        renderSectionFallback(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAux(int idx, Composer composer, int changed) {
        renderSectionExtra(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void processComposer(Composer composer, int idx) {
        renderSectionSecondary(composer, idx);
    }

    public static final void processContext(SkyBlockPet skyBlockPet, Composer composer, int idx) {
        renderSectionExtra(skyBlockPet, composer, idx);
    }

    static {
        byte byteVal = 6;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 4;
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 3;
        CORNER_SHAPE_SECONDARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        Pair[] pairs = new Pair[] { TuplesKt.to("Show all pets", "All pets"), TuplesKt.to("Hide all pets", "Pets hidden"), TuplesKt.to("Only your pet", "Only yours") };
        lookupMap = MapsKt.mapOf(pairs);
    }

    public static final class EntryComparator implements Comparator {

        public final Comparator comparator;

        public EntryComparator(Comparator comparator2) {
            this.comparator = comparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
                index = idx;
            } else {
                SkyBlockPet skyBlockPet = (SkyBlockPet) obj;
                Comparable name = skyBlockPet.getName();
                skyBlockPet = (SkyBlockPet) obj2;
                Comparable comparable = name;
                index = ComparisonsKt.compareValues(comparable, skyBlockPet.getName());
            }
            return index;
        }
    }

    public static final class ConsumerCallback implements Function1 {

        public static final PetsOverlayView.ConsumerCallback INSTANCE = new PetsOverlayView.ConsumerCallback();

        public final Void resolveVoidValueForPayload(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoidValueForPayload(obj);
        }
    }

    public static final class FunctionHolder implements PointerInputEventHandler {

        public final Function1 function;

        public FunctionHolder(Function1 function2) {
            this.function = function2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new PetsOverlayView.FunctionHolder.FunctionTask(this.function, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Function1 function;

            public FunctionTask(Function1 function2, Continuation continuation) {
                super(2, continuation);
                this.function = function2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Main = PointerEventPass.Main;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item = receiver2.awaitPointerEvent(Main, continuation);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                        item = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        if (item != null) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            PointerButton pointerButton = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                            int idx = ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion);
                            if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                                this.function.invoke(Boolean.valueOf(false));
                                pointerInputChange.consume();
                            } else {
                                idx = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                                if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                                    this.function.invoke(Boolean.valueOf(true));
                                    pointerInputChange.consume();
                                }
                            }
                        }
                    }
                    PointerEventPass Main2 = PointerEventPass.Main;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item = receiver2.awaitPointerEvent(Main2, continuation2);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                PetsOverlayView.FunctionHolder.FunctionTask functionTask = new PetsOverlayView.FunctionHolder.FunctionTask(this.function, continuation);
                functionTask.receiver = obj;
                return functionTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((PetsOverlayView.FunctionHolder.FunctionTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class PetsFeatureHolder implements PointerInputEventHandler {

        public final PetsFeature petsFeature;

        public PetsFeatureHolder(PetsFeature petsFeature2) {
            this.petsFeature = petsFeature2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> PetsOverlayView.PetsFeatureHolder.onPetsFeature(this.petsFeature, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit onPetsFeature(PetsFeature petsFeature2, Offset offset) {
            petsFeature2.requestFocusRefresh();
            return Unit.INSTANCE;
        }
    }


    public static final class ConsumerCallbackPrimary implements Function1 {

        public final Function1 function;

        public final List items;

        public ConsumerCallbackPrimary(Function1 function2, List items2) {
            this.function = function2;
            this.items = items2;
        }

        public final Object resolvePayloadForCount(int idx) {
            return this.function.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolvePayloadForCount(((Number) obj).intValue());
        }
    }


    public static final class FunctionHolderPrimary implements PointerInputEventHandler {

        public final Function0 function;

        public FunctionHolderPrimary(Function0 function2) {
            this.function = function2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new PetsOverlayView.FunctionHolderPrimary.FunctionTask(this.function, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Function0 function;

            public FunctionTask(Function0 function2, Continuation continuation) {
                super(2, continuation);
                this.function = function2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item2 = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item2;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                        PointerButton pointerButton = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                        int idx = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                        if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                            Iterable changes = pointerEvent.getChanges();
                            for (Object item : changes) {
                                PointerInputChange pointerInputChange = (PointerInputChange) item;
                                pointerInputChange.consume();
                            }
                            this.function.invoke();
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item2 = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item2 != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                PetsOverlayView.FunctionHolderPrimary.FunctionTask functionTask = new PetsOverlayView.FunctionHolderPrimary.FunctionTask(this.function, continuation);
                functionTask.receiver = obj;
                return functionTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((PetsOverlayView.FunctionHolderPrimary.FunctionTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class ItemsTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final List items;

        public final LazyListState lazyListState;

        public final PetsFeature petsFeature;

        public ItemsTask(List items2, LazyListState lazyListState2, PetsFeature petsFeature2, Continuation continuation) {
            super(2, continuation);
            this.items = items2;
            this.lazyListState = lazyListState2;
            this.petsFeature = petsFeature2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    List items2 = this.items;
                    PetsFeature petsFeature2 = this.petsFeature;
                    boolean flag = false;
                    int idx = 0;
                    Iterator it = items2.iterator();
                    int index;
                    index = -1;
                    while (it.hasNext()) {
                        Object item = it.next();
                        SkyBlockPet skyBlockPet = (SkyBlockPet) item;
                        if (Objects.equals(skyBlockPet.getUniqueId(), petsFeature2.getUiState().getUiStateSecondary())) {
                            index = idx;
                            break;
                        }
                        idx++;
                    }
                    int index2 = index;
                    ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(this.lazyListState, Math.max(0, index2 / 9 - 1), 0, 2, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PetsOverlayView.ItemsTask(this.items, this.lazyListState, this.petsFeature, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PetsOverlayView.ItemsTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ReusableComposeNodeContent implements Function4 {

        public final List items;

        public ReusableComposeNodeContent(List items2) {
            this.items = items2;
        }

        @Composable
        public final void applyLazyItemScope(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                List list = (List) obj;
                composer.startReplaceGroup(-2094076568);
                byte sizeDp = 0;
                Modifier Companion = Modifier.Companion;
                Horizontal start = Arrangement.INSTANCE.getStart();
                Vertical top = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
                Composer composer3 = composer;
                composer.startReplaceGroup(1304719315);
                for (SkyBlockPet skyBlockPet : ((Iterable<SkyBlockPet>)(list))) {
                    PetsOverlayView.processContext(skyBlockPet, composer3, SkyBlockPet.STABILITY);
                }
                composer3.endReplaceGroup();
                composer.endNode();
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.applyLazyItemScope((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class PetsFeatureTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final PetsFeature petsFeature;

        public final FocusRequester focusRequester;

        public PetsFeatureTask(PetsFeature petsFeature2, FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.petsFeature = petsFeature2;
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.petsFeature.getCountState() > 0) {
                        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PetsOverlayView.PetsFeatureTask(this.petsFeature, this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PetsOverlayView.PetsFeatureTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ConsumerCallbackSecondary implements Function1 {

        public final Function1 function;

        public final List items;

        public ConsumerCallbackSecondary(Function1 function2, List items2) {
            this.function = function2;
            this.items = items2;
        }

        public final Object resolvePayloadForCount(int idx) {
            return this.function.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolvePayloadForCount(((Number) obj).intValue());
        }
    }



    public static final class EntryComparatorSecondary implements Comparator {

        public final Comparator comparator;

        public EntryComparatorSecondary(Comparator comparator2) {
            this.comparator = comparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
                index = idx;
            } else {
                SkyBlockPet skyBlockPet = (SkyBlockPet) obj2;
                Comparable level = skyBlockPet.getLevel();
                skyBlockPet = (SkyBlockPet) obj;
                Comparable comparable = level;
                index = ComparisonsKt.compareValues(comparable, skyBlockPet.getLevel());
            }
            return index;
        }
    }

    


   public final static class PetsOverlayComposables {
      public static final PetsOverlayView.PetsOverlayComposables INSTANCE = new PetsOverlayView.PetsOverlayComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(362472405, false, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.PetsOverlayComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getFunction() {
         return function;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            PetsOverlayView.processComposer(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }





}
