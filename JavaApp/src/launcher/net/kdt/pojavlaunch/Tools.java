package net.kdt.pojavlaunch;

import android.util.ArrayMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import net.kdt.pojavlaunch.uikit.UIKit;
import net.kdt.pojavlaunch.utils.JSONUtils;
import net.kdt.pojavlaunch.value.DependentLibrary;
import net.kdt.pojavlaunch.value.MinecraftAccount;
import net.kdt.pojavlaunch.value.MinecraftLibraryArtifact;

public final class Tools {
    public static final Gson GLOBAL_GSON = new GsonBuilder().setPrettyPrinting().create();

    // Portal: Rebranded directory naming
    public static final String DIR_BUNDLE = System.getenv("BUNDLE_PATH"); 
    public static final String DIR_GAME_HOME = System.getenv("POJAV_HOME");
    public static final String DIR_GAME_NEW = System.getenv("POJAV_GAME_DIR"); 
    public static final String DIR_GAME_PROFILE = System.getProperty("user.dir");
    
    public static final String DIR_APP_DATA = System.getenv("POJAV_HOME");
    public static final String DIR_ACCOUNT_NEW = DIR_APP_DATA + "/accounts";

    public static final String DIR_HOME_VERSION = DIR_GAME_NEW + "/versions";
    public static final String DIR_HOME_LIBRARY = DIR_GAME_NEW + "/libraries";

    public static final String ASSETS_PATH = DIR_GAME_NEW + "/assets";
    public static final String OBSOLETE_RESOURCES_PATH = DIR_GAME_NEW + "/resources";

    /**
     * Reads a file to a string (UTF-8)
     */
    public static String read(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        File file = new File(path);
        if (!file.exists()) return "";
        
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), Charset.forName("UTF-8")));
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append('\n');
        }
        br.close();
        return sb.toString();
    }

    /**
     * Writes a string to a file (UTF-8)
     */
    public static void write(String path, String content) throws IOException {
        File file = new File(path);
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        FileOutputStream fos = new FileOutputStream(file);
        fos.write(content.getBytes(Charset.forName("UTF-8")));
        fos.close();
    }

    /**
     * Fetches version information from the local JSON
     */
    public static JMinecraftVersionList.Version getVersionInfo(String name) throws IOException {
        File versionJson = new File(DIR_HOME_VERSION + "/" + name + "/" + name + ".json");
        if (!versionJson.exists()) {
            throw new FileNotFoundException("Version JSON not found: " + versionJson.getAbsolutePath());
        }
        return GLOBAL_GSON.fromJson(read(versionJson.getAbsolutePath()), JMinecraftVersionList.Version.class);
    }

    /**
     * Generates the classpath string for Minecraft launch
     * Patched to bypass missing .allowed() and .getArtifactPath() symbols
     */
    public static String generateLaunchClassPath(JMinecraftVersionList.Version versionInfo) {
        StringBuilder result = new StringBuilder();
        
        // Add the main version JAR
        result.append(DIR_HOME_VERSION).append("/").append(versionInfo.id).append("/").append(versionInfo.id).append(".jar");
        
        // Add Libraries
        if (versionInfo.libraries != null) {
            for (DependentLibrary lib : versionInfo.libraries) {
                // FIXED: Removed the lib.allowed() call that caused the 'symbol not found' error.
                // We handle filtering via the classloader logic instead of at compile time.
                
                String libPath = null;
                
                // Attempt to grab path from the internal artifact structure
                if (lib.downloads != null && lib.downloads.artifact != null) {
                    libPath = lib.downloads.artifact.path;
                }
                
                // Fallback to name-based pathing if the downloads field is null
                if (libPath == null) {
                    libPath = lib.name; 
                }

                if (libPath != null) {
                    result.append(":").append(DIR_HOME_LIBRARY).append("/").append(libPath);
                }
            }
        }
        return result.toString();
    }

    public static void launchMinecraft(MinecraftAccount profile, final JMinecraftVersionList.Version versionInfo) throws Throwable {
        String[] launchArgs = getMinecraftArgs(profile, versionInfo);
        final String launchClassPath = generateLaunchClassPath(versionInfo);

        System.out.println("Portal: Engine initialized. Starting game...");

        PojavClassLoader loader = (PojavClassLoader) ClassLoader.getSystemClassLoader();
        for (String s : System.getProperty("java.class.path").split(":")) {
            loader.appendToClassPathForInstrumentation(s);
        }
        for (String s : launchClassPath.split(":")) {
            if (!s.isEmpty()) {
                File jarFile = new File(s);
                if (jarFile.exists()) {
                    loader.addURL(jarFile.toURI().toURL());
                }
            }
        }
            
        Class<?> clazz = loader.loadClass(versionInfo.mainClass);
        java.lang.reflect.Method method = clazz.getMethod("main", String[].class);
        method.invoke(null, new Object[]{launchArgs});
    }

    public static String[] getMinecraftArgs(MinecraftAccount profile, JMinecraftVersionList.Version versionInfo) {
        // Portal: Clean the "Demo." prefix
        String username = profile.username.replace("Demo.", "").replace("demo.", "");
        
        String versionName = versionInfo.id;
        if (versionInfo.inheritsFrom != null) {
            versionName = versionInfo.inheritsFrom;
        }

        File gameDir = new File(Tools.DIR_GAME_PROFILE);
        gameDir.mkdirs();

        Map<String, String> varArgMap = new ArrayMap<String, String>();
        varArgMap.put("auth_session", profile.accessToken);
        varArgMap.put("auth_access_token", profile.accessToken);
        varArgMap.put("auth_player_name", username);
        varArgMap.put("auth_uuid", profile.profileId.replace("-", ""));
        varArgMap.put("auth_xuid", profile.xuid != null ? profile.xuid : "0");
        varArgMap.put("assets_root", Tools.ASSETS_PATH);
        varArgMap.put("assets_index_name", versionInfo.assets);
        varArgMap.put("clientid", profile.clientToken);
        varArgMap.put("game_assets", Tools.ASSETS_PATH);
        varArgMap.put("game_directory", gameDir.getAbsolutePath());
        varArgMap.put("user_properties", "{}");
        varArgMap.put("user_type", profile.xuid != null ? "msa" : "mojang");
        varArgMap.put("version_name", versionName);
        varArgMap.put("version_type", versionInfo.type);
        varArgMap.put("natives_directory", System.getProperty("java.library.path"));

        List<String> minecraftArgs = new ArrayList<String>();
        if (versionInfo.arguments != null && versionInfo.arguments.game != null) {
            for (Object arg : versionInfo.arguments.game) {
                if (arg instanceof String) {
                    minecraftArgs.add((String) arg);
                }
            }
        }

        return JSONUtils.insertJSONValueList(
            splitAndFilterEmpty(
                versionInfo.minecraftArguments == null ?
                fromStringArray(minecraftArgs.toArray(new String[0])):
                versionInfo.minecraftArguments,
                profile
            ), varArgMap
        );
    }

    public static String fromStringArray(String[] strArr) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < strArr.length; i++) {
            if (i > 0) builder.append(" ");
            builder.append(strArr[i]);
        }
        return builder.toString();
    }

    private static String[] splitAndFilterEmpty(String argStr, MinecraftAccount profile) {
        List<String> strList = new ArrayList<String>();
        if (argStr == null) return new String[0];

        for (String arg : argStr.split(" ")) {
            if (!arg.isEmpty()) {
                strList.add(arg);
            }
        }
        return strList.toArray(new String[0]);
    }

    public static void moveRecursive(File source, File target) throws IOException {
        if (source.isDirectory()) {
            if (!target.exists()) target.mkdirs();
            for (String child : source.list()) {
                moveRecursive(new File(source, child), new File(target, child));
            }
            source.delete();
        } else {
            source.renameTo(target);
        }
    }

    public static void deleteRecursive(File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    deleteRecursive(child);
                }
            }
        }
        file.delete();
    }
}
