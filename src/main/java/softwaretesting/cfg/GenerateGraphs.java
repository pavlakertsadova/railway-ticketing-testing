package softwaretesting.cfg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Writes the Lab 3 control flow graphs to visualizations/lab03-cfg-*.svg. */
public final class GenerateGraphs {

    private GenerateGraphs() {}

    public static void main(String[] args) throws IOException {
        Path directory = Path.of(args.length > 0 ? args[0] : "visualizations");
        for (var entry : RailwayGraphs.all().entrySet()) {
            Path file = directory.resolve("lab03-cfg-" + entry.getKey() + ".svg");
            Files.writeString(file, CfgSvgRenderer.render(entry.getValue()));
            System.out.println("Wrote " + file);
        }
    }
}
