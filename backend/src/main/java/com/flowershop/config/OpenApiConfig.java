package com.flowershop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.Set;

/** The text of the Swagger page. Used only when API_DOCS=true. */
@Configuration
@ConditionalOnProperty("springdoc.api-docs.enabled")
public class OpenApiConfig {
    private static final String LOGIN = "bearerToken";
    private static final Set<String> NO_LOGIN = Set.of("/api/admin/login", "/api/admin/logout");
    private static final String GUIDE = """
            API of the flower shop: one shop, cash only.

            **Shop** endpoints are open to everyone. **Admin** endpoints need a login:
            1. Open *Admin: login*, choose `POST /api/admin/login`, then **Try it out**.
            2. Enter your email and password, then **Execute**. The answer has a `token`.
            3. Copy the token, choose **Authorize**, paste it there without the word Bearer, and choose **Authorize** again.

            The token works for 8 hours. Swagger then sends `Authorization: Bearer (token)` for you.

            **Roles:** `ADMIN` can do everything. `STAFF` can handle orders and stock, and can read products,
            categories and customers. `STAFF` cannot refund or reopen orders. Other requests give 403 `FORBIDDEN`.

            **Money** is in cents: `2500` means $25.00.
            **Pages** start at 0, and `size` can be 1 to 100.
            **Errors** always have a `code`, such as `OUT_OF_STOCK`. Use the code to choose the message to show.

            This page uses your real database. Everything you send here is really saved.
            """;

    @Bean
    OpenAPI shopApi() {
        return new OpenAPI()
                .info(new Info().title("Flower shop API").version("1.0").description(GUIDE))
                .tags(List.of(
                        tag("Shop: information", "Shop details and delivery times"),
                        tag("Shop: products", "Categories and products for customers"),
                        tag("Shop: cart and orders", "Check a cart, place an order and track it"),
                        tag("Admin: login", "Log in and log out"),
                        tag("Admin: my account", "Profile, password and photo"),
                        tag("Admin: dashboard", "Numbers for the first page. ADMIN only"),
                        tag("Admin: orders", "Order status, cash, cancel and refund"),
                        tag("Admin: products", "Products, sizes and photos. STAFF can only read"),
                        tag("Admin: stock", "Change stock and see its history"),
                        tag("Admin: categories", "Groups of products. STAFF can only read"),
                        tag("Admin: customers", "People who placed an order"),
                        tag("Admin: settings", "Shop details, images and delivery times. ADMIN only"),
                        tag("Admin: staff", "Accounts for the people who work in the shop. ADMIN only")))
                .components(new Components()
                        .addSecuritySchemes(LOGIN, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                                .description("Paste only the token from POST /api/admin/login, without the word Bearer")));
    }

    /** Adds the login and the common errors to every endpoint, so controllers do not repeat them. */
    @Bean
    OpenApiCustomizer loginAndErrors() {
        return api -> {
            // Added here, because springdoc removes schemas that no controller uses
            api.getComponents().addSchemas("ApiError", errorSchema());
            api.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) ->
                    addLoginAndErrors(path, operation)));
        };
    }

    private static void addLoginAndErrors(String path, Operation operation) {
        var responses = operation.getResponses();
        if (path.startsWith("/api/admin/") && !NO_LOGIN.contains(path)) {
            operation.addSecurityItem(new SecurityRequirement().addList(LOGIN));
            responses.addApiResponse("401", new ApiResponse().description("Log in first. The answer is empty"));
            responses.addApiResponse("403", new ApiResponse().description("Your role cannot do this"));
        }
        responses.addApiResponse("default", new ApiResponse().description("An error, with a `code`")
                .content(new Content().addMediaType("application/problem+json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ApiError")))));
    }

    private static Schema<?> errorSchema() {
        return new ObjectSchema()
                .addProperty("status", new IntegerSchema().example(409))
                .addProperty("title", new StringSchema().example("Conflict"))
                .addProperty("detail", new StringSchema().example("មានទំនិញមួយអស់ស្តុកហើយ"))
                .addProperty("code", new StringSchema().example("OUT_OF_STOCK"))
                .addProperty("fields", new MapSchema().additionalProperties(new StringSchema())
                        .description("Only with INVALID_INPUT: the wrong fields and why"));
    }

    private static Tag tag(String name, String description) {
        return new Tag().name(name).description(description);
    }
}
