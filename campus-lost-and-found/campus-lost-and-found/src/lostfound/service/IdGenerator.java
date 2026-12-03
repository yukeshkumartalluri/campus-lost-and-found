package lostfound.service;

import lostfound.interfaces.Identifiable;

import java.util.List;

/**
 * Generates the next readable ID such as ITM-0012 or CLM-0004
 * by looking at the highest number already used.
 */
final class IdGenerator {

    private IdGenerator() { }

    static String next(String prefix, List<? extends Identifiable> existing) {
        int max = 0;
        for (Identifiable r : existing) {
            String id = r.getId();
            if (id.startsWith(prefix + "-")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length() + 1)));
                } catch (NumberFormatException ignored) {
                    // ID not in our format - skip it
                }
            }
        }
        return String.format("%s-%04d", prefix, max + 1);
    }
}
