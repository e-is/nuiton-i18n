/**
 * *##% Nuiton I18n Editor
 * Copyright (C) 2008 - 2009 CodeLutin
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>. ##%*
 */
package org.nuiton.i18n.editor.project;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.ServiceLoader;
import java.util.Set;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;

/**
 * L'usine de projets.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @see I18nProject
 * @see I18nProjectProvider
 */
public class I18nProjectFactory {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    private static final Log log = LogFactory.getLog(I18nProjectFactory.class);
    /** le cache des provideurs de projet. */
    protected static Set<I18nProjectProvider<?>> providers;

    /**
     * Creer un projet a partir d'un dictionnaire de parametres.
     * 
     * @param <P> le type de projet
     * @param projectClass le type de la classe
     * @param params le dictionnaire des paramètres pour créer le projet
     * @return le projet instancie mais non ouvert.
     */
    public static <P extends I18nProject> P newProject(Class<P> projectClass, Map<String, Object> params) {
        I18nProjectProvider<P> provider = getProvider(projectClass);
        if (provider == null) {
            throw new IllegalArgumentException("could not provider for " + projectClass);
        }
        P result = provider.newProject(params);
        return result;
    }

    /**
     * Creer un projet a partir de l'ui de creation de projet.
     *
     * @param <P> le type du projet
     * @param projectClass le type du projet
     * @param model le model de l'ui de creation de projet
     * @return le projet instantie mais non ouvert
     */
    public static <P extends I18nProject> P newProject(Class<P> projectClass, ProjectUIModel model) {

        I18nProjectProvider<P> provider = getProvider(projectClass);
        if (provider == null) {
            throw new IllegalArgumentException("could not provider for " + projectClass);
        }
        P result = provider.newProject(model);
        return result;
    }

    /**
     * Creer un projet a partir d'un fichier de definition de projet.
     *
     * @param <P> le type du projet
     * @param projectFile le fichier contenant la definition du projet
     * @return le projet instantie mais non ouvert.
     */
    public static <P extends I18nProject> P newProject(File projectFile) {

        FileInputStream stream = null;
        try {
            Properties p = new Properties();
            stream = new FileInputStream(projectFile);
            try {
                p.load(stream);
            } finally {
                stream.close();
            }

            String tmp = p.getProperty(AbstractI18nProjectProvider.CLASS_PARAMETER);
            Class<? extends I18nProject> projectClass = (Class<? extends I18nProject>) Class.forName(tmp);

            I18nProjectProvider<P> provider = (I18nProjectProvider<P>) getProvider(projectClass);
            if (provider == null) {
                throw new IllegalArgumentException("could not provider for " + projectClass);
            }
            // validate definition
            provider.validateDefinition(p);
            // instanciate safe project
            P result = provider.newProject(p);
            result.setStoreFile(projectFile);
            return result;

        } catch (Exception ex) {
            throw new RuntimeException("could not load project for reason " + ex.getMessage(), ex);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ex) {
                    throw new RuntimeException("could not close project for reason " + ex.getMessage(), ex);
                }
            }
        }


    }

    /**
     * Recupere l'ensemble des provideurs de projet connus par le systeme.
     *
     * Note: pour ajouter de nouveaux types de projet, on utilise la mecanique
     * de chargement de service de la jdk {@link ServiceLoader}.
     *
     * @return l'ensemble des provideurs de projet connus par le systeme.
     *
     */
    public static Set<I18nProjectProvider<?>> getProviders() {
        if (providers == null) {
            synchronized (I18nProjectProvider.class) {
                discoverProviders();
            }
        }
        return providers;
    }

    /**
     * Recupere le provideur d'un type de projet donne.
     * 
     * @param <P> le type de projet
     * @param projectClass le type de projet
     * @return le provideur pour le le type de projet donne, ou <code>null</code>
     * si aucun provideur ne prend en charge ce type de projet.
     */
    public static <P extends I18nProject> I18nProjectProvider<P> getProvider(Class<P> projectClass) {

        for (I18nProjectProvider<?> p : getProviders()) {
            if (projectClass.equals(p.getType())) {
                return (I18nProjectProvider<P>) p;
            }
        }
        return null;
    }

    /**
     * Decouvrer les provideurs de projet via la mecanique {@link ServiceLoader}
     * de la jdk
     */
    protected static void discoverProviders() {
        if (providers == null) {
            providers = new HashSet<I18nProjectProvider<?>>();
        } else {
            providers.clear();
        }
        for (I18nProjectProvider<?> p : ServiceLoader.load(I18nProjectProvider.class)) {
            log.info("loaded " + p);
            providers.add(p);
        }
    }
}
