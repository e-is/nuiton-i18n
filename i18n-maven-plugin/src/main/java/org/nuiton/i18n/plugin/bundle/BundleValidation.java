package org.nuiton.i18n.plugin.bundle;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.SortedSet;

/**
 * The validation result of a validation check over multiple bundles.
 *
 * @since 3.5
 */
public class BundleValidation {

    /** to keep all none translated i18n keys by locale. */
    protected Map<Locale, SortedSet<String>> keysMissingValues = new HashMap<Locale, SortedSet<String>>();

    public Map<Locale, SortedSet<String>> getKeysMissingValues() {
        return keysMissingValues;
    }

    public boolean isFail() {
        return ! keysMissingValues.isEmpty();
    }
}
