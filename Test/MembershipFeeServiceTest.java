import Membership.MembershipFeeService;
import User_And_Member.LockedPassword;
import User_And_Member.Member;
import User_And_Member.MemberType;
import User_And_Member.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MembershipFeeServiceTest {


    @Test
    public void testCalculateMembershipFee() {
        //Arrange
        MembershipFeeService membershipFeeService = new MembershipFeeService();
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2009,01,01),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2008,01,01),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(1965,01,01),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2000,01,01),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
        int junior = 1000;
        int senior = 1600;
        int retired = 1200;
        int passive = 500;

        //Act
        int resultJunior = membershipFeeService.calculateMembershipFee(juniorMember);
        int resultSenior = membershipFeeService.calculateMembershipFee(seniorMember);
        int resultRetired = membershipFeeService.calculateMembershipFee(retiredMember);
        int resultPassive = membershipFeeService.calculateMembershipFee(passiveMember);

        //Assert

        assertEquals(junior,resultJunior);
        assertEquals(senior,resultSenior);
        assertEquals(retired,resultRetired);
        assertEquals(passive,resultPassive);
    }

    @Test
    public void testCalculateTotalExpectedIncome() {
        //Arrange
        MembershipFeeService membershipFeeService = new MembershipFeeService();
        List<User> users = new ArrayList<>();
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2009,01,01),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2008,01,01),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(1965,01,01),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2000,01,01),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
        users.add(juniorMember);
        users.add(seniorMember);
        users.add(retiredMember);
        users.add(passiveMember);
        int expectedIncome = 4300;
        membershipFeeService.payMembershipFee(seniorMember,2026);

        //Act
        int result = membershipFeeService.calculateTotalExpectedIncome(users);

        //Assert
        assertEquals(expectedIncome,result);
    }

    @Test
    public void testCalculateTotalPaidIncome() {
        //Arrange
        MembershipFeeService membershipFeeService = new MembershipFeeService();
        List<User> users = new ArrayList<>();
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2009,01,01),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2008,01,01),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(1965,01,01),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.of(2000,01,01),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
        users.add(juniorMember);
        users.add(seniorMember);
        users.add(retiredMember);
        users.add(passiveMember);
        membershipFeeService.payMembershipFee(juniorMember,2026);
        membershipFeeService.payMembershipFee(seniorMember,2025); //betalt i 2025, for at tjekke at den ikke indgår i regnestykket.
        membershipFeeService.payMembershipFee(retiredMember,2026);
        membershipFeeService.payMembershipFee(passiveMember,2026);
        int expectedIncome2025 = 1600;
        int expectedIncome2026 = 2700;

        //Act
        int result2025 = membershipFeeService.calculateTotalPaidIncome(2025);
        int result2026 = membershipFeeService.calculateTotalPaidIncome(2026);

        //Assert
        assertEquals(expectedIncome2025,result2025);
        assertEquals(expectedIncome2026,result2026);

    }



}
