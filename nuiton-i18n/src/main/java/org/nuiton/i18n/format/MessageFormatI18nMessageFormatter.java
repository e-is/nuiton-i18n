package org.nuiton.i18n.format;

import java.text.MessageFormat;
import java.util.Locale;

/**
 * Implementation of {@link I18nMessageFormatter} based on
 * {@link MessageFormat} syntax.
 * <p/>
 * <strong>Note:</strong> A formatter will always be used even if there is no
 * parameters in translation. As {@link MessageFormat} requires to espece
 * quotes, we need to do this for every translation with or without parameters.
 *
 * @see MessageFormat
 * @since 2.4
 */
public class MessageFormatI18nMessageFormatter implements I18nMessageFormatter {

    @Override
    public String format(Locale locale, String message, Object... args) {
        MessageFormat formatter = new MessageFormat(message, locale);
        return formatter.format(args);
    }
}
