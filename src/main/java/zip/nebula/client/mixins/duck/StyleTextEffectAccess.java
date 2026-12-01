package zip.nebula.client.mixins.duck;

import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.text.DynamicTextEffect;

public interface StyleTextEffectAccess {
   DynamicTextEffect nebula$getDynamicTextEffect();

   void nebula$setDynamicTextEffect(DynamicTextEffect dynamicTextEffect);

   NickProtectFormatter.LabelHolder nebula$getNickMark();

   void nebula$setNickMark(NickProtectFormatter.LabelHolder labelHolder);
}
