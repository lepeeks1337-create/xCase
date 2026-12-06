/*    */ package me.xcases;
/*    */ 
/*    */ import java.util.List;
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
/*    */ final class Case
/*    */   extends Record
/*    */ {
/*    */   private final String id;
/*    */   private final String name;
/*    */   private final String animation;
/*    */   private final String head;
/*    */   private final List<XCases.Reward> rewards;
/*    */   
/*    */   public final String toString() {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: <illegal opcode> toString : (Lme/xcases/XCases$Case;)Ljava/lang/String;
/*    */     //   6: areturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #44	-> 0
/*    */   }
/*    */   
/*    */   public final int hashCode() {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: <illegal opcode> hashCode : (Lme/xcases/XCases$Case;)I
/*    */     //   6: ireturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #44	-> 0
/*    */   }
/*    */   
/*    */   public final boolean equals(Object paramObject) {
/*    */     // Byte code:
/*    */     //   0: aload_0
/*    */     //   1: aload_1
/*    */     //   2: <illegal opcode> equals : (Lme/xcases/XCases$Case;Ljava/lang/Object;)Z
/*    */     //   7: ireturn
/*    */     // Line number table:
/*    */     //   Java source line number -> byte code offset
/*    */     //   #44	-> 0
/*    */   }
/*    */   
/*    */   Case(String paramString1, String paramString2, String paramString3, String paramString4, List<XCases.Reward> paramList) {
/* 44 */     this.id = paramString1; this.name = paramString2; this.animation = paramString3; this.head = paramString4; this.rewards = paramList; } public String id() { return this.id; } public String name() { return this.name; } public String animation() { return this.animation; } public String head() { return this.head; } public List<XCases.Reward> rewards() { return this.rewards; }
/*    */ 
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\XCases$Case.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */