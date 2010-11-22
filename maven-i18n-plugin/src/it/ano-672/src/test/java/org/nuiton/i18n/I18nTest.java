/*
 * #%L
 * I18n :: Maven Plugin
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2007 - 2010 CodeLutin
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
