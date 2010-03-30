
file = new File(basedir, 'target/generated-sources/i18n/java.getter');
assert file.exists();

content = file.text;
assert content.contains( 'javaGetter.key1=' );
assert content.contains( 'javaGetter.key2=' );

file = new File(basedir, 'target/generated-sources/i18n/validation.getter');
assert file.exists();

content = file.text;
assert content.contains( 'validationGetter.key1=' );
assert content.contains( 'validationGetter.key2=' );

return true;
