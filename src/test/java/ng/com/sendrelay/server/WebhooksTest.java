package ng.com.sendrelay.server;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WebhooksTest {
    @Test
    void anUnsetSecretIsNeverValid() {
        // What System.getenv returns for a variable that is not set.
        Webhooks.Verification result = Webhooks.verifySignature("{}", "t=1761696000,v1=00", null);
        assertEquals(new Webhooks.Verification(false, "Missing webhook secret"), result);
    }
}
