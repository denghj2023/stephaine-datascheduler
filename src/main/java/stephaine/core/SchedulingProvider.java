package stephaine.core;

/**
 * Scheduling Provider
 */
public interface SchedulingProvider {

    /**
     * Get all Scheduling
     */
    Scheduling[] getScheduling();

    /**
     * Get Scheduling by name
     */
    Scheduling getScheduling(String name);
}
