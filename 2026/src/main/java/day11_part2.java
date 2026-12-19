import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Comparator;
public class day11_part2 {
    public static void main(String[] args) throws Exception {
        String filePath = "../../../testInput/input_11.txt";
        List<String> data = parseInput(filePath);

        List<long[]> intervals = new ArrayList<>();
        intervals.add(new long[]{2026L, 2026L});

        // 必須從最後一行往回推到第 1 行
        for (int i = data.size() - 1; i >= 0; i--) {
            String d = data.get(i).trim();
            String[] parts = d.split(" if ");
            String func = parts[0].split("=")[1].trim();
            String condition = parts.length > 1 ? parts[1].trim() : "";

            boolean isSub = func.contains("- acc");
            long opNum = isSub
                    ? Long.parseLong(func.split("- acc")[0].trim())
                    : Long.parseLong(func.split("\\+")[1].trim());

            intervals = stepBackward(intervals, opNum, isSub, condition);
        }

        // 計算總整數數量
        long total = 0;
        for (long[] in : intervals) {
            total += (in[1] - in[0] + 1);
        }
        System.out.println("Total location IDs: " + total);
    }

    private static List<long[]> stepBackward(List<long[]> current, long opNum,
                                             boolean isSub, String condition) {
        List<long[]> next = new ArrayList<>();

        if (condition.isEmpty()) {
            // 無條件：全部做逆運算
            for (long[] in : current) {
                next.add(applyInverse(in, opNum, isSub));
            }
            return merge(next);
        }

        boolean isGreater = condition.contains(">");
        long c = Long.parseLong(condition.split(isGreater ? ">" : "<")[1].trim());

        // 轉成整數閉區間：
        // acc > c  <=> [c + 1, +inf], 相反條件 [-inf, c]
        // acc < c  <=> [-inf, c - 1], 相反條件 [c, +inf]
        long takenLo = isGreater ? c + 1 : Long.MIN_VALUE / 4;
        long takenHi = isGreater ? Long.MAX_VALUE / 4 : c - 1;
        long skipLo  = isGreater ? Long.MIN_VALUE / 4 : c;
        long skipHi  = isGreater ? c : Long.MAX_VALUE / 4;

        for (long[] in : current) {
            // 分支 1：有執行 -> 先做逆運算，再與條件區間取交集
            long[] inv = applyInverse(in, opNum, isSub);
            long tLo = Math.max(inv[0], takenLo);
            long tHi = Math.min(inv[1], takenHi);
            if (tLo <= tHi) {
                next.add(new long[]{tLo, tHi});
            }

            // 分支 2：沒執行 -> 數值不變，直接與相反條件區間取交集
            long sLo = Math.max(in[0], skipLo);
            long sHi = Math.min(in[1], skipHi);
            if (sLo <= sHi) {
                next.add(new long[]{sLo, sHi});
            }
        }

        return merge(next);
    }

    private static long[] applyInverse(long[] in, long opNum, boolean isSub) {
        if (isSub) {
            // y = opNum - x  =>  x = opNum - y（上下界反轉）
            return new long[]{opNum - in[1], opNum - in[0]};
        } else {
            // y = x + opNum  =>  x = y - opNum
            return new long[]{in[0] - opNum, in[1] - opNum};
        }
    }

    private static List<long[]> merge(List<long[]> list) {
        if (list.isEmpty()) return list;
        list.sort(Comparator.comparingLong(a -> a[0]));
        List<long[]> merged = new ArrayList<>();
        long[] cur = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            long[] nxt = list.get(i);
            if (nxt[0] <= cur[1] + 1) {
                cur[1] = Math.max(cur[1], nxt[1]);
            } else {
                merged.add(cur);
                cur = nxt;
            }
        }
        merged.add(cur);
        return merged;
    }

    private static List<String> parseInput(String filePath) throws Exception {
        List<String> data = new ArrayList<>();
        File file = new File(filePath);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file.getAbsoluteFile())) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (!line.isEmpty()) data.add(line);
                }
            }
        } else {
            throw new IllegalArgumentException("Input file not found: " + filePath);
        }
        return data;
    }
}
