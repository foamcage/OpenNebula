package zip.nebula.client.event;

import java.util.Objects;
import zip.nebula.client.network.packet.SessionPackets.ClientUpdatePacket;

/** Consolidated ClientLifecycleEvents family. */
public final class ClientLifecycleEvents {
    private ClientLifecycleEvents() {}

    public static abstract class ClientTickEvent extends ClientEvent {
       public static final int COUNT;



       static {

          COUNT = ClientEvent.COUNT;
       }

       public static final class Start extends ClientTickEvent {
       }

       public static final class End extends ClientTickEvent {
       }
    }

    public static final class ClientUpdateEvent extends ClientEvent implements DispatchableEvent {
       public final ClientUpdatePacket packet;

       public final ClientUpdatePacket getPacket() {
          return this.packet;
       }

       public ClientUpdateEvent(ClientUpdatePacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ClientUpdateEvent)) {
             return false;
          } else {
             ClientUpdateEvent clientUpdateEvent = (ClientUpdateEvent)other;
             return Objects.equals(this.packet, clientUpdateEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "ClientUpdateEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static abstract class MinecraftTickEvent extends ClientEvent {

       public static final class Pre extends MinecraftTickEvent {
       }

       public static final class Post extends MinecraftTickEvent {
       }
    }

    public static final class ClientCameraTickEvent extends ClientEvent implements DispatchableEvent {
       public static final int COUNT = ClientEvent.COUNT;
    }

    public static final class WindowFullscreenEvent extends ClientEvent {
       public final boolean fullscreen;

       public WindowFullscreenEvent(boolean fullscreen2) {
          this.fullscreen = fullscreen2;
       }

       @Override
       public String toString() {
          return "WindowFullscreenEvent(fullscreen=" + this.fullscreen + ")";
       }

       @Override
       public int hashCode() {
          return Boolean.hashCode(this.fullscreen);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof WindowFullscreenEvent)) {
             return false;
          } else {
             WindowFullscreenEvent windowFullscreenEvent = (WindowFullscreenEvent)other;
             return this.fullscreen == windowFullscreenEvent.fullscreen;
          }
       }
    }

    public static final class WindowResizeEvent extends ClientEvent {
       public final int width;
       public final int height;
       public final int framebufferWidth;
       public final int framebufferHeight;

       public WindowResizeEvent(int width2, int height2, int framebufferWidth2, int framebufferHeight2) {
          this.width = width2;
          this.height = height2;
          this.framebufferWidth = framebufferWidth2;
          this.framebufferHeight = framebufferHeight2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof WindowResizeEvent)) {
             return false;
          } else {
             WindowResizeEvent windowResizeEvent = (WindowResizeEvent)other;
             if (this.width != windowResizeEvent.width) {
                return false;
             } else if (this.height != windowResizeEvent.height) {
                return false;
             } else {
                return !(this.framebufferWidth != windowResizeEvent.framebufferWidth) && (this.framebufferHeight == windowResizeEvent.framebufferHeight);
             }
          }
       }

       @Override
       public String toString() {
          int framebufferHeight2 = this.framebufferHeight;
          int framebufferWidth2 = this.framebufferWidth;
          int height2 = this.height;
          int width2 = this.width;
          return "WindowResizeEvent(width=" + width2 + ", height=" + height2 + ", framebufferWidth=" + framebufferWidth2 + ", framebufferHeight=" + framebufferHeight2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = Integer.hashCode(this.width);
          idx = idx * 31 + Integer.hashCode(this.height);
          idx = idx * 31 + Integer.hashCode(this.framebufferWidth);
          return idx * 31 + Integer.hashCode(this.framebufferHeight);
       }
    }
}
