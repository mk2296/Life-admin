package com.lifeadmin.model;
import java.time.LocalDate;
/** Computed (never stored) deadline status. code: BLUE|PURPLE|YELLOW|RED|GREY */
public record StatusInfo(String code, String label, Long daysLeft, String deadlineType, LocalDate deadlineDate) {}
