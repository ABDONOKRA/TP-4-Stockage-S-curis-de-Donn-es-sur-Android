package com.example.tp4.security;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class AppSecurityReviewer {
    private static final String TAG = "AppSecurityReviewer";
    private final Context ctx;
    
    public AppSecurityReviewer(Context context) {
        this.ctx = context;
    }
    
    public List<AuditFinding> performAudit() {
        List<AuditFinding> findings = new ArrayList<>();
        auditBackupConfig(findings);
        auditStrongBox(findings);
        auditDebugMode(findings);
        auditEnvType(findings);
        return findings;
    }
    
    private void auditBackupConfig(List<AuditFinding> findings) {
        try {
            ApplicationInfo info = ctx.getPackageManager().getApplicationInfo(ctx.getPackageName(), 0);
            if ((info.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0) {
                findings.add(new AuditFinding(
                        "Cloud Backup Enabled",
                        "Data might be extracted via system backup services.",
                        "Set android:allowBackup=\"false\" in Manifest.",
                        ThreatLevel.CRITICAL
                ));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Manifest check failed.");
        }
    }
    
    private void auditStrongBox(List<AuditFinding> findings) {
        VaultManager vm = new VaultManager(ctx);
        if (!vm.checkStrongBoxSupport()) {
            findings.add(new AuditFinding(
                    "No StrongBox Support",
                    "Hardware security module (StrongBox) is not available.",
                    "Keys are still protected by TEE, but not StrongBox.",
                    ThreatLevel.MODERATE
            ));
        }
    }
    
    private void auditDebugMode(List<AuditFinding> findings) {
        try {
            ApplicationInfo info = ctx.getPackageManager().getApplicationInfo(ctx.getPackageName(), 0);
            if ((info.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                findings.add(new AuditFinding(
                        "Debug Mode Active",
                        "App can be debugged, potentially exposing memory contents.",
                        "Disable debugging for production builds.",
                        ThreatLevel.CRITICAL
                ));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Debug check failed.");
        }
    }
    
    private void auditEnvType(List<AuditFinding> findings) {
        boolean isVirtual = Build.FINGERPRINT.contains("generic")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("sdk")
                || Build.MANUFACTURER.contains("Genymotion");
        
        if (isVirtual) {
            findings.add(new AuditFinding(
                    "Virtual Environment Detected",
                    "App is running on an emulator.",
                    "Use a physical device for better security.",
                    ThreatLevel.LOW
            ));
        }
    }
    
    public static class AuditFinding {
        private final String issue;
        private final String details;
        private final String fix;
        private final ThreatLevel level;
        
        public AuditFinding(String issue, String details, String fix, ThreatLevel level) {
            this.issue = issue;
            this.details = details;
            this.fix = fix;
            this.level = level;
        }
        
        public String getIssue() { return issue; }
        public String getDetails() { return details; }
        public String getFix() { return fix; }
        public ThreatLevel getLevel() { return level; }
        
        @Override
        public String toString() {
            return "[" + level + "] " + issue + ": " + details;
        }
    }
    
    public enum ThreatLevel {
        LOW, MODERATE, CRITICAL
    }
}
