package problems.L_Lost_on_a_Train;

import java.io.*;
import java.util.*;

public class L {
    static final int INF = Integer.MAX_VALUE / 4;

    public static void main(String[] args) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(System.in, 1 << 16));
        int t = nextInt(in);
        StringBuilder sb = new StringBuilder();
        while (t-- > 0) {
            int n = nextInt(in);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = nextInt(in);
            int[][] cls = new int[n + 1][];
            int[] cnt = new int[n + 1];
            cls[1] = new int[n];
            {
                int[] map = new int[n + 1];
                Arrays.fill(map, -1);
                int c = 0;
                for (int p = 0; p < n; p++) {
                    if (map[a[p]] < 0) map[a[p]] = c++;
                    cls[1][p] = map[a[p]];
                }
                cnt[1] = c;
            }
            long[] keys = new long[n];
            for (int l = 1; l < n; l++) {
                int[] prev = cls[l];
                for (int p = 0; p < n; p++) keys[p] = ((long) prev[p] * (n + 1) + a[(p + l) % n]) * 2048 + p;
                long[] sorted = keys.clone();
                Arrays.sort(sorted);
                int[] cur = new int[n];
                int c = -1;
                long last = -1;
                for (int i = 0; i < n; i++) {
                    long key = sorted[i] / 2048;
                    int p = (int) (sorted[i] % 2048);
                    if (key != last) { c++; last = key; }
                    cur[p] = c;
                }
                cls[l + 1] = cur;
                cnt[l + 1] = c + 1;
            }
            int[] fR = null, fL = null;
            for (int l = n; l >= 1; l--) {
                int k = cnt[l];
                int[] size = new int[k];
                for (int p = 0; p < n; p++) size[cls[l][p]]++;
                int[] nR = new int[k], nL = new int[k];
                if (l == n) {
                    for (int c = 0; c < k; c++) {
                        nR[c] = nL[c] = size[c] == 1 ? 0 : INF;
                    }
                } else {
                    int[] mxR = new int[k], mxL = new int[k];
                    int[] nxt = cls[l + 1];
                    for (int p = 0; p < n; p++) {
                        int c = cls[l][p];
                        mxR[c] = Math.max(mxR[c], fR[nxt[p]]);
                        mxL[c] = Math.max(mxL[c], fL[nxt[(p - 1 + n) % n]]);
                    }
                    for (int c = 0; c < k; c++) {
                        if (size[c] == 1) { nR[c] = nL[c] = 0; continue; }
                        long r1 = mxR[c] >= INF ? INF : 1L + mxR[c];
                        long r2 = mxL[c] >= INF ? INF : (long) l + mxL[c];
                        long l1 = mxR[c] >= INF ? INF : (long) l + mxR[c];
                        long l2 = mxL[c] >= INF ? INF : 1L + mxL[c];
                        nR[c] = (int) Math.min(INF, Math.min(r1, r2));
                        nL[c] = (int) Math.min(INF, Math.min(l1, l2));
                    }
                }
                fR = nR;
                fL = nL;
            }
            int ans = 0;
            for (int c = 0; c < cnt[1]; c++) ans = Math.max(ans, Math.min(fR[c], fL[c]));
            sb.append(ans >= INF ? -1 : ans).append('\n');
        }
        System.out.print(sb);
    }

    private static int nextInt(DataInputStream in) throws IOException {
        int ret = 0, b;
        do { b = in.read(); } while (b != '-' && (b < '0' || b > '9'));
        boolean neg = false;
        if (b == '-') { neg = true; b = in.read(); }
        while (b >= '0' && b <= '9') { ret = ret * 10 + (b - '0'); b = in.read(); }
        return neg ? -ret : ret;
    }
}
