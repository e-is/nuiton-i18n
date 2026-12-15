/*
 * #%L
 * I18n :: Maven Plugin
 * %%
 * Copyright (C) 2007 - 2026 Code Lutin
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

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import org.apache.commons.io.FileUtils;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.nuiton.i18n.plugin.parser.AbstractFileParser;
import org.nuiton.i18n.plugin.parser.AbstractI18nParserMojo;
import org.nuiton.i18n.plugin.parser.FileParser;
import org.nuiton.i18n.plugin.parser.I18nSourceEntry;
import org.nuiton.i18n.plugin.parser.JavaSourceParser;
import org.nuiton.i18n.plugin.parser.ParserException;
import org.nuiton.i18n.plugin.parser.SourceEntry;
import org.nuiton.io.FileUpdater;
import org.nuiton.io.FileUpdaterHelper;
import org.nuiton.io.SortedProperties;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * To parse java files to detect new i18n keys.
 *
 * <b>Note: </b> this goal must always be invoked before the {@code process-resources}
 * phase, otherwise all files will be considered as uptodate.
 *
 * @author Julien Ruchaud - ruchaud@codelutin.com
 * @author Tony Chemit - chemit@codelutin.com
 */
@Mojo(name = "parserJava", defaultPhase = LifecyclePhase.GENERATE_RESOURCES)
public class ParserJavaMojo extends AbstractI18nParserMojo {

    public static final String DEFAULT_INCLUDES = "**/*.java";

    /** Root directory of the default entry. */
    @Parameter(property = "i18n.defaultBasedir", defaultValue = "${basedir}/src/main/java")
    protected File defaultBasedir;

    /**
     * Default included files to process (ant-like expression).
     *
     * <strong>Note:</strong> default value is **\/*.java
     */
    @Parameter(property = "i18n.defaultIncludes", defaultValue = DEFAULT_INCLUDES, required = true)
    protected String defaultIncludes;

    /**
     * Defines the file name of the getter where to put detected i18n keys
     * while getter phase.
     *
     * @since 2.0
     */
    @Parameter(property = "i18n.outputGetter", defaultValue = "java.getter")
    protected String outputGetter;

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
    public FileUpdater newFileUpdater(SourceEntry entry) {
        return FileUpdaterHelper.newJavaFileUpdater(entry.getBasedir(), cp);
    }

    @Override
    protected String getOutGetter() {
        return outputGetter;
    }

    @Override
    public FileParser newFileParser(Pattern acceptPattern) {

        return new JavaFileParser(getLog(),
                                  encoding,
                                  oldParser,
                                  acceptPattern,
                                  isShowTouchedFiles()
        );
    }

    protected static class JavaFileParser extends AbstractFileParser {

        /** Classes (as written in the code) of the i18n methods, when they are not statically imported. */
        private static final Set<String> I18N_CLASSES = new HashSet<>(Arrays.asList("I18n", "org.nuiton.i18n.I18n"));

        public JavaFileParser(Log log,
                              String encoding,
                              SortedProperties oldParser,
                              Pattern acceptKeyPattern,
                              boolean showTouchedFiles) {
            super(log, encoding, oldParser, acceptKeyPattern, showTouchedFiles);
        }

        @Override
        public void parseFile(File file) throws IOException {

            // load content
            String content = FileUtils.readFileToString(file, "UTF-8");

            // quick check if there is a org.nuiton.i18n.I18n match in content to avoid a costy parsing
            if (content.contains("org.nuiton.i18n.I18n")) {

                try {
                    Optional<CompilationUnit> compilationUnit = JavaSourceParser.parse(file, getLog());
                    compilationUnit.ifPresent(unit -> unit.walk(MethodCallExpr.class, call -> parseMethodCall(file, call)));
                } catch (RuntimeException e) {
                    throw new ParserException(e);
                }

            }
        }

        @Override
        public void parseLine(File file, String line) throws IOException {
        }

        /**
         * Register the key of a method call, if this is a call to {@code n("key")}, {@code t("key", ...)} or
         * {@code l(locale, "key", ...)}.
         */
        private void parseMethodCall(File file, MethodCallExpr call) {

            int keyIndex;
            switch (call.getNameAsString()) {
                case "n":
                case "t":
                    keyIndex = 0;
                    break;
                case "l":
                    keyIndex = 1;
                    break;
                default:
                    return;
            }

            if (!isI18nScope(call)) {
                return;
            }

            NodeList<Expression> arguments = call.getArguments();
            if (arguments.size() <= keyIndex) {
                return;
            }
            JavaSourceParser.getKey(arguments.get(keyIndex)).ifPresent(key -> {
                if (getLog().isDebugEnabled()) {
                    getLog().debug(file.getName() + " detected key = " + key);
                }
                registerKey(key);
            });
        }

        /** Is the method called without scope (static import), or on the class I18n ? */
        private boolean isI18nScope(MethodCallExpr call) {
            Optional<Expression> scope = call.getScope();
            if (!scope.isPresent()) {
                return true;
            }
            Expression expression = scope.get();
            return (expression.isNameExpr() || expression.isFieldAccessExpr())
                   && I18N_CLASSES.contains(expression.toString());
        }
    }
}
