import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

public class UMLFormatter {
    private static final String SEP = "--------------------------------";

    public static void print(Class<?> clazz) {
        System.out.println(classHeader(clazz));
        System.out.println(SEP);

        Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> !f.isSynthetic())
                .map(UMLFormatter::fieldLine)
                .forEach(System.out::println);

        System.out.println(SEP);

        if (!clazz.isInterface() && !clazz.isEnum()) {
            Arrays.stream(clazz.getDeclaredConstructors())
                    .filter(c -> !c.isSynthetic())
                    .map(UMLFormatter::ctorLine)
                    .forEach(System.out::println);
        }

        Arrays.stream(clazz.getDeclaredMethods())
                .filter(m -> !m.isSynthetic() && !m.isBridge())
                .map(UMLFormatter::methodLine)
                .forEach(System.out::println);

        System.out.println();
    }

    private static String classHeader(Class<?> clazz) {
        StringBuilder sb = new StringBuilder();
        if (clazz.isInterface()) sb.append("<<interface>> ");
        else if (clazz.isEnum()) sb.append("<<enum>> ");
        else if (Modifier.isAbstract(clazz.getModifiers())) sb.append("abstract ");

        sb.append(clazz.getSimpleName());

        if (clazz.getTypeParameters().length > 0) {
            sb.append("<").append(joinTypes(clazz.getTypeParameters())).append(">");
        }
        if (clazz.getGenericSuperclass() != null && clazz.getGenericSuperclass() != Object.class) {
            sb.append(" extends ").append(typeName(clazz.getGenericSuperclass()));
        }
        Type[] ifaces = clazz.getGenericInterfaces();
        if (ifaces.length > 0) {
            sb.append(clazz.isInterface() ? " extends " : " implements ").append(joinTypes(ifaces));
        }
        return sb.toString();
    }

    private static String fieldLine(Field f) {
        int mod = f.getModifiers();
        return visibility(mod)
                + (Modifier.isStatic(mod) ? "{static} " : "")
                + (Modifier.isFinal(mod) ? "{readOnly} " : "")
                + f.getName() + ": " + typeName(f.getGenericType());
    }

    private static String ctorLine(Constructor<?> c) {
        return visibility(c.getModifiers())
                + c.getDeclaringClass().getSimpleName()
                + "(" + joinTypes(c.getGenericParameterTypes()) + ")";
    }

    private static String methodLine(Method m) {
        int mod = m.getModifiers();
        return visibility(mod)
                + (Modifier.isStatic(mod) ? "{static} " : "")
                + (Modifier.isAbstract(mod) ? "{abstract} " : "")
                + m.getName() + "(" + joinTypes(m.getGenericParameterTypes()) + ")"
                + ": " + typeName(m.getGenericReturnType());
    }

    private static String visibility(int mod) {
        if (Modifier.isPublic(mod)) return "+ ";
        if (Modifier.isProtected(mod)) return "# ";
        if (Modifier.isPrivate(mod)) return "- ";
        return "~ ";
    }

    private static String joinTypes(Type[] types) {
        return joinTypes(types, new HashSet<>());
    }

    private static String joinTypes(Type[] types, Set<TypeVariable<?>> visiting) {
        return Arrays.stream(types)
                .map(t -> typeName(t, visiting))
                .collect(Collectors.joining(", "));
    }

    private static String typeName(Type type) {
        return typeName(type, new HashSet<>());
    }

    private static String typeName(Type type, Set<TypeVariable<?>> visiting) {
        if (type instanceof Class<?> c) {
            return c.isArray() ? typeName(c.getComponentType(), visiting) + "[]" : c.getSimpleName();
        }
        if (type instanceof ParameterizedType p) {
            return typeName(p.getRawType(), visiting) + "<" + joinTypes(p.getActualTypeArguments(), visiting) + ">";
        }
        if (type instanceof TypeVariable<?> v) {
            if (!visiting.add(v)) {
                return v.getName();
            }
            try {
                Type[] bounds = v.getBounds();
                if (bounds.length == 0 || (bounds.length == 1 && bounds[0] == Object.class)) {
                    return v.getName();
                }
                String boundList = Arrays.stream(bounds)
                        .map(b -> typeName(b, visiting))
                        .collect(Collectors.joining(" & "));
                return v.getName() + " extends " + boundList;
            } finally {
                visiting.remove(v);
            }
        }
        if (type instanceof WildcardType w) {
            if (w.getLowerBounds().length > 0) {
                return "? super " + typeName(w.getLowerBounds()[0], visiting);
            }
            Type[] upper = w.getUpperBounds();
            if (upper.length == 0 || upper[0] == Object.class) {
                return "?";
            }
            return "? extends " + typeName(upper[0], visiting);
        }
        if (type instanceof GenericArrayType a) {
            return typeName(a.getGenericComponentType(), visiting) + "[]";
        }
        return type.getTypeName();
    }
}
