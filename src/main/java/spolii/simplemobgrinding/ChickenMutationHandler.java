package spolii.simplemobgrinding;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.lang.reflect.Field;

public class ChickenMutationHandler {
    public record MutationData(boolean active, int age, int maxAge, String spawnEggId) {
        public static final MutationData EMPTY = new MutationData(false, 0, 40, "");

        public static final Codec<MutationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.fieldOf("active").forGetter(MutationData::active),
                Codec.INT.fieldOf("age").forGetter(MutationData::age),
                Codec.INT.fieldOf("maxAge").forGetter(MutationData::maxAge),
                Codec.STRING.fieldOf("spawnEggId").forGetter(MutationData::spawnEggId)
        ).apply(instance, MutationData::new));

        public static final StreamCodec<ByteBuf, MutationData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, MutationData::active,
                ByteBufCodecs.VAR_INT, MutationData::age,
                ByteBufCodecs.VAR_INT, MutationData::maxAge,
                ByteBufCodecs.STRING_UTF8, MutationData::spawnEggId,
                MutationData::new
        );
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SimpleMobGrinding.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<MutationData>> MUTATION_DATA =
            ATTACHMENTS.register("chicken_mutation", () -> AttachmentType.builder(() -> MutationData.EMPTY)
                    .serialize(MutationData.CODEC)
                    .sync(MutationData.STREAM_CODEC)
                    .build());

    public static boolean isMutating(Chicken chicken) {
        return chicken.getData(MUTATION_DATA).active();
    }

    public static void startMutation(ServerLevel level, Chicken chicken, SpawnEggItem spawnEgg, int durationTicks) {
        ResourceLocation eggId = BuiltInRegistries.ITEM.getKey(spawnEgg);
        int maxTicks = Math.max(10, durationTicks);

        chicken.setNoAi(true);
        chicken.setNoGravity(true);
        chicken.setDeltaMovement(Vec3.ZERO);
        chicken.setData(MUTATION_DATA, new MutationData(true, 0, maxTicks, eggId.toString()));

        level.playSound(null, chicken.blockPosition(), SoundEvents.CHICKEN_AMBIENT,
                SoundSource.NEUTRAL, 1.0F, 1.35F);
    }

    @SubscribeEvent
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Chicken chicken)) {
            return;
        }

        MutationData data = chicken.getData(MUTATION_DATA);
        if (!data.active()) {
            return;
        }

        int nextAge = data.age() + 1;
        int maxAge = Math.max(1, data.maxAge());
        float progress = Math.min(1.0F, (float) nextAge / maxAge);

        double liftY = 0.065 * (1.0 - progress * 0.35);
        double wobbleStrength = 0.01 + (progress * 0.025);
        double wobbleX = Math.sin(nextAge * 1.4) * wobbleStrength;
        double wobbleZ = Math.cos(nextAge * 1.7) * wobbleStrength;

        chicken.setNoGravity(true);
        chicken.setDeltaMovement(Vec3.ZERO);
        chicken.move(MoverType.SELF, new Vec3(wobbleX, liftY, wobbleZ));

        if (chicken.level() instanceof ServerLevel serverLevel) {
            if (nextAge % 3 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.POOF,
                        chicken.getX(), chicken.getY() + 0.4, chicken.getZ(),
                        2, 0.14, 0.14, 0.14, 0.01);
            }

            if (nextAge >= maxAge) {
                popChicken(serverLevel, chicken, data.spawnEggId());
                return;
            }

            chicken.setData(MUTATION_DATA, new MutationData(true, nextAge, maxAge, data.spawnEggId()));
        }
    }

    private static void popChicken(ServerLevel level, Chicken chicken, String eggIdStr) {
        chicken.setData(MUTATION_DATA, MutationData.EMPTY);

        ResourceLocation eggId = ResourceLocation.tryParse(eggIdStr);
        if (eggId != null && BuiltInRegistries.ITEM.get(eggId) instanceof SpawnEggItem spawnEgg) {
            chicken.spawnAtLocation(new ItemStack(spawnEgg));
        }

        level.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                chicken.getX(), chicken.getY() + 0.45, chicken.getZ(),
                32, 0.35, 0.35, 0.35, 0.16);
        level.sendParticles(
                ParticleTypes.POOF,
                chicken.getX(), chicken.getY() + 0.45, chicken.getZ(),
                24, 0.4, 0.35, 0.4, 0.07);
        level.sendParticles(
                ParticleTypes.WITCH,
                chicken.getX(), chicken.getY() + 0.5, chicken.getZ(),
                16, 0.3, 0.3, 0.3, 0.05);

        level.playSound(null, chicken.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL, 0.55F, 0.85F);
        level.playSound(null, chicken.blockPosition(), SoundEvents.CHICKEN_HURT,
                SoundSource.NEUTRAL, 1.0F, 1.15F);
        level.playSound(null, chicken.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.NEUTRAL, 0.9F, 0.7F);

        chicken.discard();
    }

    @EventBusSubscriber(modid = SimpleMobGrinding.MODID, value = Dist.CLIENT)
    public static class ClientEvents {
        private static Field bodyField;
        private static boolean lookupFailed = false;

        private static ModelPart getTorsoPart(LivingEntityRenderer<?, ?> renderer) {
            if (!(renderer.getModel() instanceof ChickenModel<?> chickenModel) || lookupFailed) {
                return null;
            }
            try {
                if (bodyField == null) {
                    bodyField = ChickenModel.class.getDeclaredField("body");
                    bodyField.setAccessible(true);
                }
                Object value = bodyField.get(chickenModel);
                return value instanceof ModelPart part ? part : null;
            } catch (ReflectiveOperationException e) {
                lookupFailed = true;
                return null;
            }
        }

        private static void resetTorsoScale(ModelPart torso) {
            torso.xScale = 1.0F;
            torso.yScale = 1.0F;
            torso.zScale = 1.0F;
        }

        @SubscribeEvent
        public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
            if (!(event.getEntity() instanceof Chicken chicken)) {
                return;
            }

            ModelPart torso = getTorsoPart(event.getRenderer());
            if (torso == null) {
                return;
            }

            MutationData data = chicken.getData(MUTATION_DATA);
            if (!data.active()) {
                resetTorsoScale(torso);
                return;
            }

            int maxAge = Math.max(1, data.maxAge());
            float t = Math.min(1.0F, (float) data.age() / maxAge);

            float swell = (float) Math.pow(t, 1.6);
            float pulse = (float) Math.sin(t * Math.PI * 8.0) * 0.1F * t;

            torso.xScale = 1.0F + swell * 1.15F + pulse;
            torso.yScale = 1.0F + swell * 0.75F - (pulse * 0.4F);
            torso.zScale = 1.0F + swell * 1.15F + pulse;
        }

        @SubscribeEvent
        public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
            if (!(event.getEntity() instanceof Chicken)) {
                return;
            }

            ModelPart torso = getTorsoPart(event.getRenderer());
            if (torso != null) {
                resetTorsoScale(torso);
            }
        }
    }
}