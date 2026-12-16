package com.example.ordermanagement.runner;

// Import our four entity classes.
import com.example.ordermanagement.entity.Address;
import com.example.ordermanagement.entity.Customer;
import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.Product;

// Import our repository interfaces.
import com.example.ordermanagement.repository.CustomerRepository;
import com.example.ordermanagement.repository.ProductRepository;

// Spring Boot imports.
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Transaction management imports.
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

// Standard Java imports.
import java.math.BigDecimal;
import java.time.LocalDate;

// Registers this class as a Spring-managed component.
// Spring Boot automatically discovers and creates
// an instance of this class at startup.
@Component
public class OrderRunner implements CommandLineRunner {

    // ==========================================
    // INSTANCE VARIABLES
    // ==========================================

    // Used to save and retrieve customers.
    private final CustomerRepository customerRepository;

    // Used to save and retrieve products.
    private final ProductRepository productRepository;

    // Allows us to group database operations
    // into separate transactions.
    private final TransactionTemplate transactionTemplate;

    // ==========================================
    // CONSTRUCTOR DEPENDENCY INJECTION
    // ==========================================

    // Spring automatically supplies the repositories
    // and transaction manager through this constructor.
    public OrderRunner(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            PlatformTransactionManager transactionManager) {

        this.customerRepository = customerRepository;
        this.productRepository = productRepository;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    // ==========================================
    // MAIN RUNNER METHOD
    // ==========================================

    // Spring Boot automatically executes this method
    // after the application has initialized.
    @Override
    public void run(String... args) {

        System.out.println(
                "\n========================================"
        );

        System.out.println(
                "CUSTOMER ORDER MANAGEMENT SYSTEM"
        );

        System.out.println(
                "========================================"
        );

        // TRANSACTION 1:
        // Create and save our sample entities.
        //
        // This transaction commits before we
        // attempt to retrieve the customer.

        Long customerId = transactionTemplate.execute(
                status -> createSampleData()
        );

        // TRANSACTION 2:
        // Retrieve the customer and related entities.
        //
        // Using a separate transaction demonstrates
        // that the relationships were actually
        // persisted to the database.

        transactionTemplate.executeWithoutResult(
                status -> displayCustomerData(customerId)
        );

        System.out.println(
                "\n========================================"
        );

        System.out.println(
                "ALL RELATIONSHIP CHECKS PASSED"
        );

        System.out.println(
                "========================================"
        );
    }

    // ==========================================
    // CREATE AND SAVE SAMPLE DATA
    // ==========================================

    private Long createSampleData() {

        System.out.println("\n--- SAVING PRODUCTS ---");

        // Products are saved independently because
        // they can exist without belonging to an order.
        //
        // BigDecimal is used for monetary values
        // to avoid floating-point rounding problems.

        Product laptop = productRepository.save(
                new Product(
                        "Laptop",
                        "Electronics",
                        new BigDecimal("899.99"),
                        12
                )
        );

        Product mouse = productRepository.save(
                new Product(
                        "Mouse",
                        "Electronics",
                        new BigDecimal("24.99"),
                        30
                )
        );

        Product keyboard = productRepository.save(
                new Product(
                        "Keyboard",
                        "Electronics",
                        new BigDecimal("49.99"),
                        15
                )
        );

        System.out.println("Saved: " + laptop);
        System.out.println("Saved: " + mouse);
        System.out.println("Saved: " + keyboard);

        // ==========================================
        // CREATE ADDRESS
        // ==========================================

        // We do not save the address individually.
        // It will be saved automatically through
        // CascadeType.PERSIST in Customer.java.

        Address address = new Address(
                "123 Main Street",
                "Seattle",
                "WA",
                "98101"
        );

        // ==========================================
        // CREATE CUSTOMER
        // ==========================================

        // Passing the address into the constructor
        // establishes the one-to-one relationship.

        Customer customer = new Customer(
                "John Smith",
                "john.smith@example.com",
                address
        );

        // ==========================================
        // CREATE TWO ORDERS
        // ==========================================

        Order order1 = new Order(
                LocalDate.of(2026, 12, 14)
        );

        Order order2 = new Order(
                LocalDate.of(2026, 12, 15)
        );

        // ==========================================
        // MANY-TO-MANY RELATIONSHIP
        // ==========================================

        // Add two products to the first order.

        order1.addProduct(laptop);
        order1.addProduct(mouse);

        // Add two products to the second order.

        order2.addProduct(keyboard);
        order2.addProduct(mouse);

        // IMPORTANT:
        // Both orders reference the same Mouse object.
        //
        // We are not creating two separate Mouse
        // records in the database.

        // ==========================================
        // ONE-TO-MANY RELATIONSHIP
        // ==========================================

        // Associate both orders with our customer.
        //
        // The addOrder() method also updates
        // the owning side inside Order.java.

        customer.addOrder(order1);
        customer.addOrder(order2);

        // ==========================================
        // SAVE CUSTOMER USING CASCADE
        // ==========================================

        // Saving this new Customer automatically
        // saves the associated:
        //
        // 1. Address
        // 2. Order 1
        // 3. Order 2
        //
        // Hibernate also creates the corresponding
        // order-product associations in the join table.

        Customer savedCustomer =
                customerRepository.save(customer);

        System.out.println(
                "\n--- CUSTOMER AND ORDERS SAVED ---"
        );

        System.out.println(
                "Customer ID: " + savedCustomer.getId()
        );

        System.out.println(
                "Address ID: "
                        + savedCustomer.getAddress().getId()
        );

        // Return the generated customer ID so we
        // can retrieve the customer later.

        return savedCustomer.getId();
    }

    // ==========================================
    // RETRIEVE CUSTOMER AND RELATED ENTITIES
    // ==========================================

    private void displayCustomerData(Long customerId) {

        // Retrieve the customer by primary key.
        //
        // orElseThrow() throws an exception if
        // the customer cannot be found.

        Customer customer =
                customerRepository.findById(customerId)
                        .orElseThrow();

        System.out.println(
                "\n--- RETRIEVED CUSTOMER ---"
        );

        System.out.println(
                "Customer ID: " + customer.getId()
        );

        System.out.println(
                "Name: " + customer.getName()
        );

        System.out.println(
                "Email: " + customer.getEmail()
        );

        // ==========================================
        // DEMONSTRATE ONE-TO-ONE
        // ==========================================

        System.out.println(
                "\n--- ONE-TO-ONE: CUSTOMER ADDRESS ---"
        );

        // Access the associated Address entity.

        System.out.println(
                "Address: " + customer.getAddress()
        );

        // ==========================================
        // DEMONSTRATE ONE-TO-MANY
        // ==========================================

        System.out.println(
                "\n--- ONE-TO-MANY: CUSTOMER ORDERS ---"
        );

        // Access the customer's orders collection.
        //
        // Hibernate can initialize this collection
        // because our transaction is still active.

        System.out.println(
                "Total orders: "
                        + customer.getOrders().size()
        );

        // Loop through every order belonging
        // to this customer.

        for (Order order : customer.getOrders()) {

            System.out.println(
                    "\nOrder ID: " + order.getId()
            );

            System.out.println(
                    "Order date: " + order.getOrderDate()
            );

            // ======================================
            // DEMONSTRATE MANY-TO-ONE
            // ======================================

            // Each Order can retrieve its Customer.

            System.out.println(
                    "Placed by: "
                            + order.getCustomer().getName()
            );

            // ======================================
            // DEMONSTRATE MANY-TO-MANY
            // ======================================

            // Each Order contains multiple Products.
            // Loop through the associated products.

            System.out.println("Products:");

            for (Product product : order.getProducts()) {

                System.out.println(
                        "  Product ID: " + product.getId()
                                + " | " + product.getName()
                                + " | $" + product.getPrice()
                );
            }
        }

        // ==========================================
        // VERIFY THE SHARED PRODUCT
        // ==========================================

        // Use our derived repository query
        // to retrieve the Mouse product.

        Product sharedMouse =
                productRepository.findByName("Mouse")
                        .orElseThrow();

        System.out.println(
                "\n--- MANY-TO-MANY: SHARED PRODUCT ---"
        );

        System.out.println(
                "Product: " + sharedMouse.getName()
        );

        System.out.println(
                "Product ID: " + sharedMouse.getId()
        );

        // Access the inverse side of the
        // many-to-many relationship.

        System.out.println(
                "Appears in "
                        + sharedMouse.getOrders().size()
                        + " orders."
        );

        for (Order order : sharedMouse.getOrders()) {

            System.out.println(
                    "Associated order ID: " + order.getId()
            );
        }

        // ==========================================
        // VERIFY EXPECTED RELATIONSHIPS
        // ==========================================

        // These checks throw an exception if
        // any expected relationship is incorrect.

        // Verify the one-to-one relationship.

        if (customer.getAddress() == null
                || customer.getAddress().getId() == null) {

            throw new IllegalStateException(
                    "Customer address was not saved."
            );
        }

        // Verify the one-to-many relationship.

        if (customer.getOrders().size() != 2) {

            throw new IllegalStateException(
                    "Expected exactly two orders."
            );
        }

        for (Order order : customer.getOrders()) {

            // Verify the many-to-many relationship.

            if (order.getProducts().size() != 2) {

                throw new IllegalStateException(
                        "Each order should contain two products."
                );
            }

            // Verify the many-to-one relationship.

            if (!customer.getId().equals(
                    order.getCustomer().getId())) {

                throw new IllegalStateException(
                        "Order references the wrong customer."
                );
            }

            // Verify that both orders contain
            // the same shared Mouse product ID.

            boolean containsSharedMouse =
                    order.getProducts()
                            .stream()
                            .anyMatch(product ->
                                    sharedMouse.getId()
                                            .equals(product.getId())
                            );

            if (!containsSharedMouse) {

                throw new IllegalStateException(
                        "An order is missing the shared Mouse."
                );
            }
        }

        // Verify the inverse many-to-many relationship.

        if (sharedMouse.getOrders().size() != 2) {

            throw new IllegalStateException(
                    "Mouse should appear in two orders."
            );
        }

        // Verify that products were not duplicated.

        if (productRepository.count() != 3) {

            throw new IllegalStateException(
                    "Expected exactly three unique products."
            );
        }

        // Verify the customer count.

        if (customerRepository.count() != 1) {

            throw new IllegalStateException(
                    "Expected exactly one customer."
            );
        }

        // ==========================================
        // DATABASE SUMMARY
        // ==========================================

        System.out.println(
                "\n--- DATABASE SUMMARY ---"
        );

        System.out.println(
                "Total customers: "
                        + customerRepository.count()
        );

        System.out.println(
                "Total unique products: "
                        + productRepository.count()
        );

        System.out.println(
                "Total customer orders: "
                        + customer.getOrders().size()
        );
    }
}