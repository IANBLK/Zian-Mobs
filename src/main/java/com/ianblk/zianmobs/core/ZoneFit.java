package com.ianblk.zianmobs.core;

import java.util.List;

/** Cabe / no cabe una criatura en una zona: la misma cuenta que SafeZoneSpawn.requireRoom. Sin Minecraft para poder probarla. */
public final class ZoneFit {
 private ZoneFit(){}
 /** Tamaño de una zona centrada: bloques en X y en Z y alto útil (el de requireRoom). */
 public record Size(int x,int z,int height){}
 /** Una zona con el hueco que deja: alto y ancho útiles. */
 public record Room(String name,double height,double width){}
 /** La primera zona donde no cabe; {@code tall} dice si falla por alto o por ancho. */
 public record Misfit(String name,boolean tall,double mob,double room){}
 public static double height(double firstY,double secondY){return Math.abs(firstY-secondY)+2;}
 public static double width(double firstX,double firstZ,double secondX,double secondZ){return Math.min(Math.abs(firstX-secondX),Math.abs(firstZ-secondZ))+1;}
 public static boolean fits(double mobHeight,double mobWidth,double roomHeight,double roomWidth){return mobHeight<=roomHeight&&mobWidth<=roomWidth;}
 /** Mismo resultado que CenteredZone.bounds seguido de height/width. */
 public static Size ofRadii(int radiusX,int radiusZ,int above,int below){return new Size(2*radiusX+1,2*radiusZ+1,above+below+1);}
 public static Misfit first(List<Room> rooms,double mobHeight,double mobWidth){
  for(var r:rooms)if(!fits(mobHeight,mobWidth,r.height(),r.width()))return mobHeight>r.height()?new Misfit(r.name(),true,mobHeight,r.height()):new Misfit(r.name(),false,mobWidth,r.width());
  return null;
 }
}
