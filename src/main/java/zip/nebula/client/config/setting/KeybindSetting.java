package zip.nebula.client.config.setting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
public final class KeybindSetting extends Setting {
   public final Function1 onTriggerCallback;
   public final KeybindSetting.KeybindPressTracker keybindBinding;
   public static final int STABILITY_FLAGS = 8;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      SerializedKeybind serializedKeybind = new SerializedKeybind((Keybind)this.getValue());
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(SerializedKeybind.COMPANION.createSerializer(), serializedKeybind);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(((SerializedKeybind)json.decodeFromJsonElement(SerializedKeybind.COMPANION.createSerializer(), jsonElem)).getEntry());
   }

   public final Function1 getOnTriggerCallback() {
      return this.onTriggerCallback;
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      SerializedKeybind serializedKeybind = new SerializedKeybind((Keybind)this.getValue());
      json.getSerializersModule();
      return json.encodeToJsonElement(SerializedKeybind.COMPANION.createSerializer(), serializedKeybind);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(((SerializedKeybind)cbor.decodeFromByteArray(SerializedKeybind.COMPANION.createSerializer(), byteVals)).getEntry());
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.normalizeKeybind((Keybind)obj);
   }

   public static final Unit onKeybindValueUpdated(KeybindSetting keybindSetting, Keybind keybind) {
      Boolean active = keybindSetting.keybindBinding.getActive();
      if (active != null) {
         boolean flag = active;
         if (keybindSetting.onTriggerCallback != null) {
            keybindSetting.onTriggerCallback.invoke(flag);
         }
      }

      return Unit.INSTANCE;
   }

   public Keybind normalizeKeybind(Keybind keybind) {
      return keybind.getKeybind();
   }

   @Subscribe(
      priority = -50
   )
   public final void onKeyStateEvent(KeyStateEvent keyStateEvent) {
      if (Objects.equals(keyStateEvent.getKey(), ((Keybind)this.getValue()).getKey()) || this.keybindBinding.isEnabled()) {
         Boolean boolVal = this.keybindBinding
            .resolveActive((Keybind)this.getValue(), keyStateEvent.getKey(), keyStateEvent.isState(), KeybindDisplayFormatter.INSTANCE.getCount());
         if (boolVal != null) {
            boolean flag = boolVal;
            if (this.onTriggerCallback != null) {
               this.onTriggerCallback.invoke(flag);
            }
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.keybindBinding.isEnabled()
         && (
            MinecraftAccessor.getInstance().gui.screen() != null
               || !MinecraftAccessor.getInstance().isWindowActive()
               || !InputController.INSTANCE.isKeyPhysicallyDown(((Keybind)this.getValue()).getKey())
         )) {
         Boolean active = this.keybindBinding.getActive();
         if (active != null) {
            boolean flag = active;
            if (this.onTriggerCallback != null) {
               this.onTriggerCallback.invoke(flag);
            }
         }
      }
   }

   public KeybindSetting(SettingCategory settingCategory, Key key, String str, String str2, Function1 onTriggerCallback2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, new Keybind(key), action, callback, null);
      this.onTriggerCallback = onTriggerCallback2;
      this.keybindBinding = new KeybindSetting.KeybindPressTracker();
      ClientEventBus.processPayloadPrimary(this);
      this.addChangeListener(((kotlin.jvm.functions.Function1) keybind -> KeybindSetting.onKeybindValueUpdated(this, (Keybind) keybind)));
   }

   public final static class KeybindPressTracker {
      public boolean enabled;
      public boolean primaryEnabled;

      public final Boolean getActive() {
         this.enabled = false;
         return this.resolveActive();
      }

      public final Boolean resolveActive(Keybind keybind, Key key, boolean flag, int idx) {
         if (Objects.equals(key, keybind.getKey())) {
            boolean enabled2 = this.enabled;
            this.enabled = flag;
            if (!flag) {
               return this.resolveActive();
            }

            if (!enabled2 && keybind.isKey(key, idx)) {
               this.primaryEnabled = true;
               return true;
            }
         }

         return this.primaryEnabled && !keybind.isCount(idx) ? this.resolveActive() : null;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      private Boolean resolveActive() {
         if (!this.primaryEnabled) {
            return null;
         } else {
            this.primaryEnabled = false;
            return false;
         }
      }
   }
}
