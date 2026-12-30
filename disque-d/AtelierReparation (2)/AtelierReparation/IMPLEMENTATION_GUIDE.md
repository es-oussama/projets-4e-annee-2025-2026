# Implementation Guide - Atelier Réparation Enhancements

## Summary of Changes

This document outlines all the changes made to implement:
1. ✅ **Emprunts count in the caisse** - Both taking loans and repaying them
2. ✅ **Client isolation by réparateur** - Clients are visible only to their creator and owner
3. ✅ **Data segregation per réparateur** - Each réparateur sees only their own operations

---

## 1. Emprunts Counting in Caisse

### Problem Fixed:
- Previously: Loans were only recorded as negative (withdrawal) when taken
- Now: Loans are recorded both when taken AND when repaid

### Implementation Details:

**File: `src/Metier/EmpruntMetierImpl.java`**

#### When taking a loan (emprunter):
```java
// Automatically creates a caisse operation with:
typeOperation = "EMPRUNT"
montant = -amount (negative for withdrawal)
description = "EMPRUNT rep#123 emprunt#45"
reparateurId = tracked for filtering
```

#### When returning a loan (rendre):
```java
// Now creates a caisse operation with:
typeOperation = "REMBOURSEMENT"
montant = +amount (positive for deposit)
description = "REMBOURSEMENT rep#123 emprunt#45"
reparateurId = tracked for filtering
```

### Usage Example:
```
Situation: Reparateur takes a 500 DH loan for repair
- Caisse: -500 DH (EMPRUNT)

Later: Reparateur returns the loan
- Caisse: +500 DH (REMBOURSEMENT)

Net balance: 0 DH (correctly reflects the transaction)
```

---

## 2. Client Isolation by Réparateur

### Architecture Changes:

**Database Schema:**
- `client` table now has `reparateur_id` (nullable) column
  - NULL = Global client (visible to owner and all réparateurs)
  - Integer = Client added by specific réparateur (visible only to that réparateur and owner)

**Model Classes:**

1. `src/Metier/Client.java`
   - Added field: `private Integer reparateurId;`

2. `src/Metier/Emprunt.java`
   - Added field: `private Integer reparateurId;` (to track loan owner)

### DAO Layer Changes:

**File: `src/dao/IClientDao.java`**
Added two new methods:
```java
List<Client> findByReparateur(int reparateurId);
List<Client> findByReparateurOrGlobal(int reparateurId);
```

**File: `src/dao/ClientDaoImpl.java`**

1. **save()** - Updated to handle optional reparateur_id
   ```java
   - Tries to insert with reparateur_id first
   - Falls back to older schema if needed
   - Backward compatible
   ```

2. **update()** - Updated to preserve reparateur_id
   ```java
   - Can update all fields except reparateur_id
   - Preserves original reparateur assignment
   ```

3. **findById()**, **findAll()**, **searchByName()** - Updated to include reparateur_id

4. **New methods:**
   - `findByReparateur(int reparateurId)` - Gets only clients assigned to a reparateur
   - `findByReparateurOrGlobal(int reparateurId)` - Gets clients assigned to reparateur + global clients

**File: `src/dao/EmpruntDaoImpl.java`**
- **save()** - Updated to store reparateur_id
- **update()** - Updated to handle reparateur_id
- **map()** - Updated to read reparateur_id from ResultSet (with null-safety)

### Business Logic Changes:

**File: `src/Metier/ClientMetierImpl.java`**

Added new method:
```java
public List<Client> listByReparateur(int reparateurId) {
    return dao.findByReparateurOrGlobal(reparateurId);
}
```

### UI Layer Changes:

**File: `src/Presentation/ClientFrame.java`**

1. **Constructor** - Now accepts `role` and `userId` parameters
   ```java
   public ClientFrame(String role, int userId) {
       this.role = role;
       this.userId = userId;
   }
   ```

2. **reload()** - Filters clients based on role
   ```java
   if ("PROPRIETAIRE".equals(role)) {
       clients = metier.list();  // See all clients
   } else {
       clients = metier.listByReparateur(userId);  // See own + global
   }
   ```

3. **onAdd()** - Assigns client to réparateur if applicable
   ```java
   .reparateurId("REPARATEUR".equals(role) ? userId : null)
   ```

4. **onSearch()** - Respects role-based filtering
   ```java
   - Searches within filtered client list
   - Proprietaire searches all
   - Réparateur searches their own
   ```

---

## 3. Data Segregation Per Réparateur

### Caisse Operations Already Support This:

**File: `src/dao/CaisseDaoImpl.java`** (already implemented)
```java
findByReparateurBetween(int reparateurId, LocalDate from, LocalDate to)
```

**File: `src/Presentation/CaisseFrame.java`** (already implemented)
```java
if ("PROPRIETAIRE".equals(role)) {
    list = metier.list(from, to);  // All operations
} else {
    list = metier.listByReparateur(userId, from, to);  // Own operations
}
```

### New Implementation for Emprunts:

**Automatic tracking:**
- When emprunt is created: `reparateurId` is set to `repair.reparateurId`
- When loan is taken: caisse operation includes `reparateurId`
- When loan is returned: caisse operation includes `reparateurId`

---

## 4. Code Backward Compatibility

All changes include fallback mechanisms:

```java
// Example from ClientDaoImpl.save():
try {
    // Try with new schema (has reparateur_id)
    ps = cn.prepareStatement(sqlWithRep);
    ps.setInt(4, c.getReparateurId());
    ps.executeUpdate();
} catch (SQLException e) {
    // Fall back to old schema (no reparateur_id)
    ps2 = cn.prepareStatement(sqlWithoutRep);
    ps2.setString(1, c.getNom());
    ps2.setString(2, c.getTelephone());
    ps2.setString(3, c.getAdresse());
    ps2.executeUpdate();
}
```

This allows upgrading without breaking existing deployments.

---

## 5. Testing Scenarios

### Scenario 1: Loan Creation and Repayment
```
1. Proprietaire logs in → Views caisse
2. Reparateur 1 logs in → Takes 500 DH loan for repair #10
3. Caisse shows: -500 DH (EMPRUNT)
4. Reparateur 1 returns the loan
5. Caisse shows: 
   - -500 DH (EMPRUNT)
   - +500 DH (REMBOURSEMENT)
   - Total: 0 DH
```

### Scenario 2: Client Visibility
```
1. Reparateur 1 logs in → Adds client "Ahmed"
2. Reparateur 2 logs in → Cannot see "Ahmed" ❌
3. Proprietaire logs in → Sees "Ahmed" ✅
4. Proprietaire adds global client "Global Client"
5. All users can see "Global Client" ✅
```

### Scenario 3: Data Isolation
```
1. Reparateur 1 takes 500 DH loan
2. Reparateur 2 logs in → Caisse shows nothing (only their operations)
3. Proprietaire logs in → Sees all operations
```

---

## 6. Integration Points

### MainFrame.java
The frame opening should pass role and userId to ClientFrame:
```java
new ClientFrame(role, userId).setVisible(true);
```

### Files Already Calling ClientFrame:
Check `src/Presentation/MainFrame.java` to ensure it passes these parameters.

---

## 7. Database Migration Steps

1. Run the SQL migrations from `DATABASE_MIGRATIONS.md`
2. Rebuild the project
3. Test with sample data
4. Deploy

---

## 8. Summary of Files Modified

| File | Changes |
|------|---------|
| `Metier/Client.java` | Added `reparateurId` field |
| `Metier/Emprunt.java` | Added `reparateurId` field |
| `Metier/ClientMetierImpl.java` | Added `listByReparateur()` method |
| `Metier/EmpruntMetierImpl.java` | Added caisse operation on `rendre()` |
| `dao/IClientDao.java` | Added 2 new filter methods |
| `dao/ClientDaoImpl.java` | Updated 5 methods + added 2 new |
| `dao/EmpruntDaoImpl.java` | Updated `save()` and `map()` |
| `Presentation/ClientFrame.java` | Added role-based filtering |

---

## 9. Performance Considerations

**Indexes Created:**
- `idx_client_reparateur_id` - For fast client filtering
- `idx_emprunt_reparateur_id` - For fast loan filtering
- `idx_caisse_operation_reparateur_id` - For fast operation filtering

**Query Optimization:**
- Reparateur filters: `WHERE reparateur_id = ? OR reparateur_id IS NULL`
- No N+1 queries
- Uses proper PreparedStatements

---

## 10. Future Enhancements

Possible improvements:
1. Add audit logging for who modified which client
2. Add client transfer functionality (change reparateur_id)
3. Add client permission level (can use but can't delete)
4. Add reporting by reparateur
5. Add approval workflow for global clients
