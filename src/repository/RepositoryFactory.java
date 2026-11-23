package repository;

import domain.Friendship;
import domain.User;
import domain.validators.Validator;
import repository.db.PrietenieDbRepository;
import repository.db.UtilizatorDbRepository;
import repository.file.PrietenieFileRepository;
import repository.file.UtilizatorFileRepository;
import repository.memory.InMemoryRepository;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

public class RepositoryFactory {
    private Properties properties;
    private RepositoryType type;

    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userRepoMap = new EnumMap<>(RepositoryType.class);
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Long, Friendship>>> friendshipRepoMap = new EnumMap<>(RepositoryType.class);

    public RepositoryFactory() {
        properties = new Properties();
        loadProperties();
        initFactoryMaps();
    }

    private void loadProperties() {
        File f1 = new File("retea_socializare/src/resources/config.properties");
        File f2 = new File("src/resources/config.properties");
        File f3 = new File("src/main/resources/config.properties");

        File configFile = f1.exists() ? f1 : (f2.exists() ? f2 : (f3.exists() ? f3 : null));

        try {
            if (configFile == null) {
                throw new RuntimeException("Nu gasesc config.properties!");
            }
            try (InputStream is = new FileInputStream(configFile)) {
                properties.load(is);
                String typeStr = properties.getProperty("repository.type");
                if (typeStr == null) {
                    throw new RuntimeException("Proprietatea repository.type lipseste!");
                }
                this.type = RepositoryType.valueOf(typeStr.toUpperCase().trim());
            }
        } catch (Exception e) {
            throw new RuntimeException("Eroare la incarcarea configuratiei: " + e.getMessage(), e);
        }
    }

    private void initFactoryMaps() {
        // Map-uri cu Supplier/Funct fara switch
        // Referință la constructor: InMemoryRepository::new
        userRepoMap.put(RepositoryType.MEMORY, InMemoryRepository::new);
        userRepoMap.put(RepositoryType.FILE, v -> new UtilizatorFileRepository(v, properties.getProperty("file.utilizatori")));
        userRepoMap.put(RepositoryType.DATABASE, v -> new UtilizatorDbRepository(v, properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password")));

        friendshipRepoMap.put(RepositoryType.MEMORY, InMemoryRepository::new);
        friendshipRepoMap.put(RepositoryType.FILE, v -> new PrietenieFileRepository(v, properties.getProperty("file.prietenii")));
        friendshipRepoMap.put(RepositoryType.DATABASE, v -> new PrietenieDbRepository(v, properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password")));
    }

    public Repository<Long, User> createUtilizatorRepository(Validator<User> validator) {
        return userRepoMap.getOrDefault(type, v -> {
            throw new RuntimeException("Tip de repository necunoscut!");
        }).apply(validator);
    }

    public Repository<Long, Friendship> createPrietenieRepository(Validator<Friendship> validator) {
        return friendshipRepoMap.getOrDefault(type, v -> {
            throw new RuntimeException("Tip de repository necunoscut!");
        }).apply(validator);
    }
    public int getPageSize() {
        String pageSizeStr = properties.getProperty("page.size", "3");
        return Integer.parseInt(pageSizeStr.trim());
    }
}