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
package org.nuiton.i18n.editor;

import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Locale;
import jaxx.runtime.Util;
import jaxx.runtime.context.JAXXContextEntryDef;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.editor.project.I18nProject;
import org.nuiton.i18n.editor.ui.TreeModelMode;
import org.nuiton.i18n.editor.ui.I18nEditorUI;

/**
 * Le contexte de l'application.
 * <p/>
 * On définit ici toutes les entrées du contexte.
 * <p/>
 * Note : cette classe possède une instance partagée accéssible via la méthode {@link #get()}.
 *
 * @author chemit
 */
public class I18nEditorContext extends jaxx.runtime.context.DefaultApplicationContext {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private final Log log = LogFactory.getLog(I18nEditorContext.class);
    //-------------------------------------------
    // UI instances
    //-------------------------------------------    
    public static final JAXXContextEntryDef<I18nEditorUI> MAIN_UI_ENTRY_DEF = Util.newContextEntryDef("mainui", I18nEditorUI.class);
    public static final JAXXContextEntryDef<I18nProject> PROJECT_DEF = Util.newContextEntryDef(I18nProject.class);
    private static final JAXXContextEntryDef<String> SELECTED_KEY_DEF = Util.newContextEntryDef("selectedKey", String.class);
    private static final JAXXContextEntryDef<String> RE_SELECTED_KEY_DEF = Util.newContextEntryDef("reSelectedKey", String.class);
    private static final JAXXContextEntryDef<TreeModelMode> TREE_MODEL_MODE_DEF = Util.newContextEntryDef(TreeModelMode.class);
    public static final String PROJECT_PROPERTY = "project";
    public static final String SELECTED_PACKAGES_PROPERTY = "selectedPackages";
    public static final String SELECTED_BUNDLES_PROPERTY = "selectedBundles";
    public static final String SELECTED_KEY_PROPERTY = "selectedKey";
    public static final String TREE_MODEL_MODE_PROPERTY = "treeModelMode";
    /** Séparateur des propriétés */
    public static final String SEPARATOR = ".";
    /**
     * l'intance partagée accessible après un appel à la méthode
     * {@link #init()}
     */
    protected static I18nEditorContext instance;

    /**
     * Récupération du contexte applicatif.
     *
     * @return l'instance partagé du contexte.
     * @throws IllegalStateException si le contexte n'a pas été initialisé via
     *                               la méthode {@link #init()}
     */
    public static synchronized I18nEditorContext get() throws IllegalStateException {
        if (instance == null) {
            instance = new I18nEditorContext();
        }
        return instance;
    }
    /**
     * Un objet pour bloquer le context
     */
    protected final Object lock = new Object();

    protected I18nEditorContext() {
        super();
        TREE_MODEL_MODE_DEF.setContextValue(this, TreeModelMode.TREE);
    }

    public I18nEditorConfig getConfig() {
        return getContextValue(I18nEditorConfig.class);
    }

    public I18nProject getProject() {
        return PROJECT_DEF.getContextValue(this);
    }

    public I18nEditorUI getMainUI() {
        return MAIN_UI_ENTRY_DEF.getContextValue(this);
    }

    public void addSelectedPackage(String newPackage) {
        List<String> list = getProject().getSelectedPackages();
        boolean added = list.add(newPackage);
        if (added) {
            firePropertyChange(SELECTED_PACKAGES_PROPERTY, null, list);
        }
    }

    public void removeSelectedPackage(String newPackage) {
        List<String> list = getProject().getSelectedPackages();
        boolean removed = list.remove(newPackage);
        if (removed) {
            firePropertyChange(SELECTED_PACKAGES_PROPERTY, null, list);
        }
    }

    public void addSelectedBundle(Locale newBundle) {
        List<Locale> list = getProject().getSelectedBundles();
        boolean added = list.add(newBundle);
        if (added) {
            firePropertyChange(SELECTED_BUNDLES_PROPERTY, null, list);
        }
    }

    public void removeSelectedBundle(Locale newBundle) {
        List<Locale> list = getProject().getSelectedBundles();
        boolean removed = list.remove(newBundle);
        if (removed) {
            firePropertyChange(SELECTED_BUNDLES_PROPERTY, null, list);
        }
    }

    public TreeModelMode getTreeModelMode() {
        return TREE_MODEL_MODE_DEF.getContextValue(this);
    }

    public void setTreeModelMode(TreeModelMode mode) {
        TreeModelMode oldMode = getTreeModelMode();
        if (mode == null) {
            TREE_MODEL_MODE_DEF.removeContextValue(this);

        } else {
            TREE_MODEL_MODE_DEF.setContextValue(this, mode);
        }
        if (log.isDebugEnabled()) {
            log.debug("new mode " + mode + " - old mode " + oldMode);
        }
        firePropertyChange(TREE_MODEL_MODE_PROPERTY, oldMode, mode);
    }

    public String getSelectedKey() {
        return SELECTED_KEY_DEF.getContextValue(this);
    }

    public void setSelectedKey(String key) {

        if (key == null) {
            SELECTED_KEY_DEF.removeContextValue(this);
        } else {
            SELECTED_KEY_DEF.setContextValue(this, key);
        }
        if (log.isDebugEnabled()) {
            log.debug("new selected key : " + key);
        }
        firePropertyChange(SELECTED_KEY_PROPERTY, null, key);
    }

    public void saveSelectedKey() {
        String key = getSelectedKey();
        if (log.isDebugEnabled()) {
            log.debug("store key to reselect : " + key);
        }
        if (key == null) {
            RE_SELECTED_KEY_DEF.removeContextValue(this);
        } else {
            RE_SELECTED_KEY_DEF.setContextValue(this, key);
        }
        SELECTED_KEY_DEF.removeContextValue(this);
    }

    public String popSelectedKey() {
        String key = RE_SELECTED_KEY_DEF.getContextValue(this);
        if (key != null) {
            // on supprime la valeur du context
            RE_SELECTED_KEY_DEF.removeContextValue(this);
        }
        if (log.isDebugEnabled()) {
            log.debug("pop key to reselect : " + key);
        }
        return key;
    }

    public void lock() throws InterruptedException {
        synchronized (lock) {
            lock.wait();
        }
    }

    public void releaseLock() {
        synchronized (lock) {
            lock.notify();
        }
    }

    /**
     * close the application's context.
     *
     * @throws java.lang.Exception if any pb while closing
     */
    public void close() throws Exception {
        if (log.isDebugEnabled()) {
            log.debug("closing context " + this);
        }

        // fermeture du context principal
        clear();

        if (log.isDebugEnabled()) {
            log.debug("context closed" + this);
        }
    }

//    public synchronized void setProject(I18nProject project) throws IOException {
//
//        project.load();
//
//        setContextValue(project);
//        firePropertyChange("project", null, project);
//        firePropertyChange(BUNDLES_I18N_PROPERTY, null, project.getSelectedLocales());
//        firePropertyChange(PACKAGES_I18N_PROPERTY, null, project.getSelectedPackages());
//    }
//    /**
//     * Récupération d'un bundle utilisateur, créé si il n'existe pas
//     *
//     * @param bundleName nom du bundle
//     * @return bundle
//     */
//    public I18nFileReader getUserBundle(String bundleName) {
//        String name = REP_NAME + PROJECT_NAME + "-" + bundleName + ".properties";
//        I18nFileReader bundle = getBundles().get(name);
//        if (bundle == null) {
//            bundle = new I18nFileReader();
//            getUserBundles().put(name, bundle);
//            getBundles().put(name, bundle);
//        }
//        return bundle;
//    }
//    /**
//     * Récupération des valeurs pour les bundles pour une clé
//     *
//     * @param locales liste des bundles
//     * @param key     clé
//     * @return liste des valeurs pour les bundles pour une clé
//     */
//    public List<String> getValues(List<Locale> locales, String key) {
//        List<String> values = new ArrayList<String>();
//
//        I18nProject project = getProject();
//        if (project != null) {
//
//            for (Locale locale : locales) {
//
//                String value = null;
//
//                project.getValue(value, locale, key);
//
//                values.add(value);
//            }
//        }
//        return values;
//    }
    /**
     * Création d'un nouveau bundle utilistateur
     *
     * @param bundleName nom du bundle (ex : fr_FR)
     */
    public void createBundle(String bundleName) {
//        getUserBundle(bundleName);
    }

    public void createPackage(String bundleName) {
//        getUserBundle(bundleName);
    }

    /**
     * Enregistrement d'une modification de clé dans le bundle utilisateur associé
     *
     * @param bundleName nom du bundle
     * @param key        clé
     * @param value      nouvelle valeur
     */
    public void store(Locale bundleName, String key, String value) {
        I18nProject project = getProject();
        if (project != null) {
//            project.updateValue(bundleName, bundleName, key, value);
        }
//        I18nFileReader bundle = getUserBundle(bundleName);
//        bundle.put(key, value);
    }

    /**
     * Enregistrement des bundles utilisateur sur le disque
     */
    public void store() {
//        Map<String, I18nFileReader> userBundles = getUserBundles();
//        for (String name : userBundles.keySet()) {
//            I18nFileReader bundle = userBundles.get(name);
//            try {
//                bundle.store(new FileWriter(name), null);
//            } catch (IOException e) {
//                throw new RuntimeException(e); //TODO: Gestion des exceptions
//            }
//        }
    }

    @Override
    public void firePropertyChange(String name, Object oldValue, Object newValue) {
        super.firePropertyChange(name, oldValue, newValue);
    }
    public static final String[] DEFAULT_JAXX_PCS = {
        SELECTED_PACKAGES_PROPERTY,
        SELECTED_BUNDLES_PROPERTY,
        PROJECT_PROPERTY,
        SELECTED_KEY_PROPERTY,
        TREE_MODEL_MODE_PROPERTY
    };

    public void removeJaxxPropertyChangeListener() {
        PropertyChangeListener[] toRemove = jaxx.runtime.Util.findJaxxPropertyChangeListener(DEFAULT_JAXX_PCS, getPropertyChangeListeners());
        if (toRemove == null || toRemove.length == 0) {
            return;
        }
        if (log.isDebugEnabled()) {
            log.debug("before remove : " + getPropertyChangeListeners().length);
            log.debug("toRemove : " + toRemove.length);
        }
        for (PropertyChangeListener listener : toRemove) {
            removePropertyChangeListener(listener);
        }
        if (log.isDebugEnabled()) {
            log.debug("after remove : " + getPropertyChangeListeners().length);
        }
    }
}
