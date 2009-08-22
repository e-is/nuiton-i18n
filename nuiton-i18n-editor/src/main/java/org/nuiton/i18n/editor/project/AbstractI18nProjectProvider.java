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
/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package org.nuiton.i18n.editor.project;

import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import org.nuiton.i18n.I18n;
import org.nuiton.i18n.editor.project.impl.DirectoryI18nProject;
import org.nuiton.i18n.editor.ui.project.ProjectUIModel;

/**
 *
 * @param <P> le type de projet supporte.
 * 
 * @author chemit
 */
public abstract class AbstractI18nProjectProvider<P extends I18nProject> implements I18nProjectProvider<P> {

    public static final String CLASS_PARAMETER = "class";
    protected final Class<P> type;
    protected final String label;
    protected final String description;
    protected Map<String, Class<?>> authorizedParameters;

    protected abstract Map<String, Class<?>> initAuthorizedParameters();

    public AbstractI18nProjectProvider(Class<P> type, String label, String description) {
        this.type = type;
        this.label = label;
        this.description = description;
    }

    @Override
    public Class<P> getType() {
        return type;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getDescription() {
        return I18n._(description);
    }

    @Override
    public Map<String, Class<?>> getAuthorizedParameters() {
        if (authorizedParameters == null) {
            this.authorizedParameters = Collections.unmodifiableMap(initAuthorizedParameters());
        }
        return authorizedParameters;
    }

    @Override
    public P newProject(ProjectUIModel model) {
        I18nProject project = model.getProject();
        P p = newProject();
        project.copyDefinitionTo(p);
        return p;
    }

    public <T extends Object> T getParameter(Class<T> returnType, String propertyName, Map<String, Object> parameters, boolean mustExist) {
        Map<String, Class<?>> map = getAuthorizedParameters();
        // check name
        if (!map.containsKey(propertyName)) {
            throw new IllegalArgumentException("the property " + propertyName + " is unknown for this project.\nKnown parameters :" + map.keySet());
        }
        // check type
        Class<?> requiredType = map.get(propertyName);
        if (returnType != requiredType && !returnType.isAssignableFrom(requiredType)) {
            throw new IllegalArgumentException("the property " + propertyName + " must be of the type " + requiredType + ", but was : " + requiredType);
        }

        for (Entry<String, Object> e : parameters.entrySet()) {
            if (propertyName.equals(e.getKey())) {
                return (T) e.getValue();
            }
        }
        if (mustExist) {
            throw new IllegalArgumentException("could not find property " + propertyName + ".\nKnown properties in :\n" + parameters.keySet());
        }
        return null;
    }
}
