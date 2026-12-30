package com.cts.persistence;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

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
        Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
        configuration.setProperty(
                "hibernate.connection.url",
                setting("DB_URL", configuration.getProperty("hibernate.connection.url")));
        configuration.setProperty(
                "hibernate.connection.username", setting("DB_USERNAME", "root"));

        String password = setting("DB_PASSWORD", null);
        if (password == null) {
            throw new IllegalStateException(
                    "Set the DB_PASSWORD environment variable or system property before starting.");
        }
        configuration.setProperty("hibernate.connection.password", password);

        return configuration.buildSessionFactory();
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null) {
            value = System.getenv(name);
        }
        return value == null ? fallback : value;
    }
}
