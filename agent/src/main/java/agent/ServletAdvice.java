package agent;

import jakarta.servlet.http.HttpServletRequest;
import net.bytebuddy.asm.Advice;

public class ServletAdvice {

    @Advice.OnMethodEnter
    public static long enter() {
        QueryCounter.start();
        return System.nanoTime();
    }

    @Advice.OnMethodExit(onThrowable = Throwable.class)
    public static void exit(@Advice.Enter long startNanos, @Advice.Argument(0) Object request) {
        if (request instanceof HttpServletRequest http) {
            QueryCounter.finish(http.getMethod(), http.getRequestURI(), startNanos);
        }
    }
}
