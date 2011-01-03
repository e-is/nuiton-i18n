package org.nuiton.i18n.plugin.parser.impl;

import org.apache.commons.logging.LogFactory;
import org.apache.maven.plugin.logging.Log;
import org.nuiton.i18n.plugin.parser.AbstractFileParser;
import org.nuiton.i18n.plugin.parser.AbstractI18nParserMojo;
import org.nuiton.i18n.plugin.parser.FileParser;
import org.nuiton.i18n.plugin.parser.I18nSourceEntry;
import org.nuiton.i18n.plugin.parser.ParserException;
import org.nuiton.i18n.plugin.parser.SourceEntry;
import org.nuiton.io.FileUpdater;
import org.nuiton.io.MirroredFileUpdater;
import org.nuiton.io.SortedProperties;
import org.nuiton.processor.Processor;
import org.nuiton.processor.ProcessorUtil;
import org.nuiton.processor.filters.DefaultFilter;
import org.nuiton.processor.filters.Filter;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;

/**
 * To parse Tapestry templates to detect new I18n keys.
 * <p/>
 * <b>Note: </b> this goal must always be invoked before the {@code process-resources}
 * phase, otherwise all files will be considered as uptodate.
 *
 * @author tchemit <chemit@codelutin.com>
 * @goal parserTapestry
 * @phase generate-resources
 * @since 2.0.2
 */
public class ParserTapestryMojo extends AbstractI18nParserMojo {

    /**
     * Root directory of the default entry.
     *
     * @parameter expression="${i18n.defaultBasedir}" default-value="${basedir}/src/main/webapp"
     */
    protected File defaultBasedir;

    /**
     * Default included files to process (ant-like expression).
     *
     * @parameter expression="${i18n.defaultIncludes}" default-value="**\/*.tml"
     */
    protected String defaultIncludes;

    /**
     * Defines the file name of the getter where to put detected i18n keys
     * while getter phase.
     *
     * @parameter expression="${i18n.outputGetter}" default-value="tapestry.getter"
     * @since 2.0
     */
    protected String outputGetter;

    /**
     * Where to generated temporary processed files.
     *
     * @parameter expression="${i18n.workdir}" default-value="${basedir}/target/i18n-workdir"
     * @since 2.0
     */
    protected File workdir;

    protected MirroredFileUpdater entryUpdater;

    @Override
    public String[] getDefaultIncludes() {
        return new String[]{defaultIncludes};
    }

    @Override
    public String[] getDefaultExcludes() {
        return I18nSourceEntry.EMPTY_STRING_ARRAY;
    }

    @Override
    public File getDefaultBasedir() {
        return defaultBasedir;
    }

    @Override
    protected boolean onEnterEntry(I18nSourceEntry entry) {
        boolean b = super.onEnterEntry(entry);
        if (!b) {

            // no skipped entry
            // keep the file updater
            entryUpdater = (MirroredFileUpdater) entry.getUpdater();
        }
        return b;
    }

    @Override
    public FileUpdater newFileUpdater(SourceEntry entry) {
        return new MirroredFileUpdater("", "", entry.getBasedir(), workdir) {

            @Override
            public File getMirrorFile(File f) {
                String file =
                        f.getAbsolutePath().substring(prefixSourceDirecotory);
                return new File(destinationDirectory + File.separator + file);
            }
        };
    }

    @Override
    @Deprecated
    protected String getKeyModifierStart() {
        return "_\\(\\s*\"";
    }

    @Override
    @Deprecated
    protected String getKeyModifierEnd() {
        return "\"\\s*(\\)|,|\\+|$)";
    }

    @Override
    protected String getOutGetter() {
        return outputGetter;
    }

    @Override
    public FileParser newFileParser() {

        return new TapestryFileParser(getLog(),
                                      getEncoding(),
                                      oldParser,
                                      isShowTouchedFiles()
        );
    }

    protected class TapestryFileParser extends AbstractFileParser {


        public TapestryFileParser(Log log,
                                  String encoding,
                                  SortedProperties oldParser,
                                  boolean showTouchedFiles) {
            super(log, encoding, oldParser, showTouchedFiles);
        }


        protected File prepareFile(File file) throws IOException {

            // clean the jsp to make it xml

            File result = entryUpdater.getMirrorFile(file);
            if (isVerbose()) {
                getLog().info("Will process [" + file + "] to " + result);
            }
            try {
                createDirectoryIfNecessary(result.getParentFile());
            } catch (IOException e) {
                // don't care about it...
            }
            TapestryFileProcessor processor = new TapestryFileProcessor();
            processor.process(file, result, getEncoding());
            return result;
        }

        @Override
        public void parseFile(File file) throws IOException {

            // clean the jsp to make it xml

            File processedFile = prepareFile(file);

            // process file to obtain
            String line = null;
            LineNumberReader lnr = new LineNumberReader(new InputStreamReader(
                    new FileInputStream(processedFile), getEncoding()));
            try {
                while ((line = lnr.readLine()) != null) {
                    parseLine(processedFile, line);
                }
            } catch (Exception e) {
                if (line != null) {
                    getLog().error(
                            "could not parse line (" + lnr.getLineNumber() + ") '"
                            + line + "' of file " + file);
                }
                throw new ParserException(e);
            } finally {
                lnr.close();
            }
        }

        @Override
        public void parseLine(File file, String line) throws IOException {

            String key = line.trim();

            if (key.isEmpty()) {
                // no key detected on this line
                return;
            }

            // one key found in file, so file is marked as touched
            setTouched(true);
            // Found a i18n key, register it.
            if (getLog().isDebugEnabled()) {
                getLog().debug(file.getName() + " detected key = " + key);
            }
            registerKey(key);
        }
    }

    /**
     * To Extract from tapestry template files, i18n keys.
     * <p/>
     * Says :
     * <ul>
     * <li>Keep content of {@code ${message:XXX}</li>
     * <li>Keep content of {@code ${format:XXX}</li>
     * </ul>
     *
     * @author tchemit <chemit@codelutin.com>
     * @since 2.0.2
     */
    public static class TapestryFileProcessor extends Processor {

        public TapestryFileProcessor() {
            setInputFilter(new Filter[]{
                    new RemoveCommentFilter(),
                    new ExtractMessageFilter()
            });
        }

        public void process(File filein,
                            File fileout,
                            String encoding) throws IOException {
            ProcessorUtil.doProcess(this, filein, fileout, encoding);
        }

        /**
         * To remove comments from tapestry template files.
         *
         * @author tchemit <chemit@codelutin.com>
         * @since 2.0.2
         */
        public static class RemoveCommentFilter extends DefaultFilter {

            /** to use log facility, just put in your code: log.info(\"...\"); */
            private static org.apache.commons.logging.Log log = LogFactory.getLog(ExtractMessageFilter.class);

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
         * @since 2.0.2
         */
        public static class ExtractMessageFilter extends DefaultFilter {

            /** to use log facility, just put in your code: log.info(\"...\"); */
            private static org.apache.commons.logging.Log log = LogFactory.getLog(ExtractMessageFilter.class);

            private String header = "$" + "{" + "m" + "e" + "s" + "s" + "a" + "g" + "e" + ":";

            private String footer = "}";

            @Override
            protected String performInFilter(String ch) {
                if (log.isDebugEnabled()) {
                    log.debug("Detected key " + ch);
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
         * To obtain inside of {@code ${format:XXX}} from tapestry template files.
         *
         * @author tchemit <chemit@codelutin.com>
         * @since 2.0.2
         */
        public static class ExtractFormatFilter extends DefaultFilter {

            private String header = "$" + "{" + "f" + "o" + "r" + "m" + "a" + "t" + ":";

            private String footer = "}";

            @Override
            protected String performInFilter(String ch) {
                return ch + "\n";
            }

            @Override
            protected String performOutFilter(String ch) {
                return "";
            }

            protected String getHeader() {
                return header;
            }

            protected String getFooter() {
                return footer;
            }
        }
    }
}
