package repository;

import domain.Friendship;
import domain.User;
import domain.validators.Validator;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class RepositoryFactory {
    private Properties properties;
    private RepositoryType type;

    public RepositoryFactory() {
        properties = new Properties();

        // Verificam toate caile posibile, inclusiv cu subfolderul retea_socializare
        File f1 = new File("retea_socializare/src/resources/config.properties");
        File f2 = new File("src/resources/config.properties");
        File f3 = new File("src/main/resources/config.properties");

        File configFile = null;
        if (f1.exists()) configFile = f1;
        else if (f2.exists()) configFile = f2;
        else if (f3.exists()) configFile = f3;

        try {
            if (configFile == null) {
                throw new RuntimeException("Nu gasesc config.properties! Am cautat la: " + f1.getAbsolutePath());
            }

            try (InputStream is = new FileInputStream(configFile)) {
                properties.load(is);
                String typeStr = properties.getProperty("repository.type");
                if (typeStr == null) {
                    throw new RuntimeException("Proprietatea repository.type lipseste din fisier!");
                }
                this.type = RepositoryType.valueOf(typeStr.toUpperCase().trim());
            }
        } catch (Exception e) {
            throw new RuntimeException("Eroare la incarcarea configuratiei: " + e.getMessage(), e);
        }
    }

    public Repository<Long, User> createUtilizatorRepository(Validator<User> validator) {
        switch (type) {
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                String file = properties.getProperty("file.utilizatori");
                if (file == null) throw new RuntimeException("Calea file.utilizatori lipseste!");
                return new UtilizatorFileRepository(validator, file);
            case DATABASE:
                return new UtilizatorDbRepository(validator, properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password"));
            default:
                throw new RuntimeException("Tip de repository necunoscut!");
        }
    }

    public Repository<Long, Friendship> createPrietenieRepository(Validator<Friendship> validator) {
        switch (type) {
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                String file = properties.getProperty("file.prietenii");
                if (file == null) throw new RuntimeException("Calea file.prietenii lipseste!");
                return new PrietenieFileRepository(validator, file);
            case DATABASE:
                return new PrietenieDbRepository(validator, properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password"));
            default:
                throw new RuntimeException("Tip de repository necunoscut!");
        }
    }
}