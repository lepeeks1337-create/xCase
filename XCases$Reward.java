/*    */ package me.xcases;
/*    */ 
/*    */ import java.util.List;
/*    */ import me.xcases.api.Prize;
/*    */ import org.bukkit.Material;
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
/*    */ final class Reward
/*    */   extends Record
/*    */   implements Prize
/*    */ {
/*    */   private final String name;
/*    */   private final Material icon;
/*    */   private final double chance;
/*    */   private final List<String> commands;
/*    */   
/*    */   public final String toString() {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: <illegal opcode> toString : (Lme/xcases/XCases$Reward;)Ljava/lang/String;
/*    */     //   6: areturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #41	-> 0
/*    */   }
/*    */   
/*    */   public final int hashCode() {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: <illegal opcode> hashCode : (Lme/xcases/XCases$Reward;)I
/*    */     //   6: ireturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #41	-> 0
/*    */   }
/*    */   
/*    */   public final boolean equals(Object paramObject) {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: aload_1
/*    */     //   2: <illegal opcode> equals : (Lme/xcases/XCases$Reward;Ljava/lang/Object;)Z
/*    */     //   7: ireturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #41	-> 0
/*    */   }
/*    */   
/*    */   Reward(String paramString, Material paramMaterial, double paramDouble, List<String> paramList) {
/* 41 */     this.name = paramString; this.icon = paramMaterial; this.chance = paramDouble; this.commands = paramList; } public String name() { return this.name; } public Material icon() { return this.icon; } public double chance() { return this.chance; } public List<String> commands() { return this.commands; }
/*    */ 
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\XCases$Reward.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */