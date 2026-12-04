
package com.golempillager;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ExampleMod.MODID);

    public static final RegistryObject<EntityType<GolemPillagerEntity>> GOLEM_PILLAGER =
            ENTITY_TYPES.register("golem_pillager",
                    () -> EntityType.Builder.of(GolemPillagerEntity::new, MobCategory.MONSTER)
                            .sized(1.4F, 2.7F)
                            .build("golem_pillager"));
    public static final RegistryObject<EntityType<EvokerHealerEntity>> EVOKER_HEALER =
            ENTITY_TYPES.register("evoker_healer",
                    () -> EntityType.Builder.of(EvokerHealerEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .build("evoker_healer"));
}
