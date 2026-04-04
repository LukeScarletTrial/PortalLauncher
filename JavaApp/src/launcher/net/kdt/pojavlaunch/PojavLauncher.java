package net.kdt.pojavlaunch;

import java.beans.Beans;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import net.kdt.pojavlaunch.uikit.*;
import net.kdt.pojavlaunch.utils.*;
import net.kdt.pojavlaunch.value.*;

public class PojavLauncher {
    public static void main(String[] args) throws Throwable {
        Beans.setDesignTime(true);
        try {
            com.apple.eawt.Application.getApplication();
            Class clazz = Class.forName("com.apple.eawt.Application");
            Field field = clazz.getDeclaredField("sApplication");
            field.setAccessible(true);
            field.set(null, null);
            sun.font.FontUtilities.isLinux = true;
            System.setProperty("java.util.prefs.PreferencesFactory", "java.util.prefs.FileSystemPreferencesFactory");
        } catch (Throwable th) {}

        Thread.currentThread().setUncaughtExceptionHandler((t, th) -> {
            th.printStackTrace();
            System.exit(1);
        });

        try {
            Class.forName("com.github.caciocavallosilano.cacio.ctc.CTCPreloadClassLoader");
        } catch (ClassNotFoundException e) {}

        if (args.length > 1 && args[0].equals("-jar")) {
            UIKit.callback_JavaGUIViewController_launchJarFile(args[1], Arrays.copyOfRange(args, 2, args.length));
        } else {
            launchMinecraft(args);
        }
    }

    public static void launchMinecraft(String[] args) throws Throwable {
        // Portal: Apply MobTimise baseline settings
        String sizeStr = System.getProperty("cacio.managed.screensize");
        System.setProperty("glfw.windowSize", sizeStr);
        String[] size = sizeStr.split("x");
        
        MCOptionUtils.load();
        MCOptionUtils.set("fullscreen", "false");
        MCOptionUtils.set("overrideWidth", size[0]);
        MCOptionUtils.set("overrideHeight", size[1]);
        
        // MobTimise Aggressive Defaults for iPadOS
        MCOptionUtils.setDefault("mipmapLevels", "0");
        MCOptionUtils.setDefault("particles", "2"); // Decreased for stability
        MCOptionUtils.setDefault("renderDistance", "4"); 
        MCOptionUtils.setDefault("simulationDistance", "6");
        MCOptionUtils.setDefault("maxFps", "60"); // Cap to prevent thermal throttling
        MCOptionUtils.save();

        System.setProperty("org.lwjgl.vulkan.libname", "libMoltenVK.dylib");

        // Portal: Safe Account Loading
        MinecraftAccount account;
        try {
            account = MinecraftAccount.load(args[0]);
        } catch (Exception e) {
            // Fallback for local play if the file is missing or corrupted
            account = new MinecraftAccount();
            account.username = args[0];
            System.out.println("Portal: Booting with Local Account: " + account.username);
        }

        JMinecraftVersionList.Version version = Tools.getVersionInfo(args[1]);
        System.out.println("Portal Launcher: Starting Minecraft " + version.id);

        // Final Launch via Portal-specific Tools bridge
        Tools.launchMinecraft(account, version);
    }
}
