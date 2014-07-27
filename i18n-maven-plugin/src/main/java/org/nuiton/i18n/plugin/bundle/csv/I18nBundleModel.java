package org.nuiton.i18n.plugin.bundle.csv;

import org.nuiton.csv.ValueGetterSetter;
import org.nuiton.csv.ext.AbstractImportExportModel;

import java.util.Locale;

/**
 * Created on 7/26/14.
 *
 * @author Tony Chemit - chemit@codelutin.com
 * @since 3.3
 */
public class I18nBundleModel extends AbstractImportExportModel<I18nBundleModelRow> {

    public I18nBundleModel(char separator, Locale[] locales) {
        super(separator);

        newMandatoryColumn("key");
        newColumnForExport("key");

        for (final Locale locale : locales) {

            ValueGetterSetter<I18nBundleModelRow, String> getterSetter = new ValueGetterSetter<I18nBundleModelRow, String>() {
                @Override
                public String get(I18nBundleModelRow row) throws Exception {
                    return row.getLocaleValue(locale);
                }

                @Override
                public void set(I18nBundleModelRow row, String s) throws Exception {
                    row.setLocaleValue(locale, s);
                }
            };
            newColumnForExport(locale.getCountry(), getterSetter);
            newMandatoryColumn(locale.getCountry(), getterSetter);
        }
    }

    @Override
    public I18nBundleModelRow newEmptyInstance() {
        return new I18nBundleModelRow();
    }
}
