public class DefaultFineCalculator implements FineCalculator {
    private final double perDayFine;
    private final int gracePeriodDays;

    public DefaultFineCalculator(double perDayFine, int gracePeriodDays) {
        if (perDayFine < 0) {
            throw new IllegalArgumentException("Per day fine must be non-negative");
        }
        this.perDayFine = perDayFine;
        this.gracePeriodDays = gracePeriodDays;
    }

    @Override
    public double calculateFine(Loan loan) {
        long overdueDays = loan.daysOverdue() - gracePeriodDays;
        if (overdueDays <= 0) {
            return 0;
        }
        return overdueDays * perDayFine;
    }
}












