package me.xcases.api;

import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public interface AnimationSession {
  Player player();
  
  Block center();
  
  boolean reserve(List<Block> paramList);
  
  void onClick(Consumer<Block> paramConsumer);
  
  void later(long paramLong, Runnable paramRunnable);
  
  void every(long paramLong, Runnable paramRunnable);
  
  void onFinish(Runnable paramRunnable);
  
  Component text(String paramString);
  
  boolean bool(String paramString, boolean paramBoolean);
  
  void cancelTasks();
  
  void track(Entity paramEntity);
  
  Prize roll();
  
  void setPrize(Prize paramPrize);
  
  void showPrize(Block paramBlock, Prize paramPrize);
  
  int number(String paramString, int paramInt);
  
  double decimal(String paramString, double paramDouble);
  
  void sound(Location paramLocation, String paramString);
  
  void message(String paramString);
  
  Logger logger();
  
  void finish();
}


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\api\AnimationSession.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */