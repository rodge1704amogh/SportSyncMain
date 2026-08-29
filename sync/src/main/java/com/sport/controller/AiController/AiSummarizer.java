package com.sport.controller.AiController;

import com.sport.dao.AiDao.AiApiClient;
import com.sport.model.VerificationModel.VerificationModel;

import java.util.ArrayList;

public class AiSummarizer {

    public static ArrayList<String> summarizeVerification(VerificationModel application) {
        ArrayList<String> bullets = new ArrayList<>();
        String type = safe(application.getType());
        String name = safe(application.getName());
        String email = safe(application.getEmail());
        String submitted = safe(application.getSubmittedAt());
        String note = safe(application.getSummary());

        if (AiApiClient.isConfigured()) {
            String prompt = "You pre-screen " + ("COACH".equalsIgnoreCase(type) ? "coach onboarding" : "venue partner onboarding")
                    + " applications for the admin of SportSync, a Pune sports platform. "
                    + "Application details - type: " + type + ", name: " + name + ", email: " + email
                    + ", submitted: " + submitted + ", applicant note: " + note + ". "
                    + "Write exactly 3 short bullets for the admin: bullet 1 who applied and for what, "
                    + "bullet 2 one plausibility check on the details given, "
                    + "bullet 3 the main thing to confirm before approving. "
                    + "Max 14 words per bullet. One bullet per line, no numbering, no extra text.";

            String reply = AiApiClient.ask(prompt);
            if (reply != null) {
                for (String line : reply.split("\n")) {
                    String clean = line.replaceAll("^[*/-\\u2022\\s]+", "").trim();
                    if (!clean.isEmpty()) {
                        bullets.add(clean);
                    }
                    if (bullets.size() == 3) {
                        break;
                    }
                }
                if (bullets.size() == 3) {
                    return bullets;
                }
            }
        }

        bullets.add(name.equals("-")
                ? "New " + type.toLowerCase() + " verification request"
                : name + " applied for " + type + " verification");
        bullets.add("Contact on file: " + email + (submitted.equals("-") ? "" : " - submitted " + submitted));
        bullets.add(note.equals("-")
                ? "No applicant note provided - request documents before approving"
                : "Applicant note: " + clip(note, 60) + " - verify before approving");
        return bullets;
    }

    private static String clip(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
    }
}
