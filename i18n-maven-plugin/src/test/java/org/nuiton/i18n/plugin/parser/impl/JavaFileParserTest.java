/*
 * #%L
 * I18n :: Maven Plugin
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2007 - 2011 CodeLutin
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
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the class {@link ParserJavaMojo.JavaFileParser}
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 2.3
 */
public class JavaFileParserTest {


    public static final String ENCODING = "utf-8";

    protected static final SystemStreamLog log = new SystemStreamLog();

    protected ParserJavaMojo.JavaFileParser parser;

    protected SortedProperties oldParser;

    protected Set<String> detectedKeys;

    @Before
    public void setUp() throws Exception {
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
        detectedKeys = new HashSet<String>();
    }

    @After
    public void tearDown() throws Exception {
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
                              "String key2 = org.nuiton.i18n.t(\"b\");" +
                              "String key3 = t(\"c\");" +
                              "String key4 = t(" +
                              "\"d\");" +
                              "String key5 = tt(\"e\");" +
                              "String t(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys");
        FileUtils.write(file, classContent);

//        String line;

//        line = "n(\"a\");";
        parseLine(file, new String[]{"e"}, "a", "b", "c", "d");

//        File file = new File("getKeys");
//        String line;
//
//        line = "t(\"myKey\");";
//        parseLine(file, line, "myKey");
//
//        line = "t(\"MyKey\"   ";
//        parseLine(file, line, "MyKey");
//
//        line = " blabla  t(\"myKey2\");";
//        parseLine(file, line, "myKey2");
//
//        line = " blabla  \n somewhere else..." +
//               "t(\"myKey3\");";
//        parseLine(file, line, "myKey3");
    }

    @Test
    public void getKeys2() throws IOException {

        String classContent = "" +
                              "package org.nuiton.i18n;" +
                              "import org.nuiton.i18n.I18n;" +
                              "import static org.nuiton.i18n.I18n.n;" +
                              "class TestFuctionN {" +
                              "String key = I18n.n(\"a\");" +
                              "String key2 = org.nuiton.i18n.n(\"b\");" +
                              "String key3 = n(\"c\");" +
                              "String key4 = n(" +
                              "\"d\");" +
                              "String key5 = nn(\"e\");" +
                              "String nn(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys2");
        FileUtils.write(file, classContent);

//        String line;

//        line = "n(\"a\");";
        parseLine(file, new String[]{"e"}, "a", "b", "c", "d");

//        line = ".n(\"b\");";
//        parseLine(file, line, "b");
//
//        line = " n(\"c\");";
//        parseLine(file, line, "c");
//
//        line = "aan(\"d\");";
//        parseBadLine(file, line, "d");
//
//        line = "aa n(\"e\");";
//        parseLine(file, line, "e");
//
//        line = "n(\"f\"   ";
//        parseLine(file, line, "f");
//
//        line = " blabla  n(\"g\");";
//        parseLine(file, line, "g");
//
//        line = " blabla  \n somewhere else..." +
//               "n(\"h\");";
//        parseLine(file, line, "h");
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
                              "String key2 = org.nuiton.i18n.l(Locale.UK, \"b\");" +
                              "String key3 = l(Locale.UK, \"c\");" +
                              "String key4 = l(Locale.UK, " +
                              "\"d\");" +
                              "String key5 = ll(java.util.Locale.UK, \"e\");" +
                              "String t(String n) { return null; }" +
                              "}";

        File file = new File(FileUtils.getTempDirectory(), "getKeys3");
        FileUtils.write(file, classContent);

//        String line;

//        line = "n(\"a\");";
        parseLine(file, new String[]{"e", "aa"}, "a", "b", "c", "d");

//        String line;
//        File file = new File("getKeys3");
//
//        line = "l(Locale.UK, \"myKey\");";
//        parseLine(file, line, "myKey");
//
//        line = ".l(Locale.UK, \"myKey\");";
//        parseLine(file, line, "myKey");
//
//        line = " l(Locale.UK, \"myKey\");";
//        parseLine(file, line, "myKey");
//
//        line = "al(Locale.UK, \"myKey\");";
//        parseBadLine(file, line, "myKey");
//
//        line = "l(        Locale.UK ,                    \"MyKey\"";
//        parseLine(file, line, "MyKey");
//
//        line = " blabla  l(Locale.UK, \"myKey2\");";
//        parseLine(file, line, "myKey2");
//
//        line = " blabla  \n somewhere else..." +
//               "l(Locale.UK, \"myKey3\");";
//        parseLine(file, line, "myKey3");
    }

    protected void parseLine(File f, String line, String... expectedKeys) throws IOException {
        parser.parseLine(f, line);
        for (String expectedKey : expectedKeys) {

            Assert.assertTrue("Key " + expectedKey +
                              " was expected from line " + line,
                              detectedKeys.contains(expectedKey));
        }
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

    protected void parseBadLine(File f, String line, String... expectedKeys) throws IOException {
        parser.parseLine(f, line);
        for (String expectedKey : expectedKeys) {

            Assert.assertFalse("Key " + expectedKey +
                               " was not expected from line " + line,
                               detectedKeys.contains(expectedKey));
        }
    }
}
