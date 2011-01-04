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

file = new File(basedir, 'target/generated-sources/i18n/java.getter');
assert file.exists();

content = file.text;
//assert content.contains( 'javaGetter.old.key1=' );
//assert content.contains( 'javaGetter.old.key2=' );
assert content.contains( 'javaGetter.key1=' );
assert content.contains( 'javaGetter.key2=' );

file = new File(basedir, 'target/generated-sources/i18n/validation.getter');
assert file.exists();

content = file.text;
assert content.contains( 'validationGetter.key1=' );
assert content.contains( 'validationGetter.key2=' );
assert content.contains( 'validationGetter.key3=' );

file = new File(basedir, 'target/generated-sources/i18n/jsp.getter');
assert file.exists();

content = file.text;
assert content.contains( 'jspGetter.key1=' );
assert content.contains( 'jspGetter.key2=' );


file = new File(basedir, 'target/generated-sources/i18n/tapestry.getter');
assert file.exists();

content = file.text;
assert content.contains( 'tmlGetter.key1=' );
assert content.contains( 'tmlGetter.key2=' );


file = new File(basedir, 'target/generated-sources/i18n/gwt-java.getter');
assert file.exists();

content = file.text;
assert content.contains( 'gwtJavaGetter.key1=' );
assert content.contains( 'gwtJavaGetter.key2=' );
assert content.contains( 'gwtJavaGetter.key3=' );

file = new File(basedir, 'src/main/resources/i18n/parsers-withNewKeys_fr_FR.properties');
assert file.exists();

content = file.text;
assert content.contains( 'javaGetter.old.key1=' );
assert content.contains( 'javaGetter.old.key2=' );
assert content.contains( 'javaGetter.key1=' );
assert content.contains( 'javaGetter.key2=' );
assert content.contains( 'validationGetter.key1=' );
assert content.contains( 'validationGetter.key2=' );
assert content.contains( 'validationGetter.key3=' );
assert content.contains( 'jspGetter.key1=' );
assert content.contains( 'jspGetter.key2=' );

assert content.contains( 'tmlGetter.key1=' );
assert content.contains( 'tmlGetter.key2=' );

assert content.contains( 'gwtJavaGetter.key1=' );
assert content.contains( 'gwtJavaGetter.key2=' );
assert content.contains( 'gwtJavaGetter.key3=' );

return true;
