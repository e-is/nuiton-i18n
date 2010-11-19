package org.nuiton.i18n;

import org.junit.Assert;
import org.junit.Test;
import org.nuiton.i18n.init.DefaultI18nInitializer;

import java.util.Locale;

public class I18nTest {

    @Test
    public void testI18n() {

        I18n.setInitializer(new DefaultI18nInitializer("ano-672-i18n"));
        I18n.init(Locale.FRANCE);

        String expected = "Salut";
        String actual = I18n._("javaGetter.key1");
        Assert.assertEquals(expected, actual);

        I18n.init(Locale.ENGLISH);

        expected = "Hello";
        actual = I18n._("javaGetter.key1");
        Assert.assertEquals(expected, actual);

    }
}
