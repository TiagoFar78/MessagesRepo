package io.github.tiagofar78.messagesrepo;

import java.io.InputStream;
import java.text.MessageFormat;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class TranslationServiceImpl implements TranslationService {

    private final Map<Locale, Map<String, String>> storage = new ConcurrentHashMap<>();
    private Locale defaultLocale = Locale.ENGLISH;

    @Override
    public void register(ClassLoader loader, String folderPath) {
        try {
            Enumeration<java.net.URL> urls = loader.getResources(folderPath);
            while (urls.hasMoreElements()) {
                java.net.URL url = urls.nextElement();

                if (!url.getProtocol().equals("jar")) {
                    continue;
                }

                String jarPath = url.getPath().substring(5, url.getPath().indexOf("!"));
                try (java.util.jar.JarFile jar = new java.util.jar.JarFile(jarPath)) {

                    jar.stream().filter(e -> e.getName().startsWith(folderPath)).filter(
                            e -> e.getName().endsWith(".properties")
                    ).forEach(entry -> loadFile(loader, entry.getName()));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to register translations", e);
        }
    }

    private void loadFile(ClassLoader loader, String path) {
        try (InputStream is = loader.getResourceAsStream(path)) {
            if (is == null) {
                return;
            }

            Properties props = new Properties();
            props.load(is);

            Locale locale = extractLocale(path);
            storage.computeIfAbsent(locale, l -> new ConcurrentHashMap<>());

            Map<String, String> map = storage.get(locale);
            for (String key : props.stringPropertyNames()) {
                map.put(key, props.getProperty(key));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + path, e);
        }
    }

    private Locale extractLocale(String path) {
        String fileName = path.substring(path.lastIndexOf("/") + 1);
        String base = fileName.replace(".properties", "");

        int underscore = base.indexOf("_");
        if (underscore == -1) {
            return defaultLocale;
        }

        String localePart = base.substring(underscore + 1);
        String[] parts = localePart.split("_");
        if (parts.length == 1) {
            return new Locale(parts[0]);
        }

        return new Locale(parts[0], parts[1]);
    }

    @Override
    public String translate(Locale locale, String key) {
        return resolve(locale, key);
    }

    @Override
    public String translate(Locale locale, String key, Object... args) {
        String pattern = resolve(locale, key);
        return MessageFormat.format(pattern, args);
    }

    private String resolve(Locale locale, String key) {
        Map<String, String> exact = storage.get(locale);
        if (exact != null && exact.containsKey(key)) {
            return exact.get(key);
        }

        Locale languageOnly = new Locale(locale.getLanguage());
        Map<String, String> lang = storage.get(languageOnly);
        if (lang != null && lang.containsKey(key)) {
            return lang.get(key);
        }

        Map<String, String> def = storage.get(defaultLocale);
        if (def != null && def.containsKey(key)) {
            return def.get(key);
        }

        return key;
    }

}
