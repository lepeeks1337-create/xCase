/*     */ package me.xcases;
/*     */ import com.destroystokyo.paper.profile.PlayerProfile;
/*     */ import com.destroystokyo.paper.profile.ProfileProperty;
/*     */ import java.nio.charset.StandardCharsets;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collections;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.block.Block;
/*     */ import org.bukkit.entity.HumanEntity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.inventory.InventoryClickEvent;
/*     */ import org.bukkit.event.inventory.InventoryDragEvent;
/*     */ import org.bukkit.inventory.Inventory;
/*     */ import org.bukkit.inventory.InventoryHolder;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.inventory.meta.SkullMeta;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ 
/*     */ final class CaseMenu implements Listener {
/*  25 */   private static final int[] CONTENT = new int[] { 10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43 };
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  31 */   private static final int[] BLUE = new int[] { 1, 7, 9, 17, 36, 44, 46, 52 };
/*  32 */   private static final int[] LIGHT_BLUE = new int[] { 0, 2, 3, 4, 5, 6, 8, 18, 26, 27, 35, 45, 47, 49, 51, 53 };
/*     */   private static final int PREVIOUS = 48;
/*     */   private static final int NEXT = 50;
/*     */   private final XCases plugin;
/*     */   
/*     */   private static final class Holder implements InventoryHolder { private Block block;
/*     */     private int page;
/*  39 */     private final Map<Integer, String> slots = new HashMap<>();
/*     */     
/*     */     private Inventory inventory;
/*     */     
/*     */     public Inventory getInventory() {
/*  44 */       return this.inventory;
/*     */     } }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  50 */   private final Map<String, ItemStack> heads = new HashMap<>();
/*     */   
/*     */   CaseMenu(XCases paramXCases) {
/*  53 */     this.plugin = paramXCases;
/*     */   }
/*     */   
/*     */   void open(Player paramPlayer, Block paramBlock, int paramInt) {
/*  57 */     ArrayList<XCases.Case> arrayList = new ArrayList();
/*  58 */     for (XCases.Case case_ : this.plugin.cases().values()) {
/*  59 */       int k = this.plugin.storage().count(paramPlayer.getUniqueId(), case_.id());
/*     */       
/*  61 */       arrayList.addAll(Collections.nCopies(k, case_));
/*     */     } 
/*  63 */     int i = Math.max(1, (arrayList.size() + CONTENT.length - 1) / CONTENT.length);
/*     */     
/*  65 */     Holder holder = new Holder();
/*  66 */     holder.block = paramBlock;
/*  67 */     holder.page = Math.max(0, Math.min(paramInt, i - 1));
/*  68 */     holder.inventory = Bukkit.createInventory(holder, 54, 
/*  69 */         XCases.text(this.plugin.getConfig().getString("settings.menu-title")));
/*     */     
/*  71 */     for (int k : BLUE) holder.inventory.setItem(k, XCases.item(Material.BLUE_STAINED_GLASS_PANE, " ")); 
/*  72 */     for (int k : LIGHT_BLUE) holder.inventory.setItem(k, XCases.item(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " "));
/*     */     
/*  74 */     int j = holder.page * CONTENT.length;
/*  75 */     for (byte b = 0; b < CONTENT.length && j + b < arrayList.size(); b++) {
/*  76 */       XCases.Case case_ = arrayList.get(j + b);
/*  77 */       holder.inventory.setItem(CONTENT[b], head(case_));
/*  78 */       holder.slots.put(Integer.valueOf(CONTENT[b]), case_.id());
/*     */     } 
/*  80 */     String str = " <gray>(" + holder.page + 1 + "/" + i + ")";
/*  81 */     holder.inventory.setItem(48, XCases.item(Material.ARROW, "<yellow>Назад" + str));
/*  82 */     holder.inventory.setItem(50, XCases.item(Material.ARROW, "<yellow>Вперёд" + str));
/*  83 */     paramPlayer.openInventory(holder.inventory);
/*     */   }
/*     */   
/*     */   private ItemStack head(XCases.Case paramCase) {
/*  87 */     ItemStack itemStack1 = this.heads.get(paramCase.id() + "|" + paramCase.id() + "|" + paramCase.name());
/*  88 */     if (itemStack1 != null) return itemStack1.clone(); 
/*  89 */     ItemStack itemStack2 = new ItemStack(Material.PLAYER_HEAD);
/*  90 */     ItemMeta itemMeta = itemStack2.getItemMeta();
/*  91 */     itemMeta.displayName(XCases.text(paramCase.name()));
/*  92 */     itemMeta.setMaxStackSize(Integer.valueOf(1));
/*  93 */     itemMeta.lore(List.of(XCases.text("<gray>Нажмите, чтобы открыть")));
/*  94 */     String str = paramCase.head();
/*  95 */     if (!str.isEmpty() && itemMeta instanceof SkullMeta) { SkullMeta skullMeta = (SkullMeta)itemMeta;
/*  96 */       PlayerProfile playerProfile = Bukkit.createProfile(
/*  97 */           UUID.nameUUIDFromBytes(str.getBytes(StandardCharsets.UTF_8)));
/*  98 */       playerProfile.setProperty(new ProfileProperty("textures", str));
/*  99 */       skullMeta.setPlayerProfile(playerProfile); }
/*     */     
/* 101 */     itemStack2.setItemMeta(itemMeta);
/* 102 */     this.heads.put(paramCase.id() + "|" + paramCase.id() + "|" + paramCase.name(), itemStack2.clone());
/* 103 */     return itemStack2;
/*     */   } @EventHandler
/*     */   public void onClick(InventoryClickEvent paramInventoryClickEvent) {
/*     */     Holder holder;
/*     */     Player player;
/* 108 */     InventoryHolder inventoryHolder = paramInventoryClickEvent.getView().getTopInventory().getHolder(); if (inventoryHolder instanceof Holder) { holder = (Holder)inventoryHolder; } else { return; }
/* 109 */      paramInventoryClickEvent.setCancelled(true);
/* 110 */     HumanEntity humanEntity = paramInventoryClickEvent.getWhoClicked(); if (humanEntity instanceof Player) { player = (Player)humanEntity; }
/*     */     else { return; }
/* 112 */      int i = paramInventoryClickEvent.getRawSlot();
/* 113 */     String str = holder.slots.get(Integer.valueOf(i));
/*     */     
/* 115 */     if (i == 48 || i == 50) {
/* 116 */       int j = holder.page + ((i == 50) ? 1 : -1);
/* 117 */       Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> open(paramPlayer, paramHolder.block, paramInt));
/* 118 */     } else if (str != null) {
/* 119 */       holder.slots.clear();
/* 120 */       Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
/*     */             paramPlayer.closeInventory();
/*     */             this.plugin.openCase(paramPlayer, paramHolder.block, paramString);
/*     */           });
/*     */     } 
/*     */   }
/*     */   
/*     */   @EventHandler
/*     */   public void onDrag(InventoryDragEvent paramInventoryDragEvent) {
/* 129 */     if (paramInventoryDragEvent.getView().getTopInventory().getHolder() instanceof Holder) paramInventoryDragEvent.setCancelled(true); 
/*     */   }
/*     */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CaseMenu.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */