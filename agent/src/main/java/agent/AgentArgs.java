package agent;

import java.util.HashMap;
import java.util.Map;

public record AgentArgs(String mode, String target, String dumpDir, String patchMethod, String patchOld, String patchNew) {
    public static AgentArgs parse(String raw) {
        Map<String, String> values = new HashMap<>();
        if (raw != null) {
            for (String pair : raw.split(",")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) {
                    values.put(parts[0], parts[1]);
                }
            }
        }
        String mode = values.getOrDefault("mode", "");
        String target = values.getOrDefault("target", "");
        String dumpDir = values.getOrDefault("dump", "dump");
        String patchMethod = values.getOrDefault("patchMethod", "");
        String patchOld = values.getOrDefault("patchOld", "");
        String patchNew = values.getOrDefault("patchNew", "");
        return new AgentArgs(mode, target, dumpDir, patchMethod, patchOld, patchNew);
    }
}
