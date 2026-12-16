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
package org.nuiton.i18n.plugin;

import org.apache.commons.io.FileUtils;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.apache.maven.project.MavenProject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tests the class {@link GenerateI18nEnumHelperMojo}
 *
 * @since 4.3.1
 */
public class GenerateI18nEnumHelperMojoTest {

    private static final Pattern KEY_PATTERN = Pattern.compile("^ {8}n\\(\"(.*)\"\\);$", Pattern.MULTILINE);

    /** Enumeration found in the classpath. */
    public enum InClasspath {
        ONE, TWO
    }

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final List<String> warnings = new ArrayList<>();

    private GenerateI18nEnumHelperMojo mojo;

    @Before
    public void setUp() throws Exception {
        MavenProject project = new MavenProject();
        project.setGroupId("org.nuiton.test");
        project.setArtifactId("my-project");
        project.setFile(new File(folder.getRoot(), "pom.xml"));

        mojo = new GenerateI18nEnumHelperMojo();
        mojo.setProject(project);
        mojo.setLog(new SystemStreamLog() {
            @Override
            public void warn(CharSequence content) {
                warnings.add(content.toString());
            }
        });
        set("className", "I18nEnumHelper");
        set("outputdirectory", new File(folder.getRoot(), "generated"));
    }

    @Test
    public void enumInClasspath() throws Exception {
        String content = generate("label", "enum.@CLASS_SIMPLE_NAME@.@NAME@", InClasspath.class.getName());

        Assert.assertEquals(Arrays.asList("enum.GenerateI18nEnumHelperMojoTest$InClasspath.ONE",
                                          "enum.GenerateI18nEnumHelperMojoTest$InClasspath.TWO"), getKeys(content));
    }

    @Test
    public void enumInSources() throws Exception {
        writeSource("Simple", "package my.test; public enum Simple { A, B }");

        String content = generate("label", "enum.@CLASS_NAME@.@NAME@", "my.test.Simple");

        Assert.assertEquals(Arrays.asList("enum.my.test.Simple.A", "enum.my.test.Simple.B"), getKeys(content));
        Assert.assertTrue(content.contains("package org.nuiton.test.my.project;"));
        Assert.assertTrue(content.contains("String getLabel(E e)"));
        Assert.assertTrue(content.contains("String getLabel(Locale locale, E e)"));
    }

    /** Constants with annotation, comment, parameters and body. */
    @Test
    public void enumWithBody() throws Exception {
        writeSource("WithBody",
                    "package my.test;",
                    "public enum WithBody implements Runnable {",
                    "    /** Not a constant: X */",
                    "    @Deprecated A(\"a\", 1) { @Override public void run() { int local = 1; } },",
                    "    B(\"b\", 2) { @Override public void run() { } },",
                    "    ;",
                    "    public static final String NOT_A_CONSTANT = \"\";",
                    "    WithBody(String s, int i) { }",
                    "}");

        String content = generate("label", "@CLASS_SIMPLE_NAME@.@NAME@", "my.test.WithBody");

        Assert.assertEquals(Arrays.asList("WithBody.A", "WithBody.B"), getKeys(content));
    }

    /** The syntax added after java 8 (here: record, switch expression, pattern matching, text block) is supported. */
    @Test
    public void enumWithRecentSyntax() throws Exception {
        writeSource("Recent",
                    "package my.test;",
                    "public enum Recent {",
                    "    A(new Config(\"a\")), B(new Config(\"\"\"",
                    "        b\"\"\"));",
                    "    record Config(String name) { Config { if (name == null) throw new NullPointerException(); } }",
                    "    private final Config config;",
                    "    Recent(Config config) { this.config = config; }",
                    "    int size() { return switch (this) { case A -> 1; case B -> { yield 2; } }; }",
                    "    static boolean is(Object o) { return o instanceof Recent r && r.config instanceof Config(var n); }",
                    "}");

        String content = generate("label", "@CLASS_SIMPLE_NAME@.@NAME@", "my.test.Recent");

        Assert.assertEquals(Arrays.asList("Recent.A", "Recent.B"), getKeys(content));
        Assert.assertEquals(Collections.emptyList(), warnings);
    }

    @Test
    public void unknownEnum() throws Exception {
        String content = generate("label", "@NAME@", "my.test.Unknown");

        Assert.assertEquals(Collections.emptyList(), getKeys(content));
    }

    @Test(expected = IllegalStateException.class)
    public void notAnEnum() throws Exception {
        generate("label", "@NAME@", "java.lang.String");
    }

    private String generate(String name, String pattern, String... enums) throws Exception {
        GenerateI18nEnumHelperMojo.EnumerationSet enumerationSet = new GenerateI18nEnumHelperMojo.EnumerationSet();
        enumerationSet.setName(name);
        enumerationSet.setPattern(pattern);
        enumerationSet.setEnums(Arrays.asList(enums));
        set("enumerationSets", Collections.singletonList(enumerationSet));

        mojo.doAction();

        File file = new File(folder.getRoot(), "generated/org/nuiton/test/my/project/I18nEnumHelper.java");
        return FileUtils.readFileToString(file, "UTF-8");
    }

    private void writeSource(String name, String... lines) throws IOException {
        File file = new File(folder.getRoot(), "src/main/java/my/test/" + name + ".java");
        FileUtils.writeLines(file, "UTF-8", Arrays.asList(lines));
    }

    private static List<String> getKeys(String content) {
        List<String> keys = new ArrayList<>();
        Matcher matcher = KEY_PATTERN.matcher(content);
        while (matcher.find()) {
            keys.add(matcher.group(1));
        }
        return keys;
    }

    /** Set a parameter of the mojo (they have no setter, maven sets the fields). */
    private void set(String name, Object value) throws Exception {
        Field field = GenerateI18nEnumHelperMojo.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(mojo, value);
    }
}
