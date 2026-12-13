package id.royan.latihantugasakhir;

public class Models {
    public static class LoginRequest {
        public String username;
        public String password;

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    public static class LoginResponse {
        public String token;
        public String username;
        public String message;
    }

    public static class User {
        public String username;
        public double balance;
    }

    public static class TransferRequest {
        public String sender;
        public String receiver;
        public double amount;
    }

    public static class TransferResponse {
        public boolean success;
        public String message;
        public double newBalance;
    }

    public static class Transaction {
        public String type;
        public double amount;
        public String date;
        public String description;

        public Transaction() {
        }

        public Transaction(String type, double amount, String date, String description) {
            this.type = type;
            this.amount = amount;
            this.date = date;
            this.description = description;
        }
    }
}
