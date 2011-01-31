package org.nuiton.i18n.plugin.parser.impl;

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

        File file = new File("getKeys");
        String line;

        line = "_(\"myKey\");";
        parseLine(file, line, "myKey");

        line = "_(\"MyKey\"   ";
        parseLine(file, line, "MyKey");

        line = " blabla  _(\"myKey2\");";
        parseLine(file, line, "myKey2");

        line = " blabla  \n somewhere else..." +
               "_(\"myKey3\");";
        parseLine(file, line, "myKey3");
    }

    @Test
    public void getKeys2() throws IOException {

        String line;
        File file = new File("getKeys2");

        line = "n_(\"myKey\");";
        parseLine(file, line, "myKey");

        line = "n_(\"MyKey\"   ";
        parseLine(file, line, "MyKey");

        line = " blabla  n_(\"myKey2\");";
        parseLine(file, line, "myKey2");

        line = " blabla  \n somewhere else..." +
               "n_(\"myKey3\");";
        parseLine(file, line, "myKey3");
    }

    @Test
    public void getKeys3() throws IOException {

        String line;
        File file = new File("getKeys3");

        line = "l_(Locale.UK, \"myKey\");";
        parseLine(file, line, "myKey");

        line = "l_(        Locale.UK ,                    \"MyKey\"";
        parseLine(file, line, "MyKey");

        line = " blabla  l_(Locale.UK, \"myKey2\");";
        parseLine(file, line, "myKey2");

        line = " blabla  \n somewhere else..." +
               "l_(Locale.UK, \"myKey3\");";
        parseLine(file, line, "myKey3");
    }

    protected void parseLine(File f, String line, String... expectedKeys) throws IOException {
        parser.parseLine(f, line);
        for (String expectedKey : expectedKeys) {

            Assert.assertTrue("Key " + expectedKey +
                              " was expected from line " + line,
                              detectedKeys.contains(expectedKey));
        }
    }
}
