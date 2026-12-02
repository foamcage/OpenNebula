package zip.nebula.client.ui.screen;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.screen.core.ClientNavigationShell;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class ClientGuiScreen extends ComposeScreen {
    public static final ClientGuiScreen INSTANCE = new ClientGuiScreen();
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0);

    public ClientGuiScreen() {
        super("client-gui", true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderContent(Composer composer, int changed) {
        composer = composer.startRestartGroup(1989451361);
        if (composer.shouldExecute((changed & 1) != 0, changed & 1)) {
            ClientNavigationShell.renderSection(null, null, null, composer, 0, 7);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> renderContent(this, changed, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public final MutableState getUiState() {
        return uiState;
    }

    @Override
    public void onClose() {
        int currentCount = ((Number) uiState.getValue()).intValue();
        uiState.setValue(currentCount + 1);
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            module.getConfigManager().saveConfig();
        }
        ClientGeneralSettings.INSTANCE.getClient().saveConfig();
        super.onClose();
    }

    public static final Unit renderContent(ClientGuiScreen screen, int idx, Composer composer, int changed) {
        screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
