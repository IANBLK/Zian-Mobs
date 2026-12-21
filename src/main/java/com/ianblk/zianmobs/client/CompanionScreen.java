package com.ianblk.zianmobs.client;
import static com.ianblk.zianmobs.client.Ui.ui;

import com.google.gson.*;

import com.ianblk.zianmobs.MobsNetwork;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraft.network.chat.Component;

import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

/** Live countdowns use a monotonic local clock; access and actions remain server-authoritative. */

public final class CompanionScreen extends ManagerThemedScreen {

 private JsonObject data;private long received;private int ticks;private String selected;private int left,top;private boolean pending;private long submittedAt;private int page,shownCount;private boolean searching,onlyOwned=true;private String query="";

 public CompanionScreen(JsonObject data){super(Component.translatableWithFallback("ui.zianmobs.66446380b68e", "Compañeros · Refugio"));this.data=data;selected=data.get("id").getAsString();received=System.nanoTime();}

 public void accept(JsonObject next){data=next;selected=next.get("id").getAsString();received=System.nanoTime();pending=false;rebuildWidgets();}

 private JsonObject pet(){for(var v:data.getAsJsonArray("pets"))if(v.getAsJsonObject().get("id").getAsString().equals(selected))return v.getAsJsonObject();return data.getAsJsonArray("pets").get(0).getAsJsonObject();}

 private void request(String section,String id){PacketDistributor.sendToServer(new MobsNetwork.Request(section,id));}

 private void send(String action){if(pending)return;pending=true;submittedAt=System.nanoTime();PacketDistributor.sendToServer(new MobsNetwork.PetAction(UUID.fromString(data.get("token").getAsString()),action,"{}"));rebuildWidgets();}

 private net.minecraft.client.gui.components.Button button(int x,int y,int w,String name,Runnable action){return addRenderableWidget(themed(x,y,w,24,Component.literal(name),b->action.run()));}

 @Override protected void init(){fitViewport(620,410);left=(width-580)/2;top=(height-386)/2;var search=new net.minecraft.client.gui.components.EditBox(font,left+12,top+38,112,20,Component.translatableWithFallback("ui.zianmobs.461f78d9d5f6", "Buscar compañero"));search.setHint(Component.translatableWithFallback("ui.zianmobs.cbb0288a5889", "Buscar compañero..."));search.setValue(query);search.setResponder(value->{query=value;page=0;searching=true;rebuildWidgets();});addRenderableWidget(search);button(left+130,top+38,72,onlyOwned?ui("Ver todos"):ui("Ver míos"),()->{onlyOwned=!onlyOwned;page=0;if(onlyOwned&&!pet().get("allowed").getAsBoolean()){for(var entry:data.getAsJsonArray("pets")){var row=entry.getAsJsonObject();if(row.get("allowed").getAsBoolean()){pending=true;request("companions",row.get("id").getAsString());break;}}}rebuildWidgets();}).setHeight(20);if(searching)setInitialFocus(search);var filtered=new ArrayList<JsonObject>();for(var value:data.getAsJsonArray("pets")){var row=value.getAsJsonObject();if((!onlyOwned||row.get("allowed").getAsBoolean())&&(row.get("name").getAsString()+" "+(row.has("typeName")?row.get("typeName").getAsString():"")).toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT)))filtered.add(row);}shownCount=filtered.size();page=Math.min(page,Math.max(0,(filtered.size()-1)/6));for(int i=page*6;i<Math.min(filtered.size(),page*6+6);i++){var row=filtered.get(i);String id=row.get("id").getAsString();button(left+12,top+65+(i%6)*29,190,font.plainSubstrByWidth((row.get("allowed").getAsBoolean()?"✦ ":"◇ ")+petName(row),178),()->request("companions",id)).active=!pending&&!id.equals(selected);}button(left+12,top+243,88,ui("Anterior"),()->{page--;rebuildWidgets();}).active=page>0;button(left+114,top+243,88,ui("Siguiente"),()->{page++;rebuildWidgets();}).active=(page+1)*6<filtered.size();

  var p=pet();boolean active=p.get("active").getAsBoolean(),allowed=p.get("allowed").getAsBoolean();boolean dead=p.get("remaining").getAsLong()>0;button(left+224,top+249,158,ui("Invocar"),()->send("summon")).active=!pending&&allowed&&!active&&!dead;button(left+396,top+249,168,ui("Guardar y curar"),()->send("store")).active=!pending&&active&&!dead;button(left+224,top+281,158,ui("Traer a mi lado"),()->send("bring")).active=!pending&&active&&allowed&&!dead;

  button(left+396,top+281,168,ui("Cambiar nombre"),()->request("companion_name",selected)).active=!pending&&allowed;
  var improve=button(left+224,top+313,340,ui("Mejorar vínculo"),()->request("companion_upgrades",selected));improve.active=!pending&&allowed&&!active&&!dead;
  improve.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(!allowed?ui("Necesitas desbloquear este compañero"):active?ui("Guarda al compañero antes de mejorarlo"):dead?ui("Espera a que termine su descanso"):ui("Elige un material y revisa la mejora antes de consumirlo"))));
  if(data.get("admin").getAsBoolean()){button(left+12,top+275,190,ui("Ajustes del compañero"),()->request("companion_settings",selected));button(left+12,top+309,190,ui("Permisos y accesos"),()->request("companion_access",""));}

  button(left+154,top+350,130,ui("Recompensas"),()->request("my_rewards",""));
  button(left+12,top+350,130,ui("Actualizar"),()->request("companions",selected));button(left+434,top+350,130,ui("Cerrar"),this::onClose);

 }

 @Override public void tick(){if(++ticks%40==0&&minecraft.getConnection()!=null&&(!pending||System.nanoTime()-submittedAt>5_000_000_000L))request("companions",selected);}

 /* Sin apodo se muestra la clave de lang de la criatura; con apodo, el texto del jugador. */
 private static String petName(JsonObject row){String name=row.get("name").getAsString();return row.has("custom")&&!row.get("custom").getAsBoolean()?net.minecraft.locale.Language.getInstance().getOrDefault("entity.zianmobs.companion_"+row.get("id").getAsString(),name):name;}
 /* Las líneas que no caben encima de los botones (top+249) se omiten, para no pisarlos con escalas grandes o textos largos. */
 private int lines(GuiGraphics g,Component text,int x,int y,int color){for(var line:font.split(text,338)){if(y+9>top+245)break;g.drawString(font,line,x,y,color);y+=12;}return y;}
 private long remaining(String key){return Math.max(0,pet().get(key).getAsLong()-(System.nanoTime()-received)/1000000);}

 private static String duration(long millis){long seconds=(millis+999)/1000;return String.format(java.util.Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);}

 @Override protected void renderCanvas(GuiGraphics g,int mx,int my,float partial){panel(g,left,top,580,386);int owned=0;for(var entry:data.getAsJsonArray("pets"))if(entry.getAsJsonObject().get("allowed").getAsBoolean())owned++;g.drawString(font,ui("✦ Desbloqueados: %s / %s",owned,data.getAsJsonArray("pets").size()),left+12,top+12,0xFFF2C14E);if(shownCount==0)for(var line:font.split(Component.literal(query.isBlank()?ui("Sin compañeros desbloqueados."):ui("No hay coincidencias.")),184))g.drawString(font,line,left+12,top+80,0xFFBBBBBB);var p=pet();int x=left+224,y=top+62;g.drawString(font,font.plainSubstrByWidth(petName(p),338),x,y,0xFFF2C14E);y+=22;boolean dead=remaining("remaining")>0;String status=!p.get("allowed").getAsBoolean()?ui("Bloqueado · un administrador debe desbloquearlo"):dead?ui("Descansando · revive en %s",duration(remaining("remaining"))):p.get("active").getAsBoolean()?ui("Invocado · vuela a tu lado"):ui("En el refugio · listo para invocar");y=lines(g,Component.literal(status),x,y,dead?0xFFFFCC77:0xFF95D7BC);y+=10;g.drawString(font,ui("Vida: %.1f / %.1f · Armadura: %s",p.get("health").getAsDouble(),p.get("maxHealth").getAsDouble(),String.format(java.util.Locale.ROOT,"%.1f",p.get("armor").getAsDouble())),x,y,0xFFDDDDDD);y+=21;y=lines(g,Component.literal(p.has("supportDuration")?ui("1 o 2 apoyos al azar · %s s · espera %s s",p.get("supportDuration").getAsInt(),p.get("supportCooldown").getAsInt()):ui(p.get("support").getAsString())),x,y,0xFFDDD6C4);y+=8;g.drawString(font,ui("Apoyo: %s",remaining("supportWait")>0?duration(remaining("supportWait")):ui("disponible")),x,y,0xFF99D6E8);y+=18;g.drawString(font,p.get("ranged").getAsBoolean()?ui("Ataque a distancia: %s de daño",String.format(java.util.Locale.ROOT,"%.1f",p.get("attackDamage").getAsDouble())):ui("Ataque a distancia desactivado"),x,y,0xFF99D6E8);y+=18;y=lines(g,Component.translatableWithFallback("ui.zianmobs.4d5e0b4fc892", "Guardar manualmente cura. El guardado automático no cura ni evita el descanso tras morir."),x,y,0xFFAAAAAA);if(!p.get("allowed").getAsBoolean()){y+=8;y=lines(g,Component.literal(ui(p.get("permission").getAsString())),x,y,0xFFC7AA75);}

  String notice=pending?ui("Esperando al servidor… se consultará el estado sin repetir la acción."):ui(data.get("notice").getAsString());if(!notice.isBlank())g.drawString(font,font.plainSubstrByWidth(notice,552),left+12,top+340,0xFFFFC777);renderWidgets(g,mx,my,partial);}


 @Override public void onClose(){if(!GuiReturn.returnToMenu())super.onClose();}
}
