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
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.nuiton.io.SortedProperties;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the class {@link ParserJavaMojo.JavaFileParser}
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 2.3
 */
public class JavaFileParserTest {


    public static final String ENCODING = "utf-8";

    protected static final SystemStreamLog log = new SystemStreamLog();

    protected ParserJavaMojo.JavaFileParser parser;

    protected SortedProperties oldParser;

    protected Set<String> detectedKeys;

    @Before
    public void setUp() {
        oldParser = new SortedProperties(ENCODING);


        parser = new ParserJavaMojo.JavaFileParser(
                log,
                ENCODING,
                oldParser,
                null,
                false) {
            @Override
            protected void registerKey(String key) {
                detectedKeys.add(key);
            }
        };
        detectedKeys = new HashSet<>();
    }

    @After
    public void tearDown() {
        detectedKeys.clear();
        detectedKeys = null;
        parser = null;
    }

    @Test
    public void getKeys() throws IOException {

        String classContent = "" +
                              "package org.nuiton.i18n;" +
                              "import org.nuiton.i18n.I18n;" +
                              "import static org.nuiton.i18n.I18n.t;" +
                              "class TestFuctionN {" +
                              "String key = I18n.t(\"a\");" +
                              "String key2 = org.nuiton.i18n.I18n.t(\"b\");" +
                              "String key3 = t(\"c\");" +
                              "String key4 = t(" +
                              "\"d\");" +
                              "String key5 = tt(\"e\");" +
                              "String t(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"e"}, "a", "b", "c", "d");
    }

    @Test
    public void getKeys2() throws IOException {

        String classContent = "" +
                              "package org.nuiton.i18n;" +
                              "import org.nuiton.i18n.I18n;" +
                              "import static org.nuiton.i18n.I18n.n;" +
                              "class TestFuctionN {" +
                              "String key = I18n.n(\"a\");" +
                              "String key2 = org.nuiton.i18n.I18n.n(\"b\");" +
                              "String key3 = n(\"c\");" +
                              "String key4 = n(" +
                              "\"d\");" +
                              "String key5 = nn(\"e\");" +
                              "String nn(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys2");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"e"}, "a", "b", "c", "d");
    }

    @Test
    public void getKeys3() throws IOException {

        String classContent = "" +
                              "package org.nuiton.i18n;" +
                              "import org.nuiton.i18n.I18n;" +
                              "import java.util.Locale;" +
                              "import static org.nuiton.i18n.I18n.l;" +
                              "import static java.util.Locale.UK;" +
                              "class TestFuctionN {" +
                              "String key = I18n.l(Locale.UK, \"a\");" +
                              "/*FIXME Can't detect this String key = I18n.l(UK, \"aa\");*/" +
                              "String key2 = org.nuiton.i18n.I18n.l(Locale.UK, \"b\");" +
                              "String key3 = l(Locale.UK, \"c\");" +
                              "String key4 = l(Locale.UK, " +
                              "\"d\");" +
                              "String key5 = ll(java.util.Locale.UK, \"e\");" +
                              "String t(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys3");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"e", "aa"}, "a", "b", "c", "d");
    }

    /**
     * This is a special case for non affectation on "l(Locale.FRENCH, \"javaGetter.key3\");".
     * @throws IOException
     */
    @Test
    public void getKeys4() throws IOException {

        String classContent = "" +
                              "package org.nuiton.i18n.test;" +

                              "import java.util.Locale;" +

                              "import static org.nuiton.i18n.I18n.t;" +
                              "import static org.nuiton.i18n.I18n.n;" +
                              "import static org.nuiton.i18n.I18n.l;" +

                              "public class MyBean {" +

                              "    protected String field1 = n(\"javaGetter.key1\");" +

                              "    protected String field2 = t(\"javaGetter.key2\");" +

                              "    public void method() {" +
                              "        l(Locale.FRENCH, \"javaGetter.key3\");" +
                              "    }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys4");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{}, "javaGetter.key1", "javaGetter.key3", "javaGetter.key3");
    }

    /**
     * Test que la synthax java 8 est supportée.
     * @throws IOException 
     */
    @Test
    public void getJava8Keys() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;" +
            "import org.nuiton.i18n.I18n;" +
            "class TestFuction8 {" +
            "   public static void main() {" +
            "       List<String> test = new ArrayList<>();" +
            "       test.removeIf(s -> s.isEmpty());" +
            "       test.forEach(s -> t(s));" +
            "       test.forEach((s) -> t(\"new string found\", s));" +
            "       test.forEach(s -> t(\"new string found 2\"));" +
            "" +
            "       Consumer<String> translator = s -> t(\"new string in consumer\");" +
            "       test.forEach(translator);" +
            "   }" +
            "}";
        
        File file = new File(FileUtils.getTempDirectory(), "getJava8Keys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"s"}, "new string found", "new string found 2", "new string in consumer");
    }

    /**
     * Test que l'enchainement de deux appels t(t("")) est bien détecté.
     * @throws IOException 
     */
    @Test
    public void getDoubleTKeys() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;" +
            "import org.nuiton.i18n.I18n;" +
            "class TestFuction8 {" +
            "   public static void main() {" +
            "       System.out.println(t(t(\"test deux t\"), \"no\"));" +
            "   }" +
            "}";
            
        File file = new File(FileUtils.getTempDirectory(), "getDoubleTKeys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"no"}, "test deux t");
    }

    /**
     * The syntax added after java 8 is supported: keys used inside and after each construct must be detected.
     */
    @Test
    public void getRecentJavaKeys() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;\n" +
            "import static org.nuiton.i18n.I18n.t;\n" +
            "public sealed interface TestRecentJava permits TestRecentJava.A, TestRecentJava.B {\n" +
            "    record A(String name, int size) implements TestRecentJava {\n" +
            "        A { if (size < 0) throw new IllegalArgumentException(t(\"record\")); }\n" +
            "    }\n" +
            "    final class B implements TestRecentJava { }\n" +
            "    default String patternMatching(Object o) {\n" +
            "        if (o instanceof String s && !s.isEmpty()) return t(\"instanceof\", s);\n" +
            "        if (o instanceof A(String name, var size)) return t(\"record pattern\", name);\n" +
            "        if (!(o instanceof java.util.List<?> list)) return t(\"generic instanceof\");\n" +
            "        return t(\"after instanceof\", list);\n" +
            "    }\n" +
            "    default String switches(Object o, int i) {\n" +
            "        var label = switch (i) {\n" +
            "            case 1, 2 -> t(\"switch arrow\");\n" +
            "            case 3 -> { String yield3 = t(\"switch block\"); yield yield3; }\n" +
            "            case 4 -> throw new IllegalStateException(t(\"switch throw\"));\n" +
            "            default -> t(\"switch default\");\n" +
            "        };\n" +
            "        return label + switch (o) {\n" +
            "            case null -> t(\"switch null\");\n" +
            "            case A a when a.size() > 10 -> t(\"switch guard\");\n" +
            "            default -> \"\";\n" +
            "        };\n" +
            "    }\n" +
            "    private String textBlock() {\n" +
            "        String text = \"\"\"\n" +
            "            some \"text\" with t(\"not a key\")\n" +
            "            \"\"\";\n" +
            "        return t(\"after text block\", text);\n" +
            "    }\n" +
            "}\n";

        File file = new File(FileUtils.getTempDirectory(), "getRecentJavaKeys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"not a key"},
                  "record", "instanceof", "record pattern", "generic instanceof", "after instanceof",
                  "switch arrow", "switch block", "switch throw", "switch default", "switch null", "switch guard",
                  "after text block");
    }

    /**
     * The code written for an old java version is still supported, even if it is refused by the recent ones.
     */
    @Test
    public void getOldJavaKeys() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;" +
            "import org.nuiton.i18n.I18n;" +
            "class TestOldJava {" +
            "   strictfp void test() {" +
            "       int _ = 1, yield = 2, var = 3, record = 4;" +
            "       yield = yield + 1;" +
            "       Thread.yield();" +
            "       I18n.t(\"after\");" +
            "   }" +
            "   class var { String s = I18n.t(\"class var\"); }" +
            "   class record { String s = I18n.t(\"class record\"); }" +
            "}";

        File file = new File(FileUtils.getTempDirectory(), "getOldJavaKeys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{}, "after", "class var", "class record");
    }

    /**
     * Only the methods of I18n are used, with a simple string as key.
     */
    @Test
    public void getOnlyI18nKeys() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;" +
            "import org.nuiton.i18n.I18n;" +
            "class TestScope {" +
            "   void test(Other other, String s) {" +
            "       other.t(\"other object\");" +
            "       Other.n(\"other class\");" +
            "       this.t(\"this\");" +
            "       other.get().t(\"chained\");" +
            "       I18n.t(\"prefix.\" + s);" +
            "       I18n.t(\"\");" +
            "       I18n.l(null);" +
            "       I18n.t(s, \"parameter\");" +
            "       new Other(I18n.t(\"argument\")).call(() -> { return I18n.t(\"lambda\"); });" +
            "   }" +
            "}";

        File file = new File(FileUtils.getTempDirectory(), "getOnlyI18nKeys");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{"other object", "other class", "this", "chained", "prefix.", "", "parameter"},
                  "argument", "lambda");
    }

    /**
     * A file with a syntax error must not stop the build: the keys of the valid methods are still detected.
     */
    @Test
    public void getKeysWithSyntaxError() throws IOException {
        String classContent = "" +
            "package org.nuiton.i18n;\n" +
            "import org.nuiton.i18n.I18n;\n" +
            "class TestSyntaxError {\n" +
            "   String before() { return I18n.t(\"before\"); }\n" +
            "   String error() { int = ; return null; }\n" +
            "   String after() { return I18n.t(\"after\"); }\n" +
            "}\n";

        File file = new File(FileUtils.getTempDirectory(), "getKeysWithSyntaxError");
        FileUtils.write(file, classContent, Charset.defaultCharset());

        parseLine(file, new String[]{}, "before", "after");
    }

    protected void parseLine(File f, String[] notExpectedKeys, String... expectedKeys) throws IOException {
        parser.parseFile(f);

        for (String expectedKey : expectedKeys) {

            Assert.assertTrue("Key " + expectedKey +
                              " was expected from file " + f,
                              detectedKeys.contains(expectedKey));
        }

        for (String expectedKey : notExpectedKeys) {

            Assert.assertFalse("Key " + expectedKey +
                               " was NOT expected from file " + f,
                               detectedKeys.contains(expectedKey));
        }
    }

}
