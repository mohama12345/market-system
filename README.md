
# Market System

A desktop program to manage products, stock and sales in a grocery market.

## Features
- Add, delete and search products
- Low stock shown in red
- Add products to a cart and complete a sale
- Stock goes down automatically after each sale
- Show the receipt for any sale
- Show all sales and today's total

## Tools
- Java 25 and Swing (FlatLaf)
- MySQL 8.0 and JDBC
- Maven

## How to run
1. Run `schema.sql` in MySQL to create the database.
2. Create a file called `db.properties` next to `pom.xml`:

```
url=jdbc:mysql://localhost:3306/market
user=root
password=My_PASSWORD
```

3. Open the project in NetBeans and run `MarketFrame.java`.

## What I learned
I learned how to connect database to java and how to get data and maki crud operations 