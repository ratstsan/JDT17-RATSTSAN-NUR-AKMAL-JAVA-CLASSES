package com.indivaragroup.store.cashier;

import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Properties;
import java.util.Random;
import java.util.Scanner;
import java.util.UUID;
import java.util.regex.Pattern;

public class CashierSystem {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        Properties properties = new Properties();
        properties.setProperty("store.name", "Koperasi Desa Merah Putih");
        properties.setProperty("cashier.name", "Andika");

        String receiptId = UUID.randomUUID().toString();

        Random random = new Random();
        int taxPercentage = random.nextInt(18) + 1;


        Pattern quantityPattern = Pattern.compile("^[0-9]+$");
        Pattern pricePattern = Pattern.compile("^[0-9]+(\\.[0-9]+)?$");


        DecimalFormat df = new DecimalFormat("0.00");

        int maxItem = 3;

        Item[] items = new Item[maxItem];

        for (int i = 1; i <= maxItem; i++) {

            System.out.println("\nItem ke-" + i);

            String itemName;

            while (true) {
                System.out.print("Enter item name: ");
                itemName = input.nextLine();

                try {
                    Objects.requireNonNull(itemName);

                    if (itemName.trim().isEmpty()) {
                        System.out.println("Item name cannot be empty!");
                        continue;
                    }

                    break;

                } catch (NullPointerException e) {
                    System.out.println("Item name is invalid!");
                }
            }

            int quantity;

            while (true) {
                System.out.print("Enter quantity: ");
                String qtyInput = input.nextLine();

                if (quantityPattern.matcher(qtyInput).matches()) {
                    quantity = Integer.parseInt(qtyInput);

                    if (quantity <= 0) {
                        System.out.println("Quantity must be greater than 0!");
                        continue;
                    }

                    break;
                }

                else {
                    System.out.println("Quantity must be numeric!");
                }
            }

            // PRICE VALIDATION
            double price;

            while (true) {
                System.out.print("Enter price: ");
                String priceInput = input.nextLine();

                if (pricePattern.matcher(priceInput).matches()) {
                    price = Double.parseDouble(priceInput);

                    if (price <= 0) {
                        System.out.println("Price must be greater than 0!");
                        continue;
                    }

                    break;
                }

                else {
                    System.out.println("Price must be numeric!");
                }
            }

            items[i - 1] = new Item(itemName, quantity, price);

            if (i == maxItem) {
                System.out.println("\nMaximum item limit reached!");
            }
        }

        Arrays.sort(items, Comparator.comparing(item -> item.itemName.toLowerCase()));

        // CALCULATION
        double subtotal = 0;

        StringBuilder itemDetail = new StringBuilder();


        for (Item item : items) {

            double totalPrice = item.quantity * item.price;
            subtotal += totalPrice;

            itemDetail.append(item.itemName)
                    .append(" x ")
                    .append(item.quantity)
                    .append(" = ")
                    .append(df.format(totalPrice))
                    .append("\n");
        }

        double tax = subtotal * taxPercentage / 100.0;
        double grandTotal = subtotal + tax;

        // RECEIPT
        StringBuilder receipt = new StringBuilder();

        receipt.append("==============================\n");
        receipt.append(properties.getProperty("store.name")).append("\n");
        receipt.append("Cashier : ")
                .append(properties.getProperty("cashier.name"))
                .append("\n");

        receipt.append("Receipt : ")
                .append(receiptId)
                .append("\n");

        receipt.append("Date    : ")
                .append(LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")))
                .append("\n");

        receipt.append("==============================\n");
        receipt.append(itemDetail);
        receipt.append("==============================\n");

        receipt.append("Subtotal : ")
                .append(df.format(subtotal))
                .append("\n");

        receipt.append("Tax ")
                .append(taxPercentage)
                .append("% : ")
                .append(df.format(tax))
                .append("\n");

        receipt.append("Total : ")
                .append(df.format(grandTotal))
                .append("\n");

        receipt.append("==============================\n");

        System.out.println("\n" + receipt);

        // BASE64 ENCODE RECEIPT
        String encodedReceipt = Base64.getEncoder()
                .encodeToString(receipt.toString()
                        .getBytes(StandardCharsets.UTF_8));

        System.out.println("ENCODED RECEIPT:");
        System.out.println(encodedReceipt);

        input.close();
    }

    // ITEM CLASS
    static class Item {

        String itemName;
        int quantity;
        double price;

        public Item(String itemName, int quantity, double price) {
            this.itemName = itemName;
            this.quantity = quantity;
            this.price = price;
        }
    }
}