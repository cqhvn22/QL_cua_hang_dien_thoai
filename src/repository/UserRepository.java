package repository;

import model.User;
import java.util.*;

public class UserRepository extends FileRepository<User> {
    public UserRepository() {
        super("users.dat", User.class, User::getUsername);
    }

}
