import Disciplines.*;
import Membership.MembershipPayment;
import User_And_Member.*;
import Messages.Message;
import Messages.MessageService;
import Messages.MessageType;
import java.util.ArrayList;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ConsoleUI {
    Backend backend;

    public ConsoleUI(Backend backend) {
        this.backend = backend;
    }

    public void start() throws IOException {
        boolean running = true;

        while (running) {
            showStartMenu();
            try {
                int choice = Integer.parseInt(IO.readln("Choose a option, to continue: "));
                switch (choice) {
                    case 1 -> login();
                    case 2 -> {
                        backend.saveAll();
                        running = false;
                    }
                    default -> invalidInput();
                }
            } catch (NumberFormatException nfe) {
                invalidInput();
            }
        }
    }

    private void showStartMenu() {
        IO.println("""
                --- Welcome! ---
                1. | Log in
                2. | Exit
                """);
    }

    public void login() {
        IO.println();
        int count = 0;
        boolean running = true;
        IO.println("--- Login Page ---");
        String email = IO.readln("Input Email: ");


        while (running) {
            String password = IO.readln("Input Password: ");
            printSeparator();
            switch (backend.login(email, password)) {
                case "LOCKED" -> {
                    IO.println("""
                            Your password has been locked
                            Please contact the administrator as soon as possible
                            """);
                    running = false;
                }
                case "WRONGPASSWORD" -> {
                    count++;
                    if (count >= 3) {
                        backend.lockPassword(email);
                        IO.println("""
                                Your password has been locked
                                Please contact the administrator as soon as possible
                                """);
                        running = false;
                    } else {
                        IO.println("Wrong password, please try again");
                    }
                }
                case "WRONGEMAIL" -> {
                    IO.println("Please enter a valid email address");
                    running = false;
                }
                case "INACTIVE" -> {
                    IO.println("Member is inactive due to missing payment");
                    running = false;
                }
                default -> running = false;
            }
        }
    }


    //adminRun
    public int adminInput() {
        IO.println("""
                --- Admin Menu ---
                1. Create new member.
                2. Edit existing member.
                3. Inactivate member.
                4. Activate member
                5. Inbox
                6. Send message
                7. Go back
                """);
        return inputInt();
    }

    public void adminRun(String email, String password) {
        boolean running = true;

        while (running) {
            switch (adminInput()) {
                case 1 -> createMember(email, password);
                case 2 -> editMember();
                case 3 -> inactivateMember();
                case 4 -> activateMember();
                case 5 -> showInbox(MessageService.ADMIN_INBOX);
                case 6 -> sendMessages(email, MessageService.TREASURER_INBOX);
                case 7 -> running = false;
                default -> invalidInput();
            }
        }
    }

    public void createMember(String email, String password) {
        String firstName = firstName();
        backend.createMember(email, password, firstName, lastName(), email(), password(), birthday(), memberType());
        IO.println(firstName + " added to the club");
    }

    public void editMember() {
        IO.println("--- Members ---");
        backend.printMembers();
        int memberNumber = inputMemberNumber();
        boolean running = true;

        Member member = backend.printMember(memberNumber);
        if (member == null) {
            IO.println("Member not found");
            return;
        }

        while (running) {
            IO.println(String.format("""
                    1. First name: %s
                    2. Last name: %s
                    3. Email: %s
                    4. Member type: %s
                    5. Change password
                    6. End
                    """, member.getName(), member.getLastName(), member.getEmail(), member.getMemberType()));
            int choice = inputInt();
            EditMember editChoice = null;
            switch (choice) {
                case 1 -> editChoice = EditMember.FIRSTNAME;
                case 2 -> editChoice = EditMember.LASTNAME;
                case 3 -> editChoice = EditMember.EMAIL;
                case 4 -> editChoice = EditMember.MEMBER_TYPE;
                case 5 -> editChoice = EditMember.PASSWORD;
                case 6 -> running = false;
                default -> invalidInput();
            }
            if (editChoice != null) {
                backend.editMember(memberNumber, editChoice);
            }
        }
    }

    public void inactivateMember() {
        backend.printMembers();
        int memberNumber = inputMemberNumber();
        Member member = backend.printMember(memberNumber);

        if (member == null) {
            IO.println("Member not found");
            return;
        }

        IO.println("Inactivated \n" + member);
        backend.inactivateMember(memberNumber);
    }

    public void activateMember() {
        if (!backend.printInactiveMembers()) {
            return;
        }
        int memberNumber = inputMemberNumber();
        Member member = backend.printMember(memberNumber);

        if (member == null) {
            IO.println("Member not found");
            return;
        }
        IO.println("Activated \n" + member);
        backend.activateMember(memberNumber);
    }


    //trainerRun
    public int trainermenu() {
        IO.println("""
                --- Trainer Menu ---
                1. View Times
                2. Update member status
                3. Create normal Training-time
                4. Create Competition / Result time
                5. Go back
                """);
        return inputInt();
    }

    public void trainerRun(String email, String password) {
        boolean running = true;

        while (running) {
            switch (trainermenu()) {
                case 1 -> whichTimes();
                case 2 -> {
                    backend.printMembers();
                    int userInput = inputMemberNumber();
                    if (backend.printMember(userInput) == null) {
                        IO.println("Member not found.");
                        break;
                    }
                    String status = IO.readln("Set competitor status (true/false): ").trim();
                    if (status.equalsIgnoreCase("true") || status.equalsIgnoreCase("false")) {
                        backend.changeCompetitorStatus(email, password, userInput, Boolean.parseBoolean(status));
                    } else {
                        invalidInput();
                    }
                }
                case 3 -> createResult(email, password);

                case 4 -> {
                    IO.println("""
                            --- Competitions ---
                            1. Add result to existing competition
                            2. Create new competition
                            3. Go back
                            """);

                    switch (inputInt()) {
                        case 1 -> {
                            if (backend.printCompetitions()) {
                                createCompResult(email, password);
                            }
                        }

                        case 2 -> {
                            String arrangement = IO.readln("Arrangement name: ");
                            String location = IO.readln("Location: ");
                            LocalDate date = createResultDate();

                            backend.createCompetition(email, password, arrangement, location, date);

                            IO.println("Competition created successfully.");
                        }

                        case 3 -> {
                            // Return to the trainer menu.
                        }
                        default -> invalidInput();
                    }
                }
                case 5 -> running = false;
                default -> invalidInput();
            }
        }
    }

    public void whichTimes() {
        IO.println("""
                1. Normal exercises
                2. Competition times
                """);
        int choice = inputInt();
        if (choice != 1 && choice != 2) {
            invalidInput();
            return;
        }

        Age chosenAge = printChooseMemberAgeGroup();
        Disciplines discipline = chooseDisciplines();
        if (chosenAge == null || discipline == null) {
            return;
        }

        if (choice == 1) {
            ArrayList<Result> results = backend.viewTimes(chosenAge, discipline);
            printResults(results);
            sortResultsMenu(results);
        } else {
            // Stævnenavn og lokation vises ved den almindelige resultatvisning.
            backend.printCompetitionTimes(chosenAge, discipline);
            ArrayList<Result> results = backend.viewCompTimes(chosenAge, discipline);
            sortResultsMenu(results);
        }
    }

    public void sortResultsMenu(ArrayList<Result> results) {
        if (results == null || results.isEmpty()) {
            return;
        }

        boolean sorting = true;
        while (sorting) {
            IO.println("""
                    --- Sort results ---
                    1. Quickest times
                    2. Newest date
                    3. Go back
                    """);
            switch (inputInt()) {
                case 1 -> printResults(backend.resultsSortedByMinutes(results));
                case 2 -> printResults(backend.resultsSortedByDate(results));
                case 3 -> sorting = false;
                default -> invalidInput();
            }
        }
    }

    public void createResult(String email, String password) {
        backend.printMembers();
        int memberNumber = inputMemberNumber();
        if (backend.printMember(memberNumber) == null) {
            IO.println("Member not found.");
            return;
        }
        Disciplines discipline = chooseDisciplines();
        if (discipline == null) return;
        backend.createResult(email, password, discipline, inputTimes(1), inputTimes(2), inputTimes(3), createResultDate(), memberNumber);
    }

    public void createCompResult(String email, String password) {
        int competitionID = Integer.parseInt(IO.readln("Input chosen competition ID: "));
        int memberNumber = inputMemberNumber();
        if (backend.printMember(memberNumber) == null) {
            IO.println("Member not found.");
            return;
        }
        Disciplines discipline = chooseDisciplines();
        if (discipline == null) return;
        backend.createCompResult(email, password, discipline, competitionID, inputTimes(1), inputTimes(2), inputTimes(3), memberNumber);
    }

    public int inputTimes(int i) {
        switch (i) {
            case 1 -> {
                return Integer.parseInt(IO.readln("Input amount of hours: "));
            }
            case 2 -> {
                return Integer.parseInt(IO.readln("Input amount of minutes: "));
            }
            case 3 -> {
                return Integer.parseInt(IO.readln("Input amount of seconds: "));
            }
        }
        return 0;
    }

    public LocalDate createResultDate() {
        LocalDate resultDate = null;

        while (resultDate == null) {
            try {
                resultDate = LocalDate.parse(IO.readln("Input date: YYYY-MM-DD "));
            } catch (DateTimeParseException dtpe) {
                invalidInput();
            }
        }
        return resultDate;
    }

    public Age printChooseMemberAgeGroup() {
        IO.println("""
                1. Under 18.
                2. Over 18.
                """);
        switch (inputInt()) {
            case 1 -> {
                return Age.UNDER_AGE;
            }
            case 2 -> {
                return Age.ADULT_AGE;
            }
            default -> invalidInput();
        }
        return null;
    }

    public Disciplines chooseDisciplines() {
        IO.println("""
                1. Backcrawl
                2. Breast Swimming
                3. Butterfly
                4. Crawl
                """);

        switch (inputInt()) {
            case 1 -> {
                return Disciplines.BACKCRAWL;
            }
            case 2 -> {
                return Disciplines.BREASTSWIMMING;
            }
            case 3 -> {
                return Disciplines.BUTTERFLY;
            }
            case 4 -> {
                return Disciplines.CRAWL;
            }
            default -> invalidInput();
        }
        return null;
    }

    //treasurerRun
    public int treasurerInput() {
        IO.println("""
                --- Treasurer Menu ---
                1. View total expected income
                2. View paid income
                3. View unpaid income
                4. View members with unpaid membership
                5. view members with paid membership
                6. View members in arrears
                7. Register membership payment
                8. Create payments for all members
                9. Inbox
                10. Send message
                11. Go Back
                """);

        return inputInt();
    }

    public void treasurerRun() {
        boolean running = true;

        while (running) {
            switch (treasurerInput()) {
                case 1 -> IO.println(
                        "Expected income: " + backend.calculateTotalExpectedIncome() + " kr."
                );
                case 2 -> {
                    int year = inputYear();
                    IO.println("Paid income: " + backend.calculateTotalPaidIncome(year) + " kr.");
                }
                case 3 -> {
                    int year = inputYear();
                    IO.println("Unpaid income: " + backend.calculateTotalUnpaidIncome(year) + " kr.");
                }
                case 4 -> {
                    int year = inputYear();
                    backend.printMembersWithUnpaidMembership(year);
                }
                case 5 -> {
                    int year = inputYear();
                    backend.printMembersWithPaidMembership(year);
                }
                case 6 -> {
                    int year = inputYear();
                    backend.printMembersWithOverduePayments(year);
                }
                case 7 -> {
                    int memberNumber = inputMemberNumber();
                    int year = inputYear();

                    if (backend.registerMembershipPayment(memberNumber, year)) {
                        IO.println("Payment registered.");
                    } else {
                        IO.println("No unpaid membership payment found for this member and year.");
                    }
                }
                case 8 -> {
                    int year = inputYear();
                    int created = backend.createPaymentsForAllMembers(year);
                    IO.println(created + " payments created.");
                }
                case 9 -> showInbox(MessageService.TREASURER_INBOX);
                case 10 -> sendMessages(MessageService.TREASURER_INBOX, MessageService.ADMIN_INBOX);
                case 11 -> running = false;
                default -> invalidInput();
            }
            IO.println();
        }
    }

    //memberRun
    public int memberMenu(Member member) {
        IO.println(String.format("""
                --- Hello %s ---
                1. View Results
                2. Membership
                3. Go back
                """, member.getName()));
        return inputInt();
    }

    public int membershipMenu() {
        IO.println("""
                --- Membership ---
                1. Pay Membership Fee
                2. View Membership Receipt
                3. Go back
                """);

        return inputInt();
    }

    public void memberRun(Member member) {
        boolean running = true;
        backend.printUnpaidMembershipFee(member);
        while (running) {
            switch (memberMenu(member)) {
                case 1 -> {
                    if (backend.isMemberOverdue(member)) {
                        IO.println("""
                                ----------------------------------------
                                ACCESS DENIED
                                
                                Your membership payment is overdue.
                                Please pay your membership fee to view results.
                                ----------------------------------------
                                """);
                    } else {
                        IO.println("""
                                1. Training times
                                2. Competition times
                                """);
                        int choice = inputInt();
                        switch (choice) {
                            case 1 -> printResults(backend.viewMembertimes(chooseDisciplines(), member));
                            case 2 -> backend.printMemberCompetitionTimes(chooseDisciplines(), member);
                            default -> IO.println("Invalid input.");
                        }
                    }
                }
                case 2 -> {
                    boolean membershipRunning = true;

                    while (membershipRunning) {
                        switch (membershipMenu()) {
                            case 1 -> payMembershipFee(member);
                            case 2 -> {
                                int year = LocalDate.now().getYear();
                                MembershipPayment payment =
                                        backend.getMembershipPayment(member.getMemberNumber(), year);

                                if (payment != null && payment.isPaid()) {
                                    printMembershipReceipt(member, year);
                                } else {
                                    IO.println("No paid membership found for the current year.");
                                }
                            }
                            case 3 -> membershipRunning = false;
                            default -> invalidInput();
                        }
                    }
                }
                case 3 -> running = false;
                default -> invalidInput();
            }
        }
    }

    public String firstName() {
        return IO.readln("Input first name: ");
    }

    public String lastName() {
        return IO.readln("Input last name: ");
    }

    public String email() {
        return IO.readln("Input Email: ");
    }

    public String password() {
        return IO.readln("Input new password: ");
    }

    public LocalDate birthday() {
        LocalDate birthday = null;

        while (birthday == null) {
            try {
                birthday = LocalDate.parse(IO.readln("Input birthday: YYYY-MM-DD "));
            } catch (DateTimeParseException dtpe) {
                invalidInput();
            }
        }
        return birthday;
    }

    public MemberType memberType() {
        MemberType type = null;

        while (type == null) {
            try {
                type = MemberType.valueOf(IO.readln("Input member type (EXERCISER/COMPETITOR/PASSIVE): ").trim().toUpperCase());
            } catch (IllegalArgumentException iae) {
                invalidInput();
            }
        }
        return type;
    }


    public void printMembershipReceipt(Member member, int year) {
        MembershipPayment payment = backend.getMembershipPayment(member.getMemberNumber(), year);

        if (payment != null && payment.isPaid()) {
            IO.println("""
                    --- Membership Receipt ---
                    Name: %s %s
                    Member number: %d
                    Year: %d
                    Amount: %d kr.
                    --------------------------
                    """.formatted(
                    member.getName(),
                    member.getLastName(),
                    member.getMemberNumber(),
                    payment.getYear(),
                    payment.getAmount()
            ));
        }
    }

    public void payMembershipFee(Member member) {
        int year = LocalDate.now().getYear();

        MembershipPayment payment = backend.getMembershipPayment(member.getMemberNumber(), year);

        if (payment != null && payment.isPaid()) {
            IO.println("Your membership fee has already been paid.");
            return;
        }
        int amount = backend.calculateMembershipFee(member);

        IO.println("Your membership fee is: " + amount + " kr.");
        String confirmation = IO.readln("Do you want to pay? (yes/no)");

        if (confirmation.equalsIgnoreCase("Yes")) {
            boolean paid = backend.payMembershipFee(member, year);

            if (paid) {
                IO.println("Payment successfull.");
                printMembershipReceipt(member, year);
            } else {
                IO.println("Payment could not be completed.");
            }
        } else {
            IO.println("Payment cancelled.");
        }
    }

    public void showInbox(String email) {
        List<Message> messages = backend.getMessagesForUser(email);

        if (messages.isEmpty()) {
            IO.println("Your inbox is empty");
            return;
        }

        for (Message message : messages) {
            IO.println("""
                    -------------------------
                    Message ID: %d
                    From: %s
                    Type: %s
                    Date: %s
                    Status: %s
                    Message: %s
                    -------------------------
                    """.formatted(
                    message.getMessageId(),
                    message.getSenderEmail(),
                    message.getMessageType(),
                    message.getCreatedAt(),
                    message.isRead() ? "Read" : "Unread",
                    message.getContent()
            ));

            if (!message.isRead()) {
                backend.markMessagesAsRead(message.getMessageId());
            }
        }
    }

    public void sendMessages(String senderEmail, String receiverEmail) {
        String content = IO.readln("Write your message: ").trim();
        if (content.isEmpty()) {
            IO.println("Message cannot be empty.");
            return;
        }
        backend.sendMessages(senderEmail, receiverEmail, MessageType.GENERAL_MESSAGE, content);
        IO.println("Message sent.");
    }

    public void printResults(List<Result> results) {
        if (results == null || results.isEmpty()) {
            IO.println("No results found.");
            return;
        }

        for (Result result : results) {
            IO.println(result);
        }
    }

    //inputs
    private int inputYear() {
        while (true) {
            try {
                int year = Integer.parseInt(IO.readln("Input year: "));

                if (year > 0) {
                    return year;
                }

                IO.println("Year must be higher than 0.");
            } catch (NumberFormatException e) {
                IO.println("Invalid input. Please enter a valid year.");
            }
        }
    }

    private int inputMemberNumber() {
        while (true) {
            try {
                int memberNumber = Integer.parseInt(IO.readln("Input member number: "));

                if (memberNumber > 0) {
                    return memberNumber;
                }

                IO.println("Member number must be higher than 0.");
            } catch (NumberFormatException e) {
                IO.println("Invalid input. Please enter a valid member number.");
            }
        }
    }

    public int inputInt() {
        while (true) {
            try {
                return Integer.parseInt(IO.readln("Input: "));
            } catch (NumberFormatException nfe) {
                IO.println("Invalid input. Please input number.");
            }
        }
    }

    public void invalidInput() {
        IO.println("Invalid input.");
    }

    public void printSeparator() {
        IO.println("-------------------------------------------------------------------------------------------------");
    }
}
