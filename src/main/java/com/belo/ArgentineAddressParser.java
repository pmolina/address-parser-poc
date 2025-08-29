package com.belo;

import com.mapzen.jpostal.AddressParser;
import com.mapzen.jpostal.ParsedComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArgentineAddressParser {
    private static final Pattern FLOOR_APT_PATTERN = Pattern.compile("\\s+(\\d+)\\s+([A-Za-z])\\s*-?\\s*");
    private static final Pattern POSTCODE_PATTERN = Pattern.compile("(\\d+)([A-Za-z]+)");
    private final AddressParser baseParser;

    public ArgentineAddressParser() {
        this.baseParser = AddressParser.getInstance();
    }

    public ParsedComponent[] parseAddress(String address) {
        String cleanAddress = address;
        String floor = null;
        String apartment = null;
        String postcode = null;
        String suburb = null;

        // First, identify and extract floor/apartment information
        Matcher floorAptMatcher = FLOOR_APT_PATTERN.matcher(cleanAddress);
        if (floorAptMatcher.find()) {
            floor = floorAptMatcher.group(1);
            apartment = floorAptMatcher.group(2);
            // Remove the floor/apartment part from the address for base parsing
            cleanAddress = cleanAddress.substring(0, floorAptMatcher.start()) + cleanAddress.substring(floorAptMatcher.end());
        }

        // Parse with base parser first to get components
        ParsedComponent[] baseComponents = baseParser.parseAddress(cleanAddress);
        
        // Look for postcode pattern in any component that might contain it
        for (ParsedComponent component : baseComponents) {
            if (component.getLabel().equals("postcode") || component.getLabel().equals("house_number")) {
                Matcher postcodeMatcher = POSTCODE_PATTERN.matcher(component.getValue());
                if (postcodeMatcher.matches()) {
                    postcode = postcodeMatcher.group(1);
                    suburb = postcodeMatcher.group(2).toLowerCase();
                    break;
                }
            }
        }

        // Create a new list to hold all components
        List<ParsedComponent> components = new ArrayList<>();
        
        // Add all base components except the ones we're handling specially
        for (ParsedComponent component : baseComponents) {
            String label = component.getLabel();
            String value = component.getValue();
            
            // Skip if it's the misidentified road or the combined postcode
            if ((label.equals("road") && value.equals(floor + " " + apartment)) ||
                (label.equals("postcode") && postcode != null && value.toLowerCase().contains(suburb)) ||
                (label.equals("house_number") && postcode != null && value.toLowerCase().contains(suburb))) {
                continue;
            }
            components.add(component);
        }

        // Add our extracted components
        if (postcode != null) {
            components.add(new ParsedComponent("postcode", postcode));
        }
        if (suburb != null) {
            components.add(new ParsedComponent("suburb", suburb));
        }
        if (floor != null) {
            components.add(new ParsedComponent("floor", floor));
        }
        if (apartment != null) {
            components.add(new ParsedComponent("apartment", apartment));
        }

        return components.toArray(new ParsedComponent[0]);
    }
}
