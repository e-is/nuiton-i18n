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
package org.nuiton.i18n.editor.ui.project;

import java.awt.Component;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jaxx.runtime.swing.wizard.WizardModel;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.editor.I18nEditorConfig;
import org.nuiton.i18n.editor.I18nEditorContext;
import org.nuiton.i18n.editor.project.I18nProject;
import org.nuiton.i18n.editor.project.I18nProjectFactory;
import org.nuiton.i18n.editor.project.I18nProjectProvider;
import org.nuiton.util.FileUtil;

/**
 * Le modele de l'ui pour creer un projet via un assistant
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class ProjectUIModel extends WizardModel<ProjectStep> {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private Log log = LogFactory.getLog(ProjectUIModel.class);
    public static final String TYPE_PROPERTY_NAME = "type";
    public static final String PROJECT_PROPERTY_NAME = "project";
    public static final String VALID_PROPERTY_NAME = "valid";
    /** le dictionnaire des differents projects possible indexes par leur provideur */
    protected Map<I18nProjectProvider<?>, I18nProject> projects;
    /** Le provideur du projet en cours d'edition */
    protected I18nProjectProvider<?> type;
    /** le projet en cours d'edition */
    protected I18nProject project;
    /** la configuration de l'application */
    protected I18nEditorConfig config;
    /** un drapeau pour savoir si on est en mode creation ou pas */
    protected boolean create;

    public ProjectUIModel() {
        super(ProjectStep.class,
                ProjectStep.CHOOSE_PROJECT_TYPE,
                ProjectStep.CONFIGURE_PROJECT,
                ProjectStep.SELECT_BUNDLES,
                ProjectStep.PERSIST,
                ProjectStep.RESUME);
        projects = new HashMap<I18nProjectProvider<?>, I18nProject>();
        // init map of different types of projects
        Set<I18nProjectProvider<?>> providers = I18nProjectFactory.getProviders();
        for (I18nProjectProvider<?> p : providers) {
            I18nProject newProject = p.newProject();
            projects.put(p, newProject);
            // the model listens every modification of each project
            // and at each time revalidate the model
            newProject.addPropertyChangeListener(new PropertyChangeListener() {

                @Override
                public void propertyChange(PropertyChangeEvent evt) {
                    validate();
                }
            });
        }
        if (!providers.isEmpty()) {
            setType(providers.iterator().next());
        }
    }

    /**
     * Methode pour finir l'initialisation de l'ui  partir du modele.
     *
     * @param ui l'ui de l'assistant
     */
    public void finalizeUIInit(ProjectUI ui) {

        config = ui.getContextValue(I18nEditorConfig.class);

        I18nEditorContext ctxt = ui.getContextValue(I18nEditorContext.class);
        
        //TODO instead of seeking an ui model, must seek fro an incoming project...
        I18nProject incomingProject = ctxt.getProject();

        setCreate(incomingProject == null);

        if (incomingProject != null) {

            log.info("from a incoming project " + incomingProject);
            if (log.isDebugEnabled()) {
                log.debug("from a incoming project " + incomingProject);
            }
            I18nProjectProvider<?> provider = I18nProjectFactory.getProvider(incomingProject.getClass());
            setType(provider);
            incomingProject.copyDefinitionTo(project);
        }        
    }

    @Override
    public void start() {
        super.start();
        firePropertyChange(TYPE_PROPERTY_NAME, null, type);
        firePropertyChange(PROJECT_PROPERTY_NAME, null, project);
        if (!create && type != null && project != null) {
            // ask to provider to fire every thing on the project ?
            //TODO no! the project fire will do it in each specicialized project's ui
            project.fireAllProperties();
        }
    }

    @Override
    public void updateUniverse() {
        if (type == null) {
            // pas de mode choisi donc l'univers ne change pas
            return;
        }
        List<ProjectStep> universe = new ArrayList<ProjectStep>();
        universe.add(ProjectStep.CHOOSE_PROJECT_TYPE);
        universe.add(ProjectStep.CONFIGURE_PROJECT);

        universe.add(ProjectStep.SELECT_BUNDLES);
        universe.add(ProjectStep.PERSIST);
        universe.add(ProjectStep.RESUME);
        if (excludeSteps != null) {
            universe.removeAll(excludeSteps);
        }
        setSteps(universe.toArray(new ProjectStep[universe.size()]));
    }

    @Override
    public boolean validate(ProjectStep s) {
        boolean validate = super.validate(s);
        if (validate) {
            switch (s) {
                case CHOOSE_PROJECT_TYPE:
                    validate = type != null;
                    break;
                case CONFIGURE_PROJECT:
                    validate = type.validateUIModel(this);
                    break;
                case SELECT_BUNDLES:
                    validate = !project.getUrls().isEmpty();
                    break;
                case PERSIST:
                    boolean storeProject = project.isStoreProject();
                    if (storeProject) {
                        File storeFile = project.getStoreFile();
                        if (create) {
                            validate = storeFile != null && !storeFile.exists();
                        } else {
                            validate = storeFile != null && storeFile.exists();
                        }
                    }
                    break;
                case RESUME:
//                    validate = true;
                    break;
            }
        }
        return validate;
    }

    public I18nProjectProvider<?> getType() {
        return type;
    }

    public I18nProject getProject() {
        return project;
    }

    public <T extends I18nProject> T getProject(Class<T> projectClass) {
        I18nProjectProvider<T> projectType = I18nProjectFactory.getProvider(projectClass);
        if (!projects.containsKey(projectType)) {
            throw new IllegalArgumentException(projectType + " is not a registred type");
        }
        return (T) projects.get(projectType);
    }

    public boolean isCreate() {
        return create;
    }

    public void setCreate(boolean create) {
        this.create = create;
    }

    public void setType(I18nProjectProvider<?> type) {
        I18nProjectProvider<?> oldType = this.type;
        this.type = type;
        firePropertyChange(TYPE_PROPERTY_NAME, oldType, type);
        I18nProject oldProject = project;
        I18nProject newProject = projects.get(type);
        project = newProject;
        firePropertyChange(PROJECT_PROPERTY_NAME, oldProject, newProject);
        validate();
    }

    /**
     * Choisir un fichier via un sélecteur graphique de fichiers.
     *
     * @param parent le component swing appelant le controle
     * @param title le titre du dialogue de sélection
     * @param buttonLabel le label du boutton d'acceptation
     * @param incoming le fichier de base à utilier
     * @param filters les filtres + descriptions sur le sélecteur de fichiers
     * @return le fichier choisi ou le fichier incoming si l'opération a été annulée
     */
    public static File chooseFile(Component parent, String title, String buttonLabel, File incoming, String... filters) {
        File oldBasedir = FileUtil.getCurrentDirectory();
        if (incoming != null) {
            File basedir;
            if (incoming.isFile()) {
                basedir = incoming.getParentFile();
            } else {
                basedir = incoming;
            }
            if (basedir.exists()) {
                FileUtil.setCurrentDirectory(basedir);
            }
        }
        File file = FileUtil.getFile(title, buttonLabel, parent, filters);
        if (log.isDebugEnabled()) {
            log.debug(title + " : " + file);
        }
        FileUtil.setCurrentDirectory(oldBasedir);
        File result = file == null ? incoming : file;
        return result;
    }

    /**
     * Choisir un répertoire via un sélecteur graphique de fichiers.
     *
     * @param parent le component swing appelant le controle
     * @param title le titre de la boite de dialogue de sléection
     * @param buttonLabel le label de l'action d'acceptation
     * @param incoming le fichier de base à utiliser
     * @return le répertoire choisi ou le répertoire incoming si l'opération a été annulée
     */
    public static File chooseDirectory(Component parent, String title, String buttonLabel, File incoming) {
        File oldBasedir = FileUtil.getCurrentDirectory();
        if (incoming != null) {
            File basedir;
            if (incoming.isFile()) {
                basedir = incoming.getParentFile();
            } else {
                basedir = incoming;
            }
            if (basedir.exists()) {
                FileUtil.setCurrentDirectory(basedir);
            }
        }
        String file = FileUtil.getDirectory(parent, title, buttonLabel);
        if (log.isDebugEnabled()) {
            log.debug(title + " : " + file);
        }
        FileUtil.setCurrentDirectory(oldBasedir);
        return file == null ? incoming : new File(file);
    }

    public List<URL> detectBundles() {
        List<URL> urls;
        try {
            urls = type.detectBundles(this);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        // suppression du fichier pom.properties...
        for (Iterator<URL> it = urls.iterator(); it.hasNext();) {
            String path = it.next().toString();
            int index = path.lastIndexOf("/");
            path = path.substring(index + 1);
            if (path.equals("pom.properties")) {
                it.remove();
            }
        }
        return urls;
    }
}
