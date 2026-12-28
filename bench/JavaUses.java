import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.stream.*;

/** Prints one Kotlin function per line for public Java classes of the JDK and of jars. Arguments: how many, jars. */
class JavaUses {
    static final Set<String> KEYWORDS = Set.of("as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in",
        "interface", "is", "null", "object", "package", "return", "super", "this", "throw", "true", "try", "typealias", "typeof",
        "val", "var", "when", "while");

    public static void main(String[] args) throws Exception {
        var names = new TreeSet<String>();
        var urls = new ArrayList<URL>();
        for (int i = 1; i < args.length; i++) {
            urls.add(Path.of(args[i]).toUri().toURL());
            try (var jar = new JarFile(args[i])) {
                jar.stream().map(JarEntry::getName).filter(n -> n.endsWith(".class") && !n.startsWith("META-INF"))
                   .forEach(n -> names.add(n.substring(0, n.length() - 6).replace('/', '.')));
            }
        }
        var system = FileSystems.getFileSystem(URI.create("jrt:/"));
        for (var module : List.of("java.base", "java.desktop", "java.sql", "java.xml", "java.net.http", "java.logging"))
            try (var files = Files.walk(system.getPath("modules", module))) {
                files.map(p -> p.toString().substring(("/modules/" + module + "/").length() > p.toString().length() ? p.toString().length() : ("/modules/" + module + "/").length()))
                     .filter(n -> (n.startsWith("java/") || n.startsWith("javax/")) && n.endsWith(".class"))
                     .forEach(n -> names.add(n.substring(0, n.length() - 6).replace('/', '.')));
            }
        var loader = new URLClassLoader(urls.toArray(URL[]::new));
        var found = new ArrayList<String>();
        for (var name : names) {
            try {
                var c = Class.forName(name, false, loader);
                if (!Modifier.isPublic(c.getModifiers()) || c.isAnonymousClass() || c.isLocalClass() || c.isAnnotation()) continue;
                if (Stream.of(c.getAnnotations()).anyMatch(a -> a.annotationType().getName().equals("kotlin.Metadata"))) continue;
                boolean open = true;
                for (var o = c; o != null; o = o.getEnclosingClass())
                    open &= Modifier.isPublic(o.getModifiers()) && (o.getEnclosingClass() == null || Modifier.isStatic(o.getModifiers()));
                var type = c.getCanonicalName();
                if (!open || type == null || Stream.of(type.split("\\.")).anyMatch(KEYWORDS::contains) || type.contains("$")) continue;
                int parameters = c.getTypeParameters().length;
                if (parameters > 0) type += "<" + String.join(", ", Collections.nCopies(parameters, "*")) + ">";
                var calls = Stream.of(c.getMethods())
                    .filter(m -> m.getParameterCount() == 0 && !m.isBridge() && !m.isSynthetic() && !Modifier.isStatic(m.getModifiers())
                        && m.getDeclaringClass() != Object.class && !KEYWORDS.contains(m.getName()) && !m.getName().contains("$"))
                    .map(Method::getName).distinct().sorted().limit(4).map(m -> "x." + m + "()").collect(Collectors.toList());
                if (calls.isEmpty()) continue;
                found.add("(x: " + type + ") { " + String.join("; ", calls) + " }");
            } catch (Throwable e) { }
        }
        int most = Math.min(Integer.parseInt(args[0]), found.size());
        System.err.println(names.size() + " classes, " + found.size() + " usable, " + most + " taken");
        for (int i = 0; i < most; i++) System.out.println("fun use" + i + found.get((int) ((long) i * found.size() / most)));
    }
}
