package com.bupa.careflow.core.gap;

/** The rules that can open a gap, and the task each one creates. */
public enum RuleCode {
    MISSED_APPOINTMENT("Rebook the missed visit"),
    PENDING_REFERRAL("Chase the referral booking"),
    UNREVIEWED_RESULT("Arrange a result review");

    private final String taskTitle;

    RuleCode(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public String getTaskTitle() {
        return taskTitle;
    }
}
