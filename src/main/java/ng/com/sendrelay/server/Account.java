package ng.com.sendrelay.server;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The key's own account: whether it can go live and what's missing, and the business profile its
 * tracking pages show (Settings › Tracking page on the dashboard), which an app acting for the
 * business can also edit. Works for a live key before the business is verified.
 */
public final class Account {
    private final Relay relay;

    Account(Relay relay) {
        this.relay = relay;
    }

    /** The account, its verification and its branding. */
    public Details get() {
        return relay.get("/sdk/account", null, Details.class);
    }

    /**
     * Change the business profile tracking pages show, with the dashboard's rules: the logo must be this
     * account's own upload and the website link must be on the profile's website. Needs a key with the
     * {@code branding:write} permission.
     */
    public Branding updateBranding(UpdateBrandingRequest request) {
        return relay.patch("/sdk/account/branding", request, Branding.class);
    }

    /**
     * Somewhere to upload a new logo (at most 1 MB). PUT the image to {@code uploadUrl} with the same
     * {@code Content-Type}, then pass {@code key} to {@link UpdateBrandingRequest#logo}.
     */
    public LogoUpload createLogoUpload(CreateLogoUploadRequest request) {
        return relay.post("/sdk/account/branding/logo-upload", request, null, LogoUpload.class);
    }

    // ── Requests ─────────────────────────────────────────────────────────────

    /**
     * Changes only the fields you set; set one to {@code null} to empty it.
     *
     * <pre>{@code new Account.UpdateBrandingRequest().displayName("Mama Put").whatsapp(null)}</pre>
     */
    public static final class UpdateBrandingRequest {
        private final Map<String, Object> fields = new LinkedHashMap<>();

        public UpdateBrandingRequest() {}

        @JsonCreator
        static UpdateBrandingRequest of(Map<String, Object> fields) {
            UpdateBrandingRequest request = new UpdateBrandingRequest();
            request.fields.putAll(fields);
            return request;
        }

        public UpdateBrandingRequest displayName(String value) {
            fields.put("displayName", value);
            return this;
        }

        /** The {@code key} from {@link #createLogoUpload}, once the image is uploaded. */
        public UpdateBrandingRequest logo(String value) {
            fields.put("logo", value);
            return this;
        }

        /** A colour like {@code #0A8A5C}. */
        public UpdateBrandingRequest accentColor(String value) {
            fields.put("accentColor", value);
            return this;
        }

        public UpdateBrandingRequest supportPhone(String value) {
            fields.put("supportPhone", value);
            return this;
        }

        public UpdateBrandingRequest supportEmail(String value) {
            fields.put("supportEmail", value);
            return this;
        }

        public UpdateBrandingRequest whatsapp(String value) {
            fields.put("whatsapp", value);
            return this;
        }

        /** "Back to store": an https page on the business profile's website. */
        public UpdateBrandingRequest websiteUrl(String value) {
            fields.put("websiteUrl", value);
            return this;
        }

        /** The fields set, with {@code null} for those being emptied. */
        public Map<String, Object> fields() {
            return Collections.unmodifiableMap(fields);
        }

        // A JSON object node keeps the explicit nulls the client's mapper would otherwise drop.
        @JsonValue
        ObjectNode body() {
            ObjectNode body = JsonNodeFactory.instance.objectNode();
            fields.forEach((key, value) -> {
                if (value == null) body.putNull(key);
                else body.put(key, value.toString());
            });
            return body;
        }
    }

    /** {@code contentType} is image/png, image/jpeg or image/webp. */
    public record CreateLogoUploadRequest(String contentType) {}

    // ── Responses ────────────────────────────────────────────────────────────

    /** What tracking pages show for fields left empty: the business profile's own. */
    public record BrandingDefaults(String name, String supportPhone, String supportEmail, String website) {}

    /**
     * The business profile tracking pages show. Empty fields fall back to {@code defaults}.
     * {@code brandingActive} says whether live tracking pages show the custom name, logo and website
     * link: true once the business is verified.
     */
    public record Branding(
            String displayName,
            String logoUrl,
            String accentColor,
            String supportPhone,
            String supportEmail,
            String whatsapp,
            String websiteUrl,
            String updatedAt,
            boolean brandingActive,
            BrandingDefaults defaults) {}

    /**
     * {@code status} is NOT_VERIFIED, PENDING, UPDATE_PENDING, VERIFIED or REJECTED; {@code missing}
     * lists business profile fields still to fill in; {@code verifyUrl} is the dashboard page to do it.
     */
    public record Verification(
            String status, List<String> missing, String rejectionNote, String verifyUrl, IndividualVerification individual) {}

    /**
     * Where an individual's steps stand (null for businesses). {@code phone} is NEEDED, VERIFIED or
     * UNAVAILABLE; {@code identity} is NEEDED, WAITING, REVIEW, PASSED, REJECTED or UNAVAILABLE.
     */
    public record IndividualVerification(String phone, String identity) {}

    /** An individual's caps and today's use (Lagos day), in kobo. */
    public record Limits(long maxWalletBalance, long dailySpend, int dailyTasks, LimitsToday today) {}

    /** What an individual has used today, in kobo. */
    public record LimitsToday(String day, long spend, int tasks) {}

    /**
     * The key's account. {@code mode} is the key's mode, "live" or "test"; {@code kind} is BUSINESS, or
     * INDIVIDUAL for a person who signed up from a first-party app (null from older servers: read it as
     * BUSINESS); {@code liveEnabled} says whether live keys work (the business profile, or the individual's
     * identity, is verified); {@code limits} is null for businesses.
     */
    public record Details(
            String id,
            String name,
            String mode,
            String kind,
            boolean liveEnabled,
            Limits limits,
            Verification verification,
            Branding branding) {}

    /** PUT the image to {@code uploadUrl} with {@code Content-Type: contentType} before {@code expiresAt}. */
    public record LogoUpload(String uploadUrl, String key, String contentType, long maxFileSize, String expiresAt) {}
}
