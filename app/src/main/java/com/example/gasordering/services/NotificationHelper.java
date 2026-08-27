package com.example.gasordering.services;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.gasordering.models.Order;
import com.example.gasordering.models.User;

public class NotificationHelper {

    private static final String TAG = "NotificationHelper";

    // Flag to enable/disable email notifications for testing
    private static boolean EMAIL_ENABLED = true;

    /**
     * Send agent registration welcome email
     */
    public static void notifyAgentRegistration(Context context, User user, String shopName, String phone, String companyNames) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String subject = "🎉 Welcome to GasOrder System";

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(user.getFullName()).append(",\n\n");
        message.append("Thank you for registering with GasOrder System.\n");
        message.append("Your account has been created successfully.\n\n");
        message.append("📧 Email: ").append(user.getEmail()).append("\n");
        message.append("🏪 Shop: ").append(shopName).append("\n");
        message.append("📞 Phone: ").append(phone).append("\n\n");

        if (companyNames != null && !companyNames.isEmpty()) {
            message.append("📋 Applied to companies: ").append(companyNames).append("\n\n");
        } else {
            message.append("📋 You can apply to companies from your dashboard.\n\n");
        }

        message.append("You can now apply to companies and start ordering gas cylinders.\n");
        message.append("Please wait for company approvals before placing orders.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Agent registration - Sending email to: " + user.getEmail());
        sendEmailWithLogging(context, user.getEmail(), subject, message.toString());
    }

    /**
     * Send owner registration email with credentials
     */
    public static void notifyOwnerRegistration(Context context, String fullName, String email,
                                               String password, String companyName, String adminName) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String subject = "🏢 Welcome to GasOrder System - Your Owner Account";

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(fullName).append(",\n\n");
        message.append("You have been registered as a Company Owner in the GasOrder System by ");
        message.append(adminName).append(".\n\n");
        message.append("🔑 Your Login Credentials:\n");
        message.append("📧 Email: ").append(email).append("\n");
        message.append("🔒 Password: ").append(password).append("\n\n");
        message.append("🏢 Company: ").append(companyName).append("\n\n");
        message.append("⚠️ IMPORTANT: Please change your password after your first login for security purposes.\n\n");
        message.append("You can access your dashboard to manage agent applications and orders.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Owner registration - Sending email to: " + email);
        sendEmailWithLogging(context, email, subject, message.toString());
    }

    /**
     * Send application approval email
     */
    public static void notifyApplicationApproved(Context context, User user, String companyName, String shopName) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String subject = "✅ Application Approved - " + companyName;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(user.getFullName()).append(",\n\n");
        message.append("Good news! Your application to ").append(companyName).append(" has been APPROVED.\n\n");
        message.append("🏪 Shop: ").append(shopName).append("\n");
        message.append("🏢 Company: ").append(companyName).append("\n\n");
        message.append("You can now start placing gas cylinder orders with this company.\n");
        message.append("Visit your dashboard to place your first order.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Application approved - Sending email to: " + user.getEmail());
        sendEmailWithLogging(context, user.getEmail(), subject, message.toString());
    }

    /**
     * Send application rejection email
     */
    public static void notifyApplicationRejected(Context context, User user, String companyName, String shopName) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String subject = "❌ Application Update - " + companyName;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(user.getFullName()).append(",\n\n");
        message.append("We regret to inform you that your application to ").append(companyName);
        message.append(" has been REJECTED.\n\n");
        message.append("🏪 Shop: ").append(shopName).append("\n");
        message.append("🏢 Company: ").append(companyName).append("\n\n");
        message.append("You can apply to other companies from your dashboard.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Application rejected - Sending email to: " + user.getEmail());
        sendEmailWithLogging(context, user.getEmail(), subject, message.toString());
    }

    /**
     * Send order confirmation email (after payment)
     */
    public static void notifyOrderConfirmation(Context context, User user, String orderId,
                                               String companyName, String totalAmount, String status) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = orderId.substring(0, Math.min(8, orderId.length()));
        String subject = "📦 Order Confirmation - #" + shortOrderId;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(user.getFullName()).append(",\n\n");
        message.append("Your order has been placed successfully!\n\n");
        message.append("📋 Order Details:\n");
        message.append("🆔 Order ID: #").append(shortOrderId).append("\n");
        message.append("🏢 Company: ").append(companyName).append("\n");
        message.append("💰 Total Amount: TZS ").append(totalAmount).append("\n");
        message.append("📊 Status: ").append(status).append("\n\n");
        message.append("You will receive a notification when the company confirms your order.\n");
        message.append("You can track your order status from the dashboard.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Order confirmation - Sending email to: " + user.getEmail());
        sendEmailWithLogging(context, user.getEmail(), subject, message.toString());
    }

    /**
     * Send delivery scheduled notification to agent
     */
    public static void notifyDeliveryScheduled(Context context, User agent, Order order,
                                               String companyName, String scheduledDate,
                                               String scheduledTime) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = order.getId().substring(0, Math.min(8, order.getId().length()));
        String subject = "📦 Delivery Scheduled - Order #" + shortOrderId;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(agent.getFullName()).append(",\n\n");
        message.append("Great news! Your order has been confirmed by ").append(companyName).append("!\n\n");
        message.append("📋 Order Details:\n");
        message.append("• Order ID: #").append(shortOrderId).append("\n");
        message.append("• Total: TZS ").append(String.format("%,.0f", order.getTotalAmount())).append("\n\n");
        message.append("🚚 Delivery Schedule:\n");
        message.append("• Date: ").append(scheduledDate).append("\n");
        message.append("• Time: ").append(scheduledTime).append("\n");

        if (order.getDeliveryAddress() != null && !order.getDeliveryAddress().isEmpty()) {
            message.append("• Address: ").append(order.getDeliveryAddress()).append("\n\n");
        } else {
            message.append("• Address: Your shop location\n\n");
        }

        if (order.getDeliveryNotes() != null && !order.getDeliveryNotes().isEmpty()) {
            message.append("📝 Notes: ").append(order.getDeliveryNotes()).append("\n\n");
        }

        message.append("⚠️ ACTION REQUIRED: Please confirm if you will be available.\n");
        message.append("Please log in to your GasOrder account to ACCEPT or REJECT this delivery.\n");
        message.append("If you don't respond, the company will contact you.\n\n");
        message.append("Best regards,\n");
        message.append(companyName).append(" Team");

        Log.d(TAG, "Delivery scheduled - Sending email to: " + agent.getEmail());
        sendEmailWithLogging(context, agent.getEmail(), subject, message.toString());
    }

    /**
     * Send acceptance confirmation to owner
     */
    public static void notifyAgentAcceptedDelivery(Context context, User owner,
                                                   String agentName, String orderId, String shopName) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = orderId.substring(0, Math.min(8, orderId.length()));
        String subject = "✅ Agent Accepted Delivery - Order #" + shortOrderId;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(owner.getFullName()).append(",\n\n");
        message.append("Good news! Agent ").append(agentName);
        message.append(" has ACCEPTED the delivery for Order #");
        message.append(shortOrderId).append(".\n\n");
        message.append("📋 Order Details:\n");
        message.append("• Order ID: #").append(shortOrderId).append("\n");
        message.append("• Agent: ").append(agentName).append("\n");
        message.append("• Shop: ").append(shopName).append("\n");
        message.append("• Status: CONFIRMED\n\n");
        message.append("✅ Action Required: Please dispatch the order for delivery.\n");
        message.append("You can update the order status to DISPATCHED from your dashboard.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Agent accepted - Sending email to: " + owner.getEmail());
        sendEmailWithLogging(context, owner.getEmail(), subject, message.toString());
    }

    /**
     * Send rejection notification to owner
     */
    public static void notifyAgentRejectedDelivery(Context context, User owner,
                                                   String agentName, String orderId,
                                                   String shopName, String reason) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = orderId.substring(0, Math.min(8, orderId.length()));
        String subject = "❌ Agent Rejected Delivery - Order #" + shortOrderId;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(owner.getFullName()).append(",\n\n");
        message.append("Agent ").append(agentName);
        message.append(" has REJECTED the delivery for Order #");
        message.append(shortOrderId).append(".\n\n");
        message.append("📋 Order Details:\n");
        message.append("• Order ID: #").append(shortOrderId).append("\n");
        message.append("• Agent: ").append(agentName).append("\n");
        message.append("• Shop: ").append(shopName).append("\n");
        message.append("• Status: REJECTED\n");

        if (reason != null && !reason.isEmpty()) {
            message.append("📝 Reason: ").append(reason).append("\n\n");
        } else {
            message.append("📝 Reason: Agent unavailable\n\n");
        }

        message.append("ℹ️ The reserved stock has been restored to your inventory.\n");
        message.append("You can contact the agent to reschedule or cancel the order.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Agent rejected - Sending email to: " + owner.getEmail());
        sendEmailWithLogging(context, owner.getEmail(), subject, message.toString());
    }

    /**
     * Send order status update to agent
     */
    public static void notifyOrderStatusUpdate(Context context, User agent,
                                               String orderId, String status,
                                               String companyName) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = orderId.substring(0, Math.min(8, orderId.length()));
        String subject = "📦 Order Update - #" + shortOrderId;

        String statusEmoji = getStatusEmoji(status);

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(agent.getFullName()).append(",\n\n");
        message.append("Your order status has been updated.\n\n");
        message.append("📋 Order Details:\n");
        message.append("• Order ID: #").append(shortOrderId).append("\n");
        message.append("• Company: ").append(companyName).append("\n");
        message.append("• Status: ").append(statusEmoji).append(" ").append(status).append("\n\n");

        if ("DISPATCHED".equals(status)) {
            message.append("🚚 Your order has been dispatched and is on its way!\n");
            message.append("Please prepare to receive your delivery.\n\n");
        } else if ("DELIVERED".equals(status)) {
            message.append("✅ Your order has been delivered. Thank you for your purchase!\n");
            message.append("If you have any issues, please contact the company.\n\n");
        } else if ("CANCELLED".equals(status)) {
            message.append("❌ Your order has been cancelled.\n");
            message.append("Please contact the company if you have questions.\n\n");
        } else if ("REJECTED".equals(status)) {
            message.append("❌ Your delivery has been rejected.\n");
            message.append("The stock has been restored to the company's inventory.\n\n");
        }

        message.append("You can view your order details in the dashboard.\n\n");
        message.append("Best regards,\n");
        message.append(companyName).append(" Team");

        Log.d(TAG, "Order status update - Sending email to: " + agent.getEmail());
        sendEmailWithLogging(context, agent.getEmail(), subject, message.toString());
    }

    /**
     * Send new order notification to company owner
     */
    public static void notifyNewOrderToOwner(Context context, User owner,
                                             String orderId, String agentName,
                                             String shopName, String totalAmount) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String shortOrderId = orderId.substring(0, Math.min(8, orderId.length()));
        String subject = "📦 New Order Received - #" + shortOrderId;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(owner.getFullName()).append(",\n\n");
        message.append("A new order has been placed!\n\n");
        message.append("📋 Order Details:\n");
        message.append("• Order ID: #").append(shortOrderId).append("\n");
        message.append("• Agent: ").append(agentName).append("\n");
        message.append("• Shop: ").append(shopName).append("\n");
        message.append("• Total Amount: TZS ").append(totalAmount).append("\n");
        message.append("• Status: PENDING\n\n");
        message.append("✅ Action Required: Please confirm this order and schedule delivery.\n");
        message.append("Go to Manage Orders in your dashboard.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "New order - Sending email to: " + owner.getEmail());
        sendEmailWithLogging(context, owner.getEmail(), subject, message.toString());
    }

    /**
     * Send low stock alert to company owner
     */
    public static void notifyLowStockAlert(Context context, User owner,
                                           String companyName, String sizeKg,
                                           int available, int threshold) {
        if (!EMAIL_ENABLED) {
            Log.d(TAG, "Email notifications disabled");
            return;
        }

        String subject = "⚠️ Low Stock Alert - " + companyName;

        StringBuilder message = new StringBuilder();
        message.append("Dear ").append(owner.getFullName()).append(",\n\n");
        message.append("This is a low stock alert for your company.\n\n");
        message.append("📦 Stock Alert:\n");
        message.append("• Cylinder Size: ").append(sizeKg).append("kg\n");
        message.append("• Available Stock: ").append(available).append("\n");
        message.append("• Threshold: ").append(threshold).append("\n\n");
        message.append("⚠️ Please restock soon to avoid order delays.\n");
        message.append("You can add stock from the Inventory & Revenue section.\n\n");
        message.append("Best regards,\n");
        message.append("GasOrder System Team");

        Log.d(TAG, "Low stock alert - Sending email to: " + owner.getEmail());
        sendEmailWithLogging(context, owner.getEmail(), subject, message.toString());
    }

    /**
     * Get emoji for order status
     */
    private static String getStatusEmoji(String status) {
        switch (status) {
            case "PENDING": return "⏳";
            case "AWAITING_ACCEPTANCE": return "📋";
            case "CONFIRMED": return "✅";
            case "REJECTED": return "❌";
            case "DISPATCHED": return "🚚";
            case "DELIVERED": return "📦";
            case "CANCELLED": return "🚫";
            default: return "📊";
        }
    }

    /**
     * Send email with logging and user feedback
     */
    private static void sendEmailWithLogging(Context context, String toEmail, String subject, String message) {
        if (toEmail == null || toEmail.isEmpty()) {
            Log.e(TAG, "Cannot send email: Recipient email is empty");
            if (context != null) {
                Toast.makeText(context, "Cannot send email: Recipient email is empty", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        Log.d(TAG, "📧 Sending email to: " + toEmail);
        Log.d(TAG, "📝 Subject: " + subject);

        // Check internet connection
        if (!isNetworkAvailable(context)) {
            Log.e(TAG, "No internet connection");
            if (context != null) {
                Toast.makeText(context, "No internet connection. Email not sent.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        EmailHelper.sendEmail(context, toEmail, subject, message, new EmailHelper.EmailCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "✅ Email sent successfully to: " + toEmail);
                if (context != null) {
                    Toast.makeText(context, "✅ Email sent to " + toEmail, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "❌ Failed to send email to " + toEmail + ": " + error);
                if (context != null) {
                    Toast.makeText(context, "❌ Email failed: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Check network availability
     */
    private static boolean isNetworkAvailable(Context context) {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            android.net.NetworkInfo netInfo = cm.getActiveNetworkInfo();
            return netInfo != null && netInfo.isConnectedOrConnecting();
        } catch (Exception e) {
            Log.e(TAG, "Network check error: " + e.getMessage());
            return true; // Assume network is available if check fails
        }
    }

    /**
     * Enable/disable email notifications (for testing)
     */
    public static void setEmailEnabled(boolean enabled) {
        EMAIL_ENABLED = enabled;
        Log.d(TAG, "Email notifications " + (enabled ? "enabled" : "disabled"));
    }
}


