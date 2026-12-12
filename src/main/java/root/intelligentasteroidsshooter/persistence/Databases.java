package root.intelligentasteroidsshooter.persistence;

/**
 * JDBC URLs of the H2 databases. They are resolved relative to the working directory, so the app must be started
 * from the repository root (moving them to a per-user data directory is tracked with the deployment work).
 */
public final class Databases {
    private static final String DIR = "./src/main/resources/root/intelligentasteroidsshooter/DBs/";

    public static final String RECORDS = "jdbc:h2:" + DIR + "record-table-database";
    public static final String TRAINED_NETWORKS = "jdbc:h2:" + DIR + "trained-NNs-database";

    private Databases() {}
}
