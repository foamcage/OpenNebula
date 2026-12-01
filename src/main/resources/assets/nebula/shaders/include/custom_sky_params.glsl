layout(std140) uniform CustomSky {
    vec4 Screen;
    vec4 Sky;
    vec4 Sun;
    vec4 Moon;
    vec4 Turn;
    vec4 Tune;
    vec4 Tune2;
    vec4 Flash;
    vec4 Misc;
    vec4 DayZenith;
    vec4 DayHorizon;
    vec4 NightZenith;
    vec4 NightHorizon;
    vec4 Dusk;
    vec4 AccentA;
    vec4 AccentB;
    mat4 InvViewProj;
};

#define TIME Screen.z
#define DAY Sky.x
#define TWILIGHT Sky.y
#define SUN_SIDE Sky.z
#define RAIN Sky.w
#define SUN_DIR Sun.xyz
#define SUN_MOON_MODE Sun.w
#define MOON_DIR Moon.xyz
#define STARS Tune.x
#define FEATURE Tune.y
#define EFFECT Tune.z
#define CLOUDS Tune.w
#define HAZE Tune2.x
#define FLASH Tune2.y
#define BRIGHTNESS Tune2.z
#define SATURATION Tune2.w
#define REAL_TIME Misc.x
#define CACHE_SIZE Misc.y
#define PIXEL_ANGLE Misc.z
#define VOLUME_STEPS int(Misc.w + 0.5)
#define DAY_ZENITH DayZenith.rgb
#define DAY_HORIZON DayHorizon.rgb
#define NIGHT_ZENITH NightZenith.rgb
#define NIGHT_HORIZON NightHorizon.rgb
#define DUSK Dusk.rgb
#define ACCENT_A AccentA.rgb
#define ACCENT_B AccentB.rgb
