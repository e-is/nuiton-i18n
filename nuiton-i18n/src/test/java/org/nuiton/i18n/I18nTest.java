/*
 * #%L
 * I18n :: Api
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2004 - 2011 CodeLutin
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
package org.nuiton.i18n;

import org.junit.After;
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

    @After
    public void after() throws Exception {
        I18n.close();
    }

    @AfterClass
    public static void afterClass() throws Exception {
        I18n.setInitializer(null);
        I18n.close();
    }

    @Test
    public void testWithNoInit() {

        String actual;
        String expected;

        actual = I18n._("key.with.param");
        Assert.assertNotNull(actual);

        expected = "Clef avec %s";
        actual = I18n.l_(Locale.FRANCE, "key.with.param");
        Assert.assertEquals(expected, actual);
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
