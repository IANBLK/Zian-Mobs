package com.ianblk.zianmobs.stats;

/** Formato de valores del ranking; sin Minecraft para poder probarlo. */
public final class StatsFormat {
 private StatsFormat(){}
 /** Entero con separador de miles ("." en español, "," en inglés). */
 public static String number(long value,char separator){
  String digits=Long.toString(Math.abs(value));var out=new StringBuilder();
  for(int i=0;i<digits.length();i++){if(i>0&&(digits.length()-i)%3==0)out.append(separator);out.append(digits.charAt(i));}
  return (value<0?"-":"")+out;
 }
 /** "2 h 5 min", "5 min" o "40 s"; las unidades no se traducen. */
 public static String time(long seconds,char separator){
  long s=Math.max(0,seconds),h=s/3600,m=s%3600/60;
  if(h>0)return number(h,separator)+" h "+m+" min";
  return m>0?m+" min":s+" s";
 }
 public static String value(Category category,long value,char separator){return category==Category.TIME?time(value,separator):number(value,separator);}
}
