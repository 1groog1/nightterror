package com.example.nightterror;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Старый дневник: каждое использование открывает следующую страницу истории. */
public class JournalItem extends Item {
    public static final int PAGES = 6;
    public static final String TAG = "nightterror_journal_page";

    public JournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            CompoundTag data = player.getPersistentData();
            int page = data.getInt(TAG) % PAGES;

            player.sendSystemMessage(Component.translatable("journal.nightterror.header", page + 1, PAGES)
                    .withStyle(ChatFormatting.DARK_GRAY));
            player.sendSystemMessage(Component.translatable("journal.nightterror.page_" + page)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN,
                    SoundSource.PLAYERS, 1.0F, 0.8F);

            data.putInt(TAG, (page + 1) % PAGES);
            player.getCooldowns().addCooldown(this, 40);

            // Последняя страница запускает финальную сцену.
            if (page == PAGES - 1) {
                StoryEvents.finale(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
