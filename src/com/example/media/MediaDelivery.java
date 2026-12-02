package com.example.media;

record MediaRequest(String assetId, String creatorId, long bytes) {}
record DeliveryPlan(String assetId, String processingJob, String route, String creatorId) {}

final class MediaDelivery {
    static DeliveryPlan plan(MediaRequest request, String flagValue) {
        String route = flagValue.equalsIgnoreCase("treatment") ? "new-processor" : "incumbent";
        return new DeliveryPlan(request.assetId(), "process-" + request.assetId(), route, request.creatorId());
    }
}
