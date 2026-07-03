# Supermarket Billing System

A Java Swing + PostgreSQL desktop app, built to match the team's Figma design and
`Supermarket Billing System – Project Proposal`. Covers all 5 screens from the mock:
Dashboard, Products (with **Add Image**), Billing (POS), History, and Receipt.

## 1. Prerequisites

- **JDK 17+** (`java -version`)
- **Maven** (`mvn -version`) — or import the folder straight into IntelliJ / Eclipse / NetBeans,
  which will read `pom.xml` for you.
- **PostgreSQL** running locally (or update the connection settings to point elsewhere).

## 2. Set up the database

```bash
createdb supermarket_db
psql -d supermarket_db -f sql/schema.sql
```

This creates `products`, `bills`, and `bill_items`, and seeds the 8 sample products
from the Figma mock (Banana, Sunflower Oil, Rice, Sugar, Milk, Salt, Eggs, Tea).

## 3. Configure the connection

Edit `src/main/java/com/supermarket/db/DBConnection.java`, or simply set environment
variables before running:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/supermarket_db"
export DB_USER="postgres"
export DB_PASSWORD="your_password"
```

## 4. Build & run

```bash
mvn clean package
java -jar target/SupermarketBillingSystem.jar
```

(Maven's shade plugin bundles the PostgreSQL driver into the jar, so you only need the
one command above. If you're running from an IDE instead, just add the PostgreSQL JDBC
dependency from `pom.xml` to your run configuration and run `com.supermarket.Main`.)

## 5. What's implemented

| Screen | Matches proposal section | Notes |
|---|---|---|
| Welcome / Enter | Login mock | Splash screen → Enter → main app |
| Dashboard | 4.1 | Total Products / Total Sales / Total Revenue cards, live product table, search |
| Products | 4.2 | Add / Edit / Delete / Clear / Search, **Add Image** (file picker, copies image into `product_images/`, shown as a thumbnail and again on the Billing screen) |
| Billing (POS) | 4.3 | Product grid (shows the image from Products), running cart, Delete/Clear/Print, Print finalizes the sale, saves it to the DB, and reduces stock |
| Sales History | 4.4 | All past sold items with timestamps, searchable by cashier name |
| Receipt | 4.5 | Renders any past bill as a formatted, printable receipt; defaults to the latest bill |

**Low Stock Alert (7. Innovation)**: each product has a `low_stock_threshold`
(defaults to 10) stored in the DB — `Product.isLowStock()` is ready to use; wire it up to
a color highlight in the Products/Dashboard tables or a popup wherever you'd like it to
show, e.g. in `ProductsPanel.refresh()`.

## 6. Project layout

```
src/main/java/com/supermarket/
  Main.java              entry point
  db/DBConnection.java   JDBC connection helper
  model/                 Product, BillItem, Bill, HistoryEntry
  dao/                   ProductDAO, SalesDAO (all SQL lives here)
  ui/                    LoginFrame, MainFrame (sidebar + CardLayout), and one panel per screen
  util/                  shared colors/fonts (UITheme) + a RoundedButton component
sql/schema.sql           run once to create + seed the database
product_images/          uploaded product pictures are copied here automatically
```

## 7. Next steps / ideas for your Week 2 documentation

- Add an ERD diagram from `sql/schema.sql` (3 tables: products, bills, bill_items).
- Add a visible low-stock badge using `Product.isLowStock()`.
- Add simple login/authentication if your course requires per-employee accounts.
- Export receipts to PDF instead of the system Print dialog.
