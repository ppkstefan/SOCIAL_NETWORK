package service;

import domain.Friendship;
import domain.User;
import domain.exceptions.ValidationException;
import repository.Repository;
import util.paging.Page;
import util.paging.Pageable;
import repository.db.PrietenieDbRepository;
import repository.PagingRepository;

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

    public User addUser(String firstName, String lastName) {
        User user = new User(firstName, lastName);
        userRepository.save(user);
        return user;
    }

    public void removeUser(Long id) {
        userRepository.findOne(id).orElseThrow(() -> new ValidationException("Utilizatorul nu exista!"));


        StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getIdUser1().equals(id) || f.getIdUser2().equals(id))
                .map(Friendship::getId)
                .filter(Objects::nonNull)
                .forEach(friendshipRepository::delete);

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


    /**
     * Validates pagination parameters.
     *
     * @param pageable the pagination parameters to validate
     * @throws IllegalArgumentException if pageNumber < 0 or pageSize <= 0
     */
    private void validatePageable(Pageable pageable) {
        if (pageable == null || pageable.getPageNumber() < 0 || pageable.getPageSize() <= 0) {
            throw new IllegalArgumentException("Invalid pagination parameters: pageNumber must be >= 0 and pageSize > 0.");
        }
    }

    /**
     * Retrieves a page of users from the database repository.
     *
     * @param pageable the pagination parameters
     * @return a Page of users, or an empty page if the requested page exceeds available data
     * @throws IllegalArgumentException      if pagination parameters are invalid
     * @throws UnsupportedOperationException if the configured repository does not support pagination
     */
    public Page<User> getUsersOnPage(Pageable pageable) {
        validatePageable(pageable);
        if (!(userRepository instanceof PagingRepository<?, ?>)) {
            throw new UnsupportedOperationException("Pagination is only supported for DATABASE repository type!");
        }
        @SuppressWarnings("unchecked")
        PagingRepository<Long, User> pagingRepo = (PagingRepository<Long, User>) userRepository;

        Page<User> page = pagingRepo.findAllOnPage(pageable);
        if ((long) pageable.getPageNumber() * pageable.getPageSize() >= page.getTotalNumberOfElements()) {
            return new Page<>(Collections.emptyList(), page.getTotalNumberOfElements());
        }
        return page;
    }

    /**
     * Retrieves a page of friends for a specific user from the database repository.
     *
     * @param userId   the ID of the user
     * @param pageable the pagination parameters
     * @return a Page of friends, or an empty page if the requested page exceeds available data
     * @throws IllegalArgumentException      if pagination parameters are invalid or userId is null
     * @throws ValidationException           if the user does not exist
     * @throws UnsupportedOperationException if the configured repository does not support pagination
     */
    public Page<User> getFriendsOnPage(Long userId, Pageable pageable) {
        validatePageable(pageable);
        userRepository.findOne(userId).orElseThrow(() -> new ValidationException("User does not exist!"));

        if (!(friendshipRepository instanceof PrietenieDbRepository dbFriendshipRepo)) {
            throw new UnsupportedOperationException("Paginated friends query is only supported for DATABASE repository type!");
        }
        Page<User> page = dbFriendshipRepo.findFriendsOnPage(userId, pageable);
        if ((long) pageable.getPageNumber() * pageable.getPageSize() >= page.getTotalNumberOfElements()) {
            return new Page<>(Collections.emptyList(), page.getTotalNumberOfElements());
        }
        return page;
    }
}