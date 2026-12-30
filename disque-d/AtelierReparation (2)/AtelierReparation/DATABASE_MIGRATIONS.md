# Database Schema Migrations

## Overview
This document describes the database schema changes needed to implement the new features:
1. **Emprunts counting in the caisse** - Both withdrawal and repayment
2. **Client isolation by réparateur** - Clients can be assigned to specific réparateurs
3. **Emprunt tracking by réparateur** - Track which réparateur made each loan

---

## Migration 1: Add reparateur_id to client table

### SQL Script:
```sql
ALTER TABLE client ADD COLUMN reparateur_id INT DEFAULT NULL;
ALTER TABLE client ADD FOREIGN KEY (reparateur_id) REFERENCES reparateur(id) ON DELETE SET NULL;

-- Create index for faster filtering by reparateur
CREATE INDEX idx_client_reparateur_id ON client(reparateur_id);
```

### What this does:
- Adds a `reparateur_id` column to track which réparateur added this client
- NULL value = global client (visible to all and owner)
- Non-NULL value = client belongs to specific réparateur (visible only to that réparateur and owner)

---

## Migration 2: Add reparateur_id to emprunt table

### SQL Script:
```sql
ALTER TABLE emprunt ADD COLUMN reparateur_id INT DEFAULT NULL;
ALTER TABLE emprunt ADD FOREIGN KEY (reparateur_id) REFERENCES reparateur(id) ON DELETE SET NULL;

-- Create index for faster filtering
CREATE INDEX idx_emprunt_reparateur_id ON emprunt(reparateur_id);
```

### What this does:
- Tracks which réparateur made each loan
- Used when creating caisse operations for loan repayment

---

## Migration 3: Verify caisse_operation has reparateur_id

### SQL Script (if not already present):
```sql
-- Check if column exists - if not, add it
ALTER TABLE caisse_operation ADD COLUMN reparateur_id INT DEFAULT NULL;
ALTER TABLE caisse_operation ADD FOREIGN KEY (reparateur_id) REFERENCES reparateur(id) ON DELETE SET NULL;

-- Create index for faster filtering
CREATE INDEX idx_caisse_operation_reparateur_id ON caisse_operation(reparateur_id);
```

### What this does:
- Ensures caisse operations can be filtered by réparateur
- Proprietaire sees all operations
- Réparateur sees only their own operations

---

## Data Synchronization (Optional but Recommended)

After running the migrations, you may want to synchronize existing data:

### Option 1: Mark existing clients as global (NULL reparateur_id)
```sql
-- All existing clients remain visible to everyone
UPDATE client SET reparateur_id = NULL;
```

### Option 2: Auto-assign to first reparateur (for testing)
```sql
-- Assign all clients to reparateur 1
UPDATE client SET reparateur_id = 1 WHERE reparateur_id IS NULL;
```

---

## Application Behavior After Migration

### For Proprietaire (Owner):
- ✅ Sees **ALL** clients (both global and reparateur-specific)
- ✅ Sees **ALL** caisse operations
- ✅ Sees **ALL** emprunts
- ✅ Can create/modify/delete any client

### For Réparateur:
- ✅ Sees own clients + global clients (where reparateur_id IS NULL)
- ✅ Sees only their own caisse operations
- ✅ When adding a client: automatically assigned to their ID
- ✅ When adding an emprunt: automatically tracked with their ID

---

## Loan Accounting Changes

### Before Migration:
- **Emprunt pris (loan taken)**: -Amount entered in caisse
- **Emprunt rendu (loan returned)**: NO change in caisse ❌

### After Migration:
- **Emprunt pris (loan taken)**: -Amount entered in caisse as "EMPRUNT"
- **Emprunt rendu (loan returned)**: +Amount entered in caisse as "REMBOURSEMENT" ✅

This ensures loans are properly tracked as both outflows and inflows in the cash register.

---

## Rollback Plan (if needed)

### To rollback all changes:
```sql
-- Drop foreign keys and columns
ALTER TABLE emprunt DROP FOREIGN KEY emprunt_ibfk_reparateur_id;
ALTER TABLE emprunt DROP COLUMN reparateur_id;
DROP INDEX idx_emprunt_reparateur_id ON emprunt;

ALTER TABLE client DROP FOREIGN KEY client_ibfk_reparateur_id;
ALTER TABLE client DROP COLUMN reparateur_id;
DROP INDEX idx_client_reparateur_id ON client;

ALTER TABLE caisse_operation DROP FOREIGN KEY caisse_operation_ibfk_reparateur_id;
ALTER TABLE caisse_operation DROP COLUMN reparateur_id;
DROP INDEX idx_caisse_operation_reparateur_id ON caisse_operation;
```

---

## Testing Checklist

After migration:

- [ ] Proprietaire can see all clients
- [ ] Reparateur can only see their own clients + global clients
- [ ] Reparateur adding a client: client automatically assigned to them
- [ ] Loan taken: negative amount in caisse (EMPRUNT)
- [ ] Loan returned: positive amount in caisse (REMBOURSEMENT)
- [ ] Caisse total calculation includes both loans and repayments
- [ ] No compilation errors in the application
- [ ] Login and data filtering work correctly

---

## Files Modified (Code Side)

1. `src/Metier/Client.java` - Added `reparateurId` field
2. `src/Metier/Emprunt.java` - Added `reparateurId` field
3. `src/dao/ClientDaoImpl.java` - Updated save, update, findById, findAll, searchByName + new methods
4. `src/dao/IClientDao.java` - Added `findByReparateur` and `findByReparateurOrGlobal`
5. `src/dao/EmpruntDaoImpl.java` - Updated save, map methods
6. `src/Metier/ClientMetierImpl.java` - Added `listByReparateur` method
7. `src/Metier/EmpruntMetierImpl.java` - Added caisse operation on loan return
8. `src/Presentation/ClientFrame.java` - Updated to filter clients by role

---

## Notes

- The application uses backward compatibility: if `reparateur_id` column doesn't exist, it falls back gracefully
- Existing deployments can be updated without breaking
- All existing data remains valid after migration
