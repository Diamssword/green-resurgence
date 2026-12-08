package com.diamssword.greenresurgence.entities;

import com.diamssword.characters.api.CharacterClothingApi;
import com.diamssword.characters.api.CharactersApi;
import com.diamssword.characters.api.IPlayerAppearanceProvider;
import com.diamssword.characters.api.appearence.LayerDef;
import com.diamssword.characters.api.clothing.ClothData;
import com.diamssword.characters.api.http.ApiSkinValues;
import com.diamssword.characters.api.http.SkinLayerValue;
import com.diamssword.characters.api.skin.BodyLayerCategory;
import com.diamssword.characters.api.skin.BodyLayerImageGroup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class NPCEntity extends PathfinderMob implements IPlayerAppearanceProvider {

	private static final EntityDataAccessor<CompoundTag> CLOTH = SynchedEntityData.defineId(NPCEntity.class, EntityDataSerializers.COMPOUND_TAG);
	private static final EntityDataAccessor<CompoundTag> APPEARANCE = SynchedEntityData.defineId(NPCEntity.class, EntityDataSerializers.COMPOUND_TAG);
	private Map<LayerDef, ClothData> cloths = new HashMap<>();
	private ResourceLocation cachedSkin;

	public NPCEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
		super(entityType, world);
		generateSkin();
		generateCloths();
		refreshDimensions();
	}

	@Override
	public float getScale() {
		return ApiSkinValues.HeightMToMCScale(1, this.getSkinDatas().size);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Ingredient.of(Items.CARROT_ON_A_STICK), false));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(CLOTH, new CompoundTag());
		this.entityData.define(APPEARANCE, new CompoundTag());
	}

	@Nullable
	@Environment(EnvType.CLIENT)
	public ResourceLocation getCachedSkin() {
		return cachedSkin;
	}

	@Environment(EnvType.CLIENT)
	public void setCachedSkin(ResourceLocation cachedSkin) {
		this.cachedSkin = cachedSkin;
	}

	@Override
	public Iterable<ItemStack> getArmorSlots() {
		return List.of();
	}

	@Override
	public ItemStack getItemBySlot(EquipmentSlot slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public void setItemSlot(EquipmentSlot slot, ItemStack stack) {

	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		var skin = this.getSkinDatas();
		if(skin.layers.length > 0)
			nbt.put("skin", skin.toNBT());
		nbt.put("cloths", clothsToNBT(cloths));
	}

	private CompoundTag clothsToNBT(Map<LayerDef, ClothData> cloths) {
		var tag = new CompoundTag();
		cloths.forEach((k, v) -> {
			var nb = new CompoundTag();
			if(v.texture() != null)
				nb.putString("texture", v.texture().toString());
			if(v.needColor())
				nb.putInt("color", v.color());
			tag.put(k.id, nb);
		});
		return tag;
	}

	private Map<LayerDef, ClothData> clothsFromNBT(CompoundTag tag) {
		Map<LayerDef, ClothData> res = new HashMap<>();
		tag.getAllKeys().forEach(k -> {
			CharactersApi.clothing().getLayer(k).ifPresent(l -> {
				if(!l.id.equals("full")) {
					var t = tag.getCompound(k);
					if(t.contains("texture")) {
						var bl = t.contains("color");
						res.put(l, new ClothData(new ResourceLocation(t.getString("texture")), bl, bl ? t.getInt("color") : -1));
					}
				}
			});
		});

		return res;
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if(nbt.contains("skin"))
			this.setSkinData(nbt.getCompound("skin"));
		if(nbt.contains("cloths")) {
			this.cloths = clothsFromNBT(nbt.getCompound("cloths"));
			this.syncCloths();
		}
		refreshDimensions();

	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.RIGHT;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 10.0)
				.add(Attributes.FLYING_SPEED, 0.1F)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.2F)
				.add(Attributes.MOVEMENT_SPEED, 0.23F)
				.add(Attributes.ATTACK_DAMAGE, 5)
				.add(Attributes.FOLLOW_RANGE, 32);
	}

	public void setSkinData(CompoundTag nbt) {
		this.entityData.set(APPEARANCE, nbt);
	}

	public void syncCloths() {
		this.entityData.set(CLOTH, clothsToNBT(this.cloths));
	}

	public void generateSkin() {
		var val = new ApiSkinValues();
		var ls = new ArrayList<SkinLayerValue>();
		var lays = CharactersApi.bodyParts().getBodyLayers().values()
				.stream()
				.sorted((a, b) -> (int) ((a.size() * 100000) - (int) (b.size() * 100000))).toList();
		lays.forEach((v) -> {
			if(!v.external()) {
				if(!v.clearable() || random.nextFloat() > 0.5f) {

					var r = createRandomFor(v.id());
					if(v.splited()) {
						r.side = "left";
						var r1 = new SkinLayerValue();
						r1.side = "right";
						r1.id = r.id;
						r1.category = r.category;
						r1.layer = r.layer;
						r1.parent = r.parent;
						ls.add(r1);
					} else if(v.multi() && random.nextFloat() > 0.3f) {
						var c = random.nextInt(2);
						for(int i = 0; i < c; i++) {
							ls.add(createRandomFor(v.id()));
						}
					}
					ls.add(r);
				}
			}

		});
		val.layers = ls.toArray(new SkinLayerValue[0]);
		val.size = 35 + this.random.nextInt(55);
		val.slim = this.random.nextFloat() > 0.5f;
		setSkinData(val.toNBT());
	}

	public void generateCloths() {
		CharactersApi.clothing().getClothLayers().forEach(l -> {
			if((!l.id.equals("glasses") || random.nextFloat() > 0.8f) && (!l.id.equals("hat") || random.nextFloat() > 0.7f) && (l.isForced() || this.random.nextFloat() > 0.33f)) {
				var ls = CharactersApi.clothing().getClothsIn(CharacterClothingApi.ALL_COLLECTIONS, l);
				if(!ls.isEmpty()) {
					cloths.put(l, new ClothData(ls.get(random.nextInt(ls.size())).id(), false, -1));
				}

			}
		});
		syncCloths();
	}

	public static SkinLayerValue createRandomFor(String layer) {
		return CharactersApi.bodyParts().getBodyParts(layer).map((l) -> {
			SkinLayerValue res = new SkinLayerValue();
			res.layer = l.id();
			BodyLayerCategory cat = l.cats()[(int) (Math.random() * l.cats().length)];
			if(l.cats().length > 1) {
				res.category = cat.id();
			}

			BodyLayerImageGroup img = cat.images()[(int) (Math.random() * cat.images().length)];
			if(img.hasSubs()) {
				res.parent = img.id();
				res.id = img.subs()[(int) (Math.random() * img.subs().length)].id();
			} else {
				res.id = img.id();
			}
			return res;
		}).orElse(null);
	}

	@Override
	public boolean isPersistenceRequired() {
		return true;
	}

	@Override
	public ApiSkinValues getSkinDatas() {
		var app = this.entityData.get(APPEARANCE);
		if(!app.isEmpty()) {
			return new ApiSkinValues().fromNBT(app);
		}
		return new ApiSkinValues();
	}

	@Override
	public Optional<ClothData> getClothDatas(LayerDef layerDef) {
		return Optional.ofNullable(cloths.get(layerDef));
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if(CLOTH.equals(data)) {
			if(this.level().isClientSide) {
				this.cloths = clothsFromNBT(this.entityData.get(CLOTH));
			}
		} else if(APPEARANCE.equals(data))
			if(this.level().isClientSide) {
				refreshDimensions();
			}
	}
}
