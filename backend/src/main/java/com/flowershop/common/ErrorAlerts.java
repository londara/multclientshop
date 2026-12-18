package com.flowershop.common;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sends a short chat message (Slack, Discord or Google Chat webhook) when the backend logs an ERROR.
 * Off when ALERT_WEBHOOK_URL is empty.
 *
 * Safe by design:
 * - Only https addresses are used.
 * - The message holds the time, the place, the error type and the request id. Never the error text,
 *   the stack trace, or any data of a customer, because the chat is outside the server.
 * - At most one message in "minutes-between". The errors in between are counted and told in the next one.
 * - Sending happens in the background with a 5 second limit, so it never slows down the shop.
 */
@Component
public class ErrorAlerts extends AppenderBase<ILoggingEvent> {
    private static final Logger log = LoggerFactory.getLogger(ErrorAlerts.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final URI webhook;
    private final long gapMillis;
    private final ZoneId zone;
    private final AtomicLong lastSent = new AtomicLong(0);
    private final AtomicInteger skipped = new AtomicInteger(0);
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    ErrorAlerts(@Value("${app.alert.webhook-url}") String url,
                @Value("${app.alert.minutes-between}") long minutes,
                @Value("${app.time-zone}") String zone) {
        this.webhook = checked(url.strip());
        this.gapMillis = Duration.ofMinutes(Math.max(1, minutes)).toMillis();
        this.zone = ZoneId.of(zone);
    }

    private static URI checked(String url) {
        if (url.isEmpty()) return null;
        try {
            URI uri = URI.create(url);
            if ("https".equals(uri.getScheme()) && uri.getHost() != null) return uri;
        } catch (IllegalArgumentException ignored) {
            // handled below
        }
        throw new IllegalStateException("ALERT_WEBHOOK_URL must be an https:// address, or empty");
    }

    /** Listens to every log line of the whole backend. */
    @PostConstruct
    void listen() {
        if (webhook == null) return;
        var context = (LoggerContext) LoggerFactory.getILoggerFactory();
        setContext(context);
        setName("error-alerts");
        start();
        context.getLogger(Logger.ROOT_LOGGER_NAME).addAppender(this);
        log.info("Error alerts are on, to {}", webhook.getHost());
    }

    @PreDestroy
    void stopListening() {
        if (!isStarted()) return;
        ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Logger.ROOT_LOGGER_NAME).detachAppender(this);
        stop();
    }

    @Override
    protected void append(ILoggingEvent event) {
        if (!event.getLevel().isGreaterOrEqual(Level.ERROR)) return;
        if (event.getLoggerName().equals(ErrorAlerts.class.getName())) return;   // never about itself
        long now = System.currentTimeMillis();
        long last = lastSent.get();
        if (now - last < gapMillis || !lastSent.compareAndSet(last, now)) {
            skipped.incrementAndGet();
            return;
        }
        send(text(event, skipped.getAndSet(0)));
    }

    private String text(ILoggingEvent event, int before) {
        String place = event.getLoggerName();
        place = place.substring(place.lastIndexOf('.') + 1);
        var error = event.getThrowableProxy();
        String requestId = event.getMDCPropertyMap().getOrDefault(RequestIdFilter.KEY, "-");
        var text = new StringBuilder("Flower shop backend: ERROR\n")
                .append("Time: ").append(TIME.format(Instant.ofEpochMilli(event.getTimeStamp()).atZone(zone))).append('\n')
                .append("Where: ").append(place).append('\n')
                .append("Type: ").append(error == null ? "-" : error.getClassName()).append('\n')
                .append("Request id: ").append(requestId).append('\n');
        if (before > 0) text.append("Also ").append(before).append(" more error(s) since the last message\n");
        return text.append("Look in the log file for the details.").toString();
    }

    private void send(String text) {
        String json = "{\"text\":\"" + escape(text) + "\",\"content\":\"" + escape(text) + "\"}";
        var request = HttpRequest.newBuilder(webhook)
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        http.sendAsync(request, HttpResponse.BodyHandlers.discarding()).whenComplete((res, e) -> {
            // WARN, not ERROR, so a failed alert never starts another alert
            if (e != null) log.warn("The error alert could not be sent: {}", e.getClass().getSimpleName());
            else if (res.statusCode() >= 300) log.warn("The error alert was refused: HTTP {}", res.statusCode());
        });
    }

    private static String escape(String text) {
        var out = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.toString();
    }
}
