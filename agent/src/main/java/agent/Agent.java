package agent;

import java.lang.instrument.Instrumentation;

public class Agent {

    public static void premain(String args, Instrumentation instrumentation) {
        AgentArgs parsed = AgentArgs.parse(args);
        if (parsed.mode().equals("queries")) {
            QueryCounterAgent.install(instrumentation);
            return;
        }
        System.out.println("[agent] premain started, target=" + parsed.target());
        instrumentation.addTransformer(new DumpTransformer(parsed.target(), parsed.dumpDir()));
        if (!parsed.patchMethod().isEmpty()) {
            instrumentation.addTransformer(new PatchTransformer(parsed.target(), parsed.patchMethod(),
                    parsed.patchOld(), parsed.patchNew(), parsed.dumpDir()));
        }
    }
}
