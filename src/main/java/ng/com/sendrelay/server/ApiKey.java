package ng.com.sendrelay.server;

/** The key making the call. */
public final class ApiKey {
    private final Relay relay;

    ApiKey(Relay relay) {
        this.relay = relay;
    }

    /** Revoke this key, at once. Use it when a person disconnects your app. */
    public Revoked revoke() {
        return relay.delete("/sdk/api-key", null, Revoked.class);
    }

    public record Revoked(String id, boolean revoked) {}
}
