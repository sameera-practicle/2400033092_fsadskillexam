package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.Date;
import java.util.Scanner;

public class ClientDemo {

    public static void main(String[] args) {
        // Create session factory
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Inventory.class)
                .buildSessionFactory();

        Scanner scanner = new Scanner(System.in);
        
        try {
            boolean running = true;
            while (running) {
                System.out.println("--- Inventory Operations ---");
                System.out.println("1. Insert a new record");
                System.out.println("2. Delete a record based on ID");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                
                int choice = scanner.nextInt();
                
                switch (choice) {
                    case 1:
                        insertRecord(factory, scanner);
                        break;
                    case 2:
                        deleteRecord(factory, scanner);
                        break;
                    case 3:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } finally {
            factory.close();
            scanner.close();
        }
    }

    private static void insertRecord(SessionFactory factory, Scanner scanner) {
        Session session = factory.getCurrentSession();
        try {
            System.out.println("Creating new inventory record...");
            
            scanner.nextLine(); // Consume newline
            System.out.print("Enter Item Name: ");
            String name = scanner.nextLine();
            
            System.out.print("Enter Item Description: ");
            String description = scanner.nextLine();
            
            System.out.print("Enter Item Status: ");
            String status = scanner.nextLine();

            // Create inventory object
            Inventory inventory = new Inventory(name, description, new Date(), status);

            // Start a transaction
            session.beginTransaction();

            // Save the inventory object
            System.out.println("Saving the inventory record...");
            session.save(inventory);

            // Commit transaction
            session.getTransaction().commit();

            System.out.println("Record inserted successfully with ID: " + inventory.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deleteRecord(SessionFactory factory, Scanner scanner) {
        Session session = factory.getCurrentSession();
        try {
            System.out.print("Enter Inventory ID to delete: ");
            int id = scanner.nextInt();

            session.beginTransaction();

            // Retrieve the record
            Inventory inventory = session.get(Inventory.class, id);

            if (inventory != null) {
                System.out.println("Deleting inventory record: " + inventory);
                session.delete(inventory);
                System.out.println("Record deleted successfully.");
            } else {
                System.out.println("Inventory record with ID " + id + " not found.");
            }

            session.getTransaction().commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
