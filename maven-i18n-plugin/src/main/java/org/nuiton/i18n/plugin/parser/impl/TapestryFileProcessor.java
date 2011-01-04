/*
 * #%L
 * I18n :: Maven Plugin
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2011 CodeLutin, Tony Chemit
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
package org.nuiton.i18n.plugin.parser.impl;

import org.apache.commons.io.FileUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.processor.Processor;
import org.nuiton.processor.ProcessorUtil;
import org.nuiton.processor.filters.DefaultFilter;
import org.nuiton.processor.filters.Filter;

import java.io.File;
import java.io.IOException;

/**
 * To Extract i18n keys from tapestry template files.
 * <p/>
 * Says :
 * <ul>
 * <li>Remove all xml comments</li>
 * <li>Keep content of {@code ${message:XXX}}</li>
 * <li>Keep content of {@code ${format:XXX}}}</li>
 * </ul>
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 2.1
 */
public class TapestryFileProcessor extends Processor {

    /** Logger. */
    static private final Log log =
            LogFactory.getLog(TapestryFileProcessor.class);

    protected boolean verbose;

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public void process(File filein,
                        File fileout,
                        String encoding) throws IOException {
        File fileTemp1 = new File(fileout.getAbsolutePath() + "~-message");
        setInputFilter(new Filter[]{
                new RemoveCommentFilter(),
                new ExtractMessageFilter()
        });
        ProcessorUtil.doProcess(this, filein, fileTemp1, encoding);

        File fileTemp2 = new File(fileout.getAbsolutePath() + "~-format");

        setInputFilter(new Filter[]{
                new RemoveCommentFilter(),
                new ExtractFormatFilter()
        });
        ProcessorUtil.doProcess(this, filein, fileTemp2, encoding);

        String tmp1 = FileUtils.readFileToString(fileTemp1).trim();
        String tmp2 = FileUtils.readFileToString(fileTemp2).trim();
        if (log.isDebugEnabled()) {
            log.debug("Keys from message:\n" + tmp1);
            log.debug("Keys from format:\n" + tmp2);
        }
        FileUtils.writeStringToFile(fileout, tmp1 + "\n" + tmp2);
    }

    /**
     * To remove comments from tapestry template files.
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public class RemoveCommentFilter extends DefaultFilter {

        private String header = "<" + "!" + "-" + "-";

        private String footer = "-" + "-" + ">";

        @Override
        protected String performInFilter(String ch) {
            return EMPTY_STRING;
        }

        @Override
        protected String performOutFilter(String ch) {
            return ch;
        }

        protected String getHeader() {
            return header;
        }

        protected String getFooter() {
            return footer;
        }
    }

    /**
     * To obtain inside of {@code ${message:XXX}} from tapestry template files.
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public class ExtractMessageFilter extends DefaultFilter {

        private String header = "$" + "{" + "m" + "e" + "s" + "s" + "a" + "g" + "e" + ":";

        private String footer = "}";

        @Override
        protected String performInFilter(String ch) {
            if (verbose) {
                log.info("Detected key " + ch);
            }
            return ch + "\n";
        }

        @Override
        protected String performOutFilter(String ch) {
            return EMPTY_STRING;
        }

        protected String getHeader() {
            return header;
        }

        protected String getFooter() {
            return footer;
        }
    }

    /**
     * To obtain {@code XXX} data {@code ${format:XXX=YYY}} from tapestry template files.
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public class ExtractFormatFilter extends DefaultFilter {

        private String header = "$" + "{" + "f" + "o" + "r" + "m" + "a" + "t" + ":";

        private String footer = "}";

        @Override
        protected String performInFilter(String ch) {
            int i = ch.indexOf('=');
            if (verbose) {
                log.info("Detected key " + ch);
            }
            if (i == -1) {
                return "";
            }
            return ch.substring(0, i) + "\n";
        }

        @Override
        protected String performOutFilter(String ch) {
            return EMPTY_STRING;
        }

        protected String getHeader() {
            return header;
        }

        protected String getFooter() {
            return footer;
        }
    }
}
