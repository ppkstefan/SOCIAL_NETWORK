package ui;

import domain.Friendship;
import domain.User;
import domain.exceptions.ValidationException;
import service.SocialNetworkService;

import java.util.List;
import java.util.Scanner;

public class Console {
    private SocialNetworkService service;
    private Scanner scanner;

    public Console(SocialNetworkService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    private void printMenu() {
        System.out.println("\n=== MENIU RETEA DE SOCIALIZARE ===");
        System.out.println("1. Adauga utilizator");
        System.out.println("2. Sterge utilizator");
        System.out.println("3. Afiseaza toti utilizatorii");
        System.out.println("4. Adauga prietenie (dupa nume)");
        System.out.println("5. Adauga prietenie (dupa ID)");
        System.out.println("6. Sterge prietenie");
        System.out.println("7. Afiseaza toate prieteniile");
        System.out.println("8. Afiseaza numarul de comunitati");
        System.out.println("9. Afiseaza cea mai sociabila comunitate");
        System.out.println("0. Iesire");
        System.out.print("Alegeti o optiune: ");
    }

    public void run() {
        while (true) {
            printMenu();
            String optiune = scanner.nextLine();

            try {
                switch (optiune) {
                    case "1":
                        handleAddUser();
                        break;
                    case "2":
                        handleRemoveUser();
                        break;
                    case "3":
                        handlePrintUsers();
                        break;
                    case "4":
                        handleAddFriendshipByName();
                        break;
                    case "5":
                        handleAddFriendshipById();
                        break;
                    case "6":
                        handleRemoveFriendship();
                        break;
                    case "7":
                        handlePrintFriendships();
                        break;
                    case "8":
                        System.out.println("Numarul de comunitati este: " + service.getNumberOfCommunities());
                        break;
                    case "9":
                        List<Long> community = service.getMostSociableCommunity();
                        System.out.println("Cea mai sociabila comunitate (ID-uri) este: " + community);
                        break;
                    case "0":
                        System.out.println("Iesire din aplicatie. O zi buna!");
                        return;
                    default:
                        System.out.println("Optiune invalida! Va rugam incercati din nou.");
                }
            } catch (ValidationException | IllegalArgumentException e) {
                // Aici prindem erorile de logica (ex: "Prietenia exista deja", "Nume invalid")
                System.out.println("Eroare de validare: " + e.getMessage());
            } catch (Exception e) {
                // Aici prindem erorile neasteptate (ex: format de numar gresit)
                System.out.println("Eroare sistem: " + e.getMessage());
            }
        }
    }

    private void handleAddUser() {
        System.out.print("Introduceti prenumele: ");
        String firstName = scanner.nextLine();
        System.out.print("Introduceti numele de familie: ");
        String lastName = scanner.nextLine();

        service.addUser(firstName, lastName);
        System.out.println("Utilizator adaugat cu succes!");
    }

    private void handleRemoveUser() {
        System.out.print("Introduceti ID-ul utilizatorului de sters: ");
        Long id = Long.parseLong(scanner.nextLine());

        service.removeUser(id);
        System.out.println("Utilizator sters cu succes!");
    }

    private void handleAddFriendshipByName() {
        System.out.print("Prenume primul utilizator: ");
        String fn1 = scanner.nextLine();
        System.out.print("Nume primul utilizator: ");
        String ln1 = scanner.nextLine();
        System.out.print("Prenume al doilea utilizator: ");
        String fn2 = scanner.nextLine();
        System.out.print("Nume al doilea utilizator: ");
        String ln2 = scanner.nextLine();

        service.addFriendshipByName(fn1, ln1, fn2, ln2);
        System.out.println("Prietenie adaugata cu succes!");
    }

    private void handleAddFriendshipById() {
        System.out.print("ID-ul primului utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID-ul celui de-al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine());

        service.addFriendship(id1, id2);
        System.out.println("Prietenie adaugata cu succes!");
    }

    private void handleRemoveFriendship() {
        System.out.print("ID-ul primului utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID-ul celui de-al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine());

        service.removeFriendship(id1, id2);
        System.out.println("Prietenie stearsa cu succes!");
    }

    private void handlePrintUsers() {
        System.out.println("\n--- Lista Utilizatori ---");
        for (User u : service.getAllUsers()) {
            System.out.println(u);
        }
    }

    private void handlePrintFriendships() {
        System.out.println("\n--- Lista Prietenii ---");
        for (Friendship f : service.getAllFriendships()) {
            System.out.println(f);
        }
    }
}