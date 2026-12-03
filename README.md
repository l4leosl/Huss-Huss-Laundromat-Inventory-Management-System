<p align="center">
  <img src="assets/banner.svg" alt="Huss Huss Laundrymat - Inventory Management System" width="100%">
</p>

<p align="center">
  <b>A menu-driven Java console application that keeps track of a laundry shop's supplies.</b><br>
  CS 108 - Object-Oriented Programming &middot; Final Project
</p>

<p align="center">
  Java 11+ &middot; Standard library only &middot; 11 classes &middot; 12 features
</p>

---

## Quick tour

The animation below shows the real output of the program: viewing every product, adding a new one, searching, sorting and the summary report.

<p align="center">
  <img src="assets/demo.gif" alt="Animated tour of the program: view all products, add a product, search, sort and summary report" width="100%">
</p>

## What it does

Huss Huss Laundrymat uses detergents, fabric softeners, packaging and stain removers every day. This program lets the staff record those products, keep the stock up to date, and see at a glance what needs to be bought next.

- **Add, view, search, update and delete products** in four categories: Detergent, Fabric Softener, Packaging and Stain Remover.
- **Stock in and stock out**, with a refusal when a request is larger than the stock, so the quantity can never go below zero.
- **Low-stock alerts**, both as a list and as an instant warning after a stock-out that reaches the reorder level.
- **Sort** by name, unit price or quantity, ascending or descending.
- **Summary report** with total products, total units, total stock value, a breakdown per category and the low-stock list.
- **Transaction history** that records every add, update, delete, stock in and stock out with its time.
- **Input validation** everywhere: wrong input gets an error message and the question is asked again, so the program does not crash.
- **Sample data**: 10 preloaded products, two of them already low on stock, so every feature can be tried right away.

### Stock movements and alerts

<p align="center">
  <img src="assets/stock-alerts.gif" alt="Animated demo of stock in, stock out, a refused stock out, an out-of-stock warning and the low-stock list" width="100%">
</p>

### Input validation

<p align="center">
  <img src="assets/validation.gif" alt="Animated demo of wrong menu choices and wrong product details being rejected and asked again" width="100%">
</p>

## How it is built

The project applies the main ideas of object-oriented programming. The animation shows polymorphism at work: the same method call gives a different answer for each product category, and the inventory logic never checks which category it is dealing with.

<p align="center">
  <img src="assets/polymorphism.svg" alt="One call to estimateServiceCapacity gives a different answer for Detergent, FabricSoftener, Packaging and StainRemover" width="100%">
</p>

| Principle | How it is used | Where |
| --- | --- | --- |
| Abstraction | `Product` is an abstract class with private fields and 6 abstract methods | `Product.java` |
| Inheritance | Four subclasses extend `Product`, each with its own field and its own `super(...)` call | `Detergent`, `FabricSoftener`, `Packaging`, `StainRemover` |
| Polymorphism | One `List<Product>` holds everything, and the overridden methods give each category's answer, with no `instanceof` | `InventoryManager.java` |
| Encapsulation | All fields are private, and setters and constructors reject invalid values | every class |
| Separation of responsibilities | Data classes, inventory logic and user interface are in separate classes | `Product`, `InventoryManager`, `InventoryApp` |
| Methods and recursion | Small single-purpose methods, and recursive `sumUnits` and `sumValue` for the report totals | `InventoryManager.java` |

Custom checked exceptions (`InsufficientStockException`, `DuplicateProductException` and `ProductNotFoundException`) report the problems that can happen during normal use.

### Classes

| Class | Role |
| --- | --- |
| `Product` | Abstract base class: shared fields, validation, stock in and out |
| `Detergent` | Loads per unit; capacity counted in wash loads |
| `FabricSoftener` | Volume in ml; capacity counted in wash loads |
| `Packaging` | Pieces per pack; capacity counted in pieces |
| `StainRemover` | Stain type; capacity counted in treatments |
| `StockTransaction` | One unchangeable history record per inventory movement |
| `InventoryManager` | Holds the products and the history, and enforces every rule |
| `InventoryApp` | The menu, input checking and printing; contains `main` |
| `InsufficientStockException` | A stock-out is larger than the available stock |
| `DuplicateProductException` | A product ID already exists |
| `ProductNotFoundException` | A product ID does not exist |

## Run it

You need a JDK, version 11 or newer, and nothing else.

```
javac *.java
java InventoryApp
```

Type the number of a menu option and press Enter. Type `0` to exit. The program keeps its data in memory, so each run starts again with the 10 sample products.

### Menu

| Option | What it does |
| --- | --- |
| 1 | Add product |
| 2 | View all products |
| 3 | Search product (by ID or by part of the name) |
| 4 | Update product |
| 5 | Delete product (with a Y/N confirmation) |
| 6 | Stock in |
| 7 | Stock out |
| 8 | Low-stock alerts |
| 9 | Sort products |
| 10 | Summary report |
| 11 | Transaction history |
| 0 | Exit |

### Sample data

| ID | Name | Category | Price | Qty | Reorder |
| --- | --- | --- | --- | --- | --- |
| DET-001 | Powder Detergent 1kg | Detergent | 95.00 | 40 | 15 |
| DET-002 | Liquid Detergent 1L | Detergent | 140.00 | 30 | 10 |
| DET-003 | Heavy-Duty Detergent 5kg | Detergent | 420.00 | 12 | 5 |
| SOF-001 | Floral Fabric Softener 1L | Fabric Softener | 120.00 | 25 | 10 |
| SOF-002 | Baby Fabric Softener 500ml | Fabric Softener | 85.00 | 8 | 10 |
| PKG-001 | Plastic Laundry Bags x100 | Packaging | 180.00 | 12 | 5 |
| PKG-002 | Garment Hangers x12 | Packaging | 95.00 | 20 | 8 |
| PKG-003 | Laundry Tags Roll x500 | Packaging | 60.00 | 4 | 5 |
| STN-001 | Oxygen Bleach Powder 500g | Stain Remover | 110.00 | 18 | 6 |
| STN-002 | Grease Stain Remover 250ml | Stain Remover | 130.00 | 9 | 8 |

## Project structure

```
.
|-- README.md
|-- assets/                      banner, animations and GIFs used in this README
|-- Product.java                 abstract base class
|-- Detergent.java
|-- FabricSoftener.java
|-- Packaging.java
|-- StainRemover.java
|-- StockTransaction.java        history record
|-- InventoryManager.java        inventory logic
|-- InventoryApp.java            menu and user interface (main)
|-- InsufficientStockException.java
|-- DuplicateProductException.java
`-- ProductNotFoundException.java
```

## Limitations and ideas

- Data is kept in memory only, so changes are lost when the program closes. Saving to a file would fix this.
- It is a console program for one user. A graphical interface or a login could be added later.
- Prices are plain numbers with no currency symbol.

## Team

Built by a group of three for CS 108 - Object-Oriented Programming.

| Member |
| --- |
| Marco Dwight Keizer Kim A. Abasola |
| Luis Leosala IV |
| Zion Guela |
