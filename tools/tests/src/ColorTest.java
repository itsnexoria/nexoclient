import net.nexoria.client.setting.ColorSetting;
public class ColorTest { public static void main(String[] a){ int bad=0; java.util.Random r=new java.util.Random(3);
 int[] fixed={0x000000,0xFFFFFF,0xFF0000,0x00FF00,0x0000FF,0x8B6BFF,0x808080,0x44FF66,0xFFB030};
 for(int i=0;i<2000;i++){ int c=i<fixed.length?fixed[i]:r.nextInt(0x1000000); ColorSetting s=new ColorSetting("x",c); int back=s.rgb();
  int dr=Math.abs(((c>>16)&255)-((back>>16)&255)),dg=Math.abs(((c>>8)&255)-((back>>8)&255)),db=Math.abs((c&255)-(back&255));
  if(Math.max(dr,Math.max(dg,db))>1){bad++; if(bad<5) System.out.printf("%06X -> %06X%n",c,back);} }
 ColorSetting s=new ColorSetting("y",0x336699); s.setComponent(2,0.5f); s.reset(); System.out.printf("reset -> %06X%n", s.rgb()); System.out.println("bad="+bad); if (bad != 0) System.exit(1); } }
