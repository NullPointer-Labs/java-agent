package agent;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.asm.AsmVisitorWrapper;

import java.lang.instrument.Instrumentation;

import static net.bytebuddy.matcher.ElementMatchers.*;

public class QueryCounterAgent {

    public static void install(Instrumentation instrumentation, boolean alreadyRunning) {
        AgentBuilder agent = new AgentBuilder.Default()
                .with(AgentBuilder.Listener.StreamWriting.toSystemError().withErrorsOnly());
        if (alreadyRunning) {
            agent = agent
                    .disableClassFormatChanges()
                    .with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION);
        }
        agent
                .type(named("org.postgresql.jdbc.PgPreparedStatement"))
                .transform((builder, type, loader, module, domain) -> builder.visit(statementAdvice()))
                .type(named("jakarta.servlet.http.HttpServlet"))
                .transform((builder, type, loader, module, domain) -> builder.visit(servletAdvice()))
                .installOn(instrumentation);
        System.out.println("[agent] query counter installed");

    }

    private static AsmVisitorWrapper statementAdvice() {
        return Advice.to(StatementAdvice.class)
                .on(named("execute").or(named("executeQuery")).or(named("executeUpdate"))
                        .and(takesNoArguments()));
    }

    private static AsmVisitorWrapper servletAdvice() {
        return Advice.to(ServletAdvice.class)
                .on(named("service").and(takesArgument(0, named("jakarta.servlet.ServletRequest"))));
    }
}
