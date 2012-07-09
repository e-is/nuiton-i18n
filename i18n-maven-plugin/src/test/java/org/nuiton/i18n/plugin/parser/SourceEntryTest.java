package org.nuiton.i18n.plugin.parser;

import org.junit.Assert;
import org.junit.Test;
import org.nuiton.i18n.plugin.parser.impl.ParserJavaMojo;
import org.nuiton.i18n.plugin.parser.impl.ParserValidationMojo;

import java.io.File;

/**
 * Tests the {@link SourceEntry}.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 2.4.3
 */
public class SourceEntryTest {

    @Test
    public void testGetIncludedFiles() throws Exception {
        SourceEntry entry = new SourceEntry();
        File basedir = new File(".");

        File defaultBasedir = new File(basedir, "src" + File.separator + "test" + File.separator + "java");
        File defaultBasedir2 = new File(basedir, "src" + File.separator + "test" + File.separator + "resources");

        String[] includedFiles;

        includedFiles = entry.getIncludedFiles(defaultBasedir,
                                               new String[]{ParserJavaMojo.DEFAULT_INCLUDES},
                                               I18nSourceEntry.EMPTY_STRING_ARRAY);
        Assert.assertNotNull(includedFiles);
        Assert.assertTrue(includedFiles.length > 0);


        includedFiles = entry.getIncludedFiles(defaultBasedir2,
                                               new String[]{ParserValidationMojo.DEFAULT_INCLUDES},
                                               I18nSourceEntry.EMPTY_STRING_ARRAY);
        Assert.assertNotNull(includedFiles);
        Assert.assertTrue(includedFiles.length > 0);


    }
}
