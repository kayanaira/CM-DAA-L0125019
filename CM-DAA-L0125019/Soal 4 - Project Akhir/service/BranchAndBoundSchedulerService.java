package penjadwalanruangan.service;

import penjadwalanruangan.model.Pengajuan;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class BranchAndBoundSchedulerService {

    public static class HasilBranchAndBound {
        private final List<Pengajuan> diterima;
        private final int jumlahDitolak;
        private final int totalSimpulDibangkitkan;
        private final int[] vektorSolusi;

        public HasilBranchAndBound(List<Pengajuan> diterima, int jumlahDitolak,
                                   int totalSimpulDibangkitkan, int[] vektorSolusi) {
            this.diterima = diterima;
            this.jumlahDitolak = jumlahDitolak;
            this.totalSimpulDibangkitkan = totalSimpulDibangkitkan;
            this.vektorSolusi = vektorSolusi;
        }

        public List<Pengajuan> getDiterima() { return diterima; }
        public int getJumlahDitolak() { return jumlahDitolak; }
        public int getTotalSimpulDibangkitkan() { return totalSimpulDibangkitkan; }
        public int[] getVektorSolusi() { return vektorSolusi; }
    }

    private static class Node implements Comparable<Node> {
        final int nomor;
        final int level;
        final LocalTime tAkhir;
        final int rejectedCount;
        final int lowerBound;
        final int[] x;

        Node(int nomor, int level, LocalTime tAkhir, int rejectedCount, int lowerBound, int[] x) {
            this.nomor = nomor;
            this.level = level;
            this.tAkhir = tAkhir;
            this.rejectedCount = rejectedCount;
            this.lowerBound = lowerBound;
            this.x = x.clone();
        }

        @Override
        public int compareTo(Node other) {
            if (this.lowerBound != other.lowerBound) {
                return Integer.compare(this.lowerBound, other.lowerBound);
            }
            return Integer.compare(this.nomor, other.nomor);
        }
    }

    public HasilBranchAndBound prosesOptimasi(List<Pengajuan> daftarPengajuan) {
        if (daftarPengajuan == null || daftarPengajuan.isEmpty()) {
            return new HasilBranchAndBound(new ArrayList<>(), 0, 0, new int[0]);
        }

        List<Pengajuan> terurut = new ArrayList<>(daftarPengajuan);
        terurut.sort(Comparator
                .comparing(Pengajuan::getSelesai)
                .thenComparing(Pengajuan::getMulai));

        int n = terurut.size();
        PriorityQueue<Node> pq = new PriorityQueue<>();
        int nodeCounter = 1;
        pq.add(new Node(nodeCounter++, 0, LocalTime.MIN, 0, 0, new int[n]));

        Node bestNode = null;
        while (!pq.isEmpty()) {
            Node curr = pq.poll();
            if (curr.level == n) {
                bestNode = curr;
                break;
            }

            int k = curr.level;
            Pengajuan kandidat = terurut.get(k);

            if (!kandidat.getMulai().isBefore(curr.tAkhir)) {
                int[] nextX = curr.x.clone();
                nextX[k] = 1;
                int cHat = curr.rejectedCount + hitungGHat(terurut, k + 1, kandidat.getSelesai());
                pq.add(new Node(nodeCounter++, k + 1, kandidat.getSelesai(), curr.rejectedCount, cHat, nextX));
            } else {
                nodeCounter++;
            }

            int[] skipX = curr.x.clone();
            skipX[k] = 0;
            int newRejected = curr.rejectedCount + 1;
            int cHatSkip = newRejected + hitungGHat(terurut, k + 1, curr.tAkhir);
            pq.add(new Node(nodeCounter++, k + 1, curr.tAkhir, newRejected, cHatSkip, skipX));
        }

        List<Pengajuan> diterima = new ArrayList<>();
        if (bestNode != null) {
            for (int i = 0; i < n; i++) {
                if (bestNode.x[i] == 1) {
                    diterima.add(terurut.get(i));
                }
            }
            return new HasilBranchAndBound(diterima, bestNode.rejectedCount, nodeCounter - 1, bestNode.x);
        }
        return new HasilBranchAndBound(diterima, n, nodeCounter - 1, new int[n]);
    }

    private int hitungGHat(List<Pengajuan> terurut, int nextIdx, LocalTime tAkhir) {
        int conflict = 0;
        for (int m = nextIdx; m < terurut.size(); m++) {
            if (terurut.get(m).getMulai().isBefore(tAkhir)) {
                conflict++;
            }
        }
        return conflict;
    }
}