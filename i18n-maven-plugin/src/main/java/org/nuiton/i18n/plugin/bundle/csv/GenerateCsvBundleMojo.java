package org.nuiton.i18n.plugin.bundle.csv;

import org.apache.commons.lang3.StringUtils;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.nuiton.csv.Export;
import org.nuiton.io.SortedProperties;

import java.io.File;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * To generate a csv file from the full bundle of the module.
 * <p/>
 * The csv file will have a first column with i18n keys, and a
 * column for each locale defined in {@link #locales}.
 * <p/>
 * Created on 7/26/14.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 3.3
 */
@Mojo(name = "generate-csv-bundle",
      defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
      requiresProject = true,
      requiresDependencyResolution = ResolutionScope.RUNTIME)
public class GenerateCsvBundleMojo extends AbstractCsvBundleMojo {

    /**
     * Name of the bundle to generate.
     *
     * @since 1.0.2
     */
    @Parameter(property = "i18n.bundleOutputName", defaultValue = "${project.artifactId}-i18n", required = true)
    protected String bundleOutputName;

    /**
     * Encoding used to load any i18n property files.
     * <p/>
     * If not defined, will use the {@link #encoding} parameter.
     *
     * @since 2.4
     */
    @Parameter(property = "i18n.bundleInputEncoding")
    protected String bundleInputEncoding;

    /**
     * Encoding used to write any i18n property files.
     * <p/>
     * If not defined, will use the {@link #encoding} parameter.
     *
     * @since 2.4
     */
    @Parameter(property = "i18n.bundleOutputEncoding")
    protected String bundleOutputEncoding;

    /**
     * Root directory where to generate aggregated bundles (this directory will
     * be added as resources of the project).
     *
     * @since 1.0.0
     */
    @Parameter(property = "i18n.bundleOutputDir", defaultValue = "${project.build.directory}/generated-sources/resources", required = true)
    protected File bundleOutputDir;

    /**
     * Package name  of the generate aggregated bundles.
     * <p/>
     * <strong>Note:</strong> By default we use the <code>META-INF</code> package
     * since it is the favorite package of <code>I18n</code> runtime initializer.
     * <p/>
     * The package name is dotted as it will be stored as folder like in Java
     * language.
     * <p/>
     * Example :
     * <pre>
     *     package name : foo.bar
     *     directory    : foo/bar
     * </pre>
     *
     * @since 2.3.2
     */
    @Parameter(property = "i18n.bundleOutputPackage", defaultValue = "META-INF", required = true)
    protected String bundleOutputPackage;

    /**
     * To add the generated csv file in the classpath.
     *
     * @since 3.3
     */
    @Parameter(property = "i18n.addInClassPath", defaultValue = "true")
    protected boolean addInClassPath;

    /**
     * The definitive directory where to generate the bundles (includes the
     * package of bundle).
     *
     * @since 2.3.2
     */
    protected File outputFolder;

    @Override
    public void init() throws Exception {
        super.init();

        // get the definitive folder where to generate bundles (including
        // bundle package)

        outputFolder = getBundleOutputFolder();

        if (isVerbose()) {
            getLog().info("Will generates bundles in " + outputFolder);
        }
        createDirectoryIfNecessary(outputFolder);

        if (StringUtils.isEmpty(bundleInputEncoding)) {

            // use the default encoding
            bundleInputEncoding = getEncoding();
            if (getLog().isDebugEnabled()) {
                getLog().debug("Use as input encoding the default one : " +
                               bundleInputEncoding);
            }
        }

        if (StringUtils.isEmpty(bundleOutputEncoding)) {

            // use the default encoding
            bundleOutputEncoding = getEncoding();

            if (getLog().isDebugEnabled()) {
                getLog().debug("Use as output encoding the default one : " +
                               bundleOutputEncoding);
            }
        }

        if (addInClassPath) {

            if (isVerbose()) {
                getLog().info("Will add **/*.csv in classpath");
            }
            addResourceDir(bundleOutputDir, "**/*.csv");
        }
    }

    @Override
    protected void doAction() throws Exception {

        if (!silent) {
            getLog().info("config - locales          : " + Arrays.toString(locales));
            getLog().info("config - bundle dir       : " + outputFolder);
            getLog().info("config - bundle name      : " + bundleOutputName);
            getLog().info("config - csv separator    : " + bundleCsvSeparator);
            getLog().info("config - csv file         : " + bundleCsvFile);
            getLog().info("config - input  encoding  : " + bundleInputEncoding);
            getLog().info("config - output encoding  : " + bundleOutputEncoding);
        }

        // fill rows to export

        Map<String, I18nBundleModelRow> rowsByKey = new TreeMap<String, I18nBundleModelRow>();

        for (Locale locale : locales) {

            File bundleFile = getI18nFile(outputFolder,
                                          bundleOutputName,
                                          locale,
                                          false
            );

            SortedProperties properties = new SortedProperties(bundleOutputEncoding);
            properties.load(bundleFile);

            for (Object o : properties.keySet()) {
                String key = (String) o;
                I18nBundleModelRow row = rowsByKey.get(key);
                if (row == null) {
                    row = new I18nBundleModelRow();
                    row.setKey(key);
                    rowsByKey.put(key, row);
                }
                row.setLocaleValue(locale, (String) properties.get(o));
            }
        }

        List<I18nBundleModelRow> rows = new LinkedList<I18nBundleModelRow>(rowsByKey.values());
        if (!isSilent()) {

            getLog().info(String.format("Found %d translations.", rows.size()));
        }

        // do the export

        if (!bundleCsvFile.exists()) {
            createNewFile(bundleCsvFile);
        }

        if (!isSilent()) {
            getLog().info("Generate csv bundle file at " + bundleCsvFile);
        }

        I18nBundleModel exportModel = new I18nBundleModel(bundleCsvSeparator, locales);

        Export.exportToFile(exportModel, rows, bundleCsvFile, Charset.forName(encoding));

    }


    protected File getBundleOutputFolder() {
        File result = bundleOutputDir;
        if (StringUtils.isNotEmpty(bundleOutputPackage)) {
            String[] paths = bundleOutputPackage.split("\\.");
            for (String path : paths) {
                result = new File(result, path);
            }
        }
        return result;
    }
}
