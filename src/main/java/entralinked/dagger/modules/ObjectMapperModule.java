package entralinked.dagger.modules;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import dagger.Module;
import dagger.Provides;
import entralinked.serialization.GameSpyMessageFactory;

import javax.inject.Named;
import javax.inject.Singleton;

@Module
public class ObjectMapperModule {
    public static final String GAME_SPY_MESSAGE_MAPPER = "GAME_SPY_MESSAGE_MAPPER";
    public static final String INDENTED_SERIALIZER_MAPPER = "INDENTED_SERIALIZER_MAPPER";

    @Provides
    @Singleton
    @Named(GAME_SPY_MESSAGE_MAPPER)
    public ObjectMapper providesGameSpyMessageMapper() {
        return new ObjectMapper(new GameSpyMessageFactory());
    }

    @Provides
    @Singleton
    @Named(INDENTED_SERIALIZER_MAPPER)
    public ObjectMapper providesIndentedSerializerObjectMapper() {
        return new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }
}
