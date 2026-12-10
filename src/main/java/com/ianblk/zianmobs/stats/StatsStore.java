package com.ianblk.zianmobs.stats;

import com.ianblk.zianmobs.core.AtomicJson;
import com.ianblk.zianmobs.core.WriteBehind;
import com.ianblk.zianmobs.storage.StorageFiles;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;

/** Estadísticas por jugador: totales y temporada. Todo en memoria; se escribe en lotes y falla cerrado si el archivo no es de confianza. */
public final class StatsStore {
 public static final int FORMAT=1;
 public record Row(UUID id,String name,long value){}
 public record Hologram(String id,String dimension,double x,double y,double z,String category){}
 private static final class Data{int formatVersion=FORMAT;int season=1;long seasonStart;Map<UUID,PlayerStats> total=new HashMap<>(),current=new HashMap<>();Map<UUID,String> names=new HashMap<>();List<Hologram> holograms=new ArrayList<>();}
 private static final class Archive{int formatVersion=FORMAT;int season;long seasonStart,seasonEnd;Map<UUID,PlayerStats> stats;Map<UUID,String> names;}
 private static final java.util.regex.Pattern VALID_DIM=java.util.regex.Pattern.compile("([a-z0-9_.-]+:)?[a-z0-9/._-]+");
 private static final com.google.gson.Gson COMPACT=new com.google.gson.GsonBuilder().disableHtmlEscaping().create();
 private final Path file;private final Consumer<String> warn;private final WriteBehind writer;private Data data;private boolean readOnly;
 public StatsStore(Path file,Consumer<String> warn){
  this.file=file;this.warn=warn;
  writer=new WriteBehind(()->{if(!readOnly){data.total.values().forEach(PlayerStats::clean);data.current.values().forEach(PlayerStats::clean);AtomicJson.writeEncoded(file,COMPACT.toJson(data));}},e->warn.accept("No se pudo guardar stats.json; se reintentará: "+e),()->{});
  load();
 }
 private void load(){
  try{
   if(!StorageFiles.exists(file)){data=fresh();return;}
   var read=AtomicJson.read(file,Data.class,null);
   if(read==null)throw new IOException("Archivo vacío");
   if(read.formatVersion>FORMAT){readOnly=true;warn.accept("stats.json tiene una versión futura ("+read.formatVersion+"); se usa solo lectura y no se sobrescribe");}
   else if(read.formatVersion<1)throw new IOException("Versión inválida");
   if(read.total==null)read.total=new HashMap<>();if(read.current==null)read.current=new HashMap<>();if(read.names==null)read.names=new HashMap<>();if(read.holograms==null)read.holograms=new ArrayList<>();
   read.total.values().removeIf(Objects::isNull);read.current.values().removeIf(Objects::isNull);read.total.values().forEach(PlayerStats::clean);read.current.values().forEach(PlayerStats::clean);
   read.holograms.removeIf(h->h==null||h.id()==null||h.dimension()==null||!VALID_DIM.matcher(h.dimension()).matches()||Category.of(String.valueOf(h.category()))==null);
   if(read.season<1)read.season=1;
   data=read;
  }catch(IOException|RuntimeException error){
   var target=file.resolveSibling("stats-corrupt-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))+".json");
   try{StorageFiles.move(file,target);warn.accept("stats.json ilegible ("+error+"); renombrado a "+target.getFileName()+" y se empieza vacío");}
   catch(IOException|RuntimeException moveFailure){readOnly=true;warn.accept("stats.json ilegible y no se pudo apartar ("+moveFailure+"); no se escribirá para no perder datos");}
   data=fresh();
  }
 }
 private static Data fresh(){var d=new Data();d.seasonStart=System.currentTimeMillis();return d;}
 public boolean readOnly(){return readOnly;}
 public int season(){return data.season;}
 public long seasonStart(){return data.seasonStart;}
 private PlayerStats entry(Map<UUID,PlayerStats> map,UUID id){var s=map.get(id);if(s==null){s=new PlayerStats();map.put(id,s);}return s;}
 /** Suma deltas a total y temporada. */
 public void add(UUID id,String name,long kills,long bosses,long deaths,long seconds,double dealt,double taken){
  String shown=name==null||name.isBlank()?"?":name.length()>32?name.substring(0,32):name;
  if(!shown.equals(data.names.get(id)))data.names.put(id,shown);
  for(var s:new PlayerStats[]{entry(data.total,id),entry(data.current,id)}){s.mobKills+=kills;s.bossKills+=bosses;s.deaths+=deaths;s.dungeonSeconds+=seconds;s.damageDealt+=dealt;s.damageTaken+=taken;}
  writer.mark();
 }
 public void kill(UUID id,String name,boolean boss){add(id,name,boss?0:1,boss?1:0,0,0,0,0);}
 public PlayerStats total(UUID id){var s=data.total.get(id);return s==null?new PlayerStats():s.copy();}
 public PlayerStats season(UUID id){var s=data.current.get(id);return s==null?new PlayerStats():s.copy();}
 public String name(UUID id){return data.names.getOrDefault(id,"?");}
 public Collection<String> names(){return List.copyOf(data.names.values());}
 /** Jugador por nombre (sin distinguir mayúsculas) entre los vistos alguna vez. */
 public UUID find(String name){for(var e:data.names.entrySet())if(e.getValue().equalsIgnoreCase(name))return e.getKey();return null;}
 /** Orden completo: valor descendente y, en empate, nombre y UUID; solo quien tiene valor mayor que cero. */
 public List<Row> sorted(Category category,boolean season){
  var rows=new ArrayList<Row>();
  for(var e:(season?data.current:data.total).entrySet()){long v=category.value(e.getValue());if(v>0)rows.add(new Row(e.getKey(),name(e.getKey()),v));}
  rows.sort(Comparator.comparingLong(Row::value).reversed().thenComparing(r->r.name().toLowerCase(Locale.ROOT)).thenComparing(Row::id));
  return rows;
 }
 /** Guarda la temporada actual en stats-season-&lt;id&gt;.json (sin pisar nada) y empieza otra; los totales no cambian. Devuelve el id cerrado. */
 public int resetSeason(Path dir)throws IOException{
  if(readOnly)throw new IllegalStateException("Estadísticas en solo lectura");
  var copy=dir.resolve("stats-season-"+data.season+".json");
  if(StorageFiles.exists(copy))throw new IOException("Ya existe "+copy.getFileName()+"; no se sobrescribe");
  var archive=new Archive();archive.season=data.season;archive.seasonStart=data.seasonStart;archive.seasonEnd=System.currentTimeMillis();archive.stats=data.current;archive.names=data.names;
  AtomicJson.write(copy,archive);
  int closed=data.season;data.season++;data.seasonStart=System.currentTimeMillis();data.current=new HashMap<>();writer.mark();flush();
  return closed;
 }
 /** Nombre de holograma: a-z, 0-9, _ y -, de 1 a 24 caracteres (el nombre es el id guardado; los ids antiguos aleatorios siguen valiendo). */
 public static boolean validName(String name){return name!=null&&name.matches("[a-z0-9_-]{1,24}");}
 /** Primer {@code <categoria>-<n>} que no esté en {@code taken}. */
 public static String uniqueName(String category,Collection<String> taken){for(int n=1;;n++){String name=category+"-"+n;if(!taken.contains(name))return name;}}
 public List<Hologram> holograms(){return List.copyOf(data.holograms);}
 public void addHologram(Hologram h){data.holograms.add(h);writer.mark();flush();}
 public boolean removeHologram(String id){boolean removed=data.holograms.removeIf(h->h.id().equals(id));if(removed){writer.mark();flush();}return removed;}
 /** Sustituye el holograma {@code id} por lo que devuelva {@code change} y lo guarda; false si no existe. */
 public boolean updateHologram(String id,java.util.function.UnaryOperator<Hologram> change){for(int i=0;i<data.holograms.size();i++)if(data.holograms.get(i).id().equals(id)){data.holograms.set(i,change.apply(data.holograms.get(i)));writer.mark();flush();return true;}return false;}
 public boolean flush(){return writer.flush();}
 public boolean flushIfDirty(){return writer.flushIfDirty();}
}
