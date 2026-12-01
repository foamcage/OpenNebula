package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.optionals.OptionalsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class StorageCacheStore {
   public static final StorageCacheStore INSTANCE = new StorageCacheStore();
   public static CompoundTag compoundTag;
   public static CompoundTag compoundTagPrimary;

   private File getFile() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), "storage_cache.dat");
   }

   private File getFilePrimary() {
      return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), "storage.dat");
   }

   public final Tag resolveTagForItemStack(ItemStack stack) {
      if (stack.isEmpty()) {
         return new CompoundTag();
      } else {
         RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
         Tag orNull = (Tag)OptionalsKt.getOrNull(ItemStack.CODEC.encodeStart(registryOps, stack).result());
         if (orNull == null) {
            orNull = new CompoundTag();
         }

         return orNull;
      }
   }

   public final ItemStack resolveItemStackForTag(Tag tag) {
      if (tag instanceof CompoundTag && !((CompoundTag)tag).isEmpty()) {
         RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
         ItemStack orNull = (ItemStack)OptionalsKt.getOrNull(ItemStack.CODEC.parse(registryOps, tag).result());
         if (orNull == null) {
            orNull = ItemStack.EMPTY;
         }

         return orNull;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public final StorageSnapshotState resolveStorageCache(String str) {
      StorageSnapshotState storageSnapshotState = (StorageSnapshotState)this.resolvePayloadForCompoundTag(
         this.resolveCompoundTagForFile(this.getFile(), true), str, "storage cache", ((kotlin.jvm.functions.Function1) (_a0) -> ((StorageSnapshotState.Companion)(StorageSnapshotState.COMPANION)).resolveStorageSnapshot(((CompoundTag) _a0)))
      );
      if (storageSnapshotState == null) {
         storageSnapshotState = new StorageSnapshotState();
      }

      return storageSnapshotState;
   }

   public final StoragePresetStore resolveStoragePrefs(String str) {
      StoragePresetStore storagePresetStore = (StoragePresetStore)this.resolvePayloadForCompoundTag(
         this.resolveCompoundTagForFile(this.getFilePrimary(), false), str, "storage prefs", ((kotlin.jvm.functions.Function1) (_a0) -> ((StoragePresetStore.Companion)(StoragePresetStore.COMPANION)).resolveNames(((CompoundTag) _a0)))
      );
      if (storagePresetStore == null) {
         storagePresetStore = new StoragePresetStore();
      }

      return storagePresetStore;
   }

   public final void applyLabel(String str, StorageSnapshotState storageSnapshotState) {
      if (storageSnapshotState.isEnabled() && str.length() != 0 && MinecraftAccessor.getPlayer() != null) {
         storageSnapshotState.setEnabled(false);
         this.applyFile(this.getFile(), this.resolveCompoundTagForFile(this.getFile(), true), str, storageSnapshotState.getKnown());
      }
   }

   public final void applyLabelAlt(String str, StoragePresetStore storagePresetStore) {
      if (storagePresetStore.isEnabled() && str.length() != 0 && MinecraftAccessor.getPlayer() != null) {
         storagePresetStore.setEnabled(false);
         this.applyFile(this.getFilePrimary(), this.resolveCompoundTagForFile(this.getFilePrimary(), false), str, storagePresetStore.getCompoundTag());
      }
   }

   private Object resolvePayloadForCompoundTag(CompoundTag compoundTag2, String str, String str2, Function1 callback) {
      CompoundTag orNull = (CompoundTag)OptionalsKt.getOrNull(compoundTag2.getCompound(str));
      if (orNull == null) {
         return null;
      } else {
         CompoundTag compoundTag3 = orNull;

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(callback.invoke(compoundTag3));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read the " + str2 + " of " + str, (Throwable)obj);
         }

         return KotlinResultUtils.isFailure(obj) ? null : obj;
      }
   }

   private CompoundTag resolveCompoundTagForFile(File file, boolean flag) {
      CompoundTag compoundTag2 = flag ? compoundTag : compoundTagPrimary;
      if (compoundTag2 != null) {
         return compoundTag2;
      } else {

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
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load " + file.getName(), (Throwable)obj);
         }

         CompoundTag compoundTag3 = (CompoundTag)(KotlinResultUtils.isFailure(obj) ? null : obj);
         if (compoundTag3 == null) {
            compoundTag3 = new CompoundTag();
         }

         compoundTag2 = compoundTag3;
         if (flag) {
            compoundTag = compoundTag2;
         } else {
            compoundTagPrimary = compoundTag2;
         }

         return compoundTag2;
      }
   }

   private void applyFile(File file, CompoundTag compoundTag2, String str, CompoundTag compoundTag3) {
      compoundTag2.put(str, compoundTag3);
      CompoundTag compoundTag4 = compoundTag2.copy();
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new StorageCacheStore.FailedSaveTask(file, compoundTag4, null));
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

               file2 = this.file;
               Throwable ex = KotlinResultUtils.exceptionOrNull(item);
               if (ex != null) {
                  Throwable ex2 = ex;
                  NebulaClient.INSTANCE.getLOGGER().error("Failed to save " + file2.getName(), ex2);
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         StorageCacheStore.FailedSaveTask failedSaveTask = new StorageCacheStore.FailedSaveTask(this.file, this.compoundTag, continuation);
         failedSaveTask.receiver = obj;
         return failedSaveTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((StorageCacheStore.FailedSaveTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }


}
