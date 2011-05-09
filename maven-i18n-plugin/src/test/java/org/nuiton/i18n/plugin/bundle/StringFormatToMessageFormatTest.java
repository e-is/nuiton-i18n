package org.nuiton.i18n.plugin.bundle;

import org.junit.Assert;
import org.junit.Test;

/**
 * Created: 05/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 *         $Id$
 */
public class StringFormatToMessageFormatTest {

    @Test
    public void testConvert() throws Exception {

        BundleFormatConverter converter = new StringFormatToMessageFormat();

        String expected = "Salut à tous pour l'ouverture";
        String actual = converter.convert("Salut à tous pour l'ouverture");
        Assert.assertEquals(expected, actual);

        expected = "Salut à tous pour l''ouverture de {0}";
        actual = converter.convert("Salut à tous pour l'ouverture de %s");
        Assert.assertEquals(expected, actual);

        expected = "Salut à tous pour l''ouverture de {0}";
        actual = converter.convert("Salut à tous pour l'ouverture de %$1s");
        Assert.assertEquals(expected, actual);

        expected = "Salut à tous pour l''ouverture de {1} le {0}";
        actual = converter.convert("Salut à tous pour l'ouverture de %$2s le %$1t");
        Assert.assertEquals(expected, actual);

        expected = "Salut à tous pour l''ouverture de {1} le {0} à l''heure {0}";
        actual = converter.convert("Salut à tous pour l'ouverture de %$2s le %$1td à l'heure %1tH");
        Assert.assertEquals(expected, actual);

        expected = "Salut à tous pour l''ouverture de ''{0}''";
        actual = converter.convert("Salut à tous pour l''ouverture de '%$1s'");
        Assert.assertEquals(expected, actual);
    }

}
