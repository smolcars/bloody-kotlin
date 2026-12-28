import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Persistent JVM worker for tools/compare_cases.py. tools/apps/run.py uses its verify mode.
 *
 * Modes:
 *   compile <kotlin-compiler.jar>
 *     Reads tab-separated commands:
 *       K<TAB><base64-arg>...   compile Kotlin via K2JVMCompiler.exec
 *       J<TAB><base64-arg>...   compile Java via ToolProvider.getSystemJavaCompiler()
 *     Replies: <exitCode><TAB><base64-output>  (exitCode < 0 signals subprocess fallback)
 *
 *   run
 *     Reads tab-separated commands:
 *       R<TAB><base64-classpath><TAB><base64-main-class>
 *     Verifies every class in the class path's folders, then runs the program.
 *     Replies: <exitCode><TAB><base64-output>  (exitCode < 0 signals subprocess fallback)
 *
 *   verify <file>
 *     Each line of the file is a class path. Verifies every class in its first entry, a folder.
 *     Prints the classes that the JVM refuses and exits with 1 if there are any.
 */
public class CaseWorker {
    private static final Base64.Decoder DEC = Base64.getDecoder();
    private static final Base64.Encoder ENC = Base64.getEncoder();
    private static final PrintStream SINK = new PrintStream(OutputStream.nullOutputStream());

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || (!"run".equals(args[0]) && args.length < 2)) {
            System.err.println("usage: CaseWorker compile <kotlin-compiler.jar> | run | verify <file>");
            System.exit(2);
        }
        if ("verify".equals(args[0])) {
            System.exit(verifyAll(Files.readAllLines(Path.of(args[1]))) ? 0 : 1);
        }
        PrintStream proto = new PrintStream(
                new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(FileDescriptor.in), StandardCharsets.UTF_8));
        // Detach standard streams from the protocol pipes before running any compiler or case code.
        System.setIn(InputStream.nullInputStream());
        System.setOut(SINK);
        System.setErr(SINK);
        if ("compile".equals(args[0])) {
            runCompiler(args[1], in, proto);
        } else if ("run".equals(args[0])) {
            runExecutor(in, proto);
        } else {
            System.exit(2);
        }
        System.exit(0);
    }

    private static boolean verifyAll(List<String> classPaths) throws Exception {
        int classes = 0, refused = 0;
        for (String cp : classPaths) {
            try (URLClassLoader loader = new URLClassLoader(toUrls(cp), ClassLoader.getPlatformClassLoader())) {
                List<String> names = classNames(Path.of(cp.split(File.pathSeparator)[0]));
                classes += names.size();
                refused += verify(names, loader, System.out);
            }
        }
        System.out.println(classes + " classes verified, " + refused + " of them refused");
        return refused == 0;
    }

    /**
     * Make the JVM verify classes, also those that no code uses, and print why it refuses any. Asking for
     * a class's methods links it, which verifies it without running its initializer.
     */
    private static int verify(List<String> names, ClassLoader loader, PrintStream out) {
        int refused = 0;
        for (String name : names) {
            try {
                Class.forName(name, false, loader).getDeclaredMethods();
            } catch (LinkageError | ClassNotFoundException e) {
                refused++;
                out.println(name + ": " + e);
            }
        }
        return refused;
    }

    private static List<String> classNames(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.map(file -> folder.relativize(file).toString()).filter(name -> name.endsWith(".class"))
                    .map(name -> name.substring(0, name.length() - 6).replace(File.separatorChar, '.')).sorted().toList();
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
            ClassLoader prevCl = Thread.currentThread().getContextClassLoader();
            int code;
            boolean infraFailure = false;
            try {
                System.setIn(InputStream.nullInputStream());
                System.setOut(capture);
                System.setErr(capture);
                if ("K".equals(kind)) {
                    Thread.currentThread().setContextClassLoader(compilerLoader);
                    Object instance = compilerClass.getConstructor().newInstance();
                    Object exit = execMethod.invoke(instance, capture, (Object) cmdArgs);
                    Method getCode = exit.getClass().getMethod("getCode");
                    code = ((Integer) getCode.invoke(exit)).intValue();
                    if (code != 0 && code != 1) {
                        infraFailure = true;
                        code = -1;
                    }
                } else if ("J".equals(kind)) {
                    if (javac == null) {
                        capture.println("System JavaCompiler unavailable");
                        infraFailure = true;
                        code = -1;
                    } else {
                        code = javac.run(InputStream.nullInputStream(), capture, capture, cmdArgs);
                        if (code != 0 && code != 1) {
                            infraFailure = true;
                            code = -1;
                        }
                    }
                } else {
                    capture.println("Unknown command: " + kind);
                    infraFailure = true;
                    code = -1;
                }
            } catch (Throwable t) {
                Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null)
                        ? t.getCause() : t;
                cause.printStackTrace(capture);
                infraFailure = true;
                code = -1;
            } finally {
                capture.flush();
                System.setIn(InputStream.nullInputStream());
                System.setOut(SINK);
                System.setErr(SINK);
                Thread.currentThread().setContextClassLoader(prevCl);
            }
            proto.println(code + "\t" + ENC.encodeToString(buf.toByteArray()));
            if (infraFailure) {
                break;
            }
        }
    }

    private static void runExecutor(BufferedReader in, PrintStream proto) throws Exception {
        ClassLoader platform = ClassLoader.getPlatformClassLoader();

        String line;
        while ((line = in.readLine()) != null) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\t", -1);
            if (parts.length != 3 || !"R".equals(parts[0])) {
                proto.println("-1\t" + encode("Bad request"));
                break;
            }
            String fullCp = decode(parts[1]);
            String mainClass = decode(parts[2]);

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream capture = new PrintStream(buf, true, StandardCharsets.UTF_8);
            Thread current = Thread.currentThread();
            ClassLoader prevCl = current.getContextClassLoader();
            String savedName = current.getName();
            int savedPriority = current.getPriority();
            Thread.UncaughtExceptionHandler savedHandler = current.getUncaughtExceptionHandler();
            Thread.UncaughtExceptionHandler savedDefaultHandler = Thread.getDefaultUncaughtExceptionHandler();
            Properties savedProps = (Properties) System.getProperties().clone();
            Locale savedLocale = Locale.getDefault();
            Locale savedDisplay = Locale.getDefault(Locale.Category.DISPLAY);
            Locale savedFormat = Locale.getDefault(Locale.Category.FORMAT);
            TimeZone savedTz = TimeZone.getDefault();
            Set<Thread> beforeThreads = liveThreads();
            int code = 0;
            boolean tainted = false;
            URLClassLoader caseLoader = null;
            try {
                System.setIn(InputStream.nullInputStream());
                System.setOut(capture);
                System.setErr(capture);
                caseLoader = new URLClassLoader(toUrls(fullCp), platform);
                current.setContextClassLoader(caseLoader);
                for (String entry : fullCp.split(File.pathSeparator)) {
                    Path folder = Path.of(entry);
                    if (Files.isDirectory(folder) && verify(classNames(folder), caseLoader, capture) > 0) {
                        code = 1;
                    }
                }
                if (code == 0) {
                    Class<?> cls = Class.forName(mainClass, false, caseLoader);
                    Method main = cls.getMethod("main", String[].class);
                    int mods = main.getModifiers();
                    if (!Modifier.isPublic(mods) || !Modifier.isStatic(mods) || main.getReturnType() != void.class) {
                        throw new NoSuchMethodException("main(String[]) must be public static void");
                    }
                    main.setAccessible(true);
                    main.invoke(null, (Object) new String[0]);
                }
            } catch (Throwable t) {
                Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null)
                        ? t.getCause() : t;
                cause.printStackTrace(capture);
                code = 1;
            } finally {
                // Check for lingering threads before redirecting output or closing caseLoader so
                // short-lived threads cannot print to SINK and exit before detection.
                if (hasNewLiveThread(beforeThreads)) {
                    tainted = true;
                }
                capture.flush();
                System.setIn(InputStream.nullInputStream());
                System.setOut(SINK);
                System.setErr(SINK);
                current.setContextClassLoader(prevCl);
                current.setName(savedName);
                current.setPriority(savedPriority);
                current.setUncaughtExceptionHandler(savedHandler);
                Thread.setDefaultUncaughtExceptionHandler(savedDefaultHandler);
                Thread.interrupted();
                System.setProperties(savedProps);
                Locale.setDefault(savedLocale);
                Locale.setDefault(Locale.Category.DISPLAY, savedDisplay);
                Locale.setDefault(Locale.Category.FORMAT, savedFormat);
                TimeZone.setDefault(savedTz);
                if (caseLoader != null) {
                    try {
                        caseLoader.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (!tainted && hasNewLiveThread(beforeThreads)) {
                    tainted = true;
                }
            }
            if (tainted) {
                // Signal subprocess fallback so background/non-daemon threads follow exact java launcher semantics.
                proto.println("-1\t" + encode("tainted"));
                break;
            }
            proto.println(code + "\t" + ENC.encodeToString(buf.toByteArray()));
        }
    }

    private static boolean hasNewLiveThread(Set<Thread> beforeThreads) {
        for (Thread t : liveThreads()) {
            if (!beforeThreads.contains(t)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Thread> liveThreads() {
        ThreadGroup root = Thread.currentThread().getThreadGroup();
        while (root.getParent() != null) {
            root = root.getParent();
        }
        int cap = Math.max(16, root.activeCount() * 2);
        Thread[] arr = new Thread[cap];
        int count = root.enumerate(arr, true);
        while (count == arr.length) {
            arr = new Thread[arr.length * 2];
            count = root.enumerate(arr, true);
        }
        Set<Thread> set = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < count; i++) {
            if (arr[i] != null && arr[i].isAlive()) {
                set.add(arr[i]);
            }
        }
        return set;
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
