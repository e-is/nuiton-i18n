/* 
 * *##% 
 * I18n :: Maven Plugin
 * Copyright (C) 2007 - 2010 CodeLutin
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 *
 * You should have received a copy of the GNU General Lesser Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-3.0.html>.
 * ##%*
 */
package org.nuiton.i18n.plugin.parser;

import org.nuiton.i18n.plugin.AbstractI18nMojo;
import org.nuiton.io.FileUpdater;
import org.nuiton.io.SortedProperties;
import org.nuiton.plugin.PluginHelper;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Abstract implementation for parsing goal.
 *
 * @author tony
 */
public abstract class AbstractI18nParserMojo extends AbstractI18nMojo {
// implements Parser {

    /** @return the outGetter to use for the instance (java.getter,...) */
    protected abstract String getOutGetter();

//    /** @return the starting regex expression to catch keys in key modifier */
//    protected abstract String getKeyModifierStart();
//
//    /** @return the ending regex expression to catch keys in key modifier */
//    protected abstract String getKeyModifierEnd();

    /** @return the default includes to add to directory scanner */
    protected abstract String[] getDefaultIncludes();

    /** @return the default excludes to add to directory scanner */
    protected abstract String[] getDefaultExcludes();

    /** @return the default src directory to use in directory scanner */
    protected abstract File getDefaultBasedir();

    public abstract FileParser newFileParser();

    public abstract FileUpdater newFileUpdater(SourceEntry entry);

    /**
     * Active la modification de cle.
     * <p/>
     * Note: par defaut, on ne l'active pas (build sur serveur non ui).
     * <p/>
     * Note: Ce paramètre n'est plus actif, la fonctionnalité n'est plus
     * disponible et sera remplacé par un autre goal.
     *
     * @parameter expression="${i18n.keysModifier}" default-value="false"
     * @deprecated since 1.1.1, will no more used
     */
    @Deprecated
    protected boolean keysModifier;

    /**
     * treate default entry
     *
     * @parameter expression="${i18n.treateDefaultEntry}" default-value="true"
     */
    protected boolean treateDefaultEntry;

    /**
     * Source entries (src+includes+excludes) .
     *
     * @parameter expression="${i18n.entries}"
     */
    protected I18nSourceEntry[] entries;

    /**
     * flag to display touched files while parsing.
     * <p/>
     * Note: the value will be always <code>true</code> if {@link #verbose} is
     * set at <code>true</code>.
     *
     * @parameter expression="${i18n.showTouchedFiles}" default-value="${maven.verbose}"
     * @since 0.9
     */
    protected boolean showTouchedFiles;

    /**
     * flag to save at eachfile treated the getter file
     *
     * @parameter expression="${i18n.safeMode}" default-value="false"
     * @since 0.9
     * @deprecated since 1.1.1, no more used
     */
    @Deprecated
    protected boolean safeMode;

    /**
     * flag to save previous getter in a backup before doing parsing.
     * <p/>
     * Note: by default, do not perform backup (but it was here originaly so let
     * it possible...)
     *
     * @parameter expression="${i18n.backupGetter}" default-value="false"
     * @since 1.0.2
     */
    protected boolean backupGetter;


    /**
     * To force reparse of all sources.
     *
     * @parameter expression="${i18n.force}" default-value="false"
     * @since 1.2
     */
    protected boolean force;

    /** Liste des évènements */
//    protected List<ParserEvent> events = new ArrayList<ParserEvent>();

    private SortedProperties result;

    protected SortedProperties oldParser;

    protected SortedProperties oldLanguage;

//    protected int fileTreated;

    protected long t0;

//    protected boolean touchFile;

//    protected List<File> treadedFiles;

    ParserThread thread;

    public boolean isStrictMode() {
        return strictMode;
    }

    public boolean isForce() {
        return force;
    }

    public SortedProperties getResult() {
        return result;
    }

    @Override
    public void init() throws Exception {
        super.init();
        t0 = System.nanoTime();
        result = new SortedProperties(encoding);
        oldParser = new SortedProperties(encoding);
        oldLanguage = new SortedProperties(encoding);
        createDirectoryIfNecessary(out);
//        // evenements
//        if (keysModifier) {
//            addParserEvent(KeysModifier.getInstance(
//                    getKeyModifierStart(), getKeyModifierEnd(), encoding));
//        }

        // check there is something to treate
        if ((entries == null || entries.length == 0) && !treateDefaultEntry) {
            // nothing to do
            throw new IllegalStateException(
                    "No entry defined and treateDefaultEntry is false, " +
                    "will skip the goal.");
        }

        if (verbose && entries != null && entries.length > 0) {
            if (getLog().isInfoEnabled()) {

                getLog().info("detected entries : " + entries.length);
                for (SourceEntry e : entries) {
                    getLog().info(e.toString() + ", specific goal ? " +
                                  e.getSpecificGoal());
                }
            }
        }

//        treadedFiles = new ArrayList<File>();

        thread = new ParserThread(result);
    }

    @Override
    protected void doAction() throws Exception {
        if (!silent && safeMode) {
            getLog().info("config - safeMode is on (could be slower).");
        }
        if (!silent && strictMode) {
            getLog().info("config - strictMode is on (all files will be" +
                          " parsed).");
        }
        if (!silent && force) {
            getLog().info("config - force is on (all files will be" +
                          " parsed).");
        }

        // Reprise sur un ancien parsing
        File oldParserFile = getGetterFile(out, getOutGetter(), true);
        File saveFile = getBackupFile(oldParserFile);

        oldParser.load(oldParserFile);
        if (backupGetter) {
            backupFile(oldParserFile);
        }

        // Anciennes cles disponnibles
        //fixme : pourquoi on utilise un bundle precis ? le premier ici,
        // je ne comprends pas
        File oldLanguageFile = getI18nFile(src, artifactId, locales[0], true);

        oldLanguage.load(oldLanguageFile);

        thread.start();

        // Parsing
        if (treateDefaultEntry) {
            addDefaultEntry();
        }

        for (I18nSourceEntry entry : entries) {

            boolean skip = entry.init(this);

            if (skip) {
                if (!silent && verbose) {
                    getLog().info("skip - " + entry.getSkipMessage());
                }
                continue;
            }

            if (!silent) {
                getLog().info("start entry " + entry.toString());
                getLog().info("incoming file(s) : " + entry.getFoudFiles());
            }

            // launch parser for found files
            String[] files = entry.getFiles();
            for (int i = 0, max = files.length; i < max; i++) {
                String file1 = files[i];
                String fileName = entry.getBasedir().getAbsolutePath() +
                                  File.separator + file1;
                File file = new File(fileName);
                thread.addFile(newFileParser(), file);
            }
        }

        if (getLog().isDebugEnabled()) {
            getLog().debug("ask to terminate " + thread);
        }

        thread.terminatesAndWaits();

        List<File> treadedFiles = thread.getTreatedFiles();
        List<File> touchedFiles = thread.getTouchedFiles();

        // Suppression du fichier sauvegarder
        if (!backupGetter) {
            deleteFile(saveFile);
        }

        if (treadedFiles.isEmpty()) {
            if (!silent) {
                getLog().info("Nothing was parsed - all files are up to date.");
            }
        } else {
            if (showTouchedFiles) {
                for (File f : touchedFiles) {
                    getLog().info("touch " + f);
                }
            }
            if (!silent) {
                int i = touchedFiles.size();
                int max = treadedFiles.size();
                getLog().info(getLogEntry(
                        "Parsing is done. [treated file(s) : " + i + '/' +
                        max + "]", max, 0, t0));
            }
            saveGetterFile();
            addGetter();
        }

        thread.clear();
    }

//    @Override
//    public void parse() throws IOException {
//        if (treateDefaultEntry) {
//            addDefaultEntry();
//        }
//
//        for (I18nSourceEntry entry : entries) {
//
//            boolean skip = entry.init(this);
//
//            if (skip) {
//                if (!silent && verbose) {
//                    getLog().info("skip - " + entry.getSkipMessage());
//                }
//                continue;
//            }
//
//            if (!silent) {
//                getLog().info("start entry " + entry.toString());
//                getLog().info("incoming file(s) : " + entry.getFoudFiles());
//            }
//
//            // launch parser for found files
//            String[] files = entry.getFiles();
//            for (int i = 0, max = files.length; i < max; i++) {
//                String file1 = files[i];
//                String fileName = entry.getBasedir().getAbsolutePath() +
//                                  File.separator + file1;
//                File file = new File(fileName);
//                thread.addFile(newFileParser(), file);
//            }
//        }
//    }

    /**
     * Add the default entry to entries given in configuration.
     * <p/>
     * This is a convinient method to simplify the configuration of the plugin.
     */
    protected void addDefaultEntry() {
        if (verbose) {
            getLog().info("add default entry");
        }
        boolean hasEntries = entries != null && entries.length > 0;
        I18nSourceEntry[] tmp =
                new I18nSourceEntry[hasEntries ? entries.length + 1 : 1];
        if (hasEntries) {
            System.arraycopy(entries, 0, tmp, 0, entries.length);
        }
        tmp[tmp.length - 1] = new I18nSourceEntry();
        entries = tmp;
    }

    /**
     * Save the result in the getter file.
     *
     * @throws IOException if any io pb
     */
    protected void saveGetterFile() throws IOException {
        File getterFile = getGetterFile(out, getOutGetter(), false);
        result.store(getterFile);
    }

//    /**
//     * Ajoute un évènement
//     *
//     * @param parserEvent l'évènement d'ajout
//     */
//    protected void addParserEvent(ParserEvent parserEvent) {
//        events.add(parserEvent);
//    }
//
//    /**
//     * Supprime un évènement
//     *
//     * @param parserEvent l'évènement de suppression
//     */
//    protected void removeParserEvent(ParserEvent parserEvent) {
//        events.remove(parserEvent);
//    }

    /**
     * Construit une chaine de log formatée.
     *
     * @param msg     le prefix du message
     * @param nbFiles le nombre de fichiers actuellement traités
     * @param time    le time de traitement de ce fichier
     * @param all     le temps de traitement de tous les fichiers
     * @return la chaine de log formatée
     */
    public static String getLogEntry(String msg,
                                     int nbFiles,
                                     long time,
                                     long all) {
        long now = System.nanoTime();
        long delta = now - time;
        String s = msg;
        if (time > 0 && all == 0) {
            s += " (" + PluginHelper.convertTime(delta) + ")";
        }
        if (all > 0) {
            s += "(total time:" + PluginHelper.convertTime(now - all) + ")";
        }
        if (nbFiles > 0) {
            s += " ( ~ " +
                 PluginHelper.convertTime((now - all) / nbFiles) + " / file)";
        }
        return s;
    }
}
