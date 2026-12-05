import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;

public class ClassResolver {
    private static final Set<Class<?>> EXCLUDED = Set.of(ClassResolver.class, UMLFormatter.class);

    public static List<Class<?>> fromClasspath() throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        Enumeration<URL> roots = ClassResolver.class.getClassLoader().getResources("");

        while (roots.hasMoreElements()) {
            URL url = roots.nextElement();
            if ("file".equals(url.getProtocol())) {
                collect(Path.of(url.toURI()).toFile(), "", classes);
            }
        }
        return classes;
    }

    private static void collect(File dir, String pkg, List<Class<?>> out) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                collect(file, pkg.isEmpty() ? file.getName() : pkg + "." + file.getName(), out);
            } else if (isTopLevelClassFile(file)) {
                String name = file.getName().substring(0, file.getName().length() - 6);
                Class<?> clazz = Class.forName(pkg.isEmpty() ? name : pkg + "." + name);
                if (!EXCLUDED.contains(clazz)) out.add(clazz);
            }
        }
    }

    private static boolean isTopLevelClassFile(File file) {
        String name = file.getName();
        return name.endsWith(".class") && !name.contains("$");
    }
}
