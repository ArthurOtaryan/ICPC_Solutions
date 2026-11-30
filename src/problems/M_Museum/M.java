package problems.M_Museum;

import java.io.*;
import java.util.*;

public class M {
    static int n, m;
    static int[] eu, ev;
    static long[] ew;

    public static void main(String[] args) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(System.in, 1 << 16));
        int t = nextInt(in);
        StringBuilder sb = new StringBuilder();
        while (t-- > 0) {
            n = nextInt(in);
            m = nextInt(in);
            eu = new int[m];
            ev = new int[m];
            ew = new long[m];
            long[] minInc = new long[n + 1];
            Arrays.fill(minInc, Long.MAX_VALUE);
            for (int i = 0; i < m; i++) {
                eu[i] = nextInt(in);
                ev[i] = nextInt(in);
                ew[i] = nextInt(in);
                minInc[eu[i]] = Math.min(minInc[eu[i]], ew[i]);
                minInc[ev[i]] = Math.min(minInc[ev[i]], ew[i]);
            }
            sb.append(solve(minInc)).append('\n');
        }
        System.out.print(sb);
    }

    static int[] dsu;

    static int find(int x) {
        while (dsu[x] != x) { dsu[x] = dsu[dsu[x]]; x = dsu[x]; }
        return x;
    }

    static String solve(long[] minInc) {
        long[] keys = new long[m];
        for (int i = 0; i < m; i++) keys[i] = (ew[i] << 18) | i;
        Arrays.sort(keys);
        int[] ord = new int[m];
        for (int i = 0; i < m; i++) ord[i] = (int) (keys[i] & ((1 << 18) - 1));
        dsu = new int[n + 1];
        for (int i = 0; i <= n; i++) dsu[i] = i;
        boolean[] inTree = new boolean[m];
        long total = 0;
        int[] head = new int[n + 1], nxt = new int[2 * n], to = new int[2 * n];
        long[] tw = new long[2 * n];
        Arrays.fill(head, -1);
        int ec = 0;
        for (int id : ord) {
            int a = find(eu[id]), b = find(ev[id]);
            if (a == b) continue;
            dsu[a] = b;
            inTree[id] = true;
            total += ew[id];
            to[ec] = ev[id]; tw[ec] = ew[id]; nxt[ec] = head[eu[id]]; head[eu[id]] = ec++;
            to[ec] = eu[id]; tw[ec] = ew[id]; nxt[ec] = head[ev[id]]; head[ev[id]] = ec++;
        }
        int LOG = 1;
        while ((1 << LOG) <= n) LOG++;
        int[][] up = new int[LOG][n + 1];
        int[] depth = new int[n + 1];
        int[] order = new int[n];
        long[] sumAdj = new long[n + 1];
        boolean[] vis = new boolean[n + 1];
        int qh = 0, qt = 0;
        order[qt++] = 1;
        vis[1] = true;
        up[0][1] = 1;
        while (qh < qt) {
            int v = order[qh++];
            for (int e = head[v]; e != -1; e = nxt[e]) {
                int u = to[e];
                sumAdj[v] += tw[e];
                if (vis[u]) continue;
                vis[u] = true;
                depth[u] = depth[v] + 1;
                up[0][u] = v;
                order[qt++] = u;
            }
        }
        for (int j = 1; j < LOG; j++)
            for (int v = 1; v <= n; v++) up[j][v] = up[j - 1][up[j - 1][v]];

        int[] lca = new int[m];
        List<int[]> dummy = null;
        int[] cntAt = new int[n + 1];
        for (int i = 0; i < m; i++) {
            if (inTree[i]) continue;
            lca[i] = lcaOf(up, depth, LOG, eu[i], ev[i]);
            cntAt[lca[i]]++;
        }
        int[][] cross = new int[n + 1][];
        for (int v = 1; v <= n; v++) cross[v] = new int[cntAt[v]];
        int[] fill = new int[n + 1];
        for (int i = 0; i < m; i++) {
            if (inTree[i]) continue;
            cross[lca[i]][fill[lca[i]]++] = i;
        }

        long[] upEdge = new long[n + 1];
        Arrays.fill(upEdge, Long.MAX_VALUE);
        int[] jump = new int[n + 1];
        for (int v = 0; v <= n; v++) jump[v] = v;
        for (int id : ord) {
            if (inTree[id]) continue;
            int lim = depth[lca[id]] + 2;
            for (int end = 0; end < 2; end++) {
                int x = findJump(jump, end == 0 ? eu[id] : ev[id]);
                while (x != 0 && depth[x] >= lim) {
                    upEdge[x] = ew[id];
                    jump[x] = x == 1 ? 0 : up[0][x];
                    x = findJump(jump, x);
                }
            }
        }

        int[] childCnt = new int[n + 1];
        for (int v = 2; v <= n; v++) childCnt[up[0][v]]++;
        int[][] children = new int[n + 1][];
        for (int v = 1; v <= n; v++) children[v] = new int[childCnt[v]];
        int[] cf = new int[n + 1];
        int[] childIdx = new int[n + 1];
        for (int idx = 0; idx < n; idx++) {
            int v = order[idx];
            if (v == 1) continue;
            int p = up[0][v];
            childIdx[v] = cf[p];
            children[p][cf[p]++] = v;
        }

        StringBuilder sb = new StringBuilder();
        int[] ldsu = new int[4];
        for (int v = 1; v <= n; v++) {
            int k = children[v].length;
            boolean hasUp = v != 1;
            int nodes = k + (hasUp ? 1 : 0);
            long res;
            if (n == 1) { sb.append(0); continue; }
            int ce = cross[v].length;
            long[] w = new long[k + ce];
            int[] A = new int[k + ce], Bn = new int[k + ce];
            int cntE = 0;
            if (hasUp) {
                for (int i = 0; i < k; i++) {
                    long uw = upEdge[children[v][i]];
                    if (uw == Long.MAX_VALUE) continue;
                    w[cntE] = uw; A[cntE] = i; Bn[cntE] = k; cntE++;
                }
            }
            for (int j = 0; j < ce; j++) {
                int id = cross[v][j];
                if (eu[id] == v || ev[id] == v) continue;
                int ca = ancestorAt(up, depth, LOG, eu[id], depth[v] + 1);
                int cb = ancestorAt(up, depth, LOG, ev[id], depth[v] + 1);
                w[cntE] = ew[id]; A[cntE] = childIdx[ca]; Bn[cntE] = childIdx[cb]; cntE++;
            }
            long[] ek = new long[cntE];
            for (int i = 0; i < cntE; i++) ek[i] = (w[i] << 18) | i;
            Arrays.sort(ek);
            int[] eo = new int[cntE];
            for (int i = 0; i < cntE; i++) eo[i] = (int) (ek[i] & ((1 << 18) - 1));
            if (ldsu.length < nodes) ldsu = new int[Math.max(nodes, 2 * ldsu.length)];
            for (int i = 0; i < nodes; i++) ldsu[i] = i;
            int comps = nodes;
            long add = 0;
            for (int i : eo) {
                int ra = lfind(ldsu, A[i]), rb = lfind(ldsu, Bn[i]);
                if (ra == rb) continue;
                ldsu[ra] = rb;
                add += w[i];
                comps--;
            }
            if (comps > 1) res = -1;
            else res = total - sumAdj[v] + add + minInc[v];
            sb.append(res);
            if (v < n) sb.append(' ');
        }
        return sb.toString();
    }

    static int findJump(int[] d, int x) {
        int r = x;
        while (d[r] != r) r = d[r];
        while (d[x] != r) { int nx = d[x]; d[x] = r; x = nx; }
        return r;
    }

    static int lfind(int[] d, int x) {
        while (d[x] != x) { d[x] = d[d[x]]; x = d[x]; }
        return x;
    }

    static int ancestorAt(int[][] up, int[] depth, int LOG, int x, int d) {
        int diff = depth[x] - d;
        for (int j = 0; j < LOG; j++) if ((diff >> j & 1) == 1) x = up[j][x];
        return x;
    }

    static int lcaOf(int[][] up, int[] depth, int LOG, int a, int b) {
        if (depth[a] < depth[b]) { int tmp = a; a = b; b = tmp; }
        a = ancestorAt(up, depth, LOG, a, depth[b]);
        if (a == b) return a;
        for (int j = LOG - 1; j >= 0; j--) {
            if (up[j][a] != up[j][b]) { a = up[j][a]; b = up[j][b]; }
        }
        return up[0][a];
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
