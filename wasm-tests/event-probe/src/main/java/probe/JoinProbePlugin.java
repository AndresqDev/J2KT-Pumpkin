package probe;

import java.util.List;
import pumpkin.EventPriority;
import pumpkin.EventType;
import pumpkin.Logging;
import pumpkin.PluginContext;
import pumpkin.PluginMetadata;
import pumpkin.PumpkinPlugin;

/**
 * Minimal reproducer for the v0.2 player-event dispatch issue.
 *
 * The listener is intentionally a no-op. Registering it is enough to make
 * Pumpkin call the generated async `handle-event` export, which traps while
 * tearing down the borrowed event resource after the callback returns.
 */
public class JoinProbePlugin extends PumpkinPlugin {
    @Override
    public PluginMetadata metadata() {
        return new PluginMetadata(
                "j2kt-event-probe",
                "1.0.0",
                List.of(),
                "PlayerJoinEvent dispatch probe",
                List.of(),
                List.of());
    }

    @Override
    public void onLoad(PluginContext context) {
        Logging.log(Logging.Level.INFO, "event-probe loading");
        getEvents().listen(
                context,
                EventType.PLAYER_JOIN_EVENT,
                EventPriority.NORMAL,
                true,
                (srv, event) -> event);
        Logging.log(Logging.Level.INFO, "event-probe listener registered");
    }

    @Override
    public void onUnload(PluginContext context) {
        Logging.log(Logging.Level.INFO, "event-probe unloading");
    }
}
