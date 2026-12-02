package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.Popup_skikoKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.miningqol.forge.ForgeRecipe;
import zip.nebula.client.feature.miningqol.forge.ForgeRecipeCatalog;
import zip.nebula.client.skyblock.item.SkyBlockItemIconResolver;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ItemPickerDialogWidget;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ItemPickerGridUi {

    private ItemPickerGridUi() {
    }

    public static ItemStack resolveItemStack(String itemId, ForgeRecipe forgeRecipe) {
        if (forgeRecipe != null) {
            String currentLabel = forgeRecipe.getCurrentLabel();
            if (currentLabel != null) {
                ItemStack stack = SkyBlockItemIconResolver.INSTANCE.getItemStack(itemId, currentLabel);
                if (stack != null) {
                    return stack;
                }
            }
        }
        return SkyBlockItemIconResolver.INSTANCE.getItemStack(itemId);
    }

    public static long computeForgeDuration(ForgeRecipe forgeRecipe, double timeMultiplier) {
        double scaledSeconds = (double) forgeRecipe.getLastTimestamp() * timeMultiplier;
        if (scaledSeconds > 3600.0) {
            return DurationKt.toDuration(MathKt.roundToLong(scaledSeconds / 60.0), DurationUnit.MINUTES);
        }
        return DurationKt.toDuration(MathKt.roundToLong(scaledSeconds), DurationUnit.SECONDS);
    }

    private static String resolveSlotTooltip(
        boolean isLocked,
        ForgeRecipe forgeRecipe,
        String itemId,
        double timeMultiplier
    ) {
        if (isLocked) {
            return "Locked";
        }
        if (forgeRecipe != null) {
            return forgeRecipe.getActiveLabel() + ", "
                + KotlinStdlib.durationToString(computeForgeDuration(forgeRecipe, timeMultiplier));
        }
        return itemId;
    }

    public static void renderSlotCell(
        String itemId,
        boolean isLocked,
        boolean isSameForAll,
        boolean isSelected,
        boolean anyPopupOpen,
        double timeMultiplier,
        Function0 onSelect,
        Function0 onDismiss,
        Function1 onPickItem,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(889754394);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(itemId) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(isLocked) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(isSameForAll) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(isSelected) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(anyPopupOpen) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(timeMultiplier) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(onSelect) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(onDismiss) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(onPickItem) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            ForgeRecipe forgeRecipe = ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(itemId);
            boolean canInteract = isSameForAll || !isLocked;

            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = (Boolean) hoveredState.getValue();

            long bgTargetColor;
            if (isSameForAll) {
                composer2.startReplaceGroup(355496901);
                composer2.endReplaceGroup();
                bgTargetColor = ComposeGraphics.colorTransparent();
            } else if (isLocked) {
                composer2.startReplaceGroup(355498637);
                bgTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
            } else if (!isSelected && !isHovered) {
                composer2.startReplaceGroup(355502797);
                bgTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(355500908);
                bgTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTargetColor, null, null, null, composer2, 0, 14
            );

            long borderTargetColor;
            if (isSameForAll) {
                composer2.startReplaceGroup(355506565);
                composer2.endReplaceGroup();
                borderTargetColor = ComposeGraphics.colorTransparent();
            } else if (isSelected) {
                composer2.startReplaceGroup(355507975);
                borderTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isHovered && canInteract) {
                composer2.startReplaceGroup(355510380);
                borderTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(355512001);
                borderTargetColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTargetColor, null, null, null, composer2, 0, 14
            );

            Modifier interactionMod = canInteract
                ? ComposeInteraction.clickable(
                    ComposeInteraction.pointerHoverIcon(Modifier.Companion, PointerIcon.Companion.getHand(), false, 2),
                    interactionSource, null, false, null, null, onSelect, 28
                )
                : ComposeInteraction.hoverable(Modifier.Companion, interactionSource, false, 2);

            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerBoxPolicy, Modifier.Companion);

            Modifier slotMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ComposeLayout.size(Modifier.Companion, ItemPickerDialogWidget.FACTOR),
                        NebulaUiPrimitives.getCORNER_SHAPE()
                    ),
                    ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                    null, 2
                ),
                ComposeUnits.dp(1.0F),
                ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                NebulaUiPrimitives.getCORNER_SHAPE()
            ).then(interactionMod);

            MeasurePolicy innerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerBoxPolicy, slotMod);

            if (isLocked) {
                composer2.startReplaceGroup(1614460092);
                Painter lockPainter = ComposeImageResources.rememberIconPainter("lock", composer2, 6);
                long lockTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    lockPainter, "Locked",
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                    lockTint, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else if (itemId != null) {
                composer2.startReplaceGroup(329183043);
                Modifier iconSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F));
                boolean itemDepsChanged = (index & 14) == 4 | composer2.changedInstance(forgeRecipe);
                Object cachedStackFn = composer2.rememberedValue();
                if (itemDepsChanged || cachedStackFn == Composer.Companion.getEmpty()) {
                    Function0 stackFn = () -> resolveItemStack(itemId, forgeRecipe);
                    composer2.updateRememberedValue(stackFn);
                    cachedStackFn = stackFn;
                }
                BoxKt.Box(
                    ComposeGuiBridge.invokeWithDefaultsAlt(
                        iconSizeMod, false, false, null, (Function0) cachedStackFn, 7, null
                    ),
                    composer2, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1614832309);
                Painter anvilPainter = ComposeImageResources.rememberIconPainter("anvil", composer2, 6);
                float anvilAlpha = !isHovered && !isSelected ? 0.35F : 0.7F;
                long anvilTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), anvilAlpha);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    anvilPainter, "Pick an item",
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                    anvilTint, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            String tooltipText = resolveSlotTooltip(isLocked, forgeRecipe, itemId, timeMultiplier);
            if (tooltipText != null && isHovered && !anyPopupOpen) {
                composer2.startReplaceGroup(-1782810540);
                renderHoverTooltip(tooltipText, composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(567467330);
                composer2.endReplaceGroup();
            }

            int dropdownFlags = 14 & index >> 9
                | 112 & index << 3
                | 896 & index >> 9
                | 7168 & index >> 12
                | 57344 & index >> 12;
            ForgeRecipePickerUi.renderRecipeDropdown(
                isSelected, itemId, timeMultiplier, onDismiss, onPickItem, composer2, dropdownFlags
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSlotCell(
                    itemId, isLocked, isSameForAll, isSelected, anyPopupOpen,
                    timeMultiplier, onSelect, onDismiss, onPickItem,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderHoverTooltip(String text, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(331290730);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(text) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Popup_skikoKt.Popup(
                TooltipPopupPositionProvider.INSTANCE,
                null,
                null,
                (Function2) ComposableLambdaKt.rememberComposableLambda(
                    233416460,
                    true,
                    (Function2) (composer, number) -> renderTooltipBox(
                        text, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                3078,
                6
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderHoverTooltip(text, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit renderTooltipBox(String text, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long textColor = ThemeColors.INSTANCE.onBackground(composer, 6);
            Modifier tooltipMod = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(Modifier.Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))),
                        ThemeColors.INSTANCE.surface(composer, 6),
                        null, 2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                ),
                ComposeUnits.dp(8.0F),
                ComposeUnits.dp(4.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                text, tooltipMod, textColor, null, TextUnitKt.getSp(11), null, null, null,
                0L, null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 24576, 0, 131048
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class TooltipPopupPositionProvider extends PopupPositionProviderAdapter {

        public static final TooltipPopupPositionProvider INSTANCE = new TooltipPopupPositionProvider();

        @Override
        public long calculatePosition_llwVHH4(
            IntRect anchorBounds,
            long windowSize,
            LayoutDirection layoutDirection,
            long popupContentSize
        ) {
            int centerX = ComposeTextUnitReflectBridge.IntOffset_getX_impl(
                ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(anchorBounds)
            );
            int targetX = centerX - (int) (popupContentSize >> 32) / 2;
            int maxX = RangesKt.coerceAtLeast((int) (windowSize >> 32) - (int) (popupContentSize >> 32), 0);
            int clampedX = RangesKt.coerceIn(targetX, 0, maxX);
            int targetY = anchorBounds.getBottom() + 4;
            return ComposeUnits.intOffset((long) clampedX << 32 | (long) targetY & 0xFFFFFFFFL);
        }
    }
}
