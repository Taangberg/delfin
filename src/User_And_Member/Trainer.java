package User_And_Member;
import Competition.Competition;
import Disciplines.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class Trainer extends User {

    public Trainer(String email, String password,LockedPassword passwordStatus){
        super(email, password, passwordStatus);
    }

    public void changeCompetitorStatus(Member member, Boolean choice){
        if(choice == true){
            member.setMemberType(MemberType.COMPETITOR);
        } else{
            member.setMemberType(MemberType.EXERCISER);
        }
    }

    public Result createResult(Disciplines disciplines, int resultHours, int resultMinutes, int resultSeconds, LocalDate resultDate, int memberNumber){
        return new Result(resultHours,resultMinutes,resultSeconds,resultDate,disciplines,memberNumber);
    }

    public Competition createCompetition(List<Competition> competitions, String arrangement, String location, LocalDate date){
        Random random = new Random();

        while (true) {
            int competitionID = random.nextInt(10000, 100000);
            boolean exists = false;

            for (Competition competition : competitions) {
                if (competition.getCompetitionID() == competitionID) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                return new Competition(competitionID, arrangement, location, date);
            }
        }
    }
}
