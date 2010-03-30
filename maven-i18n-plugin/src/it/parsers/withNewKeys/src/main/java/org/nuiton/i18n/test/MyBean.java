package org.nuiton.i18n.test;

import static org.nuiton.i18n.I18n._;
import static org.nuiton.i18n.I18n.n_;

public class MyBean {

    protected String field1 = n_("javaGetter.key1");

    protected String field2 = _("javaGetter.key2");
}
