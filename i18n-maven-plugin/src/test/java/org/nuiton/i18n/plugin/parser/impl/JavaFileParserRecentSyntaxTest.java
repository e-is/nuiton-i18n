/*
 * #%L
 * I18n :: Maven Plugin
 * %%
 * Copyright (C) 2007 - 2026 Code Lutin
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as 
 * published by the Free Software Foundation, either version 3 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 * 
 * You should have received a copy of the GNU General Lesser Public 
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-3.0.html>.
 * #L%
 */
package org.nuiton.i18n.plugin.parser.impl;

import org.apache.commons.io.FileUtils;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.nuiton.io.SortedProperties;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * Tests the class {@link ParserJavaMojo.JavaFileParser} with the syntax added to java after the version 8.
 *
 * Each test must find all the keys, only them, and without any parsing warning. The sources are given as text, since the
 * project itself is compiled with java 8.
 *
 * @since 4.3.1
 */
public class JavaFileParserRecentSyntaxTest {

    private static final String ENCODING = "utf-8";

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    /** Java 9: private methods in an interface. */
    @Test
    public void java9PrivateInterfaceMethod() throws IOException {
        assertKeys(keys("private", "private static", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "interface Sample {",
                "    private String hidden() { return t(\"private\"); }",
                "    private static String hiddenStatic() { return t(\"private static\"); }",
                "    default String visible() { return t(\"after\"); }",
                "}");
    }

    /** Java 9: try-with-resources on an existing variable. */
    @Test
    public void java9TryWithVariable() throws IOException {
        assertKeys(keys("try", "finally", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String read(java.io.StringReader reader) throws java.io.IOException {",
                "        try (reader) {",
                "            return t(\"try\");",
                "        } finally {",
                "            t(\"finally\");",
                "        }",
                "    }",
                "    String after() { return t(\"after\"); }",
                "}");
    }

    /** Java 9: diamond with an anonymous class. */
    @Test
    public void java9AnonymousDiamond() throws IOException {
        assertKeys(keys("anonymous", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    java.util.function.Supplier<String> supplier = new java.util.function.Supplier<>() {",
                "        public String get() { return t(\"anonymous\"); }",
                "    };",
                "    String after = t(\"after\");",
                "}");
    }

    /** Java 10: var. */
    @Test
    public void java10Var() throws IOException {
        assertKeys(keys("var", "for each", "for", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    void test(java.util.List<String> list) {",
                "        var label = t(\"var\");",
                "        for (var item : list) { t(\"for each\", item); }",
                "        for (var i = 0; i < 2; i++) { t(\"for\", i); }",
                "    }",
                "    String after = t(\"after\");",
                "}");
    }

    /** Java 11: var in the parameters of a lambda. */
    @Test
    public void java11VarInLambda() throws IOException {
        assertKeys(keys("lambda", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    java.util.function.BiFunction<String, String, String> f = (var a, final var b) -> t(\"lambda\", a, b);",
                "    String after = t(\"after\");",
                "}");
    }

    /** Java 14: switch expression (arrow, several labels, block with yield, throw). */
    @Test
    public void java14SwitchExpression() throws IOException {
        assertKeys(keys("arrow", "block", "yield", "throw", "default", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String test(int i) {",
                "        var label = switch (i) {",
                "            case 1, 2 -> t(\"arrow\");",
                "            case 3 -> { var s = t(\"block\"); yield s; }",
                "            case 4 -> { yield t(\"yield\"); }",
                "            case 5 -> throw new IllegalStateException(t(\"throw\"));",
                "            default -> t(\"default\");",
                "        };",
                "        return t(\"after\", label);",
                "    }",
                "}");
    }

    /** Java 14: switch expression with the old labels, used as a parameter. */
    @Test
    public void java14SwitchExpressionOldLabels() throws IOException {
        assertKeys(keys("outer", "first", "other"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String test(int i) {",
                "        return t(\"outer\", switch (i) {",
                "            case 1: yield t(\"first\");",
                "            case 2: yield \"none\";",
                "            default: yield t(\"other\");",
                "        });",
                "    }",
                "}");
    }

    /** Java 14: switch statement with arrows. */
    @Test
    public void java14SwitchArrowStatement() throws IOException {
        assertKeys(keys("case", "default", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    void test(String s) {",
                "        switch (s) {",
                "            case \"x\", \"y\" -> t(\"case\");",
                "            default -> { t(\"default\"); }",
                "        }",
                "        t(\"after\");",
                "    }",
                "}");
    }

    /** Java 15: text block. Its content is not code, so it gives no key. */
    @Test
    public void java15TextBlock() throws IOException {
        assertKeys(keys("parameter", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String text = \"\"\"",
                "        some \"text\" with t(\"not a key\")",
                "          and \\\"\"\" escaped quotes, and a line \\",
                "        continuation // not a comment",
                "        \"\"\";",
                "    String parameter = t(\"parameter\", \"\"\"",
                "        value\"\"\");",
                "    String after = t(\"after\");",
                "}");
    }

    /** Java 16: pattern matching for instanceof. */
    @Test
    public void java16InstanceofPattern() throws IOException {
        assertKeys(keys("simple", "final", "negated", "empty", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String test(Object o) {",
                "        if (o instanceof String s && !s.isEmpty()) return t(\"simple\", s);",
                "        if (o instanceof final Integer i) return t(\"final\", i);",
                "        if (!(o instanceof java.util.List<?> list)) return t(\"negated\");",
                "        return list.isEmpty() ? t(\"empty\") : t(\"after\", list);",
                "    }",
                "}");
    }

    /** Java 16: static members, records, enums and interfaces inside an inner class or a method. */
    @Test
    public void java16StaticMemberInInnerClass() throws IOException {
        assertKeys(keys("inner static", "inner record", "local enum", "local interface", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    class Inner {",
                "        static String label() { return t(\"inner static\"); }",
                "        record InnerRecord(int id) { String label() { return t(\"inner record\"); } }",
                "    }",
                "    void test() {",
                "        enum Local { A; String label() { return t(\"local enum\"); } }",
                "        interface LocalInterface { default String label() { return t(\"local interface\"); } }",
                "        t(\"after\");",
                "    }",
                "}");
    }

    /** Java 16: simple records, with or without a body. */
    @Test
    public void java16Record() throws IOException {
        assertKeys(keys("static field", "static block", "method", "static method", "accessor", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "public record Sample(String name, int size) {",
                "    static final String CONSTANT = t(\"static field\");",
                "    static { t(\"static block\"); }",
                "    public String label() { return t(\"method\", name); }",
                "    static String of() { return t(\"static method\"); }",
                "    @Override public String name() { return t(\"accessor\"); }",
                "    record Empty() { }",
                "    record Last(int... values) { }",
                "}",
                "class After { String after = t(\"after\"); }");
    }

    /** Java 16: compact, canonical and additional constructors of a record. */
    @Test
    public void java16RecordConstructors() throws IOException {
        assertKeys(keys("compact", "default name", "additional", "canonical", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "record Sample(String name, int size) {",
                "    Sample {",
                "        if (size < 0) throw new IllegalArgumentException(t(\"compact\"));",
                "        name = name == null ? t(\"default name\") : name;",
                "    }",
                "    Sample(String name) { this(name, t(\"additional\").length()); }",
                "    record Canonical(int id) {",
                "        Canonical(int id) {",
                "            if (id < 0) throw new IllegalArgumentException(t(\"canonical\"));",
                "            this.id = id;",
                "        }",
                "    }",
                "    String after() { return t(\"after\"); }",
                "}");
    }

    /** Java 16: generic and annotated record, which implements an interface. */
    @Test
    public void java16GenericRecord() throws IOException {
        assertKeys(keys("compare", "generic"),
                "import static org.nuiton.i18n.I18n.t;",
                "@Deprecated",
                "record Sample<T extends Comparable<T>, U>(@Deprecated T first, java.util.List<? extends U> others)",
                "        implements Comparable<Sample<T, U>>, java.io.Serializable {",
                "    @Override public int compareTo(Sample<T, U> o) { throw new IllegalStateException(t(\"compare\")); }",
                "    <V> String generic(V value) { return t(\"generic\", value); }",
                "}");
    }

    /** Java 16: record declared in a method. */
    @Test
    public void java16LocalRecord() throws IOException {
        assertKeys(keys("local", "local method", "stream", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String test(java.util.List<String> list) {",
                "        record Local(String name) {",
                "            Local { java.util.Objects.requireNonNull(name, t(\"local\")); }",
                "            String label() { return t(\"local method\"); }",
                "        }",
                "        return list.stream().map(Local::new).map(l -> t(\"stream\", l.name())).findFirst().orElse(t(\"after\"));",
                "    }",
                "}");
    }

    /** Java 16: record, sealed, permits, var, yield and when are still valid as names. */
    @Test
    public void java16RecordAsIdentifier() throws IOException {
        assertKeys(keys("field", "variable", "assign", "method"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String record = t(\"field\");",
                "    String test(String sealed, String permits, String when) {",
                "        String record = t(\"variable\", sealed, permits, when);",
                "        int yield = 1, var = 2;",
                "        record = t(\"assign\", yield, var);",
                "        return record.isEmpty() ? record() : this.record;",
                "    }",
                "    String record() { return t(\"method\"); }",
                "}");
    }

    /** Java 17: sealed and non-sealed types. */
    @Test
    public void java17Sealed() throws IOException {
        assertKeys(keys("record", "final", "non-sealed", "same file", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "public sealed interface Sample permits Sample.A, Sample.B, Sample.C {",
                "    record A(String name) implements Sample { String label() { return t(\"record\"); } }",
                "    final class B implements Sample { String label() { return t(\"final\"); } }",
                "    non-sealed class C implements Sample { String label() { return t(\"non-sealed\"); } }",
                "    abstract sealed class D { static final class E extends D { String label() { return t(\"same file\"); } } }",
                "    default String after() { return t(\"after\"); }",
                "}");
    }

    /** Java 21: record patterns, also nested, with instanceof and switch. */
    @Test
    public void java21RecordPattern() throws IOException {
        assertKeys(keys("instanceof", "nested", "generic", "switch guard", "switch", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    record Point(int x, int y) { }",
                "    record Line(Point from, Point to) { }",
                "    record Box<T>(T value) { }",
                "    String test(Object o) {",
                "        if (o instanceof Point(int x, int y)) return t(\"instanceof\", x, y);",
                "        if (o instanceof Line(Point(var x, var y), Point to) && x > 0) return t(\"nested\", x, y, to);",
                "        if (o instanceof Box<?>(String s)) return t(\"generic\", s);",
                "        return switch (o) {",
                "            case Line(Point(var x, var y), var to) when x > y -> t(\"switch guard\");",
                "            case Line(var from, var to) -> t(\"switch\");",
                "            default -> t(\"after\");",
                "        };",
                "    }",
                "}");
    }

    /** Java 21: switch on types, with null, guards and qualified enum constants. */
    @Test
    public void java21SwitchPattern() throws IOException {
        assertKeys(keys("null", "guard", "type", "array", "enum", "default", "qualified", "null or default"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    enum Color { RED, BLUE }",
                "    String test(Object o) {",
                "        return switch (o) {",
                "            case null -> t(\"null\");",
                "            case String s when s.length() > 3 && !s.isBlank() -> t(\"guard\", s);",
                "            case String s -> t(\"type\", s);",
                "            case Integer[] array -> t(\"array\", array.length);",
                "            case Color c when c == Color.RED -> t(\"enum\");",
                "            default -> t(\"default\");",
                "        };",
                "    }",
                "    String qualified(Color c) {",
                "        return switch (c) {",
                "            case Color.RED -> t(\"qualified\");",
                "            case null, default -> t(\"null or default\");",
                "        };",
                "    }",
                "}");
    }

    /** Java 22: unnamed variables and patterns. */
    @Test
    public void java22UnnamedVariable() throws IOException {
        assertKeys(keys("for", "catch", "lambda", "two parameters", "instanceof", "component", "type", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    record Point(int x, int y) { }",
                "    String test(Object o, java.util.List<String> list) {",
                "        for (var _ : list) { t(\"for\"); }",
                "        try { Integer.parseInt(\"1\"); } catch (NumberFormatException _) { t(\"catch\"); }",
                "        java.util.function.Function<String, String> f = _ -> t(\"lambda\");",
                "        java.util.function.BiFunction<String, String, String> g = (_, _) -> t(\"two parameters\");",
                "        if (o instanceof Point(int x, _)) return t(\"instanceof\", x);",
                "        return switch (o) {",
                "            case Point(_, var y) -> t(\"component\", y);",
                "            case String _ -> t(\"type\");",
                "            default -> t(\"after\");",
                "        };",
                "    }",
                "}");
    }

    /** Java 23: documentation comment in Markdown. Its content gives no key. */
    @Test
    public void java23MarkdownComment() throws IOException {
        assertKeys(keys("after"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    /// Use `t(\"not a key\")` to *translate*",
                "    /// - and an unclosed \"quote",
                "    String test() { return t(\"after\"); }",
                "}");
    }

    /** Java 25: statements before the call to super() or this(). */
    @Test
    public void java25FlexibleConstructor() throws IOException {
        assertKeys(keys("before super", "super", "after super", "before this"),
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    static class Child extends Exception {",
                "        Child(String s) {",
                "            if (s == null) throw new IllegalArgumentException(t(\"before super\"));",
                "            super(t(\"super\"));",
                "            t(\"after super\");",
                "        }",
                "        Child() {",
                "            var s = t(\"before this\");",
                "            this(s);",
                "        }",
                "    }",
                "}");
    }

    /** Java 25: import of a module. */
    @Test
    public void java25ModuleImport() throws IOException {
        assertKeys(keys("after"),
                "import module java.base;",
                "import static org.nuiton.i18n.I18n.t;",
                "class Sample {",
                "    String test() { return t(\"after\"); }",
                "}");
    }

    /** Java 25: compact source file (methods without class). */
    @Test
    public void java25CompactSourceFile() throws IOException {
        assertKeys(keys("field", "main", "after"),
                "import static org.nuiton.i18n.I18n.t;",
                "String field = t(\"field\");",
                "void main() { System.out.println(t(\"main\")); }",
                "String other() { return t(\"after\"); }");
    }

    private static List<String> keys(String... keys) {
        return Arrays.asList(keys);
    }

    private void assertKeys(List<String> expectedKeys, String... lines) throws IOException {

        File file = new File(folder.getRoot(), "Sample.java");
        FileUtils.writeLines(file, ENCODING, Arrays.asList(lines));

        List<String> detectedKeys = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        new ParserJavaMojo.JavaFileParser(
                new SystemStreamLog() {
                    @Override
                    public void warn(CharSequence content) {
                        warnings.add(content.toString());
                    }
                },
                ENCODING,
                new SortedProperties(ENCODING),
                null,
                false) {
            @Override
            protected void registerKey(String key) {
                detectedKeys.add(key);
            }
        }.parseFile(file);

        Assert.assertEquals(Collections.emptyList(), warnings);
        Assert.assertEquals(new TreeSet<>(expectedKeys), new TreeSet<>(detectedKeys));
    }
}
