package zip.nebula.client.config.sharing;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ConfigSharingScreen extends ComposeScreen {
   public static final ConfigSharingScreen INSTANCE = new ConfigSharingScreen();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(ConfigSharingScreen.Mode.EXPORT);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(0);
   public static Job activeJob;

   public ConfigSharingScreen() {
      super("config-sharing", true);
   }

   private ConfigSharingScreen.Mode resolveTarget() {
      androidx.compose.runtime.State state = uiState;
      return (ConfigSharingScreen.Mode)state.getValue();
   }

   private void updateState(ConfigSharingScreen.Mode mode) {
      MutableState state = uiState;
      state.setValue(mode);
   }

   private int resolveCount() {
      androidx.compose.runtime.State state = primaryUiState;
      return ((Number)state.getValue()).intValue();
   }

   private void processCount(int idx) {
      MutableState state = primaryUiState;
      Integer intVal = idx;
      state.setValue(intVal);
   }

   public final void stopTarget() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      int idx = this.resolveCount();
      this.processCount(idx + 1);
      this.updateState(ConfigSharingScreen.Mode.EXPORT);
   }

   public final void stopTargetPrimary() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      int idx = this.resolveCount();
      this.processCount(idx + 1);
      this.updateState(ConfigSharingScreen.Mode.IMPORT);
   }

   @Override
   public void removed() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      super.removed();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1720115235);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, ConfigSharingComposables.INSTANCE.getActiveTabContentLambda(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(812933350);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            MutableState state = ComposeStateUtils.mutableStateOf("");
            composer2.updateRememberedValue(state);
            item = state;
         } else {
            item = (ScopeUpdateScope)obj;
         }

         MutableState state2 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));

         MutableState state4 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));

         MutableState state6 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));

         MutableState state8 = (MutableState)item;
         Object cachedValue = composer2.rememberedValue();
         if (cachedValue == Composer.Companion.getEmpty()) {
            CoroutineScope scope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
            composer2.updateRememberedValue(scope);
            item = scope;
         } else {
            item = cachedValue;
         }

         CoroutineScope scope2 = (CoroutineScope)item;
         item = ComposeStateUtils.remember(composer2, () -> (Function0) (ConfigSharingScreen::resolveTargetPrimary));

         Function0 action2 = (Function0)item;
         ConfigPayload configPayload = resolveConfigPayload(state8);
         if (configPayload != null) {
            composer2.startReplaceGroup(-1222770558);
            item = configPayload;
            cachedValue = composer2.rememberedValue();
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
               item2 = ((kotlin.jvm.functions.Function0) () -> ConfigSharingScreen.resolveUiState(state8));
               item = configPayload;
               Function0 action3 = (Function0)item2;
               composer2.updateRememberedValue(action3);
               item2 = action3;
            } else {
               item2 = cachedValue;
            }

            ConfigSharingUi.renderSectionPrimary((ConfigPayload)item, (Function0)item2, action2, composer2, 432);
            composer2.endReplaceGroup();
            item = composer2.endRestartGroup();
            if (item != null) {
               ((androidx.compose.runtime.ScopeUpdateScope)item).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingScreen.renderContentPrimary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         composer2.startReplaceGroup(-1222770559);
         composer2.endReplaceGroup();
         Object cachedValue2 = composer2.rememberedValue();
         if (cachedValue2 == Composer.Companion.getEmpty()) {
            FocusRequester focusRequester = new FocusRequester();
            composer2.updateRememberedValue(focusRequester);
            item = focusRequester;
         } else {
            item = (ScopeUpdateScope)cachedValue2;
         }

         FocusRequester focusRequester2 = (FocusRequester)item;
         Boolean isUiState = isUiState(state6);
         Object cachedValue3 = composer2.rememberedValue();
         Object item3;
         if (cachedValue3 == Composer.Companion.getEmpty()) {
            Boolean boolVal = isUiState;
            item3 = new ConfigSharingScreen.AsyncTask(focusRequester2, state6, null);
            isUiState = boolVal;
            cachedValue = item3;
            composer2.updateRememberedValue(cachedValue);
            item3 = cachedValue;
         } else {
            item3 = cachedValue3;
         }

         EffectsKt.LaunchedEffect(isUiState, (Function2)item3, composer2, 0);
         boolean changed = composer2.changedInstance(scope2);
         Object cachedValue4 = composer2.rememberedValue();
         if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
            item = (ScopeUpdateScope)cachedValue4;
         } else {
            Function0 action4 = () -> ConfigSharingScreen.resolveCoroutineScope(scope2, state2, state6, state4, state8);
            composer2.updateRememberedValue(action4);
            item = action4;
         }

         Function0 action5 = (Function0)item;
         short mask = 560;
         float dpSize = ComposeUnits.dp((float)mask);
         NebulaUiPrimitives.renderSection(
            "Import Config",
            action2,
            null,
            "Paste a config share string, then choose which settings to apply.",
            dpSize,
            false,
            ComposableLambdaKt.rememberComposableLambda(-1243002616, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ConfigSharingScreen.renderContent(action2, action5, state6, state2, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            ComposableLambdaKt.rememberComposableLambda(-2097429711, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ConfigSharingScreen.renderContent(focusRequester2, action5, state2, state4, state6, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            14183478,
            36
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingScreen.renderContentSecondary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final String resolveText(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (String)state2.getValue();
   }

   private static final void resetUiState(MutableState state, String str) {
      state.setValue(str);
   }

   private static final String resolveTextPrimary(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (String)state2.getValue();
   }

   private static final void resetUiStatePrimary(MutableState state, String str) {
      state.setValue(str);
   }

   private static final boolean isUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   private static final void resetUiStateAlt(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private static final ConfigPayload resolveConfigPayload(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (ConfigPayload)state2.getValue();
   }

   private static final void resetUiStateExtra(MutableState state, ConfigPayload configPayload) {
      state.setValue(configPayload);
   }

   public static final Unit renderContent(ConfigSharingScreen configSharingScreen, int idx, Composer composer, int changed) {
      configSharingScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary() {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      return Unit.INSTANCE;
   }

   public static final Unit resolveUiState(MutableState state) {
      resetUiStateExtra(state, null);
      return Unit.INSTANCE;
   }

   public static final Unit renderContentPrimary(ConfigSharingScreen configSharingScreen, int idx, Composer composer, int changed) {
      configSharingScreen.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit resolveCoroutineScope(CoroutineScope scope, MutableState state, MutableState state2, MutableState state3, MutableState state4) {
      if (!StringsKt.isBlank(resolveText(state)) && !isUiState(state2)) {
         resetUiStateAlt(state2, true);
         resetUiStatePrimary(state3, null);
         String str = resolveText(state);
         activeJob = CoroutineUtils.launch(scope, new ConfigSharingScreen.PrimaryAsyncTask(str, state4, state3, state2, null));
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(Function0 action, Function0 action2, MutableState state, MutableState state2, RowScope rowScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
         NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer, 24630, 44);
         String str = isUiState(state) ? "Validating..." : "Next";
         ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
         boolean flag = !StringsKt.isBlank(resolveText(state2)) && !isUiState(state);
         NebulaUiPrimitives.renderSection(str, action2, null, null, Primary, flag, composer, 24576, 12);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveUiState(MutableState state, MutableState state2, String str) {
      resetUiState(state, str);
      resetUiStatePrimary(state2, null);
      return Unit.INSTANCE;
   }

   public static final Unit resolveColumnScope(ColumnScope columnScope, FocusRequester focusRequester, MutableState state, MutableState state2) {
      Object obj;
      try {
         obj = KotlinResultUtils.of(MinecraftAccessor.getInstance().keyboardHandler.getClipboard());
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      if (KotlinStdlib.resultIsSuccess(obj)) {
         obj = (String)obj;
         if (StringsKt.isBlank((CharSequence)obj)) {
            resetUiStatePrimary(state, "Clipboard is empty. Copy a config string first.");
         } else {
            resetUiState(state2, (String)obj);
            resetUiStatePrimary(state, null);
         }
      }

      if (KotlinResultUtils.exceptionOrNull(obj) != null) {
         resetUiStatePrimary(state, "Could not read the clipboard. Try pasting with Ctrl+V.");
      }

      ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(focusRequester, 0, 1, null);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(
      FocusRequester focusRequester, Function0 action, MutableState state, MutableState state2, MutableState state3, ColumnScope columnScope, Composer composer, int idx
   ) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changed(columnScope) ? 4 : 2);
      }

      if (composer.shouldExecute((index & 19) != 18, index & 1)) {
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color = ThemeColors.INSTANCE.onBackground(composer, 6);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            "Config string", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 6, 0, 131066
         );
         String text2 = resolveText(state);
         boolean flag = false;
         Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function1) str -> ConfigSharingScreen.resolveUiState(state, state2, (java.lang.String) str)));

         NebulaUiPrimitives.renderSection(
            text2,
            (Function1)remembered,
            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
            "nbcfg:...",
            null,
            !isUiState(state3),
            resolveTextPrimary(state2) != null,
            null,
            0,
            null,
            null,
            focusRequester,
            null,
            action,
            composer,
            3504,
            48,
            6032
         );
         boolean matched = !isUiState(state3);
         text2 = "Paste from Clipboard";
         flag = (index & 14) == 4;
         Object cachedValue = composer.rememberedValue();
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            remembered = cachedValue;
         } else {
            String text3 = "Paste from Clipboard";
            remembered = ((kotlin.jvm.functions.Function0) () -> ConfigSharingScreen.resolveColumnScope(columnScope, focusRequester, state2, state));
            text2 = text3;
            Function0 action2 = (Function0)remembered;
            composer.updateRememberedValue(action2);
            remembered = action2;
         }

         NebulaUiPrimitives.renderSection(text2, (Function0)remembered, null, "clipboard-copy", null, matched, composer, 3078, 20);
         String text4 = resolveTextPrimary(state2);
         if (text4 == null) {
            composer.startReplaceGroup(-1342984939);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1342984938);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.error(composer, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text4, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050
            );
            composer.endReplaceGroup();
         }
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContentSecondary(ConfigSharingScreen configSharingScreen, int idx, Composer composer, int changed) {
      configSharingScreen.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final boolean isUiStatePrimary(MutableState state) {
      return isUiState(state);
   }

   public static final void processUiState(MutableState state, ConfigPayload configPayload) {
      resetUiStateExtra(state, configPayload);
   }

   public static final void processUiStateAlt(MutableState state, String str) {
      resetUiStatePrimary(state, str);
   }

   public static final void processUiStateExtra(MutableState state, boolean flag) {
      resetUiStateAlt(state, flag);
   }

   public static final int resolveCount(ConfigSharingScreen configSharingScreen) {
      return configSharingScreen.resolveCount();
   }

   public static final ConfigSharingScreen.Mode resolveConfigSharingScreen(ConfigSharingScreen configSharingScreen) {
      return configSharingScreen.resolveTarget();
   }

   public static final void renderSection(ConfigSharingScreen configSharingScreen, Composer composer, int idx) {
      configSharingScreen.renderSection(composer, idx);
   }

   public static enum Mode {
      EXPORT,
      IMPORT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final FocusRequester focusRequester;
      public final MutableState uiState;

      public AsyncTask(FocusRequester focusRequester2, MutableState uiState2, Continuation continuation) {
         super(2, continuation);
         this.focusRequester = focusRequester2;
         this.uiState = uiState2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (!ConfigSharingScreen.isUiStatePrimary(this.uiState)) {
                  ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ConfigSharingScreen.AsyncTask(this.focusRequester, this.uiState, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((ConfigSharingScreen.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;
      public final MutableState uiState;
      public final MutableState primaryUiState;
      public final MutableState secondaryUiState;

      public PrimaryAsyncTask(String text2, MutableState uiState2, MutableState primaryUiState2, MutableState secondaryUiState2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.uiState = uiState2;
         this.primaryUiState = primaryUiState2;
         this.secondaryUiState = secondaryUiState2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = Dispatchers.getDefault();
               Function2 asyncTask = new ConfigSharingScreen.PrimaryAsyncTask.AsyncTask(this.text, null);
               Continuation continuation = this;
               this.label = 1;
               item = BuildersKt.withContext((CoroutineContext)item, asyncTask, continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object item2 = KotlinReflectBridge.Result_unbox_impl((Result)item);
         if (MinecraftAccessor.getInstance().gui.screen() == ConfigSharingScreen.INSTANCE) {
            ConfigSharingScreen.processUiState(this.uiState, (ConfigPayload)(KotlinResultUtils.isFailure(item2) ? null : item2));
            item = this.primaryUiState;
            Throwable ex = KotlinResultUtils.exceptionOrNull(item2);
            ConfigSharingScreen.processUiStateAlt((MutableState)item, ex != null ? ex.getMessage() : null);
            ConfigSharingScreen.processUiStateExtra(this.secondaryUiState, false);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ConfigSharingScreen.PrimaryAsyncTask(this.text, this.uiState, this.primaryUiState, this.secondaryUiState, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((ConfigSharingScreen.PrimaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final String text;

         public AsyncTask(String text2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  return KotlinStdlib.resultBox(ConfigSharingUi.resolveTextAlt(this.text));
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new ConfigSharingScreen.PrimaryAsyncTask.AsyncTask(this.text, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ConfigSharingScreen.PrimaryAsyncTask.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }
}
