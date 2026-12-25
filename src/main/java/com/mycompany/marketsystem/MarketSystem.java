package com.mycompany.marketsystem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class MarketSystem {
    static Scanner sc = new Scanner(System.in);
    static ProductDAO products = new ProductDAO();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== MARKET SYSTEM ===");
            System.out.println("1. Show products");
            System.out.println("2. Add product");
            System.out.println("3. Delete product");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> showProducts();
                    case "2" -> addProduct();
                    case "3" -> deleteProduct();
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Wrong choice");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Not allowed: the category doesn't exist, or the product is on a receipt");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    static String ask(String text) {
        System.out.print(text);
        return sc.nextLine().trim();
    }

    static void showProducts() throws SQLException {
        for (Product p : products.getAll()) {
            System.out.println(p);
        }
    }

    static void addProduct() throws SQLException {
        String name = ask("Name: ");
        BigDecimal price = new BigDecimal(ask("Price: "));
        int quantity = Integer.parseInt(ask("Quantity: "));
        int categoryId = Integer.parseInt(ask("Category id (1 Drinks, 2 Bakery, 3 Dairy): "));
        products.add(name, price, quantity, categoryId);
        System.out.println("Product added");
    }

    static void deleteProduct() throws SQLException {
        int id = Integer.parseInt(ask("Product id: "));
        products.delete(id);
    }
}