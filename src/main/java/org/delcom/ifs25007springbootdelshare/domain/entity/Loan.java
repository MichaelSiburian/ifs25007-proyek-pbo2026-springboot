package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Transaksi pinjam atau permintaan barang antara peminjam dan pemilik.
 *
 * <p>{@code pickupCode} dan {@code returnCode} adalah kode rahasia acak milik pinjaman ini saja; keduanya dimuat di
 * QR yang ditunjukkan peminjam dan dicocokkan saat pemilik memindai.
 */
public record Loan(
        Integer id,
        Integer itemId,
        Integer borrowerId,
        Integer ownerId,
        LocalDate requestDate,
        LoanStatus status,
        LocalDate startDate,
        LocalDate endDate,
        LocalTime pickedTime,
        LocalDate returnedDate,
        LocalTime returnedTime,
        boolean late,
        LoanStatus suspendedFrom,
        boolean remindedBefore,
        boolean remindedDue,
        boolean remindedLate,
        LocalDateTime createdAt,
        String pickupCode,
        String returnCode) {

    /** Pinjaman tanpa kode QR (belum pernah ditampilkan). */
    public Loan(Integer id, Integer itemId, Integer borrowerId, Integer ownerId, LocalDate requestDate,
            LoanStatus status, LocalDate startDate, LocalDate endDate, LocalTime pickedTime, LocalDate returnedDate,
            LocalTime returnedTime, boolean late, LoanStatus suspendedFrom, boolean remindedBefore,
            boolean remindedDue, boolean remindedLate, LocalDateTime createdAt) {
        this(id, itemId, borrowerId, ownerId, requestDate, status, startDate, endDate, pickedTime, returnedDate,
                returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate, createdAt, null, null);
    }

    public Loan withId(Integer newId) {
        return new Loan(newId, itemId, borrowerId, ownerId, requestDate, status, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, pickupCode, returnCode);
    }

    public Loan withStatus(LoanStatus newStatus) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, newStatus, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, pickupCode, returnCode);
    }

    public Loan withPicked(LoanStatus newStatus, LocalTime picked) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, newStatus, startDate, endDate, picked,
                returnedDate, returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, pickupCode, returnCode);
    }

    public Loan withReturned(LocalDate day, LocalTime time, boolean wasLate) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, LoanStatus.SELESAI, startDate, endDate,
                pickedTime, day, time, wasLate, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, pickupCode, returnCode);
    }

    public Loan withSuspended(LoanStatus newStatus, LoanStatus from) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, newStatus, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, from, remindedBefore, remindedDue, remindedLate, createdAt,
                pickupCode, returnCode);
    }

    public Loan withReminders(boolean before, boolean due, boolean overdue) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, status, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, suspendedFrom, before, due, overdue, createdAt, pickupCode,
                returnCode);
    }

    public Loan withPickupCode(String code) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, status, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, code, returnCode);
    }

    public Loan withReturnCode(String code) {
        return new Loan(id, itemId, borrowerId, ownerId, requestDate, status, startDate, endDate, pickedTime,
                returnedDate, returnedTime, late, suspendedFrom, remindedBefore, remindedDue, remindedLate,
                createdAt, pickupCode, code);
    }

    public boolean involves(Integer userId) {
        return ownerId.equals(userId) || borrowerId.equals(userId);
    }
}
