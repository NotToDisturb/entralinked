package entralinked.dagger.modules;

import dagger.Module;
import dagger.Provides;

import javax.inject.Named;
import javax.inject.Singleton;

@Module
public class EnvironmentModule {
    public static final String SERVER_PORT = "SERVER_PORT";
    public static final String SSL_SERVER_PORT = "SSL_SERVER_STORE";
    public static final String KEY_STORE_PASSWORD = "KEY_STORE_PASSWORD";
    public static final String KEY_STORE_TYPE = "KEY_STORE_TYPE";
    public static final String KEY_STORE_PATH = "KEY_STORE_PATH";

    @Provides
    @Singleton
    @Named(SERVER_PORT)
    public int providesServerPort() {
        return 80;
    }

    @Provides
    @Singleton
    @Named(SSL_SERVER_PORT)
    public int providesSslServerPort() {
        return 443;
    }

    @Provides
    @Singleton
    @Named(KEY_STORE_PASSWORD)
    public String providesKeyStorePassword() {
        return "password";
    }

    @Provides
    @Singleton
    @Named(KEY_STORE_TYPE)
    public String providesKeyStoreType() {
        return "PKCS12";
    }

    @Provides
    @Singleton
    @Named(KEY_STORE_PATH)
    public String providesKeyStorePath() {
        return "server.p12";
    }
}
