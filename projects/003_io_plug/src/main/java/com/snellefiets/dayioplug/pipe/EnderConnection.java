package com.snellefiets.dayioplug.pipe;

import com.enderio.core.common.util.FluidUtil;
import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.plug.TileIoPlug;

/**
 * Fluid Conduits from EnderIO connect to everything that can have a tank and do not ask about the side. With this list
 * the plug at least keeps them away as long as it is set to "Items". Only loaded with EnderCore.
 */
public final class EnderConnection {

    private EnderConnection() {}

    public static void register() {
        FluidUtil.fluidReceptors.add(
            tank -> !(tank instanceof TileIoPlug plug) || plug.settings()
                .content() == Content.FLUID);
    }
}
