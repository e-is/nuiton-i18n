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

import java.util.Locale;

/**
 * Formatter to use at runtime when message need to be translated with args.
 * <p/>
 * Created: 05/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 * @see I18nFormat
 * $Id$
 * @since 2.4
 */
public interface I18nFormatter {

    /**
     * Format a given {@code message} with {@code locale} and {@code args}.
     * The purpose is to replace placeholders in {@code message} with {@code args}
     * value. This could depends on {@code locale} for date purpose for example.
     *
     * @param locale Locale to use for formatting (number, date, ...)
     * @param message Message to format (that contains placeholders)
     * @param args Object array to use in formatting the message
     * @return the formatted message
     */
    String format(Locale locale, String message, Object... args);

}
