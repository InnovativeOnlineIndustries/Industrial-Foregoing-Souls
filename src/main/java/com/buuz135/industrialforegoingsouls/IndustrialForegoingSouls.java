package com.buuz135.industrialforegoingsouls;

import com.buuz135.industrialforegoingsouls.block.SoulLaserBaseBlock;
import com.buuz135.industrialforegoingsouls.block.SoulPipeBlock;
import com.buuz135.industrialforegoingsouls.block.SoulSurgeBlock;
import com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity;
import com.buuz135.industrialforegoingsouls.block_network.DefaultSoulNetworkElement;
import com.buuz135.industrialforegoingsouls.block_network.SoulNetwork;
import com.buuz135.industrialforegoingsouls.capabilities.SLBSoulCap;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.buuz135.industrialforegoingsouls.data.IFSoulsBiomeTagProvider;
import com.buuz135.industrialforegoingsouls.data.IFSoulsLangProvider;
import com.buuz135.industrialforegoingsouls.data.IFSoulsRecipeProvider;
import com.buuz135.industrialforegoingsouls.data.IFSoulsTagProvider;
import com.hrznstudio.titanium.block_network.NetworkRegistry;
import com.hrznstudio.titanium.block_network.element.NetworkElementRegistry;
import com.hrznstudio.titanium.datagenerator.loot.TitaniumLootTableProvider;
import com.hrznstudio.titanium.event.handler.EventManager;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.hrznstudio.titanium.module.ModuleController;
import com.hrznstudio.titanium.network.NetworkHandler;
import com.hrznstudio.titanium.tab.TitaniumTab;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.function.Supplier;

@Mod(IndustrialForegoingSouls.MOD_ID)
public class IndustrialForegoingSouls extends ModuleController {

    public final static String MOD_ID = "industrialforegoingsouls";
    public static NetworkHandler NETWORK = new NetworkHandler(MOD_ID);
    public static TitaniumTab TAB = new TitaniumTab(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    public static BlockWithTile SOUL_LASER_BLOCK = null;
    public static BlockWithTile SOUL_PIPE_BLOCK = null;
    public static BlockWithTile SOUL_SURGE_BLOCK = null;

    public IndustrialForegoingSouls(Dist dist, IEventBus modBus, ModContainer container) {
        super(container);
        if (dist.isClient()) {
            this.onClient();
        }
        NetworkRegistry.INSTANCE.addFactory(SoulNetwork.SOUL_NETWORK, new SoulNetwork.Factory());
        NetworkElementRegistry.INSTANCE.addFactory(DefaultSoulNetworkElement.ID, new DefaultSoulNetworkElement.Factory());
        EventManager.mod(RegisterCapabilitiesEvent.class).process(event -> {
            event.registerBlock(SoulCapabilities.BLOCK, (level, blockPos, blockState, blockEntity, direction) -> {
                if (direction == Direction.UP && blockEntity instanceof SoulLaserBaseBlockEntity soulLaserBaseBlockEntity){
                    return new SLBSoulCap(soulLaserBaseBlockEntity);
                }
                return null;
            }, SOUL_LASER_BLOCK.block().get());
        }).subscribe();
    }


    @Override
    protected void initModules() {
        this.addCreativeTab("main", () -> new ItemStack(SOUL_LASER_BLOCK.block().get()), MOD_ID, TAB);
        SOUL_LASER_BLOCK = this.getRegistries().registerBlockWithTile("soul_laser_base", SoulLaserBaseBlock::new, TAB);
        SOUL_PIPE_BLOCK = this.getRegistries().registerBlockWithTile("soul_network_pipe", SoulPipeBlock::new, TAB);
        SOUL_SURGE_BLOCK = this.getRegistries().registerBlockWithTile("soul_surge", SoulSurgeBlock::new, TAB);
    }

    public void onClient() {

    }

    @Override
    public void addDataProvider(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        if (event instanceof GatherDataEvent.Client) {
            generator.addProvider(true, new IFSoulsLangProvider(output, MOD_ID, "en_us"));
        }
        Supplier<List<Block>> blocks = () -> List.of(SOUL_LASER_BLOCK.block().get(), SOUL_PIPE_BLOCK.block().get(), SOUL_SURGE_BLOCK.block().get());
        var lookup = event.getLookupProvider();
        generator.addProvider(true, new TitaniumLootTableProvider(generator, blocks, lookup));
        generator.addProvider(true, new IFSoulsRecipeProvider.Runner(output, lookup, event.getResourceManager(PackType.SERVER_DATA)));
        generator.addProvider(true, new IFSoulsTagProvider(output, lookup, MOD_ID));
        generator.addProvider(true, new IFSoulsBiomeTagProvider(output, lookup, MOD_ID));
    }
}
