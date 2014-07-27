package org.nuiton.i18n.plugin;

import org.nuiton.plugin.PluginHelper;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

/**
 * Place here some useful methods.
 *
 * Created on 7/27/14.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 3.3
 */
public class I18nUtil {
    /**
     * @param root       le repertoire ou sont stockes les fichiers i18n
     * @param artifactId le nom de l'artifact
     * @param locale     le nom de la locale (peut-être nulle)
     * @param create     {@code true} pour creer le fichier si non present
     * @return le fichier i18n
     * @throws IOException si probleme lors de la creation du fichier
     */
    public static File getI18nFile(File root,
                            String artifactId,
                            Locale locale,
                            boolean create) throws IOException {
        String path = root.getAbsolutePath() + File.separatorChar + artifactId;
        if (locale != null) {
            path += "_" + locale.toString();
        }
        path += ".properties";
        File file = new File(path);
        if (create && !file.exists()) {
            PluginHelper.createNewFile(file);
        }
        return file;
    }
}
