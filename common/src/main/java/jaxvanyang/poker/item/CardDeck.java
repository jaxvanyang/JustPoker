package jaxvanyang.poker.item;

import jaxvanyang.poker.entity.CardDeckEntity;
import jaxvanyang.poker.platform.Services;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static jaxvanyang.poker.platform.Services.PLATFORM;

public class CardDeck extends BundleItem {
    public static final int DECK_SIZE = 52;
    private static final int CARDS_PER_PAGE = 11;

    public CardDeck(Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY));
    }

    public static ItemStack newStack(byte color, byte[] deck) {
        assert deck.length != 0;
        var stack = new ItemStack(Services.PLATFORM.getCardDeckItem(color));
        // use duability to indicate the number of cards left in the deck
        stack.set(DataComponents.MAX_DAMAGE, DECK_SIZE);
        setDeck(stack, deck);

        return stack;
    }

    public static byte[] getDeck(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return newSortedDeck();
        }

        return data.copyTag().getByteArray("deck").orElse(newSortedDeck());
    }

    public static void setDeck(ItemStack stack, byte[] deck) {
        var tags = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int pageCount = getPageCount(deck.length);
        int page = pageCount == 0 ? 0 : Math.min(Math.max(getPage(stack), 0), pageCount - 1);
        tags.putInt("deck_page", page);
        tags.putByteArray("deck", deck);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tags));
        stack.set(DataComponents.BUNDLE_CONTENTS, bundleContents(stack, deck, page));
        stack.setDamageValue(DECK_SIZE - deck.length);

        if (deck.length == DECK_SIZE) {
            stack.set(
                    DataComponents.LORE,
                    new ItemLore(List.of(Component.translatable("item.just_poker.card_deck.page", page + 1, pageCount)))
            );
            return;
        }

        var missing = new boolean[DECK_SIZE + 1];
        Arrays.fill(missing, true);
        for (byte b : deck) {
            missing[b] = false;
        }
        List<Component> lore = new java.util.ArrayList<>(List.of(Component.translatable(
                "item.just_poker.card_deck.missing")));
        for (byte suit = 0; suit < 4; ++suit) {
            StringBuilder line = new StringBuilder();
            for (byte rank = 1; rank <= 13; ++rank) {
                byte cardId = (byte) (suit * 13 + rank);
                if (missing[cardId]) {
                    if (!line.isEmpty()) {
                        line.append(",");
                    }
                    line.append(Card.get_rank_short(rank));
                }
            }

            if (!line.isEmpty()) {
                lore.add(Component.literal(Card.get_suit_unicode(suit) + " " + line));
            }
        }
        if (pageCount > 1) {
            lore.add(Component.translatable("item.just_poker.card_deck.page", page + 1, pageCount));
        }
        stack.set(DataComponents.LORE, new ItemLore(lore));
    }

    public static byte[] newRandomDeck() {
        var deck = newSortedDeck();
        // shuffle the deck
        for (int i = 0; i < DECK_SIZE; i++) {
            int j = (int) (Math.random() * DECK_SIZE);
            var tmp = deck[i];
            deck[i] = deck[j];
            deck[j] = tmp;
        }
        return deck;
    }

    public static byte[] newSortedDeck() {
        var deck = new byte[DECK_SIZE];
        for (byte i = 0; i < DECK_SIZE; i++) {
            deck[i] = (byte) (i + 1);
        }
        return deck;
    }

    public byte getColor() {
        var id = BuiltInRegistries.ITEM.getKey(this).toString();
        byte color = -1;
        if (id.contains("black")) {
            color = 0;
        } else if (id.contains("blue")) {
            color = 1;
        } else if (id.contains("pink")) {
            color = 2;
        } else if (id.contains("red")) {
            color = 3;
        }
        assert color != -1;

        return color;
    }

    private static int getPageCount(int deckSize) {
        return (deckSize + CARDS_PER_PAGE - 1) / CARDS_PER_PAGE;
    }

    private static int getPage(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : Math.max(data.copyTag().getInt("deck_page").orElse(0), 0);
    }

    private static BundleContents bundleContents(ItemStack stack, byte[] deck, int page) {
        int start = page * CARDS_PER_PAGE;
        int end = Math.min(deck.length, start + CARDS_PER_PAGE);
        var cards = new ArrayList<ItemStackTemplate>(end - start);
        var color = ((CardDeck) stack.getItem()).getColor();
        for (int i = start; i < end; i++) {
            cards.add(ItemStackTemplate.fromNonEmptyStack(Card.newStack(color, deck[i])));
        }
        return new BundleContents(cards);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        var display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!display.shows(DataComponents.BUNDLE_CONTENTS)) {
            return Optional.empty();
        }

        var contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        var deck = getDeck(stack);
        if (contents == null || (contents.isEmpty() && deck.length != 0)) {
            contents = bundleContents(stack, deck, Math.min(getPage(stack), Math.max(getPageCount(deck.length) - 1, 0)));
        }
        return Optional.of(new BundleTooltip(contents));
    }

    private boolean canInsertCard(ItemStack deckStack, ItemStack cardStack) {
        if (!(cardStack.getItem() instanceof Card)) {
            return false;
        }

        var deck = getDeck(deckStack);
        var color = Card.getColor(cardStack);
        var card = Card.getCardId(cardStack);
        return color == getColor()
                && deck.length < DECK_SIZE
                && !CardDeckEntity.is_card_in_deck(card, deck);
    }

    private void insertCard(ItemStack deckStack, ItemStack cardStack) {
        var deck = getDeck(deckStack);
        var newDeck = new byte[deck.length + 1];
        newDeck[0] = Card.getCardId(cardStack);
        System.arraycopy(deck, 0, newDeck, 1, deck.length);
        setDeck(deckStack, newDeck);
    }

    private void removeCard(ItemStack deckStack, int index) {
        var deck = getDeck(deckStack);
        var newDeck = new byte[deck.length - 1];
        System.arraycopy(deck, 0, newDeck, 0, index);
        System.arraycopy(deck, index + 1, newDeck, index, deck.length - index - 1);
        setDeck(deckStack, newDeck);
        if (newDeck.length == 0) {
            deckStack.shrink(1);
        }
    }

    private int selectedCardIndex(ItemStack deckStack) {
        var deck = getDeck(deckStack);
        var selected = BundleItem.getSelectedItemIndex(deckStack);
        var visibleIndex = selected >= 0 && selected < CARDS_PER_PAGE ? selected : 0;
        var index = Math.min(getPage(deckStack), getPageCount(deck.length) - 1) * CARDS_PER_PAGE + visibleIndex;
        return index < deck.length ? index : 0;
    }

    private void advancePage(ItemStack deckStack) {
        var deck = getDeck(deckStack);
        var pageCount = getPageCount(deck.length);
        if (pageCount < 2) {
            return;
        }
        var tags = deckStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tags.putInt("deck_page", (getPage(deckStack) % pageCount + 1) % pageCount);
        deckStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tags));
        setDeck(deckStack, deck);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
        var other = slot.getItem();
        if (clickAction == ClickAction.SECONDARY && other.isEmpty() && player.isCrouching()
                && getPageCount(getDeck(self).length) > 1) {
            advancePage(self);
            return true;
        }

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (slot.allowModification(player) && canInsertCard(self, other)) {
                var card = slot.safeTake(1, 1, player);
                if (!card.isEmpty()) {
                    insertCard(self, card);
                    player.playSound(PLATFORM.getCardPlace());
                }
            }
            return true;
        }

        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            var deck = getDeck(self);
            if (deck.length == 0) {
                return true;
            }
            var index = selectedCardIndex(self);
            var card = Card.newStack(getColor(), deck[index]);
            if (slot.safeInsert(card).isEmpty()) {
                removeCard(self, index);
                player.playSound(PLATFORM.getCardPick());
            }
            return true;
        }

        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack self,
            ItemStack other,
            Slot slot,
            ClickAction clickAction,
            Player player,
            SlotAccess carriedItem
    ) {
        if (clickAction == ClickAction.PRIMARY && other.isEmpty()) {
            return super.overrideOtherStackedOnMe(self, other, slot, clickAction, player, carriedItem);
        }

        if (clickAction == ClickAction.SECONDARY && other.isEmpty() && player.isCrouching()
                && getPageCount(getDeck(self).length) > 1) {
            if (slot.allowModification(player)) {
                advancePage(self);
            }
            return true;
        }

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (slot.allowModification(player) && canInsertCard(self, other)) {
                insertCard(self, other);
                other.shrink(1);
                carriedItem.set(other);
                player.playSound(PLATFORM.getCardPlace());
            }
            return true;
        }

        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            if (!slot.allowModification(player)) {
                return true;
            }
            var deck = getDeck(self);
            if (deck.length == 0) {
                return true;
            }
            var index = selectedCardIndex(self);
            var card = Card.newStack(getColor(), deck[index]);
            removeCard(self, index);
            carriedItem.set(card);
            player.playSound(PLATFORM.getCardPick());
            return true;
        }

        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        var deck = getDeck(stack);
        if (deck.length == 0) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            var card = Card.newStack(getColor(), deck[0]);
            if (!player.getInventory().add(card)) {
                return InteractionResult.FAIL;
            }

            if (deck.length == 1) {
                stack.shrink(1);
            } else {
                setDeck(stack, Arrays.copyOfRange(deck, 1, deck.length));
            }
        }

        player.playSound(PLATFORM.getCardPick());
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var player = context.getPlayer();
        if (player != null) {
            player.playSound(PLATFORM.getCardPlace());
        }

        // TODO: only place on the ground
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        var stack = context.getItemInHand();
        var color = getColor();
        var deck = getDeck(stack);
        var entity = new CardDeckEntity(
                level,
                context.getClickLocation(),
                context.getRotation(),
                color,
                deck
        );
        level.addFreshEntity(entity);
        context.getItemInHand().shrink(1);

        return InteractionResult.SUCCESS;
    }
}
