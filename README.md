# Inventory & Billing Management System

A beginner-friendly Java desktop project built with **Java Swing**, OOP, collections, and file handling. It requires no external libraries or database installation.

## Features
- Dashboard with product count, stock units, completed sales, and revenue
- Add, update, delete, view, and search products
- Billing cart with quantity and stock validation
- Automatic stock reduction after checkout
- Invoice generation as a text file
- Sales history and invoice viewing
- Local persistence using Java object serialization (`inventory-data.dat`)

## Requirements
- JDK 8 or later (JDK 17 recommended)
- Windows, macOS, or Linux

## Run on Windows
1. Extract the ZIP.
2. Open the extracted project folder in VS Code or File Explorer.
3. Double-click `run.bat`, or open a terminal in the project folder.
4. Run:
   ```bash
   javac -encoding UTF-8 -d out src/InventoryBillingApp.java
   java -cp out InventoryBillingApp
   ```

## Run on macOS / Linux
```bash
mkdir -p out
javac -encoding UTF-8 -d out src/InventoryBillingApp.java
java -cp out InventoryBillingApp
```

## How to test
1. Go to **Products** and add a product, for example:
   - ID: P101
   - Name: Notebook
   - Category: Stationery
   - Price: 55
   - Stock: 20
2. Add another product.
3. Open **Billing**, select a product, choose a quantity, and click **Add to Cart**.
4. Click **Complete Sale & Save Invoice**.
5. Check that stock decreases, the dashboard updates, and an invoice appears in the `invoices` folder.
6. Close and reopen the application to confirm that records remain saved.

## Project structure
```text
InventoryBillingManagementSystem/
├── src/
│   └── InventoryBillingApp.java
├── run.bat
├── README.md
└── .gitignore
```

## Concepts demonstrated
- Classes and objects
- Encapsulation through model classes
- ArrayList and iteration
- Exception handling and input validation
- Java Swing components and event handling
- File input/output and object serialization
- Basic business logic and transaction processing

## Notes
- Data is stored locally in `inventory-data.dat` in the folder from which the app is launched.
- Generated invoices are stored in the `invoices` folder.
- This is a local demonstration/portfolio application, not a production accounting system. It does not include login, tax rules, or multi-user synchronization.
