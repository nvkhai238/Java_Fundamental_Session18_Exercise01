package model;

import java.sql.Date;

public class Product {
    private int id;
    private String name;
    private double price;
    private String title;
    private Date createdDate;
    private String catalog;
    private int status;

    public Product() {}

    public Product(int id, String name, double price, String title, Date createdDate, String catalog, int status) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.title = title;
        this.createdDate = createdDate;
        this.catalog = catalog;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    public String getCatalog() { return catalog; }
    public void setCatalog(String catalog) { this.catalog = catalog; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("ID: %-4d | Ten: %-20s | Gia: %,-10.2f | Danh muc: %-15s | Trang thai: %d",
                id, name, price, catalog, status);
    }
}