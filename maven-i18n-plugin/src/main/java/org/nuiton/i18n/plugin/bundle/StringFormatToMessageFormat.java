/*
 * #%L
 * I18n :: Maven Plugin
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2007 - 2011 CodeLutin, Tony chemit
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
package org.nuiton.i18n.plugin.bundle;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.text.MessageFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converter used to change printf args syntax by {@link MessageFormat} syntax.
 * <p/>
 * Created: 05/05/11
 *
 * @author fdesbois <desbois@codelutin.com>
 * @author tchemit <chemit@codelutin.com>
 * @plexus.component role="org.nuiton.i18n.plugin.bundle.BundleFormatConverter" role-hint="toMessageFormat"
 * @since 2.4
 */
public class StringFormatToMessageFormat implements BundleFormatConverter {

    private static final Log log =
            LogFactory.getLog(StringFormatToMessageFormat.class);

    protected static Pattern PATTERN = Pattern.compile("%\\$?(\\d?)[^\\s']*");

    @Override
    public String convert(String value) {

        String result;

        Matcher matcher = PATTERN.matcher(value);
        boolean matches = matcher.find();

        if (log.isDebugEnabled()) {
            log.debug("> value : " + value + " _ matches ? " + matches);
        }

        if (matches) {

            // Reset done, because of first find()
            matcher.reset();

            StringBuffer sb = new StringBuffer();
            int i = 0;

            while (matcher.find()) {

                if (log.isDebugEnabled()) {
                    log.debug("> match group : " + matcher.group(0));
                    log.debug("> match group for number : " + matcher.group(1));
                }

                String argNumber = matcher.group(1);

                int nb;

                if (StringUtils.isNotEmpty(argNumber)) {

                    // there is a arg position number, so must use the -1 value
                    nb = Integer.parseInt(argNumber) - 1;
                } else {

                    // use the current argument position value
                    nb = i;
                }

//                int nb = i;
//                // Group 1 is the arg number, for MessageFormat it starts from 0
//                // compare to printf that starts from 1
//                if (!"".equals(matcher.group(1))) {
//                    nb = Integer.parseInt(matcher.group(1)) - 1;
//                }

                // Append replacement for current occurence
                matcher.appendReplacement(sb, "\\{" + nb + "\\}");
                i++;
            }
            // Append last chars from input String
            matcher.appendTail(sb);
            result = sb.toString();

            if (log.isDebugEnabled()) {
                log.debug("Result : " + result);
            }

//            result = escapeQuoteChar(result);

        } else {

            // there is no argument in incoming string value
            result = value;
        }

        result = escapeQuoteChar(result);

        return result;
    }

    /**
     * Escape ' char with '', needed by {@link MessageFormat}.
     *
     * @param value Message that contains '
     * @return the message with ' escaped
     */
    protected String escapeQuoteChar(String value) {

        // Replace ' by ''
        String result = value.replaceAll("'", "''");
//        String result = value.replaceAll("([^'])'([^'])", "$1''$2");

        // Manage ' as last char
//        result = result.replaceFirst("([^'])'$", "$1''");

        // Manage ' as first char
//        result = result.replaceFirst("^'([^'])", "''$1");

        if (log.isDebugEnabled()) {
            log.debug("Result with ' escape : " + result);
        }

        return result;
    }

}
