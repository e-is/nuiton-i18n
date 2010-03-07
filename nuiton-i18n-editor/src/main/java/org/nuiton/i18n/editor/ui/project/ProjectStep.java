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
package org.nuiton.i18n.editor.ui.project;

import jaxx.runtime.swing.wizard.WizardStep;

import static org.nuiton.i18n.I18n.n_;

/**
 * Pour caracteriser les étapes lors du wizard de creation de projet
 *
 * @author tchemit
 */
public enum ProjectStep implements WizardStep {

    /** pour choisir le type de projet a creer (@see ProjectType) */
    CHOOSE_PROJECT_TYPE(
            n_("i18neditor.project.step.chooseProjectType"),
            n_("i18neditor.project.step.chooseProjectType.description")),
    /** pour configurer un projet */
    CONFIGURE_PROJECT(
            n_("i18neditor.project.step.configureProject"),
            n_("i18neditor.project.step.configureProject.description")),
    /** pour choisir les bundles parmis ceux trouvés */
    SELECT_BUNDLES(
            n_("i18neditor.project.step.selecteBundles"),
            n_("i18neditor.project.step.selecteBundles.description")),
    /** pour renseigner si on persiste le projet */
    PERSIST(n_("i18neditor.project.step.persist"),
            n_("i18neditor.project.step.persist.description")),
    /** pour confirmer et charger le projet */
    RESUME(n_("i18neditor.project.step.resume"),
           n_("i18neditor.project.step.resume.description"));

    private final String label;

    private final String description;

    ProjectStep(String label, String description) {
        this.label = label;
        this.description = description;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
