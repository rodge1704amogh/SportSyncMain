package com.sport.dao.SlotDao;

import com.sport.model.SlotModel.SlotModel;

import java.util.ArrayList;

/**
 * Store for published slots (partners & coaches). When Firebase/Firestore is
 * connected the list is backed by {@link SlotFirestoreDao} (collection
 * {@code slots}) so published hours survive restarts and are shared between
 * app instances; otherwise a thread-safe in-memory list keeps the demo working.
 * Local entries that are not (yet) in the cloud are merged in, newest first.
 */
public class SlotDao {

    private static final ArrayList<SlotModel> slotList = new ArrayList<>();

    public static ArrayList<SlotModel> getAll() {
        ArrayList<SlotModel> merged = new ArrayList<>();
        if (SlotFirestoreDao.isAvailable()) {
            ArrayList<SlotModel> cloud = SlotFirestoreDao.getAll();
            if (cloud != null) {
                merged.addAll(cloud);
            }
        }
        synchronized (slotList) {
            int insertAt = 0;
            for (SlotModel s : slotList) {
                if (s == null) {
                    continue;
                }
                boolean seen = false;
                for (SlotModel m : merged) {
                    if (s.getSlotId() != null && s.getSlotId().equals(m.getSlotId())) {
                        seen = true;
                        break;
                    }
                }
                if (!seen) {
                    merged.add(insertAt++, s); // local-only entries are the newest
                }
            }
        }
        return merged;
    }

    public static void add(SlotModel slot) {
        if (slot == null) {
            return;
        }
        if (SlotFirestoreDao.isAvailable()) {
            SlotFirestoreDao.add(slot);
        }
        synchronized (slotList) {
            for (SlotModel s : slotList) {
                if (s != null && slot.getSlotId() != null && slot.getSlotId().equals(s.getSlotId())) {
                    return; // same slot id twice (retry) - never duplicate
                }
            }
            slotList.add(0, slot); // newest first
        }
    }

    /** Replaces the stored slot with the same slotId (inserts if unknown). */
    public static void update(SlotModel slot) {
        if (slot == null || slot.getSlotId() == null) {
            return;
        }
        if (SlotFirestoreDao.isAvailable()) {
            SlotFirestoreDao.update(slot);
        }
        synchronized (slotList) {
            for (int i = 0; i < slotList.size(); i++) {
                if (slot.getSlotId().equals(slotList.get(i).getSlotId())) {
                    slotList.set(i, slot);
                    return;
                }
            }
            slotList.add(0, slot);
        }
    }

    /** Slot with the given id (cloud or local), or null. */
    public static SlotModel getById(String slotId) {
        if (slotId == null || slotId.trim().isEmpty()) {
            return null;
        }
        for (SlotModel s : getAll()) {
            if (s != null && slotId.equals(s.getSlotId())) {
                return s;
            }
        }
        return null;
    }

    /** Slots published by a specific provider (venue partner or coach). */
    public static ArrayList<SlotModel> getByProvider(String providerType, String providerName) {
        ArrayList<SlotModel> result = new ArrayList<>();
        if (providerName == null || providerName.trim().isEmpty()) {
            return result;
        }
        String name = providerName.trim().toLowerCase();
        for (SlotModel s : getAll()) {
            if (s != null && s.getProviderType() != null && s.getProviderType().equalsIgnoreCase(providerType)
                    && s.getProviderName() != null
                    && s.getProviderName().trim().equalsIgnoreCase(name)) {
                result.add(s);
            }
        }
        return result;
    }
}
