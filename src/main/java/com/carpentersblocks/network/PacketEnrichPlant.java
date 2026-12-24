package com.carpentersblocks.network;

import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.carpentersblocks.tileentity.TEBase;
import com.carpentersblocks.util.EntityLivingUtil;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;

public class PacketEnrichPlant extends TilePacket {

    private int side;
    private int hexColor;

    public PacketEnrichPlant() {}

    /**
     * For the server to examine plant color, since it's a client-side only property.
     */
    public PacketEnrichPlant(int x, int y, int z, int side, int hexColor) {
        super(x, y, z);
        this.side = side;
        this.hexColor = hexColor;
    }

    @Override
    public void processData(EntityPlayer entityPlayer, ByteBufInputStream bbis) throws IOException {
        super.processData(entityPlayer, bbis);
        World world = entityPlayer.worldObj;
        side = bbis.readInt();
        hexColor = bbis.readInt();

        ItemStack itemStack = entityPlayer.getHeldItem();
        if (itemStack == null || itemStack.getItem() != Items.dye || itemStack.getItemDamage() != 15) return;
        if (!canInteract(entityPlayer, side)) return;

        TileEntity tile = world.getTileEntity(x, y, z);

        if (tile instanceof TEBase) {
            TEBase TE = (TEBase) tile;
            if (hexColor != 16777215 && !TE.hasAttribute(TE.ATTR_FERTILIZER)) {
                TE.addAttribute(TE.ATTR_FERTILIZER, new ItemStack(Items.dye, 1, 15));
                EntityLivingUtil.decrementCurrentSlot(entityPlayer);
            }
        }
    }

    @Override
    public void appendData(ByteBuf buffer) throws IOException {
        super.appendData(buffer);
        buffer.writeInt(side);
        buffer.writeInt(hexColor);
    }
}
