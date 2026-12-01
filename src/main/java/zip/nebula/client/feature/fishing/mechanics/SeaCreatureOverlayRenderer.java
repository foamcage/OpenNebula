package zip.nebula.client.feature.fishing.mechanics;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
public final class SeaCreatureOverlayRenderer {
   public static final SeaCreatureOverlayRenderer INSTANCE = new SeaCreatureOverlayRenderer();

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if ((activeMacro != null) && (!activeMacro.isPaused())) {
         if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
            List items = SeaCreatureCombatManager.INSTANCE.getItems();
            if (!items.isEmpty()) {
               Iterator it = items.iterator();
               int idx = 0;

               while (it.hasNext()) {
                  int index = idx++;
                  LivingEntity livingEntity = (LivingEntity)it.next();
                  if (index == 0 && FishingMacroFeature.INSTANCE.getHighlightCurrentTarget()) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        MobHeadTextureUtil.resolveBoundsForEntity(livingEntity, render3DEvent.getTickDelta()),
                        ColorUtil.withAlpha(Color.RED, 96),
                        Color.RED,
                        0.0,
                        false,
                        false,
                        8,
                        null
                     );
                  } else if (FishingMacroFeature.INSTANCE.getHighlightAllTargets()) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        MobHeadTextureUtil.resolveBoundsForEntity(livingEntity, render3DEvent.getTickDelta()),
                        ColorUtil.withAlpha(Color.YELLOW, 96),
                        Color.YELLOW,
                        0.0,
                        false,
                        false,
                        8,
                        null
                     );
                  }
               }
            }
         }
      }
   }
}
