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
package org.nuiton.i18n.plugin.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.Problem;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Parse java source files, whatever their language level is (pattern matching, switch expressions, records,
 * text blocks...), and whatever the JDK running Maven is.
 *
 * @since 4.3.1
 */
public class JavaSourceParser {

    private JavaSourceParser() {
        // helper class
    }

    /**
     * Parse a java source file.
     *
     * If the file has some syntax errors, a warning (with the name of the file) is logged, and the part of the file
     * which was understood is returned.
     *
     * @param file the file to parse (encoded in UTF-8)
     * @param log  the logger
     * @return the content of the file, or empty if nothing could be parsed
     * @throws IOException if the file can not be read
     */
    public static Optional<CompilationUnit> parse(File file, Log log) throws IOException {
        ParserConfiguration configuration = new ParserConfiguration()
                // the most recent syntax (RAW is not usable: it does not support the yield statement)
                .setLanguageLevel(ParserConfiguration.LanguageLevel.BLEEDING_EDGE)
                .setCharacterEncoding(StandardCharsets.UTF_8)
                .setAttributeComments(false);
        // accept any syntax, without checking it against a given java version: this is the job of the compiler
        configuration.getProcessors().clear();

        ParseResult<CompilationUnit> result = new JavaParser(configuration).parse(file);
        if (!result.isSuccessful() && log.isWarnEnabled()) {
            StringBuilder message = new StringBuilder("Some i18n keys may be missing, could not fully parse file " + file);
            for (Problem problem : result.getProblems()) {
                message.append("\n  ").append(problem.getVerboseMessage());
            }
            log.warn(message);
        }
        return result.getResult();
    }

    /**
     * Get the i18n key given by an expression.
     *
     * @param expression the expression
     * @return the key, or empty if the expression is not a simple string literal (or if it is empty, or if it contains
     * some quotes)
     */
    public static Optional<String> getKey(Expression expression) {
        if (!(expression instanceof StringLiteralExpr)) {
            return Optional.empty();
        }
        String key = ((StringLiteralExpr) expression).getValue();
        return key.isEmpty() || key.contains("\"") ? Optional.empty() : Optional.of(key);
    }
}
