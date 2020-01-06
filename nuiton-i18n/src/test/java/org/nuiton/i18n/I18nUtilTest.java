package org.nuiton.i18n;

import org.junit.Assert;
import org.junit.Test;

import java.net.URL;

public class I18nUtilTest {

    @Test
    public void testContainsDirectDirectory() throws Exception {
        URL url = this.getClass().getResource("/zip/not-a-zip.zip");
        Assert.assertFalse(I18nUtil.containsDirectDirectory(url, ""));

        url = this.getClass().getResource("/zip/zip.zip");
        Assert.assertTrue(I18nUtil.containsDirectDirectory(url, "test"));
        Assert.assertFalse(I18nUtil.containsDirectDirectory(url, "testFailing"));
    }
}
