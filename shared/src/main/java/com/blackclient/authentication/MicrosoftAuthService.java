package com.blackclient.authentication;

import com.blackclient.utilities.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

/**
 * Implements the official Microsoft OAuth 2.0 Device Code authentication chain
 * for Minecraft: Java Edition:
 * 1. Microsoft Identity Platform Device Code -> Access/Refresh token
 * 2. Xbox Live user authentication
 * 3. XSTS authorization
 * 4. Minecraft Services login_with_xbox
 * 5. Minecraft profile fetch (UUID + username)
 */
public class MicrosoftAuthService {
    private static final String DEVICE_CODE_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode";
    private static final String TOKEN_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token";
    private static final String XBL_AUTH_URL = "https://user.auth.xboxlive.com/user/authenticate";
    private static final String XSTS_AUTH_URL = "https://xsts.auth.xboxlive.com/xsts/authorize";
    private static final String MC_LOGIN_URL = "https://api.minecraftservices.com/authentication/login_with_xbox";
    private static final String MC_PROFILE_URL = "https://api.minecraftservices.com/minecraft/profile";
    private static final String SCOPE = "XboxLive.signin offline_access";

    public record DeviceCodeResponse(
            String deviceCode,
            String userCode,
            String verificationUri,
            int expiresInSeconds,
            int intervalSeconds,
            String message
    ) {}

    private final HttpClient http;

    public MicrosoftAuthService() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public DeviceCodeResponse requestDeviceCode(String clientId) throws IOException, InterruptedException {
        validateClientId(clientId);
        String body = "client_id=" + enc(clientId) + "&scope=" + enc(SCOPE);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(DEVICE_CODE_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonUtil.parseObject(resp.body());
        if (resp.statusCode() >= 400) {
            throw new IOException("Microsoft device code request failed: " + extractError(json));
        }
        return new DeviceCodeResponse(
                json.get("device_code").getAsString(),
                json.get("user_code").getAsString(),
                json.get("verification_uri").getAsString(),
                json.get("expires_in").getAsInt(),
                json.has("interval") ? json.get("interval").getAsInt() : 5,
                json.has("message") ? json.get("message").getAsString() : ""
        );
    }

    public Account pollAndAuthenticate(String clientId, DeviceCodeResponse deviceCode, java.util.function.BooleanSupplier cancelled)
            throws IOException, InterruptedException {
        validateClientId(clientId);
        long deadline = System.currentTimeMillis() + deviceCode.expiresInSeconds() * 1000L;
        int intervalMs = Math.max(3, deviceCode.intervalSeconds()) * 1000;

        while (System.currentTimeMillis() < deadline) {
            if (cancelled.getAsBoolean()) {
                throw new InterruptedException("Authentication cancelled by user.");
            }
            String body = "grant_type=" + enc("urn:ietf:params:oauth:grant-type:device_code")
                    + "&client_id=" + enc(clientId)
                    + "&device_code=" + enc(deviceCode.deviceCode());
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(TOKEN_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            JsonObject json = JsonUtil.parseObject(resp.body());
            if (resp.statusCode() == 200) {
                String msAccess = json.get("access_token").getAsString();
                String msRefresh = json.has("refresh_token") ? json.get("refresh_token").getAsString() : "";
                return completeMinecraftLogin(msAccess, msRefresh);
            }
            String error = json.has("error") ? json.get("error").getAsString() : "unknown_error";
            if ("authorization_pending".equals(error)) {
                Thread.sleep(intervalMs);
                continue;
            }
            if ("slow_down".equals(error)) {
                intervalMs += 2000;
                Thread.sleep(intervalMs);
                continue;
            }
            throw new IOException("Microsoft sign-in failed: " + extractError(json));
        }
        throw new IOException("Device code expired before sign-in completed.");
    }

    public Account refresh(String clientId, Account existing) throws IOException, InterruptedException {
        validateClientId(clientId);
        if (existing.refreshToken == null || existing.refreshToken.isBlank()) {
            throw new IOException("No refresh token available for " + existing.username);
        }
        String body = "client_id=" + enc(clientId)
                + "&refresh_token=" + enc(existing.refreshToken)
                + "&grant_type=refresh_token"
                + "&scope=" + enc(SCOPE);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonUtil.parseObject(resp.body());
        if (resp.statusCode() >= 400) {
            throw new IOException("Token refresh failed: " + extractError(json));
        }
        String msAccess = json.get("access_token").getAsString();
        String msRefresh = json.has("refresh_token") ? json.get("refresh_token").getAsString() : existing.refreshToken;
        Account updated = completeMinecraftLogin(msAccess, msRefresh);
        updated.id = existing.id;
        return updated;
    }

    private Account completeMinecraftLogin(String msAccessToken, String msRefreshToken) throws IOException, InterruptedException {
        // Step 2: Xbox Live Auth
        JsonObject xblProps = new JsonObject();
        xblProps.addProperty("AuthMethod", "RPS");
        xblProps.addProperty("SiteName", "user.auth.xboxlive.com");
        xblProps.addProperty("RpsTicket", "d=" + msAccessToken);
        JsonObject xblPayload = new JsonObject();
        xblPayload.add("Properties", xblProps);
        xblPayload.addProperty("RelyingParty", "http://auth.xboxlive.com");
        xblPayload.addProperty("TokenType", "JWT");

        JsonObject xblResp = postJson(XBL_AUTH_URL, xblPayload);
        String xblToken = xblResp.get("Token").getAsString();
        String userHash = xblResp.getAsJsonObject("DisplayClaims")
                .getAsJsonArray("xui").get(0).getAsJsonObject()
                .get("uhs").getAsString();

        // Step 3: XSTS Auth
        JsonArray userTokens = new JsonArray();
        userTokens.add(xblToken);
        JsonObject xstsProps = new JsonObject();
        xstsProps.addProperty("SandboxId", "RETAIL");
        xstsProps.add("UserTokens", userTokens);
        JsonObject xstsPayload = new JsonObject();
        xstsPayload.add("Properties", xstsProps);
        xstsPayload.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
        xstsPayload.addProperty("TokenType", "JWT");

        JsonObject xstsResp = postJson(XSTS_AUTH_URL, xstsPayload);
        String xstsToken = xstsResp.get("Token").getAsString();
        String xuid = "";
        JsonObject xui0 = xstsResp.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject();
        if (xui0.has("xid")) {
            xuid = xui0.get("xid").getAsString();
        }

        // Step 4: Minecraft Services login
        JsonObject mcPayload = new JsonObject();
        mcPayload.addProperty("identityToken", "XBL3.0 x=" + userHash + ";" + xstsToken);
        JsonObject mcResp = postJson(MC_LOGIN_URL, mcPayload);
        String mcAccessToken = mcResp.get("access_token").getAsString();
        int expiresIn = mcResp.has("expires_in") ? mcResp.get("expires_in").getAsInt() : 86400;

        // Step 5: Minecraft Profile
        HttpRequest profileReq = HttpRequest.newBuilder()
                .uri(URI.create(MC_PROFILE_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + mcAccessToken)
                .GET()
                .build();
        HttpResponse<String> profileHttp = http.send(profileReq, HttpResponse.BodyHandlers.ofString());
        JsonObject profile = JsonUtil.parseObject(profileHttp.body());
        if (profileHttp.statusCode() >= 400) {
            throw new IOException("Minecraft profile fetch failed (does this account own Java Edition?): " + extractError(profile));
        }

        Account acc = new Account();
        acc.id = UUID.randomUUID().toString();
        acc.username = profile.get("name").getAsString();
        acc.uuid = profile.get("id").getAsString();
        acc.type = AccountType.MICROSOFT;
        acc.accessToken = mcAccessToken;
        acc.refreshToken = msRefreshToken;
        acc.xuid = xuid;
        acc.expiresAtEpochSec = (System.currentTimeMillis() / 1000L) + expiresIn;
        acc.lastUsedEpochSec = System.currentTimeMillis() / 1000L;
        return acc;
    }

    private JsonObject postJson(String url, JsonObject payload) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtil.toCompactJson(payload)))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonUtil.parseObject(resp.body());
        if (resp.statusCode() >= 400) {
            throw new IOException("Auth endpoint error (" + resp.statusCode() + "): " + extractError(json));
        }
        return json;
    }

    private static void validateClientId(String clientId) throws IOException {
        if (clientId == null || clientId.isBlank()) {
            throw new IOException("No Microsoft Azure App Client ID configured. Set BLACKCLIENT_MSA_CLIENT_ID or enter it in the Accounts panel.");
        }
    }

    private static String extractError(JsonObject json) {
        if (json.has("error_description")) {
            return json.get("error_description").getAsString();
        }
        if (json.has("errorMessage")) {
            return json.get("errorMessage").getAsString();
        }
        if (json.has("XErr")) {
            return "Xbox error code " + json.get("XErr").getAsString();
        }
        if (json.has("error")) {
            return json.get("error").getAsString();
        }
        return json.toString();
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
