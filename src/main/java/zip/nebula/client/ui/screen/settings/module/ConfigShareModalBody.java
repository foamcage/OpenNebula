package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.text.StringsKt;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ConfigShareModalBody {

    private ConfigShareModalBody() {
    }

    private static int dirtyListBit(Composer composer, List list, int idx) {
        boolean changed = (idx & 512) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 256 : 128;
    }

    private static int dirtyMapBit(Composer composer, Map map, int idx, int defaultFlags) {
        if ((defaultFlags & 8) != 0) {
            return 1024;
        }
        boolean changed = (idx & 4096) == 0 ? composer.changed(map) : composer.changedInstance(map);
        return changed ? 2048 : 1024;
    }

    private static String readText(MutableState state) {
        return (String) state.getValue();
    }

    private static List readItems(State state) {
        return (List) state.getValue();
    }

    private static Map groupEntriesByCategory(List entries, Function1 categorySelector) {
        Map grouped = new LinkedHashMap();
        for (Object item : entries) {
            SharingEntry entry = (SharingEntry) item;
            String groupKey = categorySelector != null ? (String) categorySelector.invoke(entry) : null;
            List bucket = (List) grouped.get(groupKey);
            if (bucket == null) {
                bucket = new ArrayList();
                grouped.put(groupKey, bucket);
            }
            bucket.add(entry);
        }
        return grouped;
    }

    @Composable
    @ComposableInferredTarget(
            scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable]]"
    )
    public static void renderPanel(
            String str2, String str3, List list, Map map, String str4, String str5, boolean flag, String str6,
            Function0 action, Function0 action2, boolean flag2, Function2 block, boolean flag3, String str7,
            String str8, String str9, String str10, String str11, Function1 callback, Function3 content,
            Function2 block2, Function5 function5, Composer composer2, int idx, int offset, int changed,
            int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1034121406);
        int index = idx;
        int index2 = offset;
        int index3 = changed;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str3) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= dirtyListBit(composer2, list, idx);
        }
        if ((idx & 3072) == 0) {
            index |= dirtyMapBit(composer2, map, idx, defaultFlags);
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(str5) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changed(flag) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(str6) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(action) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(action2) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1024) != 0) {
            index2 = offset | 6;
        } else if ((offset & 6) == 0) {
            index2 = offset | (composer2.changed(flag2) ? 4 : 2);
        }
        if ((defaultFlags & 2048) != 0) {
            index2 |= 48;
        } else if ((offset & 48) == 0) {
            index2 |= composer2.changedInstance(block) ? 32 : 16;
        }
        if ((defaultFlags & 4096) != 0) {
            index2 |= 384;
        } else if ((offset & 384) == 0) {
            index2 |= composer2.changed(flag3) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            index2 |= 3072;
        } else if ((offset & 3072) == 0) {
            index2 |= composer2.changed(str7) ? 2048 : 1024;
        }
        if ((defaultFlags & 16384) != 0) {
            index2 |= 24576;
        } else if ((offset & 24576) == 0) {
            index2 |= composer2.changed(str8) ? 16384 : 8192;
        }
        if ((defaultFlags & 32768) != 0) {
            index2 |= 196608;
        } else if ((offset & 196608) == 0) {
            index2 |= composer2.changed(str9) ? 131072 : 65536;
        }
        if ((defaultFlags & 65536) != 0) {
            index2 |= 1572864;
        } else if ((offset & 1572864) == 0) {
            index2 |= composer2.changed(str10) ? 1048576 : 524288;
        }
        if ((defaultFlags & 131072) != 0) {
            index2 |= 12582912;
        } else if ((offset & 12582912) == 0) {
            index2 |= composer2.changed(str11) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 262144) != 0) {
            index2 |= 100663296;
        } else if ((offset & 100663296) == 0) {
            index2 |= composer2.changedInstance(callback) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 524288) != 0) {
            index2 |= 805306368;
        } else if ((offset & 805306368) == 0) {
            index2 |= composer2.changedInstance(content) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1048576) != 0) {
            index3 = changed | 6;
        } else if ((changed & 6) == 0) {
            index3 = changed | (composer2.changedInstance(block2) ? 4 : 2);
        }
        if ((defaultFlags & 2097152) != 0) {
            index3 |= 48;
        } else if ((changed & 48) == 0) {
            index3 |= composer2.changedInstance(function5) ? 32 : 16;
        }
        boolean shouldRun = (index & 306783379) != 306783378
                || (index2 & 306783379) != 306783378
                || (index3 & 19) != 18;
        if (composer2.shouldExecute(shouldRun, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 8) != 0) {
                    index &= -7169;
                }
            } else {
                if ((defaultFlags & 8) != 0) {
                    map = new LinkedHashMap();
                    index &= -7169;
                }
                if ((defaultFlags & 128) != 0) {
                    str6 = "No items found";
                }
                if ((defaultFlags & 1024) != 0) {
                    flag2 = false;
                }
                if ((defaultFlags & 2048) != 0) {
                    block = null;
                }
                if ((defaultFlags & 4096) != 0) {
                    flag3 = true;
                }
                if ((defaultFlags & 8192) != 0) {
                    str7 = null;
                }
                if ((defaultFlags & 16384) != 0) {
                    str8 = null;
                }
                if ((defaultFlags & 32768) != 0) {
                    str9 = null;
                }
                if ((defaultFlags & 65536) != 0) {
                    str10 = "boxes";
                }
                if ((defaultFlags & 131072) != 0) {
                    str11 = "There's nothing to share yet.";
                }
                if ((defaultFlags & 262144) != 0) {
                    callback = null;
                }
                if ((defaultFlags & 524288) != 0) {
                    content = null;
                }
                if ((defaultFlags & 1048576) != 0) {
                    block2 = null;
                }
                if ((defaultFlags & 2097152) != 0) {
                    function5 = ConfigShareDialog.RowContentHolder.INSTANCE.getComposableContent();
                }
            }
            composer2.endDefaults();

            Object rememberedAnim = composer2.rememberedValue();
            if (rememberedAnim == Composer.Companion.getEmpty()) {
                rememberedAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(rememberedAnim);
            }
            Animatable animatable2 = (Animatable) rememberedAnim;

            boolean animChanged = composer2.changedInstance(animatable2);
            Object rememberedTask = composer2.rememberedValue();
            if (animChanged || rememberedTask == Composer.Companion.getEmpty()) {
                rememberedTask = new ConfigShareDialog.AsyncTask(animatable2, null);
                composer2.updateRememberedValue(rememberedTask);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, (Function2) rememberedTask, composer2, 6);

            MutableState searchState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf("")
            );
            boolean derivedInvalid = ((index & 896) == 256 || ((index & 512) != 0 && composer2.changed(list)))
                    | ((index2 & 896) == 256);
            Object rememberedFiltered = composer2.rememberedValue();
            if (derivedInvalid || rememberedFiltered == Composer.Companion.getEmpty()) {
                final boolean searchEnabled = flag3;
                rememberedFiltered = SnapshotStateKt.derivedStateOf(
                        () -> ConfigShareDialog.resolveItems(searchEnabled, list, searchState)
                );
                composer2.updateRememberedValue(rememberedFiltered);
            }
            State filteredState = (State) rememberedFiltered;

            Modifier scrimExtra;
            if (!flag2) {
                composer2.startReplaceGroup(291372336);
                composer2.endReplaceGroup();
                scrimExtra = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(291076596);
                boolean layerChanged = composer2.changedInstance(animatable2);
                Function1 scrimAlpha = (Function1) ComposeStateUtils.remember(
                        composer2, layerChanged,
                        () -> (Function1) (layer -> ConfigShareDialog.resolveAnimatable(animatable2, (GraphicsLayerScope) layer))
                );
                Modifier scrimBg = ComposeGraphics.backgroundDefault(
                        GraphicsLayerModifierKt.graphicsLayer(Modifier.Companion, scrimAlpha),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.4F), null, 2
                );
                MutableInteractionSource scrimInteraction = (MutableInteractionSource) ComposeStateUtils.remember(
                        composer2, InteractionSourceKt::MutableInteractionSource
                );
                scrimExtra = ComposeInteraction.clickable(
                        scrimBg, scrimInteraction, null, false, null, null, action2, 28
                );
                composer2.endReplaceGroup();
            }

            Modifier outerBoxModifier = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1).then(scrimExtra), ComposeUnits.dp(24.0F)
            );
            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerBoxPolicy, outerBoxModifier);

            Modifier cardDecorated = buildModalCardModifier(animatable2, flag2, index2, composer2);
            Modifier cardConsumeClick;
            if (flag2) {
                composer2.startReplaceGroup(-1593968293);
                MutableInteractionSource cardInteraction = (MutableInteractionSource) ComposeStateUtils.remember(
                        composer2, InteractionSourceKt::MutableInteractionSource
                );
                Object noopAction = composer2.rememberedValue();
                if (noopAction == Composer.Companion.getEmpty()) {
                    noopAction = (Function0) ConfigShareDialog::resolveShareDialog;
                    composer2.updateRememberedValue(noopAction);
                }
                cardConsumeClick = ComposeInteraction.clickable(
                        Modifier.Companion, cardInteraction, null, false, null, null, (Function0) noopAction, 28
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1593964880);
                composer2.endReplaceGroup();
                cardConsumeClick = Modifier.Companion;
            }

            MeasurePolicy cardColumnPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, cardColumnPolicy, cardDecorated.then(cardConsumeClick));
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;

            ConfigShareDialogSections.renderDialogHeader(
                    str7, str2, str3, action2, composer2,
                    (14 & (index2 >> 9)) | (112 & (index << 3)) | (896 & (index << 3)) | (7168 & (index >> 18))
            );
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);

            if (block2 == null && flag3 && !list.isEmpty()) {
                composer2.startReplaceGroup(782900841);
                Modifier searchRowMod = ComposeLayout.paddingHV(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F)
                );
                MeasurePolicy searchRowPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                        Alignment.Companion.getCenterVertically(), composer2, 54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, searchRowPolicy, searchRowMod);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                Modifier searchInputMod = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                Object rememberedOnQuery = composer2.rememberedValue();
                if (rememberedOnQuery == Composer.Companion.getEmpty()) {
                    rememberedOnQuery = (Function1) (str -> ConfigShareDialog.resolveUiState(searchState, (String) str));
                    composer2.updateRememberedValue(rememberedOnQuery);
                }
                NebulaUiPrimitives.renderSection(
                        readText(searchState), (Function1) rememberedOnQuery, searchInputMod, "Search...", "search",
                        false, false, null, 0, null, null, null, null, null, composer2, 27696, 0, 16352
                );

                List enabledVisible = ConfigShareEntryComponents.filterEnabledEntries(readItems(filteredState));
                int selectedCount = ConfigShareEntryComponents.countSelectedEntries(enabledVisible, map);
                boolean allSelected = !enabledVisible.isEmpty() && selectedCount == enabledVisible.size();
                boolean partiallySelected = selectedCount >= 1 && selectedCount < enabledVisible.size();
                boolean hasEnabled = !enabledVisible.isEmpty();
                boolean selectAllChanged = (((index & 7168 ^ 3072) > 2048 && composer2.changedInstance(map))
                        || (index & 3072) == 2048) | composer2.changed(filteredState);
                Object rememberedSelectAll = composer2.rememberedValue();
                if (selectAllChanged || rememberedSelectAll == Composer.Companion.getEmpty()) {
                    final Map capturedMap = map;
                    rememberedSelectAll = (Function0) () -> ConfigShareDialog.resolveEntries(capturedMap, filteredState);
                    composer2.updateRememberedValue(rememberedSelectAll);
                }
                ConfigShareDialog.renderPanelExtra(
                        allSelected, partiallySelected, hasEnabled, (Function0) rememberedSelectAll, composer2, 0
                );
                composer2.endNode();
                NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784095364);
                composer2.endReplaceGroup();
            }

            if (str9 != null) {
                composer2.startReplaceGroup(784132564);
                Modifier warnMod = ComposeLayout.paddingLTRB(
                        Modifier.Companion, ComposeUnits.dp(20.0F), ComposeUnits.dp(16.0F),
                        ComposeUnits.dp(20.0F), 0.0F, 8
                );
                ConfigShareDialogSections.renderWarningBanner(str9, warnMod, composer2, 14 & (index2 >> 15), 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784240196);
                composer2.endReplaceGroup();
            }

            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Modifier bodyBoxModifier = ComposeLayout.fillMaxWidth(
                    columnScope2.weight(Modifier.Companion, 1.0F, false), 0.0F, 1
            );
            MeasurePolicy bodyBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, bodyBoxPolicy, bodyBoxModifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollColModifier = ComposeLayout.paddingAll(
                    ComposeLayout.verticalScroll(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14
                    ),
                    ComposeUnits.dp(20.0F)
            );
            MeasurePolicy scrollColPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, scrollColPolicy, scrollColModifier);
            if (block != null) {
                composer2.startReplaceGroup(1218225853);
                final Function2 capturedOptions = block;
                Function3 optionsLambda = ComposableLambdaKt.rememberComposableLambda(
                        -1059910281, true,
                        (Function3) (colScope, c, num) -> ConfigShareDialog.renderContent(
                                capturedOptions, (ColumnScope) colScope, (Composer) c, ((Number) num).intValue()
                        ),
                        composer2, 54
                );
                ConfigShareEntryComponents.renderGroupCard("Options", null, optionsLambda, composer2, 390, 2);
                if (!flag3) {
                    composer2.startReplaceGroup(1009134026);
                    NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1218399112);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1218420936);
                composer2.endReplaceGroup();
            }

            if (block2 != null) {
                composer2.startReplaceGroup(1218469451);
                block2.invoke(composer2, 14 & index3);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1009142443);
                if (list.isEmpty()) {
                    composer2.startReplaceGroup(1009140790);
                    NebulaUiPrimitives.renderSectionAlt(
                            str10, str6, str11, ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(240.0F)),
                            null, composer2,
                            3072 | (14 & (index2 >> 18)) | (112 & (index >> 18)) | (896 & (index2 >> 15)), 16
                    );
                    composer2.endReplaceGroup();
                } else if (readItems(filteredState).isEmpty()) {
                    composer2.startReplaceGroup(1009150616);
                    String emptyQueryMsg =
                            "Nothing matches \"" + StringsKt.trim(readText(searchState)).toString() + "\".";
                    NebulaUiPrimitives.renderSectionAlt(
                            "search", "No matches", emptyQueryMsg,
                            ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(240.0F)),
                            null, composer2, 3126, 16
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1219295539);
                    Map groupedEntries = groupEntriesByCategory(readItems(filteredState), callback);
                    for (Entry entry : (Iterable<Entry>) groupedEntries.entrySet()) {
                        String groupKey = (String) entry.getKey();
                        List groupItems = (List) entry.getValue();
                        composer2.startMovableGroup(1009169273, groupKey);
                        final Map capturedMap = map;
                        final Function1 capturedSelector = callback;
                        final Function5 capturedRowContent = function5;
                        Function3 headerSlot = ComposableLambdaKt.rememberComposableLambda(
                                -2040347949, true,
                                (Function3) (rScope, c, num) -> ConfigShareDialog.renderContent(
                                        groupItems, capturedMap, filteredState, capturedSelector, groupKey,
                                        (RowScope) rScope, (Composer) c, ((Number) num).intValue()
                                ),
                                composer2, 54
                        );
                        Function3 bodySlot = ComposableLambdaKt.rememberComposableLambda(
                                -106666907, true,
                                (Function3) (cScope, c, num) -> ConfigShareDialog.renderContent(
                                        groupItems, capturedMap, capturedRowContent,
                                        (ColumnScope) cScope, (Composer) c, ((Number) num).intValue()
                                ),
                                composer2, 54
                        );
                        ConfigShareEntryComponents.renderGroupCard(groupKey, headerSlot, bodySlot, composer2, 432, 0);
                        composer2.endMovableGroup();
                    }
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 6, 30);
            composer2.endNode();

            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            Modifier footerModifier = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(14.0F)
            );
            MeasurePolicy footerPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, footerPolicy, footerModifier);
            RowScope footerRowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str4, ComposeLayout.rowWeight(footerRowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12), null, null, null,
                    0L, null, null, TextUnitKt.getSp(16), ComposeGraphics.textOverflowEllipsis(), false, 1, 0,
                    null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576 | (14 & (index >> 12)), 25008, 108520
            );
            if (content == null) {
                composer2.startReplaceGroup(-712119853);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1962634258);
                content.invoke(footerRowScope, composer2, 6 | (112 & (index2 >> 24)));
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection(
                    "Cancel", action2, null, null, ButtonStyleVariant.Ghost, false,
                    composer2, 24582 | (112 & (index >> 24)), 44
            );
            boolean confirmChanged = ((index & 234881024) == 67108864) | ((index & 1879048192) == 536870912);
            Object rememberedConfirm = composer2.rememberedValue();
            if (confirmChanged || rememberedConfirm == Composer.Companion.getEmpty()) {
                rememberedConfirm = (Function0) () -> ConfigShareDialog.resolveCallback(action, action2);
                composer2.updateRememberedValue(rememberedConfirm);
            }
            NebulaUiPrimitives.renderSection(
                    str5, (Function0) rememberedConfirm, null, str8, ButtonStyleVariant.Primary, flag,
                    composer2, 24576 | (14 & (index >> 15)) | (7168 & (index2 >> 3)) | (458752 & (index >> 3)), 4
            );
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Map cMap = map;
            final String cEmptyTitle = str6;
            final boolean cModal = flag2;
            final Function2 cOptions = block;
            final boolean cSearchable = flag3;
            final String cIcon = str7;
            final String cPrimaryIcon = str8;
            final String cWarning = str9;
            final String cEmptyIcon = str10;
            final String cEmptyBody = str11;
            final Function1 cSelector = callback;
            final Function3 cFooterSlot = content;
            final Function2 cCustomBody = block2;
            final Function5 cRowSlot = function5;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanel(
                            str2, str3, list, cMap, str4, str5, flag, cEmptyTitle, action, action2, cModal,
                            cOptions, cSearchable, cIcon, cPrimaryIcon, cWarning, cEmptyIcon, cEmptyBody,
                            cSelector, cFooterSlot, cCustomBody, cRowSlot, idx, offset, changed, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    private static Modifier buildModalCardModifier(
            Animatable animatable2, boolean flag2, int index2, Composer composer2
    ) {
        Modifier cardBase = ComposeLayout.heightIn(
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(560.0F)),
                0.0F, ComposeUnits.dp(660.0F), 1
        );
        boolean scaleChanged = composer2.changedInstance(animatable2) | ((index2 & 14) == 4);
        Object rememberedCardLayer = composer2.rememberedValue();
        if (scaleChanged || rememberedCardLayer == Composer.Companion.getEmpty()) {
            rememberedCardLayer = (Function1) (layer -> ConfigShareDialog.resolveAnimatable(
                    animatable2, flag2, (GraphicsLayerScope) layer
            ));
            composer2.updateRememberedValue(rememberedCardLayer);
        }
        long zeroBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
        long dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(
                (zeroBits << 32) | (zeroBits & 0xFFFFFFFFL)
        );
        Shadow cardShadow = KotlinReflectBridge.newSynthetic(
                Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeUnits.dp(23.0F), ThemeColors.INSTANCE.scrim(composer2, 6), ComposeUnits.dp(14.0F),
                dpOffset, 0.387F, 0, 32, null
        );
        Modifier shadowed = ClipKt.clip(
                ShadowKt.dropShadow(
                        GraphicsLayerModifierKt.graphicsLayer(cardBase, (Function1) rememberedCardLayer),
                        ConfigShareDialog.roundedCornerShape, cardShadow
                ),
                ConfigShareDialog.roundedCornerShape
        );
        Modifier bg = ComposeGraphics.backgroundDefault(
                shadowed, ThemeColors.INSTANCE.background(composer2, 6), null, 2
        );
        return ComposeGraphics.border(
                bg, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.divider(composer2, 6),
                ConfigShareDialog.roundedCornerShape
        );
    }
}
