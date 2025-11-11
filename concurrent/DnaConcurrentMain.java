import java.io.File;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.*;

public class DnaConcurrentMain {
    static Semaphore mutex = new Semaphore(1);
    static long total = 0;

    public static void main(String[] args) throws InterruptedException, IOException {
        if (args.length < 2) {
            System.err.println("Uso: java DnaSerialMain DIRETORIO_ARQUIVOS PADRAO");
            System.err.println("Exemplo: java DnaSerialMain dna_inputs CGTAA");
            System.exit(1);
        }

        List<Thread> threads = new ArrayList<>();
        String dirName = args[0];
        String pattern = args[1];
       
        File dir = new File(dirName);
        if (!dir.isDirectory()) {
            System.err.println("Caminho não é um diretório: " + dirName);
            System.exit(2);
        }

        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.err.println("Nenhum arquivo .txt encontrado em: " + dirName);
            System.exit(3);
        }

            
	    for (File f : files) {
                CountInFile c = new CountInFile(f, pattern);
                Thread t = new Thread(c);
                threads.add(t);
                t.start();
        }

        for (Thread t : threads){
            t.join();
        }

	    System.out.println("Sequência " + pattern + " foi encontrada " + total + " vezes.");

    }

    static class CountInFile implements Runnable {

        private File file;
        private String pattern;

        public CountInFile(File file, String pattern){
            this.file = file;
            this.pattern = pattern;
        }

        @Override
        public void run() {
            try {
                countInFile(file, pattern);
            } catch (Exception e){
                System.out.println("ERRO");

            }
        
        }

        public static void countInFile(File file, String pattern) throws InterruptedException, IOException{
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        mutex.acquire();
                        total += countInSequence(line, pattern);
                        mutex.release();
                    }
                }
            }
        }

        public static long countInSequence(String sequence, String pattern) {
            if (sequence == null || pattern == null) {
                return 0;
            }
            int n = sequence.length();
            int m = pattern.length();
            if (m == 0 || n < m) {
                return 0;
            }
            long count = 0;
            for (int i = 0; i <= n - m; i++) {
                if (sequence.regionMatches(false, i, pattern, 0, m)) {
                    count++;
                }
            }
            return count;
        }


    }

}

