package zip.nebula.client.ui.widget.input;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.window.PopupPositionProvider;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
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
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.commissions.ForgeState;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.miningqol.forge.ForgeRecipe;
import zip.nebula.client.feature.miningqol.forge.ForgeRecipeCatalog;
import zip.nebula.client.feature.miningqol.forge.ForgeSlot;
import zip.nebula.client.feature.miningqol.forge.ForgeSlotState;
import zip.nebula.client.feature.miningqol.forge.ForgeStateStorage;
import zip.nebula.client.skyblock.item.SkyBlockItemIconResolver;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.widget.core.ForgeSetupSettingState;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
public final class ItemPickerDialogWidget {

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final float SECONDARY_FACTOR;

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiState(state, str);
        return Unit.INSTANCE;
    }

    public static final ItemStack resolveItemStack(String str, ForgeRecipe forgeRecipe) {
        return resolveItemStackPrimary(str, forgeRecipe);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiState(state, str);
    }

    public static final Unit renderContent(String str, int idx, Composer composer, int changed) {
        renderSection(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx, MutableState state) {
        resetUiStateAlt(state, idx);
        return Unit.INSTANCE;
    }

    public static final ForgeSetup resolveTarget(ForgeSetup forgeSetup) {
        Object obj = null;
        ForgeSetup forgeSetup2;
        if (forgeSetup.isSameForAll()) {
            Iterable slots = forgeSetup.getSlots();
            boolean flag;
            if (slots instanceof Collection && ((Collection) slots).isEmpty()) {
                flag = true;
            } else {
                label87: {
                    for (Object item : slots) {
                        String str = (String) item;
                        if (str != null) {
                            flag = false;
                            break label87;
                        }
                    }
                    flag = true;
                }
            }
            List list;
            if (!flag) {
                list = forgeSetup.getSlots();
            } else {
                byte sizeDp = 7;
                ArrayList list2 = new ArrayList(sizeDp);
                for (int i = 0; i < sizeDp; i++) {
                    list2.add(forgeSetup.getAll());
                }
                list = list2;
            }
            List list3 = list;
            forgeSetup2 = ForgeSetup.copyWithDefaults(forgeSetup, false, null, list3, 2, null);
        } else {
            forgeSetup2 = forgeSetup;
            boolean matched = true;
            String all = forgeSetup.getAll();
            if (all == null) {
                Iterable slots2 = forgeSetup.getSlots();
                boolean matched2 = true;
                Iterator it = slots2.iterator();
                obj = null;
                while (it.hasNext()) {
                        Object item2 = it.next();
                        String text = (String) item2;
                        if (text == null) {
                            continue;
                        }
                        obj = item2;
                        break;
                    }
                Object item3 = obj;
                forgeSetup2 = forgeSetup;
                matched = matched2;
                all = (String) item3;
            }
            forgeSetup2 = ForgeSetup.copyWithDefaults(forgeSetup2, matched, all, null, 4, null);
        }
        return forgeSetup2;
    }

    private static final ForgeSetup getStateHolder(androidx.compose.runtime.State state) {
        return (ForgeSetup) state.getValue();
    }

    public static final Unit renderContent(boolean flag, String str, double doubleVal, Function0 action, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(flag, str, doubleVal, action, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final void renderSection(String str, boolean flag, boolean flag2, boolean flag3, boolean flag4, double doubleVal, Function0 action, Function0 action2, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(889754394);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(flag4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(doubleVal) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(action) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(action2) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(callback) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            ForgeRecipe forgeRecipe = ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(str);
            boolean matched = flag2 || !flag;
            Object obj = composer2.rememberedValue();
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
            long val;
            if (flag2) {
                composer2.startReplaceGroup(355496901);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            } else if (flag) {
                composer2.startReplaceGroup(355498637);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
                val = color;
            } else if (!flag3 && !isStateHolderSecondary(state)) {
                composer2.startReplaceGroup(355502797);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(355500908);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag2) {
                composer2.startReplaceGroup(355506565);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            } else if (flag3) {
                composer2.startReplaceGroup(355507975);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else if (isStateHolderSecondary(state) && matched) {
                composer2.startReplaceGroup(355510380);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(355512001);
                long color6 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color6;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            obj = matched ? ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(Modifier.Companion, PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28) : ComposeInteraction.hoverable(Modifier.Companion, mutableInteractionSource2, false, 2);
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Modifier.Companion, FACTOR), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestampAlternate(state2), null, 2);
            byte sizeDp2 = 1;
            Modifier modifier2 = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp2), resolveTimestampPrimary(state3), NebulaUiPrimitives.getCORNER_SHAPE()).then((Modifier) obj);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp3 = 48;
            boolean matched3 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            if (flag) {
                composer2.startReplaceGroup(1614460092);
                Painter painter = ComposeImageResources.rememberIconPainter("lock", composer2, 6);
                long color7 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                item = Modifier.Companion;
                byte sizeDp4 = 14;
                Modifier modifier4 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Locked", modifier4, color7, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else if (str != null) {
                composer2.startReplaceGroup(329183043);
                item = Modifier.Companion;
                byte sizeDp5 = 20;
                boolean matched4 = false;
                item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp5));
                boolean matched5 = false;
                boolean matched6 = false;
                Object item2 = null;
                matched4 = (index & 14) == 4 | composer2.changedInstance(forgeRecipe);
                Object cachedValue = composer2.rememberedValue();
                Object item3;
                if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                    item3 = cachedValue;
                } else {
                    Object item4 = null;
                    boolean matched7 = false;
                    boolean matched8 = false;
                    Modifier modifier5 = (Modifier) item;
                    Function0 action3 = () -> ItemPickerDialogWidget.resolveItemStack(str, forgeRecipe);
                    item = modifier5;
                    matched5 = matched8;
                    matched6 = matched7;
                    item2 = item4;
                    composer2.updateRememberedValue(action3);
                    item3 = action3;
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt((Modifier) item, matched5, matched6, (Function2) item2, (Function0) item3, 7, null), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1614832309);
                Painter painter2 = ComposeImageResources.rememberIconPainter("anvil", composer2, 6);
                long color8 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), !isStateHolderSecondary(state) && !flag3 ? 0.35F : 0.7F);
                item = Modifier.Companion;
                byte sizeDp6 = 18;
                Modifier modifier6 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp6));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, "Pick an item", modifier6, color8, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            String text = flag ? "Locked" : (forgeRecipe != null ? forgeRecipe.getActiveLabel() + ", " + KotlinStdlib.durationToString(resolveTimestamp(forgeRecipe, doubleVal)) : str);
            if (text != null && isStateHolderSecondary(state) && !flag4) {
                composer2.startReplaceGroup(-1782810540);
                renderSection(text, composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(567467330);
                composer2.endReplaceGroup();
            }
            renderSection(flag3, str, doubleVal, action2, callback, composer2, 14 & index >> 9 | 112 & index << 3 | 896 & index >> 9 | 7168 & index >> 12 | 57344 & index >> 12);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(str, flag, flag2, flag3, flag4, doubleVal, action, action2, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactor(state));
        return Unit.INSTANCE;
    }

    public static final ForgeSetup resolveText(String str, int idx, ForgeSetup forgeSetup) {
        ForgeSetup forgeSetup2;
        if (forgeSetup.isSameForAll()) {
            forgeSetup2 = ForgeSetup.copyWithDefaults(forgeSetup, false, str, null, 5, null);
        } else {
            List list = CollectionsKt.toMutableList(forgeSetup.getSlots());
            Object obj = null;
            boolean flag = false;
            list.set(idx, str);
            forgeSetup2 = ForgeSetup.copyWithDefaults(forgeSetup, flag, (String) obj, list, 3, null);
        }
        return forgeSetup2;
    }

    private static final void renderSection(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(331290730);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Popup_skikoKt.Popup(TooltipPopupPositionProvider.INSTANCE, null, null, (((kotlin.jvm.functions.Function2) ComposableLambdaKt.rememberComposableLambda(233416460, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3078, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveTarget(ForgeSetupSettingState forgeSetupSettingState, Function1 callback) {
        forgeSetupSettingState.updateValue(callback.invoke(forgeSetupSettingState.getSetting().getValue()));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, boolean flag, boolean flag2, boolean flag3, boolean flag4, double doubleVal, Function0 action, Function0 action2, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(str, flag, flag2, flag3, flag4, doubleVal, action, action2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, MutableState state) {
        resetUiStateAlt(state, null);
        callback.invoke(((kotlin.jvm.functions.Function1) forgeSetup -> ItemPickerDialogWidget.resolveTarget((ForgeSetup) forgeSetup)));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ForgeSetupSettingState forgeSetupSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(forgeSetupSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, Function1 callback, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 0;
            Object remembered = ComposeStateUtils.remember(composer, () -> new FocusRequester());
            FocusRequester focusRequester2 = (FocusRequester) remembered;
            remembered = Unit.INSTANCE;
            sizeDp = 0;
            Object remembered2 = ComposeStateUtils.remember(composer, () -> new ItemPickerDialogWidget.PrimaryAsyncTask(focusRequester2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer, 6);
            String text = resolveText(state);
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 8;
            Modifier modifier = ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp));
            remembered = text;
            Object cachedValue = composer.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                remembered2 = ((kotlin.jvm.functions.Function1) str -> ItemPickerDialogWidget.resolveUiState(state, (java.lang.String) str));
                remembered = text;
                Function1 callback2 = (Function1) remembered2;
                composer.updateRememberedValue(callback2);
                remembered2 = callback2;
            } else {
                remembered2 = cachedValue;
            }
            remembered2 = (Function1) remembered2;
            Modifier modifier2 = modifier;
            String text2 = "Search items...";
            String text3 = "search";
            boolean matched = false;
            boolean matched2 = false;
            Object item = null;
            byte sizeDp2 = 0;
            Object item2 = null;
            Object item3 = null;
            FocusRequester focusRequester3 = focusRequester2;
            Object item4 = null;
            boolean matched3 = composer.changedInstance(list) | composer.changed(callback);
            cachedValue = composer.rememberedValue();
            Object item5;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                byte sizeDp3 = 0;
                Object item9 = null;
                boolean matched4 = false;
                boolean matched5 = false;
                String text4 = "search";
                String text5 = "Search items...";
                Function1 callback3 = (Function1) remembered2;
                String text6 = (String) remembered;
                Function0 action = () -> ItemPickerDialogWidget.resolveItems(list, callback);
                remembered = text6;
                remembered2 = callback3;
                modifier2 = modifier;
                text2 = text5;
                text3 = text4;
                matched = matched5;
                matched2 = matched4;
                item = item9;
                sizeDp2 = sizeDp3;
                item2 = item8;
                item3 = item7;
                focusRequester3 = focusRequester2;
                item4 = item6;
                composer.updateRememberedValue(action);
                item5 = action;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function1) remembered2, modifier2, text2, text3, matched, matched2, (TextStyle) item, sizeDp2, (KeyboardOptions) item2, (VisualTransformation) item3, focusRequester3, (Function2) item4, (Function0) item5, composer, 28080, 48, 6112);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContentAlt(String str, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (str == null) {
                composer.startReplaceGroup(-443057519);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(-443056074);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Empty", null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback) {
        callback.invoke(null);
        return Unit.INSTANCE;
    }

    public static final ItemStack resolveItemStack(ForgeRecipe forgeRecipe) {
        return resolveItemStackPrimary(forgeRecipe.getLabel(), forgeRecipe);
    }

    private static final ItemStack resolveItemStackPrimary(String str, ForgeRecipe forgeRecipe) {
        if (forgeRecipe != null) {
            String currentLabel = forgeRecipe.getCurrentLabel();
            if (currentLabel != null) {
                String text = currentLabel;
                ItemStack itemStack = SkyBlockItemIconResolver.INSTANCE.getItemStack(str, text);
                if (itemStack != null) {
                    return itemStack;
                }
            }
        }
        return SkyBlockItemIconResolver.INSTANCE.getItemStack(str);
    }

    public static final void renderSection(ForgeSetupSettingState forgeSetupSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        Object obj = null;
        composer2 = composer2.startRestartGroup(2109326763);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(forgeSetupSettingState) : composer2.changedInstance(forgeSetupSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = forgeSetupSettingState.observeAsState(composer2, ForgeSetupSettingState.STABILITY_FLAGS | 14 & index);
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(forgeSetupSettingState);
            Object cachedCb = composer2.rememberedValue();
            Object item;
            if (!flag && cachedCb != Composer.Companion.getEmpty()) {
                item = cachedCb;
            } else {
                Function1 callback2 = callback -> ItemPickerDialogWidget.resolveTarget(forgeSetupSettingState, (kotlin.jvm.functions.Function1) callback);
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Function1 callback3 = (Function1) item;
            ForgeState forgeState = ForgeStateStorage.INSTANCE.getForgeState();
            double value = (double) 1;
            Double cachedValue = MiningStatsFetcher.INSTANCE.getScore();
            double value2;
            if (cachedValue != null) {
                value2 = cachedValue;
            } else {
                Double value3 = forgeState != null ? forgeState.getQuickForge() : null;
                value2 = value3 != null ? value3 : 0.0;
            }
            double value4 = value - value2;
            boolean isSameForAll = getStateHolder(state).isSameForAll();
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = cachedValue2;
            }
            MutableState state3 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state4 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (!isSameForAll) {
                composer2.startReplaceGroup(-161520682);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            } else if (resolveIndex(state3) == null && !isStateHolder(state4)) {
                composer2.startReplaceGroup(-161516226);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-161518115);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (!isSameForAll) {
                composer2.startReplaceGroup(-161512266);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            } else if (resolveIndex(state3) != null) {
                composer2.startReplaceGroup(-161510472);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (isStateHolder(state4)) {
                composer2.startReplaceGroup(-161508291);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(-161506670);
                long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            cachedValue2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state6 = AnimateAsStateKt.animateFloatAsState(isSameForAll ? 1.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            SettingRowContainer.renderSection(forgeSetupSettingState.getSetting().getName(), forgeSetupSettingState.getSetting().getDescription(), null, forgeSetupSettingState, ItemPickerDialogWidget.EmptyOverlayContent.INSTANCE.getEmptyContentLambda(), composer2, 24576 | ForgeSetupSettingState.STABILITY_FLAGS << 9 | 7168 & index << 9, 4);
            item = Modifier.Companion;
            byte sizeDp2 = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 20;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 14;
            Modifier modifier4 = ComposeLayout.paddingLTRB((Modifier) item, dpSize, 0.0F, dpSize2, ComposeUnits.dp((float) sizeDp2), 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(Modifier.Companion, NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestampSecondary(state5), null, 2);
            byte sizeDp4 = 1;
            Modifier modifier6 = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp4), resolveTimestamp((androidx.compose.runtime.State) cachedValue2), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, false, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            short mask2 = 384;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            Composer composer6 = composer2;
            composer2.startReplaceGroup(-1196560515);
            for (int i = 0; i < 7; i++) {
                if (i > 0) {
                    composer6.startReplaceGroup(1561368947);
                    Modifier modifier8 = ComposeLayout.sizeWH(Modifier.Companion, PRIMARY_FACTOR, FACTOR);
                    Alignment center = Alignment.Companion.getCenter();
                    byte sizeDp5 = 54;
                    boolean matched = false;
                    MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
                    ComposeLayoutHelpers.beginLayoutNode(composer6, measurePolicy4, modifier8);
                    item = Modifier.Companion;
                    byte sizeDp6 = 1;
                    boolean matched2 = false;
                    float dpSize3 = ComposeUnits.dp((float) sizeDp6);
                    sizeDp6 = 16;
                    matched2 = false;
                    item = ComposeLayout.sizeWH((Modifier) item, dpSize3, ComposeUnits.dp((float) sizeDp6));
                    matched2 = composer6.changed(state6);
                    Object cachedValue3 = composer6.rememberedValue();
                    Object item2;
                    if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                        item2 = cachedValue3;
                    } else {
                        Modifier modifier10 = (Modifier) item;
                        Function1 callback4 = graphicsLayerScope -> ItemPickerDialogWidget.resolveStateHolder(state6, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                        item = modifier10;
                        Function1 callback5 = callback4;
                        composer6.updateRememberedValue(callback5);
                        item2 = callback5;
                    }
                    BoxKt.Box(ComposeGraphics.backgroundDefault(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), ThemeColors.INSTANCE.divider(composer6, 6), null, 2), composer6, 0);
                    composer6.endNode();
                    composer6.endReplaceGroup();
                } else {
                    composer6.startReplaceGroup(1561805241);
                    composer6.endReplaceGroup();
                }
                label227: {
                    item = isSameForAll ? getStateHolder(state).getAll() : (String) getStateHolder(state).getSlots().get(i);
                    if (forgeState != null) {
                        List slots = forgeState.getSlots();
                        if (slots != null) {
                            ForgeSlot orNull = (ForgeSlot) CollectionsKt.getOrNull(slots, i);
                            if (orNull != null) {
                                obj = orNull.getState();
                                break label227;
                            }
                        }
                    }
                    obj = null;
                }
                boolean matched3 = obj == ForgeSlotState.UNAVAILABLE;
                boolean matched4 = isSameForAll;
                Integer intVal = resolveIndex(state3);
                boolean matched5 = intVal != null && intVal == i;
                boolean matched6 = resolveIndex(state3) != null;
                double value5 = value4;
                boolean changed = composer6.changed(i);
                Object cachedValue4 = composer6.rememberedValue();
                Object item3;
                if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                    item3 = cachedValue4;
                } else {
                    boolean matched7 = matched6;
                    boolean matched8 = matched5;
                    boolean matched9 = matched3;
                    String text = (String) item;
                    final int captured1 = i;
                    Function0 action = () -> ItemPickerDialogWidget.resolveCount(captured1, state3);
                    item = text;
                    matched3 = matched9;
                    matched4 = isSameForAll;
                    matched5 = matched8;
                    matched6 = matched7;
                    value5 = value4;
                    composer6.updateRememberedValue(action);
                    item3 = action;
                }
                item3 = (Function0) item3;
                changed = false;
                cachedValue4 = composer6.rememberedValue();
                Object item4;
                if (cachedValue4 == Composer.Companion.getEmpty()) {
                    Function0 action2 = (Function0) item3;
                    double value6 = value5;
                    boolean matched10 = matched6;
                    boolean matched11 = matched5;
                    boolean matched12 = matched4;
                    boolean matched13 = matched3;
                    String text2 = (String) item;
                    Function0 action3 = () -> ItemPickerDialogWidget.resolveUiState(state3);
                    item = text2;
                    matched3 = matched13;
                    matched4 = matched12;
                    matched5 = matched11;
                    matched6 = matched10;
                    value5 = value6;
                    item3 = action2;
                    composer6.updateRememberedValue(action3);
                    item4 = action3;
                } else {
                    item4 = cachedValue4;
                }
                item4 = (Function0) item4;
                changed = composer6.changed(callback3) | composer6.changed(i);
                cachedValue4 = composer6.rememberedValue();
                Object item5;
                if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                    item5 = cachedValue4;
                } else {
                    Function0 action4 = (Function0) item4;
                    Function0 action5 = (Function0) item3;
                    double value7 = value5;
                    boolean matched14 = matched6;
                    boolean matched15 = matched5;
                    boolean matched16 = matched4;
                    boolean matched17 = matched3;
                    String text3 = (String) item;
                    final int captured2 = i;
                    Function1 callback6 = str -> ItemPickerDialogWidget.resolveTransformCallback(callback3, state3, captured2, (java.lang.String) str);
                    item = text3;
                    matched3 = matched17;
                    matched4 = matched16;
                    matched5 = matched15;
                    matched6 = matched14;
                    value5 = value7;
                    item3 = action5;
                    item4 = action4;
                    composer6.updateRememberedValue(callback6);
                    item5 = callback6;
                }
                renderSection((String) item, matched3, matched4, matched5, matched6, value5, (Function0) item3, (Function0) item4, (Function1) item5, composer6, 12582912);
            }
            composer6.endReplaceGroup();
            composer2.endNode();
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource4 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state7 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource4, composer2, 6);
            Modifier modifier11 = ComposeInteraction.hoverable(Modifier.Companion, mutableInteractionSource4, false, 2);
            byte sizeDp7 = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched18 = false;
            MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched18);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier11);
            byte sizeDp8 = 28;
            byte sizeDp9 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp8);
            sizeDp9 = 14;
            boolean matched19 = false;
            float dpSize5 = ComposeUnits.dp((float) sizeDp9);
            item = "link-2";
            String text4 = "Same item in every slot";
            matched19 = composer2.changed(callback3);
            Object cachedValue5 = composer2.rememberedValue();
            Object item6;
            if (!matched19 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                String text5 = "Same item in every slot";
                String text6 = "link-2";
                Function0 action6 = () -> ItemPickerDialogWidget.resolveTransformCallback(callback3, state3);
                item = text6;
                text4 = text5;
                composer2.updateRememberedValue(action6);
                item6 = action6;
            }
            NebulaUiPrimitives.renderSectionAlt((String) item, text4, (Function0) item6, null, false, false, isSameForAll, dpSize4, dpSize5, composer2, 113246262, 56);
            if (isStateHolderPrimary(state7)) {
                composer2.startReplaceGroup(-2101485180);
                renderSection("Same item in every slot", composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-721507113);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(forgeSetupSettingState, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean isStateHolderSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static {
        short shortVal = 36;
        FACTOR = ComposeUnits.dp((float) shortVal);
        shortVal = (byte) 6;
        PRIMARY_FACTOR = ComposeUnits.dp((float) shortVal);
        shortVal = 280;
        SECONDARY_FACTOR = ComposeUnits.dp((float) shortVal);
    }

    private static final Integer resolveIndex(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Integer) state2.getValue();
    }

    public static final Unit renderContent(String str, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 6;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ThemeColors.INSTANCE.surface(composer, 6), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long color2 = ThemeColors.INSTANCE.divider(composer, 6);
            sizeDp = 6;
            Companion = ComposeGraphics.border(Companion, dpSize, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 8;
            dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131048);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, Function1 callback, List list, double doubleVal, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean flag = str == null;
            boolean changed = composer2.changed(callback);
            Object obj = composer2.rememberedValue();
            Object item2;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Function0 action = () -> ItemPickerDialogWidget.resolveTransformCallback(callback);
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            NebulaDropdownMenu.renderSection((Function0) item2, null, flag, null, ComposableLambdaKt.rememberComposableLambda(-1475319740, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ItemPickerDialogWidget.renderContentAlt(str, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            Iterable iterable = list;
            for (Object item : iterable) {
                obj = (ForgeRecipe) item;
                boolean matched = Objects.equals(((ForgeRecipe) obj).getLabel(), str);
                boolean matched2 = composer2.changed(callback) | composer2.changedInstance(obj);
                Object cachedValue = composer2.rememberedValue();
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    final ForgeRecipe captured4 = (ForgeRecipe) obj;
                    Function0 action2 = () -> ItemPickerDialogWidget.resolveTransformCallbackAlt(callback, captured4);
                    composer2.updateRememberedValue(action2);
                    item2 = action2;
                }
                final ForgeRecipe captured5 = (ForgeRecipe) obj;
                NebulaDropdownMenu.renderSection((Function0) item2, null, matched, null, ComposableLambdaKt.rememberComposableLambda(-279477310, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ItemPickerDialogWidget.renderContentAlt(captured5, matched, doubleVal, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(ForgeRecipe forgeRecipe, double doubleVal) {
        double value = (double) forgeRecipe.getLastTimestamp() * doubleVal;
        return value > 3600.0 ? DurationKt.toDuration(MathKt.roundToLong(value / (double) 60), DurationUnit.MINUTES) : DurationKt.toDuration(MathKt.roundToLong(value), DurationUnit.SECONDS);
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveItems(List list, Function1 callback) {
        ForgeRecipe forgeRecipe = (ForgeRecipe) CollectionsKt.singleOrNull(list);
        if (forgeRecipe != null) {
            ForgeRecipe forgeRecipe2 = forgeRecipe;
            callback.invoke(forgeRecipe2.getLabel());
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampAlternate(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final void resetUiStateAlt(MutableState state, Integer intVal) {
        state.setValue(intVal);
    }

    public static final Unit resolveTransformCallback(Function1 callback, MutableState state, int idx, String str) {
        resetUiStateAlt(state, null);
        callback.invoke(((kotlin.jvm.functions.Function1) forgeSetup -> ItemPickerDialogWidget.resolveText(str, idx, (ForgeSetup) forgeSetup)));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackAlt(Function1 callback, ForgeRecipe forgeRecipe) {
        callback.invoke(forgeRecipe.getLabel());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ForgeRecipe forgeRecipe, boolean flag, double doubleVal, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 16;
            boolean matched = false;
            Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            boolean matched2 = false;
            boolean matched3 = false;
            Object obj = null;
            matched = composer.changedInstance(forgeRecipe);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Object item2 = null;
                boolean matched4 = false;
                boolean matched5 = false;
                Modifier modifier = Companion;
                Function0 action = () -> ItemPickerDialogWidget.resolveItemStack(forgeRecipe);
                Companion = modifier;
                matched2 = matched5;
                matched3 = matched4;
                obj = item2;
                composer.updateRememberedValue(action);
                item = action;
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(Companion, matched2, matched3, (Function2) obj, (Function0) item, 7, null), composer, 0);
            Companion = Modifier.Companion;
            sizeDp = 8;
            matched = false;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp)), composer, 6);
            String activeLabel = forgeRecipe.getActiveLabel();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (flag) {
                composer.startReplaceGroup(2005254383);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(2005255373);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(activeLabel, modifier2, val2, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer, 24576, 24960, 110568);
            Companion = Modifier.Companion;
            sizeDp = 8;
            matched = false;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp)), composer, 6);
            String str = KotlinStdlib.durationToString(resolveTimestamp(forgeRecipe, doubleVal));
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
            long sp2 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style2, composer, 24576, 24576, 114666);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(boolean flag, String str, double doubleVal, Function0 action, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1218575274);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(doubleVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            short mask = 0;
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState state2 = (MutableState) remembered;
            String text = resolveText(state2);
            boolean changed = composer2.changed(text);
            Object cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                remembered = cachedValue;
            } else {
                Iterable items = ForgeRecipeCatalog.INSTANCE.getITEMS();
                Collection list = new ArrayList();
                for (Object item : items) {
                    ForgeRecipe forgeRecipe = (ForgeRecipe) item;
                    if (StringsKt.isBlank(resolveText(state2)) || StringsKt.contains(forgeRecipe.getActiveLabel(), StringsKt.trim(resolveText(state2)).toString(), true)) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                composer2.updateRememberedValue(list2);
                remembered = list2;
            }
            List list3 = (List) remembered;
            remembered = flag;
            matched = (index & 14) == 4;
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> new ItemPickerDialogWidget.AsyncTask(flag, state2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 14 & index);
            mask = 340;
            matched = false;
            NebulaDropdownMenu.renderSection(flag, action, SECONDARY_FACTOR, ComposeUnits.dp((float) mask), 0L, null, ComposableLambdaKt.rememberComposableLambda(9779160, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(list3, callback, state2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-1948848151, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ItemPickerDialogWidget.renderContent(str, callback, list3, doubleVal, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14159232 | 14 & index | 112 & index >> 6, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.renderContent(flag, str, doubleVal, action, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateAlt(state, null);
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final boolean enabled;

        public final MutableState uiState;

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ItemPickerDialogWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.enabled) {
                        ItemPickerDialogWidget.processUiState(this.uiState, "");
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(boolean enabled2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemPickerDialogWidget.AsyncTask(this.enabled, this.uiState, continuation);
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusRequester focusRequester;

        public PrimaryAsyncTask(FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemPickerDialogWidget.PrimaryAsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ItemPickerDialogWidget.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

   public final static class EmptyOverlayContent {
      public static final ItemPickerDialogWidget.EmptyOverlayContent INSTANCE = new ItemPickerDialogWidget.EmptyOverlayContent();
      public static Function2 emptyContentLambda = ComposableLambdaKt.composableLambdaInstance(230240245, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ItemPickerDialogWidget.EmptyOverlayContent.renderEmptyContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getEmptyContentLambda() {
         return emptyContentLambda;
      }

      public static final Unit renderEmptyContent(Composer composer, int idx) {
         if (!composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

    public static final class TooltipPopupPositionProvider extends PopupPositionProviderAdapter {
       public static final TooltipPopupPositionProvider INSTANCE = new TooltipPopupPositionProvider();

       public long calculatePosition_llwVHH4(IntRect intRect, long longVal, LayoutDirection layoutDirection, long longVal2) {
          int idx = ComposeTextUnitReflectBridge.IntOffset_getX_impl(ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(intRect));
          idx -= (int)(longVal2 >> 32) / 2;
          int index = (int)(longVal >> 32);
          int index2 = RangesKt.coerceIn(idx, 0, RangesKt.coerceAtLeast(index - (int)(longVal2 >> 32), 0));
          int index3 = intRect.getBottom() + 4;
          return ComposeUnits.intOffset((long)index2 << 32 | (long)index3 & 4294967295L);
       }
    }
}
