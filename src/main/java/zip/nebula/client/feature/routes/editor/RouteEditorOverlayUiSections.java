package zip.nebula.client.feature.routes.editor;

import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.text.TextStyle;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorControlsUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorHeaderUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorInspectorUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorTextFieldUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorWaypointListUi;

final class RouteEditorOverlayUiSections {
    private RouteEditorOverlayUiSections() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionAlt(RouteDraft routeDraft, int idx, Map map, Composer composer, int changed) {
        RouteEditorInspectorUi.renderWaypointInspector(routeDraft, idx, map, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSection(
        String value,
        Modifier modifier,
        String placeholder,
        boolean hasError,
        String suffix,
        TextStyle textStyle,
        FocusRequester focusRequester,
        Function1 onScrollDelta,
        Function0 onBlurAction,
        Function1 onCommitValue,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        RouteEditorTextFieldUi.renderInlineTextField(
            value, modifier, placeholder, hasError, suffix, textStyle, focusRequester,
            onScrollDelta, onBlurAction, onCommitValue, composer, idx, defaultFlags
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSection(RouteDraft routeDraft, boolean isDirty, Composer composer, int idx) {
        RouteEditorHeaderUi.renderHeaderToolbar(routeDraft, isDirty, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionAlt(
        String label,
        Modifier modifier,
        String iconName,
        boolean isPrimary,
        boolean isDestructive,
        boolean isEnabled,
        Function0 onClick,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        RouteEditorControlsUi.renderActionButton(
            label, modifier, iconName, isPrimary, isDestructive, isEnabled, onClick, composer, idx, defaultFlags
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionAlt(String routeName, Modifier modifier, Composer composer, int idx) {
        RouteEditorHeaderUi.renderEditableRouteTitle(routeName, modifier, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionAlt(
        String label,
        boolean isSelected,
        long selectedColor,
        Modifier modifier,
        Function0 onClick,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        RouteEditorControlsUi.renderSelectableChip(
            label, isSelected, selectedColor, modifier, onClick, composer, idx, defaultFlags
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit renderContent(RouteDraft routeDraft, RowScope rowScope, Composer composer, int idx) {
        return RouteEditorHeaderUi.renderIslandFieldContent(routeDraft, rowScope, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionPrimary(RouteDraft routeDraft, int idx, Map map, Composer composer, int changed) {
        RouteEditorWaypointListUi.renderWaypointList(routeDraft, idx, map, composer, changed);
    }
}
