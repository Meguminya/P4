package cn.edu.swu.rbac.Jwt;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 生成 BCrypt hash 的工具类
 */
public class BCryptTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成 password123 的 hash
        String password = "password123";
        String hash = encoder.encode(password);

        System.out.println("=================================");
        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash: " + hash);
        System.out.println("=================================");

        // 验证生成的 hash 是否正确
        boolean matches = encoder.matches(password, hash);
        System.out.println("Verification: " + matches);

        // 测试旧的 hash
        String oldHash = "$2a$10$N9qo8uLOickgx2ZMRZoMye1j50KGjM5q6jZW.UuCtGFP.VfVCWHnK";
        boolean oldMatches = encoder.matches(password, oldHash);
        System.out.println("Old hash matches 'password123': " + oldMatches);

        // 测试其他常见密码
        String[] testPasswords = {"secret", "password", "123456"};
        for (String testPwd : testPasswords) {
            if (encoder.matches(testPwd, oldHash)) {
                System.out.println("Found! Old hash matches password: " + testPwd);
                break;
            }
        }
    }
}