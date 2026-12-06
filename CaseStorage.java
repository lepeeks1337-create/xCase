/*     */ package me.xcases;
/*     */ 
/*     */ import java.io.File;
/*     */ import java.io.IOException;
/*     */ import java.sql.Connection;
/*     */ import java.sql.DriverManager;
/*     */ import java.sql.PreparedStatement;
/*     */ import java.sql.ResultSet;
/*     */ import java.sql.SQLException;
/*     */ import java.sql.Statement;
/*     */ import java.util.Arrays;
/*     */ import java.util.Collection;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import java.util.Objects;
/*     */ import java.util.UUID;
/*     */ import java.util.concurrent.ExecutorService;
/*     */ import java.util.concurrent.Executors;
/*     */ import java.util.concurrent.TimeUnit;
/*     */ import org.bukkit.configuration.file.FileConfiguration;
/*     */ import org.bukkit.configuration.file.YamlConfiguration;
/*     */ 
/*     */ final class CaseStorage {
/*     */   private final XCases plugin;
/*     */   private final File dataFile;
/*     */   private final File blocksFile;
/*  27 */   private final Map<UUID, Map<String, Integer>> counts = new HashMap<>();
/*  28 */   private final Map<String, String> blocks = new HashMap<>();
/*     */   
/*     */   private final boolean mysql;
/*     */   private String url;
/*     */   private String user;
/*     */   private String password;
/*     */   private String casesTable;
/*     */   private String blocksTable;
/*     */   private ExecutorService writer;
/*     */   
/*     */   CaseStorage(XCases paramXCases) {
/*  39 */     this.plugin = paramXCases;
/*  40 */     this.dataFile = new File(paramXCases.getDataFolder(), "data.yml");
/*  41 */     this.blocksFile = new File(paramXCases.getDataFolder(), "blocks.yml");
/*  42 */     this.mysql = paramXCases.getConfig().getBoolean("mysql.enabled", false);
/*  43 */     if (this.mysql) {
/*  44 */       connect();
/*     */     } else {
/*  46 */       readCounts();
/*  47 */       readBlocks();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   int count(UUID paramUUID, String paramString) {
/*  54 */     return ((Integer)((Map)this.counts.getOrDefault(paramUUID, Map.of())).getOrDefault(paramString, Integer.valueOf(0))).intValue();
/*     */   }
/*     */   
/*     */   int total(UUID paramUUID, Collection<String> paramCollection) {
/*  58 */     return paramCollection.stream().mapToInt(paramString -> count(paramUUID, paramString)).sum();
/*     */   }
/*     */   
/*     */   void add(UUID paramUUID, String paramString, int paramInt) {
/*  62 */     int i = Math.max(0, count(paramUUID, paramString) + paramInt);
/*  63 */     put(paramUUID, paramString, i);
/*  64 */     if (!this.mysql) {
/*  65 */       saveCounts();
/*  66 */     } else if (i == 0) {
/*  67 */       write("DELETE FROM " + this.casesTable + " WHERE player = ? AND case_id = ?", new Object[] { paramUUID.toString(), paramString });
/*     */     } else {
/*  69 */       write("REPLACE INTO " + this.casesTable + " (player, case_id, amount) VALUES (?, ?, ?)", new Object[] { paramUUID
/*  70 */             .toString(), paramString, Integer.valueOf(i) });
/*     */     } 
/*     */   }
/*     */   
/*     */   private void put(UUID paramUUID, String paramString, int paramInt) {
/*  75 */     Map<String, Integer> map = this.counts.computeIfAbsent(paramUUID, paramUUID -> new HashMap<>());
/*  76 */     if (paramInt > 0) { map.put(paramString, Integer.valueOf(paramInt)); }
/*  77 */     else { map.remove(paramString); }
/*     */   
/*     */   }
/*     */ 
/*     */   
/*     */   Map<String, String> loadBlocks() {
/*  83 */     if (!this.mysql) readBlocks(); 
/*  84 */     return this.blocks;
/*     */   }
/*     */   
/*     */   void setBlock(String paramString1, String paramString2) {
/*  88 */     this.blocks.put(paramString1, paramString2);
/*  89 */     if (this.mysql) {
/*  90 */       write("REPLACE INTO " + this.blocksTable + " (position, case_id) VALUES (?, ?)", new Object[] { paramString1, paramString2 });
/*     */     } else {
/*  92 */       saveBlocks();
/*     */     } 
/*     */   }
/*     */   
/*     */   void removeBlock(String paramString) {
/*  97 */     this.blocks.remove(paramString);
/*  98 */     if (this.mysql) {
/*  99 */       write("DELETE FROM " + this.blocksTable + " WHERE position = ?", new Object[] { paramString });
/*     */     } else {
/* 101 */       saveBlocks();
/*     */     } 
/*     */   }
/*     */   
/*     */   void close() {
/* 106 */     if (this.writer == null)
/* 107 */       return;  this.writer.shutdown();
/*     */     try {
/* 109 */       if (!this.writer.awaitTermination(15L, TimeUnit.SECONDS)) {
/* 110 */         this.plugin.getLogger().severe("Не все данные успели записаться в MySQL!");
/*     */       }
/* 112 */     } catch (InterruptedException interruptedException) {
/* 113 */       Thread.currentThread().interrupt();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static YamlConfiguration read(File paramFile) {
/* 120 */     YamlConfiguration yamlConfiguration = new YamlConfiguration();
/* 121 */     if (!paramFile.exists()) return yamlConfiguration; 
/*     */     try {
/* 123 */       yamlConfiguration.load(paramFile);
/* 124 */     } catch (Exception exception) {
/*     */       
/* 126 */       throw new IllegalStateException("Не удалось прочитать " + paramFile.getName(), exception);
/*     */     } 
/* 128 */     return yamlConfiguration;
/*     */   }
/*     */   
/*     */   private void readCounts() {
/* 132 */     this.counts.clear();
/* 133 */     YamlConfiguration yamlConfiguration = read(this.dataFile);
/* 134 */     for (String str : yamlConfiguration.getKeys(false)) {
/* 135 */       for (String str1 : yamlConfiguration.getConfigurationSection(str).getKeys(false)) {
/* 136 */         put(UUID.fromString(str), str1, yamlConfiguration.getInt(str + "." + str));
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   private void readBlocks() {
/* 142 */     YamlConfiguration yamlConfiguration = read(this.blocksFile);
/* 143 */     this.blocks.clear();
/* 144 */     for (String str : yamlConfiguration.getKeys(false)) {
/* 145 */       this.blocks.put(str, yamlConfiguration.getString(str));
/*     */     }
/*     */   }
/*     */   
/*     */   private void saveCounts() {
/* 150 */     YamlConfiguration yamlConfiguration = new YamlConfiguration();
/* 151 */     this.counts.forEach((paramUUID, paramMap) -> paramMap.forEach(()));
/* 152 */     save(yamlConfiguration, this.dataFile);
/*     */   }
/*     */   
/*     */   private void saveBlocks() {
/* 156 */     YamlConfiguration yamlConfiguration = new YamlConfiguration();
/* 157 */     Objects.requireNonNull(yamlConfiguration); this.blocks.forEach(yamlConfiguration::set);
/* 158 */     save(yamlConfiguration, this.blocksFile);
/*     */   }
/*     */   
/*     */   private void save(YamlConfiguration paramYamlConfiguration, File paramFile) {
/*     */     try {
/* 163 */       paramYamlConfiguration.save(paramFile);
/* 164 */     } catch (IOException iOException) {
/* 165 */       this.plugin.getLogger().severe("Не удалось сохранить " + paramFile.getName() + ": " + iOException.getMessage());
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private Connection open() throws SQLException {
/* 172 */     return DriverManager.getConnection(this.url, this.user, this.password);
/*     */   }
/*     */   
/*     */   private void connect() {
/* 176 */     FileConfiguration fileConfiguration = this.plugin.getConfig();
/* 177 */     this
/* 178 */       .url = "jdbc:mysql://" + fileConfiguration.getString("mysql.host", "localhost") + ":" + fileConfiguration.getInt("mysql.port", 3306) + "/" + fileConfiguration.getString("mysql.database", "minecraft") + "?connectTimeout=5000&socketTimeout=10000&characterEncoding=utf8";
/*     */     
/* 180 */     this.user = fileConfiguration.getString("mysql.user", "root");
/* 181 */     this.password = fileConfiguration.getString("mysql.password", "");
/* 182 */     String str = fileConfiguration.getString("mysql.table-prefix", "xcases_").replaceAll("[^A-Za-z0-9_]", "");
/* 183 */     this.casesTable = str + "cases";
/* 184 */     this.blocksTable = str + "blocks";
/*     */ 
/*     */     
/* 187 */     try { Class.forName("com.mysql.cj.jdbc.Driver");
/* 188 */       Connection connection = open(); try { Statement statement = connection.createStatement(); 
/* 189 */         try { statement.execute("CREATE TABLE IF NOT EXISTS " + this.casesTable + " (player CHAR(36) NOT NULL, case_id VARCHAR(64) NOT NULL, amount INT NOT NULL, PRIMARY KEY (player, case_id))");
/*     */ 
/*     */           
/* 192 */           statement.execute("CREATE TABLE IF NOT EXISTS " + this.blocksTable + " (position VARCHAR(191) NOT NULL PRIMARY KEY, case_id VARCHAR(64) NOT NULL)");
/*     */           
/* 194 */           importFiles(connection);
/*     */           
/* 196 */           ResultSet resultSet = statement.executeQuery("SELECT player, case_id, amount FROM " + this.casesTable); 
/* 197 */           try { while (resultSet.next()) {
/* 198 */               put(UUID.fromString(resultSet.getString(1)), resultSet.getString(2), resultSet.getInt(3));
/*     */             }
/* 200 */             if (resultSet != null) resultSet.close();  } catch (Throwable throwable) { if (resultSet != null)
/* 201 */               try { resultSet.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  this.blocks.clear();
/* 202 */           resultSet = statement.executeQuery("SELECT position, case_id FROM " + this.blocksTable); 
/* 203 */           try { for (; resultSet.next(); this.blocks.put(resultSet.getString(1), resultSet.getString(2)));
/* 204 */             if (resultSet != null) resultSet.close();  } catch (Throwable throwable) { if (resultSet != null)
/* 205 */               try { resultSet.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  if (statement != null) statement.close();  } catch (Throwable throwable) { if (statement != null) try { statement.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  if (connection != null) connection.close();  } catch (Throwable throwable) { if (connection != null)
/* 206 */           try { connection.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  } catch (ClassNotFoundException|SQLException classNotFoundException)
/* 207 */     { throw new IllegalStateException("Не удалось подключиться к MySQL", classNotFoundException); }
/*     */     
/* 209 */     this.writer = Executors.newSingleThreadExecutor();
/* 210 */     this.plugin.getLogger().info("Подключено к MySQL");
/*     */   }
/*     */ 
/*     */   
/*     */   private void importFiles(Connection paramConnection) throws SQLException {
/* 215 */     if (this.dataFile.exists()) {
/* 216 */       readCounts();
/*     */       
/* 218 */       PreparedStatement preparedStatement = paramConnection.prepareStatement("INSERT IGNORE INTO " + this.casesTable + " (player, case_id, amount) VALUES (?, ?, ?)");
/*     */       
/* 220 */       try { for (Map.Entry<UUID, Map<String, Integer>> entry : this.counts.entrySet()) {
/* 221 */           for (Map.Entry entry1 : ((Map)entry.getValue()).entrySet()) {
/* 222 */             preparedStatement.setString(1, ((UUID)entry.getKey()).toString());
/* 223 */             preparedStatement.setString(2, (String)entry1.getKey());
/* 224 */             preparedStatement.setInt(3, ((Integer)entry1.getValue()).intValue());
/* 225 */             preparedStatement.executeUpdate();
/*     */           } 
/*     */         } 
/* 228 */         if (preparedStatement != null) preparedStatement.close();  } catch (Throwable throwable) { if (preparedStatement != null)
/* 229 */           try { preparedStatement.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  this.counts.clear();
/* 230 */       markImported(this.dataFile);
/*     */     } 
/* 232 */     if (this.blocksFile.exists()) {
/* 233 */       readBlocks();
/* 234 */       PreparedStatement preparedStatement = paramConnection.prepareStatement("INSERT IGNORE INTO " + this.blocksTable + " (position, case_id) VALUES (?, ?)");
/*     */       
/* 236 */       try { for (Map.Entry<String, String> entry : this.blocks.entrySet()) {
/* 237 */           preparedStatement.setString(1, (String)entry.getKey());
/* 238 */           preparedStatement.setString(2, (String)entry.getValue());
/* 239 */           preparedStatement.executeUpdate();
/*     */         } 
/* 241 */         if (preparedStatement != null) preparedStatement.close();  } catch (Throwable throwable) { if (preparedStatement != null)
/* 242 */           try { preparedStatement.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  markImported(this.blocksFile);
/*     */     } 
/*     */   }
/*     */   
/*     */   private void markImported(File paramFile) {
/* 247 */     if (!paramFile.renameTo(new File(paramFile.getPath() + ".imported-" + paramFile.getPath()))) {
/* 248 */       throw new IllegalStateException("Не удалось переименовать " + paramFile.getName());
/*     */     }
/* 250 */     this.plugin.getLogger().info(paramFile.getName() + " перенесён в MySQL");
/*     */   }
/*     */   
/*     */   private void write(String paramString, Object... paramVarArgs) {
/* 254 */     Query query = paramConnection -> { PreparedStatement preparedStatement = paramConnection.prepareStatement(paramString); try { for (byte b = 0; b < paramArrayOfObject.length; b++) preparedStatement.setObject(b + 1, paramArrayOfObject[b]);  preparedStatement.executeUpdate(); if (preparedStatement != null)
/* 255 */             preparedStatement.close();  } catch (Throwable throwable) { if (preparedStatement != null) try { preparedStatement.close(); } catch (Throwable throwable1)
/*     */             { throwable.addSuppressed(throwable1); }
/*     */               throw throwable; }
/*     */       
/*     */       };
/* 260 */     this.writer.execute(() -> { for (byte b = 1; b <= 3; b++) { try { Connection connection = open(); try { paramQuery.run(connection); if (connection != null)
/*     */                   connection.close();  return; }
/* 262 */               catch (Throwable throwable) { if (connection != null) try { connection.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }
/*     */                     throw throwable; }
/*     */                }
/* 265 */             catch (SQLException sQLException)
/*     */             { if (b == 3)
/*     */                 this.plugin.getLogger().severe("Ошибка записи в MySQL: " + sQLException.getMessage() + " | " + paramString + " | " + Arrays.toString(paramArrayOfObject));  }
/*     */              }
/*     */         
/*     */         });
/*     */   }
/*     */   
/*     */   private static interface Query {
/*     */     void run(Connection param1Connection) throws SQLException;
/*     */   }
/*     */ }


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CaseStorage.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */