import Competition.*;
import Disciplines.*;
import CSV.CSVMapper;
import CSV.FileHandler;
import Membership.MembershipFeeService;
import Membership.MembershipPayment;
import User_And_Member.*;
import Messages.Message;
import Messages.MessageService;
import Messages.MessageType;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Backend {
    List<User> users = new ArrayList<>();
    private final List<Result> trainingResults = new ArrayList<>();
    private final List<Competition> competitions = new ArrayList<>();
    private final FileHandler fileHandler;

    ConsoleUI ui;
    private final MembershipFeeService membershipFeeService = new MembershipFeeService();
    private final MessageService messageService;

    public Backend() throws IOException {

        CSVMapper csvMapper = new CSVMapper();
        this.fileHandler = new FileHandler(csvMapper);
        this.messageService = new MessageService(fileHandler);
        loadUsers();
        loadTrainingResults();
        loadCompetitions();
        loadMembershipPayments();
    }

    public void setUI(ConsoleUI newUi) {
        ui = newUi;
    }

    public String login(String email, String password) throws IOException {
        for (User user : users) {
            if (user instanceof Administrator) {
                if (user.getEmail().equalsIgnoreCase(email)) {
                    if(user.getPassword().equalsIgnoreCase(password) && isPasswordLocked(user)) {
                        ui.adminRun(email, password);
                        return "Lykkedes";
                    } else  if (user.getPassword().equalsIgnoreCase(password) && isPasswordLocked(user)){
                        return "LOCKED";
                    } else {
                        return "WRONGPASSWORD";
                    }
                }
            } else if (user instanceof Trainer) {
                if (user.getEmail().equalsIgnoreCase(email)) {
                    if(user.getPassword().equalsIgnoreCase(password)) {
                        ui.trainerRun(email, password);
                        return "Lykkedes";
                    } else  if (user.getPassword().equalsIgnoreCase(password) && isPasswordLocked(user)){
                        return "LOCKED";
                    } else {
                        return "WRONGPASSWORD";
                    }
                }
            } else if (user instanceof Treasurer) {
                if (user.getEmail().equalsIgnoreCase(email)) {
                    if(user.getPassword().equalsIgnoreCase(password)) {
                        ui.treasurerRun();
                        return "Lykkedes";
                    } else  if (user.getPassword().equals(password) && isPasswordLocked(user)){
                        return "LOCKED";
                    } else {
                        return "WRONGPASSWORD";
                    }
                }
            } else if (user instanceof Member) {
                if (user.getEmail().equalsIgnoreCase(email)) {
                    if(user.getPassword().equalsIgnoreCase(password)) {
                        ui.memberRun((Member)user, email);
                        return "Lykkedes";
                    } else  if (user.getPassword().equalsIgnoreCase(password) && isPasswordLocked(user)){
                        return "LOCKED";
                    } else {
                        return "WRONGPASSWORD";
                    }
                }
            }
        }
        return "WRONGEMAIL";
    }

    public void createMember(String adminEmail, String adminPassword, String firstName, String lastName, String email, String password, LocalDate birthday, MemberType memberType) throws IOException {
        Administrator administrator = new Administrator(adminEmail, adminPassword, LockedPassword.UNLOCKED_PASSWORD);
        Member member = administrator.createNewMember(users, firstName, lastName, email, password, birthday, memberType, LockedPassword.UNLOCKED_PASSWORD);
        users.add(member);
    }

    public void editMember(int memberNumber, EditMember editChoice) {
        for (User user : users) {
            if (user instanceof Member member) {
                if (member.getMemberNumber() == memberNumber) {
                    if (editChoice == EditMember.FIRSTNAME) {
                        member.setName(ui.firstName());
                    } else if (editChoice == EditMember.LASTNAME) {
                        member.setLastName(ui.lastName());
                    } else if (editChoice == EditMember.EMAIL) {
                        member.setEmail(ui.email());
                    } else if (editChoice == EditMember.MEMBER_TYPE) {
                        MemberType newType = ui.memberType();
                        if (newType == MemberType.COMPETITOR) {
                            IO.println("User not allowed to edit competitors");
                            return;
                        }
                        member.setMemberType(newType);
                    }
                    member.setMemberType(newType);
                } else if (editChoice == EditMember.PASSWORD) {
                    member.setPassword(ui.password());
                }
            }
        }
    }

    public void removeMember(int memberNumber) {
        for (User user : users) {
            if (user instanceof Member member) {
                if (member.getMemberNumber() == memberNumber) {
                    users.remove(member);
                }
            }
        }
    }

    public ArrayList<Result> viewTimes(Age chosenAge, Disciplines input) {
        ArrayList<Result> backCrawl = new ArrayList<>();
        ArrayList<Result> breastSwimming = new ArrayList<>();
        ArrayList<Result> butterfly = new ArrayList<>();
        ArrayList<Result> crawl = new ArrayList<>();

        if (trainingResults.isEmpty()) {
            return null;
        }
        for (Result result : trainingResults) {
            switch (chosenAge) {
                case UNDER_AGE -> {
                    if (getAge(result.getMemberNumber()) < 18) {
                        switch (result.getDiscipline()) {
                            case BACKCRAWL -> {
                                backCrawl.add(result);
                            }
                            case BREASTSWIMMING -> {
                                breastSwimming.add(result);
                            }
                            case BUTTERFLY -> {
                                butterfly.add(result);
                            }
                            case CRAWL -> {
                                crawl.add(result);
                            }
                        }
                    }
                }
                case ADULT_AGE -> {
                    if (getAge(result.getMemberNumber()) >= 18) {
                        switch (result.getDiscipline()) {
                            case BACKCRAWL -> {
                                backCrawl.add(result);
                            }
                            case BREASTSWIMMING -> {
                                breastSwimming.add(result);
                            }
                            case BUTTERFLY -> {
                                butterfly.add(result);
                            }
                            case CRAWL -> {
                                crawl.add(result);
                            }
                        }
                    }
                }
            }
            switch (input) {
                case BACKCRAWL -> {
                    return backCrawl;
                }
                case BREASTSWIMMING -> {
                    return breastSwimming;
                }
                case BUTTERFLY -> {
                    return butterfly;
                }
                case CRAWL -> {
                    return crawl;
                }
            }
        }
        return null;
    }

    public ArrayList<Result> viewCompTimes(Age chosenAge, Disciplines input) {
        ArrayList<Result> backCrawl = new ArrayList<>();
        ArrayList<Result> breastSwimming = new ArrayList<>();
        ArrayList<Result> butterfly = new ArrayList<>();
        ArrayList<Result> crawl = new ArrayList<>();

        if (competitions.isEmpty()) {
            return null;
        }
        for (int i = 0; i < competitions.size(); i++) {
            for (Result result : competitions.get(i).getResults()) {
                switch (chosenAge) {
                    case UNDER_AGE -> {
                        if (getAge(result.getMemberNumber()) < 18) {
                            switch (result.getDiscipline()) {
                                case BACKCRAWL -> {
                                    backCrawl.add(result);
                                }
                                case BREASTSWIMMING -> {
                                    breastSwimming.add(result);
                                }
                                case BUTTERFLY -> {
                                    butterfly.add(result);
                                }
                                case CRAWL -> {
                                    crawl.add(result);
                                }
                            }
                        }
                    }
                    case ADULT_AGE -> {
                        if (getAge(result.getMemberNumber()) >= 18) {
                            switch (result.getDiscipline()) {
                                case BACKCRAWL -> {
                                    backCrawl.add(result);
                                }
                                case BREASTSWIMMING -> {
                                    breastSwimming.add(result);
                                }
                                case BUTTERFLY -> {
                                    butterfly.add(result);
                                }
                                case CRAWL -> {
                                    crawl.add(result);
                                }
                            }
                        }
                    }
                }
            }
        }
        switch (input) {
            case BACKCRAWL -> {
                return backCrawl;
            }
            case BREASTSWIMMING -> {
                return breastSwimming;
            }
            case BUTTERFLY -> {
                return butterfly;
            }
            case CRAWL -> {
                return crawl;
            }
        }
        return null;
    }

    public void createResult(String trainerEmail, String trainerPassword, Disciplines disciplines, int resultHour, int resultMinute, int resultSecond, LocalDate resultDate, int memberNumber){
        Trainer trainer = new Trainer(trainerEmail, trainerPassword, LockedPassword.UNLOCKED_PASSWORD);
        Result result = trainer.createResult(disciplines, resultHour, resultMinute, resultSecond, resultDate, memberNumber);
        trainingResults.add(result);
    }

    public void createCompetition(String trainerEmail, String trainerPassword, String arrangement, String location, LocalDate date) {
        Trainer trainer = new Trainer(trainerEmail, trainerPassword, LockedPassword.UNLOCKED_PASSWORD);
        Competition competition = trainer.createCompetition(competitions, arrangement, location, date);
        competitions.add(competition);
    }

    public void createCompResult(String trainerEmail, String trainerPassword, Disciplines disciplines, int competitionID, int resultHour, int resultMinute, int resultSecond, LocalDate resultDate, int memberNumber){
        Trainer trainer = new Trainer(trainerEmail, trainerPassword, LockedPassword.UNLOCKED_PASSWORD);
        Result result = trainer.createResult(disciplines, resultHour, resultMinute, resultSecond, resultDate, memberNumber);
        for (Competition competition : competitions) {
            if (competition.getCompetitionID() == competitionID) {
                competition.getResults().add(result);
            }
        }
    }

    public ArrayList<Result> viewMembertimes(int choice, Disciplines input, Member member) {
        ArrayList<Result> backCrawl = new ArrayList<>();
        ArrayList<Result> breastSwimming = new ArrayList<>();
        ArrayList<Result> butterfly = new ArrayList<>();
        ArrayList<Result> crawl = new ArrayList<>();

        if (trainingResults.isEmpty() || competitions.isEmpty()) {
            return null;
        }

        int memberNumber = member.getMemberNumber();

        switch (choice) {
            case 1 -> {
                for (Result result : trainingResults) {
                    if (memberNumber == result.getMemberNumber()) {
                        switch (result.getDiscipline()) {
                            case BACKCRAWL -> {
                                backCrawl.add(result);
                            }
                            case BREASTSWIMMING -> {
                                breastSwimming.add(result);
                            }
                            case BUTTERFLY -> {
                                butterfly.add(result);
                            }
                            case CRAWL -> {
                                crawl.add(result);
                            }
                        }
                    }
                }
            }
            case 2 -> {
                for (int i = 0; i < competitions.size(); i++) {
                    for (Result result : competitions.get(i).getResults()) {
                        if (memberNumber == result.getMemberNumber()) {
                            switch (result.getDiscipline()) {
                                case BACKCRAWL -> {
                                    backCrawl.add(result);
                                }
                                case BREASTSWIMMING -> {
                                    breastSwimming.add(result);
                                }
                                case BUTTERFLY -> {
                                    butterfly.add(result);
                                }
                                case CRAWL -> {
                                    crawl.add(result);
                                }
                            }
                        }
                    }
                }


                switch (input) {
                    case BACKCRAWL -> {
                        return backCrawl;
                    }
                    case BREASTSWIMMING -> {
                        return breastSwimming;
                    }
                    case BUTTERFLY -> {
                        return butterfly;
                    }
                    case CRAWL -> {
                        return crawl;
                    }
                }
            }
        }
        return null;
    }




    public void changeCompetitorStatus(String email, String password, int memberNumber, boolean choice){
        Trainer trainer = new Trainer(email, password, LockedPassword.UNLOCKED_PASSWORD);
        trainer.changeCompetitorStatus(printMember(memberNumber), choice);
    }

    public void printMembers() {
        for (User user : users) {
            if (user instanceof Member member) {
                IO.println(member);
            }
        }
    }

    public Member printMember(int memberNumber) {
        for (User user : users) {
            if (user instanceof Member member) {
                if (member.getMemberNumber() == memberNumber) {
                    return member;
                }
            }
        }
        return null;
    }

    public void printCompetitions() {
        for (Competition competition : competitions) {
            if (!competitions.isEmpty()) {
                ui.printCompetitions(competition);
            }
        }
    }

    public int getAge(int memberNumber) {
        return printMember(memberNumber).getAge();
    }

    public int calculateTotalExpectedIncome() {
        return membershipFeeService.calculateTotalExpectedIncome(users);
    }

    public int createPaymentsForAllMembers(int year) {
        return membershipFeeService.createPaymentsForAllMembers(users, year);
    }

    public int calculateTotalPaidIncome(int year) {
        return membershipFeeService.calculateTotalPaidIncome(year);
    }

    public int calculateTotalUnpaidIncome(int year) {
        return membershipFeeService.calculateTotalUnpaidIncome(year);
    }

    public boolean registerMembershipPayment(int memberNumber, int year) {
        return membershipFeeService.registerPayment(memberNumber, year);
    }

    public void printMembersWithUnpaidMembership(int year) {
        List<MembershipPayment> unpaidPayments = membershipFeeService.getUnpaidPayments(year);

        for (MembershipPayment payment : unpaidPayments) {
            Member member = printMember(payment.getMemberNumber());

            if (member != null) {
                IO.println(member);
                IO.println("Payment year: " + payment.getYear());
                IO.println("Amount: " + payment.getAmount() + " kr.");
                IO.println("Status: Unpaid");
                IO.println("--------------------");
            }
        }
    }

    public void printMembersWithPaidMembership(int year) {
        List<MembershipPayment> paidPayments = membershipFeeService.getPaidPayments(year);

        for (MembershipPayment payment : paidPayments) {
            Member member = printMember(payment.getMemberNumber());

            if (member != null) {
                IO.println(member);
                IO.println("Payment year: " + payment.getYear());
                IO.println("Amount: " + payment.getAmount() + " kr.");
                IO.println("Status: Paid");
                IO.println("--------------------");
            }
        }
    }

    public int calculateMembershipFee(Member member) {
        return membershipFeeService.calculateMembershipFee(member);
    }

    public boolean payMembershipFee(Member member, int year) {
        return membershipFeeService.payMembershipFee(member, year);
    }

    public MembershipPayment getMembershipPayment(int memberNumber, int year) {
        return membershipFeeService.getMembershipPayment(memberNumber, year);
    }

    public Boolean isPasswordLocked(User user){
        return user.getPasswordStatus() == LockedPassword.LOCKED_PASSWORD;
    }

    public void lockPassword(String email){
        for (User user: users){
            if (user.getEmail().equalsIgnoreCase(email)){
                    user.setPasswordStatus(LockedPassword.LOCKED_PASSWORD);
            }
        }
    }

    public boolean isJuniorResult(Result result) {
        Member member = printMember(result.getMemberNumber());
        if (member == null) {
            throw new IllegalArgumentException("Member not found");
        }
        return member.isJuniorAtDate(result.getResultDate());
    }

    public List<Result> getJuniorResults(List<Result> results) {
        List<Result> juniorResults = new ArrayList<>();
        for (Result result : results) {
            if (isJuniorResult(result)) {
                juniorResults.add(result);
            }
        }
        return juniorResults;
    }

    public List<Result> getSeniorResults(List<Result> results) {
        List<Result> seniorResults = new ArrayList<>();
        for (Result result : results) {
            if (!isJuniorResult(result)) {
                seniorResults.add(result);
            }
        }
        return seniorResults;
    }

    public List<CompetitionResult> getJuniorCompetitionResults(List<CompetitionResult> competitionResults) {
        List<CompetitionResult> juniorResults = new ArrayList<>();
        for (CompetitionResult competitionResult : competitionResults) {
            if (isJuniorResult(competitionResult.result())) {
                juniorResults.add(competitionResult);
            }
        }
        return juniorResults;
    }

    public List<CompetitionResult> getSeniorCompetitionResults(List<CompetitionResult> competitionResults) {
        List<CompetitionResult> seniorResults = new ArrayList<>();
        for (CompetitionResult competitionResult : competitionResults) {
            if (!isJuniorResult(competitionResult.result())) {
                seniorResults.add(competitionResult);
            }
        }
        return seniorResults;
    }

    public List<CompetitionResult> getAllCompetitionResults() {
        List<CompetitionResult> competitionResults = new ArrayList<>();
        for (Competition competition : competitions) {
            for (Result result : competition.getResults()) {
                competitionResults.add(new CompetitionResult(competition.getCompetitionID(), result));
            }
        }
        return competitionResults;
    }

    public void saveUsers() throws IOException {
        List<Administrator> administrators = new ArrayList<>();
        List<Member> members = new ArrayList<>();
        List<Trainer> trainers = new ArrayList<>();
        List<Treasurer> treasurers = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Administrator administrator) {
                administrators.add(administrator);
            }
            if (user instanceof Member member) {
                members.add(member);
            }
            if (user instanceof Trainer trainer) {
                trainers.add(trainer);
            }
            if (user instanceof Treasurer treasurer) {
                treasurers.add(treasurer);
            }
        }
        fileHandler.saveAdministrator(administrators, "src/CSV/Administrator.CSV");
        fileHandler.saveMembers(members, "src/CSV/Members.CSV");
        fileHandler.saveTrainers(trainers, "src/CSV/Trainers.CSV");
        fileHandler.saveTreasurers(treasurers, "src/CSV/Treasurers.CSV");
    }

    public void saveCompetitions() throws IOException {
        List<Competition> juniorCompetitions = new ArrayList<>();
        List<Competition> seniorCompetitions = new ArrayList<>();

        for (Competition competition : competitions) {
            boolean hasJunior = false;
            boolean hasSenior = false;
            for (Result result : competition.getResults()) {
                if (isJuniorResult(result)) {
                    hasJunior = true;
                } else {
                    hasSenior = true;
                }
            }
            if (hasJunior) {
                juniorCompetitions.add(competition);
            }
            if (hasSenior) {
                seniorCompetitions.add(competition);
            }
        }
        fileHandler.saveCompetitions(juniorCompetitions, "src/CSV/Competitions_U18.CSV");
        fileHandler.saveCompetitions(seniorCompetitions, "src/CSV/Competitions_O18.CSV");
    }

    public void saveTrainingResults(List<Result> results) throws IOException {
        List<Result> juniorResults = getJuniorResults(results);
        List<Result> seniorResults = getSeniorResults(results);

        fileHandler.saveResults(juniorResults, "src/CSV/TrainingResults_U18.CSV");
        fileHandler.saveResults(seniorResults, "src/CSV/TrainingResults_O18.CSV");
    }

    public void saveCompetitionResults(List<CompetitionResult> competitionResults) throws IOException {
        List<CompetitionResult> juniorResults = getJuniorCompetitionResults(competitionResults);
        List<CompetitionResult> seniorResults = getSeniorCompetitionResults(competitionResults);

        fileHandler.saveCompetitionResults(juniorResults, "src/CSV/CompetitionResults_U18.CSV");
        fileHandler.saveCompetitionResults(seniorResults, "src/CSV/CompetitionResults_O18.CSV");
    }

    public void saveAll() throws IOException {
        saveUsers();
        saveCompetitions();
        saveTrainingResults(trainingResults);
        saveCompetitionResults(getAllCompetitionResults());
        saveMembershipPayments();
        messageService.saveMessages();

    }

    public void loadUsers() throws IOException {
        users.clear();
        users.addAll(fileHandler.loadAdministrator("src/CSV/Administrator.CSV"));
        users.addAll(fileHandler.loadTrainers("src/CSV/Trainers.CSV"));
        users.addAll(fileHandler.loadTreasurers("src/CSV/Treasurers.CSV"));
        users.addAll(fileHandler.loadMembers("src/CSV/Members.CSV"));
    }

    public void loadTrainingResults() throws IOException {
        List<Result> juniorResults = fileHandler.loadResults("src/CSV/TrainingResults_U18.CSV");
        List<Result> seniorResults = fileHandler.loadResults("src/CSV/TrainingResults_O18.CSV");

        trainingResults.clear();

        trainingResults.addAll(juniorResults);
        trainingResults.addAll(seniorResults);
    }

    public void loadCompetitions() throws IOException {
        List<Competition> juniorCompetitions = fileHandler.loadCompetitionsWithResults("src/CSV/Competitions_U18.CSV", "src/CSV/CompetitionResults_U18.CSV");
        List<Competition> seniorCompetitions = fileHandler.loadCompetitionsWithResults("src/CSV/Competitions_O18.CSV", "src/CSV/CompetitionResults_O18.CSV");

        competitions.clear();
        competitions.addAll(juniorCompetitions);

        for (Competition senior : seniorCompetitions) { //løkken tjekker om der allerede er blevet tilføjet et stævne med samme id fra juniors
            Competition existingCompetition = null;

            for (Competition competition : competitions) {
                if (competition.getCompetitionID() == senior.getCompetitionID()) {
                    existingCompetition = competition;
                    break;
                }
            }

            if (existingCompetition != null) {
                existingCompetition.getResults().addAll(senior.getResults());
            } else {
                competitions.add(senior);
            }
        }
    }
    public void loadMembershipPayments() throws IOException {
        List<MembershipPayment> payments = fileHandler.loadMembershipPayment("src/CSV/MembershipPayments.CSV");
        membershipFeeService.loadMembershipPayments(payments);
    }

    public void saveMembershipPayments() throws IOException {
        fileHandler.saveMembershipPayments(membershipFeeService.getMembershipPayments(), "src/CSV/MembershipPayments.CSV");
    }

    public void sendMessages(String senderEmail, String receiverEmail, MessageType messageType, String content){
        messageService.sendMessages(senderEmail, receiverEmail, messageType, content);
    }

    public List<Message> getMessagesForUser(String email){
        return messageService.getMessagesForUser(email);
    }

    public void markMessagesAsRead(int messageId){
        messageService.markAsRead(messageId);

    }
}

