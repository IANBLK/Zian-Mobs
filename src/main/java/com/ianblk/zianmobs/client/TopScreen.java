package com.ianblk.zianmobs.client;
import static com.ianblk.zianmobs.client.Ui.ui;
import com.google.gson.*;
import com.ianblk.zianmobs.MobsNetwork;
import com.ianblk.zianmobs.stats.Category;
import com.ianblk.zianmobs.stats.StatsFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Pestaña Top: el servidor manda la tabla ya ordenada (10 filas y la propia); aquí solo se dibuja y se pide otra categoría. */
public final class TopScreen extends ManagerThemedScreen {
 private static final int W=460,H=354,ROW=18;
 private final JsonObject data;private final Category category;private final boolean season;private int left,top;
 public TopScreen(JsonObject data){super(Component.literal(ui("Top de jugadores")));this.data=data;var found=Category.of(data.get("category").getAsString());category=found==null?Category.KILLS:found;season=data.get("scope").getAsString().equals("season");}
 private static String shortName(Category c){return switch(c){case KILLS->ui("Mobs");case BOSSES->ui("Jefes");case DAMAGE->ui("Daño");case TIME->ui("Tiempo");case DEATHS->ui("Muertes");};}
 private static String fullName(Category c){return switch(c){case KILLS->ui("Mobs matados");case BOSSES->ui("Jefes matados");case DAMAGE->ui("Daño hecho");case TIME->ui("Tiempo en dungeon");case DEATHS->ui("Muertes");};}
 private static char separator(){return net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected().startsWith("es")?'.':',';}
 private void ask(Category c,boolean s){PacketDistributor.sendToServer(new MobsNetwork.Request("top",c.id+":"+(s?"season":"total")));}
 @Override protected void init(){
  fitViewport(480,368);left=(width-W)/2;top=(height-H)/2;
  int x=left+12;
  for(var c:Category.values()){var b=addRenderableWidget(themed(x,top+49,84,20,Component.literal(shortName(c)),v->ask(c,season)));b.active=c!=category;b.setTooltip(Tooltip.create(Component.literal(fullName(c))));x+=88;}
  var s=addRenderableWidget(themed(left+12,top+73,214,20,Component.literal(ui("Temporada %s",data.get("season").getAsInt())),v->ask(category,true)));s.active=!season;s.setTooltip(Tooltip.create(Component.literal(ui("Solo cuenta lo conseguido en la temporada actual; el administrador puede reiniciarla."))));
  var t=addRenderableWidget(themed(left+234,top+73,214,20,Component.literal(ui("Total")),v->ask(category,false)));t.active=season;t.setTooltip(Tooltip.create(Component.literal(ui("Todo lo conseguido desde el principio; nunca se reinicia."))));
  if(data.has("admin")&&data.get("admin").getAsBoolean())addRenderableWidget(themed(left+12,top+H-28,120,20,Component.literal(ui("Inicio")),v->PacketDistributor.sendToServer(new MobsNetwork.Request("home",""))));
  addRenderableWidget(themed(left+W-132,top+H-28,120,20,Component.literal(ui("Cerrar")),v->onClose()));
 }
 private void row(GuiGraphics g,int y,int pos,String name,long value,boolean mine,int shade){
  g.fill(left+12,y,left+W-12,y+ROW,mine?0xFF3A3326:shade);
  int color=mine?0xFFF7E2AC:0xFFDDDDDD;String number=pos>0?Integer.toString(pos):"—",amount=StatsFormat.value(category,value,separator());
  g.drawString(font,number,left+42-font.width(number),y+5,mine?0xFFF2C14E:0xFFAAAAAA);
  g.drawString(font,font.plainSubstrByWidth(name,W-24-30-font.width(amount)-24),left+50,y+5,color);
  g.drawString(font,amount,left+W-18-font.width(amount),y+5,color);
 }
 @Override protected void renderCanvas(GuiGraphics g,int mx,int my,float dt){
  panel(g,left,top,W,H);
  g.drawString(font,font.plainSubstrByWidth(ui("Cuenta lo que ocurre contra los mobs de zona de Zian Mobs."),W-24),left+12,top+32,0xFFF7E2AC);
  g.drawString(font,ui("Pos."),left+14,top+99,0xFFF2C14E);g.drawString(font,ui("Jugador"),left+50,top+99,0xFFF2C14E);
  String title=fullName(category);g.drawString(font,title,left+W-18-font.width(title),top+99,0xFFF2C14E);
  var rows=data.getAsJsonArray("rows");int y=top+112;
  for(int i=0;i<rows.size();i++){var r=rows.get(i).getAsJsonObject();row(g,y,r.get("pos").getAsInt(),r.get("name").getAsString(),r.get("value").getAsLong(),r.get("me").getAsBoolean(),i%2==0?0xFF202020:0xFF1A1A1A);y+=ROW;}
  if(rows.isEmpty())g.drawCenteredString(font,ui("Todavía no hay datos de esta categoría."),left+W/2,top+190,0xFFBBBBBB);
  var me=data.getAsJsonObject("me");int pos=me.get("pos").getAsInt();
  if(pos==0||pos>rows.size())row(g,top+112+10*ROW+6,pos,me.get("name").getAsString(),me.get("value").getAsLong(),true,0xFF202020);
  renderWidgets(g,mx,my,dt);
 }
}
