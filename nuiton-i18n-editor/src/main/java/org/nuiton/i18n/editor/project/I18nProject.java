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

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 *
 * @author tchemit <chemit@codelutin.com>
 */
public interface I18nProject {

    /////////////////////////////////////////////////////////////////////
    // definition accessor //////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////
    /**
     * @return le nom du projet
     */
    String getName();

    /**
     * @return les urls du projet
     */
    List<URL> getUrls();

    /**
     *
     * @return <code>true</code> si la definition du projet est persiste
     */
    boolean isStoreProject();

    /**
     *
     * @return le chemin du fichier ou persister la definition du projet
     *
     * Note : n'est pris en compte uniquement si {@link #isStoreProject()} est
     * vrai.
     */
    File getStoreFile();

    /////////////////////////////////////////////////////////////////////
    // definition mutator  //////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////
    void setName(String name);

    void setUrls(List<URL> urls);

    void setStoreProject(boolean storeProject);

    void setStoreFile(File storeFile);

    /////////////////////////////////////////////////////////////////////
    // runtime accessor /////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////
    /**
     * @return les paquetages du projet
     */
    String[] getPackages();

    /**
     * @return les locales du projet
     */
    Locale[] getBundles();

    /**
     * @return les paquetages selectionnes
     */
    List<String> getSelectedPackages();

    /**
     * @return les locales selectionnees
     */
    List<Locale> getSelectedBundles();

    /**
     * @return les clefs de traductions pour les packages selectionnee et les locales selectionnes
     */
    String[] getKeys();

    /**
     * @param packageName
     * @param key la clef de traductions
     * @return les traductions pour les packages, locales et clef selectionnees
     */
    Map<Locale, String> getValues(String packageName, String key);

    /**
     * @param key la clef de traductions
     * @param locale la locale
     * @param packageName le nom du package
     * @return les traductions
     */
    String getValue(String packageName, Locale locale, String key);

    /**
     * Copy roject definition to the given project.
     * 
     * @param project the destination project
     */
    void copyDefinitionTo(I18nProject project);
    
    /**
     * Supprime une traduction pour une clef donnee dans une langue et un paquetage donne.
     *
     * @param packageName le paquetage ou supprimer la clef
     * @param locale la locale de la traduction
     * @param key la clef de traduction
     */
    void deleteKey(String packageName, Locale locale, String key);

    /**
     * Ajouter une traduction dans le projet.
     *
     * @param packageName le paquetage ou ajouter la clef
     * @param locale la locale de la traduction
     * @param key la clef de traduction
     * @param value la traduction
     */
    void addValue(String packageName, Locale locale, String key, String value);

    /**
     * Mettre a jour une traduction dans le projet.
     *
     * @param packageName le paquetage ou ajouter la clef
     * @param locale la locale de la traduction
     * @param key la clef de traduction
     * @param value la traduction
     */
    void updateValue(String packageName, Locale locale, String key, String value);

    /**
     * Chargement des traductions du projet.
     *
     * @throws IOException
     */
    void load() throws IOException;

    /**
     * Enregistrement des traductions du projet.
     *
     * @throws IOException
     */
    void store() throws IOException;

    /**
     * Sauvegarde la definition du projet.
     * 
     * @throws IOException pour tout pb lors de la sauvegarde
     */
    void saveDefinition() throws IOException;

    /**
     * Remplit un dictionnaire avec les proprietes de la definition du projet.
     * 
     * @param p le dictionnaire des proprietes de la definition du projet
     */
    void fillDefinition(Properties p);

    /////////////////////////////////////////////////////////////////////
    // property change listeners ////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////
    void addPropertyChangeListener(PropertyChangeListener listener);

    void addPropertyChangeListener(String propertyName, PropertyChangeListener listener);

    void removePropertyChangeListener(PropertyChangeListener listener);

    void removePropertyChangeListener(String propertyName, PropertyChangeListener listener);

    void removePropertyChangeListeners();

    void fireAllProperties();

    
}
