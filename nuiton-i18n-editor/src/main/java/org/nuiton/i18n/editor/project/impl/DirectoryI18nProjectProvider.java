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

import java.io.File;
import java.io.IOException;
import org.nuiton.i18n.editor.project.AbstractI18nProjectProvider;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import org.nuiton.i18n.editor.project.I18nProjectConfigurePanelUI;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;
import org.nuiton.util.converter.ConverterUtil;

import static org.nuiton.i18n.I18n.*;

/**
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class DirectoryI18nProjectProvider extends AbstractI18nProjectProvider<DirectoryI18nProject> {

    public DirectoryI18nProjectProvider() {
        super(DirectoryI18nProject.class,
              n("i18neditor.project.type.directory"),
              n("i18neditor.project.type.directory.description")
        );
    }

    @Override
    protected Map<String, Class<?>> initAuthorizedParameters() {
        Map<String, Class<?>> result = new TreeMap<String, Class<?>>();
        result.put(DirectoryI18nProject.NAME_PROPERTY_NAME, String.class);
        result.put(DirectoryI18nProject.URLS_PROPERTY_NAME, List.class);
        result.put(DirectoryI18nProject.DIRECTORY_SOURCE_PROPERTY_NAME, File.class);
        return result;
    }

    @Override
    public DirectoryI18nProject newProject() {
        return new DirectoryI18nProject();
    }

    @Override
    public DirectoryI18nProject newProject(Map<String, Object> params) {
        // mandatory parameters
        String name = getParameter(String.class, DirectoryI18nProject.NAME_PROPERTY_NAME, params, true);
        List<URL> urls = getParameter(List.class, DirectoryI18nProject.URLS_PROPERTY_NAME, params, true);

        // optional parameters
        File directorySource = getParameter(File.class, DirectoryI18nProject.DIRECTORY_SOURCE_PROPERTY_NAME, params, false);

        DirectoryI18nProject p = new DirectoryI18nProject();
        p.setName(name);
        p.setUrls(urls);
        p.setDirectorySource(directorySource);
        return p;
    }

    @Override
    public DirectoryI18nProject newProject(Properties properties) {
        Map<String, Object> params = new TreeMap<String, Object>();
        String tmp;

        // name
        tmp = properties.getProperty(DirectoryI18nProject.NAME_PROPERTY_NAME);
        params.put(DirectoryI18nProject.NAME_PROPERTY_NAME, tmp);

        // urls
        tmp = properties.getProperty(DirectoryI18nProject.URLS_PROPERTY_NAME);
        String[] urlsStr = tmp.split(",");
        List<URL> urls = new ArrayList<URL>();
        for (String u : urlsStr) {
            URL url = ConverterUtil.convert(URL.class, u);
            urls.add(url);
        }
        params.put(DirectoryI18nProject.URLS_PROPERTY_NAME, urls);

        // directorySource
        tmp = properties.getProperty(DirectoryI18nProject.DIRECTORY_SOURCE_PROPERTY_NAME);
        File directorySource = new File(tmp);
        params.put(DirectoryI18nProject.DIRECTORY_SOURCE_PROPERTY_NAME, directorySource);
        DirectoryI18nProject p = newProject(params);
        return p;
    }

    @Override
    public List<URL> detectBundles(ProjectUIModel model) throws IOException {
        //TODO
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean validateUIModel(ProjectUIModel model) {
        DirectoryI18nProject project = (DirectoryI18nProject) model.getProject();
        return project.getDirectorySource() != null && project.getDirectorySource().exists() && project.getName() != null && !project.getName().isEmpty();
    }

    @Override
    public boolean validateDefinition(Properties properties) {
        //TODO
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Class<? extends I18nProjectConfigurePanelUI<?>> getUIClass() {
        return DirectoryI18nProjectConfigurePanelUI.class;
    }
}
