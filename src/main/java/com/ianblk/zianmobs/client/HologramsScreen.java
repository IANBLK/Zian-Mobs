package com.ianblk.zianmobs.client;
import static com.ianblk.zianmobs.client.Ui.ui;
import com.google.gson.*;
import com.ianblk.zianmobs.MobsNetwork;
import com.ianblk.zianmobs.stats.Category;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;

/** Panel «Hologramas del ranking»: lista, mover (±0,5), traer, ir, cambiar categoría y quitar. Toda la lógica y la validación están en el servidor; aquí solo se dibuja y se pide. */
public final class HologramsScreen extends ManagerThemedScreen {
 private static final int W=560,H=376,PER=6;
 private final JsonObject data;private String selected;private int left,top,page;
 public HologramsScreen(JsonObject data){super(Component.literal(ui("Hologramas del ranking")));this.data=data;selected=data.get("selected").getAsString();var rows=data.getAsJsonArray("rows");for(int i=0;i<rows.size();i++)if(rows.get(i).getAsJsonObject().get("id").getAsString().equals(selected))page=i/PER;}
 private void send(String op){PacketDistributor.sendToServer(new MobsNetwork.Request("holograms",selected+"|"+op));}
 private Button button(int x,int y,int width,String label,String tip,Runnable action){var b=addRenderableWidget(themed(x,y,width,20,Component.literal(label),v->action.run()));if(tip!=null)b.setTooltip(Tooltip.create(Component.literal(tip)));return b;}
 private String label(JsonObject row){
  var category=Category.of(row.get("category").getAsString());String dimension=row.get("dimension").getAsString();int colon=dimension.indexOf(':');double distance=row.get("distance").getAsDouble();
  return row.get("id").getAsString()+" · "+(category==null?row.get("category").getAsString():TopScreen.shortName(category))+" · "+dimension.substring(colon+1)+" · "+String.format(Locale.ROOT,"%.1f, %.1f, %.1f",row.get("x").getAsDouble(),row.get("y").getAsDouble(),row.get("z").getAsDouble())+" · "+(distance<0?ui("otra dimensión"):Math.round(distance)+" m");
 }
 @Override protected void init(){
  fitViewport(600,400);left=(width-W)/2;top=(height-H)/2;
  var rows=data.getAsJsonArray("rows");int pages=Math.max(1,(rows.size()+PER-1)/PER);page=Math.max(0,Math.min(page,pages-1));
  for(int i=page*PER;i<Math.min(rows.size(),(page+1)*PER);i++){var row=rows.get(i).getAsJsonObject();String id=row.get("id").getAsString();button(left+12,top+54+(i-page*PER)*24,W-24,Ui.fit(font,label(row),W-36),null,()->{selected=id;rebuildWidgets();}).active=!id.equals(selected);}
  button(left+12,top+202,32,"<",null,()->{page--;rebuildWidgets();}).active=page>0;button(left+48,top+202,32,">",null,()->{page++;rebuildWidgets();}).active=page+1<pages;
  int col=(W-24-24)/4;boolean on=!selected.isEmpty();
  String[][] grid={{"here","Traer aquí","Mueve el holograma al bloque que miras (a 6 bloques o menos) o, si no miras ninguno, adonde estás."},{"goto","Ir","Te teletransporta junto al holograma."},{"cat","Cambiar categoría","Elige qué ranking muestra este holograma."},{"remove","Quitar","Borra este holograma; te pedirá confirmación."},
   {"up","Subir","Sube el holograma 0,5 bloques."},{"down","Bajar","Baja el holograma 0,5 bloques."},{"n","Norte","Mueve el holograma 0,5 bloques hacia el norte (−Z)."},{"s","Sur","Mueve el holograma 0,5 bloques hacia el sur (+Z)."},
   {"e","Este","Mueve el holograma 0,5 bloques hacia el este (+X)."},{"w","Oeste","Mueve el holograma 0,5 bloques hacia el oeste (−X)."}};
  for(int i=0;i<grid.length;i++){String op=grid[i][0];button(left+12+(i%4)*(col+8),top+232+(i/4)*26,col,ui(grid[i][1]),ui(grid[i][2]),()->act(op)).active=on;}
  button(left+W-132,top+H-28,120,ui("Volver"),null,()->PacketDistributor.sendToServer(new MobsNetwork.Request("tools","")));
 }
 private void act(String op){
  if(op.equals("remove"))minecraft.setScreen(new ManagerConfirmScreen(ok->{if(ok)send("remove");else minecraft.setScreen(this);},Component.literal(ui("Quitar holograma")),Component.literal(ui("Se borra el holograma elegido. Las estadísticas no cambian."))));
  else if(op.equals("cat")){var choices=new JsonArray();for(var c:Category.values()){var o=new JsonObject();o.addProperty("id",c.id);o.addProperty("name",TopScreen.shortName(c));choices.add(o);}minecraft.setScreen(new ChoiceScreen(this,ui("Cambiar categoría"),choices,false,v->{minecraft.setScreen(this);send("cat:"+v);}));}
  else send(op);
 }
 @Override protected void renderCanvas(GuiGraphics g,int mx,int my,float dt){
  panel(g,left,top,W,H);var rows=data.getAsJsonArray("rows");
  g.drawString(font,font.plainSubstrByWidth(ui("Elige un holograma y usa los botones. Cada cambio se guarda y se ve al momento."),W-24),left+12,top+32,0xFFF7E2AC);
  if(rows.isEmpty())g.drawCenteredString(font,font.plainSubstrByWidth(ui("Todavía no hay hologramas. Mira un bloque y usa /zianmobs stats holograma poner <categoría>."),W-24),left+W/2,top+110,0xFFBBBBBB);
  g.drawString(font,ui("Página %s de %s · %s de %s hologramas",page+1,Math.max(1,(rows.size()+PER-1)/PER),rows.size(),data.get("max").getAsInt()),left+88,top+208,0xFFAAAAAA);
  renderWidgets(g,mx,my,dt);
 }
}
