package agent;

import java.lang.instrument.Instrumentation;

public class Agent {

    public static void premain(String args, Instrumentation instrumentation) {
        AgentArgs parsed = AgentArgs.parse(args);
        System.out.println("[agent] premain started, target=" + parsed.target());
        instrumentation.addTransformer(new DumpTransformer(parsed.target(), parsed.dumpDir()));
    }
}
