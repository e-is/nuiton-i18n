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


def checkKeysInFile(path, keys) {

  file = new File(basedir, path);
  if (!file.exists()) {
    println("Could not find file [" + file + "]");
    return false;
  }

  content = file.text;

  for (key in keys) {
    if (!content.contains(key)) {
      println("Could not find " + key + " in file " + file);
      return false;
    }
  }
  return true;
}


assert checkKeysInFile('target/generated-sources/i18n/java.getter',
                       ['javaGetter.key1=', 'javaGetter.key2=', 'javaGetter.key3='])

assert checkKeysInFile('target/generated-sources/i18n/validation.getter',
                       ['validationGetter.key1=', 'validationGetter.key2=', 'validationGetter.key3='])

assert checkKeysInFile('target/generated-sources/i18n/jsp.getter',
                       ['jspGetter.key1=', 'jspGetter.key2='])

assert checkKeysInFile('target/generated-sources/i18n/tapestry.getter',
                       ['tmlGetter.key1=', 'tmlGetter.key2='])

assert checkKeysInFile('target/generated-sources/i18n/gwt-java.getter',
                       ['gwtJavaGetter.key1=', 'gwtJavaGetter.key2=', 'gwtJavaGetter.key3='])

assert checkKeysInFile('target/generated-sources/i18n/parsers-withNewKeys_fr_FR.properties',
                       [
                       'javaGetter.key1=', 'javaGetter.key2=', 'javaGetter.key3=',
                       'javaGetter.old.key1=', 'javaGetter.old.key2=',
                       'validationGetter.key1=', 'validationGetter.key2=', 'validationGetter.key3=',
                       'jspGetter.key1=', 'jspGetter.key2=',
                       'tmlGetter.key1=', 'tmlGetter.key2=',
                       'gwtJavaGetter.key1=', 'gwtJavaGetter.key2=', 'gwtJavaGetter.key3='
                       ])

assert checkKeysInFile('target/generated-sources/i18n/parsers-withNewKeys_en_GB.properties',
                       [
                       'javaGetter.key1=', 'javaGetter.key2=', 'javaGetter.key3=',
                       'validationGetter.key1=', 'validationGetter.key2=',
                       'jspGetter.key1=', 'jspGetter.key2=',
                       'tmlGetter.key1=', 'tmlGetter.key2=',
                       'gwtJavaGetter.key1=', 'gwtJavaGetter.key2=', 'gwtJavaGetter.key3='
                       ])
//
//file = new File(basedir, 'target/generated-sources/i18n/java.getter');
//assert file.exists();
//
//content = file.text;
////assert content.contains( 'javaGetter.old.key1=' );
////assert content.contains( 'javaGetter.old.key2=' );
//assert content.contains( 'javaGetter.key1=' );
//assert content.contains( 'javaGetter.key2=' );
//assert content.contains( 'javaGetter.key3=' );

//file = new File(basedir, 'target/generated-sources/i18n/validation.getter');
//assert file.exists();
//
//content = file.text;
//assert content.contains( 'validationGetter.key1=' );
//assert content.contains( 'validationGetter.key2=' );
//assert content.contains( 'validationGetter.key3=' );

//file = new File(basedir, 'target/generated-sources/i18n/jsp.getter');
//assert file.exists();
//
//content = file.text;
//assert content.contains( 'jspGetter.key1=' );
//assert content.contains( 'jspGetter.key2=' );
//
//
//file = new File(basedir, 'target/generated-sources/i18n/tapestry.getter');
//assert file.exists();
//
//content = file.text;
//assert content.contains( 'tmlGetter.key1=' );
//assert content.contains( 'tmlGetter.key2=' );

//file = new File(basedir, 'target/generated-sources/i18n/gwt-java.getter');
//assert file.exists();
//
//content = file.text;
//assert content.contains( 'gwtJavaGetter.key1=' );
//assert content.contains( 'gwtJavaGetter.key2=' );
//assert content.contains( 'gwtJavaGetter.key3=' );

//file = new File(basedir, 'src/main/resources/i18n/parsers-withNewKeys_fr_FR.properties');
//assert file.exists();
//
//content = file.text;
//assert content.contains('javaGetter.old.key1=');
//assert content.contains('javaGetter.old.key2=');
//assert content.contains('javaGetter.key1=');
//assert content.contains('javaGetter.key2=');
//assert content.contains('javaGetter.key3=');
//assert content.contains('validationGetter.key1=');
//assert content.contains('validationGetter.key2=');
//assert content.contains('validationGetter.key3=');
//assert content.contains('jspGetter.key1=');
//assert content.contains('jspGetter.key2=');
//
//assert content.contains('tmlGetter.key1=');
//assert content.contains('tmlGetter.key2=');
//
//assert content.contains('gwtJavaGetter.key1=');
//assert content.contains('gwtJavaGetter.key2=');
//assert content.contains('gwtJavaGetter.key3=');

return true;
