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
import org.nuiton.i18n.editor.project.AbstractI18nProject;
import java.util.Properties;
import org.nuiton.i18n.editor.project.I18nProject;

/**
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class DirectoryI18nProject extends AbstractI18nProject {

    public static final String DIRECTORY_SOURCE_PROPERTY_NAME = "directorySource";
    /** la source pour un projet de type directory */
    protected File directorySource = new File("");

    public DirectoryI18nProject() {
    }

    public File getDirectorySource() {
        return directorySource;
    }

    public void setDirectorySource(File directorySource) {
        File oldValue = this.directorySource;
        this.directorySource = directorySource;
        firePropertyChange(DIRECTORY_SOURCE_PROPERTY_NAME, oldValue, directorySource);
    }

    @Override
    public void fillDefinition(Properties p) {
        super.fillDefinition(p);
        p.setProperty(DIRECTORY_SOURCE_PROPERTY_NAME, directorySource.getAbsolutePath());
    }

    @Override
    public void copyDefinitionTo(I18nProject project) {
        super.copyDefinitionTo(project);
        ((DirectoryI18nProject) project).setDirectorySource(directorySource);
    }

    @Override
    public void fireAllProperties() {
        super.fireAllProperties();
        firePropertyChange(DIRECTORY_SOURCE_PROPERTY_NAME, null, directorySource);
    }
}
