package zip.nebula.client.ui.shader;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;
import zip.nebula.client.feature.visuals.environment.CustomWeatherStyle;
import zip.nebula.client.feature.visuals.environment.WeatherSurfaceMapRenderer;
import zip.nebula.client.feature.visuals.environment.WeatherUniformBuffer;
import zip.nebula.client.util.render.WorldRender3D;

public final class CustomWeatherRenderer {
   public static final CustomWeatherRenderer INSTANCE = new CustomWeatherRenderer();
   public static final float[] FACTOR_ARRAY;
   public static final float[] PRIMARY_FACTOR_ARRAY;
   public static final int[] COUNT_ARRAY;
   public static final List items;
   public static final List primaryItems;
   public static final RenderPipeline RENDER_PIPELINE;
   public static final RenderPipeline PRIMARY_RENDER_PIPELINE;
   public static final RenderPipeline SECONDARY_RENDER_PIPELINE = INSTANCE.resolveRenderPipeline("weather_snow_layer", ((kotlin.jvm.functions.Function1) builder -> CustomWeatherRenderer.resolveBuilder((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)));
   public static final RenderPipeline ALTERNATE_RENDER_PIPELINE = INSTANCE.resolveRenderPipeline("weather_snow_layer_partial", ((kotlin.jvm.functions.Function1) builder -> CustomWeatherRenderer.resolvePARTIAL((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)));
   public static final List secondaryItems = INSTANCE.resolveItems("rain", "RAIN");
   public static final List alternateItems = INSTANCE.resolveItems("snow", "SNOW");
   public static final List fallbackItems = INSTANCE.resolveItems("splash", "SPLASH");
   public static final FrameDeltaClock clientClass = new FrameDeltaClock(0.0, 1, null);
   public static final FrustumIntersection frustumIntersection = new FrustumIntersection();
   public static final WeatherUniformBuffer primaryClientClass = new WeatherUniformBuffer("Nebula weather snow columns", 128);
   public static final WeatherUniformBuffer secondaryClientClass = new WeatherUniformBuffer("Nebula weather partial columns", 16);
   public static TextureTarget renderTarget;
   public static TextureTarget primaryRenderTarget;
   public static GpuBuffer gpuBuffer;
   public static CustomWeatherStyle alternateClientClass;
   public static boolean enabled;
   public static final Matrix4f matrixF = new Matrix4f();
   public static final Matrix4f primaryMatrixF = new Matrix4f();
   public static final double[] distanceArray = new double[9];
   public static double distance;
   public static double primaryDistance;
   public static float factor;
   public static float primaryFactor;

   @JvmStatic
   public static final boolean hasState() {
      return alternateClientClass != null;
   }

   public static final Unit resolvePARTIAL(Builder builder) {
      builder.withShaderDefine("PARTIAL");
      return Unit.INSTANCE;
   }

   private void renderColumnSampler(RenderPass renderPass, RenderPipeline renderPipeline, GpuBufferSlice gpuBufferSlice, GpuBuffer gpuBuffer2, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2) {
      this.renderDynamicTransforms(renderPass, renderPipeline, gpuBufferSlice, gpuBuffer2, gpuTextureView);
      renderPass.bindTexture("ColumnSampler", gpuTextureView2, ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
   }

   public static final Unit resolveBuilder(Builder builder) {
      return Unit.INSTANCE;
   }

   private void processTarget(CustomWeatherStyle customWeatherStyle) {
      double distance2 = clientClass.getDistance();
      distance = (distance + distance2) % 3600.0;
      primaryDistance = 0.7 + 0.45 * Math.sin(distance * 2.0 * Math.PI / 600.0);
      double value = 1.0 + 0.25 * Math.sin(distance * 0.37) + 0.12 * Math.sin(distance * 1.13 + 1.7);
      double value2 = (double)customWeatherStyle.getWind() * value * (customWeatherStyle.isSnow() ? 2.2 : 4.5);
      factor = (float)(Math.cos(primaryDistance) * value2);
      primaryFactor = (float)(Math.sin(primaryDistance) * value2);
      List list = customWeatherStyle.isSnow() ? primaryItems : items;
      float amount = customWeatherStyle.isSnow() ? customWeatherStyle.getFallSpeed() : 1.0F;
      Iterator it = list.iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         CustomWeatherRenderer.StateData stateData = (CustomWeatherRenderer.StateData)it.next();
         double[] doubleVals = distanceArray;
         int index2 = index * 3;
         double value3 = distanceArray[index * 3] + (double)(factor * stateData.getAlternateFactor()) * distance2;
         double factor2 = (double)stateData.getFactor();
         double value4 = value3 % factor2;
         doubleVals[index2] = value4 != 0.0 && Math.signum(value4) != Math.signum(factor2) ? value4 + factor2 : value4;
         doubleVals = distanceArray;
         index2 = index * 3 + 1;
         value3 = distanceArray[index * 3 + 1] - (double)(stateData.getSecondaryFactor() * amount) * distance2;
         factor2 = (double)stateData.getPrimaryFactor();
         value4 = value3 % factor2;
         doubleVals[index2] = value4 != 0.0 && Math.signum(value4) != Math.signum(factor2) ? value4 + factor2 : value4;
         doubleVals = distanceArray;
         index2 = index * 3 + 2;
         value3 = distanceArray[index * 3 + 2] + (double)(primaryFactor * stateData.getAlternateFactor()) * distance2;
         factor2 = (double)stateData.getFactor();
         value4 = value3 % factor2;
         doubleVals[index2] = value4 != 0.0 && Math.signum(value4) != Math.signum(factor2) ? value4 + factor2 : value4;
      }
   }

   private void processCount(int idx, int index) {
      if (gpuBuffer == null) {
         gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula weather parameters", 352);
      }

      renderTarget = ScreenQuadPipelineFactory.valueWithDefaults(renderTarget, "Nebula Weather Scene", idx, index, GpuFormat.RGBA8_UNORM, false, 16, null);
      primaryRenderTarget = ScreenQuadPipelineFactory.createRenderTarget(primaryRenderTarget, "Nebula Weather Terrain Depth", idx, index, GpuFormat.RGBA8_UNORM, true);
   }

   private void renderDynamicTransforms(RenderPass renderPass, RenderPipeline renderPipeline, GpuBufferSlice gpuBufferSlice, GpuBuffer gpuBuffer2, GpuTextureView gpuTextureView) {
      renderPass.setPipeline(renderPipeline);
      RenderSystem.bindDefaultUniforms(renderPass);
      renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
      renderPass.setUniform("Weather", gpuBuffer2.slice());
      this.renderSurfaceSampler(renderPass, gpuTextureView);
   }

   @JvmStatic
   public static final void renderTarget() {
      if (alternateClientClass != null) {
         CustomWeatherStyle customWeatherStyle = alternateClientClass;
         RenderTarget renderTarget2 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
         if (primaryRenderTarget != null) {
            TextureTarget textureTarget = primaryRenderTarget;
            if (gpuBuffer != null) {
               GpuBuffer gpuBuffer2 = gpuBuffer;
               if (textureTarget.width == renderTarget2.width && textureTarget.height == renderTarget2.height) {
                  textureTarget.copyDepthFrom(renderTarget2);
                  enabled = true;
                  if (INSTANCE.isState(customWeatherStyle)) {
                     GpuTextureView textureView = WeatherSurfaceMapRenderer.INSTANCE.getTextureView();
                     if (textureView != null) {
                        GpuTextureView gpuTextureView = textureView;
                        int idx = primaryClientClass.getTickCounter() * 126;
                        int index = secondaryClientClass.getTickCounter() * 504;
                        if (idx != 0 || index != 0) {
                           AutoStorageIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                           GpuBuffer buffer = sequentialBuffer.getBuffer(Math.max(idx, index));
                           GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
                           String str = "Nebula snow layer";
                           AutoCloseable autoCloseable = RenderSystem.getDevice()
                              .createCommandEncoder()
                              .createRenderPass(
                                 new CustomWeatherRenderer.NamedEntry(str), renderTarget2.getColorTextureView(), Optional.empty(), renderTarget2.getDepthTextureView(), OptionalDouble.empty()
                              );
                           Throwable ex = null;

                           try {
                              RenderPass renderPass = (RenderPass)autoCloseable;
                              renderPass.setIndexBuffer(buffer, sequentialBuffer.type());
                              GpuTextureView textureView2 = primaryClientClass.getTextureView();
                              if (idx > 0 && textureView2 != null) {
                                 INSTANCE.renderColumnSampler(renderPass, SECONDARY_RENDER_PIPELINE, gpuBufferSlice, gpuBuffer2, gpuTextureView, textureView2);
                                 renderPass.drawIndexed(idx, 1, 0, 0, 0);
                              }

                              GpuTextureView textureView3 = secondaryClientClass.getTextureView();
                              if (index > 0 && textureView3 != null) {
                                 INSTANCE.renderColumnSampler(renderPass, ALTERNATE_RENDER_PIPELINE, gpuBufferSlice, gpuBuffer2, gpuTextureView, textureView3);
                                 renderPass.drawIndexed(index, 1, 0, 0, 0);
                              }

                           } catch (Throwable throwable) {
                              ex = throwable;
                              throw throwable;
                           } finally {
                              AutoCloseableKt.closeFinally(autoCloseable, ex);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void renderSurfaceSampler(RenderPass renderPass, GpuTextureView gpuTextureView) {
      renderPass.bindTexture("SurfaceSampler", gpuTextureView, ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      renderPass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.lightmap(), ScreenQuadPipelineFactory.resolveGpuSampler());
   }

   public static final Unit resolveText(String str, String[] strs, Builder builder) {
      builder.withShaderDefine(str);
      builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, 7));
      String[] strs2 = (String[])Arrays.copyOf((Object[])strs, strs.length);
      String[] strs3 = new String[]{"Weather", "Fog"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs2, CollectionsKt.listOf(strs3)));
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final void resetState() {
      alternateClientClass = null;
      if (renderTarget != null) {
         renderTarget.destroyBuffers();
      }

      if (primaryRenderTarget != null) {
         primaryRenderTarget.destroyBuffers();
      }

      if (gpuBuffer != null) {
         gpuBuffer.close();
      }

      primaryClientClass.updateState();
      secondaryClientClass.updateState();
      renderTarget = null;
      primaryRenderTarget = null;
      gpuBuffer = null;
      WeatherSurfaceMapRenderer.INSTANCE.updateStatePrimary();
   }

   @JvmStatic
   public static final void processRenderTarget(RenderTarget renderTarget2) {
      enabled = false;
      CustomWeatherStyle customWeatherStyle = CustomWeatherFeature.INSTANCE.getCustomWeatherStyle();
      Minecraft instance = Minecraft.getInstance();
      ClientLevel level = instance.level;
      if (customWeatherStyle != null && level != null) {
         alternateClientClass = customWeatherStyle;
         Vec3 vec = instance.gameRenderer.mainCamera().position();
         WeatherSurfaceMapRenderer.INSTANCE.applyClientLevelPrimary(level, (int)Math.floor(vec.x), (int)Math.floor(vec.z));
         INSTANCE.processTarget(customWeatherStyle);
         INSTANCE.processCount(renderTarget2.width, renderTarget2.height);
         INSTANCE.processTarget(customWeatherStyle, renderTarget2);
         primaryClientClass.setTickCounter(0);
         secondaryClientClass.setTickCounter(0);
         if (INSTANCE.isState(customWeatherStyle)) {
            frustumIntersection.set(matrixF, false);
            WeatherSurfaceMapRenderer.INSTANCE
               .applyDistance(
                  vec.x,
                  vec.y,
                  vec.z,
                  COUNT_ARRAY[RangesKt.coerceIn(customWeatherStyle.getQuality(), ArraysKt.getIndices(COUNT_ARRAY))],
                  frustumIntersection,
                  primaryClientClass,
                  secondaryClientClass
               );
            primaryClientClass.updateStatePrimary();
            secondaryClientClass.updateStatePrimary();
         }
      } else {
         alternateClientClass = null;
      }
   }

   @JvmStatic
   public static final void processMatrix4fc(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
      new Matrix4f(matrix4fc).mul(matrix4fc2, matrixF);
      matrixF.invert(primaryMatrixF);
   }

   @JvmStatic
   public static final void resetRenderTarget(RenderTarget renderTarget2, RenderTarget renderTarget3) {
      if (alternateClientClass != null) {
         CustomWeatherStyle customWeatherStyle = alternateClientClass;
         alternateClientClass = null;
         if (gpuBuffer != null) {
            GpuBuffer gpuBuffer2 = gpuBuffer;
            if (renderTarget != null) {
               TextureTarget textureTarget = renderTarget;
               if (primaryRenderTarget != null) {
                  TextureTarget textureTarget2 = primaryRenderTarget;
                  GpuTextureView textureView = WeatherSurfaceMapRenderer.INSTANCE.getTextureView();
                  if (textureView != null) {
                     GpuTextureView gpuTextureView = textureView;
                     boolean flag = customWeatherStyle.isSnow() ? customWeatherStyle.getCover() > 0.0F : customWeatherStyle.getWetness() > 0.0F;
                     if (enabled && flag && textureTarget.width == renderTarget2.width && textureTarget.height == renderTarget2.height) {
                        ScreenQuadPipelineFactory.renderRenderTarget(renderTarget2, textureTarget);
                        ScreenQuadPipelineFactory.valueWithDefaults(
                           "Nebula weather surface",
                           renderTarget2.getColorTextureView(),
                           customWeatherStyle.isSnow() ? PRIMARY_RENDER_PIPELINE : RENDER_PIPELINE,
                           null,
                           ((kotlin.jvm.functions.Function1) renderPass -> CustomWeatherRenderer.resolveWeather(gpuBuffer2, textureTarget, renderTarget2, textureTarget2, gpuTextureView, customWeatherStyle, (com.mojang.blaze3d.systems.RenderPass) renderPass)),
                           8,
                           null
                        );
                     }

                     enabled = false;
                     RenderTarget renderTarget4 = renderTarget3;
                     if (renderTarget3 == null) {
                        renderTarget4 = renderTarget2;
                     }

                     RenderTarget renderTarget5 = renderTarget4;
                     int idx = renderTarget3 != null ? 1 : 0;
                     if (renderTarget3 != null) {
                        renderTarget3.copyDepthFrom(renderTarget2);
                     }

                     float amount = FACTOR_ARRAY[RangesKt.coerceIn(customWeatherStyle.getQuality(), ArraysKt.getIndices(FACTOR_ARRAY))];
                     float amount2 = amount * customWeatherStyle.getAmount();
                     List list = customWeatherStyle.isSnow() ? primaryItems : items;
                     Iterable iterable = list;
                     int index = 0;

                     for (Object item : iterable) {
                        CustomWeatherRenderer.StateData stateData = (CustomWeatherRenderer.StateData)item;
                        int index2 = (int)((float)stateData.getCount() * amount2);
                        index += index2;
                     }

                     int index3 = index * 6;
                     int index4 = customWeatherStyle.isSnow() ? 0 : (int)((float)1600 * amount * customWeatherStyle.getSplashes() * customWeatherStyle.getAmount()) * 30;
                     if (index3 != 0 || index4 != 0) {
                        AutoStorageIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                        GpuBuffer buffer = sequentialBuffer.getBuffer(Math.max(index3, index4));
                        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
                        String str = "Nebula weather particles";
                        AutoCloseable autoCloseable = RenderSystem.getDevice()
                           .createCommandEncoder()
                           .createRenderPass(
                              new CustomWeatherRenderer.NamedEntry(str), renderTarget5.getColorTextureView(), Optional.empty(), renderTarget5.getDepthTextureView(), OptionalDouble.empty()
                           );
                        Throwable ex = null;

                        try {
                           RenderPass renderPass2 = (RenderPass)autoCloseable;
                           renderPass2.setIndexBuffer(buffer, sequentialBuffer.type());
                           if (index3 > 0) {
                              INSTANCE.renderDynamicTransforms(
                                 renderPass2, (RenderPipeline)(customWeatherStyle.isSnow() ? alternateItems : secondaryItems).get(idx), gpuBufferSlice, gpuBuffer2, gpuTextureView
                              );
                              renderPass2.drawIndexed(index3, 1, 0, 0, 0);
                           }

                           if (index4 > 0) {
                              INSTANCE.renderDynamicTransforms(renderPass2, (RenderPipeline)fallbackItems.get(idx), gpuBufferSlice, gpuBuffer2, gpuTextureView);
                              renderPass2.drawIndexed(index4, 1, 0, 0, 0);
                           }

                        } catch (Throwable throwable) {
                           ex = throwable;
                           throw throwable;
                        } finally {
                           AutoCloseableKt.closeFinally(autoCloseable, ex);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final Unit resolveWeather(
      GpuBuffer gpuBuffer2, TextureTarget textureTarget, RenderTarget renderTarget2, TextureTarget textureTarget2, GpuTextureView gpuTextureView, CustomWeatherStyle customWeatherStyle, RenderPass renderPass
   ) {
      renderPass.setUniform("Weather", gpuBuffer2.slice());
      GpuBufferSlice shaderFog = RenderSystem.getShaderFog();
      if (shaderFog != null) {
         GpuBufferSlice gpuBufferSlice = shaderFog;
         renderPass.setUniform("Fog", gpuBufferSlice);
      }

      renderPass.bindTexture("SceneSampler", textureTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
      renderPass.bindTexture("DepthSampler", renderTarget2.getDepthTextureView(), ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      renderPass.bindTexture("TerrainDepthSampler", textureTarget2.getDepthTextureView(), ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      renderPass.bindTexture("SurfaceSampler", gpuTextureView, ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      if (customWeatherStyle.isSnow()) {
         renderPass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.lightmap(), ScreenQuadPipelineFactory.resolveGpuSampler());
      }

      return Unit.INSTANCE;
   }

   private List resolveItems(String str, String str2) {
      Boolean[] boolVals = new Boolean[]{false, true};
      Iterable iterable = CollectionsKt.listOf(boolVals);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         boolean flag = (Boolean)item;
         Snippet[] snippets = new Snippet[]{RenderPipelines.MATRICES_FOG_SNIPPET};
         Builder builder = RenderPipeline.builder(snippets)
            .withLocation(NebulaRuntime.resolveNebula("pipeline/weather_" + str + "_" + (flag ? "depth" : "blend")))
            .withVertexShader(NebulaRuntime.resolveNebula("weather/particles"))
            .withFragmentShader(NebulaRuntime.resolveNebula("weather/particles"))
            .withShaderDefine(str2);
         String[] strs = new String[]{"Sampler2", "SurfaceSampler"};
         list.add(
            builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("Weather")))
               .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
               .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, flag))
               .withCull(false)
               .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
               .build()
         );
      }

      return (List)list;
   }

   private RenderPipeline resolveRenderPipeline(String str, Function1 callback) {
      Snippet[] snippets = new Snippet[]{RenderPipelines.MATRICES_FOG_SNIPPET};
      Builder builder = RenderPipeline.builder(snippets)
         .withLocation(NebulaRuntime.resolveNebula("pipeline/" + str))
         .withVertexShader(NebulaRuntime.resolveNebula("weather/snow_layer"))
         .withFragmentShader(NebulaRuntime.resolveNebula("weather/snow_layer"));
      String[] strs = new String[]{"Sampler2", "SurfaceSampler", "ColumnSampler"};
      Builder builder2 = builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("Weather")))
         .withDepthStencilState(DepthStencilState.DEFAULT)
         .withCull(false)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES);
      callback.invoke(builder2);
      return builder2.build();
   }

   static {
      float[] floatVals = new float[]{0.45F, 0.7F, 1.0F};
      FACTOR_ARRAY = floatVals;
      floatVals = new float[]{0.0F, 16.0F, 28.0F};
      PRIMARY_FACTOR_ARRAY = floatVals;
      int[] idxs = new int[]{24, 40, 56};
      COUNT_ARRAY = idxs;
      CustomWeatherRenderer.StateData[] stateDatas = new CustomWeatherRenderer.StateData[]{
         new CustomWeatherRenderer.StateData(20.0F, 20.0F, 6500, 11.0F, 1.0F),
         new CustomWeatherRenderer.StateData(56.0F, 40.0F, 10000, 10.5F, 0.85F),
         new CustomWeatherRenderer.StateData(140.0F, 96.0F, 10000, 10.0F, 0.7F)
      };
      items = CollectionsKt.listOf(stateDatas);
      CustomWeatherRenderer.StateData[] stateDatas2 = new CustomWeatherRenderer.StateData[]{
         new CustomWeatherRenderer.StateData(18.0F, 18.0F, 7000, 1.15F, 1.0F),
         new CustomWeatherRenderer.StateData(48.0F, 36.0F, 9000, 1.0F, 0.9F),
         new CustomWeatherRenderer.StateData(110.0F, 72.0F, 10000, 0.9F, 0.8F)
      };
      primaryItems = CollectionsKt.listOf(stateDatas2);
      CustomWeatherRenderer customWeatherRenderer = INSTANCE;
      String[] strs = new String[]{"SceneSampler", "DepthSampler", "TerrainDepthSampler", "SurfaceSampler"};
      RENDER_PIPELINE = customWeatherRenderer.resolveWeatherSurface("RAIN", strs);
      customWeatherRenderer = INSTANCE;
      String[] strs2 = new String[]{"SceneSampler", "DepthSampler", "TerrainDepthSampler", "SurfaceSampler", "Sampler2"};
      PRIMARY_RENDER_PIPELINE = customWeatherRenderer.resolveWeatherSurface("SNOW", strs2);
   }

   private RenderPipeline resolveWeatherSurface(String str, String... strs) {
      return ScreenQuadPipelineFactory.valueWithDefaults(
         "weather_surface_" + str.toLowerCase(Locale.ROOT), "weather/surface", null, ((kotlin.jvm.functions.Function1) builder -> CustomWeatherRenderer.resolveText(str, strs, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
      );
   }

   private boolean isState(CustomWeatherStyle customWeatherStyle) {
      return customWeatherStyle.isSnow() && customWeatherStyle.isLayered() && customWeatherStyle.getCover() > 0.0F;
   }

   private void processTarget(CustomWeatherStyle customWeatherStyle, RenderTarget renderTarget2) {
      if (gpuBuffer != null) {
         GpuBuffer gpuBuffer2 = gpuBuffer;
         Minecraft instance = Minecraft.getInstance();
         Camera camera = instance.gameRenderer.mainCamera();
         Vec3 vec = camera.position();
         double value = Math.floor(vec.x);
         double value2 = Math.floor(vec.y);
         double value3 = Math.floor(vec.z);
         int idx = RangesKt.coerceIn(customWeatherStyle.getQuality(), ArraysKt.getIndices(FACTOR_ARRAY));
         boolean isZZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
         int index = ((Number)camera.attributeProbe().getValue(EnvironmentAttributes.SKY_COLOR, instance.getDeltaTracker().getGameTimeDeltaPartialTick(false)))
            .intValue();
         List list = customWeatherStyle.isSnow() ? primaryItems : items;
         float amount = FACTOR_ARRAY[idx] * customWeatherStyle.getAmount();
         GpuBuffer gpuBuffer3 = gpuBuffer2;
         short mask = 352;
         AutoCloseable autoCloseable = MemoryStack.stackPush();
         Throwable ex = null;

         try {
            MemoryStack memoryStack = (MemoryStack)autoCloseable;
            Std140Builder std140Builder = Std140Builder.onStack(memoryStack, mask);
            Std140Builder std140Builder2 = std140Builder;
            std140Builder.putVec4((float)renderTarget2.width, (float)renderTarget2.height, (float)distance, isZZeroToOne ? 1.0F : 0.0F);
            std140Builder.putVec4((float)value, (float)value2, (float)value3, 0.0F);
            std140Builder.putVec4((float)(vec.x - value), (float)(vec.y - value2), (float)(vec.z - value3), 0.0F);
            std140Builder.putVec4(
               (float)WeatherSurfaceMapRenderer.INSTANCE.getCount(), (float)WeatherSurfaceMapRenderer.INSTANCE.getCountPrimary(), (float)COUNT_ARRAY[idx], 0.0F
            );
            std140Builder.putVec4(customWeatherStyle.getDropVisibility(), customWeatherStyle.getWetness(), customWeatherStyle.getPuddles(), customWeatherStyle.getReflections());
            std140Builder.putVec4(customWeatherStyle.getFlakeSize(), customWeatherStyle.getCover(), customWeatherStyle.isLayered() ? customWeatherStyle.getThickness() : 0.0F, customWeatherStyle.getSparkle());
            std140Builder.putVec4(factor, primaryFactor, PRIMARY_FACTOR_ARRAY[idx], customWeatherStyle.isLayered() ? 1.0F : 0.0F);
            ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, index, 0.0F, 2, null);
            Iterator it = list.iterator();
            int index2 = 0;

            while (it.hasNext()) {
               int index3 = index2++;
               CustomWeatherRenderer.StateData stateData = (CustomWeatherRenderer.StateData)it.next();
               double value4 = vec.x - distanceArray[index3 * 3] - (double)stateData.getFactor() * 0.5;
               double factor2 = (double)stateData.getFactor();
               double value5 = value4 % factor2;
               double value6 = value5 != 0.0 && Math.signum(value5) != Math.signum(factor2) ? value5 + factor2 : value5;
               factor2 = vec.y - distanceArray[index3 * 3 + 1] - (double)stateData.getPrimaryFactor() * 0.5;
               value5 = (double)stateData.getPrimaryFactor();
               double value7 = factor2 % value5;
               value4 = value7 != 0.0 && Math.signum(value7) != Math.signum(value5) ? value7 + value5 : value7;
               value5 = vec.z - distanceArray[index3 * 3 + 2] - (double)stateData.getFactor() * 0.5;
               value7 = (double)stateData.getFactor();
               double value8 = value5 % value7;
               factor2 = value8 != 0.0 && Math.signum(value8) != Math.signum(value7) ? value8 + value7 : value8;
               std140Builder2.putVec4((float)value6, (float)value4, (float)factor2, stateData.getSecondaryFactor() * (customWeatherStyle.isSnow() ? customWeatherStyle.getFallSpeed() : 1.0F));
            }

            int index4 = 0;

            for (CustomWeatherRenderer.StateData stateData2 : ((Iterable<CustomWeatherRenderer.StateData>)(list))) {
               std140Builder2.putVec4(stateData2.getFactor(), stateData2.getPrimaryFactor(), stateData2.getFactor(), (float)index4);
               index4 += (int)((float)stateData2.getCount() * amount);
            }

            std140Builder2.putMat4f(matrixF);
            std140Builder2.putMat4f(primaryMatrixF);
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer3.slice(), std140Builder.get());
         } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
         } finally {
            AutoCloseableKt.closeFinally(autoCloseable, ex);
         }
      }
   }

   public static final class NamedEntry implements Supplier {
      public final String text;

      public NamedEntry(String text2) {
         this.text = text2;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public Object get() {
         return this.getText();
      }
   }

   public static final class StateData {
      public final float factor;
      public final float primaryFactor;
      public final int count;
      public final float secondaryFactor;
      public final float alternateFactor;

      public final float getAlternateFactor() {
         return this.alternateFactor;
      }

      public final float getSecondaryFactor() {
         return this.secondaryFactor;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final float getPrimaryFactor() {
         return this.primaryFactor;
      }

      public StateData(float factor2, float primaryFactor2, int count2, float secondaryFactor2, float alternateFactor2) {
         this.factor = factor2;
         this.primaryFactor = primaryFactor2;
         this.count = count2;
         this.secondaryFactor = secondaryFactor2;
         this.alternateFactor = alternateFactor2;
      }

      public final int getCount() {
         return this.count;
      }
   }
}
