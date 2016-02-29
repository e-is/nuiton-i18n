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
package org.nuiton.i18n.editor.project;

import org.nuiton.i18n.editor.ui.project.*;
import jaxx.runtime.JAXXObject;

/**
 * Le contrat a respecter pour configurer un type de projet.
 *
 * @param <P> le type de projet
 * 
 * @author Tony Chemit - chemit@codelutin.com
 */
public interface I18nProjectConfigurePanelUI<P extends I18nProject> extends JAXXObject {

    /**
     *
     * @return l'instance partagee du modele de creation de projet
     */
    ProjectUIModel getModel();

    P getProject();
}
