package com.diamssword.greenresurgence.gui.faction;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.IGuiPacketReceiver;
import com.diamssword.greenresurgence.gui.components.ClickableLayoutComponent;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.network.GuildPackets;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionMember;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.*;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class FactionFriendAddGui extends BaseUIModelScreen<FlowLayout> implements IGuiPacketReceiver {

	public static final ResourceLocation MISSING_HEAD = GreenResurgence.asRessource("textures/gui/missing_head.png");

	public final static ResourceLocation GUILD_HEAD = GreenResurgence.asRessource("textures/gui/guild_head.png");
	private int needChange = -1;
	private FlowLayout list;
	private FlowLayout menu;
	private String filterText = "";
	private final UUID id;
	private final Map<UUID, String> guilds;

	public FactionFriendAddGui(UUID uuid, Map<UUID, String> guilds) {
		super(FlowLayout.class, DataSource.asset(GreenResurgence.asRessource("faction/friend_add")));
		this.id = uuid;
		this.guilds = guilds;
	}

	@Override
	public void tick() {
		super.tick();
		if(needChange > -1) {
			needChange--;
			if(needChange == 0) {
				addOffline(filterText, list);
				needChange = -1;
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		var search = rootComponent.childById(TextBoxComponent.class, "search");
		rootComponent.childById(ButtonComponent.class, "back").onPress(v -> Channels.MAIN.clientHandle().send(new GuildPackets.RequestGui("friends", id)));
		menu = rootComponent.childById(FlowLayout.class, "contextMenu");
		search.setHint(Component.translatable("gui." + GreenResurgence.ID + ".generic.search"));
		list = rootComponent.childById(FlowLayout.class, "list");
		search.onChanged().subscribe(v -> refreshSearch(v, list));
		refreshSearch(search.getValue(), list);
	}

	private void refreshSearch(String text, FlowLayout parent) {
		if(!text.isBlank() && !text.isEmpty()) {
			filterText = text;
			needChange = 30;
		}
		parent.clearChildren();
		addPlayers(text.toLowerCase(), parent);
		if(text.startsWith("#"))
			addGuilds(text.substring(1).toLowerCase(), parent);
	}

	private void updateSelectedMenu(FactionMember member, ResourceLocation texture) {
		menu.clearChildren();
		menu.gap(4);
		menu.sizing(Sizing.fill(40), Sizing.content());
		menu.horizontalAlignment(HorizontalAlignment.CENTER);
		menu.child(Components.texture(texture, 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(32)));
		var t = Components.label(Component.literal(member.getName()));
		if(member.getName().length() > 15)
			t.horizontalSizing(Sizing.fill(100));
		menu.child(t);
		menu.child(Components.button(Component.translatable("gui.green_resurgence.friend_gui.invite"), (v) -> {
			Channels.MAIN.clientHandle().send(new GuildPackets.InviteMember(member));
		}));
	}

	private void addPlayers(String filter, FlowLayout parent) {
		var pls = minecraft.player.connection.getListedOnlinePlayers().stream().filter(v -> !v.getProfile().getId().equals(minecraft.player.getUUID()));
		if(!filter.isEmpty() && !filter.isBlank())
			pls = pls.filter(v -> v.getProfile().getName().toLowerCase().contains(filter));
		for(var n : pls.toList()) {
			var l = new ClickableLayoutComponent(Sizing.fill(100), Sizing.fixed(20), FlowLayout.Algorithm.HORIZONTAL);
			AtomicReference<ResourceLocation> texture = new AtomicReference<>(MISSING_HEAD);
			l.onPress(v -> updateSelectedMenu(new FactionMember(n.getProfile().getId(), n.getProfile().getName(), false), texture.get()));
			var icon = Components.texture(texture.get(), 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(16));
			l.child(icon);
			l.gap(4).padding(Insets.horizontal(2));
			l.child(Components.label(Component.literal(n.getProfile().getName())));
			l.surface(Surface.PANEL);
			l.surface2(Surface.DARK_PANEL);
			l.alignment(HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
			CharactersApi.skin().getPlayerHeadIconTexture(n.getProfile().getId(), v -> {
				texture.set(v);
				l.removeChild(icon);
				l.child(0, Components.texture(texture.get(), 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(16)));
			});
			parent.child(l);
		}
	}

	private void addGuilds(String filter, FlowLayout parent) {
		var pls = guilds.entrySet().stream();
		if(!filter.isEmpty() && !filter.isBlank())
			pls = pls.filter(v -> v.getValue().toLowerCase().contains(filter));
		for(var n : pls.toList()) {
			var l = new ClickableLayoutComponent(Sizing.fill(100), Sizing.fixed(20), FlowLayout.Algorithm.HORIZONTAL);
			l.child(Components.texture(GUILD_HEAD, 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(16)));
			l.onPress(v -> updateSelectedMenu(new FactionMember(n.getKey(), n.getValue(), true), GUILD_HEAD));
			l.gap(4).padding(Insets.horizontal(2));
			l.child(Components.label(Component.literal("#" + n.getValue())));
			l.surface(Surface.PANEL);
			l.surface2(Surface.DARK_PANEL);
			l.alignment(HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
			parent.child(l);
		}
	}

	private void addOffline(String filter, FlowLayout parent) {
		CharactersApi.skin().requestPlayerProfiles(filter).thenAccept(v -> {
			for(var d : v.entrySet()) {
				AtomicReference<ResourceLocation> texture = new AtomicReference<>(MISSING_HEAD);
				var l = new ClickableLayoutComponent(Sizing.fill(100), Sizing.fixed(20), FlowLayout.Algorithm.HORIZONTAL);
				var icon = Components.texture(MISSING_HEAD, 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(16));
				l.child(icon);
				l.onPress(v1 -> updateSelectedMenu(new FactionMember(d.getKey(), d.getValue().username(), false), texture.get()));
				l.gap(4).padding(Insets.horizontal(2));
				l.child(Components.label(Component.literal(d.getValue().characterName())));
				l.surface(Surface.PANEL);
				l.surface2(Surface.DARK_PANEL);
				l.alignment(HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
				CharactersApi.skin().getPlayerHeadIconTexture(d.getKey(), v1 -> {
					texture.set(v1);
					l.removeChild(icon);
					l.child(0, Components.texture(v1, 0, 0, 8, 8, 8, 8).sizing(Sizing.fixed(16)));
				});
				parent.child(0, l);

			}
		});
	}

	@Override
	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg) {
		if(msg.key().equals("errAddMember")) {
			menu.clearChildren();
			menu.child(Components.label(msg.asText()));
		} else if(msg.key().equals("addMember")) {
			menu.clearChildren();
			menu.child(Components.label(Component.translatable("gui.green_resurgence.friend_gui.added_confirm", msg.value())));
		}
	}
}

