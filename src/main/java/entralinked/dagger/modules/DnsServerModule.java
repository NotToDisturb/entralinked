package entralinked.dagger.modules;

import dagger.Module;
import dagger.Provides;
import entralinked.Configuration;
import entralinked.network.dns.DnsServer;
import entralinked.utility.NetworkUtility;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Slf4j
@Module(includes = PersistentDataModule.class)
public class DnsServerModule {

    @Provides
    @Singleton
    public DnsServer providesDnsServer(InetAddress inetAddress) {
        return new DnsServer(inetAddress);
    }

    @Provides
    @Singleton
    public InetAddress providesInetAddress(Configuration configuration) {
        InetAddress hostAddress;
        String hostName = configuration.hostName();

        if(hostName.equals("local") || hostName.equals("localhost")) {
            hostAddress = NetworkUtility.getLocalHost();
        } else {
            try {
                hostAddress = InetAddress.getByName(hostName);
            } catch(UnknownHostException e) {
                hostAddress = NetworkUtility.getLocalHost();
                log.error("Could not resolve host name - falling back to {} ", hostAddress, e);
            }
        }

        // Emergency stop if host address manages to be null somehow
        if(hostAddress == null) {
            log.error("ABORTING - hostAddress is null!");
            System.exit(1);
        }
        return hostAddress;
    }
}
