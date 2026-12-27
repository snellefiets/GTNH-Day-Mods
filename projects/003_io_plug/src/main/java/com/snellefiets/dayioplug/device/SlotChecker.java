package com.snellefiets.dayioplug.device;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.snellefiets.dayioplug.DayIoPlugConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Remembers per model and number of slots what has turned out, until the server stops. What the common items do not
 * settle, it keeps checking in the background, spread over many ticks.
 */
public final class SlotChecker {

    private static final Map<String, Findings> FINDINGS = new HashMap<>();

    /**
     * If the number of slots changes with the contents, it checks thoroughly only once. Otherwise it would never
     * finish.
     */
    private static final Set<String> THOROUGH = new HashSet<>();

    /** Still to be checked thoroughly, each with a device that is there for it. */
    private static final Map<Findings, NeighborDevice> PENDING = new LinkedHashMap<>();

    static Findings findings(NeighborDevice device) {
        String model = device.model();
        String name = model + "/" + device.slotCount();
        Findings findings = FINDINGS.get(name);
        if (findings == null) {
            findings = new Findings(device, !THOROUGH.contains(model));
            FINDINGS.put(name, findings);
            if (findings.isUnfinished()) THOROUGH.add(model);
            enqueue(findings, device);
        }
        return findings;
    }

    static void enqueue(Findings findings, NeighborDevice device) {
        if (findings.isUnfinished() && !PENDING.containsKey(findings)) PENDING.put(findings, device);
    }

    @SubscribeEvent
    public void afterEachTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long deadline = System.nanoTime() + DayIoPlugConfig.Devices.checkMillisPerTick * 1_000_000L;
        while (!PENDING.isEmpty() && System.nanoTime() < deadline) {
            Findings findings = PENDING.keySet()
                .iterator()
                .next();
            NeighborDevice device = PENDING.get(findings);
            if (device.isStillThere()) findings.askThoroughly(device, deadline);
            // If the device was removed, this goes on with the next one of the same model
            if (!findings.isUnfinished() || !device.isStillThere()) PENDING.remove(findings);
        }
    }

    /** At the next start other mods or recipes may be there. */
    public static void clear() {
        FINDINGS.clear();
        THOROUGH.clear();
        PENDING.clear();
        CrashGuard.clear();
    }
}
