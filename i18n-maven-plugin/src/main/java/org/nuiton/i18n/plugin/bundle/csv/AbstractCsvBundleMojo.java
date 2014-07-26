package org.nuiton.i18n.plugin.bundle.csv;

import org.apache.maven.plugins.annotations.Parameter;
import org.nuiton.i18n.plugin.AbstractI18nMojo;

import java.io.File;

/**
 * Created on 7/26/14.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 3.3
 */
public abstract class AbstractCsvBundleMojo extends AbstractI18nMojo {

    /**
     * Location of the csv file to split.
     *
     * @since 3.3
     */
    @Parameter(property = "i18n.bundleCsvFile",
               defaultValue = "${basedir}/target/${project.artifactId}-i18n.csv")
    protected File bundleCsvFile;

    /**
     * Char separator in the csv bundle file.
     *
     * @since 3.3
     */
    @Parameter(property = "i18n.bundleCsvSeparator", defaultValue = "\t")
    protected char bundleCsvSeparator;

}
