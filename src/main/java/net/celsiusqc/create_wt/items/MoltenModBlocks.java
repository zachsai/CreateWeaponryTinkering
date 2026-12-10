package net.celsiusqc.create_wt.items;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.fluid.ModFluids;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MoltenModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateWeaponryTinkering.MOD_ID);

    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_GOLD_BLOCK = BLOCKS.register("molten_gold_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_GOLD.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_IRON_BLOCK = BLOCKS.register("molten_iron_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_IRON.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_AQUITE_BLOCK = BLOCKS.register("molten_aquite_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_AQUITE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_CHAROITE_BLOCK = BLOCKS.register("molten_charoite_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_CHAROITE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_DIOPSIDE_BLOCK = BLOCKS.register("molten_diopside_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_DIOPSIDE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_PYROPE_BLOCK = BLOCKS.register("molten_pyrope_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_PYROPE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_HORIZONITE_BLOCK = BLOCKS.register("molten_horizonite_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_HORIZONITE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_BRASS_BLOCK = BLOCKS.register("molten_brass_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_BRASS.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_COPPER_BLOCK = BLOCKS.register("molten_copper_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_COPPER.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_DIAMOND_BLOCK = BLOCKS.register("molten_diamond_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_DIAMOND.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_NETHERITE_BLOCK = BLOCKS.register("molten_netherite_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_NETHERITE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_STEEL_BLOCK = BLOCKS.register("molten_steel_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_STEEL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_ZINC_BLOCK = BLOCKS.register("molten_zinc_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_ZINC.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_CALORITE_BLOCK = BLOCKS.register("molten_calorite_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_CALORITE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));
    public static final DeferredHolder<Block, LiquidBlock> MOLTEN_DESH_BLOCK = BLOCKS.register("molten_desh_block",
            () -> new LiquidBlock(ModFluids.SOURCE_MOLTEN_DESH.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
