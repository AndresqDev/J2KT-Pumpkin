package probe;

import java.util.List;
import pumpkin.Command;
import pumpkin.Logging;
import pumpkin.Permission;
import pumpkin.PluginContext;
import pumpkin.PluginMetadata;
import pumpkin.PumpkinPlugin;
import pumpkin.TextComponent;

/**
 * Player command probe: no event listeners, one namespaced command permission.
 *
 * The permission node must contain a colon. Without it Pumpkin registers the
 * node as written but builds the command requirement as
 * `plugin-name:plugin-name.node`, so players are denied.
 */
public class CommandProbePlugin extends PumpkinPlugin {
    @Override
    public PluginMetadata metadata() {
        return new PluginMetadata(
                "j2kt-command-probe",
                "1.0.0",
                List.of(),
                "Player command probe",
                List.of(),
                List.of("j2kt-command-probe:use"));
    }

    @Override
    public void onLoad(PluginContext context) {
        Logging.log(Logging.Level.INFO, "command-probe loading");
        context.registerPermission(new Permission(
                "j2kt-command-probe:use",
                "Allows using the probe command",
                Permission.PermissionDefault.ALLOW,
                List.of()));
        Command command = new Command(List.of("j2ktprobe"), "Runs the probe command");
        getCommands().register(context, command, "j2kt-command-probe:use", (sender, srv, args) -> {
            Logging.log(Logging.Level.INFO, "command-probe invoked by " + sender.getName());
            sender.sendMessage(TextComponent.text("probe command ok for " + sender.getName()));
            return 1;
        });
        Logging.log(Logging.Level.INFO, "command-probe registered");
    }

    @Override
    public void onUnload(PluginContext context) {
        Logging.log(Logging.Level.INFO, "command-probe unloading");
    }
}
