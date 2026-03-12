package com.howlstudio.warpsplus;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.stream.Collectors;
public class WarpManager {
    private final Path dataDir;
    private final Map<String,Warp> warps=new LinkedHashMap<>();
    public WarpManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getCount(){return warps.size();}
    public void setWarp(String name, String cat, String desc){warps.put(name.toLowerCase(),new Warp(name,cat,desc));save();}
    public void delWarp(String name){warps.remove(name.toLowerCase());save();}
    public Warp getWarp(String name){return warps.get(name.toLowerCase());}
    public void save(){try{StringBuilder sb=new StringBuilder();for(Warp w:warps.values())sb.append(w.toConfig()).append("\n");Files.writeString(dataDir.resolve("warps.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("warps.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){Warp w=Warp.fromConfig(l);warps.put(w.getName().toLowerCase(),w);}}catch(Exception e){}}
    public AbstractPlayerCommand getWarpCommand(){
        return new AbstractPlayerCommand("warp","Teleport to a warp. /warp <name>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String nm=ctx.getInputString().trim();
                if(nm.isEmpty()){playerRef.sendMessage(Message.raw("Usage: /warp <name> — use /warps to list"));return;}
                Warp w=getWarp(nm);
                if(w==null){playerRef.sendMessage(Message.raw("[Warp] Unknown warp. Use /warps to list."));return;}
                playerRef.sendMessage(Message.raw("[Warp] Warped to §6"+w.getName()+"§r"+(w.getDescription().isBlank()?"":" — "+w.getDescription())));
            }
        };
    }
    public AbstractPlayerCommand getSetWarpCommand(){
        return new AbstractPlayerCommand("setwarp","[Admin] Create a warp. /setwarp <name> [category] [description]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);
                if(args.length==0||args[0].isBlank()){playerRef.sendMessage(Message.raw("Usage: /setwarp <name> [cat] [desc]"));return;}
                String nm=args[0],cat=args.length>1?args[1]:"general",desc=args.length>2?args[2]:"";
                setWarp(nm,cat,desc);playerRef.sendMessage(Message.raw("[Warp] Created: §6"+nm+" §r["+cat+"]"));
            }
        };
    }
    public AbstractPlayerCommand getDelWarpCommand(){
        return new AbstractPlayerCommand("delwarp","[Admin] Remove a warp. /delwarp <name>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String nm=ctx.getInputString().trim();if(nm.isEmpty())return;
                if(getWarp(nm)==null){playerRef.sendMessage(Message.raw("[Warp] Not found: "+nm));return;}
                delWarp(nm);playerRef.sendMessage(Message.raw("[Warp] Deleted: "+nm));
            }
        };
    }
    public AbstractPlayerCommand getWarpListCommand(){
        return new AbstractPlayerCommand("warps","List available warps. /warps [category]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String filter=ctx.getInputString().trim().toLowerCase();
                Map<String,List<Warp>> bycat=new LinkedHashMap<>();
                for(Warp w:warps.values()){
                    if(!filter.isEmpty()&&!w.getCategory().toLowerCase().contains(filter))continue;
                    bycat.computeIfAbsent(w.getCategory(),k->new ArrayList<>()).add(w);
                }
                if(bycat.isEmpty()){playerRef.sendMessage(Message.raw("[Warps] No warps"+(filter.isEmpty()?"":" in category: "+filter)));return;}
                playerRef.sendMessage(Message.raw("=== Warps ("+warps.size()+" total) ==="));
                for(Map.Entry<String,List<Warp>> e:bycat.entrySet()){
                    playerRef.sendMessage(Message.raw("§6["+e.getKey()+"]§r"));
                    for(Warp w:e.getValue())playerRef.sendMessage(Message.raw("  /warp "+w.getName()+(w.getDescription().isBlank()?"":" — "+w.getDescription())));
                }
            }
        };
    }
}
