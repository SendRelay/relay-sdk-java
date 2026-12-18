package ng.com.sendrelay.server;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AccountTest {
    @Test
    void brandingUpdateSendsOnlyTheFieldsSetWithNullToEmptyOne() throws Exception {
        Account.UpdateBrandingRequest request = new Account.UpdateBrandingRequest().displayName("Mama Put").whatsapp(null);
        assertEquals("{\"displayName\":\"Mama Put\",\"whatsapp\":null}", Relay.JSON.writeValueAsString(request));
    }
}
