package com.ianblk.zianmobs.storage;

import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.Properties;

/** Sin Minecraft para poder probarla. */
public final class StorageRetention {
 private StorageRetention(){}
 /** Escritura atómica de storage.properties; falla cerrado si SQLite no está configurado. */
 public static void save(Path directory,int historyDays,int inactiveDays)throws java.io.IOException{
  Path file=directory.resolve("storage.properties");Properties properties=new Properties();
  if(!Files.isRegularFile(file))throw new java.io.IOException("SQLite is not configured");
  try(var reader=Files.newBufferedReader(file)){properties.load(reader);}
  properties.setProperty(StorageFiles.MOD+".history-days",Integer.toString(historyDays));
  properties.setProperty(StorageFiles.MOD+".inactive-days",Integer.toString(inactiveDays));
  Path temporary=Files.createTempFile(directory,"retention-",".tmp");
  try{
   try(var writer=Files.newBufferedWriter(temporary)){properties.store(writer,"Zian retention; pending receipts and progression are protected");}
   try(var channel=FileChannel.open(temporary,StandardOpenOption.WRITE)){channel.force(true);}
   Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(temporary);}
 }
}
