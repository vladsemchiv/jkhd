package com.example.tomcat.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.tomcat.model.Product;
import com.example.tomcat.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@WebServlet("/buy")
public class MainServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Получаем каталог из Application Scope
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Long, Product> catalog =
                (ConcurrentHashMap<Long, Product>) getServletContext().getAttribute("catalog");

        // Получаем ID товара из формы
        Long productId = Long.valueOf(req.getParameter("productId"));

        // Получаем корзину из сессии (или создаём новую)
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) req.getSession().getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            req.getSession().setAttribute("cart", cart);
        }

        // Проверяем наличие товара в каталоге
        Product product = catalog.get(productId);
        if (product != null && product.getStock() > 0) {
            // Открываем сессию Hibernate для сохранения изменений в БД
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();

                // Получаем свежий объект из БД для проверки актуального состояния
                Product dbProduct = session.get(Product.class, productId);

                if (dbProduct != null && dbProduct.getStock() > 0) {
                    // Уменьшаем количество на складе в БД
                    dbProduct.setStock(dbProduct.getStock() - 1);

                    // Синхронизируем с памятью
                    product.setStock(dbProduct.getStock());

                    // Добавляем в корзину
                    cart.put(productId, cart.getOrDefault(productId, 0) + 1);

                    tx.commit();

                    System.out.println("✓ Товар #" + productId + " куплен. Остаток: " + dbProduct.getStock());
                } else {
                    tx.rollback();
                    System.out.println("✗ Товар #" + productId + " закончился на складе");
                }
            }
        } else {
            System.out.println("✗ Товар #" + productId + " не найден или нет в наличии");
        }

        // Перенаправляем обратно на главную страницу
        resp.sendRedirect(req.getContextPath() + "/");
    }
}