package com.example.media;

public final class MediaDeliveryTest {
    public static void main(String[] args) {
        MediaRequest request = new MediaRequest("asset-77", "creator-9", 1024L);
        DeliveryPlan control = MediaDelivery.plan(request, "control");
        require(control.route().equals("incumbent"), "control must use incumbent");
        require(control.processingJob().equals("process-asset-77"), "job must retain asset id");
        DeliveryPlan treatment = MediaDelivery.plan(request, "treatment");
        require(treatment.route().equals("new-processor"), "treatment must use new processor");
        require(treatment.creatorId().equals("creator-9"), "delivery must retain creator");
        System.out.println("media delivery decision: PASS");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
