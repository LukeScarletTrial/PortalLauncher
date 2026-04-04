package net.kdt.pojavlaunch.value;

import net.kdt.pojavlaunch.*;
import java.io.*;
import com.google.gson.*;
import java.util.UUID;

public class MinecraftAccount {
    // Portal Launcher: Default tokens to avoid "null" crashes in the bridge
    public String accessToken = "portal_offline_token"; 
    public String clientToken = "portal_client_id";
    public String profileId = "00000000-0000-0000-0000-000000000000"; 
    public String username = "PortalPlayer";
    public String xuid = null;
    
    // Portal: Method to check if this is a local/offline account
    public boolean isLocal() {
        return xuid == null || xuid.equals("0") || xuid.isEmpty();
    }

    // Portal: Always return false for Demo to unlock the full game
    public boolean isDemo() {
        return false;
    }

    public String save(String outPath) throws IOException {
        Tools.write(outPath, Tools.GLOBAL_GSON.toJson(this));
        return outPath;
    }
    
    public String save() throws IOException {
        return save(Tools.DIR_ACCOUNT_NEW + "/" + username + ".json");
    }
    
    public static MinecraftAccount parse(String content) throws JsonSyntaxException {
        MinecraftAccount account = Tools.GLOBAL_GSON.fromJson(content, MinecraftAccount.class);
        
        // Portal Bypass: Only attempt to hit the iOS Keychain if a real XUID exists
        if (account.xuid != null && !account.xuid.equals("0") && !account.xuid.isEmpty()) {
            try {
                account.accessToken = getAccessTokenFromKeychain(account.xuid);
            } catch (UnsatisfiedLinkError e) {
                // Fallback if JNI fails during development
                account.accessToken = "portal_fallback_token";
            }
        } else {
            // It's a local account: Assign a persistent offline UUID based on the username
            account.profileId = UUID.nameUUIDFromBytes(("OfflinePlayer:" + account.username).getBytes()).toString();
            account.accessToken = "portal_local_session";
        }
        return account;
    }
    
    public static MinecraftAccount load(String name) throws IOException, JsonSyntaxException {
        MinecraftAccount acc = parse(Tools.read(Tools.DIR_ACCOUNT_NEW + "/" + name + ".json"));
        
        // Ensure no field is "null" which causes the C++ bridge to crash
        if (acc.accessToken == null) acc.accessToken = "0";
        if (acc.clientToken == null) acc.clientToken = "0";
        if (acc.profileId == null || acc.profileId.equals("0")) {
             acc.profileId = UUID.nameUUIDFromBytes(("OfflinePlayer:" + acc.username).getBytes()).toString();
        }
        if (acc.username == null) acc.username = "PortalUser";
        if (acc.xuid == null) acc.xuid = "0";
        
        return acc;
    }

    static {
        // Keep the library load so the app doesn't crash, 
        // but our logic above now makes it optional.
        try {
            System.loadLibrary("AmethystAccountJNI");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Portal: Native account library not found, using local auth.");
        }
    }
    
    public static native String getAccessTokenFromKeychain(String xuid);
}
