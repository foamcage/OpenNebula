package zip.nebula.client.ui.screen.core;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.command.CommandKeybindManager;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindContext;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.screen.mainmenu.CommandBindRowUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class CommandBindsEditorUi {
    public static final Map lookupMap = MapsKt.mapOf(new Pair[]{
            TuplesKt.to(KeybindContext.OUTSIDE_GUI, "Outside GUI"),
            TuplesKt.to(KeybindContext.INSIDE_GUI, "Inside GUI"),
            TuplesKt.to(KeybindContext.EVERYWHERE, "Everywhere")
    });

    private CommandBindsEditorUi() {
    }

    public static final Map getLookupMap() {
        return lookupMap;
    }

    private static MacroCommandListState rememberListState(Composer composer) {
        return (MacroCommandListState) ComposeStateUtils.remember(composer, MacroCommandListState::new);
    }

    private static List<Pair<Integer, CommandKeybind>> filterIndexedEntries(List<?> entries, String query) {
        List<Pair<Integer, CommandKeybind>> filtered = new ArrayList<>(entries.size());
        int index = 0;
        for (Object item : entries) {
            int currentIdx = index++;
            if (currentIdx < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            CommandKeybind bind = (CommandKeybind) item;
            if (query.isEmpty() || StringsKt.contains(bind.getCommand(), query, true)) {
                filtered.add(TuplesKt.to(currentIdx, bind));
            }
        }
        return filtered;
    }

    public static final void renderSection(Composer composer, int changed) {
        composer = composer.startRestartGroup(249810521);
        if (composer.shouldExecute(changed != 0, changed & 1)) {
            MacroCommandListState listState = rememberListState(composer);
            String query = (String) composer.consume(GuiNavigationLocals.getLOCAL_SEARCH_QUERY());
            List entries = listState.getEntries();
            boolean filterInvalid = composer.changed(entries) | composer.changed(query);
            Object rememberedFiltered = composer.rememberedValue();
            if (filterInvalid || rememberedFiltered == Composer.Companion.getEmpty()) {
                List<Pair<Integer, CommandKeybind>> computed = filterIndexedEntries(entries, query);
                composer.updateRememberedValue(computed);
                rememberedFiltered = computed;
            }
            List filteredList = (List) rememberedFiltered;
            Modifier rootMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ThemeColors.INSTANCE.surface(composer, 6),
                    null,
                    2
            );
            MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, rootBoxPolicy, rootMod);
            if (listState.getEntries().isEmpty()) {
                composer.startReplaceGroup(-826745843);
                NebulaUiPrimitives.renderSectionAlt(
                        "keyboard",
                        "No command binds",
                        "Bind a key to send a command in-game.",
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                                1012539587,
                                true,
                                (Function3) (rowScope, innerComposer, innerChanged) -> renderAddBindButton(
                                        listState,
                                        (RowScope) rowScope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        25014,
                        8
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-826327684);
                MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                        Arrangement.INSTANCE.getTop(),
                        Alignment.Companion.getStart(),
                        composer,
                        0
                );
                ComposeLayoutHelpers.beginLayoutNode(
                        composer,
                        colPolicy,
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
                );
                ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
                NebulaUiPrimitives.renderSectionExtra(
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                                -895240204,
                                true,
                                (Function3) (rowScope, innerComposer, innerChanged) -> renderCommandBindCount(
                                        filteredList,
                                        (RowScope) rowScope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        ComposableLambdaKt.rememberComposableLambda(
                                -1012876973,
                                true,
                                (Function3) (rowScope, innerComposer, innerChanged) -> renderAddBindButton(
                                        listState,
                                        (RowScope) rowScope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        432,
                        1
                );
                Modifier contentBoxMod = ComposeLayout.fillMaxWidth(
                        ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                        0.0F,
                        1
                );
                MeasurePolicy contentBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, contentBoxPolicy, contentBoxMod);
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                if (filteredList.isEmpty()) {
                    composer.startReplaceGroup(-1112680246);
                    NebulaUiPrimitives.renderSectionAlt(
                            "search",
                            "No command binds match \"" + query + "\"",
                            "Try part of the command.",
                            null,
                            null,
                            composer,
                            390,
                            24
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1112346314);
                    ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
                    Modifier scrollMod = ComposeLayout.paddingAll(
                            ComposeLayout.verticalScroll(
                                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                                    scrollState,
                                    false,
                                    null,
                                    false,
                                    14
                            ),
                            ComposeUnits.dp(24.0F)
                    );
                    MeasurePolicy listColPolicy = ColumnKt.columnMeasurePolicy(
                            Arrangement.INSTANCE.getTop(),
                            Alignment.Companion.getStart(),
                            composer,
                            0
                    );
                    ComposeLayoutHelpers.beginLayoutNode(composer, listColPolicy, scrollMod);
                    NebulaUiPrimitives.renderSectionExtra(
                            null,
                            ComposableLambdaKt.rememberComposableLambda(
                                    -509491200,
                                    true,
                                    (Function3) (innerColScope, innerComposer, innerChanged) -> renderFilteredBindRows(
                                            filteredList,
                                            listState,
                                            (ColumnScope) innerColScope,
                                            (Composer) innerComposer,
                                            ((Number) innerChanged).intValue()
                                    ),
                                    composer,
                                    54
                            ),
                            composer,
                            48,
                            1
                    );
                    composer.endNode();
                    ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer, 6, 30);
                    composer.endReplaceGroup();
                }
                composer.endNode();
                composer.endNode();
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> renderContent(changed, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static Unit renderCommandBindCount(List filteredList, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionAlt(filteredList.size(), "command bind", null, composer, 48, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderAddBindButton(
            MacroCommandListState listState,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            boolean invalid = composer.changed(listState);
            Object onClick = composer.rememberedValue();
            if (invalid || onClick == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    listState.addDefaultEntry();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onClick = action;
            }
            NebulaUiPrimitives.renderSection(
                    "Add bind",
                    (Function0) onClick,
                    null,
                    "plus",
                    ButtonStyleVariant.Primary,
                    false,
                    composer,
                    27654,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderFilteredBindRows(
            List filteredList,
            MacroCommandListState listState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            int rowIdx = 0;
            for (Object item : filteredList) {
                int displayIdx = rowIdx++;
                if (displayIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Pair pair = (Pair) item;
                int entryIdx = ((Number) pair.component1()).intValue();
                CommandKeybind bind = (CommandKeybind) pair.component2();
                composer.startMovableGroup(-1016676700, entryIdx);
                if (displayIdx > 0) {
                    composer.startReplaceGroup(-1016675436);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1452120353);
                    composer.endReplaceGroup();
                }
                List allEntries = listState.getEntries();
                boolean rowDirty = composer.changed(listState)
                        | composer.changed(entryIdx)
                        | composer.changedInstance(bind);
                Object onKeybindChange = composer.rememberedValue();
                if (rowDirty || onKeybindChange == Composer.Companion.getEmpty()) {
                    Function1 cb = keybind -> {
                        listState.updateEntryAt(entryIdx, bind.resolveCommandKeybind((Keybind) keybind));
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(cb);
                    onKeybindChange = cb;
                }
                Object onCommandChange = ComposeStateUtils.remember(
                        composer,
                        rowDirty,
                        () -> (Function1) (str -> {
                            listState.updateEntryAt(
                                    entryIdx,
                                    CommandKeybind.copyWithDefaults(bind, null, 0, (String) str, null, 0, 27, null)
                            );
                            return Unit.INSTANCE;
                        })
                );
                Object onModeChange = ComposeStateUtils.remember(
                        composer,
                        rowDirty,
                        () -> (Function1) (ctx -> {
                            listState.updateEntryAt(
                                    entryIdx,
                                    CommandKeybind.copyWithDefaults(bind, null, 0, null, (KeybindContext) ctx, 0, 23, null)
                            );
                            return Unit.INSTANCE;
                        })
                );
                boolean deleteDirty = composer.changed(listState) | composer.changed(entryIdx);
                Object onDelete = ComposeStateUtils.remember(
                        composer,
                        deleteDirty,
                        () -> (Function0) (() -> {
                            listState.removeEntryAt(entryIdx);
                            return Unit.INSTANCE;
                        })
                );
                CommandBindRowUi.renderCommandBindRow(
                        entryIdx,
                        bind,
                        allEntries,
                        (Function1) onKeybindChange,
                        (Function1) onCommandChange,
                        (Function1) onModeChange,
                        (Function0) onDelete,
                        composer,
                        CommandKeybind.count << 3
                );
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class MacroCommandListState {
        public final MutableState entriesState = ComposeStateUtils.mutableStateOf(
                CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds())
        );

        public final List getEntries() {
            State state = this.entriesState;
            return (List) state.getValue();
        }

        public final void removeEntryAt(int idx) {
            CommandKeybindManager.INSTANCE.removeKeybindAt(idx);
            this.syncEntries();
        }

        public final void addDefaultEntry() {
            CommandKeybindManager.addKeybindDefault(CommandKeybindManager.INSTANCE, null, 1, null);
            this.syncEntries();
        }

        public final void syncEntries() {
            this.entriesState.setValue(CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds()));
        }

        public final void updateEntryAt(int idx, CommandKeybind commandKeybind) {
            CommandKeybindManager.INSTANCE.updateKeybindAt(idx, commandKeybind);
            this.syncEntries();
        }
    }
}
