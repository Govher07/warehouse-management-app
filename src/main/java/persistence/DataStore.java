package persistence;

import model.SampleData;

public interface DataStore {
    /**
     * Load persisted SampleData state. If nothing persisted returns null.
     */
    SampleData load() throws Exception;

    /**
     * Save full state (atomic).
     */
    void save(SampleData data) throws Exception;

    /**
     * Append an audit entry describing one move.
     * @param srcId Source container id (shipmentId/locationId/truckId)
     * @param dstId Destination container id
     * @param itemName item name (string)
     * @param qty quantity moved
     * @param operator optional operator id/name
     */
    void recordMove(String srcId, String dstId, String itemName, int qty, String operator) throws Exception;
}

