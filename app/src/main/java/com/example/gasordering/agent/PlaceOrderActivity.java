package com.example.gasordering.agent;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.*;
import com.example.gasordering.payment.PawaPayAPI;
import com.example.gasordering.services.NotificationHelper;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class PlaceOrderActivity extends AppCompatActivity {

    private Spinner spinnerCompany, spinnerCylinderSize;
    private TextInputEditText etQuantity, etPaymentPhone;
    private MaterialButton btnPlaceOrder;
    private TextView tvOrderSummary, tvTotalAmount;
    private RadioGroup rgPaymentMethod;
    private CardView cardPayment;
    private ProgressDialog progressDialog;

    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private PawaPayAPI pawaPayAPI;
    private Agent agent;
    private List<Company> approvedCompanies;
    private List<CylinderSize> cylinderSizes;
    private double totalAmount = 0;

    // Store selected company and order details for use in callback
    private Company selectedCompany;
    private String currentOrderId;

    // Simple placeholder strings
    private static final String SELECT_COMPANY = "-- Select Company --";
    private static final String SELECT_SIZE = "-- Select Cylinder Size --";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_order);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);
        pawaPayAPI = new PawaPayAPI();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize views
        spinnerCompany = findViewById(R.id.spinnerCompany);
        spinnerCylinderSize = findViewById(R.id.spinnerCylinderSize);
        etQuantity = findViewById(R.id.etQuantity);
        etPaymentPhone = findViewById(R.id.etPaymentPhone);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        tvOrderSummary = findViewById(R.id.tvOrderSummary);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        cardPayment = findViewById(R.id.cardPayment);

        // Load agent data and set default phone
        loadAgentData();

        // Calculate total when quantity changes
        setupQuantityListener();

        btnPlaceOrder.setOnClickListener(v -> placeOrderWithPayment());
    }

    private void loadAgentData() {
        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agentProfile -> {
            agent = agentProfile;
            if (agent != null) {
                etPaymentPhone.setText(agent.getPhone());
                loadApprovedCompanies();
            } else {
                Toast.makeText(this, "Agent profile not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupQuantityListener() {
        etQuantity.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalAmount();
            }
        });
    }

    private void loadApprovedCompanies() {
        firebaseHelper.getApprovedCompaniesForAgent(agent.getId())
                .addOnSuccessListener(companies -> {
                    approvedCompanies = companies;
                    if (approvedCompanies.isEmpty()) {
                        btnPlaceOrder.setEnabled(false);
                        btnPlaceOrder.setText("No approved companies");
                        Toast.makeText(this,
                                "You need to be approved by a company first",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Simple approach: Use String list with placeholder
                    List<String> companyNames = new ArrayList<>();
                    companyNames.add(SELECT_COMPANY);  // Placeholder first
                    for (Company c : approvedCompanies) {
                        companyNames.add(c.getName());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this, android.R.layout.simple_spinner_item, companyNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerCompany.setAdapter(adapter);
                    spinnerCompany.setSelection(0);

                    spinnerCompany.setOnItemSelectedListener(
                            new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent,
                                                           View view, int position, long id) {
                                    if (position > 0) {
                                        selectedCompany = approvedCompanies.get(position - 1);
                                        loadCylinderSizes(selectedCompany.getId());
                                    } else {
                                        selectedCompany = null;
                                        // Clear cylinder size spinner
                                        List<String> emptyList = new ArrayList<>();
                                        emptyList.add(SELECT_SIZE);
                                        ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(
                                                PlaceOrderActivity.this,
                                                android.R.layout.simple_spinner_item, emptyList);
                                        emptyAdapter.setDropDownViewResource(
                                                android.R.layout.simple_spinner_dropdown_item);
                                        spinnerCylinderSize.setAdapter(emptyAdapter);
                                        spinnerCylinderSize.setSelection(0);
                                        cylinderSizes = null;
                                        hideOrderSummary();
                                    }
                                }

                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });
                });
    }

    private void loadCylinderSizes(String companyId) {
        firebaseHelper.getCylinderSizesByCompany(companyId)
                .addOnSuccessListener(sizes -> {
                    cylinderSizes = sizes;
                    if (cylinderSizes.isEmpty()) {
                        List<String> emptyList = new ArrayList<>();
                        emptyList.add("No sizes available");
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this, android.R.layout.simple_spinner_item, emptyList);
                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item);
                        spinnerCylinderSize.setAdapter(adapter);
                        spinnerCylinderSize.setSelection(0);
                        hideOrderSummary();
                        return;
                    }

                    // Simple approach: Use String list with placeholder
                    List<String> sizeNames = new ArrayList<>();
                    sizeNames.add(SELECT_SIZE);  // Placeholder first
                    for (CylinderSize cs : cylinderSizes) {
                        sizeNames.add(cs.getSizeKg() + "kg - TZS " +
                                String.format("%,.0f", cs.getPrice()));
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this, android.R.layout.simple_spinner_item, sizeNames);
                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item);
                    spinnerCylinderSize.setAdapter(adapter);
                    spinnerCylinderSize.setSelection(0);

                    spinnerCylinderSize.setOnItemSelectedListener(
                            new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent,
                                                           View view, int position, long id) {
                                    if (position > 0) {
                                        updateTotalAmount();
                                    } else {
                                        hideOrderSummary();
                                    }
                                }

                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });

                    updateTotalAmount();
                });
    }

    private void hideOrderSummary() {
        tvOrderSummary.setVisibility(View.GONE);
        tvTotalAmount.setVisibility(View.GONE);
        cardPayment.setVisibility(View.GONE);
    }

    private void updateTotalAmount() {
        // Check if company and cylinder size are selected
        if (selectedCompany == null) {
            hideOrderSummary();
            return;
        }

        int sizePosition = spinnerCylinderSize.getSelectedItemPosition();
        if (sizePosition <= 0 || cylinderSizes == null || cylinderSizes.isEmpty()) {
            hideOrderSummary();
            return;
        }

        String qtyStr = etQuantity.getText().toString().trim();
        if (TextUtils.isEmpty(qtyStr)) {
            hideOrderSummary();
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                hideOrderSummary();
                return;
            }

            CylinderSize selectedSize = cylinderSizes.get(sizePosition - 1);
            if (selectedSize == null) {
                hideOrderSummary();
                return;
            }

            totalAmount = selectedSize.getPrice() * qty;

            tvOrderSummary.setVisibility(View.VISIBLE);
            tvTotalAmount.setVisibility(View.VISIBLE);
            cardPayment.setVisibility(View.VISIBLE);

            tvOrderSummary.setText(String.format(
                    "Order: %d × %dkg cylinders @ TZS %,.0f each",
                    qty, selectedSize.getSizeKg(), selectedSize.getPrice()));
            tvTotalAmount.setText(String.format(
                    "Total Amount: TZS %,.0f", totalAmount));

        } catch (NumberFormatException e) {
            hideOrderSummary();
        }
    }

    private String getSelectedPaymentMethod() {
        int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
        if (selectedId == R.id.rbAirtelMoney) return "AIRTEL_MONEY";
        if (selectedId == R.id.rbMpesa) return "MPESA";
        if (selectedId == R.id.rbTigoPesa) return "TIGO_PESA";
        if (selectedId == R.id.rbHalopesa) return "HALOPESA";
        return "PAWAPAY";
    }

    private void placeOrderWithPayment() {
        // Validate inputs
        if (!validateInputs()) return;

        // Show progress dialog
        showProgressDialog("Creating order...");

        // Get selected company (position - 1 because placeholder is at 0)
        int companyPosition = spinnerCompany.getSelectedItemPosition();
        selectedCompany = approvedCompanies.get(companyPosition - 1);

        // Get selected cylinder size (position - 1 because placeholder is at 0)
        int sizePosition = spinnerCylinderSize.getSelectedItemPosition();
        CylinderSize selectedSize = cylinderSizes.get(sizePosition - 1);

        String paymentMethod = getSelectedPaymentMethod();
        String paymentPhone = etPaymentPhone.getText().toString().trim();
        int qty = Integer.parseInt(etQuantity.getText().toString().trim());

        // Step 1: Create the order
        Order order = new Order(agent.getId(), selectedCompany.getId());
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);

        Log.d("PlaceOrder", "Creating order with companyId: " + selectedCompany.getId());
        Log.d("PlaceOrder", "Order object: " + order.toString());

        firebaseHelper.insertOrder(order).addOnSuccessListener(orderId -> {
            Log.d("PlaceOrder", "Order created with ID: " + orderId);
            currentOrderId = orderId;

            // Step 2: Add order item - THIS IS THE CRITICAL PART
            Log.d("PlaceOrder", "Creating order item: sizeId=" + selectedSize.getId() + ", qty=" + qty);

            OrderItem item = new OrderItem(orderId, selectedSize.getId(), qty);
            firebaseHelper.insertOrderItem(item).addOnSuccessListener(itemId -> {
                Log.d("PlaceOrder", "Order item created with ID: " + itemId);

                // Step 3: Process payment
                updateProgressDialog("Initiating PawaPay payment...");
                processPawaPayPayment(orderId, paymentPhone, paymentMethod, selectedCompany.getId());

            }).addOnFailureListener(e -> {
                Log.e("PlaceOrder", "Failed to create order item: " + e.getMessage());
                dismissProgressDialog();

                // CRITICAL FIX: Delete the order if item creation fails
                firebaseHelper.databaseRef.child("orders").child(orderId).removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Log.d("PlaceOrder", "Deleted incomplete order: " + orderId);
                            showError("Failed to create order item: " + e.getMessage() + "\nPlease try again.");
                        })
                        .addOnFailureListener(deleteError -> {
                            showError("Failed to create order item: " + e.getMessage());
                        });
            });

        }).addOnFailureListener(e -> {
            Log.e("PlaceOrder", "Failed to create order: " + e.getMessage());
            dismissProgressDialog();
            showError("Failed to create order: " + e.getMessage());
        });
    }
    private void processPawaPayPayment(String orderId, String phoneNumber,
                                       String paymentMethod, String companyId) {
        String reference = "GAS-" + orderId.substring(0, Math.min(8, orderId.length()));

        pawaPayAPI.initiatePayment(phoneNumber, totalAmount, reference,
                response -> {
                    if (response.isSuccess()) {
                        // Payment initiated successfully
                        updateProgressDialog(
                                "Payment initiated!\nPlease check your phone to complete payment");

                        // Update order with payment info
                        firebaseHelper.updateOrderPayment(orderId, "PENDING", paymentMethod,
                                response.getTransactionId(), totalAmount);

                        // Create payment record
                        Payment payment = new Payment(orderId, agent.getId(), companyId,
                                totalAmount, paymentMethod, phoneNumber);
                        payment.setTransactionId(response.getTransactionId());
                        payment.setStatus("INITIATED");

                        firebaseHelper.insertPayment(payment).addOnSuccessListener(paymentId -> {
                            showToast(response.getMessage());
                            // Start polling for payment status
                            pollPawaPayStatus(orderId, response.getTransactionId(), 0);
                        });
                    } else {
                        dismissProgressDialog();
                        showError("Payment failed: " + response.getMessage());
                    }
                });
    }

    private void pollPawaPayStatus(String orderId, String transactionId, int attemptCount) {
        final int MAX_ATTEMPTS = 30; // 30 seconds max

        if (attemptCount >= MAX_ATTEMPTS) {
            dismissProgressDialog();
            showToast("Payment status check timed out. Please check order history.");
            finish();
            return;
        }

        new Handler().postDelayed(() -> {
            pawaPayAPI.checkPaymentStatus(transactionId, response -> {
                if (!response.isSuccess()) {
                    // Retry on error
                    pollPawaPayStatus(orderId, transactionId, attemptCount + 1);
                    return;
                }

                String status = response.getStatus();

                if ("COMPLETED".equals(status)) {
                    // Payment successful
                    dismissProgressDialog();
                    firebaseHelper.updateOrderPayment(orderId, "PAID",
                            getSelectedPaymentMethod(), transactionId, totalAmount);

                    showToast("Payment successful! Your order has been placed.");

                    // Send order confirmation email
                    firebaseHelper.getUserById(session.getUserId()).addOnSuccessListener(user -> {
                        if (user != null && selectedCompany != null) {
                            NotificationHelper.notifyOrderConfirmation(
                                    PlaceOrderActivity.this,
                                    user,
                                    orderId,
                                    selectedCompany.getName(),
                                    String.valueOf(totalAmount),
                                    "PAID"
                            );
                        } else if (user != null) {
                            NotificationHelper.notifyOrderConfirmation(
                                    PlaceOrderActivity.this,
                                    user,
                                    orderId,
                                    "Gas Company",
                                    String.valueOf(totalAmount),
                                    "PAID"
                            );
                        }
                    });

                    finish();

                } else if ("FAILED".equals(status)) {
                    // Payment failed
                    dismissProgressDialog();
                    firebaseHelper.updateOrderPayment(orderId, "FAILED",
                            getSelectedPaymentMethod(), transactionId, totalAmount);

                    showError("Payment failed. Please try again.");
                    finish();

                } else {
                    // Still pending, continue polling
                    updateProgressDialog("Waiting for payment confirmation... (" +
                            (attemptCount + 1) + "/" + MAX_ATTEMPTS + ")");
                    pollPawaPayStatus(orderId, transactionId, attemptCount + 1);
                }
            });
        }, 2000); // Check every 2 seconds
    }

    private boolean validateInputs() {
        // Check if company is selected (position > 0)
        int companyPosition = spinnerCompany.getSelectedItemPosition();
        if (companyPosition <= 0) {
            showError("Please select a company");
            return false;
        }

        if (approvedCompanies == null || approvedCompanies.isEmpty()) {
            showError("No companies available");
            return false;
        }

        // Check if cylinder size is selected (position > 0)
        int sizePosition = spinnerCylinderSize.getSelectedItemPosition();
        if (sizePosition <= 0) {
            showError("Please select a cylinder size");
            return false;
        }

        if (cylinderSizes == null || cylinderSizes.isEmpty()) {
            showError("No cylinder sizes available");
            return false;
        }

        String qtyStr = etQuantity.getText().toString().trim();
        if (TextUtils.isEmpty(qtyStr)) {
            etQuantity.setError("Enter quantity");
            return false;
        }

        int qty = Integer.parseInt(qtyStr);
        if (qty <= 0) {
            etQuantity.setError("Quantity must be greater than 0");
            return false;
        }

        String paymentPhone = etPaymentPhone.getText().toString().trim();
        if (TextUtils.isEmpty(paymentPhone)) {
            etPaymentPhone.setError("Enter payment phone number");
            return false;
        }

        if (totalAmount <= 0) {
            showError("Invalid total amount");
            return false;
        }

        return true;
    }


    // Helper methods
    private void showProgressDialog(String message) {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(this);
            progressDialog.setCancelable(false);
        }
        progressDialog.setMessage(message);
        if (!progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void updateProgressDialog(String message) {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.setMessage(message);
        }
    }

    private void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pawaPayAPI != null) {
            pawaPayAPI.shutdown();
        }
        dismissProgressDialog();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}



