package utils;

public class ArgsParser {
    public static class ParsedArgs {
        public final String operation;
        public final String inputFilePath;
        public final Integer n;

        public ParsedArgs(String operation, String inputFilePath, Integer n) {
            this.operation = operation;
            this.inputFilePath = inputFilePath;
            this.n = n;
        }

        public boolean isEncode() {
            return "c".equals(operation);
        }

        public boolean isDecode() {
            return "d".equals(operation);
        }
    }

    public static ParsedArgs parseArguments(String[] args) {
        // Validate minimum number of arguments
        if (args.length < 2) {
            printUsage();
            System.exit(1);
        }

        // Parse operation type (c for compress/encode, d for decompress/decode)
        String operation = args[0].toLowerCase();
        if (!operation.equals("c") && !operation.equals("d")) {
            System.err.println("Error: First argument must be 'c' (encode) or 'd' (decode)");
            printUsage();
            System.exit(1);
        }

        // Parse input file path
        String inputFilePath = args[1];

        // Parse optional n parameter
        Integer n = null;
        if (args.length >= 3) {
            try {
                n = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                System.err.println("Error: Third argument 'n' must be a valid integer");
                printUsage();
                System.exit(1);
            }
        }

        return new ParsedArgs(operation, inputFilePath, n);
    }

    private static void printUsage() {
        System.err.println("Usage: java App <c|d> <input_file_path> [n]");
        System.err.println("  c|d: 'c' for encode/compress, 'd' for decode/decompress");
        System.err.println("  input_file_path: Absolute path to the input file");
        System.err.println("  n: (Optional) Integer parameter");
    }
}
