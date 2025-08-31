package entralinked.dagger.modules;

import dagger.Module;
import dagger.Provides;
import entralinked.LauncherAgent;
import entralinked.network.http.HttpHandler;
import entralinked.network.http.HttpServer;
import entralinked.network.http.dashboard.DashboardHandler;
import entralinked.network.http.dls.DlsHandler;
import entralinked.network.http.nas.NasHandler;
import entralinked.network.http.pgl.PglHandler;
import entralinked.utility.CertificateGenerator;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.util.ConcurrencyUtil;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.http.HttpVersion;
import org.eclipse.jetty.server.HttpConfiguration;
import org.eclipse.jetty.server.HttpConnectionFactory;
import org.eclipse.jetty.server.SecureRequestCustomizer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.SslConnectionFactory;
import org.eclipse.jetty.util.ssl.SslContextFactory;

import javax.inject.Named;
import javax.inject.Singleton;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static entralinked.dagger.modules.EnvironmentModule.KEY_STORE_PATH;
import static entralinked.dagger.modules.EnvironmentModule.KEY_STORE_PASSWORD;
import static entralinked.dagger.modules.EnvironmentModule.KEY_STORE_TYPE;
import static entralinked.dagger.modules.EnvironmentModule.SERVER_PORT;
import static entralinked.dagger.modules.EnvironmentModule.SSL_SERVER_PORT;

@Slf4j
@Module(includes = {EnvironmentModule.class})
public class HttpModule {

    @Provides
    @Singleton
    public HttpServer providesHttpServer(Javalin javalin) {
        return new HttpServer(javalin);
    }

    @Provides
    @Singleton
    public Javalin providesJavalin(
            Server server,
            Collection<HttpHandler> httpHandlers) {
        ConcurrencyUtil.INSTANCE.setUseLoom(false);

        Javalin javalin = Javalin.create(config -> config.jetty.server(() -> server));

        javalin.exception(Exception.class, (exception, ctx) -> {
            log.error("Caught exception", exception);
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
        });

        // Conntest
        javalin.get("/", ctx -> {
            ctx.header("X-Organization", "Nintendo"); // Conntest fails with 052210-1 if this is not present
            ctx.result("Test");
        });

        httpHandlers.forEach(handler -> {
            javalin.updateConfig(handler::configureJavalin); // Dirty
            handler.addHandlers(javalin);
        });

        return javalin;
    }

    @Provides
    @Singleton
    public Server providesJettyServer(
            @Named(SERVER_PORT) int port,
            @Named(SSL_SERVER_PORT) int sslPort,
            KeyStore keyStore,
            @Named(KEY_STORE_PASSWORD) String keyStorePassword) {
        Server server = new Server();

        // Regular HTTP connector
        ServerConnector httpConnector = new ServerConnector(server);
        httpConnector.setPort(port);
        server.addConnector(httpConnector);

        if(keyStore != null) {
            // Create SSL/HTTPS connector if a keystore is present
            SslContextFactory.Server sslContextFactory = new SslContextFactory.Server();
            sslContextFactory.setIncludeProtocols("SSLv3");
            sslContextFactory.setExcludeProtocols("");
            sslContextFactory.setIncludeCipherSuites("SSL_RSA_WITH_RC4_128_SHA", "SSL_RSA_WITH_RC4_128_MD5");
            sslContextFactory.setExcludeCipherSuites("");
            sslContextFactory.setKeyStore(keyStore);
            sslContextFactory.setKeyStorePassword(keyStorePassword);
            sslContextFactory.setSslSessionCacheSize(0);
            sslContextFactory.setSslSessionTimeout(0);

            HttpConfiguration httpsConfiguration = new HttpConfiguration();
            httpsConfiguration.addCustomizer(new SecureRequestCustomizer(false));
            httpsConfiguration.setSendServerVersion(true);

            ServerConnector httpsConnector = new ServerConnector(server,
                    new SslConnectionFactory(sslContextFactory, HttpVersion.HTTP_1_1.asString()),
                    new HttpConnectionFactory(httpsConfiguration));

            httpsConnector.setPort(sslPort);
            server.addConnector(httpsConnector);
        }

        return server;
    }

    @Provides
    @Singleton
    public KeyStore providesKeyStore(
            @Named(KEY_STORE_PASSWORD) String keyStorePassword,
            @Named(KEY_STORE_TYPE) String keyStoreType,
            @Named(KEY_STORE_PATH) String keyStorePath) {
        if(!LauncherAgent.isBouncyCastlePresent()) {
            log.warn("SSL will be disabled because BouncyCastle could not be loaded");
            return null;
        }


        log.info("Creating certificate keystore ...");
        CertificateGenerator.initialize();
        Optional<KeyStore> keyStore = createKeyStore(keyStorePassword, keyStoreType, keyStorePath);

        return keyStore.orElseGet(() -> {
            log.warn("SSL will be disabled because keystore creation failed. You may have to manually sign a certificate.");
            return null;
        });
    }

    @Provides
    @Singleton
    public Collection<HttpHandler> providesHttpHandlers(
            NasHandler nasHandler,
            PglHandler pglHandler,
            DlsHandler dlsHandler,
            DashboardHandler dashboardHandler) {
        return List.of(nasHandler, pglHandler, dlsHandler, dashboardHandler);
    }

    private Optional<KeyStore> createKeyStore(String keyStorePassword, String keyStoreType, String keyStorePath) {
        try {
            KeyStore keyStore = KeyStore.getInstance(keyStoreType);
            File keyStoreFile = new File(keyStorePath);

            if(keyStoreFile.exists()) {
                // Load keystore from file if it exists
                log.info("Cached keystore found - loading it!");
                keyStore.load(new FileInputStream(keyStoreFile), keyStorePassword.toCharArray());
            } else {
                // Otherwise, generate a new one and store it in a file
                log.info("No keystore found - generating one!");
                keyStore = CertificateGenerator.generateCertificateKeyStore(keyStoreType, null);
                keyStore.store(new FileOutputStream(keyStoreFile), keyStorePassword.toCharArray());
            }

            return Optional.of(keyStore);
        } catch (GeneralSecurityException | IOException e) {
            log.error("Could not create keystore", e);
        }
        return Optional.empty();
    }
}
