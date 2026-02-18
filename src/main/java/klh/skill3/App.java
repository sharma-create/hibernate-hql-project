package klh.skill3;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class App {

    public static void main(String[] args) {

        // Create SessionFactory
        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(product.class)
                .buildSessionFactory();

        // Open session
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        // -------- INSERT DATA --------
        session.persist(new product(1,"Pen","Stationery",10,50));
        session.persist(new product(2,"Notebook","Stationery",50,30));
        session.persist(new product(3,"Mouse","Electronics",500,10));
        session.persist(new product(4,"Keyboard","Electronics",700,5));
        session.persist(new product(5,"Bag","Accessories",1200,15));
        session.persist(new product(6,"Bottle","Accessories",300,0));

        tx.commit();
        session.close();

        // -------- HQL OPERATIONS --------
        Session session2 = factory.openSession();

        // 1️⃣ Sort by price ASC
        List<product> list1 = session2
                .createQuery("FROM product ORDER BY price ASC", product.class)
                .list();

        System.out.println("\nPrice Ascending:");
        list1.forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        // 2️⃣ Sort by price DESC
        List<product> list2 = session2
                .createQuery("FROM product ORDER BY price DESC", product.class)
                .list();

        System.out.println("\nPrice Descending:");
        list2.forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        // 3️⃣ Pagination (First 3 products)
        Query<product> q1 = session2.createQuery("FROM product", product.class);
        q1.setFirstResult(0);
        q1.setMaxResults(3);

        List<product> pageList = q1.list();

        System.out.println("\nFirst 3 products (Pagination):");
        pageList.forEach(p -> System.out.println(p.getName()));

        // 4️⃣ Aggregate functions
        Long totalCount = session2
                .createQuery("SELECT COUNT(*) FROM product", Long.class)
                .uniqueResult();

        Object[] minMax = (Object[]) session2
                .createQuery("SELECT MIN(price), MAX(price) FROM product")
                .uniqueResult();

        System.out.println("\nTotal Products: " + totalCount);
        System.out.println("Min Price: " + minMax[0]);
        System.out.println("Max Price: " + minMax[1]);

        // 5️⃣ LIKE example
        List<product> likeList = session2
                .createQuery("FROM product WHERE name LIKE '%o%'", product.class)
                .list();

        System.out.println("\nProducts containing 'o':");
        likeList.forEach(p -> System.out.println(p.getName()));

        session2.close();
        factory.close();
    }
}
