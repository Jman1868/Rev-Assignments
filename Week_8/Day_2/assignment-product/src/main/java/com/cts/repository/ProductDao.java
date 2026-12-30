package com.cts.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.cts.entity.Product;
import com.cts.persistence.HibernateUtil;

public class ProductDao {

    public Product create(Product product) {
        return inTransaction(session -> {
            session.persist(product);
            return product;
        });
    }

    public Optional<Product> findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(Product.class, id));
        }
    }

    public List<Product> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Product order by id", Product.class)
                    .getResultList();
        }
    }

    public Optional<Product> update(int id, Product updatedProduct) {
        return inTransaction(session -> {
            Product product = session.get(Product.class, id);
            if (product == null) {
                return Optional.empty();
            }
            product.setPName(updatedProduct.getPName());
            product.setPrice(updatedProduct.getPrice());
            return Optional.of(product);
        });
    }

    public boolean delete(int id) {
        return inTransaction(session -> {
            Product product = session.get(Product.class, id);
            if (product == null) {
                return false;
            }
            session.remove(product);
            return true;
        });
    }

    private <T> T inTransaction(SessionWork<T> work) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                T result = work.execute(session);
                transaction.commit();
                return result;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    @FunctionalInterface
    private interface SessionWork<T> {
        T execute(Session session);
    }
}
