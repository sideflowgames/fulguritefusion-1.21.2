package com.sideflowgames.fulguritefusion.compat.jade;

import com.sideflowgames.fulguritefusion.FulguriteFusion;
import com.sideflowgames.fulguritefusion.compat.viewer.BlockInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

import java.util.List;

// Jade support: the info box for the block you look at. Jade finds this class by its @WailaPlugin annotation, and
// only when Jade is installed. The server works out the lines (see compat/viewer/BlockInfo) and the client shows
// them under the block's name. Players can turn it off in Jade's settings.
@WailaPlugin(FulguriteFusion.MODID)
public class FulguriteFusionJade implements IWailaPlugin {
    // The client part is the one players can switch off in Jade's settings (lang key config.jade.plugin_fulguritefusion.info).
    private static final Identifier UID = Identifier.fromNamespaceAndPath(FulguriteFusion.MODID, "info");
    private static final Identifier DATA_UID = Identifier.fromNamespaceAndPath(FulguriteFusion.MODID, "info_data");
    private static final String KEY = "ff_info";

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(Data.INSTANCE, BlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Tooltip.INSTANCE, Block.class);
    }

    private static boolean ours(BlockEntity be) {
        return be != null && be.getClass().getName().startsWith("com.sideflowgames.fulguritefusion.");
    }

    // Server side: works out the lines. (Jade wants data providers and tooltip providers to be separate.)
    public enum Data implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return DATA_UID;
        }

        @Override
        public boolean shouldRequestData(BlockAccessor accessor) {
            return ours(accessor.getBlockEntity());
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!ours(accessor.getBlockEntity())) return;
            List<String> lines = BlockInfo.lines(accessor.getBlockEntity());
            if (lines.isEmpty()) return;
            ListTag list = new ListTag();
            for (String line : lines) list.add(StringTag.valueOf(line));
            data.put(KEY, list);
        }
    }

    // Client side: shows the lines under the block's name.
    public enum Tooltip implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data == null || !data.contains(KEY)) return;
            ListTag list = data.getListOrEmpty(KEY);
            for (int i = 0; i < list.size(); i++) {
                String line = list.getStringOr(i, "");
                if (!line.isEmpty()) tooltip.add(Component.literal(line).withStyle(color(line)));
            }
        }

        // Problems stand out; everything else stays a calm grey.
        private static ChatFormatting color(String line) {
            String l = line.toLowerCase();
            if (l.contains("not formed") || l.contains("not built") || l.contains("incomplete") || l.contains("missing")
                    || l.contains("needs") || l.contains("not grounded") || l.contains("full") || l.contains("cut")) {
                return ChatFormatting.GOLD;
            }
            if (l.contains(" fm")) return ChatFormatting.AQUA;
            return ChatFormatting.GRAY;
        }
    }
}
