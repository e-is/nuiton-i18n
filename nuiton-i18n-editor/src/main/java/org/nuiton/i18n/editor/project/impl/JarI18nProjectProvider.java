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
package org.nuiton.i18n.editor.project.impl;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.I18n;
import org.nuiton.i18n.bundle.I18nBundleUtil;
import org.nuiton.i18n.editor.project.AbstractI18nProjectProvider;
import org.nuiton.i18n.editor.project.I18nProjectConfigurePanelUI;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;
import org.nuiton.util.converter.ConverterUtil;
import org.nuiton.util.Resource;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class JarI18nProjectProvider extends AbstractI18nProjectProvider<JarI18nProject> {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private Log log = LogFactory.getLog(JarI18nProjectProvider.class);

    public JarI18nProjectProvider() {
        super(JarI18nProject.class,
                I18n.n("i18neditor.project.type.jar"),
                I18n.n("i18neditor.project.type.jar.description"));
    }

    @Override
    protected Map<String, Class<?>> initAuthorizedParameters() {
        Map<String, Class<?>> result = new TreeMap<String, Class<?>>();
        result.put(JarI18nProject.NAME_PROPERTY_NAME, String.class);
        result.put(JarI18nProject.URLS_PROPERTY_NAME, List.class);
        result.put(JarI18nProject.JAR_SOURCE_PROPERTY_NAME, File.class);
        result.put(JarI18nProject.UNIQUE_JAR_DEFINITION_PROPERTY_NAME, Boolean.class);
        return result;
    }

    @Override
    public JarI18nProject newProject() {
        return new JarI18nProject();
    }

    @Override
    public JarI18nProject newProject(Map<String, Object> params) {

        // mandatory parameters
        String name = getParameter(String.class, JarI18nProject.NAME_PROPERTY_NAME, params, true);
        List<URL> urls = getParameter(List.class, JarI18nProject.URLS_PROPERTY_NAME, params, true);

        // optional parameters
        File jarSource = getParameter(File.class, JarI18nProject.JAR_SOURCE_PROPERTY_NAME, params, false);
        Boolean uniqueJarDefinition = getParameter(Boolean.class, JarI18nProject.UNIQUE_JAR_DEFINITION_PROPERTY_NAME, params, false);
        JarI18nProject p = new JarI18nProject();
        p.setName(name);
        p.setUrls(urls);
        p.setJarSource(jarSource);
        p.setUniqueJarDefinition(uniqueJarDefinition != null && uniqueJarDefinition);
        return p;
    }

    @Override
    public JarI18nProject newProject(Properties properties) {
        Map<String, Object> params = new TreeMap<String, Object>();
        String tmp;

        // name
        tmp = properties.getProperty(JarI18nProject.NAME_PROPERTY_NAME);
        params.put(JarI18nProject.NAME_PROPERTY_NAME, tmp);

        // urls
        tmp = properties.getProperty(JarI18nProject.URLS_PROPERTY_NAME);
        String[] urlsStr = tmp.split(",");
        List<URL> urls = new ArrayList<URL>();
        for (String u : urlsStr) {
            URL url = ConverterUtil.convert(URL.class, u);
            urls.add(url);
        }
        params.put(JarI18nProject.URLS_PROPERTY_NAME, urls);

        // jarSource
        tmp = properties.getProperty(JarI18nProject.JAR_SOURCE_PROPERTY_NAME);
        File jarSource = new File(tmp);
        params.put(JarI18nProject.JAR_SOURCE_PROPERTY_NAME, jarSource);

        // uniqueJarDefinition
        tmp = properties.getProperty(JarI18nProject.UNIQUE_JAR_DEFINITION_PROPERTY_NAME, "false");
        Boolean uniqueJarDefinition = Boolean.valueOf(tmp);
        params.put(JarI18nProject.UNIQUE_JAR_DEFINITION_PROPERTY_NAME, uniqueJarDefinition);

        JarI18nProject p = newProject(params);
        return p;
    }

    @Override
    public List<URL> detectBundles(ProjectUIModel model) throws IOException {
        List<URL> urls = new ArrayList<URL>();
        JarI18nProject project = (JarI18nProject) model.getProject();
        URL source = project.getJarSource().toURI().toURL();
        URLClassLoader loader = new URLClassLoader(new URL[]{source});
        log.info("jar source : " + source);
        if (project.isUniqueJarDefinition()) {
            // on recherche l'unique bundle dans META-INF/
            List<URL> defs = Resource.getURLs("META-INF/.*-i18n-definition\\.properties", loader);
            log.info("detected unique bundle definition " + defs);
            if (!defs.isEmpty()) {
                // on ne traite que le premier ???
                URL u = defs.get(0);
                String path = u.toString();
                int index = path.lastIndexOf("/");
                path = path.substring(index + 1);
                String bundleName = path.substring(0, path.length() - "-i18n-definition.properties".length());
                log.info("bundleName : " + bundleName);
                urls = Resource.getURLs("META-INF/" + bundleName + "-.*\\.properties", loader);
                urls.remove(u);
            }
        } else {
            urls = Resource.getURLs(I18nBundleUtil.DIRECTORY_SEARCH_BUNDLE_PATTERN, loader);
            log.info("detected bundles : " + urls);
        }
        return urls;
    }

    @Override
    public boolean validateUIModel(ProjectUIModel model) {
        JarI18nProject project = (JarI18nProject) model.getProject();
        return project.getJarSource() != null && project.getJarSource().exists() && project.getName() != null && !project.getName().isEmpty();
    }

    @Override
    public boolean validateDefinition(Properties properties) {

        // verifie que les proprietes sont presentes :
        if (!properties.containsKey(CLASS_PARAMETER)) {
            throw new IllegalStateException("could not find property " + CLASS_PARAMETER);
        }
        if (!properties.containsKey(JarI18nProject.NAME_PROPERTY_NAME)) {
            throw new IllegalStateException("could not find property " + JarI18nProject.NAME_PROPERTY_NAME);
        }
        if (!properties.containsKey(JarI18nProject.URLS_PROPERTY_NAME)) {
            throw new IllegalStateException("could not find property " + JarI18nProject.URLS_PROPERTY_NAME);
        }
        // verifie que les urls existent
        String tmp = properties.getProperty(JarI18nProject.URLS_PROPERTY_NAME);
        String[] urlsStr = tmp.split(",");
        for (String u : urlsStr) {
            int lastIndex = u.lastIndexOf("/");
            u = u.substring(0, lastIndex);
            URL url = ConverterUtil.convert(URL.class, u);
            // check if url is an existing file
            log.info(url + " to check");
        }
        return false;
    }

    @Override
    public Class<? extends I18nProjectConfigurePanelUI<?>> getUIClass() {
        return JarI18nProjectConfigurePanelUI.class;
    }
}
