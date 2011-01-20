/*
 * #%L
 * I18n :: Api
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2004 - 2010 CodeLutin
 * %%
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
 * #L%
 */

package org.nuiton.i18n;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.init.ClassPathI18nInitializer;
import org.nuiton.i18n.init.DefaultI18nInitializer;
import org.nuiton.i18n.init.I18nInitializer;

import java.util.Arrays;
import java.util.Locale;

/**
 * New generation I18n class.
 * <p/>
 * <b>Note:</b> This class replace the previous one in project {@code
 * nuiton-utils}.
 * <p/>
 * This class is a facility for internationalization. To use it in your soft,
 * you can either : <ul> <li> import the org.nuiton.i18n.I18n class, <li> init
 * the translation support with the init(String language) or init(String
 * language, String country), init(Localelocale) static methods in your main, (
 * eg: I18n.init("fr","FR") ) <li> call the translate static method for each
 * sentence, ( eg: I18n.l_("hello you !") ) <li> create a resource file for each
 * language following the naming convention given in the
 * java.util.ResourceBundle javadoc and translate all the sentence. </ul>
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 1.1
 */
public class I18n {

    /** Logger */
    private static final Log log = LogFactory.getLog(I18n.class);

    public static final String ISO_8859_1_ENCONDING = "ISO-8859-1";

    public static final String UTF_8_ENCONDING = "UTF-8";

    public static final String DEFAULT_ENCODING = ISO_8859_1_ENCONDING;

    public static final Locale DEFAULT_LOCALE = Locale.UK;

    /** I18n initializer */
    protected static I18nInitializer initializer;

    /** I18n store of languages */
    protected static I18nStore store;

    /** Filtre a appliquer avant de retourner les chaines */
    protected static I18nFilter filter;

    public static final Object[] EMPTY_OBJECT_ARRAY = new Object[0];

    /**
     * Sets the initializer to use to init the I18n system.
     * <p/>
     * You must inovke this method before any invocation of methods {@code
     * init(XXX)}.
     *
     * @param initializer the initializer to set.
     * @see DefaultI18nInitializer
     */
    public static void setInitializer(I18nInitializer initializer) {
        I18n.initializer = initializer;
    }

    /**
     * Change le filtre des chaines traduites
     *
     * @param filter l'objet filtre a utiliser
     */
    public static void setFilter(I18nFilter filter) {
        I18n.filter = filter;
    }

    /** Initialise la librairie avec encoding par defaut et locale par defaut */
    public static void init() {
        init(null);
    }

    /**
     * Initialise la librairie
     *
     * @param language une chaine representant la langue à utiliser fr, en, ...
     * @param country  une chaine representant le pays à utiliser FR, GB, ...
     */
    public static void init(String language, String country) {
        init(I18nUtil.newLocale(language, country));
    }

    /**
     * Initialize the library for given <code>locale</code> with {@link
     * #DEFAULT_ENCODING}.
     *
     * @param locale language to use
     */
    public static void init(Locale locale) {
        if (locale == null) {

            // use default locale
            locale = I18nUtil.newLocale(null, null);
        }

        // let the store use this locale
        getStore().setLanguage(locale);
    }

    /**
     * Retourne la chaine traduite si possible dans la locale demandée.
     *
     * @param locale  la locale dans lequel on souhaite la traduction
     * @param message la chaine a traduire
     * @return la traduction si possible ou la chaine passee en parametre
     *         sinon.
     * @since 2.1
     */
    public static String l_(Locale locale, String message) {

        // if the key to translate is null, just return null
        if (message == null) {
            return null;
        }

        I18nLanguage language = getLanguage(locale);
        String result = message;
        if (language != null) {
            result = language.translate(message);
        }
        return applyFilter(result);
    }

    /**
     * Retourne la chaine traduite si possible dans la locale demandée.
     *
     * @param locale  la locale dans lequel on souhaite la traduction
     * @param message message formate avec la meme syntaxe que {@link
     *                String#format}
     * @param args    les parametres pour le message.
     * @return la traduction si possible ou la chaine passee en parametre
     *         sinon.
     * @since 2.1
     */
    public static String l_(Locale locale, String message, Object... args) {

        // if the key to translate is null, just return null
        if (message == null) {
            return null;
        }

        I18nLanguage language = getLanguage(locale);
        String result = message;
        if (language != null) {
            result = language.translate(message);
        }
        try {
            return applyFilter(String.format(result, args));
        } catch (Exception eee) {
            try {
                return applyFilter(String.format(message, args));
            } catch (Exception zzz) {
                if (log.isWarnEnabled()) {
                    log.warn(
                            _("nuitonutil.error.i18n.untranslated.message", message),
                            zzz);
                }
                return applyFilter(message);
            }
        }
    }

    /**
     * Retourne la chaine traduite si possible.
     *
     * @param message la chaine a traduire
     * @return la traduction si possible ou la chaine passee en parametre
     *         sinon.
     */
    public static String _(String message) {

        // if the key to translate is null, just return null
        if (message == null) {
            return null;
        }

        // get current locale (from the language in the store)
        Locale locale = getCurrentLanguage().getLocale();

        // translate with this locale
        String result = l_(locale, message);
        return result;
    }

    /**
     * Retourne la chaine traduite si possible.
     *
     * @param message message formate avec la meme syntaxe que {@link
     *                String#format}
     * @param args    les parametres pour le message.
     * @return la traduction si possible ou la chaine passee en parametre
     *         sinon.
     */
    public static String _(String message, Object... args) {

        // if the key to translate is null, just return null
        if (message == null) {
            return null;
        }

        // get current locale (from the language in the store)
        Locale locale = getCurrentLanguage().getLocale();

        // translate with this locale
        String result = l_(locale, message, args);
        return result;
    }

    /**
     * Retourne la chaine passée en argument.
     * <p/>
     * Utile surtout pour collecter les chaines et ne pas les traduires à leur
     * apparition.
     * <p/>
     * Par exemple :
     * <pre>String key = "nuitonutils.key";
     * String result = l_(key)</pre>
     * fonctionnera, mais la chaine n'aura pas été marquée comme devant être
     * internationalisé.
     * <p/>
     * Tres utile par exemple, pour crée des objets non internationnalisé, et
     * devant être traduit seulement à leur lecture suivant la locale du lecteur
     * et non du créateur.
     *
     * @param message message formate avec la meme syntaxe que {@link
     *                String#format(String, Object...)}
     * @param args    les parametres pour le message.
     * @return le message passe en argument mais formatté avec les parametres
     */
    public static String n_(String message, Object... args) {
        try {
            return String.format(message, args);
        } catch (Exception eee) {
            if (log.isWarnEnabled()) {
                log.warn(
                        _("nuitonutil.error.i18n.unformated.message", message, Arrays.toString(args)),
                        eee);
            }
            return message;
        }
    }

    /**
     * Retourne la chaine passé en argument.
     * <p/>
     * Utile surtout pour collecter les chaines et ne pas les traduires à leur
     * apparition.
     * <p/>
     * Par exemple :
     * <pre>String key = "nuitonutils.key";
     * String result = l_(key)</pre>
     * fonctionnera, mais la chaine n'aura pas été marquée comme devant être
     * internationalisé.
     * <p/>
     * Tres utile par exemple, pour crée des objets non internationnalisé, et
     * devant être traduit seulement à leur lecture suivant la locale du lecteur
     * et non du créateur.
     *
     * @param message la chaine à traduire
     * @return la chaine passée en argument.
     */
    public static String n_(String message) {
        return message;
    }

    /**
     * Close i18n caches, says the store if exists.
     * <p/>
     * This method should be called to reset all caches (languages,
     * bundles,...)
     */
    public static void close() {
        if (store != null) {
            store.close();
            store = null;
        }
    }

    /**
     * Get the i18n initializer.
     * <p/>
     * If no one was specified, then use the {@link ClassPathI18nInitializer}.
     *
     * @return the i81n initializer to used to init system
     */
    public static I18nInitializer getInitializer() {
        if (initializer == null) {
            initializer = new ClassPathI18nInitializer();
        }
        return initializer;
    }

    /**
     * Get the i18n store.
     * <p/>
     * If store is not init, then instanciate it.
     *
     * @return the instanciated i18n store
     */
    public static I18nStore getStore() {
        if (store == null) {
            store = new I18nStore(DEFAULT_LOCALE, getInitializer());
        }
        return store;
    }

    /**
     * Applique le filtre s'il y en a un
     *
     * @param message le message qui devrait etre retourne avant application du
     *                filtre.
     * @return le message filtre
     */
    protected static String applyFilter(String message) {
        if (getFilter() != null) {
            return getFilter().applyFilter(message);
        }
        return message;
    }

    /**
     * Obtain the registred language from the store.
     * <p/>
     * If no language were registred in the store, then use the language
     * with the default locale of the store.
     *
     * @return the current language of the store, or the default one if store is
     *         not init.
     */
    protected static I18nLanguage getCurrentLanguage() {
//        I18nLanguage language = getStore().getLanguage();
        I18nLanguage language = getLanguage(null);
        return language;
    }

    /**
     * Obtain the language for the given {@code locale}.
     * <p/>
     * If locale is {@code null}, it means we wants to use the language
     * registred in the store.
     * <p/>
     * As a fallback if this language is not defined, we use the language of
     * the default locale of the store.
     *
     * @param locale the required locale or {@code null} if we wants to use the
     *               one from the store
     * @return the language associated with the given locale.
     * @since 2.1
     */
    protected static I18nLanguage getLanguage(Locale locale) {
        I18nLanguage language;
        if (locale == null) {

            // default locale required : means wants the one of the store

            language = getStore().getLanguage();

            if (language == null) {

                // store was not initialized

                // use the default locale of the store
                locale = getStore().getDefaultLocale();

                // get the language for this default locale
                language = getStore().getLanguage(locale);
            }
        } else {

            // get the given language from the store
            language = getStore().getLanguage(locale);
        }
        return language;
    }

    protected static I18nFilter getFilter() {
        return filter;
    }

}
