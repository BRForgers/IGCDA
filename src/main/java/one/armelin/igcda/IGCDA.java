package one.armelin.igcda;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import one.armelin.igcda.listeners.DeathEventListener;

import java.nio.file.Files;

public class IGCDA extends JavaPlugin {

    public static final String NAME = "IGCDA";
    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static Configuration config;
    public static Universe universe;

    private static IGCDA instance;

    public IGCDA(JavaPluginInit init) {
        super(init);
        instance = this;

        LOGGER.atInfo().log("IGCDA initializing...");

        if(!Files.exists(getDataDirectory())){
            try {
                Files.createDirectories(getDataDirectory());
            } catch (Exception e) {
                LOGGER.atSevere().withCause(e).log("Failed to create plugin data directory");
            }
        }
        config = Configuration.getConfig(getDataDirectory());

        LOGGER.atInfo().log("IGCDA initialized successfully!");
    }

    @Override
    protected void setup() {
        super.setup();
        getEntityStoreRegistry().registerSystem(new DeathEventListener());
    }

    @Override
    protected void start() {
        super.start();
        universe = Universe.get();
    }

    @Override
    protected void shutdown() {
        super.shutdown();
    }

    public static IGCDA getInstance() {
        return instance;
    }
}
