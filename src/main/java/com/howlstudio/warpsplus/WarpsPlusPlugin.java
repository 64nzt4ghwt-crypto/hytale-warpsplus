package com.howlstudio.warpsplus;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/**
 * WarpPlus — Extended warp system with categories, permissions, and cooldowns.
 * Features: unlimited warps, categories, permission nodes, warp cooldowns, descriptions, /warps list
 */
public final class WarpsPlusPlugin extends JavaPlugin {
    private WarpManager manager;
    public WarpsPlusPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[WarpsPlus] Loading...");
        manager=new WarpManager(getDataDirectory());
        CommandManager cmd=CommandManager.get();
        cmd.register(manager.getWarpCommand());
        cmd.register(manager.getSetWarpCommand());
        cmd.register(manager.getDelWarpCommand());
        cmd.register(manager.getWarpListCommand());
        System.out.println("[WarpsPlus] Ready. "+manager.getCount()+" warps.");
    }
    @Override protected void shutdown(){if(manager!=null)manager.save();System.out.println("[WarpsPlus] Stopped.");}
}
