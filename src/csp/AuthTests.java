package csp;

import csp.auth.AuthService;
import csp.auth.PasswordHasher;
import csp.auth.User;
import csp.auth.UserDao;

import java.util.HashMap;
import java.util.Map;

/** Tests signup/login logic with an in-memory DAO: {@code java -cp out csp.AuthTests}. */
public final class AuthTests {

    private static int failed = 0;

    static final class MemoryDao implements UserDao {
        final Map<String, User> users = new HashMap<>();
        public boolean insert(String u, String e, String h) {
            if (users.containsKey(u) || users.values().stream().anyMatch(x -> x.email().equals(e))) return false;
            users.put(u, new User(users.size() + 1, u, e, h));
            return true;
        }
        public User findByUsername(String u) { return users.get(u); }
    }

    public static void main(String[] args) {
        MemoryDao dao = new MemoryDao();
        AuthService auth = new AuthService(dao);

        check("hash verifies", PasswordHasher.verify("secret1", PasswordHasher.hash("secret1")));
        check("wrong password fails", !PasswordHasher.verify("secret2", PasswordHasher.hash("secret1")));
        check("same password gives different hashes", !PasswordHasher.hash("x12345").equals(PasswordHasher.hash("x12345")));

        check("signup ok", auth.signup("prajwal", "p@x.com", "secret1", "secret1").ok());
        check("password not stored in plain text", !dao.users.get("prajwal").passwordHash().contains("secret1"));
        check("duplicate username rejected", !auth.signup("prajwal", "other@x.com", "secret1", "secret1").ok());
        check("duplicate email rejected", !auth.signup("prajwal2", "p@x.com", "secret1", "secret1").ok());
        check("short password rejected", !auth.signup("abc", "a@x.com", "123", "123").ok());
        check("mismatch rejected", !auth.signup("abc", "a@x.com", "secret1", "secret2").ok());
        check("bad email rejected", !auth.signup("abc", "nope", "secret1", "secret1").ok());
        check("bad username rejected", !auth.signup("a b", "a@x.com", "secret1", "secret1").ok());

        check("login ok", auth.login("prajwal", "secret1").ok());
        check("login wrong password", !auth.login("prajwal", "bad").ok());
        check("login unknown user", !auth.login("ghost", "secret1").ok());
        check("login empty fields", !auth.login("", "").ok());

        System.out.println(failed == 0 ? "\nAll auth tests passed" : "\n" + failed + " FAILED");
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failed++;
    }
}
