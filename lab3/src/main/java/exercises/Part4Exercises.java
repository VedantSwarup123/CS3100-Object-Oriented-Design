package exercises;

/**
 * Part 4: Gradle Demystified
 *
 * <p>Fill in the answers to these questions based on Gradle commands and build concepts.
 */
public final class Part4Exercises {

  /** Private constructor to prevent instantiation. */
  private Part4Exercises() {
    // intentionally empty
  }

  // ==================== Exercise 4.1: Essential Gradle Commands ====================

  /** Question 1: What Gradle command compiles code AND runs tests? */
  public static final String Q1_BUILD_COMMAND = "./gradlew build";

  /** Question 2: What Gradle command removes all previous build outputs? */
  public static final String Q2_CLEAN_COMMAND = "./gradlew clean";

  /** Question 3: Why use ./gradlew instead of just gradle? */
  public static final String Q3_WHY_WRAPPER = "so everyone uses same gradle version";

  // ==================== Exercise 4.2: Reading Gradle Errors ====================

  /** Question 4: What syntax error did you introduce? */
  public static final String Q4_ERROR_INTRODUCED = "removed semicolon from line 22";

  /** Question 5: Copy the key part of the error message Gradle showed you */
  public static final String Q5_ERROR_MESSAGE = "';' expected";

  // ==================== Exercise 4.3: Understanding Test Output ====================

  /** Question 6: Where does Gradle put the HTML test report? */
  public static final String Q6_TEST_REPORT_PATH = "build/reports/tests/test/index.html";

  /** Question 7: What Gradle command runs ONLY the tests (not other checks)? */
  public static final String Q7_TEST_ONLY_COMMAND = "./gradlew test";

  // ==================== Exercise 4.6: Code Quality Tools ====================

  /** Question 8: What Gradle command auto-fixes formatting issues? */
  public static final String Q8_FORMAT_COMMAND = "./gradlew spotlessApply";

  /** Question 9: What common Java exception does NullAway help prevent? */
  public static final String Q9_NULLAWAY_PREVENTS = "NullPointerException";
}
