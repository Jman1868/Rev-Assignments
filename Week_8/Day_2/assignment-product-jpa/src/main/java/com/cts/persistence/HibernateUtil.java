package com.cts.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.cts.entity.Product;

public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }

    private static SessionFactory buildSessionFactory() {
        Properties localSettings = loadLocalSettings();
        Configuration configuration = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Product.class);
        configuration.setProperty(
                "hibernate.connection.url",
                setting(
                        "DB_URL",
                        localSettings.getProperty(
                                "DB_URL", configuration.getProperty("hibernate.connection.url"))));
        configuration.setProperty(
                "hibernate.connection.username",
                setting("DB_USERNAME", localSettings.getProperty("DB_USERNAME", "root")));

        String password = setting("DB_PASSWORD", localSettings.getProperty("DB_PASSWORD"));
        if (password == null) {
            throw new IllegalStateException(
                    "Set DB_PASSWORD in .env, an environment variable, or a system property "
                            + "before starting.");
        }
        configuration.setProperty("hibernate.connection.password", password);

        return configuration.buildSessionFactory();
    }

    private static Properties loadLocalSettings() {
        Properties properties = new Properties();
        Path localFile = Path.of(".env");
        if (!Files.exists(localFile)) {
            localFile = Path.of("assignment-product", ".env");
        }
        try (InputStream input = Files.newInputStream(localFile)) {
            properties.load(input);
            return properties;
        } catch (NoSuchFileException exception) {
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the local .env file.", exception);
        }
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null) {
            value = System.getenv(name);
        }
        return value == null ? fallback : value;
    }
}
