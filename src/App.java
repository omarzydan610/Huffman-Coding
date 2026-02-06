import services.DecodingEngine;
import services.EncodingEngine;
import utils.ArgsParser;

public class App {
    public static void main(String[] args) throws Exception {
        // Parse command-line arguments
        ArgsParser.ParsedArgs parsedArgs = ArgsParser.parseArguments(args);

        // Execute the appropriate operation
        if (parsedArgs.isEncode()) {
            System.out.println("Encoding file: " + parsedArgs.inputFilePath);
            EncodingEngine encoder = new EncodingEngine();
            encoder.encode(parsedArgs.inputFilePath, parsedArgs.n != null ? parsedArgs.n : 1);
        } else {
            System.out.println("Decoding file: " + parsedArgs.inputFilePath);
            DecodingEngine decoder = new DecodingEngine();
            decoder.decode(parsedArgs.inputFilePath);
        }
    }
}
