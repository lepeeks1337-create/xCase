/*    */ package me.xcases;
/*    */ 
/*    */ import org.bukkit.entity.Player;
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
/*    */ final class Session
/*    */   implements InventoryHolder
/*    */ {
/*    */   private final Player player;
/*    */   private final XCases.Reward win;
/*    */   private Inventory inventory;
/*    */   private boolean given;
/*    */   
/*    */   private Session(Player paramPlayer, XCases.Reward paramReward) {
/* 53 */     this.player = paramPlayer;
/* 54 */     this.win = paramReward;
/*    */   }
/*    */ 
/*    */   
/*    */   public Inventory getInventory() {
/* 59 */     return this.inventory;
/*    */   }
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\XCases$Session.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */