\# 📚 Bookstore Management System – REST API



A backend REST API for managing books, users, authentication, and customer orders. The application is built using \*\*Java, Spring Boot, Spring Security, JWT, JPA/Hibernate, and MySQL\*\*.



\---



\## 🚀 Features



\* User registration

\* User login

\* JWT authentication

\* BCrypt password encryption

\* Role-based authorization

\* Customer and Admin roles

\* Book management

\* Order management

\* Customer order history

\* Admin order management

\* Order status validation

\* MySQL database integration

\* RESTful API architecture



\---



\## 🛠️ Technology Stack



| Technology      | Usage                          |

| --------------- | ------------------------------ |

| Java 17         | Programming language           |

| Spring Boot     | Backend framework              |

| Spring Security | Authentication \& authorization |

| JWT             | Token-based authentication     |

| Spring Data JPA | Database access                |

| Hibernate       | ORM                            |

| MySQL 8         | Database                       |

| Maven           | Build \& dependency management  |

| REST API        | Communication                  |



\---



\## 📂 Project Structure



```text

bookstore-api/

│

├── src/

│   ├── main/

│   │   ├── java/

│   │   │   └── com/bookstore/api/

│   │   │       ├── config/

│   │   │       │   └── SecurityConfig.java

│   │   │       │

│   │   │       ├── controller/

│   │   │       │   ├── AuthController.java

│   │   │       │   ├── BookController.java

│   │   │       │   └── OrderController.java

│   │   │       │

│   │   │       ├── entity/

│   │   │       │   ├── User.java

│   │   │       │   ├── Book.java

│   │   │       │   └── Order.java

│   │   │       │

│   │   │       ├── repository/

│   │   │       │   ├── UserRepository.java

│   │   │       │   ├── BookRepository.java

│   │   │       │   └── OrderRepository.java

│   │   │       │

│   │   │       ├── security/

│   │   │       │   └── JwtAuthenticationFilter.java

│   │   │       │

│   │   │       └── BookstoreApiApplication.java

│   │   │

│   │   └── resources/

│   │       └── application.properties

│   │

│   ├── test/

│   │

│   └── pom.xml

│

└── README.md

```



\---



\# 🔐 Authentication



The API uses \*\*JWT (JSON Web Token)\*\* authentication.



After successful login, the server returns a JWT token.



Use the token in protected API requests:



```text

Authorization: Bearer <JWT\_TOKEN>

```



Passwords are stored using \*\*BCrypt hashing\*\*.



\---



\# 👤 User Roles



The application supports two roles:



\### CUSTOMER



Customers can:



\* Login

\* View books

\* Place orders

\* View their orders

\* View customer-specific information



\### ADMIN



Administrators can:



\* Login

\* View all orders

\* View individual orders

\* Update order status

\* Delete orders

\* Access admin-specific endpoints



\---



\# 🔑 Authentication APIs



\## Register User



```http

POST /api/register

```



\### Request



```json

{

&#x20;   "name": "Prasad",

&#x20;   "email": "prasad@gmail.com",

&#x20;   "password": "prasad123",

&#x20;   "role": "CUSTOMER"

}

```



\### Response



```text

User registered successfully with ID: 1

```



\---



\## Login



```http

POST /api/login

```



\### Request



```json

{

&#x20;   "email": "prasad@gmail.com",

&#x20;   "password": "prasad123"

}

```



\### Response



```json

{

&#x20;   "token": "<JWT\_TOKEN>"

}

```



\---



\# 📚 Book APIs



\## Get All Books



```http

GET /api/books

```



Authentication: Not required.



\---



\## Get Book by ID



```http

GET /api/books/{id}

```



Example:



```http

GET /api/books/1

```



\---



\## Add Book



```http

POST /api/books

```



\---



\## Update Book



```http

PUT /api/books/{id}

```



\---



\## Delete Book



```http

DELETE /api/books/{id}

```



\---



\# 🛒 Order APIs



\## Create Order



```http

POST /api/orders

```



Authentication:



```text

CUSTOMER

```



\### Request



```json

{

&#x20;   "customerEmail": "prasad@gmail.com",

&#x20;   "totalAmount": 1299.00,

&#x20;   "status": "PLACED"

}

```



\---



\## Get All Orders



```http

GET /api/orders

```



Authentication:



```text

ADMIN

```



\---



\## Get Order by ID



```http

GET /api/orders/{id}

```



Authentication:



```text

ADMIN

```



Example:



```http

GET /api/orders/1

```



\---



\## Get Customer Orders



```http

GET /api/orders/customer/{email}

```



Authentication:



```text

CUSTOMER

```



Example:



```http

GET /api/orders/customer/prasad@gmail.com

```



\---



\## Update Order Status



```http

PUT /api/orders/{id}/status?status=SHIPPED

```



Authentication:



```text

ADMIN

```



\### Valid Status Values



```text

PLACED

CONFIRMED

SHIPPED

DELIVERED

CANCELLED

```



Invalid status values are rejected by the API.



\---



\## Delete Order



```http

DELETE /api/orders/{id}

```



Authentication:



```text

ADMIN

```



\---



\# 🔒 Role Permission Matrix



| Endpoint            | CUSTOMER | ADMIN |

| ------------------- | -------: | ----: |

| Register            |        ✅ |     ✅ |

| Login               |        ✅ |     ✅ |

| View Books          |        ✅ |     ✅ |

| Create Order        |        ✅ |     ❌ |

| View Own Orders     |        ✅ |     ❌ |

| View All Orders     |        ❌ |     ✅ |

| View Order by ID    |        ❌ |     ✅ |

| Update Order Status |        ❌ |     ✅ |

| Delete Order        |        ❌ |     ✅ |

| Admin Endpoint      |        ❌ |     ✅ |

| Customer Endpoint   |        ✅ |     ❌ |



\---



\# 🗄️ Database



Database:



```text

bookstore\_db

```



Tables:



```text

users

books

orders

```



\### Users



```text

id

name

email

password

role

```



\### Books



```text

id

title

author

description

genre

isbn

price

stockQuantity

imageUrl

```



\### Orders



```text

id

customerEmail

orderDate

status

totalAmount

```



\---



\# ▶️ How to Run



\## 1. Clone the repository



```bash

git clone <YOUR\_GITHUB\_REPOSITORY\_URL>

```



\## 2. Open the project



```bash

cd bookstore-api

```



\## 3. Configure MySQL



Create the database:



```sql

CREATE DATABASE bookstore\_db;

```



Update your database credentials in:



```text

src/main/resources/application.properties

```



Example:



```properties

spring.datasource.url=jdbc:mysql://localhost:3306/bookstore\_db

spring.datasource.username=root

spring.datasource.password=YOUR\_PASSWORD



spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=true

```



\## 4. Build the project



Windows PowerShell:



```powershell

.\\mvnw.cmd clean compile

```



Expected:



```text

BUILD SUCCESS

```



\## 5. Start the application



```powershell

.\\mvnw.cmd spring-boot:run

```



The API runs on:



```text

http://localhost:8080

```



\---



\# 🧪 Testing



The APIs can be tested using:



\* PowerShell

\* Postman

\* Insomnia

\* Any REST API client



Example PowerShell login:



```powershell

$body = @{

&#x20;   email = "prasad@gmail.com"

&#x20;   password = "prasad123"

} | ConvertTo-Json



$response = Invoke-RestMethod `

&#x20;   -Uri "http://localhost:8080/api/login" `

&#x20;   -Method POST `

&#x20;   -ContentType "application/json" `

&#x20;   -Body $body



$token = $response.token

```



Example authenticated request:



```powershell

Invoke-RestMethod `

&#x20;   -Uri "http://localhost:8080/api/customer" `

&#x20;   -Method GET `

&#x20;   -Headers @{

&#x20;       Authorization = "Bearer $token"

&#x20;   }

```



\---



\# 🛡️ Security Testing



The project verifies role-based access.



Example:



```text

CUSTOMER → Admin endpoint

403 Forbidden

```



```text

ADMIN → Admin endpoint

200 OK

```



```text

CUSTOMER → Admin order status update

403 Forbidden

```



```text

ADMIN → Update order status

200 OK

```



This confirms that JWT authentication and role-based authorization are working.



\---



\# 📊 Order Status Workflow



```text

PLACED

&#x20;  ↓

CONFIRMED

&#x20;  ↓

SHIPPED

&#x20;  ↓

DELIVERED

```



Orders may also be:



```text

PLACED → CANCELLED

```



Only valid predefined statuses are accepted.



\---



\# 💡 Future Improvements



Possible future enhancements:



\* Shopping cart

\* Book search and filtering

\* Pagination

\* Book categories

\* Stock management

\* Payment gateway integration

\* Email notifications

\* Admin dashboard

\* Swagger/OpenAPI documentation

\* Docker deployment

\* Cloud deployment

\* React frontend



\---



\# 👨‍💻 Author



\*\*Prasad Gadale\*\*



B.Tech Computer Science Engineering



\---



\## ⭐ Project Highlights



This project demonstrates practical knowledge of:



```text

Java

Spring Boot

REST API

Spring Security

JWT

BCrypt

JPA/Hibernate

MySQL

Maven

Role-Based Access Control

CRUD Operations

Backend Development

## 📚 Project Documentation

[View/Download Bookstore Management System Documentation](./BOOKSTORE%20MANAGEMENT%20SYSTEM.pdf)


