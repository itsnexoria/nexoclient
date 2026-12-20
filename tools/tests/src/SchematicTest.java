import net.nexoria.client.core.Schematic;
import java.nio.file.*;
public class SchematicTest { public static void main(String[] a) throws Exception {
  for (String f : a) { Schematic s = Schematic.load(Paths.get(f)); System.out.println(f+" size="+s.sizeX+"x"+s.sizeY+"x"+s.sizeZ+" blocks="+s.blocks.size());
    for (Schematic.Entry e : s.blocks) System.out.println("  "+e.x()+","+e.y()+","+e.z()+" "+e.block()); } } }
