package org.example;

import com.culinary.forms.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Culinary Studio DB System ===");
            System.out.println("1. Manage Chefs");
            System.out.println("2. Manage Kitchens");
            System.out.println("3. Manage Workshops");
            System.out.println("4. Manage Students");
            System.out.println("5. Manage Enrollments");
            System.out.println("6. Manage Suppliers");
            System.out.println("7. Manage Ingredients");
            System.out.println("8. Manage Deliveries & Batches");
            System.out.println("9. Manage Batch Usage");
            System.out.println("10. Reports (6 Inquiries)");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: ChefForm.menu(sc); break;
                case 2: KitchenForm.menu(sc); break;
                case 3: WorkshopForm.menu(sc); break;
                case 4: StudentForm.menu(sc); break;
                case 5: EnrollmentForm.menu(sc); break;
                case 6: SupplierForm.menu(sc); break;
                case 7:
                    new IngredientForm().setVisible(true);
                    break;

                case 8:
                    new DeliveryForm().setVisible(true);
                    break;

                case 9:
                    new BatchUsageForm().setVisible(true);
                    break;
                case 10: ReportsForm.reportsMenu(sc); break;
                case 0: System.exit(0);
            }
        }
    }
}