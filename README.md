<div align="center">
  <img src="asset/loremIpsum.png?v=2" width="220" alt="Lorem Ipsum Cafe App Logo"/>
  <h1>LOREM IPSUM CAFE APP: CASHIER AND INVENTORY MANAGEMENT</h1>
  <h3><em>Simple GUI Application &amp; OOP Concepts</em></h3>

  <p>
    <img src="https://img.shields.io/badge/Java-Swing-BBA149?style=for-the-badge&logo=openjdk&logoColor=26302E" alt="Java Swing" />
    <img src="https://img.shields.io/badge/Architecture-OOP-26302E?style=for-the-badge&logo=java&logoColor=EBE4CF" alt="OOP" />
    <img src="https://img.shields.io/badge/Payment-Cash%20%26%20QRIS-EBE4CF?style=for-the-badge&logoColor=26302E" alt="Payment" />
    <img src="https://img.shields.io/badge/Tax-10%25%20PPN-D03D01?style=for-the-badge&logoColor=EBE4CF" alt="Tax" />
  </p>
</div>

<p>
  A simple cashier application built with <b>Java Swing</b> for managing products (CRUD), processing sales transactions, and viewing transaction history. This project was created for the <b>Simple GUI Application &amp; OOP Concepts</b> assignment.
</p>

</div>

---

## Team Members

| No | Name | Student ID |
| :---: | :--- | :---: |
| **1** | **Aisyatul Huriyah** | `254107060088` |
| **2** | **Lucia Torres Kusuma W.** | `254107060071` |
| **3** | **Ratih Ramadhani** | `254107060075` |
| **4** | **Tiara Pasha Ramadhani** | `254107060138` |

---

## Key Features

- **Product Management (CRUD)** — Add, view, update, and delete products (`ID`, `name`, `price`, `stock`).
- **Transactions** — Select a product, enter a quantity, add it to the cart, and calculate the total.
- **Payment Methods** — Supports **Cash** and **QRIS**.
- **Tax Types** — Supports **10% VAT (PPN)**.
- **Automatic Stock Reduction** — Automatically deducts inventory after a successful transaction, and rejects transactions if stock is insufficient.
- **Sales History & Receipt** — Tracks past sales and generates a printable **receipt**.
- **Input Validation** — Handles empty fields, invalid numbers, insufficient stock, and insufficient cash.

---

## Program Flow

### 01. App Launch
`Main` creates `MainFrame`, which contains the **Product Management**, **Transaction**, and **History** tabs.

### 02. Product Management
The user fills in the form and clicks **Add**, **Update**, or **Delete**. `ProductPanel` calls `ProductService`, and the table is refreshed. Clicking a table row fills the form automatically for updating.

### 03. Transaction
1. The user selects a product and quantity, then clicks **Add to Cart**. The system creates an `OrderItem` and adds it to the `Order`.
2. The user selects a **tax type** and a **payment method** from the combo boxes.
3. The user clicks **Pay**. `TransactionService.checkout()` then:
   - Checks that stock is sufficient for every item.
   - Calculates the total (`subtotal + tax`) through `Order.calculateTotal()`.
   - Calls `payment.pay(total)` to validate the payment.
   - Reduces stock through `Product.reduceStock()`.
   - Saves the `Order` to history and shows the receipt.

### 04. History
`HistoryPanel` displays all `Order` objects stored in `TransactionService`.

---

## OOP Concepts Applied

This project applies **two pillars** of OOP: **Abstract Class** and **Interface**.

### 01. Abstract Class: `Tax`

> `Tax` is the base framework for tax calculation. The `taxRate` attribute and the constructor are shared, while `calculateTax(double subtotal)` is declared **abstract**, so every tax type must provide its own implementation.

| Subclass | `calculateTax()` Behavior |
| :--- | :--- |
| **`PPN`** | `subtotal × 1o%` |
| **`NoTax`** | Always returns `0` |

Tax is deliberately separated from `Product` so the tax type can be chosen at transaction time and new types (for example `PPNBM`) can be added without changing other classes.

### 02. Interface: `IPaymentMethod`

> `IPaymentMethod` is the contract for all payment methods, with the methods `pay(double amount)` and `getMethodName()`. Each implementing class has its own rules:

| Class | `pay()` Behavior |
| :--- | :--- |
| **`CashPayment`** | Succeeds if `cashReceived >= amount`, then calculates the change |
| **`QRISPayment`** | Simulates an e-wallet payment and returns `true` |

Classes that are unrelated by inheritance can be used the same way because they all fulfill the same interface contract.
