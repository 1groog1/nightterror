package com.example.nightterror;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

/** Атмосфера: жуткие звуки в темноте и появление сталкера за спиной игрока. */
public class HorrorEvents {

    private static final SoundEvent[] SCARES = {
            SoundEvents.ENDERMAN_STARE,
            SoundEvents.WARDEN_HEARTBEAT,
            SoundEvents.WARDEN_NEARBY_CLOSE,
            SoundEvents.ZOMBIE_AMBIENT
    };

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 100 != 0) return; // раз в 5 секунд
        if (player.isCreative() || player.isSpectator()) return;

        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return;

        BlockPos pos = player.blockPosition();
        if (level.getMaxLocalRawBrightness(pos) > 7) return; // только в темноте

        RandomSource rnd = level.random;

        if (rnd.nextFloat() < 0.15F) {
            SoundEvent sound = SCARES[rnd.nextInt(SCARES.length)];
            player.playNotifySound(sound, SoundSource.AMBIENT, 0.8F, 0.6F + rnd.nextFloat() * 0.3F);
        }

        boolean nightOrDeep = level.isNight() || pos.getY() < 40;
        if (nightOrDeep && rnd.nextFloat() < 0.08F) {
            spawnStalkerBehind(level, player, rnd);
        }
    }

    private static void spawnStalkerBehind(ServerLevel level, ServerPlayer player, RandomSource rnd) {
        // Не больше одного сталкера рядом с игроком.
        if (!level.getEntitiesOfClass(StalkerEntity.class, player.getBoundingBox().inflate(64.0D)).isEmpty()) {
            return;
        }

        double dist = 20.0D + rnd.nextInt(9);
        double base = Math.toRadians(player.getYRot()) + Math.PI + (rnd.nextDouble() - 0.5D) * 1.6D;
        double x = player.getX() - Math.sin(base) * dist;
        double z = player.getZ() + Math.cos(base) * dist;

        BlockPos spot = findSpot(level, x, z, player.blockPosition().getY());
        if (spot == null || level.getMaxLocalRawBrightness(spot) > 7) return;

        StalkerEntity stalker = ModEntities.STALKER.get().create(level);
        if (stalker == null) return;
        stalker.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, rnd.nextFloat() * 360.0F, 0.0F);
        stalker.setTarget(player);
        level.addFreshEntity(stalker);
    }

    /** Ищет рядом с высотой игрока клетку: твёрдый пол и два свободных блока над ним. */
    static BlockPos findSpot(ServerLevel level, double x, double z, int baseY) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), baseY + 4, Mth.floor(z));
        for (int i = 0; i < 12; i++) {
            boolean freeSpace = level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir();
            BlockPos below = p.below();
            boolean solidFloor = level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
            if (freeSpace && solidFloor) {
                return p.immutable();
            }
            p.move(Direction.DOWN);
        }
        return null;
    }
}
