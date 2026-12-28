package io.xeros.util;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Keeps a bounded copy of recent console output so shutdown can dump the tail.
 */
public final class ConsoleHistory {

    private static final int MAX_LINES = 10;
    private static final Charset CHARSET = Charset.defaultCharset();
    private static final String LOG_PATTERN = "%d{HH:mm:ss.SSS} [%t] %-5level %logger{999} - %msg%n";
    private static final Path HISTORY_FILE = Paths.get("consolehistory.txt").toAbsolutePath();

    private static final Deque<String> lines = new ArrayDeque<>();
    private static final AtomicBoolean installed = new AtomicBoolean(false);
    private static final AtomicBoolean dumped = new AtomicBoolean(false);

    private static volatile PrintStream originalOut;
    private static volatile PrintStream originalErr;
    private static volatile CaptureOutputStream stdoutCapture;
    private static volatile CaptureOutputStream stderrCapture;

    private ConsoleHistory() {
    }

    public static void install() {
        if (!installed.compareAndSet(false, true)) {
            return;
        }

        LoggerContext context = null;
        try {
            context = (LoggerContext) LoggerFactory.getILoggerFactory();
        } catch (Throwable ignored) {
            // If Logback is unavailable we still capture direct console writes.
        }

        originalOut = System.out;
        originalErr = System.err;

        stdoutCapture = new CaptureOutputStream(originalOut);
        stderrCapture = new CaptureOutputStream(originalErr);

        System.setOut(new OutstreamStyle(new PrintStream(stdoutCapture, true)));
        System.setErr(new PrintStream(stderrCapture, true));

        if (context != null) {
            attachLogbackAppender(context);
        }
    }

    public static void dumpLastLines() {
        if (!installed.get() || !dumped.compareAndSet(false, true)) {
            return;
        }

        if (stdoutCapture != null) {
            stdoutCapture.flushPending();
        }
        if (stderrCapture != null) {
            stderrCapture.flushPending();
        }

        PrintStream out = originalOut != null ? originalOut : System.out;
        synchronized (lines) {
            out.println("---- Last 10 console lines before shutdown ----");
            if (lines.isEmpty()) {
                out.println("(no console history captured)");
            } else {
                for (String line : lines) {
                    out.println(line);
                }
            }
            out.println("---- End console lines ----");
            out.flush();
        }

        writeHistoryFile();
    }

    private static void attachLogbackAppender(LoggerContext context) {
        try {
            ch.qos.logback.classic.Logger rootLogger = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
            RecentLogAppender appender = new RecentLogAppender();
            appender.setContext(context);
            appender.start();
            rootLogger.addAppender(appender);
        } catch (Throwable t) {
            if (originalErr != null) {
                originalErr.println("Failed to attach console history appender: " + t.getMessage());
            }
        }
    }

    private static void recordLine(String line) {
        synchronized (lines) {
            lines.addLast(line);
            while (lines.size() > MAX_LINES) {
                lines.removeFirst();
            }
        }
    }

    private static void writeHistoryFile() {
        try {
            Path parent = HISTORY_FILE.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            StringBuilder builder = new StringBuilder();
            builder.append("---- Last 10 console lines before shutdown ----").append(System.lineSeparator());
            synchronized (lines) {
                if (lines.isEmpty()) {
                    builder.append("(no console history captured)").append(System.lineSeparator());
                } else {
                    for (String line : lines) {
                        builder.append(line).append(System.lineSeparator());
                    }
                }
            }
            builder.append("---- End console lines ----").append(System.lineSeparator());
            Files.writeString(
                    HISTORY_FILE,
                    builder.toString(),
                    CHARSET,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            if (originalErr != null) {
                originalErr.println("Failed to write console history file: " + e.getMessage());
            }
        }
    }

    private static void appendFormatted(String formatted) {
        int start = 0;
        for (int i = 0; i < formatted.length(); i++) {
            char c = formatted.charAt(i);
            if (c == '\n') {
                int end = i;
                if (end > start && formatted.charAt(end - 1) == '\r') {
                    end--;
                }
                recordLine(formatted.substring(start, end));
                start = i + 1;
            }
        }

        if (start < formatted.length()) {
            recordLine(formatted.substring(start));
        }
    }

    private static final class CaptureOutputStream extends OutputStream {

        private final OutputStream delegate;
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        private CaptureOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public synchronized void write(int b) throws IOException {
            delegate.write(b);
            captureByte(b);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
            for (int i = off; i < off + len; i++) {
                captureByte(b[i]);
            }
        }

        @Override
        public synchronized void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public synchronized void close() throws IOException {
            flushPending();
            delegate.flush();
        }

        private void captureByte(int b) {
            if (b == '\n') {
                emitLine();
            } else if (b != '\r') {
                buffer.write(b);
            }
        }

        private void emitLine() {
            String line = new String(buffer.toByteArray(), CHARSET);
            buffer.reset();
            recordLine(line);
        }

        private synchronized void flushPending() {
            if (buffer.size() > 0) {
                emitLine();
            }
        }
    }

    private static final class RecentLogAppender extends AppenderBase<ILoggingEvent> {

        private PatternLayout layout;

        @Override
        public void start() {
            layout = new PatternLayout();
            layout.setContext(getContext());
            layout.setPattern(LOG_PATTERN);
            layout.start();
            super.start();
        }

        @Override
        protected void append(ILoggingEvent eventObject) {
            if (layout == null) {
                return;
            }
            String formatted;
            synchronized (layout) {
                formatted = layout.doLayout(eventObject);
            }
            if (formatted != null && !formatted.isEmpty()) {
                appendFormatted(formatted);
            }
        }
    }
}
