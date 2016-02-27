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
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.bundle.I18nBundle;
import org.nuiton.i18n.bundle.I18nBundleEntry;
import org.nuiton.i18n.bundle.I18nBundleUtil;

/**
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class AbstractI18nProject implements I18nProject {

    public static final String NAME_PROPERTY_NAME = "name";
    public static final String URLS_PROPERTY_NAME = "urls";
    public static final String STORE_PROJECT_PROPERTY_NAME = "storeProject";
    public static final String STORE_FILE_PROPERTY_NAME = "storeFile";
    public static final Locale[] EMPTY_LOCALE_ARRAY = new Locale[0];
    public static final String EMPTY_STRING = "";
    public static final String[] EMPTY_STRING_ARRAY = new String[0];
    public static final Log log = LogFactory.getLog(AbstractI18nProject.class);
    /** le nom du projet */
    protected String name;
    /** les urls des fichiers de traduction a charger */
    protected List<URL> urls;
    /** les definitions de bundles du projet */
    protected I18nBundle[] i18nBundles;
    /** le fichier où conserver le projet (si null, on ne persiste pas le projet) */
    protected File storeFile = new File("");
    /** un drapeau pour savoir si on persiste le projet */
    protected boolean storeProject;
    /** un drapeau pour savoir si le modele a ete charge */
    boolean loaded;
    /** Les locales selectionnees dans ce projet */
    protected List<Locale> selectedBundles;
    /** les paquetages selectionnes dans ce projet */
    protected List<String> selectedPackages;
    /** le dictionnaire des fichiers de traductions charges */
    protected Map<String, Properties> resources;
    /** pour propager les changements du modele */
    protected PropertyChangeSupport pcs;

    protected AbstractI18nProject() {
        resources = new LinkedHashMap<String, Properties>();
        selectedBundles = new ArrayList<Locale>();
        selectedPackages = new ArrayList<String>();
        pcs = new PropertyChangeSupport(this);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<URL> getUrls() {
        return urls;
    }

    @Override
    public boolean isStoreProject() {
        return storeProject;
    }

    @Override
    public File getStoreFile() {
        return storeFile;
    }

    @Override
    public void setName(String name) {
        String oldValue = this.name;
        this.name = name;
        firePropertyChange(NAME_PROPERTY_NAME, oldValue, name);
    }

    @Override
    public void setUrls(List<URL> urls) {
        this.urls = urls;
    }

    @Override
    public void setStoreProject(boolean storeProject) {
        boolean oldValue = this.storeProject;
        this.storeProject = storeProject;
        firePropertyChange(STORE_PROJECT_PROPERTY_NAME, oldValue, storeProject);
    }

    @Override
    public void setStoreFile(File storeFile) {
        File oldValue = this.storeFile;
        this.storeFile = storeFile;
        firePropertyChange(STORE_FILE_PROPERTY_NAME, oldValue, storeFile);
    }

    @Override
    public String[] getPackages() {
        return I18nBundleUtil.getBundleNames(i18nBundles);
    }

    @Override
    public Locale[] getBundles() {
        return I18nBundleUtil.getLocales(i18nBundles);
    }

    @Override
    public List<String> getSelectedPackages() {
        return selectedPackages;
    }

    @Override
    public List<Locale> getSelectedBundles() {
        return selectedBundles;
    }

    @Override
    public String[] getKeys() {
        if (!loaded) {
            return EMPTY_STRING_ARRAY;
        }

        List<String> paquetages = getSelectedPackages();
        List<Locale> locales = getSelectedBundles();
        Set<String> keys = new HashSet<String>();

        for (I18nBundle bundle : i18nBundles) {
            if (paquetages.contains(bundle.getBundlePrefix())) {
                for (I18nBundleEntry entry : bundle) {
                    if (!locales.contains(entry.getLocale())) {
                        continue;
                    }
                    Set<Object> keySet = resources.get(entry.getPath().toString()).keySet();
                    for (Object object : keySet) {
                        keys.add(object.toString());
                    }
                }
            }
        }
        List<String> r = new ArrayList<String>(keys);
        return r.toArray(new String[r.size()]);
    }

    @Override
    public void deleteKey(String packageName, Locale locale, String key) {
        checkLoaded();
        Properties resource = getResource(packageName, locale);
        if (resource != null) {
            resource.remove(key);
        }
    }

    @Override
    public Map<Locale, String> getValues(String packageName, String key) {
        if (!loaded) {
            return null;
        }

        List<String> paquetages = getSelectedPackages();

        if (!paquetages.contains(packageName)) {
            return null;
        }

        Map<Locale, String> r = new LinkedHashMap<Locale, String>();

        List<Locale> locales = getSelectedBundles();

        I18nBundle bundle = getI18nBundle(packageName);

        for (I18nBundleEntry entry : bundle) {
            Locale locale = entry.getLocale();
            if (!locales.contains(locale)) {
                continue;
            }
            Properties resource = resources.get(entry.getPath().toString());
            if (resource.containsKey(key)) {
                r.put(locale, resource.getProperty(key).toString());
            }
        }
        return r;
    }

    @Override
    public String getValue(String packageName, Locale locale, String key) {
        if (!loaded) {
            return EMPTY_STRING;
        }
        Properties resource = getResource(packageName, locale);
        if (resource != null) {
            Object object = resource.get(key);
            return object.toString();
        }
        return null;

    }

    @Override
    public void addValue(String packageName, Locale locale, String key, String value) {
        checkLoaded();
        Properties resource = getResource(packageName, locale);
        if (resource != null) {
            resource.put(key, value);
        }
    }

    @Override
    public void updateValue(String packageName, Locale locale, String key, String value) {
        checkLoaded();
        Properties resource = getResource(packageName, locale);
        if (resource != null) {
            resource.put(key, value);
        }
    }

    @Override
    public void copyDefinitionTo(I18nProject project) {
        // check we are on the same type of project
        if (!getClass().equals(project.getClass())) {
            throw new IllegalArgumentException("copyDefinitionTo method must use same project type, but was not! (required : " + getClass() + ", but find " + project.getClass() + 3);
        }
        project.setName(name);
        project.setUrls(urls);
        project.setStoreProject(storeProject);
        // always clean storeFile (could be init in project from ui, but only keep it if necessary)
        project.setStoreFile(storeProject ? storeFile : null);
    }

    @Override
    public void load() throws IOException {
        try {
            synchronized (this) {
                resources.clear();
                selectedBundles.clear();
                selectedPackages.clear();

                // detections des bundles i18n a partir des urls donnees
                List<I18nBundle> tmp = I18nBundleUtil.detectBundles(urls.toArray(new URL[urls.size()]));
                i18nBundles = tmp.toArray(new I18nBundle[tmp.size()]);

                selectedBundles.addAll(Arrays.asList(getBundles()));
                selectedPackages.addAll(Arrays.asList(getPackages()));

                for (I18nBundle bundle : i18nBundles) {
                    for (I18nBundleEntry entry : bundle) {
                        URL path = entry.getPath();
                        Properties properties = new Properties();
                        entry.load(properties);
                        resources.put(path.toString(), properties);
                    }
                }
            }
        } finally {
            loaded = true;
        }
    }

    @Override
    public void store() throws IOException {
        checkLoaded();
    }

    @Override
    public void saveDefinition() throws IOException {
        Properties p = new Properties();
        fillDefinition(p);
        FileOutputStream stream = null;
        try {
            stream = new FileOutputStream(getStoreFile());
            p.store(stream, "generated by " + getClass().getName());
        } finally {
            if (stream != null) {
                stream.close();
            }
        }

    }

    @Override
    public void fillDefinition(Properties p) {
        p.setProperty("name", name);
        p.setProperty("class", getClass().getName());
        StringBuilder buffer = new StringBuilder();
        for (URL u : urls) {
            buffer.append(',').append(u.toString());
        }
        p.setProperty("urls", buffer.substring(1));
    }

    @Override
    public String toString() {
        return super.toString() + "<name: " + name + ">";
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        if (log.isDebugEnabled()) {
            log.debug(this + " / " + listener);
        }
        pcs.addPropertyChangeListener(listener);
    }

    @Override
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        if (log.isDebugEnabled()) {
            log.debug(this + " / " + propertyName + " : " + listener);
        }
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        if (log.isDebugEnabled()) {
            log.debug(this + " / " + listener);
        }
        pcs.removePropertyChangeListener(listener);
    }

    @Override
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        if (log.isDebugEnabled()) {
            log.debug(this + " / " + propertyName + " : " + listener);
        }
        pcs.removePropertyChangeListener(propertyName, listener);
    }

    @Override
    public void removePropertyChangeListeners() {
        for (PropertyChangeListener l : pcs.getPropertyChangeListeners()) {
            pcs.removePropertyChangeListener(l);
        }
    }

    @Override
    public void fireAllProperties() {
        firePropertyChange(NAME_PROPERTY_NAME, null, name);
        firePropertyChange(URLS_PROPERTY_NAME, null, urls);
        firePropertyChange(STORE_PROJECT_PROPERTY_NAME, null, storeProject);
        firePropertyChange(STORE_FILE_PROPERTY_NAME, null, storeFile);
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        i18nBundles = null;
        resources.clear();
        selectedBundles.clear();
        selectedPackages.clear();
    }

    protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
        pcs.firePropertyChange(propertyName, oldValue, newValue);
    }

    protected I18nBundle getI18nBundle(String packageName) {
        if (i18nBundles != null) {
            for (I18nBundle b : i18nBundles) {
                if (b.getBundlePrefix().equals(packageName)) {
                    return b;
                }
            }
        }
        return null;
    }

    protected I18nBundleEntry getI18nBundleEntry(String packageName, Locale locale) {
        I18nBundle bundle = getI18nBundle(packageName);
        if (bundle != null) {
            for (I18nBundleEntry entry : bundle) {
                if (locale.equals(entry.getLocale())) {
                    return entry;
                }
            }
        }
        return null;
    }

    protected Properties getResource(String packageName, Locale locale) {
        I18nBundleEntry entry = getI18nBundleEntry(packageName, locale);
        if (entry != null) {
            Properties resource = resources.get(entry.getPath().toString());
            return resource;
        }
        return null;
    }

    protected void checkLoaded() throws IllegalStateException {
        if (!loaded) {
            throw new IllegalStateException("project was not loaded");
        }
    }
}
