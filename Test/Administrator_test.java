import User_And_Member.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;


import java.util.ArrayList;
import java.util.List;


public class Administrator_test {

    @Test
    public void test(){
        List<User> members = new ArrayList<>();
        Member daniel = new Member("Daniel", "Oxbøll", "njasdbksa", "ndasjdn", LocalDate.of(2005,2,23), 1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        members.add(0,daniel);
        Administrator administrator = new Administrator("Test", "test",LockedPassword.UNLOCKED_PASSWORD);
        Member member2 = administrator.createNewMember(members, "Lucas", "Christensen", "dsnado", "fjdsno", LocalDate.of(2006,05,23), MemberType.COMPETITOR,LockedPassword.UNLOCKED_PASSWORD);
        IO.println(member2.getMemberNumber());
    }
}
