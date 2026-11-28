package com.rahulshinde.automation.common;

import java.time.Instant;

public record EmailSummary(String from, String subject, Instant receivedAt, String body) {
}
