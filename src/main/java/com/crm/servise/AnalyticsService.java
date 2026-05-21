package com.crm.servise;

import com.crm.dto.BestPeriodResponse;
import com.crm.entity.Seller;
import com.crm.entity.Transaction;
import com.crm.exception.NotFoundException;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("!nodb")
@Service
public class AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final SellerRepository sellerRepository;

    public AnalyticsService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
        this.transactionRepository = transactionRepository;
        this.sellerRepository = sellerRepository;
    }

    public Seller getTopSeller(LocalDateTime start, LocalDateTime end) {
        List<Seller> sellers = sellerRepository.findAll();
        Seller topSeller = null;
        BigDecimal maxSum = BigDecimal.ZERO;

        for (Seller seller : sellers) {
            List<Transaction> transactions = transactionRepository.findBySellerIdAndTransactionDateBetween(seller.getId(), start, end);

            BigDecimal sum = transactions.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            if (sum.compareTo(maxSum) > 0) {
                maxSum = sum;
                topSeller = seller;
            }
        }
        if (topSeller == null) {
            throw new NotFoundException("No sellers found for period");
        }
        return topSeller;
    }

    public List<Seller> getSellersWithLowSum(BigDecimal limit, LocalDateTime start, LocalDateTime end) {
        List<Seller> result = new ArrayList<>();
        List<Seller> sellers = sellerRepository.findAll();

        for (Seller seller : sellers) {
            List<Transaction> transactions = transactionRepository.findBySellerIdAndTransactionDateBetween(seller.getId(), start, end);

            BigDecimal sum = transactions.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            if (sum.compareTo(limit) < 0) {
                result.add(seller);
            }
        }
        return result;
    }

    public Seller getTopSellerByPeriod(PeriodType period, LocalDate date) {
        LocalDateTime[] range = toRange(period, date);
        return getTopSeller(range[0], range[1]);
    }

    public List<Seller> getSellersWithLowSumByPeriod(BigDecimal limit, PeriodType period, LocalDate date) {
        LocalDateTime[] range = toRange(period, date);
        return getSellersWithLowSum(limit, range[0], range[1]);
    }

    public BestPeriodResponse getBestPeriod(Long sellerId, Granularity granularity) {
        if (!sellerRepository.existsById(sellerId)) {
            throw new NotFoundException("Seller not found: " + sellerId);
        }

        List<Transaction> transactions = transactionRepository.findBySellerId(sellerId);
        if (transactions.isEmpty()) {
            throw new NotFoundException("No transactions for seller: " + sellerId);
        }

        if (granularity == Granularity.DAY) {
            return bestDay(sellerId, transactions);
        }
        if (granularity == Granularity.WEEK) {
            return bestWeek(sellerId, transactions);
        }
        if (granularity == Granularity.MONTH) {
            return bestMonth(sellerId, transactions);
        }

        throw new IllegalArgumentException("Unsupported granularity: " + granularity);
    }

    private BestPeriodResponse bestDay(Long sellerId, List<Transaction> transactions) {
        Map<LocalDate, Long> counts = new HashMap<>();
        for (Transaction tx : transactions) {
            LocalDate day = tx.getTransactionDate().toLocalDate();
            counts.merge(day, 1L, Long::sum);
        }
        Map.Entry<LocalDate, Long> best = counts.entrySet().stream().max(Comparator.comparingLong(Map.Entry::getValue)).orElseThrow();

        LocalDateTime start = best.getKey().atStartOfDay();
        LocalDateTime end = best.getKey().atTime(LocalTime.MAX);
        return new BestPeriodResponse(sellerId, Granularity.DAY.name(), start, end, best.getValue());
    }

    private BestPeriodResponse bestMonth(Long sellerId, List<Transaction> transactions) {
        Map<YearMonth, Long> counts = new HashMap<>();
        for (Transaction tx : transactions) {
            YearMonth month = YearMonth.from(tx.getTransactionDate());
            counts.merge(month, 1L, Long::sum);
        }
        Map.Entry<YearMonth, Long> best = counts.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .orElseThrow();

        LocalDate startDay = best.getKey().atDay(1);
        LocalDate endDay = best.getKey().atEndOfMonth();
        return new BestPeriodResponse(
                sellerId,
                Granularity.MONTH.name(),
                startDay.atStartOfDay(),
                endDay.atTime(LocalTime.MAX),
                best.getValue()
        );
    }

    private BestPeriodResponse bestWeek(Long sellerId, List<Transaction> transactions) {
        java.time.temporal.WeekFields weekFields = java.time.temporal.WeekFields.of(Locale.getDefault());
        Map<WeekKey, Long> counts = new HashMap<>();
        for (Transaction tx : transactions) {
            LocalDate date = tx.getTransactionDate().toLocalDate();
            int week = date.get(weekFields.weekOfWeekBasedYear());
            int year = date.get(weekFields.weekBasedYear());
            counts.merge(new WeekKey(year, week), 1L, Long::sum);
        }
        Map.Entry<WeekKey, Long> best = counts.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .orElseThrow();

        LocalDate start = firstDayOfWeek(best.getKey().weekBasedYear, best.getKey().week, weekFields);
        LocalDate end = start.plusDays(6);

        return new BestPeriodResponse(
                sellerId,
                Granularity.WEEK.name(),
                start.atStartOfDay(),
                end.atTime(LocalTime.MAX),
                best.getValue()
        );
    }

    private LocalDate firstDayOfWeek(int weekBasedYear, int week, java.time.temporal.WeekFields weekFields) {
        return LocalDate.of(weekBasedYear, 1, 4)
                .with(weekFields.weekOfWeekBasedYear(), week)
                .with(weekFields.dayOfWeek(), 1);
    }

    private LocalDateTime[] toRange(PeriodType period, LocalDate date) {
        if (period == PeriodType.DAY) {
            return new LocalDateTime[]{date.atStartOfDay(), date.atTime(LocalTime.MAX)};
        }

        if (period == PeriodType.MONTH) {
            YearMonth month = YearMonth.from(date);
            return new LocalDateTime[]{month.atDay(1).atStartOfDay(), month.atEndOfMonth().atTime(LocalTime.MAX)};
        }

        if (period == PeriodType.QUARTER) {
            int startMonth = ((date.getMonthValue() - 1) / 3) * 3 + 1;
            LocalDate startDate = LocalDate.of(date.getYear(), startMonth, 1);
            LocalDate endDate = startDate.plusMonths(3).minusDays(1);
            return new LocalDateTime[]{startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX)};
        }

        LocalDate startDate = LocalDate.of(date.getYear(), 1, 1);
        LocalDate endDate = LocalDate.of(date.getYear(), 12, 31);
        return new LocalDateTime[]{startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX)};
    }

    public enum PeriodType {
        DAY,
        MONTH,
        QUARTER,
        YEAR
    }

    public enum Granularity {
        DAY,
        WEEK,
        MONTH
    }

    private static final class WeekKey {
        private final int weekBasedYear;
        private final int week;

        private WeekKey(int weekBasedYear, int week) {
            this.weekBasedYear = weekBasedYear;
            this.week = week;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            WeekKey that = (WeekKey) o;
            return weekBasedYear == that.weekBasedYear && week == that.week;
        }

        @Override
        public int hashCode() {
            int result = weekBasedYear;
            result = 31 * result + week;
            return result;
        }
    }
}