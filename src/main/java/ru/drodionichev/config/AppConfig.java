package ru.drodionichev.config;

import java.io.IOException;
import java.util.Properties;
import java.io.InputStream;

public class AppConfig {
    private final Properties properties = new Properties();

    public AppConfig() {
        InputStream stream = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties");

        if (stream == null) {
            throw new IllegalStateException("Файл конфигурации не найден");
        }

        try (InputStream input = stream) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения", e);
        }
    }

    public int getTtlHours() {
        int ttlHours = Integer.parseInt(
                properties.getProperty("link.ttl.hours")
        ); // возвращает String и переводит в int

        if (ttlHours <= 0){
            throw new IllegalStateException("TTL должен быть больше нуля");
        }

        return ttlHours;
    }
}
