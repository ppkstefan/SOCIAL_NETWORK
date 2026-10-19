import domain.Friendship;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.Repository;
import service.SocialNetworkService;
import ui.Console;

public class Main {
    public static void main(String[] args) {
        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<Long, User> userRepository = new InMemoryRepository<>(userValidator);
        Repository<Long, Friendship> friendshipRepository = new InMemoryRepository<>(friendshipValidator);

        SocialNetworkService service = new SocialNetworkService(userRepository, friendshipRepository);

        Console console = new Console(service);
        console.run();
    }
}