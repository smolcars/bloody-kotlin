import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Persistent JVM worker for tools/compare_cases.py.
 *
 * Modes:
 *   compile <kotlin-compiler.jar>
 *     Reads tab-separated commands:
 *       K<TAB><base64-arg>...   compile Kotlin via K2JVMCompiler.exec
 *       J<TAB><base64-arg>...   compile Java via ToolProvider.getSystemJavaCompiler()
 *     Replies: <exitCode><TAB><base64-output>
 *
 *   run
 *     Reads tab-separated commands:
 *       R<TAB><base64-classpath><TAB><base64-main-class>
 *     Replies: <exitCode><TAB><base64-output>
 */
public class CaseWorker {
    private static final Base64.Decoder DEC = Base64.getDecoder();
    private static final Base64.Encoder ENC = Base64.getEncoder();

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("usage: CaseWorker compile <kotlin-compiler.jar> | run");
            System.exit(2);
        }
        PrintStream proto = new PrintStream(
                new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        if ("compile".equals(args[0])) {
            runCompiler(args[1], in, proto);
        } else if ("run".equals(args[0])) {
            runExecutor(in, proto);
        } else {
            System.err.println("unknown mode: " + args[0]);
            System.exit(2);
        }
    }

    private static void runCompiler(String compilerJar, BufferedReader in, PrintStream proto) throws Exception {
        URL[] urls = new URL[] { Path.of(compilerJar).toUri().toURL() };
        URLClassLoader compilerLoader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader());
        Class<?> compilerClass = compilerLoader.loadClass("org.jetbrains.kotlin.cli.jvm.K2JVMCompiler");
        Method execMethod = compilerClass.getMethod("exec", PrintStream.class, String[].class);
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();

        String line;
        while ((line = in.readLine()) != null) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\t", -1);
            String kind = parts[0];
            String[] cmdArgs = new String[parts.length - 1];
            for (int i = 1; i < parts.length; i++) {
                cmdArgs[i - 1] = decode(parts[i]);
            }
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream capture = new PrintStream(buf, true, StandardCharsets.UTF_8);
            PrintStream prevOut = System.out;
            PrintStream prevErr = System.err;
            ClassLoader prevCl = Thread.currentThread().getContextClassLoader();
            int code;
            try {
                System.setOut(capture);
                System.setErr(capture);
                if ("K".equals(kind)) {
                    Thread.currentThread().setContextClassLoader(compilerLoader);
                    Object instance = compilerClass.getConstructor().newInstance();
                    Object exit = execMethod.invoke(instance, capture, (Object) cmdArgs);
                    Method getCode = exit.getClass().getMethod("getCode");
                    code = ((Integer) getCode.invoke(exit)).intValue();
                } else if ("J".equals(kind)) {
                    if (javac == null) {
                        capture.println("System JavaCompiler unavailable");
                        code = 1;
                    } else {
                        code = javac.run(null, capture, capture, cmdArgs);
                    }
                } else {
                    capture.println("Unknown command: " + kind);
                    code = 2;
                }
            } catch (Throwable t) {
                Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null)
                        ? t.getCause() : t;
                cause.printStackTrace(capture);
                code = 1;
            } finally {
                capture.flush();
                System.setOut(prevOut);
                System.setErr(prevErr);
                Thread.currentThread().setContextClassLoader(prevCl);
            }
            proto.println(code + "\t" + ENC.encodeToString(buf.toByteArray()));
        }
    }

    private static void runExecutor(BufferedReader in, PrintStream proto) throws Exception {
        ClassLoader platform = ClassLoader.getPlatformClassLoader();

        String line;
        while ((line = in.readLine()) != null) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\t", -1);
            if (parts.length != 3 || !"R".equals(parts[0])) {
                proto.println("2\t" + encode("Bad request"));
                continue;
            }
            String fullCp = decode(parts[1]);
            String mainClass = decode(parts[2]);

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream capture = new PrintStream(buf, true, StandardCharsets.UTF_8);
            PrintStream prevOut = System.out;
            PrintStream prevErr = System.err;
            ClassLoader prevCl = Thread.currentThread().getContextClassLoader();
            int code = 0;
            URLClassLoader caseLoader = null;
            try {
                System.setOut(capture);
                System.setErr(capture);
                caseLoader = new URLClassLoader(toUrls(fullCp), platform);
                Thread.currentThread().setContextClassLoader(caseLoader);
                Class<?> cls = Class.forName(mainClass, true, caseLoader);
                Method main = cls.getDeclaredMethod("main", String[].class);
                main.setAccessible(true);
                main.invoke(null, (Object) new String[0]);
            } catch (Throwable t) {
                Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null)
                        ? t.getCause() : t;
                cause.printStackTrace(capture);
                code = 1;
            } finally {
                capture.flush();
                System.setOut(prevOut);
                System.setErr(prevErr);
                Thread.currentThread().setContextClassLoader(prevCl);
                if (caseLoader != null) {
                    try {
                        caseLoader.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
            proto.println(code + "\t" + ENC.encodeToString(buf.toByteArray()));
        }
    }

    private static URL[] toUrls(String cp) throws Exception {
        if (cp.isEmpty()) return new URL[0];
        String[] entries = cp.split(File.pathSeparator);
        URL[] urls = new URL[entries.length];
        for (int i = 0; i < entries.length; i++) {
            urls[i] = Path.of(entries[i]).toUri().toURL();
        }
        return urls;
    }

    private static String decode(String b64) {
        return new String(DEC.decode(b64), StandardCharsets.UTF_8);
    }

    private static String encode(String s) {
        return ENC.encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
}
