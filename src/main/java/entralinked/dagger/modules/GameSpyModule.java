package entralinked.dagger.modules;

import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedClassResolver;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import dagger.Module;
import dagger.Provides;
import entralinked.model.user.UserManager;
import entralinked.network.gamespy.GameSpyServer;
import entralinked.network.gamespy.request.GameSpyRequest;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.inject.Singleton;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import static entralinked.dagger.modules.ObjectMapperModule.GAME_SPY_MESSAGE_MAPPER;

@Slf4j
@Module(includes = {PersistentDataModule.class, ObjectMapperModule.class})
public class GameSpyModule {
    @Provides
    @Singleton
    public GameSpyServer providesGameSpyServer(
            @Named(GAME_SPY_MESSAGE_MAPPER) ObjectMapper mapper,
            UserManager userManager,
            Map<String, Class<GameSpyRequest>> requestTypes
    ) {
        return new GameSpyServer(mapper, userManager, requestTypes);
    }

    @Provides
    @Singleton
    public Map<String, Class<GameSpyRequest>> providesRequestTypes(@Named(GAME_SPY_MESSAGE_MAPPER) ObjectMapper mapper) {
        log.info("Mapping GameSpy request types ...");
        DeserializationConfig config = mapper.getDeserializationConfig();
        AnnotatedClass annotated = AnnotatedClassResolver.resolveWithoutSuperTypes(config, GameSpyRequest.class);
        Collection<NamedType> types = mapper.getSubtypeResolver().collectAndResolveSubtypesByClass(config, annotated);

        return types.stream().filter(NamedType::hasName).collect(Collectors.toMap(NamedType::getName, type -> (Class<GameSpyRequest>) type.getType()));
    }
}
