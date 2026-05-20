# i18n-maven-plugin

## Introduction

The Maven I18n Plugin is used to compute i18n bundles for a given maven module.

## Goals Overview

The I18n plugin has the following goals:

* `i18n:parserJava` : parse Java sources ;
* `i18n:parserValidation` : parse XWorks validation sources ;
* `i18n:parserGWTJava` : parse GWT Java sources ;
* `i18n:parserStruts2` : parse Struts 2 sources ;
* `i18n:parserXml` : parse XML sources ;
* `i18n:get` : assembly getter computed by parser-like goals ;
* `i18n:gen` : generate i18n bundle from getters ;
* `i18n:collect-i18n-artifacts` : collects all i18n resources through project dependencies and store the location of
  resources in a file ;
* `i18n:bundle` : generate unique i18n bundle for final application ;
* `i18n:check-bundles-integrity` : check bundles integrity. That all keys have a value in all bundles ;
* `i18n:generate-csv-bundle` : generate a single csv file with i18n sentences for some locales ;
* `i18n:split-csv-bundle` : split back a csv i18n file into i18n bundle files (one file for each locale) ;
* `i18n:merge-back-csv-bundle` : merge back a csv i18n file into i18n bundle files ;
* `i18n:generateI18nEnumHelper` : generate an i18n enum class helper ;
* `i18n:help` : display help.

## Usage

Instructions on how to use the Help Plugin can be found in [usages](USAGES.md) page.
