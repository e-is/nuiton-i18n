/* 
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
 * <http://www.gnu.org/licenses/gpl-3.0.html>. ##%* */
package org.nuiton.i18n.editor.ui;

import javax.swing.tree.DefaultTreeModel;
import java.io.Serializable;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.i18n.editor.I18nEditorContext;
import static org.nuiton.i18n.I18n._;

/**
 * Modèle de l'arbre des propriétés. Le modèle permet de sructurer les propriétés
 * (ex: tutu.toto.tata) en un des noeuds de l'arbre.
 *
 * @author julien
 */
public class PropertiesTreeModel extends DefaultTreeModel {

    /** to use log facility, just put in your code: log.info(\"...\"); */
    static private Log log = LogFactory.getLog(PropertiesTreeModel.class);
    /** @see Serializable */
    private static final long serialVersionUID = 1L;
    protected TreeModelMode mode;
    protected String[] keys;

    /**
     * Constructeur avec un liste de proprétés
     *
     * @param list liste de propriétés
     */
    public PropertiesTreeModel(String... list) {
        this(TreeModelMode.TREE, list);
    }

    /**
     * Constructeur avec un liste de proprétés
     *
     * @param mode le mode de modele a construire
     * @param list liste de propriétés
     */
    public PropertiesTreeModel(TreeModelMode mode, String... list) {
        super(null);
        this.keys = list;

        // Création de la racine (qui n'est jamais affichee)
        PropertieNode r = new PropertieNode("");
//        PropertieNode r = new PropertieNode(list.length == 0 ? _("i18neditor.no.keys") : I18nEditorContext.ROOT_NAME);
        setRoot(r);
        setMode(mode);
    }

    @Override
    public PropertieNode getRoot() {
        return (PropertieNode) super.getRoot();
    }

    public String[] getKeys() {
        return keys;
    }

    public void setKeys(String[] keys) {
        this.keys = keys;
        // on reconstruit le model
        TreeModelMode theMode = mode;
        mode = null;
        setMode(theMode);
    }

    public boolean containsKey(String selectedKey) {
        if (keys != null) {
            switch (mode) {
                case TREE:
                    for (String k : keys) {
                        if (k.equals(selectedKey) || k.startsWith(selectedKey + ".")) {
                            return true;
                        }
                    }
                    break;
                case FLAT:

                    for (String k : keys) {
                        if (k.equals(selectedKey)) {
                            return true;
                        }
                    }
                    break;
            }
        }
        return false;
    }

    public PropertieNode getNode(String path) {
        PropertieNode result = null;
        switch (mode) {
            case TREE:
                String[] names = path.split("\\" + I18nEditorContext.SEPARATOR);
                result = getRoot();
                String currentPath = "";
                for (String name : names) {
                    if (!currentPath.isEmpty()) {
                        currentPath += I18nEditorContext.SEPARATOR;
                    }
                    currentPath += name;
                    result = result.getChildAt(currentPath);
                }
                break;
            case FLAT:
                result = getRoot().getChildAt(path);
                break;
        }
        return result;
    }

    public TreeModelMode getMode() {
        return mode;
    }

    public void setMode(TreeModelMode mode) {
        this.mode = mode;

        if (root == null) {
            return;
        }
        PropertieNode r = (PropertieNode) root;
        if (!r.isLeaf()) {
            // on supprime tous les fils
            r.removeAllChildren();
        }
        if (keys == null || keys.length == 0) {
            // pas de clef a reconstruire
            PropertieNode r2 = new PropertieNode(_("i18neditor.no.keys"));
            r.add(r2);
            // on notifie que le modele a ete reconstruit
            nodeStructureChanged(root);
            return;
        }

        // on reconstruit le modele

        switch (mode) {
            case TREE:
                buildTreeModel(r, keys);
                break;

            case FLAT:
                buildFlatModel(r, keys);
                break;
        }
        // on notifie que le modele a ete reconstruit
        nodeStructureChanged(root);
    }

    private void buildTreeModel(PropertieNode r, String[] list) {
        for (String property : list) {
            String path = "";
            PropertieNode parent = r;

            String[] names = property.split("\\" + I18nEditorContext.SEPARATOR);
            for (String name : names) {
                if (!path.isEmpty()) {

                    path += I18nEditorContext.SEPARATOR;
                }
                path += name;

                PropertieNode node = parent.getChildAt(path);
                if (node == null) {
                    node = new PropertieNode(path);
                    parent.add(node);
                }
                parent = node;
            }
        }
    }

    private void buildFlatModel(PropertieNode r, String[] list) {

        for (String property : list) {
            PropertieNode node = new PropertieNode(property);
            r.add(node);
        }
    }
}
