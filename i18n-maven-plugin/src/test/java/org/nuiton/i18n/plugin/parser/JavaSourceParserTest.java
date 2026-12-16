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
package org.nuiton.i18n.plugin.parser;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.expr.TextBlockLiteralExpr;
import org.apache.commons.io.FileUtils;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tests the class {@link JavaSourceParser}
 *
 * @since 4.3.1
 */
public class JavaSourceParserTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final List<String> warnings = new ArrayList<>();

    private final SystemStreamLog log = new SystemStreamLog() {
        @Override
        public void warn(CharSequence content) {
            warnings.add(content.toString());
        }
    };

    @Test
    public void parse() throws IOException {
        Optional<CompilationUnit> unit = JavaSourceParser.parse(newFile("Valid.java", "class Valid { void a() { } }"), log);

        Assert.assertTrue(unit.isPresent());
        Assert.assertEquals(1, unit.get().findAll(MethodDeclaration.class).size());
        Assert.assertTrue(warnings.isEmpty());
    }

    /** The warning must give the file and the line, and the valid methods must be kept. */
    @Test
    public void parseWithSyntaxError() throws IOException {
        File file = newFile("Invalid.java", "class Invalid {\n  void a() { }\n  void b() { int = ; }\n  void c() { }\n}");

        Optional<CompilationUnit> unit = JavaSourceParser.parse(file, log);

        Assert.assertTrue(unit.isPresent());
        Assert.assertTrue(unit.get().findAll(MethodDeclaration.class).stream().anyMatch(m -> "c".equals(m.getNameAsString())));
        Assert.assertEquals(1, warnings.size());
        Assert.assertTrue(warnings.get(0), warnings.get(0).contains(file.getPath()));
        Assert.assertTrue(warnings.get(0), warnings.get(0).contains("line 3"));
    }

    @Test
    public void parseEmptyFile() throws IOException {
        Optional<CompilationUnit> unit = JavaSourceParser.parse(newFile("Empty.java", ""), log);

        Assert.assertTrue(unit.isPresent());
        Assert.assertTrue(warnings.isEmpty());
    }

    /** Files are read in UTF-8, whatever the default encoding is. */
    @Test
    public void parseUtf8() throws IOException {
        Optional<CompilationUnit> unit = JavaSourceParser.parse(
                newFile("Utf8.java", "class Utf8 { String s = \"clé.日本\"; }"), log);

        Assert.assertTrue(unit.isPresent());
        Assert.assertEquals(Optional.of("clé.日本"),
                            unit.get().findFirst(StringLiteralExpr.class).flatMap(JavaSourceParser::getKey));
    }

    @Test(expected = FileNotFoundException.class)
    public void parseMissingFile() throws IOException {
        JavaSourceParser.parse(new File(folder.getRoot(), "Missing.java"), log);
    }

    @Test
    public void getKey() {
        Assert.assertEquals(Optional.of("my.key"), getKey("\"my.key\""));
        Assert.assertEquals(Optional.of("my key"), getKey("\"my key\""));

        // not a simple string
        Assert.assertEquals(Optional.empty(), getKey("\"\""));
        Assert.assertEquals(Optional.empty(), getKey("\"a \\\"quoted\\\" key\""));
        Assert.assertEquals(Optional.empty(), getKey("\"prefix.\" + suffix"));
        Assert.assertEquals(Optional.empty(), getKey("KEY"));
        Assert.assertEquals(Optional.empty(), getKey("'c'"));
        Assert.assertEquals(Optional.empty(), getKey("null"));
        Assert.assertEquals(Optional.empty(), JavaSourceParser.getKey(new TextBlockLiteralExpr("\n  text\n")));
    }

    private static Optional<String> getKey(String expression) {
        Expression parsed = StaticJavaParser.parseExpression(expression);
        return JavaSourceParser.getKey(parsed);
    }

    private File newFile(String name, String content) throws IOException {
        File file = new File(folder.getRoot(), name);
        FileUtils.write(file, content, "UTF-8");
        return file;
    }
}
