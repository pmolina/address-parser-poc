package com.belo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapzen.jpostal.AddressParser;
import com.mapzen.jpostal.ParsedComponent;

import java.io.File;
import java.io.IOException;

public class AddressParserApp {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java -jar address-parser.jar <json-file>");
            System.exit(1);
        }

        String jsonFilePath = args[0];
        ObjectMapper mapper = new ObjectMapper();

        try {
            // Read and parse the JSON file
            JsonNode rootNode = mapper.readTree(new File(jsonFilePath));
            
            // Extract the address from the JSON structure
            String address = rootNode.path("documents")
                                   .path(0)
                                   .path("fields")
                                   .path("address")
                                   .path("value")
                                   .asText("");

            if (address.isEmpty()) {
                System.out.println("No address found in the JSON file");
                System.exit(0);
            }

            // Initialize the Argentine address parser
            ArgentineAddressParser parser = new ArgentineAddressParser();
            
            // Parse the address
            ParsedComponent[] components = parser.parseAddress(address);

            // Print the parsed components
            System.out.println("--------------------------------");
            System.out.println("Original address: " + address);
            System.out.println("Parsed components:");
            for (ParsedComponent component : components) {
                System.out.printf("%s: %s%n", component.getLabel(), component.getValue());
            }

        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error parsing address: " + e.getMessage());
            System.exit(1);
        }
    }
}