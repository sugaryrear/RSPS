package io.xeros.sql.tebex;

public class TebexPurchase {

    private final long id;
    private final String username;
    private final String packageName;
    private final int productId;
    private final int quantity;
    private final String transactionId;

    public TebexPurchase(long id, String username, String packageName, int productId, int quantity, String transactionId) {
        this.id = id;
        this.username = username;
        this.packageName = packageName;
        this.productId = productId;
        this.quantity = quantity;
        this.transactionId = transactionId;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPackageName() {
        return packageName;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getTransactionId() {
        return transactionId;
    }
}