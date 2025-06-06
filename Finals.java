import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Finals {
    static Scanner scan = new Scanner(System.in);

    public static void displayMenu() {
        System.out.println("---------- Welcome to MANG INASAL ----------");
        System.out.println("|                 Menu                     |");
        System.out.println("|  1. PM1 Chicken Paa     ; ₱122           |");
        System.out.println("|  2. PM2 Chicken Pecho   ; ₱142           |");
        System.out.println("|  3. HH1 Halo - Halo     ; ₱99            |");
        System.out.println("--------------------------------------------");
    }

    public static boolean addItem(ArrayList<String> food, ArrayList<Integer> price, String itemAdd) {
        if (itemAdd.equalsIgnoreCase("pm1")) {
            food.add("PM1 Chicken Paa");
            price.add(122);
        } else if (itemAdd.equalsIgnoreCase("pm2")) {
            food.add("PM2 Chicken Pecho");
            price.add(142);
        } else if (itemAdd.equalsIgnoreCase("hh1")) {
            food.add("HH1 Halo - Halo");
            price.add(99);
        } else {
            System.out.println(itemAdd + " is not on the menu.");
            return false;
        }
        return true;
    }

    public static void takeOrder(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant) {
        while (true) {
            displayMenu();
            System.out.print("Enter food item code (PM1, PM2, HH1) or 'done' to finish: ");
            String itemAdd = scan.nextLine();

            if (itemAdd.equalsIgnoreCase("done")) break;

            boolean valid = addItem(food, price, itemAdd);
            if (!valid) continue;

            while (true) {
                try {
                    System.out.print("Enter quantity: ");
                    int quantAdd = Integer.parseInt(scan.nextLine());
                    if (quantAdd <= 0) {
                        System.out.println("Quantity must be a positive number.");
                        continue;
                    }
                    quant.add(quantAdd);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity. Please enter a number.");
                }
            }
        }
    }

    public static int getPayment(int total) {
        int payment;
        while (true) {
            try {
                System.out.print("Enter payment amount: ");
                payment = Integer.parseInt(scan.nextLine());
                if (payment < total) {
                    System.out.println("Insufficient payment. Please enter a valid amount.");
                } else {
                    return payment;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric amount.");
            }
        }
    }

    public static void printReceipt(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant, String username) {
        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println("Order Summary:");
        int total = 0;

        for (int i = 0; i < food.size(); i++) {
            int subtotal = price.get(i) * quant.get(i);
            System.out.println(quant.get(i) + " x " + food.get(i) + " - ₱" + subtotal);
            total += subtotal;
        }

        System.out.println("----------------------------------------");
        System.out.println("Total amount: ₱" + total);
        System.out.println();

        int payment = getPayment(total);
        System.out.println("Change: ₱" + (payment - total));
        System.out.println("----------------------------------------");
        System.out.println("Thank you for ordering at MANG INASAL! Enjoy your meal!");

        logTransaction(food, price, quant, total, username);
    }

    public static void logTransaction(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant, int total, String username) {
        try {
            FileWriter writer = new FileWriter("transactions.txt", true);
            BufferedWriter buffer = new BufferedWriter(writer);

            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDate = now.format(format);

            buffer.write("Date: " + formattedDate);
            buffer.newLine();
            buffer.write("Cashier: " + username);
            buffer.newLine();
            buffer.write("Items:");
            buffer.newLine();

            for (int i = 0; i < food.size(); i++) {
                buffer.write("- " + food.get(i) + " x" + quant.get(i) + " = ₱" + (price.get(i) * quant.get(i)));
                buffer.newLine();
            }

            buffer.write("Total: ₱" + total);
            buffer.newLine();
            buffer.write("----------------------------------------");
            buffer.newLine();

            buffer.close();
        } catch (IOException e) {
            System.out.println("An error occurred while logging the transaction.");
        }
    }

    public static void viewTransactionLogAndExit() {
        System.out.print("Do you want to view the transaction log? (y/n): ");
        String choice = scan.nextLine();
        if (choice.equalsIgnoreCase("y")) {
            try {
                File file = new File("transactions.txt");
                if (!file.exists()) {
                    System.out.println("No transactions have been recorded yet.");
                } else {
                    Scanner fileScanner = new Scanner(file);
                    System.out.println("\n========== TRANSACTION HISTORY ==========");
                    while (fileScanner.hasNextLine()) {
                        String line = fileScanner.nextLine();
                        System.out.println(line);
                    }
                    System.out.println("=========================================\n");
                    fileScanner.close();
                }
            } catch (IOException e) {
                System.out.println("An error occurred while reading the transaction file.");
            }
        }
        System.out.println("Thank you for using MANG INASAL! Goodbye!");
        System.exit(0);  // Exit program after viewing transaction log or skipping it
    }

    public static void viewCurrentOrders(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant) {
        if (food.isEmpty()) {
            System.out.println("No current orders.");
            return;
        }
        System.out.println("Current Orders:");
        for (int i = 0; i < food.size(); i++) {
            int itemTotal = price.get(i) * quant.get(i);
            System.out.println((i + 1) + ". " + food.get(i) + " - Quantity: " + quant.get(i)
                    + ", Price each: ₱" + price.get(i) + ", Total: ₱" + itemTotal);
        }
    }

    public static void updateOrder(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant) {
        if (food.isEmpty()) {
            System.out.println("No orders to update.");
            return;
        }
        viewCurrentOrders(food, price, quant);

        int index = -1;
        while (true) {
            try {
                System.out.print("Enter the order number to update quantity: ");
                index = Integer.parseInt(scan.nextLine()) - 1;
                if (index < 0 || index >= food.size()) {
                    System.out.println("Invalid order number.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }

        int newQuantity = -1;
        while (true) {
            try {
                System.out.print("Enter the new quantity: ");
                newQuantity = Integer.parseInt(scan.nextLine());
                if (newQuantity <= 0) {
                    System.out.println("Quantity must be positive.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        quant.set(index, newQuantity);
        System.out.println("Order updated successfully.");
    }

    public static void removeOrder(ArrayList<String> food, ArrayList<Integer> price, ArrayList<Integer> quant) {
        if (food.isEmpty()) {
            System.out.println("No orders to remove.");
            return;
        }
        viewCurrentOrders(food, price, quant);

        int index = -1;
        while (true) {
            try {
                System.out.print("Enter the order number to remove: ");
                index = Integer.parseInt(scan.nextLine()) - 1;
                if (index < 0 || index >= food.size()) {
                    System.out.println("Invalid order number.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }

        food.remove(index);
        price.remove(index);
        quant.remove(index);
        System.out.println("Order removed successfully.");
    }

    public static void main(String[] args) {
        ArrayList<String> usernameCred = new ArrayList<>();
        ArrayList<String> passwordCred = new ArrayList<>();
        String currentUser = "";

        System.out.println("-------------------------------------------");
        System.out.println("|               Welcome!                  |");
        System.out.println("|             Please Sign Up              |");
        System.out.println("-------------------------------------------");

        System.out.print("| Enter a username: ");
        String username = scan.nextLine();

        while (true) {
            if (!username.matches("^[a-zA-Z0-9]{5,15}$")) {
                System.out.println("Invalid username. Must be alphanumeric and 5–15 characters long.");
                System.out.print("| Enter a username: ");
                username = scan.nextLine();
            } else {
                usernameCred.add(username);
                System.out.println("Successful!");
                break;
            }
        }

        System.out.print("| Enter a password: ");
        String password = scan.nextLine();

        while (true) {
            if (!password.matches("^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]{8,20}$")) {
                System.out.println("| Invalid password!");
                System.out.println("| - Must contain 1 uppercase letter");
                System.out.println("| - Must contain 1 number");
                System.out.println("| - Must be 8–20 characters long");
                System.out.print("| Enter a password: ");
                password = scan.nextLine();
            } else {
                passwordCred.add(password);
                System.out.println("Successful!");
                break;
            }
        }

        System.out.println("-------------------------------------------");
        System.out.println("|           Sign-Up Successful!           |");
        System.out.println("|          Proceeding to Sign-in          |");
        System.out.println("-------------------------------------------");

        while (true) {
            System.out.println("-------------------------------------------");
            System.out.println("|             Please Sign In              |");
            System.out.println("-------------------------------------------");

            System.out.print("| Enter your username: ");
            String loginUsername = scan.nextLine();

            System.out.print("| Enter your password: ");
            String loginPassword = scan.nextLine();

            boolean loggedIn = false;

            for (int i = 0; i < usernameCred.size(); i++) {
                if (usernameCred.get(i).equals(loginUsername) && passwordCred.get(i).equals(loginPassword)) {
                    loggedIn = true;
                    currentUser = loginUsername;
                    break;
                }
            }

            if (loggedIn) {
                System.out.println("|-----------------------------------------|");
                System.out.println("|              Login Successful!          |");
                System.out.println("|          Welcome, " + currentUser + "!                |");
                System.out.println("|-----------------------------------------|");
                break;
            } else {
                System.out.println("|        Invalid username or password.    |");
            }
        }

        // Orders lists
        ArrayList<String> food = new ArrayList<>();
        ArrayList<Integer> price = new ArrayList<>();
        ArrayList<Integer> quant = new ArrayList<>();

        while (true) {
            System.out.println("-------------------------------------------");
            System.out.println("|               Options                   |");
            System.out.println("| 1. Place an Order                       |");
            System.out.println("| 2. View Current Orders                  |");
            System.out.println("| 3. Update an Order                      |");
            System.out.println("| 4. Remove an Order                      |");
            System.out.println("| 5. Checkout                             |");
            System.out.println("| 6. Exit                                 |");
            System.out.println("-------------------------------------------");
            System.out.print("Choose an option: ");
            String option = scan.nextLine();

            switch (option) {
                case "1":
                    takeOrder(food, price, quant);
                    break;
                case "2":
                    viewCurrentOrders(food, price, quant);
                    break;
                case "3":
                    updateOrder(food, price, quant);
                    break;
                case "4":
                    removeOrder(food, price, quant);
                    break;
                case "5":
                    if (food.isEmpty()) {
                        System.out.println("No items to checkout.");
                    } else {
                        printReceipt(food, price, quant, currentUser);
                        viewTransactionLogAndExit();  // Program ends here after showing transaction history
                    }
                    break;
                case "6":
                    System.out.println("Thank you for using MANG INASAL! Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option. Please choose again.");
            }
        }
    }
}
