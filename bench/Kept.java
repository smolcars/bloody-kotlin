import java.io.*;
import java.nio.charset.StandardCharsets;

/** JetBrains' compiler, kept running: reads and answers the lines that `kc -serve` does. The arguments need no escapes. */
class Kept {
    public static void main(String[] none) throws Exception {
        var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String line; (line = in.readLine()) != null; ) {
            String[] args = line.substring(2, line.length() - 2).split("\", \"");
            var said = new ByteArrayOutputStream();
            var code = new org.jetbrains.kotlin.cli.jvm.K2JVMCompiler().exec(new PrintStream(said), args);
            if (code.getCode() != 0) System.err.println(said);
            System.out.println("{\"code\": " + code.getCode() + ", \"out\": \"\"}");
        }
    }
}
