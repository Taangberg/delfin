package Disciplines;

import java.text.DecimalFormat;
import java.time.LocalDate;

public class
Result {
    int resultHours;
    int resultMinutes;
    int resultSeconds;
    LocalDate resultDate;
    Disciplines discipline;
    int memberNumber;

    public Result(int resultHours, int resultMinutes, int resultSeconds, LocalDate resultDate, Disciplines discipline, int memberNumber) {
        this.resultHours = resultHours;
        this.resultMinutes = resultMinutes;
        this.resultSeconds = resultSeconds;
        this.resultDate = resultDate;
        this.discipline = discipline;
        this.memberNumber = memberNumber;
    }

    public int getResultHours() {
        return resultHours;
    }

    public int getResultMinutes() {
        return resultMinutes;
    }

    public int getResultSeconds() {
        return resultSeconds;
    }

    public Double getResultTotalMinutes(){
        int minutes = getResultMinutes();
        int hours = getResultHours()*60;
        double seconds = getResultSeconds()/60.00;
        return minutes+hours+seconds;
    }

    public LocalDate getResultDate() {
        return resultDate;
    }

    public Disciplines getDiscipline() {
        return discipline;
    }

    public int getMemberNumber() {
        return memberNumber;
    }

    @Override
    public String toString() {
        return String.format("""
                Discipline: %s
                Time done in: %02d:%02d:%02d
                Date: %s
                Membernumber: %d
                """,
                discipline,
                resultHours,
                resultMinutes,
                resultSeconds,
                resultDate,
                memberNumber
        );
    }
}