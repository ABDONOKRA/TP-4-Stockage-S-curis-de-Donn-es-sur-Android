package com.example.tp4;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tp4.security.AppSecurityReviewer;

import java.util.List;

public class SecurityAuditFragment extends Fragment {
    
    private TextView resultsTxt;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_security_audit, container, false);
        resultsTxt = v.findViewById(R.id.tvAuditResults);
        return v;
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        runAudit();
    }
    
    private void runAudit() {
        AppSecurityReviewer reviewer = new AppSecurityReviewer(requireContext());
        List<AppSecurityReviewer.AuditFinding> reports = reviewer.performAudit();
        
        StringBuilder sb = new StringBuilder();
        if (reports.isEmpty()) {
            sb.append("No critical vulnerabilities detected.");
        } else {
            for (AppSecurityReviewer.AuditFinding report : reports) {
                sb.append("ISSUE: ").append(report.getIssue()).append("\n");
                sb.append("LEVEL: ").append(report.getLevel()).append("\n");
                sb.append("DETAILS: ").append(report.getDetails()).append("\n");
                sb.append("FIX: ").append(report.getFix()).append("\n");
                sb.append("----------------------------\n\n");
            }
        }
        resultsTxt.setText(sb.toString());
    }
}
