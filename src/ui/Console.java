package ui;

import domain.User;
import domain.exceptions.ValidationException;
import repository.RepositoryException;
import service.SocialNetworkService;
import util.paging.Page;
import util.paging.Pageable;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Console-based user interface for interacting with the social network application.
 */
public class Console {
    private final SocialNetworkService service;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Constructs a Console UI instance.
     *
     * @param service  the social network service handling business logic
     * @param pageSize the default number of elements displayed per page
     */
    public Console(SocialNetworkService service, int pageSize) {
        this.service = service;
        this.scanner = new Scanner(System.in);
        this.pageSize = pageSize;
    }

    /**
     * Prints the main application menu to standard output.
     */
    private void printMenu() {
        System.out.println("\n=== SOCIAL NETWORK MENU ===");
        System.out.println("1. Add user");
        System.out.println("2. Remove user");
        System.out.println("3. Show all users");
        System.out.println("4. Add friendship (by name)");
        System.out.println("5. Add friendship (by ID)");
        System.out.println("6. Remove friendship");
        System.out.println("7. Show all friendships");
        System.out.println("8. Show number of communities");
        System.out.println("9. Show most sociable community");
        System.out.println("10. Show users (paginated)");
        System.out.println("11. Show user's friends (paginated)");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    /**
     * Starts the main interactive command loop.
     */
    public void run() {
        while (true) {
            printMenu();
            String option = scanner.nextLine();

            try {
                switch (option) {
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
                        System.out.println("Number of communities: " + service.getNumberOfCommunities());
                        break;
                    case "9":
                        List<Long> community = service.getMostSociableCommunity();
                        System.out.println("Most sociable community (User IDs): " + community);
                        break;
                    case "10":
                        handlePaginatedUsers();
                        break;
                    case "11":
                        handlePaginatedFriends();
                        break;
                    case "0":
                        System.out.println("Exiting application. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option! Please try again.");
                }
            } catch (ValidationException | IllegalArgumentException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (RepositoryException e) {
                System.out.println("Storage / Database error: " + e.getMessage());
            }
        }
    }

    private void handleAddUser() {
        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        User savedUser = service.addUser(firstName, lastName);
        System.out.println("User added successfully! Generated ID: " + savedUser.getId());
    }

    private void handleRemoveUser() {
        System.out.print("Enter User ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine());

        service.removeUser(id);
        System.out.println("User deleted successfully!");
    }

    private void handleAddFriendshipByName() {
        System.out.print("First user's first name: ");
        String fn1 = scanner.nextLine();
        System.out.print("First user's last name: ");
        String ln1 = scanner.nextLine();
        System.out.print("Second user's first name: ");
        String fn2 = scanner.nextLine();
        System.out.print("Second user's last name: ");
        String ln2 = scanner.nextLine();

        service.addFriendshipByName(fn1, ln1, fn2, ln2);
        System.out.println("Friendship added successfully!");
    }

    private void handleAddFriendshipById() {
        System.out.print("First user ID: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("Second user ID: ");
        Long id2 = Long.parseLong(scanner.nextLine());

        service.addFriendship(id1, id2);
        System.out.println("Friendship added successfully!");
    }

    private void handleRemoveFriendship() {
        System.out.print("First user ID: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("Second user ID: ");
        Long id2 = Long.parseLong(scanner.nextLine());

        service.removeFriendship(id1, id2);
        System.out.println("Friendship removed successfully!");
    }

    private void handlePrintUsers() {
        System.out.println("\n--- Users List ---");
        service.getAllUsers().forEach(System.out::println);
    }

    private void handlePrintFriendships() {
        System.out.println("\n--- Friendships List ---");
        service.getAllFriendships().forEach(System.out::println);
    }

    private void handlePaginatedUsers() {
        navigatePages(service::getUsersOnPage, "USERS");
    }

    private void handlePaginatedFriends() {
        System.out.print("Enter User ID: ");
        Long userId = Long.parseLong(scanner.nextLine());
        navigatePages(pageable -> service.getFriendsOnPage(userId, pageable), "FRIENDS (User ID: " + userId + ")");
    }

    /**
     * Handles interactive forward/backward navigation through paginated user results.
     *
     * @param pageFetcher function that retrieves a specific page given a Pageable object
     * @param title       header title displayed above each page
     */
    private void navigatePages(Function<Pageable, Page<User>> pageFetcher, String title) {
        int currentPage = 0;

        while (true) {
            Page<User> page = pageFetcher.apply(new Pageable(currentPage, pageSize));
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = (int) Math.ceil((double) totalElements / pageSize);

            if (totalPages == 0) {
                System.out.println("\n--- " + title + " ---");
                System.out.println("No records to display. (Page 0 of 0)");
                return;
            }

            if (currentPage >= totalPages) {
                currentPage = totalPages - 1;
                page = pageFetcher.apply(new Pageable(currentPage, pageSize));
            }

            System.out.println("\n--- " + title + " | Page " + (currentPage + 1) + " of " + totalPages + " (Total: " + totalElements + ") ---");
            page.getElementsOnPage().forEach(System.out::println);

            System.out.print("[N] Next Page | [P] Previous Page | [B] Back to Menu: ");
            String cmd = scanner.nextLine().trim().toUpperCase();

            switch (cmd) {
                case "N":
                    if (currentPage + 1 < totalPages) {
                        currentPage++;
                    } else {
                        System.out.println("You are already on the last page!");
                    }
                    break;
                case "P":
                    if (currentPage > 0) {
                        currentPage--;
                    } else {
                        System.out.println("You are already on the first page!");
                    }
                    break;
                case "B":
                    return;
                default:
                    System.out.println("Invalid command!");
            }
        }
    }
}