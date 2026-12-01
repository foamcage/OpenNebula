package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.window.SingleWindowApplicationScope;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.util.Util;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.dashboard.DashboardCalendarPanel;
import zip.nebula.client.ui.screen.settings.ClientSettingsScreen;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
public final class ClientNavigationShell {

    public static final List items;

    public static final List primaryItems;

    public static final List secondaryItems;

    public static final Unit renderContent(ClientNavigationShell.NavigationRoute navigationRoute, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            navigationRoute.getScreen().invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, MutableState state, String str3, boolean flag, int idx, Composer composer, int changed) {
        renderSection(str, str2, state, str3, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(NavController navController, ModuleNavigationState moduleNavigationState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer2, int idx) {
        Pair pair = null;
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object navController2;
            if (navController == null) {
                composer2.startReplaceGroup(1181262805);
                NavController navController3 = LocalNavController.rememberUiValue(((ClientNavigationShell.NavigationRoute) CollectionsKt.first(items)).getNavData().getId(), composer2, 0);
                composer2.endReplaceGroup();
                navController2 = navController3;
            } else {
                composer2.startReplaceGroup(1181262030);
                composer2.endReplaceGroup();
                navController2 = navController;
            }
            NavController navController4 = ((NavController) navController2);
            androidx.compose.runtime.State currentRoute = navController4.getCurrentRoute();
            ModuleNavigationState moduleNavigationState2;
            if (moduleNavigationState == null) {
                composer2.startReplaceGroup(-2035370072);
                Object obj = composer2.rememberedValue();
                if (obj == Composer.Companion.getEmpty()) {
                    Object moduleNavigationState3 = new ModuleNavigationState();
                    composer2.updateRememberedValue(moduleNavigationState3);
                    navController2 = ((moduleNavigationState3));
                } else {
                    navController2 = obj;
                }
                Object moduleNavigationState4 = (navController2);
                composer2.endReplaceGroup();
                moduleNavigationState2 = ((ModuleNavigationState) moduleNavigationState4);
            } else {
                composer2.startReplaceGroup(1181268022);
                composer2.endReplaceGroup();
                moduleNavigationState2 = moduleNavigationState;
            }
            ModuleNavigationState moduleNavigationState5 = moduleNavigationState2;
            ModuleBase selectedModule = moduleNavigationState5.getSelectedModule();
            ModuleBase moduleBase = Objects.equals(getTextAlt(currentRoute), "modules") ? selectedModule : null;
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue != Composer.Companion.getEmpty()) {
                navController2 = cachedValue;
            } else {
                Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
                Collection list = new ArrayList();
                for (Object item : registered_modules) {
                    ModuleBase moduleBase2 = (ModuleBase) item;
                    if (moduleBase2.isAccessible()) {
                        list.add(item);
                    }
                }
                registered_modules = (List) list;
                list = new ArrayList(CollectionsKt.collectionSizeOrDefault(registered_modules, 10));
                for (Object item2 : registered_modules) {
                    ModuleBase moduleBase3 = (ModuleBase) item2;
                    list.add(moduleBase3.getCategoryName());
                }
                Object list2 = CollectionsKt.distinct((List) list);
                composer2.updateRememberedValue(list2);
                navController2 = ((list2));
            }
            Object list3 = (navController2);
            String textAlt = getTextAlt(currentRoute);
            boolean matched = composer2.changed(textAlt) | composer2.changed(moduleBase);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                navController2 = cachedValue2;
            } else {
                Object state = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(state);
                navController2 = ((state));
            }
            Object state2 = (navController2);
            boolean changed = composer2.changed(state2);
            cachedValue2 = composer2.rememberedValue();
            if (!changed && cachedValue2 != Composer.Companion.getEmpty()) {
                navController2 = cachedValue2;
            } else {
                Object action = (kotlin.jvm.functions.Function0) (() -> ClientNavigationShell.resolveUiState(((MutableState) state2)));
                composer2.updateRememberedValue(action);
                navController2 = ((action));
            }
            Object action2 = (navController2);
            cachedValue = getTextAlt(currentRoute);
            boolean matched2 = composer2.changed(cachedValue) | composer2.changed(moduleBase);
            Object cachedValue3 = composer2.rememberedValue();
            boolean matched3 = false;
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                navController2 = cachedValue3;
            } else {
                Iterable iterable = items;
                Iterator it = iterable.iterator();
                navController2 = null;
                while (it.hasNext()) {
                        Object item3 = it.next();
                        ClientNavigationShell.NavigationRoute navigationRoute = (ClientNavigationShell.NavigationRoute) item3;
                        if (!Objects.equals(navigationRoute.getNavData().getId(), getTextAlt(currentRoute))) {
                            continue;
                        }
                        navController2 = item3;
                        break;
                    }
                Object navigationRoute2;
                String str;
                label183: {
                    navigationRoute2 = (navController2);
                    if (navigationRoute2 != null) {
                        NavigationItemData navData = ((ClientNavigationShell.NavigationRoute) navigationRoute2).getNavData();
                        if (navData != null) {
                            str = navData.getTitle();
                            if (str != null) {
                                break label183;
                            }
                        }
                    }
                    str = "";
                }
                String text;
                label228: {
                    if (moduleBase != null) {
                        text = moduleBase.getModuleName();
                        if (text != null) {
                            break label228;
                        }
                    }
                    if (navigationRoute2 != null) {
                        NavigationItemData navData2 = ((ClientNavigationShell.NavigationRoute) navigationRoute2).getNavData();
                        if (navData2 != null) {
                            text = navData2.getSubtitle();
                            break label228;
                        }
                    }
                    text = "";
                }
                pair = new Pair(str, text);
                Object pair2 = pair;
                composer2.updateRememberedValue(pair2);
                navController2 = ((pair2));
            }
            Object pair3 = (navController2);
            cachedValue = (String) ((Pair) pair3).component1();
            String text2 = (String) ((Pair) pair3).component2();
            String textAlt2 = getTextAlt(currentRoute);
            matched3 = composer2.changed(textAlt2) | composer2.changed(moduleBase);
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched3 && cachedValue4 != Composer.Companion.getEmpty()) {
                navController2 = cachedValue4;
            } else {
                String text3;
                if (moduleBase != null) {
                    text3 = "Search " + moduleBase.getModuleName() + " settings...";
                } else {
                    label161: {
                        String textAlt3 = getTextAlt(currentRoute);
                        switch(textAlt3.hashCode()) {
                            case -925132982:
                                if (textAlt3.equals("routes")) {
                                    text3 = "Search routes...";
                                    break label161;
                                }
                                break;
                            case 503572695:
                                if (textAlt3.equals("keybinds")) {
                                    text3 = "Search keybinds...";
                                    break label161;
                                }
                                break;
                            case 1227433863:
                                if (textAlt3.equals("modules")) {
                                    text3 = "Search modules & settings...";
                                    break label161;
                                }
                                break;
                            case 1434631203:
                                if (textAlt3.equals("settings")) {
                                    text3 = "Search settings...";
                                    break label161;
                                }
                        }
                        text3 = "Search...";
                    }
                }
                Object text4 = text3;
                composer2.updateRememberedValue(text4);
                navController2 = ((text4));
            }
            cachedValue2 = (java.lang.String)(navController2);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            cachedValue3 = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) cachedValue3, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier Companion = Modifier.Companion;
            short mask = 24;
            byte sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) mask));
            mask = 1500;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) mask);
            mask = 800;
            sizeDp2 = 0;
            Modifier modifier4 = ComposeLayout.sizeWH(modifier3, dpSize, ComposeUnits.dp((float) mask));
            byte sizeDp3 = 8;
            sizeDp2 = 0;
            Shape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3));
            sizeDp2 = 23;
            byte sizeDp4 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp4 = 14;
            float dpSize3 = ComposeUnits.dp((float) sizeDp4);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp5 = 0;
            byte sizeDp6 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            sizeDp6 = 0;
            float dpSize5 = ComposeUnits.dp((float) sizeDp6);
            long val = (long) Float.floatToRawIntBits(dpSize4);
            long val2 = (long) Float.floatToRawIntBits(dpSize5);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            Modifier modifier5 = ShadowKt.dropShadow(modifier4, shape, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize2, color, dpSize3, val3, 0.387F, 0, 32, null));
            sizeDp2 = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp7 = 48;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion2 = Modifier.Companion;
            short mask2 = 212;
            byte sizeDp8 = 0;
            Modifier modifier7 = ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion2, ComposeUnits.dp((float) mask2)), 0.0F, 1);
            long color2 = ThemeColors.INSTANCE.background(composer2, 6);
            byte sizeDp9 = 8;
            sizeDp8 = 0;
            Modifier modifier8 = ComposeGraphics.background(modifier7, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp9)));
            sizeDp9 = 1;
            sizeDp8 = 0;
            dpSize = ComposeUnits.dp((float) sizeDp9);
            long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp9 = 8;
            sizeDp8 = 0;
            Modifier modifier9 = ComposeGraphics.border(modifier8, dpSize, color3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp9)));
            byte sizeDp10 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched4 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
            int index = 112 & sizeDp10 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier9);
            renderSectionAlt(navController4, getTextAlt(currentRoute), ((List) list3), moduleNavigationState5, composer2, NavController.STABLE_MASK | ModuleNavigationState.COMPOSE_STABILITY << 9);
            composer2.endNode();
            Modifier modifier11 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp8 = 12;
            matched4 = false;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
            sizeDp10 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            index = 112 & sizeDp10 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier11);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier12 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp11 = 58;
            Modifier modifier13 = ComposeLayout.height(modifier12, ComposeUnits.dp((float) sizeDp11));
            long color4 = ThemeColors.INSTANCE.background(composer2, 6);
            sizeDp11 = 8;
            Modifier modifier14 = ComposeGraphics.background(modifier13, color4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            sizeDp11 = 1;
            dpSize = ComposeUnits.dp((float) sizeDp11);
            color3 = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp11 = 8;
            Modifier modifier15 = ComposeGraphics.border(modifier14, dpSize, color3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            sizeDp11 = 8;
            Modifier modifier16 = ClipKt.clip(modifier15, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp12 = 48;
            boolean matched5 = false;
            MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched5);
            int index3 = 112 & sizeDp12 << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier16);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            renderSection((String) cachedValue, text2, ((MutableState) state2), (String) cachedValue2, !Objects.equals(getTextAlt(currentRoute), "profile") && !Objects.equals(getTextAlt(currentRoute), "bound-keybinds"), composer2, 0);
            composer2.endNode();
            Modifier modifier18 = ComposeLayout.fillMaxHeight(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            long color5 = ThemeColors.INSTANCE.background(composer2, 6);
            sizeDp11 = 8;
            Modifier modifier19 = ComposeGraphics.background(modifier18, color5, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            sizeDp11 = 1;
            dpSize = ComposeUnits.dp((float) sizeDp11);
            color3 = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp11 = 8;
            Modifier modifier20 = ComposeGraphics.border(modifier19, dpSize, color3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            sizeDp11 = 8;
            Modifier modifier21 = ClipKt.clip(modifier20, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
            sizeDp12 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            matched5 = false;
            measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched5);
            index3 = 112 & sizeDp12 << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier21);
            boxScope = BoxScopeInstance.INSTANCE;
            ProvidedValue[] providedValues = new ProvidedValue[] { ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST().provides(moduleNavigationState5), GuiNavigationLocals.getLOCAL_CLOSE_CALLBACK().provides(((Function0) action2)) };
            CompositionLocalKt.CompositionLocalProvider(providedValues, ((kotlin.jvm.functions.Function2)(ComposableLambdaKt.rememberComposableLambda(986772537, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContent(navController4, ((MutableState) state2), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 48);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void renderSection(MutableTransitionState mutableTransitionState, NavController navController, ModuleNavigationState moduleNavigationState, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1791642990);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(mutableTransitionState) : composer2.changedInstance(mutableTransitionState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(navController) : composer2.changedInstance(navController)) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(moduleNavigationState) : composer2.changedInstance(moduleNavigationState)) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                mutableTransitionState = null;
            }
            if ((defaultFlags & 2) != 0) {
                navController = null;
            }
            if ((defaultFlags & 4) != 0) {
                moduleNavigationState = null;
            }
            final androidx.compose.animation.core.MutableTransitionState captured1 = mutableTransitionState;
            final NavController captured2 = navController;
            final ModuleNavigationState captured3 = moduleNavigationState;
            NebulaTheme.provideTheme(null, null, null, ComposableLambdaKt.rememberComposableLambda(-75436658, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContentAlt(captured1, captured2, captured3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.animation.core.MutableTransitionState captured4 = mutableTransitionState;
            final NavController captured5 = navController;
            final ModuleNavigationState captured6 = moduleNavigationState;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContent(captured4, captured5, captured6, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSection(String str2, String str3, MutableState state, String str4, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1407593251);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str3) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(state) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str4) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(flag) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            String text = str2;
            String text2 = str3;
            String value = (String) state.getValue();
            boolean matched = (index & 896) == 256;
            Object obj = composer2.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text3 = value;
                Function1 callback = str -> ClientNavigationShell.resolveUiState(state, (java.lang.String) str);
                text = str2;
                text2 = str3;
                value = text3;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            HeaderSearchBar.renderHeaderBar(text, text2, value, (Function1) item, str4, flag, composer2, 14 & index | 112 & index | 57344 & index << 3 | 458752 & index << 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContent(str2, str3, state, str4, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSectionAlt(NavController navController, String str2, List list, ModuleNavigationState moduleNavigationState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-983793533);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(navController) : composer2.changedInstance(navController)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(moduleNavigationState) : composer2.changedInstance(moduleNavigationState)) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            NavController navController2 = navController;
            List list2 = primaryItems;
            String text = str2;
            List list3 = Objects.equals(str2, "modules") ? list : CollectionsKt.emptyList();
            String selectedCategory = moduleNavigationState.getSelectedCategory();
            if (selectedCategory == null) {
                selectedCategory = (String) CollectionsKt.firstOrNull(list);
                if (selectedCategory == null) {
                    selectedCategory = "";
                }
            }
            boolean flag = (index & 7168) == 2048 || (index & 4096) != 0 && composer2.changedInstance(moduleNavigationState);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = selectedCategory;
                List list4 = list3;
                List list5 = list2;
                kotlin.jvm.functions.Function1 jumpToCategoryRef = ((kotlin.jvm.functions.Function1) objVal -> { ((ModuleNavigationState) moduleNavigationState).scrollToCategory(((String) objVal)); return kotlin.Unit.INSTANCE; });
                navController2 = navController;
                list2 = list5;
                text = str2;
                list3 = list4;
                selectedCategory = text2;
                composer2.updateRememberedValue(jumpToCategoryRef);
                item = jumpToCategoryRef;
            }
            item = (Function1) item;
            flag = (index & 7168) == 2048 || (index & 4096) != 0 && composer2.changedInstance(moduleNavigationState);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function1) (str -> ClientNavigationShell.resolveModules(moduleNavigationState, (java.lang.String) str)));
            SidebarNavigation.renderSidebar(navController2, list2, text, list3, selectedCategory, (Function1) item, (Function1) remembered, composer2, NavController.STABLE_MASK | 14 & index | 896 & index << 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContentAlt(navController, str2, list, moduleNavigationState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final int resolveCount(int idx) {
        return idx / 21;
    }

    public static final List getSecondaryItems() {
        return secondaryItems;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        state.setValue(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveModules(ModuleNavigationState moduleNavigationState, String str) {
        if (Objects.equals(str, "modules")) {
            moduleNavigationState.closeModule();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(MutableTransitionState mutableTransitionState, NavController navController, ModuleNavigationState moduleNavigationState, int idx, int index, Composer composer, int changed) {
        renderSection(mutableTransitionState, navController, moduleNavigationState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        state.setValue("");
        return Unit.INSTANCE;
    }

    public static final String getText(MutableState state) {
        Object value = state.getValue();
        String str = (String) value;
        String text = (String) (StringsKt.trim(str).toString().length() >= 2 ? value : null);
        if (text == null) {
            text = "";
        }
        return text;
    }

    static {
        ClientNavigationShell.NavigationRoute[] navigationRoutes = new ClientNavigationShell.NavigationRoute[] { new ClientNavigationShell.NavigationRoute(new NavigationItemData("profile", "user-round", "Profile", "Your personal overview", "Main"), ClientNavigationShell.ComposableSlots.INSTANCE.getKeybindsTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("modules", "layout-grid", "Modules", "Manage modules", "Main"), ClientNavigationShell.ComposableSlots.INSTANCE.getEmptyPlaceholderSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("routes", "map-plus", "Routes", "Manage routes", "Main"), ClientNavigationShell.ComposableSlots.INSTANCE.getSettingsTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("keybinds", "keyboard", "Command Binds", "Custom command keybinds", "Main"), ClientNavigationShell.ComposableSlots.INSTANCE.getDashboardTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("webhooks", "earth", "Webhooks", "Send events to Discord", "Main"), ClientNavigationShell.ComposableSlots.INSTANCE.getMilestonesTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("documentation", "book-text", "Documentation", "Online documentation", "Main", ((kotlin.jvm.functions.Function0) ClientNavigationShell::resolveTarget)), ClientNavigationShell.ComposableSlots.INSTANCE.getClientSettingsTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("settings", "setting", "Settings", "Configure client", "Configuration"), ClientNavigationShell.ComposableSlots.INSTANCE.getPlaceholdersTabSlot()), new ClientNavigationShell.NavigationRoute(new NavigationItemData("bound-keybinds", "keyboard", "Bound Keys", "Every keybind on a keyboard", "Configuration"), ClientNavigationShell.ComposableSlots.INSTANCE.getOutsideGuiTabSlot()) };
        items = CollectionsKt.listOf(navigationRoutes);
        Iterable iterable = items;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            ClientNavigationShell.NavigationRoute navigationRoute = (ClientNavigationShell.NavigationRoute) item;
            list.add(navigationRoute.getNavData());
        }
        primaryItems = (List) list;
        Iterable iterable2 = items;
        list = new ArrayList();
        for (Object item2 : iterable2) {
            ClientNavigationShell.NavigationRoute navigationRoute2 = (ClientNavigationShell.NavigationRoute) item2;
            if (navigationRoute2.getNavData().getOnAction() == null) {
                list.add(item2);
            }
        }
        Iterable iterable3 = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
        for (Object item3 : iterable3) {
            ClientNavigationShell.NavigationRoute navigationRoute3 = (ClientNavigationShell.NavigationRoute) item3;
            list.add(navigationRoute3.getNavData().getId());
        }
        secondaryItems = (List) list;
    }

    private static final String getTextAlt(androidx.compose.runtime.State state) {
        return (String) state.getValue();
    }

    public static final Unit renderContent(NavController navController, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            NavController navController2 = navController;
            Modifier modifier2 = modifier;
            boolean flag = composer.changed(state);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function0 action = () -> ClientNavigationShell.getText(state);
                navController2 = navController;
                modifier2 = modifier;
                composer.updateRememberedValue(action);
                item = action;
            }
            item = (Function0) item;
            Object item2 = null;
            Object item3 = null;
            Object item4 = null;
            Object item5 = null;
            flag = false;
            obj = composer.rememberedValue();
            Object item6;
            if (obj == Composer.Companion.getEmpty()) {
                Object item7 = null;
                Object item8 = null;
                Object item9 = null;
                Object item10 = null;
                Function0 action2 = (Function0) item;
                Modifier modifier3 = modifier2;
                NavController navController3 = navController2;
                Function1 callback = navigationRouteBuilder -> ClientNavigationShell.resolveTarget((NavigationRouteBuilder) navigationRouteBuilder);
                navController2 = navController3;
                modifier2 = modifier3;
                item = action2;
                item2 = item10;
                item3 = item9;
                item4 = item8;
                item5 = item7;
                composer.updateRememberedValue(callback);
                item6 = callback;
            } else {
                item6 = obj;
            }
            NavigationTransitionHost.renderSection(navController2, modifier2, (Function0) item, (EnterTransition) item2, (ExitTransition) item3, (EnterTransition) item4, (ExitTransition) item5, (Function1) item6, composer, 12582960 | NavController.STABLE_MASK, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final MutableTransitionState getMutableTransitionState(androidx.compose.runtime.State state) {
        return (MutableTransitionState) state.getValue();
    }

    private static final int resolveCountAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ((Number) state2.getValue()).intValue();
    }

    public static final Unit renderContentAlt(NavController navController, String str, List list, ModuleNavigationState moduleNavigationState, int idx, Composer composer, int changed) {
        renderSectionAlt(navController, str, list, moduleNavigationState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(MutableTransitionState mutableTransitionState, NavController navController, ModuleNavigationState moduleNavigationState, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            boolean flag = false;
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            MutableState uiState = ClientGuiScreen.INSTANCE.getUiState();
            Integer intVal = resolveCountAlt(uiState);
            flag = composer2.changedInstance(focusManager);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new ClientNavigationShell.AsyncTask(focusManager, null));
            EffectsKt.LaunchedEffect(intVal, (Function2) remembered, composer2, 0);
            androidx.compose.runtime.State transitionState = ClientGuiScreen.INSTANCE.getTransitionState();
            MutableTransitionState mutableTransitionState2 = mutableTransitionState;
            if (mutableTransitionState == null) {
                mutableTransitionState2 = getMutableTransitionState(transitionState);
            }
            MutableTransitionState mutableTransitionState3 = mutableTransitionState2;
            MutableTransitionState mutableTransitionState4 = mutableTransitionState3;
            remembered = null;
            EnterTransition enterTransition = ComposeInteraction.fadeIn(ComposeInteraction.tween(250, 0, EasingFunctionsKt.getEaseOut(), 2), 0.0F, 2);
            Object item = null;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item3 = null;
                EnterTransition enterTransition2 = enterTransition;
                Object item4 = null;
                Function1 callback = number -> ClientNavigationShell.resolveCount(((java.lang.Number) number).intValue());
                mutableTransitionState4 = mutableTransitionState3;
                remembered = item4;
                enterTransition = enterTransition2;
                item = item3;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            } else {
                item2 = cachedValue;
            }
            AnimatedVisibilityKt.AnimatedVisibility(mutableTransitionState4, (Modifier) remembered, enterTransition.plus(ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default((FiniteAnimationSpec) item, (Function1) item2, 1, null)), ExitTransition.Companion.getNone(), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-651284042, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> ClientNavigationShell.renderContent(navController, moduleNavigationState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 196608 | MutableTransitionState.$stable, 18);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(NavigationRouteBuilder navigationRouteBuilder) {
        Iterable iterable = items;
        for (Object item : iterable) {
            ClientNavigationShell.NavigationRoute navigationRoute = (ClientNavigationShell.NavigationRoute) item;
            navigationRouteBuilder.registerRoute(navigationRoute.getNavData().getId(), ComposableLambdaKt.composableLambdaInstance(1146369551, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.renderContent(navigationRoute, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))));
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
      try {
        Util.getPlatform().openUri(new URI("https://docs.nebulaclient.net/"));
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusManager focusManager;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ClientNavigationShell.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(FocusManager focusManager2, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ClientNavigationShell.AsyncTask(this.focusManager, continuation);
        }
    }


   public final static class ComposableSlots {
      public static final ClientNavigationShell.ComposableSlots INSTANCE = new ClientNavigationShell.ComposableSlots();
      public static Function2 keybindsTabSlot = ComposableLambdaKt.composableLambdaInstance(1294008879, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderDashboardTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 emptyPlaceholderSlot = ComposableLambdaKt.composableLambdaInstance(323717872, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderSettingsTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 settingsTabSlot = ComposableLambdaKt.composableLambdaInstance(-646573135, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderMilestonesTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 dashboardTabSlot = ComposableLambdaKt.composableLambdaInstance(-1616864142, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderOutsideGuiTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 milestonesTabSlot = ComposableLambdaKt.composableLambdaInstance(1707812147, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderPlaceholdersTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 clientSettingsTabSlot = ComposableLambdaKt.composableLambdaInstance(737521140, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderEmptySlot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 placeholdersTabSlot = ComposableLambdaKt.composableLambdaInstance(-232769867, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderClientSettingsTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 outsideGuiTabSlot = ComposableLambdaKt.composableLambdaInstance(-1203060874, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ClientNavigationShell.ComposableSlots.renderKeybindsTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function3 windowContentSlot = ComposableLambdaKt.composableLambdaInstance(-488656824, false, ((kotlin.jvm.functions.Function3) (singleWindowApplicationScope, composer, number) -> ClientNavigationShell.ComposableSlots.renderWindowRoot((androidx.compose.ui.window.SingleWindowApplicationScope) singleWindowApplicationScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getSettingsTabSlot() {
         return settingsTabSlot;
      }

      public static final Unit renderKeybindsTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            KeybindsManagerScreen.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getEmptyPlaceholderSlot() {
         return emptyPlaceholderSlot;
      }

      public final Function2 getOutsideGuiTabSlot() {
         return outsideGuiTabSlot;
      }

      public final Function2 getPlaceholdersTabSlot() {
         return placeholdersTabSlot;
      }

      public static final Unit renderEmptySlot(Composer composer, int idx) {
         if (!composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderSettingsTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ModuleSettingsView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getDashboardTabSlot() {
         return dashboardTabSlot;
      }

      public static final Unit renderDashboardTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DashboardCalendarPanel.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderMilestonesTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RoutesBrowserScreen.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderWindowRoot(SingleWindowApplicationScope singleWindowApplicationScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ClientNavigationShell.renderSection(null, null, null, composer, 0, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderClientSettingsTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ClientSettingsScreen.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getMilestonesTabSlot() {
         return milestonesTabSlot;
      }

      public final Function2 getKeybindsTabSlot() {
         return keybindsTabSlot;
      }

      public final Function2 getClientSettingsTabSlot() {
         return clientSettingsTabSlot;
      }

      public static final Unit renderPlaceholdersTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            WebhookEditorPanel.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderOutsideGuiTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CommandBindsEditorUi.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class NavigationRoute {
      public final NavigationItemData navData;
      public final Function2 screen;

      public final NavigationItemData getNavData() {
         return this.navData;
      }

      public NavigationRoute(NavigationItemData navData2, Function2 screen2) {
         this.navData = navData2;
         this.screen = screen2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientNavigationShell.NavigationRoute)) {
            return false;
         } else {
            ClientNavigationShell.NavigationRoute navigationRoute = (ClientNavigationShell.NavigationRoute)other;
            return (Objects.equals(this.navData, navigationRoute.navData)) && (Objects.equals(this.screen, navigationRoute.screen));
         }
      }

      @Override
      public String toString() {
         return "Route(navData=" + this.navData + ", screen=" + this.screen + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.navData.hashCode();
         return idx * 31 + this.screen.hashCode();
      }

      public final Function2 getScreen() {
         return this.screen;
      }
   }
}
