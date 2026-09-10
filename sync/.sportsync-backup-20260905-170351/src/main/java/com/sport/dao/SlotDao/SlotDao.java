package com.sport.dao.SlotDao;

import com.sport.model.SlotModel.SlotModel;

import java.util.ArrayList;

/**
 * In-memory store for newly published slots (partners & coaches).
 * In the Firebase build this would mirror the other Firestore DAOs;
 * here a shared static list keeps the demo fully functional.
 */
public class SlotDao {

    private static final ArrayList<SlotModel> slotList = new ArrayList<>();

    public static ArrayList<SlotModel> getAll() {
        synchronized (slotList) {
            return new ArrayList<>(slotList);
        }
    }

    public static void add(SlotModel slot) {
        if (slot == null) {
            return;
        }
        synchronized (slotList) {
            slotList.add(0, slot); // newest first
        }
    }

    /** Slots published by a specific provider (venue partner or coach). */
    public static ArrayList<SlotModel> getByProvider(String providerType, String providerName) {
        ArrayList<SlotModel> result = new ArrayList<>();
        if (providerName == null || providerName.trim().isEmpty()) {
            return result;
        }
        String name = providerName.trim().toLowerCase();
        synchronized (slotList) {
            for (SlotModel s : slotList) {
                if (s.getProviderType() != null && s.getProviderType().equalsIgnoreCase(providerType)
                        && s.getProviderName() != null
                        && s.getProviderName().trim().equalsIgnoreCase(name)) {
                    result.add(s);
                }
            }
        }
        return result;
    }
}
