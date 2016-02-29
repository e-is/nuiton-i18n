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

import java.io.IOException;
import java.io.InputStream;

import jaxx.runtime.JAXXUtil;
import jaxx.runtime.context.DefaultApplicationContext;
import org.apache.commons.io.FileUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import static org.nuiton.i18n.I18n.t;

import org.nuiton.config.ApplicationConfig;
import org.nuiton.config.ConfigOptionDef;
import org.nuiton.util.Version;

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FilenameFilter;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import org.nuiton.util.VersionUtil;

/**
 * La configuration de l'application.
 *
 * Note : cette classe sera auto-instanciée par le contexte applicatif.
 *
 * TODO ajouter d'autres propriete pour controler quel storage est utilise
 * et quel est son type (local ou pas).
 * 
 * @author Tony Chemit - chemit@codelutin.com
 * @see DefaultApplicationContext.AutoLoad
 */
@DefaultApplicationContext.AutoLoad
public class I18nEditorConfig extends ApplicationConfig {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private Log log = LogFactory.getLog(I18nEditorConfig.class);
    /**
     * le fichier de configuration de l'application avec les informations sur
     * le projet (version, license,...) et la configuration des ui (icons, ...)
     */
    public static final String APPLICATION_PROPERTIES = "/nuiton-i18n-editor.properties";
    /**
     * le nom du repertoire ou sont les donnees de l'application
     */
    public static final String USER_DIRECTORY_FILENAME = ".nuiton-i18n-editor";
    /** 
     * le repertoire utilisateur de l'application
     */
    protected static File userDirectory;

    public static File getUserDirectory() {
        if (userDirectory == null) {
            userDirectory = new File(new File(I18nEditorConfig.getUserHome()), USER_DIRECTORY_FILENAME);
        }
        return userDirectory;
    }
    /**
     * un drapeau pour savoir si on est en mode pleine écran
     */
    protected boolean fullscreen;
    /**
     * un drepeau pour savoir s'il faut lancer l'interface graphique.
     * Cette valeur peut être programmées lors des actions.
     */
    private boolean displayMainUI = true;
    /**
     * drapeau pour savoir si on peut utiliser des ui dans l'environnement.
     *
     * Par defaut, on suppose qu'on peut utiliser l'environnement graphique
     * et si on désactive explicitement ou si pas d'environnement graphique trouvé.
     */
    private boolean canUseUI = true;
    /**
     * la liste des projets déjà connus (dans le repertoire getProjectFile())
     */
    protected Set<String> projects = new HashSet<String>();

    public I18nEditorConfig() {

        setConfigFileName(Option.CONFIG_FILE.defaultValue);

        // chargement de la configuration interne

        InputStream stream = getClass().getResourceAsStream(APPLICATION_PROPERTIES);

        Properties p = new Properties();
        try {
            p.load(stream);
            for (Object k : p.keySet()) {
                String key = k + "";
                Object value = p.get(k);
                if (log.isDebugEnabled()) {
                    log.debug("install properties " + k + " : " + value);
                }
                setDefaultOption(key, "" + value);
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        for (Option o : Option.values()) {
            setDefaultOption(o.key, o.defaultValue);
        }

        // on supprime le stamp de snapshot s'il existe
        String sVersion = VersionUtil.removeSnapshot(getOption("application.version"));
        Version version = VersionUtil.valueOf(sVersion);
        setDefaultOption("version", version.getVersion());


        // initialisation des répertoires
        //FileUtil.setCurrentDirectory(getUserDirectory());
        getUserDirectory().mkdirs();
        // suppression du contenu du répertoire temporaire
        try {
            FileUtils.cleanDirectory(getTmpDirectory());
        } catch (IOException e) {
            if (log.isErrorEnabled()) {
                log.error("Could not clean temporary directory",e);
            }
        }

        // initialisation des actions
        for (Action a : Action.values()) {
            for (String alias : a.aliases) {
                addActionAlias(alias, a.action);
            }
        }
        // recuperation de la liste des projets deja connus
        String[] list = getProjectsDirectory().list(new FilenameFilter() {

            @Override
            public boolean accept(File dir, String name) {
                return name.endsWith(".i18nproject");
            }
        });
        for (String name : list) {
            projects.add(name.substring(0, name.length() - ".i18nproject".length()));
        }
    }

    public String getCopyrightText() {
        return "Version " + getVersion() + " Codelutin @ 2008-2009";
    }

    /**
     * @return la version de l'application.
     */
    public Version getVersion() {
        Version option = getOption(Version.class, "version");
        return option;
    }

    public boolean isFullScreen() {
        Boolean result = getOptionAsBoolean(Option.FULL_SCREEN.key);
        return result != null && result;
    }

    public File getTmpDirectory() {
        File result = getOptionAsFile(Option.TMP_DIRECTORY.key);
        if (!result.exists()) {
            result.mkdirs();
        }
        return result;
    }

    public File getProjectsDirectory() {
        File result = getOptionAsFile(Option.PROJECTS_DIRECTORY.key);
        if (!result.exists()) {
            result.mkdirs();
        }
        return result;
    }

    public boolean isDisplayMainUI() {
        return displayMainUI;
    }

    public boolean isCanUseUI() {
        return canUseUI;
    }

    public Locale getLocale() {
        Locale result = getOption(Locale.class, Option.LOCALE.key);
        return result;
    }

    public Set<String> getProjects() {
        return projects;
    }

    public void setFullscreen(boolean fullscreen) {
        boolean oldValue = isFullScreen();
        setOption(Option.FULL_SCREEN.key, fullscreen + "");
        saveForUser();
        firePropertyChange("fullscreen", oldValue, fullscreen);
    }

    public void setDisplayMainUI(boolean b) {
        displayMainUI = b;
    }

    public void setCanUseUI(boolean canUseUI) {
        this.canUseUI = canUseUI;
        if (!canUseUI) {
            // on ne pourra pas lancer l'ui principale
            setDisplayMainUI(false);
        }
    }

    public void setLocale(Locale newLocale) {
        setOption(Option.LOCALE.key, newLocale.toString());
        Locale.setDefault(newLocale);
        saveForUser();
        firePropertyChange("locale", null, newLocale);
    }

    /**
     * Save configuration, in user home directory using the
     * {@link #getConfigFileName}. Default, env and commande line note saved
     */
    public void saveForUser() {
        super.saveForUser();
    }
    public static final String[] DEFAULT_JAXX_PCS = {
        "locale", "fullScreen"
    };

    public void removeJaxxPropertyChangeListener() {
        PropertyChangeListener[] toRemove = JAXXUtil.findJaxxPropertyChangeListener(DEFAULT_JAXX_PCS, getPropertyChangeListeners());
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

    public File getProjectStore(String name) {
        return new File(getProjectsDirectory(), name + ".i18nproject");
    }

    //////////////////////////////////////////////////
    // Toutes les options disponibles
    //////////////////////////////////////////////////
    public enum Option implements ConfigOptionDef {

        CONFIG_FILE(CONFIG_FILE_NAME, t("i18neditor.config.configFileName.description"), "nuitoni18neditor-config", String.class, true, true),
        // directories        
        TMP_DIRECTORY("tmp.directory", t("i18neditor.config.defaultTmpDirectory.description"), getUserDirectory() + File.separator + "tmp", File.class, false, false),
        PROJECTS_DIRECTORY("projects.directory", t("i18neditor.config.defaultProjectsDirectory.description"), getUserDirectory() + File.separator + "projects", File.class, false, false),
        // ui config
        FULL_SCREEN("ui.fullscreen", t("i18neditor.config.ui.fullscreen"), "false", Boolean.class, false, false),
        LOCALE("ui.locale", t("i18neditor.config.ui.locale"), Locale.FRANCE.toString(), Locale.class, false, false);
        public final String key;
        public final String description;
        public final String defaultValue;
        public final Class<?> type;
        public final boolean _transient;
        public final boolean _final;

        Option(String key, String description, String defaultValue, Class<?> type, boolean _transient, boolean _final) {
            this.key = key;
            this.description = description;
            this.defaultValue = defaultValue;
            this.type = type;
            this._final = _final;
            this._transient = _transient;
        }

        @Override
        public boolean isFinal() {
            return _final;
        }

        @Override
        public void setDefaultValue(String defaultValue) {

        }

        @Override
        public void setTransient(boolean isTransient) {

        }

        @Override
        public void setFinal(boolean isFinal) {

        }

        @Override
        public boolean isTransient() {
            return _transient;
        }

        @Override
        public String getDefaultValue() {
            return defaultValue;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Class<?> getType() {
            return type;
        }


    }

    public enum Step {

        AfterInit, BeforeExit
    }

    public enum Action {

        HELP(t("i18neditor.action.commandline.help"), I18nEditor.class.getName() + "#help", "-h", "--help"),
        CONFIGURE(t("i18neditor.action.commandline.configure"), I18nEditor.class.getName() + "#configure", "-c", "--configure"),
        NO_MAIN_UI(t("i18neditor.action.commandline.disable.main.ui"), I18nEditor.class.getName() + "#disableMainUI", "-n", "--no-main");
        public String description;
        public String action;
        public String[] aliases;

        Action(String description, String action, String... aliases) {
            this.description = description;
            this.action = action;
            this.aliases = aliases;
        }
    }
}
