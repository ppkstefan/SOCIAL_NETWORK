package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.exceptions.ValidationException;
import java.io.*;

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
        File file = new File(fileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    E entity = extractEntity(line);
                    super.save(entity);
                } catch (ValidationException | IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("Linie corupta la randul " + lineNumber + " in " + fileName + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Eroare citire fisier: " + fileName, e);
        }
    }

    private void writeToFile() {

        File file = new File(fileName);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }


        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (E entity : super.findAll()) {
                writer.write(createEntityAsString(entity));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RepositoryException("Eroare scriere fisier: " + fileName, e);
        }
    }

    @Override
    public E save(E entity) throws ValidationException {
        E result = super.save(entity);
        if (result == null) writeToFile();
        return result;
    }

    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) writeToFile();
        return result;
    }

    @Override
    public E update(E entity) throws ValidationException {
        E result = super.update(entity);
        if (result == null) writeToFile();
        return result;
    }
}