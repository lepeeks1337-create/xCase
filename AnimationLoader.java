/*    */ package me.xcases;
/*    */ import java.io.File;
/*    */ import java.io.IOException;
/*    */ import java.net.URL;
/*    */ import java.net.URLClassLoader;
/*    */ import java.util.ArrayList;
/*    */ import java.util.Arrays;
/*    */ import java.util.Locale;
/*    */ import java.util.Map;
/*    */ import java.util.ServiceLoader;
/*    */ import java.util.logging.Level;
/*    */ import java.util.logging.Logger;
/*    */ import me.xcases.api.CaseAnimation;
/*    */ 
/*    */ final class AnimationLoader {
/* 16 */   private final List<URLClassLoader> loaders = new ArrayList<>();
/*    */   
/*    */   void load(File paramFile, Logger paramLogger, Map<String, CaseAnimation> paramMap) {
/* 19 */     File[] arrayOfFile = paramFile.listFiles((paramFile, paramString) -> paramString.toLowerCase(Locale.ROOT).endsWith(".jar"));
/* 20 */     if (arrayOfFile == null)
/* 21 */       return;  Arrays.sort((Object[])arrayOfFile);
/*    */     
/* 23 */     for (File file : arrayOfFile) {
/*    */       
/*    */       try {
/* 26 */         URLClassLoader uRLClassLoader = new URLClassLoader(new URL[] { file.toURI().toURL() }, AnimationLoader.class.getClassLoader());
/* 27 */         this.loaders.add(uRLClassLoader);
/* 28 */         byte b = 0;
/* 29 */         for (CaseAnimation caseAnimation : ServiceLoader.<CaseAnimation>load(CaseAnimation.class, uRLClassLoader)) {
/* 30 */           if (caseAnimation.getClass().getClassLoader() != uRLClassLoader)
/* 31 */             continue;  b++;
/* 32 */           if (paramMap.putIfAbsent(caseAnimation.id(), caseAnimation) != null) {
/* 33 */             paramLogger.warning(file.getName() + ": анимация " + file.getName() + " уже есть, пропущена"); continue;
/*    */           } 
/* 35 */           paramLogger.info("Загружена анимация " + caseAnimation.id() + " из " + file.getName());
/*    */         } 
/*    */         
/* 38 */         if (b == 0) paramLogger.warning(file.getName() + ": это не модуль анимации"); 
/* 39 */       } catch (Exception|java.util.ServiceConfigurationError|LinkageError exception) {
/*    */         
/* 41 */         paramLogger.log(Level.SEVERE, "Не удалось загрузить " + file.getName(), exception);
/*    */       } 
/*    */     } 
/*    */   }
/*    */   
/*    */   void close() {
/* 47 */     for (URLClassLoader uRLClassLoader : this.loaders) {
/*    */       try {
/* 49 */         uRLClassLoader.close();
/* 50 */       } catch (IOException iOException) {}
/*    */     } 
/*    */ 
/*    */     
/* 54 */     this.loaders.clear();
/*    */   }
/*    */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\AnimationLoader.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */