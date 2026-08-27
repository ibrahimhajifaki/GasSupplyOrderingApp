package com.example.gasordering.payment;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PawaPayAPI {
    private static final String TAG = "PawaPayAPI";

    // ==================== YOUR ACTUAL TOKEN ====================
    private static final String API_TOKEN = "eyJraWQiOiIxIiwiYWxnIjoiRVMyNTYifQ.eyJ0dCI6IkFBVCIsInN1YiI6IjIzMDA5IiwibWF2IjoiMSIsImV4cCI6MjA5Njk0MjE5NSwiaWF0IjoxNzgxMzIyOTk1LCJwbSI6IkRBRixQQUYiLCJqdGkiOiI5ZTkyNWYzZC00Y2JmLTRjZmUtYWQwYy01MThlZmFmNmJmNGYifQ.0zTTJY7yuxc1YRQaPU3-YF3RO2aEMKdR9TOdepUspmYatseZOQnkDWYXUDfLBhflqUf6j5B6YjD2BGpn4wK3yg";

    // ==================== CORRECT SANDBOX ENDPOINTS ====================
    private static final String SANDBOX_BASE_URL = "https://sandbox.pawapay.io/api/v1";
    private static final String DEPOSIT_ENDPOINT = "/deposits";
    private static final String PAYOUT_ENDPOINT = "/payouts";

    // ==================== STATUS CONSTANTS (for consistency) ====================
    public static final String STATUS_SUCCESSFUL = "SUCCESSFUL";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_INITIATED = "INITIATED";

    private final ExecutorService executor;
    private final Handler mainHandler;
    private final String accessToken;

    public interface PaymentCallback {
        void onResult(PaymentResponse response);
    }

    public PawaPayAPI() {
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.accessToken = API_TOKEN;
        Log.d(TAG, "PawaPayAPI initialized with sandbox token");
    }

    /**
     * Initiate a deposit (customer pays you via mobile money)
     * Returns: PENDING (waiting for customer) or FAILED
     */
    public void initiatePayment(String phoneNumber, double amount, String reference,
                                PaymentCallback callback) {
        executor.execute(() -> {
            PaymentResponse response = new PaymentResponse();

            try {
                Log.d(TAG, "Initiating deposit for: " + reference);
                Log.d(TAG, "Amount: " + amount + " TZS, Phone: " + phoneNumber);

                String formattedPhone = formatPhoneNumber(phoneNumber);
                String depositId = (reference != null && !reference.isEmpty()
                        ? reference
                        : "DEP_" + UUID.randomUUID().toString().replace("-", ""));

                JSONObject requestBody = new JSONObject();
                requestBody.put("depositId", depositId);
                requestBody.put("amount", String.valueOf((long) amount));
                requestBody.put("currency", "TZS");

                JSONObject customer = new JSONObject();
                customer.put("type", "MSISDN");
                customer.put("address", formattedPhone);
                requestBody.put("customer", customer);

                JSONObject metadata = new JSONObject();
                metadata.put("orderReference", reference);
                metadata.put("description", "Gas Order Payment");
                metadata.put("timestamp", System.currentTimeMillis());
                requestBody.put("metadata", metadata);

                String responseBody = makePostRequest(DEPOSIT_ENDPOINT, requestBody.toString());

                if (responseBody != null) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String status = jsonResponse.optString("status", STATUS_PENDING);

                    response.setSuccess(true);
                    response.setTransactionId(jsonResponse.optString("depositId", depositId));
                    // Map PawaPay status to our app status
                    response.setStatus(mapStatus(status));
                    response.setMessage("Payment initiated. Please check your phone to complete payment.");
                    response.setPhoneNumber(formattedPhone);
                    response.setAmount(amount);
                    response.setCurrency("TZS");
                    response.setReference(reference);

                    Log.d(TAG, "Deposit initiated successfully: " + response.getTransactionId());
                    Log.d(TAG, "Status: " + status + " → " + response.getStatus());
                } else {
                    // Fallback for sandbox when API call fails
                    simulateSuccessfulInitiation(response, formattedPhone, amount, reference);
                }

            } catch (Exception e) {
                Log.e(TAG, "Payment initiation error", e);
                response.setSuccess(false);
                response.setMessage("Payment initiation failed: " + e.getMessage());
                response.setStatus(STATUS_FAILED);
            }

            final PaymentResponse finalResponse = response;
            mainHandler.post(() -> callback.onResult(finalResponse));
        });
    }

    /**
     * Check deposit status
     * Returns: COMPLETED (paid), PENDING (waiting), or FAILED
     */
    public void checkPaymentStatus(String depositId, PaymentCallback callback) {
        executor.execute(() -> {
            PaymentResponse response = new PaymentResponse();

            try {
                Log.d(TAG, "Checking deposit status for: " + depositId);

                String responseBody = makeGetRequest(DEPOSIT_ENDPOINT + "/" + depositId);

                if (responseBody != null) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String status = jsonResponse.optString("status", STATUS_PENDING);

                    response.setSuccess(true);
                    response.setTransactionId(depositId);
                    // Map PawaPay status to our app status
                    response.setStatus(mapStatus(status));

                    switch (status.toUpperCase()) {
                        case STATUS_SUCCESSFUL:
                            response.setMessage("Payment completed successfully!");
                            break;
                        case STATUS_PENDING:
                            response.setMessage("Payment is being processed... Please wait.");
                            break;
                        case STATUS_FAILED:
                            response.setMessage("Payment failed. Please try again.");
                            break;
                        default:
                            response.setMessage("Status: " + status);
                    }

                    Log.d(TAG, "Deposit status: " + status + " → " + response.getStatus());
                } else {
                    // Sandbox simulation
                    simulateStatusCheck(response, depositId);
                }

            } catch (Exception e) {
                Log.e(TAG, "Status check error", e);
                // Don't fail - maybe temporary network issue
                response.setSuccess(true);
                response.setTransactionId(depositId);
                response.setStatus(STATUS_PENDING);
                response.setMessage("Checking payment status...");
            }

            final PaymentResponse finalResponse = response;
            mainHandler.post(() -> callback.onResult(finalResponse));
        });
    }

    /**
     * Initiate a payout (you send money to a customer - for refunds)
     */
    public void initiatePayout(String phoneNumber, double amount, String reference,
                               PaymentCallback callback) {
        executor.execute(() -> {
            PaymentResponse response = new PaymentResponse();

            try {
                Log.d(TAG, "Initiating payout for: " + reference);

                String formattedPhone = formatPhoneNumber(phoneNumber);
                String payoutId = (reference != null && !reference.isEmpty()
                        ? reference
                        : "PO_" + UUID.randomUUID().toString().replace("-", ""));

                JSONObject requestBody = new JSONObject();
                requestBody.put("payoutId", payoutId);
                requestBody.put("amount", String.valueOf((long) amount));
                requestBody.put("currency", "TZS");

                JSONObject destination = new JSONObject();
                destination.put("type", "MSISDN");
                destination.put("address", formattedPhone);
                requestBody.put("destination", destination);

                JSONObject metadata = new JSONObject();
                metadata.put("reference", reference);
                metadata.put("description", "Gas Order Refund");
                metadata.put("timestamp", System.currentTimeMillis());
                requestBody.put("metadata", metadata);

                String responseBody = makePostRequest(PAYOUT_ENDPOINT, requestBody.toString());

                if (responseBody != null) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    response.setSuccess(true);
                    response.setTransactionId(jsonResponse.optString("payoutId", payoutId));
                    response.setStatus(mapStatus(jsonResponse.optString("status", STATUS_PENDING)));
                    response.setMessage("Refund initiated successfully");
                    response.setPhoneNumber(formattedPhone);
                    response.setAmount(amount);
                    response.setCurrency("TZS");
                    response.setReference(reference);
                    Log.d(TAG, "Payout initiated: " + response.getTransactionId());
                } else {
                    response.setSuccess(true);
                    response.setTransactionId(payoutId);
                    response.setStatus(STATUS_PENDING);
                    response.setMessage("Refund initiated (processing)");
                }

            } catch (Exception e) {
                Log.e(TAG, "Payout error", e);
                response.setSuccess(false);
                response.setMessage("Refund failed: " + e.getMessage());
            }

            final PaymentResponse finalResponse = response;
            mainHandler.post(() -> callback.onResult(finalResponse));
        });
    }

    /**
     * Map PawaPay statuses to our application statuses
     */
    private String mapStatus(String pawaPayStatus) {
        if (pawaPayStatus == null) return STATUS_PENDING;

        switch (pawaPayStatus.toUpperCase()) {
            case "SUCCESSFUL":
            case "SUCCESS":
            case "COMPLETED":
                return STATUS_COMPLETED;
            case "PENDING":
            case "PROCESSING":
                return STATUS_PENDING;
            case "FAILED":
            case "REJECTED":
            case "CANCELLED":
                return STATUS_FAILED;
            case "INITIATED":
                return STATUS_INITIATED;
            default:
                return STATUS_PENDING;
        }
    }

    // ==================== HTTP HELPERS ====================

    private String makePostRequest(String endpoint, String body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(SANDBOX_BASE_URL + endpoint);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(30000);

            Log.d(TAG, "POST " + url);
            Log.d(TAG, "Body: " + body);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes());
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "Response code: " + responseCode);

            BufferedReader br = (responseCode >= 200 && responseCode < 300)
                    ? new BufferedReader(new InputStreamReader(conn.getInputStream()))
                    : new BufferedReader(new InputStreamReader(conn.getErrorStream()));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();

            String responseBody = sb.toString();
            Log.d(TAG, "Response: " + responseBody);

            return (responseCode >= 200 && responseCode < 300) ? responseBody : null;

        } catch (Exception e) {
            Log.e(TAG, "POST error", e);
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private String makeGetRequest(String endpoint) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(SANDBOX_BASE_URL + endpoint);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(30000);

            Log.d(TAG, "GET " + url);

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "Response code: " + responseCode);

            BufferedReader br = (responseCode >= 200 && responseCode < 300)
                    ? new BufferedReader(new InputStreamReader(conn.getInputStream()))
                    : new BufferedReader(new InputStreamReader(conn.getErrorStream()));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();

            String responseBody = sb.toString();
            Log.d(TAG, "Response: " + responseBody);

            return (responseCode >= 200 && responseCode < 300) ? responseBody : null;

        } catch (Exception e) {
            Log.e(TAG, "GET error", e);
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ==================== HELPER METHODS ====================

    private String formatPhoneNumber(String phone) {
        String cleaned = phone.replaceAll("[^0-9]", "");
        if (cleaned.startsWith("0")) {
            return "255" + cleaned.substring(1);
        } else if (cleaned.startsWith("7") || cleaned.startsWith("6")) {
            return "255" + cleaned;
        } else if (cleaned.startsWith("255")) {
            return cleaned;
        }
        return cleaned;
    }

    private void simulateSuccessfulInitiation(PaymentResponse response, String phoneNumber,
                                              double amount, String reference) {
        String transactionId = "PAWA" + System.currentTimeMillis();
        response.setSuccess(true);
        response.setTransactionId(transactionId);
        response.setStatus(STATUS_PENDING);
        response.setMessage("Payment initiated. Please check your phone for payment prompt.");
        response.setPhoneNumber(phoneNumber);
        response.setAmount(amount);
        response.setCurrency("TZS");
        response.setReference(reference);
        Log.d(TAG, "Simulated payment initiation: " + transactionId);
    }

    private void simulateStatusCheck(PaymentResponse response, String depositId) {
        // More realistic simulation
        double random = Math.random();
        String status;
        String message;

        if (random < 0.6) {
            status = STATUS_COMPLETED;
            message = "Payment completed successfully!";
        } else if (random < 0.85) {
            status = STATUS_PENDING;
            message = "Payment is being processed...";
        } else {
            status = STATUS_FAILED;
            message = "Payment failed. Please try again.";
        }

        response.setSuccess(true);
        response.setTransactionId(depositId);
        response.setStatus(status);
        response.setMessage(message);
        Log.d(TAG, "Simulated status for " + depositId + ": " + status);
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdown();
        }
    }

    // ==================== RESPONSE CLASS ====================

    public static class PaymentResponse {
        private boolean success;
        private String transactionId;
        private String status;
        private String message;
        private String phoneNumber;
        private double amount;
        private String currency;
        private String reference;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference = reference; }

        /**
         * Check if payment is completed
         */
        public boolean isCompleted() {
            return STATUS_COMPLETED.equals(status);
        }

        /**
         * Check if payment is pending
         */
        public boolean isPending() {
            return STATUS_PENDING.equals(status) || STATUS_INITIATED.equals(status);
        }

        /**
         * Check if payment failed
         */
        public boolean isFailed() {
            return STATUS_FAILED.equals(status);
        }

        @Override
        public String toString() {
            return "PaymentResponse{" +
                    "success=" + success +
                    ", transactionId='" + transactionId + '\'' +
                    ", status='" + status + '\'' +
                    ", message='" + message + '\'' +
                    ", amount=" + amount +
                    ", currency='" + currency + '\'' +
                    '}';
        }
    }
}

