package zip.nebula.client.feature.inventoryqol.presets;

import java.io.File;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.optionals.OptionalsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.Json;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.custom.SetPrefs;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
public final class PresetCacheStorage {
   public final String label;
   public CompoundTag compoundTag;
   public static final int COUNT = 8;

   public final SetPrefs getSetPrefs() {

      Object presetCacheStorage;
      try {
         presetCacheStorage = this;
         File filePrimary = ((PresetCacheStorage) presetCacheStorage).getFilePrimary();
         SetPrefs setPrefs;
         if (filePrimary.exists()) {
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(filePrimary, null, 1);
            json.getSerializersModule();
            setPrefs = (SetPrefs)json.decodeFromString(SetPrefs.COMPANION.getKSerializer(), str);
         } else {
            setPrefs = new SetPrefs(null, null, 3, null);
         }

         presetCacheStorage = KotlinResultUtils.of(setPrefs);
      } catch (Throwable throwable) {
         presetCacheStorage = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Object ex = KotlinResultUtils.exceptionOrNull(presetCacheStorage);
      if (ex == null) {
         ex = ((presetCacheStorage));
      } else {
         Throwable ex2 = ((Throwable) ex);
         NebulaClient.INSTANCE.getLOGGER().error("Failed to load " + this.label + " prefs", ex2);
         ex = ((new SetPrefs(null, null, 3, null)));
      }

      return (SetPrefs)(ex);
   }

   private CompoundTag getCompoundTag() {
      CompoundTag compoundTag2 = this.compoundTag;
      if (compoundTag2 != null) {
         return compoundTag2;
      } else {
         File file = this.getFile();

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(file.exists() ? NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()) : null);
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load the " + this.label + " cache", (Throwable)obj);
         }

         CompoundTag compoundTag3 = (CompoundTag)(KotlinResultUtils.isFailure(obj) ? null : obj);
         if (compoundTag3 == null) {
            compoundTag3 = new CompoundTag();
         }

         CompoundTag compoundTag4 = compoundTag3;
         this.compoundTag = compoundTag4;
         return compoundTag4;
      }
   }

   private File getFile() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), this.label + "_cache.dat");
   }

   public static final String computeLabel(PresetCacheStorage presetCacheStorage) {
      return presetCacheStorage.label;
   }

   private File getFilePrimary() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), this.label + ".json");
   }

   public final WardrobeCacheModel computeWardrobeCacheModel(String str) {
      Object orNull = OptionalsKt.getOrNull(this.getCompoundTag().getCompound(str));
      if (orNull == null) {
         return new WardrobeCacheModel();
      } else {
         CompoundTag compoundTag2 = ((CompoundTag) orNull);

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(WardrobeCacheModel.COMPANION.computeWardrobeCacheModel(compoundTag2));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read the " + this.label + " cache of " + str, (Throwable)obj);
         }

         if (KotlinResultUtils.exceptionOrNull(obj) == null) {
            orNull = obj;
         } else {
            orNull = ((new WardrobeCacheModel()));
         }

         return (WardrobeCacheModel)(orNull);
      }
   }

   public final void applyLabel(String str, WardrobeCacheModel wardrobeCacheModel) {
      if (wardrobeCacheModel.isEnabled() && str.length() != 0 && MinecraftAccessor.getPlayer() != null) {
         wardrobeCacheModel.setEnabled(false);
         CompoundTag compoundTag2 = this.getCompoundTag();
         compoundTag2.put(str, wardrobeCacheModel.getCompoundTag());
         CompoundTag compoundTag3 = compoundTag2.copy();
         File file = this.getFile();
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PresetCacheStorage.FailedSaveTask(file, compoundTag3, this, null));
      }
   }

   public final void applySetPrefs(SetPrefs setPrefs) {

      Object presetCacheStorage;
      try {
         presetCacheStorage = this;
         File filePrimary = ((PresetCacheStorage) presetCacheStorage).getFilePrimary();
         filePrimary.getParentFile().mkdirs();
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         KotlinStdlib.writeText(filePrimary, json.encodeToString(SetPrefs.COMPANION.getKSerializer(), setPrefs), null, 2);
         presetCacheStorage = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         presetCacheStorage = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(presetCacheStorage);
      if (ex != null) {
         Throwable ex2 = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to save " + this.label + " prefs", ex2);
      }
   }

   public PresetCacheStorage(String label2) {
      this.label = label2;
   }

   public static final class FailedSaveTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final File file;
      public final CompoundTag compoundTag;
      public final PresetCacheStorage this$0;

      public FailedSaveTask(File file2, CompoundTag compoundTag2, PresetCacheStorage this0, Continuation continuation) {
         super(2, continuation);
         this.file = file2;
         this.compoundTag = compoundTag2;
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               File file2 = this.file;
               CompoundTag compoundTag2 = this.compoundTag;

               Object item;
               try {
                  file2.getParentFile().mkdirs();
                  NbtIo.writeCompressed(compoundTag2, file2.toPath());
                  item = KotlinResultUtils.of(Unit.INSTANCE);
               } catch (Throwable throwable) {
                  item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               PresetCacheStorage this0 = this.this$0;
               Throwable ex = KotlinResultUtils.exceptionOrNull(item);
               if (ex != null) {
                  Throwable ex2 = ex;
                  NebulaClient.INSTANCE.getLOGGER().error("Failed to save the " + PresetCacheStorage.computeLabel(this0) + " cache", ex2);
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         PresetCacheStorage.FailedSaveTask failedSaveTask = new PresetCacheStorage.FailedSaveTask(this.file, this.compoundTag, this.this$0, continuation);
         failedSaveTask.receiver = obj;
         return failedSaveTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((PresetCacheStorage.FailedSaveTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
