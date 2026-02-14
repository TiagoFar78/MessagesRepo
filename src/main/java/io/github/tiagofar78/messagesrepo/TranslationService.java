package io.github.tiagofar78.messagesrepo;

import java.util.Locale;

public interface TranslationService {

    void register(ClassLoader loader, String folderPath);

    String translate(Locale locale, String key);

    String translate(Locale locale, String key, Object... args);

}
