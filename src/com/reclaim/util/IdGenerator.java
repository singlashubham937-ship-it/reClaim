package com.reclaim.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static int userCounter = 1;
    private static int itemCounter = 1;
    private static int claimCounter = 1;
    private static int handoverCounter = 1;
    private static int lostReportCounter = 1;
    private static int auditLogCounter = 1;
    private static final AtomicInteger notificationCounter = new AtomicInteger(1);

    private IdGenerator() {}

    public static int nextUserId() { return userCounter++; }
    public static int nextItemId() { return itemCounter++; }
    public static int nextClaimId() { return claimCounter++; }
    public static int nextHandoverId() { return handoverCounter++; }
    public static int nextLostReportId() { return lostReportCounter++; }
    public static int nextAuditLogId() { return auditLogCounter++; }
    public static int nextNotificationId() { return notificationCounter.getAndIncrement(); }

    public static void resetAll() {
        userCounter = 1; itemCounter = 1; claimCounter = 1;
        handoverCounter = 1; lostReportCounter = 1;
        auditLogCounter = 1; notificationCounter.set(1);
    }
}
