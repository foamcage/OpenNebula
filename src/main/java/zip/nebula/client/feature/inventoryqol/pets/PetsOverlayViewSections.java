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
import kotlin.jvm.internal.FunctionReferenceImpl;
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

/** Extracted helper routines for {@link PetsOverlayView}. */
final class PetsOverlayViewSections {
    private PetsOverlayViewSections() {}

    static void processCount(int idx, Composer composer2, int changed) {
        String str = null;
        String text = null;
        String text2 = null;
        String text3 = null;
        composer2 = composer2.startRestartGroup(-1738928413);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            SnapshotStateMap snapshotStateMap = PetsFeature.INSTANCE.getSnapshotStateMap();
            Object modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 14;
            byte sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.height(((Modifier) modifier), ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 3;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ItemStack stack = (ItemStack) snapshotStateMap.get(8);
            String text4;
            if (stack == null) {
                text4 = null;
            } else {
                Iterator it = PetMenuParser.INSTANCE.readPlainLoreLines(stack).iterator();
                text4 = null;
                while (it.hasNext()) {
                    label176: {
                        String text5 = (String) it.next();
                        MatchResult match = KotlinStringUtils.regexFind(PetsOverlayView.CURRENT_MAX_PATTERN, text5);
                        if (match != null) {
                            List groups = match.getGroupValues();
                            if (groups != null) {
                                str = (String) groups.get(1);
                                break label176;
                            }
                        }
                        str = null;
                    }
                    String text6 = str;
                    if (text6 != null) {
                        text4 = text6;
                        break;
                    }
                }
            }
            String text7 = text4;
            String text8 = text7 != null ? idx + "/" + text7 : idx + " pets";
            ItemStack stack2 = stack;
            if (stack == null) {
                stack2 = ItemStack.EMPTY;
            }
            Object obj = null;
            Function1 callback;
            if (stack == null) {
                composer2.startReplaceGroup(-1261204275);
                composer2.endReplaceGroup();
                callback = null;
            } else {
                composer2.startReplaceGroup(-1261204274);
                Object item = null;
                ItemStack stack3 = stack2;
                String text9 = text8;
                Object cachedValue = composer2.rememberedValue();
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Object callback2 = (kotlin.jvm.functions.Function1) (boolVal -> PetsOverlayView.onPetsFeatureAlt(PetsFeature.INSTANCE, ((java.lang.Boolean) boolVal).booleanValue()));
                    composer2.updateRememberedValue(callback2);
                    modifier = ((callback2));
                } else {
                    modifier = cachedValue;
                }
                Function1 callback3 = (Function1) modifier;
                text8 = text9;
                stack2 = stack3;
                obj = item;
                composer2.endReplaceGroup();
                callback = callback3;
            }
            PetsOverlayView.renderSection(text8, stack2, (Modifier) obj, callback, composer2, 0, 4);
            ItemStack stack4 = (ItemStack) snapshotStateMap.get(46);
            if (stack4 == null) {
                composer2.startReplaceGroup(-1261111213);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1261111212);
                Iterator it2 = PetMenuParser.INSTANCE.readPlainLoreLines(stack4).iterator();
                text = null;
                while (it2.hasNext()) {
                    label156: {
                        String text10 = (String) it2.next();
                        MatchResult match2 = KotlinStringUtils.regexFind(PetsOverlayView.RULES_USED_PATTERN, text10);
                        if (match2 != null) {
                            List groups2 = match2.getGroupValues();
                            if (groups2 != null) {
                                text2 = (String) groups2.get(1);
                                break label156;
                            }
                        }
                        text2 = null;
                    }
                    String text11 = text2;
                    if (text11 != null) {
                        text = text11;
                        break;
                    }
                }
                String text12 = text;
                String text13 = text12 != null ? "Autopet " + text12 : "Autopet";
                stack2 = stack4;
                obj = null;
                Object cachedValue2 = composer2.rememberedValue();
                if (cachedValue2 == Composer.Companion.getEmpty()) {
                    Object item2 = null;
                    String text14 = text13;
                    Function1 callback4 = boolVal -> PetsOverlayView.onPetsFeaturePrimary(PetsFeature.INSTANCE, ((java.lang.Boolean) boolVal).booleanValue());
                    text13 = text14;
                    stack2 = stack4;
                    obj = item2;
                    composer2.updateRememberedValue(callback4);
                    callback = callback4;
                } else {
                    callback = (Function1) cachedValue2;
                }
                PetsOverlayView.renderSection(text13, stack2, (Modifier) obj, callback, composer2, 3072, 4);
                composer2.endReplaceGroup();
            }
            stack4 = (ItemStack) snapshotStateMap.get(51);
            if (stack4 == null) {
                composer2.startReplaceGroup(-1260694573);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1260694572);
                List list = PetMenuParser.INSTANCE.readPlainLoreLines(stack4);
                Iterable iterable = list;
                Iterator it3 = iterable.iterator();
                modifier = null;
                while (it3.hasNext()) {
                        Object item3 = it3.next();
                        String text15 = (String) item3;
                        if (!text15.startsWith("\u25b6")) {
                            continue;
                        }
                        modifier = item3;
                        break;
                    }
                label135: {
                    Object text16 = (modifier);
                    if ((java.lang.String)(modifier) != null) {
                        String trimmed = StringsKt.removePrefix(((String) text16), "\u25b6");
                        if (trimmed != null) {
                            String text17 = StringsKt.trim(trimmed).toString();
                            if (text17 != null) {
                                String text18 = text17;
                                text3 = (String) PetsOverlayView.lookupMap.get(text18);
                                if (text3 == null) {
                                    text3 = text18;
                                }
                                break label135;
                            }
                        }
                    }
                    text3 = null;
                }
                String text19 = text3;
                Iterable iterable2 = list;
                Iterator it4 = iterable2.iterator();
                modifier = null;
                while (it4.hasNext()) {
                        Object item4 = it4.next();
                        String text20 = (String) item4;
                        if (!text20.startsWith("Pet name tags: ")) {
                            continue;
                        }
                        modifier = item4;
                        break;
                    }
                String text21 = (java.lang.String)(modifier) != null ? StringsKt.removePrefix((java.lang.String)(modifier), "Pet name tags: ") : null;
                String[] strs = new String[] { text19, null };
                String[] strs2 = strs;
                byte sizeDp3 = 1;
                if (text21 != null) {
                    byte sizeDp4 = 1;
                    String text22 = "Tags " + (Objects.equals(text21, "Enabled") ? "on" : "off");
                    strs2 = strs;
                    sizeDp3 = sizeDp4;
                    obj = text22;
                } else {
                    obj = null;
                }
                strs2[sizeDp3] = (String) obj;
                String formatted = KotlinStringUtils.joinToString(CollectionsKt.listOfNotNull(strs), " \u00b7 ");
                String text23 = formatted;
                stack2 = stack4;
                obj = rowScope.weight(Modifier.Companion, 1.0F, false);
                Object cachedValue3 = composer2.rememberedValue();
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    Modifier modifier4 = (Modifier) obj;
                    Function1 callback5 = boolVal -> PetsOverlayView.onPetsFeatureSecondary(PetsFeature.INSTANCE, ((java.lang.Boolean) boolVal).booleanValue());
                    text23 = formatted;
                    stack2 = stack4;
                    obj = modifier4;
                    composer2.updateRememberedValue(callback5);
                    callback = callback5;
                } else {
                    callback = (Function1) cachedValue3;
                }
                PetsOverlayView.renderSection(text23, stack2, (Modifier) obj, callback, composer2, 3072, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentSecondaryAlt(idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(int idx, PetCacheStatus petCacheStatus, Composer composer2, int changed) {
        Object obj = null;
        String str = null;
        composer2 = composer2.startRestartGroup(1707662642);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(petCacheStatus) : composer2.changedInstance(petCacheStatus)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag = false;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item2 = mutableInteractionSource;
            } else {
                item2 = (Integer) cachedValue;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item2;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            item2 = PetsFeature.INSTANCE.getUiStateActive();
            flag = item2 != null && ((Number)(item2)).intValue() == idx;
            item2 = PetsFeature.INSTANCE.getUiStateCached();
            Float amount = PetsOverlayView.resolveFactorForEnabled(item2 != null && ((Number)(item2)).intValue() == idx, composer2, 0);
            long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
            long val = amount != null ? ComposeGraphics.colorWithAlpha(color3, amount) : (flag ? color3 : ComposeGraphics.colorTransparent());
            long val2;
            if (flag) {
                composer2.startReplaceGroup(386312869);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color3, 0.14F);
            } else if (PetsOverlayView.matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(386314885);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(386316802);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.0F);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 20;
            boolean matched = false;
            Modifier modifier2 = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), PetsOverlayView.CORNER_SHAPE_PRIMARY), ThemeColors.INSTANCE.surfaceVariant(composer2, 6), null, 2), PetsOverlayView.computeTimestamp(state2), null, 2), mutableInteractionSource2, false, 2);
            Integer intVal = idx;
            matched = (index & 14) == 4;
            Object cachedValue2 = composer2.rememberedValue();
            short mask = 0;
            Object item3;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                Integer intVal2 = intVal;
                Modifier modifier3 = modifier2;
                Function1 callback = boolVal -> PetsOverlayView.onPetsFeature(PetsFeature.INSTANCE, idx, ((java.lang.Boolean) boolVal).booleanValue());
                modifier2 = modifier3;
                intVal = intVal2;
                composer2.updateRememberedValue(callback);
                item3 = callback;
            }
            Modifier modifier4 = ComposeInteraction.pointerHoverIcon(PetsOverlayView.transformModifierAlt(modifier2, intVal, (Function1) item3), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 1;
            matched = false;
            Modifier modifier5 = ComposeLayout.paddingHVDefault(modifier4, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
            RowScope rowScope;
            SkyBlockPet skyBlockPet;
            label164: {
                rowScope = RowScopeInstance.INSTANCE;
                skyBlockPet = petCacheStatus != null ? petCacheStatus.getContext() : null;
                if (skyBlockPet != null) {
                    obj = skyBlockPet.getItemStack();
                    if (obj != null) {
                        break label164;
                    }
                }
                obj = ItemStack.EMPTY;
            }
            PetsOverlayView.renderSection(((ItemStack)(obj)), val, composer2, 0, 0);
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 3;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start2, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier7);
            label156: {
                if (skyBlockPet != null) {
                    str = skyBlockPet.getName();
                    if (str != null) {
                        break label156;
                    }
                }
                str = petCacheStatus == null ? "Not read yet" : "Empty";
            }
            String text = str;
            Color color;
            if (skyBlockPet != null) {
                color = ComposeGraphics.colorBox(PetsOverlayView.resolveTimestampForContext(skyBlockPet));
            } else {
                color = null;
            }
            Color color2 = color;
            long val3;
            if (color2 == null) {
                composer2.startReplaceGroup(1871688889);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color6;
            } else {
                composer2.startReplaceGroup(1871687742);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorUnbox(color2);
            }
            long val4 = val3;
            TextStyle textStyle2 = PetsOverlayView.textStylePrimary;
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, val4, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle2, composer2, 0, 12607872, 110586);
            if (petCacheStatus == null) {
                composer2.startReplaceGroup(-2106971288);
                long color7 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                TextStyle textStyle3 = PetsOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Click to choose", null, color7, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer2, 6, 12610560, 106490);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2106829618);
                long val5 = petCacheStatus.isEnabled() ? PetsOverlayView.TINT_COLOR : PetsOverlayView.TINT_COLOR_PRIMARY;
                Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                short mask2 = 384;
                Modifier Companion2 = Modifier.Companion;
                Horizontal start3 = Arrangement.INSTANCE.getStart();
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start3, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion2);
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp4 = 3;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion3, ComposeUnits.dp((float) sizeDp4)), RoundedCornerShapeKt.getCircleShape()), val5, null, 2), composer2, 0);
                Modifier Companion4 = Modifier.Companion;
                sizeDp4 = 2;
                SpacerKt.Spacer(ComposeLayout.width(Companion4, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
                String text2;
                if (petCacheStatus.isEnabled()) {
                    String[] strs = new String[] { "Active", petCacheStatus.getLabel() };
                    Iterable iterable = CollectionsKt.listOf(strs);
                    Collection list = new ArrayList();
                    for (Object item : iterable) {
                        String text3 = (String) item;
                        if (text3.length() > 0) {
                            list.add(item);
                        }
                    }
                    text2 = KotlinStringUtils.joinToString((List) list, " ");
                } else {
                    text2 = "Inactive";
                }
                String text4 = text2;
                TextStyle textStyle4 = PetsOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text4, null, val5, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle4, composer2, 0, 12610560, 106490);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(idx, petCacheStatus, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(List list, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-1386711709);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            int index2 = 0;
            boolean flag = false;
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                CoroutineScope scope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
                composer2.updateRememberedValue(scope);
                item = scope;
            } else {
                item = obj;
            }
            CoroutineScope scope2 = (CoroutineScope) item;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            flag = false;
            boolean matched = false;
            Object item2 = composer2.consume(localDensity);
            Density density = (Density) item2;
            List list2 = CollectionsKt.chunked(list, 9);
            item = PetsFeature.INSTANCE.getCountStatePrimary();
            flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changed(lazyListState);
            matched = false;
            item2 = composer2.rememberedValue();
            sizeDp = 0;
            Object item3;
            if (!flag && item2 != Composer.Companion.getEmpty()) {
                item3 = item2;
            } else {
                Integer intVal = (Integer) item;
                item3 = new PetsOverlayView.ItemsTask(list, lazyListState, PetsFeature.INSTANCE, null);
                item = intVal;
                obj = item3;
                composer2.updateRememberedValue(obj);
                item3 = obj;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer2, 0);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            index2 = idx * 22;
            flag = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) index2));
            item3 = Unit.INSTANCE;
            flag = composer2.changed(density) | composer2.changedInstance(scope2) | composer2.changed(lazyListState);
            matched = false;
            item2 = composer2.rememberedValue();
            sizeDp = 0;
            Object item4;
            if (!flag && item2 != Composer.Companion.getEmpty()) {
                item4 = item2;
            } else {
                Unit unit = (Unit) item3;
                Modifier modifier = (Modifier) item;
                PointerInputEventHandler densityHolder = new DensityHolder(density, scope2, lazyListState);
                item = modifier;
                item3 = unit;
                composer2.updateRememberedValue(densityHolder);
                item4 = densityHolder;
            }
            Modifier modifier2 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item3, (PointerInputEventHandler) item4);
            Alignment topCenter = Alignment.Companion.getTopCenter();
            sizeDp = 48;
            matched = false;
            obj = BoxKt.maybeCachedBoxMeasurePolicy(topCenter, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, (MeasurePolicy) obj, modifier2);
            item = Modifier.Companion;
            short mask = 198;
            boolean matched2 = false;
            item = ComposeGraphics.background(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), PetsOverlayView.CORNER_SHAPE_SECONDARY);
            item3 = lazyListState;
            item4 = null;
            boolean matched3 = false;
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            boolean matched4 = false;
            Object item8 = null;
            Object item9 = null;
            matched2 = composer2.changedInstance(list2);
            Object cachedValue = composer2.rememberedValue();
            Object item10;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item10 = cachedValue;
            } else {
                Object item11 = null;
                Object item12 = null;
                boolean matched5 = false;
                Object item13 = null;
                Object item14 = null;
                Object item15 = null;
                boolean matched6 = false;
                Object item16 = null;
                Modifier modifier4 = (Modifier) item;
                Function1 callback = lazyListScope -> PetsOverlayView.onItems(list2, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                item = modifier4;
                item3 = lazyListState;
                item4 = item16;
                matched3 = matched6;
                item5 = item15;
                item6 = item14;
                item7 = item13;
                matched4 = matched5;
                item8 = item12;
                item9 = item11;
                composer2.updateRememberedValue(callback);
                item10 = callback;
            }
            LazyDslKt.LazyColumn((Modifier) item, (LazyListState) item3, (PaddingValues) item4, matched3, (androidx.compose.foundation.layout.Arrangement.Vertical) item5, (androidx.compose.ui.Alignment.Horizontal) item6, (FlingBehavior) item7, matched4, (OverscrollEffect) item8, (LazyLayoutCacheWindow) item9, (Function1) item10, composer2, 12582912, 0, 892);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentAlt(list, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionExtra(SkyBlockPet skyBlockPet, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2114132309);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(skyBlockPet) : composer2.changedInstance(skyBlockPet)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = false;
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            flag = Objects.equals(skyBlockPet.getUniqueId(), PetsFeature.INSTANCE.getUiState().getUiStateSecondary());
            matched = PetsFeature.INSTANCE.isUiStateExtra() && Objects.equals(PetsFeature.INSTANCE.getUiStateAux(), skyBlockPet.getUniqueId());
            boolean matched2 = PetsFeature.INSTANCE.getUiStateActive() != null;
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(PetsOverlayView.matchesSnakeMessagePrimary(state) ? ComposeGraphics.colorWithAlpha(color, matched2 ? 0.28F : 0.16F) : ComposeGraphics.colorWithAlpha(color, 0.0F), ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            Float amount = PetsOverlayView.resolveFactorForEnabled(Objects.equals(PetsFeature.INSTANCE.getUiStateAlt(), skyBlockPet.getUniqueId()), composer2, 0);
            long val = amount != null ? ComposeGraphics.colorWithAlpha(color, amount) : (!flag && !matched ? ComposeGraphics.colorTransparent() : color);
            remembered = Modifier.Companion;
            byte sizeDp = 22;
            boolean matched3 = false;
            remembered = ComposeInteraction.hoverable(PetsOverlayView.transformModifier(ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp)), CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary(skyBlockPet.getItemStack()), PetsOverlayView.computeTimestampPrimary(state2), val), mutableInteractionSource2, false, 2);
            Object uniqueId = skyBlockPet.getUniqueId();
            matched3 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(skyBlockPet);
            boolean matched4 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String str = ((String) uniqueId);
                Modifier modifier = (Modifier) remembered;
                Function1 callback = boolVal -> PetsOverlayView.onContext(skyBlockPet, ((java.lang.Boolean) boolVal).booleanValue());
                remembered = modifier;
                uniqueId = str;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            remembered = ComposeInteraction.pointerHoverIcon(PetsOverlayView.transformModifierAlt((Modifier) remembered, uniqueId, (Function1) item), PointerIcon.Companion.getHand(), false, 2);
            matched3 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(skyBlockPet);
            matched4 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                uniqueId = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) remembered;
                Function0 action = () -> PetsOverlayView.resolveItemStackForContext(skyBlockPet);
                remembered = modifier2;
                Object action2 = action;
                composer2.updateRememberedValue(action2);
                uniqueId = ((action2));
            }
            Modifier modifier3 = ComposeGuiBridge.resolveModifierPrimary((Modifier) remembered, (kotlin.jvm.functions.Function0)(uniqueId));
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched4 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            remembered = Modifier.Companion;
            byte sizeDp3 = 16;
            boolean matched5 = false;
            remembered = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp3));
            boolean matched6 = false;
            boolean matched7 = false;
            Function2 block = skyBlockPet.isFavorite() ? PetsOverlayView.function : null;
            matched5 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(skyBlockPet);
            Object cachedValue2 = composer2.rememberedValue();
            Object item2;
            if (!matched5 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Function2 block2 = block;
                boolean matched8 = false;
                boolean matched9 = false;
                Modifier modifier5 = (Modifier) remembered;
                Function0 action3 = () -> PetsOverlayView.resolveItemStackForContextPrimary(skyBlockPet);
                remembered = modifier5;
                matched6 = matched9;
                matched7 = matched8;
                block = block2;
                composer2.updateRememberedValue(action3);
                item2 = action3;
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt((Modifier) remembered, matched6, matched7, block, (Function0) item2, 3, null), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentData(skyBlockPet, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1350782163);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean isUiStateExtra = PetsFeature.INSTANCE.isUiStateExtra();
            PetCacheModel uiState = PetsFeature.INSTANCE.getUiState();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String uiStateCurrent = PetsFeature.INSTANCE.getUiStateCurrent();
            if (uiStateCurrent == null) {
                composer2.startReplaceGroup(1264539598);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1264539599);
                final java.lang.String captured1 = uiStateCurrent;
                PetsOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(1900867026, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentAlt(captured1, PetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp2 = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
                composer2.endReplaceGroup();
            }
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle textStyle2 = PetsOverlayView.textStyle;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Pets", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
            modifier = Modifier.Companion;
            byte sizeDp3 = 4;
            byte sizeDp4 = 0;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            uiStateCurrent = PetsFeature.INSTANCE.isReadyPrimary() && uiState.getCountState() > 0 ? "Reading " + uiState.getStateList().size() + "/" + uiState.getCountState() : (!StringsKt.isBlank(PetsFeature.INSTANCE.getUiStateFallback()) ? String.valueOf(idx) : "");
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle3 = PetsOverlayView.textStyleSecondary;
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(uiStateCurrent, modifier4, color2, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle3, composer2, 0, 12607872, 110584);
            if (!isUiStateExtra) {
                composer2.startReplaceGroup(1265242152);
                PetsOverlayView.renderSectionPrimary(composer2, 0);
                modifier = Modifier.Companion;
                sizeDp4 = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
                PetSortMode sort = PetsFeature.INSTANCE.getUiStatePrimary().getSort();
                modifier = Modifier.Companion;
                Object obj = composer2.rememberedValue();
                byte sizeDp5 = 0;
                Object item;
                if (obj == Composer.Companion.getEmpty()) {
                    Modifier modifier5 = modifier;
                    item = ((kotlin.jvm.functions.Function0) () -> PetsOverlayView.onPetsFeature(PetsFeature.INSTANCE));
                    modifier = modifier5;
                    Function0 action = (Function0) item;
                    composer2.updateRememberedValue(action);
                    item = action;
                } else {
                    item = obj;
                }
                Modifier modifier6 = PetsOverlayView.transformModifier(modifier, (Function0) item);
                sizeDp5 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
                PetsOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(1034165855, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentExtra(sort, PetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endNode();
                modifier = Modifier.Companion;
                byte sizeDp6 = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp6)), composer2, 6);
                PetsOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(1306504985, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentAlt(PetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp7 = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp7)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1265798571);
                composer2.endReplaceGroup();
            }
            PetsOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(164176382, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentSecondary(isUiStateExtra, PetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContentEntry(idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, ItemStack stack, Modifier modifier, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(557046861);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(stack) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                callback = null;
            }
            Object obj = composer2.rememberedValue();
            boolean flag = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), PetsOverlayView.matchesSnakeMessageSecondary(state) && callback != null ? 0.1F : 0.05F), ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            byte sizeDp = 11;
            flag = false;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), PetsOverlayView.CORNER_SHAPE_SECONDARY), PetsOverlayView.computeTimestampSecondary(state2), null, 2);
            double value = 0.5;
            boolean matched = false;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), PetsOverlayView.CORNER_SHAPE_SECONDARY), mutableInteractionSource2, false, 2);
            flag = composer2.changedInstance(stack);
            matched = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function0) () -> PetsOverlayView.transformItemStackSecondary(stack));
                item = modifier2;
                Function0 action = (Function0) item2;
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            Modifier modifier3 = ComposeGuiBridge.resolveModifierPrimary((Modifier) item, (Function0) item2);
            obj = callback != null ? ComposeInteraction.pointerHoverIcon(PetsOverlayView.transformModifierAlt(modifier3, str, callback), PointerIcon.Companion.getHand(), false, 2) : modifier3;
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            item = Modifier.Companion;
            byte sizeDp3 = 3;
            Modifier modifier5 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = PetsOverlayView.textStyleSecondary;
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier5, color, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle2, composer2, 48 | 14 & index, 12610944, 102392);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            final kotlin.jvm.functions.Function1 captured4 = callback;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(str, stack, captured3, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(ItemStack stack, long longVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-794547053);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(stack) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                longVal = ComposeGraphics.colorTransparent();
            }
            int index2 = CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary(stack);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 18;
            boolean flag = false;
            Companion = PetsOverlayView.transformModifier(ComposeGraphics.background(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), PetsOverlayView.CORNER_SHAPE_SECONDARY), index2, ComposeGraphics.colorTransparent(), longVal);
            flag = composer2.changedInstance(stack);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier = Companion;
                item = ((kotlin.jvm.functions.Function0) () -> PetsOverlayView.transformItemStack(stack));
                Companion = modifier;
                Function0 action = (Function0) item;
                composer2.updateRememberedValue(action);
                item = action;
            }
            Modifier modifier2 = ComposeGuiBridge.resolveModifierPrimary(Companion, (Function0) item);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            if (stack.isEmpty()) {
                composer2.startReplaceGroup(-2064602891);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1867716868);
                Companion = Modifier.Companion;
                byte sizeDp3 = 16;
                boolean matched2 = false;
                Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
                boolean matched3 = false;
                boolean matched4 = false;
                Object item2 = null;
                matched2 = composer2.changedInstance(stack);
                Object cachedValue = composer2.rememberedValue();
                Object item3;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item3 = cachedValue;
                } else {
                    Object item4 = null;
                    boolean matched5 = false;
                    boolean matched6 = false;
                    Modifier modifier4 = Companion;
                    Function0 action2 = () -> PetsOverlayView.transformItemStackPrimary(stack);
                    Companion = modifier4;
                    matched3 = matched6;
                    matched4 = matched5;
                    item2 = item4;
                    composer2.updateRememberedValue(action2);
                    item3 = action2;
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(Companion, matched3, matched4, (Function2) item2, (Function0) item3, 7, null), composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured2 = longVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PetsOverlayView.composeContent(stack, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
