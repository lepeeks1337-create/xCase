/*    */ package me.xcases;
/*    */ 
/*    */ import java.util.LinkedHashMap;
/*    */ import java.util.Map;
/*    */ import org.bukkit.configuration.Configuration;
/*    */ import org.bukkit.configuration.ConfigurationSection;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ final class ConfigUpdater
/*    */ {
/*    */   private static final String CRYING = "animations.crying_obsidian.";
/*    */   
/*    */   private static void copy(Configuration paramConfiguration, String paramString1, String paramString2) {
/* 18 */     ConfigurationSection configurationSection = paramConfiguration.getConfigurationSection(paramString1);
/* 19 */     if (configurationSection == null) {
/* 20 */       paramConfiguration.set(paramString2, paramConfiguration.get(paramString1));
/*    */       return;
/*    */     } 
/* 23 */     for (String str : configurationSection.getKeys(true)) {
/* 24 */       if (!configurationSection.isConfigurationSection(str)) paramConfiguration.set(paramString2 + "." + paramString2, configurationSection.get(str));
/*    */     
/*    */     } 
/*    */   }
/*    */   
/*    */   static boolean update(Configuration paramConfiguration) {
/* 30 */     boolean bool = false;
/*    */ 
/*    */     
/* 33 */     LinkedHashMap<Object, Object> linkedHashMap = new LinkedHashMap<>();
/* 34 */     linkedHashMap.put("menu-title", "settings.menu-title");
/* 35 */     linkedHashMap.put("win-message", "settings.win-message");
/* 36 */     linkedHashMap.put("no-space-message", "settings.no-space-message");
/* 37 */     linkedHashMap.put("hologram", "settings.hologram");
/* 38 */     linkedHashMap.put("choose-message", "animations.crying_obsidian.choose-message");
/* 39 */     linkedHashMap.put("pickaxe-angle", "animations.crying_obsidian.pickaxe-angle");
/* 40 */     linkedHashMap.put("sounds", "animations.crying_obsidian.sounds");
/* 41 */     for (Map.Entry<Object, Object> entry : linkedHashMap.entrySet()) {
/* 42 */       if (!paramConfiguration.isSet((String)entry.getKey()))
/* 43 */         continue;  if (!paramConfiguration.isSet((String)entry.getValue())) copy(paramConfiguration, (String)entry.getKey(), (String)entry.getValue()); 
/* 44 */       paramConfiguration.set((String)entry.getKey(), null);
/* 45 */       bool = true;
/*    */     } 
/*    */     
/* 48 */     if (paramConfiguration.isString("win-sound")) {
/* 49 */       String str = paramConfiguration.getString("win-sound");
/* 50 */       paramConfiguration.set("win-sound", null);
/* 51 */       if (!paramConfiguration.isSet("settings.win-sound.sound")) paramConfiguration.set("settings.win-sound.sound", str); 
/* 52 */       bool = true;
/*    */     } 
/*    */     
/* 55 */     if (paramConfiguration.isSet("sounds-enabled")) {
/* 56 */       paramConfiguration.set("sounds-enabled", null);
/* 57 */       bool = true;
/*    */     } 
/*    */ 
/*    */     
/* 61 */     Configuration configuration = paramConfiguration.getDefaults();
/* 62 */     if (configuration != null) {
/* 63 */       for (String str : configuration.getKeys(true)) {
/* 64 */         if (!str.equals("cases") && !str.startsWith("cases.") && !configuration.isConfigurationSection(str) && 
/* 65 */           !paramConfiguration.isSet(str)) {
/* 66 */           paramConfiguration.set(str, configuration.get(str));
/* 67 */           bool = true;
/*    */         } 
/*    */       } 
/*    */     }
/* 71 */     return bool;
/*    */   }
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\ConfigUpdater.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */