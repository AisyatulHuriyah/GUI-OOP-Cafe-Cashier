# Cashier Cafe App with Inventory Management

A simple cashier application built with **Java Swing** for managing products (CRUD), processing sales transactions, and viewing transaction history. This project was created for the **Simple GUI Application & OOP Concepts** assignment.

## Team Members

| No | Name                     | Student ID     | 
|----|--------------------------|----------------|
| 1  | [Aisyatul Huriyah]       | [254107060088] |
| 2  | [Lucia Torres Kusuma W.] | [254107060071] | 
| 3  | [Ratih Ramadhani]        | [254107060075] | 
| 4  | [Tiara Pasha Ramadhani]  | [254107060138] |

## Key Features

1. **Product management (CRUD):** add, view, update, and delete products (ID, name, price, stock).
2. **Transactions:** select a product, enter a quantity, add it to the cart, and calculate the total.
3. **Payment methods:** Cash and QRIS.
4. **Tax types:** 11% VAT (PPN).
5. **Automatic stock reduction** after a successful transaction. A transaction is rejected if stock is insufficient.
6. **Sales history** and a printable **receipt**.
7. **Input validation:** empty fields, invalid numbers, insufficient stock, and insufficient cash.


## Program Flow

1. **App launch:** `Main` creates `MainFrame`, which contains the Product Management, Transaction, and History tabs.
2. **Product management:** the user fills in the form and clicks Add, Update, or Delete. `ProductPanel` calls `ProductService`, and the table is refreshed. Clicking a table row fills the form automatically for updating.
3. **Transaction:**
   1. The user selects a product and quantity, then clicks **Add to Cart**. The system creates an `OrderItem` and adds it to the `Order`.
   2. The user selects a **tax type** and a **payment method** from the combo boxes.
   3. The user clicks **Pay**. `TransactionService.checkout()` then:
      - checks that stock is sufficient for every item,
      - calculates the total (subtotal + tax) through `Order.calculateTotal()`,
      - calls `payment.pay(total)` to validate the payment,
      - reduces stock through `Product.reduceStock()`,
      - saves the `Order` to history and shows the receipt.
4. **History:** `HistoryPanel` displays all `Order` objects stored in `TransactionService`.

## OOP Concepts Applied

This project applies **two pillars** of OOP: Abstract Class and Interface.

### 1. Abstract Class: `Tax`

`Tax` is the base framework for tax calculation. The `taxRate` attribute and the constructor are shared, while `calculateTax(double subtotal)` is declared **abstract**, so every tax type must provide its own implementation.

| Subclass | `calculateTax()` behavior |
|----------|---------------------------|
| `PPN` | `subtotal × 11%` |
| `NoTax` | always returns `0` |

Tax is deliberately separated from `Product` so the tax type can be chosen at transaction time and new types (for example `PPNBM`) can be added without changing other classes.

### 2. Interface: `IPaymentMethod`

`IPaymentMethod` is the contract for all payment methods, with the methods `pay(double amount)` and `getMethodName()`. Each implementing class has its own rules:

| Class | `pay()` behavior |
|-------|------------------|
| `CashPayment` | succeeds if `cashReceived >= amount`, then calculates the change |
| `QRISPayment` | simulates an e-wallet payment and returns `true` |

Classes that are unrelated by inheritance can be used the same way because they all fulfill the same interface contract.
