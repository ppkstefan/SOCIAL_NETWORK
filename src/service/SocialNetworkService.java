package service;

import domain.Friendship;
import domain.User;
import domain.exceptions.ValidationException;
import repository.Repository;

import java.util.*;

public class SocialNetworkService {
    private Repository<Long, User> userRepository;
    private Repository<Long, Friendship> friendshipRepository;
    private Long currentUserId = 1L;
    private Long currentFriendshipId = 1L;

    public SocialNetworkService(Repository<Long, User> userRepository, Repository<Long, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    //CRUD
    public void addUser(String firstName, String lastName) {
        User user = new User(firstName, lastName);
        user.setId(currentUserId++);
        userRepository.save(user);
    }

    public void removeUser(Long id) {
        User user = userRepository.findOne(id);
        if (user == null) {
            throw new ValidationException("Utilizatorul nu exista!");
        }

        //sterg si prietenii
        List<Long> friendshipsToDelete = new ArrayList<>();
        for (Friendship f : friendshipRepository.findAll()) {
            if (f.getIdUser1().equals(id) || f.getIdUser2().equals(id)) {
                friendshipsToDelete.add(f.getId());
            }
        }
        for (Long fid : friendshipsToDelete) {
            friendshipRepository.delete(fid);
        }

        userRepository.delete(id);
    }

    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    //CRUD prieteni
    public void addFriendship(Long id1, Long id2) {
        if (userRepository.findOne(id1) == null || userRepository.findOne(id2) == null) {
            throw new ValidationException("Unul sau ambii utilizatori nu exista!");
        }

        for (Friendship f : friendshipRepository.findAll()) {
            if ((f.getIdUser1().equals(Math.min(id1, id2))) && (f.getIdUser2().equals(Math.max(id1, id2)))) {
                throw new ValidationException("Prietenia exista deja!");
            }
        }
        Friendship friendship = new Friendship(id1, id2);
        friendship.setId(currentFriendshipId++);
        friendshipRepository.save(friendship);
    }


    public void addFriendshipByName(String firstName1, String lastName1, String firstName2, String lastName2) {
        Long id1 = null;
        Long id2 = null;


        for (User u : userRepository.findAll()) {
            if (u.getFirstName().equals(firstName1) && u.getLastName().equals(lastName1)) {
                id1 = u.getId();
            }
            if (u.getFirstName().equals(firstName2) && u.getLastName().equals(lastName2)) {
                id2 = u.getId();
            }
        }

        if (id1 == null || id2 == null) {
            throw new ValidationException("Unul sau ambii utilizatori nu au fost gasiti dupa nume!");
        }

        addFriendship(id1, id2);
    }

    public void removeFriendship(Long id1, Long id2) {
        Long idMin = Math.min(id1, id2);
        Long idMax = Math.max(id1, id2);

        Long idToDelete = null;
        for (Friendship f : friendshipRepository.findAll()) {
            if (f.getIdUser1().equals(idMin) && f.getIdUser2().equals(idMax)) {
                idToDelete = f.getId();
                break;
            }
        }

        if (idToDelete != null) {
            friendshipRepository.delete(idToDelete);
        } else {
            throw new ValidationException("Prietenia nu exista!");
        }
    }

    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepository.findAll();
    }

    //Comunitati
    private int[][] buildAdjacencyMatrix(Map<Long, Integer> idToIndex) {
        int n = idToIndex.size();
        int[][] matrix = new int[n][n];

        for (Friendship f : friendshipRepository.findAll()) {
            Integer idx1 = idToIndex.get(f.getIdUser1());
            Integer idx2 = idToIndex.get(f.getIdUser2());
            if (idx1 != null && idx2 != null) {
                matrix[idx1][idx2] = 1;
                matrix[idx2][idx1] = 1;
            }
        }
        return matrix;
    }

    private void dfs(int node, int[][] matrix, boolean[] visited, List<Long> component, Map<Integer, Long> indexToId) {
        visited[node] = true;
        component.add(indexToId.get(node));
        for (int i = 0; i < matrix.length; i++) {
            if (matrix[node][i] == 1 && !visited[i]) {
                dfs(i, matrix, visited, component, indexToId);
            }
        }
    }

    public int getNumberOfCommunities() {
        List<User> users = new ArrayList<>();
        userRepository.findAll().forEach(users::add);

        if (users.isEmpty()) return 0;

        Map<Long, Integer> idToIndex = new HashMap<>();
        Map<Integer, Long> indexToId = new HashMap<>();
        for (int i = 0; i < users.size(); i++) {
            idToIndex.put(users.get(i).getId(), i);
            indexToId.put(i, users.get(i).getId());
        }

        int[][] matrix = buildAdjacencyMatrix(idToIndex);
        boolean[] visited = new boolean[users.size()];
        int communities = 0;

        for (int i = 0; i < users.size(); i++) {
            if (!visited[i]) {
                List<Long> component = new ArrayList<>();
                dfs(i, matrix, visited, component, indexToId);
                communities++;
            }
        }
        return communities;
    }

    public List<Long> getMostSociableCommunity() {
        List<User> users = new ArrayList<>();
        userRepository.findAll().forEach(users::add);

        if (users.isEmpty()) return new ArrayList<>();

        Map<Long, Integer> idToIndex = new HashMap<>();
        Map<Integer, Long> indexToId = new HashMap<>();
        for (int i = 0; i < users.size(); i++) {
            idToIndex.put(users.get(i).getId(), i);
            indexToId.put(i, users.get(i).getId());
        }

        int[][] matrix = buildAdjacencyMatrix(idToIndex);
        boolean[] visited = new boolean[users.size()];

        List<Long> mostSociableCommunity = new ArrayList<>();
        int maxPath = -1;

        for (int i = 0; i < users.size(); i++) {
            if (!visited[i]) {
                List<Long> component = new ArrayList<>();
                dfs(i, matrix, visited, component, indexToId);

                //cel mai lung drum
                int longestPathInComponent = getLongestPath(matrix, component, idToIndex);
                if (longestPathInComponent > maxPath) {
                    maxPath = longestPathInComponent;
                    mostSociableCommunity = component;
                }
            }
        }
        return mostSociableCommunity;
    }

    private int getLongestPath(int[][] matrix, List<Long> component, Map<Long, Integer> idToIndex) {
        int maxPath = 0;
        for (Long startNodeId : component) {
            int startIdx = idToIndex.get(startNodeId);
            boolean[] pathVisited = new boolean[matrix.length];
            maxPath = Math.max(maxPath, dfsLongestPath(startIdx, matrix, pathVisited));
        }
        return maxPath;
    }

    private int dfsLongestPath(int node, int[][] matrix, boolean[] visited) {
        visited[node] = true;
        int maxLen = 0;
        for (int i = 0; i < matrix.length; i++) {
            if (matrix[node][i] == 1 && !visited[i]) {
                maxLen = Math.max(maxLen, 1 + dfsLongestPath(i, matrix, visited));
            }
        }
        visited[node] = false;
        return maxLen;
    }
}