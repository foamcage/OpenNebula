package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudEditorState;
import zip.nebula.client.ui.hud.core.HudGuiComposableSlots;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudOverlayInputHandler;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.ClientGuiScreen;
public final class SidebarNavigation {

    public static final Unit recomposeSubcategoryItem(String str, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderSubcategoryItem(str, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final boolean readHoverState(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit dispatchCategorySelect(Function1 callback, String str) {
        callback.invoke(str);
        return Unit.INSTANCE;
    }

    public static final void renderSidebar(NavController navController, List list, String str2, List list2, String str3, Function1 callback, Function1 callback2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(917077737);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(navController) : composer2.changedInstance(navController)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(str3) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(callback2) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                list2 = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 16) != 0) {
                str3 = "All";
            }
            if ((defaultFlags & 32) != 0) {
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> SidebarNavigation.noopSubcategoryCallback((java.lang.String) str)));
                callback = (Function1) remembered;
            }
            if ((defaultFlags & 64) != 0) {
                Object remembered2 = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> SidebarNavigation.noopCategoryCallback((java.lang.String) str)));
                callback2 = (Function1) remembered2;
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Object Companion = Modifier.Companion;
            short mask = 212;
            Companion = ComposeLayout.fillMaxHeight(ComposeLayout.width(((Modifier) Companion), ComposeUnits.dp((float) mask)), 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier = ComposeLayout.paddingAll(((Modifier) Companion), ComposeUnits.dp((float) sizeDp));
            Horizontal start = Alignment.Companion.getStart();
            Vertical top = Arrangement.INSTANCE.getTop();
            short mask2 = 438;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 64;
            byte sizeDp3 = 0;
            Companion = ComposeLayout.height(((Modifier) Companion), ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 20;
            sizeDp3 = 0;
            Companion = ComposeLayout.paddingLTRB(((Modifier) Companion), ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 0.0F, 14);
            sizeDp2 = 12;
            sizeDp3 = 0;
            Modifier modifier3 = ComposeLayout.paddingLTRB(((Modifier) Companion), 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp2), 7);
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask3 = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
            int index2 = 112 & mask3 << 3;
            int index3 = 896 & index2 << 6;
            int index4 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            Companion = Modifier.Companion;
            byte sizeDp4 = 24;
            Modifier modifier5 = ComposeLayout.size(((Modifier) Companion), ComposeUnits.dp((float) sizeDp4));
            ImageKt.Image(ComposeImageResources.rememberImagePainter("icons/branding/nebula26.png", 0, composer2, 6, 2), "Logo", modifier5, null, null, 0.0F, null, composer2, 432 | Painter.$stable, 120);
            Companion = Modifier.Companion;
            byte sizeDp5 = 14;
            byte sizeDp6 = 0;
            SpacerKt.Spacer(ComposeLayout.width(((Modifier) Companion), ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Nebula", null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getTITLE_STYLE(), 0L, TextUnitKt.getSp(22), FontWeight.Companion.getSemiBold(), null, null, null, null, TextUnitKt.getSp(-0.5), null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777081, null), composer2, 6, 0, 131066);
            composer2.endNode();
            Companion = Modifier.Companion;
            sizeDp2 = 8;
            sizeDp3 = 0;
            SpacerKt.Spacer(ComposeLayout.height(((Modifier) Companion), ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Modifier modifier6 = ComposeLayout.verticalScroll(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), scrollState, false, null, false, 14);
            Horizontal start3 = Alignment.Companion.getStart();
            byte sizeDp7 = 16;
            byte sizeDp8 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            Vertical vertical = horizontalOrVertical;
            short mask4 = 432;
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start3, composer2, 14 & mask4 >> 3 | 112 & mask4 >> 3);
            int index5 = 112 & mask4 << 3;
            index4 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            Composer composer6 = composer2;
            Iterable iterable = list;
            Map map = new LinkedHashMap();
            for (Object item : iterable) {
                NavigationItemData navigationItemData = (NavigationItemData) item;
                String category = navigationItemData.getCategory();
                Object item3 = map.get(category);
                if (item3 == null) {
                    Object list3 = new ArrayList();
                    map.put(category, ((List) list3));
                    Companion = ((list3));
                } else {
                    Companion = item3;
                }
                List list4 = (List) Companion;
                list4.add(item);
            }
            composer2.startReplaceGroup(-145168479);
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                String key = (String) entry.getKey();
                List value = (List) entry.getValue();
                Modifier modifier8 = ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUiReflectBridge.AnimationSpecKt_spring$default(1.0F, 1500.0F, null, 4, null), null, 2, null);
                byte sizeDp9 = 4;
                Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
                byte sizeDp10 = 48;
                Horizontal start4 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical2, start4, composer6, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer6, measurePolicy4, modifier8);
                int index6 = 6 | 112 & sizeDp10 >> 6;
                Composer composer8 = composer6;
                ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp11 = 4;
                float dpSize = ComposeUnits.dp((float) sizeDp11);
                sizeDp11 = 4;
                NebulaUiPrimitives.renderSection(key, ComposeLayout.paddingHV(Companion2, dpSize, ComposeUnits.dp((float) sizeDp11)), composer6, 48, 0);
                composer6.startReplaceGroup(-22173915);
                Iterable iterable2 = value;
                for (Object item2 : iterable2) {
                    NavigationItemData navigationItemData2 = (NavigationItemData) item2;
                    boolean matched = Objects.equals(str2, navigationItemData2.getId());
                    String icon = navigationItemData2.getIcon();
                    String title = navigationItemData2.getTitle();
                    boolean matched2 = matched;
                    boolean matched3 = composer2.changedInstance(navigationItemData2) | composer2.changed(matched) | (index & 3670016) == 1048576 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(navController));
                    Object cachedValue = composer8.rememberedValue();
                    Object item4;
                    if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                        item4 = cachedValue;
                    } else {
                        String text = title;
                        String text2 = icon;
                        final kotlin.jvm.functions.Function1 captured1 = callback2;
                        Function0 action = () -> SidebarNavigation.handleNavItemClick(navigationItemData2, matched, captured1, navController);
                        icon = text2;
                        title = text;
                        matched2 = matched;
                        composer8.updateRememberedValue(action);
                        item4 = action;
                    }
                    renderNavItem(icon, title, matched2, (Function0) item4, composer8, 0);
                    final java.util.List captured2 = list2;
                    final java.lang.String captured3 = str3;
                    final kotlin.jvm.functions.Function1 captured4 = callback;
                    AnimatedVisibilityKt.AnimatedVisibility(columnScope2, matched && Objects.equals(navigationItemData2.getId(), "modules") && !list2.isEmpty(), null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-429777196, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SidebarNavigation.renderSubcategoryList(captured2, captured3, captured4, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer8, 54))), composer8, 1600512 | 14 & index6, 18);
                }
                composer8.endReplaceGroup();
                composer6.endNode();
            }
            composer6.endReplaceGroup();
            composer2.endNode();
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp2 = 16;
            sizeDp3 = 0;
            Modifier modifier10 = ComposeLayout.paddingLTRB(((Modifier) Companion), 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 13);
            sizeDp3 = 4;
            Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            sizeDp8 = 54;
            Horizontal start5 = Alignment.Companion.getStart();
            measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical3, start5, composer2, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
            index2 = 112 & sizeDp8 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier10);
            Modifier Companion3 = Modifier.Companion;
            sizeDp6 = 4;
            float dpSize2 = ComposeUnits.dp((float) sizeDp6);
            sizeDp6 = 4;
            NebulaUiPrimitives.renderSection("Options", ComposeLayout.paddingHV(Companion3, dpSize2, ComposeUnits.dp((float) sizeDp6)), composer2, 54, 0);
            String text3 = "grid-edit";
            String text4 = "Customize";
            boolean matched4 = false;
            Object cachedCustomize = composer2.rememberedValue();
            Object item5;
            if (cachedCustomize == Composer.Companion.getEmpty()) {
                boolean matched5 = false;
                String text5 = "Customize";
                String text6 = "grid-edit";
                Function0 action2 = SidebarNavigation::openHudEditor;
                text3 = text6;
                text4 = text5;
                matched4 = matched5;
                composer2.updateRememberedValue(action2);
                item5 = action2;
            } else {
                item5 = cachedCustomize;
            }
            renderNavItem(text3, text4, matched4, (Function0) item5, composer2, 3510);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.util.List captured5 = list2;
            final java.lang.String captured6 = str3;
            final kotlin.jvm.functions.Function1 captured7 = callback;
            final kotlin.jvm.functions.Function1 captured8 = callback2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SidebarNavigation.recomposeSidebar(navController, list, str2, captured5, captured6, captured7, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderSubcategoryList(List list, String str, Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 12;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            sizeDp2 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            sizeDp2 = 0;
            Modifier modifier = ComposeLayout.fillMaxWidth(ComposeLayout.paddingLTRB(Companion, dpSize, dpSize2, 0.0F, ComposeUnits.dp((float) sizeDp), 4), 0.0F, 1);
            sizeDp2 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Composer composer3 = composer;
            composer.startReplaceGroup(1435657373);
            Iterable iterable = list;
            for (Object item : iterable) {
                String text = (String) item;
                String text2 = text;
                boolean flag = Objects.equals(text, str);
                boolean matched = composer3.changed(callback) | composer3.changed(text);
                Object obj = composer3.rememberedValue();
                Object item2;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    boolean matched2 = flag;
                    Function0 action = () -> SidebarNavigation.dispatchCategorySelect(callback, text);
                    text2 = text;
                    flag = matched2;
                    composer3.updateRememberedValue(action);
                    item2 = action;
                }
                renderSubcategoryItem(text2, flag, (Function0) item2, composer3, 0);
            }
            composer3.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final long readItemBackgroundColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit handleNavItemClick(NavigationItemData navigationItemData, boolean flag, Function1 callback, NavController navController) {
        if (navigationItemData.getOnAction() != null) {
            navigationItemData.getOnAction().invoke();
        } else if (flag) {
            callback.invoke(navigationItemData.getId());
        } else {
            navController.navigate(navigationItemData.getId());
        }
        return Unit.INSTANCE;
    }

    private static final long readItemTextColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit openHudEditor() {
        MinecraftAccessor.getInstance().gui.setScreen(SidebarNavigation.HudEditorScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit noopCategoryCallback(String str) {
        return Unit.INSTANCE;
    }

    private static final boolean readSubcategoryHoverState(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long readSubcategoryColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final void renderSubcategoryItem(String str, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1642732055);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 0;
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
            if (flag) {
                composer2.startReplaceGroup(1882470294);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (readSubcategoryHoverState(state)) {
                composer2.startReplaceGroup(1882471924);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1882473787);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.8F);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 32;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 12;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            obj = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) obj, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp2 = 4;
            item = ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp2)), RoundedCornerShapeKt.getCircleShape());
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-96187822);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(-96187024);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            BoxKt.Box(ComposeGraphics.backgroundDefault((Modifier) item, val2, null, 2), composer2, 0);
            item = Modifier.Companion;
            sizeDp2 = 8;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            boolean matched = readSubcategoryHoverState(state);
            long val3 = readItemTextColor(state2);
            long sp = TextUnitKt.getSp(13);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            FontWeight fontWeight = flag ? FontWeight.Companion.getMedium() : FontWeight.Companion.getNormal();
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MarqueeTextWidget.renderSection(str, matched, modifier3, body_style, val3, sp, fontWeight, 0.0F, 0.0F, composer2, 196608 | 14 & index, 384);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SidebarNavigation.recomposeSubcategoryItem(str, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderNavItem(String str, String str2, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1056357122);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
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
            if (flag) {
                composer2.startReplaceGroup(1546923279);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (readHoverState(state)) {
                composer2.startReplaceGroup(1546924909);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1546926319);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1546930932);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val2 = color4;
            } else if (readHoverState(state)) {
                composer2.startReplaceGroup(1546932981);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(1546934445);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 40;
            sizeDp = 0;
            item = ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.defaultMinSize((Modifier) item, 0.0F, ComposeUnits.dp((float) sizeDp2), 1), NebulaUiPrimitives.getCORNER_SHAPE()), readSubcategoryColor(state3), null, 2), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28);
            byte sizeDp3 = 12;
            sizeDp = 0;
            obj = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            sizeDp = 12;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long val3 = readItemBackgroundColor(state2);
            item = Modifier.Companion;
            byte sizeDp4 = 20;
            Modifier modifier2 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier2, val3, composer2, 432 | Painter.$stable, 0);
            boolean matched = readHoverState(state);
            val3 = readItemBackgroundColor(state2);
            TextStyle textStyle = flag ? NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE() : NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(14);
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MarqueeTextWidget.renderSection(str2, matched, modifier3, textStyle, val3, sp, null, 0.0F, 0.0F, composer2, 196608 | 14 & index >> 3, 448);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SidebarNavigation.recomposeNavItem(str, str2, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit recomposeNavItem(String str, String str2, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderNavItem(str, str2, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit recomposeSidebar(NavController navController, List list, String str, List list2, String str2, Function1 callback, Function1 callback2, int idx, int index, Composer composer, int changed) {
        renderSidebar(navController, list, str, list2, str2, callback, callback2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit noopSubcategoryCallback(String str) {
        return Unit.INSTANCE;
    }

   public final static class HudEditorScreen extends ComposeScreen {
      public static final SidebarNavigation.HudEditorScreen INSTANCE = new SidebarNavigation.HudEditorScreen();
      public static final ComposeOverlayWidget composeWidget = HudOverlayInputHandler.INSTANCE.createScopedBridge(((kotlin.jvm.functions.Function1) (_a0) -> ((HudEditorState)(HudEditorState.INSTANCE)).isOverInspectorPanel(KotlinReflectBridge.unboxLong(_a0))));

      public HudEditorScreen() {
         super("hud-gui", false);
      }

      @Override
      public void renderBackground(GuiGraphicsExtractor graphics) {
         if (this.minecraft != null && this.minecraft.level == null) {
            NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
            HudOverlayRenderer.renderHudOverlay(graphics);
         }
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      @Override
      public void renderContent(Composer composer2, int idx) {
         composer2 = composer2.startRestartGroup(-1623323901);
         if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, HudGuiComposableSlots.INSTANCE.getEditorRootLambda(), composer2, 3072, 7);
         } else {
            composer2.skipToGroupEnd();
         }

         ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
         if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SidebarNavigation.HudEditorScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
         }
      }

      @Override
      public void init() {
         this.addRenderableWidget(composeWidget);
      }

      @Override
      public void added() {
         HudEditorState.INSTANCE.resetEditorSession();
         HudLayoutRegistry.INSTANCE.applyEnabled(true);
         super.added();
      }

      @Override
      public void removed() {
         HudEditorState.INSTANCE.endTransform();
         HudLayoutRegistry.INSTANCE.applyEnabled(false);
         HudLayoutRegistry.INSTANCE.processTarget();
         composeWidget.closeComposeScene();
         super.removed();
      }

      @Override
      public boolean shouldCloseOnEsc() {
         return false;
      }

      @Override
      public boolean keyPressed(KeyEvent keyEvent) {
         if (HudEditorState.INSTANCE.isInspectorVisible()) {
            if (keyEvent.key() == 256) {
               HudEditorState.INSTANCE.bumpLayoutRevision();
               return true;
            } else {
               return super.keyPressed(keyEvent);
            }
         } else {
            boolean flag = (keyEvent.modifiers() & 1) != 0;
            boolean matched = (keyEvent.modifiers() & 2) != 0;
            float amount = flag ? 10.0F : 1.0F;
            switch (keyEvent.key()) {
               case 72:
               case 261:
                  HudEditorState.INSTANCE.hideSelectedElement();
                  break;
               case 82:
                  HudEditorState.INSTANCE.resetSelectedPosition();
                  break;
               case 90:
                  if (!matched) {
                     return super.keyPressed(keyEvent);
                  }

                  HudEditorState.INSTANCE.undoLastTransform();
                  break;
               case 256:
                  if (HudEditorState.INSTANCE.getSelectedElement() != null) {
                     HudEditorState.INSTANCE.selectElement(null);
                  } else {
                     MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
                  }
                  break;
               case 258:
                  HudEditorState.INSTANCE.cycleSelection(flag);
                  break;
               case 262:
                  HudEditorState.INSTANCE.nudgeSelectedElement(amount, 0.0F);
                  break;
               case 263:
                  HudEditorState.INSTANCE.nudgeSelectedElement(-amount, 0.0F);
                  break;
               case 264:
                  HudEditorState.INSTANCE.nudgeSelectedElement(0.0F, amount);
                  break;
               case 265:
                  HudEditorState.INSTANCE.nudgeSelectedElement(0.0F, -amount);
                  break;
               default:
                  return super.keyPressed(keyEvent);
            }

            return true;
         }
      }

      @Override
      public boolean isPauseScreen() {
         return false;
      }

      public static final Unit renderContent(SidebarNavigation.HudEditorScreen hudEditorScreen, int idx, Composer composer, int changed) {
         hudEditorScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
         return Unit.INSTANCE;
      }

   }
}
