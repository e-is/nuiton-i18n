package org.nuiton.i18n.plugin.bundle;

import org.nuiton.i18n.I18nFormatter;

/**
 * Used to convert from a {@link I18nFormatter} syntax to an other.
 * <p/>
 * Created: 05/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 *         $Id$
 * @since 2.4
 */
public interface BundleFormatConverter {

    /**
     * Convert format syntax to an other from {@code value}.
     *
     * @param value Message with some format placeholders to convert
     * @return the message with other format syntax
     */
    String convert(String value);

}
