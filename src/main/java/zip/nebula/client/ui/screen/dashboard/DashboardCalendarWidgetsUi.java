package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class DashboardCalendarWidgetsUi {
    private DashboardCalendarWidgetsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderAvatarBox(Painter painter, String initial, int sizeDp, Shape shape, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-993103396);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyBit(composer2, changed, 8, painter, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(initial) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(sizeDp) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= ((defaultFlags & 8) == 0 && composer2.changed(shape)) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            composer2.startDefaults();
            if ((changed & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 8) != 0) {
                    index &= -7169;
                }
            } else if ((defaultFlags & 8) != 0) {
                shape = RoundedCornerShapeKt.getCircleShape();
                index &= -7169;
            }
            composer2.endDefaults();

            Modifier avatarMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp((float) sizeDp)), shape),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.3F),
                shape
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                avatarMod
            );
            if (painter != null) {
                composer2.startReplaceGroup(-1234691782);
                ImageKt.Image(
                    painter,
                    null,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    null,
                    ContentScale.Companion.getCrop(),
                    0.0F,
                    null,
                    composer2,
                    25008 | Painter.$stable | (14 & index),
                    104
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1234464428);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    initial,
                    null,
                    ThemeColors.INSTANCE.primary(composer2, 6),
                    null,
                    TextUnitKt.getSp((double) sizeDp / 2.4),
                    null,
                    FontWeight.Companion.getSemiBold(),
                    null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getTITLE_STYLE(),
                    composer2,
                    1572864 | (14 & (index >> 3)),
                    0,
                    130986
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Shape capturedShape = shape;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(
                    painter, initial, sizeDp, capturedShape, changed, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderTooltipMacroRow(Color color, String label, String durationText, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1923251448);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(color) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(label) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(durationText) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            long dotColor = color != null ? ComposeGraphics.colorUnbox(color) : ComposeGraphics.colorTransparent();
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(7.0F)), RoundedCornerShapeKt.getCircleShape()),
                    dotColor,
                    null,
                    2
                ),
                composer2,
                0
            );

            long labelColor;
            if (color == null) {
                composer2.startReplaceGroup(177693390);
                labelColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(177694537);
                labelColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                labelColor,
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576 | (14 & (index >> 3)),
                25008,
                108520
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                durationText,
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576 | (14 & (index >> 6)),
                48,
                129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(
                    color, label, durationText, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static ProfileChangelog findSelectedChangelog(List list, String selectedId) {
        for (Object item : list) {
            ProfileChangelog log = (ProfileChangelog) item;
            if (Objects.equals(log.getId(), selectedId)) {
                return log;
            }
        }
        return (ProfileChangelog) CollectionsKt.firstOrNull(list);
    }

    static void renderChangelogsCard(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(33098087);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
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
            boolean listChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list));
            Object cachedState = composer2.rememberedValue();
            MutableState selectedIdState;
            if (!listChanged && cachedState != Composer.Companion.getEmpty()) {
                selectedIdState = (MutableState) cachedState;
            } else {
                ProfileChangelog first = (ProfileChangelog) CollectionsKt.firstOrNull(list);
                selectedIdState = ComposeStateUtils.mutableStateOf(first != null ? first.getId() : null);
                composer2.updateRememberedValue(selectedIdState);
            }
            ProfileChangelog selectedLog = findSelectedChangelog(list, DashboardCalendarPanel.resolveTextSecondaryAlt(selectedIdState));
            DashboardCalendarPanel.renderPanelEntry(
                modifier,
                ComposableLambdaKt.rememberComposableLambda(
                    -1329301114,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContent(
                        selectedLog, list, selectedIdState, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | (14 & (index >> 3)),
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(
                    list, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderMinecraftAccountBadge(String username, Painter helmPainter, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1130085805);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(username) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, helmPainter, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(188.0F))
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanel(
                helmPainter,
                StringsKt.take(username, 1).toUpperCase(Locale.ROOT),
                42,
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F)),
                composer2,
                384 | Painter.$stable | (14 & (index >> 3)),
                0
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            TextStyle mcHeaderStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(10), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, TextUnitKt.getSp(12), null, null, null, 0, 0, null, 16646141, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "MINECRAFT",
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                null, 0L, null, FontWeight.Companion.getBold(), null, TextUnitKt.getSp(1),
                null, null, 0L, 0, false, 0, 0, null, mcHeaderStyle, composer2, 102236166, 0, 130746
            );
            TextStyle mcNameStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                0L, TextUnitKt.getSp(14), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, TextUnitKt.getSp(17), null, null, null, 0, 0, null, 16646141, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                username,
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null, 0L, null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null, mcNameStyle, composer2, 14 & index, 24960, 110586
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(
                    username, helmPainter, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit renderProfileBannerBody(
        Painter discordAvatar,
        UserProfile userProfile,
        String mcUsername,
        Painter mcHelm,
        long todayTime,
        boolean refreshing,
        Function0 onRefresh,
        BoxScope boxScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rowMod = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(18.0F),
                ComposeUnits.dp(16.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(14.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                rowMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            DashboardCalendarPanel.renderPanel(
                discordAvatar,
                StringsKt.take(userProfile.getActiveLabel(), 1).toUpperCase(Locale.ROOT),
                58,
                null,
                composer2,
                384 | Painter.$stable,
                8
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(5.0F)), Alignment.Companion.getStart(), composer2, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            RowScope titleRowScope = RowScopeInstance.INSTANCE;
            TextStyle welcomeStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                0L, TextUnitKt.getSp(21), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, TextUnitKt.getSp(26), null, null, null, 0, 0, null, 16646141, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Welcome " + userProfile.getActiveLabel(),
                titleRowScope.weight(Modifier.Companion, 1.0F, false),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null, 0L, null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null, welcomeStyle, composer2, 0, 24960, 110584
            );
            DashboardCalendarPanel.renderPanelFallback(DashboardCalendarPanel.extractText(userProfile.getRole().name()), composer2, 0);
            composer2.endNode();

            String todaySub = todayTime > 0L
                ? "You've macroed for " + DashboardCalendarPanel.resolveText(todayTime) + " today."
                : "You haven't macroed today yet.";
            TextStyle subStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, TextUnitKt.getSp(15), null, null, null, 0, 0, null, 16646141, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                todaySub, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L,
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, subStyle, composer2, 0, 0, 131066
            );
            composer2.endNode();

            DashboardCalendarPanel.renderPanelState(mcUsername, mcHelm, composer2, Painter.$stable << 3);
            AnimatedVisibilityKt.AnimatedVisibility(
                rowScope,
                false,
                null, null, null, null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -171815502,
                    true,
                    (Function3) (animatedVisibilityScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(
                        refreshing, onRefresh, (AnimatedVisibilityScope) animatedVisibilityScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1572918,
                30
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderMetricTileBody(DashboardCalendarPanel.DashboardMetric metric, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer, 6),
                ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(16.0F))
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                Modifier.Companion
            );
            Modifier iconBoxMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(24.0F)),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                ),
                ComposeGraphics.colorWithAlpha(metric.getColor(), 0.12F),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                iconBoxMod
            );
            Painter iconPainter = ComposeImageResources.rememberIconPainter(metric.getIcon(), composer, 0);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                iconPainter,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                metric.getColor(),
                composer,
                432 | Painter.$stable,
                0
            );
            composer.endNode();

            TextStyle labelStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                metric.getLabel(), null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L,
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, labelStyle, composer, 0, 0, 131066
            );
            composer.endNode();

            TextStyle valueStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                0L, TextUnitKt.getSp(22), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, TextUnitKt.getSp(28), null, null, null, 0, 0, null, 16646141, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                metric.getValue(), null, ThemeColors.INSTANCE.onBackground(composer, 6), null, 0L,
                null, FontWeight.Companion.getSemiBold(), null, 0L, null, null, 0L, 0, false, 0, 0, null,
                valueStyle, composer, 1572864, 0, 131002
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderRolePill(String roleText, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(948844262);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(roleText) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier pillMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ComposeGraphics.border(
                        ClipKt.clip(Modifier.Companion, RoundedCornerShapeKt.getCircleShape()),
                        ComposeUnits.dp(1.0F),
                        ComposeGraphics.colorWithAlpha(primaryColor, 0.3F),
                        RoundedCornerShapeKt.getCircleShape()
                    ),
                    ComposeGraphics.colorWithAlpha(primaryColor, 0.08F),
                    null,
                    2
                ),
                ComposeUnits.dp(8.0F),
                ComposeUnits.dp(2.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                pillMod
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                roleText.toUpperCase(Locale.ROOT),
                null,
                primaryColor,
                null,
                TextUnitKt.getSp(9),
                null, null, null,
                TextUnitKt.getSp(1),
                null, null,
                TextUnitKt.getSp(13),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 100687872, 48, 128746
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtra(roleText, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    static void renderCardSurface(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-87356815);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier cardMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(modifier, DashboardCalendarPanel.roundedCornerShape),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                DashboardCalendarPanel.roundedCornerShape
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                cardMod
            );
            content.invoke(BoxScopeInstance.INSTANCE, composer2, 6 | (112 & ((7168 & (index << 6)) >> 6)));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelHelper(
                    capturedMod, content, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderMetricsRow(Statistics statistics, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1206965867);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            List metrics = CollectionsKt.listOf(new DashboardCalendarPanel.DashboardMetric[] {
                new DashboardCalendarPanel.DashboardMetric(
                    "Macro Time",
                    DashboardCalendarPanel.resolveText(statistics.getTotalTimeMacroed()),
                    "power",
                    ThemeColors.INSTANCE.primary(composer2, 6),
                    null
                ),
                new DashboardCalendarPanel.DashboardMetric(
                    "Profit",
                    statistics.getTotalProfit() == 0.0 ? "N/A" : DashboardCalendarPanel.resolveTextAltAlt(statistics.getTotalProfit()),
                    "cube",
                    ColorKt.Color(4294286859L),
                    null
                ),
                new DashboardCalendarPanel.DashboardMetric(
                    "EXP Gained",
                    DashboardCalendarPanel.resolveTextAltAlt(statistics.getTotalExpGained()),
                    "arrow-up",
                    ColorKt.Color(4280468830L),
                    null
                ),
                new DashboardCalendarPanel.DashboardMetric(
                    "Macro Starts",
                    DashboardCalendarPanel.resolveTextAltAlt((double) statistics.getTotalMacroStarts()),
                    "milestone",
                    ThemeColors.INSTANCE.secondary(composer2, 6),
                    null
                ),
                new DashboardCalendarPanel.DashboardMetric(
                    "Failsafes",
                    DashboardCalendarPanel.resolveTextAltAlt((double) statistics.getTotalFailsafes()),
                    "alert-triangle",
                    ThemeColors.INSTANCE.error(composer2, 6),
                    null
                )
            });

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getTop(), composer2, 6),
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-1697545687);
            for (Object item : metrics) {
                DashboardCalendarPanel.DashboardMetric metric = (DashboardCalendarPanel.DashboardMetric) item;
                DashboardCalendarPanel.renderPanelEntry(
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ComposableLambdaKt.rememberComposableLambda(
                        1022900189,
                        true,
                        (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentData(
                            metric, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    48,
                    0
                );
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(
                    statistics, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderBottomSplitRow(List changelogs, ProfileLeaderboardSummary leaderboard, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1515802612);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, changelogs, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, leaderboard, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getTop(), composer2, 6),
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(300.0F))
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelSecondaryAlt(
                changelogs,
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 3.0F, false, 2), 0.0F, 1),
                composer2,
                14 & index,
                0
            );
            DashboardCalendarPanel.renderPanel(
                leaderboard,
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 2.0F, false, 2), 0.0F, 1),
                composer2,
                ProfileLeaderboardSummary.STABILITY_FLAGS | (14 & (index >> 3)),
                0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelItem(
                    changelogs, leaderboard, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
