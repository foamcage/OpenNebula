package zip.nebula.client.feature.combat.core;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.RenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.CombatMacroFeature;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
@Command(name = "nebula combat")
public final class CombatDebugCommand {

    public static final CombatDebugCommand INSTANCE = new CombatDebugCommand();

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "meleedebug")
    @Permission({ "nebula.dev" })
    public final void executeMeleedebug() {
        MeleeCombatStrategy.COMPANION.applyEnabled(!MeleeCombatStrategy.COMPANION.isState());
        NebulaChatLogger.processTextAlternate(CombatMacroFeature.INSTANCE.getMacroName(), "Melee spots are " + (MeleeCombatStrategy.COMPANION.isState() ? "drawn" : "hidden") + ".");
    }

    public static final CharSequence resolveText(Entity entity) {
        return resolveTextSecondary(entity);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "bestwalk")
    @Permission({ "nebula.dev" })
    public final void executeBestwalk(@Arg("entityId") int idx, @Arg("radius") Optional optional, @Arg("maxRange") Optional optional2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            Entity entity = level != null ? level.getEntity(idx) : null;
            LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
            if (!(entity instanceof LivingEntity)) {
                NebulaChatLogger.processTextSecondary(CombatMacroFeature.INSTANCE.getMacroName(), "No living entity with id " + idx + ".");
            } else {
                LivingEntity livingEntity2 = livingEntity;
                MeleeCombatStrategy meleeCombatStrategy = new MeleeCombatStrategy(null, 1, null);
                Double value2 = (Double) optional.orElse(meleeCombatStrategy.getNestedState().getOptimalRange());
                double value3 = value2 != null ? value2 : meleeCombatStrategy.getNestedState().getOptimalRange();
                Double value4 = (Double) optional2.orElse(SkyBlockItemUtils.resolveEntries(player2.getInventory().getSelectedItem()));
                Vec3 vec = meleeCombatStrategy.resolvePosition(livingEntity2, value3, value4 != null ? value4 : SkyBlockItemUtils.resolveEntries(player2.getInventory().getSelectedItem()), CombatTargetExtensions.asCombatTarget(livingEntity2));
                if (vec == null) {
                    NebulaChatLogger.processTextSecondary(CombatMacroFeature.INSTANCE.getMacroName(), "No best walk position found for entity " + idx + ".");
                } else {
                    NebulaChatLogger.processTextAlternate(CombatMacroFeature.INSTANCE.getMacroName(), "Best walk position for entity " + idx + ": " + NebulaRuntime.resolveTextEntry(vec));
                }
            }
        }
    }

    private static final String resolveTextSecondary(Entity entity) {
        String str = resolveTextEntry(EntityType.getKey(entity.getType()));
        int id = entity.getId();
        String text = resolveTextEntry(entity.getName().getString());
        String text2 = NebulaRuntime.resolveTextEntry(entity.position());
        String text3 = text;
        int idx = id;
        return str + "#" + idx + " " + text3 + " @ " + text2;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dump")
    public final void executeDump() {
        String text = this.getText();
        if (text == null) {
            NebulaChatLogger.processTextSecondary("CombatMacro", "No supported entities within 5 blocks.");
        } else {
            String str = text;
            Iterable iterable = StringsKt.lines(str);
            for (Object item : iterable) {
                String text2 = (String) item;
                NebulaChatLogger.processTextExtended(text2);
            }
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
            NebulaChatLogger.processTextInternal("Copied dump data to clipboard!");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "impactdebug")
    @Permission({ "nebula.dev" })
    public final void executeImpactdebug() {
        WitherImpactController.COMPANION.setEnabled(!WitherImpactController.COMPANION.isCompanionReady());
        NebulaChatLogger.processTextAlternate(CombatMacroFeature.INSTANCE.getMacroName(), "Wither Impact spots and landings are " + (WitherImpactController.COMPANION.isCompanionReady() ? "drawn" : "hidden") + ".");
    }

    private List resolveItems(Entity entity2, String str2) {
        float amount2 = 0.0F;
        float amount3 = 0.0F;
        boolean flag = false;
        String text = null;
        Object obj = null;
        List list;
        String text2;
        int idx;
        String text3;
        label116: {
            list = CollectionsKt.createListBuilder();
            list.add("------------------------------");
            list.add(str2 + "Type: " + resolveTextSecondaryExtra(EntityType.getKey(entity2.getType())) + " (" + resolveTextSecondaryExtra(entity2.getClass().getSimpleName()) + ")");
            idx = entity2.getId();
            text3 = resolveTextSecondaryExtra(entity2.getStringUUID());
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                text2 = NebulaRuntime.formatTextAlt(player.distanceTo(entity2));
                if (text2 != null) {
                    break label116;
                }
            }
            text2 = "unknown";
        }
        String text4 = text2;
        String text5 = text3;
        int index = idx;
        list.add(str2 + "Entity: id=" + index + ", uuid=" + text5 + ", distance=" + text4);
        String text6 = NebulaRuntime.resolveTextEntry(entity2.position());
        int blockX = entity2.getBlockX();
        int blockY = entity2.getBlockY();
        String text7 = NebulaRuntime.resolveTextEntry(entity2.getEyePosition());
        int blockZ = entity2.getBlockZ();
        int index2 = blockY;
        int index3 = blockX;
        String text8 = text6;
        list.add(str2 + "Position: " + text8 + " (block " + index3 + ", " + index2 + ", " + blockZ + "), eye=" + text7);
        String text9 = NebulaRuntime.resolveTextEntry(entity2.getDeltaMovement());
        text3 = NebulaRuntime.formatTextAlt(entity2.getYRot());
        String text10 = resolveTextSecondaryExtra(entity2.getDirection().name().toLowerCase(Locale.ROOT));
        String text11 = NebulaRuntime.formatTextAlt(entity2.getXRot());
        String text12 = text3;
        String text13 = text9;
        list.add(str2 + "Velocity: " + text13 + ", yaw=" + text12 + ", pitch=" + text11 + ", facing=" + text10);
        idx = entity2.tickCount;
        boolean isAlive = entity2.isAlive();
        boolean isRemoved = entity2.isRemoved();
        String text14 = resolveTextSecondaryExtra(entity2.getPose());
        boolean matched = entity2.onGround();
        boolean verticalCollision = entity2.verticalCollision;
        boolean horizontalCollision = entity2.horizontalCollision;
        boolean matched2 = matched;
        String text15 = text14;
        boolean matched3 = isRemoved;
        boolean matched4 = isAlive;
        int index4 = idx;
        list.add(str2 + "State: age=" + index4 + ", alive=" + matched4 + ", removed=" + matched3 + ", pose=" + text15 + ", onGround=" + matched2 + ", collision=" + horizontalCollision + "/" + verticalCollision);
        boolean isInvisible = entity2.isInvisible();
        boolean isCurrentlyGlowing = entity2.isCurrentlyGlowing();
        boolean isSilent = entity2.isSilent();
        boolean isInvulnerable = entity2.isInvulnerable();
        matched = entity2.isInWall();
        boolean isInWater = entity2.isInWater();
        int remainingFireTicks = entity2.getRemainingFireTicks();
        boolean isInLava = entity2.isInLava();
        boolean matched5 = isInWater;
        boolean matched6 = matched;
        boolean matched7 = isInvulnerable;
        boolean matched8 = isSilent;
        boolean matched9 = isCurrentlyGlowing;
        boolean matched10 = isInvisible;
        list.add(str2 + "Flags: invisible=" + matched10 + ", glowing=" + matched9 + ", silent=" + matched8 + ", invulnerable=" + matched7 + ", insideWall=" + matched6 + ", water=" + matched5 + ", lava=" + isInLava + ", fire=" + remainingFireTicks + "t");
        String text16 = NebulaRuntime.formatTextAlt(entity2.getBbWidth());
        text3 = NebulaRuntime.formatTextAlt(entity2.getBbHeight());
        String text17 = NebulaRuntime.resolveTextEntry(entity2.getBoundingBox().getMaxPosition());
        String text18 = NebulaRuntime.resolveTextEntry(entity2.getBoundingBox().getMinPosition());
        String text19 = text3;
        String text20 = text16;
        list.add(str2 + "Size: " + text20 + " x " + text19 + ", box=" + text18 + " -> " + text17);
        switch ((Object) (entity2)) {
           case Interaction _ -> {
      List list2;
      String text21;
      label108: {
                    list2 = list;
                    text21 = str2;
                    amount2 = ((Interaction) entity2).getWidth();
                    amount3 = ((Interaction) entity2).getHeight();
                    flag = ((Interaction) entity2).getResponse();
                    LivingEntity lastAttacker = ((Interaction) entity2).getLastAttacker();
                    if (lastAttacker != null) {
                        LivingEntity livingEntity = lastAttacker;
                        boolean matched11 = flag;
                        float amount4 = amount3;
                        float amount5 = amount2;
                        String text22 = resolveTextFallback(livingEntity);
                        list2 = list;
                        text21 = str2;
                        amount2 = amount5;
                        amount3 = amount4;
                        flag = matched11;
                        text14 = text22;
                        if (text22 != null) {
                            break label108;
                        }
                    }
                    text14 = "none";
                }
      label103: {
                    LivingEntity target = ((Interaction) entity2).getTarget();
                    if (target != null) {
                        LivingEntity livingEntity2 = target;
                        String text23 = text14;
                        boolean matched12 = flag;
                        float amount6 = amount3;
                        float amount7 = amount2;
                        String text24 = text21;
                        List list3 = list2;
                        String text25 = resolveTextFallback(livingEntity2);
                        list2 = list3;
                        text21 = text24;
                        amount2 = amount7;
                        amount3 = amount6;
                        flag = matched12;
                        text14 = text23;
                        text = text25;
                        if (text25 != null) {
                            break label103;
                        }
                    }
                    text = "none";
                }
      String text26 = text;
      String text27 = text14;
      boolean matched13 = flag;
      float amount8 = amount3;
      float amount9 = amount2;
      list2.add(text21 + "Interaction: width=" + amount9 + ", height=" + amount8 + ", response=" + matched13 + ", attacker=" + text27 + ", target=" + text26);
           }
           case Display.ItemDisplay _ -> {
      int index5;
      String text28;
      String text29;
      String text30;
      ItemStack stack;
      label97: {
                    stack = ((ItemDisplay) entity2).getItemStack();
                    String text31 = resolveTextSecondaryExtra(((ItemDisplay) entity2).getBillboardConstraints());
                    text3 = resolveTextSecondaryExtra(((ItemDisplay) entity2).getBrightnessOverride());
                    float viewRange = ((ItemDisplay) entity2).getViewRange();
                    float shadowRadius = ((ItemDisplay) entity2).getShadowRadius();
                    float shadowStrength = ((ItemDisplay) entity2).getShadowStrength();
                    float width = ((ItemDisplay) entity2).getWidth();
                    float height = ((ItemDisplay) entity2).getHeight();
                    int glowColorOverride = ((ItemDisplay) entity2).getGlowColorOverride();
                    int transformationInterpolationDelay = ((ItemDisplay) entity2).getTransformationInterpolationDelay();
                    int posRotInterpolationDuration = ((ItemDisplay) entity2).getPosRotInterpolationDuration();
                    int transformationInterpolationDuration = ((ItemDisplay) entity2).getTransformationInterpolationDuration();
                    int index6 = transformationInterpolationDelay;
                    int index7 = glowColorOverride;
                    float amount10 = height;
                    float amount11 = width;
                    float amount12 = shadowStrength;
                    float amount13 = shadowRadius;
                    float amount14 = viewRange;
                    String text32 = text3;
                    String text33 = text31;
                    list.add(str2 + "Display: billboard=" + text33 + ", brightness=" + text32 + ", viewRange=" + amount14 + ", shadow=" + amount13 + "/" + amount12 + ", size=" + amount11 + " x " + amount10 + ", glowColor=" + index7 + ", interpolation=" + index6 + "/" + transformationInterpolationDuration + "/" + posRotInterpolationDuration);
                    RenderState renderState = ((ItemDisplay) entity2).renderState();
                    list.add(str2 + "Transformation: " + resolveTextSecondaryExtra(renderState != null ? renderState.transformation() : null));
                    String text34 = resolveTextSecondaryExtra(stack.getItem());
                    text3 = resolveTextSecondaryExtra(SkyBlockItemUtils.resolveText(stack));
                    int count = stack.getCount();
                    text30 = resolveTextSecondaryExtra(((ItemDisplay) entity2).getItemTransform());
                    index5 = count;
                    text28 = text3;
                    text29 = text34;
                    boolean matched14 = Objects.equals(stack.getItem(), Items.PLAYER_HEAD);
                    ItemStack stack2 = matched14 ? stack : null;
                    if ((matched14 ? stack : null) != null) {
                        DataComponentMap components = stack2.getComponents();
                        if (components != null) {
                            ResolvableProfile resolvableProfile = (ResolvableProfile) components.get(DataComponents.PROFILE);
                            if (resolvableProfile != null) {
                                GameProfile gameProfile = resolvableProfile.partialProfile();
                                if (gameProfile != null) {
                                    PropertyMap propertyMap = gameProfile.properties();
                                    if (propertyMap != null) {
                                        Collection collection = propertyMap.get("textures");
                                        if (collection != null) {
                                            Property property = (Property) CollectionsKt.firstOrNull(collection);
                                            if (property != null) {
                                                obj = property.value();
                                                break label97;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    obj = null;
                }
      String text35 = resolveTextSecondaryExtra(obj);
      Object item = (Tag) DataComponentPatch.CODEC.encodeStart(MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE), stack.getComponentsPatch()).result().orElse(null);
      if (item == null) {
                    item = "<failed to encode>";
                }
      Object item2 = item;
      String text36 = text35;
      list.add(str2 + "Item display: item=" + text29 + ", id=" + text28 + ", count=" + index5 + ", transform=" + text30 + ", texture=" + text36 + ", attributes=" + item2);
           }
           case null, default -> {}
        }
        String text37 = resolveTextSecondaryExtra(entity2.getName().getString());
        text3 = resolveTextSecondaryExtra(entity2.getDisplayName().getString());
        Component customName = entity2.getCustomName();
        text2 = resolveTextSecondaryExtra(customName != null ? customName.getString() : null);
        boolean isCustomNameVisible = entity2.isCustomNameVisible();
        String text38 = text2;
        String text39 = text3;
        String text40 = text37;
        list.add(str2 + "Name: " + text40 + ", Display: " + text39 + ", Custom: " + text38 + ", customVisible=" + isCustomNameVisible);
        if (!entity2.entityTags().isEmpty()) {
            list.add(str2 + "Tags: " + KotlinStdlib.joinToString(entity2.entityTags(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) str -> CombatDebugCommand.resolveTextAlt((java.lang.String) str)), 31));
        }
        if (!entity2.getPassengers().isEmpty()) {
            list.add(str2 + "Passengers: " + KotlinStdlib.joinToString(entity2.getPassengers(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entity -> CombatDebugCommand.resolveTextAltAlt((Entity) entity)), 31));
        }
        Entity vehicle = entity2.getVehicle();
        if (vehicle != null) {
            Entity entity3 = vehicle;
            list.add(str2 + "Riding: " + resolveTextFallback(entity3));
        }
        return CollectionsKt.build(list);
    }

    public static final CharSequence resolveTextAlt(String str) {
        return resolveTextSecondaryExtra(str);
    }

    public static final CharSequence resolveTextExtra(AttributeInstance attributeInstance) {
        return resolveTextEntry((KotlinStdlib.replaceString(attributeInstance.getAttribute().unwrapKey().toString(), "Optional[ResourceKey[minecraft:attribute / minecraft:", "", false, 4)).replace("]]", "")) + "=" + attributeInstance.getValue();
    }

    private List resolveItemsAlt(LivingEntity livingEntity, String str2) {
        String text = null;
        String text2 = null;
        int idx = 0;
        String text3 = null;
        List list;
        String text4;
        int index;
        String text5;
        label209: {
            list = CollectionsKt.createListBuilder();
            list.add("------------------------------");
            list.add(str2 + "Type: " + resolveTextEntry(EntityType.getKey(livingEntity.getType())) + " (" + resolveTextEntry(livingEntity.getClass().getSimpleName()) + ")");
            index = livingEntity.getId();
            text5 = resolveTextEntry(livingEntity.getStringUUID());
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                text4 = NebulaRuntime.formatTextAlt(player.distanceTo(livingEntity));
                if (text4 != null) {
                    break label209;
                }
            }
            text4 = "unknown";
        }
        List list2;
        String text6;
        label204: {
            String text7 = text4;
            String text8 = text5;
            int index2 = index;
            list.add(str2 + "Entity: id=" + index2 + ", uuid=" + text8 + ", distance=" + text7);
            String text9 = NebulaRuntime.resolveTextEntry(livingEntity.position());
            int blockX = livingEntity.getBlockX();
            int blockY = livingEntity.getBlockY();
            String text10 = NebulaRuntime.resolveTextEntry(livingEntity.getEyePosition());
            int blockZ = livingEntity.getBlockZ();
            int index3 = blockY;
            int index4 = blockX;
            String text11 = text9;
            list.add(str2 + "Position: " + text11 + " (block " + index4 + ", " + index3 + ", " + blockZ + "), eye=" + text10);
            String text12 = NebulaRuntime.resolveTextEntry(livingEntity.getDeltaMovement());
            text5 = NebulaRuntime.formatTextAlt(livingEntity.getYRot());
            text4 = NebulaRuntime.formatTextAlt(livingEntity.getXRot());
            String text13 = NebulaRuntime.formatTextAlt(livingEntity.yHeadRot);
            String text14 = NebulaRuntime.formatTextAlt(livingEntity.yBodyRot);
            String text15 = resolveTextEntry(livingEntity.getDirection().name().toLowerCase(Locale.ROOT));
            String text16 = text14;
            String text17 = text13;
            String text18 = text4;
            String text19 = text5;
            String text20 = text12;
            list.add(str2 + "Velocity: " + text20 + ", yaw=" + text19 + ", pitch=" + text18 + ", head=" + text17 + ", body=" + text16 + ", facing=" + text15);
            index = livingEntity.tickCount;
            boolean isAlive = livingEntity.isAlive();
            boolean isDeadOrDying = livingEntity.isDeadOrDying();
            boolean isRemoved = livingEntity.isRemoved();
            boolean isBaby = livingEntity.isBaby();
            boolean isSleeping = livingEntity.isSleeping();
            String text21 = resolveTextEntry(livingEntity.getPose());
            int index5 = ((livingEntity.onGround()) ? 1 : 0);
            boolean verticalCollision = livingEntity.verticalCollision;
            boolean horizontalCollision = livingEntity.horizontalCollision;
            boolean flag = ((index5) != 0);
            String text22 = text21;
            boolean matched = isSleeping;
            boolean matched2 = isBaby;
            boolean matched3 = isRemoved;
            boolean matched4 = isDeadOrDying;
            boolean matched5 = isAlive;
            int index6 = index;
            list.add(str2 + "State: age=" + index6 + ", alive=" + matched5 + ", dead=" + matched4 + ", removed=" + matched3 + ", baby=" + matched2 + ", sleeping=" + matched + ", pose=" + text22 + ", onGround=" + flag + ", collision=" + horizontalCollision + "/" + verticalCollision);
            boolean isInvisible = livingEntity.isInvisible();
            boolean isCurrentlyGlowing = livingEntity.isCurrentlyGlowing();
            boolean isSilent = livingEntity.isSilent();
            boolean isInvulnerable = livingEntity.isInvulnerable();
            boolean isInWall = livingEntity.isInWall();
            isSleeping = livingEntity.isInWater();
            boolean isInLava = livingEntity.isInLava();
            index5 = livingEntity.getRemainingFireTicks();
            int ticksFrozen = livingEntity.getTicksFrozen();
            int maxAirSupply = livingEntity.getMaxAirSupply();
            int airSupply = livingEntity.getAirSupply();
            int index7 = ticksFrozen;
            int index8 = index5;
            boolean matched6 = isInLava;
            boolean matched7 = isSleeping;
            boolean matched8 = isInWall;
            boolean matched9 = isInvulnerable;
            boolean matched10 = isSilent;
            boolean matched11 = isCurrentlyGlowing;
            boolean matched12 = isInvisible;
            list.add(str2 + "Flags: invisible=" + matched12 + ", glowing=" + matched11 + ", silent=" + matched10 + ", invulnerable=" + matched9 + ", insideWall=" + matched8 + ", water=" + matched7 + ", lava=" + matched6 + ", fire=" + index8 + "t, frozen=" + index7 + "t, air=" + airSupply + "/" + maxAirSupply);
            isInvisible = livingEntity.isSprinting();
            boolean isShiftKeyDown = livingEntity.isShiftKeyDown();
            boolean isSwimming = livingEntity.isSwimming();
            boolean matched13 = livingEntity.onClimbable();
            boolean isAutoSpinAttack = livingEntity.isAutoSpinAttack();
            boolean isFallFlying = livingEntity.isFallFlying();
            boolean matched14 = matched13;
            boolean matched15 = isSwimming;
            boolean matched16 = isShiftKeyDown;
            boolean matched17 = isInvisible;
            list.add(str2 + "Movement: sprinting=" + matched17 + ", sneaking=" + matched16 + ", swimming=" + matched15 + ", climbing=" + matched14 + ", gliding=" + isFallFlying + ", usingRiptide=" + isAutoSpinAttack);
            String text23 = NebulaRuntime.formatTextAlt(livingEntity.getBbWidth());
            text5 = NebulaRuntime.formatTextAlt(livingEntity.getBbHeight());
            text4 = NebulaRuntime.formatTextAlt(livingEntity.getEyeHeight());
            String text24 = NebulaRuntime.resolveTextEntry(livingEntity.getBoundingBox().getMaxPosition());
            String text25 = NebulaRuntime.resolveTextEntry(livingEntity.getBoundingBox().getMinPosition());
            String text26 = text4;
            String text27 = text5;
            String text28 = text23;
            list.add(str2 + "Size: " + text28 + " x " + text27 + ", eyeHeight=" + text26 + ", box=" + text25 + " -> " + text24);
            float health = livingEntity.getHealth();
            double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
            double value2 = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
            float absorptionAmount = livingEntity.getAbsorptionAmount();
            int armorValue = livingEntity.getArmorValue();
            float maxAbsorption = livingEntity.getMaxAbsorption();
            float amount2 = absorptionAmount;
            double value3 = value2;
            double value4 = value;
            float amount3 = health;
            list.add(str2 + "Health: " + amount3 + " / " + value4 + " (Max Health with mayor: " + value3 + "), absorption=" + amount2 + "/" + maxAbsorption + ", armor=" + armorValue);
            list2 = list;
            text6 = str2;
            LivingEntity lastHurtByMob = livingEntity.getLastHurtByMob();
            if (lastHurtByMob != null) {
                LivingEntity livingEntity2 = lastHurtByMob;
                String text29 = resolveTextSecondary(livingEntity2);
                list2 = list;
                text6 = str2;
                text = text29;
                if (text29 != null) {
                    break label204;
                }
            }
            text = "none";
        }
        label199: {
            LivingEntity lastHurtMob = livingEntity.getLastHurtMob();
            if (lastHurtMob != null) {
                LivingEntity livingEntity3 = lastHurtMob;
                String text30 = text;
                String text31 = text6;
                List list3 = list2;
                String text32 = resolveTextSecondary(livingEntity3);
                list2 = list3;
                text6 = text31;
                text = text30;
                text5 = text32;
                if (text32 != null) {
                    break label199;
                }
            }
            text5 = "none";
        }
        int hurtTime = livingEntity.hurtTime;
        int deathTime = livingEntity.deathTime;
        int stingerCount = livingEntity.getStingerCount();
        int arrowCount = livingEntity.getArrowCount();
        int index9 = deathTime;
        int index10 = hurtTime;
        String text33 = text5;
        String text34 = text;
        list2.add(text6 + "Combat: attacker=" + text34 + ", attacking=" + text33 + ", hurtTime=" + index10 + ", deathTime=" + index9 + ", arrows=" + arrowCount + ", stingers=" + stingerCount);
        Iterable enumEntries = CombatDebugCommand.Entry.enumEntries;
        Collection list4 = new ArrayList();
        for (Object item : enumEntries) {
            EquipmentSlot equipmentSlot = (EquipmentSlot) item;
            String text35 = resolveText(livingEntity, equipmentSlot);
            String text36;
            if (text35 != null) {
                String text37 = text35;
                text36 = equipmentSlot.name().toLowerCase(Locale.ROOT) + "=" + text37;
            } else {
                text36 = null;
            }
            if (text36 != null) {
                String text38 = text36;
                list4.add(text38);
            }
        }
        List list5 = (List) list4;
        list2 = list;
        text6 = str2;
        Collection collection = list5;
        Collection collection2;
        if (collection.isEmpty()) {
            list5 = null;
            list2 = list;
            text6 = str2;
            collection2 = list5;
        } else {
            collection2 = collection;
        }
        label187: {
            List list6 = (List) collection2;
            if ((List) collection2 != null) {
                text2 = KotlinStdlib.joinToString(list6, null, null, null, 0, null, null, 63);
                if (text2 != null) {
                    break label187;
                }
            }
            text2 = "none";
        }
        list2.add(text6 + "Equipment: " + text2);
        boolean isUsingItem = livingEntity.isUsingItem();
        text5 = livingEntity.isUsingItem() ? resolveTextEntry(livingEntity.getUsedItemHand()) : "none";
        text4 = resolveTextEntry(livingEntity.getUseItem().getItem());
        boolean isBlocking = livingEntity.isBlocking();
        int ticksUsingItem = livingEntity.getTicksUsingItem();
        String text39 = text4;
        String text40 = text5;
        boolean matched18 = isUsingItem;
        list.add(str2 + "Active item: using=" + matched18 + ", hand=" + text40 + ", item=" + text39 + ", useTime=" + ticksUsingItem + ", blocking=" + isBlocking);
        list2 = list;
        text6 = str2;
        CharSequence formatted = KotlinStdlib.joinToString(livingEntity.getActiveEffects(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) mobEffectInstance -> CombatDebugCommand.resolveEffectMinecraft((MobEffectInstance) mobEffectInstance)), 31);
        Object obj;
        if (StringsKt.isBlank(formatted)) {
            String text41 = "none";
            list2 = list;
            text6 = str2;
            obj = text41;
        } else {
            obj = formatted;
        }
        list2.add(text6 + "Status effects: " + obj);
        list2 = list;
        text6 = str2;
        formatted = KotlinStdlib.joinToString(livingEntity.getAttributes().getAttributesToSync(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) attributeInstance -> CombatDebugCommand.resolveTextExtra((AttributeInstance) attributeInstance)), 31);
        Object item2;
        if (StringsKt.isBlank(formatted)) {
            String text42 = "none";
            list2 = list;
            text6 = str2;
            item2 = text42;
        } else {
            item2 = formatted;
        }
        list2.add(text6 + "Attributes: " + item2);
        if (livingEntity instanceof Player) {
            String text43;
            String text44;
            label178: {
                isUsingItem = MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity);
                idx = ((Player) livingEntity).getUUID().version();
                text4 = resolveTextEntry(((Player) livingEntity).gameMode());
                deathTime = ((Player) livingEntity).getScore();
                PlayerTeam team = ((Player) livingEntity).getTeam();
                text43 = resolveTextEntry(team != null ? team.getName() : null);
                PropertyMap propertyMap = ((Player) livingEntity).getGameProfile().properties();
                if (propertyMap != null) {
                    Collection collection3 = propertyMap.get("textures");
                    if (collection3 != null) {
                        Property property = (Property) CollectionsKt.firstOrNull(collection3);
                        if (property != null) {
                            text44 = property.value();
                            break label178;
                        }
                    }
                }
                text44 = null;
            }
            String text45 = resolveTextEntry(text44);
            String text46 = text43;
            int index11 = deathTime;
            String text47 = text4;
            int index12 = idx;
            boolean matched19 = isUsingItem;
            list.add(str2 + "Player: real=" + matched19 + ", uuidVersion=" + index12 + ", gameMode=" + text47 + ", score=" + index11 + ", team=" + text46 + ", Skin Texture: " + text45);
        }
        if (livingEntity instanceof Mob) {
            label170: {
                list2 = list;
                text6 = str2;
                LivingEntity target = ((Mob) livingEntity).getTarget();
                if (target != null) {
                    LivingEntity livingEntity4 = target;
                    String text48 = resolveTextSecondary(livingEntity4);
                    list2 = list;
                    text6 = str2;
                    text3 = text48;
                    if (text48 != null) {
                        break label170;
                    }
                }
                text3 = "none";
            }
            boolean isNoAi = ((Mob) livingEntity).isNoAi();
            boolean isAggressive = ((Mob) livingEntity).isAggressive();
            boolean isLeftHanded = ((Mob) livingEntity).isLeftHanded();
            boolean matched20 = ((Mob) livingEntity).canPickUpLoot();
            boolean matched21 = ((Mob) livingEntity).getLeashData() != null;
            boolean isPersistenceRequired = ((Mob) livingEntity).isPersistenceRequired();
            boolean matched22 = matched20;
            boolean matched23 = isLeftHanded;
            boolean matched24 = isAggressive;
            boolean matched25 = isNoAi;
            String text49 = text3;
            list2.add(text6 + "Mob: target=" + text49 + ", noAI=" + matched25 + ", attacking=" + matched24 + ", leftHanded=" + matched23 + ", canPickUpLoot=" + matched22 + ", persistent=" + isPersistenceRequired + ", leashed=" + matched21);
        }
        switch ((Object) (livingEntity)) {
           case Creeper _ -> {
      list.add(str2 + "Creeper: charged=" + ((Creeper) livingEntity).isPowered());
           }
           case TropicalFish _ -> {
      String text50 = resolveTextEntry(((TropicalFish) livingEntity).getPattern());
      String text51 = resolveTextEntry(((TropicalFish) livingEntity).getPatternColor());
      String text52 = resolveTextEntry(((TropicalFish) livingEntity).getBaseColor());
      String text53 = text50;
      list.add(str2 + "Tropical fish: pattern=" + text53 + ", baseColor=" + text52 + ", patternColor=" + text51);
           }
           case Sheep _ -> {
      list.add(str2 + "Sheep: color=" + resolveTextEntry(((Sheep) livingEntity).getColor()) + ", sheared=" + ((Sheep) livingEntity).isSheared());
           }
           case Cat _ -> {
      String text54 = resolveTextEntry(((Cat) livingEntity).getVariant());
      text5 = resolveTextEntry(((Cat) livingEntity).getCollarColor());
      boolean isLying = ((Cat) livingEntity).isLying();
      String text55 = text5;
      String text56 = text54;
      list.add(str2 + "Cat: variant=" + text56 + ", collarColor=" + text55 + ", lying=" + isLying);
           }
           case Shulker _ -> {
      list.add(str2 + "Shulker: color=" + resolveTextEntry(((Shulker) livingEntity).getColor()) + ", variant=" + resolveTextEntry(((Shulker) livingEntity).getVariant()));
           }
           case Axolotl _ -> {
      list.add(str2 + "Axolotl: variant=" + resolveTextEntry(((Axolotl) livingEntity).getVariant()) + ", playingDead=" + ((Axolotl) livingEntity).isPlayingDead());
           }
           case Parrot _ -> {
      list.add(str2 + "Parrot: variant=" + resolveTextEntry(((Parrot) livingEntity).getVariant()));
           }
           case Rabbit _ -> {
      list.add(str2 + "Rabbit: variant=" + resolveTextEntry(((Rabbit) livingEntity).getVariant()));
           }
           case ArmorStand _ -> {
      isUsingItem = ((ArmorStand) livingEntity).isMarker();
      boolean isSmall = ((ArmorStand) livingEntity).isSmall();
      boolean matched26 = ((ArmorStand) livingEntity).showBasePlate();
      boolean matched27 = ((ArmorStand) livingEntity).showArms();
      boolean matched28 = isSmall;
      boolean matched29 = isUsingItem;
      list.add(str2 + "Armor stand flags: marker=" + matched29 + ", small=" + matched28 + ", arms=" + matched27 + ", basePlate=" + matched26);
           }
           case null, default -> {}
        }
        String text57 = resolveTextEntry(livingEntity.getName().getString());
        text5 = resolveTextEntry(livingEntity.getDisplayName().getString());
        Component customName = livingEntity.getCustomName();
        text4 = resolveTextEntry(customName != null ? customName.getString() : null);
        boolean isCustomNameVisible = livingEntity.isCustomNameVisible();
        String text58 = text4;
        String text59 = text5;
        String text60 = text57;
        list.add(str2 + "Name: " + text60 + ", Display: " + text59 + ", Custom: " + text58 + ", customVisible=" + isCustomNameVisible);
        if (!livingEntity.entityTags().isEmpty()) {
            list.add(str2 + "Tags: " + KotlinStdlib.joinToString(livingEntity.entityTags(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) str -> CombatDebugCommand.resolveTextSecondaryAlt((java.lang.String) str)), 31));
        }
        if (!livingEntity.getPassengers().isEmpty()) {
            list.add(str2 + "Passengers: " + KotlinStdlib.joinToString(livingEntity.getPassengers(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entity -> CombatDebugCommand.resolveText((Entity) entity)), 31));
        }
        ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(livingEntity);
        if (armorStand != null) {
            ArmorStand armorStand2 = armorStand;
            Component customName2 = armorStand2.getCustomName();
            list.add(str2 + "Armor stand: " + resolveTextEntry(customName2 != null ? customName2.getString() : null));
        }
        Entity vehicle = livingEntity.getVehicle();
        if (vehicle != null) {
            Entity entity2 = vehicle;
            list.add(str2 + "Riding: " + resolveTextEntry(entity2.getClass().getSimpleName()));
            List list7 = entity2 instanceof LivingEntity ? INSTANCE.resolveItemsAlt(entity2 instanceof LivingEntity ? (LivingEntity) entity2 : null, str2 + "  ") : null;
            if (list7 == null) {
                list7 = CollectionsKt.emptyList();
            }
            list.addAll(list7);
        }
        return CollectionsKt.build(list);
    }

    public static final CharSequence resolveTextSecondaryAlt(String str) {
        return resolveTextEntry(str);
    }

    private static final String resolveTextEntry(Object obj) {
        if (obj != null) {
            String str = obj.toString();
            if (str != null) {
                String text = str;
                str = "`" + text + "`";
                if ("`" + text + "`" != null) {
                    return str;
                }
            }
        }
        return "null";
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "revealarmorstands")
    public final void executeRevealarmorstands() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        double value = 5.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, CombatDebugCommand.ActionCallback.INSTANCE), new CombatDebugCommand.FallbackActionCallback(vec, value)));
        if (list.isEmpty()) {
            NebulaChatLogger.processTextSecondary(CombatMacroFeature.INSTANCE.getMacroName(), "No armor stands within 5 blocks.");
        } else {
            NebulaChatLogger.processTextAlternate("Found " + list.size() + " armor stand(s):");
            Iterable iterable = list;
            for (Object item : iterable) {
                ArmorStand armorStand = (ArmorStand) item;
                armorStand.setInvisible(false);
                NebulaChatLogger.processTextAlternate("  " + armorStand.getDisplayName().getString());
            }
        }
    }

    public static List invokeWithDefaults(CombatDebugCommand combatDebugCommand, Entity entity, String str, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = "";
        }
        return combatDebugCommand.resolveItems(entity, str);
    }

    private static final String resolveText(LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        ItemStack itemBySlot = livingEntity.getItemBySlot(equipmentSlot);
        String str = itemBySlot.getItem().toString();
        String text = !Objects.equals(str, "minecraft:air") ? str : null;
        if (text == null) {
            return null;
        } else {
            String text2;
            label47: {
                String text3 = text;
                str = SkyBlockItemUtils.resolveText(itemBySlot);
                String text4 = str.length() > 0 ? str : null;
                text = resolveTextEntry(text3);
                if (text4 != null) {
                    String text5 = text;
                    text2 = " (" + resolveTextEntry(text4) + ")";
                    text = text5;
                    if (text2 != null) {
                        break label47;
                    }
                }
                text2 = "";
            }
            String text6 = itemBySlot.getCount() > 1 ? " x" + itemBySlot.getCount() : "";
            Object obj = (Tag) DataComponentPatch.CODEC.encodeStart(MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE), itemBySlot.getComponentsPatch()).result().orElse(null);
            if (obj == null) {
                obj = "<failed to encode>";
            }
            return text + text2 + text6 + ", attributes=" + obj;
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "spots")
    @Permission({ "nebula.dev" })
    public final void executeSpots(@Arg("entityId") int idx) {
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity entity = level != null ? level.getEntity(idx) : null;
        LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
        if (!(entity instanceof LivingEntity)) {
            NebulaChatLogger.processTextSecondary(CombatMacroFeature.INSTANCE.getMacroName(), "No living entity with id " + idx + ".");
        } else {
            LivingEntity livingEntity2 = livingEntity;
            List list = new MeleeCombatStrategy(null, 1, null).resolveItems(livingEntity2);
            Iterable iterable = list;
            for (Object item : iterable) {
                String str = (String) item;
                NebulaChatLogger.processTextExtended(str);
            }
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(KotlinStringUtils.joinToString(list, "\n"));
            NebulaChatLogger.processTextAlternate(CombatMacroFeature.INSTANCE.getMacroName(), "Copied the melee spots of entity " + idx + " to the clipboard.");
        }
    }

    public static final CharSequence resolveEffectMinecraft(MobEffectInstance mobEffectInstance) {
        return resolveTextEntry(StringsKt.removePrefix(mobEffectInstance.getDescriptionId(), "effect.minecraft.")) + " " + (mobEffectInstance.getAmplifier() + 1) + " (" + (mobEffectInstance.isInfiniteDuration() ? "infinite" : mobEffectInstance.getDuration() + "t") + ")";
    }

    public static final CharSequence resolveTextAltAlt(Entity entity) {
        return resolveTextFallback(entity);
    }

    public final String getText() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value = 5.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Collection collection = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, CombatDebugCommand.AltActionCallback.INSTANCE), new CombatDebugCommand.SecondaryActionCallback(vec, value)), ((kotlin.jvm.functions.Function1) entity -> CombatDebugCommand.canHandleLocalPlayer(player2, (Entity) entity))));
            if (collection.isEmpty()) {
                return null;
            } else {
                Iterable iterable = collection;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    Entity entity2 = (Entity) item;
                    Iterable iterable2 = entity2 instanceof LivingEntity ? invokeWithDefaultsAlt(INSTANCE, (LivingEntity) entity2, null, 1, null) : invokeWithDefaults(INSTANCE, entity2, null, 1, null);
                    CollectionsKt.addAll(list, iterable2);
                }
                return KotlinStringUtils.joinToString((List) list, "\n");
            }
        }
    }

    public static List invokeWithDefaultsAlt(CombatDebugCommand combatDebugCommand, LivingEntity livingEntity, String str, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = "";
        }
        return combatDebugCommand.resolveItemsAlt(livingEntity, str);
    }

    public static final boolean canHandleLocalPlayer(LocalPlayer player, Entity entity) {
        return !Objects.equals(entity, player) && (entity instanceof LivingEntity || entity instanceof Interaction || entity instanceof ItemDisplay);
    }

    private static final String resolveTextFallback(Entity entity) {
        String str = resolveTextSecondaryExtra(EntityType.getKey(entity.getType()));
        int id = entity.getId();
        String text = resolveTextSecondaryExtra(entity.getName().getString());
        String text2 = NebulaRuntime.resolveTextEntry(entity.position());
        String text3 = text;
        int idx = id;
        return str + "#" + idx + " " + text3 + " @ " + text2;
    }

    private static final String resolveTextSecondaryExtra(Object obj) {
        if (obj != null) {
            String str = obj.toString();
            if (str != null) {
                String text = str;
                str = "`" + text + "`";
                if ("`" + text + "`" != null) {
                    return str;
                }
            }
        }
        return "null";
    }

    public static final class Entry {

        public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(EquipmentSlot.values());
    }

    public static final class ActionCallback implements Function1 {

        public static final CombatDebugCommand.ActionCallback INSTANCE = new CombatDebugCommand.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public SecondaryActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }

    public static final class AltActionCallback implements Function1 {

        public static final CombatDebugCommand.AltActionCallback INSTANCE = new CombatDebugCommand.AltActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof Entity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class FallbackActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public FallbackActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }
}
