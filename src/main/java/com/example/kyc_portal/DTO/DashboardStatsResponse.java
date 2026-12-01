package com.example.kyc_portal.DTO;

/** Numbers shown on the dashboard cards. */
public record DashboardStatsResponse(long total, long pending, long verified, long rejected) {
}
