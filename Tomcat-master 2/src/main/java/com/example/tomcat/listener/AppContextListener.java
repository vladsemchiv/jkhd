package com.example.tomcat.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.example.tomcat.model.Product;
import com.example.tomcat.util.HibernateUtil;

import java.util.concurrent.ConcurrentHashMap;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        ConcurrentHashMap<Long, Product> catalog = new ConcurrentHashMap<>();

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            // ✅ Правильный запрос к сущности (не к таблице!)
            long count = (long) session.createQuery("SELECT COUNT(*) FROM Product", Long.class).getSingleResult();
            System.out.println("=== Product count in DB: " + count + " ===");

            if (count == 0) {
                System.out.println("=== Creating initial products ===");
                session.persist(new Product("Laptop", 999.99, 10));
                session.persist(new Product("Mouse", 19.99, 50));
                session.persist(new Product("Keyboard", 49.99, 30));
                session.persist(new Product("Monitor", 299.99, 15));
                session.persist(new Product("Headphones", 89.99, 25));
            }

            tx.commit(); // ✅ КОММИТИМ В ЛЮБОМ СЛУЧАЕ!

            // Загружаем все товары
            var products = session.createQuery("FROM Product", Product.class).list();
            System.out.println("=== Loaded " + products.size() + " products into catalog ===");

            for (Product p : products) {
                catalog.put(p.getId(), p);
            }
        }

        context.setAttribute("catalog", catalog);
        System.out.println("=== Application context initialized with " + catalog.size() + " products ===");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.getSessionFactory().close();
    }
}