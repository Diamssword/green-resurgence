package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.entities.BackpackEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.animatable.client.RenderProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class BackpackArmorRenderer extends GeoArmorRenderer<BackPackItem> {
    private static final BackpackGeoModel<GeoAnimatable> FALLBACKMODEL=new BackpackGeoModel<>(GreenResurgence.asRessource("default"),true);
    public BackpackArmorRenderer(String model) {
        super(new BackpackGeoModel<>(GreenResurgence.asRessource(model)));
    }
    public static RenderProvider RendererProvider() {
        return new RenderProvider() {
            private final Map<Item, BackpackArmorRenderer> cachedRenders = new HashMap<>();
            private BackpackItemRenderer itemRendered;
            @Override
            public HumanoidModel<LivingEntity> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<LivingEntity> original) {
                BackpackArmorRenderer rend;
                if (!(cachedRenders.containsKey(itemStack.getItem()))) {
                    cachedRenders.put(itemStack.getItem(), rend = new BackpackArmorRenderer( BuiltInRegistries.ITEM.getKey(itemStack.getItem()).getPath()));
                } else
                    rend = cachedRenders.get(itemStack.getItem());
                rend.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return rend;
            }
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.itemRendered == null)
                    this.itemRendered = new BackpackItemRenderer("default");
                return itemRendered;
            }
        };
    }
    public static class BackpackItemRenderer extends GeoItemRenderer<BackPackItem> {
        private final Map<Item, BackpackGeoModel<BackPackItem>> cachedRenders = new HashMap<>();
        public BackpackItemRenderer(String model) {
            super(new BackpackGeoModel<>(GreenResurgence.asRessource(model)));

        }
        @Override
        public GeoModel<BackPackItem> getGeoModel() {
            if(this.currentItemStack !=null)
            {
                BackpackGeoModel<BackPackItem> rend;
                if (!(cachedRenders.containsKey(this.currentItemStack.getItem()))) {
                    rend=new BackpackGeoModel<>(GreenResurgence.asRessource(BuiltInRegistries.ITEM.getKey(currentItemStack.getItem()).getPath()));
                    cachedRenders.put(currentItemStack.getItem(), rend);

                } else
                    rend = cachedRenders.get(currentItemStack.getItem());
                return rend;
            }
                return this.model;
        }
    }
    public static class BackpackGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {
        public BackpackGeoModel(ResourceLocation assetSubpath) {this(assetSubpath,false);}
        private final boolean defaut;
        protected BackpackGeoModel(ResourceLocation assetSubpath, boolean defaut) {
            super(assetSubpath);
            this.defaut=defaut;
        }
        @Override
        public BakedGeoModel getBakedModel(ResourceLocation location) {
            try {
                return super.getBakedModel(location);
            }catch (GeckoLibException ex){
                if(defaut)
                    throw ex;
                else
                    return FALLBACKMODEL.getBakedModel(FALLBACKMODEL.getModelResource(null));
            }
        }
        @Override
        public Animation getAnimation(T animatable, String name) {
            try {
                return super.getAnimation(animatable,name);
            }catch (GeckoLibException ex){
                if(defaut)
                    throw ex;
                else
                    return FALLBACKMODEL.getAnimation(animatable,name);
            }
        }
        @Override
        protected String subtype() {
            return "modular/backpack";
        }
    }
}