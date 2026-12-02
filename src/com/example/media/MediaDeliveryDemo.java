package com.example.media;

public final class MediaDeliveryDemo {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: MediaDeliveryDemo <user-id> <existing-flag-key>");
        }
        String apiKey = System.getenv("INFRAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String userId = args[0];
        String flagKey = args[1];
        InfraiClient client = new InfraiClient(apiKey);
        client.getUser(userId);
        String flagEnvelope = client.getFlagValue(flagKey, userId);
        String value = flagEnvelope.toLowerCase().contains("treatment") ? "treatment" : "control";
        DeliveryPlan plan = MediaDelivery.plan(new MediaRequest("asset-001", "creator-001", 2400000L), value);
        System.out.println(plan);
    }
}
