/*    */ package me.xcases;
/*    */ 
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ import org.bukkit.block.Block;
/*    */ import org.bukkit.entity.BlockDisplay;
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
/*    */ final class State
/*    */ {
/* 31 */   private final List<Block> ring = new ArrayList<>();
/* 32 */   private final BlockDisplay[] flying = new BlockDisplay[CryingObsidianAnimation.RING.length];
/*    */   private boolean ready;
/*    */   private boolean chosen;
/*    */   private int duration;
/*    */   private int interval;
/*    */   private double height;
/*    */   private double turns;
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CryingObsidianAnimation$State.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */