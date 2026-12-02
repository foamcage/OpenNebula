package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ConfigShareDialog {

    public static final long timestamp = ColorKt.Color(4294286859L);

    public static final RoundedCornerShape roundedCornerShape;

    public static final RoundedCornerShape secondaryRoundedCornerShape;

    public static final long getTimestamp() {
        return timestamp;
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable]]")
    public static final void renderPanel(String str2, String str3, List list, Map map, String str4, String str5, boolean flag, String str6, Function0 action, Function0 action2, boolean flag2, Function2 block, boolean flag3, String str7, String str8, String str9, String str10, String str11, Function1 callback, Function3 content, Function2 block2, Function5 function5, Composer composer2, int idx, int offset, int changed, int defaultFlags) {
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
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= (defaultFlags & 8) == 0 && ((idx & 4096) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 2048 : 1024;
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
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 306783379) != 306783378 || (index3 & 19) != 18, index & 1)) {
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
            boolean matched = false;
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            boolean matched2 = false;
            Object item4;
            if (obj == Composer.Companion.getEmpty()) {
                Animatable animatable = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable);
                item4 = animatable;
            } else {
                item4 = obj;
            }
            Animatable animatable2 = (Animatable) item4;
            item4 = Unit.INSTANCE;
            matched = composer2.changedInstance(animatable2);
            sizeDp = 0;
            obj = composer2.rememberedValue();
            matched2 = false;
            Object item5;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item5 = obj;
            } else {
                Unit unit = (Unit) item4;
                Function2 asyncTask = new ConfigShareDialog.AsyncTask(animatable2, null);
                item4 = unit;
                composer2.updateRememberedValue(asyncTask);
                item5 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item4, (Function2) item5, composer2, 6);
            sizeDp = 0;
            item4 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState state2 = (MutableState) item4;
            boolean matched3 = ((index & 896) == 256 || (index & 512) != 0 && composer2.changed(list)) | (index2 & 896) == 256;
            matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                final boolean captured1 = flag3;
                androidx.compose.runtime.State state3 = SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> ConfigShareDialog.resolveItems(captured1, list, state2)));
                composer2.updateRememberedValue(state3);
                item4 = state3;
            }
            androidx.compose.runtime.State state4 = (androidx.compose.runtime.State) item4;
            item4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            if (!flag2) {
                composer2.startReplaceGroup(291372336);
                composer2.endReplaceGroup();
                item5 = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(291076596);
                item5 = Modifier.Companion;
                matched2 = composer2.changedInstance(animatable2);
                Object remembered = ComposeStateUtils.remember(composer2, matched2, () -> (Function1) (graphicsLayerScope -> ConfigShareDialog.resolveAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
                item5 = ComposeGraphics.backgroundDefault(GraphicsLayerModifierKt.graphicsLayer((Modifier) item5, (Function1) remembered), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.4F), null, 2);
                matched2 = false;
                remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
                Modifier modifier5 = ComposeInteraction.clickable((Modifier) item5, (MutableInteractionSource) remembered, null, false, null, null, action2, 28);
                composer2.endReplaceGroup();
                item5 = modifier5;
            }
            item4 = ((Modifier) item4).then((Modifier) item5);
            sizeDp = 24;
            Modifier modifier6 = ComposeLayout.paddingAll(((androidx.compose.ui.Modifier)(item4)), ComposeUnits.dp((float) sizeDp));
            obj = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) obj, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
            item4 = Modifier.Companion;
            short mask = 560;
            byte sizeDp3 = 0;
            item4 = ComposeLayout.width(((androidx.compose.ui.Modifier)(item4)), ComposeUnits.dp((float) mask));
            mask = 660;
            sizeDp3 = 0;
            item4 = ComposeLayout.heightIn(((androidx.compose.ui.Modifier)(item4)), 0.0F, ComposeUnits.dp((float) mask), 1);
            sizeDp3 = ((composer2.changedInstance(animatable2) | (index2 & 14) == 4) ? (byte) 1 : (byte) 0);
            byte sizeDp4 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp5 = 0;
            if (((sizeDp3) == 0) && cachedValue2 != Composer.Companion.getEmpty()) {
                item5 = cachedValue2;
            } else {
                Modifier modifier8 = ((androidx.compose.ui.Modifier)(item4));
                final boolean captured2 = flag2;
                Function1 callback3 = graphicsLayerScope -> ConfigShareDialog.resolveAnimatable(animatable2, captured2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item4 = modifier8;
                composer2.updateRememberedValue(callback3);
                item5 = callback3;
            }
            item4 = GraphicsLayerModifierKt.graphicsLayer(((androidx.compose.ui.Modifier)(item4)), (Function1) item5);
            item5 = roundedCornerShape;
            sizeDp3 = 23;
            sizeDp4 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 14;
            float dpSize2 = ComposeUnits.dp((float) sizeDp4);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp6 = 0;
            byte sizeDp7 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp6);
            sizeDp7 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp7);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            item4 = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) item4, (Shape) item5, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color, dpSize2, val3, 0.387F, 0, 32, null)), roundedCornerShape), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp8 = 1;
            item4 = ComposeGraphics.border(((androidx.compose.ui.Modifier)(item4)), ComposeUnits.dp((float) sizeDp8), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            if (flag2) {
                composer2.startReplaceGroup(-1593968293);
                item5 = Modifier.Companion;
                Object remembered2 = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
                remembered2 = (MutableInteractionSource) remembered2;
                Object item6 = null;
                boolean matched4 = false;
                Object item7 = null;
                Object item8 = null;
                Object cachedValue3 = composer2.rememberedValue();
                Object item9;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    Object item10 = null;
                    Object item11 = null;
                    boolean matched5 = false;
                    Object item12 = null;
                    MutableInteractionSource mutableInteractionSource3 = (MutableInteractionSource) remembered2;
                    Modifier modifier11 = (Modifier) item5;
                    Modifier modifier12 = ((androidx.compose.ui.Modifier)(item4));
                    Function0 action3 = ConfigShareDialog::resolveShareDialog;
                    item4 = modifier12;
                    item5 = modifier11;
                    remembered2 = mutableInteractionSource3;
                    item6 = item12;
                    matched4 = matched5;
                    item7 = item11;
                    item8 = item10;
                    composer2.updateRememberedValue(action3);
                    item9 = action3;
                } else {
                    item9 = cachedValue3;
                }
                Modifier modifier13 = ComposeInteraction.clickable((Modifier) item5, (MutableInteractionSource) remembered2, (Indication) item6, matched4, (String) item7, (Role) item8, (Function0) item9, 28);
                composer2.endReplaceGroup();
                item5 = modifier13;
            } else {
                composer2.startReplaceGroup(-1593964880);
                composer2.endReplaceGroup();
                item5 = Modifier.Companion;
            }
            Modifier modifier14 = ((Modifier) item4).then((Modifier) item5);
            sizeDp5 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier14);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            renderPanelAlt(str7, str2, str3, action2, composer2, 14 & index2 >> 9 | 112 & index << 3 | 896 & index << 3 | 7168 & index >> 18);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            if (block2 == null && flag3 && !list.isEmpty()) {
                composer2.startReplaceGroup(782900841);
                item4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp9 = 20;
                float dpSize5 = ComposeUnits.dp((float) sizeDp9);
                sizeDp9 = 12;
                Modifier modifier16 = ComposeLayout.paddingHV(((androidx.compose.ui.Modifier)(item4)), dpSize5, ComposeUnits.dp((float) sizeDp9));
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp10 = 12;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp10));
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
                short mask2 = 438;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier16);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                String text = resolveText(state2);
                Modifier modifier18 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                String text2 = text;
                boolean matched6 = false;
                byte sizeDp11 = 0;
                Object cachedValue4 = composer2.rememberedValue();
                if (cachedValue4 == Composer.Companion.getEmpty()) {
                    item5 = ((kotlin.jvm.functions.Function1) str -> ConfigShareDialog.resolveUiState(state2, (java.lang.String) str));
                    text2 = text;
                    Function1 callback4 = (Function1) item5;
                    composer2.updateRememberedValue(callback4);
                    item5 = callback4;
                } else {
                    item5 = cachedValue4;
                }
                NebulaUiPrimitives.renderSection(text2, (Function1) item5, modifier18, "Search...", "search", false, false, null, 0, null, null, null, null, null, composer2, 27696, 0, 16352);
                Iterable iterable = resolveItems(state4);
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    SharingEntry sharingEntry = (SharingEntry) item;
                    if (sharingEntry.isEnabled()) {
                        list2.add(item);
                    }
                }
                List list3 = (List) list2;
                Iterable iterable2 = list3;
                matched6 = false;
                byte sizeDp12;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    sizeDp12 = 0;
                } else {
                    sizeDp11 = 0;
                    for (Object item2 : iterable2) {
                        SharingEntry sharingEntry2 = (SharingEntry) item2;
                        if (Objects.equals(map.get(sharingEntry2.getKey()), true)) {
                            sizeDp11 += 1;
                            if (sizeDp11 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    sizeDp12 = sizeDp11;
                }
                byte sizeDp13 = sizeDp12;
                boolean matched7 = !list3.isEmpty() && sizeDp13 == list3.size();
                boolean matched8 = (1 <= sizeDp13) && (sizeDp13 < list3.size());
                boolean matched9 = !list3.isEmpty();
                matched6 = ((index & 7168 ^ 3072) > 2048 && composer2.changedInstance(map) || (index & 3072) == 2048) | composer2.changed(state4);
                cachedValue4 = composer2.rememberedValue();
                Object item13;
                if (!matched6 && cachedValue4 != Composer.Companion.getEmpty()) {
                    item13 = cachedValue4;
                } else {
                    boolean matched10 = matched9;
                    boolean matched11 = matched8;
                    boolean matched12 = matched7;
                    final java.util.Map captured3 = map;
                    Function0 action4 = () -> ConfigShareDialog.resolveEntries(captured3, state4);
                    matched7 = matched12;
                    matched8 = matched11;
                    matched9 = matched10;
                    composer2.updateRememberedValue(action4);
                    item13 = action4;
                }
                renderPanelExtra(matched7, matched8, matched9, (Function0) item13, composer2, 0);
                composer2.endNode();
                NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784095364);
                composer2.endReplaceGroup();
            }
            if (str9 != null) {
                composer2.startReplaceGroup(784132564);
                Companion Companion = Modifier.Companion;
                byte sizeDp14 = 20;
                byte sizeDp15 = 0;
                float dpSize6 = ComposeUnits.dp((float) sizeDp14);
                sizeDp15 = 20;
                byte sizeDp16 = 0;
                float dpSize7 = ComposeUnits.dp((float) sizeDp15);
                sizeDp16 = 16;
                float dpSize8 = ComposeUnits.dp((float) sizeDp16);
                renderPanel(str9, ComposeLayout.paddingLTRB(Companion, dpSize6, dpSize8, dpSize7, 0.0F, 8), composer2, 14 & index2 >> 15, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784240196);
                composer2.endReplaceGroup();
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Modifier modifier19 = ComposeLayout.fillMaxWidth(columnScope2.weight(Modifier.Companion, 1.0F, false), 0.0F, 1);
            byte sizeDp17 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched13 = false;
            MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched13);
            int index4 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier19);
            int index5 = 6 | 112 & sizeDp17 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            int index6 = 0;
            item4 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp18 = 20;
            byte sizeDp19 = 0;
            Modifier modifier21 = ComposeLayout.paddingAll(((androidx.compose.ui.Modifier)(item4)), ComposeUnits.dp((float) sizeDp18));
            sizeDp19 = 16;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp19));
            byte sizeDp20 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp20 >> 3 | 112 & sizeDp20 >> 3);
            int index7 = 112 & sizeDp20 << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier21);
            Composer composer8 = composer2;
            if (block != null) {
                composer2.startReplaceGroup(1218225853);
                final kotlin.jvm.functions.Function2 captured4 = block;
                renderPanelSecondary("Options", null, ComposableLambdaKt.rememberComposableLambda(-1059910281, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ConfigShareDialog.renderContent(captured4, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 390, 2);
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
                    Modifier Companion2 = Modifier.Companion;
                    short mask3 = 240;
                    NebulaUiPrimitives.renderSectionAlt(str10, str6, str11, ComposeLayout.height(Companion2, ComposeUnits.dp((float) mask3)), null, composer2, 3072 | 14 & index2 >> 18 | 112 & index >> 18 | 896 & index2 >> 15, 16);
                    composer2.endReplaceGroup();
                } else if (resolveItems(state4).isEmpty()) {
                    composer2.startReplaceGroup(1009150616);
                    String text3 = "Nothing matches \"" + StringsKt.trim(resolveText(state2)).toString() + "\".";
                    Modifier Companion3 = Modifier.Companion;
                    short mask4 = 240;
                    NebulaUiPrimitives.renderSectionAlt("search", "No matches", text3, ComposeLayout.height(Companion3, ComposeUnits.dp((float) mask4)), null, composer2, 3126, 16);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1219295539);
                    Iterable iterable3 = resolveItems(state4);
                    Map map2 = new LinkedHashMap();
                    for (Object item3 : iterable3) {
                        SharingEntry sharingEntry3 = (SharingEntry) item3;
                        String text4 = callback != null ? (String) callback.invoke(sharingEntry3) : null;
                        Object item14 = map2.get(text4);
                        if (item14 == null) {
                            List list4 = new ArrayList();
                            map2.put(text4, list4);
                            item4 = list4;
                        } else {
                            item4 = item14;
                        }
                        List list5 = (List) item4;
                        list5.add(item3);
                    }
                    for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                        String key = (String) entry.getKey();
                        List value = (List) entry.getValue();
                        composer8.startMovableGroup(1009169273, key);
                        final java.util.Map captured5 = map;
                        final kotlin.jvm.functions.Function1 captured6 = callback;
                        final java.util.Map captured7 = map;
                        final kotlin.jvm.functions.Function5 captured8 = function5;
                        renderPanelSecondary(key, ComposableLambdaKt.rememberComposableLambda(-2040347949, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ConfigShareDialog.renderContent(value, captured5, state4, captured6, key, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer8, 54), ComposableLambdaKt.rememberComposableLambda(-106666907, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ConfigShareDialog.renderContent(value, captured7, captured8, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer8, 54), composer8, 432, 0);
                        composer8.endMovableGroup();
                    }
                    composer8.endReplaceGroup();
                }
                composer8.endReplaceGroup();
            }
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index5, 30);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            item4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp21 = 20;
            matched13 = false;
            float dpSize9 = ComposeUnits.dp((float) sizeDp21);
            byte sizeDp22 = 14;
            matched13 = false;
            modifier19 = ComposeLayout.paddingHV(((androidx.compose.ui.Modifier)(item4)), dpSize9, ComposeUnits.dp((float) sizeDp22));
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp23 = 8;
            HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp23));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = horizontalOrVertical2;
            short mask5 = 438;
            MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask5 >> 3 | 112 & mask5 >> 3);
            int index8 = 112 & mask5 << 3;
            index4 = 896 & index8 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, modifier19);
            index5 = 14 & index4 >> 6;
            index6 = 6 | 112 & mask5 >> 6;
            RowScope rowScope3 = RowScopeInstance.INSTANCE;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(16);
            index7 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier24 = ComposeLayout.rowWeight(rowScope3, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str4, modifier24, color2, null, sp, null, null, null, 0L, null, null, sp2, index7, false, 1, 0, null, body_style, composer2, 24576 | 14 & index >> 12, 25008, 108520);
            if (content == null) {
                composer2.startReplaceGroup(-712119853);
                composer2.endReplaceGroup();
                item4 = null;
            } else {
                composer2.startReplaceGroup(-1962634258);
                content.invoke(rowScope3, composer2, 14 & index6 | 112 & index2 >> 24);
                composer2.endReplaceGroup();
            }
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            NebulaUiPrimitives.renderSection("Cancel", action2, null, null, Ghost, false, composer2, 24582 | 112 & index >> 24, 44);
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            String text5 = str5;
            boolean matched14 = (index & 234881024) == 67108864 | (index & 1879048192) == 536870912;
            Object rememberedSave = composer2.rememberedValue();
            if (!matched14 && rememberedSave != Composer.Companion.getEmpty()) {
                item5 = rememberedSave;
            } else {
                item5 = ((kotlin.jvm.functions.Function0) () -> ConfigShareDialog.resolveCallback(action, action2));
                text5 = str5;
                Function0 action5 = (Function0) item5;
                composer2.updateRememberedValue(action5);
                item5 = action5;
            }
            NebulaUiPrimitives.renderSection(text5, (Function0) item5, null, str8, Primary, flag, composer2, 24576 | 14 & index >> 15 | 7168 & index2 >> 3 | 458752 & index >> 3, 4);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.util.Map captured9 = map;
            final java.lang.String captured10 = str6;
            final boolean captured11 = flag2;
            final kotlin.jvm.functions.Function2 captured12 = block;
            final boolean captured13 = flag3;
            final java.lang.String captured14 = str7;
            final java.lang.String captured15 = str8;
            final java.lang.String captured16 = str9;
            final java.lang.String captured17 = str10;
            final java.lang.String captured18 = str11;
            final kotlin.jvm.functions.Function1 captured19 = callback;
            final kotlin.jvm.functions.Function3 captured20 = content;
            final kotlin.jvm.functions.Function2 captured21 = block2;
            final kotlin.jvm.functions.Function5 captured22 = function5;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanel(str2, str3, list, captured9, str4, str5, flag, captured10, action, action2, captured11, captured12, captured13, captured14, captured15, captured16, captured17, captured18, captured19, captured20, captured21, captured22, idx, offset, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(String str, String str2, boolean flag, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1944066907);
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
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            SettingRowContainer.renderSection(str, str2, null, null, ComposableLambdaKt.rememberComposableLambda(-1832948871, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderContentAlt(flag, callback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 14 & index | 112 & index, 12);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanel(str, str2, flag, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void processEntries(Map map, List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (sharingEntry.isEnabled()) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        if (!list3.isEmpty()) {
            iterable = list3;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = true;
            } else {
                Iterator it = iterable.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    SharingEntry sharingEntry2 = (SharingEntry) obj;
                    if (!Objects.equals(map.get(sharingEntry2.getKey()), true)) {
                        matched = false;
                        break;
                    }
                }
            }
            if (matched) {
                iterable = list;
                for (Object item2 : iterable) {
                    SharingEntry sharingEntry3 = (SharingEntry) item2;
                    map.put(sharingEntry3.getKey(), false);
                }
                return;
            }
        }
        iterable = list3;
        for (Object item3 : iterable) {
            SharingEntry sharingEntry4 = (SharingEntry) item3;
            map.put(sharingEntry4.getKey(), true);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelAlt(String str, String str2, String str3, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1911132385);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F), null, 2);
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 12;
            byte sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 14;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 14;
            short mask = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp4);
            Modifier modifier2 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier, dpSize, dpSize3, dpSize2, dpSize4);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (str != null) {
                composer2.startReplaceGroup(-614379724);
                Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                Modifier Companion = Modifier.Companion;
                byte sizeDp5 = 18;
                Modifier modifier4 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp5));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-614167033);
                composer2.endReplaceGroup();
            }
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp6 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(18);
            long sp2 = TextUnitKt.getSp(22);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, title_style, composer2, 24576 | 14 & index >> 3, 48, 129002);
            title_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(12);
            sp2 = TextUnitKt.getSp(16);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str3, null, color2, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 2, 0, null, title_style, composer2, 24576 | 14 & index >> 6, 25008, 108522);
            composer2.endNode();
            NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, 0.0F, 0.0F, composer2, 54 | 896 & index >> 3, 504);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanelAlt(str, str2, str3, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelExtra(boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1100880964);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag3) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean matched = false;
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
            matched = canHandleSnakeMessage(state) && flag3;
            long val;
            if (matched) {
                composer2.startReplaceGroup(1384662967);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1384663951);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (matched) {
                composer2.startReplaceGroup(1384666479);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(1384667409);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            item = ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR());
            boolean matched2 = (index & 896) == 256;
            byte sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ConfigShareDialog.resolveEnabled(flag3, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestamp(state2), null, 2), mutableInteractionSource2, null, flag3, null, null, action, 24), flag3 ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            byte sizeDp2 = 10;
            matched2 = false;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 16;
            matched2 = false;
            Modifier modifier2 = ComposeLayout.paddingLTRB((Modifier) item, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 10);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            cachedValue = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val3 = resolveTimestampSecondary((androidx.compose.runtime.State) obj);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Select all", null, val3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24582, 48, 129002);
            NebulaUiPrimitives.renderSection(flag, null, null, false, flag2, composer2, 48 | 14 & index | 57344 & index << 9, 12);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanelExtra(flag, flag2, flag3, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1339780645);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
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
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), secondaryRoundedCornerShape), ComposeGraphics.colorWithAlpha(timestamp, 0.08F), null, 2);
            byte sizeDp = 1;
            modifier2 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(timestamp, 0.25F), secondaryRoundedCornerShape);
            sizeDp = 12;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            Modifier modifier3 = ComposeLayout.paddingHV(modifier2, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
            long val = timestamp;
            modifier2 = Modifier.Companion;
            byte sizeDp3 = 15;
            Modifier modifier5 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val, composer2, 3504 | Painter.$stable, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            val = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured23 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanelItem(str, captured23, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable]]")
    private static final void renderPanelSecondary(String str, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1963401507);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                content = null;
            }
            byte sizeDp = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            if (str != null) {
                composer2.startReplaceGroup(1000807297);
                Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp3 = 18;
                modifier2 = ComposeLayout.heightIn(modifier2, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
                sizeDp3 = 4;
                float dpSize = ComposeUnits.dp((float) sizeDp3);
                sizeDp3 = 16;
                Modifier modifier3 = ComposeLayout.paddingLTRB(modifier2, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp3), 0.0F, 10);
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp4 = 10;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
                short mask = 438;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                int index2 = 6 | 112 & mask >> 6;
                RowScope rowScope = RowScopeInstance.INSTANCE;
                NebulaUiPrimitives.renderSection(str, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 14 & index, 0);
                if (content == null) {
                    composer2.startReplaceGroup(709388803);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(299978174);
                    content.invoke(rowScope, composer2, 14 & index2 | 112 & index);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1001230447);
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSectionExtra(null, content2, composer2, 112 & index >> 3, 1);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final kotlin.jvm.functions.Function3 captured24 = content;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanelSecondary(str, captured24, content2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderPanelEntry(SharingEntry sharingEntry, boolean flag, Function0 action, Function5 function5, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(3951345);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(sharingEntry) : composer2.changedInstance(sharingEntry)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(function5) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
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
            if (sharingEntry.isEnabled() && canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(-497710556);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-497709572);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12);
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), resolveTimestampAlt(state2), null, 2), mutableInteractionSource2, null, sharingEntry.isEnabled(), null, null, action, 24), sharingEntry.isEnabled() ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            byte sizeDp = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            byte sizeDp2 = 11;
            Modifier modifier = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp2));
            obj = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, (androidx.compose.ui.Alignment.Vertical) obj, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            function5.invoke(rowScope, sharingEntry, flag, composer2, 14 & index2 | 112 & index << 3 | 896 & index << 3 | 7168 & index);
            NebulaUiPrimitives.renderSection(flag, null, null, sharingEntry.isEnabled(), false, composer2, 48 | 14 & index >> 3, 20);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigShareDialog.renderPanelEntry(sharingEntry, flag, action, function5, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final byte[] saveData(byte[] byteVals) {
      try {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(byteVals.length / 2);
        Closeable gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream);
        Throwable ex = null;
        try {
            GZIPOutputStream gzipOutputStream2 = (GZIPOutputStream) gzipOutputStream;
            gzipOutputStream2.write(byteVals);
        } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
        } finally {
            CloseableKt.closeFinally(gzipOutputStream, ex);
        }
        return byteArrayOutputStream.toByteArray();
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final byte[] resolveFailedRequirement(byte[] byteVals, int idx) {
      try {
        if (idx < 0) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
        } else {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(Math.min(byteVals.length, 8192));
            Closeable gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(byteVals));
            Throwable ex = null;
            try {
                GZIPInputStream gzipInputStream2 = (GZIPInputStream) gzipInputStream;
                byte[] byteVals2 = new byte[8192];
                while (true) {
                    int index = gzipInputStream2.read(byteVals2);
                    if (index == -1) {
                        return byteArrayOutputStream.toByteArray();
                    }
                    if (index > idx - byteArrayOutputStream.size()) {
                        String text = "Decompressed data exceeds the size limit.";
                        throw new IllegalArgumentException(text.toString());
                    }
                    byteArrayOutputStream.write(byteVals2, 0, index);
                }
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                CloseableKt.closeFinally(gzipInputStream, ex);
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static byte[] applyWithDefaults(byte[] byteVals, int idx, int index, Object obj) {
        if ((index & 2) != 0) {
            idx = Integer.MAX_VALUE;
        }
        return resolveFailedRequirement(byteVals, idx);
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void updateUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final List resolveItems(androidx.compose.runtime.State state) {
        return (List) state.getValue();
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final List resolveItems(boolean flag, List list, MutableState state) {
        String str = StringsKt.trim(resolveText(state)).toString();
        List list2;
        if (flag && str.length() != 0) {
            Iterable iterable = list;
            Collection list3 = new ArrayList();
            for (Object item : iterable) {
                SharingEntry sharingEntry = (SharingEntry) item;
                if (StringsKt.contains(sharingEntry.getKey(), str, true)) {
                    list3.add(item);
                }
            }
            list2 = (List) list3;
        } else {
            list2 = list;
        }
        return list2;
    }

    public static final Unit resolveAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAnimatable(Animatable animatable, boolean flag, GraphicsLayerScope graphicsLayerScope) {
        float amount = 0.97F + 0.03F * KotlinReflectBridge.unboxFloat(animatable.getValue());
        graphicsLayerScope.setScaleX(amount);
        graphicsLayerScope.setScaleY(amount);
        if (!flag) {
            graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveShareDialog() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        updateUiState(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntries(Map map, androidx.compose.runtime.State state) {
        processEntries(map, resolveItems(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(Function2 block, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            block.invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntries(Map map, androidx.compose.runtime.State state, Function1 callback, String str, boolean flag) {
        Iterable iterable = resolveItems(state);
        Collection list = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (Objects.equals(callback != null ? (String) callback.invoke(sharingEntry) : null, str)) {
                list.add(item);
            }
        }
        processEntries(map, (List) list);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, Map map, androidx.compose.runtime.State state, Function1 callback, String str, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            boolean flag = false;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                SharingEntry sharingEntry = (SharingEntry) item;
                if (sharingEntry.isEnabled()) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            Iterable iterable2 = list3;
            boolean matched = false;
            int index;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                index = 0;
            } else {
                int index2 = 0;
                for (Object item2 : iterable2) {
                    SharingEntry sharingEntry2 = (SharingEntry) item2;
                    if (Objects.equals(map.get(sharingEntry2.getKey()), true)) {
                        if (++index2 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index = index2;
            }
            int index3 = index;
            String text = index3 + " / " + list.size();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
            flag = !list3.isEmpty() && index3 == list3.size();
            matched = ((1 <= index3) && (index3 < list3.size()));
            boolean matched2 = !list3.isEmpty();
            boolean matched3 = flag;
            boolean matched4 = composer.changedInstance(map) | composer.changed(state) | composer.changed(callback) | composer.changed(str);
            Object obj = composer.rememberedValue();
            Object item3;
            if (!matched4 && obj != Composer.Companion.getEmpty()) {
                item3 = obj;
            } else {
                Function1 callback2 = boolVal -> ConfigShareDialog.resolveEntries(map, state, callback, str, ((java.lang.Boolean) boolVal).booleanValue());
                matched3 = flag;
                composer.updateRememberedValue(callback2);
                item3 = callback2;
            }
            NebulaUiPrimitives.renderSection(matched3, (Function1) item3, null, matched2, matched, composer, 0, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit registerEntries(Map map, SharingEntry sharingEntry) {
        map.put(sharingEntry.getKey(), !Objects.equals(map.get(sharingEntry.getKey()), true));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, Map map, Function5 function5, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                SharingEntry sharingEntry = (SharingEntry) item;
                composer.startMovableGroup(-156687044, sharingEntry.getKey());
                if (index2 > 0) {
                    composer.startReplaceGroup(-156685072);
                    byte sizeDp = 16;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 16;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-562222845);
                    composer.endReplaceGroup();
                }
                SharingEntry sharingEntry2 = sharingEntry;
                boolean matched = Objects.equals(map.get(sharingEntry.getKey()), true);
                boolean matched2 = composer.changedInstance(map) | composer.changedInstance(sharingEntry);
                Object obj = composer.rememberedValue();
                Object item2;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    boolean matched3 = matched;
                    Function0 action = () -> ConfigShareDialog.registerEntries(map, sharingEntry);
                    sharingEntry2 = sharingEntry;
                    matched = matched3;
                    composer.updateRememberedValue(action);
                    item2 = action;
                }
                renderPanelEntry(sharingEntry2, matched, (Function0) item2, function5, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveCallback(Function0 action, Function0 action2) {
        action.invoke();
        action2.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(String str, String str2, List list, Map map, String str3, String str4, boolean flag, String str5, Function0 action, Function0 action2, boolean flag2, Function2 block, boolean flag3, String str6, String str7, String str8, String str9, String str10, Function1 callback, Function3 content, Function2 block2, Function5 function5, int idx, int index, int offset, int step, Composer composer, int changed) {
        renderPanel(str, str2, list, map, str3, str4, flag, str5, action, action2, flag2, block, flag3, str6, str7, str8, str9, str10, callback, content, block2, function5, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index), RecomposeScopeImplKt.updateChangedFlags(offset), step);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(boolean flag, Function1 callback, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaUiPrimitives.renderSection(flag, callback, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(String str, String str2, boolean flag, Function1 callback, int idx, Composer composer, int changed) {
        renderPanel(str, str2, flag, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, String str2, String str3, Function0 action, int idx, Composer composer, int changed) {
        renderPanelAlt(str, str2, str3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(boolean flag, boolean flag2, boolean flag3, Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(flag, flag2, flag3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelItem(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(String str, Function3 content, Function3 content2, int idx, int index, Composer composer, int changed) {
        renderPanelSecondary(str, content, content2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(SharingEntry sharingEntry, boolean flag, Function0 action, Function5 function5, int idx, Composer composer, int changed) {
        renderPanelEntry(sharingEntry, flag, action, function5, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static {
        byte byteVal = 8;
        roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 8;
        secondaryRoundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public AsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(180, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ConfigShareDialog.AsyncTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ConfigShareDialog.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

   public final static class RowContentHolder {
      public static final ConfigShareDialog.RowContentHolder INSTANCE = new ConfigShareDialog.RowContentHolder();
      public static Function5 composableContent = ComposableLambdaKt.composableLambdaInstance(1336246361, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> ConfigShareDialog.RowContentHolder.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function5 getComposableContent() {
         return composableContent;
      }

      @Composable
      public static final Unit renderContent(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
         if (!composer.shouldExecute((idx & 1025) != 1024, idx & 1)) {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
