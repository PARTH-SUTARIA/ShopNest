import java.sql.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCartApp {
    // Set JDBC driver name and database URL
    
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL = "jdbc:mysql://localhost:3306/shopping_cart_db";

    // Database credentials
    static final String USER = "your_mysql_username";
    static final String PASSWORD = "your_mysql_password";

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        String[] words = str.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase()).append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        Connection conn = null;
        Statement stmt = null;

        try {
            // Register JDBC Driver
            Class.forName(JDBC_DRIVER);

            // Open a connection
            System.out.println("Connecting to database...");
            conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            conn.setAutoCommit(false);

            System.out.println("Creating statement...");
            stmt = conn.createStatement();

            System.out.println("Welcome to ShopNest — Your Terminal E-Commerce Marketplace!\n");

            while (true) {
                System.out.println("\n╔══════════════════════════════╗");
                System.out.println("║\u001B[33m           SHOPNEST           \u001B[0m║");
                System.out.println("╠══════════════════════════════╣");
                System.out.println("║  1. Login as admin           ║");
                System.out.println("║  2. Login as user            ║");
                System.out.println("║  3. Register a user          ║");
                System.out.println("║  4. Exit portal              ║");
                System.out.println("╚══════════════════════════════╝");

                System.out.print("\nPlease enter a valid option: ");
                int mainMenuOption = scan.nextInt();
                scan.nextLine(); 

                try {
                    if (mainMenuOption == 4) {
                        System.out.println("\nThank you for visiting the portal!");
                        break;
                    } 
                    else if (mainMenuOption == 1) {
                        System.out.print("Enter admin username: ");
                        String name = scan.nextLine();
                        System.out.print("Enter admin password: ");
                        String password = scan.nextLine();

                        String loginQuery = "SELECT id, name, role FROM user WHERE name = '" + name
                                + "' AND password = '" + password + "' AND role = 'admin';";
                        ResultSet rs = stmt.executeQuery(loginQuery);

                        if (rs.next()) {
                            int userId = rs.getInt("id");
                            System.out.println("\nWelcome, " + capitalize(rs.getString("name")) + "! Role: admin");
                            rs.close();

                            while (true) {
                                System.out.println("\n╔══════════════════════════════╗");
                                System.out.println("║\u001B[33m       ADMIN MENU             \u001B[0m║");
                                System.out.println("╠══════════════════════════════╣");
                                System.out.println("║  1. Add Product              ║");
                                System.out.println("║  2. Update Product           ║");
                                System.out.println("║  3. Delete Product           ║");
                                System.out.println("║  4. View All Products        ║");
                                System.out.println("║  5. View All Orders          ║");
                                System.out.println("║  6. Logout                   ║");
                                System.out.println("╚══════════════════════════════╝");
                                System.out.print("Choice: ");
                                int adminMenuOption = scan.nextInt();
                                scan.nextLine();

                                try {
                                    if (adminMenuOption == 6) {
                                        System.out.println("Logged out.");
                                        break;
                                    } 
                                    else if (adminMenuOption == 1) {
                                        System.out.print("Name     : ");
                                        String productName = scan.nextLine();
                                        System.out.print("Category : ");
                                        String productCategory = scan.nextLine();
                                        System.out.print("Price    : ");
                                        double productPrice = scan.nextDouble();
                                        System.out.print("Stock    : ");
                                        int productStock = scan.nextInt();
                                        scan.nextLine();

                                        if (productPrice < 0 || productStock < 0) {
                                            System.out.println("Price and Stock cannot be negative.");
                                            continue;
                                        }

                                        String addProductQuery = "INSERT INTO product (name, category, price, stock) VALUES ('"
                                                + productName + "', '" + productCategory + "', " + productPrice + ", "
                                                + productStock + ");";
                                        stmt.executeUpdate(addProductQuery);
                                        System.out.println("\nProduct added successfully.");
                                        conn.commit();
                                    } 
                                    else if (adminMenuOption == 2) {
                                        String getProductsQuery = "SELECT id, name, category, price, stock FROM product ORDER BY id;";
                                        ResultSet productResultSet = stmt.executeQuery(getProductsQuery);
                                        System.out.printf("  %-5s %-35s %-15s %10s %8s%n", "ID", "Name", "Category", "Price", "Stock");
                                        while (productResultSet.next()) {
                                            System.out.printf("  %-5d %-35s %-15s %10.0f %8d%n",
                                                    productResultSet.getInt("id"),
                                                    capitalize(productResultSet.getString("name")),
                                                    capitalize(productResultSet.getString("category")),
                                                    productResultSet.getDouble("price"),
                                                    productResultSet.getInt("stock"));
                                        }
                                        productResultSet.close();

                                        System.out.print("\nProduct ID : ");
                                        int productId = scan.nextInt();
                                        System.out.print("New Price (0 to skip)  : ");
                                        double newProductPrice = scan.nextDouble();
                                        System.out.print("New Stock (-1 to skip) : ");
                                        int newProductStock = scan.nextInt();
                                        scan.nextLine();

                                        if (newProductPrice < 0 || newProductStock < -1) {
                                            System.out.println("Invalid input. Price cannot be negative. Stock cannot be less than -1.");
                                            continue;
                                        }

                                        String updateProductQuery = "UPDATE product SET ";
                                        boolean setComma = false;
                                        if (newProductPrice > 0) {
                                            updateProductQuery += "price = " + newProductPrice;
                                            setComma = true;
                                        }
                                        if (newProductStock >= 0) {
                                            if (setComma) updateProductQuery += ", ";
                                            updateProductQuery += "stock = " + newProductStock;
                                        }
                                        updateProductQuery += " WHERE id = " + productId + ";";

                                        if (newProductPrice > 0 || newProductStock >= 0) {
                                            int rows = stmt.executeUpdate(updateProductQuery);
                                            if (rows > 0)
                                                System.out.println("\nProduct updated.");
                                            else
                                                System.out.println("\nProduct not found.");
                                            conn.commit();
                                        } 
                                        else {
                                            System.out.println("\nNothing updated.");
                                        }
                                    } 
                                    else if (adminMenuOption == 3) {
                                        String getProductsQuery = "SELECT id, name, category, price, stock FROM product ORDER BY id;";
                                        ResultSet productResultSet = stmt.executeQuery(getProductsQuery);
                                        System.out.printf("  %-5s %-35s %-15s %10s %8s%n", "ID", "Name", "Category",
                                                "Price", "Stock");
                                        while (productResultSet.next()) {
                                            System.out.printf("  %-5d %-35s %-15s %10.0f %8d%n",
                                                    productResultSet.getInt("id"),
                                                    capitalize(productResultSet.getString("name")),
                                                    capitalize(productResultSet.getString("category")),
                                                    productResultSet.getDouble("price"),
                                                    productResultSet.getInt("stock"));
                                        }
                                        productResultSet.close();

                                        System.out.print("Product ID to delete: ");
                                        int productId = scan.nextInt();
                                        scan.nextLine();
                                        String deleteProductQuery = "DELETE FROM product WHERE id = " + productId + ";";
                                        int rows = stmt.executeUpdate(deleteProductQuery);
                                        if (rows > 0)
                                            System.out.println("\nProduct deleted.");
                                        else
                                            System.out.println("\nProduct not found.");
                                        conn.commit();
                                    } 
                                    else if (adminMenuOption == 4) {
                                        String getProductsQuery = "SELECT id, name, category, price, stock FROM product ORDER BY id;";
                                        ResultSet productResultSet = stmt.executeQuery(getProductsQuery);
                                        System.out.printf("  %-5s %-35s %-15s %10s %8s%n", "ID", "Name", "Category",
                                                "Price", "Stock");
                                        while (productResultSet.next()) {
                                            System.out.printf("  %-5d %-35s %-15s %10.0f %8d%n",
                                                    productResultSet.getInt("id"),
                                                    capitalize(productResultSet.getString("name")),
                                                    capitalize(productResultSet.getString("category")),
                                                    productResultSet.getDouble("price"),
                                                    productResultSet.getInt("stock"));
                                        }
                                        productResultSet.close();
                                    } 
                                    else if (adminMenuOption == 5) {
                                        String getOrdersQuery = "SELECT b.id, u.name AS customer, b.total_amount, b.bill_date "
                                                + "FROM bill b JOIN user u ON b.user_id = u.id ORDER BY b.id DESC;";

                                        ResultSet orderResultSet = stmt.executeQuery(getOrdersQuery);
                                        System.out.printf("  %-8s %-20s %12s %-22s%n", "Bill ID", "Customer", "Amount","Date");
                                        while (orderResultSet.next()) {
                                            System.out.printf("  %-8d %-20s %12.0f %-22s%n",
                                                    orderResultSet.getInt("id"),
                                                    capitalize(orderResultSet.getString("customer")),
                                                    orderResultSet.getDouble("total_amount"),
                                                    orderResultSet.getTimestamp("bill_date").toString());
                                        }
                                        orderResultSet.close();
                                    }
                                    else {
                                        System.out.println("Invalid choice. Please select a valid option from the menu.");
                                    }
                                } 
                                catch (SQLException se) {
                                    se.printStackTrace();
                                    System.out.println("Rolling back previous operations.");
                                    conn.rollback();
                                }
                            }
                        } 
                        else {
                            System.out.println("Invalid admin credentials.");
                            rs.close();
                        }
                    } 
                    else if (mainMenuOption == 2) {
                        System.out.print("Enter user username: ");
                        String name = scan.nextLine();
                        System.out.print("Enter user password: ");
                        String password = scan.nextLine();

                        String loginQuery = "SELECT id, name, role FROM user WHERE name = '" + name
                                + "' AND password = '" + password + "' AND role = 'user';";
                        ResultSet rs = stmt.executeQuery(loginQuery);

                        if (rs.next()) {
                            int userId = rs.getInt("id");
                            System.out.println("\nWelcome, " + capitalize(rs.getString("name")) + "! Role: user");
                            rs.close();

                            int cartId = -1;
                            Statement tempStmtForCart = conn.createStatement();
                            ResultSet cartRs = tempStmtForCart.executeQuery("SELECT id FROM cart WHERE user_id = " + userId + ";");
                            if (cartRs.next()) {
                                cartId = cartRs.getInt("id");
                            }
                            cartRs.close();

                            if (cartId == -1) {
                                tempStmtForCart.executeUpdate("INSERT INTO cart (user_id) VALUES (" + userId + ");", Statement.RETURN_GENERATED_KEYS);
                                ResultSet gKeys = tempStmtForCart.getGeneratedKeys();
                                if (gKeys.next()) {
                                    cartId = gKeys.getInt(1);
                                }
                                gKeys.close();
                                conn.commit();
                            }
                            tempStmtForCart.close();

                            while (true) {
                                System.out.println("\n╔══════════════════════════════╗");
                                System.out.println("║\u001B[33m       USER MENU              \u001B[0m║");
                                System.out.println("╠══════════════════════════════╣");
                                System.out.println("║  1. View Products            ║");
                                System.out.println("║  2. Search Product           ║");
                                System.out.println("║  3. Add to Cart              ║");
                                System.out.println("║  4. Remove Cart Item         ║");
                                System.out.println("║  5. Clear Cart               ║");
                                System.out.println("║  6. View Cart                ║");
                                System.out.println("║  7. Place Order (Checkout)   ║");
                                System.out.println("║  8. View Order History       ║");
                                System.out.println("║  9. Logout                   ║");
                                System.out.println("╚══════════════════════════════╝");
                                System.out.print("Choice: ");
                                int userMenuOption = scan.nextInt();
                                scan.nextLine();

                                try {
                                    if (userMenuOption == 9) {
                                        System.out.println("Logged out.");
                                        break;
                                    } 
                                    else if (userMenuOption == 1) {
                                        String getProductsQuery = "SELECT id, name, category, price, stock FROM product ORDER BY id;";
                                        ResultSet productResultSet = stmt.executeQuery(getProductsQuery);
                                        System.out.printf("  %-5s %-35s %-15s %10s %8s%n", "ID", "Name", "Category",
                                                "Price", "Stock");
                                        while (productResultSet.next()) {
                                            System.out.printf("  %-5d %-35s %-15s %10.0f %8d%n",
                                                    productResultSet.getInt("id"),
                                                    capitalize(productResultSet.getString("name")),
                                                    capitalize(productResultSet.getString("category")),
                                                    productResultSet.getDouble("price"),
                                                    productResultSet.getInt("stock"));
                                        }
                                        productResultSet.close();
                                    } 
                                    else if (userMenuOption == 2) {
                                        System.out.print("Enter name or category keyword: ");
                                        String keyword = scan.nextLine();
                                        String getProductsQuery = "SELECT id, name, category, price, stock FROM product "
                                                +
                                                "WHERE name LIKE '%" + keyword + "%' OR category LIKE '%" + keyword
                                                + "%' ORDER BY id;";
                                        ResultSet productResultSet = stmt.executeQuery(getProductsQuery);
                                        System.out.printf("  %-5s %-35s %-15s %10s %8s%n", "ID", "Name", "Category",
                                                "Price", "Stock");
                                        while (productResultSet.next()) {
                                            System.out.printf("  %-5d %-35s %-15s %10.0f %8d%n",
                                                    productResultSet.getInt("id"),
                                                    capitalize(productResultSet.getString("name")),
                                                    capitalize(productResultSet.getString("category")),
                                                    productResultSet.getDouble("price"),
                                                    productResultSet.getInt("stock"));
                                        }
                                        productResultSet.close();
                                    } 
                                    else if (userMenuOption == 3) {
                                        System.out.print("Product ID : ");
                                        int productId = scan.nextInt();
                                        System.out.print("Quantity   : ");
                                        int quantity = scan.nextInt();
                                        scan.nextLine();

                                        if (quantity <= 0) {
                                            System.out.println("Quantity must be > 0.");
                                            continue;
                                        }

                                        String checkStockQuery = "SELECT stock, name, price FROM product WHERE id = "
                                                + productId + ";";
                                        Statement tempStmt = conn.createStatement();
                                        ResultSet stockResultSet = tempStmt.executeQuery(checkStockQuery);
                                        if (stockResultSet.next()) {
                                            int stock = stockResultSet.getInt("stock");
                                            String productName = stockResultSet.getString("name");
                                            stockResultSet.close();
                                            if (stock < quantity) {
                                                System.out.println("Insufficient stock. Available: " + stock);
                                            } else {
                                                String addCartQuery = "INSERT INTO cart_item (cart_id, product_id, quantity) VALUES ("
                                                        +
                                                        cartId + ", " + productId + ", " + quantity + ") " +
                                                        "ON DUPLICATE KEY UPDATE quantity = quantity + " + quantity
                                                        + ";";
                                                stmt.executeUpdate(addCartQuery);

                                                String updateStockQuery = "UPDATE product SET stock = stock - "
                                                        + quantity + " WHERE id = " + productId + ";";
                                                stmt.executeUpdate(updateStockQuery);
                                                 stmt.executeUpdate("UPDATE cart SET total_amount = (SELECT IFNULL(SUM(ci.quantity * p.price), 0) FROM cart_item ci JOIN product p ON ci.product_id = p.id WHERE ci.cart_id = " + cartId + ") WHERE id = " + cartId + ";");
                                                System.out.println("Added " + quantity + " x '"
                                                        + capitalize(productName) + "' to cart.");
                                                conn.commit();
                                            }
                                        } else {
                                            System.out.println("Product not found.");
                                            stockResultSet.close();
                                        }
                                        tempStmt.close();
                                    } 
                                    else if (userMenuOption == 4) {
                                        String viewCartQuery = "SELECT ci.id, p.id AS product_id, p.name, p.price, ci.quantity, (p.price * ci.quantity) AS subtotal "
                                                +
                                                "FROM cart_item ci JOIN product p ON ci.product_id = p.id WHERE ci.cart_id = "
                                                + cartId + ";";
                                        Statement tempStmt = conn.createStatement();
                                        ResultSet cartResultSet = tempStmt.executeQuery(viewCartQuery);
                                        System.out.printf("  %-6s %-35s %10s %8s %12s%n", "CartID", "Product", "Price",
                                                "Qty", "Subtotal");
                                        while (cartResultSet.next()) {
                                            System.out.printf("  %-6d %-35s %10.0f %8d %12.0f%n",
                                                    cartResultSet.getInt("id"),
                                                    capitalize(cartResultSet.getString("name")),
                                                    cartResultSet.getDouble("price"), cartResultSet.getInt("quantity"),
                                                    cartResultSet.getDouble("subtotal"));
                                        }
                                        cartResultSet.close();

                                        System.out.print("Cart Item ID to remove: ");
                                        int cartItemId = scan.nextInt();
                                        System.out.print("Quantity to remove (0 = all): ");
                                        int removeQuantity = scan.nextInt();
                                        scan.nextLine();

                                        if (removeQuantity < 0) {
                                            System.out.println("Quantity to remove cannot be negative.");
                                            continue;
                                        }

                                        String getCartItemQuery = "SELECT product_id, quantity FROM cart_item WHERE id = "
                                                + cartItemId + " AND cart_id = " + cartId + ";";
                                        ResultSet cartItemResultSet = tempStmt.executeQuery(getCartItemQuery);
                                        if (cartItemResultSet.next()) {
                                            int productId = cartItemResultSet.getInt("product_id");
                                            int cartItemQuantity = cartItemResultSet.getInt("quantity");
                                            cartItemResultSet.close();

                                            int actualRemoveQuantity = (removeQuantity <= 0
                                                    || removeQuantity >= cartItemQuantity) ? cartItemQuantity
                                                            : removeQuantity;

                                            if (actualRemoveQuantity >= cartItemQuantity) {
                                                stmt.executeUpdate("DELETE FROM cart_item WHERE id = " + cartItemId
                                                        + " AND cart_id = " + cartId + ";");
                                            } 
                                            else {
                                                stmt.executeUpdate("UPDATE cart_item SET quantity = quantity - "
                                                        + actualRemoveQuantity + " WHERE id = " + cartItemId
                                                        + " AND cart_id = " + cartId + ";");
                                            }

                                            stmt.executeUpdate("UPDATE product SET stock = stock + "
                                                    + actualRemoveQuantity + " WHERE id = " + productId + ";");
                                             stmt.executeUpdate("UPDATE cart SET total_amount = (SELECT IFNULL(SUM(ci.quantity * p.price), 0) FROM cart_item ci JOIN product p ON ci.product_id = p.id WHERE ci.cart_id = " + cartId + ") WHERE id = " + cartId + ";");
                                            System.out.println("Removed " + actualRemoveQuantity + " unit(s).");
                                            conn.commit();
                                        } 
                                        else {
                                            System.out.println("Cart item not found.");
                                            cartItemResultSet.close();
                                        }
                                        tempStmt.close();
                                    } 
                                    else if (userMenuOption == 5) {
                                        System.out.print("Are you sure? (yes/no): ");
                                        String confirm = scan.nextLine();
                                        if (confirm.equalsIgnoreCase("yes")) {
                                            String getCartItemsQuery = "SELECT product_id, quantity FROM cart_item WHERE cart_id = "
                                                    + cartId + ";";
                                            Statement tempStmt = conn.createStatement();
                                            ResultSet cartItemResultSet = tempStmt.executeQuery(getCartItemsQuery);
                                            while (cartItemResultSet.next()) {
                                                int productId = cartItemResultSet.getInt("product_id");
                                                int quantity = cartItemResultSet.getInt("quantity");
                                                stmt.executeUpdate("UPDATE product SET stock = stock + " + quantity
                                                        + " WHERE id = " + productId + ";");
                                            }
                                            cartItemResultSet.close();
                                            stmt.executeUpdate("DELETE FROM cart_item WHERE cart_id = " + cartId + ";");
                                             stmt.executeUpdate("UPDATE cart SET total_amount = 0.00 WHERE id = " + cartId + ";");
                                            System.out.println("Cart cleared.");
                                            conn.commit();
                                            tempStmt.close();
                                        }
                                    } 
                                    else if (userMenuOption == 6) {
                                        String viewCartQuery = "SELECT ci.id, p.name, p.price, ci.quantity, (p.price * ci.quantity) AS subtotal "
                                                +
                                                "FROM cart_item ci JOIN product p ON ci.product_id = p.id WHERE ci.cart_id = "
                                                + cartId + ";";
                                        ResultSet cartResultSet = stmt.executeQuery(viewCartQuery);
                                        System.out.printf("  %-6s %-35s %10s %8s %12s%n", "CartID", "Product", "Price",
                                                "Qty", "Subtotal");
                                        double totalCartValue = 0;
                                        while (cartResultSet.next()) {
                                            double subtotal = cartResultSet.getDouble("subtotal");
                                            totalCartValue += subtotal;
                                            System.out.printf("  %-6d %-35s %10.0f %8d %12.0f%n",
                                                    cartResultSet.getInt("id"),
                                                    capitalize(cartResultSet.getString("name")),
                                                    cartResultSet.getDouble("price"), cartResultSet.getInt("quantity"),
                                                    subtotal);
                                        }
                                        double cartTotalFromDb = 0;
                                         Statement tempStmtForTotal = conn.createStatement();
                                         ResultSet cartTotalRs = tempStmtForTotal.executeQuery("SELECT total_amount FROM cart WHERE id = " + cartId + ";");
                                         if (cartTotalRs.next()) {
                                             cartTotalFromDb = cartTotalRs.getDouble("total_amount");
                                         }
                                         cartTotalRs.close();
                                         tempStmtForTotal.close();
                                         System.out.printf("  %-62s %12.0f%n", "TOTAL", cartTotalFromDb);
                                        cartResultSet.close();
                                    } 
                                    else if (userMenuOption == 7) {
                                        String viewCartQuery = "SELECT ci.product_id, p.name, p.price, ci.quantity, (p.price * ci.quantity) AS subtotal "
                                                +
                                                "FROM cart_item ci JOIN product p ON ci.product_id = p.id WHERE ci.cart_id = "
                                                + cartId + ";";
                                        Statement tempStmt = conn.createStatement();
                                        ResultSet cartResultSet = tempStmt.executeQuery(viewCartQuery);

                                        double totalOrderValue = 0;
                                        List<int[]> productQuantities = new ArrayList<>();
                                        List<double[]> productPrices = new ArrayList<>();

                                        while (cartResultSet.next()) {
                                            int productId = cartResultSet.getInt("product_id");
                                            int quantity = cartResultSet.getInt("quantity");
                                            double price = cartResultSet.getDouble("price");
                                            double subtotal = cartResultSet.getDouble("subtotal");
                                            totalOrderValue += subtotal;
                                            productQuantities.add(new int[] { productId, quantity });
                                            productPrices.add(new double[] { price, subtotal });
                                        }
                                        cartResultSet.close();

                                         ResultSet cartTotalRs = tempStmt.executeQuery("SELECT total_amount FROM cart WHERE id = " + cartId + ";");
                                         if (cartTotalRs.next()) {
                                             totalOrderValue = cartTotalRs.getDouble("total_amount");
                                         }
                                         cartTotalRs.close();

                                        if (productQuantities.isEmpty()) {
                                            System.out.println("Cart is empty.");
                                            tempStmt.close();
                                            continue;
                                        }

                                        String getWalletQuery = "SELECT wallet_balance FROM user WHERE id = " + userId
                                                + ";";
                                        ResultSet walletResultSet = tempStmt.executeQuery(getWalletQuery);
                                        walletResultSet.next();
                                        double userWalletBalance = walletResultSet.getDouble("wallet_balance");
                                        walletResultSet.close();

                                        System.out.printf("Order Total : %.0f%n", totalOrderValue);
                                        System.out.printf("Wallet Bal  : %.0f%n", userWalletBalance);

                                        if (userWalletBalance < totalOrderValue) {
                                            System.out.println("Insufficient wallet balance.");
                                        } 
                                        else {
                                            System.out.print("Confirm order? (yes/no): ");
                                            if (scan.nextLine().equalsIgnoreCase("yes")) {
                                                stmt.executeUpdate("UPDATE user SET wallet_balance = wallet_balance - "
                                                        + totalOrderValue + " WHERE id = " + userId + ";");

                                                stmt.executeUpdate(
                                                        "INSERT INTO bill (user_id, total_amount, bill_date) VALUES ("
                                                                + userId + ", " + totalOrderValue + ", NOW());",
                                                        Statement.RETURN_GENERATED_KEYS);
                                                ResultSet generatedKeys = stmt.getGeneratedKeys();
                                                generatedKeys.next();
                                                int newBillId = generatedKeys.getInt(1);
                                                generatedKeys.close();

                                                for (int i = 0; i < productQuantities.size(); i++) {
                                                    stmt.executeUpdate(
                                                            "INSERT INTO bill_item (bill_id, product_id, quantity, price) VALUES ("
                                                                    +
                                                                    newBillId + ", " + productQuantities.get(i)[0]
                                                                    + ", " + productQuantities.get(i)[1] + ", "
                                                                    + productPrices.get(i)[0] + ");");
                                                }

                                                stmt.executeUpdate(
                                                        "DELETE FROM cart_item WHERE cart_id = " + cartId + ";");
                                                 stmt.executeUpdate("UPDATE cart SET total_amount = 0.00 WHERE id = " + cartId + ";");
                                                conn.commit();
                                                System.out.println("Order placed! Bill ID: " + newBillId);
                                            }
                                        }
                                        tempStmt.close();
                                    } 
                                    else if (userMenuOption == 8) {
                                        String getBillsQuery = "SELECT id, total_amount, bill_date FROM bill WHERE user_id = "
                                                + userId + " ORDER BY id DESC;";
                                        ResultSet billResultSet = stmt.executeQuery(getBillsQuery);
                                        System.out.printf("  %-8s %-22s %12s%n", "Bill ID", "Date", "Amount");
                                        while (billResultSet.next()) {
                                            System.out.printf("  %-8d %-22s %12.0f%n",
                                                    billResultSet.getInt("id"),
                                                    billResultSet.getTimestamp("bill_date").toString(),
                                                    billResultSet.getDouble("total_amount"));
                                        }
                                        billResultSet.close();

                                        System.out.print("Enter Bill ID to see details (0 to skip): ");
                                        int selectedBillId = scan.nextInt();
                                        scan.nextLine();
                                        if (selectedBillId > 0) {
                                            String getBillItemsQuery = "SELECT p.name, bi.quantity, bi.price, (bi.quantity * bi.price) AS subtotal "
                                                    +
                                                    "FROM bill_item bi JOIN product p ON bi.product_id = p.id WHERE bi.bill_id = "
                                                    + selectedBillId + ";";
                                            Statement tempStmt = conn.createStatement();
                                            ResultSet billItemResultSet = tempStmt.executeQuery(getBillItemsQuery);
                                            System.out.printf("  %-35s %6s %10s %12s%n", "Item", "Qty", "Unit",
                                                    "Total");
                                            while (billItemResultSet.next()) {
                                                System.out.printf("  %-35s %6d %10.0f %12.0f%n",
                                                        capitalize(billItemResultSet.getString("name")),
                                                        billItemResultSet.getInt("quantity"),
                                                        billItemResultSet.getDouble("price"),
                                                        billItemResultSet.getDouble("subtotal"));
                                            }
                                            billItemResultSet.close();
                                            tempStmt.close();
                                        }
                                    }
                                    else {
                                        System.out.println("Invalid choice. Please select a valid option from the menu.");
                                    }
                                } 
                                catch (SQLException se) {
                                    se.printStackTrace();
                                    System.out.println("Rolling back previous operations.");
                                    conn.rollback();
                                }
                            }
                        } 
                        else {
                            System.out.println("Invalid user credentials.");
                            rs.close();
                        }
                    } 
                    else if (mainMenuOption == 3) {
                        System.out.print("Name: ");
                        String name = scan.nextLine();

                        String checkUserQuery = "SELECT id FROM user WHERE LOWER(name) = LOWER('" + name + "');";
                        ResultSet checkUserRs = stmt.executeQuery(checkUserQuery);
                        if (checkUserRs.next()) {
                            System.out.println("Registration failed. Username '" + name + "' already exists. Please login or choose another name.");
                            checkUserRs.close();
                            continue;
                        }
                        checkUserRs.close();

                        System.out.print("Password (leave blank to use username): ");
                        String password = scan.nextLine();
                        if (password.trim().isEmpty()) {
                            password = name;
                        }

                         System.out.print("Initial Wallet (Max: 9999999999.99): ");
                         double walletBalance = scan.nextDouble();
                         scan.nextLine();

                         if (walletBalance < 0 || walletBalance > 9999999999.99) {
                             System.out.println("Wallet balance must be between 0 and 9999999999.99.");
                             continue;
                         }

                        String registerUserQuery = "INSERT INTO user (name, password, wallet_balance, role) VALUES ('" +
                                name + "', '" + password + "', " + walletBalance + ", 'user');";
                        stmt.executeUpdate(registerUserQuery, Statement.RETURN_GENERATED_KEYS);
                        ResultSet generatedKeys = stmt.getGeneratedKeys();
                        if (generatedKeys.next()) {
                            int newUserId = generatedKeys.getInt(1);
                            System.out.println("Registered! Your User ID is: " + newUserId);
                            stmt.executeUpdate("INSERT INTO cart (user_id, total_amount) VALUES (" + newUserId + ", 0.00);");
                        }
                        generatedKeys.close();
                        conn.commit();
                    }
                    else {
                        System.out.println("Invalid option. Please enter a valid choice from the menu.");
                    }
                } 
                catch (SQLException se) {
                    se.printStackTrace();
                    System.out.println("Rolling back the previous operations.");
                    try {
                        if (conn != null)
                            conn.rollback();
                    } catch (SQLException se1) {
                        se1.printStackTrace();
                    }
                }
            }
        } 
        catch (SQLException se) {
            se.printStackTrace();
        } 
        catch (Exception e) {
            e.printStackTrace();
        } 
        finally {
            scan.close();
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }
}
