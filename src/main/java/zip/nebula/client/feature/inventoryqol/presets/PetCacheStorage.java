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
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.pets.PetCacheModel;
import zip.nebula.client.feature.inventoryqol.pets.PetPrefs;
public final class PetCacheStorage {
   public static final PetCacheStorage INSTANCE = new PetCacheStorage();
   public static CompoundTag compoundTag;

   private CompoundTag getCompoundTag() {
      CompoundTag compoundTag2 = compoundTag;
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
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load the pet cache", (Throwable)obj);
         }

         CompoundTag compoundTag3 = (CompoundTag)(KotlinResultUtils.isFailure(obj) ? null : obj);
         if (compoundTag3 == null) {
            compoundTag3 = new CompoundTag();
         }

         CompoundTag compoundTag4 = compoundTag3;
         compoundTag = compoundTag4;
         return compoundTag4;
      }
   }

   public final PetPrefs getPetPrefs() {

      Object petCacheStorage;
      try {
         petCacheStorage = this;
         File filePrimary = ((PetCacheStorage) petCacheStorage).getFilePrimary();
         PetPrefs petPrefs;
         if (filePrimary.exists()) {
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(filePrimary, null, 1);
            json.getSerializersModule();
            petPrefs = (PetPrefs)json.decodeFromString(PetPrefs.COMPANION.getKSerializer(), str);
         } else {
            petPrefs = new PetPrefs(null, null, 3, null);
         }

         petCacheStorage = KotlinResultUtils.of(petPrefs);
      } catch (Throwable throwable) {
         petCacheStorage = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Object ex = KotlinResultUtils.exceptionOrNull(petCacheStorage);
      if (ex == null) {
         ex = ((petCacheStorage));
      } else {
         Throwable ex2 = ((Throwable) ex);
         NebulaClient.INSTANCE.getLOGGER().error("Failed to load pet prefs", ex2);
         ex = ((new PetPrefs(null, null, 3, null)));
      }

      return (PetPrefs)(ex);
   }

   public final void applyPetPrefs(PetPrefs petPrefs) {

      Object petCacheStorage;
      try {
         petCacheStorage = this;
         File filePrimary = ((PetCacheStorage) petCacheStorage).getFilePrimary();
         filePrimary.getParentFile().mkdirs();
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         KotlinStdlib.writeText(filePrimary, json.encodeToString(PetPrefs.COMPANION.getKSerializer(), petPrefs), null, 2);
         petCacheStorage = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         petCacheStorage = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(petCacheStorage);
      if (ex != null) {
         Throwable ex2 = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to save pet prefs", ex2);
      }
   }

   public final void applyLabel(String str, PetCacheModel petCacheModel) {
      if (petCacheModel.isEnabled() && str.length() != 0 && MinecraftAccessor.getPlayer() != null) {
         petCacheModel.setEnabled(false);
         CompoundTag compoundTag2 = this.getCompoundTag();
         compoundTag2.put(str, petCacheModel.getCompoundTag());
         CompoundTag compoundTag3 = compoundTag2.copy();
         File file = this.getFile();
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PetCacheStorage.FailedSaveTask(file, compoundTag3, null));
      }
   }

   private File getFile() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), "pets_cache.dat");
   }

   private File getFilePrimary() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), "pets.json");
   }

   public final PetCacheModel resolvePetCacheModelForLabel(String str) {
      Object orNull = OptionalsKt.getOrNull(this.getCompoundTag().getCompound(str));
      if (orNull == null) {
         return new PetCacheModel();
      } else {
         CompoundTag compoundTag2 = ((CompoundTag) orNull);

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(PetCacheModel.COMPANION.computePetCacheModel(compoundTag2));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read the pet cache of " + str, (Throwable)obj);
         }

         if (KotlinResultUtils.exceptionOrNull(obj) == null) {
            orNull = obj;
         } else {
            orNull = ((new PetCacheModel()));
         }

         return (PetCacheModel)(orNull);
      }
   }

   public static final class FailedSaveTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final File file;
      public final CompoundTag compoundTag;

      public FailedSaveTask(File file2, CompoundTag compoundTag2, Continuation continuation) {
         super(2, continuation);
         this.file = file2;
         this.compoundTag = compoundTag2;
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

               Throwable ex = KotlinResultUtils.exceptionOrNull(item);
               if (ex != null) {
                  Throwable ex2 = ex;
                  NebulaClient.INSTANCE.getLOGGER().error("Failed to save the pet cache", ex2);
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         PetCacheStorage.FailedSaveTask failedSaveTask = new PetCacheStorage.FailedSaveTask(this.file, this.compoundTag, continuation);
         failedSaveTask.receiver = obj;
         return failedSaveTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((PetCacheStorage.FailedSaveTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
