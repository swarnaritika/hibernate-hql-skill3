package com.inventory.main;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import java.util.List;
import com.inventory.entity.Product;
import com.inventory.util.HibernateUtil;
import com.inventory.util.ProductDataLoader;

public class HQLDemo {
    public static void main(String[] args) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {
            // Check if table is empty before loading data to prevent duplicates
            Long count = session.createQuery("SELECT COUNT(p) FROM Product p", Long.class).uniqueResult(); 
            
            if (count == 0) {
                ProductDataLoader.loadSampleProducts(session); 
                System.out.println("Database was empty. 8 Sample products added.");
            } else {
                System.out.println("Database already has " + count + " records. Skipping data load.");
            }

            // Task 3: Sorting by Price [cite: 221, 228]
            sortProductsByPrice(session, "ASC");
            sortProductsByPrice(session, "DESC");

            // Task 4: Sort by Quantity [cite: 235]
            sortProductsByQuantityDescending(session);

            // Task 5: Pagination (Page 1 = first 3) [cite: 244-245]
            getPaginatedProducts(session, 1, 3); 

            // Task 6: Aggregate Operations [cite: 262, 283]
            countTotalProducts(session);
            findMinMaxPrice(session);

            // Task 7: Grouping [cite: 298]
            groupProductsWithAggregation(session);

            // Task 8: Filter by Price Range [cite: 306]
            filterProductsByPriceRange(session, 20.0, 100.0);

            // Task 9: Pattern Matching with LIKE [cite: 318, 334]
            findProductsStartingWith(session, "D");
            findProductsContaining(session, "Desk");

        } finally {
            session.close();
            factory.close();
        }
    }

    // --- Method Implementations ---

    public static void sortProductsByPrice(Session session, String direction) {
        String hql = "FROM Product p ORDER BY p.price " + direction;
        Query<Product> query = session.createQuery(hql, Product.class);
        System.out.println("\n=== Products Sorted by Price (" + direction + ") ===");
        query.list().forEach(System.out::println);
    }

    public static void sortProductsByQuantityDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.quantity DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        System.out.println("\n=== Products Sorted by Quantity (Highest First) ===");
        query.list().forEach(p -> System.out.println(p.getName() + " - Qty: " + p.getQuantity()));
    }

    public static void getPaginatedProducts(Session session, int page, int size) {
        String hql = "FROM Product p";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);
        System.out.println("\n=== Page " + page + " (Size: " + size + ") ===");
        query.list().forEach(System.out::println);
    }

    public static void countTotalProducts(Session session) {
        String hql = "SELECT COUNT(p) FROM Product p";
        Long count = session.createQuery(hql, Long.class).uniqueResult();
        System.out.println("\nTotal Number of Products: " + count);
    }

    public static void findMinMaxPrice(Session session) {
        String hql = "SELECT MIN(p.price), MAX(p.price) FROM Product p";
        Object[] res = session.createQuery(hql, Object[].class).uniqueResult();
        System.out.println("\nPrice Range: Min $" + res[0] + " | Max $" + res[1]);
    }

    public static void groupProductsWithAggregation(Session session) {
        String hql = "SELECT p.description, COUNT(p), AVG(p.price) FROM Product p GROUP BY p.description";
        List<Object[]> results = session.createQuery(hql, Object[].class).list();
        System.out.println("\n=== Statistics by Category ===");
        for (Object[] r : results) {
            System.out.println(r[0] + ": Count=" + r[1] + ", Avg Price=$" + String.format("%.2f", r[2]));
        }
    }

    public static void filterProductsByPriceRange(Session session, double min, double max) {
        String hql = "FROM Product p WHERE p.price BETWEEN :min AND :max";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("min", min).setParameter("max", max);
        System.out.println("\n=== Range Filter ($" + min + " - $" + max + ") ===");
        query.list().forEach(p -> System.out.println(p.getName() + ": $" + p.getPrice()));
    }

    public static void findProductsStartingWith(Session session, String prefix) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        List<Product> list = session.createQuery(hql, Product.class)
                .setParameter("pattern", prefix + "%").list();
        System.out.println("\n=== Starting with '" + prefix + "' ===");
        list.forEach(p -> System.out.println(p.getName()));
    }

    public static void findProductsContaining(Session session, String sub) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        List<Product> list = session.createQuery(hql, Product.class)
                .setParameter("pattern", "%" + sub + "%").list();
        System.out.println("\n=== Containing '" + sub + "' ===");
        list.forEach(p -> System.out.println(p.getName()));
    }
}