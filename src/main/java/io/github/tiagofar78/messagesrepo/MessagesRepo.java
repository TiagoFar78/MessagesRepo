package io.github.tiagofar78.messagesrepo;

import org.bukkit.plugin.java.JavaPlugin;

public class MessagesRepo extends JavaPlugin {
    
    private static TranslationService translationService;
    
    @Override
    public void onEnable() {
        translationService = new TranslationServiceImpl();
    }
    
    public static TranslationService getTranslations() {
        return translationService;
    }

}
