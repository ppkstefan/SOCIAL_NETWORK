package service;

import domain.Friendship;
import domain.User;
import domain.exceptions.ValidationException;
import repository.Repository;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class SocialNetworkService {
    private Repository<Long, User> userRepository;
    private Repository<Long, Friendship> friendshipRepository;

    public SocialNetworkService(Repository<Long, User> userRepository, Repository<Long, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    public List<User> getAllUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    public List<Friendship> getAllFriendships() {
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    public Optional<User> findUser(Long id) {
        return userRepository.findOne(id);
    }

    public void addUser(String firstName, String lastName) {
        Long maxId = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(User::getId)
                .max(Long::compareTo)
                .orElse(0L);

        User user = new User(firstName, lastName);
        user.setId(maxId + 1);
        userRepository.save(user);
    }

    public void removeUser(Long id) {
        userRepository.findOne(id).orElseThrow(() -> new ValidationException("Utilizatorul nu exista!"));

        // Căutarea și ștergerea prieteniilor asociate prin Stream API[cite: 10]
        List<Long> friendshipIdsToDelete = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getIdUser1().equals(id) || f.getIdUser2().equals(id))
                .map(Friendship::getId)
                .toList();

        friendshipIdsToDelete.forEach(friendshipRepository::delete);
        userRepository.delete(id);
    }

    public void addFriendship(Long id1, Long id2) {
        userRepository.findOne(id1).orElseThrow(() -> new ValidationException("Utilizatorul 1 nu exista!"));
        userRepository.findOne(id2).orElseThrow(() -> new ValidationException("Utilizatorul 2 nu exista!"));

        Friendship friendship = new Friendship(id1, id2);
        friendshipRepository.save(friendship);
    }

    public void addFriendshipByName(String fn1, String ln1, String fn2, String ln2) {
        User u1 = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(u -> u.getFirstName().equalsIgnoreCase(fn1) && u.getLastName().equalsIgnoreCase(ln1))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Utilizatorul " + fn1 + " " + ln1 + " nu exista!"));

        User u2 = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(u -> u.getFirstName().equalsIgnoreCase(fn2) && u.getLastName().equalsIgnoreCase(ln2))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Utilizatorul " + fn2 + " " + ln2 + " nu exista!"));

        addFriendship(u1.getId(), u2.getId());
    }

    public void removeFriendship(Long id1, Long id2) {
        Long minId = Math.min(id1, id2);
        Long maxId = Math.max(id1, id2);

        Friendship f = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(friendship -> friendship.getIdUser1().equals(minId) && friendship.getIdUser2().equals(maxId))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Prietenia nu exista!"));

        friendshipRepository.delete(f.getId());
    }

    // --- ALGORITMI PE GRAFURI FĂRĂ BUCLE CLASICE

    private Map<Long, List<Long>> getAdjacencyList() {
        Map<Long, List<Long>> adj = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toMap(User::getId, u -> new ArrayList<>()));

        StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .forEach(f -> {
                    if (adj.containsKey(f.getIdUser1()) && adj.containsKey(f.getIdUser2())) {
                        adj.get(f.getIdUser1()).add(f.getIdUser2());
                        adj.get(f.getIdUser2()).add(f.getIdUser1());
                    }
                });
        return adj;
    }

    public long getNumberOfCommunities() {
        Map<Long, List<Long>> adj = getAdjacencyList();
        Set<Long> visited = new HashSet<>();

        return adj.keySet().stream()
                .filter(id -> !visited.contains(id))
                .peek(id -> dfs(id, adj, visited, new ArrayList<>()))
                .count();
    }

    public List<Long> getMostSociableCommunity() {
        Map<Long, List<Long>> adj = getAdjacencyList();
        Set<Long> visited = new HashSet<>();

        List<List<Long>> communities = adj.keySet().stream()
                .filter(id -> !visited.contains(id))
                .map(id -> {
                    List<Long> comp = new ArrayList<>();
                    dfs(id, adj, visited, comp);
                    return comp;
                })
                .toList();

        return communities.stream()
                .max(Comparator.comparingInt(List::size))
                .orElse(Collections.emptyList());
    }

    private void dfs(Long node, Map<Long, List<Long>> adj, Set<Long> visited, List<Long> component) {
        visited.add(node);
        component.add(node);
        adj.getOrDefault(node, Collections.emptyList()).stream()
                .filter(neighbor -> !visited.contains(neighbor))
                .forEach(neighbor -> dfs(neighbor, adj, visited, component));
    }
}