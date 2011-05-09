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
