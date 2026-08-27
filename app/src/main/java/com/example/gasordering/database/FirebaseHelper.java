package com.example.gasordering.database;

import androidx.annotation.NonNull;
import android.util.Log;
import com.example.gasordering.models.*;
import com.google.firebase.database.*;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.google.firebase.database.ServerValue;

public class FirebaseHelper {
    private static FirebaseHelper instance;
    public final DatabaseReference databaseRef;
    private final DatabaseReference usersRef;
    private final DatabaseReference agentsRef;
    private final DatabaseReference companiesRef;
    private final DatabaseReference companyOwnersRef;
    private final DatabaseReference agentCompanyRef;
    private final DatabaseReference cylinderSizesRef;
    private final DatabaseReference ordersRef;
    private final DatabaseReference orderItemsRef;
    private final DatabaseReference paymentsRef;
    private final DatabaseReference inventoryRef;

    private boolean adminSeeded = false;
    private static final String TAG = "FirebaseHelper";

    private FirebaseHelper() {
        databaseRef = FirebaseDatabase.getInstance().getReference();
        usersRef = databaseRef.child("users");
        agentsRef = databaseRef.child("agents");
        companiesRef = databaseRef.child("companies");
        companyOwnersRef = databaseRef.child("company_owners");
        agentCompanyRef = databaseRef.child("agent_company");
        cylinderSizesRef = databaseRef.child("cylinder_sizes");
        ordersRef = databaseRef.child("orders");
        orderItemsRef = databaseRef.child("order_items");
        paymentsRef = databaseRef.child("payments");
        inventoryRef = databaseRef.child("inventory");

        seedAdminUser();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // ===================== SEED ADMIN USER =====================

    private void seedAdminUser() {
        if (adminSeeded) return;

        usersRef.orderByChild("email").equalTo("salim@gmail.com").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    String adminId = usersRef.push().getKey();
                    if (adminId != null) {
                        User admin = new User(adminId, "Salim Juma Khamis", "salim@gmail.com", "12345678", "ADMIN");
                        usersRef.child(adminId).setValue(admin)
                                .addOnSuccessListener(aVoid -> {
                                    adminSeeded = true;
                                    Log.d(TAG, "Admin user created successfully");
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to create admin: " + e.getMessage());
                                });
                    }
                } else {
                    adminSeeded = true;
                    Log.d(TAG, "Admin user already exists, skipping seed");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to check admin user: " + error.getMessage());
                adminSeeded = true;
            }
        });
    }

    // ===================== USER OPERATIONS =====================

    public Task<String> insertUser(User user) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();

        isEmailExists(user.getEmail()).addOnSuccessListener(exists -> {
            if (exists) {
                tcs.setException(new Exception("Email already registered"));
                return;
            }

            String userId = usersRef.push().getKey();
            if (userId != null) {
                user.setId(userId);
                usersRef.child(userId).setValue(user)
                        .addOnSuccessListener(aVoid -> tcs.setResult(userId))
                        .addOnFailureListener(tcs::setException);
            } else {
                tcs.setException(new Exception("Failed to generate user ID"));
            }
        }).addOnFailureListener(tcs::setException);

        return tcs.getTask();
    }

    public Task<User> getUserByEmailAndPassword(String email, String password) {
        TaskCompletionSource<User> tcs = new TaskCompletionSource<>();
        usersRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User foundUser = null;
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null && user.getPassword().equals(password)) {
                        user.setId(userSnapshot.getKey());
                        foundUser = user;
                        break;
                    }
                }
                tcs.setResult(foundUser);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Boolean> isEmailExists(String email) {
        TaskCompletionSource<Boolean> tcs = new TaskCompletionSource<>();
        usersRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean exists = false;
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null && email.equals(user.getEmail())) {
                        exists = true;
                        break;
                    }
                }
                tcs.setResult(exists);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<User> getUserById(String userId) {
        TaskCompletionSource<User> tcs = new TaskCompletionSource<>();
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    user.setId(snapshot.getKey());
                }
                tcs.setResult(user);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Void> updateUserPassword(String userId, String newPassword) {
        return usersRef.child(userId).child("password").setValue(newPassword);
    }

    public Task<List<User>> getUsersByRole(String role) {
        TaskCompletionSource<List<User>> tcs = new TaskCompletionSource<>();
        usersRef.orderByChild("role").equalTo(role).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<User> users = new ArrayList<>();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null) {
                        user.setId(userSnapshot.getKey());
                        users.add(user);
                    }
                }
                tcs.setResult(users);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getTotalUsers() {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                HashSet<String> uniqueEmails = new HashSet<>();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null && user.getEmail() != null) {
                        uniqueEmails.add(user.getEmail());
                    }
                }
                tcs.setResult(uniqueEmails.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    // ===================== AGENT OPERATIONS =====================

    public Task<String> insertAgent(Agent agent) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String agentId = agentsRef.push().getKey();
        if (agentId != null) {
            agent.setId(agentId);
            agentsRef.child(agentId).setValue(agent)
                    .addOnSuccessListener(aVoid -> tcs.setResult(agentId))
                    .addOnFailureListener(tcs::setException);
        } else {
            tcs.setException(new Exception("Failed to generate agent ID"));
        }
        return tcs.getTask();
    }

    public Task<Agent> getAgentByUserId(String userId) {
        TaskCompletionSource<Agent> tcs = new TaskCompletionSource<>();
        agentsRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Agent agent = null;
                for (DataSnapshot agentSnapshot : snapshot.getChildren()) {
                    agent = agentSnapshot.getValue(Agent.class);
                    if (agent != null) {
                        agent.setId(agentSnapshot.getKey());
                        final Agent finalAgent = agent;

                        getUserById(finalAgent.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                finalAgent.setUserName(user.getFullName());
                                finalAgent.setUserEmail(user.getEmail());
                            }
                            tcs.setResult(finalAgent);
                        }).addOnFailureListener(e -> {
                            tcs.setResult(finalAgent);
                        });
                        return;
                    }
                }
                tcs.setResult(null);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Agent> getAgentById(String agentId) {
        TaskCompletionSource<Agent> tcs = new TaskCompletionSource<>();
        agentsRef.child(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Agent agent = snapshot.getValue(Agent.class);
                if (agent != null) {
                    agent.setId(snapshot.getKey());
                    getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                        if (user != null) {
                            agent.setUserName(user.getFullName());
                            agent.setUserEmail(user.getEmail());
                        }
                        tcs.setResult(agent);
                    }).addOnFailureListener(e -> tcs.setResult(agent));
                } else {
                    tcs.setResult(null);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<Agent>> getAllAgents() {
        TaskCompletionSource<List<Agent>> tcs = new TaskCompletionSource<>();
        agentsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Agent> agents = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                for (DataSnapshot agentSnapshot : snapshot.getChildren()) {
                    Agent agent = agentSnapshot.getValue(Agent.class);
                    if (agent != null) {
                        agent.setId(agentSnapshot.getKey());
                        Task<?> task = getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                agent.setUserName(user.getFullName());
                                agent.setUserEmail(user.getEmail());
                            }
                        });
                        tasks.add(task);
                        agents.add(agent);
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(agents));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    /**
     * Delete user account completely
     */
    public Task<Void> deleteUser(String userId) {
        return usersRef.child(userId).removeValue();
    }


    /**
     * Update user's full name
     */
    public Task<Void> updateUserName(String userId, String newName) {
        if (userId == null || userId.isEmpty()) {
            TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
            tcs.setException(new Exception("User ID is null or empty"));
            return tcs.getTask();
        }
        Log.d(TAG, "Updating user name: " + userId + " -> " + newName);
        return usersRef.child(userId).child("fullName").setValue(newName);
    }

    // ===================== COMPANY OPERATIONS =====================

    public Task<String> insertCompany(Company company) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String companyId = companiesRef.push().getKey();
        if (companyId != null) {
            company.setId(companyId);
            companiesRef.child(companyId).setValue(company)
                    .addOnSuccessListener(aVoid -> tcs.setResult(companyId))
                    .addOnFailureListener(tcs::setException);
        } else {
            tcs.setException(new Exception("Failed to generate company ID"));
        }
        return tcs.getTask();
    }

    public Task<Void> updateCompany(Company company) {
        return companiesRef.child(company.getId()).setValue(company);
    }

    public Task<Void> deleteCompany(String companyId) {
        return companiesRef.child(companyId).removeValue();
    }

    public Task<List<Company>> getAllCompanies() {
        TaskCompletionSource<List<Company>> tcs = new TaskCompletionSource<>();
        companiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Company> companies = new ArrayList<>();
                for (DataSnapshot companySnapshot : snapshot.getChildren()) {
                    Company company = companySnapshot.getValue(Company.class);
                    if (company != null) {
                        company.setId(companySnapshot.getKey());
                        companies.add(company);
                    }
                }
                tcs.setResult(companies);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Company> getCompanyById(String companyId) {
        TaskCompletionSource<Company> tcs = new TaskCompletionSource<>();
        companiesRef.child(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Company company = snapshot.getValue(Company.class);
                if (company != null) {
                    company.setId(snapshot.getKey());
                }
                tcs.setResult(company);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getTotalCompanies() {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        companiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tcs.setResult((int) snapshot.getChildrenCount());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    // ===================== COMPANY OWNER OPERATIONS =====================

    public Task<String> insertCompanyOwner(CompanyOwner owner) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String ownerId = companyOwnersRef.push().getKey();
        if (ownerId != null) {
            owner.setId(ownerId);
            companyOwnersRef.child(ownerId).setValue(owner)
                    .addOnSuccessListener(aVoid -> tcs.setResult(ownerId))
                    .addOnFailureListener(tcs::setException);
        } else {
            tcs.setException(new Exception("Failed to generate owner ID"));
        }
        return tcs.getTask();
    }

    public Task<CompanyOwner> getOwnerByUserId(String userId) {
        TaskCompletionSource<CompanyOwner> tcs = new TaskCompletionSource<>();
        companyOwnersRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                CompanyOwner owner = null;
                for (DataSnapshot ownerSnapshot : snapshot.getChildren()) {
                    owner = ownerSnapshot.getValue(CompanyOwner.class);
                    if (owner != null) {
                        owner.setId(ownerSnapshot.getKey());
                        final CompanyOwner finalOwner = owner;

                        getUserById(finalOwner.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                finalOwner.setUserName(user.getFullName());
                                finalOwner.setUserEmail(user.getEmail());
                            }
                            getCompanyById(finalOwner.getCompanyId()).addOnSuccessListener(company -> {
                                if (company != null) {
                                    finalOwner.setCompanyName(company.getName());
                                }
                                tcs.setResult(finalOwner);
                            }).addOnFailureListener(e -> {
                                tcs.setResult(finalOwner);
                            });
                        }).addOnFailureListener(e -> {
                            getCompanyById(finalOwner.getCompanyId()).addOnSuccessListener(company -> {
                                if (company != null) {
                                    finalOwner.setCompanyName(company.getName());
                                }
                                tcs.setResult(finalOwner);
                            }).addOnFailureListener(e2 -> {
                                tcs.setResult(finalOwner);
                            });
                        });
                        return;
                    }
                }
                tcs.setResult(null);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<CompanyOwner>> getAllCompanyOwners() {
        TaskCompletionSource<List<CompanyOwner>> tcs = new TaskCompletionSource<>();
        companyOwnersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<CompanyOwner> owners = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                for (DataSnapshot ownerSnapshot : snapshot.getChildren()) {
                    CompanyOwner owner = ownerSnapshot.getValue(CompanyOwner.class);
                    if (owner != null) {
                        owner.setId(ownerSnapshot.getKey());
                        Task<?> task1 = getUserById(owner.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                owner.setUserName(user.getFullName());
                                owner.setUserEmail(user.getEmail());
                            }
                        });
                        Task<?> task2 = getCompanyById(owner.getCompanyId()).addOnSuccessListener(company -> {
                            if (company != null) {
                                owner.setCompanyName(company.getName());
                            }
                        });
                        tasks.add(task1);
                        tasks.add(task2);
                        owners.add(owner);
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(owners));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Void> deleteCompanyOwner(String ownerId) {
        return companyOwnersRef.child(ownerId).removeValue();
    }

    // ===================== AGENT-COMPANY OPERATIONS =====================

    public Task<String> applyAgentToCompany(String agentId, String companyId) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();

        agentCompanyRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean alreadyApplied = false;
                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null && ac.getCompanyId() != null && ac.getCompanyId().equals(companyId)) {
                        alreadyApplied = true;
                        break;
                    }
                }

                if (alreadyApplied) {
                    tcs.setException(new Exception("Already applied to this company"));
                    return;
                }

                String acId = agentCompanyRef.push().getKey();
                if (acId != null) {
                    AgentCompany agentCompany = new AgentCompany(agentId, companyId);
                    agentCompany.setId(acId);
                    agentCompany.setAppliedAt(getCurrentTimestamp());
                    agentCompany.setStatus("PENDING");

                    agentCompanyRef.child(acId).setValue(agentCompany)
                            .addOnSuccessListener(aVoid -> tcs.setResult(acId))
                            .addOnFailureListener(tcs::setException);
                } else {
                    tcs.setException(new Exception("Failed to generate application ID"));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });

        return tcs.getTask();
    }

    public Task<Void> updateAgentCompanyStatus(String id, String status) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        if (status.equals("APPROVED")) {
            updates.put("approvedAt", getCurrentTimestamp());
        }

        agentCompanyRef.child(id).updateChildren(updates)
                .addOnSuccessListener(aVoid -> tcs.setResult(null))
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

    public Task<Boolean> hasAgentApplied(String agentId, String companyId) {
        TaskCompletionSource<Boolean> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;
                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null && ac.getCompanyId() != null && ac.getCompanyId().equals(companyId)) {
                        found = true;
                        break;
                    }
                }
                tcs.setResult(found);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<AgentCompany>> getAgentApplicationsByCompany(String companyId) {
        TaskCompletionSource<List<AgentCompany>> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("companyId").equalTo(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<AgentCompany> applications = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null) {
                        ac.setId(acSnapshot.getKey());

                        Task<?> task = getAgentById(ac.getAgentId()).addOnSuccessListener(agent -> {
                            if (agent != null) {
                                ac.setAgentName(agent.getUserName());
                                ac.setShopName(agent.getShopName());
                                ac.setPhone(agent.getPhone());
                                ac.setLatitude(agent.getLatitude());
                                ac.setLongitude(agent.getLongitude());
                            }
                        });
                        tasks.add(task);

                        Task<?> task2 = getCompanyById(ac.getCompanyId()).addOnSuccessListener(company -> {
                            if (company != null) {
                                ac.setCompanyName(company.getName());
                            }
                        });
                        tasks.add(task2);

                        applications.add(ac);
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(applications));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<AgentCompany>> getAgentApplicationsByAgent(String agentId) {
        TaskCompletionSource<List<AgentCompany>> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<AgentCompany> applications = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null) {
                        ac.setId(acSnapshot.getKey());
                        Task<?> task = getCompanyById(ac.getCompanyId()).addOnSuccessListener(company -> {
                            if (company != null) {
                                ac.setCompanyName(company.getName());
                            }
                        });
                        tasks.add(task);
                        applications.add(ac);
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(applications));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<Company>> getApprovedCompaniesForAgent(String agentId) {
        TaskCompletionSource<List<Company>> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> companyIds = new ArrayList<>();
                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null && "APPROVED".equals(ac.getStatus())) {
                        companyIds.add(ac.getCompanyId());
                    }
                }

                if (companyIds.isEmpty()) {
                    tcs.setResult(new ArrayList<>());
                    return;
                }

                getAllCompanies().addOnSuccessListener(companies -> {
                    List<Company> approvedCompanies = new ArrayList<>();
                    for (Company company : companies) {
                        if (companyIds.contains(company.getId())) {
                            approvedCompanies.add(company);
                        }
                    }
                    tcs.setResult(approvedCompanies);
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    // ===================== CYLINDER SIZES OPERATIONS =====================

    public Task<String> insertCylinderSize(CylinderSize size) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String sizeId = cylinderSizesRef.push().getKey();
        if (sizeId != null) {
            size.setId(sizeId);
            cylinderSizesRef.child(sizeId).setValue(size)
                    .addOnSuccessListener(aVoid -> tcs.setResult(sizeId))
                    .addOnFailureListener(tcs::setException);
        } else {
            tcs.setException(new Exception("Failed to generate cylinder size ID"));
        }
        return tcs.getTask();
    }

    public Task<Void> updateCylinderSize(CylinderSize size) {
        return cylinderSizesRef.child(size.getId()).setValue(size);
    }

    public Task<Void> deleteCylinderSize(String sizeId) {
        return cylinderSizesRef.child(sizeId).removeValue();
    }

    public Task<List<CylinderSize>> getCylinderSizesByCompany(String companyId) {
        TaskCompletionSource<List<CylinderSize>> tcs = new TaskCompletionSource<>();
        cylinderSizesRef.orderByChild("companyId").equalTo(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<CylinderSize> sizes = new ArrayList<>();
                for (DataSnapshot sizeSnapshot : snapshot.getChildren()) {
                    CylinderSize size = sizeSnapshot.getValue(CylinderSize.class);
                    if (size != null) {
                        size.setId(sizeSnapshot.getKey());
                        sizes.add(size);
                    }
                }
                tcs.setResult(sizes);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    // ===================== ORDERS OPERATIONS =====================

    public Task<String> insertOrder(Order order) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String orderId = ordersRef.push().getKey();
        if (orderId != null) {
            order.setId(orderId);
            order.setStatus("PENDING");
            order.setPaymentStatus("UNPAID");
            order.setCreatedAt(getCurrentTimestamp());

            // CRITICAL FIX: Ensure companyId is not null
            if (order.getCompanyId() == null || order.getCompanyId().isEmpty()) {
                Log.e(TAG, "Company ID is null or empty when inserting order!");
                tcs.setException(new Exception("Company ID is required"));
                return tcs.getTask();
            }

            Log.d(TAG, "Inserting order with companyId: " + order.getCompanyId());

            // Create a map to ensure all fields are properly saved
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("agentId", order.getAgentId());
            orderMap.put("companyId", order.getCompanyId());  // Explicitly set
            orderMap.put("status", order.getStatus());
            orderMap.put("paymentStatus", order.getPaymentStatus());
            orderMap.put("createdAt", order.getCreatedAt());
            orderMap.put("totalAmount", order.getTotalAmount());
            orderMap.put("paymentMethod", order.getPaymentMethod());
            orderMap.put("agentAccepted", order.getAgentAccepted());
            orderMap.put("revenueRecorded", order.isRevenueRecorded());
            orderMap.put("reschedulable", order.isReschedulable());
            orderMap.put("rejectionCount", order.getRejectionCount());

            // Set optional fields if they have values
            if (order.getPaymentStatus() != null) {
                orderMap.put("paymentStatus", order.getPaymentStatus());
            }
            if (order.getTransactionId() != null) {
                orderMap.put("transactionId", order.getTransactionId());
            }
            if (order.getPaymentDate() != null) {
                orderMap.put("paymentDate", order.getPaymentDate());
            }

            ordersRef.child(orderId).setValue(orderMap)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Order inserted successfully with ID: " + orderId);
                        tcs.setResult(orderId);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to insert order: " + e.getMessage());
                        tcs.setException(e);
                    });
        } else {
            tcs.setException(new Exception("Failed to generate order ID"));
        }
        return tcs.getTask();
    }

    public Task<Void> updateOrderStatus(String orderId, String status) {
        return ordersRef.child(orderId).child("status").setValue(status);
    }

    public Task<Void> updateOrderPayment(String orderId, String paymentStatus, String paymentMethod,
                                         String transactionId, double totalAmount) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Map<String, Object> updates = new HashMap<>();
        updates.put("paymentStatus", paymentStatus);
        updates.put("paymentMethod", paymentMethod);
        updates.put("transactionId", transactionId);
        updates.put("totalAmount", totalAmount);
        updates.put("paymentDate", getCurrentTimestamp());

        ordersRef.child(orderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> tcs.setResult(null))
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }


    public Task<List<Order>> getOrdersByAgent(String agentId) {
        TaskCompletionSource<List<Order>> tcs = new TaskCompletionSource<>();
        ordersRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Order> orders = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    Order order = orderSnapshot.getValue(Order.class);
                    if (order != null) {
                        order.setId(orderSnapshot.getKey());

                        // CRITICAL FIX: Ensure companyId is set
                        if (order.getCompanyId() == null || order.getCompanyId().isEmpty()) {
                            String cid = orderSnapshot.child("companyId").getValue(String.class);
                            if (cid != null && !cid.isEmpty()) {
                                order.setCompanyId(cid);
                            }
                        }

                        Task<?> task = getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
                            if (company != null) {
                                order.setCompanyName(company.getName());
                            }
                        });
                        tasks.add(task);
                        orders.add(order);
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(orders));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<List<Order>> getOrdersByCompany(String companyId) {
        TaskCompletionSource<List<Order>> tcs = new TaskCompletionSource<>();
        ordersRef.orderByChild("companyId").equalTo(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Order> orders = new ArrayList<>();
                List<Task<?>> tasks = new ArrayList<>();

                if (!snapshot.exists()) {
                    Log.d(TAG, "No orders found for company: " + companyId);
                    tcs.setResult(orders);
                    return;
                }

                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    try {
                        Order order = new Order();
                        order.setId(orderSnapshot.getKey());

                        // CRITICAL FIX: Force set companyId from snapshot
                        String cid = orderSnapshot.child("companyId").getValue(String.class);
                        if (cid != null && !cid.isEmpty()) {
                            order.setCompanyId(cid);
                        } else {
                            // Use the query parameter as fallback
                            order.setCompanyId(companyId);
                        }

                        // Log to verify
                        Log.d(TAG, "Order " + order.getId() + " companyId: " + order.getCompanyId());

                        order.setAgentId(orderSnapshot.child("agentId").getValue(String.class));
                        order.setStatus(orderSnapshot.child("status").getValue(String.class));
                        order.setCreatedAt(orderSnapshot.child("createdAt").getValue(String.class));

                        Double amount = orderSnapshot.child("totalAmount").getValue(Double.class);
                        if (amount != null) {
                            order.setTotalAmount(amount);
                        }

                        // ... rest of fields ...

                        // Get company name
                        Task<?> task1 = getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
                            if (company != null) {
                                order.setCompanyName(company.getName());
                            }
                        });
                        tasks.add(task1);

                        // Get agent details
                        Task<?> task2 = getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                            if (agent != null) {
                                order.setAgentName(agent.getUserName());
                                order.setShopName(agent.getShopName());
                            }
                        });
                        tasks.add(task2);

                        orders.add(order);

                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing order: " + e.getMessage());
                    }
                }

                Tasks.whenAll(tasks).addOnCompleteListener(task -> {
                    // Verify all orders have companyId
                    for (Order o : orders) {
                        if (o.getCompanyId() == null || o.getCompanyId().isEmpty()) {
                            Log.w(TAG, "Order " + o.getId() + " still has null companyId, setting to: " + companyId);
                            o.setCompanyId(companyId);
                        }
                    }
                    Log.d(TAG, "Loaded " + orders.size() + " orders for company: " + companyId);
                    tcs.setResult(orders);
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get orders: " + error.getMessage());
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getOrderCountByAgent(String agentId) {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        ordersRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tcs.setResult((int) snapshot.getChildrenCount());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getOrderCountByCompany(String companyId) {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        ordersRef.orderByChild("companyId").equalTo(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tcs.setResult((int) snapshot.getChildrenCount());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getPendingApplicationsCountForCompany(String companyId) {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("companyId").equalTo(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int count = 0;
                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null && "PENDING".equals(ac.getStatus())) {
                        count++;
                    }
                }
                tcs.setResult(count);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    public Task<Integer> getApprovedCompanyCountForAgent(String agentId) {
        TaskCompletionSource<Integer> tcs = new TaskCompletionSource<>();
        agentCompanyRef.orderByChild("agentId").equalTo(agentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int count = 0;
                for (DataSnapshot acSnapshot : snapshot.getChildren()) {
                    AgentCompany ac = acSnapshot.getValue(AgentCompany.class);
                    if (ac != null && "APPROVED".equals(ac.getStatus())) {
                        count++;
                    }
                }
                tcs.setResult(count);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }





    // ===================== ORDER ITEMS OPERATIONS =====================

    public Task<String> insertOrderItem(OrderItem item) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();

        if (item == null) {
            tcs.setException(new Exception("Order item is null"));
            return tcs.getTask();
        }

        if (item.getOrderId() == null || item.getOrderId().isEmpty()) {
            tcs.setException(new Exception("Order ID is null or empty"));
            return tcs.getTask();
        }

        if (item.getCylinderSizeId() == null || item.getCylinderSizeId().isEmpty()) {
            tcs.setException(new Exception("Cylinder Size ID is null or empty"));
            return tcs.getTask();
        }

        String itemId = orderItemsRef.push().getKey();
        if (itemId != null) {
            item.setId(itemId);
            Log.d(TAG, "Inserting order item: orderId=" + item.getOrderId() +
                    ", sizeId=" + item.getCylinderSizeId() +
                    ", qty=" + item.getQuantity());

            // Create a map to ensure all fields are saved
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("orderId", item.getOrderId());
            itemMap.put("cylinderSizeId", item.getCylinderSizeId());
            itemMap.put("quantity", item.getQuantity());

            orderItemsRef.child(itemId).setValue(itemMap)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Order item inserted successfully with ID: " + itemId);
                        tcs.setResult(itemId);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to insert order item: " + e.getMessage());
                        tcs.setException(e);
                    });
        } else {
            tcs.setException(new Exception("Failed to generate order item ID"));
        }
        return tcs.getTask();
    }

    public Task<List<OrderItem>> getOrderItemsByOrder(String orderId) {
        TaskCompletionSource<List<OrderItem>> tcs = new TaskCompletionSource<>();

        if (orderId == null || orderId.isEmpty()) {
            tcs.setResult(new ArrayList<>());
            return tcs.getTask();
        }

        orderItemsRef.orderByChild("orderId").equalTo(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<OrderItem> items = new ArrayList<>();

                if (!snapshot.exists()) {
                    Log.w(TAG, "No order items found for order: " + orderId);
                    tcs.setResult(items);
                    return;
                }

                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    try {
                        OrderItem item = new OrderItem();
                        item.setId(itemSnapshot.getKey());

                        String orderIdVal = itemSnapshot.child("orderId").getValue(String.class);
                        if (orderIdVal != null) {
                            item.setOrderId(orderIdVal);
                        }

                        String sizeId = itemSnapshot.child("cylinderSizeId").getValue(String.class);
                        if (sizeId != null) {
                            item.setCylinderSizeId(sizeId);
                        }

                        Integer quantity = itemSnapshot.child("quantity").getValue(Integer.class);
                        if (quantity != null) {
                            item.setQuantity(quantity);
                        }

                        // Try to get size details from cylinder_sizes
                        if (item.getCylinderSizeId() != null) {
                            cylinderSizesRef.child(item.getCylinderSizeId())
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot sizeSnapshot) {
                                            if (sizeSnapshot.exists()) {
                                                Integer sizeKg = sizeSnapshot.child("sizeKg").getValue(Integer.class);
                                                if (sizeKg != null) {
                                                    item.setSizeKg(sizeKg);
                                                }
                                                String desc = sizeSnapshot.child("description").getValue(String.class);
                                                if (desc != null) {
                                                    item.setDescription(desc);
                                                }
                                            }
                                            // Always add the item even if size details not found
                                            if (!items.contains(item)) {
                                                items.add(item);
                                            }
                                            // Check if all items are processed
                                            if (items.size() >= snapshot.getChildrenCount()) {
                                                tcs.setResult(items);
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {
                                            // Still add the item even if details fetch fails
                                            if (!items.contains(item)) {
                                                items.add(item);
                                            }
                                            if (items.size() >= snapshot.getChildrenCount()) {
                                                tcs.setResult(items);
                                            }
                                        }
                                    });
                        } else {
                            items.add(item);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing order item: " + e.getMessage());
                    }
                }

                // If no items were added to the list yet (all items are being processed async)
                if (items.isEmpty() && snapshot.getChildrenCount() == 0) {
                    tcs.setResult(items);
                }

                // Set a timeout to return whatever we have
                new android.os.Handler().postDelayed(() -> {
                    if (!tcs.getTask().isComplete()) {
                        Log.w(TAG, "Timeout getting order items, returning: " + items.size() + " items");
                        tcs.setResult(items);
                    }
                }, 5000);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get order items: " + error.getMessage());
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    // ===================== PAYMENT OPERATIONS =====================

    public Task<String> insertPayment(Payment payment) {
        TaskCompletionSource<String> tcs = new TaskCompletionSource<>();
        String paymentId = paymentsRef.push().getKey();
        if (paymentId != null) {
            payment.setId(paymentId);
            payment.setCreatedAt(getCurrentTimestamp());
            paymentsRef.child(paymentId).setValue(payment)
                    .addOnSuccessListener(aVoid -> tcs.setResult(paymentId))
                    .addOnFailureListener(tcs::setException);
        } else {
            tcs.setException(new Exception("Failed to generate payment ID"));
        }
        return tcs.getTask();
    }

    // ===================== INVENTORY OPERATIONS =====================

    /**
     * Get inventory for a company
     */
    public Task<Inventory> getInventoryByCompany(String companyId) {
        TaskCompletionSource<Inventory> tcs = new TaskCompletionSource<>();

        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "getInventoryByCompany: companyId=" + companyId);

        inventoryRef.child(companyId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Inventory inventory;
                if (snapshot.exists()) {
                    inventory = snapshot.getValue(Inventory.class);
                    if (inventory == null) {
                        inventory = new Inventory();
                        inventory.setCompanyId(companyId);
                    }
                    Log.d(TAG, "Inventory found for company: " + companyId);
                } else {
                    inventory = new Inventory();
                    inventory.setCompanyId(companyId);
                    Log.d(TAG, "No inventory found, creating new for company: " + companyId);
                }
                tcs.setResult(inventory);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getInventoryByCompany error: " + error.getMessage());
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    /**
     * Update inventory for a company
     */
    public Task<Void> updateInventory(Inventory inventory) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (inventory == null) {
            tcs.setException(new Exception("Inventory is null"));
            return tcs.getTask();
        }

        String companyId = inventory.getCompanyId();
        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "updateInventory: companyId=" + companyId + ", stock size=" +
                (inventory.getStock() != null ? inventory.getStock().size() : 0));

        inventoryRef.child(companyId).setValue(inventory)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Inventory updated successfully for: " + companyId);
                    tcs.setResult(null);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update inventory: " + e.getMessage());
                    tcs.setException(e);
                });

        return tcs.getTask();
    }

    /**
     * Add stock to inventory (Owner adds new stock)
     */
    public Task<Void> addStockToInventory(String companyId, String cylinderSizeId, int quantity) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        if (cylinderSizeId == null || cylinderSizeId.isEmpty()) {
            tcs.setException(new Exception("Cylinder Size ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "addStockToInventory: companyId=" + companyId +
                ", cylinderSizeId=" + cylinderSizeId +
                ", quantity=" + quantity);

        getInventoryByCompany(companyId).addOnSuccessListener(inventory -> {
            inventory.addStock(cylinderSizeId, quantity);
            inventory.setLastUpdated(getCurrentTimestamp());

            updateInventory(inventory).addOnSuccessListener(aVoid -> {
                Log.d(TAG, "✅ Stock added successfully for company: " + companyId);
                tcs.setResult(null);
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Failed to save inventory: " + e.getMessage());
                tcs.setException(e);
            });

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to get inventory: " + e.getMessage());
            tcs.setException(e);
        });

        return tcs.getTask();
    }

    /**
     * Add stock directly to inventory (Most reliable method)
     * This bypasses getInventoryByCompany and directly saves to the stock node
     */
    public Task<Void> addStockDirectly(String companyId, String cylinderSizeId, int quantity,
                                       int sizeKg, double price) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        if (cylinderSizeId == null || cylinderSizeId.isEmpty()) {
            tcs.setException(new Exception("Cylinder Size ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "addStockDirectly: companyId=" + companyId +
                ", sizeId=" + cylinderSizeId +
                ", qty=" + quantity +
                ", sizeKg=" + sizeKg +
                ", price=" + price);

        // Get existing stock item or create new
        inventoryRef.child(companyId).child("stock").child(cylinderSizeId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        StockItem stockItem;

                        if (snapshot.exists()) {
                            stockItem = snapshot.getValue(StockItem.class);
                            if (stockItem == null) {
                                stockItem = new StockItem(cylinderSizeId, sizeKg, quantity, price);
                            } else {
                                // CRITICAL FIX: Properly add to available stock
                                int currentAvailable = stockItem.getAvailable();
                                stockItem.setAvailable(currentAvailable + quantity);
                                if (stockItem.getSizeKg() == 0) {
                                    stockItem.setSizeKg(sizeKg);
                                }
                                if (stockItem.getPrice() == 0) {
                                    stockItem.setPrice(price);
                                }
                                // CRITICAL: Make sure reserved and sold are not null
                                if (stockItem.getReserved() == 0 && snapshot.child("reserved").exists() == false) {
                                    stockItem.setReserved(0);
                                }
                                if (stockItem.getSold() == 0 && snapshot.child("sold").exists() == false) {
                                    stockItem.setSold(0);
                                }
                            }
                        } else {
                            stockItem = new StockItem(cylinderSizeId, sizeKg, quantity, price);
                            stockItem.setReserved(0);
                            stockItem.setSold(0);
                        }

                        stockItem.setLastUpdated(getCurrentTimestamp());
                        stockItem.setCylinderSizeId(cylinderSizeId);

                        // Save directly to the stock node
                        inventoryRef.child(companyId).child("stock").child(cylinderSizeId)
                                .setValue(stockItem)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "✅ Stock added directly for: " + cylinderSizeId);

                                    // Update the inventory's lastUpdated timestamp
                                    inventoryRef.child(companyId).child("lastUpdated")
                                            .setValue(getCurrentTimestamp())
                                            .addOnSuccessListener(aVoid2 -> {
                                                tcs.setResult(null);
                                            })
                                            .addOnFailureListener(e -> {
                                                // Even if lastUpdated fails, stock is saved
                                                tcs.setResult(null);
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to add stock directly: " + e.getMessage());
                                    tcs.setException(e);
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to check existing stock: " + error.getMessage());
                        tcs.setException(error.toException());
                    }
                });

        return tcs.getTask();
    }

    /**
     * Reserve stock when order is confirmed by owner
     */
    public Task<Void> reserveStock(String companyId, String cylinderSizeId, int quantity) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        if (cylinderSizeId == null || cylinderSizeId.isEmpty()) {
            tcs.setException(new Exception("Cylinder Size ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "reserveStock: companyId=" + companyId +
                ", sizeId=" + cylinderSizeId +
                ", quantity=" + quantity);

        // DIRECT APPROACH: Get the stock item directly and update it
        inventoryRef.child(companyId).child("stock").child(cylinderSizeId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Log.e(TAG, "Stock item not found: " + cylinderSizeId);
                            tcs.setException(new Exception("Stock item not found for size: " + cylinderSizeId));
                            return;
                        }

                        StockItem item = snapshot.getValue(StockItem.class);
                        if (item == null) {
                            tcs.setException(new Exception("Failed to parse stock item"));
                            return;
                        }

                        int available = item.getAvailable();
                        if (available < quantity) {
                            tcs.setException(new Exception("Insufficient stock. Available: " + available + ", Required: " + quantity));
                            return;
                        }

                        // Update stock quantities
                        item.setAvailable(available - quantity);
                        item.setReserved(item.getReserved() + quantity);
                        item.setLastUpdated(getCurrentTimestamp());

                        // Save back to Firebase
                        inventoryRef.child(companyId).child("stock").child(cylinderSizeId)
                                .setValue(item)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "✅ Stock reserved successfully");
                                    tcs.setResult(null);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to save reserved stock: " + e.getMessage());
                                    tcs.setException(e);
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to get stock item: " + error.getMessage());
                        tcs.setException(error.toException());
                    }
                });

        return tcs.getTask();
    }

    /**
     * Confirm sale and update revenue when agent accepts delivery
     */
    public Task<Void> confirmSaleAndRevenue(String orderId, double amount) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (orderId == null || orderId.isEmpty()) {
            Log.e(TAG, "confirmSaleAndRevenue: Order ID is null or empty");
            tcs.setException(new Exception("Order ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "confirmSaleAndRevenue: orderId=" + orderId + ", amount=" + amount);

        // ALWAYS fetch order directly from database to get the most accurate data
        databaseRef.child("orders").child(orderId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot orderSnapshot) {
                        if (!orderSnapshot.exists()) {
                            Log.e(TAG, "Order not found in database: " + orderId);
                            tcs.setException(new Exception("Order not found"));
                            return;
                        }

                        // CRITICAL FIX: Always read companyId directly from the snapshot
                        String companyId = orderSnapshot.child("companyId").getValue(String.class);
                        String agentId = orderSnapshot.child("agentId").getValue(String.class);

                        Log.d(TAG, "Order data - companyId: " + companyId + ", agentId: " + agentId);

                        if (companyId == null || companyId.isEmpty()) {
                            Log.e(TAG, "Company ID is STILL null after direct database read");
                            tcs.setException(new Exception("Company ID is null or empty"));
                            return;
                        }

                        // Create a proper Order object with the correct companyId
                        Order order = new Order();
                        order.setId(orderId);
                        order.setCompanyId(companyId);
                        order.setAgentId(agentId);
                        order.setTotalAmount(amount);

                        // Now proceed with sale confirmation
                        proceedWithSaleConfirmation(order, amount, tcs);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to get order: " + error.getMessage());
                        tcs.setException(error.toException());
                    }
                });

        return tcs.getTask();
    }

    private void proceedWithSaleConfirmation(Order order, double amount, TaskCompletionSource<Void> tcs) {
        String orderId = order.getId();
        String companyId = order.getCompanyId();

        Log.d(TAG, "proceedWithSaleConfirmation: orderId=" + orderId +
                ", companyId=" + companyId + ", amount=" + amount);

        // Validate inputs
        if (companyId == null || companyId.isEmpty()) {
            Log.e(TAG, "Company ID is null or empty in proceedWithSaleConfirmation");
            tcs.setException(new Exception("Company ID is null or empty"));
            return;
        }

        // Get order items first
        getOrderItemsByOrder(orderId).addOnSuccessListener(items -> {
            if (items.isEmpty()) {
                Log.w(TAG, "No items in order: " + orderId);
                // Still proceed with marking as delivered and recording revenue
                // Even without items, we can record the revenue
                updateOrderStatusAndRevenue(orderId, amount, companyId, tcs);
                return;
            }

            // Process each item - use direct Firebase updates for reliability
            final int[] completed = {0};
            final int totalItems = items.size();
            final boolean[] hasError = {false};

            for (OrderItem item : items) {
                String sizeId = item.getCylinderSizeId();
                int quantity = item.getQuantity();

                if (sizeId == null || sizeId.isEmpty()) {
                    Log.w(TAG, "Missing size ID for order item");
                    completed[0]++;
                    if (completed[0] >= totalItems && !hasError[0]) {
                        updateOrderStatusAndRevenue(orderId, amount, companyId, tcs);
                    }
                    continue;
                }

                // Direct Firebase update for stock
                Map<String, Object> stockUpdates = new HashMap<>();
                stockUpdates.put("stock/" + sizeId + "/reserved", ServerValue.increment(-quantity));
                stockUpdates.put("stock/" + sizeId + "/sold", ServerValue.increment(quantity));
                stockUpdates.put("lastUpdated", getCurrentTimestamp());

                inventoryRef.child(companyId).updateChildren(stockUpdates)
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "✅ Stock updated for size: " + sizeId);
                            completed[0]++;
                            if (completed[0] >= totalItems && !hasError[0]) {
                                updateOrderStatusAndRevenue(orderId, amount, companyId, tcs);
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to update stock for " + sizeId + ": " + e.getMessage());
                            hasError[0] = true;
                            completed[0]++;
                            if (completed[0] >= totalItems) {
                                // Still proceed even with stock update errors
                                updateOrderStatusAndRevenue(orderId, amount, companyId, tcs);
                            }
                        });
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to get order items: " + e.getMessage());
            // Still proceed with revenue recording
            updateOrderStatusAndRevenue(orderId, amount, companyId, tcs);
        });
    }

    /**
     * Helper method to update order status and record revenue
     */
    private void updateOrderStatusAndRevenue(String orderId, double amount, String companyId,
                                             TaskCompletionSource<Void> tcs) {
        Log.d(TAG, "updateOrderStatusAndRevenue: orderId=" + orderId +
                ", companyId=" + companyId + ", amount=" + amount);

        // Update inventory revenue
        Map<String, Object> revenueUpdates = new HashMap<>();
        revenueUpdates.put("totalRevenue", ServerValue.increment(amount));
        revenueUpdates.put("todayRevenue", ServerValue.increment(amount));
        revenueUpdates.put("monthlyRevenue", ServerValue.increment(amount));
        revenueUpdates.put("lastUpdated", getCurrentTimestamp());

        inventoryRef.child(companyId).updateChildren(revenueUpdates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Revenue recorded for company: " + companyId);

                    // Mark order as delivered
                    Map<String, Object> orderUpdates = new HashMap<>();
                    orderUpdates.put("status", "DELIVERED");
                    orderUpdates.put("revenueRecorded", true);
                    orderUpdates.put("revenueAmount", amount);
                    orderUpdates.put("revenueRecordedAt", getCurrentTimestamp());

                    ordersRef.child(orderId).updateChildren(orderUpdates)
                            .addOnSuccessListener(aVoid2 -> {
                                Log.d(TAG, "✅ Order marked as DELIVERED: " + orderId);
                                tcs.setResult(null);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Failed to update order status: " + e.getMessage());
                                // Revenue was recorded, so consider it a partial success
                                tcs.setResult(null);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to record revenue: " + e.getMessage());

                    // Still mark order as delivered even if revenue recording fails
                    Map<String, Object> orderUpdates = new HashMap<>();
                    orderUpdates.put("status", "DELIVERED");
                    orderUpdates.put("revenueRecorded", false);
                    orderUpdates.put("revenueAmount", amount);
                    orderUpdates.put("revenueRecordedAt", getCurrentTimestamp());

                    ordersRef.child(orderId).updateChildren(orderUpdates)
                            .addOnSuccessListener(aVoid2 -> {
                                Log.d(TAG, "✅ Order marked as DELIVERED (revenue pending): " + orderId);
                                tcs.setResult(null);
                            })
                            .addOnFailureListener(e2 -> {
                                Log.e(TAG, "Failed to update order status: " + e2.getMessage());
                                tcs.setException(e2);
                            });
                });
    }

    /**
     * Release reserved stock when agent rejects delivery
     */
    public Task<Void> releaseReservedStock(String orderId) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (orderId == null) {
            tcs.setException(new Exception("Order ID is null"));
            return tcs.getTask();
        }

        Log.d(TAG, "releaseReservedStock: orderId=" + orderId);

        // Get order first to get companyId
        getOrderById(orderId).addOnSuccessListener(order -> {
            if (order == null) {
                tcs.setException(new Exception("Order not found"));
                return;
            }

            String companyId = order.getCompanyId();
            if (companyId == null || companyId.isEmpty()) {
                // Try to get companyId directly
                databaseRef.child("orders").child(orderId).child("companyId")
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                String cid = snapshot.getValue(String.class);
                                if (cid != null && !cid.isEmpty()) {
                                    order.setCompanyId(cid);
                                    doReleaseStock(order, tcs);
                                } else {
                                    tcs.setException(new Exception("Company ID not found"));
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                tcs.setException(error.toException());
                            }
                        });
                return;
            }

            doReleaseStock(order, tcs);

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to get order for release: " + e.getMessage());
            tcs.setException(e);
        });

        return tcs.getTask();
    }

    private void doReleaseStock(Order order, TaskCompletionSource<Void> tcs) {
        String orderId = order.getId();
        String companyId = order.getCompanyId();

        getOrderItemsByOrder(orderId).addOnSuccessListener(items -> {
            if (items.isEmpty()) {
                Log.w(TAG, "No items in order, nothing to release");
                tcs.setResult(null);
                return;
            }

            // Process each item
            final int[] completed = {0};
            final int total = items.size();
            final boolean[] hasError = {false};

            for (OrderItem item : items) {
                String sizeId = item.getCylinderSizeId();
                if (sizeId == null || sizeId.isEmpty()) {
                    completed[0]++;
                    continue;
                }

                // Direct update to release stock
                Map<String, Object> updates = new HashMap<>();
                updates.put("stock/" + sizeId + "/available", ServerValue.increment(item.getQuantity()));
                updates.put("stock/" + sizeId + "/reserved", ServerValue.increment(-item.getQuantity()));
                updates.put("lastUpdated", getCurrentTimestamp());

                inventoryRef.child(companyId).updateChildren(updates)
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "✅ Stock released for size: " + sizeId);
                            completed[0]++;
                            if (completed[0] >= total && !hasError[0]) {
                                tcs.setResult(null);
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to release stock for " + sizeId + ": " + e.getMessage());
                            hasError[0] = true;
                            completed[0]++;
                            if (completed[0] >= total) {
                                tcs.setResult(null);  // Still success even if some failed
                            }
                        });
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to get order items: " + e.getMessage());
            tcs.setException(e);
        });
    }

    /**
     * Update order revenue recorded flag
     */
    public Task<Void> updateOrderRevenueRecorded(String orderId, double amount) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Map<String, Object> updates = new HashMap<>();
        updates.put("revenueRecorded", true);
        updates.put("revenueAmount", amount);
        updates.put("revenueRecordedAt", getCurrentTimestamp());

        ordersRef.child(orderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Order revenue recorded: " + orderId);
                    tcs.setResult(null);
                })
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

    /**
     * Update order with delivery info and status
     */
    public Task<Void> confirmOrderWithDelivery(String orderId, String scheduledDate,
                                               String scheduledTime, String deliveryNotes) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "AWAITING_ACCEPTANCE");
        updates.put("scheduledDate", scheduledDate);
        updates.put("scheduledTime", scheduledTime);
        updates.put("deliveryNotes", deliveryNotes);
        updates.put("agentAccepted", null);

        ordersRef.child(orderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Order confirmed with delivery: " + orderId);
                    tcs.setResult(null);
                })
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

    /**
     * Update order with agent acceptance
     */
    public Task<Void> updateOrderAcceptance(String orderId, boolean accepted, String reason) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Map<String, Object> updates = new HashMap<>();
        updates.put("agentAccepted", accepted);
        updates.put("acceptedAt", getCurrentTimestamp());

        if (accepted) {
            updates.put("status", "CONFIRMED");
        } else {
            updates.put("status", "REJECTED");
            updates.put("rejectedReason", reason != null ? reason : "Agent unavailable");
        }

        ordersRef.child(orderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Order acceptance updated: " + orderId + ", accepted: " + accepted);
                    tcs.setResult(null);
                })
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

    /**
     * Get order by ID
     */
    public Task<Order> getOrderById(String orderId) {
        TaskCompletionSource<Order> tcs = new TaskCompletionSource<>();
        ordersRef.child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Order order = snapshot.getValue(Order.class);
                if (order != null) {
                    order.setId(snapshot.getKey());

                    // CRITICAL FIX: Force set companyId from snapshot
                    String companyIdFromDb = snapshot.child("companyId").getValue(String.class);
                    if (companyIdFromDb != null && !companyIdFromDb.isEmpty()) {
                        order.setCompanyId(companyIdFromDb);
                    } else {
                        // If companyId is still null, try to get it from the order node
                        Log.e(TAG, "Company ID is null for order: " + orderId);
                    }

                    // Force set totalAmount from snapshot
                    Double amount = snapshot.child("totalAmount").getValue(Double.class);
                    if (amount != null && amount > 0) {
                        order.setTotalAmount(amount);
                    }
                    // Force set status from snapshot
                    String status = snapshot.child("status").getValue(String.class);
                    if (status != null) {
                        order.setStatus(status);
                    }
                }
                tcs.setResult(order);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });
        return tcs.getTask();
    }

    /**
     * Get all orders with status AWAITING_ACCEPTANCE for a company
     */
    public Task<List<Order>> getPendingAcceptanceOrdersByCompany(String companyId) {
        TaskCompletionSource<List<Order>> tcs = new TaskCompletionSource<>();
        ordersRef.orderByChild("companyId").equalTo(companyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Order> orders = new ArrayList<>();
                        List<Task<?>> tasks = new ArrayList<>();

                        for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                            Order order = orderSnapshot.getValue(Order.class);
                            if (order != null && "AWAITING_ACCEPTANCE".equals(order.getStatus())) {
                                order.setId(orderSnapshot.getKey());

                                // CRITICAL FIX: Ensure companyId is set
                                if (order.getCompanyId() == null || order.getCompanyId().isEmpty()) {
                                    String cid = orderSnapshot.child("companyId").getValue(String.class);
                                    if (cid != null && !cid.isEmpty()) {
                                        order.setCompanyId(cid);
                                    } else {
                                        order.setCompanyId(companyId);
                                    }
                                }

                                Task<?> task1 = getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                                    if (agent != null) {
                                        order.setAgentName(agent.getUserName());
                                        order.setShopName(agent.getShopName());
                                    }
                                });
                                tasks.add(task1);

                                Task<?> task2 = getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
                                    if (company != null) {
                                        order.setCompanyName(company.getName());
                                    }
                                });
                                tasks.add(task2);

                                orders.add(order);
                            }
                        }

                        Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(orders));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tcs.setException(error.toException());
                    }
                });
        return tcs.getTask();
    }

    /**
     * Get order with full details (agent, company, items)
     */
    public Task<Order> getOrderWithDetails(String orderId) {
        TaskCompletionSource<Order> tcs = new TaskCompletionSource<>();

        getOrderById(orderId).addOnSuccessListener(order -> {
            if (order == null) {
                tcs.setResult(null);
                return;
            }

            List<Task<?>> tasks = new ArrayList<>();

            Task<?> task1 = getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                if (agent != null) {
                    order.setAgentName(agent.getUserName());
                    order.setShopName(agent.getShopName());
                }
            });
            tasks.add(task1);

            Task<?> task2 = getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
                if (company != null) {
                    order.setCompanyName(company.getName());
                }
            });
            tasks.add(task2);

            Tasks.whenAll(tasks).addOnCompleteListener(task -> tcs.setResult(order));
        }).addOnFailureListener(tcs::setException);

        return tcs.getTask();
    }

    /**
     * Get inventory with stock details for a specific cylinder size
     */
    public Task<StockItem> getStockItem(String companyId, String cylinderSizeId) {
        TaskCompletionSource<StockItem> tcs = new TaskCompletionSource<>();
        inventoryRef.child(companyId).child("stock").child(cylinderSizeId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        StockItem item = snapshot.getValue(StockItem.class);
                        if (item == null) {
                            tcs.setResult(null);
                        } else {
                            item.setCylinderSizeId(cylinderSizeId);
                            tcs.setResult(item);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tcs.setException(error.toException());
                    }
                });
        return tcs.getTask();
    }

    /**
     * Get all inventory for a company with stock details
     */
    public Task<Map<String, StockItem>> getAllStockItems(String companyId) {
        TaskCompletionSource<Map<String, StockItem>> tcs = new TaskCompletionSource<>();
        inventoryRef.child(companyId).child("stock")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, StockItem> stockMap = new HashMap<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            StockItem item = child.getValue(StockItem.class);
                            if (item != null) {
                                item.setCylinderSizeId(child.getKey());
                                stockMap.put(child.getKey(), item);
                            }
                        }
                        tcs.setResult(stockMap);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tcs.setException(error.toException());
                    }
                });
        return tcs.getTask();
    }


    /**
     * Update stock quantity for a specific cylinder size
     * This replaces the current available quantity with the new value
     */
    public Task<Void> updateStockQuantity(String companyId, String cylinderSizeId, int newQuantity) {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        if (companyId == null || companyId.isEmpty()) {
            tcs.setException(new Exception("Company ID is null or empty"));
            return tcs.getTask();
        }

        if (cylinderSizeId == null || cylinderSizeId.isEmpty()) {
            tcs.setException(new Exception("Cylinder Size ID is null or empty"));
            return tcs.getTask();
        }

        Log.d(TAG, "updateStockQuantity: companyId=" + companyId +
                ", sizeId=" + cylinderSizeId +
                ", newQuantity=" + newQuantity);

        // Get the current stock item
        getStockItem(companyId, cylinderSizeId).addOnSuccessListener(stockItem -> {
            if (stockItem == null) {
                tcs.setException(new Exception("Stock item not found"));
                return;
            }

            // Update the available quantity
            stockItem.setAvailable(newQuantity);
            stockItem.setLastUpdated(getCurrentTimestamp());

            // Save back to Firebase
            inventoryRef.child(companyId).child("stock").child(cylinderSizeId).setValue(stockItem)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Stock updated successfully for: " + cylinderSizeId);

                        // Update inventory lastUpdated timestamp
                        inventoryRef.child(companyId).child("lastUpdated")
                                .setValue(getCurrentTimestamp())
                                .addOnSuccessListener(aVoid2 -> tcs.setResult(null))
                                .addOnFailureListener(e -> tcs.setResult(null));
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update stock: " + e.getMessage());
                        tcs.setException(e);
                    });

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to get stock item: " + e.getMessage());
            tcs.setException(e);
        });

        return tcs.getTask();
    }

    /**
     * FIX: Update existing orders to ensure companyId is set
     * Call this once from Admin or Owner dashboard to fix data
     */
    public Task<Void> fixMissingCompanyIds() {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        // Get all orders
        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task<Void>> updateTasks = new ArrayList<>();

                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    String orderId = orderSnapshot.getKey();
                    String companyId = orderSnapshot.child("companyId").getValue(String.class);

                    // If companyId is missing, try to get it from the order's agent
                    if (companyId == null || companyId.isEmpty()) {
                        String agentId = orderSnapshot.child("agentId").getValue(String.class);

                        if (agentId != null) {
                            // Get the agent's approved company
                            agentCompanyRef.orderByChild("agentId").equalTo(agentId)
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot acSnapshot) {
                                            String foundCompanyId = null;
                                            for (DataSnapshot ac : acSnapshot.getChildren()) {
                                                AgentCompany acObj = ac.getValue(AgentCompany.class);
                                                if (acObj != null && "APPROVED".equals(acObj.getStatus())) {
                                                    foundCompanyId = acObj.getCompanyId();
                                                    break;
                                                }
                                            }

                                            if (foundCompanyId != null) {
                                                // Update the order with the companyId
                                                ordersRef.child(orderId).child("companyId").setValue(foundCompanyId)
                                                        .addOnSuccessListener(aVoid -> {
                                                            Log.d(TAG, "Fixed companyId for order: " + orderId);
                                                        });
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {}
                                    });
                        }
                    }
                }

                tcs.setResult(null);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });

        return tcs.getTask();
    }

    /**
     * Quick fix: Set companyId on all orders that have a companyId in the snapshot
     */
    public Task<Void> fixAllOrdersCompanyId() {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();

        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task<Void>> tasks = new ArrayList<>();

                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    String orderId = orderSnapshot.getKey();
                    String companyId = orderSnapshot.child("companyId").getValue(String.class);

                    // If companyId exists in snapshot but not in Order object, it's fine
                    // But if it doesn't exist, we need to fix it
                    if (companyId == null || companyId.isEmpty()) {
                        // Try to find the company from agent_company
                        String agentId = orderSnapshot.child("agentId").getValue(String.class);
                        if (agentId != null) {
                            agentCompanyRef.orderByChild("agentId").equalTo(agentId)
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot acSnapshot) {
                                            for (DataSnapshot ac : acSnapshot.getChildren()) {
                                                AgentCompany acObj = ac.getValue(AgentCompany.class);
                                                if (acObj != null && "APPROVED".equals(acObj.getStatus())) {
                                                    String foundCompanyId = acObj.getCompanyId();
                                                    if (foundCompanyId != null) {
                                                        ordersRef.child(orderId).child("companyId").setValue(foundCompanyId);
                                                        Log.d(TAG, "✅ Fixed companyId for order: " + orderId);
                                                    }
                                                    break;
                                                }
                                            }
                                        }
                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {}
                                    });
                        }
                    }
                }

                tcs.setResult(null);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tcs.setException(error.toException());
            }
        });

        return tcs.getTask();
    }


    // ===================== HELPER METHODS =====================

    /**
     * Get current timestamp for database operations
     */
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}

