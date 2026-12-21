package com.flowershop;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.data.redis.port=1", "API_DOCS=true"})
class SwaggerTest extends ApiTest {

    @Test
    void everyEndpointIsDescribed() throws Exception {
        admin = null;                       // the page itself opens without login
        JsonNode api = read(getUrl("/v3/api-docs").andExpect(status().isOk()));
        int count = 0;
        for (var path : api.get("paths").properties()) {
            for (var endpoint : path.getValue().properties()) {
                String name = endpoint.getKey() + " " + path.getKey();
                assertTrue(endpoint.getValue().hasNonNull("summary"), "No @Operation summary: " + name);
                assertEquals(1, endpoint.getValue().get("tags").size(), "No @Tag: " + name);
                boolean needsLogin = path.getKey().startsWith("/api/admin/") && !path.getKey().matches(".*/log(in|out)");
                assertEquals(needsLogin, endpoint.getValue().has("security"), name);
                count++;
            }
        }
        assertEquals(52, count);
    }

    /** A link to a missing definition shows "Could not resolve reference" on the Swagger page. */
    @Test
    void everyLinkHasItsDefinition() throws Exception {
        for (int i = 0; i < 2; i++) {       // the second answer comes from the springdoc cache
            String text = getUrl("/v3/api-docs").andReturn().getResponse().getContentAsString();
            JsonNode api = json.readTree(text);
            var links = Pattern.compile("\"#(/components/[^\"]+)\"").matcher(text);
            int count = 0;
            while (links.find()) {
                assertFalse(api.at(links.group(1)).isMissingNode(), "Missing: " + links.group(1));
                count++;
            }
            assertTrue(count > 52);
        }
    }

    /** Swagger uses only the short class name. Two records with the same name would be mixed up. */
    @Test
    void sizesHaveTheirOwnFields() throws Exception {
        JsonNode api = read(getUrl("/v3/api-docs"));
        JsonNode add = sizeOf(api, "CreateProductRequest"), change = sizeOf(api, "UpdateProductRequest");
        assertTrue(add.has("stockQty") && !add.has("id"));
        assertTrue(change.has("id") && !change.has("stockQty"));
        JsonNode shop = sizeOf(api, "ProductPageResponse"), admin = sizeOf(api, "AdminProductResponse");
        assertTrue(shop.has("soldOut") && !shop.has("stockQty"));
        assertTrue(admin.has("stockQty") && !admin.has("soldOut"));
    }

    private static JsonNode sizeOf(JsonNode api, String product) {
        String link = api.at("/components/schemas/" + product + "/properties/variants/items/$ref").asString();
        return api.at(link.substring(1)).get("properties");
    }
}
