package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.resources.Identifier;
import zip.nebula.client.util.render.WorldRender3D;
public final class EntityOutlineMaskRenderTypeKey {
   public final VertexFormat format;
   public final PrimitiveTopology mode;
   public final boolean cull;
   public final Identifier alphaTexture;
   public final Integer fixedStyleId;

   public EntityOutlineMaskRenderTypeKey(VertexFormat format2, PrimitiveTopology mode2, boolean cull2, Identifier alphaTexture2, Integer fixedStyleId2) {
      this.format = format2;
      this.mode = mode2;
      this.cull = cull2;
      this.alphaTexture = alphaTexture2;
      this.fixedStyleId = fixedStyleId2;
   }

   public final VertexFormat getFormat() {
      return this.format;
   }

   public final PrimitiveTopology getMode() {
      return this.mode;
   }

   public final boolean isCull() {
      return this.cull;
   }

   public final Identifier getAlphaTexture() {
      return this.alphaTexture;
   }

   public final Integer getFixedStyleId() {
      return this.fixedStyleId;
   }

   @Override
   public String toString() {
      Integer fixedStyleId2 = this.fixedStyleId;
      Identifier alphaTexture2 = this.alphaTexture;
      boolean cull2 = this.cull;
      PrimitiveTopology mode2 = this.mode;
      VertexFormat format2 = this.format;
      return "EntityOutlineMaskRenderTypeKey(format=" + format2 + ", mode=" + mode2 + ", cull=" + cull2 + ", alphaTexture=" + alphaTexture2 + ", fixedStyleId=" + fixedStyleId2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.format.hashCode();
      idx = idx * 31 + this.mode.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.cull);
      idx = idx * 31 + (this.alphaTexture == null ? 0 : this.alphaTexture.hashCode());
      return idx * 31 + (this.fixedStyleId == null ? 0 : this.fixedStyleId.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EntityOutlineMaskRenderTypeKey)) {
         return false;
      } else {
         EntityOutlineMaskRenderTypeKey entityOutlineMaskRenderTypeKey = (EntityOutlineMaskRenderTypeKey)other;
         if (!Objects.equals(this.format, entityOutlineMaskRenderTypeKey.format)) {
            return false;
         } else if (this.mode != entityOutlineMaskRenderTypeKey.mode) {
            return false;
         } else if (this.cull != entityOutlineMaskRenderTypeKey.cull) {
            return false;
         } else {
            return (Objects.equals(this.alphaTexture, entityOutlineMaskRenderTypeKey.alphaTexture)) && (Objects.equals(this.fixedStyleId, entityOutlineMaskRenderTypeKey.fixedStyleId));
         }
      }
   }
}
