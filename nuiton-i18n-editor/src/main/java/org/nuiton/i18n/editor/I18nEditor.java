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

import jaxx.runtime.JAXXUtil;
import jaxx.runtime.SwingUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.I18n;
import org.nuiton.i18n.editor.ui.I18nEditorUI;
import org.nuiton.i18n.editor.ui.I18nEditorUIHandler;
import org.nuiton.i18n.init.DefaultI18nInitializer;
import org.nuiton.util.StringUtil;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

import static org.nuiton.i18n.I18n.t;

/**
 * L'application.
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class I18nEditor {

    private static long startingTime = System.nanoTime();

    /** to use log facility, just put in your code: log.info(\"...\"); */
    private static Log log = LogFactory.getLog(I18nEditor.class);

    /**
     * Lancement de l'interface
     *
     * @param args path to manage
     * @throws IOException if any IO exception
     */
    public static void main(String[] args) throws IOException {

        startingTime = System.nanoTime();
        log.info("I18nEditor start at " + new Date() + " args: " + Arrays.toString(args));

        I18n.init(new DefaultI18nInitializer("nuiton-i18n-editor-i18n"), Locale.getDefault());

        try {

            I18nEditorContext context = init(args);

            log.info(t("i18neditor.init.context.done", StringUtil.convertTime(startingTime, System.nanoTime())));

            JAXXUtil.checkJAXXContextEntry(context, JAXXUtil.newContextEntryDef(I18nEditorConfig.class));

            I18nEditorConfig config = context.getContextValue(I18nEditorConfig.class);

            config.doAction(I18nEditorConfig.Step.AfterInit.ordinal());

            if (config.isDisplayMainUI()) {

                I18nEditorUIHandler uiHandler = context.getContextValue(I18nEditorUIHandler.class);

                //uiHandler.openProject(context);

                final I18nEditorUI ui = uiHandler.initUI(context, config.isFullScreen());

                log.info(t("i18neditor.init.ui.done"));

                SwingUtilities.invokeLater(new Runnable() {

                    @Override
                    public void run() {
                        ui.setVisible(true);
                    }
                });

            } else {
                System.exit(0);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            System.exit(1);
        }

    }

    public static I18nEditorContext init(String... args) throws Exception {
        // to enable javassist on webstart, must remove any securityManager,
        // see if this can be dangerous (should not be since jnlp is signed ?)
        // moreover it speeds up the loading :)
        System.setSecurityManager(null);

        long t0 = System.nanoTime();

        //I18n.setUniqueBundleName("nuiton-i18n-editor-i18n");

        Runtime.getRuntime().addShutdownHook(new Thread("shutdown observe") {

            @Override
            public void run() {
                try {
                    super.run();

                    I18nEditorContext.get().close();

                    // force to kill main thread

                    log.info(t("i18neditor.init.closed", new Date()));
                    Runtime.getRuntime().halt(0);
                } catch (Exception ex) {
                    log.error("error while closing " + ex.getMessage(), ex);
                    Runtime.getRuntime().halt(1);
                }
            }
        });

        // init root context
        I18nEditorContext context = I18nEditorContext.get();

        // init config
        I18nEditorConfig config = context.getConfig();
        config.parse(args);

        // init i18n
        I18n.init(new DefaultI18nInitializer("nuiton-i18n-editor-i18n"), config.getLocale());

        log.info(t("i18neditor.message.config.loaded", config.getVersion()));

        // prepare ui look&feel and load ui properties
        try {
            SwingUtil.initNimbusLoookAndFeel();
        } catch (Exception e) {
            // could not find nimbus look-and-feel
            log.warn(t("i18neditor.warning.nimbus.landf"));
        } catch (Throwable e) {
            log.warn(t("i18neditor.warning.no.ui"), e);
            // pas d'environnement d'ui
            config.setCanUseUI(false);
        }

        if (config.isCanUseUI()) {
            // chargement de la configuration des uis
            SwingUtil.loadUIConfig(I18nEditorConfig.APPLICATION_PROPERTIES, null);
        }

        if (log.isDebugEnabled()) {
            log.debug("init done in " + StringUtil.convertTime(t0, System.nanoTime()));
        }
        return context;
    }

    public void help() {
        I18nEditorContext context = I18nEditorContext.get();
        I18nEditorConfig config = context.getConfig();
        System.out.println(I18n.t("i18neditor.message.help.usage", config.getVersion()));
        System.out.println("Options (set with --option <key> <value>:");
        for (I18nEditorConfig.Option o : I18nEditorConfig.Option.values()) {
            System.out.println("\t" + o.key + "(" + o.defaultValue + "):" + o.description);
        }

        System.out.println("Actions:");
        for (I18nEditorConfig.Action a : I18nEditorConfig.Action.values()) {
            System.out.println("\t" + Arrays.toString(a.aliases) + "(" + a.action + "):" + a.description);
        }
        disableMainUI();
    }

    public void configure() {
        if (log.isDebugEnabled()) {
            log.debug(this);
        }
        I18nEditorContext context = I18nEditorContext.get();
        I18nEditorConfig config = context.getConfig();
        I18nEditorUIHandler handler = context.getContextValue(I18nEditorUIHandler.class);
        handler.showConfig(context);
        config.setDisplayMainUI(false);
    }

    /** Désactiver la possiblite de lancer l'ui principale. */
    public void disableMainUI() {
        if (log.isDebugEnabled()) {
            log.debug(this);
        }
        I18nEditorContext context = I18nEditorContext.get();
        I18nEditorConfig config = context.getConfig();
        config.setDisplayMainUI(false);
    }
}
