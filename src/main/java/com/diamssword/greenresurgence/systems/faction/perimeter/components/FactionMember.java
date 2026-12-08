package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class FactionMember {

	private Player player;
	private final String name;
	private final UUID id;
	private final boolean isGuild;
	private FactionGuild guild;

	public Level getWorld() {
		if(player != null)
			return player.level();
		else if(guild != null)
			return guild.getOwner().getWorld();
		return null;
	}

	public Optional<Player> asPlayer(@Nullable LevelAccessor w) {
		if(isGuild)
			return Optional.empty();
		if(player != null)
			return Optional.of(player);
		if(w == null)
			return Optional.empty();
		return Optional.ofNullable(w.getPlayerByUUID(id));
	}

	public boolean isPlayer() {
		return !isGuild;
	}

	public boolean isGuild() {
		return isGuild;
	}

	public FactionMember(FactionGuild guild) {
		this.id = guild.getId();
		this.guild = guild;
		this.isGuild = true;
		this.name = guild.getName();
	}

	public FactionMember(UUID id, String name, boolean isGuild) {
		this.id = id;
		this.isGuild = isGuild;
		this.name = name;
	}

	public FactionMember(Player player) {
		this.id = player.getUUID();
		this.player = player;
		this.isGuild = false;
		this.name = player.getName().getString();
	}

	public FactionMember(CompoundTag tag) {
		this.id = tag.getUUID("id");
		this.isGuild = tag.getBoolean("isGuild");
		this.name = tag.getString("name");
	}

	public UUID getId() {
		return id;
	}


	@Override
	public boolean equals(Object o) {
		if(this == o) return true;
		if(o == null || getClass() != o.getClass()) return false;
		FactionMember that = (FactionMember) o;
		return isGuild == that.isGuild && Objects.equals(id, that.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, isGuild);
	}

	public void writeNbt(CompoundTag tag) {
		tag.putUUID("id", id);
		tag.putString("name", name);
		tag.putBoolean("isGuild", isGuild);
	}

	public String getName() {
		return this.name;
	}

	public static void serializer(FriendlyByteBuf write, FactionMember val) {
		write.writeUUID(val.getId());
		write.writeUtf(val.getName());
		write.writeBoolean(val.isGuild);

	}

	public static FactionMember unserializer(FriendlyByteBuf read) {
		return new FactionMember(read.readUUID(), read.readUtf(), read.readBoolean());
	}
}
