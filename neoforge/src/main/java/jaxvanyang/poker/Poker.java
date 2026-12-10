package jaxvanyang.poker;

import jaxvanyang.poker.block.CasinoChair;
import jaxvanyang.poker.block.CasinoTable;
import jaxvanyang.poker.entity.CardDeckEntity;
import jaxvanyang.poker.entity.CardEntity;
import jaxvanyang.poker.entity.ChipEntity;
import jaxvanyang.poker.entity.SeatEntity;
import jaxvanyang.poker.item.Card;
import jaxvanyang.poker.item.CardBack;
import jaxvanyang.poker.item.CardDeck;
import jaxvanyang.poker.item.Chip;
import jaxvanyang.poker.renderer.CardDeckRenderer;
import jaxvanyang.poker.renderer.CardRenderer;
import jaxvanyang.poker.renderer.ChipRenderer;
import jaxvanyang.poker.renderer.SeatRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.registries.ModifyClientRegistriesEvent;
import net.neoforged.neoforge.registries.*;

import java.util.function.Supplier;

import static jaxvanyang.poker.Common.MOD_ID;
import static jaxvanyang.poker.Common.keyOfEntity;

@Mod(MOD_ID)
public class Poker {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB,
            MOD_ID
    );
    public static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = DeferredRegister.create(
            NeoForgeRegistries.ENTITY_DATA_SERIALIZERS,
            MOD_ID
    );
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(
            BuiltInRegistries.ENTITY_TYPE,
            MOD_ID
    );
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(
            BuiltInRegistries.SOUND_EVENT,
            MOD_ID
    );

    public static final DeferredBlock<Block> CASINO_TABLE = BLOCKS.registerBlock(
            "casino_table",
            CasinoTable::new,
            () -> Block.Properties.ofFullCopy(
                    Blocks.OAK_PLANKS)
    );
    public static final DeferredItem<BlockItem> CASINO_TABLE_ITEM = ITEMS.registerSimpleBlockItem(CASINO_TABLE);

    public static final DeferredBlock<Block> CASINO_CHAIR = BLOCKS.registerBlock(
            "casino_chair",
            CasinoChair::new,
            () -> Block.Properties.ofFullCopy(
                    Blocks.OAK_PLANKS)
    );
    public static final DeferredItem<BlockItem> CASINO_CHAIR_ITEM = ITEMS.registerSimpleBlockItem(CASINO_CHAIR);

    public static final DeferredItem<Item> BLACK_CARD_DECK = ITEMS.registerItem("black_card_deck", CardDeck::new);
    public static final DeferredItem<Item> BLUE_CARD_DECK = ITEMS.registerItem("blue_card_deck", CardDeck::new);
    public static final DeferredItem<Item> PINK_CARD_DECK = ITEMS.registerItem("pink_card_deck", CardDeck::new);
    public static final DeferredItem<Item> RED_CARD_DECK = ITEMS.registerItem("red_card_deck", CardDeck::new);
    public static final DeferredItem<Item> CARD = ITEMS.registerItem("card", Card::new);
    public static final DeferredItem<Item> CARD_BACK = ITEMS.registerItem("card_back", CardBack::new);
    public static final DeferredItem<Item> BLACK_CASINO_CHIP = ITEMS.registerItem("black_casino_chip", Chip::new);
    public static final DeferredItem<Item> BLUE_CASINO_CHIP = ITEMS.registerItem("blue_casino_chip", Chip::new);
    public static final DeferredItem<Item> GREEN_CASINO_CHIP = ITEMS.registerItem("green_casino_chip", Chip::new);
    public static final DeferredItem<Item> RED_CASINO_CHIP = ITEMS.registerItem("red_casino_chip", Chip::new);
    public static final DeferredItem<Item> WHITE_CASINO_CHIP = ITEMS.registerItem("white_casino_chip", Chip::new);

    public static final Supplier<EntityType<SeatEntity>> SEAT = ENTITY_TYPES.register(
            "seat",
            () -> EntityType.Builder.of(SeatEntity::new, MobCategory.MISC).sized(0, 0).build(keyOfEntity("seat"))
    );
    public static final Supplier<EntityType<CardDeckEntity>> CARD_DECK_TYPE = ENTITY_TYPES.register(
            "card_deck",
            () -> EntityType.Builder.<CardDeckEntity>of(CardDeckEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.1F)
                    .build(keyOfEntity("card_deck"))
    );
    public static final Supplier<EntityType<CardEntity>> CARD_TYPE = ENTITY_TYPES.register(
            "card",
            () -> EntityType.Builder.<CardEntity>of(CardEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.01F)
                    .build(keyOfEntity("card"))
    );
    public static final Supplier<EntityType<ChipEntity>> CHIP_TYPE = ENTITY_TYPES.register(
            "chip",
            () -> EntityType.Builder.<ChipEntity>of(ChipEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.025F)
                    .build(keyOfEntity("chip"))
    );


    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POKER_TAB = CREATIVE_MODE_TABS.register(
            "poker_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.%s".formatted(MOD_ID)))
                    .icon(() -> CARD.get().getDefaultInstance())
                    .displayItems((p, output) -> {
                        output.accept(BLACK_CARD_DECK);
                        output.accept(BLUE_CARD_DECK);
                        output.accept(PINK_CARD_DECK);
                        output.accept(RED_CARD_DECK);

                        output.accept(BLACK_CASINO_CHIP);
                        output.accept(BLUE_CASINO_CHIP);
                        output.accept(GREEN_CASINO_CHIP);
                        output.accept(RED_CASINO_CHIP);
                        output.accept(WHITE_CASINO_CHIP);

                        output.accept(CASINO_TABLE_ITEM);
                        output.accept(CASINO_CHAIR_ITEM);
                    })
                    .build()
    );
    public static final Holder<SoundEvent> CARD_PICK = registerSound("card_pick");
    public static final Holder<SoundEvent> CARD_PLACE = registerSound("card_place");
    public static final Holder<SoundEvent> CHIP_PLACE = registerSound("chip_place");
    public static final Holder<SoundEvent> CHIP_PLACE_ALL = registerSound("chip_place_all");
    public static final Holder<SoundEvent> POKER_SHUFFLE = registerSound("poker_shuffle");

    public Poker(IEventBus bus) {
        Common.init();

        BLOCKS.register(bus);
        ITEMS.register(bus);
        CREATIVE_MODE_TABS.register(bus);
        ENTITY_TYPES.register(bus);
        SOUND_EVENTS.register(bus);

        ENTITY_DATA_SERIALIZERS.register("byte_array", () -> CardDeckEntity.BYTE_ARRAY);
        ENTITY_DATA_SERIALIZERS.register(bus);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            bus.addListener(Poker::registerEntityRenders);
        }
    }

    private static void registerEntityRenders(ModifyClientRegistriesEvent event) {
        registerEntityRenderer(SEAT.get(), SeatRenderer::new);
        registerEntityRenderer(CARD_DECK_TYPE.get(), CardDeckRenderer::new);
        registerEntityRenderer(CARD_TYPE.get(), CardRenderer::new);
        registerEntityRenderer(CHIP_TYPE.get(), ChipRenderer::new);
    }

    private static <T extends Entity> void registerEntityRenderer(
            EntityType<T> entityType,
            EntityRendererProvider<T> provider
    ) {
        ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(
                ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(entityType)
        );
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
    }

    private static Holder<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, SoundEvent::createVariableRangeEvent);
    }
}
