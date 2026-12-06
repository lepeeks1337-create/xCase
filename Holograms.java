/*    */ package me.xcases;
/*    */ import java.util.HashMap;
/*    */ import java.util.HashSet;
/*    */ import java.util.Map;
/*    */ import java.util.Set;
/*    */ import org.bukkit.Bukkit;
/*    */ import org.bukkit.Location;
/*    */ import org.bukkit.World;
/*    */ import org.bukkit.entity.Display;
/*    */ import org.bukkit.entity.Entity;
/*    */ import org.bukkit.entity.Player;
/*    */ import org.bukkit.entity.TextDisplay;
/*    */ import org.bukkit.plugin.Plugin;
/*    */ 
/*    */ final class Holograms {
/* 16 */   private final Map<String, TextDisplay> displays = new HashMap<>();
/*    */   
/*    */   private final XCases plugin;
/* 19 */   private final Map<String, Integer> counts = new HashMap<>();
/*    */ 
/*    */   
/* 22 */   private final Map<String, Object[]> parsed = (Map)new HashMap<>();
/*    */   
/*    */   Holograms(XCases paramXCases) {
/* 25 */     this.plugin = paramXCases;
/*    */   }
/*    */   
/*    */   void update() {
/* 29 */     HashSet hashSet = new HashSet();
/* 30 */     this.plugin.caseBlocks().keySet().forEach(paramString -> {
/*    */           if (this.plugin.isCaseHidden(paramString)) {
/*    */             return;
/*    */           }
/*    */           
/*    */           Object[] arrayOfObject = this.parsed.computeIfAbsent(paramString, ());
/*    */           
/*    */           World world = Bukkit.getWorld((String)arrayOfObject[0]);
/*    */           
/*    */           if (world == null) {
/*    */             return;
/*    */           }
/*    */           
/*    */           int i = ((Integer)arrayOfObject[1]).intValue();
/*    */           
/*    */           int j = ((Integer)arrayOfObject[2]).intValue();
/*    */           int k = ((Integer)arrayOfObject[3]).intValue();
/*    */           if (!world.isChunkLoaded(i >> 4, k >> 4)) {
/*    */             return;
/*    */           }
/*    */           Location location = new Location(world, i + 0.5D, j + 1.4D, k + 0.5D);
/*    */           for (Player player : world.getPlayers()) {
/*    */             if (player.getLocation().distanceSquared(location) > 1024.0D) {
/*    */               continue;
/*    */             }
/*    */             String str = paramString + ";" + paramString;
/*    */             paramSet.add(str);
/*    */             TextDisplay textDisplay = this.displays.get(str);
/*    */             if (textDisplay == null || !textDisplay.isValid()) {
/*    */               textDisplay = (TextDisplay)world.spawn(location, TextDisplay.class, ());
/*    */               this.displays.put(str, textDisplay);
/*    */               this.counts.remove(str);
/*    */             } 
/*    */             int m = this.plugin.storage().total(player.getUniqueId(), this.plugin.cases().keySet());
/*    */             Integer integer = this.counts.put(str, Integer.valueOf(m));
/*    */             if (integer == null || integer.intValue() != m) {
/*    */               String str1 = String.join("\n", this.plugin.getConfig().getStringList("settings.hologram")).replace("%keys%", String.valueOf(m));
/*    */               textDisplay.text(XCases.text(str1));
/*    */             } 
/*    */             player.showEntity((Plugin)this.plugin, (Entity)textDisplay);
/*    */           } 
/*    */         });
/* 72 */     this.displays.entrySet().removeIf(paramEntry -> {
/*    */           if (paramSet.contains(paramEntry.getKey()))
/*    */             return false; 
/*    */           ((TextDisplay)paramEntry.getValue()).remove();
/*    */           this.counts.remove(paramEntry.getKey());
/*    */           return true;
/*    */         });
/*    */   }
/*    */   void clear() {
/* 81 */     this.displays.values().forEach(Entity::remove);
/* 82 */     this.displays.clear();
/* 83 */     this.counts.clear();
/* 84 */     this.parsed.clear();
/*    */   }
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\Holograms.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */