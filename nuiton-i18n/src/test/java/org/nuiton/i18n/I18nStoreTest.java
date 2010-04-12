/*
 * #%L
 * I18n :: Api
 * 
 * $Author$
 * $LastChangedDate$
 * $LastChangedRevision$
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2004 - 2010 CodeLutin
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

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.nuiton.i18n.init.DefaultI18nInitializer;

import java.net.MalformedURLException;
import java.util.Locale;

/**
 * Tests {@link I18nStore}.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 1.1
 */
public class I18nStoreTest {

    String encoding;

    Locale locale;

    I18nLanguage language;

    I18nStore store;

    @BeforeClass
    public static void beforeClass() throws MalformedURLException {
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
    public void testGetLoader() throws Exception {

        Assert.assertNull(I18n.store);

        store = I18n.getStore();
        Assert.assertNotNull(store);
        //assertEquals(I18n.DEFAULT_ENCODING, store.getEncoding());
        Assert.assertNull(store.getLanguage());
    }

    @Test
    public void testChangeLocale() throws Exception {

        locale = I18nUtil.newLocale("fr_FR");
        encoding = I18n.ISO_8859_1_ENCONDING;
        updateLanguage();
        assertNbLanguages(1);
        updateLanguage();
        assertNbLanguages(1);

        locale = I18nUtil.newLocale("en_GB");
        updateLanguage();
        assertLanguageChanged();
        assertNbLanguages(2);

        locale = I18nUtil.newLocale("en_US");
        updateLanguage();
        assertLanguageChanged();
        assertNbLanguages(3);

        locale = I18nUtil.newLocale("en");
        updateLanguage();
        assertLanguageChanged();
        assertNbLanguages(4);
    }

    protected void assertLanguageChanged() {
        Assert.assertNotSame(language, store.getLanguage());
    }

    /*public void testChangeEncoding() throws Exception {
        locale = I18n.newLocale("fr_FR");
        encoding = I18n.ISO_8859_1_ENCONDING;
        updateLanguage();

        locale = I18n.newLocale("en_GB");
        updateLanguage();

        // language change (from his encoding)
        assertLanguageChanged();
        // 2 language in cache
        assertNbLanguages(2);

        encoding = I18n.UTF_8_ENCONDING;
        updateLanguage();
        // language change (from his encoding)
        assertLanguageChanged();
        // one language in cache
        assertNbLanguages(1);

    }*/

    protected void assertNbLanguages(int i) {
        Assert.assertEquals(i, store.getLanguages().size());
    }

    protected void updateLanguage() {
        language = store == null ? null : store.getLanguage();
        store = I18n.getStore();
        store.setLanguage(locale);
    }

}

