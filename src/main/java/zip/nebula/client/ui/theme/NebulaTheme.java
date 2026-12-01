package zip.nebula.client.ui.theme;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.material3.ColorScheme;
import androidx.compose.material3.ContentColorKt;
import androidx.compose.material3.MaterialThemeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class NebulaTheme {

    public static final NebulaExtendedColors DEFAULT_DARK_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorWhite(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), new NebulaShaderColors(new ShaderColor(0.647F, 0.565F, 1.0F), new ShaderColor(0.173F, 0.165F, 0.322F)), ColorKt.Color(4279900698L), ColorKt.Color(864585864), ComposeGraphics.colorWhite(), ColorKt.Color(4289374890L), ColorKt.Color(4287137928L), null);

    public static final NebulaExtendedColors DEFAULT_LIGHT_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorBlack(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), new NebulaShaderColors(new ShaderColor(0.85098F, 0.8F, 1.0F), new ShaderColor(0.952941F, 0.941176F, 1.0F)), ColorKt.Color(4294111986L), ColorKt.Color(855638016), ColorKt.Color(4280427042L), ColorKt.Color(4283782485L), ColorKt.Color(4286019447L), null);

    public static final NebulaExtendedColors HALLOWEEN_DARK_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorWhite(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), new NebulaShaderColors(new ShaderColor(1.0F, 0.478431F, 0.101961F), new ShaderColor(0.227451F, 0.090196F, 0.062745F)), ColorKt.Color(4280358675L), ColorKt.Color(865828981), ColorKt.Color(4294965488L), ColorKt.Color(4293714134L), ColorKt.Color(4289303945L), null);

    public static final NebulaExtendedColors HALLOWEEN_LIGHT_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorBlack(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), new NebulaShaderColors(new ShaderColor(1.0F, 0.760784F, 0.478431F), new ShaderColor(1.0F, 0.952941F, 0.839216F)), ColorKt.Color(4294964192L), ColorKt.Color(864580714), ColorKt.Color(4281019179L), ColorKt.Color(4284831053L), ColorKt.Color(4287132778L), null);

    public static final NebulaExtendedColors CHRISTMAS_DARK_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorWhite(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.1F), new NebulaShaderColors(new ShaderColor(0.780392F, 0.227451F, 0.227451F), new ShaderColor(0.070588F, 0.239216F, 0.164706F)), ColorKt.Color(4279509274L), ColorKt.Color(863010936), ColorKt.Color(4294242792L), ColorKt.Color(4292074965L), ColorKt.Color(4287603094L), null);

    public static final NebulaExtendedColors CHRISTMAS_LIGHT_EXTENDED = new NebulaExtendedColors(ComposeGraphics.colorBlack(), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.1F), new NebulaShaderColors(new ShaderColor(0.94902F, 0.721569F, 0.709804F), new ShaderColor(0.862745F, 0.933333F, 0.87451F)), ColorKt.Color(4294966776L), ColorKt.Color(863076472), ColorKt.Color(4280034592L), ColorKt.Color(4283588952L), ColorKt.Color(4285628536L), null);

    public static final ProvidableCompositionLocal LOCAL_EXTENDED_COLORS = CompositionLocalKt.staticCompositionLocalOf(((kotlin.jvm.functions.Function0) NebulaTheme::getDEFAULT_DARK_EXTENDED));

    public static final ColorScheme DEFAULT_DARK_SCHEME;

    public static final ColorScheme DEFAULT_LIGHT_SCHEME;

    public static final ColorScheme HALLOWEEN_DARK_SCHEME;

    public static final ColorScheme HALLOWEEN_LIGHT_SCHEME;

    public static final ColorScheme CHRISTMAS_DARK_SCHEME;

    public static final ColorScheme CHRISTMAS_LIGHT_SCHEME;

    public static final ProvidableCompositionLocal getLOCAL_EXTENDED_COLORS() {
        return LOCAL_EXTENDED_COLORS;
    }

    public static final NebulaShaderColors getCurrentShaderColors() {
        return resolveExtendedColors(UiThemePreferences.INSTANCE.getDefaultItemEnum(), UiThemePreferences.INSTANCE.getDarkEnum() == UiThemeMode.Dark).getShader();
    }

    public static final Unit renderMaterialTheme(ColorScheme colorScheme, Function2 block, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MaterialThemeKt.MaterialTheme(colorScheme, null, null, block, composer, 0, 6);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final ColorScheme buildCustomColorScheme(ThemePalette themePalette, boolean flag) {
        ColorScheme colorScheme;
        if (flag) {
            long val = ThemePaletteFactory.toComposeColor(themePalette.getBackground());
            long val2 = ThemePaletteFactory.toComposeColor(themePalette.getSurface());
            long val3 = ThemePaletteFactory.toComposeColor(themePalette.getSurfaceVariant());
            long val4 = ThemePaletteFactory.toComposeColor(themePalette.getOnBackground());
            long val5 = ThemePaletteFactory.toComposeColor(themePalette.getOnSurface());
            long val6 = ThemePaletteFactory.toComposeColor(themePalette.getOnSurfaceVariant());
            long val7 = ThemePaletteFactory.toComposeColor(themePalette.getPrimary());
            long val8 = ThemePaletteFactory.toComposeColor(themePalette.getOnPrimary());
            long val9 = ThemePaletteFactory.toComposeColor(themePalette.getSecondary());
            long val10 = ThemePaletteFactory.toComposeColor(themePalette.getOnSecondary());
            long val11 = ThemePaletteFactory.toComposeColor(themePalette.getTertiary());
            long val12 = ThemePaletteFactory.toComposeColor(themePalette.getOutline());
            long val13 = ThemePaletteFactory.toComposeColor(themePalette.getOutlineVariant());
            long val14 = ThemePaletteFactory.toComposeColor(themePalette.getError());
            long val15 = ThemePaletteFactory.toComposeColor(themePalette.getOnError());
            long val16 = ThemePaletteFactory.toComposeColor(themePalette.getScrim());
            colorScheme = ComposeUiReflectBridge.ColorSchemeKt_darkColorScheme__VG5OTI$default(val7, val8, 0L, 0L, 0L, val9, val10, 0L, 0L, val11, 0L, 0L, 0L, val, val4, val2, val5, val3, val6, 0L, 0L, 0L, val14, val15, 0L, 0L, val12, val13, val16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        } else {
            long val17 = ThemePaletteFactory.toComposeColor(themePalette.getBackground());
            long val18 = ThemePaletteFactory.toComposeColor(themePalette.getSurface());
            long val19 = ThemePaletteFactory.toComposeColor(themePalette.getSurfaceVariant());
            long val20 = ThemePaletteFactory.toComposeColor(themePalette.getOnBackground());
            long val21 = ThemePaletteFactory.toComposeColor(themePalette.getOnSurface());
            long val22 = ThemePaletteFactory.toComposeColor(themePalette.getOnSurfaceVariant());
            long val23 = ThemePaletteFactory.toComposeColor(themePalette.getPrimary());
            long val24 = ThemePaletteFactory.toComposeColor(themePalette.getOnPrimary());
            long val25 = ThemePaletteFactory.toComposeColor(themePalette.getSecondary());
            long val26 = ThemePaletteFactory.toComposeColor(themePalette.getOnSecondary());
            long val27 = ThemePaletteFactory.toComposeColor(themePalette.getTertiary());
            long val28 = ThemePaletteFactory.toComposeColor(themePalette.getOutline());
            long val29 = ThemePaletteFactory.toComposeColor(themePalette.getOutlineVariant());
            long val30 = ThemePaletteFactory.toComposeColor(themePalette.getError());
            long val31 = ThemePaletteFactory.toComposeColor(themePalette.getOnError());
            long val32 = ThemePaletteFactory.toComposeColor(themePalette.getScrim());
            colorScheme = ComposeUiReflectBridge.ColorSchemeKt_lightColorScheme__VG5OTI$default(val23, val24, 0L, 0L, 0L, val25, val26, 0L, 0L, val27, 0L, 0L, 0L, val17, val20, val18, val21, val19, val22, 0L, 0L, 0L, val30, val31, 0L, 0L, val28, val29, val32, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        }
        return colorScheme;
    }

    public static final NebulaExtendedColors getDEFAULT_DARK_EXTENDED() {
        return DEFAULT_DARK_EXTENDED;
    }

    private static final NebulaExtendedColors resolveExtendedColors(SeasonalThemePreset seasonalThemePreset, boolean flag) {
        return switch(seasonalThemePreset) {
            case Default ->
                flag ? DEFAULT_DARK_EXTENDED : DEFAULT_LIGHT_EXTENDED;
            case Halloween ->
                flag ? HALLOWEEN_DARK_EXTENDED : HALLOWEEN_LIGHT_EXTENDED;
            case Christmas ->
                flag ? CHRISTMAS_DARK_EXTENDED : CHRISTMAS_LIGHT_EXTENDED;
            case Custom ->
                {
                    CustomTheme state = CustomThemeRepository.INSTANCE.getState();
                    if (state != null) {
                        NebulaExtendedColors nebulaExtendedColors = buildCustomExtendedColors(flag ? state.getDark() : state.getLight());
                        if (nebulaExtendedColors != null) {
                            yield nebulaExtendedColors;
                        }
                    }
                    yield flag ? DEFAULT_DARK_EXTENDED : DEFAULT_LIGHT_EXTENDED;
                }
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    static {
        long longVal = ColorKt.Color(4280164400L);
        long longVal2 = ColorKt.Color(4280559418L);
        long longVal3 = ColorKt.Color(4281020229L);
        long longVal4 = ColorKt.Color(4293191408L);
        long longVal5 = ColorKt.Color(4288915651L);
        long longVal6 = ColorKt.Color(4291020762L);
        long longVal7 = ColorKt.Color(4289170426L);
        long longVal8 = ColorKt.Color(4294967295L);
        long longVal9 = ColorKt.Color(4287323382L);
        long longVal10 = ColorKt.Color(4294967295L);
        long longVal11 = ColorKt.Color(4291081725L);
        long longVal12 = ColorKt.Color(4285428625L);
        long longVal13 = ColorKt.Color(4281743954L);
        long longVal14 = ColorKt.Color(4294472049L);
        long longVal15 = ColorKt.Color(4294967295L);
        long longVal16 = ColorKt.Color(4278190080L);
        DEFAULT_DARK_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_darkColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        longVal = ColorKt.Color(4294178041L);
        longVal2 = ColorKt.Color(4294967295L);
        longVal3 = ColorKt.Color(4293454322L);
        longVal4 = ColorKt.Color(4280164400L);
        longVal5 = ColorKt.Color(4284244088L);
        longVal6 = ColorKt.Color(4282862433L);
        longVal7 = ColorKt.Color(4286331629L);
        longVal8 = ColorKt.Color(4294967295L);
        longVal9 = ColorKt.Color(4285343961L);
        longVal10 = ColorKt.Color(4294967295L);
        longVal11 = ColorKt.Color(4287323382L);
        longVal12 = ColorKt.Color(4287270563L);
        longVal13 = ColorKt.Color(4292533478L);
        longVal14 = ColorKt.Color(4292617766L);
        longVal15 = ColorKt.Color(4294967295L);
        longVal16 = ColorKt.Color(4278190080L);
        DEFAULT_LIGHT_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_lightColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        longVal = ColorKt.Color(4279899411L);
        longVal2 = ColorKt.Color(4280359447L);
        longVal3 = ColorKt.Color(4281082398L);
        longVal4 = ColorKt.Color(4294307044L);
        longVal5 = ColorKt.Color(4290554011L);
        longVal6 = ColorKt.Color(4292462264L);
        longVal7 = ColorKt.Color(4294933018L);
        longVal8 = ColorKt.Color(4294967295L);
        longVal9 = ColorKt.Color(4291176488L);
        longVal10 = ColorKt.Color(4294967295L);
        longVal11 = ColorKt.Color(4288776319L);
        longVal12 = ColorKt.Color(4287592299L);
        longVal13 = ColorKt.Color(4282725420L);
        longVal14 = ColorKt.Color(4294923337L);
        longVal15 = ColorKt.Color(4282059014L);
        longVal16 = ColorKt.Color(4278190080L);
        HALLOWEEN_DARK_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_darkColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        longVal = ColorKt.Color(4294965230L);
        longVal2 = ColorKt.Color(4294966519L);
        longVal3 = ColorKt.Color(4294371032L);
        longVal4 = ColorKt.Color(4280951068L);
        longVal5 = ColorKt.Color(4285422158L);
        longVal6 = ColorKt.Color(4284106814L);
        longVal7 = ColorKt.Color(4291317248L);
        longVal8 = ColorKt.Color(4294967295L);
        longVal9 = ColorKt.Color(4290190364L);
        longVal10 = ColorKt.Color(4294967295L);
        longVal11 = ColorKt.Color(4286141768L);
        longVal12 = ColorKt.Color(4288710776L);
        longVal13 = ColorKt.Color(4293580744L);
        longVal14 = ColorKt.Color(4290386458L);
        longVal15 = ColorKt.Color(4294967295L);
        longVal16 = ColorKt.Color(4278190080L);
        HALLOWEEN_LIGHT_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_lightColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        longVal = ColorKt.Color(4279179541L);
        longVal2 = ColorKt.Color(4279574812L);
        longVal3 = ColorKt.Color(4280167974L);
        longVal4 = ColorKt.Color(4294111206L);
        longVal5 = ColorKt.Color(4288918953L);
        longVal6 = ColorKt.Color(4291285962L);
        longVal7 = ColorKt.Color(4293874512L);
        longVal8 = ColorKt.Color(4294967295L);
        longVal9 = ColorKt.Color(4283215696L);
        longVal10 = ColorKt.Color(4294967295L);
        longVal11 = ColorKt.Color(4292128567L);
        longVal12 = ColorKt.Color(4285497719L);
        longVal13 = ColorKt.Color(4281090358L);
        longVal14 = ColorKt.Color(4294923337L);
        longVal15 = ColorKt.Color(4282059014L);
        longVal16 = ColorKt.Color(4278190080L);
        CHRISTMAS_DARK_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_darkColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
        longVal = ColorKt.Color(4294310390L);
        longVal2 = ColorKt.Color(4294967295L);
        longVal3 = ColorKt.Color(4293324776L);
        longVal4 = ColorKt.Color(4279903263L);
        longVal5 = ColorKt.Color(4284377955L);
        longVal6 = ColorKt.Color(4282798667L);
        longVal7 = ColorKt.Color(4291176488L);
        longVal8 = ColorKt.Color(4294967295L);
        longVal9 = ColorKt.Color(4281236786L);
        longVal10 = ColorKt.Color(4294967295L);
        longVal11 = ColorKt.Color(4288312849L);
        longVal12 = ColorKt.Color(4286483588L);
        longVal13 = ColorKt.Color(4292075222L);
        longVal14 = ColorKt.Color(4290386458L);
        longVal15 = ColorKt.Color(4294967295L);
        longVal16 = ColorKt.Color(4278190080L);
        CHRISTMAS_LIGHT_SCHEME = ComposeUiReflectBridge.ColorSchemeKt_lightColorScheme__VG5OTI$default(longVal7, longVal8, 0L, 0L, 0L, longVal9, longVal10, 0L, 0L, longVal11, 0L, 0L, 0L, longVal, longVal4, longVal2, longVal5, longVal3, longVal6, 0L, 0L, 0L, longVal14, longVal15, 0L, 0L, longVal12, longVal13, longVal16, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, -482861668, 65535, null);
    }

    public static final void provideTheme(Boolean boolVal, SeasonalThemePreset seasonalThemePreset, CustomTheme customTheme, Function2 block, Composer composer2, int idx, int defaultFlags) {
        Object obj = null;
        composer2 = composer2.startRestartGroup(239179172);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boolVal) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(seasonalThemePreset == null ? -1 : seasonalThemePreset.ordinal()) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(customTheme) : composer2.changedInstance(customTheme)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                boolVal = null;
            }
            if ((defaultFlags & 2) != 0) {
                seasonalThemePreset = null;
            }
            if ((defaultFlags & 4) != 0) {
                customTheme = null;
            }
            SeasonalThemePreset seasonalThemePreset2 = seasonalThemePreset;
            if (seasonalThemePreset == null) {
                seasonalThemePreset2 = UiThemePreferences.INSTANCE.getDefaultItemEnum();
            }
            SeasonalThemePreset seasonalThemePreset3 = seasonalThemePreset2;
            boolean flag = boolVal != null ? boolVal : UiThemePreferences.INSTANCE.getDarkEnum() == UiThemeMode.Dark;
            CustomTheme customTheme2 = customTheme;
            if (customTheme == null) {
                customTheme2 = CustomThemeRepository.INSTANCE.getState();
            }
            CustomTheme customTheme3 = customTheme2;
            ColorScheme colorScheme = switch(seasonalThemePreset3) {
                case Default ->
                    flag ? DEFAULT_DARK_SCHEME : DEFAULT_LIGHT_SCHEME;
                case Halloween ->
                    flag ? HALLOWEEN_DARK_SCHEME : HALLOWEEN_LIGHT_SCHEME;
                case Christmas ->
                    flag ? CHRISTMAS_DARK_SCHEME : CHRISTMAS_LIGHT_SCHEME;
                case Custom ->
                    {
                        label137: {
                            if (customTheme3 != null) {
                                obj = flag ? customTheme3.getDark() : customTheme3.getLight();
                                if (obj != null) {
                                    break label137;
                                }
                            }
                            obj = flag ? ThemePaletteFactory.createDarkPalette() : ThemePaletteFactory.createLightPalette();
                        }
                        yield buildCustomColorScheme(((ThemePalette)(obj)), flag);
                    }
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            NebulaExtendedColors nebulaExtendedColors = seasonalThemePreset3 == SeasonalThemePreset.Custom && customTheme3 != null ? buildCustomExtendedColors(flag ? customTheme3.getDark() : customTheme3.getLight()) : resolveExtendedColors(seasonalThemePreset3, flag);
            ProvidedValue[] providedValues = new ProvidedValue[] { LOCAL_EXTENDED_COLORS.provides(nebulaExtendedColors), ContentColorKt.getLocalContentColor().provides(ComposeGraphics.colorBox(nebulaExtendedColors.getOverlay())) };
            CompositionLocalKt.CompositionLocalProvider(providedValues, ((kotlin.jvm.functions.Function2)(ComposableLambdaKt.rememberComposableLambda(-1533543836, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaTheme.renderMaterialTheme(colorScheme, block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.Boolean captured1 = boolVal;
            final SeasonalThemePreset captured2 = seasonalThemePreset;
            final CustomTheme captured3 = customTheme;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaTheme.recomposeTheme(captured1, captured2, captured3, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit recomposeTheme(Boolean boolVal, SeasonalThemePreset seasonalThemePreset, CustomTheme customTheme, Function2 block, int idx, int index, Composer composer, int changed) {
        provideTheme(boolVal, seasonalThemePreset, customTheme, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final NebulaExtendedColors buildCustomExtendedColors(ThemePalette themePalette) {
        long val = ThemePaletteFactory.toComposeColor(themePalette.getPrimary());
        long val2 = ThemePaletteFactory.toComposeColor(themePalette.getBackground());
        return new NebulaExtendedColors(ThemePaletteFactory.toComposeColor(themePalette.getOverlay()), ThemePaletteFactory.toComposeColor(themePalette.getDivider()), ThemePaletteFactory.toComposeColor(themePalette.getProgressTrack()), new NebulaShaderColors(new ShaderColor(ComposeGraphics.colorRed(val), ComposeGraphics.colorGreen(val), ComposeGraphics.colorBlue(val)), new ShaderColor(ComposeGraphics.colorRed(val2), ComposeGraphics.colorGreen(val2), ComposeGraphics.colorBlue(val2))), ThemePaletteFactory.toComposeColor(themePalette.getHudBackground()), ThemePaletteFactory.toComposeColor(themePalette.getHudBorder()), ThemePaletteFactory.toComposeColor(themePalette.getHudTextPrimary()), ThemePaletteFactory.toComposeColor(themePalette.getHudTextSecondary()), ThemePaletteFactory.toComposeColor(themePalette.getHudTextMuted()), null);
    }

    
}
