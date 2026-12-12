package com.example.nightterror;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

/** Сюжетные сцены: интро, вход в хижину, финал дневника. */
public class StoryEvents {
    private static final String INTRO = "nightterror_intro_done";
    private static final String CABIN = "nightterror_cabin_seen";
    private static final String[] KEYS = {INTRO, CABIN, JournalItem.TAG};

    private static final TagKey<Structure> CABIN_TAG =
            TagKey.create(Registries.STRUCTURE, new ResourceLocation(NightTerror.MODID, "cabin"));

    /** Сцена 1: первое появление в мире. */
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(INTRO)) return;
        data.putBoolean(INTRO, true);

        title(player, "story.nightterror.intro_title", "story.nightterror.intro_subtitle");
        player.sendSystemMessage(Component.translatable("story.nightterror.intro_hint")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        player.playNotifySound(SoundEvents.WARDEN_NEARBY_CLOSE, SoundSource.AMBIENT, 1.0F, 0.7F);
    }

    /** Сцена 2: первый вход в заброшенную хижину. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 40 != 0) return;

        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(CABIN)) return;

        ServerLevel level = player.serverLevel();
        StructureStart start = level.structureManager().getStructureWithPieceAt(player.blockPosition(), CABIN_TAG);
        if (start.isValid()) {
            data.putBoolean(CABIN, true);
            level.playSound(null, player.blockPosition(), SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundSource.BLOCKS, 1.0F, 0.6F);
            player.playNotifySound(SoundEvents.ENDERMAN_STARE, SoundSource.AMBIENT, 0.8F, 0.6F);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            player.displayClientMessage(Component.translatable("story.nightterror.cabin_enter")
                    .withStyle(ChatFormatting.DARK_RED), true);
        }
    }

    /** Прогресс истории не пропадает после смерти. */
    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData();
        CompoundTag fresh = event.getEntity().getPersistentData();
        for (String key : KEYS) {
            if (old.contains(key)) {
                fresh.put(key, old.get(key).copy());
            }
        }
    }

    /** Сцена 3: последняя страница дневника. Тьма, сердцебиение и сталкер совсем рядом. */
    public static void finale(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
        player.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F, 0.7F);
        player.playNotifySound(SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 1.0F, 0.5F);
        title(player, "story.nightterror.finale_title", "story.nightterror.finale_subtitle");

        for (int i = 0; i < 8; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            BlockPos spot = HorrorEvents.findSpot(level,
                    player.getX() + Math.cos(angle) * 8.0D,
                    player.getZ() + Math.sin(angle) * 8.0D,
                    player.blockPosition().getY());
            if (spot == null) continue;

            StalkerEntity stalker = ModEntities.STALKER.get().create(level);
            if (stalker == null) return;
            stalker.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            stalker.setTarget(player);
            level.addFreshEntity(stalker);
            return;
        }
    }

    private static void title(ServerPlayer player, String titleKey, String subtitleKey) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 70, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.translatable(subtitleKey).withStyle(ChatFormatting.GRAY)));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.translatable(titleKey).withStyle(ChatFormatting.DARK_RED)));
    }
}
