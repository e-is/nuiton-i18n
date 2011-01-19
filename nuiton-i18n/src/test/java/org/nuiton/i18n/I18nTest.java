package org.nuiton.i18n;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.nuiton.i18n.init.DefaultI18nInitializer;

import java.util.Locale;

/**
 * Test the class {@link I18n}.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 2.1
 */
public class I18nTest {

    @BeforeClass
    public static void beforeClass() {
        I18n.setInitializer(
                new DefaultI18nInitializer(I18nStoreTest.class.getSimpleName())
        );
    }

    @AfterClass
    public static void afterClass() throws Exception {
        I18n.setInitializer(null);
        I18n.close();
    }

    @Test
    public void testSimple() {

        String expected;
        String actual;

        // passage en français

        I18n.getStore().setLanguage(Locale.FRANCE);

        expected = "Clef avec %s";
        actual = I18n._("key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "Clef avec param";
        actual = I18n._("key.with.param", "param");
        Assert.assertEquals(expected, actual);

        // passage en anglais

        I18n.getStore().setLanguage(Locale.UK);

        expected = "Key with %s";
        actual = I18n._("key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "Key with param";
        actual = I18n._("key.with.param", "param");
        Assert.assertEquals(expected, actual);

        // passage langue inconnue

        I18n.getStore().setLanguage(Locale.CHINA);

        expected = "key.with.param";
        actual = I18n._("key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "key.with.param";
        actual = I18n._("key.with.param", "param");
        Assert.assertEquals(expected, actual);
    }

    @Test
    public void testMultiLanguage() {

        String expected;
        String actual;

        // en français

        expected = "Clef avec %s";
        actual = I18n.l_(Locale.FRANCE, "key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "Clef avec param";
        actual = I18n.l_(Locale.FRANCE, "key.with.param", "param");
        Assert.assertEquals(expected, actual);

        // en anglais

        I18n.getStore().setLanguage(Locale.UK);

        expected = "Key with %s";
        actual = I18n.l_(Locale.UK, "key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "Key with param";
        actual = I18n.l_(Locale.UK, "key.with.param", "param");
        Assert.assertEquals(expected, actual);

        // dans une langue inconnue

        expected = "key.with.param";
        actual = I18n.l_(Locale.CHINA, "key.with.param");
        Assert.assertEquals(expected, actual);

        expected = "key.with.param";
        actual = I18n.l_(Locale.CHINA, "key.with.param", "param");
        Assert.assertEquals(expected, actual);
    }
}
