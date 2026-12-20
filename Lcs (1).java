// Case Study 42: Longest Common Subsequence in Version History (Java version)
// Subject: Data Structures and Algorithm - II (Semester III, B.Tech CSE)
//
// Four approaches to LCS:
//   A. Recursive search          (no storage, exponential time)
//   B. Memoization (top-down DP) (recursion + table)
//   C. Tabulation (bottom-up DP) (2D table + backtracking to get the LCS)
//   D. Rolling rows              (length only, two rows of memory)
//
// Compile:  javac Lcs.java
// Run:      java Lcs

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Lcs {

    // ---------------------------------------------------------------
    // A. Recursive search
    //    lcsRecursive(i, j) = LCS length of a[i..] and b[j..]
    // ---------------------------------------------------------------
    static long recursiveCalls = 0;  // counts how many times the method runs

    static int lcsRecursive(String a, String b, int i, int j) {
        recursiveCalls++;
        if (i == a.length() || j == b.length()) return 0;      // empty string
        if (a.charAt(i) == b.charAt(j))
            return 1 + lcsRecursive(a, b, i + 1, j + 1);        // match: go diagonal
        int skipA = lcsRecursive(a, b, i + 1, j);               // skip a char of a
        int skipB = lcsRecursive(a, b, i, j + 1);               // skip a char of b
        return Math.max(skipA, skipB);
    }

    // ---------------------------------------------------------------
    // B. Memoization (top-down DP)
    //    memo[i][j] = -1 means "not calculated yet"
    // ---------------------------------------------------------------
    static long memoCalls = 0;  // method calls

    static int lcsMemo(String a, String b, int i, int j, int[][] memo) {
        memoCalls++;
        if (i == a.length() || j == b.length()) return 0;
        if (memo[i][j] != -1) return memo[i][j];                // reuse stored answer
        int result;
        if (a.charAt(i) == b.charAt(j))
            result = 1 + lcsMemo(a, b, i + 1, j + 1, memo);
        else
            result = Math.max(lcsMemo(a, b, i + 1, j, memo),
                              lcsMemo(a, b, i, j + 1, memo));
        memo[i][j] = result;                                    // store answer
        return result;
    }

    static int lcsMemoStart(String a, String b) {
        int[][] memo = new int[a.length()][b.length()];
        for (int i = 0; i < a.length(); i++)
            for (int j = 0; j < b.length(); j++)
                memo[i][j] = -1;
        memoCalls = 0;
        return lcsMemo(a, b, 0, 0, memo);
    }

    // ---------------------------------------------------------------
    // C. Tabulation (bottom-up DP) + reconstruction
    //    dp[i][j] = LCS length of first i chars of a and first j chars of b
    //    The LCS text is returned in lcsOut[0].
    // ---------------------------------------------------------------
    static int lcsTabulation(String a, String b, String[] lcsOut) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];                     // row 0 and column 0 stay 0

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1))
                    dp[i][j] = dp[i - 1][j - 1] + 1;            // diagonal + 1
                else
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);  // max(top, left)
            }
        }

        // Backtracking: start at dp[m][n] and walk back to row 0 / column 0.
        // Tie-break rule: when top == left, go UP (always the same result).
        StringBuilder lcs = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                lcs.append(a.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        lcsOut[0] = lcs.reverse().toString();                   // we collected it backwards
        return dp[m][n];
    }

    // Same table but without printing the LCS (used for fair timing)
    static int lcsTabulationLength(String a, String b) {
        return lcsTabulation(a, b, new String[1]);
    }

    // ---------------------------------------------------------------
    // D. Rolling rows (length only)
    //    Only the previous row is needed, so keep 2 rows.
    //    The shorter string is used for the columns -> O(min(m,n)) space.
    // ---------------------------------------------------------------
    static int lcsRollingRows(String a, String b) {
        String longer = (a.length() >= b.length()) ? a : b;
        String shorter = (a.length() >= b.length()) ? b : a;
        int n = shorter.length();
        int[] previous = new int[n + 1];
        int[] current = new int[n + 1];

        for (int i = 1; i <= longer.length(); i++) {
            for (int j = 1; j <= n; j++) {
                if (longer.charAt(i - 1) == shorter.charAt(j - 1))
                    current[j] = previous[j - 1] + 1;
                else
                    current[j] = Math.max(previous[j], current[j - 1]);
            }
            int[] temp = previous;                              // swap the two rows
            previous = current;
            current = temp;
        }
        return previous[n];
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    // true if "small" can be obtained from "big" by deleting some characters
    static boolean isSubsequence(String small, String big) {
        int k = 0;
        for (int i = 0; i < big.length() && k < small.length(); i++)
            if (big.charAt(i) == small.charAt(k)) k++;
        return k == small.length();
    }

    // small deterministic random generator so every run uses identical inputs
    static int seedValue = 12345;

    static int nextRandom() {
        seedValue = seedValue * 1103515245 + 12345;             // int overflow is fine here
        return (seedValue >>> 16) & 0x7fff;
    }

    static String randomString(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) text.append((char) ('A' + nextRandom() % 4));  // A-D
        return text.toString();
    }

    static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0;
    }

    // ---------------------------------------------------------------
    // Part 1: test cases
    // ---------------------------------------------------------------
    static int runTests() {
        // each row: name, A, B, expected length, one manually verified LCS
        Object[][] tests = {
            {"Identical strings", "VERSION", "VERSION", 7, "VERSION"},
            {"Completely disjoint", "ABC", "XYZ", 0, ""},
            {"Repeated characters", "AABAA", "ABABA", 4, "ABAA"},
            {"First string empty", "", "ABC", 0, ""},
            {"Second string empty", "ABC", "", 0, ""},
            {"Both strings empty", "", "", 0, ""},
            {"One is subsequence", "ACE", "ABCDE", 3, "ACE"},
            {"Different lengths", "ALGORITHM", "LOGARITHMIC", 7, "LORITHM"},
            {"Multiple valid LCS", "ABCBDAB", "BDCABA", 4, "BCBA"},
            {"Document: sentence edit", "the quick brown fox", "the quick red fox", 15, "the quick r fox"},
            {"Document: code line edit", "int main() { return 0; }", "int main() { return 1; }", 23, "int main() { return ; }"},
            {"Classic textbook pair", "XMJYAUZ", "MZJAWXU", 4, "MJAU"},
        };

        System.out.println("=============== TEST CASES ===============");
        int passed = 0;
        for (int t = 0; t < tests.length; t++) {
            String name = (String) tests[t][0];
            String a = (String) tests[t][1];
            String b = (String) tests[t][2];
            int expected = (Integer) tests[t][3];
            String manualLcs = (String) tests[t][4];

            int lenRec = lcsRecursive(a, b, 0, 0);
            int lenMemo = lcsMemoStart(a, b);
            String[] lcsOut = new String[1];
            int lenTab = lcsTabulation(a, b, lcsOut);
            String lcsText = lcsOut[0];
            int lenRoll = lcsRollingRows(a, b);

            boolean lengthsOk = (lenRec == expected && lenMemo == expected
                                 && lenTab == expected && lenRoll == expected);
            boolean lcsOk = (lcsText.length() == expected
                             && isSubsequence(lcsText, a) && isSubsequence(lcsText, b));
            boolean manualOk = (manualLcs.length() == expected
                                && isSubsequence(manualLcs, a) && isSubsequence(manualLcs, b));
            boolean pass = lengthsOk && lcsOk && manualOk;
            if (pass) passed++;

            System.out.println("Test " + (t + 1) + ": " + name);
            System.out.println("  A = \"" + a + "\"\n  B = \"" + b + "\"");
            System.out.println("  Expected length = " + expected + ", manual LCS = \"" + manualLcs + "\"");
            System.out.println("  Recursive=" + lenRec + "  Memoization=" + lenMemo
                               + "  Tabulation=" + lenTab + "  RollingRows=" + lenRoll);
            System.out.println("  Reconstructed LCS (tabulation) = \"" + lcsText + "\"");
            System.out.println("  Checks: lengths match=" + (lengthsOk ? "yes" : "NO")
                               + ", LCS is subsequence of both=" + (lcsOk ? "yes" : "NO")
                               + ", manual LCS valid=" + (manualOk ? "yes" : "NO")
                               + "  ->  " + (pass ? "PASS" : "FAIL") + "\n");
        }
        System.out.println("Result: " + passed + " / " + tests.length + " tests passed\n");
        return (passed == tests.length) ? 0 : 1;
    }

    // ---------------------------------------------------------------
    // Part 2: benchmarks
    // ---------------------------------------------------------------
    static void runBenchmarks() throws IOException {
        // Java compiles hot code while it runs (JIT), so the first runs are slow.
        // Warm-up: run every DP method a few times on a medium pair before timing.
        String warmA = randomString(300), warmB = randomString(300);
        for (int r = 0; r < 200; r++) {
            lcsMemoStart(warmA, warmB);
            lcsTabulationLength(warmA, warmB);
            lcsRollingRows(warmA, warmB);
        }
        seedValue = 12345;  // restart the generator so the benchmark inputs are fixed

        // ---- Table 1: all three approaches on identical small pairs ----
        System.out.println("=============== BENCHMARK 1: all approaches, identical inputs ===============");
        System.out.println("(random strings over letters A-D, fixed seed, same pair for every approach)");
        System.out.printf("%6s | %6s | %12s %14s | %9s %9s %9s | %9s %9s%n", "Size", "LCS", "Rec calls",
                "Memo calls", "Rec ms", "Memo ms", "Tab ms", "Memo KB", "Tab KB");
        PrintWriter csv1 = new PrintWriter(new FileWriter("benchmark_small_java.csv"));
        csv1.println("size,lcs_length,recursive_calls,memo_calls,recursive_ms,memo_ms,tabulation_ms,memo_bytes,tab_bytes");

        // Recursive search grows exponentially, so sizes stop at 20 to keep the run short.
        int[] smallSizes = {10, 12, 14, 16, 18, 20};
        for (int size : smallSizes) {
            String a = randomString(size), b = randomString(size);

            recursiveCalls = 0;
            long t0 = System.nanoTime();
            int lenRec = lcsRecursive(a, b, 0, 0);
            double recMs = elapsedMs(t0);

            int reps = 2000;  // repeat tiny runs and average so the clock can measure them
            t0 = System.nanoTime();
            int lenMemo = 0;
            for (int r = 0; r < reps; r++) lenMemo = lcsMemoStart(a, b);
            double memoMs = elapsedMs(t0) / reps;

            t0 = System.nanoTime();
            int lenTab = 0;
            for (int r = 0; r < reps; r++) lenTab = lcsTabulationLength(a, b);
            double tabMs = elapsedMs(t0) / reps;

            if (lenRec != lenMemo || lenMemo != lenTab) System.out.println("MISMATCH at size " + size + "!");

            long memoBytes = (long) size * size * 4;                    // int = 4 bytes
            long tabBytes = (long) (size + 1) * (size + 1) * 4;
            System.out.printf("%6d | %6d | %12d %14d | %9.4f %9.4f %9.4f | %9.2f %9.2f%n", size, lenRec,
                    recursiveCalls, memoCalls, recMs, memoMs, tabMs, memoBytes / 1024.0, tabBytes / 1024.0);
            csv1.println(size + "," + lenRec + "," + recursiveCalls + "," + memoCalls + "," + recMs + ","
                         + memoMs + "," + tabMs + "," + memoBytes + "," + tabBytes);
        }
        csv1.close();

        // ---- Table 2: DP approaches on larger inputs (recursion skipped) ----
        System.out.println("\n=============== BENCHMARK 2: DP approaches, larger inputs ===============");
        System.out.printf("%6s | %6s | %9s %9s %9s | %10s %10s %10s%n", "Size", "LCS", "Memo ms", "Tab ms",
                "Roll ms", "Memo KB", "Tab KB", "Roll KB");
        PrintWriter csv2 = new PrintWriter(new FileWriter("benchmark_large_java.csv"));
        csv2.println("size,lcs_length,memo_ms,tabulation_ms,rolling_ms,memo_bytes,tab_bytes,rolling_bytes");

        int[] largeSizes = {100, 500, 1000, 2000, 3000, 5000};
        for (int size : largeSizes) {
            String a = randomString(size), b = randomString(size);
            int reps = (size <= 500) ? 20 : 3;

            long t0 = System.nanoTime();
            int lenMemo = 0;
            for (int r = 0; r < reps; r++) lenMemo = lcsMemoStart(a, b);
            double memoMs = elapsedMs(t0) / reps;

            t0 = System.nanoTime();
            int lenTab = 0;
            for (int r = 0; r < reps; r++) lenTab = lcsTabulationLength(a, b);
            double tabMs = elapsedMs(t0) / reps;

            t0 = System.nanoTime();
            int lenRoll = 0;
            for (int r = 0; r < reps; r++) lenRoll = lcsRollingRows(a, b);
            double rollMs = elapsedMs(t0) / reps;

            if (lenMemo != lenTab || lenTab != lenRoll) System.out.println("MISMATCH at size " + size + "!");

            long memoBytes = (long) size * size * 4;
            long tabBytes = (long) (size + 1) * (size + 1) * 4;
            long rollBytes = 2L * (size + 1) * 4;
            System.out.printf("%6d | %6d | %9.3f %9.3f %9.3f | %10.1f %10.1f %10.2f%n", size, lenTab, memoMs,
                    tabMs, rollMs, memoBytes / 1024.0, tabBytes / 1024.0, rollBytes / 1024.0);
            csv2.println(size + "," + lenTab + "," + memoMs + "," + tabMs + "," + rollMs + ","
                         + memoBytes + "," + tabBytes + "," + rollBytes);
        }
        csv2.close();
        System.out.println("\nMemory columns are the auxiliary table sizes (ints), calculated from the formulas.");
    }

    // ---------------------------------------------------------------
    // Part 3: demo mode - type two strings, see the LCS length and the LCS
    // ---------------------------------------------------------------
    static void runDemo(java.util.Scanner input) {
        System.out.println("=============== DEMO MODE ===============");
        System.out.println("Type two strings and the program finds their LCS.");
        System.out.println("Press Enter on an empty line to use an empty string. Type quit to stop.\n");
        while (true) {
            System.out.print("First string : ");
            if (!input.hasNextLine()) return;
            String a = input.nextLine();
            if (a.equals("quit")) return;
            System.out.print("Second string: ");
            if (!input.hasNextLine()) return;
            String b = input.nextLine();
            if (b.equals("quit")) return;

            int lenMemo = lcsMemoStart(a, b);
            String[] lcsOut = new String[1];
            int lenTab = lcsTabulation(a, b, lcsOut);
            int lenRoll = lcsRollingRows(a, b);
            String lcs = lcsOut[0];

            System.out.println("\n  LCS length (memoization)  = " + lenMemo);
            System.out.println("  LCS length (tabulation)   = " + lenTab);
            System.out.println("  LCS length (rolling rows) = " + lenRoll);
            // Recursive search is exponential, so only run it on short strings.
            if (a.length() <= 15 && b.length() <= 15) {
                recursiveCalls = 0;
                int lenRec = lcsRecursive(a, b, 0, 0);
                System.out.println("  LCS length (recursive)    = " + lenRec
                                   + "  (" + recursiveCalls + " calls)");
            } else {
                System.out.println("  LCS length (recursive)    = skipped (strings longer than 15 are too slow)");
            }
            System.out.println("  One LCS (tabulation)      = \"" + lcs + "\"");
            boolean valid = isSubsequence(lcs, a) && isSubsequence(lcs, b) && lcs.length() == lenTab;
            System.out.println("  Valid subsequence of both = " + (valid ? "yes" : "NO"));
            System.out.println("  Same length from all methods = "
                               + ((lenMemo == lenTab && lenTab == lenRoll) ? "yes" : "NO") + "\n");
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Case Study 42: LCS in Version History");
        System.out.println("  1 = Demo: type your own two strings");
        System.out.println("  2 = Run the 12 test cases and the benchmarks");
        System.out.print("Choose 1 or 2: ");
        final java.util.Scanner input = new java.util.Scanner(System.in);
        final String choice = input.hasNextLine() ? input.nextLine().trim() : "2";
        System.out.println();

        // Memoization recurses up to (m + n) levels deep. Java's default stack is small,
        // so we run everything in a thread with a bigger stack (512 MB) to avoid StackOverflowError.
        final int[] status = new int[1];
        Thread worker = new Thread(null, () -> {
            try {
                if (choice.equals("1")) {
                    runDemo(input);
                } else {
                    status[0] = runTests();
                    runBenchmarks();
                }
            } catch (IOException e) {
                System.out.println("Could not write CSV file: " + e.getMessage());
                status[0] = 1;
            }
        }, "lcs-worker", 512L * 1024 * 1024);
        worker.start();
        worker.join();
        System.exit(status[0]);
    }
}
