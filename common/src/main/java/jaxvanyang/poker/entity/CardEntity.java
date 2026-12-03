package jaxvanyang.poker.entity;

import jaxvanyang.poker.item.Card;
import jaxvanyang.poker.item.CardDeck;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import static jaxvanyang.poker.platform.Services.PLATFORM;

public class CardEntity extends EntityBase {
    public static final EntityDataAccessor<Byte> CARD = SynchedEntityData.defineId(
            CardEntity.class,
            EntityDataSerializers.BYTE
    );

    public CardEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public CardEntity(Level level, Vec3 pos, float rotation, byte color, byte card) {
        super(PLATFORM.getCardEntityType(), level);
        setPos(pos);
        setRotation(rotation);
        setColor(color);
        setCard(card);
    }

    public byte getCard() {
        return entityData.get(CARD);
    }

    public void setCard(byte card) {
        entityData.set(CARD, card);
    }

    public void pick(Player player, InteractionHand hand) {
        var stack = Card.newStack(getColor(), getCard());
        player.setItemInHand(hand, stack);
        remove(RemovalReason.DISCARDED);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        var heldStack = player.getItemInHand(hand);

        if (hand == InteractionHand.MAIN_HAND && heldStack.isEmpty()) {
            if (!level().isClientSide()) {
                pick(player, hand);
            }

            player.playSound(PLATFORM.getCardPick());
            return InteractionResult.SUCCESS;
        }

        // pick the card and place it onto the deck
        if (heldStack.getItem() instanceof CardDeck cardDeck) {
            var deckColor = cardDeck.getColor();
            if (deckColor != getColor()) {
                player.sendOverlayMessage(Component.translatable("message.just_poker.not_same_color"));
                return InteractionResult.PASS;
            }

            var deck = CardDeck.getDeck(heldStack);
            var card = getCard();
            if (CardDeckEntity.is_card_in_deck(card, deck)) {
                player.sendOverlayMessage(Component.translatable("message.just_poker.already_in_deck"));
                return InteractionResult.PASS;
            }

            if (!level().isClientSide()) {
                var newDeck = new byte[deck.length + 1];
                newDeck[0] = card;
                System.arraycopy(deck, 0, newDeck, 1, deck.length);
                CardDeck.setDeck(heldStack, newDeck);
                remove(RemovalReason.DISCARDED);
            }

            player.playSound(PLATFORM.getCardPick());
            return InteractionResult.SUCCESS;
        }

        return super.interact(player, hand, location);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player) {
            if (!player.isCreative()) {
                var stack = Card.newStack(getColor(), getCard());
                var entity = new ItemEntity(level, getX(), getY(), getZ(), stack);
                entity.setNoPickUpDelay();
                entity.setDeltaMovement(0, 0, 0);
                level.addFreshEntity(entity);
            }

            remove(RemovalReason.DISCARDED);

            return true;
        }

        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CARD, (byte) 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        setCard(valueInput.getByteOr("card", (byte) 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.putByte("card", getCard());
    }
}