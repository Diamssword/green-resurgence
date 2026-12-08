package com.diamssword.greenresurgence.containers;

import io.wispforest.owo.registration.reflect.AutoRegistryContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

public interface ContainerRegistryContainer extends AutoRegistryContainer<MenuType<?>> {

        @Override
        default Registry<MenuType<?>> getRegistry() {
            return BuiltInRegistries.MENU;
        }

        @Override
        default Class<MenuType<?>> getTargetFieldType() {
            return AutoRegistryContainer.conform(MenuType.class);
        }
    }