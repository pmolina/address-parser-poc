package com.belo;

import com.mapzen.jpostal.AddressParser;
import com.mapzen.jpostal.ParsedComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArgentineAddressParser {
    private static final Pattern FLOOR_APT_PATTERN = Pattern.compile("\\s+(\\d+)\\s+([A-Za-z])\\s*-?\\s*");
    private final AddressParser baseParser;

    public ArgentineAddressParser() {
        this.baseParser = AddressParser.getInstance();
    }

    public ParsedComponent[] parseAddress(String address) {
        // First, identify and extract floor/apartment information
        Matcher matcher = FLOOR_APT_PATTERN.matcher(address);
        String floor = null;
        String apartment = null;
        String cleanAddress = address;

        if (matcher.find()) {
            floor = matcher.group(1);
            apartment = matcher.group(2);
            // Remove the floor/apartment part from the address for base parsing
            cleanAddress = address.substring(0, matcher.start()) + address.substring(matcher.end());
        }

        // Parse the cleaned address with the base parser
        ParsedComponent[] baseComponents = baseParser.parseAddress(cleanAddress);
        
        // Create a new list to hold all components
        List<ParsedComponent> components = new ArrayList<>();
        
        // Add all base components except the misidentified road
        for (ParsedComponent component : baseComponents) {
            if (!(component.getLabel().equals("road") && component.getValue().equals(floor + " " + apartment))) {
                components.add(component);
            }
        }

        // Add floor and apartment if found
        if (floor != null) {
            components.add(new ParsedComponent("floor", floor));
        }
        if (apartment != null) {
            components.add(new ParsedComponent("apartment", apartment));
        }

        return components.toArray(new ParsedComponent[0]);
    }
}
