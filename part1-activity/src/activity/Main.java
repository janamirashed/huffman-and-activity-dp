package activity;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * reads the input file, runs weighted activity selection,
 * and saves the answer next to the input file
 */
public class Main {
    private static final String STUDENT_ID = "23010359";

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar activity_<id>.jar <absolute_path_to_input_file>");
            System.exit(1);
        }

        Path inputPath = Paths.get(args[0]);
        Path outputPath = buildOutputPath(inputPath);

        try {
            List<Activity> activities = readInput(inputPath);
            WeightedActivitySelector selector = new WeightedActivitySelector();
            long maxWeight = selector.solve(activities);

            // todo: write maxWeight into outputPath
            System.out.println("Output path: " + outputPath);
            System.out.println("Max weight: " + maxWeight);
        } catch (IOException e) {
            System.err.println("Error processing file: " + e.getMessage());
            System.exit(1);
        }
    }

    private static List<Activity> readInput(Path inputPath) throws IOException {
        List<Activity> activities = new ArrayList<>();
        try (Scanner scanner = new Scanner(inputPath)) {
            if (!scanner.hasNextInt()) {
                return activities;
            }
            int n = scanner.nextInt();
            for (int i = 0; i < n; i++) {
                int start = scanner.nextInt();
                int finish = scanner.nextInt();
                long weight = scanner.nextLong();
                activities.add(new Activity(start, finish, weight));
            }
        }
        return activities;
    }

    // make output name like test1_23010359.out in the same folder
    private static Path buildOutputPath(Path inputPath) {
        String fileName = inputPath.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String baseName = (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
        String outName = baseName + "_" + STUDENT_ID + ".out";
        Path parent = inputPath.getParent();
        return (parent == null) ? Paths.get(outName) : parent.resolve(outName);
    }
}
