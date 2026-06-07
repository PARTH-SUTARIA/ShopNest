# 🛍️ ShopNest — Command-Line E-Commerce Platform

**ShopNest** is a full-featured, terminal-based E-Commerce platform written in Java. Powered by MySQL and JDBC, it models a complete online marketplace with dynamic personal user carts, checkouts, automatic order invoicing, real-time inventory management, and role-based access control (Admin & Customer).

---

##  Key Features

### 👤 User Portal
- **Catalog Browsing**: Real-time product search and catalog viewing.
- **Dedicated Cart**: Dynamic personal carts linked 1-to-1 with user accounts.
- **Dynamic Valuation**: The cart's `total_amount` is automatically recalculated and synced in the database upon modifying items.
- **Order Placement**: Deducts wallet balance, reduces catalog stock, creates a permanent invoice (`bill` & `bill_item`), and clears the cart inside a database transaction.

### 🔑 Admin Portal
- **Add Products**: Prompts for new product items (automatically checks for duplicates and prompts to add stock instead of creating a double entry).
- **Interactive Updates**: Selectively updates prices or stock using interactive `1` (Yes) or `0` (No) confirmations.
- **Stock Control**: Allows stock reduction, ensuring stock cannot fall below `0`.
- **System Audits**: Views all catalog items and lists all user-generated invoices.

### 🛡️ System & Transactional Integrity
- **Rollback Consistency**: Multi-step queries (e.g., checkout and registration) use MySQL transactions (`conn.setAutoCommit(false)`) and automatically roll back on failure.
- **Constraints Validation**: Implements range checks (e.g., wallet balances, prices, and stock must remain non-negative).

---

## 📂 Project Structure

- `bin/`: Contains compiled `.class` files.
- `lib/`: Contains dependency libraries (including `mysql-connector-j-9.6.0.jar`).
- `resources/`: Contains MySQL initialization scripts:
  1. `shopping_cart_create.sql` (Creates the schema & tables)
  2. `shopping_cart_insert.sql` (Populates dummy catalog items, users, and carts)
  3. `shopping_cart_alter.sql` (Establishes foreign keys and constraints)
  4. `shopping_cart_update.sql` (Performs demo data modifications)
- `src/`: Java source code file (`ShoppingCartApp.java`).

---

## ⚙️ Setup Instructions

### 1. Database Initialization
Open your MySQL terminal and run the scripts in the following order:

* **With Dummy Data (Recommended for testing):**
  ```sql
  source resources/shopping_cart_create.sql
  source resources/shopping_cart_insert.sql
  source resources/shopping_cart_alter.sql
  source resources/shopping_cart_update.sql
  ```

* **Clean Install (No dummy data):**
  ```sql
  source resources/shopping_cart_create.sql
  source resources/shopping_cart_alter.sql
  ```

### 2. Configure Credentials
Update the `USER` and `PASSWORD` credentials at the top of `src/ShoppingCartApp.java`:
```java
static final String USER = "your_mysql_username";
static final String PASSWORD = "your_mysql_password";
```

### 3. Default Accounts (Dummy Data)
If you initialized the database using the dummy data script (`shopping_cart_insert.sql`), you can use the following default credentials to log in:

| Username | Password | Role | Starting Wallet Balance |
| :--- | :--- | :--- | :--- |
| `admin` | `admin` | Admin | `0.00` |
| `alice` | `alice` | User | `5000.00` |
| `bob` | `bob` | User | `3500.00` |
| `carol` | `carol` | User | `800.00` |

---

## 💻 Instructions to Run

1. Make sure your **MySQL server** is running.
2. Setup the classpath environment variable, compile, and run the program from the root directory:

#### Linux / macOS (Bash/Zsh)
```bash
export CLASSPATH="bin:lib/mysql-connector-j-9.6.0.jar"
javac -d bin src/ShoppingCartApp.java
java ShoppingCartApp
```

#### Windows (PowerShell)
```powershell
$env:CLASSPATH="bin;lib/mysql-connector-j-9.6.0.jar"
javac -d bin src/ShoppingCartApp.java
java ShoppingCartApp
```
