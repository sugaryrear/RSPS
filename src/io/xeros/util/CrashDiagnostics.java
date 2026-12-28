package io.xeros.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public final class CrashDiagnostics {

    private static final Logger logger = LoggerFactory.getLogger(CrashDiagnostics.class);
    private static final Path DIAGNOSTICS_FILE = Paths.get("crash-diagnostics.txt").toAbsolutePath();
    private static final AtomicLong LAST_THREAD_DUMP = new AtomicLong();
    private static volatile String lastAction = "server starting";

    private CrashDiagnostics() {
    }

    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            reportThrowable("Uncaught exception on " + thread.getName(), throwable);
        });
        mark("crash diagnostics installed");
    }

    public static void mark(String action) {
        lastAction = action;
    }

    public static void reportThrowable(String message, Throwable throwable) {
        StringWriter stackTrace = new StringWriter();
        throwable.printStackTrace(new PrintWriter(stackTrace));
        write("[" + LocalDateTime.now() + "] " + message + System.lineSeparator()
                + "Last action: " + lastAction + System.lineSeparator()
                + stackTrace + System.lineSeparator());
        logger.error(message, throwable);
    }

    public static void reportSlowGameThread(long tookMs) {
        long now = System.currentTimeMillis();
        long previous = LAST_THREAD_DUMP.get();
        if (now - previous < 30_000L || !LAST_THREAD_DUMP.compareAndSet(previous, now)) {
            return;
        }

        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        StringBuilder builder = new StringBuilder();
        builder.append('[').append(LocalDateTime.now()).append("] Game thread took ")
                .append(tookMs).append("ms").append(System.lineSeparator());
        builder.append("Last action: ").append(lastAction).append(System.lineSeparator());

        ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(true, true);
        for (ThreadInfo threadInfo : threadInfos) {
            builder.append(System.lineSeparator()).append(threadInfo);
        }

        Map<Thread, StackTraceElement[]> stacks = Thread.getAllStackTraces();
        for (Map.Entry<Thread, StackTraceElement[]> entry : stacks.entrySet()) {
            if (!entry.getKey().getName().equals("GameThread")) {
                continue;
            }
            builder.append(System.lineSeparator()).append("Raw GameThread stack:")
                    .append(System.lineSeparator());
            for (StackTraceElement element : entry.getValue()) {
                builder.append("\tat ").append(element).append(System.lineSeparator());
            }
        }

        write(builder.append(System.lineSeparator()).toString());
    }

    private static synchronized void write(String text) {
        try {
            Files.writeString(
                    DIAGNOSTICS_FILE,
                    text,
                    StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("Unable to write crash diagnostics.", e);
        }
    }
}
