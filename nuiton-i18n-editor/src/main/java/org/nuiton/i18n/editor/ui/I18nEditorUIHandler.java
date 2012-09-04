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
package org.nuiton.i18n.editor.ui;

import jaxx.runtime.JAXXContext;
import jaxx.runtime.context.DefaultApplicationContext.AutoLoad;
import jaxx.runtime.swing.AboutPanel;
import jaxx.runtime.swing.editor.config.ConfigUI;
import jaxx.runtime.swing.editor.config.ConfigUIHelper;
import jaxx.runtime.swing.editor.config.model.ConfigUIModel;
import jaxx.runtime.swing.editor.config.model.ConfigUIModelBuilder;
import jaxx.runtime.swing.wizard.WizardUILancher;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.I18n;
import org.nuiton.i18n.editor.I18nEditorConfig;
import org.nuiton.i18n.editor.I18nEditorContext;
import org.nuiton.i18n.editor.project.I18nProject;
import org.nuiton.i18n.editor.project.I18nProjectFactory;
import org.nuiton.i18n.editor.project.I18nProjectProvider;
import org.nuiton.i18n.editor.ui.project.ProjectStep;
import org.nuiton.i18n.editor.ui.project.ProjectUI;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.nuiton.i18n.I18n._;
import static org.nuiton.i18n.I18n.n_;
import static org.nuiton.i18n.editor.I18nEditorConfig.Option;

/** @author tchemit <chemit@codelutin.com> */
@AutoLoad
public class I18nEditorUIHandler {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private Log log = LogFactory.getLog(I18nEditorUIHandler.class);

    /**
     * Methode pour initialiser l'ui principale sans l'afficher.
     * <p/>
     * Si un projet est charge dans le context, alors on le charge dans l'ui.
     *
     * @param context    le context applicatif
     * @param fullscreen flag pour indiquer si on doit ouvrir l'ui en model console (pleine ecran).
     * @return l'ui instancie et initialisee mais non visible encore
     */
    public I18nEditorUI initUI(I18nEditorContext context, boolean fullscreen) {

        I18nEditorUI ui = new I18nEditorUI(context);

        I18nEditorContext.MAIN_UI_ENTRY_DEF.setContextValue(context, ui);

        // set fullscreen propery on main ui
        ui.getGraphicsConfiguration().getDevice().setFullScreenWindow(fullscreen ? ui : null);

        // chargement du menu des projets existants
        context.firePropertyChange("projects", null, context.getConfig().getProjects());

        I18nProject project = context.getProject();
        if (project != null) {

            openProjectUI(ui, project);
        }
        return ui;
    }

    /**
     * Permet de recharger l'ui principale et de changer de le mode d'affichage.
     *
     * @param context le contexte applicatif
     */
    public void reloadUI(I18nEditorContext context) {

        // on conserve la clef actuellement selectionnee
        context.saveSelectedKey();

        // must remove all properties listener on config
        context.getContextValue(I18nEditorConfig.class).removeJaxxPropertyChangeListener();
        context.removeJaxxPropertyChangeListener();

        boolean fullscreen = context.getConfig().isFullScreen();
        // scan main ui
        I18nEditorUI ui = getUI(context);


        if (ui != null) {

            I18nEditorContext.MAIN_UI_ENTRY_DEF.removeContextValue(context);

            ui.dispose();

            ui.setVisible(false);
        }

        ui = initUI(context, fullscreen);

        // show ui
        ui.setVisible(true);
    }

    /**
     * Creer un projet.
     *
     * @param context le context applicatif
     */
    public void createProject(I18nEditorContext context) {
        try {
            createProjectUI(context);

            I18nProject project = context.getProject();

            if (project == null) {
                return;
            }

            log.info("open project " + project);

            context.firePropertyChange(I18nEditorContext.PROJECT_PROPERTY, null, project);
            context.firePropertyChange("projects", null, context.getConfig().getProjects());

        } catch (Exception ex) {
            throw new RuntimeException("could not open project for reason " + ex.getMessage(), ex);
        }
    }

    /**
     * Ouvre un projet.
     *
     * @param context le context applicatif
     */
    public void openOtherProject(I18nEditorContext context) {
        try {

            File f = ProjectUIModel.chooseFile(getUI(context),
                                               _("i18neditor.title.choose.project"),
                                               _("i18neditor.action.choose.project"),
                                               null,
                                               "^.+\\.i18nproject$",
                                               _("i18neditor.action.choose.project.description"));
            if (f == null) {
                return;
            }
            loadProject(context, f);

            I18nProject project = context.getProject();

            if (project == null) {
                return;
            }

            log.info("open project " + project);

            context.firePropertyChange(I18nEditorContext.PROJECT_PROPERTY, null, project);

        } catch (Exception ex) {
            throw new RuntimeException("could not open project for reason " + ex.getMessage(), ex);
        }
    }

    /**
     * Ouvre un projet.
     *
     * @param context le context applicatif
     * @param name    le nom du projet a ouvrir
     */
    public void openProject(I18nEditorContext context, String name) {
        try {
            File f = context.getConfig().getProjectStore(name);
            loadProject(context, f);

            I18nProject project = context.getProject();

            if (project == null) {
                return;
            }

            log.info("open project " + project);

            context.firePropertyChange(I18nEditorContext.PROJECT_PROPERTY, null, project);

        } catch (Exception ex) {
            throw new RuntimeException("could not open project for reason " + ex.getMessage(), ex);
        }
    }

    /**
     * Ferme un projet actuellement charge.
     *
     * @param context le context applicatif
     * @param project le projet a fermer
     */
    public void closeProject(I18nEditorContext context, I18nProject project) {

        if (project == null) {
            return;
        }

        log.info("close project " + project);

        I18nEditorContext.PROJECT_DEF.removeContextValue(context);

        context.firePropertyChange(I18nEditorContext.PROJECT_PROPERTY, project, null);

        context.setSelectedKey(null);
    }

    /**
     * Ferme l'application.
     *
     * @param context le context applicatif
     */
    public void close(I18nEditorContext context) {
        log.info("I18nEditor quitting...");
        I18nEditorUI ui = getUI(context);
        boolean canContinue = ensureModification(ui);
        if (!canContinue) {
            return;
        }
        try {
            if (ui != null) {
                ui.dispose();
            }
        } finally {
            System.exit(0);
        }
    }

    /**
     * Méthode pour changer de mode d'affichage.
     * <p/>
     * Si <code>fullscreen</code> est à {@code true} alors on passe en
     * mode console (c'est à dire en mode plein écran exclusif), sinon on
     * passe en mode fenetré normal.
     *
     * @param context    le context applicatif
     * @param fullscreen le nouvel état requis.
     */
    public void changeScreen(I18nEditorContext context, boolean fullscreen) {
        I18nEditorUI ui = getUI(context);
        boolean canContinue = ensureModification(ui);
        if (!canContinue) {
            return;
        }
        context.getConfig().setFullscreen(fullscreen);

        // on recharge l'ui
        reloadUI(context);
    }

    /**
     * Methode pour changer la langue utilisee.
     * <p/>
     * Cette action recharge le systeme i18n avec la nouvelle locale
     * donnee puis recherge les interfaces graphiques.
     *
     * @param context   applicatif
     * @param newLocale la nouvelle locale a utilisee dans l'application.
     */
    public void changeLanguage(I18nEditorContext context, Locale newLocale) {
        if (newLocale == null) {
            // pour eviter du code reentrant due aux binding...
            return;
        }
        I18nEditorUI ui = getUI(context);

        boolean canContinue = ensureModification(ui);
        if (!canContinue) {
            return;
        }
        I18nEditorConfig config = context.getConfig();
        Locale oldLocale = config.getLocale();
        if (oldLocale != null && oldLocale.equals(newLocale)) {
            return;
        }
        log.info("new locale to use " + newLocale + " (old: " + oldLocale + ")");
        // sauvegarde de la nouvelle locale
        config.setLocale(newLocale);

        // chargement de la nouvelle locale dans le système i18n
        I18n.init(null, newLocale);

        // on recharge l'ui
        reloadUI(context);
    }

    /**
     * Methode pour changer le type de modele de l'arbre de l'arbre des clefs.
     *
     * @param context le contexte applicatif
     * @param newMode le nouveau mode du modele d'arbre
     */
    public void changeTreeModelMode(I18nEditorContext context, TreeModelMode newMode) {
        //I18nEditorContext context = ui.getContext();

        TreeModelMode oldMode = context.getTreeModelMode();
        if (oldMode == newMode) {
            // on evite le code re-entrant
            return;
        }

        log.info("new tree model mode : " + newMode);

        // on conserve la clef actuellement selectionnee
        context.saveSelectedKey();

        // on change le type de model d'arbre (cela reconstruira l'arbre)
        context.setTreeModelMode(newMode);
    }

    public void updateProjectsMenuUI(final I18nEditorContext context) {
        I18nEditorUI ui = getUI(context);
        if (ui == null) {
            return;
        }
        JMenu menu = ui.getMenuFileOpenProject();

        Component[] components = menu.getMenuComponents();
        for (Component c : components) {
            if (c instanceof JMenuItem && ((JComponent) c).getClientProperty("doNotRemove") == null) {
                menu.remove(c);
            }
        }
        Action action = new AbstractAction() {

            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                JMenuItem source = (JMenuItem) e.getSource();
                String name = source.getName();
                openProject(context, name);
            }
        };
        List<String> projects = new ArrayList<String>(context.getConfig().getProjects());
        Collections.sort(projects);
        for (String name : projects) {
            JMenuItem item = new JMenuItem(action);
            item.setName(name);
            item.setText(name);
            menu.add(item);
        }
        ui.getMenuFileDeleteProject().setEnabled(!projects.isEmpty());

    }

    public void updateSelectedValue(I18nEditorContext context, String packageName, Locale locale, String key, String newValue) {
        I18nProject project = context.getProject();
        if (log.isDebugEnabled()) {
            log.debug(packageName + " - " + locale + " - " + key + " = " + newValue);
        }
        if (project != null) {
            project.updateValue(packageName, locale, key, newValue);
        }
    }

    public void deleteSelectedValueForLocale(I18nEditorContext context, BundleValueUI sourceUI, String packageName, Locale locale, String key) {
        I18nProject project = context.getProject();
        if (log.isDebugEnabled()) {
            log.debug(packageName + " - " + locale + " - " + key);
        }
        if (project != null) {
            project.deleteKey(packageName, locale, key);
        }

        BundleValuesUI ui = sourceUI.getParentContainer(BundleValuesUI.class);
        ui.getBundlesContent().remove(sourceUI);
        if (ui.getBundlesContent().getComponentCount() == 0) {
            Container parent = ui.getParent();
            // plus de bundle pour le paquetage
            parent.remove(ui);
            getUI(context).getValues().repaint();
            // on doit recharger les clefs

            context.saveSelectedKey();

            reloadKeys(getUI(context));
        } else {
            ui.revalidate();
        }
    }

    /**
     * Création d'un nouveau bundle utilistateur
     *
     * @param context
     */
    public void createBundle(I18nEditorContext context) {
//        // Ouverture de la fenêtre de création
//        CreateBundleUI createBundle = new CreateBundleUI(ui);
//        createBundle.setVisible(true);
//
//        String bundle = createBundle.getBundle();
//
//        if (bundle != null) {
//            // Ajout du nouveau bundle à l'écran et dans le menu
//
////            I18nEditorContext context = ui.getContext();
//            //List<String> bundlesI18n = context.getBundlesI18n();
//            createBundleChekBoxMenu(ui, bundle);
//            //bundlesI18n.add(bundle);
//            reloadValues(ui);
//        }
    }

    public void createBundle(I18nEditorContext context, String bundle) {
//        // Ouverture de la fenêtre de création
//        CreateBundleUI createBundle = new CreateBundleUI(ui);
//        createBundle.setVisible(true);
//
//        String bundle = createBundle.getBundle();
//
//        if (bundle != null) {
//            // Ajout du nouveau bundle à l'écran et dans le menu
//
////            I18nEditorContext context = ui.getContext();
//            //List<String> bundlesI18n = context.getBundlesI18n();
//            createBundleChekBoxMenu(ui, bundle);
//            //bundlesI18n.add(bundle);
//            reloadValues(ui);
//        }
    }

    /**
     * Création d'un nouveau bundle utilistateur
     *
     * @param context
     */
    public void createPackage(I18nEditorContext context) {
//        // Ouverture de la fenêtre de création
//        CreatePackageUI createBundle = new CreatePackageUI(ui);
//        createBundle.setVisible(true);
//
//        String bundle = createBundle.getBundle();
//
//        if (bundle != null) {
//            // Ajout du nouveau bundle à l'écran et dans le menu
//
////            I18nEditorContext context = ui.getContext();
////            List<String> bundlesI18n = context.getBundlesI18n();
//            createPackageChekBoxMenu(ui, bundle);
//            //bundlesI18n.add(bundle);
//            reloadKeys(ui);
//            reloadValues(ui);
//        }
    }

    public void showConfig(I18nEditorContext context) {
        I18nEditorUI ui = getUI(context);

        ConfigUIModelBuilder builder = new ConfigUIModelBuilder();

        builder.createModel(ui.getContext().getConfig());

        //TODO Add callbacks

//        builder.registerCallBack(
//                "application",
//                n_("i18neditor.action.reload.application"),
//                UIHelper.createActionIcon("reload-application"),
//                reloadApplicationCallback
//          );

        builder.addOption(Option.CONFIG_FILE);
        builder.addOption(Option.PROJECTS_DIRECTORY);
        builder.addOption(Option.TMP_DIRECTORY);
//
//        model.addCategory(
//                n_("i18neditor.config.category.directories"),
//                n_("i18neditor.config.category.directories.description"),
//                Option.CONFIG_FILE,
//                Option.PROJECTS_DIRECTORY,
//                Option.TMP_DIRECTORY);

        builder.addCategory(
                n_("i18neditor.config.category.ui"),
                n_("i18neditor.config.category.ui.description")
        );

        builder.addOption(Option.FULL_SCREEN);
        builder.addOption(Option.LOCALE);
//
//        model.addCategory(
//                n_("i18neditor.config.category.ui"),
//                n_("i18neditor.config.category.ui.description"),
//                Option.FULL_SCREEN,
//                Option.LOCALE);

        ConfigUIModel model = builder.flushModel();

        ConfigUIHelper configUIHelper = new ConfigUIHelper(context.getConfig());
        ConfigUI configUI = configUIHelper.buildUI(ui, "default");
//                context, model, "i18neditor.config.category.ui");

        configUIHelper.displayUI(ui, false);
//        configUI.showInDialog(ui, ui != null);
    }

    public void showHelp(JAXXContext context, String helpId) {
//        ObserveMainUI mainUI = getUI(context);
//
//        ObserveHelpBroker helpBroker = context.getContextValue(ObserveHelpBroker.class);
//
//        if (mainUI == null) {
//            log.info("no mainUI, open in autonome frame");
//            // ouvrir dans une fenetre dedie
//            helpBroker.showHelpSet();
//            return;
//        }
//
//        JHelp ui = mainUI.getHelp();
//
//        if (helpId == null) {
//            helpId = helpBroker.getDefaultID();
//        }
//        log.debug("show help " + helpId);
//        ui.setCurrentID(helpId);
//
//        mainUI.setContextValue(mainUI.getMode(), "oldMode");
//        mainUI.setMode(ObserveUIMode.HELP);
//    }
//
//    public void closeHelp(JAXXContext context) {
//        ObserveMainUI mainUI = getUI(context);
//        ObserveUIMode oldMode = mainUI.getContextValue(ObserveUIMode.class, "oldMode");
//        if (oldMode == null) {
//            // on regarde si une base est chargee
//            ObserveDataContext dataContext = context.getContextValue(ObserveDataContext.class);
//            StorageService<?> mainStorage = dataContext.getStorage();
//
//            if (mainStorage == null) {
//                oldMode = ObserveUIMode.NO_DB;
//            } else {
//                oldMode = ObserveUIMode.DB;
//            }
//        }
//        mainUI.setMode(oldMode);
    }

    public void gotoSite(I18nEditorContext context) {

        I18nEditorConfig config = context.getConfig();

        URL siteURL = config.getOptionAsURL("application.site.url");

        log.info("goto " + siteURL);
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(siteURL.toURI());
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    public void showAbout(I18nEditorContext context) {

        I18nEditorUI ui = getUI(context);

        AboutPanel about = new AboutPanel(ui);
        about.setTitle(_("i18neditor.title.about"));
        about.setAboutText(_("i18neditor.about.message"));
        about.setBottomText(context.getConfig().getCopyrightText());
//        about.setIconPath("/icons/logo-OT_web.png");
        about.setLicenseFile("META-INF/nuiton-i18n-editor-LICENSE.txt");
        about.setThirdpartyFile("META-INF/nuiton-i18n-editor-THIRD-PARTY.txt");
        about.init();
        about.showInDialog(ui, true);
    }

    public void showStorageInfo(I18nEditorContext context) {

        I18nEditorUI ui = getUI(context);

        String text = null;
        if (context.getProject() == null) {
            text = _("i18neditor.message.no.project.loaded");
        } else {
            text = context.getProject().toString();
        }
        JOptionPane.showMessageDialog(
                ui,
                text,
                _("i18neditor.title.project.info"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Méthode pour lancer l'assistant de creation de projet.
     *
     * @param rootContext le context applicatif
     */
    public void createProjectUI(final JAXXContext rootContext) {
        boolean canContinue = ensureModification(rootContext);
        if (!canContinue) {
            return;
        }

        final I18nEditorUI mainUI = getUI(rootContext);

        new WizardUILancher<ProjectStep, ProjectUIModel, ProjectUI>(rootContext, mainUI, ProjectUI.class, ProjectUIModel.class) {

            @Override
            protected void init(ProjectUI ui) {
                ProjectUIModel model = ui.getModel();
                Set<I18nProjectProvider<?>> providers = I18nProjectFactory.getProviders();
                if (!providers.isEmpty()) {
                    model.setType(providers.iterator().next());
                }
            }

            @Override
            protected void doAction(ProjectUI ui) {
                log.info(ui.getName());
                ProjectUIModel model = ui.getModel();

                I18nProject project = null;
                I18nProjectProvider<?> type = model.getType();
                project = I18nProjectFactory.newProject(type.getType(), model);
                try {
                    if (project.isStoreProject()) {
                        // ajout du projet dans la liste des projets connus
                        rootContext.getContextValue(I18nEditorConfig.class).getProjects().add(project.getName());
                        // on enregistre la definition du projet
                        project.saveDefinition();
                    }
                    project.load();
                    I18nEditorContext.PROJECT_DEF.setContextValue(rootContext, project);
                } catch (IOException ex) {
                    log.error(ex.getMessage(), ex);
                }
            }

            @Override
            protected void doCancel(ProjectUI ui) {
                super.doCancel(ui);

            }
        }.start();
    }

    /**
     * Méthode pour lancer l'assistant de mise a jour de projet.
     *
     * @param context le context applicatif
     */
    public void editProject(final I18nEditorContext context) {
        boolean canContinue = ensureModification(context);
        if (!canContinue) {
            return;
        }

        final I18nEditorUI mainUI = getUI(context);

        new WizardUILancher<ProjectStep, ProjectUIModel, ProjectUI>(context, mainUI, ProjectUI.class, ProjectUIModel.class) {

            @Override
            protected void doAction(ProjectUI ui) {
                log.info(ui.getName());
                ProjectUIModel model = ui.getModel();
                I18nProject project = null;
                I18nProjectProvider<?> type = model.getType();
                project = I18nProjectFactory.newProject(type.getType(), model);
                try {
                    if (project.isStoreProject()) {
                        if (!context.getConfig().getProjects().contains(project.getName())) {
                            // ajout du projet dans la liste des projets connus
                            context.getConfig().getProjects().add(project.getName());
                        }
                        // on enregistre la definition du projet
                        project.saveDefinition();
                    }
                    project.load();
                    I18nEditorContext.PROJECT_DEF.setContextValue(context, project);
                } catch (IOException ex) {
                    log.error(ex.getMessage(), ex);
                }
            }

            @Override
            protected void doCancel(ProjectUI ui) {
                super.doCancel(ui);

            }
        }.start();
    }

    public void deleteProject(I18nEditorContext context) {
        JComboBox box = new JComboBox();
        List<String> projects = new ArrayList<String>(context.getConfig().getProjects());
        Collections.sort(projects);
        box.addItem("");
        for (String p : projects) {
            box.addItem(p);
        }
        JOptionPane.showMessageDialog(getUI(context), box, _("i18neditor.choose.project.to.delete"), JOptionPane.INFORMATION_MESSAGE);

        String selectedProject = (String) box.getSelectedItem();
        if (!selectedProject.isEmpty()) {
            File f = context.getConfig().getProjectStore(selectedProject);
            f.delete();
            context.getConfig().getProjects().remove(selectedProject);
            log.info("project ot delete : " + selectedProject);
            context.firePropertyChange("projects", null, context.getConfig().getProjects());
        }
    }

    /**
     * Charger un projet.
     *
     * @param context     le context applicatif
     * @param projectFile le fichier de definition du projet a ouvrir
     */
    public void loadProject(I18nEditorContext context, File projectFile) {
        FileInputStream stream = null;
        try {
            I18nProject project = I18nProjectFactory.newProject(projectFile);

            project.setStoreFile(projectFile);
            project.load();
            I18nEditorContext.PROJECT_DEF.setContextValue(context, project);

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

    protected void openProjectUI(I18nEditorUI ui, I18nProject project) {
        if (ui == null) {
            return;
        }
        if (log.isDebugEnabled()) {
            log.debug("opening project ui for " + project);
        }

        List<Locale> selectedLocales = project.getSelectedBundles();
        List<String> selectedPackages = project.getSelectedPackages();
        JMenu menuPackages = ui.getMenuPackages();
        for (String packageName : project.getPackages()) {
            boolean selected = selectedPackages.contains(packageName);
            JCheckBoxMenuItem checkBoxMenuItem = new PackageCheckBoxMenuUI(ui, packageName, selected);
            menuPackages.add(checkBoxMenuItem);
        }

        JMenu menuBundles = ui.getMenuBundles();
        for (Locale l : project.getBundles()) {
            boolean selected = selectedLocales.contains(l);
            JCheckBoxMenuItem checkBoxMenuItem = new BundleCheckBoxMenuUI(ui, l, selected);
            menuBundles.add(checkBoxMenuItem);
        }

        // Initialisation des données
        reloadKeys(ui);
    }

    protected void closeProjectUI(I18nEditorUI ui, I18nProject project) {

        if (ui == null) {
            return;
        }

        if (log.isDebugEnabled()) {
            log.debug("closing project ui for " + project);
        }
        JMenu menu = ui.getMenuBundles();
        Component[] components = menu.getMenuComponents();
        for (Component c : components) {
            if (c instanceof JCheckBoxMenuItem) {
                menu.remove(c);
            }
        }
        menu = ui.getMenuPackages();
        components = menu.getMenuComponents();
        for (Component c : components) {
            if (c instanceof JCheckBoxMenuItem) {
                menu.remove(c);
            }
        }
        ui.getValues().removeAll();
        ui.getTreeModel().setKeys(new String[0]);
        ui.getValues().repaint();
    }

    /**
     * Recharge les clés dans l'arbre des propriétés en fonction des paquetages
     *
     * @param ui
     */
    protected void reloadKeys(I18nEditorUI ui) {
        I18nEditorContext context = ui.getContext();
        I18nProject project = context.getProject();
        if (project == null) {
            return;
        }

        // on supprime la selection (elle sera repositionnee ensuite si necessaire)
        ui.getTreeSelectionModel().clearSelection();

        // construction du nouveau model
        String[] keys = project.getKeys();
        PropertiesTreeModel model = ui.getTreeModel();
        log.info("wil use " + keys.length + " keys");
        model.setKeys(keys);
        ui.getTree().repaint();
        reSelectSelectedKey(ui);
    }

    public void reSelectSelectedKey(I18nEditorUI ui) {

        I18nEditorContext context = ui.getContext();
        // recuperation de l'ancienne clef selectionne
        String selectedKey = context.getSelectedKey();
        if (selectedKey == null) {
            // on recherche dans une seconde entree du context
            // positionne explicitement par le developpeur
            // ceci est necessaire car le model est reconstruit a chaque
            // nouvelle ui (changement de langue,...) et on perd donc l'information
            // sur selectedKey due a un binding...
            selectedKey = context.popSelectedKey();
            if (selectedKey != null && !ui.getTreeModel().containsKey(selectedKey)) {
                selectedKey = null;
            }
            context.setSelectedKey(selectedKey);
        }
        log.info(selectedKey);
    }

    /**
     * Recharge les valeurs de la clef selectionnee dans l'arbre de navigation.
     *
     * @param ui
     */
    protected void reloadValues(I18nEditorUI ui) {
        String key = ui.getContext().getSelectedKey();
        reloadValues(ui, key);
    }

    /**
     * Recharge les valeurs d'une clef donnee.
     *
     * @param ui
     * @param key la clef de traduction dont on va editer les traductions
     */
    protected void reloadValues(I18nEditorUI ui, String key) {
        I18nEditorContext context = ui.getContext();
        I18nProject project = context.getProject();
        if (project == null) {
            return;
        }

        JPanel valuesUI = ui.getValues();
        valuesUI.removeAll();

        if (log.isDebugEnabled()) {
            log.debug("for key : " + key);
        }

        if (key != null) {
            List<String> packagesI18n = project.getSelectedPackages();

            for (String p : packagesI18n) {
                Map<Locale, String> values = project.getValues(p, key);
                if (values != null && !values.isEmpty()) {
                    BundleValuesUI bundleValuesUI = new BundleValuesUI(context);
                    bundleValuesUI.setPackageName(p);
                    bundleValuesUI.setKey(key);
                    if (log.isDebugEnabled()) {
                        log.debug("adding package " + p);
                    }
                    bundleValuesUI.setBundles(new ArrayList<Locale>(values.keySet()));
                    for (Map.Entry<Locale, String> e : values.entrySet()) {
                        BundleValueUI v = new BundleValueUI(bundleValuesUI);
                        v.setBundle(e.getKey());
                        if (log.isDebugEnabled()) {
                            log.debug("  - adding locale " + e.getKey());
                        }
                        v.setKey(key);
                        v.setPackageName(p);
                        v.setInitialValue(e.getValue());
                        bundleValuesUI.getBundlesContent().add(v);
                    }
                    valuesUI.add(bundleValuesUI);
                }
            }
        }

        JScrollPane valuesView = ui.getValuesView();
        valuesView.validate();
        valuesView.repaint();
    }

    /**
     * Test if there is some modification on screen,
     *
     * @param rootContext the context
     * @return {@code true} if no more modification is detected
     * @throws IllegalArgumentException if rootContext is null
     */
    protected boolean ensureModification(JAXXContext rootContext) throws IllegalArgumentException {
        if (rootContext == null) {
            throw new IllegalArgumentException("rootContext can not be null");
        }
        I18nEditorUI ui = getUI(rootContext);
        if (ui == null) {
            // no ui, so no modification
            return true;
        }
        return true;
    }

    protected I18nEditorUI getUI(JAXXContext context) {
        I18nEditorUI ui;
        if (context instanceof I18nEditorUI) {
            ui = (I18nEditorUI) context;
        } else if (context instanceof I18nEditorContext) {
            ui = ((I18nEditorContext) context).getMainUI();
        } else {
            ui = I18nEditorContext.MAIN_UI_ENTRY_DEF.getContextValue(context);
        }
        return ui;
    }
}
