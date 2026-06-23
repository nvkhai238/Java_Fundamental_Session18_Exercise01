package presentation;

import business.ProductManager;
import model.Product;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final ProductManager manager = new ProductManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n********************PRODUCT MANAGEMENT****************");
            System.out.println("1. Danh sach san pham");
            System.out.println("2. Them moi san pham");
            System.out.println("3. Cap nhat san pham");
            System.out.println("4. Xoa san pham");
            System.out.println("5. Tim kiem san pham theo ten san pham");
            System.out.println("6. Sap xep san pham theo gia tang dan");
            System.out.println("7. Thong ke so luong san pham theo danh muc");
            System.out.println("8. Thoat");
            System.out.print("Chon chuc nang (1-8): ");

            int choice = inputInt();
            switch (choice) {
                case 1: handleListProducts(); break;
                case 2: handleAddProduct(); break;
                case 3: handleUpdateProduct(); break;
                case 4: handleDeleteProduct(); break;
                case 5: handleSearchProduct(); break;
                case 6: handleSortByPrice(); break;
                case 7: handleStatistics(); break;
                case 8:
                    System.out.println("Tam biet!");
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    private static void handleListProducts() {
        System.out.println("\n--- DANH SACH SAN PHAM ---");
        try {
            List<Product> list = manager.getAllProducts();
            if (list.isEmpty()) System.out.println("Khong co san pham nao.");
            else list.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    private static void handleAddProduct() {
        System.out.println("\n--- THEM MOI SAN PHAM ---");
        Product p = inputProductData(false);
        try {
            manager.addProduct(p);
            System.out.println("Them san pham thanh cong!");
        } catch (SQLException e) {
            System.err.println("Loi DB (Ten trung hoac loi transaction): " + e.getMessage());
        }
    }

    private static void handleUpdateProduct() {
        System.out.println("\n--- CAP NHAT SAN PHAM ---");
        System.out.print("Nhap ID san pham can cap nhat: ");
        int id = inputInt();

        Product p = inputProductData(true);
        p.setId(id); // gan id vao de tien update

        try {
            manager.updateProduct(p);
            System.out.println("Cap nhat san pham thanh cong!");
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    private static void handleDeleteProduct() {
        System.out.println("\n--- XOA SAN PHAM ---");
        System.out.print("Nhap ID san pham can xoa: ");
        int id = inputInt();
        try {
            manager.deleteProduct(id);
            System.out.println("Xoa san pham thanh cong!");
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    private static void handleSearchProduct() {
        System.out.println("\n--- TIM KIEM THEO TEN ---");
        String name = inputString("Nhap ten can tim: ");
        try {
            List<Product> list = manager.searchProductByName(name);
            if (list.isEmpty()) System.out.println("Khong tim thay ket qua.");
            else list.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    private static void handleSortByPrice() {
        System.out.println("\n--- SAP XEP GIA TANG DAN ---");
        try {
            List<Product> list = manager.getProductsSortedByPrice();
            if (list.isEmpty()) System.out.println("Khong co san pham nao.");
            else list.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    private static void handleStatistics() {
        System.out.println("\n--- THONG KE THEO DANH MUC ---");
        try {
            Map<String, Long> stats = manager.countProductByCatalog();
            if (stats.isEmpty()) System.out.println("Khong co du lieu thong ke.");
            else {
                stats.forEach((catalog, count) ->
                        System.out.printf("Danh muc: %-15s | So luong: %d\n", catalog, count));
            }
        } catch (SQLException e) {
            System.err.println("Loi DB: " + e.getMessage());
        }
    }

    // helper method validate form nhap san pham
    private static Product inputProductData(boolean isUpdate) {
        String name = inputString("Nhap ten san pham (Not null, unique): ");

        double price;
        while (true) {
            System.out.print("Nhap gia san pham (> 0): ");
            price = inputDouble();
            if (price > 0) break;
            System.out.println("Gia phai lon hon 0!");
        }

        String title = inputString("Nhap tieu de: ");

        Date createdDate;
        while (true) {
            System.out.print("Nhap ngay tao (YYYY-MM-DD): ");
            try {
                createdDate = Date.valueOf(scanner.nextLine().trim());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Dinh dang ngay khong dung. Vui long nhap lai!");
            }
        }

        String catalog = inputString("Nhap danh muc: ");

        int status;
        while (true) {
            System.out.print("Nhap trang thai (1: Hoat dong, 0: Ngung hoat dong): ");
            status = inputInt();
            if (status == 1 || status == 0) break;
            System.out.println("Trang thai chi duoc nhap 1 hoac 0!");
        }

        return new Product(0, name, price, title, createdDate, catalog, status);
    }

    // cac ham input an toan tu cac bai truoc
    private static int inputInt() {
        while (true) {
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Du lieu sai! Nhap so nguyen: "); }
        }
    }

    private static double inputDouble() {
        while (true) {
            try { return Double.parseDouble(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Du lieu sai! Nhap so thuc: "); }
        }
    }

    private static String inputString(String message) {
        while (true) {
            System.out.print(message);
            String val = scanner.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("Khong duoc de trong!");
        }
    }
}