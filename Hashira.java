import org.json.JSONObject;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

class Share {
    int x;
    BigInteger y;

    Share(int x, BigInteger y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "(x=" + x + ", y=" + y + ")";
    }
}

public class Hashira {
    public static void main(String[] args) throws Exception {
        // Read the JSON file (must be in same folder)
        String content = new String(Files.readAllBytes(Paths.get("input.json")));
        JSONObject obj = new JSONObject(content);

        // Get n and k
        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");
        System.out.println("n = " + n + ", k = " + k);

        // Store shares
        List<Share> shares = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (!key.equals("keys")) {   // skip the "keys" object
                int x = Integer.parseInt(key);
                JSONObject share = obj.getJSONObject(key);

                int base = Integer.parseInt(share.getString("base"));
                String valStr = share.getString("value");

                // Convert value from base → BigInteger
                BigInteger y = new BigInteger(valStr, base);

                shares.add(new Share(x, y));
            }
        }

        // Print all shares
        for (Share s : shares) {
            System.out.println("Share: " + s);
        }

        // Take first k shares to reconstruct polynomial
        List<Share> usedShares = shares.subList(0, k);
        BigInteger secret = lagrangeInterpolationAtZero(usedShares);
        System.out.println("Reconstructed Secret (f(0)) = " + secret);

        // Detect invalid share
        Share wrongShare = null;
        for (Share s : shares) {
            BigInteger expected = evaluatePolynomialAtX(usedShares, s.x);
            if (!expected.equals(s.y)) {
                wrongShare = s;
                break;
            }
        }

        if (wrongShare != null) {
            System.out.println("Invalid Share Detected: " + wrongShare);
        } else {
            System.out.println("All shares are valid.");
        }
    }

    // Lagrange interpolation at x=0
    static BigInteger lagrangeInterpolationAtZero(List<Share> shares) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < shares.size(); i++) {
            BigInteger xi = BigInteger.valueOf(shares.get(i).x);
            BigInteger yi = shares.get(i).y;

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < shares.size(); j++) {
                if (i != j) {
                    BigInteger xj = BigInteger.valueOf(shares.get(j).x);
                    num = num.multiply(xj.negate());       // (0 - xj)
                    den = den.multiply(xi.subtract(xj));   // (xi - xj)
                }
            }

            BigInteger term = yi.multiply(num).divide(den);
            result = result.add(term);
        }
        return result;
    }

    // Evaluate polynomial built from shares at given x
    static BigInteger evaluatePolynomialAtX(List<Share> shares, int x) {
        BigInteger result = BigInteger.ZERO;
        BigInteger X = BigInteger.valueOf(x);

        for (int i = 0; i < shares.size(); i++) {
            BigInteger xi = BigInteger.valueOf(shares.get(i).x);
            BigInteger yi = shares.get(i).y;

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < shares.size(); j++) {
                if (i != j) {
                    BigInteger xj = BigInteger.valueOf(shares.get(j).x);
                    num = num.multiply(X.subtract(xj));
                    den = den.multiply(xi.subtract(xj));
                }
            }

            BigInteger term = yi.multiply(num).divide(den);
            result = result.add(term);
        }
        return result;
    }
}
