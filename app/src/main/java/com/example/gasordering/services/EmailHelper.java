package com.example.gasordering.services;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.util.concurrent.TimeUnit;

public class EmailHelper {

    private static final String TAG = "EmailHelper";
    private static final String EMAILJS_API_URL = "https://api.emailjs.com/api/v1.0/email/send";

    // ============================================================
    // YOUR EMAILJS CREDENTIALS - UPDATE THESE
    // ============================================================
    private static final String SERVICE_ID = "service_c42uwpe";
    private static final String TEMPLATE_ID = "template_qsk9biy"; // REPLACE with your new template ID
    private static final String USER_ID = "2gumKKR3nQfmdo9U2";

    private static OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    public interface EmailCallback {
        void onSuccess();
        void onError(String error);
    }

    /**
     * Send email using EmailJS API
     */
    public static void sendEmail(Context context, String toEmail, String subject, String message, EmailCallback callback) {
        // Validate recipient email
        if (toEmail == null || toEmail.isEmpty()) {
            Log.e(TAG, "Recipient email is empty");
            if (callback != null) {
                callback.onError("Recipient email is empty");
            }
            return;
        }

        new SendEmailTask(toEmail, subject, message, callback).execute();
    }

    private static class SendEmailTask extends AsyncTask<Void, Void, Boolean> {
        private final String toEmail;
        private final String subject;
        private final String message;
        private final EmailCallback callback;
        private String errorMessage = "";
        private int responseCode = 0;

        public SendEmailTask(String toEmail, String subject, String message, EmailCallback callback) {
            this.toEmail = toEmail;
            this.subject = subject;
            this.message = message;
            this.callback = callback;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                Log.d(TAG, "Sending email to: " + toEmail);
                Log.d(TAG, "Subject: " + subject);

                // Create JSON payload for EmailJS
                JSONObject payload = new JSONObject();
                payload.put("service_id", SERVICE_ID);
                payload.put("template_id", TEMPLATE_ID);
                payload.put("user_id", USER_ID);

                // Template parameters
                JSONObject templateParams = new JSONObject();
                templateParams.put("to_email", toEmail);
                templateParams.put("subject", subject);
                templateParams.put("message", message);
                templateParams.put("from_name", "GasOrder System");

                // Add current date/time
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()
                );
                templateParams.put("sent_at", sdf.format(new java.util.Date()));

                payload.put("template_params", templateParams);

                Log.d(TAG, "EmailJS Payload: " + payload.toString());

                // Create request
                MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(payload.toString(), JSON);
                Request request = new Request.Builder()
                        .url(EMAILJS_API_URL)
                        .post(body)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Accept", "application/json")
                        .build();

                // Execute request
                try (Response response = client.newCall(request).execute()) {
                    responseCode = response.code();
                    String responseBody = response.body() != null ? response.body().string() : "";

                    Log.d(TAG, "EmailJS Response Code: " + responseCode);
                    Log.d(TAG, "EmailJS Response Body: " + responseBody);

                    if (responseCode == 200 || responseCode == 201) {
                        return true;
                    } else {
                        errorMessage = "EmailJS Error: " + responseCode + " - " + responseBody;

                        if (responseCode == 403) {
                            errorMessage = "Email service: Please enable API access in EmailJS dashboard -> Account -> Security";
                        } else if (responseCode == 400) {
                            errorMessage = "Email service: Invalid request. Check template parameters.";
                        } else if (responseCode == 401 || responseCode == 403) {
                            errorMessage = "Email service: Invalid credentials. Check Service/Template/User IDs.";
                        }
                        return false;
                    }
                }
            } catch (Exception e) {
                errorMessage = "Exception: " + e.getMessage();
                Log.e(TAG, "Email sending failed", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Log.d(TAG, "Email sent successfully to: " + toEmail);
                if (callback != null) {
                    callback.onSuccess();
                }
            } else {
                Log.e(TAG, "Email sending failed: " + errorMessage);
                if (callback != null) {
                    callback.onError(errorMessage);
                }
            }
        }
    }

    /**
     * Test method to verify EmailJS configuration
     */
    public static void testEmailConfig(Context context, EmailCallback callback) {
        String testEmail = "ibhafa9@gmail.com";
        String testSubject = "EmailJS Test - GasOrder System";
        String testMessage = "This is a test email to verify your EmailJS configuration.\n\n" +
                "If you receive this, your EmailJS setup is working correctly!\n\n" +
                "Timestamp: " + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                java.util.Locale.getDefault()).format(new java.util.Date()) + "\n\n" +
                "Best regards,\nGasOrder System Team";

        sendEmail(null, testEmail, testSubject, testMessage, callback);
    }
}


