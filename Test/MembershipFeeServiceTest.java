import Membership.MembershipFeeService;
import Membership.MembershipPayment;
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
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(17),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(18),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember2 = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(60),4231, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(61),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(26),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
        int junior = 1000;
        int senior = 1600;
        int retired = 1200;
        int passive = 500;

        //Act
        int resultJunior = membershipFeeService.calculateMembershipFee(juniorMember);
        int resultSenior = membershipFeeService.calculateMembershipFee(seniorMember);
        int resultSenior2 = membershipFeeService.calculateMembershipFee(seniorMember2);
        int resultRetired = membershipFeeService.calculateMembershipFee(retiredMember);
        int resultPassive = membershipFeeService.calculateMembershipFee(passiveMember);

        //Assert

        assertEquals(junior,resultJunior);
        assertEquals(senior,resultSenior);
        assertEquals(senior,resultSenior2);
        assertEquals(retired,resultRetired);
        assertEquals(passive,resultPassive);
    }

    @Test
    public void testCalculateTotalExpectedIncome() {
        //Arrange
        MembershipFeeService membershipFeeService = new MembershipFeeService();
        List<User> users = new ArrayList<>();
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(17),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(18),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(61),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(26),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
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
        Member juniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(17),1234, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member seniorMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(18),2341, MemberType.COMPETITOR, LockedPassword.UNLOCKED_PASSWORD);
        Member retiredMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(61),3244, MemberType.EXERCISER, LockedPassword.UNLOCKED_PASSWORD);
        Member passiveMember = new Member("Test","Test","test@test.dk","1234", LocalDate.now().minusYears(26),3463, MemberType.PASSIVE, LockedPassword.UNLOCKED_PASSWORD);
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

    @Test
    public void testGetOverduePayment() {
        //Arrange
        MembershipFeeService membershipFeeService = new MembershipFeeService();

        List<MembershipPayment> membershipPayments = new ArrayList<>();
        MembershipPayment overdue = new MembershipPayment(1234, 2026, 1000, false, LocalDate.now().minusDays(8));
        MembershipPayment withinDeadline = new MembershipPayment(2341, 2026, 1600, false, LocalDate.now().minusDays(7));
        MembershipPayment paid = new MembershipPayment(3244, 2026, 1600, true, LocalDate.now().minusDays(10));
        membershipPayments.add(overdue);
        membershipPayments.add(withinDeadline);
        membershipPayments.add(paid);

        membershipFeeService.loadMembershipPayments(membershipPayments);
        //Act
        List<MembershipPayment> result = membershipFeeService.getOverduePayments(2026);

        //Assert
        assertEquals(1, result.size());
        assertEquals(1234, result.get(0).getMemberNumber());
    }
}
