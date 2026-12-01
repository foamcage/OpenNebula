package zip.nebula.client.ui.compose.runtime;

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
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import java.util.Objects;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/**
 * Zero-reflection Jetpack Compose layout node helpers for Java UI screens.
 * Replaces repetitive decompiled {@code Updater} / {@code startReusableNode} boilerplate
 * while preserving exact Compose slot-table and node-application semantics.
 */
public final class ComposeLayoutHelpers {
    private static final Function2<ComposeUiNode, Unit, Unit> RECONCILE_DEACTIVATED =
        (node, ignored) -> {
            ComposeUiNode.Companion.getApplyOnDeactivatedNodeAssertion().invoke(node);
            return Unit.INSTANCE;
        };

    private ComposeLayoutHelpers() {}

    /**
     * Emits a Compose reusable layout node and applies its {@link MeasurePolicy},
     * resolved {@link CompositionLocalMap}, composite key hash, deactivation assertion,
     * and materialized {@link Modifier}. Caller must pair with {@code composer.endNode()}.
     */
    public static void beginLayoutNode(Composer composer, MeasurePolicy measurePolicy, Modifier modifier) {
        int compositeKeyHash = Long.hashCode(ComposablesKt.getCurrentCompositeKeyHashCode(composer, 0));
        CompositionLocalMap localMap = composer.getCurrentCompositionLocalMap();
        Modifier materialized = ComposedModifierKt.materializeModifier(composer, modifier);
        Function0<ComposeUiNode> constructor = ComposeUiNode.Companion.getConstructor();
        if (!(composer.getApplier() instanceof Applier)) {
            ComposablesKt.invalidApplier();
        }
        composer.startReusableNode();
        if (composer.getInserting()) {
            composer.createNode(constructor);
        } else {
            composer.useNode();
        }
        applyIfChanged(composer, measurePolicy, ComposeUiNode.Companion.getSetMeasurePolicy());
        applyIfChanged(composer, localMap, ComposeUiNode.Companion.getSetResolvedCompositionLocals());
        applyIfChanged(composer, Integer.valueOf(compositeKeyHash), ComposeUiNode.Companion.getSetCompositeKeyHash());
        composer.apply(Unit.INSTANCE, RECONCILE_DEACTIVATED);
        applyIfChanged(composer, materialized, ComposeUiNode.Companion.getSetModifier());
    }

    /**
     * Applies {@code value} via {@code setter} during node insertion or when changed from the
     * slot-table's remembered value (matching {@code androidx.compose.runtime.Updater.set-impl}).
     */
    public static <T, V> void applyIfChanged(Composer composer, V value, Function2<? super T, ? super V, Unit> setter) {
        if (composer.getInserting() || !Objects.equals(composer.rememberedValue(), value)) {
            composer.updateRememberedValue(value);
            composer.apply(value, setter);
        }
    }

    /**
     * Applies a reconciliation action to the current node (matching {@code Updater.reconcile-impl}).
     */
    public static <T> void reconcileNode(Composer composer, Function1<? super T, Unit> action) {
        composer.apply(Unit.INSTANCE, (T node, Unit ignored) -> {
            action.invoke(node);
            return Unit.INSTANCE;
        });
    }

    public static void column(
        Composer composer,
        Modifier modifier,
        Arrangement.Vertical verticalArrangement,
        Alignment.Horizontal horizontalAlignment,
        Consumer<ColumnScope> content
    ) {
        MeasurePolicy policy = ColumnKt.columnMeasurePolicy(verticalArrangement, horizontalAlignment, composer, 0);
        beginLayoutNode(composer, policy, modifier);
        content.accept(ColumnScopeInstance.INSTANCE);
        composer.endNode();
    }

    public static void column(Composer composer, Modifier modifier, Consumer<ColumnScope> content) {
        column(composer, modifier, Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), content);
    }

    public static void row(
        Composer composer,
        Modifier modifier,
        Arrangement.Horizontal horizontalArrangement,
        Alignment.Vertical verticalAlignment,
        Consumer<RowScope> content
    ) {
        MeasurePolicy policy = RowKt.rowMeasurePolicy(horizontalArrangement, verticalAlignment, composer, 0);
        beginLayoutNode(composer, policy, modifier);
        content.accept(RowScopeInstance.INSTANCE);
        composer.endNode();
    }

    public static void row(Composer composer, Modifier modifier, Consumer<RowScope> content) {
        row(composer, modifier, Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), content);
    }

    public static void box(
        Composer composer,
        Modifier modifier,
        Alignment contentAlignment,
        boolean propagateMinConstraints,
        Consumer<BoxScope> content
    ) {
        MeasurePolicy policy = BoxKt.maybeCachedBoxMeasurePolicy(contentAlignment, propagateMinConstraints);
        beginLayoutNode(composer, policy, modifier);
        content.accept(BoxScopeInstance.INSTANCE);
        composer.endNode();
    }

    public static void box(Composer composer, Modifier modifier, Consumer<BoxScope> content) {
        box(composer, modifier, Alignment.Companion.getTopStart(), false, content);
    }
}
