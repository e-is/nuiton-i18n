package org.nuiton.i18n.plugin.parser;

import org.apache.maven.plugin.logging.Log;
import org.nuiton.io.SortedProperties;

/**
 * Shared configuration for a parser mojo.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 1.2
 */
public interface I18nParserConfiguration {

    boolean isVerbose();

    boolean isSilent();

    boolean isShowTouchedFiles();

    Log getLog();

    SortedProperties getResult();
}
