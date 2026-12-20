package net.minecraft.util;
public class Mth { public static float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
 public static int hsvToRgb(float h,float s,float v){ return java.awt.Color.HSBtoRGB(h,s,v) & 0xFFFFFF; } }
