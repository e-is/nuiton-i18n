package org.nuiton.i18n.format;

import java.util.Formatter;
import java.util.Locale;

/**
 * Implementation of {@link I18nMessageFormatter} based on {@link Formatter}
 * syntax.
 * <p/>
 * <strong>Note: </strong> This is the default message formatter used by
 * i18n system.
 *
 * @see Formatter
 * @see String#format(Locale, String, Object...)
 * @since 2.4
 */
public class StringFormatI18nMessageFormatter implements I18nMessageFormatter {

    @Override
    public String format(Locale locale, String message, Object... args) {
        String result;

        if (args.length == 0) {

            // keep the same behavior than before version 2.3 : no format will
            // be done if no arguments are present
            result = message;
        } else {

            // do format with given locale, message and arguments
            result = String.format(locale, message, args);
        }
        return result;
    }
}
