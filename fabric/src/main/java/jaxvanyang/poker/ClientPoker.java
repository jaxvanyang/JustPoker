package jaxvanyang.poker;

import jaxvanyang.poker.renderer.CardDeckRenderer;
import jaxvanyang.poker.renderer.CardRenderer;
import jaxvanyang.poker.renderer.ChipRenderer;
import jaxvanyang.poker.renderer.SeatRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class ClientPoker implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Poker.SEAT, SeatRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Poker.CARD_DECK_TYPE, CardDeckRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Poker.CARD_TYPE, CardRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Poker.CHIP_TYPE, ChipRenderer::new);
    }
}
