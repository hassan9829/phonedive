package com.hassanstudio.nada;
import androidx.room.*;
import android.content.Context;
import androidx.annotation.NonNull;
@Database(entities={Experience.Item.class},version=1,exportSchema=false)
public abstract class Experience extends RoomDatabase {
 @Entity public static class Item {
  @PrimaryKey @NonNull public String phrase="";
  @NonNull public String plan="";
  public long lastUsed;
 }
 @Dao public interface History {
  @Query("SELECT plan FROM Item WHERE phrase=:key") String lookup(String key);
  @Insert(onConflict=OnConflictStrategy.REPLACE) void save(Item item);
  @Query("DELETE FROM Item WHERE phrase NOT IN (SELECT phrase FROM Item ORDER BY lastUsed DESC LIMIT 128)") void trim();
  @Query("DELETE FROM Item") void clear();
 }
 public abstract History history();
 private static Experience db;
 static synchronized History get(Context c){
  if(db==null)db=Room.databaseBuilder(c.getApplicationContext(),Experience.class,"nada-agent.db").build();
  return db.history();
 }
}