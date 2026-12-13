package agent;

import java.lang.instrument.Instrumentation;

public class Agent {

    public static void premain(String args, Instrumentation instrumentation) {
        AgentArgs parsed = AgentArgs.parse(args);
        if (parsed.mode().equals("queries")) {
            QueryCounterAgent.install(instrumentation, false);
            return;
        }
        System.out.println("[agent] premain started, target=" + parsed.target());
        instrumentation.addTransformer(new DumpTransformer(parsed.target(), parsed.dumpDir()));
        if (!parsed.patchMethod().isEmpty()) {
            instrumentation.addTransformer(new PatchTransformer(parsed.target(), parsed.patchMethod(),
                    parsed.patchOld(), parsed.patchNew(), parsed.dumpDir()));
        }
    }

    public static void agentmain(String args, Instrumentation instrumentation) {
        System.out.println("[agent] attached to the running process");
        AgentArgs parsed = AgentArgs.parse(args);
        if (parsed.mode().equals("queries")) {
            QueryCounterAgent.install(instrumentation, true);
        }
        if (parsed.mode().equals("hotfix")) {
            applyHotfix(instrumentation, parsed.dumpDir());
        }
    }

    private static void applyHotfix(Instrumentation instrumentation, String dumpDir) {
        String serviceName = HotfixTransformer.SERVICE.replace('/', '.');
        for (Class<?> loaded : instrumentation.getAllLoadedClasses()) {
            if (loaded.getName().equals(serviceName)) {
                instrumentation.addTransformer(new HotfixTransformer(dumpDir), true);
                try {
                    instrumentation.retransformClasses(loaded);
                    System.out.println("[agent] retransformed " + serviceName);
                } catch (Exception e) {
                    System.out.println("[agent] retransform failed: " + e);
                }
                return;
            }
        }
        System.out.println("[agent] " + serviceName + " is not loaded yet");
    }
}
