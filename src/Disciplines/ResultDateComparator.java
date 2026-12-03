package Disciplines;

import javax.print.DocFlavor;
import java.util.Comparator;

public class ResultDateComparator implements Comparator<Result> {
    @Override
    public int compare(Result result1, Result result2) {
        return result2.getResultDate().compareTo(result1.getResultDate());
    }
}
