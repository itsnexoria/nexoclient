import net.nexoria.client.core.Schematic;
import java.nio.file.*;
public class SchematicRejectTest {
	public static void main(String[] args) throws Exception {
		int failed = 0;
		for (String f : args) {
			String name = Paths.get(f).getFileName().toString();
			try {
				Schematic.load(Paths.get(f));
				System.out.println("FAIL " + name + " was accepted");
				failed++;
			} catch (java.io.IOException e) {
				System.out.println("PASS rejects " + name + ": " + e.getMessage());
			} catch (Throwable e) {
				System.out.println("FAIL " + name + " crashed with " + e);
				failed++;
			}
		}
		if (failed != 0) System.exit(1);
	}
}
