package repository.file;

import domain.Entity;
import domain.validators.Validator;
import domain.exceptions.ValidationException;
import repository.memory.InMemoryRepository;
import repository.RepositoryException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    private String fileName;

    public AbstractFileRepository(Validator<E> validator, String fileName) {
        super(validator);
        this.fileName = fileName;
        loadData();
    }

    protected abstract E extractEntity(String line);
    protected abstract String createEntityAsString(E entity);

    private void loadData() {
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(path);
            // Numerotarea și parcurgerea liniilor cu IntStream
            IntStream.range(0, lines.size()).forEach(i -> {
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    try {
                        E entity = extractEntity(line);
                        super.save(entity);
                    } catch (ValidationException | IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                        System.err.println("Linie corupta ignorata la randul " + (i + 1) + " in " + fileName + ": " + e.getMessage());
                    }
                }
            });
        } catch (IOException e) {
            throw new RepositoryException("Eroare la citirea fisierului " + fileName, e);
        }
    }

    private void writeToFile() {
        Path path = Paths.get(fileName);
        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            List<String> lines = StreamSupport.stream(super.findAll().spliterator(), false)
                    .map(this::createEntityAsString)
                    .toList();
            Files.write(path, lines);
        } catch (IOException e) {
            throw new RepositoryException("Eroare la scrierea fisierului " + fileName, e);
        }
    }

    @Override
    public Optional<E> save(E entity) throws ValidationException {
        Optional<E> result = super.save(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }

    @Override
    public Optional<E> delete(ID id) {
        Optional<E> result = super.delete(id);
        if (result.isPresent()) {
            writeToFile();
        }
        return result;
    }

    @Override
    public Optional<E> update(E entity) throws ValidationException {
        Optional<E> result = super.update(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }
}