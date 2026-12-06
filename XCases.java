/*     */ package me.xcases;
/*     */ import java.io.File;
/*     */ import java.io.IOException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Locale;
/*     */ import java.util.Map;
/*     */ import java.util.regex.Matcher;
/*     */ import java.util.regex.Pattern;
/*     */ import net.kyori.adventure.text.format.TextDecoration;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.OfflinePlayer;
/*     */ import org.bukkit.block.Block;
/*     */ import org.bukkit.command.Command;
/*     */ import org.bukkit.command.CommandSender;
/*     */ import org.bukkit.configuration.ConfigurationSection;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.block.BlockBreakEvent;
/*     */ import org.bukkit.event.block.BlockExplodeEvent;
/*     */ import org.bukkit.event.entity.EntityExplodeEvent;
/*     */ import org.bukkit.event.inventory.InventoryClickEvent;
/*     */ import org.bukkit.event.inventory.InventoryCloseEvent;
/*     */ import org.bukkit.event.inventory.InventoryDragEvent;
/*     */ import org.bukkit.event.player.PlayerInteractEvent;
/*     */ import org.bukkit.inventory.Inventory;
/*     */ import org.bukkit.inventory.InventoryHolder;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ 
/*     */ public final class XCases extends JavaPlugin implements Listener {
/*     */   static final class Reward extends Record implements Prize {
/*     */     private final String name;
/*     */     private final Material icon;
/*     */     private final double chance;
/*     */     private final List<String> commands;
/*     */     
/*  41 */     Reward(String param1String, Material param1Material, double param1Double, List<String> param1List) { this.name = param1String; this.icon = param1Material; this.chance = param1Double; this.commands = param1List; } public final String toString() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> toString : (Lme/xcases/XCases$Reward;)Ljava/lang/String;
/*     */       //   6: areturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #41	-> 0 } public final int hashCode() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> hashCode : (Lme/xcases/XCases$Reward;)I
/*     */       //   6: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #41	-> 0 } public final boolean equals(Object param1Object) { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: aload_1
/*     */       //   2: <illegal opcode> equals : (Lme/xcases/XCases$Reward;Ljava/lang/Object;)Z
/*     */       //   7: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*  41 */       //   #41	-> 0 } public String name() { return this.name; } public Material icon() { return this.icon; } public double chance() { return this.chance; } public List<String> commands() { return this.commands; }
/*     */   
/*     */   } static final class Case extends Record { private final String id; private final String name; private final String animation; private final String head; private final List<XCases.Reward> rewards;
/*  44 */     Case(String param1String1, String param1String2, String param1String3, String param1String4, List<XCases.Reward> param1List) { this.id = param1String1; this.name = param1String2; this.animation = param1String3; this.head = param1String4; this.rewards = param1List; } public final String toString() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> toString : (Lme/xcases/XCases$Case;)Ljava/lang/String;
/*     */       //   6: areturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #44	-> 0 } public final int hashCode() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> hashCode : (Lme/xcases/XCases$Case;)I
/*     */       //   6: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #44	-> 0 } public final boolean equals(Object param1Object) { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: aload_1
/*     */       //   2: <illegal opcode> equals : (Lme/xcases/XCases$Case;Ljava/lang/Object;)Z
/*     */       //   7: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*  44 */       //   #44	-> 0 } public String id() { return this.id; } public String name() { return this.name; } public String animation() { return this.animation; } public String head() { return this.head; } public List<XCases.Reward> rewards() { return this.rewards; }
/*     */      }
/*     */   
/*     */   private static final class Session implements InventoryHolder { private final Player player;
/*     */     private final XCases.Reward win;
/*     */     private Inventory inventory;
/*     */     private boolean given;
/*     */     
/*     */     private Session(Player param1Player, XCases.Reward param1Reward) {
/*  53 */       this.player = param1Player;
/*  54 */       this.win = param1Reward;
/*     */     }
/*     */ 
/*     */     
/*     */     public Inventory getInventory() {
/*  59 */       return this.inventory;
/*     */     } }
/*     */ 
/*     */   
/*  63 */   private final Map<String, Case> cases = new LinkedHashMap<>();
/*  64 */   private final Map<String, String> blocks = new HashMap<>();
/*  65 */   private final Map<UUID, Session> sessions = new HashMap<>();
/*     */   
/*     */   private CaseStorage storage;
/*     */   private CaseMenu menu;
/*     */   private AnimationManager arenas;
/*     */   private Holograms holograms;
/*     */   
/*     */   public void onEnable() {
/*  73 */     saveDefaultConfig();
/*  74 */     updateConfig();
/*  75 */     this.storage = new CaseStorage(this);
/*  76 */     this.menu = new CaseMenu(this);
/*  77 */     getServer().getPluginManager().registerEvents(this.menu, (Plugin)this);
/*  78 */     loadCases();
/*  79 */     loadBlocks();
/*  80 */     getServer().getPluginManager().registerEvents(this, (Plugin)this);
/*  81 */     this.arenas = new AnimationManager(this);
/*  82 */     this.arenas.load();
/*  83 */     getServer().getPluginManager().registerEvents(this.arenas, (Plugin)this);
/*  84 */     this.holograms = new Holograms(this);
/*  85 */     Objects.requireNonNull(this.holograms); Bukkit.getScheduler().runTaskTimer((Plugin)this, this.holograms::update, 20L, 10L);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDisable() {
/*  91 */     if (this.arenas != null) this.arenas.shutdown(); 
/*  92 */     if (this.holograms != null) this.holograms.clear(); 
/*  93 */     for (Session session : new ArrayList(this.sessions.values())) {
/*  94 */       give(session);
/*  95 */       session.player.closeInventory();
/*     */     } 
/*  97 */     if (this.storage != null) this.storage.close();
/*     */   
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void updateConfig() {
/* 104 */     if (!ConfigUpdater.update((Configuration)getConfig()))
/* 105 */       return;  File file1 = new File(getDataFolder(), "config.yml");
/* 106 */     File file2 = new File(getDataFolder(), "config.yml.bak-" + System.currentTimeMillis());
/*     */     try {
/* 108 */       Files.copy(file1.toPath(), file2.toPath(), new java.nio.file.CopyOption[0]);
/* 109 */     } catch (IOException iOException) {
/* 110 */       getLogger().warning("Не удалось сделать копию config.yml: " + iOException.getMessage());
/*     */     } 
/* 112 */     saveConfig();
/* 113 */     getLogger().info("config.yml обновлён (старая версия сохранена как " + file2.getName() + ")");
/*     */   }
/*     */   
/*     */   private void loadCases() {
/* 117 */     this.cases.clear();
/* 118 */     ConfigurationSection configurationSection = getConfig().getConfigurationSection("cases");
/* 119 */     if (configurationSection == null)
/*     */       return; 
/* 121 */     for (String str1 : configurationSection.getKeys(false)) {
/* 122 */       ArrayList<Reward> arrayList = new ArrayList();
/* 123 */       for (Map map : configurationSection.getMapList(str1 + ".rewards")) {
/* 124 */         Material material = Material.matchMaterial(String.valueOf(map.get("icon")));
/* 125 */         Object object1 = map.get("chance"); Number number = (Number)object1; double d = (object1 instanceof Number) ? number.doubleValue() : 0.0D;
/* 126 */         if (material == null || !material.isItem() || material.isAir() || d <= 0.0D) {
/* 127 */           getLogger().warning("Кейс " + str1 + ": награда пропущена (нужны icon и chance > 0): " + String.valueOf(map));
/*     */           
/*     */           continue;
/*     */         } 
/* 131 */         Object object2 = map.get("commands"); object1 = object2;
/*     */         
/* 133 */         List<String> list = (object2 instanceof List) ? object1.stream().map(String::valueOf).toList() : ((map.get("commands") != null) ? List.of(String.valueOf(map.get("commands"))) : List.of());
/* 134 */         object1 = (map.get("name") != null) ? String.valueOf(map.get("name")) : material.name();
/* 135 */         arrayList.add(new Reward((String)object1, material, d, list));
/*     */       } 
/* 137 */       if (arrayList.isEmpty()) {
/* 138 */         getLogger().warning("Кейс " + str1 + " без наград, пропущен");
/*     */         continue;
/*     */       } 
/* 141 */       String str2 = configurationSection.getString(str1 + ".animation", "crying_obsidian");
/* 142 */       if (str2.equals("obsidian")) str2 = "crying_obsidian"; 
/* 143 */       this.cases.put(str1, new Case(str1, configurationSection.getString(str1 + ".name", str1), str2, configurationSection
/* 144 */             .getString(str1 + ".head", ""), arrayList));
/*     */     } 
/*     */   }
/*     */   
/*     */   private void loadBlocks() {
/* 149 */     this.blocks.clear();
/* 150 */     this.blocks.putAll(this.storage.loadBlocks());
/*     */   } public boolean onCommand(CommandSender paramCommandSender, Command paramCommand, String paramString, String[] paramArrayOfString) {
/*     */     Player player;
/*     */     OfflinePlayer offlinePlayer;
/*     */     Block block;
/*     */     Case case_;
/*     */     int i;
/* 157 */     if (paramArrayOfString.length == 0) return false;
/*     */     
/* 159 */     switch (paramArrayOfString[0].toLowerCase(Locale.ROOT)) {
/*     */       case "reload":
/* 161 */         reloadConfig();
/* 162 */         updateConfig();
/* 163 */         loadCases();
/* 164 */         loadBlocks();
/* 165 */         this.arenas.load();
/* 166 */         this.holograms.clear();
/* 167 */         send(paramCommandSender, "&aКонфиг перезагружен. Кейсов: " + this.cases.size());
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 212 */         return true;case "set": if (paramCommandSender instanceof Player) { player = (Player)paramCommandSender; } else { return false; }  block = player.getTargetBlockExact(5); if (block == null) { send(paramCommandSender, "&cСмотрите на блок."); } else { this.blocks.put(position(block), "menu"); this.storage.setBlock(position(block), "menu"); send(paramCommandSender, "&aКейс установлен."); }  return true;case "remove": if (paramCommandSender instanceof Player) { player = (Player)paramCommandSender; } else { return false; }  block = player.getTargetBlockExact(5); if (block != null && this.blocks.remove(position(block)) != null) { this.storage.removeBlock(position(block)); send(paramCommandSender, "&aКейс убран."); } else { send(paramCommandSender, "&cЗдесь нет кейса."); }  return true;case "key": case "give": if (paramArrayOfString.length < 3) return false;  player = Bukkit.getPlayerExact(paramArrayOfString[1]); if (player == null) offlinePlayer = Bukkit.getOfflinePlayerIfCached(paramArrayOfString[1]);  case_ = this.cases.get(paramArrayOfString[2]); i = 1; try { if (paramArrayOfString.length > 3) i = Integer.parseInt(paramArrayOfString[3]);  } catch (NumberFormatException numberFormatException) { return false; }  if (offlinePlayer == null || case_ == null || i < 1 || i > 64) { send(paramCommandSender, "<red>Проверьте ник, кейс и количество (1-64)."); return true; }  this.storage.add(offlinePlayer.getUniqueId(), case_.id(), i); send(paramCommandSender, "<green>Выдано кейсов: " + i); return true;
/*     */     } 
/*     */     return false;
/*     */   }
/*     */   public List<String> onTabComplete(CommandSender paramCommandSender, Command paramCommand, String paramString, String[] paramArrayOfString) {
/* 217 */     if (!paramCommandSender.hasPermission("xcases.admin")) return List.of(); 
/* 218 */     List list = List.of();
/* 219 */     if (paramArrayOfString.length == 1) {
/* 220 */       list = List.of("set", "remove", "key", "give", "reload");
/* 221 */     } else if (paramArrayOfString[0].equalsIgnoreCase("key") || paramArrayOfString[0].equalsIgnoreCase("give")) {
/* 222 */       switch (paramArrayOfString.length) { case 2:
/* 223 */           list = Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(); break;
/* 224 */         case 3: list = new ArrayList(this.cases.keySet()); break;
/* 225 */         case 4: list = List.of("1", "8", "16", "32", "64");
/*     */           break; }
/*     */     
/*     */     } 
/* 229 */     String str = paramArrayOfString[paramArrayOfString.length - 1].toLowerCase(Locale.ROOT);
/* 230 */     return list.stream().filter(paramString2 -> paramString2.toLowerCase(Locale.ROOT).startsWith(paramString1)).toList();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onInteract(PlayerInteractEvent paramPlayerInteractEvent) {
/* 237 */     if (paramPlayerInteractEvent.getAction() != Action.RIGHT_CLICK_BLOCK || paramPlayerInteractEvent.getClickedBlock() == null)
/* 238 */       return;  if (!this.blocks.containsKey(position(paramPlayerInteractEvent.getClickedBlock())))
/*     */       return; 
/* 240 */     paramPlayerInteractEvent.setCancelled(true);
/* 241 */     if (paramPlayerInteractEvent.getHand() != EquipmentSlot.HAND)
/*     */       return; 
/* 243 */     Player player = paramPlayerInteractEvent.getPlayer();
/* 244 */     if (!player.hasPermission("xcases.open") || isBusy(player))
/* 245 */       return;  this.menu.open(player, paramPlayerInteractEvent.getClickedBlock(), 0);
/*     */   }
/*     */   
/*     */   private boolean isBusy(Player paramPlayer) {
/* 249 */     return (this.sessions.containsKey(paramPlayer.getUniqueId()) || this.arenas.isBusy(paramPlayer));
/*     */   }
/*     */ 
/*     */   
/*     */   void openCase(Player paramPlayer, Block paramBlock, String paramString) {
/* 254 */     Case case_ = this.cases.get(paramString);
/* 255 */     if (case_ == null || !paramPlayer.isOnline() || isBusy(paramPlayer) || !this.blocks.containsKey(position(paramBlock)) || this.storage
/* 256 */       .count(paramPlayer.getUniqueId(), paramString) < 1)
/*     */       return; 
/* 258 */     if (!case_.animation().equalsIgnoreCase("roulette")) {
/* 259 */       if (this.arenas.start(paramPlayer, case_, paramBlock)) {
/* 260 */         this.storage.add(paramPlayer.getUniqueId(), paramString, -1);
/*     */       }
/*     */       return;
/*     */     } 
/* 264 */     this.storage.add(paramPlayer.getUniqueId(), paramString, -1);
/*     */ 
/*     */     
/* 267 */     Session session = new Session(paramPlayer, roll(case_));
/* 268 */     session.inventory = Bukkit.createInventory(session, 27, text(case_.name()));
/* 269 */     ItemStack itemStack = item(Material.GRAY_STAINED_GLASS_PANE, " "); byte b;
/* 270 */     for (b = 0; b < 27; ) { session.inventory.setItem(b, itemStack); b++; }
/* 271 */      session.inventory.setItem(4, item(Material.HOPPER, "<yellow>Ваш приз"));
/* 272 */     for (b = 9; b < 18; ) { session.inventory.setItem(b, icon(roll(case_))); b++; }
/*     */     
/* 274 */     this.sessions.put(paramPlayer.getUniqueId(), session);
/* 275 */     if (paramPlayer.openInventory(session.inventory) == null) {
/* 276 */       give(session);
/*     */       return;
/*     */     } 
/* 279 */     spin(session, case_, 0);
/*     */   }
/*     */   
/*     */   private void spin(Session paramSession, Case paramCase, int paramInt) {
/* 283 */     byte b = 30;
/* 284 */     long l = (2 + paramInt / 6);
/* 285 */     Bukkit.getScheduler().runTaskLater((Plugin)this, () -> { if (paramSession.given) return;  Inventory inventory = paramSession.inventory; for (byte b = 9; b < 17; b++) inventory.setItem(b, inventory.getItem(b + 1));  Reward reward = (paramInt1 == paramInt2 - 5) ? paramSession.win : roll(paramCase); inventory.setItem(17, icon(reward)); paramSession.player.playSound(paramSession.player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4F, 1.5F); if (paramInt1 + 1 < paramInt2) { spin(paramSession, paramCase, paramInt1 + 1); } else { give(paramSession); }  }l);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void give(Session paramSession) {
/* 303 */     if (paramSession.given)
/* 304 */       return;  paramSession.given = true;
/* 305 */     this.sessions.remove(paramSession.player.getUniqueId());
/* 306 */     award(paramSession.player, paramSession.win);
/*     */   }
/*     */   
/*     */   void award(Player paramPlayer, Reward paramReward) {
/* 310 */     for (String str1 : paramReward.commands()) {
/* 311 */       Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), str1
/* 312 */           .replace("%player%", paramPlayer.getName()));
/*     */     }
/* 314 */     message(paramPlayer, "settings.win-message", paramReward.name());
/* 315 */     String str = getConfig().getString("settings.win-sound.sound");
/* 316 */     if (str != null && !str.isEmpty()) {
/* 317 */       paramPlayer.playSound(paramPlayer.getLocation(), str, 
/* 318 */           (float)getConfig().getDouble("settings.win-sound.volume", 1.0D), 
/* 319 */           (float)getConfig().getDouble("settings.win-sound.pitch", 1.0D));
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   void message(Player paramPlayer, String paramString1, String paramString2) {
/* 327 */     List<String> list = getConfig().isList(paramString1) ? getConfig().getStringList(paramString1) : List.of((Object[])getConfig().getString(paramString1, "").split("\n", -1));
/* 328 */     if (list.size() == 1 && ((String)list.get(0)).isEmpty())
/* 329 */       return;  for (String str : list) send((CommandSender)paramPlayer, str.replace("%reward%", paramString2)); 
/*     */   }
/*     */   
/*     */   Map<String, String> caseBlocks() {
/* 333 */     return this.blocks;
/*     */   }
/*     */   
/*     */   Map<String, Case> cases() {
/* 337 */     return this.cases;
/*     */   }
/*     */   
/*     */   boolean isCaseHidden(String paramString) {
/* 341 */     return this.arenas.isHidden(paramString);
/*     */   }
/*     */   
/*     */   void updateHolograms() {
/* 345 */     if (isEnabled()) this.holograms.update(); 
/*     */   }
/*     */   
/*     */   CaseStorage storage() {
/* 349 */     return this.storage;
/*     */   }
/*     */   
/*     */   Reward roll(Case paramCase) {
/* 353 */     double d1 = paramCase.rewards().stream().mapToDouble(Reward::chance).sum();
/* 354 */     double d2 = ThreadLocalRandom.current().nextDouble(d1);
/* 355 */     for (Reward reward : paramCase.rewards()) {
/* 356 */       d2 -= reward.chance();
/* 357 */       if (d2 < 0.0D) return reward; 
/*     */     } 
/* 359 */     return paramCase.rewards().get(paramCase.rewards().size() - 1);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onClick(InventoryClickEvent paramInventoryClickEvent) {
/* 366 */     if (paramInventoryClickEvent.getView().getTopInventory().getHolder() instanceof Session) paramInventoryClickEvent.setCancelled(true); 
/*     */   }
/*     */   
/*     */   @EventHandler
/*     */   public void onDrag(InventoryDragEvent paramInventoryDragEvent) {
/* 371 */     if (paramInventoryDragEvent.getView().getTopInventory().getHolder() instanceof Session) paramInventoryDragEvent.setCancelled(true);
/*     */   
/*     */   }
/*     */   
/*     */   @EventHandler
/*     */   public void onClose(InventoryCloseEvent paramInventoryCloseEvent) {
/* 377 */     InventoryHolder inventoryHolder = paramInventoryCloseEvent.getInventory().getHolder(); if (inventoryHolder instanceof Session) { Session session = (Session)inventoryHolder; give(session); }
/*     */   
/*     */   }
/*     */   @EventHandler(ignoreCancelled = true)
/*     */   public void onBreak(BlockBreakEvent paramBlockBreakEvent) {
/* 382 */     if (this.blocks.containsKey(position(paramBlockBreakEvent.getBlock()))) paramBlockBreakEvent.setCancelled(true); 
/*     */   }
/*     */   
/*     */   @EventHandler
/*     */   public void onEntityExplode(EntityExplodeEvent paramEntityExplodeEvent) {
/* 387 */     paramEntityExplodeEvent.blockList().removeIf(paramBlock -> this.blocks.containsKey(position(paramBlock)));
/*     */   }
/*     */   
/*     */   @EventHandler
/*     */   public void onBlockExplode(BlockExplodeEvent paramBlockExplodeEvent) {
/* 392 */     paramBlockExplodeEvent.blockList().removeIf(paramBlock -> this.blocks.containsKey(position(paramBlock)));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   static String position(Block paramBlock) {
/* 398 */     return paramBlock.getWorld().getName() + ";" + paramBlock.getWorld().getName() + ";" + paramBlock.getX() + ";" + paramBlock.getY();
/*     */   }
/*     */ 
/*     */   
/*     */   static Component text(String paramString) {
/* 403 */     if (paramString == null) paramString = ""; 
/* 404 */     Matcher matcher = LEGACY.matcher(paramString);
/* 405 */     StringBuilder stringBuilder = new StringBuilder();
/* 406 */     while (matcher.find()) {
/* 407 */       String str2, str1 = matcher.group(1).toLowerCase(Locale.ROOT);
/*     */       
/* 409 */       if (str1.startsWith("#")) {
/* 410 */         str2 = "<reset><" + str1 + ">";
/*     */       } else {
/* 412 */         int i = "0123456789abcdefklmnor".indexOf(str1);
/* 413 */         str2 = ((i < 16) ? "<reset>" : "") + "<" + ((i < 16) ? "<reset>" : "") + ">";
/*     */       } 
/* 415 */       matcher.appendReplacement(stringBuilder, str2);
/*     */     } 
/* 417 */     matcher.appendTail(stringBuilder);
/* 418 */     return MiniMessage.miniMessage().deserialize(stringBuilder.toString())
/* 419 */       .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
/*     */   }
/*     */   
/* 422 */   private static final Pattern LEGACY = Pattern.compile("[&§](#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])");
/* 423 */   private static final String[] TAGS = new String[] { "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white", "obfuscated", "bold", "strikethrough", "underlined", "italic", "reset" };
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   static void send(CommandSender paramCommandSender, String paramString) {
/* 430 */     paramCommandSender.sendMessage(text(paramString));
/*     */   }
/*     */   
/*     */   static ItemStack item(Material paramMaterial, String paramString) {
/* 434 */     ItemStack itemStack = new ItemStack(paramMaterial);
/* 435 */     ItemMeta itemMeta = itemStack.getItemMeta();
/* 436 */     itemMeta.displayName(text(paramString));
/* 437 */     itemStack.setItemMeta(itemMeta);
/* 438 */     return itemStack;
/*     */   }
/*     */   
/*     */   static ItemStack icon(Reward paramReward) {
/* 442 */     return item(paramReward.icon(), paramReward.name());
/*     */   }
/*     */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\XCases.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */