# E-Commerce Application

A full-stack e-commerce application built with **Spring Boot**,
**React**, and **MySQL**. The backend exposes REST APIs for
authentication, product and category management, shopping carts, orders,
addresses, payments, and analytics.This is a fully `deployed` application 
anyone on the internet can access. Also, the application can be run locally
with Docker Compose using prebuilt Docker Hub images.

<a href="https://jocular-kangaroo-ed4dfe.netlify.app" target="_blank" rel="noopener noreferrer">API Documentation</a>

## Table of Contents
-   [Features](#features)
-   [Technology Stack](#technology-stack)
-   [Architecture](#architecture)
-   [Database Diagram](#database-diagram)
-   [Some Workflows](#some-workflows)
-   [Sample Users](#sample-users)
-   [Running with Docker](#running-with-docker)
-   [Notes](#notes)

## Features
-   User registration, sign-in, sign-out, and JWT cookie-based
    authentication
-   Role-based access  control for administrative and seller operations
-   Product and category management
-   Product search, category filtering, and pagination
-   Product activation and soft deletion
-   Shopping cart management
-   Order placement and order status management
-   Address management
-   Stripe payment integration
-   Product image upload through Cloudinary
-   Admin analytics

## Technology Stack

| Area             | Technologies                |
|------------------|-----------------------------|
| Frontend         | React, Vite                 |
| Backend          | Java 21, Spring Boot 3.5.14 |
| ORM              | Spring Data JPA, Hibernate  |
| Database         | MySQL 8                     |
| Security         | Spring Security, JWT        |
| Payments         | Stripe                      |
| Image storage    | Cloudinary                  |
| Object mapping   | ModelMapper                 |
| Containerization | Docker, Docker Compose      |
| Free Deployment  | Render, Aiven, Netlify      |

## Architecture

The backend follows a **three-layer architecture**. The React
application communicates with the backend through REST APIs. The backend
uses DTOs to transfer request and response data and JPA entities to
represent persisted data.

``` mermaid
flowchart TB
    UI["React Frontend"]
    subgraph Backend["Spring Boot Backend"]
        C["Controller Layer<br/>REST endpoints"]
        S["Service Layer<br/>Business logic"]
        R["Repository Layer<br/>Spring Data JPA"]
        M["Model / Entities"]
        P["Payload / DTOs"]
        C <--> S
        S <--> R
        S <--> M
        C <--> P
    end
    DB[("MySQL Database")]
    UI <-->|"HTTP / JSON"| C
    R <-->|"JPA / Hibernate"| DB
    S <-.->|"External integrations"| EXT["Strip,Cloudinary"]
```

### Layer responsibilities

| Layer      | Responsibility                                                                             | Project Package |
|------------|--------------------------------------------------------------------------------------------|-----------------|
| Controller | Receives HTTP requests, validates input, invokes services, and returns HTTP responses.     | `controller`    |
| Service    | Implements business rules and coordinates repositories and external services integrations. | `service`       |
| Repository | Performs database operations through Spring Data JPA.                                      | `repositories`  |


### Main backend components

**Controllers** - `AuthController` - `ProductController` -
`CategoryController` - `CartController` - `OrderController` -
`AddressController` - `AnalyticsController`

**Services** - `AuthService` / `AuthServiceImpl` - `ProductService` /
`ProductServiceImpl` - `CategoryService` / `CategoryServiceImpl` -
`CartService` / `CartServiceImpl` - `OrderService` /
`OrderServiceImpl` - `AddressService` / `AddressServiceImpl` -
`AnalyticsService` / `AnalyticsServiceImpl` - `FileService` /
`FileServiceImpl` - `StripeService` / `StripeServiceImpl`

**Repositories** - `UserRepository` - `RoleRepository` -
`ProductRepository` - `CategoryRepository` - `CartRepository` -
`CartItemRepository` - `OrderRepository` - `OrderItemRepository` -
`PaymentRepository` - `AddressRepository`


## Database Diagram

This ER diagram shows JPA relationship and properties of `model` classes. As Hibernate ORM is used
Field types are the Java property types declared in those classes 
(for example, Long, Integer, Double, String, and LocalDate), not SQL column types.



``` mermaid
erDiagram
    USER {
        Long userId PK
        String userName UK
        String email UK
        String password
    }

    ROLE {
        Integer roleId PK
        AppRole roleName
    }

    USER_ROLE {
        Long user_id FK
        Integer role_id FK
    }

    ADDRESS {
        Long addressId PK
        String street
        String buildingName
        String city
        String state
        String country
        String pincode
        Long user_id FK
    }

    CART {
        Long cartId PK
        Long user_id FK
        Double totalPrice
    }

    CART_ITEM {
        Long cartItemId PK
        Long cart_id FK
        Long product_id FK
        Integer quantity
        Double discount
        Double productPrice
    }

    CATEGORY {
        Long categoryId PK
        String categoryName
    }

    PRODUCT {
        Long productId PK
        String productName
        String image
        String description
        Integer quantity
        double price
        double discount
        double specialPrice
        boolean isActive
        Long category_id FK
        Long seller_id FK
    }

    ORDER {
        Long orderId PK
        String email
        LocalDate orderDate
        Long payment_id FK
        Double totalAmount
        String orderStatus
        Long address_id FK
    }

    ORDER_ITEM {
        Long orderItemId PK
        Long product_id FK
        Long order_id FK
        Integer quantity
        double discount
        double orderedProductPrice
    }

    PAYMENT {
        Long paymentId PK
        String paymentMethod
        String pgPaymentId
        String pgStatus
        String pgResponseMessage
        String pgName
    }

    USER ||--o{ USER_ROLE : has
    ROLE ||--o{ USER_ROLE : assigned_to
    USER ||--o{ ADDRESS : has
    USER ||--o| CART : owns
    USER ||--o{ PRODUCT : sells
    CATEGORY ||--o{ PRODUCT : categorizes
    CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : appears_in
    ADDRESS ||--o{ ORDER : used_for
    PAYMENT ||--o| ORDER : payment_for
    ORDER ||--o{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : ordered_as
```

### Entity relationship notes

-   `User` and `Role` have a many-to-many relationship through the
    `user_role` join table.
-   `User` has a one-to-many relationship with `Address` and `Product`.
-   `User` and `Cart` have a one-to-one relationship.
-   `Category` has a one-to-many relationship with `Product`.
-   `Cart` has a one-to-many relationship with `CartItem`; each
    `CartItem` references one `Product`.
-   `Order` has a one-to-many relationship with `OrderItem`; each
    `OrderItem` references one `Product`.
-   `Order` references one `Address` and has a one-to-one relationship
    with `Payment`.

### Notes about the source entities

-   `AppRole` is an enum with `ROLE_USER`, `ROLE_SELLER`, and
    `ROLE_ADMIN`; it is stored through `Role.roleName` using
    `EnumType.STRING`.
-   `User.roles` creates the `user_role` join table with `user_id` and
    `role_id` join columns.
-   `Cart.cartItems` and `Product.products` are the two sides of the
    `CartItem` relationship. In `Product`, the Java collection property
    is named `products` but its element type is `CartItem`.
-   `Order.orderItems` and `Payment.order` are inverse relationship
    properties; their foreign-key ownership is on `OrderItem.order` and
    `Order.payment`, respectively.
-   Relationship foreign-key columns shown in the diagram are inferred
    from the `@JoinColumn` and `@JoinTable` annotations.

## Some Workflows
### PlaceOrder()
#### Execution Steps:  
1.Authenticate user.  
2.Retrieve shopping cart.  
3.Validate delivery address.  
4.Save payment information.  
5.Create and save order.  
6.Save order items.  
7.Update product stock.  
8.Remove purchased products from cart.  
9.Generate OrderDTO.  
10.Return successful response.

#### Sequence Diagram:
```mermaid
sequenceDiagram
autonumber

    actor User
    participant Controller as OrderController
    participant Auth as AuthUtil
    participant Service as OrderServiceImpl
    participant Cart as CartRepository
    participant Address as AddressRepository
    participant Payment as PaymentRepository
    participant Order as OrderRepository
    participant OrderItem as OrderItemRepository
    participant Product as ProductRepository
    participant CartService as CartServiceImpl

    User->>Controller: Place Order Request
    Controller->>Auth: Get logged-in email
    Auth-->>Controller: Return email

    Controller->>Service: placeOrder(email, addressId, paymentDetails)

    Service->>Cart: Find user's cart
    Cart-->>Service: Return cart

    Service->>Address: Find delivery address
    Address-->>Service: Return address

    Service->>Payment: Save payment details
    Payment-->>Service: Payment saved

    Service->>Order: Save order
    Order-->>Service: Order saved

    loop For each cart item
        Service->>OrderItem: Save order item
        OrderItem-->>Service: Order item saved
    end

    loop For each purchased product
        Service->>Product: Update product stock
        Product-->>Service: Stock updated

        Service->>CartService: Remove product from cart
        CartService-->>Service: Cart item removed
    end

    Service->>Service: Convert Order to OrderDTO
    Service-->>Controller: Return OrderDTO

    Controller-->>User: 201 CREATED + OrderDTO
```

### StripePayment()
#### Execution Steps:
1.User clicks the checkout button.  
2.Frontend calls /api/order/stripe-client-secret.  
3.Backend calls StripeService.paymentIntent() to create a PaymentIntent.  
4.Stripe returns the PaymentIntent client secret to the frontend.  
5.Frontend uses Stripe.js and the client secret to confirm payment.  
6.Stripe returns the payment confirmation result.  
7.If payment is successful, the frontend calls the placeOrder() API to create the order.

#### Sequence Diagram:
```mermaid
sequenceDiagram
    autonumber

    actor User
    participant Frontend as React Frontend
    participant Controller as OrderController
    participant StripeService as StripeService
    participant Stripe as Stripe API

    User->>Frontend: Click Checkout

    Frontend->>Controller: POST /api/order/stripe-client-secret
    Note right of Frontend: StripePaymentDto

    Controller->>StripeService: paymentIntent(stripePaymentDto)

    StripeService->>Stripe: Create PaymentIntent
    Stripe-->>StripeService: Return PaymentIntent

    StripeService-->>Controller: Return Client Secret
    Controller-->>Frontend: Client Secret (201 CREATED)

    Frontend->>Stripe: Confirm Payment using Client Secret
    Stripe-->>Frontend: Return Payment Result

    alt Payment Successful
        Frontend-->>User: Payment Successful
        Note over Frontend: Call placeOrder() API
    else Payment Failed
        Frontend-->>User: Display Payment Error
    end
```

### UpdateProductImage()
#### Execution Steps:
1.Admin/Seller selects a product image.  
2.Frontend sends a multipart image upload request. 
3.Backend retrieves the product using productId.  
4.ProductServiceImpl calls FileServiceImpl.uploadImage().  
5.Image is uploaded to the cloudinary image cloud.  
6.Cloudinary returns the secure_url.  
7.Backend sets the image URL and saves the updated product.  
8.Backend returns the updated ProductDTO to the frontend.

#### Sequence Diagram:
```mermaid
sequenceDiagram
    autonumber

    actor Admin/Seller
    participant Frontend as React Frontend
    participant Controller as ProductController
    participant Service as ProductServiceImpl
    participant FileService as FileServiceImpl
    participant Cloudinary
    participant DB as Database

    Admin/Seller->>Frontend: Select Product Image
    Frontend->>Controller: PUT /products/{productId}/image
    Note right of Frontend: MultipartFile image

    Controller->>Service: updateProductImage(productId, image)

    Service->>DB: Find product by ID
    DB-->>Service: Return product

    Service->>FileService: uploadImage(path, image)
    FileService->>Cloudinary: Upload image
    Cloudinary-->>FileService: Return secure_url

    FileService-->>Service: Return image URL

    Service->>Service: Set product image URL
    Service->>DB: Save updated product
    DB-->>Service: Return updated product

    Service->>Service: Convert Product to ProductDTO
    Service-->>Controller: Return updated ProductDTO

    Controller-->>Frontend: HTTP 200 OK
    Frontend-->>Admin/Seller: Display updated product image
```

## Sample Users
Both in live application and local run you can register providing username and password if you wish. For your quick Testing purpose below are some sample users.  
Note: Please Revert the actions performed as ADMIN/SELLER so others can see the project consistent.  

| Username | Password  |
|----------|-----------|
| user1    | password1 |
| user2    | password2 |
| user3    | password3 |
| seller1  | password2 |
| seller2  | password2 |
| seller3  | password3 |
| admin    | adminPass |

### Sample Stripe Credentials

| Attribute  | Value               |
|------------|---------------------|
| Card ID    | 4242 4242 4242 4242 |
| Expiration | Any Future Month    |
| CVC        | Any 3 digit number  |

## Running with Docker
The repository includes a `docker-compose.yaml` that starts three
containers:

| Container | Image                                   | Host port |
|-----------|-----------------------------------------|-----------|
| Frontend  | `kamrul4h3190/ecom-frontend:latest`     | `5173`    |
| Backend   | `kamrul4h3190/ecommerce-backend:latest` | `8080`    |
| MySQL     | `mysql:8.0.44`                          | `3306`    |

Docker Compose creates two named volumes:

-   `mysql_data` stores MySQL database files so database data persists
    when containers are recreated.
-   `backend_images` stores the backend's `/app/images` directory.
-   `Cloudinary` has been used as image cloud, so the `backend_images` volume is not necessary to store images.

### Prerequisites

-   Docker Desktop (or Docker Engine with the Compose plugin)
-   Intellij Idea (For convenient terminal access)

### 1. Clone the repository
Create a folder anywhere convenient on your computer where you want to keep the project.
Open a terminal inside that newly created folder and execute:
``` bash
git clone https://github.com/Kamrul4h3190/Ecommerce_Project.git
```
This will download the project into a new Ecommerce_Project directory.

### 2. Start the application
Open the downloaded project using IntelliJ IDEA. Access the inbuilt
terminal and run the following commands.
``` bash
docker compose pull
docker compose up -d
```

The first command pulls the images configured in Compose. The second
starts MySQL, waits for its health check before starting the backend,
and then starts the frontend.

### 3. Check container status and logs
To see running containers run the following command
``` bash
docker compose ps
```

To inspect an individual service

``` bash
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f mysql
```
### 4. Access the application
Once all containers are running access from your browser :  
`Caution` : disable any types of `addBlocker` plugins, those may block `stripe/cloudinary` operations.

| Application         | URL                                           |
|---------------------|-----------------------------------------------|
| React frontend      | <http://localhost:5173>                       |
| Spring Boot backend | <http://localhost:8080>                       |
| API Documentation   | <http://localhost:8080/swagger-ui/index.html> |

The backend API base path is `/api`.

### 5. Stop the application

``` bash
docker compose down
```

This stops and removes the containers and default network. **It does not
delete the named volumes**, so the MySQL data and backend image volume
remain available for the next startup.

Start it again with:

``` bash
docker compose up -d
```

> **Warning:** `docker compose down -v` also deletes the named volumes,
> including `mysql_data`. This permanently removes the database data
> stored in that volume. Use it only when you intentionally want to
> remove the persisted data.

### 6. Useful Docker Commands

| Purpose                                | Command                  |
|----------------------------------------|--------------------------|
| Start containers                       | `docker compose up -d`   |
| Stop containers                        | `docker compose down`    |
| Pull latest configured images          | `docker compose pull`    |
| View running containers                | `docker compose ps`      |
| Follow all logs                        | `docker compose logs -f` |
| Restart services                       | `docker compose restart` |
| Stop and remove containers and volumes | `docker compose down -v` |

## Notes
-   Free hosted backend may initially take up to 2 minutes to start, As it hibernates after 15 minutes of inactivity. After initial loading later API calls become fast.
-   The Compose configuration uses prebuilt Docker Hub images, it does
    not build the frontend or backend images locally.
-   The backend Dockerfile uses a multi-stage build with Java 21 and
    Maven.
-   The backend config sets `spring.jpa.hibernate.ddl-auto=validate`.
    The application expects the MySQL schema to already exist and match
    the JPA entities; it does not automatically create or update the
    schema at startup.
-   The frontend and backend are separate images. The Compose
    file in this repository orchestrates the frontend image alongside
    the backend and database.
