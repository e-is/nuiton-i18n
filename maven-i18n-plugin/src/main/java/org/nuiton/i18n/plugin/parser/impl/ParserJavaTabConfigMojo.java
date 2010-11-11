/*
 * #%L
 * I18n :: Maven Plugin
 * 
 * $Id$
 * $HeadURL$
 * %%
 * Copyright (C) 2007 - 2010 CodeLutin
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as 
 * published by the Free Software Foundation, either version 3 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 * 
 * You should have received a copy of the GNU General Lesser Public 
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-3.0.html>.
 * #L%
 */

package org.nuiton.i18n.plugin.parser.impl;

/**
 * Un parseur java pour scanner les annotations TabContentConfig.
 *
 * @author tchemit <chemit@codelutin.com>
 * @goal parserJavaTabConfig
 * @phase generate-resources
 * @deprecated since 2.0, will not be replaced (was used by {@code jaxx-swing-action} project which is dead...)
 */
@Deprecated
public class ParserJavaTabConfigMojo extends ParserJavaActionConfigMojo {

    @Override
    protected String getOutGetter() {
        return "java-tab-config.getter";
    }

}
