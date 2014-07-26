package org.nuiton.i18n.plugin.bundle.csv;

import com.google.common.collect.Lists;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.nuiton.csv.Import;
import org.nuiton.io.SortedProperties;

import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Locale;

/**
 * To merge back from a csv bundle to a module i18n bundle files.
 * <p/>
 * Created on 7/26/14.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 3.3
 */
@Mojo(name = "merge-back-csv-bundle",
      defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
      requiresProject = true,
      requiresDependencyResolution = ResolutionScope.RUNTIME)
public class MergeBackCsvBundleMojo extends AbstractCsvBundleMojo {

    /**
     * To accept to add new keys in the original i18n bundle.
     * <p/>
     * The option is {@code false} by default, since merging operation should not add any new keys.
     *
     * @since 3.3
     */
    @Parameter(property = "i18n.mergeNewKeys", defaultValue = "false")
    protected boolean mergeNewKeys;

    @Override
    protected void doAction() throws Exception {

        if (!silent) {
            getLog().info("config - locales         : " + Arrays.toString(locales));
            getLog().info("config - csv separator   : " + bundleCsvSeparator);
            getLog().info("config - csv file        : " + bundleCsvFile);
            getLog().info("config - merge directory : " + src);

        }

        // load i18n csv file

        LinkedList<I18nBundleModelRow> rows;

        I18nBundleModel importModel = new I18nBundleModel(bundleCsvSeparator, locales);
        FileInputStream inputStream = FileUtils.openInputStream(bundleCsvFile);
        Import<I18nBundleModelRow> newImport;
        try {
            newImport = Import.newImport(importModel, inputStream);

            rows = Lists.newLinkedList(newImport);
            inputStream.close();
            newImport.close();
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        // start the merge

        for (Locale locale : locales) {

            File bundleFile = getI18nFile(src,
                                          artifactId,
                                          locale,
                                          false);

            SortedProperties properties = new SortedProperties(encoding);

            // load old values
            properties.load(bundleFile, encoding);

            // push back values from csv file
            for (I18nBundleModelRow row : rows) {

                String key = row.getKey();

                boolean keyIsPresent = properties.containsKey(key);
                if (mergeNewKeys || keyIsPresent) {

                    properties.put(key, row.getLocaleValue(locale));
                }

            }

            if (!isSilent()) {
                getLog().info(String.format("Merge locale bundle %s in %s", locale, bundleFile));
            }

            properties.store(bundleFile);

        }

    }

}
