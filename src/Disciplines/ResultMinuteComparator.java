package Disciplines;

import java.util.Comparator;

public class ResultMinuteComparator implements Comparator<Result> {
    @Override
    public int compare(Result result1, Result result2) {
        return result1.getResultTotalMinutes().compareTo(result2.getResultTotalMinutes());
    }
}
