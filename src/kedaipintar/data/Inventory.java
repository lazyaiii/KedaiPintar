package kedaipintar.data;

import kedaipintar.exceptions.*;
import kedaipintar.model.*;

/**
 * Holds every product in a PLAIN ARRAY + a counter (Java collections are not allowed).
 *
 *   products:     [P001][P002][P003][null][null] ...
 *   productCount:  3   -> only the first 3 slots are used
 *
 * Explained in the video by: Salwana
 */
public class Inventory {
    public static final int MAX_PRODUCTS = 500;

    private Product[] products = new Product[MAX_PRODUCTS];
    private int productCount = 0;   // how many slots are actually used

    /** Adds a product in the next empty slot. IDs must be unique. */
    public void addProduct(Product p) throws InvalidInputException {
        if (productCount >= MAX_PRODUCTS) {
            throw new InvalidInputException("Inventory is full (max " + MAX_PRODUCTS + " products).");
        }
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(p.getId())) {
                throw new InvalidInputException("Product ID " + p.getId() + " already exists.");
            }
        }
        products[productCount] = p;   // put it in the next empty slot
        productCount++;               // one more product now
    }

    /** Finds a product by ID with a simple loop. */
    public Product findById(String id) throws ProductNotFoundException {
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(id.trim())) {
                return products[i];
            }
        }
        throw new ProductNotFoundException("No product with ID \"" + id + "\".");
    }

    /** Returns the array position of a product, or -1 if it is not there. */
    private int indexOf(String id) {
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(id.trim())) return i;
        }
        return -1;
    }

    /**
     * Removes a product. Every product after it moves one slot to the left so there is no gap:
     *   before: [A][B][C][D]  count 4   -> delete B
     *   after:  [A][C][D][ ]  count 3
     */
    public void deleteProduct(String id) throws ProductNotFoundException {
        int idx = indexOf(id);
        if (idx == -1) throw new ProductNotFoundException("No product with ID \"" + id + "\".");
        for (int i = idx; i < productCount - 1; i++) {
            products[i] = products[i + 1];        // shift left
        }
        products[productCount - 1] = null;        // clear the old last slot
        productCount--;
    }

    /**
     * Products whose name (or ID, or category) contains the keyword, ignoring upper/lower case.
     * Two loops: first COUNT the matches, then create an array of exactly that size and FILL it.
     */
    public Product[] search(String keyword) throws ProductNotFoundException {
        String k = keyword.trim().toLowerCase();
        int count = 0;
        for (int i = 0; i < productCount; i++) {
            if (matches(products[i], k)) count++;
        }
        if (count == 0) throw new ProductNotFoundException("No product matches \"" + keyword + "\".");
        Product[] result = new Product[count];
        int r = 0;
        for (int i = 0; i < productCount; i++) {
            if (matches(products[i], k)) result[r++] = products[i];
        }
        return result;
    }

    private boolean matches(Product p, String k) {
        return p.getName().toLowerCase().contains(k)
                || p.getId().toLowerCase().contains(k)
                || p.getCategory().toLowerCase().contains(k);
    }

    /**
     * Takes qty units out of stock for a sale, after checking every business rule.
     * Returns the product so the caller can build the Sale.
     */
    public Product reduceStock(String id, int qty)
            throws InvalidInputException, ProductNotFoundException,
                   ExpiredProductException, InsufficientStockException {
        if (qty <= 0) {
            throw new InvalidInputException("Quantity must be at least 1.");
        }
        Product p = findById(id);                                   // may throw ProductNotFoundException
        if (p instanceof PerishableProduct && ((PerishableProduct) p).isExpired()) {
            throw new ExpiredProductException(p.getName() + " expired on "
                    + ((PerishableProduct) p).getExpiryDate() + " and cannot be sold.");
        }
        if (qty > p.getQuantity()) {
            throw new InsufficientStockException("Only " + p.getQuantity() + " " + p.getName()
                    + " left - cannot sell " + qty + ".");
        }
        p.setQuantity(p.getQuantity() - qty);
        return p;
    }

    /** Every product where isAtRisk() is true. Polymorphism: each subclass decides for itself. */
    public Product[] getAtRiskProducts() {
        int count = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isAtRisk()) count++;
        }
        Product[] result = new Product[count];
        int r = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isAtRisk()) result[r++] = products[i];
        }
        return result;
    }

    /** A copy of the used part of the array (length = productCount), for tables in the GUI. */
    public Product[] getAll() {
        Product[] copy = new Product[productCount];
        for (int i = 0; i < productCount; i++) {
            copy[i] = products[i];
        }
        return copy;
    }

    /** Next free ID: finds the biggest number used so far (P007 -> 7) and adds 1 -> P008. */
    public String nextId() {
        int max = 0;
        for (int i = 0; i < productCount; i++) {
            String id = products[i].getId();
            try {
                int n = Integer.parseInt(id.substring(1));
                if (n > max) max = n;
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // an ID that is not like P001 - just ignore it
            }
        }
        return String.format("P%03d", max + 1);
    }

    public int getCount() { return productCount; }
}
