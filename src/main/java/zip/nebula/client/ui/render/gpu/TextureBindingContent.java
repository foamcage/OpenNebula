package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Objects;
public final class TextureBindingContent {
   public final GpuTextureView view;
   public final GpuSampler sampler;

   public final GpuTextureView getView() {
      return this.view;
   }

   public final GpuSampler getSampler() {
      return this.sampler;
   }

   public TextureBindingContent(GpuTextureView view2, GpuSampler sampler2) {
      this.view = view2;
      this.sampler = sampler2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TextureBindingContent)) {
         return false;
      } else {
         TextureBindingContent textureBindingContent = (TextureBindingContent)other;
         return (Objects.equals(this.view, textureBindingContent.view)) && (Objects.equals(this.sampler, textureBindingContent.sampler));
      }
   }

   @Override
   public String toString() {
      return "Content(view=" + this.view + ", sampler=" + this.sampler + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.view.hashCode();
      return idx * 31 + this.sampler.hashCode();
   }
}
