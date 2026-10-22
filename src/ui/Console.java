package ui;

import domain.Friendship;
import domain.User;
import domain.exceptions.ValidationException;
import service.SocialNetworkService;

public class Console {
    private SocialNetworkService service;

    public Console(SocialNetworkService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== Rularea aplicatiei Retea de Socializare ===");

        try {
            //utilizatori
            service.addUser("Ion", "Popescu");
            service.addUser("Maria", "Ionescu");
            service.addUser("Vasile", "Vlas");
            service.addUser("Ana", "Popa");
            service.addUser("Mihai", "Eminescu");
            System.out.println("Utilizatori adaugati cu succes.");

            //prieteni
            //1-2, 2-3 (Ion, Maria, Vasile)
            service.addFriendship(1L, 2L);
            service.addFriendship(2L, 3L);

            //4-5 (Ana, Mihai)
            service.addFriendship(4L, 5L);
            System.out.println("Prietenii adaugate cu succes.");

            service.removeUser(1L);


            //Afisare toti utilizatorii
            System.out.println("\nLista utilizatori:");
            for (User u : service.getAllUsers()) {
                System.out.println(u);
            }

            //Afisare prietenii
            System.out.println("\nLista prietenii:");
            for (Friendship f : service.getAllFriendships()) {
                System.out.println(f);
            }

            System.out.println("\nStergem prietenia dintre Ana(4) si Mihai(5)...");
            service.removeFriendship(4L, 5L);

            int nrComunitati = service.getNumberOfCommunities();
            System.out.println("\nNumar de comunitati: " + nrComunitati);

            //Adaugam inapoi prietenia si inca una pentru a face un drum lung
            service.addFriendship(4L, 5L);
            service.addFriendship(3L, 4L);

            System.out.println("Dupa unirea comunitatilor, numar de comunitati: " + service.getNumberOfCommunities());

            System.out.println("\nCea mai sociabila comunitate este formata din ID-urile:");
            System.out.println(service.getMostSociableCommunity());

            //validari
            System.out.println("\nTestare exceptie (adaugare prietenie existenta):");
            service.addFriendship(1L, 2L);

        } catch (ValidationException e) {
            System.out.println("Eroare de validare prinsa: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Eroare argument invalid: " + e.getMessage());
        }
    }
}