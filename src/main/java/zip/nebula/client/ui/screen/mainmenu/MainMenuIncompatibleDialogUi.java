package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class MainMenuIncompatibleDialogUi {
    private MainMenuIncompatibleDialogUi() {
    }

    private static int dirtyListBit(Composer composer, List list, int changed) {
        boolean isChanged = (changed & 8) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return isChanged ? 4 : 2;
    }

    public static io.ktor.util.reflect.TypeInfo createStringListTypeInfo() {
        KClass listKClass = Reflection.getOrCreateKotlinClass(List.class);
        KType listKType = null;
        try {
            listKType = Reflection.typeOf(List.class, KTypeProjection.invariant(Reflection.typeOf(String.class)));
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Could not resolve KType for List<String>", ex);
        }
        return new io.ktor.util.reflect.TypeInfo(listKClass, false, listKType);
    }

    public static List<String> resolveMatchingModNames(List rawModIds) {
        HashSet incompatibleSet = CollectionsKt.toHashSet(rawModIds);
        List<String> matchingNames = new ArrayList<>();
        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            if (incompatibleSet.contains(container.getMetadata().getId())) {
                matchingNames.add(container.getMetadata().getName());
            }
        }
        return matchingNames;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAnimatedOverlay(
            Function0 onQuit,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            List mods = MainMenuOverlayUi.resolveItemsPrimary();
            if (mods == null) {
                mods = CollectionsKt.emptyList();
            }
            Function0 onContinue = (Function0) ComposeStateUtils.remember(
                    composer,
                    () -> (Function0) MainMenuOverlayUi::resolveTarget
            );
            renderIncompatibleModsDialog(mods, onContinue, onQuit, composer, 48);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderIncompatibleModsDialog(
            List modNames,
            Function0 onContinue,
            Function0 onQuit,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1317249590);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyListBit(composer, modNames, changed);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onContinue) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onQuit) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            NebulaUiPrimitives.renderSection(
                    "Incompatible Mods Detected",
                    onContinue,
                    null,
                    "The following mods are incompatible with Nebula and may break your game:",
                    0.0F,
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            -81247892,
                            true,
                            (Function3) (rowScope, innerComposer, innerChanged) -> composeDialogActions(
                                    onQuit,
                                    onContinue,
                                    (RowScope) rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            -1969626283,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeDialogBodyCard(
                                    modNames,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    14355462 | 112 & dirty,
                    20
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderIncompatibleModsDialog(
                        modNames,
                        onContinue,
                        onQuit,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeDialogActions(
            Function0 onQuit,
            Function0 onContinue,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSection("Quit", onQuit, null, null, ButtonStyleVariant.Ghost, false, composer, 24582, 44);
            NebulaUiPrimitives.renderSection(
                    "Continue",
                    onContinue,
                    null,
                    null,
                    ButtonStyleVariant.Primary,
                    false,
                    composer,
                    24582,
                    44
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeDialogBodyCard(
            List modNames,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionExtra(
                    ComposeLayout.heightIn(Modifier.Companion, 0.0F, ComposeUnits.dp(240.0F), 1),
                    ComposableLambdaKt.rememberComposableLambda(
                            1106751100,
                            true,
                            (Function3) (innerScope, innerComposer, innerChanged) -> composeModRowsList(
                                    modNames,
                                    (ColumnScope) innerScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    54,
                    0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeModRowsList(
            List modNames,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier scrollMod = ComposeLayout.verticalScroll(
                    Modifier.Companion,
                    ScrollKt.rememberScrollState(0, composer, 0, 1),
                    false,
                    null,
                    false,
                    14
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, scrollMod);
            composer.startReplaceGroup(-504519692);
            int rowIdx = 0;
            for (Object item : modNames) {
                int currentIdx = rowIdx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String modName = (String) item;
                if (currentIdx > 0) {
                    composer.startReplaceGroup(1461358769);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(14.0F), ComposeUnits.dp(14.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1942471326);
                    composer.endReplaceGroup();
                }
                Modifier rowMod = ComposeLayout.paddingHV(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeUnits.dp(14.0F),
                        ComposeUnits.dp(9.0F)
                );
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                        Alignment.Companion.getCenterVertically(),
                        composer,
                        54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
                Painter warningIcon = ComposeImageResources.rememberIconPainter("alert-triangle", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        warningIcon,
                        null,
                        ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                        ThemeColors.INSTANCE.error(composer, 6),
                        composer,
                        432 | Painter.$stable,
                        0
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        modName,
                        null,
                        ThemeColors.INSTANCE.onBackground(composer, 6),
                        null,
                        TextUnitKt.getSp(13),
                        null,
                        null,
                        null,
                        0L,
                        null,
                        null,
                        TextUnitKt.getSp(16),
                        ComposeGraphics.textOverflowEllipsis(),
                        false,
                        1,
                        0,
                        null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        composer,
                        24576,
                        25008,
                        108522
                );
                composer.endNode();
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
