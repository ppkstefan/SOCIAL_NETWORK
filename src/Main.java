import domain.Friendship;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryFactory;
import service.SocialNetworkService;
import ui.Console;

public class Main {
    public static void main(String[] args) {
        // Validatori bazați pe clase concrete
        Validator<User> baseUserValidator = new UserValidator();

        // Regula nouă de validare scrisă ca expresie Lambda și compusă cu andThen
        Validator<User> customLengthRule = u -> {
            if (u.getFirstName().length() < 2 || u.getLastName().length() < 2) {
                throw new domain.exceptions.ValidationException("Numele si prenumele trebuie sa aiba cel putin 2 caractere!");
            }
        };

        Validator<User> userValidator = baseUserValidator.andThen(customLengthRule);
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        RepositoryFactory factory = new RepositoryFactory();
        Repository<Long, User> userRepository = factory.createUtilizatorRepository(userValidator);
        Repository<Long, Friendship> friendshipRepository = factory.createPrietenieRepository(friendshipValidator);

        SocialNetworkService service = new SocialNetworkService(userRepository, friendshipRepository);
        Console console = new Console(service);
        console.run();
    }
}