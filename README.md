# Nuiton I18n

Le projet Nuiton I18n fournit des classes Java pour l'internationalisation (i18n) des applications.

Cette librairie très légère combine les très utilisées ResourceBundles Java, une API simple d'utilisation et très
puissante ainsi qu'un procédé d'extension très utile. De nombreux autres avantages existent à utiliser Nuiton I18n :

- Extraction des clés de traduction ;
- Integration au process de build au travers de `Maven` ou `Ant`.

Petit exemple qui démontre la simplicité d'utilisation de Nuiton I18n :

```java
    I18n.init(new DefaultI18nInitializer("myBundle"), Locale.FRANCE);
    System.out.println(I18n._("This text will be translated"));
```

Les deux modules du projet I18n :

* [Nuiton I18n (Api)](nuiton-i18n)
* [I18n Maven Plugin](i18n-maven-plugin)

Pour aller plus loin ... :

* [Présentation](doc/presentation.md) ;
* [Bonnes pratiques](doc/best-practices.md) ;
* [GWT](doc/GWT.md) ;
* [Tuto Hello World](doc/tuto-hello-world.md) ;
* [Tuto Librairie](doc/tuto-library.md) ;
* [Tuto Application finale](doc/tuto-application.md).
