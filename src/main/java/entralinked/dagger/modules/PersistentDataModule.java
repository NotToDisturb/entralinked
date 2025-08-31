package entralinked.dagger.modules;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import dagger.Module;
import dagger.Provides;
import entralinked.Configuration;
import entralinked.model.dlc.DlcList;
import entralinked.model.player.PlayerManager;
import entralinked.model.user.UserManager;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.inject.Singleton;
import java.io.File;
import java.io.IOException;

import static entralinked.dagger.modules.ObjectMapperModule.INDENTED_SERIALIZER_MAPPER;

@Slf4j
@Module(includes = ObjectMapperModule.class)
public class PersistentDataModule {

    @Provides
    @Singleton
    public Configuration providesConfiguration(@Named(INDENTED_SERIALIZER_MAPPER) ObjectMapper mapper) {
        log.info("Loading configuration ...");
        Configuration configuration;

        try {
            File configFile = new File("config.json");

            if(!configFile.exists()) {
                log.info("No configuration file exists - default configuration will be used");
                configuration = Configuration.DEFAULT;
            } else {
                configuration = mapper.readValue(configFile, Configuration.class);
            }

            mapper.writeValue(configFile, configuration);
        } catch(IOException e) {
            log.error("Could not load configuration - default configuration will be used", e);
            configuration = Configuration.DEFAULT;
        }

        log.info("Using configuration {}", configuration);
        return configuration;
    }

    @Provides
    @Singleton
    public DlcList providesDlcList() {
        return new DlcList();
    }

    @Provides
    @Singleton
    public UserManager providesUserManager() {
        return new UserManager();
    }

    @Provides
    @Singleton
    public PlayerManager providesPlayerManager() {
        return new PlayerManager();
    }
}
