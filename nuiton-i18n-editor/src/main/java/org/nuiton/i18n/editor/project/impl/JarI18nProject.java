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
import java.util.Properties;
import org.nuiton.i18n.editor.project.AbstractI18nProject;
import org.nuiton.i18n.editor.project.I18nProject;

/**
 *
 * @author Tony Chemit - chemit@codelutin.com
 */
public class JarI18nProject extends AbstractI18nProject {

    public static final String JAR_SOURCE_PROPERTY_NAME = "jarSource";
    public static final String UNIQUE_JAR_DEFINITION_PROPERTY_NAME = "uniqueJarDefinition";
    /** la source pour un projet de type jar */
    protected File jarSource = new File("");
    /**
     * un drapeau (pour les projets de type jar) pour savoir si on utilise le
     * système i18n avec nom unique.
     */
    protected boolean uniqueJarDefinition;

    public JarI18nProject() {
    }

    public File getJarSource() {
        return jarSource;
    }

    public void setJarSource(File jarSource) {
        File oldValue = this.jarSource;
        this.jarSource = jarSource;
        firePropertyChange(JAR_SOURCE_PROPERTY_NAME, oldValue, jarSource);
    }

    public boolean isUniqueJarDefinition() {
        return uniqueJarDefinition;
    }

    public void setUniqueJarDefinition(boolean uniqueJarDefinition) {
        boolean oldValue = this.uniqueJarDefinition;
        this.uniqueJarDefinition = uniqueJarDefinition;
        firePropertyChange(UNIQUE_JAR_DEFINITION_PROPERTY_NAME, oldValue, uniqueJarDefinition);
    }

    @Override
    public void fillDefinition(Properties p) {
        super.fillDefinition(p);
        p.setProperty(JAR_SOURCE_PROPERTY_NAME, jarSource.getAbsolutePath());
        p.setProperty(UNIQUE_JAR_DEFINITION_PROPERTY_NAME, Boolean.valueOf(uniqueJarDefinition).toString());
    }

    @Override
    public void copyDefinitionTo(I18nProject project) {
        super.copyDefinitionTo(project);
        ((JarI18nProject) project).setJarSource(jarSource);
        ((JarI18nProject) project).setUniqueJarDefinition(uniqueJarDefinition);
    }

    @Override
    public void fireAllProperties() {
        super.fireAllProperties();
        firePropertyChange(JAR_SOURCE_PROPERTY_NAME, null, jarSource);
        firePropertyChange(UNIQUE_JAR_DEFINITION_PROPERTY_NAME, null, uniqueJarDefinition);
    }
}
