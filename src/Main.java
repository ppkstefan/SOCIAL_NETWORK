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
        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        RepositoryFactory factory = new RepositoryFactory();
        Repository<Long, User> userRepository = factory.createUtilizatorRepository(userValidator);
        Repository<Long, Friendship> friendshipRepository = factory.createPrietenieRepository(friendshipValidator);

        SocialNetworkService service = new SocialNetworkService(userRepository, friendshipRepository);
        Console console = new Console(service);
        console.run();
    }
}