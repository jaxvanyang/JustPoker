package jaxvanyang.poker.platform;

import jaxvanyang.poker.Poker;
import jaxvanyang.poker.entity.CardDeckEntity;
import jaxvanyang.poker.entity.CardEntity;
import jaxvanyang.poker.entity.ChipEntity;
import jaxvanyang.poker.entity.SeatEntity;
import jaxvanyang.poker.platform.services.IPlatformHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public Item getCardItem() {
        return Poker.CARD.get();
    }

    @Override
    public Item getCardBackItem() {
        return Poker.CARD_BACK.get();
    }

    @Override
    public Item getCardDeckItem(byte color) {
        return switch (color) {
            case 1 -> Poker.BLUE_CARD_DECK.get();
            case 2 -> Poker.PINK_CARD_DECK.get();
            case 3 -> Poker.RED_CARD_DECK.get();
            default -> Poker.BLACK_CARD_DECK.get();
        };
    }

    @Override
    public Item getChipItem(byte color) {
        return switch (color) {
            case 0 -> Poker.BLACK_CASINO_CHIP.get();
            case 1 -> Poker.BLUE_CASINO_CHIP.get();
            case 2 -> Poker.GREEN_CASINO_CHIP.get();
            case 3 -> Poker.RED_CASINO_CHIP.get();
            case 4 -> Poker.WHITE_CASINO_CHIP.get();
            default -> throw new IllegalArgumentException("Invalid color: " + color);
        };
    }

    @Override
    public EntityType<SeatEntity> getSeatEntityType() {
        return Poker.SEAT.get();
    }

    @Override
    public EntityType<CardDeckEntity> getCardDeckEntityType() {
        return Poker.CARD_DECK_TYPE.get();
    }

    @Override
    public EntityType<CardEntity> getCardEntityType() {
        return Poker.CARD_TYPE.get();
    }

    @Override
    public EntityType<ChipEntity> getChipEntityType() {
        return Poker.CHIP_TYPE.get();
    }

    @Override
    public SoundEvent getCardPick() {
        return Poker.CARD_PICK.get();
    }

    @Override
    public SoundEvent getCardPlace() {
        return Poker.CARD_PLACE.get();
    }

    @Override
    public SoundEvent getChipPlace() {
        return Poker.CHIP_PLACE.get();
    }

    @Override
    public SoundEvent getChipPlaceAll() {
        return Poker.CHIP_PLACE_ALL.get();
    }

    @Override
    public SoundEvent getPokerShuffle() {
        return Poker.POKER_SHUFFLE.get();
    }
}
