package main;

import java.time.LocalDate;

public class DailyWithdrawalLimit {

    private double limit; // 0 means no limit
    private double withdrawnToday;
    private LocalDate date;

    public DailyWithdrawalLimit() {
        this(0, 0, LocalDate.now());
    }

    public DailyWithdrawalLimit(double limit, double withdrawnToday, LocalDate date) {
        this.limit = limit;
        this.withdrawnToday = withdrawnToday;
        this.date = date;
    }

    public void setLimit(double limit) {
        if (limit <= 0 || !Double.isFinite(limit)) {
            throw new IllegalArgumentException("Daily withdrawal limit must be positive.");
        }
        this.limit = limit;
    }

    public double getLimit() {
        return limit;
    }

    public double getWithdrawnToday() {
        if (!LocalDate.now().equals(date)) {
            return 0;
        }
        return withdrawnToday;
    }

    public LocalDate getDate() {
        return date;
    }

    public void checkAllowed(double amount) {
        if (limit > 0 && getWithdrawnToday() + amount > limit) {
            throw new IllegalArgumentException(String.format(
                    "This would go over the daily withdrawal limit of $%.2f.", limit));
        }
    }

    public void record(double amount) {
        withdrawnToday = getWithdrawnToday() + amount;
        date = LocalDate.now();
    }
}
