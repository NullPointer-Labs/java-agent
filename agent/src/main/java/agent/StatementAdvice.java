package agent;


import net.bytebuddy.asm.Advice;

public class StatementAdvice {
    @Advice.OnMethodEnter
    public static void enter() {
        QueryCounter.increment();

    }
}
