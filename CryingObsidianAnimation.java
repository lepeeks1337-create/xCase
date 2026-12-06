/*     */ package me.xcases;
/*     */ 
/*     */ import java.lang.reflect.Constructor;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import java.util.Objects;
/*     */ import java.util.concurrent.ThreadLocalRandom;
/*     */ import me.xcases.api.AnimationSession;
/*     */ import me.xcases.api.CaseAnimation;
/*     */ import me.xcases.api.Prize;
/*     */ import org.bukkit.Location;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.Particle;
/*     */ import org.bukkit.block.Block;
/*     */ import org.bukkit.entity.BlockDisplay;
/*     */ import org.bukkit.entity.Display;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.ItemDisplay;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.util.Transformation;
/*     */ 
/*     */ final class CryingObsidianAnimation
/*     */   implements CaseAnimation
/*     */ {
/*  25 */   private static final int[][] RING = new int[][] { { -2, -3 }, { 0, -3 }, { 2, -3 }, { 3, -2 }, { 3, 0 }, { 3, 2 }, { 2, 3 }, { 0, 3 }, { -2, 3 }, { -3, 2 }, { -3, 0 }, { -3, -2 } };
/*     */ 
/*     */ 
/*     */   
/*     */   private static final class State
/*     */   {
/*  31 */     private final List<Block> ring = new ArrayList<>();
/*  32 */     private final BlockDisplay[] flying = new BlockDisplay[CryingObsidianAnimation.RING.length];
/*     */     
/*     */     private boolean ready;
/*     */     
/*     */     private boolean chosen;
/*     */     private int duration;
/*     */     private int interval;
/*     */     private double height;
/*     */     private double turns;
/*     */   }
/*     */   
/*     */   public String id() {
/*  44 */     return "crying_obsidian";
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean start(AnimationSession paramAnimationSession) {
/*  49 */     State state = new State();
/*  50 */     state.duration = Math.max(1, paramAnimationSession.number("launch-ticks", 30));
/*  51 */     state.interval = Math.max(0, paramAnimationSession.number("launch-interval", 3));
/*  52 */     state.height = paramAnimationSession.decimal("launch-height", 2.5D);
/*  53 */     state.turns = paramAnimationSession.decimal("launch-turns", 1.0D);
/*  54 */     for (int[] arrayOfInt : RING) {
/*  55 */       state.ring.add(paramAnimationSession.center().getRelative(arrayOfInt[0], 0, arrayOfInt[1]));
/*     */     }
/*  57 */     if (!paramAnimationSession.reserve(state.ring)) return false; 
/*  58 */     paramAnimationSession.onClick(paramBlock -> select(paramAnimationSession, paramState, paramBlock));
/*  59 */     paramAnimationSession.later(1L, () -> spiral(paramAnimationSession, paramState, 0));
/*  60 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   private void spiral(AnimationSession paramAnimationSession, State paramState, int paramInt) {
/*  65 */     int i = paramState.duration;
/*  66 */     int j = paramState.interval;
/*  67 */     double d1 = paramState.height;
/*  68 */     double d2 = paramState.turns;
/*  69 */     Location location = paramAnimationSession.center().getLocation();
/*     */     
/*  71 */     for (byte b = 0; b < RING.length; b++) {
/*  72 */       int k = paramInt - b * j;
/*  73 */       if (k >= 0 && k <= i + 2) {
/*  74 */         Block block = paramState.ring.get(b);
/*     */         
/*  76 */         if (k == 0) {
/*  77 */           BlockDisplay blockDisplay = (BlockDisplay)location.getWorld().spawn(location, BlockDisplay.class, paramBlockDisplay -> {
/*     */                 paramBlockDisplay.setPersistent(false);
/*     */                 paramBlockDisplay.setBlock(Material.CRYING_OBSIDIAN.createBlockData());
/*     */                 paramBlockDisplay.setTeleportDuration(2);
/*     */               });
/*  82 */           paramState.flying[b] = blockDisplay;
/*  83 */           paramAnimationSession.track((Entity)blockDisplay);
/*  84 */           paramAnimationSession.sound(location, "launch");
/*  85 */         } else if (k <= i) {
/*  86 */           double d3 = k / i;
/*  87 */           double d4 = d3 * d3 * (3.0D - 2.0D * d3);
/*  88 */           double d5 = Math.atan2(RING[b][1], RING[b][0]) - (1.0D - d4) * d2 * Math.PI * 2.0D;
/*  89 */           double d6 = Math.hypot(RING[b][0], RING[b][1]) * d4;
/*  90 */           paramState.flying[b].teleport(location.clone().add(
/*  91 */                 Math.cos(d5) * d6, 
/*  92 */                 Math.sin(Math.PI * d3) * d1, 
/*  93 */                 Math.sin(d5) * d6));
/*  94 */         } else if (k == i + 2) {
/*  95 */           paramState.flying[b].remove();
/*  96 */           block.setType(Material.CRYING_OBSIDIAN, false);
/*  97 */           effect(paramAnimationSession, block, Material.CRYING_OBSIDIAN, "place");
/*     */         } 
/*     */       } 
/*     */     } 
/* 101 */     if (paramInt < (RING.length - 1) * j + i + 2) {
/* 102 */       paramAnimationSession.later(1L, () -> spiral(paramAnimationSession, paramState, paramInt + 1));
/*     */       return;
/*     */     } 
/* 105 */     paramState.ready = true;
/* 106 */     paramAnimationSession.message("choose-message");
/*     */     
/* 108 */     paramAnimationSession.later(Math.max(1, paramAnimationSession.number("choose-timeout", 600)), () -> select(paramAnimationSession, paramState, paramState.ring.get(ThreadLocalRandom.current().nextInt(paramState.ring.size()))));
/*     */   }
/*     */ 
/*     */   
/*     */   private void select(AnimationSession paramAnimationSession, State paramState, Block paramBlock) {
/* 113 */     if (!paramState.ready || paramState.chosen)
/* 114 */       return;  paramState.chosen = true;
/* 115 */     paramAnimationSession.cancelTasks();
/* 116 */     Prize prize = paramAnimationSession.roll();
/* 117 */     paramAnimationSession.setPrize(prize);
/* 118 */     paramAnimationSession.sound(paramBlock.getLocation().add(0.5D, 0.5D, 0.5D), "select");
/*     */     
/* 120 */     Location location1 = paramBlock.getLocation().add(0.5D, 3.0D, 0.5D);
/* 121 */     Location location2 = paramBlock.getLocation().add(0.5D, 1.4D, 0.5D);
/*     */     
/* 123 */     Location location3 = paramAnimationSession.player().getLocation();
/* 124 */     boolean bool = (Math.abs(location3.getX() - location1.getX()) > Math.abs(location3.getZ() - location1.getZ())) ? true : false;
/* 125 */     location1.setYaw(bool ? 90.0F : 0.0F);
/* 126 */     location1.setPitch(0.0F);
/* 127 */     ItemDisplay itemDisplay = (ItemDisplay)paramBlock.getWorld().spawn(location1, ItemDisplay.class, paramItemDisplay -> {
/*     */           paramItemDisplay.setPersistent(false);
/*     */           paramItemDisplay.setItemStack(new ItemStack(Material.NETHERITE_PICKAXE));
/*     */           paramItemDisplay.setBillboard(Display.Billboard.FIXED);
/*     */           paramItemDisplay.setRotation(paramLocation.getYaw(), 0.0F);
/*     */           flip(paramAnimationSession, paramItemDisplay);
/*     */         });
/* 134 */     paramAnimationSession.track((Entity)itemDisplay);
/*     */     
/* 136 */     int i = Math.max(1, paramAnimationSession.number("fall-ticks", 14)); int j;
/* 137 */     for (j = 1; j <= i; j++) {
/* 138 */       double d1 = j / i;
/* 139 */       double d2 = d1 * d1 * (3.0D - 2.0D * d1);
/* 140 */       paramAnimationSession.later(3L + j, () -> {
/*     */             paramItemDisplay.setTeleportDuration(2);
/*     */             
/*     */             paramItemDisplay.teleport(paramLocation1.clone().add(0.0D, (paramLocation2.getY() - paramLocation1.getY()) * paramDouble, 0.0D));
/*     */           });
/*     */     } 
/* 146 */     j = i + 5;
/* 147 */     int k = j + Math.max(1, paramAnimationSession.number("hit-delay", 28));
/* 148 */     int m = k + Math.max(1, paramAnimationSession.number("reveal-delay", 60));
/* 149 */     paramAnimationSession.later(j, () -> {
/*     */           paramBlock.setType(Material.OBSIDIAN, false);
/*     */           effect(paramAnimationSession, paramBlock, Material.CRYING_OBSIDIAN, "hit");
/*     */         });
/* 153 */     paramAnimationSession.later(k, () -> {
/*     */           effect(paramAnimationSession, paramBlock, Material.OBSIDIAN, "break");
/*     */           paramBlock.setType(Material.AIR, false);
/*     */           paramItemDisplay.remove();
/*     */           paramAnimationSession.showPrize(paramBlock, paramPrize);
/*     */         });
/* 159 */     paramAnimationSession.later(m, () -> {
/*     */           for (Block block : paramState.ring) {
/*     */             if (block.equals(paramBlock))
/*     */               continue;  effect(paramAnimationSession, block, Material.CRYING_OBSIDIAN, "reveal");
/*     */             block.setType(Material.AIR, false);
/*     */             paramAnimationSession.showPrize(block, paramAnimationSession.roll());
/*     */           } 
/*     */         });
/* 167 */     Objects.requireNonNull(paramAnimationSession); paramAnimationSession.later((m + Math.max(1, paramAnimationSession.number("end-delay", 100))), paramAnimationSession::finish);
/*     */   }
/*     */   
/*     */   private void effect(AnimationSession paramAnimationSession, Block paramBlock, Material paramMaterial, String paramString) {
/* 171 */     Location location = paramBlock.getLocation().add(0.5D, 0.5D, 0.5D);
/* 172 */     paramBlock.getWorld().spawnParticle(Particle.BLOCK, location, 40, 0.3D, 0.3D, 0.3D, paramMaterial.createBlockData());
/* 173 */     paramAnimationSession.sound(location, paramString);
/* 174 */     if (paramString.equals("hit") || paramString.equals("break")) {
/*     */       
/* 176 */       Location location1 = paramBlock.getLocation().add(0.5D, 1.05D, 0.5D);
/* 177 */       paramBlock.getWorld().spawnParticle(Particle.BLOCK, location1, 20, 0.3D, 0.1D, 0.3D, paramMaterial.createBlockData());
/* 178 */       paramBlock.getWorld().spawnParticle(Particle.CRIT, location1, 12, 0.25D, 0.1D, 0.25D, 0.2D);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void flip(AnimationSession paramAnimationSession, ItemDisplay paramItemDisplay) {
/*     */     try {
/* 185 */       Class<?> clazz1 = Class.forName("org.joml.Vector3f");
/* 186 */       Class<?> clazz2 = Class.forName("org.joml.AxisAngle4f");
/* 187 */       Constructor<?> constructor1 = clazz1.getConstructor(new Class[] { float.class, float.class, float.class });
/* 188 */       Constructor<?> constructor2 = clazz2.getConstructor(new Class[] { float.class, float.class, float.class, float.class });
/* 189 */       Transformation transformation = (Transformation)Transformation.class.getConstructor(new Class[] { clazz1, clazz2, clazz1, clazz2 }).newInstance(new Object[] { constructor1
/* 190 */             .newInstance(new Object[] { Float.valueOf(0.0F), Float.valueOf(0.0F), Float.valueOf(0.0F) }), constructor2
/* 191 */             .newInstance(new Object[] { Float.valueOf((float)Math.toRadians(paramAnimationSession.decimal("pickaxe-angle", 135.0D))), Float.valueOf(0.0F), Float.valueOf(0.0F), Float.valueOf(1.0F) }), constructor1
/* 192 */             .newInstance(new Object[] { Float.valueOf(1.0F), Float.valueOf(1.0F), Float.valueOf(1.0F) }), constructor2
/* 193 */             .newInstance(new Object[] { Float.valueOf(0.0F), Float.valueOf(0.0F), Float.valueOf(0.0F), Float.valueOf(1.0F) }) });
/* 194 */       paramItemDisplay.setTransformation(transformation);
/* 195 */     } catch (ReflectiveOperationException reflectiveOperationException) {
/* 196 */       paramAnimationSession.logger().warning("Не удалось повернуть кирку: " + String.valueOf(reflectiveOperationException));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CryingObsidianAnimation.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */