package com.diamssword.greenresurgence.systems.crafting;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public interface ICraftingTile<T> {
	/**
	 *
	 * @param recipeID the id representing the recipe, it's up to the implementer to decide how to implement it (usually it's a SimpleRecipe)
	 * @param player   (optional) the player asking to craft
	 * @return true if this craft is allowed, allowed doesn't mean it hast all the materials to process
	 */
	public boolean isCraftAllowed(ComposedIdentifier recipeID, @Nullable Player player);

	/**
	 * On client, send a craft packet request to the server, on server try to craft
	 * implementations should use the @getCraftingProvider method to craft
	 *
	 * @param recipeID the id representing the recipe, it's up to the implementer to decide how to implement it (usually it's a SimpleRecipe)
	 * @param player   (optional) the player asking to craft
	 * @return always true on client, true on server is craft was successful
	 */
	public boolean tryCraft(ComposedIdentifier recipeID, @Nullable CraftExtraControl control, @Nullable Player player);

	/**
	 * return the crafting provider for this block postion and optionally this player
	 *
	 * @param player (optional) the player asking for the craft
	 */
	public CraftingProvider getCraftingProvider(@Nullable Player player);

	/**
	 * @param id the id representing the recipe, it's up to the implementer to decide how to implement it (usually it's a SimpleRecipe)
	 * @return the Recipe Object tied to this ID
	 */
	public Optional<T> recipeFromId(ComposedIdentifier id);

	/**
	 * Should handle a status request from a client on the server side and send back the status to the client
	 *
	 * @param requestIndex the index tied to the request
	 * @param recipeID     the id representing the recipe, it's up to the implementer to decide how to implement it (usually it's a SimpleRecipe)
	 * @param playerEntity the player making the request
	 */
	public void handleStatusRequest(int requestIndex, ComposedIdentifier recipeID, ServerPlayer playerEntity);

	/**
	 * handle receiving the feasibility status, mostly client side
	 *
	 * @param requestIndex the index tied to the request
	 * @param result       the status
	 */
	public void receiveStatus(int requestIndex, CraftingResult result);

	/**
	 * Allow a player to track the feasibility of a recipe, implementation should ensure regular updates so the client doesn't have to ask everytime
	 *
	 * @param recipeID the id representing the recipe, it's up to the implementer to decide how to implement it (usually it's a SimpleRecipe)
	 * @param player   the player tracking the status
	 * @param result   a methods that will be called everytime the status is updated
	 */
	public void requestStatus(ComposedIdentifier recipeID, Player player, Consumer<CraftingResult> result);
}
