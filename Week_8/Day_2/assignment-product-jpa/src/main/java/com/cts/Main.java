package com.cts;

import com.cts.entity.Product;
import com.cts.persistence.HibernateUtil;
import com.cts.repository.ProductDao;

public class Main {
    public static void main(String[] args) {
        HibernateUtil.getSessionFactory();
        ProductDao productDao = new ProductDao();
        try {
            Product created = productDao.create(new Product("Keyboard", 49.99));
            System.out.println("Created: " + created);

            System.out.println("Found: " + productDao.findById(created.getId()).orElseThrow());
            System.out.println("All products: " + productDao.findAll());

            Product updated = productDao.update(
                    created.getId(), new Product("Mechanical Keyboard", 79.99))
                    .orElseThrow();
            System.out.println("Updated: " + updated);

            System.out.println("Deleted: " + productDao.delete(created.getId()));
        } finally {
            HibernateUtil.shutdown();
        }
    }
}