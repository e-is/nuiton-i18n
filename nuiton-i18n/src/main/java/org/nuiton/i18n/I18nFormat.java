package org.nuiton.i18n;

import java.text.MessageFormat;
import java.util.Formatter;
import java.util.Locale;

/**
 * Enum implementation for {@link I18nFormatter}. Provides basic formatter
 * such as {@link #STRING_FORMAT} and {@link #MESSAGE_FORMAT}.
 * <p/>
 * Created: 05/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 *         $Id$
 * @since 2.4
 */
public enum I18nFormat implements I18nFormatter {

    /**
     * Implementation based on printf syntax.
     *
     * @see Formatter
     * @see String#format(Locale, String, Object...)
     */
    STRING_FORMAT {

        @Override
        public String format(Locale locale, String message, Object... args) {
            return String.format(locale, message, args);
        }
    },

    /**
     * Implementation based on {@link MessageFormat} syntax.
     */
    MESSAGE_FORMAT {

        @Override
        public String format(Locale locale, String message, Object... args) {
            MessageFormat formatter = new MessageFormat(message, locale);
            return formatter.format(args);
        }
    };

}
