package com.diamssword.greenresurgence.network;

import net.minecraft.client.Minecraft;

import com.diamssword.greenresurgence.gui.faction.*;

public class ClientGuildPackets {
	public static void init() {
		Channels.MAIN.registerClientbound(GuildPackets.PermEdit.class, (msg, ctx) -> Minecraft.getInstance().setScreen(new FactionEditRoleGui(msg.id(), msg.role())));
		Channels.MAIN.registerClientbound(GuildPackets.OpenFactionGui.class, (msg, ctx) -> Minecraft.getInstance().setScreen(new FactionMainGui(msg.guildID(), msg.guildName())));
		Channels.MAIN.registerClientbound(GuildPackets.OpenFriendsGui.class, (msg, ctx) -> Minecraft.getInstance().setScreen(new FactionFriendsGui(msg.guildID(), msg.members(), msg.roles(), msg.canAdd(), msg.canEdit())));
		Channels.MAIN.registerClientbound(GuildPackets.OpenFriendsAddGui.class, (msg, ctx) -> Minecraft.getInstance().setScreen(new FactionFriendAddGui(msg.guildID(), msg.guilds())));
		Channels.MAIN.registerClientbound(GuildPackets.OpenRolesGui.class, (msg, ctx) -> Minecraft.getInstance().setScreen(new FactionRolesGui(msg.guildID(), msg.roles())));

	}
}
