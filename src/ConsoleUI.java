import Competition.Competition;
import Disciplines.Disciplines;
import Membership.MembershipPayment;
import User_And_Member.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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

    public void login() throws IOException {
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
                5. Go back
                """);
        return inputInt("Input: ");
    }

    public void adminRun(String email, String password) throws IOException {
        boolean running = true;

        while (running) {
            switch (adminInput()) {
                case 1 -> createMember(email, password);
                case 2 -> editMember();
                case 3 -> inactivateMember();
                case 4 -> activateMember();
                case 5 -> running = false;
                default -> invalidInput();
            }
        }
    }

    public void createMember(String email, String password) throws IOException {
        String firstName = firstName();
        backend.createMember(email, password, firstName, lastName(), email(), password(), birthday(), memberType());
        IO.println(firstName + " added to the club");
    }

    public void editMember() {
        IO.println("--- Members ---");
        backend.printMembers();
        int memberNumber = inputInt("Input member number: ");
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
                    5. Password: %s
                    6. End
                    """, member.getName(), member.getLastName(), member.getEmail(), member.getMemberType(), member.getPassword()));
            int choice = inputInt("Input: ");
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
        int memberNumber = inputInt("Input member number: ");
        Member member = backend.printMember(memberNumber);

        if (member == null) {
            IO.println("Member not found");
            return;
        }

        IO.println("Inactivated \n" + backend.printMember(memberNumber));
        backend.inactivateMember(memberNumber);
    }

    public void activateMember() {
        if (!backend.printInactiveMembers()) {
            return;
        }
        int memberNumber = inputInt("Input member number: ");
        Member member = backend.printMember(memberNumber);

        if (member == null) {
            IO.println("Member not found");
            return;
        }
        IO.println("Activted \n" + backend.printMember(memberNumber));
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
        return inputInt("Input: ");
    }

    public void trainerRun(String email, String password) {
        boolean running = true;

        while (running) {
            switch (trainermenu()) {
                case 1 -> whichTimes();
                case 2 -> {
                    backend.printMembers();
                    int userInput = inputInt("Input member number: ");
                    IO.println("Write true or false, to select or deselect competitor status");
                    try {
                        backend.changeCompetitorStatus(email, password, userInput, Boolean.parseBoolean(IO.readln("true/false ")));
                    } catch (NullPointerException npe) {
                        invalidInput();
                        return;
                    }
                }
                case 3 -> createResult(email, password);

                case 4 -> {
                    IO.println("""
                            1. View existing competitions...
                            2. Create competition
                            """);
                    switch (inputInt("Input: ")) {
                        case 1 -> {
                            IO.println("To create a new time in a given competition, input the competitionID");
                            backend.printCompetitions();
                            createCompResult(email, password);
                        }
                        case 2 ->
                                backend.createCompetition(email, password, IO.readln("Provide arrangement name: "), IO.readln("Provide location name: "), LocalDate.parse(IO.readln("Provide Date for competition: ")));
                    }

                }
                case 5 -> running = false;
                default -> invalidInput();
            }
        }
    }

    public void whichTimes() {
        IO.println("""
                1. Normal excercises
                2. Competition times
                """);
        int input = inputInt("Input: ");
        if (input == 1) {
            IO.println(backend.viewTimes(printChooseMemberAgeGroup(), chooseDisciplines()));
        } else if (input == 2) {
            IO.println(backend.viewCompTimes(printChooseMemberAgeGroup(), chooseDisciplines()));
        }
    }

    public void createResult(String email, String password) {
        int memberNumber = inputInt("Input member number: ");
        backend.createResult(email, password, chooseDisciplines(), inputTimes(1), inputTimes(2), inputTimes(3), createResultDate(), memberNumber);
    }

    public void createCompResult(String email, String password) {
        int competitionID = inputInt("Input Competition ID: ");
        int memberNumber = inputInt("Input member number: ");
        backend.createCompResult(email, password, chooseDisciplines(), competitionID, inputTimes(1), inputTimes(2), inputTimes(3), createResultDate(), memberNumber);
    }

    public int inputTimes(int i) {
        switch (i) {
            case 1 -> {
                return inputInt("Input amount of hours: ");
            }
            case 2 -> {
                return inputInt("Input amount of minutes: ");
            }
            case 3 -> {
                return inputInt("Input amount of seconds: ");
            }
        }
        return 0;
    }

    public LocalDate createResultDate() {
        return LocalDate.parse(IO.readln("Input Result Date in format (YYYY-MM-DD): "));
    }

    public void printCompetitions(Competition competition) {
        IO.println(competition);
    }

    public Age printChooseMemberAgeGroup() {
        IO.println("""
                1. Under 18.
                2. Over 18.
                """);
        switch (inputInt("Input: ")) {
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

        switch (inputInt("Input: ")) {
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
                6. Register membership payment
                7. Create payments for all members
                8. Go Back
                """);

        return inputInt("Input:");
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
                    int memberNumber = inputMemberNumber();
                    int year = inputYear();

                    if (backend.registerMembershipPayment(memberNumber, year)) {
                        IO.println("Payment registered.");
                    } else {
                        IO.println("No unpaid membership payment found for this member and year.");
                    }
                }
                case 7 -> {
                    int year = inputYear();
                    int created = backend.createPaymentsForAllMembers(year);
                    IO.println(created + " payments created.");
                }
                case 8 -> running = false;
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
        return inputInt("Input: ");
    }

    public int membershipMenu() {
        IO.println("""
                --- Membership ---
                1. Pay Membership Fee
                2. View Membership Receipt
                3. Go back
                """);

        return inputInt("Input: ");
    }

    public void memberRun(Member member, String email) {
        boolean running = true;
        while (running) {
            switch (memberMenu(member)) {
                case 1 -> {
                    IO.println("""
                            1. Training times
                            2. Competition times
                            """);
                    int choice = inputInt("Input: ");
                    IO.println(backend.viewMembertimes(choice, chooseDisciplines(), member));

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
        int amount = backend.calculateMembershipFee(member);

        IO.println("Your membership fee is: " + amount + " kr.");
        String confirmation = IO.readln("Do you want to pay? (yes/no)");

        if (confirmation.equalsIgnoreCase("Yes")) {
            boolean paid = backend.payMembershipFee(member, year);

            if (paid) {
                IO.println("Payment successfull");
                printMembershipReceipt(member, year);
            } else {
                IO.println("Membership fee has already been paid.");
            }
        } else {
            IO.println("Payment cancelled.");
        }
    }

    private int inputYear() {
        while (true) {
            try {
                int year = inputInt("Input year: ");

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
                int memberNumber = inputInt("Input member number: ");

                if (memberNumber > 0) {
                    return memberNumber;
                }

                IO.println("Member number must be greater than 0.");
            } catch (NumberFormatException e) {
                IO.println("Invalid input. Please enter a valid member number.");
            }
        }
    }

    public int inputInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(IO.readln(message));
            } catch (NumberFormatException nfe) {
                IO.println("Invalid input. Please input number.");
            }
        }
    }

    public void invalidInput() {
        IO.println("Invalid input.");
    }

        public void printSeparator () {
            IO.println("-------------------------------------------------------------------------------------------------");
        }
    }

