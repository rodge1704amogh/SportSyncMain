package com.sport.dao.TermsDao;

import com.sport.model.TermsModel.TermsAcceptanceModel;

import java.util.ArrayList;
import java.util.Locale;

/** In-memory store of Terms &amp; Conditions acceptances, one record per role + email. */
public class TermsDao {
    private static final ArrayList<TermsAcceptanceModel> records = new ArrayList<>();

    private static String key(String role, String email) {
        return (role == null ? "" : role.trim().toUpperCase(Locale.ROOT)) + "|"
                + (email == null ? "" : email.trim().toLowerCase(Locale.ROOT));
    }

    public static synchronized TermsAcceptanceModel find(String role, String email) {
        String k = key(role, email);
        for (TermsAcceptanceModel r : records) {
            if (r != null && key(r.getRole(), r.getEmail()).equals(k)) {
                return r;
            }
        }
        return null;
    }

    /** Insert or replace the record for this role + email. */
    public static synchronized void put(TermsAcceptanceModel record) {
        if (record == null) {
            return;
        }
        String k = key(record.getRole(), record.getEmail());
        records.removeIf(r -> r != null && key(r.getRole(), r.getEmail()).equals(k));
        records.add(0, record);
    }

    public static synchronized ArrayList<TermsAcceptanceModel> getAll() {
        return new ArrayList<>(records);
    }
}
