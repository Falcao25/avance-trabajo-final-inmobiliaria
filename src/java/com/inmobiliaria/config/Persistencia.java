package com.inmobiliaria.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public final class Persistencia implements ServletContextListener {

    private static EntityManagerFactory fabrica;

    public static synchronized EntityManager abrir() {
        if (fabrica == null) {
            fabrica = Persistence.createEntityManagerFactory("inmobiliaria");
        }
        return fabrica.createEntityManager();
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        synchronized (Persistencia.class) {
            if (fabrica != null) {
                try {
                    fabrica.close();
                } finally {
                    fabrica = null;
                }
            }
        }
    }
}
