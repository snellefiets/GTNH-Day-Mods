package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.Surface;

/** Which way a messenger takes. The names stand in the config file. */
public enum Strategy {

    ZIGZAG {

        @Override
        IWay from(Surface surface, int x, int z) {
            return new ZigzagWay(surface, x, z);
        }
    },
    SHORE {

        @Override
        IWay from(Surface surface, int x, int z) {
            return new ShoreWay(surface, x, z);
        }
    };

    abstract IWay from(Surface surface, int x, int z);
}
