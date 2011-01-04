package com.google.gwt.i18n.client;

import java.lang.annotation.*;
import static java.lang.annotation.ElementType.*;

public class LocalizableResource {

    @Target({TYPE, FIELD, METHOD, PARAMETER, CONSTRUCTOR, LOCAL_VARIABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Key {
        String[] value();
    }
}