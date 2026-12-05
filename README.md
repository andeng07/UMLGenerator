# UML Helper

A lightweight Java utility for printing UML-style class representations using reflection.

## Usage

Copy `ClassResolver.java` and `UMLFormatter.java` into your project's source directory.

Make sure the project is compiled and its output directory is included in the runtime classpath.

### Main

To print all discovered classes:

```java
public static void main(String[] args) throws Exception {
    for (Class<?> clazz : ClassResolver.fromClasspath()) {
        UMLFormatter.print(clazz);
    }
}
```

To print a specific class:

```java
UMLFormatter.print(MyClass.class);
```

### Sample Output

```text
Account<T>
--------------------------------
- id: Id<Account<T>, Integer>
- username: String
- password: String
--------------------------------
+ Account(id: Id<Account<T>, Integer>, username: String, password: String)
+ getId(): Id<Account<T>, Integer>
+ getUsername(): String
+ setUsername(username: String): void
```

## Requirements

- Java 17 or later.

## License

MIT License
