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

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.table.AbstractTableModel;
import org.nuiton.i18n.I18n;

/**
 * Le modèle pour la tableau dans l'import GPS qui contient les activités et
 * les points gps calculés via le fichier gps importé.
 * 
 * @author chemit
 */
public class SelectBundlesTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    protected static final String[] COLUMN_NAMES = {
        I18n.n_("i18neditor.createproject.common.select"),
        I18n.n_("i18neditor.createproject.url")
    };
    protected static final Class<?>[] COLUMN_CLASSES = {
        Boolean.class,
        URL.class,};
    protected List<URL> entries;
    protected Set<Integer> selected;
    protected boolean selectAll;

    public SelectBundlesTableModel() {
        super();
        selected = new java.util.HashSet<Integer>();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return COLUMN_CLASSES[columnIndex];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 0;
    }

    public void setUrls(List<URL> entries) {
        // on nettoye toujours le model lors de l'init d'une entité
        this.entries = new java.util.ArrayList<URL>(entries);
//        selected.clear();
        // par defaut, on selectionne toutes les references
        setSelectAll(true);
        //fireTableDataChanged();
    }

    public List<URL> getSelectedUrls() {
        List<URL> result = new ArrayList<URL>();
        for (Integer index : selected) {
            result.add(entries.get(index));
        }
        return result;
    }

    public void setSelectedUrls(List<URL> selectedUrls) {
        setSelectAll(false);

        for (URL selectedUrl : selectedUrls) {
            // trouver l'inder de l'url
            String selectedUrlStr = selectedUrl.toString();
            int index = 0;
            for (URL u : entries) {
                if (selectedUrlStr.equals(u.toString())) {
                    selected.add(index);
                    break;
                }
                index++;
            }
        }
    }

    public int[] getSelected() {
        int[] result = new int[selected.size()];
        int i = 0;
        for (Integer index : selected) {
            result[i++] = index;
        }
        return result;
    }

    public boolean hasSelection() {
        return !selected.isEmpty();
    }

    @Override
    public int getRowCount() {
        return entries == null ? 0 : entries.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_CLASSES.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Object value = null;
        switch (columnIndex) {
            case 0:
                value = selected.contains(rowIndex);
                break;
            case 1:
                value = getURLAt(rowIndex);
                break;
            default:
                throw new IllegalStateException("can not get value for row " + rowIndex + ", col " + columnIndex);
        }
        return value;
    }

    public String getTextValueAt(int rowIndex, int columnIndex) {
        Object value = null;

        String text = "";
        URL p;
        switch (columnIndex) {
            case 0:
                break;
            case 1:
                value = getURLAt(rowIndex);
                String path = value.toString();
                int index = path.lastIndexOf("/");
                text = path.substring(index + 1) + "(" + path.substring(0, index) + ")";
                break;
            default:
                throw new IllegalStateException("can not get value for column " + columnIndex);
        }
        return text;
    }

    public URL getURLAt(int rowIndex) {
        return entries.get(rowIndex);
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0) {
            Boolean value = (Boolean) aValue;
            if (value) {
                selected.add(rowIndex);
                if (selected.size() == getRowCount()) {
                    selectAll = true;
                }
            } else {
                selected.remove(rowIndex);
                if (selected.isEmpty()) {
                    selectAll = false;
                }
            }
            fireTableCellUpdated(rowIndex, columnIndex);
            return;
        }

        // no edit for others columns
    }

    public boolean isSelectAll() {
        return selectAll;
    }

    public void setSelectAll(boolean selectAll) {
        this.selectAll = selectAll;
        selected.clear();
        if (selectAll) {
            for (int i = 0, max = getRowCount(); i < max; i++) {
                selected.add(i);
            }
        }
        fireTableDataChanged();
    }
}
