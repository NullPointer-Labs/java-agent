package attach;

import com.sun.tools.attach.VirtualMachine;

import java.nio.file.Path;

public class Attach {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: attach <pid> <agent.jar> [agent-args]");
            System.exit(1);
        }
        String pid = args[0];
        String agentJar = Path.of(args[1]).toAbsolutePath().toString();
        String agentArgs = args.length > 2 ? args[2] : "";

        VirtualMachine vm = VirtualMachine.attach(pid);
        try {
            System.out.println("attached to " + pid + ", loading " + agentJar);
            vm.loadAgent(agentJar, agentArgs);
            System.out.println("agent loaded");
        } finally {
            vm.detach();
        }
    }
}
