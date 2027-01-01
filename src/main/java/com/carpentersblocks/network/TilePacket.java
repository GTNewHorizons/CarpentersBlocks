package com.carpentersblocks.network;

import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.carpentersblocks.util.ModLogger;
import com.carpentersblocks.util.handler.EventHandler;

import cpw.mods.fml.common.eventhandler.Event;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;

public class TilePacket implements ICarpentersPacket {

    protected int x;
    protected int y;
    protected int z;

    public TilePacket() {}

    /**
     * Creates a packet that passes x, y, z coordinates.
     */
    public TilePacket(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Same checks as a normal right click on the block.
     */
    protected boolean canInteract(EntityPlayer entityPlayer, int side) {
        double reach = ((EntityPlayerMP) entityPlayer).theItemInWorldManager.getBlockReachDistance() + 1;
        // y, not y + 0.5, to match Hodgepodge's fixWrongBlockPlacementDistanceCheck. Vanilla's y + 0.5 rejects blocks
        // above the player that the client can reach.
        if (entityPlayer.getDistanceSq(x + 0.5D, y, z + 0.5D) >= reach * reach) return false;
        if (!entityPlayer.worldObj.canMineBlock(entityPlayer, x, y, z)) return false;

        PlayerInteractEvent pie = new PlayerInteractEvent(
                entityPlayer,
                PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK,
                x,
                y,
                z,
                side,
                entityPlayer.worldObj);
        EventHandler.IGNORE_INTERACT_EVENT = pie;
        final boolean cancelled = MinecraftForge.EVENT_BUS.post(pie);
        EventHandler.IGNORE_INTERACT_EVENT = null;
        if (cancelled || (pie.useBlock == Event.Result.DENY)) {
            ModLogger.logger.warn(
                    ModLogger.securityMarker,
                    "Player {} denied block interaction at {}, {}, {}",
                    entityPlayer.getGameProfile(),
                    x,
                    y,
                    z);
            return false;
        }
        return true;
    }

    @Override
    public void processData(EntityPlayer entityPlayer, ByteBufInputStream bbis) throws IOException {
        x = bbis.readInt();
        y = bbis.readInt();
        z = bbis.readInt();
    }

    @Override
    public void appendData(ByteBuf buffer) throws IOException {
        buffer.writeInt(x);
        buffer.writeInt(y);
        buffer.writeInt(z);
    }
}
