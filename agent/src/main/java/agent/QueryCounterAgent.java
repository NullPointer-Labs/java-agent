package agent;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.asm.AsmVisitorWrapper;

import java.lang.instrument.Instrumentation;

import static net.bytebuddy.matcher.ElementMatchers.named;
import static net.bytebuddy.matcher.ElementMatchers.takesNoArguments;

public class QueryCounterAgent {

    public static void install(Instrumentation instrumentation) {
        new AgentBuilder.Default()
                .type(named("org.postgresql.jdbc.PgPreparedStatement"))
                .transform((builder, type, loader, module, domain) -> builder.visit(statementAdvice()))
                .installOn(instrumentation);
        System.out.println("[agent] query counter installed");

    }

    private static AsmVisitorWrapper statementAdvice() {
        return Advice.to(StatementAdvice.class)
                .on(named("execute").or(named("executeQuery")).or(named("executeUpdate"))
                        .and(takesNoArguments()));
    }
}
