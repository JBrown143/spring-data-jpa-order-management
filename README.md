# Spring Data JPA Order Management System

## Project Overview

A console-based customer order management application
developed using Java 21, Spring Boot, Spring Data JPA,
Hibernate, and an in-memory H2 database.

This project demonstrates relational database modeling,
entity relationships, cascading persistence, lazy and
eager fetching, transaction management, and repository-based
database operations.

## Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- Jakarta Persistence API
- IntelliJ IDEA
- Git and GitHub

## Project Objectives

- Implement a one-to-one entity relationship.
- Implement a one-to-many entity relationship.
- Implement a many-to-one entity relationship.
- Implement a many-to-many entity relationship.
- Configure relationship ownership.
- Demonstrate cascading persistence.
- Configure appropriate entity fetch strategies.
- Prevent infinite recursion in entity toString() methods.
- Verify that relationships persist correctly.

## Project Structure

```text
src/main/
    java/com/example/ordermanagement/
        entity/
            Address.java
            Customer.java
            Order.java
            Product.java
        repository/
            CustomerRepository.java
            ProductRepository.java
        runner/
            OrderRunner.java
        OrdermanagementApplication.java
    resources/
        application.properties
```

## Entity Relationship Diagram

```mermaid
erDiagram

    CUSTOMER ||--|| ADDRESS : has
    CUSTOMER ||--o{ CUSTOMER_ORDER : places
    CUSTOMER_ORDER ||--o{ ORDER_PRODUCTS : contains
    PRODUCT ||--o{ ORDER_PRODUCTS : appears_in

    CUSTOMER {
        Long id PK
        String name
        String email
        Long address_id FK
    }

    ADDRESS {
        Long id PK
        String street
        String city
        String state
        String zip_code
    }

    CUSTOMER_ORDER {
        Long id PK
        LocalDate order_date
        Long customer_id FK
    }

    PRODUCT {
        Long id PK
        String name
        String category
        BigDecimal price
        int stock_quantity
    }

    ORDER_PRODUCTS {
        Long order_id PK, FK
        Long product_id PK, FK
    }
```

## Entity Relationships

### One-to-One: Customer and Address

Each customer is associated with one address.

The Customer entity owns the relationship using
@OneToOne and @JoinColumn.

The customers table contains a unique address_id
foreign key referencing the addresses table.

CascadeType.PERSIST and CascadeType.MERGE allow
persistence and merge operations on the customer
to propagate to the associated address.

FetchType.EAGER is used because the application
displays the customer's address whenever customer
information is retrieved.

### One-to-Many: Customer and Order

A customer can place multiple orders.

The Customer entity uses @OneToMany with
mappedBy = "customer".

This identifies the customer field inside the
Order entity as the owning side of the relationship.

CascadeType.PERSIST and CascadeType.MERGE allow
associated orders to be persisted and merged
through the Customer entity.

FetchType.LAZY prevents the orders collection
from being retrieved unnecessarily.

### Many-to-One: Order and Customer

Multiple orders can belong to one customer.

The Order entity uses @ManyToOne and @JoinColumn
to establish the relationship.

The customer_orders table contains the customer_id
foreign key referencing the customers table.

The Order entity is the owning side of this
bidirectional relationship.

FetchType.LAZY is used to avoid unnecessarily
retrieving customer information.

### Many-to-Many: Order and Product

An order can contain multiple products, and a
product can appear in multiple orders.

The Order entity owns the relationship using
@ManyToMany and @JoinTable.

The Product entity uses @ManyToMany with
mappedBy = "products".

Hibernate creates an intermediate table called
order_products containing order_id and product_id
foreign keys.

Both collections use FetchType.LAZY.

Cascade removal is intentionally excluded because
products may be shared across multiple orders.

## Database Tables

| Table | Purpose |
|---|---|
| customers | Stores customer information |
| addresses | Stores customer addresses |
| customer_orders | Stores customer orders |
| products | Stores product information |
| order_products | Associates orders with products |

## Cascade Configuration

The application uses the following cascade types:

- CascadeType.PERSIST
- CascadeType.MERGE

These cascade operations are configured on the
Customer-to-Address and Customer-to-Order relationships.

Saving a new customer automatically persists its
new address and associated orders.

Products are saved independently because they can
exist without being associated with an order.

## Fetch Strategy

| Relationship | Fetch Type |
|---|---|
| Customer to Address | EAGER |
| Customer to Orders | LAZY |
| Order to Customer | LAZY |
| Order to Products | LAZY |
| Product to Orders | LAZY |

Lazy fetching reduces unnecessary database retrieval
by loading associated data when it is needed.

The address uses eager fetching because it is
required when displaying customer information.

## Repository Layer

CustomerRepository extends JpaRepository<Customer, Long>
and provides built-in database operations for customers.

ProductRepository extends JpaRepository<Product, Long>
and provides built-in database operations for products.

ProductRepository also defines the derived query method:

```java
Optional<Product> findByName(String name);
```

Spring Data JPA automatically generates the query
implementation based on the method name.

The demonstration assumes that product names are unique.

## Transaction Management

OrderRunner uses TransactionTemplate to execute
database operations in two separate transactions.

Transaction 1 creates and persists the sample
products, customer, address, and orders.

Transaction 2 retrieves the customer and associated
entities from the database.

Keeping the retrieval operations inside an active
transaction allows Hibernate to initialize lazy
relationships without LazyInitializationException.

Using separate transactions also demonstrates that
the relationships were actually persisted rather
than simply accessed from the original Java objects.

## Preventing Infinite Recursion

Bidirectional relationships can cause infinite
recursion when associated objects reference each other.

The entity toString() methods intentionally exclude
relationship fields and collections.

Associated entities are printed explicitly inside
OrderRunner instead.

This application does not expose entities through
a JSON REST API.

## Application Demonstration

The application creates:

- One customer: John Smith
- One customer address
- Two customer orders
- Three unique products

### Sample Orders

| Order | Products |
|---|---|
| Order 1 | Laptop, Mouse |
| Order 2 | Keyboard, Mouse |

The Mouse product is shared between both orders
without creating duplicate product records.

## Relationship Verification

The application performs explicit validation checks
to confirm the following:

- The customer address has been persisted.
- The customer has exactly two orders.
- Each order contains two products.
- Each order references the correct customer.
- Both orders reference the same Mouse product.
- The Mouse product appears in two orders.
- Exactly three unique products exist.
- Exactly one customer exists.

If a validation check fails, the application
throws an IllegalStateException.

## Sample Console Output

```text
CUSTOMER ORDER MANAGEMENT SYSTEM

--- MANY-TO-MANY: SHARED PRODUCT ---

Product: Mouse
Product ID: 2
Appears in 2 orders.
Associated order ID: 1
Associated order ID: 2

--- DATABASE SUMMARY ---

Total customers: 1
Total unique products: 3
Total customer orders: 2

ALL RELATIONSHIP CHECKS PASSED

BUILD SUCCESS
```

## How to Run

### Prerequisites

- Java Development Kit 21
- IntelliJ IDEA or another Java IDE

The included Maven Wrapper allows the project
to run without a separate Maven installation.

### Compile the Application

Windows:

```powershell
.\mvnw.cmd clean compile
```

### Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application automatically creates the database,
inserts sample data, retrieves related entities,
prints the results, and validates the relationships.

## Database Configuration

The application uses an in-memory H2 database
named orderdb.

Hibernate automatically creates the database
schema at startup and drops it at shutdown.

Data is not permanently retained after the
application exits.

## Future Improvements

- Integrate PostgreSQL or MySQL.
- Develop REST API endpoints.
- Add a dedicated service layer.
- Implement DTOs for API responses.
- Add automated repository integration tests.
- Implement customer authentication and authorization.
- Containerize the application using Docker.
- Deploy the application to AWS.
- Integrate Amazon RDS for persistent storage.
- Implement CI/CD using GitHub Actions.