/*    */ package me.xcases;
/*    */ 
/*    */ import java.util.HashMap;
/*    */ import java.util.Map;
/*    */ import org.bukkit.block.Block;
/*    */ import org.bukkit.inventory.Inventory;
/*    */ import org.bukkit.inventory.InventoryHolder;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ final class Holder
/*    */   implements InventoryHolder
/*    */ {
/*    */   private Block block;
/*    */   private int page;
/* 39 */   private final Map<Integer, String> slots = new HashMap<>();
/*    */   
/*    */   private Inventory inventory;
/*    */   
/*    */   public Inventory getInventory() {
/* 44 */     return this.inventory;
/*    */   }
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CaseMenu$Holder.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */