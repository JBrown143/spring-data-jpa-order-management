package com.example.ordermanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

// ORDER is a reserved query keyword.
// Use CustomerOrder as the JPA entity name.
@Entity(name = "CustomerOrder")

// Use a safe database table name instead of order.
@Table(name = "customer_orders")
public class Order {

    // ==========================================
    // INSTANCE VARIABLES
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Date on which the order was placed.
    @Column(name = "order_date")
    private LocalDate orderDate;

    // ==========================================
    // MANY-TO-ONE RELATIONSHIP
    // ==========================================

    // Many orders can belong to one customer.
    //
    // Order is the owning side because its table
    // contains the customer_id foreign key.
    //
    // LAZY avoids retrieving customer information
    // until it is needed.
    //
    // optional = false means every order
    // must belong to a customer.

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "customer_id",
            nullable = false
    )
    private Customer customer;

    // ==========================================
    // MANY-TO-MANY RELATIONSHIP
    // ==========================================

    // An order can contain multiple products.
    // A product can appear in multiple orders.
    //
    // Order owns this relationship.
    //
    // We do not cascade deletions because
    // products may be shared by other orders.

    @ManyToMany(fetch = FetchType.LAZY)

    // Hibernate creates a join table containing
    // foreign keys for orders and products.
    @JoinTable(
            name = "order_products",

            joinColumns = @JoinColumn(
                    name = "order_id"
            ),

            inverseJoinColumns = @JoinColumn(
                    name = "product_id"
            )
    )
    private Set<Product> products =
            new LinkedHashSet<>();

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    // Required by JPA.
    public Order() {
    }

    // Creates an order with a specified date.
    public Order(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public Long getId() {
        return id;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Set<Product> getProducts() {
        return products;
    }

    // ==========================================
    // SET CUSTOMER
    // ==========================================

    // Assigns a customer to this order.
    // Called by Customer.addOrder().
    void setCustomer(Customer customer) {
        this.customer = customer;
    }

    // ==========================================
    // ADD PRODUCT
    // ==========================================

    // Adds a product to this order.
    //
    // Also updates the Product object's orders
    // collection so both sides stay synchronized.
    public void addProduct(Product product) {

        if (products.add(product)) {
            product.addOrder(this);
        }
    }

    // ==========================================
    // TOSTRING METHOD
    // ==========================================

    // Exclude the customer and products fields
    // to prevent infinite recursion.
    @Override
    public String toString() {

        return "Order{id=" + id
                + ", orderDate=" + orderDate
                + '}';
    }
}