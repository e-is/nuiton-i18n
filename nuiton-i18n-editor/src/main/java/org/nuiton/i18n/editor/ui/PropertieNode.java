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

import javax.swing.tree.DefaultMutableTreeNode;
import java.io.Serializable;
import javax.swing.tree.MutableTreeNode;

/**
 * Représente un noeud de l'ardre des propriétés affichées. Le noeud contient
 * le chemin de la propriétés, par exemple tutu.toto.tata va être représenté avec
 * 3 noeuds avec comme chemin tutu, tutu.toto, tutu.toto.tata
 *
 * @author julien
 */
public class PropertieNode extends DefaultMutableTreeNode implements Comparable<PropertieNode> {

    /** @see Serializable */
    private static final long serialVersionUID = 1L;

    /**
     * Constructeur avec l'objet contenu dans le noeud
     *
     * @param userObject chemin de la propriété
     */
    public PropertieNode(Object userObject) {
        super(userObject);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof PropertieNode) {
            // Comparaison du chemin
            PropertieNode node = (PropertieNode) obj;
            return getUserObject().equals(node.getUserObject());
        }
        return false;
    }

    public PropertieNode getChildAt(String path) {
        if (!isLeaf()) {
            for (Object o : children) {
                PropertieNode n = (PropertieNode) o;
                if (path.equals(n.getUserObject())) {
                    return n;
                }
            }
        }
        return null;
    }

    /**
     * Ajoute le noeud fils a la bonne position (on conserve l'ordre alphabetique des path)
     *
     * Note : si le path existe deja, alors on ne fait rien.
     *
     * @param newChild le fils a ajouter
     */
    @Override
    public void add(MutableTreeNode newChild) {
        int index = 0;
        if (!isLeaf()) {
            // on recherche la position ou ajouter la clef
            for (Object o : children) {
                PropertieNode n = (PropertieNode) o;
                int compareTo = n.compareTo((PropertieNode) newChild);
                if (compareTo == 0) {
                    // le noeud existe deja
                    return;
                }
                if (compareTo > 0) {
                    // le noeud courant doit etre apres le noeud a ajouter
                    break;
                }
                index++;
            }
        }
        insert(newChild, index);
    }

//    @Override
//    public String toString() {
//        String result = getUserObject().toString();
//        if (isRoot()) {
//            // Si c'est la racine
//            return result;
//        } else {
//            // Si c'est un chemin
//            int lastSeparator = result.lastIndexOf(".");
//            return result.substring(lastSeparator + 1);
//        }
//    }

    @Override
    public int hashCode() {
        return getUserObject().hashCode();
    }

    @Override
    public int compareTo(PropertieNode node) {
        // Compare les chemins
        return getUserObject().toString().compareTo(node.getUserObject().toString());
    }
}
