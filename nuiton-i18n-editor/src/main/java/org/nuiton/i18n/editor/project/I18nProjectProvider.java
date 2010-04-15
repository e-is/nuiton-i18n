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

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;

/**
 * Le contrat d'un provider du projet.
 * 
 * @param <P> le type de projet connu par le provider.
 * @author tchemit <chemit@codelutin.com>
 */
public interface I18nProjectProvider<P extends I18nProject> {

    /**
     *
     * @return le type du projet
     */
    Class<P> getType();

    /**
     * 
     * @return le label du type de projet
     */
    String getLabel();

    /**
     * 
     * @return la description de ce type de projet
     */
    String getDescription();

    /**
     *
     * @return le dictionnaire des paramètres autorisés pour ce type de projet
     */
    Map<String, Class<?>> getAuthorizedParameters();

    P newProject();
    /**
     *
     * @param params les paramètres pour instancier le projet
     * @return le projet instancié (mais non chargé?)
     */
    P newProject(Map<String, Object> params);

    /**
     *
     * @param model le model d'ui
     * @return le projet instancié (mais non chargé?)
     */
    P newProject(ProjectUIModel model);

    /**
     *
     * @param properties le model d'ui
     * @return le projet instancié (mais non chargé?)
     */
    P newProject(Properties properties);

    /**
     * Decouvre et retourne tous les fichiers de traductions disponibles a
     * partir du modele de cration de projet.
     * 
     * @param model le modele a utiliser
     * @return la liste des urls des fichiers de traductions trouves a partir
     * du modele.
     * @throws IOException pour toute erreur
     */
    List<URL> detectBundles(ProjectUIModel model) throws IOException;

    /**
     * 
     * @return le type de l'ui pour configurer ce type de projet
     */
    Class<? extends I18nProjectConfigurePanelUI<?>> getUIClass();

    /**
     * Valide dans l'ui de creation de projet la partie specifique a 
     * ce type de projet.
     *
     * @param model le model a valider
     * @return <code>true</code> si la partie specifique a ce type de projet
     * est valide, <code>false</code> autrement.
     */
    boolean validateUIModel(ProjectUIModel model);

    /**
     * Valide un projet a partir de sa definition contenue dans un fichier de
     * proprietes.
     *
     * Cette methode est appellee avant tout chargement de projet en memoire,
     * afin de verifier la coherence du projet.
     *
     * @param properties les proprietes  de la definition du projet
     * @return <code>true</code> si le projet est valide.
     */
    boolean validateDefinition(Properties properties);
}
