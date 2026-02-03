package com.ecommerce.utils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateTimeUtils {
    
    public static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE;
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ISO_TIME;
    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    
    public static LocalDate getCurrentDate() {
        return LocalDate.now(DEFAULT_ZONE);
    }
    
    public static LocalTime getCurrentTime() {
        return LocalTime.now(DEFAULT_ZONE);
    }
    
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now(DEFAULT_ZONE);
    }
    
    public static ZonedDateTime getCurrentZonedDateTime() {
        return ZonedDateTime.now(DEFAULT_ZONE);
    }
    
    public static String formatLocalDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }
    
    public static String formatLocalTime(LocalTime time) {
        return time.format(TIME_FORMATTER);
    }
    
    public static String formatLocalDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATETIME_FORMATTER);
    }
    
    public static String formatZonedDateTime(ZonedDateTime zonedDateTime) {
        return zonedDateTime.format(DATETIME_FORMATTER);
    }
    
    public static LocalDate parseLocalDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }
    
    public static LocalTime parseLocalTime(String timeStr) {
        return LocalTime.parse(timeStr, TIME_FORMATTER);
    }
    
    public static LocalDateTime parseLocalDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
    }
    
    public static ZonedDateTime parseZonedDateTime(String zonedDateTimeStr) {
        return ZonedDateTime.parse(zonedDateTimeStr, DATETIME_FORMATTER);
    }
    
    public static Date toUtilDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(DEFAULT_ZONE).toInstant());
    }
    
    public static LocalDateTime toLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), DEFAULT_ZONE);
    }
    
    public static long getDaysBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    public static long getHoursBetween(LocalTime startTime, LocalTime endTime) {
        return ChronoUnit.HOURS.between(startTime, endTime);
    }
    
    public static long getMinutesBetween(LocalTime startTime, LocalTime endTime) {
        return ChronoUnit.MINUTES.between(startTime, endTime);
    }
    
    public static long getSecondsBetween(LocalTime startTime, LocalTime endTime) {
        return ChronoUnit.SECONDS.between(startTime, endTime);
    }
    
    public static LocalDateTime addDays(LocalDateTime dateTime, long days) {
        return dateTime.plusDays(days);
    }
    
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        return dateTime.plusHours(hours);
    }
    
    public static LocalDateTime addMinutes(LocalDateTime dateTime, long minutes) {
        return dateTime.plusMinutes(minutes);
    }
    
    public static LocalDateTime addSeconds(LocalDateTime dateTime, long seconds) {
        return dateTime.plusSeconds(seconds);
    }
    
    public static boolean isDateInPast(LocalDate date) {
        return date.isBefore(getCurrentDate());
    }
    
    public static boolean isDateInFuture(LocalDate date) {
        return date.isAfter(getCurrentDate());
    }
    
    public static boolean isTimeInPast(LocalTime time) {
        return time.isBefore(getCurrentTime());
    }
    
    public static boolean isTimeInFuture(LocalTime time) {
        return time.isAfter(getCurrentTime());
    }
    
    public static boolean isDateBetween(LocalDate date, LocalDate startDate, LocalDate endDate) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
    
    public static boolean isTimeBetween(LocalTime time, LocalTime startTime, LocalTime endTime) {
        return !time.isBefore(startTime) && !time.isAfter(endTime);
    }
    
    public static LocalDateTime getStartOfDay(LocalDate date) {
        return date.atStartOfDay();
    }
    
    public static LocalDateTime getEndOfDay(LocalDate date) {
        return date.atTime(LocalTime.MAX);
    }
    
    public static LocalDateTime getStartOfMonth(LocalDate date) {
        return date.withDayOfMonth(1).atStartOfDay();
    }
    
    public static LocalDateTime getEndOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth()).atTime(LocalTime.MAX);
    }
    
    public static LocalDateTime getStartOfYear(LocalDate date) {
        return date.withDayOfYear(1).atStartOfDay();
    }
    
    public static LocalDateTime getEndOfYear(LocalDate date) {
        return date.withDayOfYear(date.lengthOfYear()).atTime(LocalTime.MAX);
    }
    
    public static LocalDateTime getNextBusinessDay(LocalDateTime dateTime) {
        LocalDateTime nextDay = dateTime.plusDays(1);
        while (nextDay.getDayOfWeek() == DayOfWeek.SATURDAY || 
               nextDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            nextDay = nextDay.plusDays(1);
        }
        return nextDay;
    }
    
    public static LocalDateTime getPreviousBusinessDay(LocalDateTime dateTime) {
        LocalDateTime previousDay = dateTime.minusDays(1);
        while (previousDay.getDayOfWeek() == DayOfWeek.SATURDAY || 
               previousDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            previousDay = previousDay.minusDays(1);
        }
        return previousDay;
    }
    
    public static boolean isBusinessDay(LocalDate date) {
        return date.getDayOfWeek() != DayOfWeek.SATURDAY && 
               date.getDayOfWeek() != DayOfWeek.SUNDAY;
    }
    
    public static long getBusinessDaysBetween(LocalDate startDate, LocalDate endDate) {
        long businessDays = 0;
        LocalDate currentDate = startDate;
        
        while (currentDate.isBefore(endDate)) {
            if (isBusinessDay(currentDate)) {
                businessDays++;
            }
            currentDate = currentDate.plusDays(1);
        }
        
        return businessDays;
    }
    
    public static String formatDuration(Duration duration) {
        long days = duration.toDays();
        long hours = duration.toHours() % 24;
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.getSeconds() % 60;
        
        return String.format("%d days, %d hours, %d minutes, %d seconds",
                           days, hours, minutes, seconds);
    }
    
    public static Duration getDurationBetween(LocalDateTime start, LocalDateTime end) {
        return Duration.between(start, end);
    }
    
    public static LocalDateTime roundToNearestMinute(LocalDateTime dateTime) {
        return dateTime.withSecond(0).withNano(0);
    }
    
    public static LocalDateTime roundToNearestHour(LocalDateTime dateTime) {
        return dateTime.withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime roundToNearestDay(LocalDateTime dateTime) {
        return dateTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime truncateToMinutes(LocalDateTime dateTime) {
        return dateTime.withSecond(0).withNano(0);
    }
    
    public static LocalDateTime truncateToHours(LocalDateTime dateTime) {
        return dateTime.withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime truncateToDays(LocalDateTime dateTime) {
        return dateTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime truncateToMonths(LocalDateTime dateTime) {
        return dateTime.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime truncateToYears(LocalDateTime dateTime) {
        return dateTime.withMonth(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
    
    public static LocalDateTime getFirstDayOfMonth(int year, int month) {
        return LocalDateTime.of(year, month, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfMonth(int year, int month) {
        return LocalDateTime.of(year, month, YearMonth.of(year, month).lengthOfMonth(), 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfYear(int year) {
        return LocalDateTime.of(year, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfYear(int year) {
        return LocalDateTime.of(year, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfWeek(int year, int weekOfYear) {
        return LocalDate.ofYearDay(year, 1)
                       .plusWeeks(weekOfYear - 1)
                       .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                       .atStartOfDay();
    }
    
    public static LocalDateTime getLastDayOfWeek(int year, int weekOfYear) {
        return LocalDate.ofYearDay(year, 1)
                       .plusWeeks(weekOfYear - 1)
                       .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                       .atTime(23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfQuarter(int year, int quarter) {
        int month = (quarter - 1) * 3 + 1;
        return LocalDateTime.of(year, month, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfQuarter(int year, int quarter) {
        int month = quarter * 3;
        return LocalDateTime.of(year, month, YearMonth.of(year, month).lengthOfMonth(), 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfSemester(int year, int semester) {
        int month = semester == 1 ? 1 : 7;
        return LocalDateTime.of(year, month, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfSemester(int year, int semester) {
        int month = semester == 1 ? 6 : 12;
        return LocalDateTime.of(year, month, YearMonth.of(year, month).lengthOfMonth(), 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfDecade(int decadeStartYear) {
        return LocalDateTime.of(decadeStartYear, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfDecade(int decadeStartYear) {
        return LocalDateTime.of(decadeStartYear + 9, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfCentury(int centuryStartYear) {
        return LocalDateTime.of(centuryStartYear, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfCentury(int centuryStartYear) {
        return LocalDateTime.of(centuryStartYear + 99, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfMillennium(int millenniumStartYear) {
        return LocalDateTime.of(millenniumStartYear, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfMillennium(int millenniumStartYear) {
        return LocalDateTime.of(millenniumStartYear + 999, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfEra(int eraStartYear) {
        return LocalDateTime.of(eraStartYear, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfEra(int eraStartYear) {
        return LocalDateTime.of(eraStartYear + 9999, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfPeriod(int periodStartYear, int periodLength) {
        return LocalDateTime.of(periodStartYear, 1, 1, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfPeriod(int periodStartYear, int periodLength) {
        return LocalDateTime.of(periodStartYear + periodLength - 1, 12, 31, 23, 59, 59);
    }
    
    public static LocalDateTime getFirstDayOfCustomPeriod(int year, int month, int day, int lengthInDays) {
        return LocalDateTime.of(year, month, day, 0, 0);
    }
    
    public static LocalDateTime getLastDayOfCustomPeriod(int year, int month, int day, int lengthInDays) {
        return LocalDateTime.of(year, month, day, 0, 0)
                          .plusDays(lengthInDays - 1)
                          .withHour(23)
                          .withMinute(59)
                          .withSecond(59);
    }
}
