package zip.nebula.client.event;

import java.util.List;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcReceivePacket;

/** Consolidated ChatEvents family. */
public final class ChatEvents {
    private ChatEvents() {}

    public static abstract class ChatEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate cancellationDelegate = new CancellableDelegate();




       @Override
       public boolean isCancelled() {
          return this.cancellationDelegate.isCancelled();
       }



       @Override
       public void setCancelled(boolean flag) {
          this.cancellationDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellationDelegate.cancel();
       }

       public static final class Send extends ChatEvent {
          public final String message;
          public final boolean isCommand;

          public final boolean isCommand() {
             return this.isCommand;
          }

          public final String getMessage() {
             return this.message;
          }

          public Send(String message2, boolean isCommand2) {
             this.message = message2;
             this.isCommand = isCommand2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof ChatEvent.Send)) {
                return false;
             } else {
                ChatEvent.Send send = (ChatEvent.Send)other;
                return (Objects.equals(this.message, send.message)) && (this.isCommand == send.isCommand);
             }
          }

          @Override
          public String toString() {
             return "Send(message=" + this.message + ", isCommand=" + this.isCommand + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.message.hashCode();
             return idx * 31 + Boolean.hashCode(this.isCommand);
          }
       }

       public static final class Receive extends ChatEvent {
          public final Component message;




          public final Component getMessage() {
             return this.message;
          }

          public Receive(Component message2) {
             this.message = message2;
          }



          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof ChatEvent.Receive)) {
                return false;
             } else {
                ChatEvent.Receive receive = (ChatEvent.Receive)other;
                return Objects.equals(this.message, receive.message);
             }
          }

          @Override
          public String toString() {
             return "Receive(message=" + this.message + ")";
          }

          @Override
          public int hashCode() {
             return this.message.hashCode();
          }
       }

       public static final class ChatSend extends ChatEvent {
          public final String message;

          public final String getMessage() {
             return this.message;
          }

          public ChatSend(String message2) {
             this.message = message2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof ChatEvent.ChatSend)) {
                return false;
             } else {
                ChatEvent.ChatSend chatSend = (ChatEvent.ChatSend)other;
                return Objects.equals(this.message, chatSend.message);
             }
          }

          @Override
          public String toString() {
             return "ChatSend(message=" + this.message + ")";
          }

          @Override
          public int hashCode() {
             return this.message.hashCode();
          }
       }
    }

    public static final class ReceiveMessageEvent extends ClientEvent implements DispatchableEvent {
       public final DirectSendMessagePacket message;

       public ReceiveMessageEvent(DirectSendMessagePacket message2) {
          this.message = message2;
       }

       public final DirectSendMessagePacket getMessage() {
          return this.message;
       }

       @Override
       public String toString() {
          return "ReceiveMessageEvent(message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          return this.message.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ReceiveMessageEvent)) {
             return false;
          } else {
             ReceiveMessageEvent receiveMessageEvent = (ReceiveMessageEvent)other;
             return Objects.equals(this.message, receiveMessageEvent.message);
          }
       }
    }

    public static final class ReceiveIrcEvent extends ClientEvent implements DispatchableEvent {
       public final IrcReceivePacket packet;

       public ReceiveIrcEvent(IrcReceivePacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ReceiveIrcEvent)) {
             return false;
          } else {
             ReceiveIrcEvent receiveIrcEvent = (ReceiveIrcEvent)other;
             return Objects.equals(this.packet, receiveIrcEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "ReceiveIRCEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }

       public final IrcReceivePacket getPacket() {
          return this.packet;
       }
    }

    public static abstract class OverlayTitleEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }

       public static final class Title extends OverlayTitleEvent {
          public final Component text;

          public final Component getText() {
             return this.text;
          }

          public Title(Component text2) {
             this.text = text2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof OverlayTitleEvent.Title)) {
                return false;
             } else {
                OverlayTitleEvent.Title title = (OverlayTitleEvent.Title)other;
                return Objects.equals(this.text, title.text);
             }
          }

          @Override
          public String toString() {
             return "Title(text=" + this.text + ")";
          }

          @Override
          public int hashCode() {
             return this.text.hashCode();
          }
       }

       public static final class SubTitle extends OverlayTitleEvent {
          public final Component text;

          public final Component getText() {
             return this.text;
          }

          public SubTitle(Component text2) {
             this.text = text2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof OverlayTitleEvent.SubTitle)) {
                return false;
             } else {
                OverlayTitleEvent.SubTitle subTitle = (OverlayTitleEvent.SubTitle)other;
                return Objects.equals(this.text, subTitle.text);
             }
          }

          @Override
          public String toString() {
             return "SubTitle(text=" + this.text + ")";
          }

          @Override
          public int hashCode() {
             return this.text.hashCode();
          }
       }

       public static final class ActionBarTitle extends OverlayTitleEvent {
          public final Component text;
          public final boolean tinted;

          public final Component getText() {
             return this.text;
          }

          public ActionBarTitle(Component text2, boolean tinted2) {
             this.text = text2;
             this.tinted = tinted2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof OverlayTitleEvent.ActionBarTitle)) {
                return false;
             } else {
                OverlayTitleEvent.ActionBarTitle actionBarTitle = (OverlayTitleEvent.ActionBarTitle)other;
                return (Objects.equals(this.text, actionBarTitle.text)) && (this.tinted == actionBarTitle.tinted);
             }
          }

          @Override
          public String toString() {
             return "ActionBarTitle(text=" + this.text + ", tinted=" + this.tinted + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.text.hashCode();
             return idx * 31 + Boolean.hashCode(this.tinted);
          }
       }
    }

    public static final class ScoreboardUpdateEvent extends ClientEvent implements DispatchableEvent {
       public final List items;
       public final List primaryItems;
       public final boolean enabled;

       public ScoreboardUpdateEvent(List items2, List primaryItems2, boolean enabled2) {
          this.items = items2;
          this.primaryItems = primaryItems2;
          this.enabled = enabled2;
       }

       public final List getPrimaryItems() {
          return this.primaryItems;
       }

       public final List getItems() {
          return this.items;
       }
    }

    public static final class TabListUpdateEvent extends ClientEvent implements DispatchableEvent {
       public final List items;
       public final List primaryItems;
       public final boolean enabled;
       public final Component displayComponent;
       public final Component primaryDisplayComponent;
       public final boolean primaryEnabled;
       public final boolean secondaryEnabled;

       public final List getItems() {
          return this.items;
       }

       public final boolean isSecondaryEnabled() {
          return this.secondaryEnabled;
       }

       public final boolean isPrimaryEnabled() {
          return this.primaryEnabled;
       }

       public final boolean isState() {
          return !this.items.isEmpty() || !this.primaryItems.isEmpty() || this.enabled;
       }

       public TabListUpdateEvent(List items2, List primaryItems2, boolean enabled2, Component displayComponent2, Component primaryDisplayComponent2, boolean primaryEnabled2, boolean secondaryEnabled2) {
          this.items = items2;
          this.primaryItems = primaryItems2;
          this.enabled = enabled2;
          this.displayComponent = displayComponent2;
          this.primaryDisplayComponent = primaryDisplayComponent2;
          this.primaryEnabled = primaryEnabled2;
          this.secondaryEnabled = secondaryEnabled2;
       }

       public final List getPrimaryItems() {
          return this.primaryItems;
       }

       public final Component getPrimaryDisplayComponent() {
          return this.primaryDisplayComponent;
       }
    }

    public static final class BossBarUpdateEvent extends ClientEvent implements DispatchableEvent {
       public final java.util.UUID bossBarId;
       public final Component titleComponent;
       public final float healthProgress;

       public final Component getTitleComponent() {
          return this.titleComponent;
       }

       public BossBarUpdateEvent(java.util.UUID bossBarId2, Component titleComponent2, float healthProgress2) {
          this.bossBarId = bossBarId2;
          this.titleComponent = titleComponent2;
          this.healthProgress = healthProgress2;
       }

       public final float getHealthProgress() {
          return this.healthProgress;
       }
    }
}
