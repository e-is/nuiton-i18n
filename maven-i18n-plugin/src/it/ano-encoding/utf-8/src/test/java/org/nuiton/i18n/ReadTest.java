package org.nuiton.i18n;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.nuiton.i18n.init.DefaultI18nInitializer;

import java.util.Locale;

/**
 * Created: 30/04/11
 *
 * @author fdesbois <desbois@codelutin.com>
 *         $Id$
 */
public class ReadTest {

    @Test
    public void testJapanese() {

        // Initialize with bundleOuptutName and bundleOuptutFolder as path
        DefaultI18nInitializer initializer =
                new DefaultI18nInitializer("ResultBundle", null, "org/nuiton/");
        I18n.init(initializer, new Locale("ja", "JP"));

        String message = I18n._(MessageConstants.HELLO);

        Assert.assertEquals("こんにちは世界", message);
    }

    @Test
    public void testFrench() {

        // Initialize with bundleOuptutName and bundleOuptutFolder as path
        DefaultI18nInitializer initializer =
                new DefaultI18nInitializer("ResultBundle", null, "org/nuiton/");
        I18n.init(initializer, new Locale("fr", "FR"));

        String message = I18n._(MessageConstants.HELLO);

        Assert.assertEquals("Salut à tous", message);
    }

}
