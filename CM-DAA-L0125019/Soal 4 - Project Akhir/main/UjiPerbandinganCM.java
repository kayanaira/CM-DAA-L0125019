package penjadwalanruangan.main;

import penjadwalanruangan.model.HasilSeleksi;
import penjadwalanruangan.model.Pengajuan;
import penjadwalanruangan.service.BranchAndBoundSchedulerService;
import penjadwalanruangan.service.BranchAndBoundSchedulerService.HasilBranchAndBound;
import penjadwalanruangan.service.GreedySchedulerService;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class UjiPerbandinganCM {
    public static void main(String[] args) {
        List<Pengajuan> data = Arrays.asList(
            new Pengajuan(1, "Praktikum Struktur Data", "Prodi Informatika", LocalTime.of(8, 0), LocalTime.of(10, 30)),
            new Pengajuan(2, "Rapat Pleno BEM", "BEM Kampus", LocalTime.of(8, 30), LocalTime.of(9, 30)),
            new Pengajuan(3, "Pelatihan Desain Grafis", "UKM Multimedia", LocalTime.of(9, 0), LocalTime.of(12, 0)),
            new Pengajuan(4, "Briefing Panitia PKKMB", "Himpunan Mahasiswa", LocalTime.of(9, 30), LocalTime.of(11, 0)),
            new Pengajuan(5, "Workshop Git & GitHub", "Komunitas OpenSource", LocalTime.of(11, 0), LocalTime.of(13, 0)),
            new Pengajuan(6, "Rapat Koordinasi Lomba", "UKM Robotika", LocalTime.of(11, 30), LocalTime.of(12, 30))
        );

        GreedySchedulerService greedyService = new GreedySchedulerService();
        HasilSeleksi hasilGreedy = greedyService.prosesOptimasi(data);

        BranchAndBoundSchedulerService bnbService = new BranchAndBoundSchedulerService();
        HasilBranchAndBound hasilBnB = bnbService.prosesOptimasi(data);

        System.out.println("=== GREEDY EARLIEST FINISH TIME FIRST (TIM) ===");
        System.out.println("Kegiatan Diterima  : " + hasilGreedy.getDiterima().size());
        System.out.println("Langkah Evaluasi   : " + data.size() + "\n");

        System.out.println("=== BRANCH AND BOUND (PARADIGMA PEMBANDING) ===");
        System.out.println("Vektor Solusi X    : " + Arrays.toString(hasilBnB.getVektorSolusi()));
        System.out.println("Diterima / Ditolak : " + hasilBnB.getDiterima().size() + " / " + hasilBnB.getJumlahDitolak());
        System.out.println("Simpul Dibangkitkan: " + hasilBnB.getTotalSimpulDibangkitkan());
    }
}