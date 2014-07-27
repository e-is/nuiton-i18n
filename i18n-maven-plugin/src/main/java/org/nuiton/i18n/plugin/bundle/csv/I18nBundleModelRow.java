package org.nuiton.i18n.plugin.bundle.csv;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
* Created on 7/26/14.
*
* @author Tony Chemit - chemit@codelutin.com
* @since 3.3
*/
public class I18nBundleModelRow {

    String key;

    Map<Locale, String> localeValue = new HashMap<Locale, String>();

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setLocaleValue(Locale locale, String s) {
        localeValue.put(locale, s);
    }

    public String getLocaleValue(Locale locale) {
        return localeValue.get(locale);
    }

}
