package zip.nebula.client.feature.dungeonutils.route;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class DungeonRouteEditorScreen extends ComposeScreen {

    public final DungeonNodeValidator dungeonNodeValidator;

    public boolean enabled;


    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public static final Unit renderPanel(DungeonRouteEditorScreen dungeonRouteEditorScreen, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanel(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private void updateEnabled() {
        this.enabled = true;
        DungeonRouteEditorManager.INSTANCE.setDungeonNode(this.dungeonNodeValidator);
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
    }

    public static final Unit renderPanelSecondary(DungeonRouteEditorScreen dungeonRouteEditorScreen, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanelAlt(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DungeonNodeType dungeonNodeType, DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNodeDraft dungeonNodeDraft, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (dungeonNodeType != DungeonNodeType.ETHERWARP && dungeonNodeType != DungeonNodeType.DUNGEON_BREAKER && dungeonNodeType != DungeonNodeType.MOVEMENT_RECORDER) {
                composer.startReplaceGroup(-540942352);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-542084020);
                long val = RouteEditorNodeRow.resolveTimestampSecondaryAlt(dungeonNodeType);
                Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                long color = ComposeGraphics.colorWithAlpha(val, 0.08F);
                byte sizeDp = 7;
                byte sizeDp2 = 0;
                modifier = ComposeGraphics.background(modifier, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                sizeDp = 8;
                sizeDp2 = 0;
                Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
                sizeDp2 = 8;
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                short mask = 432;
                MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                byte sizeDp3 = 2;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
                byte sizeDp4 = 48;
                androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                long sp = TextUnitKt.getSp(13);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Record from the World", null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24582, 0, 131050);
                String str = switch(dungeonNodeType) {
                    case ETHERWARP ->
                        "Sneak and select an etherwarp target";
                    case MOVEMENT_RECORDER ->
                        dungeonNodeDraft.getCount() + " ticks saved \u00b7 TAB to finish \u00b7 10 seconds maximum";
                    default ->
                        "Select blocks, then /ndr db to finish";
                };
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color3 = ThemeColors.INSTANCE.onSurface(composer, 6);
                long sp2 = TextUnitKt.getSp(11);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
                composer.endNode();
                String text = "Record";
                String text2 = "crosshair";
                long val2 = val;
                boolean matched = false;
                boolean changed = composer.changedInstance(dungeonRouteEditorScreen);
                Object obj = composer.rememberedValue();
                Object item;
                if (!changed && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    boolean matched2 = false;
                    String text3 = "crosshair";
                    String text4 = "Record";
                    kotlin.jvm.functions.Function0 recordRef = ((kotlin.jvm.functions.Function0) () -> { DungeonRouteEditorScreen.updateDungeonRoute((DungeonRouteEditorScreen) dungeonRouteEditorScreen); return kotlin.Unit.INSTANCE; });
                    text = text4;
                    text2 = text3;
                    val2 = val;
                    matched = matched2;
                    composer.updateRememberedValue(recordRef);
                    item = recordRef;
                }
                RouteEditorNodeRow.renderPanelSecondary(text, text2, val2, matched, (Function0) item, composer, 54, 8);
                composer.endNode();
                composer.endReplaceGroup();
            }
            dungeonRouteEditorScreen.renderPanelAlt((SettingCategory) MapsKt.getValue(dungeonNodeDraft.getEntries(), dungeonNodeType), dungeonNodeDraft, RouteEditorNodeRow.resolveTimestampSecondaryAlt(dungeonNodeType), composer, SettingCategory.STABILITY_FLAGS | DungeonNodeDraft.COMPOSE_STABILITY << 3);
            dungeonRouteEditorScreen.renderPanelAlt(dungeonNodeDraft.getSettingGroup(), dungeonNodeDraft, ThemeColors.INSTANCE.secondary(composer, 6), composer, SettingCategory.STABILITY_FLAGS | DungeonNodeDraft.COMPOSE_STABILITY << 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveDungeonNode(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        if (dungeonRouteEditorScreen.dungeonNodeValidator.isValidatorReady()) {
            DungeonNodeType enabled2 = dungeonRouteEditorScreen.dungeonNodeValidator.getEnabled();
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Placed " + (enabled2 != null ? enabled2.getLabel() : null) + " node");
            dungeonRouteEditorScreen.onClose();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DungeonRouteEditorScreen dungeonRouteEditorScreen, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            BoxWithConstraintsKt.BoxWithConstraints(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), Alignment.Companion.getCenter(), false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(1223193565, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> DungeonRouteEditorScreen.renderPanelEntry(dungeonRouteEditorScreen, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3126, 4);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final int resolveCount(int idx, int index) {
        return -index * idx;
    }

    public static final Unit renderPanelAlt(DungeonRouteEditorScreen dungeonRouteEditorScreen, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNodeDraft dungeonNodeDraft, DungeonNodeType dungeonNodeType, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanelItem(dungeonNodeDraft, dungeonNodeType, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveDungeonNode(DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNode dungeonNode) {
        dungeonRouteEditorScreen.dungeonNodeValidator.canHandleDungeonNode(dungeonNode);
        return Unit.INSTANCE;
    }

    @Override
    public void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1718260099);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            NebulaTheme.provideTheme(null, null, null, ComposableLambdaKt.rememberComposableLambda(-904975097, true, ((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderContent(this, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanelAlt(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanelFallback(DungeonRouteEditorScreen dungeonRouteEditorScreen, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanelSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DungeonRouteEditorScreen dungeonRouteEditorScreen, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (dungeonRouteEditorScreen.dungeonNodeValidator.isEnabled()) {
                composer2.startReplaceGroup(1075703542);
                Iterable entries = DungeonNodeType.getEntries();
                for (Object item : entries) {
                    DungeonNodeType dungeonNodeType = (DungeonNodeType) item;
                    DungeonNodeType dungeonNodeType2 = dungeonNodeType;
                    String label = dungeonNodeType.getLabel();
                    String labelPrimary = dungeonNodeType.getLabelPrimary();
                    boolean flag = composer2.changedInstance(dungeonRouteEditorScreen) | composer2.changed(dungeonNodeType.ordinal());
                    Object obj = composer2.rememberedValue();
                    Object item3;
                    if (!flag && obj != Composer.Companion.getEmpty()) {
                        item3 = obj;
                    } else {
                        String str = labelPrimary;
                        String text = label;
                        Function0 action = () -> DungeonRouteEditorScreen.resolveDungeonNodeAlt(dungeonRouteEditorScreen, dungeonNodeType);
                        dungeonNodeType2 = dungeonNodeType;
                        label = text;
                        labelPrimary = str;
                        composer2.updateRememberedValue(action);
                        item3 = action;
                    }
                    RouteEditorNodeRow.renderPanelSecondaryAlt(dungeonNodeType2, label, labelPrimary, (Function0) item3, null, composer2, 0, 16);
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1076004893);
                List entryAlt = dungeonRouteEditorScreen.dungeonNodeValidator.getEntryAlt();
                if (entryAlt.isEmpty()) {
                    composer2.startReplaceGroup(1076067637);
                    TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                    long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    Modifier Companion = Modifier.Companion;
                    byte sizeDp = 12;
                    Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp));
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("No nodes at this block.", modifier, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 54, 0, 131064);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1076216592);
                    composer2.endReplaceGroup();
                }
                Iterable iterable = entryAlt;
                int index = 0;
                for (Object item2 : iterable) {
                    int index2 = index++;
                    if (index2 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    DungeonNode dungeonNode = (DungeonNode) item2;
                    DungeonNodeType dungeonNodeType3 = DungeonNodeType.Companion.resolveVtjsybEnumForContext(dungeonNode);
                    DungeonNodeType dungeonNodeType4 = dungeonNodeType3;
                    String text2 = index2 + 1 + ". " + dungeonNodeType3.getLabel();
                    int secretCounter = dungeonNode.getSecretCounter();
                    int nextDelay = dungeonNode.getNextDelay();
                    String text3 = dungeonNode.isStart() ? " \u00b7 Start" : "";
                    String text4 = dungeonNode.isEnd() ? " \u00b7 End" : "";
                    String text5 = text3;
                    int index3 = nextDelay;
                    String text6 = secretCounter + " secrets \u00b7 " + index3 + " ticks" + text5 + text4;
                    boolean matched = composer2.changedInstance(dungeonRouteEditorScreen) | composer2.changedInstance(dungeonNode);
                    Object cachedValue = composer2.rememberedValue();
                    Object item4;
                    if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                        item4 = cachedValue;
                    } else {
                        String text7 = text6;
                        String text8 = text2;
                        Function0 action2 = () -> DungeonRouteEditorScreen.resolveDungeonNodeSecondary(dungeonRouteEditorScreen, dungeonNode);
                        dungeonNodeType4 = dungeonNodeType3;
                        text2 = text8;
                        text6 = text7;
                        composer2.updateRememberedValue(action2);
                        item4 = action2;
                    }
                    RouteEditorNodeRow.renderPanelSecondaryAlt(dungeonNodeType4, text2, text6, (Function0) item4, ComposableLambdaKt.rememberComposableLambda(-1385240734, true, ((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderDelete(dungeonRouteEditorScreen, dungeonNode, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 0);
                }
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(DungeonRouteEditorScreen dungeonRouteEditorScreen, AnimatedContentScope animatedContentScope, Pair pair, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (((idx & 64) == 0 ? composer.changed(pair) : composer.changedInstance(pair)) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            DungeonNodeType dungeonNodeType = (DungeonNodeType) pair.component1();
            DungeonNodeDraft dungeonNodeDraft = (DungeonNodeDraft) pair.component2();
            if (dungeonNodeType == null) {
                composer.startReplaceGroup(-1834649481);
                dungeonRouteEditorScreen.renderPanelAlt(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1039538725);
                if (dungeonNodeDraft != null) {
                    composer.startReplaceGroup(-1044031338);
                    composer.startMovableGroup(-1834647212, composer.joinKey(dungeonNodeDraft, dungeonNodeType));
                    dungeonRouteEditorScreen.renderPanelItem(dungeonNodeDraft, dungeonNodeType, composer, DungeonNodeDraft.COMPOSE_STABILITY);
                    composer.endMovableGroup();
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1039450282);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(DungeonRouteEditorScreen dungeonRouteEditorScreen, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanelSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountSecondary(int idx, int index) {
        return index * idx;
    }

    private void renderPanelAlt(SettingCategory settingCategory, DungeonNodeDraft dungeonNodeDraft, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1444807694);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(settingCategory) : composer2.changedInstance(settingCategory)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(dungeonNodeDraft) : composer2.changedInstance(dungeonNodeDraft)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(this) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(settingCategory);
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item2;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                SettingSectionModel settingSectionModel = new SettingSectionModel(settingCategory);
                composer2.updateRememberedValue(settingSectionModel);
                item2 = settingSectionModel;
            }
            SettingSectionModel settingSectionModel2 = (SettingSectionModel) item2;
            settingSectionModel2.rememberUiValue(composer2, SettingSectionModel.STABILITY_FLAGS);
            item2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 7;
            flag = false;
            Modifier modifier = ClipKt.clip((Modifier) item2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2)));
            sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            item2 = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(longVal, 0.1F), null, 2);
            byte sizeDp3 = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 7;
            Modifier modifier3 = ComposeLayout.paddingHV((Modifier) item2, dpSize, ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 7;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index2 = 112 & mask << 3;
            short mask2 = 0;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            int index4 = 6 | 112 & mask >> 6;
            item2 = Modifier.Companion;
            int index5 = 6;
            item2 = ComposeLayout.size((Modifier) item2, ComposeUnits.dp((float) index5));
            index5 = (byte) 2;
            BoxKt.Box(ComposeGraphics.background((Modifier) item2, longVal, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) index5))), composer2, 0);
            String categoryName = settingCategory.getCategoryName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(categoryName, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
            composer2.endNode();
            composer2.startReplaceGroup(1706682367);
            Iterable items = settingSectionModel2.getItems();
            for (Object item : items) {
                SettingUiState settingUiState = (SettingUiState) item;
                composer4.startMovableGroup(-1114564404, settingUiState);
                boolean matched = !this.dungeonNodeValidator.isEnabled() && settingUiState.getSetting() == dungeonNodeDraft.getText();
                if (!matched && settingUiState instanceof StringListSettingState) {
                    composer4.startReplaceGroup(-191544781);
                    RouteEditorItemPicker.renderPanelAlt((StringListSettingState) settingUiState, ComposeGraphics.backgroundDefault(Modifier.Companion, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer4, 6), 0.025F), null, 2), composer4, StringListSettingState.STABILITY_FLAGS, 0);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(-191357975);
                    item2 = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer4, 6), 0.025F), null, 2);
                    byte sizeDp5 = 10;
                    Modifier modifier5 = ComposeLayout.paddingAll((Modifier) item2, ComposeUnits.dp((float) sizeDp5));
                    Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                    byte sizeDp6 = 10;
                    HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                    Horizontal horizontal2 = horizontalOrVertical2;
                    mask2 = 432;
                    MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer4, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                    index3 = 112 & mask2 << 3;
                    index4 = 896 & index3 << 6;
                    ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy3, modifier5);
                    index5 = 14 & index4 >> 6;
                    RowScope rowScope = RowScopeInstance.INSTANCE;
                    Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                    byte sizeDp7 = 2;
                    androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
                    byte sizeDp8 = 48;
                    short mask3 = 0;
                    androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
                    MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer4, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
                    ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy4, modifier7);
                    String name = settingUiState.getSetting().getName();
                    TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                    long color2 = ThemeColors.INSTANCE.onBackground(composer4, 6);
                    long sp2 = TextUnitKt.getSp(13);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style2, composer4, 24576, 0, 131050);
                    name = matched ? "Locked for existing nodes" : settingUiState.getSetting().getDescription();
                    if (name == null) {
                        composer4.startReplaceGroup(557176840);
                        composer4.endReplaceGroup();
                        item2 = null;
                    } else {
                        composer4.startReplaceGroup(557176841);
                        TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                        long color3 = ThemeColors.INSTANCE.onSurface(composer4, 6);
                        long sp3 = TextUnitKt.getSp(11);
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color3, null, sp3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer4, 24576, 0, 131050);
                        composer4.endReplaceGroup();
                    }
                    composer4.endNode();
                    if (matched) {
                        composer4.startReplaceGroup(-1269052964);
                        String str = DungeonNodeDraft.COMPANION.resolveVarGet(this.dungeonNodeValidator.getBlockPos());
                        TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                        long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer4, 6), 0.45F);
                        item2 = Modifier.Companion;
                        mask3 = 180;
                        item2 = ComposeLayout.width((Modifier) item2, ComposeUnits.dp((float) mask3));
                        long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer4, 6), 0.03F);
                        byte sizeDp9 = 6;
                        item2 = ComposeGraphics.background((Modifier) item2, color5, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp9)));
                        sizeDp9 = 8;
                        Modifier modifier9 = ComposeLayout.paddingAll((Modifier) item2, ComposeUnits.dp((float) sizeDp9));
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier9, color4, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer4, 0, 0, 131064);
                        composer4.endReplaceGroup();
                    } else {
                        composer4.startReplaceGroup(-1268691256);
                        switch ((Object) (settingUiState)) {
                           case zip.nebula.client.ui.compose.runtime.BooleanSettingState _ -> {
      composer4.startReplaceGroup(-1703491651);
      RouteEditorToggleRow.renderPanel((BooleanSettingState) settingUiState, null, composer4, BooleanSettingState.COMPOSE_STABILITY, 2);
      composer4.endReplaceGroup();
                           }
                           case zip.nebula.client.ui.widget.core.DurationSettingDescriptor _ -> {
      composer4.startReplaceGroup(-1703488900);
      NumberInputWidget.renderSection((DurationSettingDescriptor) settingUiState, null, composer4, DurationSettingDescriptor.STABILITY_FLAGS, 2);
      composer4.endReplaceGroup();
                           }
                           case zip.nebula.client.ui.widget.core.StringSettingState _ -> {
      composer4.startReplaceGroup(-1703486246);
      RouteEditorFieldWidgets.renderPanel((StringSettingState) settingUiState, null, composer4, StringSettingState.COMPOSE_STABILITY, 2);
      composer4.endReplaceGroup();
                           }
                           case zip.nebula.client.ui.compose.runtime.SelectorSettingState _ -> {
      composer4.startReplaceGroup(-1703483522);
      RouteEditorNodeTypeSelector.renderPanel((SelectorSettingState) settingUiState, null, composer4, SelectorSettingState.COMPOSE_STABILITY, 2);
      composer4.endReplaceGroup();
                           }
                           case null, default -> {
      composer4.startReplaceGroup(-1703481291);
      SettingPanelRenderer.renderSettingWidget(settingUiState, null, composer4, 0, 2);
      composer4.endReplaceGroup();
                           }
                        }
                        composer4.endReplaceGroup();
                    }
                    composer4.endNode();
                    composer4.endReplaceGroup();
                }
                composer4.endMovableGroup();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanel(this, settingCategory, dungeonNodeDraft, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderDelete(DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNode dungeonNode, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Delete";
            String text = "trash-2";
            long color = ThemeColors.INSTANCE.error(composer, 6);
            boolean flag = false;
            boolean matched = composer.changedInstance(dungeonRouteEditorScreen) | composer.changedInstance(dungeonNode);
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                boolean matched2 = false;
                long val = color;
                String text2 = "trash-2";
                String text3 = "Delete";
                Function0 action = () -> DungeonRouteEditorScreen.resolveDungeonNode(dungeonRouteEditorScreen, dungeonNode);
                str = text3;
                text = text2;
                color = val;
                flag = matched2;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorNodeRow.renderPanelSecondary(str, text, color, flag, (Function0) item, composer, 54, 8);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void updateDungeonRoute(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        dungeonRouteEditorScreen.updateDungeonNode();
    }

    public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        int idx = ((Pair) animatedContentTransitionScope.getTargetState()).getFirst() != null ? 1 : -1;
        return AnimatedContentKt.togetherWith(EnterExitTransitionKt.slideInHorizontally(ComposeInteraction.tween(220, 0, null, 6), ((kotlin.jvm.functions.Function1) number -> DungeonRouteEditorScreen.resolveCountSecondary(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(180, 0, null, 6), 0.0F, 2)), EnterExitTransitionKt.slideOutHorizontally(ComposeInteraction.tween(220, 0, null, 6), ((kotlin.jvm.functions.Function1) number -> DungeonRouteEditorScreen.resolveCount(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(180, 0, null, 6), 0.0F, 2)));
    }

    public static final void updateDungeonRouteSecondary(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        dungeonRouteEditorScreen.updateEnabled();
    }

    public static final Unit resolveDungeonNodeAlt(DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNodeType dungeonNodeType) {
        dungeonRouteEditorScreen.dungeonNodeValidator.setUiState(dungeonNodeType);
        dungeonRouteEditorScreen.dungeonNodeValidator.setFallbackUi(null);
        return Unit.INSTANCE;
    }

    public DungeonRouteEditorScreen(DungeonNodeValidator dungeonNodeValidator2) {
        super("dungeon-route-editor", false);
        this.dungeonNodeValidator = dungeonNodeValidator2;
    }

    @Override
    public void removed() {
        if (!this.enabled && this.dungeonNodeValidator.isSecondaryEnabled() && !this.dungeonNodeValidator.isEnabled() && !this.dungeonNodeValidator.isValidatorReadySecondary()) {
            String fallbackUi = this.dungeonNodeValidator.getFallbackUi();
            if (fallbackUi == null) {
                fallbackUi = "Unable to save node changes.";
            }
            NebulaChatLogger.processTextSecondary("Dungeon Routes", fallbackUi);
        }
        super.removed();
        NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> DungeonRouteEditorScreen.updateDungeonRouteAlt(this)));
    }

    @Override
    public void onClose() {
        if (!this.dungeonNodeValidator.isSecondaryEnabled() || this.dungeonNodeValidator.isEnabled() || this.dungeonNodeValidator.isValidatorReadySecondary()) {
            super.onClose();
        }
    }

    @Override
    public void tick() {
        if (!this.dungeonNodeValidator.isSecondaryEnabled()) {
            this.onClose();
        }
    }

    public static final Unit resolveDungeonNodeSecondary(DungeonRouteEditorScreen dungeonRouteEditorScreen, DungeonNode dungeonNode) {
        dungeonRouteEditorScreen.dungeonNodeValidator.setEntry(dungeonNode);
        return Unit.INSTANCE;
    }

    public static final Unit resolveDungeonNodeSecondary(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        if (dungeonRouteEditorScreen.dungeonNodeValidator.isValidatorReadyAlt()) {
            dungeonRouteEditorScreen.onClose();
        }
        return Unit.INSTANCE;
    }

    private void renderPanel(Composer composer2, int idx) {
        String str = null;
        composer2 = composer2.startRestartGroup(1850869292);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            DungeonNodeType enabled2 = this.dungeonNodeValidator.getEnabled();
            Color color = enabled2 != null ? ComposeGraphics.colorBox(RouteEditorNodeRow.resolveTimestampSecondaryAlt(enabled2)) : null;
            long val;
            if (color == null) {
                composer2.startReplaceGroup(568931449);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(568930271);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorUnbox(color);
            }
            long val2 = val;
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(val2, 0.07F), null, 2);
            byte sizeDp = 10;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (this.dungeonNodeValidator.getEnabled() == null) {
                composer2.startReplaceGroup(-1326199058);
                RouteEditorNodeRow.renderPanelSecondary("grid-edit", val2, composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1326201896);
                String text = "Back";
                String text2 = "chevron-left";
                long val3 = 0L;
                boolean flag = true;
                boolean changed = composer2.changedInstance(this);
                Object obj = composer2.rememberedValue();
                Object item;
                if (!changed && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    boolean matched = true;
                    long val4 = 0L;
                    String text3 = "chevron-left";
                    String text4 = "Back";
                    Function0 action = () -> DungeonRouteEditorScreen.resolveDungeonNodeAlt(this);
                    text = text4;
                    text2 = text3;
                    val3 = val4;
                    flag = matched;
                    composer2.updateRememberedValue(action);
                    item = action;
                }
                RouteEditorNodeRow.renderPanelSecondary(text, text2, val3, flag, (Function0) item, composer2, 3126, 4);
                composer2.endReplaceGroup();
            }
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 3;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            label86: {
                enabled2 = this.dungeonNodeValidator.getEnabled();
                if (enabled2 != null) {
                    str = enabled2.getLabel();
                    if (str != null) {
                        break label86;
                    }
                }
                str = this.dungeonNodeValidator.isEnabled() ? "Place a Node" : "Nodes at This Block";
            }
            String text5 = str;
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(18);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text5, null, color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, title_style, composer2, 24576, 24960, 110570);
            text5 = this.dungeonNodeValidator.getEntry().getName() + " \u00b7 " + DungeonNodeDraft.COMPANION.resolveVarGet(this.dungeonNodeValidator.getBlockPos());
            title_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(11);
            index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text5, null, color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, title_style, composer2, 24576, 24960, 110570);
            composer2.endNode();
            if (!this.dungeonNodeValidator.isEnabled()) {
                composer2.startReplaceGroup(1838304754);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1326175958);
                String text6 = "Hide";
                String text7 = "chevron-down";
                long color4 = ThemeColors.INSTANCE.secondary(composer2, 6);
                boolean matched2 = false;
                boolean changed2 = composer2.changedInstance(this);
                Object cachedValue = composer2.rememberedValue();
                Object item2;
                if (!changed2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched3 = false;
                    long val5 = color4;
                    String text8 = "chevron-down";
                    String text9 = "Hide";
                    kotlin.jvm.functions.Function0 hideRef = ((kotlin.jvm.functions.Function0) () -> { DungeonRouteEditorScreen.updateDungeonRouteSecondary((DungeonRouteEditorScreen) this); return kotlin.Unit.INSTANCE; });
                    text6 = text9;
                    text7 = text8;
                    color4 = val5;
                    matched2 = matched3;
                    composer2.updateRememberedValue(hideRef);
                    item2 = hideRef;
                }
                RouteEditorNodeRow.renderPanelSecondary(text6, text7, color4, matched2, (Function0) item2, composer2, 54, 8);
                composer2.endReplaceGroup();
            }
            String text10 = "Close";
            String text11 = "x";
            long val6 = 0L;
            boolean matched4 = true;
            boolean changed3 = composer2.changedInstance(this);
            Object cachedValue2 = composer2.rememberedValue();
            Object item3;
            if (!changed3 && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                boolean matched5 = true;
                long val7 = 0L;
                String text12 = "x";
                String text13 = "Close";
                kotlin.jvm.functions.Function0 onCloseRef = ((kotlin.jvm.functions.Function0) () -> { ((DungeonRouteEditorScreen) this).onClose(); return kotlin.Unit.INSTANCE; });
                text10 = text13;
                text11 = text12;
                val6 = val7;
                matched4 = matched5;
                composer2.updateRememberedValue(onCloseRef);
                item3 = onCloseRef;
            }
            RouteEditorNodeRow.renderPanelSecondary(text10, text11, val6, matched4, (Function0) item3, composer2, 3126, 4);
            composer2.endNode();
            RouteEditorNodeRow.renderPanel(composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanel(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanelEntry(DungeonRouteEditorScreen dungeonRouteEditorScreen, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer2, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            short mask = 600;
            byte sizeDp = 0;
            Dp dp = ComposeUnits.dpBox(ComposeUnits.dp((float) mask));
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            sizeDp = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            Companion = ComposeLayout.width(Companion, ComposeUnits.dpUnbox((Dp) ComparisonsKt.minOf(dp, ComposeUnits.dpBox(ComposeUnits.dp(amount - dpSize + 0.0F)))));
            mask = 540;
            byte sizeDp2 = 0;
            dp = ComposeUnits.dpBox(ComposeUnits.dp((float) mask));
            float amount2 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope);
            sizeDp2 = 16;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            Companion = ComposeLayout.height(Companion, ComposeUnits.dpUnbox((Dp) ComparisonsKt.minOf(dp, ComposeUnits.dpBox(ComposeUnits.dp(amount2 - dpSize2 + 0.0F)))));
            byte sizeDp3 = 10;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            sizeDp3 = 1;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.outline(composer2, 6), 0.65F);
            sizeDp3 = 10;
            Modifier modifier = ComposeGraphics.border(Companion, dpSize3, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3)));
            byte sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            dungeonRouteEditorScreen.renderPanel(composer2, 0);
            Companion = ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp5 = 8;
            Modifier modifier3 = ClipKt.clipToBounds(ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp5)));
            byte sizeDp6 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            Pair pair2 = TuplesKt.to(dungeonRouteEditorScreen.dungeonNodeValidator.getEnabled(), dungeonRouteEditorScreen.dungeonNodeValidator.getEnabledSecondary());
            dp = null;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Object item2 = null;
                Pair pair3 = pair2;
                Function1 callback = animatedContentTransitionScope -> DungeonRouteEditorScreen.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                pair2 = pair3;
                dp = (Dp) item2;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            AnimatedContentKt.AnimatedContent(pair2, (androidx.compose.ui.Modifier) null, (Function1) item, null, "Node editor page", null, (kotlin.jvm.functions.Function4) ComposableLambdaKt.rememberComposableLambda(-2053303476, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, pair, composer, number) -> DungeonRouteEditorScreen.renderPanel(dungeonRouteEditorScreen, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (kotlin.Pair) pair, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 1597824 | DungeonNodeDraft.COMPOSE_STABILITY, 42);
            composer2.endNode();
            String fallbackUi = dungeonRouteEditorScreen.dungeonNodeValidator.getFallbackUi();
            if (fallbackUi == null) {
                composer2.startReplaceGroup(-1946561602);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1946561601);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                Companion = Modifier.Companion;
                byte sizeDp7 = 8;
                float dpSize4 = ComposeUnits.dp((float) sizeDp7);
                sizeDp7 = 4;
                Companion = ComposeLayout.fillMaxWidth(ComposeLayout.paddingHV(Companion, dpSize4, ComposeUnits.dp((float) sizeDp7)), 0.0F, 1);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.08F);
                sizeDp7 = 6;
                Companion = ComposeGraphics.background(Companion, color3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp7)));
                sizeDp7 = 1;
                float dpSize5 = ComposeUnits.dp((float) sizeDp7);
                color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.4F);
                sizeDp7 = 6;
                Companion = ComposeGraphics.border(Companion, dpSize5, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp7)));
                sizeDp7 = 8;
                Modifier modifier5 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp7));
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(fallbackUi, modifier5, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 0, 0, 131064);
                composer2.endReplaceGroup();
            }
            dungeonRouteEditorScreen.renderPanelSecondary(composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private void updateDungeonNode() {
        if (DungeonRouteEditorManager.INSTANCE.canHandleDungeonNode(this.dungeonNodeValidator)) {
            this.enabled = true;
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
        }
    }

    private void renderPanelSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1185845410);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = this.dungeonNodeValidator.isEnabled() && this.dungeonNodeValidator.getEnabled() != null;
            boolean matched = !this.dungeonNodeValidator.isEnabled() && this.dungeonNodeValidator.getEnabled() == null;
            if (!flag && !matched) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanelExtra(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            RouteEditorNodeRow.renderPanel(composer2, 0);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 8;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            Horizontal end = Arrangement.INSTANCE.getEnd();
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(end, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            if (flag) {
                composer2.startReplaceGroup(968730472);
                String str = "Place Node";
                String text = "plus";
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                boolean matched2 = false;
                boolean changed = composer2.changedInstance(this);
                Object obj = composer2.rememberedValue();
                Object item;
                if (!changed && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    boolean matched3 = false;
                    long val = color;
                    String text2 = "plus";
                    String text3 = "Place Node";
                    Function0 action = () -> DungeonRouteEditorScreen.resolveDungeonNode(this);
                    str = text3;
                    text = text2;
                    color = val;
                    matched2 = matched3;
                    composer2.updateRememberedValue(action);
                    item = action;
                }
                RouteEditorNodeRow.renderPanelSecondary(str, text, color, matched2, (Function0) item, composer2, 54, 8);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(968738914);
                String text4 = "Clear Block";
                String text5 = "trash-2";
                long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                boolean matched4 = false;
                boolean changed2 = composer2.changedInstance(this);
                Object cachedValue = composer2.rememberedValue();
                Object item2;
                if (!changed2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched5 = false;
                    long val2 = color2;
                    String text6 = "trash-2";
                    String text7 = "Clear Block";
                    Function0 action2 = () -> DungeonRouteEditorScreen.resolveDungeonNodeSecondary(this);
                    text4 = text7;
                    text5 = text6;
                    color2 = val2;
                    matched4 = matched5;
                    composer2.updateRememberedValue(action2);
                    item2 = action2;
                }
                RouteEditorNodeRow.renderPanelSecondary(text4, text5, color2, matched4, (Function0) item2, composer2, 54, 8);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanelFallback(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public final DungeonNodeValidator getDungeonNodeValidator() {
        return this.dungeonNodeValidator;
    }

    private void renderPanelItem(DungeonNodeDraft dungeonNodeDraft, DungeonNodeType dungeonNodeType, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1366270139);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(dungeonNodeDraft) : composer2.changedInstance(dungeonNodeDraft)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(dungeonNodeType.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            RouteEditorNodeRow.renderPanelSecondary(ComposableLambdaKt.rememberComposableLambda(-242079566, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> DungeonRouteEditorScreen.renderContent(dungeonNodeType, this, dungeonNodeDraft, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanel(this, dungeonNodeDraft, dungeonNodeType, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(DungeonRouteEditorScreen dungeonRouteEditorScreen, SettingCategory settingCategory, DungeonNodeDraft dungeonNodeDraft, long longVal, int idx, Composer composer, int changed) {
        dungeonRouteEditorScreen.renderPanelAlt(settingCategory, dungeonNodeDraft, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveDungeonNodeAlt(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        dungeonRouteEditorScreen.dungeonNodeValidator.isEnabledAlt();
        return Unit.INSTANCE;
    }

    private void renderPanelAlt(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(5584105);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            RouteEditorNodeRow.renderPanelSecondary(ComposableLambdaKt.rememberComposableLambda(895908242, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> DungeonRouteEditorScreen.renderContent(this, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRouteEditorScreen.renderPanelSecondary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void updateDungeonRouteAlt(DungeonRouteEditorScreen dungeonRouteEditorScreen) {
        ComposeSceneManager.closeScene(dungeonRouteEditorScreen.getComposeScene());
    }

    



}
