package org.nuiton.i18n;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.nuiton.i18n.init.DefaultI18nInitializer;

import java.util.Locale;

/**
 * Created: 06/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 *         $Id$
 */
public class ReadMessageFormatTest {

    @After
    public void tearDown() {
        I18n.close();
        I18n.setFormatter(I18nFormat.STRING_FORMAT);
    }

    @Test
    public void testMessageFormatFormatter() {

        DefaultI18nInitializer initializer =
                new DefaultI18nInitializer("ResultBundle", null, "org/nuiton/");

        I18n.init(initializer, Locale.FRANCE);

        I18n.setFormatter(I18nFormat.MESSAGE_FORMAT);

        String expected = "Message qui fait attention à la conversion de param";
        String actual = I18n._("lib.property.message2", "param");
        Assert.assertEquals(expected, actual);
    }

}
