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
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.processor.Processor;
import org.nuiton.processor.ProcessorUtil;
import org.nuiton.processor.filters.DefaultFilter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Helper of processor api.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 2.0
 */
public class ProcessorHelper extends ProcessorUtil {

    /** Logger */
    private static final Log log = LogFactory.getLog(ProcessorHelper.class);

    /**
     * Abstract processor to be used with some smooth logic...
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public abstract static class AbstractParserProcessor extends Processor {

        protected boolean verbose;

        public void setVerbose(boolean verbose) {
            this.verbose = verbose;
        }

        public abstract void process(File filein,
                                     File fileout,
                                     String encoding) throws IOException;

        protected void removefragments(FragmentRemover filter,
                                       File filein,
                                       File fileout,
                                       String encoding,
                                       boolean verbose) throws IOException {

            filter.setVerbose(verbose || log.isDebugEnabled());
            setInputFilter(filter);
            doProcess(this, filein, fileout, encoding);
        }

        public void extractKeys(KeyExtractor filter,
                                File filein,
                                String encoding,
                                boolean verbose,
                                Set<String> result) throws IOException {

            filter.setVerbose(verbose);
            setInputFilter(filter);
            InputStream in = new FileInputStream(filein);

            try {
                OutputStream out = new ByteArrayOutputStream();
                try {
                    doProcess(this, in, out, encoding);
                    String lines = out.toString();
                    for (String line : lines.split("\n")) {
                        String key = line.trim();
                        if (StringUtils.isNotBlank(key)) {
                            result.add(key);
                        }
                    }
                } finally {
                    out.close();
                }
            } finally {
                in.close();
            }
        }

        public void saveKeysToFile(File fileout,
                                   Set<String> keys) throws IOException {
            StringBuilder buffer = new StringBuilder();
            List<String> sortedKeys = new ArrayList<String>(keys);
            Collections.sort(sortedKeys);

            for (String key : keys) {
                buffer.append(key).append("\n");
            }
            FileUtils.writeStringToFile(fileout, buffer.toString());
        }
    }

    /**
     * To extract all content inside the header and footer.
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public static class KeyExtractor extends DefaultFilter {

        /** Logger. */
        static protected final Log log =
                LogFactory.getLog(KeyExtractor.class);

        protected String header;

        protected String footer;

        protected boolean verbose;

        public KeyExtractor(String header, String footer) {
            this.header = header;
            this.footer = footer;
        }

        public void setVerbose(boolean verbose) {
            this.verbose = verbose;
        }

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

        @Override
        protected String getHeader() {
            return header;
        }

        @Override
        protected String getFooter() {
            return footer;
        }
    }

    /**
     * To remove all content inside the header and footer.
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.1
     */
    public static class FragmentRemover extends DefaultFilter {

        /** Logger. */
        static private final Log log =
                LogFactory.getLog(FragmentRemover.class);

        protected String header;

        protected String footer;

        protected boolean verbose;

        public FragmentRemover(String header, String footer) {
            this.header = header;
            this.footer = footer;
        }

        public void setVerbose(boolean verbose) {
            this.verbose = verbose;
        }

        @Override
        protected String performInFilter(String ch) {
            if (verbose) {
                log.info("Will remove " + ch);
            }
            return EMPTY_STRING;
        }

        @Override
        protected String performOutFilter(String ch) {
            return ch;
        }

        @Override
        protected String getHeader() {
            return header;
        }

        @Override
        protected String getFooter() {
            return footer;
        }
    }

    /**
     * Launch the process of the given {@code processor} to the given streams.
     *
     * @param processor the processor to launch
     * @param in        the input file
     * @param out       the output file
     * @param encoding  encoding to use to read and write files.
     * @throws IOException if any problems while processing file
     * @since 2.1 remove this when will use processor >= 1.1
     */
    public static void doProcess(Processor processor,
                                 InputStream in,
                                 OutputStream out,
                                 String encoding) throws IOException {
        InputStreamReader input = new InputStreamReader(in, encoding);
        try {
            OutputStreamWriter output = new OutputStreamWriter(out, encoding);
            try {
                processor.process(input, output);
            } catch (IOException eee) {
                if (log.isErrorEnabled()) {
                    log.error(
                            "Error while processing file " + in + " to " + out +
                            " with processor " + processor, eee);
                }
                throw eee;
            } finally {
                output.close();
            }
        } finally {
            input.close();
        }
    }


}
