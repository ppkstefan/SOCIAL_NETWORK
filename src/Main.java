import domain.Friendship;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryFactory;
import service.SocialNetworkService;
import ui.Console;
import util.paging.Page;
import util.paging.Pageable;

public class Main {
    public static void main(String[] args) {

        Validator<User> baseUserValidator = new UserValidator();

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
        Console console = new Console(service, factory.getPageSize());
        console.run();
    }
}