package com.storex.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class DiscordAppender extends AppenderBase<ILoggingEvent> {
    private String webhookUrl;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    @Override
    protected void append(ILoggingEvent eventObject) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return;
        }
        if (eventObject.getLevel().levelInt >= Level.ERROR_INT) {
            String message = eventObject.getFormattedMessage()
                    .replace("\\", "\\\\")
                    .replace(""", "\\"")
                    .replace("\n", "\\n");
            String payload = String.format(
                    "{"content":"🚨 **[ERROR]** `%s` - %s"}",
                    eventObject.getLoggerName(),
                    message
            );
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            httpClient.sendAsync(req, HttpResponse.BodyHandlers.discarding());
        }
    }
}
